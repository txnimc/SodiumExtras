package toni.sodiumextras.mixin.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Shadow;
import toni.sodiumextras.feature.Culling;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityCullingMixin {
    @Shadow public net.minecraft.client.Camera camera;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(BlockEntity blockEntity, float partialTick, com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource buffers, CallbackInfo ci) {
        if (this.camera != null && Culling.cullBlockEntity(blockEntity, this.camera.getPosition())) ci.cancel();
    }
}
