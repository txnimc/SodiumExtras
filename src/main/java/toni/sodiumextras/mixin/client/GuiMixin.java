package toni.sodiumextras.mixin.client;

import net.minecraft.client.Minecraft;
import toni.sodiumextras.legacy.GuiGraphicsExtractor;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumextras.feature.FpsHud;

/** Draws the FPS counter after the HUD. */
@Mixin(net.minecraft.client.gui.Gui.class)
public abstract class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void sodium_extras$fpsCounter(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), new GuiGraphicsExtractor(poseStack));
    }
}
