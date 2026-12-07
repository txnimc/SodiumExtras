package toni.sodiumextras.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Stats;
//? if >=26.1 {
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//?} else {
/*import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/** Cloud height: moves the clouds of dimensions that have them at the vanilla height (192). */
//? if >=26.1 {
@Mixin(net.minecraft.client.renderer.CloudRenderer.class)
//?} else {
/*@Mixin(net.minecraft.client.renderer.DimensionSpecialEffects.class)
*///?}
public abstract class CloudHeightMixin {
    //? if >=26.3 {
    @ModifyVariable(method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //?}
    //? if >=26.1 <26.3 {
    /*@ModifyVariable(method = "render(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    *///?}
    //? if >=26.1 {
    private float sodium_extras$cloudHeight(float height) {
        int configured = ExtrasConfig.cloudsHeight.get();
        if (configured == 192 || height < 192f || height >= 193f) return height;
        Stats.count("cloud_height");
        return configured + (height - 192f);
    }
    //?} else {
    /*@Shadow @Final private float cloudLevel;

    @Inject(method = "getCloudHeight", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$cloudHeight(CallbackInfoReturnable<Float> cir) {
        int configured = ExtrasConfig.cloudsHeight.get();
        if (configured != 192 && this.cloudLevel == 192.0F) {
            Stats.count("cloud_height");
            cir.setReturnValue((float) configured);
        }
    }
    *///?}
}
