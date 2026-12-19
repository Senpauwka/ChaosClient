package dev.chaosclient.legacy.analysis;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Local-only observation storage. Coordinates are chunk coordinates, never block positions.
 * Manual observations remain UNVERIFIED until a version-specific finder confirms them.
 */
public final class SeedObservationStore119 {
    public static final String GAME_VERSION = "1.19.0";
    private static final int SCHEMA = 1;
    private static final int MAX_OBSERVATIONS = 4096;
    private static final long MAX_STORE_BYTES = 2L * 1024L * 1024L;
    private static final int MAX_CHUNK_COORDINATE = 1_875_000;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int MAX_CACHED_STORES = 32;
    private static final Map<Path, SeedObservationStore119> OPEN_STORES = new LinkedHashMap<>(16, 0.75f, true);

    public enum StructureType {
        IGLOO, DESERT_PYRAMID, JUNGLE_TEMPLE, SWAMP_HUT,
        SHIPWRECK, PILLAGER_OUTPOST, OCEAN_MONUMENT
    }

    public record ObservedStructure(StructureType structure, int chunkX, int chunkZ) {}

    public enum Source { MANUAL, CLIENT_OBSERVED }
    public enum Confidence { UNVERIFIED, LOW, MEDIUM, HIGH, VERIFIED }

    public record Observation(
            String id, StructureType structure, int chunkX, int chunkZ,
            String dimension, String gameVersion, Source source,
            Confidence confidence, long observedAtEpochMillis) {}

    private final Path file;
    private final String dimension;
    private final List<Observation> observations = new ArrayList<>();
    private boolean readOnly;

    private SeedObservationStore119(Path file, String dimension) {
        this.file = file;
        this.dimension = dimension;
        load();
    }

    /**
     * World identity is hashed before it is used in a filename and is never written to disk.
     * Supply a stable local-world or server identity; do not include a player name or credentials.
     */
    public static SeedObservationStore119 open(String worldIdentity, String dimension) {
        if (worldIdentity == null || worldIdentity.isBlank())
            throw new IllegalArgumentException("World identity must not be blank");
        if (dimension == null || dimension.isBlank())
            throw new IllegalArgumentException("Dimension must not be blank");

        String worldHash = sha256(worldIdentity);
        String dimensionHash = sha256(dimension);
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve("chaosclient").resolve("seed-analysis")
                .resolve(GAME_VERSION).resolve(worldHash + "-" + dimensionHash + ".json")
                .toAbsolutePath().normalize();
        synchronized (OPEN_STORES) {
            SeedObservationStore119 cached = OPEN_STORES.get(file);
            if (cached != null) return cached;
            SeedObservationStore119 created = new SeedObservationStore119(file, dimension);
            OPEN_STORES.put(file, created);
            while (OPEN_STORES.size() > MAX_CACHED_STORES) {
                Path eldest = OPEN_STORES.keySet().iterator().next();
                OPEN_STORES.remove(eldest);
            }
            return created;
        }
    }

    public synchronized List<Observation> observations() {
        return Collections.unmodifiableList(new ArrayList<>(observations));
    }

    public synchronized boolean isReadOnly() { return readOnly; }
    public synchronized int size() { return observations.size(); }
    public String dimension() { return dimension; }

    /** Adds a manual structure location using chunk X/Z. Exact duplicates are rejected. */
    public synchronized boolean addManual(StructureType structure, int chunkX, int chunkZ) {
        if (readOnly || structure == null || !validChunk(chunkX) || !validChunk(chunkZ)
                || observations.size() >= MAX_OBSERVATIONS) return false;
        for (Observation existing : observations) {
            if (existing.structure() == structure && existing.chunkX() == chunkX
                    && existing.chunkZ() == chunkZ) return false;
        }
        Observation added = new Observation(
                java.util.UUID.randomUUID().toString(), structure, chunkX, chunkZ,
                dimension, GAME_VERSION, Source.MANUAL, Confidence.UNVERIFIED,
                Instant.now().toEpochMilli());
        observations.add(added);
        if (save()) return true;
        observations.remove(added);
        return false;
    }

    /** Records a structure start read from an already-loaded client chunk. */
    public synchronized boolean addClientObserved(StructureType structure, int chunkX, int chunkZ) {
        return addClientObservedBatch(List.of(new ObservedStructure(structure, chunkX, chunkZ))) > 0;
    }

