package dev.chaosclient.mixin.client;

import dev.chaosclient.core.InventoryMovementState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void chaos$captureInventorySneak(Screen nextScreen, CallbackInfo ci) {
        InventoryMovementState.captureScreenChange((Minecraft) (Object) this, nextScreen);
    }
}
