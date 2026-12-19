package dev.chaosclient.gui;

import dev.chaosclient.modules.world.MinimapModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public final class MapScreen extends Screen {
    private final MinimapModule minimap;
    private boolean draggingMap;
    private double dragRemainderX;
    private double dragRemainderZ;

    public MapScreen(MinimapModule minimap) {
        super(Component.literal("Chaos Client Map"));
        this.minimap = minimap;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.fill(0, 0, width, height, 0xF0101016);

        int mapSize = Math.max(64, Math.min(width - 48, height - 144));
        int mapX = (width - mapSize) / 2;
        int mapY = (height - mapSize) / 2;
        String title = "CHAOS CLIENT — WORLD MAP";
        graphics.text(font, title, width / 2 - font.width(title) / 2,
                18, 0xFFFF4655, true);

        Minecraft client = Minecraft.getInstance();
        minimap.renderFullMap(graphics, client, mapX, mapY, mapSize);

        if (client.player != null) {
            String position = "X " + client.player.getBlockX()
                    + "   Y " + client.player.getBlockY()
                    + "   Z " + client.player.getBlockZ();
            graphics.text(font, position, width / 2 - font.width(position) / 2,
                    mapY + mapSize + 8, 0xFFE6E6E6, true);
        }

        String zoom = "Zoom: " + minimap.getBlocksPerPixel()
                + " blocks/pixel — scroll / +/- • arrows pan • Home reset";
        graphics.text(font, zoom, width / 2 - font.width(zoom) / 2,
                mapY + mapSize + 20, 0xFFAAAAAA, false);

        String controls = "Insert — add waypoint • Delete — remove nearest (within 64 blocks) • Waypoints: " + minimap.getWaypoints().size();
        graphics.text(font, controls, width / 2 - font.width(controls) / 2,
                mapY + mapSize + 34, 0xFFFFD60A, false);

        String close = "F8 / ESC — close";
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
        if (keyCode == GLFW.GLFW_KEY_INSERT) {
            minimap.addWaypoint(client);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            minimap.removeNearestWaypoint(client);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD) {
            minimap.zoomIn();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT) {
            minimap.zoomOut();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            minimap.pan(-1, 0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            minimap.pan(1, 0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            minimap.pan(0, -1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            minimap.pan(0, 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_HOME) {
            minimap.resetPan();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        draggingMap = false;
        minimap.resetPan();
        super.removed();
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
