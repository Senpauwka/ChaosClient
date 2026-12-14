package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class TriggerBot119 extends LegacyModule {
    private static final double RANGE = 4.4;
    private static final double AIM_CONE_DEGREES = 18.0;
    private static final float READY_PROGRESS = 0.98F;

    public TriggerBot119() {
        super("TriggerBot", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || client.player.isUsingItem()
                || !client.options.attackKey.isPressed()) {
            return;
        }

        PlayerEntity player = client.player;
        if (player.getAttackCooldownProgress(0.5F) < READY_PROGRESS) {
            return;
        }

        Vec3d look = player.getRotationVec(1.0F).normalize();
        Box searchBox = player.getBoundingBox().expand(RANGE);
        LivingEntity bestTarget = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (LivingEntity target : client.world.getEntitiesByClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && !player.isTeammate(entity)
                        && player.squaredDistanceTo(entity) <= RANGE * RANGE
                        && player.canSee(entity))) {
            Vec3d aimPoint = new Vec3d(
                    target.getX(),
                    target.getY() + target.getHeight() * 0.55,
                    target.getZ()
            );
            Vec3d toTarget = aimPoint.subtract(player.getEyePos());
            if (toTarget.lengthSquared() < 0.0001) {
                continue;
            }

            double dot = look.dotProduct(toTarget.normalize());
            double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
            if (angle > AIM_CONE_DEGREES) {
                continue;
            }

            double score = dot - player.distanceTo(target) * 0.0005;
            if (score > bestScore) {
                bestScore = score;
                bestTarget = target;
            }
        }

        if (bestTarget != null) {
            client.interactionManager.attackEntity(player, bestTarget);
            player.swingHand(Hand.MAIN_HAND);
        }
    }
}
