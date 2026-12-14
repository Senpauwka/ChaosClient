package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.modules.Freecam119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityLookMixin119 {
    @Inject(method = "changeLookDirection(DD)V", at = @At("HEAD"), cancellable = true)
    private void chaos$redirectLookToFreecam(double deltaX, double deltaY, CallbackInfo callbackInfo) {
        if ((Object) this == MinecraftClient.getInstance().player && Freecam119.isActive()) {
            Freecam119.applyMouseLook(deltaX, deltaY);
            callbackInfo.cancel();
        }
    }
}
