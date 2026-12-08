package toni.sodiumextras.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Leaves out the borderless window mixin when Xenon is installed: Xenon (an Embeddium fork) has its own borderless
 * fullscreen with a redirect of the same call, and two redirects of one call crash the game.
 * Runs before the game's classes may be loaded: nothing here may touch a Minecraft class or one of ours that does.
 */
public final class ExtrasMixinPlugin implements IMixinConfigPlugin {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("Sodium Extras");
    /** Xenon is installed and does the borderless fullscreen itself. */
    public static final boolean XENON = xenon();

    private static boolean xenon() {
        //? forge {
        /*try {
            return net.minecraftforge.fml.loading.LoadingModList.get().getModFileById("xenon") != null;
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
        *///?} else {
        return false;
        //?}
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (XENON && mixinClassName.endsWith(".WindowMixin")) {
            LOG.info("Xenon is installed and has its own borderless fullscreen: Sodium Extras leaves the window alone");
            return false;
        }
        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
