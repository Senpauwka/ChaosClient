package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class MomentumRoll264 extends ClientModule264 {
    private int cooldownTicks;

    public MomentumRoll264() {
        super("MomentumRoll", "Directional burst with adjustable distance and cooldown",
                ModuleCategory264.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (cooldownTicks > 0) cooldownTicks--;
    }

    public void performRoll(Minecraft client) {
        if (!isEnabled() || client.player == null || client.level == null
                || client.gui.screen() != null || cooldownTicks > 0) return;

        var player = client.player;
        if (!player.onGround() || player.isSpectator() || player.isPassenger()
                || player.isInWater() || player.isInLava() || player.isUsingItem()
                || player.getFoodData().getFoodLevel() <= 0
                || client.options.keyAttack.isDown()) return;

        Vec2 input = player.input.getMoveVector();
        Vec3 direction = new Vec3(input.x, 0.0D, input.y);
        if (direction.lengthSqr() < 0.0001D) {
            direction = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            direction = direction.normalize();
        }
        direction = direction.yRot((float) Math.toRadians(-player.getYRot()));

        double distance = ClientConfig264.momentumRollDistance();
        Vec3 velocity = player.getDeltaMovement();
        Vec3 horizontal = new Vec3(velocity.x + direction.x * distance,
                0.0D, velocity.z + direction.z * distance);
        double cap = distance + 0.65D;
        if (horizontal.length() > cap) horizontal = horizontal.normalize().scale(cap);

        player.setDeltaMovement(horizontal.x, velocity.y, horizontal.z);
        cooldownTicks = ClientConfig264.momentumRollCooldownTicks();
    }
}
