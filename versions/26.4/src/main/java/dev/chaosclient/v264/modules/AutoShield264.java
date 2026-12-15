package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import dev.chaosclient.v264.mixin.KeyMappingAccessor264;
import dev.chaosclient.v264.mixin.MouseHandlerAccessor264;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class AutoShield264 extends ClientModule264 {
    private static final double THREAT_RANGE = 5.0D;
    private static final double FACING_DOT_THRESHOLD = 0.72D;

    private boolean forcedUse;

    public AutoShield264() {
        super("AutoShield", "Raise a held shield when a nearby hostile faces you",
                ModuleCategory264.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gui.screen() != null) {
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

        // If the player physically presses Use, let that input own the key.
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

        InputConstants.Key key = ((KeyMappingAccessor264) client.options.keyUse).chaosclient$getBoundKey();
        if (key.getType() == InputConstants.Type.MOUSE) {
            return switch (key.getValue()) {
                case 0 -> ((MouseHandlerAccessor264) client.mouseHandler).chaosclient$isLeftPressed();
                case 1 -> ((MouseHandlerAccessor264) client.mouseHandler).chaosclient$isRightPressed();
                case 2 -> ((MouseHandlerAccessor264) client.mouseHandler).chaosclient$isMiddlePressed();
                default -> false;
            };
        }
        return InputConstants.isKeyDown(key.getValue());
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
