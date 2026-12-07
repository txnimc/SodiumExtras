package toni.sodiumextras;

import toni.sodiumextras.platform.Platform;
import toni.sodiumextras.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link SodiumExtras#init}. Never runs on a dedicated server. */
public final class SodiumExtrasClient {
    private SodiumExtrasClient() {
    }

    public static void init() {
        ExtrasConfig.load();

        // The settings pages, when Sodium Options API is there (reached by name: the mod is optional at run time).
        if (Platform.get().isModLoaded("sodium_options_api")) {
            try {
                Class.forName("toni.sodiumextras.compat.OptionsPage").getMethod("register").invoke(null);
            } catch (ReflectiveOperationException | LinkageError e) {
                SodiumExtras.LOG.warn("Could not add the settings pages to Sodium", e);
            }
        } else {
            SodiumExtras.LOG.info("Sodium Options API is not installed: settings are in config/{} only", ExtrasConfig.FILE_NAME);
        }

        // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). Registering is free; they only
        // run during a playtest. Add one for each feature you want checked from inside the game.
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        toni.sodiumextras.selftest.ExtrasChecks.register();
        SodiumExtras.LOG.info("{} client ready", SodiumExtras.NAME);
    }
}
