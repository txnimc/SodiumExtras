package toni.sodiumextras.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.ExtrasConfig.FullScreenMode;
//? if <26.3 {
/*import com.mojang.blaze3d.platform.Window;
import toni.sodiumextras.mixin.client.WindowAccessor;
*///?}

/**
 * Windowed, borderless or exclusive fullscreen, and what F11 does.
 * <p>
 * Minecraft 26.3 has a borderless mode of its own (the "exclusive fullscreen" video setting): there this only sets the
 * two vanilla options. Before 26.3 the window is GLFW's and borderless is ours: WindowMixin keeps the window off the
 * monitor (no mode switch) when Minecraft asks for fullscreen.
 */
public final class Fullscreen {
    /** Before 26.3: the window is in our borderless mode right now (WindowMixin). */
    public static boolean borderlessActive;
    private static boolean startupDone;

    private Fullscreen() {
    }

    public static FullScreenMode current() {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.3 {
        if (!mc.options.fullscreen().get()) return FullScreenMode.WINDOWED;
        return mc.options.exclusiveFullscreen().get() ? FullScreenMode.FULLSCREEN : FullScreenMode.BORDERLESS;
        //?} else {
        /*if (!mc.options.fullscreen().get()) return FullScreenMode.WINDOWED;
        return ExtrasConfig.fullScreen.get() == FullScreenMode.BORDERLESS ? FullScreenMode.BORDERLESS : FullScreenMode.FULLSCREEN;
        *///?}
    }

    public static void set(FullScreenMode mode) {
        Minecraft mc = Minecraft.getInstance();
        Options options = mc.options;
        // windowed is not a fullscreen style: keep the one chosen, so the next F11 goes back to it
        if (mode != FullScreenMode.WINDOWED) ExtrasConfig.fullScreen.set(mode);
        ExtrasConfig.save();
        //? if >=26.3 {
        options.exclusiveFullscreen().set(mode == FullScreenMode.FULLSCREEN);
        options.fullscreen().set(mode != FullScreenMode.WINDOWED);
        options.save();
        //?} else {
        /*Window window = mc.getWindow();
        boolean wasFullscreen = window.isFullscreen();
        boolean want = mode != FullScreenMode.WINDOWED;
        // the vanilla option toggles the window itself when it changes: only toggle here if it didn't
        options.fullscreen().set(want);
        if (window.isFullscreen() != want) {
            window.toggleFullScreen();
        } else if (wasFullscreen && want) {
            // already fullscreen: apply again, so borderless and exclusive can change into each other (only then:
            // a second mode switch right after the first one made F11 need two presses on Linux)
            ((WindowAccessor) (Object) window).sodium_extras$setDirty(true);
            window.changeFullscreenVideoMode();
        }
        options.fullscreen().set(window.isFullscreen());
        options.save();
        *///?}
        Stats.count("fullscreen_set");
    }

    /** The fullscreen key was pressed. False: leave it to vanilla. */
    public static boolean onFullscreenKey() {
        FullScreenMode now = current();
        switch (ExtrasConfig.borderlessAttachModeF11.get()) {
            case ATTACH -> set(FullScreenMode.nextOf(now));
            case REPLACE -> set(FullScreenMode.nextBorderless(now));
            default -> {
                //? if >=26.3 {
                return false;
                //?} else {
                /*// as in vanilla, in the fullscreen style chosen in the settings
                FullScreenMode style = ExtrasConfig.fullScreen.get() == FullScreenMode.BORDERLESS ? FullScreenMode.BORDERLESS : FullScreenMode.FULLSCREEN;
                set(now == FullScreenMode.WINDOWED ? style : FullScreenMode.WINDOWED);
                *///?}
            }
        }
        return true;
    }

    /** First client tick: a game that starts fullscreen with "borderless" saved leaves the exclusive mode it started in. */
    public static void onFirstTick() {
        if (startupDone) return;
        startupDone = true;
        //? if <26.3 {
        /*Minecraft mc = Minecraft.getInstance();
        if (ExtrasConfig.fullScreen.get() == FullScreenMode.BORDERLESS && mc.getWindow().isFullscreen()) {
            ((WindowAccessor) (Object) mc.getWindow()).sodium_extras$setDirty(true);
            mc.getWindow().changeFullscreenVideoMode();
        }
        *///?}
    }
}
