package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.config.LegacyConfig119;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenBackgroundMixin119 {
    @Inject(
            method = "renderBackground(Lnet/minecraft/client/util/math/MatrixStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void chaos$hideInventoryBackgroundTint(MatrixStack matrices, CallbackInfo callbackInfo) {
        Screen screen = (Screen) (Object) this;
        if (LegacyConfig119.isInventoryMovementHideBackgroundTint()
                && LegacyConfig119.isInventoryMovementAllowedOn(screen)) {
            callbackInfo.cancel();
        }
    }
}
