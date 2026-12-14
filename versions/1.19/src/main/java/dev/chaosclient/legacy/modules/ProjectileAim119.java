package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ProjectileAim119 extends LegacyModule {
    private static final double RANGE = 64.0;
    private static final double AIM_CONE_DEGREES = 55.0;
    private static final double MAX_FLIGHT_TICKS = 48.0;
    private static final float MAX_YAW_STEP = 9.0F;
    private static final float MAX_PITCH_STEP = 7.0F;

    public ProjectileAim119() {
        super("ProjectileAim", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.currentScreen != null) {
            return;
        }

        PlayerEntity player = client.player;
        ProjectileProfile profile = getProjectileProfile(client, player.getMainHandStack(), player);
        if (profile == null) {
            return;
        }

        Box searchBox = player.getBoundingBox().expand(RANGE);
        AimSolution bestAim = null;
        double bestScore = Double.MAX_VALUE;

        for (LivingEntity target : client.world.getEntitiesByClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && !player.isTeammate(entity)
                        && player.squaredDistanceTo(entity) <= RANGE * RANGE
                        && player.canSee(entity))) {
            AimSolution aim = solve(player, target, profile);
            if (aim == null) {
                continue;
            }

            float yawDifference = wrapDegrees(aim.yaw - player.getYaw());
            float pitchDifference = aim.pitch - player.getPitch();
            double angularDistance = Math.hypot(yawDifference, pitchDifference);
            if (angularDistance > AIM_CONE_DEGREES) {
                continue;
            }

            double score = angularDistance + player.distanceTo(target) * 0.002;
            if (score < bestScore) {
                bestScore = score;
                bestAim = aim;
            }
        }

        if (bestAim == null) {
            return;
        }

        float yawDelta = wrapDegrees(bestAim.yaw - player.getYaw());
        float pitchDelta = bestAim.pitch - player.getPitch();
        player.setYaw(player.getYaw() + clamp(yawDelta, -MAX_YAW_STEP, MAX_YAW_STEP));
        player.setPitch(player.getPitch() + clamp(pitchDelta, -MAX_PITCH_STEP, MAX_PITCH_STEP));
    }

    private ProjectileProfile getProjectileProfile(
            MinecraftClient client, ItemStack stack, PlayerEntity player) {
        if (stack.isOf(Items.BOW)) {
            if (!player.isUsingItem() || !player.getActiveItem().isOf(Items.BOW)) {
                return null;
            }
            double charge = player.getItemUseTime() / 20.0;
            double power = Math.min(1.0, (charge * charge + 2.0 * charge) / 3.0);
            if (power < 0.12) {
                return null;
            }
            return new ProjectileProfile(3.0 * power, 0.05);
        }

        if (stack.getItem() instanceof CrossbowItem && isCrossbowCharged(stack)
                && client.options.useKey.isPressed()) {
            return new ProjectileProfile(3.15, 0.05);
        }

        if (stack.isOf(Items.TRIDENT)) {
            if (!player.isUsingItem() || !player.getActiveItem().isOf(Items.TRIDENT)) {
                return null;
            }
            return new ProjectileProfile(2.5, 0.05);
        }

        if (stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG)
                || stack.isOf(Items.ENDER_PEARL)) {
            if (!client.options.useKey.isPressed()) {
                return null;
            }
            return new ProjectileProfile(1.5, 0.03);
        }

        if (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION)) {
            if (!client.options.useKey.isPressed()) {
                return null;
            }
            return new ProjectileProfile(0.5, 0.05);
        }

        return null;
    }

    private boolean isCrossbowCharged(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.getBoolean("Charged");
    }

    private AimSolution solve(PlayerEntity player, LivingEntity target, ProjectileProfile profile) {
        Vec3d origin = player.getEyePos();
        Vec3d targetVelocity = target.getVelocity();

        double targetX = target.getX();
        double targetY = target.getY() + target.getHeight() * 0.62;
        double targetZ = target.getZ();

        double initialDx = targetX - origin.x;
        double initialDz = targetZ - origin.z;
        double flightTicks = Math.sqrt(initialDx * initialDx + initialDz * initialDz) / profile.speed;

        for (int iteration = 0; iteration < 7; iteration++) {
            if (!Double.isFinite(flightTicks) || flightTicks <= 0.0
                    || flightTicks > MAX_FLIGHT_TICKS) {
                return null;
            }

            double predictedX = targetX + targetVelocity.x * flightTicks;
            double predictedY = targetY + targetVelocity.y * flightTicks;
            double predictedZ = targetZ + targetVelocity.z * flightTicks;

            double dx = predictedX - origin.x;
            double dy = predictedY - origin.y;
            double dz = predictedZ - origin.z;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance < 0.01) {
                return null;
            }

            double verticalCorrection = dy + 0.5 * profile.gravity * flightTicks * flightTicks;
            double pitchRadians = Math.atan2(verticalCorrection, horizontalDistance);
            double horizontalSpeed = profile.speed * Math.cos(pitchRadians);
            if (Math.abs(horizontalSpeed) < 0.01) {
                return null;
            }

            double nextFlightTicks = horizontalDistance / horizontalSpeed;
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            double pitch = -Math.toDegrees(pitchRadians);
            flightTicks = (flightTicks + nextFlightTicks) * 0.5;

            if (iteration == 6) {
                return new AimSolution((float) yaw, (float) pitch);
            }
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

    private static final class ProjectileProfile {
        private final double speed;
        private final double gravity;

        private ProjectileProfile(double speed, double gravity) {
            this.speed = speed;
            this.gravity = gravity;
        }
    }

    private static final class AimSolution {
        private final float yaw;
        private final float pitch;

        private AimSolution(float yaw, float pitch) {
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}
