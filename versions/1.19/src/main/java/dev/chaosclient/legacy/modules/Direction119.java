package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public final class Direction119 extends LegacyModule {
    public Direction119() {
        super("Direction", true);
    }

    public String value(MinecraftClient client) {
        if (client.player == null) return "";
        return "Facing: " + client.player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT);
    }
}