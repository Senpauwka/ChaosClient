package dev.chaosclient.morph;

import dev.chaosclient.morph.animation.BedrockAnimationLoader;
import dev.chaosclient.morph.asset.MorphAssetLoader;
import dev.chaosclient.morph.geometry.MorphModel;
import dev.chaosclient.morph.network.MorphClientNetworking;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Owns the local morph library and the currently selected player morph.
 * Filesystem work is deferred until the client initializer explicitly calls initialize().
 */
public final class MorphManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("chaosclient-morph");

    private final Path root;
    private final Path settings;
    private final Map<String, MorphModel> models = new LinkedHashMap<>();
    private String activeModelId;
    private String activeAnimationId;
    private float visualScale = 1.0f;
    private boolean sharedVisibility;
    private boolean initialized;

    public MorphManager() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("chaosclient");
        this.root = config.resolve("morphs");
        this.settings = config.resolve("morph.properties");
    }

    public synchronized void initialize() {
        if (initialized) return;
        initialized = true;
        createStarterMobPacks();
        loadSettings();
        reload();
    }

    /**
     * Ships a useful starter library so Morph is usable immediately after install.
     * These metadata-only packs use Minecraft's own entity models and textures.
     */
    private void createStarterMobPacks() {
        String[][] starterMobs = {
                {"pig", "minecraft:pig"},
                {"cow", "minecraft:cow"},
                {"sheep", "minecraft:sheep"},
                {"chicken", "minecraft:chicken"},
                {"wolf", "minecraft:wolf"},
                {"cat", "minecraft:cat"},
                {"fox", "minecraft:fox"},
                {"rabbit", "minecraft:rabbit"},
                {"horse", "minecraft:horse"},
                {"villager", "minecraft:villager"},
                {"zombie", "minecraft:zombie"},
                {"skeleton", "minecraft:skeleton"},
                {"creeper", "minecraft:creeper"},
                {"enderman", "minecraft:enderman"},
                {"spider", "minecraft:spider"},
                {"iron_golem", "minecraft:iron_golem"},
                {"snow_golem", "minecraft:snow_golem"},
                {"allay", "minecraft:allay"},
                {"bee", "minecraft:bee"},
                {"slime", "minecraft:slime"}
        };
        try {
            Files.createDirectories(root);
            for (String[] mob : starterMobs) {
                Path pack = root.resolve("mob_" + mob[0]);
                Files.createDirectories(pack);
                Path metadata = pack.resolve("morph.json");
                if (!Files.exists(metadata)) {
                    Files.writeString(metadata,
                            "{\\n  \\"entity\\": \\"" + mob[1] + "\\"\\n}\\n",
                            StandardCharsets.UTF_8,
                            java.nio.file.StandardOpenOption.CREATE_NEW);
                }
            }
        } catch (IOException exception) {
            LOGGER.warn("Unable to create the built-in starter morph library", exception);
        }
    }

    public synchronized void reload() {
        models.clear();
        try {
            Files.createDirectories(root);
            try (var entries = Files.list(root)) {
                entries.filter(Files::isDirectory)
                        .filter(directory -> !directory.getFileName().toString().equals("imports"))
                        .sorted()
                        .forEach(directory -> {
                            String id = directory.getFileName().toString();
                            if (!id.matches("[A-Za-z0-9._-]{1,48}") || id.equals(".") || id.equals("..")) return;
                            try {
                                models.put(id, MorphAssetLoader.load(directory, id));
                            } catch (IOException | RuntimeException exception) {
                                LOGGER.warn("Skipping invalid morph pack '{}': {}", id, exception.getMessage());
                            }
                        });
            }
        } catch (IOException exception) {
            LOGGER.error("Unable to read morph library at {}", root, exception);
        }

        if (activeModelId != null && !models.containsKey(activeModelId)) {
            activeModelId = null;
            saveSettings();
        }
    }

    public synchronized MorphModel importFolder(Path source, String modelId) throws IOException {
        ensureInitialized();
        MorphModel model = MorphAssetLoader.importFolder(source, root, modelId);
        models.put(model.id(), model);
        return model;
    }

    public synchronized MorphModel importZip(Path archive, String modelId) throws IOException {
        ensureInitialized();
        MorphModel model = MorphAssetLoader.importZip(archive, root, modelId);
        models.put(model.id(), model);
        return model;
    }

    public synchronized int importPendingArchives() throws IOException {
        ensureInitialized();
        Path importDirectory = getZipImportDirectory();
        int imported = 0;
        try (var archives = Files.list(importDirectory)) {
            for (Path archive : archives.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".zip"))
                    .sorted().toList()) {
                String filename = archive.getFileName().toString();
                String modelId = filename.substring(0, filename.length() - 4);
                if (models.containsKey(modelId)) continue;
                try {
                    importZip(archive, modelId);
                    imported++;
                } catch (IOException | RuntimeException exception) {
                    LOGGER.warn("Unable to import morph archive '{}': {}", filename, exception.getMessage());
                }
            }
        }
        return imported;
    }

    public Path getZipImportDirectory() {
        Path directory = root.resolve("imports");
        try {
            Files.createDirectories(directory);
        } catch (IOException exception) {
            LOGGER.warn("Unable to create morph ZIP import directory", exception);
        }
        return directory;
    }

    public synchronized boolean select(String modelId) {
        ensureInitialized();
        if (modelId == null || modelId.isBlank()) {
            activeModelId = null;
            saveSettings();
            MorphClientNetworking.sendLocalState();
            return true;
        }
        if (!models.containsKey(modelId)) return false;
        activeModelId = modelId;
        saveSettings();
        MorphClientNetworking.sendLocalState();
        return true;
    }

    public synchronized MorphModel getActiveModel() {
        return activeModelId == null ? null : models.get(activeModelId);
    }

    public synchronized MorphModel getModel(String modelId) {
        return modelId == null ? null : models.get(modelId);
    }

    public synchronized BedrockAnimationLoader.Clip getAnimation(MorphModel model, String animationId) {
        if (model == null || model.animationClips().isEmpty()
                || animationId == null || animationId.isBlank() || animationId.equals("none")) {
            return null;
        }
        return model.animationClips().stream()
                .filter(clip -> clip.id().equals(animationId))
                .findFirst().orElse(model.animationClips().getFirst());
    }

    public synchronized boolean isSharedVisibility() {
        return sharedVisibility;
    }

    public synchronized boolean cycleVisibility() {
        if (!sharedVisibility && !MorphClientNetworking.canShare()) return false;
        sharedVisibility = !sharedVisibility;
        saveSettings();
        MorphClientNetworking.sendLocalState();
        return true;
    }

    public synchronized String getActiveModelId() {
        return activeModelId;
    }

    public synchronized BedrockAnimationLoader.Clip getActiveAnimation() {
        MorphModel model = getActiveModel();
        if (model == null || model.animationClips().isEmpty()) return null;
        if (activeAnimationId == null) return model.animationClips().getFirst();
        if (activeAnimationId.isEmpty()) return null;
        return model.animationClips().stream()
                .filter(clip -> clip.id().equals(activeAnimationId))
                .findFirst().orElse(model.animationClips().getFirst());
    }

    public synchronized String getActiveAnimationName() {
        BedrockAnimationLoader.Clip clip = getActiveAnimation();
        return clip == null ? "none" : clip.id();
    }

    public synchronized String cycleAnimation() {
        MorphModel model = getActiveModel();
        if (model == null || model.animationClips().isEmpty()) return "none";
        BedrockAnimationLoader.Clip current = getActiveAnimation();
        int index = current == null ? -1 : model.animationClips().indexOf(current);
        int next = index + 1;
        activeAnimationId = next >= model.animationClips().size()
                ? "" : model.animationClips().get(next).id();
        saveSettings();
        MorphClientNetworking.sendLocalState();
        return getActiveAnimationName();
    }

    public synchronized float getVisualScale() {
        return visualScale;
    }

    public synchronized float cycleVisualScale() {
        float[] levels = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f};
        int next = 0;
        for (int i = 0; i < levels.length; i++) {
            if (Math.abs(levels[i] - visualScale) < 0.001f) {
                next = (i + 1) % levels.length;
                break;
            }
        }
        visualScale = levels[next];
        saveSettings();
        MorphClientNetworking.sendLocalState();
        return visualScale;
    }

    public synchronized Map<String, MorphModel> getModels() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(models));
    }

    public Path getLibraryDirectory() {
        return root;
    }

    private void ensureInitialized() {
        if (!initialized) initialize();
    }

    private void loadSettings() {
        Properties properties = new Properties();
        if (!Files.isRegularFile(settings)) return;
        try (InputStream input = Files.newInputStream(settings)) {
            properties.load(input);
            String stored = properties.getProperty("activeModel", "").trim();
            activeModelId = stored.isEmpty() ? null : stored;
            activeAnimationId = properties.getProperty("activeAnimation");
            sharedVisibility = Boolean.parseBoolean(properties.getProperty("sharedVisibility", "false"));
            try {
                float storedScale = Float.parseFloat(properties.getProperty("visualScale", "1.0"));
                if (Float.isFinite(storedScale) && storedScale >= 0.25f && storedScale <= 3.0f) {
                    visualScale = storedScale;
                }
            } catch (NumberFormatException ignored) {
                visualScale = 1.0f;
            }
        } catch (IOException exception) {
            LOGGER.warn("Unable to load morph settings", exception);
            activeModelId = null;
        }
    }

    private void saveSettings() {
        Properties properties = new Properties();
        if (activeModelId != null) properties.setProperty("activeModel", activeModelId);
        if (activeAnimationId != null) properties.setProperty("activeAnimation", activeAnimationId);
        properties.setProperty("visualScale", Float.toString(visualScale));
        properties.setProperty("sharedVisibility", Boolean.toString(sharedVisibility));
        try {
            Files.createDirectories(settings.getParent());
            try (OutputStream output = Files.newOutputStream(settings)) {
                properties.store(output, "Chaos Client morph settings");
            }
        } catch (IOException exception) {
            LOGGER.error("Unable to save morph settings", exception);
        }
    }
}