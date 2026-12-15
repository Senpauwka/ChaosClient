package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class ProjectileAim264 extends ClientModule264 {
    private static final double RANGE = 64.0D;
    private static final double AIM_CONE_DEGREES = 55.0D;
    private static final double MAX_FLIGHT_TICKS = 48.0D;
    private static final float MAX_YAW_STEP = 9.0F;
    private static final float MAX_PITCH_STEP = 7.0F;

    public ProjectileAim264() {
        super("ProjectileAim", "Lead moving targets with bows and throwable projectiles",
                ModuleCategory264.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gui.screen() != null) return;

        Player player = client.player;
        ProjectileProfile profile = projectileProfile(player.getMainHandItem(), player, client);
        if (profile == null) return;

        AimSolution bestAim = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity target : client.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(RANGE),
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && !player.isAlliedTo(entity)
                        && player.distanceToSqr(entity) <= RANGE * RANGE
                        && player.hasLineOfSight(entity))) {
            AimSolution aim = solve(player, target, profile);
            if (aim == null) continue;

            float yawDifference = wrapDegrees(aim.yaw - player.getYRot());
            float pitchDifference = aim.pitch - player.getXRot();
            double angularDistance = Math.hypot(yawDifference, pitchDifference);
            if (angularDistance > AIM_CONE_DEGREES) continue;

            double score = angularDistance + player.distanceTo(target) * 0.002D;
            if (score < bestScore) {
                bestScore = score;
                bestAim = aim;
            }
        }

        if (bestAim == null) return;
        float yawDelta = wrapDegrees(bestAim.yaw - player.getYRot());
        float pitchDelta = bestAim.pitch - player.getXRot();
        player.setYRot(player.getYRot() + clamp(yawDelta, -MAX_YAW_STEP, MAX_YAW_STEP));
        player.setXRot(player.getXRot() + clamp(pitchDelta, -MAX_PITCH_STEP, MAX_PITCH_STEP));
    }

    private ProjectileProfile projectileProfile(ItemStack stack, Player player, Minecraft client) {
        if (stack.is(Items.BOW)) {
            if (!player.isUsingItem()) return null;
            double charge = player.getTicksUsingItem() / 20.0D;
            double power = Math.min(1.0D, (charge * charge + 2.0D * charge) / 3.0D);
            if (power < 0.12D) return null;
            return new ProjectileProfile(3.0D * power, 0.05D);
        }

        if (stack.is(Items.CROSSBOW)) {
            if (!CrossbowItem.isCharged(stack) || !client.options.keyUse.isDown()) return null;
            return new ProjectileProfile(3.15D, 0.05D);
        }

        if (stack.is(Items.TRIDENT)) {
            if (!player.isUsingItem()) return null;
            return new ProjectileProfile(2.5D, 0.05D);
        }

        if (stack.is(Items.SNOWBALL) || stack.is(Items.EGG) || stack.is(Items.ENDER_PEARL)) {
            if (!client.options.keyUse.isDown()) return null;
            return new ProjectileProfile(1.5D, 0.03D);
        }

        if (stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)) {
            if (!client.options.keyUse.isDown()) return null;
            return new ProjectileProfile(0.5D, 0.05D);
        }
        return null;
    }

    private AimSolution solve(Player player, LivingEntity target, ProjectileProfile profile) {
        Vec3 origin = player.getEyePosition();
        Vec3 velocity = target.getDeltaMovement();
        double targetX = target.getX();
        double targetY = target.getY() + target.getBbHeight() * 0.62D;
        double targetZ = target.getZ();

        double dx = targetX - origin.x;
        double dz = targetZ - origin.z;
        double flightTicks = Math.sqrt(dx * dx + dz * dz) / profile.speed;

        for (int iteration = 0; iteration < 7; iteration++) {
            if (!Double.isFinite(flightTicks) || flightTicks <= 0.0D
                    || flightTicks > MAX_FLIGHT_TICKS) return null;

            double predictedX = targetX + velocity.x * flightTicks;
            double predictedY = targetY + velocity.y * flightTicks;
            double predictedZ = targetZ + velocity.z * flightTicks;
            double offsetX = predictedX - origin.x;
            double offsetY = predictedY - origin.y;
            double offsetZ = predictedZ - origin.z;
            double horizontalDistance = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
            if (horizontalDistance < 0.01D) return null;

            double verticalCorrection = offsetY
                    + 0.5D * profile.gravity * flightTicks * flightTicks;
            double pitchRadians = Math.atan2(verticalCorrection, horizontalDistance);
            double horizontalSpeed = profile.speed * Math.cos(pitchRadians);
            if (Math.abs(horizontalSpeed) < 0.01D) return null;

            double nextFlightTicks = horizontalDistance / horizontalSpeed;
            double yaw = Math.toDegrees(Math.atan2(-offsetX, offsetZ));
            double pitch = -Math.toDegrees(pitchRadians);
            flightTicks = (flightTicks + nextFlightTicks) * 0.5D;

            if (iteration == 6) return new AimSolution((float) yaw, (float) pitch);
        }
        return null;
    }

    private static float wrapDegrees(float angle) {
        angle %= 360.0F;
        if (angle >= 180.0F) angle -= 360.0F;
        if (angle < -180.0F) angle += 360.0F;
        return angle;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private record ProjectileProfile(double speed, double gravity) {}
    private record AimSolution(float yaw, float pitch) {}
}
