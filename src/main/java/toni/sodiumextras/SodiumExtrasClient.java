package toni.sodiumextras;

import toni.sodiumextras.platform.Platform;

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

        SodiumExtras.LOG.info("{} client ready", SodiumExtras.NAME);
    }
}
