package dev.chaosclient.mixin;

import dev.chaosclient.modules.player.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class FreecamEntityTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void chaos$redirectCameraLook(double yaw, double pitch, CallbackInfo callbackInfo) {
        Minecraft client = Minecraft.getInstance();
        if ((Object) this == client.player && FreecamModule.isActive()) {
            Entity camera = FreecamModule.getCameraEntity();
            if (camera != null) {
                camera.turn(yaw, pitch);
            }
            callbackInfo.cancel();
        }
    }
}
