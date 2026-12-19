package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class WallCling264 extends ClientModule264 {
    private static final double FALL_SPEED = -0.075D;
    private static final double CLIMB_SPEED = 0.19D;
    private static final double KICK_HORIZONTAL = 0.72D;
    private static final double KICK_VERTICAL = 0.68D;
    private static final int KICK_COOLDOWN_TICKS = 10;

    private int cooldown;

    public WallCling264() {
        super("WallCling", "Cling to contacted walls with Shift; hold Space to climb",
                ModuleCategory264.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldown > 0) cooldown--;
        if (client.player == null || client.level == null || client.gui.screen() != null) return;

        var player = client.player;
        if (player.onGround() || player.isSpectator() || player.isPassenger()
                || player.isInWater() || player.isInLava()
                || !player.horizontalCollision || !client.options.keyShift.isDown()) return;

        Vec3 velocity = player.getDeltaMovement();
        if (client.options.keyJump.isDown()) {
            if (ClientConfig264.wallClingRepulsion()
                    && player.input.forwardImpulse > 0.0F && cooldown == 0) {
                Vec3 away = new Vec3(-velocity.x, 0.0D, -velocity.z);
                if (away.lengthSqr() < 0.0001D) {
                    Vec3 look = player.getLookAngle();
                    away = new Vec3(-look.x, 0.0D, -look.z);
                }
                if (away.lengthSqr() > 0.0001D) {
                    away = away.normalize();
                    player.setDeltaMovement(away.x * KICK_HORIZONTAL, KICK_VERTICAL,
                            away.z * KICK_HORIZONTAL);
                    cooldown = KICK_COOLDOWN_TICKS;
                    return;
                }
            }
            player.setDeltaMovement(velocity.x * 0.35D, CLIMB_SPEED, velocity.z * 0.35D);
            return;
        }

        player.setDeltaMovement(velocity.x * 0.15D,
                Math.max(velocity.y, FALL_SPEED), velocity.z * 0.15D);
    }
}
