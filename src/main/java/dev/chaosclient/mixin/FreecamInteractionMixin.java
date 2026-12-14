package dev.chaosclient.mixin;

import dev.chaosclient.modules.player.FreecamModule;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class FreecamInteractionMixin {
    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void chaos$blockStartMining(BlockPos position, Direction direction,
                                        CallbackInfoReturnable<Boolean> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void chaos$blockContinueMining(BlockPos position, Direction direction,
                                           CallbackInfoReturnable<Boolean> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void chaos$blockDestroy(BlockPos position,
                                    CallbackInfoReturnable<Boolean> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(false);
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void chaos$blockUseOnBlock(LocalPlayer player, InteractionHand hand,
                                       BlockHitResult hit,
                                       CallbackInfoReturnable<InteractionResult> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void chaos$blockUseItem(Player player, InteractionHand hand,
                                    CallbackInfoReturnable<InteractionResult> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void chaos$blockAttack(Player player, Entity target, CallbackInfo callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.cancel();
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void chaos$blockEntityInteraction(Player player, Entity target,
                                              EntityHitResult hit, InteractionHand hand,
                                              CallbackInfoReturnable<InteractionResult> callbackInfo) {
        if (FreecamModule.isActive()) callbackInfo.setReturnValue(InteractionResult.PASS);
    }
}
