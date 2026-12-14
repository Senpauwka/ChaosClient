package dev.chaosclient.v264.mixin;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.modules.Freecam264;
import dev.chaosclient.v264.modules.InvMove264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin264 {
    @Shadow @Final private Options options;
    @Unique private static Screen chaos$lastScreen;
    @Unique private static boolean chaos$sneakingWhenOpened;

    @Inject(method = "tick", at = @At("TAIL"))
    private void chaos$applyInventoryMovement(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        ClientInput input = (ClientInput) (Object) this;
        Screen screen = client.gui.screen();

        if (Freecam264.isActive()) {
            chaos$clear(input);
            chaos$lastScreen = null;
            return;
        }
        if (screen == null) {
            chaos$lastScreen = null;
            return;
        }

        InvMove264 module = (InvMove264) ChaosClient264.MODULES.get("InvMove");
        boolean supported = module != null && module.isEnabled()
                && client.player != null && client.level != null
                && screen instanceof AbstractContainerScreen<?>
                && (screen.getClass().getPackageName().startsWith("net.minecraft.client.gui.screens.inventory")
                    || ClientConfig264.invMoveAllowModdedScreens())
                && !screen.isPauseScreen();
        boolean textFocused = ClientConfig264.invMoveTextFieldGuard()
                && screen.getFocused() instanceof EditBox editBox && editBox.isFocused();

        if (!supported || textFocused) {
            chaos$clear(input);
            chaos$lastScreen = null;
            return;
        }

        if (screen != chaos$lastScreen) {
            chaos$lastScreen = screen;
            chaos$sneakingWhenOpened = client.player.isShiftKeyDown();
        }

        boolean forward = options.keyUp.isDown();
        boolean backward = options.keyDown.isDown();
        boolean left = options.keyLeft.isDown();
        boolean right = options.keyRight.isDown();
        boolean jump = options.keyJump.isDown();
        boolean sprint = options.keySprint.isDown();
        boolean sneak = ClientConfig264.invMoveSneakMode() == ClientConfig264.SneakMode.MAINTAIN
                && chaos$sneakingWhenOpened;

        input.keyPresses = new Input(forward, backward, left, right, jump, sneak, sprint);
        float forwardAxis = axis(forward, backward);
        float sidewaysAxis = axis(right, left);
        Vec2 movement = new Vec2(sidewaysAxis, forwardAxis);
        if (movement.lengthSquared() > 1.0F) movement = movement.normalized();
        ((InputAccessor264) input).chaos$setMoveVector(movement);
    }

    @Unique
    private static void chaos$clear(ClientInput input) {
        input.keyPresses = Input.EMPTY;
        ((InputAccessor264) input).chaos$setMoveVector(Vec2.ZERO);
    }

    @Unique
    private static float axis(boolean positive, boolean negative) {
        return positive == negative ? 0.0F : positive ? 1.0F : -1.0F;
    }
}
