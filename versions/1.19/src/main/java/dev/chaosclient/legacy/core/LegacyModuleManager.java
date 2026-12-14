package dev.chaosclient.legacy.core;

import dev.chaosclient.legacy.modules.Freecam119;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LegacyModuleManager {
    private final List<LegacyModule> modules = new ArrayList<>();

    public void register(LegacyModule module) {
        if (get(module.getName()) != null) {
            throw new IllegalArgumentException("Duplicate module: " + module.getName());
        }
        modules.add(module);
    }

    public LegacyModule get(String name) {
        for (LegacyModule module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public List<LegacyModule> all() {
        return Collections.unmodifiableList(modules);
    }

    public void tick(MinecraftClient client) {
        for (LegacyModule module : modules) {
            if (Freecam119.isActive() && !"Freecam".equals(module.getName())) {
                continue;
            }
            module.tick(client);
        }
    }
}
