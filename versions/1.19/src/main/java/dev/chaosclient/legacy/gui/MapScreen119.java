package dev.chaosclient.legacy.gui;

import dev.chaosclient.legacy.modules.Minimap119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class MapScreen119 extends Screen {
    private boolean draggingMap;
    private double dragRemainderX;
    private double dragRemainderZ;

    public MapScreen119() {
        super(Text.literal("Chaos Client Map"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);

        int mapSize = Math.max(64, Math.min(width - 48, height - 144));
        int mapX = (width - mapSize) / 2;
        int mapY = (height - mapSize) / 2;

        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("CHAOS CLIENT — WORLD MAP").asOrderedText(),
                width / 2, 18, 0xFFFF4655);

        Minimap119.renderFullMap(matrices, mapX, mapY, mapSize);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            String position = "X " + client.player.getBlockPos().getX()
                    + "   Y " + client.player.getBlockPos().getY()
                    + "   Z " + client.player.getBlockPos().getZ();
            drawCenteredTextWithShadow(matrices, textRenderer,
                    Text.literal(position).asOrderedText(),
                    width / 2, mapY + mapSize + 8, 0xFFE6E6E6);
        }

        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("Zoom: " + Minimap119.getBlocksPerPixel()
                        + " block(s)/pixel — scroll / +/- • arrows pan • Home reset").asOrderedText(),
                width / 2, mapY + mapSize + 20, 0xFFAAAAAA);

        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("Insert — add waypoint • Delete — remove nearest (within 64 blocks) • Waypoints: "
                        + Minimap119.getWaypointCount()).asOrderedText(),
                width / 2, mapY + mapSize + 34, 0xFFFFD60A);

        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("F8 / ESC — close").asOrderedText(),
                width / 2, height - 18, 0xFFAAAAAA);

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (keyCode == GLFW.GLFW_KEY_INSERT) {
            Minimap119.addWaypoint(client);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            Minimap119.removeNearestWaypoint(client);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD) {
            Minimap119.zoomIn();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT) {
            Minimap119.zoomOut();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            Minimap119.pan(-1, 0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            Minimap119.pan(1, 0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            Minimap119.pan(0, -1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            Minimap119.pan(0, 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_HOME) {
            Minimap119.resetPan();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInsideMap(mouseX, mouseY)) {
            draggingMap = true;
            dragRemainderX = 0.0D;
            dragRemainderZ = 0.0D;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double dragX, double dragY) {
        if (draggingMap && button == 0) {
            int mapSize = mapSize();
            double blocksPerPixel = 128.0D * Minimap119.getBlocksPerPixel() / mapSize;
            dragRemainderX -= dragX * blocksPerPixel;
            dragRemainderZ -= dragY * blocksPerPixel;
            int moveX = (int) dragRemainderX;
            int moveZ = (int) dragRemainderZ;
            dragRemainderX -= moveX;
            dragRemainderZ -= moveZ;
            Minimap119.panBlocks(moveX, moveZ);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingMap) {
            draggingMap = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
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
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (amount > 0.0) {
            Minimap119.zoomIn();
            return true;
        }
        if (amount < 0.0) {
            Minimap119.zoomOut();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public void removed() {
        draggingMap = false;
        Minimap119.resetPan();
        super.removed();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
