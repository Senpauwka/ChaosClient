package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import java.util.Locale;

public final class Coordinates264 extends ClientModule264 {
    public Coordinates264() {
        super("Coordinates", "Show your current XYZ position on the HUD", ModuleCategory264.WORLD);
    }

    public String value(Minecraft client) {
        if (client.player == null) return "";
        return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
    }
}
