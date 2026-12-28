package toni.sodiumextras.mixin.client;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Stats;

/** Fast language reload: picking a language loads the language again, not every resource pack. */
@Mixin(net.minecraft.client.gui.screens.LanguageSelectScreen.class)
public abstract class LanguageScreenMixin {
    //? if fabric {
    // the lambda of the "Done" button; Fabric's name for it is the same everywhere
    @Redirect(method = "method_19820", remap = false, at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/client/Minecraft;reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;"))
    //?} else if >=1.17 {
    /*// its name in dev runs and in the game: the refmap leaves lambdas out
    @Redirect(method = {"lambda$init$0", "m_96098_"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;"))
    *///?}
    //? if fabric || >=1.17 {
    private CompletableFuture<Void> sodium_extras$fastLanguageReload(Minecraft minecraft) {
        if (!ExtrasConfig.fastLanguageReload.get()) return minecraft.reloadResourcePacks();
        minecraft.getLanguageManager().onResourceManagerReload(minecraft.getResourceManager());
        Stats.count("fast_language");
        return CompletableFuture.completedFuture(null);
    }
    //?} else {
    /*// this Forge asks for the reload with a call of its own
    @Redirect(method = {"method_19820", "func_213036_a"}, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraftforge/client/ForgeHooksClient;refreshResources(Lnet/minecraft/client/Minecraft;[Lnet/minecraftforge/resource/VanillaResourceType;)V"))
    private void sodium_extras$fastLanguageReload(Minecraft minecraft, net.minecraftforge.resource.VanillaResourceType[] types) {
        if (!ExtrasConfig.fastLanguageReload.get()) {
            net.minecraftforge.client.ForgeHooksClient.refreshResources(minecraft, types);
            return;
        }
        minecraft.getLanguageManager().onResourceManagerReload(minecraft.getResourceManager());
        Stats.count("fast_language");
    }
    *///?}
}
