package dev.chaosclient.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class ShulkerScreen extends Screen {
    private static final int PANEL_WIDTH = 218;
    private static final int PANEL_HEIGHT = 230;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_STEP = 18;

    private final int shulkerInventorySlot;
    private final Screen returnScreen;
    private String status = "Survival is read-only without server-side support";

    public ShulkerScreen(int shulkerInventorySlot, Screen returnScreen) {
        super(Component.literal("Shulker Access"));
        this.shulkerInventorySlot = shulkerInventorySlot;
        this.returnScreen = returnScreen;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int left = this.width / 2 - PANEL_WIDTH / 2;
        int top = this.height / 2 - PANEL_HEIGHT / 2;
        int gridX = left + 28;
        int boxY = top + 54;
        int inventoryY = top + 128;
        int hotbarY = top + 186;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0121218);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, ClientPreferences.getAccent());
        graphics.text(this.font, "SHULKER ACCESS", left + 12, top + 12, 0xFFFFFFFF, true);
        graphics.text(this.font, "Left-click: extract  |  Right-click inventory: insert",
                left + 12, top + 29, 0xFFB8B8C0, false);
        graphics.text(this.font, "SHULKER CONTENTS", left + 12, top + 43, 0xFFE53945, true);

        ItemStack shulker = getShulkerStack();
        NonNullList<ItemStack> contents = readContents(shulker);
        for (int slot = 0; slot < 27; slot++) {
            int x = gridX + (slot % 9) * SLOT_STEP;
            int y = boxY + (slot / 9) * SLOT_STEP;
            drawSlot(graphics, contents.get(slot), x, y, mouseX, mouseY);
        }

        graphics.text(this.font, "PLAYER INVENTORY", left + 12, top + 113, 0xFFE53945, true);
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            for (int slot = 9; slot < 36; slot++) {
                int row = (slot - 9) / 9;
                int column = (slot - 9) % 9;
                int x = gridX + column * SLOT_STEP;
                int y = inventoryY + row * SLOT_STEP;
                drawSlot(graphics, player.getInventory().getItem(slot), x, y, mouseX, mouseY);
            }

            for (int slot = 0; slot < 9; slot++) {
                int x = gridX + slot * SLOT_STEP;
                drawSlot(graphics, player.getInventory().getItem(slot), x, hotbarY, mouseX, mouseY);
            }
        }

        graphics.text(this.font, status, left + 12, top + 211, 0xFFFFC56B, false);
    }

    private void drawSlot(
            GuiGraphicsExtractor graphics,
            ItemStack stack,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {
        graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, 0xFF34343C);
        graphics.fill(x, y, x + SLOT_SIZE, y + 1, 0xFF55555F);
        if (!stack.isEmpty()) {
            graphics.item(stack, x, y);
            graphics.itemDecorations(this.font, stack, x, y);
            if (mouseX >= x && mouseX < x + SLOT_SIZE
                    && mouseY >= y && mouseY < y + SLOT_SIZE) {
                graphics.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        int left = this.width / 2 - PANEL_WIDTH / 2;
        int top = this.height / 2 - PANEL_HEIGHT / 2;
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

        return super.mouseClicked(event, doubleClick);
    }

    private int getGridSlot(double mouseX, double mouseY, int x, int y, int rows) {
        if (mouseX < x || mouseX >= x + 9 * SLOT_STEP
                || mouseY < y || mouseY >= y + rows * SLOT_STEP) {
            return -1;
        }

        int column = (int) (mouseX - x) / SLOT_STEP;
        int row = (int) (mouseY - y) / SLOT_STEP;
        if (column >= 9 || row >= rows) {
            return -1;
        }

        int localX = (int) (mouseX - x) % SLOT_STEP;
        int localY = (int) (mouseY - y) % SLOT_STEP;
        if (localX >= SLOT_SIZE || localY >= SLOT_SIZE) {
            return -1;
        }

        return row * 9 + column;
    }

    private void extract(int boxSlot) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            status = "Read-only: item transfers need Creative or server support";
            return;
        }

        ItemStack shulker = getShulkerStack();
        if (shulker.isEmpty() || !shulker.is(ItemTags.SHULKER_BOXES)) {
            status = "The selected inventory slot no longer holds a shulker";
            return;
        }

        NonNullList<ItemStack> contents = readContents(shulker);
        ItemStack extracted = contents.get(boxSlot);
        if (extracted.isEmpty()) {
            return;
        }

        int destination = findEmptyInventorySlot(player, shulkerInventorySlot);
        if (destination < 0) {
            status = "No empty inventory slot available";
            return;
        }

        contents.set(boxSlot, ItemStack.EMPTY);
        player.getInventory().setItem(destination, extracted.copy());
        updateShulker(client, shulker, contents);
        sendCreativeSlot(client, inventorySlotToMenuSlot(destination),
                player.getInventory().getItem(destination));
        status = "Extracted " + extracted.getHoverName().getString();
    }

    private void deposit(int inventorySlot) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            status = "Read-only: item transfers need Creative or server support";
            return;
        }
        if (inventorySlot == shulkerInventorySlot) {
            status = "The shulker cannot be inserted into itself";
            return;
        }

        ItemStack shulker = getShulkerStack();
        if (shulker.isEmpty() || !shulker.is(ItemTags.SHULKER_BOXES)) {
            status = "The selected hotbar slot no longer holds a shulker";
            return;
        }

        ItemStack source = player.getInventory().getItem(inventorySlot);
        if (source.isEmpty()) {
            return;
        }
        if (source.is(ItemTags.SHULKER_BOXES)) {
            status = "Nested shulker boxes are not allowed";
            return;
        }

        NonNullList<ItemStack> contents = readContents(shulker);
        int destination = findEmptyContainerSlot(contents);
        if (destination < 0) {
            status = "The shulker is full";
            return;
        }

        contents.set(destination, source.copy());
        player.getInventory().setItem(inventorySlot, ItemStack.EMPTY);
        updateShulker(client, shulker, contents);
        sendCreativeSlot(client, inventorySlotToMenuSlot(inventorySlot), ItemStack.EMPTY);
        status = "Inserted " + source.getHoverName().getString();
    }

    private ItemStack getShulkerStack() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return ItemStack.EMPTY;
        }
        return client.player.getInventory().getItem(shulkerInventorySlot);
    }

    private NonNullList<ItemStack> readContents(ItemStack shulker) {
        NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);
        if (!shulker.isEmpty()) {
            shulker.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                    .copyInto(contents);
        }
        return contents;
    }

    private int findEmptyInventorySlot(Player player, int excludedSlot) {
        for (int slot = 0; slot < 36; slot++) {
            if (slot != excludedSlot && player.getInventory().getItem(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    private int findEmptyContainerSlot(NonNullList<ItemStack> contents) {
        for (int slot = 0; slot < contents.size(); slot++) {
            if (contents.get(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    private void updateShulker(Minecraft client, ItemStack shulker, NonNullList<ItemStack> contents) {
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
        int menuSlot = inventorySlotToMenuSlot(shulkerInventorySlot);
        sendCreativeSlot(client, menuSlot, shulker);
    }

    private void sendCreativeSlot(Minecraft client, int menuSlot, ItemStack stack) {
        if (client.getConnection() != null) {
            client.getConnection().send(new ServerboundSetCreativeModeSlotPacket(menuSlot, stack.copy()));
        }
    }

    private int inventorySlotToMenuSlot(int inventorySlot) {
        if (inventorySlot < 9) return inventorySlot + 36;
        if (inventorySlot == 40) return 45;
        return inventorySlot;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(returnScreen);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
