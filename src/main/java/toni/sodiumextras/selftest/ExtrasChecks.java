package toni.sodiumextras.selftest;

import net.minecraft.client.Minecraft;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.SodiumExtras;
import toni.sodiumextras.feature.Fullscreen;
import toni.sodiumextras.feature.Stats;
import toni.sodiumextras.playtest.PlaytestChecks;

/** Playtest checks (dev/playtest/client/extras.txt): settings and what each tweak did, read from inside the game. */
public final class ExtrasChecks {
    private ExtrasChecks() {
    }

    public static void register() {
        // java set quality.fog false  -> change a setting like the settings page does (the path is table.key of the config file)
        PlaytestChecks.registerWithArgument("set", arg -> {
            String[] parts = arg.trim().split("\\s+", 2);
            if (parts.length < 2 || !ExtrasConfig.setFromText(parts[0], parts[1])) return PlaytestChecks.result(false, "no setting " + arg);
            ExtrasConfig.save();
            return PlaytestChecks.result(true, ExtrasConfig.describe(ExtrasConfig.find(parts[0])));
        });

        // java config_is quality.fog=false
        PlaytestChecks.registerWithArgument("config_is", arg -> {
            String[] parts = arg.trim().split("=", 2);
            var value = ExtrasConfig.find(parts[0]);
            if (value == null || parts.length < 2) return PlaytestChecks.result(false, "no setting " + arg);
            String state = ExtrasConfig.describe(value);
            return PlaytestChecks.result(state.equalsIgnoreCase(arg.trim()), state);
        });

        // java reset_counts, then java counted fog / java not_counted fog  -> a tweak did (not) do something since the reset
        PlaytestChecks.register("reset_counts", () -> {
            Stats.reset();
            return PlaytestChecks.result(true, "counts reset");
        });
        PlaytestChecks.registerWithArgument("counted", arg -> PlaytestChecks.result(Stats.get(arg.trim()) > 0, arg.trim() + " " + Stats.get(arg.trim())));
        PlaytestChecks.registerWithArgument("not_counted", arg -> PlaytestChecks.result(Stats.get(arg.trim()) == 0, arg.trim() + " " + Stats.get(arg.trim())));

        // java hud_has FPS  -> the FPS counter's last text contains this
        PlaytestChecks.registerWithArgument("hud_has", arg -> PlaytestChecks.result(Stats.lastHudText.contains(arg.trim()), "counter: " + Stats.lastHudText));

        // java fullscreen_is WINDOWED
        PlaytestChecks.registerWithArgument("fullscreen_is", arg -> PlaytestChecks.result(Fullscreen.current().name().equalsIgnoreCase(arg.trim()),
            "mode " + Fullscreen.current() + ", vanilla fullscreen " + Minecraft.getInstance().options.fullscreen().get()));

        // java config_file  -> the settings file was written with the tables of the 1.x releases
        PlaytestChecks.register("config_file", () -> {
            try {
                var file = toni.sodiumextras.platform.Platform.get().configDir().resolve(ExtrasConfig.FILE_NAME);
                String text = java.nio.file.Files.readString(file);
                boolean ok = text.contains("[embeddiumextras.general]") && text.contains("[embeddiumextras.performance.distanceCulling.entities]") && text.contains("fpsDisplay = ");
                return PlaytestChecks.result(ok, file.getFileName() + ", " + text.length() + " characters");
            } catch (java.io.IOException e) {
                return PlaytestChecks.result(false, e.toString());
            }
        });

        // java options_page  -> the settings pages were handed to Sodium Options API
        PlaytestChecks.register("options_page", () -> {
            try {
                var collected = (java.util.List<?>) Class.forName("toni.sodiumoptionsapi.api.options.SodiumOptions").getMethod("collect").invoke(null);
                for (Object mod : collected) {
                    if (SodiumExtras.MOD_ID.equals(mod.getClass().getMethod("modId").invoke(mod))) {
                        int pages = ((java.util.List<?>) mod.getClass().getMethod("pages").invoke(mod)).size();
                        return PlaytestChecks.result(pages == 4, pages + " pages registered with Sodium Options API");
                    }
                }
                return PlaytestChecks.result(false, "not among the " + collected.size() + " registered mods");
            } catch (ReflectiveOperationException | LinkageError e) {
                return PlaytestChecks.result(false, e.toString());
            }
        });
    }
}
