package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;

public final class AutoJump119 extends LegacyModule {
    public AutoJump119() {
        super("AutoJump", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.player.input == null
                || client.currentScreen != null || client.player.isSpectator()) {
            return;
        }

        if (client.player.isOnGround()
                && client.player.input.pressingForward
                && !client.options.sneakKey.isPressed()) {
            client.player.jump();
        }
    }
}
