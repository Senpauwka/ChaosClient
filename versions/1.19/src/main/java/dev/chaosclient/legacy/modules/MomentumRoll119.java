package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class MomentumRoll119 extends LegacyModule {
    private double rollDistance = 2.10;
    private int configuredCooldownTicks = 20;
    private int cooldown;

    public MomentumRoll119() {
        super("MomentumRoll", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (cooldown > 0) cooldown--;
    }

    public double getRollDistance() { return rollDistance; }

    public int getConfiguredCooldownTicks() { return configuredCooldownTicks; }

    public void setRollDistance(double value) { rollDistance = Math.max(0.5, Math.min(6.0, value)); }

    public void setConfiguredCooldownTicks(int value) { configuredCooldownTicks = Math.max(0, Math.min(200, value)); }

    public void performRoll(MinecraftClient client) {
        if (!isEnabled() || client.player == null || client.world == null
                || client.currentScreen != null || cooldown > 0) return;

        var player = client.player;
        if (!player.isOnGround() || player.isSpectator() || player.hasVehicle()
                || player.isTouchingWater() || player.isInLava()
                || player.isUsingItem() || player.isRemoved()
                || player.getHungerManager().getFoodLevel() <= 0
                || client.options.attackKey.isPressed()) return;

        float forward = player.input.movementForward;
        float sideways = player.input.movementSideways;
        double yaw = Math.toRadians(player.getYaw());
        Vec3d direction = new Vec3d(
                -Math.sin(yaw) * forward + Math.cos(yaw) * sideways,
                0.0,
                Math.cos(yaw) * forward + Math.sin(yaw) * sideways
        );

        if (direction.lengthSquared() < 0.0001) {
            direction = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
        }
        direction = direction.normalize();

        Vec3d velocity = player.getVelocity();
        Vec3d horizontal = new Vec3d(
                velocity.x + direction.x * rollDistance,
                0.0,
                velocity.z + direction.z * rollDistance
        );
        double cap = rollDistance + 0.65;
        if (horizontal.length() > cap) horizontal = horizontal.normalize().multiply(cap);

        player.setVelocity(horizontal.x, velocity.y, horizontal.z);
        cooldown = configuredCooldownTicks;
    }
}
