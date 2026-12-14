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
        } catch (Exception exception) {
            configReadOnly = true;
            ChaosClient264Log.warn("Could not load client config; defaults remain active and the file is preserved", exception);
        }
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
