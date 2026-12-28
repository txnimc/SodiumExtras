package toni.sodiumextras.mixin.client;

import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Stats;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Font shadows off: text is drawn without its shadow copy. */
@Mixin(Font.class)
public abstract class FontMixin {
    @Inject(method = "renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F", at = @At("HEAD"), cancellable = true)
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
}
