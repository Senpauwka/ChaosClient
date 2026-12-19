package dev.chaosclient.v264.core;

import dev.chaosclient.v264.modules.Freecam264;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class ModuleManager264 {
    private final List<ClientModule264> modules = new ArrayList<>();

    public void register(ClientModule264 module) {
        if (get(module.getName()) != null) {
            throw new IllegalArgumentException("Duplicate module: " + module.getName());
        }
        modules.add(module);
    }

    public ClientModule264 get(String name) {
        String target = name.toLowerCase(Locale.ROOT);
        for (ClientModule264 module : modules) {
            if (module.getName().toLowerCase(Locale.ROOT).equals(target)) return module;
        }
        return null;
    }

    public List<ClientModule264> all() {
        return Collections.unmodifiableList(modules);
    }

    public void tick(Minecraft client) {
        for (ClientModule264 module : modules) {
            // Freecam owns the input/camera session. Other modules must not
            // alter the anchored player or consume the same movement/combat keys.
            if (Freecam264.isActive() && !(module instanceof Freecam264)) {
                continue;
            }
            module.tick(client);
        }
    }
}
