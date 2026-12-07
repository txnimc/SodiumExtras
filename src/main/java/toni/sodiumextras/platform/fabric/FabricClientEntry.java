package toni.sodiumextras.platform.fabric;

//? fabric {
import toni.sodiumextras.SodiumExtrasClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SodiumExtrasClient.init();
    }
}
//?}
