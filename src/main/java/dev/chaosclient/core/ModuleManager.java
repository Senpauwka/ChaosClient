package dev.chaosclient.core;

import dev.chaosclient.modules.player.FreecamModule;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<>();

    public void register(ClientModule module) {
        if (getModule(module.getName()) != null) {
            throw new IllegalArgumentException("A module named " + module.getName() + " is already registered");
        }
        modules.add(module);
    }

    public ClientModule getModule(String name) {
        String target = name.toLowerCase(Locale.ROOT);
        for (ClientModule module : modules) {
            if (module.getName().toLowerCase(Locale.ROOT).equals(target)) {
                return module;
            }
        }
        return null;
    }

    public List<ClientModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<ClientModule> getModules(ModuleCategory category) {
        List<ClientModule> result = new ArrayList<>();
        for (ClientModule module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public void tick(Minecraft client) {
        for (ClientModule module : modules) {
            if (FreecamModule.isActive() && !(module instanceof FreecamModule)) {
                continue;
            }
            module.tick(client);
        }
    }
}
