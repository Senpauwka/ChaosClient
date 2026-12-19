package dev.chaosclient.modules.combat;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import dev.chaosclient.mixin.client.KeyMappingAccessor;
import dev.chaosclient.mixin.client.MouseHandlerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class AutoShieldModule extends ClientModule {
    private static final double THREAT_RANGE = 5.0D;
    private static final double FACING_DOT_THRESHOLD = 0.72D;

    private boolean forcedUse;

    public AutoShieldModule() {
        super("AutoShield", "Automatically raise a held shield when a nearby enemy faces you",
                ModuleCategory.COMBAT);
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
        ).stream().findAny().isPresent();

        if (!threatNearby) {
            releaseForcedUse(client);
            return;
        }

        // A physical press belongs to the player, not to this module.
        if (isPhysicalUsePressed(client)) {
            forcedUse = false;
            return;
        }

        if (!client.options.keyUse.isDown()) {
            client.options.keyUse.setDown(true);
        }
        forcedUse = true;
    }

    private boolean isThreatening(Player player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator()
                || player.isAlliedTo(target)
                || (!(target instanceof Enemy) && !(target instanceof Player))
                || player.distanceToSqr(target) > THREAT_RANGE * THREAT_RANGE
                || !target.hasLineOfSight(player)) {
            return false;
        }

        Vec3 toPlayer = player.position().subtract(target.position());
        if (toPlayer.lengthSqr() < 0.0001D) return true;

        double facing = target.getLookAngle().normalize().dot(toPlayer.normalize());
        return facing >= FACING_DOT_THRESHOLD;
    }

    private boolean isPhysicalUsePressed(Minecraft client) {
        if (client == null || client.options.keyUse.isUnbound()) return false;

        InputConstants.Key key = ((KeyMappingAccessor) client.options.keyUse).chaosclient$getBoundKey();
        if (key.getType() == InputConstants.Type.MOUSE) {
            MouseHandlerAccessor mouse = (MouseHandlerAccessor) client.mouseHandler;
            return switch (key.getValue()) {
                case 0 -> mouse.chaosclient$isLeftPressed();
                case 1 -> mouse.chaosclient$isRightPressed();
                case 2 -> mouse.chaosclient$isMiddlePressed();
                default -> false;
            };
        }
        return InputConstants.isKeyDown(client.getWindow(), key.getValue());
    }

    private void releaseForcedUse(Minecraft client) {
        if (!forcedUse) return;
        if (!isPhysicalUsePressed(client)) {
            client.options.keyUse.setDown(false);
        }
        forcedUse = false;
    }

    @Override
    protected void onDisable() {
        releaseForcedUse(Minecraft.getInstance());
    }
}
