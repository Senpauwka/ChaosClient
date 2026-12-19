package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;

public final class AutoSprint119 extends LegacyModule {
    public AutoSprint119() {
        super("AutoSprint", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.player.input == null
                || client.currentScreen != null || client.player.isSpectator()) {
            return;
        }

        if (client.player.input.pressingForward && !client.options.sneakKey.isPressed()) {
            client.player.setSprinting(true);
        }
    }
}
