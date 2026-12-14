package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.Freecam119;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class FreecamInteractionMixin119 {
    @Inject(method = "attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockMining(BlockPos pos, Direction direction,
                                   CallbackInfoReturnable<Boolean> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockMiningProgress(BlockPos pos, Direction direction,
                                           CallbackInfoReturnable<Boolean> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "breakBlock(Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD"), cancellable = true)
    private void chaos$finishBlockMining(BlockPos pos,
                                         CallbackInfoReturnable<Boolean> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockEntityAttack(PlayerEntity player, Entity target, CallbackInfo callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.cancel();
    }

    @Inject(method = "interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockPlacement(ClientPlayerEntity player, Hand hand, BlockHitResult hit,
                                      CallbackInfoReturnable<ActionResult> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(ActionResult.FAIL);
    }

    @Inject(method = "interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockEntityInteraction(PlayerEntity player, Entity target, Hand hand,
                                              CallbackInfoReturnable<ActionResult> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(ActionResult.FAIL);
    }

    @Inject(method = "interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockEntityInteractionAtLocation(PlayerEntity player, Entity target,
                                                         EntityHitResult hit, Hand hand,
                                                         CallbackInfoReturnable<ActionResult> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(ActionResult.FAIL);
    }

    @Inject(method = "interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void chaos$blockItemUse(PlayerEntity player, Hand hand,
                                    CallbackInfoReturnable<ActionResult> callbackInfo) {
        if (Freecam119.isActive()) callbackInfo.setReturnValue(ActionResult.FAIL);
    }
}
