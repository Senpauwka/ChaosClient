package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.Freecam119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class FreecamPlayerMixin119 {
    @Inject(method = "tickMovement()V", at = @At("HEAD"), cancellable = true)
    private void chaos$freezeLocalPlayer(CallbackInfo callbackInfo) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (player == MinecraftClient.getInstance().player && Freecam119.isActive()) {
            player.setVelocity(Vec3d.ZERO);
            callbackInfo.cancel();
        }
    }

    @Inject(method = "sendMovementPackets()V", at = @At("HEAD"), cancellable = true)
    private void chaos$holdServerPosition(CallbackInfo callbackInfo) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (player == MinecraftClient.getInstance().player && Freecam119.isActive()) {
            callbackInfo.cancel();
        }
    }
}
