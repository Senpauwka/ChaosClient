package dev.chaosclient.modules.world;

import dev.chaosclient.gui.ClientPreferences;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class ShulkerPeekModule extends ClientModule {
    private static final int PANEL_WIDTH = 170;
    private static final int PANEL_HEIGHT = 76;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_STEP = 18;

    public ShulkerPeekModule() {
        super(
                "ShulkerPeek",
                "Show all 27 contents of the held shulker without placing it",
                ModuleCategory.WORLD
        );
    }

    public void render(GuiGraphicsExtractor graphics, Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        ItemStack shulker = client.player.getMainHandItem();
        if (shulker.isEmpty() || !shulker.is(ItemTags.SHULKER_BOXES)) {
            return;
        }

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        renderPreview(
                graphics, client, shulker,
                screenWidth - PANEL_WIDTH - 8, 8,
                screenWidth, screenHeight, -1, -1
        );
    }

    public void renderHovered(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            ItemStack shulker,
            int mouseX,
            int mouseY,
            int screenWidth,
            int screenHeight
    ) {
        int x = mouseX + 14;
        int y = mouseY + 14;
        if (x + PANEL_WIDTH > screenWidth - 4) {
            x = mouseX - PANEL_WIDTH - 10;
        }
        if (y + PANEL_HEIGHT > screenHeight - 4) {
            y = screenHeight - PANEL_HEIGHT - 4;
        }
        x = Math.max(4, x);
        y = Math.max(4, y);
        renderPreview(graphics, client, shulker, x, y, screenWidth, screenHeight, mouseX, mouseY);
    }

    private void renderPreview(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            ItemStack shulker,
            int x,
            int y,
            int screenWidth,
            int screenHeight,
            int mouseX,
            int mouseY
    ) {
        ItemContainerContents contents = shulker.getOrDefault(
                DataComponents.CONTAINER,
                ItemContainerContents.EMPTY
        );
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        contents.copyInto(items);

        int filled = 0;
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                filled++;
            }
        }

        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xE8101016);
        graphics.fill(x, y, x + PANEL_WIDTH, y + 2, ClientPreferences.getAccent());
        graphics.text(
                client.font,
                shulker.getHoverName().getString() + "  " + filled + "/27",
                x + 5,
                y + 5,
                0xFFFFFFFF,
                true
        );

        for (int slot = 0; slot < 27; slot++) {
            int column = slot % 9;
            int row = slot / 9;
            int slotX = x + 3 + column * SLOT_STEP;
            int slotY = y + 18 + row * SLOT_STEP;

            graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFF34343C);
            graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + 1, 0xFF55555F);

            ItemStack item = items.get(slot);
            if (!item.isEmpty()) {
                graphics.item(item, slotX, slotY);
                graphics.itemDecorations(client.font, item, slotX, slotY);
                if (mouseX >= slotX && mouseX < slotX + SLOT_SIZE
                        && mouseY >= slotY && mouseY < slotY + SLOT_SIZE) {
                    graphics.setTooltipForNextFrame(client.font, item, mouseX, mouseY);
                }
            }
        }
    }
}
