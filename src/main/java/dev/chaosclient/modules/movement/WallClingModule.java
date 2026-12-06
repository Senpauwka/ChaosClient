package dev.chaosclient.modules.movement;

import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class WallClingModule extends ClientModule {
    private static final double MAX_CLING_FALL_SPEED = -0.075;
    private static final double WALL_JUMP_HORIZONTAL = 0.72;
    private static final double WALL_JUMP_VERTICAL = 0.68;
    private static final int WALL_JUMP_COOLDOWN = 10;

    private int jumpCooldown;

    public WallClingModule() {
        super(
                "WallCling",
                "Hold sneak against a wall to slow descent; jump to kick away",
                ModuleCategory.MOVEMENT
        );
    }

    @Override
    protected void onTick(Minecraft client) {
        if (jumpCooldown > 0) {
            jumpCooldown--;
        }

        if (client.player == null || client.level == null || client.screen != null) {
            return;
        }

        var player = client.player;
        if (player.onGround() || player.isSpectator() || player.isPassenger()
                || player.isInWater() || player.isInLava() || !player.horizontalCollision
                || !client.options.keyShift.isDown()) {
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 away = new Vec3(-look.x, 0.0, -look.z);
        if (away.lengthSqr() < 0.0001) {
            Vec3 velocity = player.getDeltaMovement();
            away = new Vec3(-velocity.x, 0.0, -velocity.z);
        }
        if (away.lengthSqr() < 0.0001) {
            return;
        }
        away = away.normalize();

        if (client.options.keyJump.isDown() && jumpCooldown == 0) {
            player.setDeltaMovement(
                    away.x * WALL_JUMP_HORIZONTAL,
                    WALL_JUMP_VERTICAL,
                    away.z * WALL_JUMP_HORIZONTAL
            );
            jumpCooldown = WALL_JUMP_COOLDOWN;
            return;
        }

        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(0.0, Math.max(velocity.y, MAX_CLING_FALL_SPEED), 0.0);
    }
}
