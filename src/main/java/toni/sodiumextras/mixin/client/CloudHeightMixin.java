package toni.sodiumextras.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Stats;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cloud height: moves the clouds of dimensions that have them at the vanilla height. */
@Mixin(net.minecraft.client.renderer.DimensionSpecialEffects.class)
public abstract class CloudHeightMixin {
    @Shadow @Final private float cloudLevel;

    @Inject(method = "getCloudHeight", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$cloudHeight(CallbackInfoReturnable<Float> cir) {
        int configured = ExtrasConfig.cloudsHeight.get();
        if (configured != ExtrasConfig.VANILLA_CLOUDS && this.cloudLevel == ExtrasConfig.VANILLA_CLOUDS) {
            Stats.count("cloud_height");
            cir.setReturnValue((float) configured);
        }
    }
}
