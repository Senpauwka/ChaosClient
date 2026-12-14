package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;

public final class Direction264 extends ClientModule264 {
    private static final String[] DIRECTIONS = {"South", "West", "North", "East"};

    public Direction264() {
        super("Direction", "Show the cardinal direction you are facing", ModuleCategory264.WORLD);
    }

    public String value(Minecraft client) {
        if (client.player == null) return "";
        int index = Math.floorMod(Math.round(client.player.getYRot() / 90.0f), 4);
        return "Facing: " + DIRECTIONS[index];
    }
}
