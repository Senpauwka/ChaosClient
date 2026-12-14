package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public final class ShulkerPeek119 extends LegacyModule {
    private static final int PANEL_WIDTH = 170;
    private static final int PANEL_HEIGHT = 76;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_STEP = 18;

    public ShulkerPeek119() {
        super("ShulkerPeek", false);
    }

    public void render(MinecraftClient client, MatrixStack matrices) {
        if (!isEnabled() || client.player == null || client.world == null
                || client.currentScreen != null) {
            return;
        }

        ItemStack shulker = client.player.getMainHandStack();
        if (shulker.isEmpty()
                || !(Block.getBlockFromItem(shulker.getItem()) instanceof ShulkerBoxBlock)) {
            return;
        }

        NbtCompound blockEntityTag = shulker.getSubNbt("BlockEntityTag");
        if (blockEntityTag == null) {
            return;
        }

        NbtList contents = blockEntityTag.getList("Items", NbtElement.COMPOUND_TYPE);
        int filled = 0;
        for (int i = 0; i < contents.size(); i++) {
            if (!ItemStack.fromNbt(contents.getCompound(i)).isEmpty()) {
                filled++;
            }
        }

        int x = client.getWindow().getScaledWidth() - PANEL_WIDTH - 8;
        int y = 8;
        DrawableHelper.fill(matrices, x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xE8101016);
        DrawableHelper.fill(matrices, x, y, x + PANEL_WIDTH, y + 2, 0xFFFF4655);

        String title = shulker.getName().getString() + "  " + filled + "/27";
        client.textRenderer.drawWithShadow(matrices,
                client.textRenderer.trimToWidth(title, PANEL_WIDTH - 10),
                x + 5, y + 5, 0xFFFFFFFF);

        for (int slot = 0; slot < 27; slot++) {
            int slotX = x + 3 + (slot % 9) * SLOT_STEP;
            int slotY = y + 18 + (slot / 9) * SLOT_STEP;
            DrawableHelper.fill(matrices, slotX, slotY,
                    slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFF34343C);
            DrawableHelper.fill(matrices, slotX, slotY,
                    slotX + SLOT_SIZE, slotY + 1, 0xFF55555F);

            if (slot < contents.size()) {
                ItemStack item = ItemStack.fromNbt(contents.getCompound(slot));
                if (!item.isEmpty()) {
                    client.getItemRenderer().renderInGui(item, slotX, slotY);
                    client.getItemRenderer().renderGuiItemOverlay(
                            client.textRenderer, item, slotX, slotY);
                }
            }
        }
    }
}
