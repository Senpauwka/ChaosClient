package dev.chaosclient.legacy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.core.LegacyModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LegacyConfig119 {
    private static final int SCHEMA_VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("settings-1.19.json");

    private static boolean inventoryMovementEnabled = true;
    private static boolean preserveExistingFile;

    private LegacyConfig119() {
    }

    public static void load(LegacyModuleManager modules) {
        if (!Files.exists(FILE)) {
            save(modules);
            return;
        }

        try {
            JsonObject root = GSON.fromJson(
                    Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null || !root.has("modules") || !root.get("modules").isJsonObject()) {
                preserveExistingFile = true;
                System.err.println("[Chaos Client] Settings file is invalid; preserving it.");
                return;
            }

            int savedSchema = root.has("schemaVersion") ? root.get("schemaVersion").getAsInt() : 0;
            if (savedSchema > SCHEMA_VERSION) {
                preserveExistingFile = true;
                System.err.println("[Chaos Client] Settings were created by a newer client; preserving them.");
                return;
            }

            JsonObject savedModules = root.getAsJsonObject("modules");
            for (LegacyModule module : modules.all()) {
                JsonElement value = savedModules.get(module.getName());
                if (value != null && value.isJsonPrimitive()
                        && value.getAsJsonPrimitive().isBoolean()) {
                    module.setEnabled(value.getAsBoolean());
                }
            }

            if (root.has("features") && root.get("features").isJsonObject()) {
                JsonObject features = root.getAsJsonObject("features");
                JsonElement movement = features.get("inventoryMovementEnabled");
                if (movement != null && movement.isJsonPrimitive()
                        && movement.getAsJsonPrimitive().isBoolean()) {
                    inventoryMovementEnabled = movement.getAsBoolean();
                }
            }

            if (savedSchema < SCHEMA_VERSION) {
                save(modules);
            }
        } catch (Exception exception) {
            preserveExistingFile = true;
            System.err.println("[Chaos Client] Could not load settings; original file preserved: "
                    + exception.getMessage());
        }
    }

    public static boolean isInventoryMovementEnabled() {
        return inventoryMovementEnabled;
    }

    public static void setInventoryMovementEnabled(boolean enabled, LegacyModuleManager modules) {
        inventoryMovementEnabled = enabled;
        save(modules);
    }

    public static void save(LegacyModuleManager modules) {
        if (preserveExistingFile) {
            return;
        }
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("schemaVersion", SCHEMA_VERSION);

            JsonObject savedModules = new JsonObject();
            for (LegacyModule module : modules.all()) {
                savedModules.addProperty(module.getName(), module.isEnabled());
            }
            root.add("modules", savedModules);

            JsonObject features = new JsonObject();
            features.addProperty("inventoryMovementEnabled", inventoryMovementEnabled);
            root.add("features", features);

            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Chaos Client] Could not save settings: " + exception.getMessage());
        }
    }
}
