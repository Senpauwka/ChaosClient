package dev.chaosclient.legacy.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.tag.TagKey;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public final class ShulkerAccessScreen119 extends Screen {
    private static final int PANEL_WIDTH = 218;
    private static final int PANEL_HEIGHT = 230;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_STEP = 18;

    private final int shulkerInventorySlot;
    private final Screen returnScreen;
    private String status = "Survival is read-only without server-side support";

    public ShulkerAccessScreen119(int shulkerInventorySlot, Screen returnScreen) {
        super(Text.literal("Shulker Access"));
        this.shulkerInventorySlot = shulkerInventorySlot;
        this.returnScreen = returnScreen;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);

        int left = width / 2 - PANEL_WIDTH / 2;
        int top = height / 2 - PANEL_HEIGHT / 2;
        int gridX = left + 28;
        int boxY = top + 54;
        int inventoryY = top + 128;
        int hotbarY = top + 186;

        DrawableHelper.fill(matrices, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0121218);
        DrawableHelper.fill(matrices, left, top, left + PANEL_WIDTH, top + 3, 0xFFFF4655);
        textRenderer.drawWithShadow(matrices, "SHULKER ACCESS", left + 12, top + 12, 0xFFFFFFFF);
        textRenderer.drawWithShadow(matrices, "Left-click: extract  |  Right-click inventory: insert",
                left + 12, top + 29, 0xFFB8B8C0);
        textRenderer.drawWithShadow(matrices, "SHULKER CONTENTS", left + 12, top + 43, 0xFFE53945);

        DefaultedList<ItemStack> contents = readContents(getShulkerStack());
        for (int slot = 0; slot < 27; slot++) {
            int x = gridX + (slot % 9) * SLOT_STEP;
            int y = boxY + (slot / 9) * SLOT_STEP;
            drawSlot(matrices, contents.get(slot), x, y, mouseX, mouseY);
        }

        textRenderer.drawWithShadow(matrices, "PLAYER INVENTORY", left + 12, top + 113, 0xFFE53945);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            for (int slot = 9; slot < 36; slot++) {
                int row = (slot - 9) / 9;
                int column = (slot - 9) % 9;
                drawSlot(matrices, client.player.getInventory().getStack(slot),
                        gridX + column * SLOT_STEP, inventoryY + row * SLOT_STEP, mouseX, mouseY);
            }
            for (int slot = 0; slot < 9; slot++) {
                drawSlot(matrices, client.player.getInventory().getStack(slot),
                        gridX + slot * SLOT_STEP, hotbarY, mouseX, mouseY);
            }
        }

        textRenderer.drawWithShadow(matrices,
                textRenderer.trimToWidth(status, PANEL_WIDTH - 24), left + 12, top + 214, 0xFFFFC56B);
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawSlot(MatrixStack matrices, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        DrawableHelper.fill(matrices, x, y, x + SLOT_SIZE, y + SLOT_SIZE, 0xFF34343C);
        DrawableHelper.fill(matrices, x, y, x + SLOT_SIZE, y + 1, 0xFF55555F);
        if (!stack.isEmpty()) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.getItemRenderer().renderInGuiWithOverrides(stack, x, y);
            client.getItemRenderer().renderGuiItemOverlay(textRenderer, stack, x, y);
            if (mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= y && mouseY < y + SLOT_SIZE) {
                renderTooltip(matrices, stack, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = width / 2 - PANEL_WIDTH / 2;
        int top = height / 2 - PANEL_HEIGHT / 2;
        int gridX = left + 28;
        int boxY = top + 54;
        int inventoryY = top + 128;
        int hotbarY = top + 186;

        if (button == 0) {
            int boxSlot = getGridSlot(mouseX, mouseY, gridX, boxY, 3);
            if (boxSlot >= 0) {
                extract(boxSlot);
                return true;
            }
        }
        if (button == 1) {
            int inventorySlot = getGridSlot(mouseX, mouseY, gridX, inventoryY, 3);
            if (inventorySlot >= 0) {
                deposit(9 + inventorySlot);
                return true;
            }
            int hotbarSlot = getGridSlot(mouseX, mouseY, gridX, hotbarY, 1);
            if (hotbarSlot >= 0) {
                deposit(hotbarSlot);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int getGridSlot(double mouseX, double mouseY, int x, int y, int rows) {
        if (mouseX < x || mouseX >= x + 9 * SLOT_STEP
                || mouseY < y || mouseY >= y + rows * SLOT_STEP) {
            return -1;
        }
        int column = (int) (mouseX - x) / SLOT_STEP;
        int row = (int) (mouseY - y) / SLOT_STEP;
        int localX = (int) (mouseX - x) % SLOT_STEP;
        int localY = (int) (mouseY - y) % SLOT_STEP;
        if (column >= 9 || row >= rows || localX >= SLOT_SIZE || localY >= SLOT_SIZE) {
            return -1;
        }
        return row * 9 + column;
    }

    private void extract(int boxSlot) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (!client.player.getAbilities().creativeMode) {
            status = "Read-only: transfers need Creative or server support";
            return;
        }
        ItemStack shulker = getShulkerStack();
        if (!isShulker(shulker)) {
            status = "The selected inventory slot no longer holds a shulker";
            return;
        }
        DefaultedList<ItemStack> contents = readContents(shulker);
        ItemStack extracted = contents.get(boxSlot);
        if (extracted.isEmpty()) return;
        int destination = findEmptyInventorySlot(client, shulkerInventorySlot);
        if (destination < 0) {
            status = "No empty inventory slot available";
            return;
        }
        contents.set(boxSlot, ItemStack.EMPTY);
        client.player.getInventory().setStack(destination, extracted.copy());
        updateShulker(client, shulker, contents);
        sendCreativeSlot(client, inventorySlotToMenuSlot(destination),
                client.player.getInventory().getStack(destination));
        status = "Extracted " + extracted.getName().getString();
    }

    private void deposit(int inventorySlot) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (!client.player.getAbilities().creativeMode) {
            status = "Read-only: transfers need Creative or server support";
            return;
        }
        if (inventorySlot == shulkerInventorySlot) {
            status = "The shulker cannot be inserted into itself";
            return;
        }
        ItemStack shulker = getShulkerStack();
        if (!isShulker(shulker)) {
            status = "The selected inventory slot no longer holds a shulker";
            return;
        }
        ItemStack source = client.player.getInventory().getStack(inventorySlot);
        if (source.isEmpty()) return;
        if (isShulker(source)) {
            status = "Nested shulker boxes are not allowed";
            return;
        }
        DefaultedList<ItemStack> contents = readContents(shulker);
        int destination = findEmptyContainerSlot(contents);
        if (destination < 0) {
            status = "The shulker is full";
            return;
        }
        contents.set(destination, source.copy());
        client.player.getInventory().setStack(inventorySlot, ItemStack.EMPTY);
        updateShulker(client, shulker, contents);
        sendCreativeSlot(client, inventorySlotToMenuSlot(inventorySlot), ItemStack.EMPTY);
        status = "Inserted " + source.getName().getString();
    }

    private ItemStack getShulkerStack() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player == null ? ItemStack.EMPTY
                : client.player.getInventory().getStack(shulkerInventorySlot);
    }

    private static boolean isShulker(ItemStack stack) {
        return !stack.isEmpty() && (stack.isOf(Items.SHULKER_BOX)
                || stack.getItem() instanceof net.minecraft.item.BlockItem blockItem
                && blockItem.getBlock() instanceof net.minecraft.block.ShulkerBoxBlock);
    }

    private DefaultedList<ItemStack> readContents(ItemStack shulker) {
        DefaultedList<ItemStack> contents = DefaultedList.ofSize(27, ItemStack.EMPTY);
        if (!isShulker(shulker)) return contents;
        NbtCompound blockEntityTag = shulker.getSubNbt("BlockEntityTag");
        if (blockEntityTag == null) return contents;
        NbtList items = blockEntityTag.getList("Items", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < items.size(); i++) {
            NbtCompound itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 0xFF;
            if (slot >= 0 && slot < contents.size()) {
                contents.set(slot, ItemStack.fromNbt(itemTag));
            }
        }
        return contents;
    }

    private int findEmptyInventorySlot(MinecraftClient client, int excludedSlot) {
        for (int slot = 0; slot < 36; slot++) {
            if (slot != excludedSlot && client.player.getInventory().getStack(slot).isEmpty()) return slot;
        }
        return -1;
    }

    private int findEmptyContainerSlot(DefaultedList<ItemStack> contents) {
        for (int slot = 0; slot < contents.size(); slot++) {
            if (contents.get(slot).isEmpty()) return slot;
        }
        return -1;
    }

    private void updateShulker(MinecraftClient client, ItemStack shulker, DefaultedList<ItemStack> contents) {
        NbtCompound blockEntityTag = shulker.getSubNbt("BlockEntityTag");
        if (blockEntityTag == null) blockEntityTag = new NbtCompound();
        NbtList items = new NbtList();
        for (int slot = 0; slot < contents.size(); slot++) {
            ItemStack stack = contents.get(slot);
            if (stack.isEmpty()) continue;
            NbtCompound itemTag = stack.writeNbt(new NbtCompound());
            itemTag.putByte("Slot", (byte) slot);
            items.add(itemTag);
        }
        blockEntityTag.put("Items", items);
        shulker.setSubNbt("BlockEntityTag", blockEntityTag);
        sendCreativeSlot(client, inventorySlotToMenuSlot(shulkerInventorySlot), shulker);
    }

    private void sendCreativeSlot(MinecraftClient client, int menuSlot, ItemStack stack) {
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendPacket(new CreativeInventoryActionC2SPacket(menuSlot, stack.copy()));
        }
    }

    private int inventorySlotToMenuSlot(int inventorySlot) {
        return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
    }

    @Override
    public void onClose() {
        MinecraftClient.getInstance().setScreen(returnScreen);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
