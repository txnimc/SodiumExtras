package toni.sodiumextras.playtest;

import net.minecraft.client.Minecraft;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.SodiumExtras;
import toni.sodiumextras.feature.Fullscreen;
import toni.sodiumextras.feature.Stats;

/** Playtest checks (dev/playtest/client/extras.txt): settings and what each tweak did, read from inside the game. */
public final class ExtrasChecks {
    private ExtrasChecks() {
    }

    public static void register() {
        // java set quality.fog false  -> change a setting like the settings page does (the path is table.key of the config file)
        ol1v3.comparator.api.Checks.registerWithArgument("set", arg -> {
            String[] parts = arg.trim().split("\\s+", 2);
            if (parts.length < 2 || !ExtrasConfig.setFromText(parts[0], parts[1])) return ol1v3.comparator.api.Checks.result(false, "no setting " + arg);
            ExtrasConfig.save();
            return ol1v3.comparator.api.Checks.result(true, ExtrasConfig.describe(ExtrasConfig.find(parts[0])));
        });

        // java config_is quality.fog=false
        ol1v3.comparator.api.Checks.registerWithArgument("config_is", arg -> {
            String[] parts = arg.trim().split("=", 2);
            var value = ExtrasConfig.find(parts[0]);
            if (value == null || parts.length < 2) return ol1v3.comparator.api.Checks.result(false, "no setting " + arg);
            String state = ExtrasConfig.describe(value);
            return ol1v3.comparator.api.Checks.result(state.equalsIgnoreCase(arg.trim()), state);
        });

        // java reset_counts, then java counted fog / java not_counted fog  -> a tweak did (not) do something since the reset
        ol1v3.comparator.api.Checks.register("reset_counts", () -> {
            Stats.reset();
            return ol1v3.comparator.api.Checks.result(true, "counts reset");
        });
        ol1v3.comparator.api.Checks.registerWithArgument("counted", arg -> ol1v3.comparator.api.Checks.result(Stats.get(arg.trim()) > 0, arg.trim() + " " + Stats.get(arg.trim())));
        ol1v3.comparator.api.Checks.registerWithArgument("not_counted", arg -> ol1v3.comparator.api.Checks.result(Stats.get(arg.trim()) == 0, arg.trim() + " " + Stats.get(arg.trim())));

        // java hud_has FPS  -> the FPS counter's last text contains this
        ol1v3.comparator.api.Checks.registerWithArgument("hud_has", arg -> ol1v3.comparator.api.Checks.result(Stats.lastHudText.contains(arg.trim()), "counter: " + Stats.lastHudText));

        // java fullscreen_is WINDOWED
        ol1v3.comparator.api.Checks.registerWithArgument("fullscreen_is", arg -> ol1v3.comparator.api.Checks.result(Fullscreen.current().name().equalsIgnoreCase(arg.trim()),
            "mode " + Fullscreen.current() + ", vanilla fullscreen " + Fullscreen.option(Minecraft.getInstance().options)));

        // java press_f11  -> F11 through the game's own key handling, as a real key press
        ol1v3.comparator.api.Checks.register("press_f11", () -> {
            Minecraft mc = Minecraft.getInstance();
            try {
                mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), 300, 0, 1, 0);
            } catch (Exception e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
            return ol1v3.comparator.api.Checks.result(true, "F11 pressed");
        });

        // java fullscreen_mode BORDERLESS  -> pick a mode like the settings page does
        ol1v3.comparator.api.Checks.registerWithArgument("fullscreen_mode", arg -> {
            Fullscreen.set(ExtrasConfig.FullScreenMode.valueOf(arg.trim().toUpperCase(java.util.Locale.ROOT)));
            return ol1v3.comparator.api.Checks.result(true, "mode " + Fullscreen.current());
        });

