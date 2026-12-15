package dev.chaosclient.v264.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import dev.chaosclient.v264.ChaosClient264;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class ContainerTracker264 extends ClientModule264 {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final long PENDING_OPEN_NANOS = 3_000_000_000L;
    private static final double RENDER_DISTANCE_SQUARED = 64.0D * 64.0D;
    private static ContainerTracker264 instance;

    private enum Kind { CHEST, ENDER_CHEST, SHULKER, CONTAINER }
    private enum Status { UNOPENED, OPENED, UNKNOWN, REPLACED_OPENED, REPLACED_UNOPENED }

    private static final class Entry {
        private final BlockPos pos;
        private Kind kind;
        private Status status;
        private boolean everOpened;
        private String blockId;

        private Entry(BlockPos pos, Kind kind, Status status, boolean everOpened, String blockId) {
            this.pos = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
            this.kind = kind;
            this.status = status;
            this.everOpened = everOpened;
            this.blockId = blockId;
        }
    }

    private record Marker(BlockPos pos, int color) {}

    private final Map<BlockPos, Entry> entries = new HashMap<>();
    private volatile List<Marker> renderMarkers = List.of();
    private volatile boolean renderActive;
    private ClientLevel activeLevel;
    private boolean activeSingleplayer;
    private String activeWorldKey = "";
    private BlockPos pendingOpenPos;
    private Kind pendingOpenKind;
    private ClientLevel pendingOpenLevel;
    private long pendingOpenExpires;
    private boolean dirty;
    private boolean dataReadOnly;
    private int saveTicks;

    public ContainerTracker264() {
        super("ContainerTracker", "Track observed chest and shulker history", ModuleCategory264.WORLD);
        setEnabled(true);
        instance = this;
        ClientChunkEvents.CHUNK_LOAD.register(this::onChunkLoad);
        ClientChunkEvents.CHUNK_UNLOAD.register(this::onChunkUnload);
        ClientTickEvents.END_CLIENT_TICK.register(this::tickTracking);
        LevelRenderEvents.BEFORE_GIZMOS.register(this::renderMarkers);
    }

    public static ContainerTracker264 getInstance() {
        return instance;
    }

    @Override
    protected void onDisable() {
        renderActive = false;
        if (!activeSingleplayer) markAllUncertain();
        clearPendingOpen();
        save();
        renderMarkers = List.of();
    }

    @Override
    protected void onEnable() {
        renderActive = true;
        renderMarkers = List.of();
    }

    public void capturePendingOpen(ClientLevel level, BlockPos pos) {
        clearPendingOpen();
        if (!isEnabled()) return;
        if (level == null || pos == null) return;
        Kind kind = kindOf(level.getBlockState(pos));
        if (kind == null) return;

        pendingOpenPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
        pendingOpenKind = kind;
        pendingOpenLevel = level;
        pendingOpenExpires = System.nanoTime() + PENDING_OPEN_NANOS;
    }

    public void confirmOpenScreen(Minecraft client) {
        if (pendingOpenPos == null || pendingOpenLevel == null
                || System.nanoTime() > pendingOpenExpires
                || client.level != pendingOpenLevel
                || !(client.gui.screen() instanceof AbstractContainerScreen<?>)) {
            clearPendingOpen();
            return;
        }

        boolean matchingScreen = pendingOpenKind == Kind.SHULKER
                ? client.gui.screen() instanceof ShulkerBoxScreen
                : !(client.gui.screen() instanceof ShulkerBoxScreen);
        if (matchingScreen) {
            markOpened(pendingOpenLevel, pendingOpenPos);
        }
        clearPendingOpen();
    }

    public void observeBlockUpdate(ClientLevel level, BlockPos pos,
                                   BlockState oldState, BlockState newState) {
        if (!isEnabled() || level == null || pos == null || level != activeLevel) return;

        Kind oldKind = kindOf(oldState);
        Kind newKind = kindOf(newState);
        Entry previous = entries.get(pos);

        if (oldKind != null && newKind == null) {
            if (oldKind == Kind.SHULKER) {
                if (previous == null) {
                    previous = new Entry(pos, Kind.SHULKER, Status.UNKNOWN, false, blockId(oldState));
                    entries.put(new BlockPos(pos.getX(), pos.getY(), pos.getZ()), previous);
                } else if (previous.status != Status.UNKNOWN) {
                    previous.status = previous.everOpened ? Status.REPLACED_OPENED : Status.REPLACED_UNOPENED;
                }
            } else {
                entries.remove(pos);
            }
            dirty = true;
            return;
        }

        if (newKind == null) return;

        String newId = blockId(newState);
        if (oldKind == newKind && previous != null && newId.equals(previous.blockId)) {
            return;
        }

        if (oldKind == Kind.SHULKER && newKind == Kind.SHULKER) {
            boolean known = previous != null && previous.status != Status.UNKNOWN;
            boolean opened = known && previous.everOpened;
            Status status = !known ? Status.UNKNOWN
                    : opened ? Status.REPLACED_OPENED : Status.REPLACED_UNOPENED;
            entries.put(new BlockPos(pos.getX(), pos.getY(), pos.getZ()),
                    new Entry(pos, Kind.SHULKER, status, opened, newId));
            dirty = true;
            return;
        }

        if (oldKind == null && newKind == Kind.SHULKER && previous != null
                && previous.kind == Kind.SHULKER
                && (previous.status == Status.REPLACED_OPENED
                    || previous.status == Status.REPLACED_UNOPENED)) {
            entries.put(new BlockPos(pos.getX(), pos.getY(), pos.getZ()),
                    new Entry(pos, Kind.SHULKER, previous.status, previous.everOpened, newId));
            dirty = true;
            return;
        }

        boolean opened = previous != null && previous.kind == newKind
                && previous.status != Status.UNKNOWN && previous.everOpened;
        Entry next = new Entry(pos, newKind, opened ? Status.OPENED : Status.UNOPENED, opened, newId);
        entries.put(new BlockPos(pos.getX(), pos.getY(), pos.getZ()), next);
        dirty = true;
    }

    private void tickTracking(Minecraft client) {
        if (!isEnabled()) return;
        if (client.level == null) {
            if (activeLevel != null) {
                if (!activeSingleplayer) markAllUncertain();
                save();
            }
            activeLevel = null;
            activeSingleplayer = false;
            activeWorldKey = "";
            entries.clear();
            renderMarkers = List.of();
            clearPendingOpen();
            return;
        }

        String worldKey = worldKey(client);
        if (activeLevel != client.level || !worldKey.equals(activeWorldKey)) {
            if (activeLevel != null && !activeSingleplayer) markAllUncertain();
            save();
            entries.clear();
            renderMarkers = List.of();
            activeLevel = client.level;
            activeSingleplayer = client.isLocalServer();
            activeWorldKey = worldKey;
            load();
            clearPendingOpen();
        }

        if (pendingOpenPos != null && System.nanoTime() > pendingOpenExpires) {
            clearPendingOpen();
        }

        if (dirty && ++saveTicks >= 40) {
            save();
        }
        if (client.player == null) {
            renderMarkers = List.of();
            return;
        }
        rebuildRenderMarkers(client);
    }

    private void markAllUncertain() {
        boolean changed = false;
        for (Entry entry : entries.values()) {
            if (entry.status != Status.UNKNOWN || entry.everOpened) {
                entry.status = Status.UNKNOWN;
                entry.everOpened = false;
                changed = true;
            }
        }
        if (changed) dirty = true;
    }

    private void onChunkLoad(ClientLevel world, LevelChunk chunk) {
        if (!isEnabled()) return;
        Minecraft client = Minecraft.getInstance();
        if (world != client.level) return;
        if (activeLevel != world) {
            if (activeLevel != null && !activeSingleplayer) markAllUncertain();
            save();
            entries.clear();
            renderMarkers = List.of();
            activeLevel = world;
            activeSingleplayer = client.isLocalServer();
            activeWorldKey = worldKey(client);
            load();
        }

        int chunkX = chunk.getPos().x();
        int chunkZ = chunk.getPos().z();
        boolean changed = false;
        java.util.Iterator<Map.Entry<BlockPos, Entry>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Entry> tracked = iterator.next();
            BlockPos pos = tracked.getKey();
            if ((pos.getX() >> 4) != chunkX || (pos.getZ() >> 4) != chunkZ) continue;

            Entry previous = tracked.getValue();
            BlockState currentState = chunk.getBlockState(pos);
            Kind currentKind = kindOf(currentState);
            if (currentKind != null && (previous.status == Status.REPLACED_OPENED
                    || previous.status == Status.REPLACED_UNOPENED)) {
                previous.kind = currentKind;
                previous.blockId = blockId(currentState);
                previous.status = Status.UNKNOWN;
                previous.everOpened = false;
                changed = true;
                continue;
            }
            if (currentKind == null) {
                if (previous.kind == Kind.SHULKER) {
                    if (previous.status != Status.REPLACED_OPENED
                            && previous.status != Status.REPLACED_UNOPENED
                            && (previous.status != Status.UNKNOWN || previous.everOpened)) {
                        previous.status = Status.UNKNOWN;
                        previous.everOpened = false;
                        changed = true;
                    }
                } else {
                    iterator.remove();
                    changed = true;
                }
                continue;
            }

            String currentId = blockId(currentState);
            if (currentKind != previous.kind || !currentId.equals(previous.blockId)) {
                previous.kind = currentKind;
                previous.blockId = currentId;
                previous.status = Status.UNKNOWN;
                previous.everOpened = false;
                changed = true;
            }
            // A changed/missing block discovered only on chunk reload is not
            // proof of a shulker replacement. Only live block updates may do that.
        }

        for (Map.Entry<BlockPos, BlockEntity> blockEntityEntry : chunk.getBlockEntities().entrySet()) {
            BlockPos originalPos = blockEntityEntry.getKey();
            BlockPos pos = new BlockPos(originalPos.getX(), originalPos.getY(), originalPos.getZ());
            BlockState state = chunk.getBlockState(pos);
            Kind kind = kindOf(state);
            if (kind == null || entries.containsKey(pos)) continue;
            entries.put(pos, new Entry(pos, kind, Status.UNKNOWN, false, blockId(state)));
            changed = true;
        }

        if (changed) {
            dirty = true;
            save();
        }
        rebuildRenderMarkers(client);
    }

    private void onChunkUnload(ClientLevel world, LevelChunk chunk) {
        if (!isEnabled()) return;
        Minecraft client = Minecraft.getInstance();
        if (world != client.level || world != activeLevel) return;

        if (!activeSingleplayer) {
            int chunkX = chunk.getPos().x();
            int chunkZ = chunk.getPos().z();
            boolean changed = false;
            for (Entry entry : entries.values()) {
                if ((entry.pos.getX() >> 4) == chunkX && (entry.pos.getZ() >> 4) == chunkZ
                        && (entry.status != Status.UNKNOWN || entry.everOpened)) {
                    entry.status = Status.UNKNOWN;
                    entry.everOpened = false;
                    changed = true;
                }
            }
            if (changed) {
                dirty = true;
                save();
            }
        }
        rebuildRenderMarkers(client);
    }

    private void markOpened(ClientLevel world, BlockPos pos) {
        markOpenedSingle(world, pos);
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock
                && state.hasProperty(ChestBlock.TYPE)
                && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            Direction partnerDirection = ChestBlock.getConnectedDirection(state);
            BlockPos partner = pos.relative(partnerDirection);
            if (world.hasChunkAt(partner)
                    && world.getBlockState(partner).getBlock() instanceof ChestBlock) {
                markOpenedSingle(world, partner);
            }
        }
        dirty = true;
    }

    private void markOpenedSingle(ClientLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        Kind kind = kindOf(state);
        if (kind == null) return;

        Entry entry = entries.get(pos);
        if (entry == null) {
            entry = new Entry(pos, kind, Status.OPENED, true, blockId(state));
            entries.put(new BlockPos(pos.getX(), pos.getY(), pos.getZ()), entry);
        } else {
            entry.kind = kind;
            entry.status = Status.OPENED;
            entry.everOpened = true;
            entry.blockId = blockId(state);
        }
    }

    private void rebuildRenderMarkers(Minecraft client) {
        if (client.level == null || client.player == null) {
            renderMarkers = List.of();
            return;
        }

        List<Marker> next = new ArrayList<>();
        LocalPlayer player = client.player;
        for (Entry entry : entries.values()) {
            if (!client.level.hasChunkAt(entry.pos)) continue;

            BlockState current = client.level.getBlockState(entry.pos);
            Kind currentKind = kindOf(current);
            if (currentKind == null && entry.status != Status.REPLACED_OPENED
                    && entry.status != Status.REPLACED_UNOPENED) {
                continue;
            }
            double dx = entry.pos.getX() + 0.5D - player.getX();
            double dy = entry.pos.getY() + 0.5D - player.getY();
            double dz = entry.pos.getZ() + 0.5D - player.getZ();
            if (dx * dx + dy * dy + dz * dz > RENDER_DISTANCE_SQUARED) continue;

            next.add(new Marker(entry.pos, colorFor(entry)));
        }
        renderMarkers = List.copyOf(next);
    }

    public void renderHud(net.minecraft.client.gui.GuiGraphicsExtractor graphics, Minecraft client) {
        if (!isEnabled() || client.player == null || renderMarkers.isEmpty()) return;

        int fresh = 0;
        int opened = 0;
        int replaced = 0;
        int unknown = 0;
        int ender = 0;
        for (Marker marker : renderMarkers) {
            Entry entry = entries.get(marker.pos());
            if (entry == null) continue;
            if (entry.kind == Kind.ENDER_CHEST) {
                ender++;
            } else if (entry.status == Status.UNKNOWN) {
                unknown++;
            } else if (entry.status == Status.REPLACED_OPENED
                    || entry.status == Status.REPLACED_UNOPENED) {
                replaced++;
            } else if (entry.everOpened || entry.status == Status.OPENED) {
                opened++;
            } else {
                fresh++;
            }
        }

        int x = 8;
        int y = 34;
        String title = dev.chaosclient.v264.gui.UiText264.text("tracker.title");
        String summary = dev.chaosclient.v264.gui.UiText264.text("tracker.new") + ": " + fresh
                + "   " + dev.chaosclient.v264.gui.UiText264.text("tracker.opened") + ": " + opened
                + "   " + dev.chaosclient.v264.gui.UiText264.text("tracker.changed") + ": " + replaced
                + "   " + dev.chaosclient.v264.gui.UiText264.text("tracker.unknown") + ": " + unknown
                + "   " + dev.chaosclient.v264.gui.UiText264.text("tracker.ender") + ": " + ender;
        int width = Math.max(client.font.width(title), client.font.width(summary)) + 16;
        graphics.fill(x - 4, y - 5, x + width, y + 27, 0xB0101217);
        graphics.fill(x - 4, y - 5, x + width, y - 3,
                dev.chaosclient.v264.config.ClientConfig264.accentColor());
        graphics.text(client.font, title, x, y, 0xFFFFFFFF, true);
        graphics.text(client.font, summary, x, y + 13, 0xFFE2E2E8, false);
    }

    private void renderMarkers(LevelSubmitContext context) {
        if (!renderActive || renderMarkers.isEmpty()) return;

        // Minecraft 26.4 replaced the old BufferSource/ShapeRenderer path with
        // the vanilla Gizmos collector. BEFORE_GIZMOS runs while that collector
        // is active, so these block outlines join the normal world render pass.
        for (Marker marker : renderMarkers) {
            Gizmos.cuboid(marker.pos(), 0.02F, GizmoStyle.stroke(marker.color(), 2.0F));
        }
    }

    private static int colorFor(Entry entry) {
        if (entry.kind == Kind.ENDER_CHEST) return 0xFF171717;
        if (entry.status == Status.UNKNOWN) return 0xFF8E8E93;
        if (entry.status == Status.REPLACED_OPENED) return 0xFFFF453A;
        if (entry.status == Status.REPLACED_UNOPENED) return 0xFFFFFFFF;
        if (entry.kind == Kind.SHULKER) {
            return entry.everOpened ? 0xFF0A84FF : 0xFFBF5AF2;
        }
        return entry.everOpened ? 0xFFFFD60A : 0xFF32D74B;
    }

    private static Kind kindOf(BlockState state) {
        if (state == null) return null;
        if (state.is(Blocks.ENDER_CHEST)) return Kind.ENDER_CHEST;
        if (state.getBlock() instanceof ShulkerBoxBlock) return Kind.SHULKER;
        if (state.getBlock() instanceof ChestBlock) return Kind.CHEST;

        String id = blockId(state);
        if (id.equals("minecraft:barrel")
                || id.equals("minecraft:furnace")
                || id.equals("minecraft:blast_furnace")
                || id.equals("minecraft:smoker")
                || id.equals("minecraft:dispenser")
                || id.equals("minecraft:dropper")
                || id.equals("minecraft:hopper")
                || id.equals("minecraft:brewing_stand")
                || id.equals("minecraft:crafter")
                || id.equals("minecraft:chiseled_bookshelf")) {
            return Kind.CONTAINER;
        }
        return null;
    }

    private static String blockId(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    private String worldKey(Minecraft client) {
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

    private Path dataFile() {
        String id;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(activeWorldKey.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value));
            id = hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            id = UUID.nameUUIDFromBytes(activeWorldKey.getBytes(StandardCharsets.UTF_8)).toString();
        }
        return FabricLoader.getInstance().getConfigDir()
                .resolve("chaosclient/container-tracker")
                .resolve(id + ".json");
    }

    private void load() {
        dataReadOnly = false;
        if (activeWorldKey.isEmpty()) return;
        Path file = dataFile();
        if (!Files.isRegularFile(file)) {
            dirty = false;
            saveTicks = 0;
            return;
        }

        try {
            JsonElement root = JsonParser.parseString(Files.readString(file));
            JsonArray array;
            if (root.isJsonArray()) {
                array = root.getAsJsonArray();
            } else if (root.isJsonObject()) {
                JsonObject data = root.getAsJsonObject();
                int schema = data.has("schema") ? data.get("schema").getAsInt() : -1;
                if (schema != 1) {
                    dataReadOnly = true;
                    ChaosClient264.LOGGER.warn(
                            "Unsupported container tracker schema {} for {}; preserving the file", schema, activeWorldKey);
                    return;
                }
                JsonElement storedEntries = data.get("entries");
                if (storedEntries == null || !storedEntries.isJsonArray()) {
                    throw new IllegalStateException("Container tracker entries array is missing");
                }
                array = storedEntries.getAsJsonArray();
            } else {
                throw new IllegalStateException("Container tracker root must be an object");
            }

            for (JsonElement element : array) {
                if (!element.isJsonObject()) continue;
                JsonObject json = element.getAsJsonObject();
                BlockPos pos = new BlockPos(json.get("x").getAsInt(),
                        json.get("y").getAsInt(), json.get("z").getAsInt());
                Kind kind = Kind.valueOf(json.get("kind").getAsString());
                Status status = Status.valueOf(json.get("status").getAsString());
                boolean opened = json.get("opened").getAsBoolean();
                String blockId = json.get("block").getAsString();
                entries.put(pos, new Entry(pos, kind, status, opened, blockId));
            }
        } catch (Exception exception) {
            entries.clear();
            dataReadOnly = true;
            ChaosClient264.LOGGER.warn(
                    "Could not load container tracker data for {}; preserving the file", activeWorldKey, exception);
        }
        dirty = false;
        saveTicks = 0;
    }

    private void save() {
        if (activeWorldKey.isEmpty() || !dirty || dataReadOnly) return;
        Path file = dataFile();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        JsonArray array = new JsonArray();

        for (Entry entry : entries.values()) {
            JsonObject json = new JsonObject();
            json.addProperty("x", entry.pos.getX());
            json.addProperty("y", entry.pos.getY());
            json.addProperty("z", entry.pos.getZ());
            json.addProperty("kind", entry.kind.name());
            json.addProperty("status", entry.status.name());
            json.addProperty("opened", entry.everOpened);
            json.addProperty("block", entry.blockId);
            array.add(json);
        }

        JsonObject root = new JsonObject();
        root.addProperty("schema", 1);
        root.add("entries", array);

        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ignored) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            dirty = false;
            saveTicks = 0;
        } catch (IOException exception) {
            Minecraft.getInstance().execute(() -> ChaosClient264.LOGGER.warn(
                    "Could not save container tracker data for {}", activeWorldKey, exception));
        }
    }

    private void clearPendingOpen() {
        pendingOpenPos = null;
        pendingOpenKind = null;
        pendingOpenLevel = null;
        pendingOpenExpires = 0L;
    }
}
