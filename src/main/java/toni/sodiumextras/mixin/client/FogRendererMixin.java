package toni.sodiumextras.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Darkness;
import toni.sodiumextras.feature.Stats;
//? if >=26.1 {
import net.minecraft.client.renderer.fog.FogData;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else {
/*import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * "Use Fog" off: the distance fog of the open air is pushed out of sight (fog inside water, lava and powder snow and
 * from the blindness and darkness effects stays). Also True Darkness's darker fog in the Nether and the End.
 */
//? if >=26.1 {
@Mixin(value = net.minecraft.client.renderer.fog.FogRenderer.class, priority = 910)
//?} else {
/*@Mixin(value = net.minecraft.client.renderer.FogRenderer.class, priority = 910)
*///?}
public abstract class FogRendererMixin {
    @org.spongepowered.asm.mixin.Unique
    private static boolean sodium_extras$airFog(Camera camera) {
        //? if >=26.4 {
        if (camera.getFogType() != FogType.NONE) return false;
        //?} else {
        /*if (camera.getFluidInCamera() != FogType.NONE) return false;
        *///?}
        //? if >=26.1 {
        var entity = camera.entity();
        //?} else {
        /*var entity = camera.getEntity();
        *///?}
        return !(entity instanceof LivingEntity living) || (!living.hasEffect(MobEffects.BLINDNESS) && !living.hasEffect(MobEffects.DARKNESS));
    }

    //? if >=26.4 {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void sodium_extras$fog(Camera camera, int renderDistance, net.minecraft.client.DeltaTracker delta, float partialTick,
            net.minecraft.client.multiplayer.ClientLevel level, boolean bossFog, CallbackInfoReturnable<FogData> cir) {
        sodium_extras$fog(camera, level, cir.getReturnValue());
    }
    //?} elif >=26.1 {
    /*@Inject(method = "setupFog", at = @At("RETURN"))
    private void sodium_extras$fog(Camera camera, int renderDistance, net.minecraft.client.DeltaTracker delta, float partialTick,
            net.minecraft.client.multiplayer.ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        sodium_extras$fog(camera, level, cir.getReturnValue());
    }
    *///?}

    //? if >=26.1 {
    @org.spongepowered.asm.mixin.Unique
    private static void sodium_extras$fog(Camera camera, net.minecraft.client.multiplayer.ClientLevel level, FogData fog) {
        if (fog == null) return;
        if (!ExtrasConfig.fog.get() && sodium_extras$airFog(camera)) {
            fog.environmentalStart = 1_000_000f;
            fog.environmentalEnd = 1_000_064f;
            fog.renderDistanceStart = 1_000_000f;
            fog.renderDistanceEnd = 1_000_064f;
            Stats.count("fog");
        }
        double brightness = Darkness.fogBrightness(level);
        if (brightness != 1 && fog.color != null) {
            fog.color.x = Darkness.darkFog(fog.color.x, brightness);
            fog.color.y = Darkness.darkFog(fog.color.y, brightness);
            fog.color.z = Darkness.darkFog(fog.color.z, brightness);
            Stats.count("dark_fog");
        }
    }
    //?} else {
    /*@Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void sodium_extras$fog(Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float farPlaneDistance, boolean nearFog, float partialTick, CallbackInfo ci) {
        if (ExtrasConfig.fog.get() || !sodium_extras$airFog(camera)) return;
        RenderSystem.setShaderFogStart(-8.0F);
        RenderSystem.setShaderFogEnd(1_000_000.0F);
        RenderSystem.setShaderFogShape(FogShape.SPHERE);
        Stats.count("fog");
    }

    @Inject(method = "setupColor", at = @At(value = "INVOKE", ordinal = 1, remap = false, target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V"))
    private static void sodium_extras$darkFog(Camera camera, float partialTick, net.minecraft.client.multiplayer.ClientLevel level, int renderDistance, float bossColorModifier, CallbackInfo ci) {
        double brightness = Darkness.fogBrightness(level);
        if (brightness == 1) return;
        fogRed = Darkness.darkFog(fogRed, brightness);
        fogGreen = Darkness.darkFog(fogGreen, brightness);
        fogBlue = Darkness.darkFog(fogBlue, brightness);
        Stats.count("dark_fog");
    }
    *///?}
}
