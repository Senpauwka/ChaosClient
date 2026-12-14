package dev.chaosclient.modules.world;

import com.mojang.blaze3d.platform.NativeImage;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

import java.util.HashMap;
import java.util.Map;

public final class MinimapModule extends ClientModule {
    private static final int SIZE = 128;
    private static final int RADIUS = SIZE / 2;
    private static final int[] ZOOM_LEVELS = {1, 2, 4, 8};
    private static final int UNKNOWN_COLOR = 0xFF30343A;

    private DynamicTexture texture;
    private Identifier textureId;
    private ClientLevel lastLevel;
    private BlockPos lastCenter;
    private int updateTicks;
    private int zoomIndex;
    private int panX;
    private int panZ;
    private boolean forceUpdate = true;

    public MinimapModule() {
        super("Minimap", "Terrain minimap and fullscreen world map", ModuleCategory.WORLD);
        setEnabled(true);
    }

    @Override
    protected void onEnable() {
        forceUpdate = true;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.level == null || client.player == null) {
            lastLevel = null;
            lastCenter = null;
            updateTicks = 0;
            forceUpdate = true;
            return;
        }

        BlockPos playerPosition = client.player.blockPosition();
        boolean playerMoved = lastCenter == null || !lastCenter.equals(playerPosition);
        boolean worldChanged = client.level != lastLevel;
        updateTicks++;

        if (texture == null || worldChanged || forceUpdate
                || (playerMoved && updateTicks >= 10)
                || updateTicks >= 40) {
            updateTicks = 0;
            forceUpdate = false;
            updateMap(client);
        }
    }

    private void updateMap(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null || client.player == null) {
            return;
        }

        ensureTexture(client);
        NativeImage image = texture == null ? null : texture.getPixels();
        if (image == null) {
            return;
        }

        BlockPos playerPosition = client.player.blockPosition();
        int centerX = playerPosition.getX() + panX;
        int centerZ = playerPosition.getZ() + panZ;
        int blocksPerPixel = ZOOM_LEVELS[zoomIndex];
        Map<Long, Boolean> loadedChunks = new HashMap<>();

        for (int pixelZ = 0; pixelZ < SIZE; pixelZ++) {
            int worldZ = centerZ + (pixelZ - RADIUS) * blocksPerPixel;
            int previousHeight = Integer.MIN_VALUE;

            for (int pixelX = 0; pixelX < SIZE; pixelX++) {
                int worldX = centerX + (pixelX - RADIUS) * blocksPerPixel;
                int chunkX = worldX >> 4;
                int chunkZ = worldZ >> 4;
                long chunkKey = ((long) chunkX << 32) ^ (chunkZ & 0xFFFFFFFFL);
                boolean loaded = loadedChunks.computeIfAbsent(chunkKey,
                        ignored -> level.hasChunkAt(new BlockPos(worldX, level.getMinY(), worldZ)));

                if (!loaded) {
                    image.setPixelABGR(pixelX, pixelZ, toAbgr(UNKNOWN_COLOR));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, worldX, worldZ) - 1;
                if (surfaceY < level.getMinY()) {
                    image.setPixelABGR(pixelX, pixelZ, toAbgr(0xFF20252B));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                BlockPos surfacePosition = new BlockPos(worldX, surfaceY, worldZ);
                BlockState state = level.getBlockState(surfacePosition);
                MapColor mapColor = state.getMapColor(level, surfacePosition);

                MapColor.Brightness brightness = MapColor.Brightness.NORMAL;
                if (previousHeight != Integer.MIN_VALUE) {
                    int heightDelta = surfaceY - previousHeight;
                    if (heightDelta > 1) {
                        brightness = MapColor.Brightness.HIGH;
                    } else if (heightDelta < -1) {
                        brightness = MapColor.Brightness.LOW;
                    }
                }

                image.setPixelABGR(pixelX, pixelZ,
                        toAbgr(mapColor.calculateARGBColor(brightness)));
                previousHeight = surfaceY;
            }
        }

        texture.upload();
        lastLevel = level;
        lastCenter = playerPosition;
    }

    private void ensureTexture(Minecraft client) {
        if (texture != null && textureId != null) {
            return;
        }

        texture = new DynamicTexture("chaosclient_minimap", SIZE, SIZE, true);
        textureId = Identifier.fromNamespaceAndPath("chaosclient", "minimap");
        client.getTextureManager().register(textureId, texture);
    }

    public void renderHud(GuiGraphicsExtractor graphics, Minecraft client) {
        if (!isEnabled() || client.level == null || client.player == null || textureId == null) {
            return;
        }

        int x = client.getWindow().getGuiScaledWidth() - SIZE - 10;
        int y = 10;
        renderMap(graphics, client, x, y, SIZE);
        graphics.text(client.font,
                client.player.getBlockX() + "  " + client.player.getBlockZ(),
                x, y + SIZE + 3, 0xFFE6E6E6, true);
    }

    public void renderFullMap(GuiGraphicsExtractor graphics, Minecraft client,
                              int x, int y, int size) {
        if (textureId != null) {
            renderMap(graphics, client, x, y, size);
        }
    }

    private void renderMap(GuiGraphicsExtractor graphics, Minecraft client,
                           int x, int y, int size) {
        graphics.fill(x - 3, y - 3, x + size + 3, y + size + 3, 0xD0101217);
        graphics.blit(RenderPipelines.GUI_TEXTURED, textureId,
                x, y, 0, 0, size, size, SIZE, SIZE);

        if (client.player == null) {
            return;
        }

        int scale = ZOOM_LEVELS[zoomIndex];
        int markerX = x + size / 2 - (panX / scale) * size / SIZE;
        int markerY = y + size / 2 - (panZ / scale) * size / SIZE;
        if (markerX < x || markerX >= x + size || markerY < y || markerY >= y + size) {
            return;
        }

        double angle = Math.toRadians(client.player.getYRot());
        int tipX = markerX + (int) Math.round(-Math.sin(angle) * 6.0D);
        int tipY = markerY + (int) Math.round(Math.cos(angle) * 6.0D);
        graphics.fill(markerX - 2, markerY - 2, markerX + 3, markerY + 3, 0xFFFF4655);
        graphics.fill(tipX - 2, tipY - 2, tipX + 2, tipY + 2, 0xFFFF4655);
    }

    public void zoomIn() {
        if (zoomIndex < ZOOM_LEVELS.length - 1) {
            zoomIndex++;
            forceUpdate = true;
        }
    }

    public void zoomOut() {
        if (zoomIndex > 0) {
            zoomIndex--;
            forceUpdate = true;
        }
    }

    public int getBlocksPerPixel() {
        return ZOOM_LEVELS[zoomIndex];
    }

    public void pan(int horizontal, int vertical) {
        int step = RADIUS / 2 * ZOOM_LEVELS[zoomIndex];
        panX += horizontal * step;
        panZ += vertical * step;
        forceUpdate = true;
    }

    public void resetPan() {
        if (panX != 0 || panZ != 0) {
            panX = 0;
            panZ = 0;
            forceUpdate = true;
        }
    }

    private static int toAbgr(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;
        return (alpha << 24) | (blue << 16) | (green << 8) | red;
    }
}
