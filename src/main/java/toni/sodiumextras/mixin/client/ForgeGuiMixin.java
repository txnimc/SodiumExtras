package toni.sodiumextras.mixin.client;

//? if forge {
/*import net.minecraft.client.Minecraft;
import toni.sodiumextras.legacy.GuiGraphicsExtractor;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.sodiumextras.feature.FpsHud;
import toni.sodiumextras.platform.Platform;

// Forge replaces the HUD with a class of its own (called ForgeIngameGui before 1.19), whose render never calls Gui.render (GuiMixin does nothing there).
// Named for dev runs (render) and for the game (SRG name): the refmap does not cover a Forge class.
@Pseudo
@Mixin(targets = {"net.minecraftforge.client.gui.overlay.ForgeGui", "net.minecraftforge.client.gui.ForgeIngameGui"}, remap = false)
public abstract class ForgeGuiMixin {
    @Inject(method = {"render", "m_93030_", "func_238445_a_"}, at = @At("TAIL"), remap = false, require = 1)
    private void sodium_extras$fpsCounter(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        FpsHud.render(Minecraft.getInstance(), new GuiGraphicsExtractor(poseStack));
    }

    // The early return is a hidden HUD (RenderGuiEvent.Pre cancelled), but Gnetum always takes it: it draws the HUD itself.
    @Inject(method = {"render", "m_93030_", "func_238445_a_"}, at = @At(value = "RETURN", ordinal = 0), remap = false, require = 1)
    private void sodium_extras$fpsCounterGnetum(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (Platform.get().isModLoaded("gnetum"))
            FpsHud.render(Minecraft.getInstance(), new GuiGraphicsExtractor(poseStack));
    }
}
*///?}
