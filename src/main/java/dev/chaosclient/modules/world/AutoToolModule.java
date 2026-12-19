package dev.chaosclient.modules.world;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

public final class AutoToolModule extends ClientModule {
    private int previousSlot = -1;
    private int automaticSlot = -1;
    private boolean manualOverride;

    public AutoToolModule() {
        super(
                "AutoTool",
                "Automatically select the fastest correct hotbar tool while mining",
                ModuleCategory.WORLD
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null
                || client.screen != null || client.player.isSpectator()
                || !client.options.keyAttack.isDown()
                || !(client.hitResult instanceof BlockHitResult hit)) {
            restorePreviousSlot(client);
            return;
        }

        var player = client.player;
        var state = client.level.getBlockState(hit.getBlockPos());
        int bestSlot = findBestTool(player, state);

        if (bestSlot < 0) {
            restorePreviousSlot(client);
            return;
        }

        int selectedSlot = player.getInventory().getSelectedSlot();

        // A slot change away from our automatic choice is treated as manual input.
        // Never overwrite the player's deliberate hotbar selection when mining ends.
        if (automaticSlot >= 0 && selectedSlot != automaticSlot) {
            previousSlot = -1;
            automaticSlot = -1;
            manualOverride = true;
        }

        if (manualOverride || bestSlot == selectedSlot) {
            return;
        }

        if (previousSlot < 0) {
            previousSlot = selectedSlot;
        }

        selectSlot(client, bestSlot);
        automaticSlot = bestSlot;
    }

    private int findBestTool(net.minecraft.world.entity.player.Player player,
                             net.minecraft.world.level.block.state.BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0F;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || !stack.isCorrectToolForDrops(state)) {
                continue;
            }

            float speed = stack.getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        return bestSlot;
    }

    private void selectSlot(Minecraft client, int slot) {
        client.player.getInventory().setSelectedSlot(slot);
        if (client.getConnection() != null) {
            client.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
    }

    private void restorePreviousSlot(Minecraft client) {
        if (previousSlot < 0) {
            automaticSlot = -1;
            manualOverride = false;
            return;
        }

        if (client.player != null
                && client.player.getInventory().getSelectedSlot() == automaticSlot) {
            selectSlot(client, previousSlot);
        }

        previousSlot = -1;
        automaticSlot = -1;
        manualOverride = false;
    }

    @Override
    protected void onDisable() {
        restorePreviousSlot(Minecraft.getInstance());
    }
}
