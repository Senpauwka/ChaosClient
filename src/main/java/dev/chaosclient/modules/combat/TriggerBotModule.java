package dev.chaosclient.modules.combat;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class TriggerBotModule extends ClientModule {
    private static final float READY_PROGRESS = 0.98F;
    private static final double RANGE = 4.4D;
    private static final double AIM_CONE_DEGREES = 18.0D;

    public TriggerBotModule() {
        super("TriggerBot", "Acquire and attack a nearby living target within a small aim cone",
                ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null
                || client.screen != null || client.player.isUsingItem()
                || !client.options.keyAttack.isDown()) return;

        Player player = client.player;
        if (player.getAttackStrengthScale(0.5F) < READY_PROGRESS) return;

        Vec3 look = player.getLookAngle().normalize();
        LivingEntity bestTarget = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (LivingEntity target : client.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(RANGE),
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && !player.isAlliedTo(entity)
                        && player.distanceToSqr(entity) <= RANGE * RANGE
                        && player.hasLineOfSight(entity))) {
            Vec3 toTarget = target.position()
                    .add(0.0D, target.getBbHeight() * 0.55D, 0.0D)
                    .subtract(player.getEyePosition());
            if (toTarget.lengthSqr() < 0.0001D) continue;

            double dot = look.dot(toTarget.normalize());
            double angle = Math.toDegrees(Math.acos(Math.max(-1.0D, Math.min(1.0D, dot))));
            if (angle > AIM_CONE_DEGREES) continue;

            double score = dot - player.distanceTo(target) * 0.0005D;
            if (score > bestScore) {
                bestScore = score;
                bestTarget = target;
            }
        }

        if (bestTarget != null) {
            client.gameMode.attack(player, bestTarget);
            player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
