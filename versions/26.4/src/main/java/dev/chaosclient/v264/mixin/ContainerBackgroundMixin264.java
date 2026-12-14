package dev.chaosclient.v264.mixin;

import dev.chaosclient.v264.config.ClientConfig264;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ContainerBackgroundMixin264 {
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void chaos$hideContainerBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                float delta, CallbackInfo ci) {
        if (ClientConfig264.invMoveHideBackgroundTint()
                && (Object) this instanceof AbstractContainerScreen<?>) {
            ci.cancel();
        }
    }
}
