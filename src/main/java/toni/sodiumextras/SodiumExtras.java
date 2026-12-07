package toni.sodiumextras;

import toni.sodiumextras.platform.Platform;
import toni.sodiumextras.playtest.PlaytestBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class SodiumExtras {
    public static final String MOD_ID = "sodium_extras";
    public static final String NAME = "Sodium Extras";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private SodiumExtras() {
    }

    public static net.minecraft.resources.Identifier id(String path) {
        //? if >=1.21 {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, path);
        //?} else {
        /*return new net.minecraft.resources.Identifier(MOD_ID, path);
        *///?}
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
