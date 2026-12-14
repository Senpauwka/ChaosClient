package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public final class Coordinates119 extends LegacyModule {
    public Coordinates119() {
        super("Coordinates", true);
    }

    public String value(MinecraftClient client) {
        if (client.player == null) return "";
        return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
    }
}