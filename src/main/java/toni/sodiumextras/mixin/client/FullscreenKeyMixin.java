package toni.sodiumextras.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumextras.feature.Fullscreen;

/** The fullscreen key (F11): cycles through the modes chosen in "Borderless Fullscreen on F11". */
//? if >=26.3 {
@Mixin(net.minecraft.client.Minecraft.class)
//?} else {
/*@Mixin(net.minecraft.client.KeyboardHandler.class)
*///?}
public abstract class FullscreenKeyMixin {
    //? if >=26.3 {
    @Inject(method = "toggleFullscreen", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$fullscreenKey(CallbackInfo ci) {
        if (Fullscreen.onFullscreenKey()) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;toggleFullScreen()V"), cancellable = true)
    private void sodium_extras$fullscreenKey(CallbackInfo ci) {
        if (Fullscreen.onFullscreenKey()) ci.cancel();
    }
    *///?}
}
