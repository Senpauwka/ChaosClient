package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class WaterWalk119 extends LegacyModule {
    public WaterWalk119() {
        super("WaterWalk", false);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.player.isSpectator()
                || client.currentScreen != null || client.options.sneakKey.isPressed()
                || !client.player.isTouchingWater()) {
            return;
        }

        var player = client.player;
        BlockPos feet = new BlockPos(
                MathHelper.floor(player.getX()),
                MathHelper.floor(player.getBoundingBox().minY + 0.05),
                MathHelper.floor(player.getZ()));
        double surface = Double.NaN;

        for (int offset = 0; offset < 16; offset++) {
            BlockPos pos = feet.up(offset);
            FluidState fluid = client.world.getFluidState(pos);
            if (!fluid.isIn(FluidTags.WATER)) {
                if (offset > 0) {
                    break;
                }
                continue;
            }
            surface = pos.getY() + fluid.getHeight(client.world, pos);
        }

        if (!Double.isFinite(surface)) {
            return;
        }

        double gap = surface - player.getBoundingBox().minY;
        Vec3d velocity = player.getVelocity();
        if (gap > 0.06) {
            double lift = Math.max(0.08, Math.min(0.28, gap * 0.35));
            player.setVelocity(velocity.x, Math.max(velocity.y, lift), velocity.z);
            return;
        }

        player.setVelocity(velocity.x, 0.0, velocity.z);
        player.setOnGround(true);
    }
}
