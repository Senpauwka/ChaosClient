package dev.chaosclient.legacy.core;

import net.minecraft.client.MinecraftClient;

public abstract class LegacyModule {
    private final String name;
    private boolean enabled;

    protected LegacyModule(String name, boolean enabledByDefault) {
        this.name = name;
        this.enabled = enabledByDefault;
    }

    public final String getName() {
        return name;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public final void toggle() {
        enabled = !enabled;
    }

    public final void tick(MinecraftClient client) {
        if (enabled) {
            onTick(client);
        }
    }

    protected void onTick(MinecraftClient client) {
    }
}