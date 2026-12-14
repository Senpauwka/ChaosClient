package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Scaffold119 extends LegacyModule {
    private static final int PLACE_DELAY_TICKS = 3;
    private static final Direction[] SUPPORT_ORDER = {
            Direction.DOWN, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST, Direction.UP
    };

    private int cooldown;

    public Scaffold119() {
        super("Scaffold", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (cooldown > 0) {
            cooldown--;
        }

        if (client.player == null || client.world == null || client.interactionManager == null
                || client.getNetworkHandler() == null || client.currentScreen != null) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (player.isSpectator() || player.hasVehicle() || player.isUsingItem()
                || player.isSneaking() || client.options.useKey.isPressed()
                || player.getVelocity().y > 0.08
                || Math.abs(player.input.movementForward) + Math.abs(player.input.movementSideways) < 0.1F
                || cooldown > 0) {
            return;
        }

        int targetY = MathHelper.floor(player.getBoundingBox().minY) - 1;
        BlockPos target = new BlockPos(
                MathHelper.floor(player.getX()),
                targetY,
                MathHelper.floor(player.getZ())
        );

        if (!client.world.getBlockState(target).getMaterial().isReplaceable()) {
            return;
        }

        int blockSlot = findBlockSlot(player);
        if (blockSlot < 0) {
            return;
        }

        BlockHitResult hit = findSupportFace(client, target);
        if (hit == null) {
            return;
        }

        int previousSlot = player.getInventory().selectedSlot;
        if (blockSlot != previousSlot) {
            player.getInventory().selectedSlot = blockSlot;
            client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(blockSlot));
        }

        try {
            ActionResult result = client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
            if (result.isAccepted()) {
                player.swingHand(Hand.MAIN_HAND);
                cooldown = PLACE_DELAY_TICKS;
            }
        } finally {
            if (blockSlot != previousSlot) {
                player.getInventory().selectedSlot = previousSlot;
                client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
            }
        }
    }

    private int findBlockSlot(ClientPlayerEntity player) {
        int selected = player.getInventory().selectedSlot;
        if (isPlaceableBlock(player.getInventory().main.get(selected))) {
            return selected;
        }

        for (int slot = 0; slot < 9; slot++) {
            if (isPlaceableBlock(player.getInventory().main.get(slot))) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isPlaceableBlock(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    private BlockHitResult findSupportFace(MinecraftClient client, BlockPos target) {
        for (Direction offset : SUPPORT_ORDER) {
            BlockPos support = target.offset(offset);
            if (!client.world.getBlockState(support).getMaterial().blocksMovement()) {
                continue;
            }

            Direction face = offset.getOpposite();
            Vec3d hitPosition = Vec3d.ofCenter(support).add(
                    face.getOffsetX() * 0.5,
                    face.getOffsetY() * 0.5,
                    face.getOffsetZ() * 0.5
            );
            return new BlockHitResult(hitPosition, face, support, false);
        }
        return null;
    }
}
