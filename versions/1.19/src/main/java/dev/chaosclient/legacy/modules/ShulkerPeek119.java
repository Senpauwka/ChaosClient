package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.mixin.ScreenInvoker119;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.DefaultedList;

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
        if (!isShulker(shulker)) return;

        int x = client.getWindow().getScaledWidth() - PANEL_WIDTH - 8;
        int y = Math.min(150, client.getWindow().getScaledHeight() - PANEL_HEIGHT - 4);
        renderPreview(client, matrices, shulker, x, Math.max(8, y), -1, -1);
    }

    public void renderHovered(
            MinecraftClient client,
            MatrixStack matrices,
            ItemStack shulker,
            int mouseX,
            int mouseY,
            int screenWidth,
            int screenHeight
    ) {
        if (!isEnabled() || !isShulker(shulker)) return;
        int x = mouseX + 14;
        int y = mouseY + 14;
        if (x + PANEL_WIDTH > screenWidth - 4) x = mouseX - PANEL_WIDTH - 10;
        if (y + PANEL_HEIGHT > screenHeight - 4) y = screenHeight - PANEL_HEIGHT - 4;
        x = Math.max(4, x);
        y = Math.max(4, y);
        renderPreview(client, matrices, shulker, x, y, mouseX, mouseY);
    }

    private void renderPreview(
            MinecraftClient client,
            MatrixStack matrices,
            ItemStack shulker,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {
        DefaultedList<ItemStack> contents = readContents(shulker);
        int filled = 0;
        for (ItemStack item : contents) if (!item.isEmpty()) filled++;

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

            ItemStack item = contents.get(slot);
            if (!item.isEmpty()) {
                client.getItemRenderer().renderInGui(item, slotX, slotY);
                client.getItemRenderer().renderGuiItemOverlay(client.textRenderer, item, slotX, slotY);
                if (mouseX >= slotX && mouseX < slotX + SLOT_SIZE
                        && mouseY >= slotY && mouseY < slotY + SLOT_SIZE
                        && client.currentScreen != null) {
                    ((ScreenInvoker119) client.currentScreen)
                            .chaos$renderTooltip(matrices, item, mouseX, mouseY);
                }
            }
        }
    }

    private DefaultedList<ItemStack> readContents(ItemStack shulker) {
        DefaultedList<ItemStack> result = DefaultedList.ofSize(27, ItemStack.EMPTY);
        NbtCompound blockEntityTag = shulker.getSubNbt("BlockEntityTag");
        if (blockEntityTag == null) return result;
        NbtList items = blockEntityTag.getList("Items", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < items.size(); i++) {
            NbtCompound itemTag = items.getCompound(i);
            int slot = itemTag.contains("Slot") ? itemTag.getByte("Slot") & 0xFF : i;
            if (slot < result.size()) result.set(slot, ItemStack.fromNbt(itemTag));
        }
        return result;
    }

    private static boolean isShulker(ItemStack stack) {
        return !stack.isEmpty()
                && Block.getBlockFromItem(stack.getItem()) instanceof ShulkerBoxBlock;
    }
}
