package toni.sodiumextras.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.feature.Fullscreen;

@Mixin(Minecraft.class)
public abstract class MinecraftExtrasMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void sodium_extras$firstTick(CallbackInfo ci) {
        Fullscreen.onFirstTick();
    }

    // Minecraft measures GPU use only while F3 is open or a profile is recorded: also while the FPS counter shows it.
    // Optional (require = 0): without it the counter shows "--".
    //? if >=26.1 {
    @Redirect(method = "renderFrame", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/util/profiling/metrics/profiling/MetricsRecorder;isRecording()Z"))
    //?} else {
    /*@Redirect(method = "runTick", require = 0, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/util/profiling/metrics/profiling/MetricsRecorder;isRecording()Z"))
    *///?}
    private boolean sodium_extras$measureGpu(MetricsRecorder recorder) {
        return recorder.isRecording() || (((Minecraft) (Object) this).level != null && ExtrasConfig.fpsDisplaySystemMode.get().gpu());
    }
}
