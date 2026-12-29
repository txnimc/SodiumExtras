package toni.sodiumextras.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Darkness;
import toni.sodiumextras.feature.Stats;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * "Use Fog" off: the distance fog of the open air is pushed out of sight (fog inside water, lava and powder snow and
 * from the blindness and darkness effects stays). Also True Darkness's darker fog in the Nether and the End.
 */
@Mixin(value = net.minecraft.client.renderer.FogRenderer.class, priority = 910)
public abstract class FogRendererMixin {
    @org.spongepowered.asm.mixin.Unique
    private static boolean sodium_extras$airFog(Camera camera) {
        //? if >=1.17 {
        if (camera.getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return false;
        //?} else {
        /*if (!camera.getFluidInCamera().isEmpty()) return false;
        *///?}
        var entity = camera.getEntity();
        if (!(entity instanceof LivingEntity living)) return true;
        //? if >=1.19
        if (living.hasEffect(MobEffects.DARKNESS)) return false;
        return !living.hasEffect(MobEffects.BLINDNESS);
    }

    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @org.spongepowered.asm.mixin.Unique
    private static void sodium_extras$pushFogAway(Camera camera) {
        if (ExtrasConfig.fog.get() || !sodium_extras$airFog(camera)) return;
        //? if >=1.17 {
        RenderSystem.setShaderFogStart(-8.0F);
        RenderSystem.setShaderFogEnd(1_000_000.0F);
        //?} else {
        /*RenderSystem.fogStart(-8.0F);
        RenderSystem.fogEnd(1_000_000.0F);
        *///?}
        //? if >=1.18
        RenderSystem.setShaderFogShape(com.mojang.blaze3d.shaders.FogShape.SPHERE);
        Stats.count("fog");
    }

    //? if >=1.19 {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void sodium_extras$fog(Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float farPlaneDistance, boolean nearFog, float partialTick, CallbackInfo ci) {
        sodium_extras$pushFogAway(camera);
    }
    //?} else if fabric {
    /*@Inject(method = "setupFog", at = @At("TAIL"))
    private static void sodium_extras$fog(Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float farPlaneDistance, boolean nearFog, CallbackInfo ci) {
        sodium_extras$pushFogAway(camera);
    }
    *///?} else {
    /*// Forge moved the work to a method of its own with one parameter more, which no mapping knows: found by its name and
    // the end of its descriptor, which are the same in and outside the dev setup.
    @Inject(method = "/setupFog$/ desc=/FZF\\)V$/", at = @At("TAIL"), remap = false)
    private static void sodium_extras$fog(Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float farPlaneDistance, boolean nearFog, float partialTick, CallbackInfo ci) {
        sodium_extras$pushFogAway(camera);
    }
    *///?}

    // the second one (the first is for water, lava and the like and returns); 1.16.5 has only one
    // clearColor has a SRG name on Forge 1.18.2 and 1.19.2 only: there it must be remapped, elsewhere there is nothing to remap
    //? if forge && >=1.17 {
    /*@Inject(method = "setupColor", at = @At(value = "INVOKE", ordinal = 1, target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V"))
    *///?} elif >=1.17 {
    @Inject(method = "setupColor", at = @At(value = "INVOKE", ordinal = 1, remap = false, target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V"))
    //?} else {
    /*@Inject(method = "setupColor", at = @At(value = "INVOKE", remap = false, target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V"))
    *///?}
    private static void sodium_extras$darkFog(Camera camera, float partialTick, net.minecraft.client.multiplayer.ClientLevel level, int renderDistance, float bossColorModifier, CallbackInfo ci) {
        double brightness = Darkness.fogBrightness(level);
        if (brightness == 1) return;
        fogRed = Darkness.darkFog(fogRed, brightness);
        fogGreen = Darkness.darkFog(fogGreen, brightness);
        fogBlue = Darkness.darkFog(fogBlue, brightness);
        Stats.count("dark_fog");
    }
}
