package dev.chaosclient.legacy.mixin;

import dev.chaosclient.legacy.config.LegacyConfig119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.InputUtil;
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

        long window = client.getWindow().getHandle();
        Input input = (Input) (Object) this;

        input.pressingForward = isDown(window, settings.forwardKey);
        input.pressingBack = isDown(window, settings.backKey);
        input.pressingLeft = isDown(window, settings.leftKey);
        input.pressingRight = isDown(window, settings.rightKey);
        input.jumping = isDown(window, settings.jumpKey);

        // Sneak is intentionally not forwarded: Shift-clicking must remain safe by default.
        input.sneaking = false;
    }

    private static boolean isDown(long window, net.minecraft.client.option.KeyBinding binding) {
        int code = binding.getBoundKey().getCode();
        return code >= 0 && InputUtil.isKeyPressed(window, code);
    }
}
