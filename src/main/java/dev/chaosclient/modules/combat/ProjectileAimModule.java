package dev.chaosclient.modules.combat;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class ProjectileAimModule extends ClientModule {
    private static final double MAX_RANGE = 48.0;
    private static final double MAX_ACQUISITION_ANGLE = 38.0;
    private static final double MAX_FLIGHT_TICKS = 40.0;

    public ProjectileAimModule() {
        super(
                "ProjectileAim",
                "Lead moving players with bows and throwable projectiles",
                ModuleCategory.COMBAT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.screen != null) {
            return;
        }

        Player player = client.player;
        ItemStack held = player.getMainHandItem();
        ProjectileProfile profile = getProfile(held, player);
        if (profile == null || (!player.isUsingItem() && !client.options.keyUse.isDown())) {
            return;
        }

        Player bestTarget = null;
        AimSolution bestSolution = null;
        double bestScore = Double.MAX_VALUE;

        for (Player target : client.level.players()) {
            if (target == player || !target.isAlive() || target.isSpectator()
                    || player.distanceTo(target) > MAX_RANGE
                    || !player.hasLineOfSight(target)) {
                continue;
            }

            AimSolution solution = solve(player, target, profile);
            if (solution == null) {
                continue;
            }

            double yawError = wrapDegrees(solution.yaw - player.getYRot());
            double pitchError = solution.pitch - player.getXRot();
            double angle = Math.hypot(yawError, pitchError);
            if (angle > MAX_ACQUISITION_ANGLE) {
                continue;
            }

            // Prefer the target already closest to the crosshair, with a small distance tie-breaker.
            double score = angle + player.distanceTo(target) * 0.002;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = target;
                bestSolution = solution;
            }
        }

        if (bestTarget == null || bestSolution == null) {
            return;
        }

        float yawDelta = wrapDegrees(bestSolution.yaw - player.getYRot());
        float pitchDelta = bestSolution.pitch - player.getXRot();

        // Smooth correction avoids an abrupt camera snap.
        player.setYRot(player.getYRot() + clamp(yawDelta, -7.0F, 7.0F));
        player.setXRot(player.getXRot() + clamp(pitchDelta, -5.0F, 5.0F));
    }

    private ProjectileProfile getProfile(ItemStack stack, Player player) {
        if (stack.is(Items.BOW)) {
            if (!player.isUsingItem()) {
                return null;
            }

            double charge = player.getTicksUsingItem() / 20.0;
            double power = Math.min(1.0, (charge * charge + 2.0 * charge) / 3.0);
            if (power < 0.12) {
                return null;
            }
            return new ProjectileProfile(3.0 * power, 0.05);
        }

        if (stack.is(Items.CROSSBOW)) {
            return new ProjectileProfile(3.15, 0.05);
        }
        if (stack.is(Items.TRIDENT)) {
            return new ProjectileProfile(2.5, 0.05);
        }
        if (stack.is(Items.SNOWBALL) || stack.is(Items.EGG) || stack.is(Items.ENDER_PEARL)) {
            return new ProjectileProfile(1.5, 0.03);
        }
        if (stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)) {
            return new ProjectileProfile(0.5, 0.05);
        }

        return null;
    }

    private AimSolution solve(Player shooter, Player target, ProjectileProfile profile) {
        Vec3 origin = shooter.getEyePosition();
        Vec3 targetVelocity = target.getDeltaMovement();

        double targetX = target.getX();
        double targetY = target.getY() + target.getBbHeight() * 0.62;
        double targetZ = target.getZ();

        double flightTicks = Math.sqrt(
                square(targetX - origin.x) + square(targetZ - origin.z)
        ) / profile.speed;

        for (int i = 0; i < 5; i++) {
            if (!Double.isFinite(flightTicks) || flightTicks <= 0.0 || flightTicks > MAX_FLIGHT_TICKS) {
                return null;
            }

            double predictedX = targetX + targetVelocity.x * flightTicks;
            double predictedY = targetY + targetVelocity.y * flightTicks;
            double predictedZ = targetZ + targetVelocity.z * flightTicks;

            double dx = predictedX - origin.x;
            double dz = predictedZ - origin.z;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance < 0.01) {
                return null;
            }

            double verticalCompensation = predictedY - origin.y
                    + 0.5 * profile.gravity * flightTicks * flightTicks;
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            double pitch = -Math.toDegrees(Math.atan2(verticalCompensation, horizontalDistance));

            double nextFlightTicks = horizontalDistance
                    / (profile.speed * Math.cos(Math.toRadians(pitch)));
            flightTicks = (flightTicks + nextFlightTicks) * 0.5;

            if (i == 4) {
                return new AimSolution((float) yaw, (float) pitch);
            }
        }

        return null;
    }

    private static double square(double value) {
        return value * value;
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

    private record ProjectileProfile(double speed, double gravity) {
    }

    private record AimSolution(float yaw, float pitch) {
    }
}
