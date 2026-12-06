package dev.chaosclient.modules.movement;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class MomentumRollModule extends ClientModule {
    private static final double ROLL_IMPULSE = 2.10;
    private static final double MAX_HORIZONTAL_SPEED = 2.35;
    private static final int COOLDOWN_TICKS = 20;

    private int cooldownTicks;

    public MomentumRollModule() {
        super(
                "MomentumRoll",
                "A stronger directional burst inspired by Combat Roll",
                ModuleCategory.MOVEMENT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
    }

    public void performRoll(Minecraft client) {
        if (!isEnabled() || client.player == null || client.level == null
                || client.screen != null || cooldownTicks > 0) {
            return;
        }

        var player = client.player;
        if (!player.onGround() || player.isSpectator() || player.isPassenger()
                || player.isInWater() || player.isInLava() || player.isUsingItem()
                || player.getFoodData().getFoodLevel() <= 0
                || client.options.keyAttack.isDown()) {
            return;
        }

        Vec2 input = player.input.getMoveVector();
        Vec3 direction = new Vec3(input.x, 0.0, input.y);
        if (direction.lengthSqr() < 0.0001) {
            direction = new Vec3(0.0, 0.0, 1.0);
        } else {
            direction = direction.normalize();
        }

        direction = direction.yRot((float) Math.toRadians(-player.getYRot()));

        Vec3 velocity = player.getDeltaMovement();
        Vec3 horizontal = new Vec3(
                velocity.x + direction.x * ROLL_IMPULSE,
                0.0,
                velocity.z + direction.z * ROLL_IMPULSE
        );

        if (horizontal.length() > MAX_HORIZONTAL_SPEED) {
            horizontal = horizontal.normalize().scale(MAX_HORIZONTAL_SPEED);
        }

        player.setDeltaMovement(horizontal.x, velocity.y, horizontal.z);
        cooldownTicks = COOLDOWN_TICKS;
    }
}
