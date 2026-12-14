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
import java.util.Map;

public final class LegacyConfig119 {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("settings-1.19.json");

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
        } catch (Exception exception) {
            System.err.println("[Chaos Client] Could not load settings: " + exception.getMessage());
        }
    }

    public static void save(LegacyModuleManager modules) {
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject root = new JsonObject();
            JsonObject savedModules = new JsonObject();
            for (LegacyModule module : modules.all()) {
                savedModules.addProperty(module.getName(), module.isEnabled());
            }
            root.add("modules", savedModules);
            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Chaos Client] Could not save settings: " + exception.getMessage());
        }
    }
}