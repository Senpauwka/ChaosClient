package dev.chaosclient.legacy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.core.LegacyModuleManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

public final class LegacyConfig119 {
    public enum SneakMode {
        OFF,
        MAINTAIN
    }

    private static final int SCHEMA_VERSION = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("settings-1.19.json");

    private static double momentumRollDistance = 2.10;
    private static int momentumRollCooldownTicks = 20;
    private static boolean wallClingRepulsion = true;

    private static boolean inventoryMovementEnabled = true;
    private static SneakMode inventoryMovementSneakMode = SneakMode.OFF;
    private static boolean inventoryMovementAllowModdedScreens;
    private static boolean inventoryMovementHideBackgroundTint;
    private static boolean inventoryMovementTextFieldDisablesMovement = true;
    private static boolean preserveExistingFile;

    private LegacyConfig119() {
    }

    public static void load(LegacyModuleManager modules) {
        preserveExistingFile = false;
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
                JsonElement wallRepulsion = features.get("wallClingRepulsion");
                if (wallRepulsion != null && wallRepulsion.isJsonPrimitive()
                        && wallRepulsion.getAsJsonPrimitive().isBoolean()) {
                    wallClingRepulsion = wallRepulsion.getAsBoolean();
                }
                JsonElement rollDistance = features.get("momentumRollDistance");
                if (rollDistance != null && rollDistance.isJsonPrimitive()
                        && rollDistance.getAsJsonPrimitive().isNumber()) {
                    double value = rollDistance.getAsDouble();
                    if (Double.isFinite(value)) momentumRollDistance = clamp(value, 0.5, 6.0);
                }
                JsonElement rollCooldown = features.get("momentumRollCooldownTicks");
                if (rollCooldown != null && rollCooldown.isJsonPrimitive()
                        && rollCooldown.getAsJsonPrimitive().isNumber()) {
                    momentumRollCooldownTicks = clamp(rollCooldown.getAsInt(), 0, 200);
                }
                JsonElement movement = features.get("inventoryMovementEnabled");
                if (movement != null && movement.isJsonPrimitive()
                        && movement.getAsJsonPrimitive().isBoolean()) {
                    inventoryMovementEnabled = movement.getAsBoolean();
                }

                JsonElement sneakMode = features.get("inventoryMovementSneakMode");
                if (sneakMode != null && sneakMode.isJsonPrimitive()
                        && sneakMode.getAsJsonPrimitive().isString()) {
                    try {
                        inventoryMovementSneakMode = SneakMode.valueOf(sneakMode.getAsString());
                    } catch (IllegalArgumentException ignored) {
                        inventoryMovementSneakMode = SneakMode.OFF;
                    }
                }

                JsonElement moddedScreens = features.get("inventoryMovementAllowModdedScreens");
                if (moddedScreens != null && moddedScreens.isJsonPrimitive()
                        && moddedScreens.getAsJsonPrimitive().isBoolean()) {
                    inventoryMovementAllowModdedScreens = moddedScreens.getAsBoolean();
                }
                JsonElement hideBackground = features.get("inventoryMovementHideBackgroundTint");
                if (hideBackground != null && hideBackground.isJsonPrimitive()
                        && hideBackground.getAsJsonPrimitive().isBoolean()) {
                    inventoryMovementHideBackgroundTint = hideBackground.getAsBoolean();
                }
                JsonElement textFieldDisablesMovement = features.get("inventoryMovementTextFieldDisablesMovement");
                if (textFieldDisablesMovement != null && textFieldDisablesMovement.isJsonPrimitive()
                        && textFieldDisablesMovement.getAsJsonPrimitive().isBoolean()) {
                    inventoryMovementTextFieldDisablesMovement = textFieldDisablesMovement.getAsBoolean();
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

    public static boolean isWallClingRepulsionEnabled() { return wallClingRepulsion; }

    public static void setWallClingRepulsionEnabled(boolean enabled, LegacyModuleManager modules) {
        wallClingRepulsion = enabled;
        save(modules);
    }

    public static double getMomentumRollDistance() { return momentumRollDistance; }

    public static int getMomentumRollCooldownTicks() { return momentumRollCooldownTicks; }

    public static void setMomentumRollDistance(double value, LegacyModuleManager modules) {
        momentumRollDistance = clamp(value, 0.5, 6.0);
        save(modules);
    }

    public static void setMomentumRollCooldownTicks(int value, LegacyModuleManager modules) {
        momentumRollCooldownTicks = clamp(value, 0, 200);
        save(modules);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static boolean isInventoryMovementEnabled() {
        return inventoryMovementEnabled;
    }

    public static SneakMode getInventoryMovementSneakMode() {
        return inventoryMovementSneakMode;
    }

    public static boolean isInventoryMovementAllowModdedScreens() {
        return inventoryMovementAllowModdedScreens;
    }

    public static boolean isInventoryMovementHideBackgroundTint() {
        return inventoryMovementHideBackgroundTint;
    }

    public static boolean isInventoryMovementTextFieldDisablesMovement() {
        return inventoryMovementTextFieldDisablesMovement;
    }

    public static boolean isInventoryMovementAllowedOn(Screen screen) {
        if (!(screen instanceof HandledScreen<?>) || screen.shouldPause()) {
            return false;
        }

        String packageName = screen.getClass().getPackageName();
        boolean vanillaHandledScreen = "net.minecraft.client.gui.screen.ingame".equals(packageName);
        return vanillaHandledScreen || inventoryMovementAllowModdedScreens;
    }

    public static void setInventoryMovementEnabled(boolean enabled, LegacyModuleManager modules) {
        inventoryMovementEnabled = enabled;
        save(modules);
    }

    public static void cycleInventoryMovementSneakMode(LegacyModuleManager modules) {
        inventoryMovementSneakMode = inventoryMovementSneakMode == SneakMode.OFF
                ? SneakMode.MAINTAIN : SneakMode.OFF;
        save(modules);
    }

    public static void setInventoryMovementAllowModdedScreens(
            boolean allowed, LegacyModuleManager modules) {
        inventoryMovementAllowModdedScreens = allowed;
        save(modules);
    }

    public static void setInventoryMovementHideBackgroundTint(
            boolean hidden, LegacyModuleManager modules) {
        inventoryMovementHideBackgroundTint = hidden;
        save(modules);
    }

    public static void setInventoryMovementTextFieldDisablesMovement(
            boolean disabled, LegacyModuleManager modules) {
        inventoryMovementTextFieldDisablesMovement = disabled;
        save(modules);
    }

    public static void save(LegacyModuleManager modules) {
        if (preserveExistingFile) {
            return;
        }

        Path temporaryFile = FILE.resolveSibling(FILE.getFileName() + ".tmp");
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
            features.addProperty("wallClingRepulsion", wallClingRepulsion);
            features.addProperty("momentumRollDistance", momentumRollDistance);
            features.addProperty("momentumRollCooldownTicks", momentumRollCooldownTicks);
            features.addProperty("inventoryMovementEnabled", inventoryMovementEnabled);
            features.addProperty("inventoryMovementSneakMode", inventoryMovementSneakMode.name());
            features.addProperty("inventoryMovementAllowModdedScreens", inventoryMovementAllowModdedScreens);
            features.addProperty("inventoryMovementHideBackgroundTint", inventoryMovementHideBackgroundTint);
            features.addProperty("inventoryMovementTextFieldDisablesMovement", inventoryMovementTextFieldDisablesMovement);
            root.add("features", features);

            Files.writeString(temporaryFile, GSON.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, FILE, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            System.err.println("[Chaos Client] Could not save settings: " + exception.getMessage());
        }
    }
}
