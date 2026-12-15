package dev.chaosclient.v264.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chaosclient.v264.modules.Minimap264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class MapScreen264 extends Screen {
    private final Minimap264 minimap;
    private boolean draggingMap;
    private double dragRemainderX;
    private double dragRemainderZ;

    public MapScreen264(Minimap264 minimap) {
        super(Component.literal("Chaos Client Map"));
        this.minimap = minimap;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.fill(0, 0, width, height, 0xF0101016);

        int mapSize = Math.max(64, Math.min(width - 48, height - 144));
        int mapX = (width - mapSize) / 2;
        int mapY = (height - mapSize) / 2;
        String title = "CHAOS CLIENT — " + UiText264.text("map.title");
        graphics.text(font, title, width / 2 - font.width(title) / 2,
                18, dev.chaosclient.v264.config.ClientConfig264.accentColor(), true);

        Minecraft client = Minecraft.getInstance();
        minimap.renderFullMap(graphics, client, mapX, mapY, mapSize);

        if (client.player != null) {
            String position = "X " + client.player.getBlockX()
                    + "   Y " + client.player.getBlockY()
                    + "   Z " + client.player.getBlockZ();
            graphics.text(font, position, width / 2 - font.width(position) / 2,
                    mapY + mapSize + 8, 0xFFE6E6E6, true);
        }

        String zoom = UiText264.text("map.zoom") + minimap.getBlocksPerPixel()
                + UiText264.text("map.blocks_per_pixel");
        graphics.text(font, zoom, width / 2 - font.width(zoom) / 2,
                mapY + mapSize + 20, 0xFFAAAAAA, false);
        String navigation = UiText264.text("map.scroll");
        graphics.text(font, navigation, width / 2 - font.width(navigation) / 2,
                mapY + mapSize + 32, 0xFFAAAAAA, false);

        String controls = UiText264.text("map.waypoint_add") + " • "
                + UiText264.text("map.waypoint_remove") + " • "
                + UiText264.text("map.waypoints") + minimap.getWaypoints().size();
        graphics.text(font, controls, width / 2 - font.width(controls) / 2,
                mapY + mapSize + 46, dev.chaosclient.v264.config.ClientConfig264.accentColor(), false);

        String close = UiText264.text("map.close");
        graphics.text(font, close, width / 2 - font.width(close) / 2,
                height - 18, 0xFFAAAAAA, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0 && isInsideMap(mouseX, mouseY)) {
            draggingMap = true;
            dragRemainderX = 0.0D;
            dragRemainderZ = 0.0D;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int button = event.button();
        if (draggingMap && button == 0) {
            int mapSize = mapSize();
            double blocksPerPixel = 128.0D * minimap.getBlocksPerPixel() / mapSize;
            dragRemainderX -= dragX * blocksPerPixel;
            dragRemainderZ -= dragY * blocksPerPixel;
            int moveX = (int) dragRemainderX;
            int moveZ = (int) dragRemainderZ;
            dragRemainderX -= moveX;
            dragRemainderZ -= moveZ;
            minimap.panBlocks(moveX, moveZ);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && draggingMap) {
            draggingMap = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    private boolean isInsideMap(double mouseX, double mouseY) {
        int size = mapSize();
        int left = (width - size) / 2;
        int top = (height - size) / 2;
        return mouseX >= left && mouseX < left + size
                && mouseY >= top && mouseY < top + size;
    }

    private int mapSize() {
        return Math.max(64, Math.min(width - 48, height - 144));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0.0D) {
            minimap.zoomIn();
            return true;
        }
        if (scrollY < 0.0D) {
            minimap.zoomOut();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        Minecraft client = Minecraft.getInstance();
        if (keyCode == InputConstants.KEY_INSERT) {
            minimap.addWaypoint(client);
            return true;
        }
        if (keyCode == InputConstants.KEY_DELETE || keyCode == InputConstants.KEY_BACKSPACE) {
            minimap.removeNearestWaypoint(client);
            return true;
        }
        if (keyCode == InputConstants.KEY_EQUALS) {
            minimap.zoomIn();
            return true;
        }
        if (keyCode == InputConstants.KEY_MINUS) {
            minimap.zoomOut();
            return true;
        }
        if (keyCode == InputConstants.KEY_LEFT) {
            minimap.pan(-1, 0);
            return true;
        }
        if (keyCode == InputConstants.KEY_RIGHT) {
            minimap.pan(1, 0);
            return true;
        }
        if (keyCode == InputConstants.KEY_UP) {
            minimap.pan(0, -1);
            return true;
        }
        if (keyCode == InputConstants.KEY_DOWN) {
            minimap.pan(0, 1);
            return true;
        }
        if (keyCode == InputConstants.KEY_HOME) {
            minimap.resetPan();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        draggingMap = false;
        minimap.resetPan();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
