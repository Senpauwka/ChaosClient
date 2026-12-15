package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;

public final class AutoJump264 extends ClientModule264 {
    public AutoJump264() {
        super("AutoJump", "Automatically jump while moving forward", ModuleCategory264.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.player.input == null) return;
        if (client.player.onGround()
                && client.player.input.hasForwardImpulse()
                && !client.player.isShiftKeyDown()) {
            client.player.jumpFromGround();
        }
    }
}
