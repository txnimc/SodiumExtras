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
    //? if >=26.1 {
    @Shadow private net.minecraft.world.phys.Vec3 cameraPos;

    // NeoForge's Sodium does not always hand the dispatcher its camera position: ask the game for it then
    private net.minecraft.world.phys.Vec3 sodium_extras$camera() {
        if (this.cameraPos != null) return this.cameraPos;
        var renderer = net.minecraft.client.Minecraft.getInstance().gameRenderer;
        return renderer.mainCamera().position();
    }
    //?} else {
    /*@Shadow public net.minecraft.client.Camera camera;
    *///?}

    //? if >=26.3 {
    @Inject(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(BlockEntity blockEntity, float partialTick, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breaking, boolean flag, CallbackInfoReturnable<net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> cir) {
        if (Culling.cullBlockEntity(blockEntity, sodium_extras$camera())) cir.setReturnValue(null);
    }
    //?}
    //? if neoforge && >=26.3 {
    /*@Inject(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;ZLnet/minecraft/client/renderer/culling/Frustum;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCullingFrustum(BlockEntity blockEntity, float partialTick, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breaking, boolean flag, net.minecraft.client.renderer.culling.Frustum frustum, CallbackInfoReturnable<net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> cir) {
        if (Culling.cullBlockEntity(blockEntity, sodium_extras$camera())) cir.setReturnValue(null);
    }
    *///?}
    //? if >=26.1 <26.3 {
    /*@Inject(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(BlockEntity blockEntity, float partialTick, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breaking, CallbackInfoReturnable<net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> cir) {
        if (Culling.cullBlockEntity(blockEntity, sodium_extras$camera())) cir.setReturnValue(null);
    }
    *///?}
    //? if neoforge && >=26.1 <26.3 {
    /*@Inject(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Lnet/minecraft/client/renderer/culling/Frustum;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCullingFrustum(BlockEntity blockEntity, float partialTick, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breaking, net.minecraft.client.renderer.culling.Frustum frustum, CallbackInfoReturnable<net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> cir) {
        if (Culling.cullBlockEntity(blockEntity, sodium_extras$camera())) cir.setReturnValue(null);
    }
    *///?}
    //? if <26.1 {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void sodium_extras$distanceCulling(BlockEntity blockEntity, float partialTick, com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource buffers, CallbackInfo ci) {
        if (this.camera != null && Culling.cullBlockEntity(blockEntity, this.camera.getPosition())) ci.cancel();
    }
    *///?}
}
