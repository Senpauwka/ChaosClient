package dev.chaosclient.modules.movement;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class WallClingModule extends ClientModule {
    private static final double FALL = -0.075D;
    private static final double CLIMB = 0.19D;
    private static final double KICK_H = 0.72D;
    private static final double KICK_V = 0.68D;
    private static final int KICK_CD = 10;

    private int cooldown;
    private boolean repulsionEnabled = true;

    public WallClingModule() {
        super("WallCling", "Cling to any contacted wall with Shift; hold Space to climb",
                ModuleCategory.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldown > 0) cooldown--;
        if (client.player == null || client.level == null || client.screen != null) return;

        var player = client.player;
        if (player.onGround() || player.isSpectator() || player.isPassenger()
                || player.isInWater() || player.isInLava()
                || !player.horizontalCollision || !client.options.keyShift.isDown()) return;

        Vec3 velocity = player.getDeltaMovement();
        if (client.options.keyJump.isDown()) {
            if (repulsionEnabled && player.input.forwardImpulse > 0.0F && cooldown == 0) {
                Vec3 away = new Vec3(-velocity.x, 0.0D, -velocity.z);
                if (away.lengthSqr() < 0.0001D) {
                    Vec3 look = player.getLookAngle();
                    away = new Vec3(-look.x, 0.0D, -look.z);
                }
                if (away.lengthSqr() > 0.0001D) {
                    away = away.normalize();
                    player.setDeltaMovement(away.x * KICK_H, KICK_V, away.z * KICK_H);
                    cooldown = KICK_CD;
                    return;
                }
            }
            player.setDeltaMovement(velocity.x * 0.35D, CLIMB, velocity.z * 0.35D);
            return;
        }

        player.setDeltaMovement(velocity.x * 0.15D,
                Math.max(velocity.y, FALL), velocity.z * 0.15D);
    }

    public boolean isRepulsionEnabled() {
        return repulsionEnabled;
    }

    public void toggleRepulsion() {
        repulsionEnabled = !repulsionEnabled;
    }
}
