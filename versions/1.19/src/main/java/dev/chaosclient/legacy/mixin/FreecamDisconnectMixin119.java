package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.Freecam119;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
public abstract class FreecamDisconnectMixin119 {
    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void chaos$restoreCameraBeforeDisconnect(CallbackInfo callbackInfo) {
        Freecam119.stopForDisconnect();
    }
}
