package dev.chaosclient.v264.config;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleManager264;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientConfig264 {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("chaosclient").resolve("26.4.properties");
    private static final Properties DATA = new Properties();
    private static boolean configReadOnly;
    public enum SneakMode { OFF, MAINTAIN }
    private static boolean invMoveAllowModdedScreens;
    private static boolean invMoveTextFieldGuard = true;
    private static boolean invMoveHideBackgroundTint;
    private static SneakMode invMoveSneakMode = SneakMode.OFF;
    private static double momentumRollDistance = 2.10D;
    private static int momentumRollCooldownTicks = 20;
    private static boolean wallClingRepulsion = true;
    private static String uiLanguage = "RU";
    private static String uiTheme = "RED";

    private ClientConfig264() {}

    public static void load(ModuleManager264 modules) {
        configReadOnly = false;
        if (!Files.isRegularFile(FILE)) return;
        try (InputStream input = Files.newInputStream(FILE)) {
            DATA.load(input);
            int schema = Integer.parseInt(DATA.getProperty("schema", "1"));
            if (schema > 1) {
                configReadOnly = true;
                ChaosClient264Log.warn("Config schema {} is newer than supported; leaving it untouched", schema);
                return;
            }
            for (ClientModule264 module : modules.all()) {
                String value = DATA.getProperty("module." + module.getName());
                if (value != null) module.setEnabled(Boolean.parseBoolean(value));
            }
            invMoveAllowModdedScreens = Boolean.parseBoolean(DATA.getProperty("invMove.moddedScreens", "false"));
            invMoveTextFieldGuard = Boolean.parseBoolean(DATA.getProperty("invMove.textFieldGuard", "true"));
            invMoveHideBackgroundTint = Boolean.parseBoolean(DATA.getProperty("invMove.hideBackgroundTint", "false"));
            try { invMoveSneakMode = SneakMode.valueOf(DATA.getProperty("invMove.sneakMode", "OFF")); }
            catch (IllegalArgumentException ignored) { invMoveSneakMode = SneakMode.OFF; }
            momentumRollDistance = parseDouble(DATA.getProperty("momentumRoll.distance"), 2.10D, 0.5D, 6.0D);
            momentumRollCooldownTicks = parseInt(DATA.getProperty("momentumRoll.cooldownTicks"), 20, 0, 200);
            wallClingRepulsion = Boolean.parseBoolean(DATA.getProperty("wallCling.repulsion", "true"));
            uiLanguage = validChoice(DATA.getProperty("ui.language", "RU"), "RU", "EN");
            uiTheme = validChoice(DATA.getProperty("ui.theme", "RED"), "RED", "PURPLE", "BLUE");
        } catch (Exception exception) {
            configReadOnly = true;
            ChaosClient264Log.warn("Could not load client config; defaults remain active and the file is preserved", exception);
        }
    }


    private static double parseDouble(String value, double fallback, double min, double max) {
        try { return Math.max(min, Math.min(max, Double.parseDouble(value))); }
        catch (RuntimeException ignored) { return fallback; }
    }

    private static int parseInt(String value, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(value))); }
        catch (RuntimeException ignored) { return fallback; }
    }

    public static double momentumRollDistance() { return momentumRollDistance; }
    public static int momentumRollCooldownTicks() { return momentumRollCooldownTicks; }
    public static boolean wallClingRepulsion() { return wallClingRepulsion; }

    private static String validChoice(String value, String fallback, String... allowed) {
        if (value != null) {
            for (String choice : allowed) if (choice.equalsIgnoreCase(value)) return choice;
        }
        return fallback;
    }

    public static String uiLanguage() { return uiLanguage; }
    public static String uiTheme() { return uiTheme; }

    public static void cycleUiLanguage(ModuleManager264 modules) {
        uiLanguage = "RU".equals(uiLanguage) ? "EN" : "RU";
        save(modules);
    }

    public static void cycleUiTheme(ModuleManager264 modules) {
        uiTheme = switch (uiTheme) {
            case "RED" -> "PURPLE";
            case "PURPLE" -> "BLUE";
            default -> "RED";
        };
        save(modules);
    }

    public static int accentColor() {
        return switch (uiTheme) {
            case "PURPLE" -> 0xFFB36BFF;
            case "BLUE" -> 0xFF4C9BFF;
            default -> 0xFFFF304F;
        };
    }


    public static void adjustMomentumRollDistance(double delta, ModuleManager264 modules) {
        momentumRollDistance = Math.max(0.5D, Math.min(6.0D, momentumRollDistance + delta));
        save(modules);
    }

    public static void adjustMomentumRollCooldownTicks(int delta, ModuleManager264 modules) {
        momentumRollCooldownTicks = Math.max(0, Math.min(200, momentumRollCooldownTicks + delta));
        save(modules);
    }

    public static void setWallClingRepulsion(boolean value, ModuleManager264 modules) {
        wallClingRepulsion = value;
        save(modules);
    }

    public static boolean invMoveAllowModdedScreens() { return invMoveAllowModdedScreens; }
    public static boolean invMoveTextFieldGuard() { return invMoveTextFieldGuard; }
    public static SneakMode invMoveSneakMode() { return invMoveSneakMode; }
    public static boolean invMoveHideBackgroundTint() { return invMoveHideBackgroundTint; }
    public static void setInvMoveAllowModdedScreens(boolean value, ModuleManager264 modules) {
        invMoveAllowModdedScreens = value; save(modules);
    }
    public static void setInvMoveTextFieldGuard(boolean value, ModuleManager264 modules) {
        invMoveTextFieldGuard = value; save(modules);
    }
    public static void setInvMoveHideBackgroundTint(boolean value, ModuleManager264 modules) {
        invMoveHideBackgroundTint = value; save(modules);
    }
    public static void cycleInvMoveSneakMode(ModuleManager264 modules) {
        invMoveSneakMode = invMoveSneakMode == SneakMode.OFF ? SneakMode.MAINTAIN : SneakMode.OFF;
        save(modules);
    }

    public static void save(ModuleManager264 modules) {
        if (configReadOnly) return;
        Properties next = new Properties();
        next.setProperty("schema", "1");
        for (ClientModule264 module : modules.all()) {
            next.setProperty("module." + module.getName(), Boolean.toString(module.isEnabled()));
        }
        next.setProperty("invMove.moddedScreens", Boolean.toString(invMoveAllowModdedScreens));
        next.setProperty("invMove.textFieldGuard", Boolean.toString(invMoveTextFieldGuard));
        next.setProperty("invMove.hideBackgroundTint", Boolean.toString(invMoveHideBackgroundTint));
        next.setProperty("invMove.sneakMode", invMoveSneakMode.name());
        next.setProperty("momentumRoll.distance", Double.toString(momentumRollDistance));
        next.setProperty("momentumRoll.cooldownTicks", Integer.toString(momentumRollCooldownTicks));
        next.setProperty("wallCling.repulsion", Boolean.toString(wallClingRepulsion));
        next.setProperty("ui.language", uiLanguage);
        next.setProperty("ui.theme", uiTheme);
        Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(temp)) {
                next.store(output, "Chaos Client 26.4");
            }
            try {
                Files.move(temp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            ChaosClient264Log.warn("Could not save client config", exception);
        }
    }
}
