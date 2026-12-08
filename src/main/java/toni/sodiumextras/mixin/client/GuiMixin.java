package toni.sodiumextras.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumextras.feature.FpsHud;

/** Draws the FPS counter after the HUD. */
//? if >=26.3 {
@Mixin(net.minecraft.client.gui.Hud.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.Gui.class)
*///?}
public abstract class GuiMixin {
    //? if >=26.4 {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("TAIL"))
    private void sodium_extras$fpsCounter(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), graphics);
    }
    //?}
    //? if >=26.1 <26.4 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"))
    private void sodium_extras$fpsCounter(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), graphics);
    }
    *///?}
    //? if >=1.21 <26.1 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void sodium_extras$fpsCounter(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), graphics);
    }
    *///?}
    //? if <1.21 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void sodium_extras$fpsCounter(GuiGraphicsExtractor graphics, float partialTick, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), graphics);
    }
    *///?}
}
