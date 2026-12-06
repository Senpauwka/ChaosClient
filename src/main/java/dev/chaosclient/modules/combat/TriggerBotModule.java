package dev.chaosclient.modules.combat;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public final class TriggerBotModule extends ClientModule {
    private static final float REQUIRED_ATTACK_STRENGTH = 0.98F;

    public TriggerBotModule() {
        super(
                "TriggerBot",
                "Automatically attack a living target under the crosshair when ready",
                ModuleCategory.COMBAT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null
                || client.screen != null || client.player.isUsingItem()) {
            return;
        }

        if (!(client.hitResult instanceof EntityHitResult hit)) {
            return;
        }

        if (!(hit.getEntity() instanceof LivingEntity target)
                || target == client.player
                || !target.isAlive()
                || target.isSpectator()
                || !client.player.hasLineOfSight(target)) {
            return;
        }

        // Respect the vanilla attack cooldown; the server still validates the hit normally.
        if (client.player.getAttackStrengthScale(0.5F) < REQUIRED_ATTACK_STRENGTH) {
            return;
        }

        client.gameMode.attack(client.player, target);
        client.player.swing(InteractionHand.MAIN_HAND);
    }
}
