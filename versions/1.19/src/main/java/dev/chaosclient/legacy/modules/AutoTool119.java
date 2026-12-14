package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.core.LegacyModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.hit.BlockHitResult;

public final class AutoTool119 extends LegacyModule {
    private int previousSlot = -1;
    private int automaticSlot = -1;

    public AutoTool119() {
        super("AutoTool", "Select the fastest suitable hotbar tool while mining");
    }

    @Override
    public void onTick(MinecraftClient client, LegacyModuleManager manager) {
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || client.player.isSpectator()
                || !client.options.attackKey.isPressed()
                || !(client.crosshairTarget instanceof BlockHitResult hit)) {
            restorePreviousSlot(client);
            return;
        }

        var player = client.player;
        var state = client.world.getBlockState(hit.getBlockPos());
        int bestSlot = -1;
        float bestSpeed = 1.0F;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().main.get(slot);
            if (stack.isEmpty() || !stack.isSuitableFor(state)) {
                continue;
            }

            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (bestSlot < 0) {
            restorePreviousSlot(client);
            return;
        }

        int selectedSlot = player.getInventory().selectedSlot;
        if (automaticSlot >= 0 && selectedSlot != automaticSlot) {
            // The player changed the hotbar manually: do not later undo that choice.
            previousSlot = -1;
            automaticSlot = -1;
        }

        if (bestSlot == selectedSlot) {
            return;
        }

        if (previousSlot < 0) {
            previousSlot = selectedSlot;
        }

        selectSlot(client, bestSlot);
        automaticSlot = bestSlot;
    }

    private void selectSlot(MinecraftClient client, int slot) {
        if (client.player == null) {
            return;
        }
        client.player.getInventory().selectedSlot = slot;
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private void restorePreviousSlot(MinecraftClient client) {
        if (previousSlot < 0) {
            automaticSlot = -1;
            return;
        }

        if (client.player != null
                && client.player.getInventory().selectedSlot == automaticSlot) {
            selectSlot(client, previousSlot);
        }

        previousSlot = -1;
        automaticSlot = -1;
    }

    @Override
    public void onDisable(MinecraftClient client) {
        restorePreviousSlot(client);
    }
}
