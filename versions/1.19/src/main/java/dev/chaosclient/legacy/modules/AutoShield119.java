package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public final class AutoShield119 extends LegacyModule {
    private static final double THREAT_RANGE = 5.0;
    private static final double FACING_DOT_THRESHOLD = 0.72;

    private boolean forcedUse;

    public AutoShield119() {
        super("AutoShield", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.currentScreen != null) {
            releaseForcedUse(client);
            return;
        }

        PlayerEntity player = client.player;
        boolean hasShield = player.getMainHandStack().isOf(Items.SHIELD)
                || player.getOffHandStack().isOf(Items.SHIELD);
        if (!hasShield) {
            releaseForcedUse(client);
            return;
        }

        boolean threatNearby = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(THREAT_RANGE),
                target -> isThreatening(player, target)
        ).stream().findAny().isPresent();

        if (threatNearby) {
            if (!client.options.useKey.isPressed()) {
                client.options.useKey.setPressed(true);
                forcedUse = true;
            }
        } else {
            releaseForcedUse(client);
        }
    }

    private boolean isThreatening(PlayerEntity player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator()
                || player.isTeammate(target)
                || (!(target instanceof HostileEntity) && !(target instanceof PlayerEntity))
                || player.squaredDistanceTo(target) > THREAT_RANGE * THREAT_RANGE
                || !target.canSee(player)) {
            return false;
        }

        Vec3d toPlayer = player.getPos().subtract(target.getPos());
        if (toPlayer.lengthSquared() < 0.0001) {
            return true;
        }

        double facing = target.getRotationVec(1.0F).normalize().dotProduct(toPlayer.normalize());
        return facing >= FACING_DOT_THRESHOLD;
    }

    private void releaseForcedUse(MinecraftClient client) {
        if (forcedUse) {
            client.options.useKey.setPressed(false);
            forcedUse = false;
        }
    }

    @Override
    protected void onDisable() {
        releaseForcedUse(MinecraftClient.getInstance());
    }
}
