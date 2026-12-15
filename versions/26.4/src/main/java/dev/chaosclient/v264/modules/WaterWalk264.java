package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public final class WaterWalk264 extends ClientModule264 {
    public WaterWalk264() {
        super("WaterWalk", "Rise to the water surface and move across it without losing sprint momentum",
                ModuleCategory264.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.player.isSpectator()
                || client.gui.screen() != null || client.options.keyShift.isDown()
                || !client.player.isInWater()) return;

        var player = client.player;
        BlockPos feet = BlockPos.containing(player.getX(),
                player.getBoundingBox().minY + 0.05D, player.getZ());
        double surface = Double.NaN;
        for (int i = 0; i < 16; i++) {
            BlockPos pos = feet.above(i);
            FluidState fluid = client.level.getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) {
                if (i > 0) break;
                continue;
            }
            surface = pos.getY() + fluid.getHeight(client.level, pos);
        }
        if (!Double.isFinite(surface)) return;

        double gap = surface - player.getBoundingBox().minY;
        Vec3 velocity = player.getDeltaMovement();
        if (gap > 0.06D) {
            double lift = Math.max(0.08D, Math.min(0.28D, gap * 0.35D));
            player.setDeltaMovement(velocity.x, Math.max(velocity.y, lift), velocity.z);
            return;
        }
        player.setDeltaMovement(velocity.x, 0.0D, velocity.z);
        player.setOnGround(true);
    }
}
