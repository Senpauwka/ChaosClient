package dev.chaosclient.modules.world;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;

public final class ScaffoldModule extends ClientModule {
    private static final int PLACE_DELAY_TICKS = 3;
    private static final Direction[] SUPPORT_ORDER = {
            Direction.DOWN, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST, Direction.UP
    };

    private int placeCooldown;

    public ScaffoldModule() {
        super(
                "Scaffold",
                "Automatically place blocks beneath you while moving",
                ModuleCategory.WORLD
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null
                || client.screen != null || client.player.isUsingItem()
                || client.options.keyUse.isDown()) {
            return;
        }

        if (placeCooldown > 0) {
            placeCooldown--;
            return;
        }

        var player = client.player;
        if (!player.input.hasForwardImpulse() || player.isShiftKeyDown()
                || player.getDeltaMovement().y > 0.08) {
            return;
        }

        BlockPos targetPos = BlockPos.containing(
                player.getX(),
                player.getY() - 0.08,
                player.getZ()
        );

        if (!client.level.getBlockState(targetPos).canBeReplaced()) {
            return;
        }

        int blockSlot = findBlockSlot(player.getInventory().getSelectedSlot(), player);
        if (blockSlot < 0) {
            return;
        }

        BlockHitResult placementHit = findPlacementHit(client, targetPos);
        if (placementHit == null) {
            return;
        }

        int previousSlot = player.getInventory().getSelectedSlot();
        try {
            player.getInventory().setSelectedSlot(blockSlot);
            client.getConnection().send(new ServerboundSetCarriedItemPacket(blockSlot));
            client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, placementHit);
            player.swing(InteractionHand.MAIN_HAND);
            placeCooldown = PLACE_DELAY_TICKS;
        } finally {
            player.getInventory().setSelectedSlot(previousSlot);
            if (previousSlot != blockSlot) {
                client.getConnection().send(new ServerboundSetCarriedItemPacket(previousSlot));
            }
        }
    }

    private int findBlockSlot(int selectedSlot, net.minecraft.world.entity.player.Player player) {
        if (isPlaceableBlock(player.getInventory().getItem(selectedSlot))) {
            return selectedSlot;
        }

        for (int slot = 0; slot < 9; slot++) {
            if (isPlaceableBlock(player.getInventory().getItem(slot))) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isPlaceableBlock(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    private BlockHitResult findPlacementHit(Minecraft client, BlockPos targetPos) {
        for (Direction direction : SUPPORT_ORDER) {
            BlockPos supportPos = targetPos.relative(direction);
            var supportState = client.level.getBlockState(supportPos);
            if (supportState.isAir() || !supportState.blocksMotion()) {
                continue;
            }

            Direction clickedFace = direction.getOpposite();
            Vec3 hitLocation = Vec3.atCenterOf(supportPos).add(
                    clickedFace.getStepX() * 0.5,
                    clickedFace.getStepY() * 0.5,
                    clickedFace.getStepZ() * 0.5
            );
            return new BlockHitResult(hitLocation, clickedFace, supportPos, false);
        }
        return null;
    }
}
