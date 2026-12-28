package toni.sodiumextras.feature;

import java.util.ArrayDeque;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import toni.sodiumextras.legacy.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import toni.sodiumextras.ExtrasConfig;

/** The FPS counter in a corner of the screen: FPS, lowest and average of the last frames, GPU and memory use. */
public final class FpsHud {
    private static final int HISTORY = 60;
    private static final ArrayDeque<Integer> FPS_HISTORY = new ArrayDeque<>();
    private static final int[] AVERAGE = new int[14];
    private static int averageUsed;
    private static int lastAverageFps = -1;
    private static int average = -1;

    private FpsHud() {
    }

    private static String label(String key, String fallback) {
        return toni.sodiumextras.legacy.LegacyText.translatable("sodium.extras.options.displayfps." + key, fallback).getString();
    }

    private static ChatFormatting colorByLow(int fps) {
        return fps < 9 ? ChatFormatting.DARK_RED : fps < 16 ? ChatFormatting.RED : fps < 30 ? ChatFormatting.GOLD : ChatFormatting.RESET;
    }

    private static ChatFormatting colorByPercent(int usage) {
        return usage >= 100 ? ChatFormatting.DARK_RED : usage >= 90 ? ChatFormatting.RED : usage >= 75 ? ChatFormatting.GOLD : ChatFormatting.RESET;
    }

    private static String fix(int value) {
        return value == -1 ? "--" : Integer.toString(value);
    }

    private static int minimum() {
        if (FPS_HISTORY.isEmpty()) return -1;
        int min = Integer.MAX_VALUE;
        long sum = 0;
        for (int fps : FPS_HISTORY) {
            min = Math.min(min, fps);
            sum += fps;
        }
        // until the history is full the average stands in, as in the 1.x releases
        return FPS_HISTORY.size() + 1 < HISTORY ? (int) (sum / FPS_HISTORY.size()) : min;
    }

    /** The text of the counter, or null when it is off. */
    public static String text(Minecraft mc) {
        var mode = ExtrasConfig.fpsDisplayMode.get();
        var system = ExtrasConfig.fpsDisplaySystemMode.get();
        if (mode.off() && system.off()) return null;

        int fps = toni.sodiumextras.mixin.client.MinecraftAccessor.sodium_extras$fps();
        FPS_HISTORY.addLast(fps);
        if (FPS_HISTORY.size() > HISTORY) FPS_HISTORY.removeFirst();

        StringBuilder fpsPart = new StringBuilder();
        if (mode == ExtrasConfig.FPSDisplayMode.SIMPLE) {
            fpsPart.append(colorByLow(fps)).append(fix(fps)).append(' ').append(label("fps", "FPS")).append(ChatFormatting.RESET);
        } else if (mode == ExtrasConfig.FPSDisplayMode.ADVANCED) {
            if (fps != lastAverageFps) {
                if (averageUsed == AVERAGE.length) averageUsed = 0;
                AVERAGE[averageUsed++] = lastAverageFps = fps;
                int sum = 0;
                for (int i = 0; i < averageUsed; i++) sum += AVERAGE[i];
                average = sum / averageUsed;
            }
            int min = minimum();
            fpsPart.append(colorByLow(fps)).append(fix(fps)).append(ChatFormatting.RESET)
                .append(" | ").append(colorByLow(min)).append(label("min", "MIN")).append(' ').append(fix(min)).append(ChatFormatting.RESET)
                .append(" | ").append(colorByLow(average)).append(label("avg", "AVG")).append(' ').append(fix(average)).append(ChatFormatting.RESET);
        }

        StringBuilder systemPart = new StringBuilder();
        //? if >=1.19 {
        if (system.gpu()) {
            int value = (int) mc.getGpuUtilization();
            int gpu = value > 0 ? Math.min(value, 100) : -1;
            systemPart.append(colorByPercent(gpu)).append(label("gpu", "GPU")).append(' ').append(fix(gpu)).append('%').append(ChatFormatting.RESET);
        }
        //?}
        if (system.ram()) {
            Runtime runtime = Runtime.getRuntime();
            int mem = (int) ((runtime.totalMemory() - runtime.freeMemory()) * 100 / runtime.maxMemory());
            if (systemPart.length() > 0) systemPart.append(" | ");
            systemPart.append(colorByPercent(mem)).append(label("mem", "MEM")).append(' ').append(fix(mem)).append('%').append(ChatFormatting.RESET);
        }
        if (fpsPart.length() > 0 && systemPart.length() > 0) fpsPart.append(" - ");
        fpsPart.append(systemPart);
        // before 1.19 the game does not measure GPU use, so "GPU" alone shows nothing
        return fpsPart.length() == 0 ? null : fpsPart.toString();
    }

    private static boolean debugScreenOpen(Minecraft mc) {
        return mc.options.renderDebug;
    }

    /** Called at the end of the HUD (GuiMixin). */
    public static void render(Minecraft mc, GuiGraphicsExtractor graphics) {
        if (mc.font == null || debugScreenOpen(mc)) return;
        if (mc.options.hideGui) return;
        String text = text(mc);
        if (text == null) return;

        //? if >=1.19 {
        int scale = mc.options.guiScale().get();
        //?} else {
        /*int scale = mc.options.guiScale;
        *///?}
        int marginSetting = ExtrasConfig.fpsDisplayMargin.get();
        float margin = scale > 0 ? marginSetting / (float) scale : marginSetting;
        int width = mc.font.width(text);
        float maxX = graphics.guiWidth() - width;
        int x = (int) switch (ExtrasConfig.fpsDisplayGravity.get()) {
            case LEFT -> margin;
            case CENTER -> maxX / 2;
            case RIGHT -> maxX - margin;
        };
        int y = (int) margin;

        if (ExtrasConfig.fpsDisplayShadow.get()) {
            graphics.fill(x - 2, y - 2, x + width + 2, y + mc.font.lineHeight + 1, 0x90505050);
        }
        graphics.drawString(mc.font, text, x, y, 0xFFFFFFFF, true);
        Stats.lastHudText = ChatFormatting.stripFormatting(text);
        Stats.count("hud");
    }
}