    /**
     * Applies all discoveries from one loaded chunk and writes the store only once.
     * This keeps filesystem work out of the per-structure loop on the client thread.
     */
    public synchronized int addClientObservedBatch(List<ObservedStructure> found) {
        if (readOnly || found == null || found.isEmpty()) return 0;
        List<Observation> previous = new ArrayList<>(observations);
        int changed = 0;
        for (ObservedStructure item : found) {
            if (item == null || item.structure() == null
                    || !validChunk(item.chunkX()) || !validChunk(item.chunkZ())) continue;

            int existingIndex = -1;
            for (int i = 0; i < observations.size(); i++) {
                Observation existing = observations.get(i);
                if (existing.structure() == item.structure()
                        && existing.chunkX() == item.chunkX()
                        && existing.chunkZ() == item.chunkZ()) {
                    existingIndex = i;
                    break;
                }
            }
            if (existingIndex >= 0) {
                Observation existing = observations.get(existingIndex);
                if (existing.source() == Source.CLIENT_OBSERVED) continue;
                observations.set(existingIndex, new Observation(
                        existing.id(), item.structure(), item.chunkX(), item.chunkZ(),
                        dimension, GAME_VERSION, Source.CLIENT_OBSERVED, Confidence.LOW,
                        Instant.now().toEpochMilli()));
                changed++;
                continue;
            }
            if (observations.size() >= MAX_OBSERVATIONS) break;
            observations.add(new Observation(
                    java.util.UUID.randomUUID().toString(), item.structure(),
                    item.chunkX(), item.chunkZ(), dimension, GAME_VERSION,
                    Source.CLIENT_OBSERVED, Confidence.LOW, Instant.now().toEpochMilli()));
            changed++;
        }
        if (changed == 0) return 0;
        if (save()) return changed;
        observations.clear();
        observations.addAll(previous);
        return 0;
    }

    public synchronized boolean remove(String observationId) {
        if (readOnly || observationId == null) return false;
        int index = -1;
        for (int i = 0; i < observations.size(); i++) {
            if (observationId.equals(observations.get(i).id())) { index = i; break; }
        }
        if (index < 0) return false;
        Observation removed = observations.remove(index);
        if (save()) return true;
        observations.add(index, removed);
        return false;
    }

    /** Clears only this world's current dimension. Caller must obtain UI confirmation first. */
    public synchronized boolean clear() {
        if (readOnly) return false;
        List<Observation> previous = new ArrayList<>(observations);
        observations.clear();
        if (save()) return true;
        observations.addAll(previous);
        return false;
    }

    private void load() {
        if (!Files.isRegularFile(file)) return;
        try {
            // Refuse oversized local files before allocating their full contents.
            if (Files.size(file) > MAX_STORE_BYTES) {
                readOnly = true;
                return;
            }
            JsonObject root = JsonParser.parseString(
                    Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.has("schema") || root.get("schema").getAsInt() != SCHEMA
                    || !root.has("gameVersion") || !GAME_VERSION.equals(root.get("gameVersion").getAsString())
                    || !root.has("dimension") || !dimension.equals(root.get("dimension").getAsString())
                    || !root.has("observations") || !root.get("observations").isJsonArray()) {
                readOnly = true;
                return;
            }
            Set<String> seenIds = new HashSet<>();
            for (JsonElement element : root.getAsJsonArray("observations")) {
                Observation item = GSON.fromJson(element, Observation.class);
                if (!valid(item)) {
                    readOnly = true;
                    observations.clear();
                    return;
                }
                boolean duplicateLocation = observations.stream().anyMatch(old ->
                        old.structure() == item.structure() && old.chunkX() == item.chunkX()
                                && old.chunkZ() == item.chunkZ());
                boolean duplicateId = !seenIds.add(item.id());
                if (duplicateLocation || duplicateId || observations.size() >= MAX_OBSERVATIONS) {
                    readOnly = true;
                    observations.clear();
                    return;
                }
                observations.add(item);
            }
        } catch (Exception exception) {
            // Preserve malformed or incompatible data; never overwrite it with an empty file.
            readOnly = true;
            observations.clear();
        }
    }

    private boolean valid(Observation item) {
        // Confidence is provenance, not a user-editable flag. Until a verified finder
        // exists, only the states produced by the collector and manual UI are accepted.
        boolean allowedConfidence = item != null && (
                (item.source() == Source.MANUAL && item.confidence() == Confidence.UNVERIFIED)
                || (item.source() == Source.CLIENT_OBSERVED && item.confidence() == Confidence.LOW));
        return item != null && item.id() != null && !item.id().isBlank()
                && item.structure() != null && item.source() != null
                && item.confidence() != null && allowedConfidence
                && validChunk(item.chunkX()) && validChunk(item.chunkZ())
                && dimension.equals(item.dimension())
                && GAME_VERSION.equals(item.gameVersion())
                && item.observedAtEpochMillis() > 0;
    }

    private static boolean validChunk(int coordinate) {
        return coordinate >= -MAX_CHUNK_COORDINATE && coordinate <= MAX_CHUNK_COORDINATE;
    }

    private boolean save() {
        if (readOnly) return false;
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("schema", SCHEMA);
            root.addProperty("gameVersion", GAME_VERSION);
            root.addProperty("dimension", dimension);
            root.add("observations", GSON.toJsonTree(observations));
            Files.writeString(temporary, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException exception) {
            try { Files.deleteIfExists(temporary); } catch (IOException ignored) {}
            return false;
        }
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
