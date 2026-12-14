package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.ChaosClient119;
import dev.chaosclient.legacy.core.LegacyModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3f;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;

public final class Minimap119 extends LegacyModule {
    private static final Gson WAYPOINT_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int WAYPOINT_SCHEMA = 1;
    private static final Path WAYPOINT_DIRECTORY = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("map-waypoints");
    private record Waypoint(String name, int x, int y, int z) {}
    private static final int MAP_SIZE = 128;
    private static final int MAP_RADIUS = MAP_SIZE / 2;
    private static final int UPDATE_INTERVAL_TICKS = 10;
    private static final int UNKNOWN_CHUNK_COLOR = 0x30343A;

    private static final int[] ZOOM_LEVELS = {1, 2, 4, 8};
    private static Minimap119 instance;

    private NativeImageBackedTexture texture;
    private Identifier textureId;
    private ClientWorld lastWorld;
    private BlockPos lastCenter;
    private int updateTicks;
    private int zoomIndex;
    private int panX;
    private int panZ;
    private boolean forceUpdate = true;
    private final List<Waypoint> waypoints = new ArrayList<>();
    private String activeWorldKey;
    private Path activeWaypointFile;
    private boolean waypointDataReadOnly;

    public Minimap119() {
        super("Minimap", true);
        instance = this;
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (instance != null) {
                instance.closeTexture();
            }
        });
    }

    @Override
    protected void onEnable() {
        forceUpdate = true;
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            lastWorld = null;
            lastCenter = null;
            updateTicks = 0;
            forceUpdate = true;
            return;
        }

        ensureWaypointsLoaded(client);
        BlockPos playerPosition = client.player.getBlockPos();
        boolean playerMoved = lastCenter == null || !lastCenter.equals(playerPosition);
        boolean worldChanged = client.world != lastWorld;
        updateTicks++;
        if (texture == null || worldChanged || forceUpdate
                || (playerMoved && updateTicks >= UPDATE_INTERVAL_TICKS)
                || updateTicks >= 40) {
            updateTicks = 0;
            forceUpdate = false;
            updateMap(client);
        }
    }

    public static void zoomIn() {
        if (instance != null && instance.zoomIndex < ZOOM_LEVELS.length - 1) {
            instance.zoomIndex++;
            instance.forceUpdate = true;
        }
    }

    public static void zoomOut() {
        if (instance != null && instance.zoomIndex > 0) {
            instance.zoomIndex--;
            instance.forceUpdate = true;
        }
    }

    public static int getBlocksPerPixel() {
        return instance == null ? 1 : ZOOM_LEVELS[instance.zoomIndex];
    }

    public static void pan(int horizontal, int vertical) {
        if (instance == null) {
            return;
        }
        int step = MAP_RADIUS / 2 * ZOOM_LEVELS[instance.zoomIndex];
        instance.panX += horizontal * step;
        instance.panZ += vertical * step;
        instance.forceUpdate = true;
    }

    public static void resetPan() {
        if (instance != null && (instance.panX != 0 || instance.panZ != 0)) {
            instance.panX = 0;
            instance.panZ = 0;
            instance.forceUpdate = true;
        }
    }

    private void updateMap(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            return;
        }

        ensureTexture(client);
        NativeImage image = texture == null ? null : texture.getImage();
        if (image == null) {
            return;
        }

        BlockPos playerPosition = client.player.getBlockPos();
        int centerX = playerPosition.getX() + panX;
        int centerZ = playerPosition.getZ() + panZ;
        int blocksPerPixel = ZOOM_LEVELS[zoomIndex];

        Map<Long, Boolean> loadedChunks = new HashMap<>();
        for (int pixelZ = 0; pixelZ < MAP_SIZE; pixelZ++) {
            int worldZ = centerZ + (pixelZ - MAP_RADIUS) * blocksPerPixel;
            int previousHeight = Integer.MIN_VALUE;

            for (int pixelX = 0; pixelX < MAP_SIZE; pixelX++) {
                int worldX = centerX + (pixelX - MAP_RADIUS) * blocksPerPixel;
                int chunkX = worldX >> 4;
                int chunkZ = worldZ >> 4;
                long chunkKey = ((long) chunkX << 32) ^ (chunkZ & 0xFFFFFFFFL);
                boolean chunkLoaded = loadedChunks.computeIfAbsent(
                        chunkKey, ignored -> world.isChunkLoaded(chunkX, chunkZ));

                if (!chunkLoaded) {
                    image.setColor(pixelX, pixelZ, toAbgr(UNKNOWN_CHUNK_COLOR));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                int surfaceY = world.getTopY(
                        Heightmap.Type.WORLD_SURFACE, worldX, worldZ) - 1;
                if (surfaceY < world.getBottomY()) {
                    image.setColor(pixelX, pixelZ, toAbgr(0x20252B));
                    previousHeight = Integer.MIN_VALUE;
                    continue;
                }

                BlockPos surfacePosition = new BlockPos(worldX, surfaceY, worldZ);
                BlockState state = world.getBlockState(surfacePosition);
                MapColor mapColor = state.getMapColor(world, surfacePosition);

                MapColor.Brightness brightness = MapColor.Brightness.NORMAL;
                if (previousHeight != Integer.MIN_VALUE) {
                    int heightDelta = surfaceY - previousHeight;
                    if (heightDelta > 1) {
                        brightness = MapColor.Brightness.HIGH;
                    } else if (heightDelta < -1) {
                        brightness = MapColor.Brightness.LOW;
                    }
                }

                image.setColor(pixelX, pixelZ,
                        toAbgr(mapColor.getRenderColor(brightness)));
                previousHeight = surfaceY;
            }
        }

        texture.upload();
        lastWorld = world;
        lastCenter = playerPosition.toImmutable();
    }

    private void ensureTexture(MinecraftClient client) {
        if (texture != null && textureId != null) {
            return;
        }

        texture = new NativeImageBackedTexture(MAP_SIZE, MAP_SIZE, true);
        textureId = client.getTextureManager()
                .registerDynamicTexture("chaosclient_minimap", texture);
    }

    private void closeTexture() {
        if (texture != null) {
            texture.close();
            texture = null;
            textureId = null;
        }
    }

    public static void renderHud(MatrixStack matrices) {
        if (instance == null || !instance.isEnabled()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null
                || instance.textureId == null) {
            return;
        }

        int x = client.getWindow().getScaledWidth() - MAP_SIZE - 10;
        int y = 10;
        renderMap(matrices, x, y, MAP_SIZE);
        client.textRenderer.drawWithShadow(matrices,
                client.player.getBlockPos().getX() + "  " + client.player.getBlockPos().getZ(),
                x, y + MAP_SIZE + 3, 0xFFE6E6E6);
    }

    public static void renderFullMap(MatrixStack matrices, int x, int y, int size) {
        if (instance == null || instance.textureId == null) {
            return;
        }
        renderMap(matrices, x, y, size);
    }

    private static void renderMap(MatrixStack matrices, int x, int y, int size) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (instance == null || instance.textureId == null) {
            return;
        }

        DrawableHelper.fill(matrices, x - 3, y - 3, x + size + 3, y + size + 3,
                0xD0101217);
        client.getTextureManager().bindTexture(instance.textureId);
        DrawableHelper.drawTexture(matrices, x, y, size, size,
                0.0F, 0.0F, MAP_SIZE, MAP_SIZE, MAP_SIZE, MAP_SIZE);

        if (client.player != null) {
            int scale = ZOOM_LEVELS[instance.zoomIndex];
            int markerX = x + size / 2 - (instance.panX / scale) * size / MAP_SIZE;
            int markerY = y + size / 2 - (instance.panZ / scale) * size / MAP_SIZE;
            if (markerX >= x && markerX < x + size && markerY >= y && markerY < y + size) {
                matrices.push();
                matrices.translate(markerX, markerY, 0.0D);
                matrices.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(
                        client.player.getYaw() + 180.0F));
                DrawableHelper.fill(matrices, -2, -2, 3, 3, 0xFFFF4655);
                DrawableHelper.fill(matrices, -1, -6, 2, -2, 0xFFFF4655);
                matrices.pop();
            }

            int centerX = client.player.getBlockPos().getX() + instance.panX;
            int centerZ = client.player.getBlockPos().getZ() + instance.panZ;
            for (Waypoint waypoint : instance.waypoints) {
                int waypointX = x + size / 2 + (int) Math.round((waypoint.x() - centerX)
                        * (double) size / MAP_SIZE / scale);
                int waypointY = y + size / 2 + (int) Math.round((waypoint.z() - centerZ)
                        * (double) size / MAP_SIZE / scale);
                if (waypointX < x || waypointX >= x + size || waypointY < y || waypointY >= y + size) continue;
                DrawableHelper.fill(matrices, waypointX - 3, waypointY - 3,
                        waypointX + 4, waypointY + 4, 0xFFFFD60A);
                client.textRenderer.drawWithShadow(matrices, waypoint.name(),
                        waypointX + 5, waypointY - 4, 0xFFFFE7A3);
            }
        }
    }


    public static void addWaypoint(MinecraftClient client) {
        if (instance == null || client.player == null || client.world == null) return;
        instance.ensureWaypointsLoaded(client);
        if (instance.activeWorldKey == null || instance.waypointDataReadOnly
                || instance.waypoints.size() >= 128) return;
        int x = client.player.getBlockPos().getX();
        int y = client.player.getBlockPos().getY();
        int z = client.player.getBlockPos().getZ();
        for (Waypoint waypoint : instance.waypoints) {
            if (waypoint.x() == x && waypoint.y() == y && waypoint.z() == z) return;
        }
        instance.waypoints.add(new Waypoint("Waypoint " + (instance.waypoints.size() + 1), x, y, z));
        instance.saveWaypoints();
    }

    public static boolean removeNearestWaypoint(MinecraftClient client) {
        if (instance == null || client.player == null || instance.waypoints.isEmpty()) return false;
        Waypoint nearest = null;
        double best = 64.0D * 64.0D;
        for (Waypoint waypoint : instance.waypoints) {
            double dx = waypoint.x() - client.player.getBlockPos().getX();
            double dy = waypoint.y() - client.player.getBlockPos().getY();
            double dz = waypoint.z() - client.player.getBlockPos().getZ();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < best) { best = distance; nearest = waypoint; }
        }
        if (nearest == null) return false;
        instance.waypoints.remove(nearest);
        instance.saveWaypoints();
        return true;
    }

    public static int getWaypointCount() {
        return instance == null ? 0 : instance.waypoints.size();
    }

    private void ensureWaypointsLoaded(MinecraftClient client) {
        String key = createWaypointWorldKey(client);
        if (key == null || key.equals(activeWorldKey)) return;
        saveWaypoints();
        waypoints.clear();
        activeWorldKey = key;
        activeWaypointFile = WAYPOINT_DIRECTORY.resolve(
                UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString() + ".json");
        waypointDataReadOnly = false;
        if (!Files.isRegularFile(activeWaypointFile)) return;
        try {
            JsonObject root = new com.google.gson.JsonParser().parse(
                    Files.readString(activeWaypointFile, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.has("schema") || root.get("schema").getAsInt() != WAYPOINT_SCHEMA
                    || !root.has("worldKey") || !key.equals(root.get("worldKey").getAsString())
                    || !root.has("waypoints") || !root.get("waypoints").isJsonArray()) {
                waypointDataReadOnly = true;
                ChaosClient119.LOGGER.warn("Unsupported waypoint data; preserving {}", activeWaypointFile);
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
            waypointDataReadOnly = true;
            ChaosClient119.LOGGER.warn("Could not read waypoint data; preserving {}", activeWaypointFile, exception);
        }
    }

    private void saveWaypoints() {
        if (activeWorldKey == null || activeWaypointFile == null || waypointDataReadOnly) return;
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
        Path temp = activeWaypointFile.resolveSibling(activeWaypointFile.getFileName() + ".tmp");
        try {
            Files.createDirectories(activeWaypointFile.getParent());
            Files.writeString(temp, WAYPOINT_GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temp, activeWaypointFile, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, activeWaypointFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            ChaosClient119.LOGGER.warn("Could not save waypoint data", exception);
        }
    }

    private static String createWaypointWorldKey(MinecraftClient client) {
        String identity;
        if (client.isInSingleplayer()) {
            MinecraftServer server = client.getServer();
            if (server == null) return null;
            identity = "singleplayer:" + server.getSavePath(WorldSavePath.ROOT)
                    .toAbsolutePath().normalize();
        } else {
            ServerInfo server = client.getCurrentServerEntry();
            if (server == null || server.address == null || server.address.isBlank()) return null;
            identity = "multiplayer:" + server.address.toLowerCase(Locale.ROOT);
        }
        return identity + "|" + client.world.getRegistryKey().getValue();
    }

    private static int toAbgr(int rgb) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        return 0xFF000000 | (blue << 16) | (green << 8) | red;
    }
}
