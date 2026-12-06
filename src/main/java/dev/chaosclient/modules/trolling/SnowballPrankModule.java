package dev.chaosclient.modules.trolling;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public final class SnowballPrankModule extends ClientModule {
    private int cooldownTicks;

    public SnowballPrankModule() {
        super("SnowballPrank", "Throw a snowball or egg at the player under your crosshair", ModuleCategory.TROLLING);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
    }

    public void throwAtTarget(Minecraft client) {
        if (!isEnabled() || client.player == null || client.gameMode == null || cooldownTicks > 0) {
            return;
        }

        if (!(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof Player target)
                || target == client.player) {
            return;
        }

        var heldItem = client.player.getMainHandItem();
        if (!heldItem.is(Items.SNOWBALL) && !heldItem.is(Items.EGG)) {
            return;
        }

        client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        client.player.swing(InteractionHand.MAIN_HAND);
        cooldownTicks = 12;
    }
}
