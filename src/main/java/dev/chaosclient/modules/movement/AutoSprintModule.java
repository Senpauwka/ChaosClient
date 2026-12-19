package dev.chaosclient.modules.movement;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;

public final class AutoSprintModule extends ClientModule {
    public AutoSprintModule() {
        super("AutoSprint", "Automatically sprint while moving forward", ModuleCategory.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.player.input == null || client.screen != null
                || client.player.isSpectator()) {
            return;
        }

        if (client.player.input.forwardImpulse > 0.0F && !client.player.isShiftKeyDown()) {
            client.player.setSprinting(true);
        }
    }
}
