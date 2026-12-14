package dev.chaosclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class InventoryMovementState {
    private static boolean sneakingWhenInventoryOpened;

    private InventoryMovementState() {}

    public static void captureScreenChange(Minecraft client, Screen nextScreen) {
        if (client.screen == null && nextScreen != null && client.player != null
                && client.player.input != null && client.player.input.keyPresses != null) {
            sneakingWhenInventoryOpened = client.player.input.keyPresses.shift();
        } else if (nextScreen == null) {
            sneakingWhenInventoryOpened = false;
        }
    }

    public static boolean wasSneakingWhenInventoryOpened() {
        return sneakingWhenInventoryOpened;
    }
}
