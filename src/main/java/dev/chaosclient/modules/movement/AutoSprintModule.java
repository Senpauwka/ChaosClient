package dev.chaosclient.modules.movement;

import net.minecraft.client.Minecraft;

public final class AutoSprintModule {
    private static boolean enabled;

    private AutoSprintModule() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static void tick(Minecraft client) {
        if (!enabled || client.player == null || client.player.input == null) {
            return;
        }

        if (client.player.input.hasForwardImpulse() && !client.player.isShiftKeyDown()) {
            client.player.setSprinting(true);
        }
    }
}
