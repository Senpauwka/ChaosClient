package dev.chaosclient.modules.world;

import dev.chaosclient.analysis.SeedStructureCollector;
import com.mojang.blaze3d.platform.NativeImage;
import dev.chaosclient.ChaosClient;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.Locale;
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
    private static final Gson WAYPOINT_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int WAYPOINT_SCHEMA = 1;
    public record Waypoint(String name, int x, int y, int z) {}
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
    private final List<Waypoint> waypoints = new ArrayList<>();
    private String activeWorldKey = "";
    private boolean waypointsReadOnly;
    private static final int MAX_EXPLORED_PIXELS = 262144;
    private static final int EXPLORATION_MAGIC = 0x43484D50;
    private static final int EXPLORATION_SCHEMA = 1;
    private final LinkedHashMap<Long, Long> exploredPixels = new LinkedHashMap<>();
    private boolean explorationDirty;
    private boolean explorationReadOnly;
    private int explorationSaveTicks;

    public MinimapModule() {
        super("Minimap", "Terrain minimap and fullscreen world map", ModuleCategory.WORLD);
        SeedStructureCollector.register();
        setEnabled(true);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            saveWaypoints();
            saveExploration();
        });
    }

    @Override
    protected void onDisable() {
        saveWaypoints();
        saveExploration();
    }

    @Override
    protected void onEnable() {
        forceUpdate = true;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.level == null || client.player == null) {
            if (!activeWorldKey.isEmpty()) {
                saveWaypoints();
                saveExploration();
                activeWorldKey = "";
                waypoints.clear();
                exploredPixels.clear();
            }
            lastLevel = null;
            lastCenter = null;
            updateTicks = 0;
            forceUpdate = true;
            return;
        }

        String worldKey = worldKey(client);
        if (!worldKey.equals(activeWorldKey)) {
            if (!activeWorldKey.isEmpty()) {
                saveWaypoints();
                saveExploration();
            }
            waypoints.clear();
            exploredPixels.clear();
            activeWorldKey = worldKey;
            loadWaypoints();
            loadExploration();
        }
        if (explorationDirty && ++explorationSaveTicks >= 100) saveExploration();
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

                long coordinateKey = ((long) worldX << 32) | (worldZ & 0xFFFFFFFFL);
                Long stored = exploredPixels.get(coordinateKey);
                if (loaded) {
                    int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, worldX, worldZ) - 1;
                    int color = 0xFF20252B;
                    if (surfaceY >= level.getMinY()) {
                        BlockPos surfacePosition = new BlockPos(worldX, surfaceY, worldZ);
                        color = level.getBlockState(surfacePosition).getMapColor(level, surfacePosition)
                                .calculateARGBColor(MapColor.Brightness.NORMAL);
                    } else {
                        surfaceY = level.getMinY() - 1;
                    }
                    long sample = ((long) surfaceY << 32) | (color & 0xFFFFFFFFL);
                    if (stored == null || stored.longValue() != sample) {
                        exploredPixels.put(coordinateKey, sample);
                        while (exploredPixels.size() > MAX_EXPLORED_PIXELS) {
                            exploredPixels.remove(exploredPixels.keySet().iterator().next());
                        }
                        explorationDirty = true;
                    }
                    stored = sample;
                }

                if (stored == null) {
                    image.setPixelABGR(pixelX, pixelZ, toAbgr(UNKNOWN_COLOR));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                int surfaceY = (int) (stored >> 32);
                int color = (int) (long) stored;
                if (surfaceY < level.getMinY()) {
                    image.setPixelABGR(pixelX, pixelZ, toAbgr(color));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                MapColor.Brightness brightness = MapColor.Brightness.NORMAL;
                if (previousHeight != Integer.MIN_VALUE) {
                    int heightDelta = surfaceY - previousHeight;
                    if (heightDelta > 1) brightness = MapColor.Brightness.HIGH;
                    else if (heightDelta < -1) brightness = MapColor.Brightness.LOW;
                }
                int red = (color >>> 16) & 255;
                int green = (color >>> 8) & 255;
                int blue = color & 255;
                float shade = brightness == MapColor.Brightness.HIGH ? 1.15F
                        : brightness == MapColor.Brightness.LOW ? 0.85F : 1.0F;
                color = (color & 0xFF000000) | (Math.min(255, Math.round(red * shade)) << 16)
                        | (Math.min(255, Math.round(green * shade)) << 8)
                        | Math.min(255, Math.round(blue * shade));
                image.setPixelABGR(pixelX, pixelZ, toAbgr(color));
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

    private String nearestWaypointInfo(Minecraft client) {
        if (client.player == null || waypoints.isEmpty()) return null;
        Waypoint nearest = null;
        double bestDistanceSquared = Double.MAX_VALUE;
        int playerX = client.player.getBlockX();
        int playerZ = client.player.getBlockZ();
        for (Waypoint waypoint : waypoints) {
            double dx = waypoint.x() - playerX;
            double dz = waypoint.z() - playerZ;
            double distanceSquared = dx * dx + dz * dz;
            if (distanceSquared < bestDistanceSquared) {
                bestDistanceSquared = distanceSquared;
                nearest = waypoint;
            }
        }
        if (nearest == null) return null;
        double dx = nearest.x() - playerX;
        double dz = nearest.z() - playerZ;
        double bearing = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0D) % 360.0D;
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        String name = nearest.name().length() > 18 ? nearest.name().substring(0, 18) : nearest.name();
        return name + " • " + Math.round(Math.sqrt(bestDistanceSquared)) + "m • "
                + directions[(int) Math.floor((bearing + 22.5D) / 45.0D) % 8];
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
        String waypointInfo = nearestWaypointInfo(client);
        if (waypointInfo != null) {
            graphics.text(client.font, waypointInfo, x, y + SIZE + 15, 0xFFFFD60A, true);
        }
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
        if (markerX >= x && markerX < x + size && markerY >= y && markerY < y + size) {
            double angle = Math.toRadians(client.player.getYRot());
            int tipX = markerX + (int) Math.round(-Math.sin(angle) * 6.0D);
            int tipY = markerY + (int) Math.round(Math.cos(angle) * 6.0D);
            graphics.fill(markerX - 2, markerY - 2, markerX + 3, markerY + 3, 0xFFFF4655);
            graphics.fill(tipX - 2, tipY - 2, tipX + 2, tipY + 2, 0xFFFF4655);
        }

        int centerX = client.player.getBlockX() + panX;
        int centerZ = client.player.getBlockZ() + panZ;
        for (Waypoint waypoint : waypoints) {
            int waypointX = x + size / 2 + (int) Math.round((waypoint.x() - centerX) * (double) size / SIZE / scale);
            int waypointY = y + size / 2 + (int) Math.round((waypoint.z() - centerZ) * (double) size / SIZE / scale);
            if (waypointX < x || waypointX >= x + size || waypointY < y || waypointY >= y + size) continue;
            graphics.fill(waypointX - 3, waypointY - 3, waypointX + 4, waypointY + 4, 0xFFFFD60A);
            graphics.text(client.font, waypoint.name(), waypointX + 5, waypointY - 4, 0xFFFFE7A3, true);
        }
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

    public void panBlocks(int horizontalBlocks, int verticalBlocks) {
        if (horizontalBlocks == 0 && verticalBlocks == 0) return;
        panX += horizontalBlocks;
        panZ += verticalBlocks;
        forceUpdate = true;
    }

    public void resetPan() {
        if (panX != 0 || panZ != 0) {
            panX = 0;
            panZ = 0;
            forceUpdate = true;
        }
    }



    private void loadExploration() {
        explorationDirty = false;
        explorationReadOnly = false;
        explorationSaveTicks = 0;
        Path file = explorationFile();
        if (!Files.isRegularFile(file)) return;
        try (DataInputStream input = new DataInputStream(new GZIPInputStream(Files.newInputStream(file)))) {
            if (input.readInt() != EXPLORATION_MAGIC) throw new IOException("Invalid explored map signature");
            int schema = input.readInt();
            String storedWorld = input.readUTF();
            if (schema != EXPLORATION_SCHEMA || !activeWorldKey.equals(storedWorld)) {
                explorationReadOnly = true;
                ChaosClient.LOGGER.warn("Unsupported or mismatched explored map; preserving {}", file);
                return;
            }
            int count = input.readInt();
            if (count < 0 || count > MAX_EXPLORED_PIXELS) throw new IOException("Invalid explored pixel count");
            for (int i = 0; i < count; i++) exploredPixels.put(input.readLong(), input.readLong());
        } catch (Exception exception) {
            exploredPixels.clear();
            explorationReadOnly = true;
            ChaosClient.LOGGER.warn("Could not read explored map; preserving {}", file, exception);
        }
    }

    private void saveExploration() {
        if (activeWorldKey.isEmpty() || !explorationDirty || explorationReadOnly) return;
        Path file = explorationFile();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (DataOutputStream output = new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(temp)))) {
                output.writeInt(EXPLORATION_MAGIC);
                output.writeInt(EXPLORATION_SCHEMA);
                output.writeUTF(activeWorldKey);
                output.writeInt(exploredPixels.size());
                for (Map.Entry<Long, Long> entry : exploredPixels.entrySet()) {
                    output.writeLong(entry.getKey());
                    output.writeLong(entry.getValue());
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            explorationDirty = false;
            explorationSaveTicks = 0;
        } catch (IOException exception) {
            ChaosClient.LOGGER.warn("Could not save explored map", exception);
        }
    }

    private Path explorationFile() {
        String id;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(activeWorldKey.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value));
            id = hex.toString();
        } catch (Exception impossible) {
            id = Integer.toHexString(activeWorldKey.hashCode());
        }
        return FabricLoader.getInstance().getConfigDir().resolve("chaosclient/map-exploration")
                .resolve(id + ".dat.gz");
    }

    public List<Waypoint> getWaypoints() { return List.copyOf(waypoints); }

    public void addWaypoint(Minecraft client) {
        if (client.player == null || client.level == null || activeWorldKey.isEmpty()
                || waypointsReadOnly || waypoints.size() >= 128) return;
        int x = client.player.getBlockX(), y = client.player.getBlockY(), z = client.player.getBlockZ();
        for (Waypoint waypoint : waypoints) {
            if (waypoint.x() == x && waypoint.y() == y && waypoint.z() == z) return;
        }
        waypoints.add(new Waypoint("Waypoint " + (waypoints.size() + 1), x, y, z));
        saveWaypoints();
    }

    public boolean removeNearestWaypoint(Minecraft client) {
        if (client.player == null || waypoints.isEmpty()) return false;
        Waypoint nearest = null;
        double best = 64.0D * 64.0D;
        for (Waypoint waypoint : waypoints) {
            double dx = waypoint.x() - client.player.getBlockX();
            double dy = waypoint.y() - client.player.getBlockY();
            double dz = waypoint.z() - client.player.getBlockZ();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < best) { best = distance; nearest = waypoint; }
        }
        if (nearest == null) return false;
        waypoints.remove(nearest);
        saveWaypoints();
        return true;
    }

    private void loadWaypoints() {
        waypointsReadOnly = false;
        if (activeWorldKey.isEmpty()) return;
        Path file = waypointFile();
        if (!Files.isRegularFile(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.has("schema") || root.get("schema").getAsInt() != WAYPOINT_SCHEMA
                    || !root.has("worldKey") || !activeWorldKey.equals(root.get("worldKey").getAsString())
                    || !root.has("waypoints") || !root.get("waypoints").isJsonArray()) {
                waypointsReadOnly = true;
                ChaosClient.LOGGER.warn("Unsupported or mismatched waypoint data; preserving {}", file);
                return;
            }
            JsonArray array = root.getAsJsonArray("waypoints");
            for (JsonElement element : array) {
                if (!element.isJsonObject()) continue;
                JsonObject item = element.getAsJsonObject();
                if (!item.has("name") || !item.has("x") || !item.has("y") || !item.has("z")) continue;
                waypoints.add(new Waypoint(item.get("name").getAsString(), item.get("x").getAsInt(),
                        item.get("y").getAsInt(), item.get("z").getAsInt()));
                if (waypoints.size() >= 128) break;
            }
        } catch (Exception exception) {
            waypoints.clear();
            waypointsReadOnly = true;
            ChaosClient.LOGGER.warn("Could not read waypoint data; preserving {}", file, exception);
        }
    }

    private void saveWaypoints() {
        if (activeWorldKey.isEmpty() || waypointsReadOnly) return;
        Path file = waypointFile();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        JsonObject root = new JsonObject();
        root.addProperty("schema", WAYPOINT_SCHEMA);
        root.addProperty("worldKey", activeWorldKey);
        JsonArray array = new JsonArray();
        for (Waypoint waypoint : waypoints) {
            JsonObject item = new JsonObject();
            item.addProperty("name", waypoint.name());
            item.addProperty("x", waypoint.x());
            item.addProperty("y", waypoint.y());
            item.addProperty("z", waypoint.z());
            array.add(item);
        }
        root.add("waypoints", array);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temp, WAYPOINT_GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            ChaosClient.LOGGER.warn("Could not save waypoint data", exception);
        }
    }

    private Path waypointFile() {
        String id;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(activeWorldKey.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value));
            id = hex.toString();
        } catch (Exception impossible) {
            id = Integer.toHexString(activeWorldKey.hashCode());
        }
        return FabricLoader.getInstance().getConfigDir().resolve("chaosclient/map-waypoints").resolve(id + ".json");
    }

    public static String seedWorldIdentity(Minecraft client) {
        if (client == null || client.level == null) return null;
        if (client.isLocalServer()) {
            if (client.getSingleplayerServer() == null) return null;
        } else if (client.getCurrentServer() == null) {
            return null;
        }
        return worldKey(client);
    }

    private static String worldKey(Minecraft client) {
        String base;
        if (client.isLocalServer()) {
            MinecraftServer server = client.getSingleplayerServer();
            base = server == null ? "singleplayer-unknown"
                    : server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().toString();
        } else if (client.getCurrentServer() != null) {
            base = client.getCurrentServer().ip.toLowerCase(Locale.ROOT);
        } else {
            base = "unknown-server";
        }
        return base + "|" + client.level.dimension();
    }

    private static int toAbgr(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;
        return (alpha << 24) | (blue << 16) | (green << 8) | red;
    }
}
