package toni.sodiumextras.mixin.client;

import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Stats;
//? if >=26.1 {
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//?} else {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/** Font shadows off: text is drawn without its shadow copy. */
@Mixin(Font.class)
public abstract class FontMixin {
    //? if >=26.1 {
    @ModifyVariable(method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean sodium_extras$noShadow(boolean dropShadow) {
        if (!dropShadow || ExtrasConfig.fontShadows.get()) return dropShadow;
        Stats.count("font_shadow");
        return false;
    }

    @ModifyVariable(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean sodium_extras$noShadowSequence(boolean dropShadow) {
        if (!dropShadow || ExtrasConfig.fontShadows.get()) return dropShadow;
        Stats.count("font_shadow");
        return false;
    }
    //?} else {
    /*@Inject(method = "renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$noShadow(String text, float x, float y, int color, boolean dropShadow, org.joml.Matrix4f matrix, net.minecraft.client.renderer.MultiBufferSource buffer,
            Font.DisplayMode mode, int background, int light, CallbackInfoReturnable<Float> cir) {
        if (dropShadow && !ExtrasConfig.fontShadows.get()) {
            Stats.count("font_shadow");
            cir.setReturnValue(0f);
        }
    }

    @Inject(method = "renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$noShadowSequence(net.minecraft.util.FormattedCharSequence text, float x, float y, int color, boolean dropShadow, org.joml.Matrix4f matrix,
            net.minecraft.client.renderer.MultiBufferSource buffer, Font.DisplayMode mode, int background, int light, CallbackInfoReturnable<Float> cir) {
        if (dropShadow && !ExtrasConfig.fontShadows.get()) {
            Stats.count("font_shadow");
            cir.setReturnValue(0f);
        }
    }
    *///?}
}
