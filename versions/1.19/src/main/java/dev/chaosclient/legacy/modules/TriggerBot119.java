package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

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
                || !client.options.attackKey.isPressed()
                || !(client.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }

        PlayerEntity player = client.player;
        if (player.getAttackCooldownProgress(0.5F) < READY_PROGRESS) {
            return;
        }

        if (!(hit.getEntity() instanceof LivingEntity target)
                || target == player || !target.isAlive() || target.isSpectator()
                || player.isTeammate(target) || !player.canSee(target)
                || player.squaredDistanceTo(target) > RANGE * RANGE) {
            return;
        }

        client.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
    }
}
