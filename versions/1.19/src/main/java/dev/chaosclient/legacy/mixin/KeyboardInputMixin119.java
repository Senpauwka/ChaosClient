package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.config.LegacyConfig119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin119 {
    @Shadow @Final private GameOptions settings;

    @Inject(method = "tick", at = @At("TAIL"))
    private void chaos$allowMovementInContainers(boolean slowDown, float slowDownFactor,
                                                  CallbackInfo callbackInfo) {
        MinecraftClient client = MinecraftClient.getInstance();
        Screen screen = client.currentScreen;

        if (!LegacyConfig119.isInventoryMovementEnabled()
                || client.player == null
                || client.world == null
                || !(screen instanceof HandledScreen<?>)
                || screen.shouldPause()
                || screen.getFocused() instanceof TextFieldWidget) {
            return;
        }

        Input input = (Input) (Object) this;
        input.pressingForward = settings.forwardKey.isPressed();
        input.pressingBack = settings.backKey.isPressed();
        input.pressingLeft = settings.leftKey.isPressed();
        input.pressingRight = settings.rightKey.isPressed();
        input.jumping = settings.jumpKey.isPressed();

        // Rebuild movement axes after vanilla has zeroed input for an open screen.
        input.movementForward = axis(input.pressingForward, input.pressingBack);
        input.movementSideways = axis(input.pressingLeft, input.pressingRight);
        if (slowDown) {
            input.movementForward *= slowDownFactor;
            input.movementSideways *= slowDownFactor;
        }

        // Sneak is intentionally not forwarded: Shift-clicking must remain safe by default.
        input.sneaking = false;
    }

    private static float axis(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 1.0F : -1.0F;
    }
}
