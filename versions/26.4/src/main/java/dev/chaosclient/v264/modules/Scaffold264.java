package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Scaffold264 extends ClientModule264 {
    private static final int DELAY_TICKS = 3;
    private static final Direction[] SEARCH_ORDER = {
            Direction.DOWN, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST, Direction.UP
    };

    private int cooldown;

    public Scaffold264() {
        super("Scaffold", "Place blocks in the block cell directly below your feet while moving",
                ModuleCategory264.WORLD);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (client.player == null || client.level == null || client.gameMode == null
                || client.getConnection() == null || client.gui.screen() != null
                || client.player.isSpectator() || client.player.isPassenger()
                || client.player.isUsingItem() || client.options.keyUse.isDown()) return;

        var player = client.player;
        if (!player.input.hasForwardImpulse() || player.isShiftKeyDown()
                || player.getDeltaMovement().y > 0.08D) return;

        int y = (int) Math.floor(player.getBoundingBox().minY) - 1;
        BlockPos horizontal = BlockPos.containing(player.getX(), 0.0D, player.getZ());
        BlockPos target = new BlockPos(horizontal.getX(), y, horizontal.getZ());
        if (!client.level.getBlockState(target).canBeReplaced()) return;

        int oldSlot = player.getInventory().getSelectedSlot();
        int blockSlot = findBlockSlot(player, oldSlot);
        if (blockSlot < 0) return;

        BlockHitResult hit = findSupportHit(client, target);
        if (hit == null) return;

        try {
            player.getInventory().setSelectedSlot(blockSlot);
            client.getConnection().send(new ServerboundSetCarriedItemPacket(blockSlot));
            var result = client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            if (result.consumesAction()) {
                player.swing(InteractionHand.MAIN_HAND,
                        player.getMainHandItem().getAttackAnimation(), false);
                cooldown = DELAY_TICKS;
            }
        } finally {
            player.getInventory().setSelectedSlot(oldSlot);
            if (oldSlot != blockSlot) {
                client.getConnection().send(new ServerboundSetCarriedItemPacket(oldSlot));
            }
        }
    }

    private int findBlockSlot(net.minecraft.world.entity.player.Player player, int selected) {
        if (isBlock(player.getInventory().getItem(selected))) return selected;
        for (int slot = 0; slot < 9; slot++) {
            if (isBlock(player.getInventory().getItem(slot))) return slot;
        }
        return -1;
    }

    private boolean isBlock(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    private BlockHitResult findSupportHit(Minecraft client, BlockPos target) {
        for (Direction direction : SEARCH_ORDER) {
            BlockPos support = target.relative(direction);
            var state = client.level.getBlockState(support);
            Direction face = direction.getOpposite();
            if (state.isAir() || !state.isFaceSturdy(client.level, support, face)) continue;

            Vec3 hitPosition = Vec3.atCenterOf(support).add(
                    face.getStepX() * 0.5D,
                    face.getStepY() * 0.5D,
                    face.getStepZ() * 0.5D);
            return new BlockHitResult(hitPosition, face, support, false);
        }
        return null;
    }
}
