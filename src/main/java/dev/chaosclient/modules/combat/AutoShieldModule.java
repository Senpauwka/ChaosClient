package dev.chaosclient.modules.combat;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class AutoShieldModule extends ClientModule {
    private static final double THREAT_RANGE = 5.0;
    private static final double FACING_DOT_THRESHOLD = 0.72;

    private boolean forcedUse;

    public AutoShieldModule() {
        super(
                "AutoShield",
                "Automatically raise a held shield when a nearby enemy faces you",
                ModuleCategory.COMBAT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.screen != null) {
            releaseForcedUse(client);
            return;
        }

        Player player = client.player;
        boolean hasShield = player.getMainHandItem().is(Items.SHIELD)
                || player.getOffhandItem().is(Items.SHIELD);
        if (!hasShield) {
            releaseForcedUse(client);
            return;
        }

        boolean threatNearby = client.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(THREAT_RANGE),
                entity -> isThreatening(player, entity)
        ).stream().anyMatch(entity -> true);

        if (threatNearby && !client.options.keyUse.isDown()) {
            client.options.keyUse.setDown(true);
            forcedUse = true;
        } else if (!threatNearby) {
            releaseForcedUse(client);
        }
    }

    private boolean isThreatening(Player player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator()
                || player.distanceToSqr(target) > THREAT_RANGE * THREAT_RANGE
                || !target.hasLineOfSight(player)) {
            return false;
        }

        Vec3 toPlayer = player.position().subtract(target.position());
        if (toPlayer.lengthSqr() < 0.0001) {
            return true;
        }

        double facing = target.getLookAngle().normalize().dot(toPlayer.normalize());
        return facing >= FACING_DOT_THRESHOLD;
    }

    private void releaseForcedUse(Minecraft client) {
        if (forcedUse) {
            client.options.keyUse.setDown(false);
            forcedUse = false;
        }
    }

    @Override
    protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        releaseForcedUse(client);
    }
}
