package toni.sodiumextras.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import toni.sodiumextras.ExtrasConfig;
//? if >=26.1 {
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;
import org.joml.Vector3fc;
//?} else {
/*import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
*///?}

/**
 * True Darkness: unlit places are really dark, and nights follow the moon.
 * <p>
 * Before 26.1 the lightmap is a 16x16 image made on the CPU: every pixel is darkened to the brightness this class
 * works out for its block and sky light (the 1.x code). From 26.1 the lightmap is drawn by a shader from a few
 * numbers ({@code LightmapRenderState}); there the ambient light and the night's sky light are lowered instead, which
 * gives the same picture without replacing the shader.
 */
public final class Darkness {
    public static final double MIN_FOG = 0.03;
    /** Moon brightness by phase index (full moon first), as vanilla had it before 26.1. */
    private static final float[] MOON = {1f, 0.75f, 0.5f, 0.25f, 0f, 0.25f, 0.5f, 0.75f};

    private Darkness() {
    }

    public static boolean isDark(Level level) {
        if (level == null || ExtrasConfig.darknessMode.get() == ExtrasConfig.DarknessMode.OFF) return false;
        var dimension = level.dimension();
        if (dimension == Level.OVERWORLD) return ExtrasConfig.darknessOnOverworld.get();
        if (dimension == Level.NETHER) return ExtrasConfig.darknessOnNether.get();
        if (dimension == Level.END) return ExtrasConfig.darknessOnEnd.get();
        //? if >=26.1 {
        var id = dimension.identifier();
        //?} else {
        /*var id = dimension.location();
        *///?}
        if (Culling.matches(ExtrasConfig.darknessDimensionWhiteList.get(), id.getNamespace(), id.getPath())) return true;
        return level.dimensionType().hasSkyLight() ? ExtrasConfig.darknessByDefault.get() : ExtrasConfig.darknessOnNoSkyLight.get();
    }

    /** How much of its brightness fog keeps in this dimension (1: unchanged). Nether and End only. */
    public static double fogBrightness(Level level) {
        if (level == null || ExtrasConfig.darknessMode.get() == ExtrasConfig.DarknessMode.OFF) return 1;
        if (level.dimension() == Level.NETHER && ExtrasConfig.darknessOnNether.get()) return ExtrasConfig.darknessNetherFogBright.get();
        if (level.dimension() == Level.END && ExtrasConfig.darknessOnEnd.get()) return ExtrasConfig.darknessEndFogBright.get();
        return 1;
    }

    public static float darkFog(float channel, double factor) {
        return factor == 1 ? channel : (float) Math.max(MIN_FOG, channel * factor);
    }

    private static boolean playerSeesInTheDark(Minecraft mc) {
        var player = mc.player;
        return player == null || player.hasEffect(MobEffects.NIGHT_VISION)
            || (player.hasEffect(MobEffects.CONDUIT_POWER) && player.getWaterVision() > 0);
    }

