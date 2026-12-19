package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class WallCling119 extends LegacyModule {
    private static final double FALL_SPEED = -0.075;
    private static final double CLIMB_SPEED = 0.19;
    private static final double KICK_HORIZONTAL = 0.72;
    private static final double KICK_VERTICAL = 0.68;
    private static final int KICK_COOLDOWN_TICKS = 10;

    private int kickCooldown;
    private boolean repulsionEnabled = true;

    public WallCling119() {
        super("WallCling", false);
    }

    public boolean isRepulsionEnabled() {
        return repulsionEnabled;
    }

    public void setRepulsionEnabled(boolean enabled) {
        repulsionEnabled = enabled;
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (kickCooldown > 0) kickCooldown--;
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        var player = client.player;
        if (player.isOnGround() || player.isSpectator() || player.hasVehicle()
                || player.isTouchingWater() || player.isInLava()
                || !player.horizontalCollision || !client.options.sneakKey.isPressed()) {
            return;
        }

        Vec3d velocity = player.getVelocity();
        if (client.options.jumpKey.isPressed()) {
            if (repulsionEnabled && client.options.forwardKey.isPressed() && kickCooldown == 0) {
                Vec3d away = new Vec3d(-velocity.x, 0.0, -velocity.z);
                if (away.lengthSquared() < 0.0001) {
                    Vec3d look = player.getRotationVec(1.0F);
                    away = new Vec3d(-look.x, 0.0, -look.z);
                }
                if (away.lengthSquared() > 0.0001) {
                    away = away.normalize();
                    player.setVelocity(away.x * KICK_HORIZONTAL, KICK_VERTICAL,
                            away.z * KICK_HORIZONTAL);
                    kickCooldown = KICK_COOLDOWN_TICKS;
                    return;
                }
            }
            player.setVelocity(velocity.x * 0.35, CLIMB_SPEED, velocity.z * 0.35);
            return;
        }

        player.setVelocity(velocity.x * 0.15, Math.max(velocity.y, FALL_SPEED),
                velocity.z * 0.15);
    }
}
