package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.config.LegacyConfig119;
import dev.chaosclient.legacy.modules.Freecam119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin119 {
    @Shadow @Final private GameOptions settings;

    @Unique
    private static Screen chaos$lastScreen;
    @Unique
    private static boolean chaos$sneakingWhenScreenOpened;

    @Inject(method = "tick", at = @At("TAIL"))
    private void chaos$allowMovementInContainers(boolean slowDown, float slowDownFactor,
                                                  CallbackInfo callbackInfo) {
        Input input = (Input) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();

        if (Freecam119.isActive()) {
            input.pressingForward = false;
            input.pressingBack = false;
            input.pressingLeft = false;
            input.pressingRight = false;
            input.jumping = false;
            input.sneaking = false;
            input.movementForward = 0.0F;
            input.movementSideways = 0.0F;
            chaos$lastScreen = null;
            return;
        }

        Screen screen = client.currentScreen;
        if (screen == null) {
            chaos$lastScreen = null;
            return;
        }

        boolean playerReady = client.player != null && client.world != null;
        boolean screenAllowed = playerReady
                && LegacyConfig119.isInventoryMovementEnabled()
                && LegacyConfig119.isInventoryMovementAllowedOn(screen);
        boolean textFieldFocused = LegacyConfig119.isInventoryMovementTextFieldDisablesMovement()
                && screen.getFocused() instanceof TextFieldWidget;
        if (!screenAllowed || textFieldFocused) {
            chaos$clearMovement(input);
            chaos$lastScreen = null;
            return;
        }

        if (screen != chaos$lastScreen) {
            chaos$lastScreen = screen;
            // Capture the player's state at the moment this screen becomes active.
            // We never forward a live Shift press into the inventory UI.
            chaos$sneakingWhenScreenOpened = client.player.isSneaking();
        }

        input.pressingForward = settings.forwardKey.isPressed();
        input.pressingBack = settings.backKey.isPressed();
        input.pressingLeft = settings.leftKey.isPressed();
        input.pressingRight = settings.rightKey.isPressed();
        input.jumping = settings.jumpKey.isPressed();

        input.movementForward = axis(input.pressingForward, input.pressingBack);
        input.movementSideways = axis(input.pressingLeft, input.pressingRight);
        if (slowDown) {
            input.movementForward *= slowDownFactor;
            input.movementSideways *= slowDownFactor;
        }

        input.sneaking = LegacyConfig119.getInventoryMovementSneakMode()
                == LegacyConfig119.SneakMode.MAINTAIN && chaos$sneakingWhenScreenOpened;
    }

    @Unique
    private static void chaos$clearMovement(Input input) {
        input.pressingForward = false;
        input.pressingBack = false;
        input.pressingLeft = false;
        input.pressingRight = false;
        input.jumping = false;
        input.sneaking = false;
        input.movementForward = 0.0F;
        input.movementSideways = 0.0F;
    }

    private static float axis(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 1.0F : -1.0F;
    }
}