    //? if >=26.1 {
    /** After vanilla filled the lightmap's numbers for this frame (LightmapMixin). */
    public static void apply(LightmapRenderState state, Minecraft mc, net.minecraft.client.Camera camera, float partialTick) {
        var level = mc.level;
        if (level == null || !state.needsUpdate || !isDark(level) || playerSeesInTheDark(mc)) return;
        float floor = ExtrasConfig.darknessMode.get().value;

        // nothing is brighter than the mode's floor without a light
        Vector3fc ambient = state.ambientColor;
        float max = Math.max(ambient.x(), Math.max(ambient.y(), ambient.z()));
        if (max > floor) {
            state.ambientColor = max <= 0 ? new Vector3f(floor) : new Vector3f(ambient).mul(floor / max);
        } else if (max < floor) {
            state.ambientColor = new Vector3f(floor);
        }

        if (!level.dimensionType().hasSkyLight()) {
            state.skyFactor = 0;
        } else if (!ExtrasConfig.darknessBlockLightOnly.get()) {
            // vanilla's sky light is about 0.24 at night whatever the moon; here it goes to what the moon gives
            float sky = state.skyFactor;
            float night = Math.max(0, Math.min(1, (1 - sky) / 0.76f));
            float moon = 0;
            if (ExtrasConfig.darknessAffectedByMoonPhase.get()) {
                var phase = camera.attributeProbe().getValue(EnvironmentAttributes.MOON_PHASE, partialTick);
                moon = MOON[Math.floorMod(phase.index(), MOON.length)];
            }
            float target = (float) (ExtrasConfig.darknessNewMoonBright.get() + (ExtrasConfig.darknessFullMoonBright.get() - ExtrasConfig.darknessNewMoonBright.get()) * moon);
            float weight = night * night * night;
            state.skyFactor = sky + (Math.min(sky, target) - sky) * weight;
        }
        Stats.count("darkness");
    }
    //?} else {
    /*private static final float[][] LUMINANCE = new float[16][16];

    private static float skyFactor(Level level) {
        if (ExtrasConfig.darknessBlockLightOnly.get()) return 1;
        if (!level.dimensionType().hasSkyLight()) return 0;
        final float angle = level.getTimeOfDay(0);
        if (!(angle > 0.25f) || !(angle < 0.75f)) return 1;
        final float oldWeight = Math.max(0, (Math.abs(angle - 0.5f) - 0.2f)) * 20;
        final float moon = ExtrasConfig.darknessAffectedByMoonPhase.get() ? level.getMoonBrightness() : 0;
        final float moonInterpolated = (float) Mth.lerp(moon, ExtrasConfig.darknessNewMoonBright.get(), ExtrasConfig.darknessFullMoonBright.get());
        return Mth.lerp(oldWeight * oldWeight * oldWeight, moonInterpolated, 1f);
    }

    private static float luminance(float r, float g, float b) {
        return r * 0.2126f + g * 0.7152f + b * 0.0722f;
    }

    private static int darken(int c, int blockIndex, int skyIndex) {
        final float target = LUMINANCE[blockIndex][skyIndex];
        final float r = (c & 0xFF) / 255f;
        final float g = ((c >> 8) & 0xFF) / 255f;
        final float b = ((c >> 16) & 0xFF) / 255f;
        final float l = luminance(r, g, b);
        final float f = l > 0 ? Math.min(1, target / l) : 0;
        return f == 1f ? c : 0xFF000000 | Math.round(f * r * 255) | (Math.round(f * g * 255) << 8) | (Math.round(f * b * 255) << 16);
    }

    // Just before the lightmap image is uploaded (LightmapMixin).
    public static void apply(NativeImage image, float partialTick, Minecraft mc, GameRenderer renderer, float flicker) {
        final ClientLevel level = mc.level;
        if (level == null || !isDark(level) || playerSeesInTheDark(mc) || level.getSkyFlashTime() > 0) return;
        updateLuminance(partialTick, mc, level, renderer, flicker);
        for (int block = 0; block < 16; block++) {
            for (int sky = 0; sky < 16; sky++) {
                image.setPixelRGBA(block, sky, darken(image.getPixelRGBA(block, sky), block, sky));
            }
        }
        Stats.count("darkness");
    }

    private static void updateLuminance(float partialTick, Minecraft mc, ClientLevel level, GameRenderer renderer, float flicker) {
        final float dimSkyFactor = skyFactor(level);
        final float ambient = level.getSkyDarken(1.0F);
        final DimensionType dim = level.dimensionType();
        final float value = ExtrasConfig.darknessMode.get().value;
        final boolean end = level.dimension() == Level.END;
        final float bossDarkness = renderer.getDarkenWorldAmount(partialTick);

        for (int skyIndex = 0; skyIndex < 16; ++skyIndex) {
            float skyFactor = 1f - skyIndex / 15f;
            skyFactor = 1 - skyFactor * skyFactor * skyFactor * skyFactor;
            skyFactor *= dimSkyFactor;

            float min = Math.max(skyFactor * 0.05f, value);
            final float rawAmbient = ambient * skyFactor;
            final float minAmbient = rawAmbient * (1 - min) + min;
            final float skyBase = LightTexture.getBrightness(dim, skyIndex) * minAmbient;

            min = Math.max(0.35f * skyFactor, value);
            float v = skyBase * (rawAmbient * (1 - min) + min);
            float skyRed = v;
            float skyGreen = v;
            float skyBlue = skyBase;

            if (bossDarkness > 0.0F) {
                skyRed = skyRed * (1.0F - bossDarkness) + skyRed * 0.7F * bossDarkness;
                skyGreen = skyGreen * (1.0F - bossDarkness) + skyGreen * 0.6F * bossDarkness;
                skyBlue = skyBlue * (1.0F - bossDarkness) + skyBlue * 0.6F * bossDarkness;
            }

            for (int blockIndex = 0; blockIndex < 16; ++blockIndex) {
                float blockFactor = 1f - blockIndex / 15f;
                blockFactor = 1 - blockFactor * blockFactor * blockFactor * blockFactor;

                final float blockBase = blockFactor * LightTexture.getBrightness(dim, blockIndex) * (flicker * 0.1F + 1.5F);
                min = 0.4f * blockFactor;
                final float blockGreen = blockBase * ((blockBase * (1 - min) + min) * (1 - min) + min);
                final float blockBlue = blockBase * (blockBase * blockBase * (1 - min) + min);

                float red = skyRed + blockBase;
                float green = skyGreen + blockGreen;
                float blue = skyBlue + blockBlue;

                final float f = Math.max(skyFactor, blockFactor);
                min = 0.03f * f;
                red = red * (0.99F - min) + min;
                green = green * (0.99F - min) + min;
                blue = blue * (0.99F - min) + min;

                if (end) {
                    red = skyFactor * 0.22F + blockBase * 0.75f;
                    green = skyFactor * 0.28F + blockGreen * 0.75f;
                    blue = skyFactor * 0.25F + blockBlue * 0.75f;
                }

                red = Math.min(red, 1.0F);
                green = Math.min(green, 1.0F);
                blue = Math.min(blue, 1.0F);

                final float gamma = mc.options.gamma().get().floatValue() * f;
                float invRed = 1.0F - red;
                float invGreen = 1.0F - green;
                float invBlue = 1.0F - blue;
                invRed = 1.0F - invRed * invRed * invRed * invRed;
                invGreen = 1.0F - invGreen * invGreen * invGreen * invGreen;
                invBlue = 1.0F - invBlue * invBlue * invBlue * invBlue;
                red = red * (1.0F - gamma) + invRed * gamma;
                green = green * (1.0F - gamma) + invGreen * gamma;
                blue = blue * (1.0F - gamma) + invBlue * gamma;

                min = Math.max(0.03f * f, value);
                red = Math.clamp(red * (0.99F - min) + min, 0, 1);
                green = Math.clamp(green * (0.99F - min) + min, 0, 1);
                blue = Math.clamp(blue * (0.99F - min) + min, 0, 1);

                LUMINANCE[blockIndex][skyIndex] = luminance(red, green, blue);
            }
        }
    }
    *///?}
}
