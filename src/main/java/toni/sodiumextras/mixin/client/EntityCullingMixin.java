package toni.sodiumextras.mixin.client;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumextras.feature.Culling;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityCullingMixin {
    //? if >=26.3 {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(Entity entity, Frustum frustum, double cameraX, double cameraY, double cameraZ, float partialTick, CallbackInfoReturnable<Boolean> cir) {
        if (Culling.cullEntity(entity, cameraX, cameraY, cameraZ)) cir.setReturnValue(false);
    }
    //?} else {
    /*@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(Entity entity, Frustum frustum, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Boolean> cir) {
        if (Culling.cullEntity(entity, cameraX, cameraY, cameraZ)) cir.setReturnValue(false);
    }
    *///?}
}
