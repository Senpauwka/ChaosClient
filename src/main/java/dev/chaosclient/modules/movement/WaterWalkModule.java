package dev.chaosclient.modules.movement;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class WaterWalkModule extends ClientModule {
    public WaterWalkModule() {
        super(
                "WaterWalk",
                "Keep your player on the water surface while moving",
                ModuleCategory.MOVEMENT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.player.isSpectator()
                || client.screen != null || client.options.keyJump.isDown()) {
            return;
        }

        var player = client.player;

        // Only engage at the surface. Fully submerged swimming remains under vanilla control.
        if (!player.isInWater() || player.isUnderWater()) {
            return;
        }

        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(velocity.x, 0.0, velocity.z);
        player.setOnGround(true);
    }
}
