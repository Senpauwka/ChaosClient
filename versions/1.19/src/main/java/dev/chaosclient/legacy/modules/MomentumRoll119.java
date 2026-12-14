package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class MomentumRoll119 extends LegacyModule {
    private static final double BURST_SPEED = 1.65;
    private static final int COOLDOWN_TICKS = 20;
    private int cooldown;

    public MomentumRoll119() {
        super("MomentumRoll", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (cooldown > 0) cooldown--;
    }

    public void performRoll(MinecraftClient client) {
        if (!isEnabled() || client.player == null || client.world == null
                || client.currentScreen != null || cooldown > 0) return;

        var player = client.player;
        if (!player.isOnGround() || player.isSpectator() || player.hasVehicle()
                || player.isTouchingWater() || player.isInLava()
                || player.isUsingItem() || player.isRemoved()) return;

        float forward = player.input.movementForward;
        float sideways = player.input.movementSideways;
        double yaw = Math.toRadians(player.getYaw());
        Vec3d direction = new Vec3d(
                -Math.sin(yaw) * forward + Math.cos(yaw) * sideways,
                0.0,
                Math.cos(yaw) * forward + Math.sin(yaw) * sideways
        );

        if (direction.lengthSquared() < 0.0001) {
            Vec3d look = player.getRotationVec(1.0F);
            direction = new Vec3d(look.x, 0.0, look.z);
        }
        if (direction.lengthSquared() < 0.0001) return;

        direction = direction.normalize();
        Vec3d current = player.getVelocity();
        player.setVelocity(
                direction.x * BURST_SPEED,
                Math.max(current.y, 0.12),
                direction.z * BURST_SPEED
        );
        cooldown = COOLDOWN_TICKS;
    }
}
