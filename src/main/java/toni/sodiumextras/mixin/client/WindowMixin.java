package toni.sodiumextras.mixin.client;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
//? if <26.3 {
/*import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Fullscreen;
import toni.sodiumextras.feature.Stats;
*///?}

/**
 * Borderless fullscreen before 26.3 (26.3 has its own): when Minecraft puts the window on a monitor and the mode is
 * "borderless", the window gets the monitor's position and size instead and stays a normal window.
 *
 * Another mod may redirect the same calls (MetalUpscaler does), and only one redirect of a call can apply: the lower
 * priority and {@code require = 0} let theirs win, and borderless is then ordinary fullscreen.
 */
@Mixin(value = Window.class, priority = 900)
public abstract class WindowMixin {
    //? if <26.3 {
    /*@Redirect(method = "setMode", require = 0, at = @At(value = "INVOKE", remap = false, target = "Lorg/lwjgl/glfw/GLFW;glfwSetWindowMonitor(JJIIIII)V"))
    private void sodium_extras$setWindowMonitor(long window, long monitor, int x, int y, int width, int height, int refreshRate) {
        if (monitor != 0L && ExtrasConfig.fullScreen.get() == ExtrasConfig.FullScreenMode.BORDERLESS) {
            // no title bar or frame: with them the window manager pushes the window up and over the next monitor
            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
            GLFW.glfwSetWindowSizeLimits(window, 0, 0, width, height);
            GLFW.glfwSetWindowMonitor(window, 0L, x, y, width, height, GLFW.GLFW_DONT_CARE);
            GLFW.glfwSetWindowPos(window, x, y);
            Fullscreen.borderlessActive = true;
            Stats.count("borderless");
        } else {
            if (Fullscreen.borderlessActive) {
                GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
                GLFW.glfwSetWindowSizeLimits(window, GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE);
            }
            Fullscreen.borderlessActive = false;
            GLFW.glfwSetWindowMonitor(window, monitor, x, y, width, height, refreshRate);
        }
    }

    // Minecraft asks "was the window fullscreen?" to decide whether to remember the windowed position: a borderless
    // window counts as fullscreen.
    @Redirect(method = "setMode", require = 0, at = @At(value = "INVOKE", remap = false, target = "Lorg/lwjgl/glfw/GLFW;glfwGetWindowMonitor(J)J"))
    private long sodium_extras$getWindowMonitor(long window) {
        return Fullscreen.borderlessActive ? 1L : GLFW.glfwGetWindowMonitor(window);
    }
    *///?}
}