        // java window_is BORDERLESS  -> what the window really is now (not the setting)
        ol1v3.comparator.api.Checks.registerWithArgument("window_is", arg -> {
            Minecraft mc = Minecraft.getInstance();
            String now = Fullscreen.borderlessActive ? "BORDERLESS" : mc.getWindow().isFullscreen() ? "FULLSCREEN" : "WINDOWED";
            return ol1v3.comparator.api.Checks.result(now.equalsIgnoreCase(arg.trim()), "window " + now + ", setting " + Fullscreen.current());
        });

        // java pick_language de_de  -> choose it in the language screen and press Done; the answer is "Done" in that language
        ol1v3.comparator.api.Checks.registerWithArgument("pick_language", arg -> {
            try {
                return pickLanguage(arg.trim());
            } catch (ReflectiveOperationException e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });
        // java done_says Fertig
        ol1v3.comparator.api.Checks.registerWithArgument("done_says", arg -> {
            String done = net.minecraft.client.resources.language.I18n.get("gui.done");
            return ol1v3.comparator.api.Checks.result(done.equals(arg.trim()), done);
        });

        // java config_file  -> the settings file was written with the tables of the 1.x releases
        ol1v3.comparator.api.Checks.register("config_file", () -> {
            try {
                var file = toni.sodiumextras.platform.Platform.get().configDir().resolve(ExtrasConfig.FILE_NAME);
                String text = java.nio.file.Files.readString(file);
                boolean ok = text.contains("[embeddiumextras.general]") && text.contains("[embeddiumextras.performance.distanceCulling.entities]") && text.contains("fpsDisplay = ");
                return ol1v3.comparator.api.Checks.result(ok, file.getFileName() + ", " + text.length() + " characters");
            } catch (java.io.IOException e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });

        // java options_page  -> the settings pages were handed to Sodium Options API
        ol1v3.comparator.api.Checks.register("options_page", () -> {
            try {
                var collected = (java.util.List<?>) Class.forName("toni.sodiumoptionsapi.api.options.SodiumOptions").getMethod("collect").invoke(null);
                for (Object mod : collected) {
                    if (SodiumExtras.MOD_ID.equals(mod.getClass().getMethod("modId").invoke(mod))) {
                        int pages = ((java.util.List<?>) mod.getClass().getMethod("pages").invoke(mod)).size();
                        return ol1v3.comparator.api.Checks.result(pages == 4, pages + " pages registered with Sodium Options API");
                    }
                }
                return ol1v3.comparator.api.Checks.result(false, "not among the " + collected.size() + " registered mods");
            } catch (ReflectiveOperationException | LinkageError e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ol1v3.comparator.api.Checks.Result pickLanguage(String code) throws ReflectiveOperationException {
        Minecraft mc = Minecraft.getInstance();
        var screen = new net.minecraft.client.gui.screens.LanguageSelectScreen(null, mc.options, mc.getLanguageManager());
        mc.setScreen(screen);
        boolean picked = false;
        for (var field : screen.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if (!(field.get(screen) instanceof net.minecraft.client.gui.components.AbstractSelectionList list)) continue;
            for (Object entry : list.children()) {
                for (var inner : entry.getClass().getDeclaredFields()) {
                    inner.setAccessible(true);
                    if (inner.get(entry) instanceof net.minecraft.client.resources.language.LanguageInfo info && info.getCode().equals(code)) {
                        list.setSelected((net.minecraft.client.gui.components.AbstractSelectionList.Entry) entry);
                        picked = true;
                    }
                }
            }
        }
        if (!picked) return ol1v3.comparator.api.Checks.result(false, "no language " + code);
        String done = net.minecraft.client.resources.language.I18n.get("gui.done");
        for (Object child : screen.children()) {
            if (child instanceof net.minecraft.client.gui.components.Button button && button.getMessage().getString().equals(done)) {
                button.onPress();
                return ol1v3.comparator.api.Checks.result(true, "picked " + code);
            }
        }
        return ol1v3.comparator.api.Checks.result(false, "no Done button");
    }
}
