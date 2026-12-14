package dev.chaosclient.v264.mixin;

import dev.chaosclient.v264.modules.Freecam264;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class FreecamPlayerMixin264 {
    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void chaos$freezeLocalPlayerInput(CallbackInfo callbackInfo) {
        if (Freecam264.isActive()) callbackInfo.cancel();
    }

    @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
    private void chaos$blockPlayerMovementPackets(CallbackInfo callbackInfo) {
        if (Freecam264.isActive()) callbackInfo.cancel();
    }
}
