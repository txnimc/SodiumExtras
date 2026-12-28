package toni.sodiumextras.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.sodiumextras.feature.Darkness;

/** True Darkness: changes the lightmap once vanilla has worked it out (see Darkness). */
@Mixin(net.minecraft.client.renderer.LightTexture.class)
public abstract class LightmapMixin {
    @Shadow @Final private GameRenderer renderer;
    @Shadow @Final private Minecraft minecraft;

    @Shadow @Final private com.mojang.blaze3d.platform.NativeImage lightPixels;
    @Shadow private float blockLightRedFlicker;

    @Inject(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"))
    private void sodium_extras$trueDarkness(float partialTick, CallbackInfo ci) {
        Darkness.apply(this.lightPixels, partialTick, this.minecraft, this.renderer, this.blockLightRedFlicker);
    }
}
