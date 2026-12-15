package dev.chaosclient.legacy.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.chaosclient.legacy.core.LegacyModule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.util.math.Direction;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.chunk.WorldChunk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class ContainerTracker119 extends LegacyModule {
    private enum Kind {
        CHEST,
        ENDER_CHEST,
        SHULKER,
        CONTAINER
    }

    private enum Status {
        UNKNOWN,
        UNOPENED,
        OPENED,
        REPLACED_OPENED,
        REPLACED_UNOPENED
    }

    private static final int SCHEMA_VERSION = 1;
    private static final double RENDER_DISTANCE = 64.0;
    private static final long PENDING_OPEN_TIMEOUT_NANOS = 3_000_000_000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("container-tracker");

    private static ContainerTracker119 instance;

    private final Map<BlockPos, ContainerRecord> records = new HashMap<>();
    private final Map<BlockPos, Tombstone> tombstones = new HashMap<>();
    private final List<BlockPos> renderPositions = new ArrayList<>();
    private int renderRefreshTicks;
    private boolean activeSingleplayer;

    private String activeWorldKey;
    private Path activeFile;
    private boolean preserveExistingFile;
    private BlockPos pendingOpenPosition;
    private Kind pendingOpenKind;
    private long pendingOpenAt;

    public ContainerTracker119() {
        super("ContainerTracker", true);
        instance = this;
        registerEvents();
    }

    private void registerEvents() {
        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (instance != null) {
                instance.onChunkLoaded(world, chunk);
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk) -> {
            if (instance != null) {
                instance.onChunkUnloaded(world, chunk);
            }
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (instance != null) {
                if (instance.activeSingleplayer) {
                    instance.save();
                } else {
                    instance.markAllUncertainAndSave();
                }
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (instance != null) {
                instance.render(context.matrixStack(), context.consumers(),
                        context.camera().getPos(), context.world());
            }
        });
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK
                .register(client -> {
                    if (instance != null) {
                        instance.ensureWorldLoaded(client);
                        instance.refreshRenderPositions(client);
                    }
                });
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ensureWorldLoaded(client);
    }

    public static void noteContainerInteraction(MinecraftClient client, BlockPos position,
                                                BlockState state) {
        if (instance == null || client == null || client.world == null) {
            return;
        }
        instance.ensureWorldLoaded(client);
        instance.pendingOpenPosition = null;
        instance.pendingOpenKind = null;
        Kind clickedKind = kindOf(state);
        if (instance.activeWorldKey == null || clickedKind == null) {
            return;
        }
        instance.pendingOpenPosition = position.toImmutable();
        instance.pendingOpenKind = clickedKind;
        instance.pendingOpenAt = System.nanoTime();
    }

    public static void onOpenScreenPacket(MinecraftClient client) {
        if (instance == null || client == null || client.world == null
                || instance.pendingOpenPosition == null) {
            return;
        }
        instance.ensureWorldLoaded(client);
        if (instance.activeWorldKey == null) {
            instance.pendingOpenPosition = null;
            return;
        }

        long age = System.nanoTime() - instance.pendingOpenAt;
        BlockPos position = instance.pendingOpenPosition;
        Kind expectedKind = instance.pendingOpenKind;
        instance.pendingOpenPosition = null;
        instance.pendingOpenKind = null;
        boolean matchingScreen = expectedKind == Kind.SHULKER
                ? client.currentScreen instanceof ShulkerBoxScreen
                : client.currentScreen instanceof HandledScreen<?>;
        if (age < 0L || age > PENDING_OPEN_TIMEOUT_NANOS || !matchingScreen) {
            return;
        }

        BlockState state = client.world.getBlockState(position);
        Kind kind = kindOf(state);
        if (kind != null) {
            instance.markOpened(client.world, position, kind, state);
        }
    }

    public static void onServerBlockUpdate(MinecraftClient client, BlockPos position,
                                           BlockState oldState, BlockState newState) {
        if (instance == null || client == null || client.world == null) {
            return;
        }
        instance.ensureWorldLoaded(client);
        if (instance.activeWorldKey == null) {
            return;
        }
        instance.applyServerBlockUpdate(position.toImmutable(), oldState, newState);
    }

    private void ensureWorldLoaded(MinecraftClient client) {
        if (client == null || client.world == null) {
            if (activeWorldKey != null) {
                if (activeSingleplayer) {
                    save();
                } else {
                    markAllUncertainAndSave();
                }
                activeWorldKey = null;
                activeFile = null;
                records.clear();
                tombstones.clear();
                renderPositions.clear();
                pendingOpenPosition = null;
                pendingOpenKind = null;
            }
            return;
        }

        String worldKey = createWorldKey(client);
        if (worldKey == null) {
            if (activeWorldKey != null) {
                if (activeSingleplayer) {
                    save();
                } else {
                    markAllUncertainAndSave();
                }
                activeWorldKey = null;
                activeFile = null;
                records.clear();
                tombstones.clear();
                renderPositions.clear();
                pendingOpenPosition = null;
            }
            return;
        }
        if (worldKey.equals(activeWorldKey)) {
            return;
        }

        if (activeWorldKey != null) {
            if (activeSingleplayer) {
                save();
            } else {
                markAllUncertainAndSave();
            }
        }

        activeWorldKey = worldKey;
        activeSingleplayer = client.isInSingleplayer();
        activeFile = fileFor(worldKey);
        records.clear();
        tombstones.clear();
        renderPositions.clear();
        renderRefreshTicks = 5;
        pendingOpenPosition = null;
        pendingOpenKind = null;
        preserveExistingFile = false;
        load();
    }

    private String createWorldKey(MinecraftClient client) {
        String identity;
        if (client.isInSingleplayer()) {
            MinecraftServer server = client.getServer();
            if (server == null) {
                return null;
            }
            identity = "singleplayer:" + server.getSavePath(WorldSavePath.ROOT)
                    .toAbsolutePath().normalize();
        } else {
            ServerInfo server = client.getCurrentServerEntry();
            if (server == null || server.address == null || server.address.isBlank()) {
                return null;
            }
            identity = "multiplayer:" + server.address.toLowerCase(Locale.ROOT);
        }
        return identity + "|" + client.world.getRegistryKey().getValue();
    }

    private Path fileFor(String worldKey) {
        String fileName = UUID.nameUUIDFromBytes(worldKey.getBytes(StandardCharsets.UTF_8))
                .toString() + ".json";
        return DIRECTORY.resolve(fileName);
    }

    private void onChunkLoaded(ClientWorld world, WorldChunk chunk) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != world) {
            return;
        }
        ensureWorldLoaded(client);
        if (activeWorldKey == null) {
            return;
        }

        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;
        boolean changed = false;

        java.util.Iterator<Map.Entry<BlockPos, ContainerRecord>> iterator =
                records.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, ContainerRecord> entry = iterator.next();
            BlockPos position = entry.getKey();
            if ((position.getX() >> 4) != chunkX || (position.getZ() >> 4) != chunkZ) {
                continue;
            }

            BlockState currentState = chunk.getBlockState(position);
            Kind currentKind = kindOf(currentState);
            if (currentKind == null) {
                iterator.remove();
                changed = true;
            } else {
                ContainerRecord record = entry.getValue();
                String currentBlockId = blockId(currentState);
                if (record.uncertain || record.kind != currentKind
                        || !record.blockId.equals(currentBlockId)) {
                    entry.setValue(ContainerRecord.unknown(currentKind, currentBlockId));
                    changed = true;
                }
            }
        }

        for (BlockPos blockPosition : chunk.getBlockEntities().keySet()) {
            BlockPos position = blockPosition.toImmutable();
            BlockState state = chunk.getBlockState(position);
            Kind kind = kindOf(state);
            if (kind == null) {
                continue;
            }

            String currentBlockId = blockId(state);
            if (!records.containsKey(position)) {
                records.put(position, ContainerRecord.unknown(kind, currentBlockId));
                changed = true;
            }
            if (tombstones.remove(position) != null) {
                changed = true;
            }
        }

        java.util.Iterator<Map.Entry<BlockPos, Tombstone>> tombstoneIterator =
                tombstones.entrySet().iterator();
        while (tombstoneIterator.hasNext()) {
            Map.Entry<BlockPos, Tombstone> entry = tombstoneIterator.next();
            BlockPos position = entry.getKey();
            if ((position.getX() >> 4) != chunkX || (position.getZ() >> 4) != chunkZ) {
                continue;
            }
            BlockState currentState = chunk.getBlockState(position);
            if (!currentState.isAir() && kindOf(currentState) != Kind.SHULKER) {
                tombstoneIterator.remove();
                changed = true;
            }
        }

        if (changed) {
            save();
        }
    }

    private void onChunkUnloaded(ClientWorld world, WorldChunk chunk) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != world || activeWorldKey == null || client.isInSingleplayer()) {
            return;
        }
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;
        boolean changed = false;
        for (Map.Entry<BlockPos, ContainerRecord> entry : records.entrySet()) {
            BlockPos position = entry.getKey();
            if ((position.getX() >> 4) == chunkX && (position.getZ() >> 4) == chunkZ
                    && !entry.getValue().uncertain) {
                entry.getValue().uncertain = true;
                changed = true;
            }
        }
        for (Map.Entry<BlockPos, Tombstone> entry : tombstones.entrySet()) {
            BlockPos position = entry.getKey();
            if ((position.getX() >> 4) == chunkX && (position.getZ() >> 4) == chunkZ
                    && entry.getValue().known) {
                entry.getValue().known = false;
                changed = true;
            }
        }
        if (changed) {
            save();
        }
    }

    private void applyServerBlockUpdate(BlockPos position, BlockState oldState,
                                        BlockState newState) {
        Kind oldKind = kindOf(oldState);
        Kind newKind = kindOf(newState);
        String oldBlockId = blockId(oldState);
        String newBlockId = blockId(newState);
        ContainerRecord existing = records.get(position);

        if (oldKind != null && newKind == null) {
            if (oldKind == Kind.SHULKER && newState.isAir()) {
                boolean known = existing != null && !existing.uncertain
                        && existing.status != Status.UNKNOWN;
                boolean opened = existing != null && (existing.everOpened
                        || existing.previousOpened || existing.status == Status.REPLACED_OPENED);
                tombstones.put(position, new Tombstone(known, opened));
            } else {
                tombstones.remove(position);
            }
            records.remove(position);
            save();
            return;
        }

        if (newKind == null) {
            if (!newState.isAir() && tombstones.remove(position) != null) {
                save();
            }
            return;
        }

        boolean sameContainer = oldKind == newKind && oldBlockId.equals(newBlockId);
        if (sameContainer) {
            if (existing == null) {
                records.put(position, ContainerRecord.unknown(newKind, newBlockId));
                save();
            }
            return;
        }

        if (oldKind == Kind.SHULKER && newKind == Kind.SHULKER) {
            boolean known = existing != null && !existing.uncertain
                    && existing.status != Status.UNKNOWN;
            boolean opened = existing != null && (existing.everOpened
                        || existing.previousOpened || existing.status == Status.REPLACED_OPENED);
            tombstones.put(position, new Tombstone(known, opened));
        }

        if (newKind == Kind.SHULKER) {
            Tombstone previous = tombstones.remove(position);
            if (previous != null) {
                records.put(position, ContainerRecord.replaced(newBlockId,
                        previous.known, previous.opened));
            } else {
                records.put(position, ContainerRecord.unopened(newKind, newBlockId));
            }
        } else {
            tombstones.remove(position);
            records.put(position, ContainerRecord.unopened(newKind, newBlockId));
        }
        save();
    }

    private void markOpened(ClientWorld world, BlockPos position, Kind kind, BlockState state) {
        markOpenedSingle(position, kind, state);
        if (kind != Kind.CHEST || !(state.getBlock() instanceof ChestBlock)) {
            return;
        }

        ChestType chestType = state.get(ChestBlock.CHEST_TYPE);
        if (chestType == ChestType.SINGLE) {
            return;
        }

        for (Direction direction : new Direction[]{
                Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            BlockPos neighborPosition = position.offset(direction);
            BlockState neighborState = world.getBlockState(neighborPosition);
            if (neighborState.getBlock() == state.getBlock()
                    && neighborState.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE
                    && neighborState.get(ChestBlock.CHEST_TYPE) != chestType
                    && neighborState.get(ChestBlock.FACING) == state.get(ChestBlock.FACING)) {
                markOpenedSingle(neighborPosition, Kind.CHEST, neighborState);
                break;
            }
        }
    }

    private void markOpenedSingle(BlockPos position, Kind kind, BlockState state) {
        String blockId = blockId(state);
        ContainerRecord record = records.get(position);
        if (record == null || record.kind != kind || !record.blockId.equals(blockId)
                || record.uncertain) {
            record = ContainerRecord.unknown(kind, blockId);
            records.put(position, record);
        }
        record.status = Status.OPENED;
        record.everOpened = true;
        record.uncertain = false;
        save();
    }

    private void markAllUncertainAndSave() {
        boolean changed = false;
        for (ContainerRecord record : records.values()) {
            if (!record.uncertain) {
                record.uncertain = true;
                changed = true;
            }
        }
        for (Tombstone tombstone : tombstones.values()) {
            if (tombstone.known) {
                tombstone.known = false;
                changed = true;
            }
        }
        if (changed) {
            save();
        }
    }

    private void load() {
        if (activeFile == null || !Files.exists(activeFile)) {
            return;
        }

        try {
            JsonObject root = GSON.fromJson(
                    Files.readString(activeFile, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null || !root.has("worldKey")
                    || !activeWorldKey.equals(root.get("worldKey").getAsString())
                    || (root.has("schemaVersion")
                        && root.get("schemaVersion").getAsInt() > SCHEMA_VERSION)) {
                preserveExistingFile = true;
                return;
            }

            JsonElement savedRecords = root.get("records");
            if (savedRecords != null && savedRecords.isJsonArray()) {
                for (JsonElement element : savedRecords.getAsJsonArray()) {
                    if (!element.isJsonObject()) continue;
                    JsonObject object = element.getAsJsonObject();
                    BlockPos position = readPosition(object);
                    Kind kind = enumValue(Kind.class, object, "kind", null);
                    Status status = enumValue(Status.class, object, "status", Status.UNKNOWN);
                    if (position == null || kind == null) continue;
                    ContainerRecord record = new ContainerRecord(kind,
                            stringValue(object, "blockId", ""), status,
                            booleanValue(object, "everOpened", false),
                            booleanValue(object, "uncertain", false),
                            booleanValue(object, "replaced", false),
                            booleanValue(object, "previousOpened", false));
                    records.put(position, record);
                }
            }

            JsonElement savedTombstones = root.get("tombstones");
            if (savedTombstones != null && savedTombstones.isJsonArray()) {
                for (JsonElement element : savedTombstones.getAsJsonArray()) {
                    if (!element.isJsonObject()) continue;
                    JsonObject object = element.getAsJsonObject();
                    BlockPos position = readPosition(object);
                    if (position == null) continue;
                    tombstones.put(position, new Tombstone(
                            booleanValue(object, "known", false),
                            booleanValue(object, "opened", false)));
                }
            }
        } catch (Exception exception) {
            preserveExistingFile = true;
            System.err.println("[Chaos Client] Container history could not be loaded; "
                    + "the original file is preserved: " + exception.getMessage());
        }
    }

    private void save() {
        if (activeFile == null || preserveExistingFile) {
            return;
        }

        Path temporaryFile = activeFile.resolveSibling(activeFile.getFileName() + ".tmp");
        try {
            Files.createDirectories(activeFile.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("schemaVersion", SCHEMA_VERSION);
            root.addProperty("worldKey", activeWorldKey);

            JsonArray savedRecords = new JsonArray();
            for (Map.Entry<BlockPos, ContainerRecord> entry : records.entrySet()) {
                JsonObject object = writePosition(entry.getKey());
                ContainerRecord record = entry.getValue();
                object.addProperty("kind", record.kind.name());
                object.addProperty("blockId", record.blockId);
                object.addProperty("status", record.status.name());
                object.addProperty("everOpened", record.everOpened);
                object.addProperty("uncertain", record.uncertain);
                object.addProperty("replaced", record.replaced);
                object.addProperty("previousOpened", record.previousOpened);
                savedRecords.add(object);
            }
            root.add("records", savedRecords);

            JsonArray savedTombstones = new JsonArray();
            for (Map.Entry<BlockPos, Tombstone> entry : tombstones.entrySet()) {
                JsonObject object = writePosition(entry.getKey());
                object.addProperty("known", entry.getValue().known);
                object.addProperty("opened", entry.getValue().opened);
                savedTombstones.add(object);
            }
            root.add("tombstones", savedTombstones);

            Files.writeString(temporaryFile, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, activeFile, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, activeFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            System.err.println("[Chaos Client] Container history could not be saved: "
                    + exception.getMessage());
        }
    }

    private void refreshRenderPositions(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            renderPositions.clear();
            renderRefreshTicks = 0;
            return;
        }
        if (++renderRefreshTicks < 5) {
            return;
        }
        renderRefreshTicks = 0;
        renderPositions.clear();

        Vec3d playerPosition = client.player.getPos();
        double maxDistanceSquared = RENDER_DISTANCE * RENDER_DISTANCE;
        for (BlockPos position : records.keySet()) {
            double dx = position.getX() + 0.5 - playerPosition.x;
            double dy = position.getY() + 0.5 - playerPosition.y;
            double dz = position.getZ() + 0.5 - playerPosition.z;
            if (dx * dx + dy * dy + dz * dz <= maxDistanceSquared) {
                renderPositions.add(position);
            }
        }
    }

    private void render(MatrixStack matrices, VertexConsumerProvider consumers,
                        Vec3d cameraPosition, ClientWorld world) {
        if (!isEnabled() || matrices == null || consumers == null
                || cameraPosition == null || world == null) {
            return;
        }

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        matrices.push();
        matrices.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        for (BlockPos position : renderPositions) {
            ContainerRecord record = records.get(position);
            if (record == null) {
                continue;
            }
            double dx = position.getX() + 0.5 - cameraPosition.x;
            double dy = position.getY() + 0.5 - cameraPosition.y;
            double dz = position.getZ() + 0.5 - cameraPosition.z;
            if (dx * dx + dy * dy + dz * dz > RENDER_DISTANCE * RENDER_DISTANCE) {
                continue;
            }

            if (kindOf(world.getBlockState(position)) != record.kind) {
                continue;
            }

            float[] color = colorFor(record);
            WorldRenderer.drawBox(matrices, lines,
                    position.getX() + 0.003, position.getY() + 0.003, position.getZ() + 0.003,
                    position.getX() + 0.997, position.getY() + 0.997, position.getZ() + 0.997,
                    color[0], color[1], color[2], color[3]);
        }

        matrices.pop();
    }

    private static float[] colorFor(ContainerRecord record) {
        if (record.kind == Kind.ENDER_CHEST) {
            return new float[]{0.06F, 0.06F, 0.06F, 0.95F};
        }

        if (record.status == Status.UNKNOWN) {
            return new float[]{0.55F, 0.55F, 0.55F, 0.9F};
        }

        if (record.kind != Kind.SHULKER) {
            return switch (record.status) {
                case OPENED -> new float[]{1.0F, 0.78F, 0.08F, 0.95F};
                case REPLACED_OPENED -> new float[]{1.0F, 0.12F, 0.12F, 0.95F};
                case REPLACED_UNOPENED -> new float[]{1.0F, 1.0F, 1.0F, 0.95F};
                default -> new float[]{0.08F, 0.9F, 0.18F, 0.95F};
            };
        }

        return switch (record.status) {
            case OPENED -> new float[]{0.12F, 0.48F, 1.0F, 0.95F};
            case REPLACED_OPENED -> new float[]{1.0F, 0.12F, 0.12F, 0.95F};
            case REPLACED_UNOPENED -> new float[]{1.0F, 1.0F, 1.0F, 0.95F};
            default -> new float[]{0.65F, 0.2F, 0.95F, 0.95F};
        };
    }

    private static Kind kindOf(BlockState state) {
        Block block = state.getBlock();
        if (state.isOf(Blocks.ENDER_CHEST)) {
            return Kind.ENDER_CHEST;
        }
        if (block instanceof ShulkerBoxBlock) {
            return Kind.SHULKER;
        }
        if (block instanceof ChestBlock) {
            return Kind.CHEST;
        }

        String id = blockId(state);
        if (id.equals("minecraft:barrel")
                || id.equals("minecraft:furnace")
                || id.equals("minecraft:blast_furnace")
                || id.equals("minecraft:smoker")
                || id.equals("minecraft:dispenser")
                || id.equals("minecraft:dropper")
                || id.equals("minecraft:hopper")
                || id.equals("minecraft:brewing_stand")
                || id.equals("minecraft:chiseled_bookshelf")) {
            return Kind.CONTAINER;
        }
        return null;
    }

    private static String blockId(BlockState state) {
        return Registry.BLOCK.getId(state.getBlock()).toString();
    }

    private static JsonObject writePosition(BlockPos position) {
        JsonObject object = new JsonObject();
        object.addProperty("x", position.getX());
        object.addProperty("y", position.getY());
        object.addProperty("z", position.getZ());
        return object;
    }

    private static BlockPos readPosition(JsonObject object) {
        if (!object.has("x") || !object.has("y") || !object.has("z")) {
            return null;
        }
        return new BlockPos(object.get("x").getAsInt(),
                object.get("y").getAsInt(), object.get("z").getAsInt());
    }

    private static String stringValue(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive()
                ? value.getAsString() : fallback;
    }

    private static boolean booleanValue(JsonObject object, String key, boolean fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive()
                ? value.getAsBoolean() : fallback;
    }

    private static <T extends Enum<T>> T enumValue(Class<T> type, JsonObject object,
                                                   String key, T fallback) {
        try {
            return Enum.valueOf(type, stringValue(object, key, fallback == null ? "" : fallback.name()));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }

    private static final class ContainerRecord {
        private final Kind kind;
        private final String blockId;
        private Status status;
        private boolean everOpened;
        private boolean uncertain;
        private boolean replaced;
        private boolean previousOpened;

        private ContainerRecord(Kind kind, String blockId, Status status, boolean everOpened,
                                boolean uncertain, boolean replaced, boolean previousOpened) {
            this.kind = kind;
            this.blockId = blockId;
            this.status = status;
            this.everOpened = everOpened;
            this.uncertain = uncertain;
            this.replaced = replaced;
            this.previousOpened = previousOpened;
        }

        private static ContainerRecord unknown(Kind kind, String blockId) {
            return new ContainerRecord(kind, blockId, Status.UNKNOWN,
                    false, false, false, false);
        }

        private static ContainerRecord unopened(Kind kind, String blockId) {
            return new ContainerRecord(kind, blockId, Status.UNOPENED,
                    false, false, false, false);
        }

        private static ContainerRecord replaced(String blockId, boolean known, boolean opened) {
            Status status = !known ? Status.UNKNOWN
                    : opened ? Status.REPLACED_OPENED : Status.REPLACED_UNOPENED;
            return new ContainerRecord(Kind.SHULKER, blockId, status,
                    false, false, true, opened);
        }
    }

    private static final class Tombstone {
        private boolean known;
        private final boolean opened;

        private Tombstone(boolean known, boolean opened) {
            this.known = known;
            this.opened = opened;
        }
    }
}
