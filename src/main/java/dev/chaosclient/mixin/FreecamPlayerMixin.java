package dev.chaosclient.mixin;

import dev.chaosclient.modules.player.FreecamModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class FreecamPlayerMixin {
    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void chaos$freezeLocalPlayerInput(CallbackInfo callbackInfo) {
        if (FreecamModule.isActive()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void chaos$freezeLocalPlayerMovement(MoverType movementType, Vec3 movement,
                                                 CallbackInfo callbackInfo) {
        if (FreecamModule.isActive()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
    private void chaos$blockPlayerMovementPackets(CallbackInfo callbackInfo) {
        if (FreecamModule.isActive()) {
            callbackInfo.cancel();
        }
    }
}
