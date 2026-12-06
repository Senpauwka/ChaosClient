package dev.chaosclient.modules.world;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;

public final class DirectionModule extends ClientModule {
    private static final String[] DIRECTIONS = {"South", "West", "North", "East"};

    public DirectionModule() {
        super("Direction", "Show the cardinal direction you are facing", ModuleCategory.WORLD);
    }

    public String getDirection(Minecraft client) {
        if (client.player == null) {
            return "";
        }

        int index = Math.floorMod(Math.round(client.player.getYRot() / 90.0f), 4);
        return "Facing: " + DIRECTIONS[index];
    }
}
