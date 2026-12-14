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
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public final void tick(MinecraftClient client) {
        if (enabled) {
            onTick(client);
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    protected void onTick(MinecraftClient client) {
    }
}
