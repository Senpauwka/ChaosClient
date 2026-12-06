package dev.chaosclient.modules.world;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;

public final class CoordinatesModule extends ClientModule {
    public CoordinatesModule() {
        super("Coordinates", "Show your current XYZ position on the HUD", ModuleCategory.WORLD);
    }

    public String getCoordinates(Minecraft client) {
        if (client.player == null) {
            return "";
        }

        return String.format(
                java.util.Locale.ROOT,
                "XYZ: %.1f / %.1f / %.1f",
                client.player.getX(),
                client.player.getY(),
                client.player.getZ()
        );
    }
}
