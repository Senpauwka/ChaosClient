package dev.chaosclient.legacy.modules;

import dev.chaosclient.legacy.ChaosClient119;
import dev.chaosclient.legacy.config.LegacyConfig119;
import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

public final class Freecam119 extends LegacyModule {
    private static final double NORMAL_SPEED = 0.35;
    private static final double FAST_SPEED = 0.9;

    private static Freecam119 instance;
    private static boolean active;

    private ArmorStandEntity camera;
    private ClientPlayerEntity anchorPlayer;
    private ClientWorld anchorWorld;

    public Freecam119() {
        super("Freecam", false);
        instance = this;
    }

    public static boolean isActive() {
        return active;
    }

    public static void stopForDisconnect() {
        if (instance != null && instance.isEnabled()) {
            instance.setEnabled(false);
            LegacyConfig119.save(ChaosClient119.MODULES);
        }
    }

    public static void applyMouseLook(double deltaX, double deltaY) {
        if (active && instance != null && instance.camera != null) {
            instance.camera.changeLookDirection(deltaX, deltaY);
        }
    }

    @Override
    protected void onEnable() {
        tryStart(MinecraftClient.getInstance());
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (camera == null) {
            tryStart(client);
            return;
        }

        if (client.player != anchorPlayer || client.world != anchorWorld
                || client.getCameraEntity() != camera
                || anchorPlayer == null || !anchorPlayer.isAlive()) {
            setEnabled(false);
            LegacyConfig119.save(ChaosClient119.MODULES);
            return;
        }

        if (client.currentScreen != null) {
            return;
        }

        double forwardInput = (client.options.forwardKey.isPressed() ? 1.0 : 0.0)
                - (client.options.backKey.isPressed() ? 1.0 : 0.0);
        double sidewaysInput = (client.options.rightKey.isPressed() ? 1.0 : 0.0)
                - (client.options.leftKey.isPressed() ? 1.0 : 0.0);
        double verticalInput = (client.options.jumpKey.isPressed() ? 1.0 : 0.0)
                - (client.options.sneakKey.isPressed() ? 1.0 : 0.0);

        double yawRadians = Math.toRadians(camera.getYaw());
        double forwardX = -Math.sin(yawRadians);
        double forwardZ = Math.cos(yawRadians);
        double rightX = Math.cos(yawRadians);
        double rightZ = Math.sin(yawRadians);

        double moveX = forwardX * forwardInput + rightX * sidewaysInput;
        double moveZ = forwardZ * forwardInput + rightZ * sidewaysInput;
        Vec3d horizontalMovement = new Vec3d(moveX, 0.0, moveZ);
        if (horizontalMovement.lengthSquared() > 1.0) {
            horizontalMovement = horizontalMovement.normalize();
        }

        double speed = client.options.sprintKey.isPressed() ? FAST_SPEED : NORMAL_SPEED;
        Vec3d nextPosition = camera.getPos()
                .add(horizontalMovement.multiply(speed))
                .add(0.0, verticalInput * speed, 0.0);
        // This camera entity is intentionally not added to the world, so it
        // does not receive the normal entity tick/interpolation updates.
        // Set its position directly to keep the view in sync every client tick.
        camera.setPosition(nextPosition);
    }

    private void tryStart(MinecraftClient client) {
        if (camera != null || client.player == null || client.world == null
                || client.currentScreen != null) {
            return;
        }

        ClientPlayerEntity player = client.player;
        boolean stablePosition = player.isOnGround() || player.getAbilities().flying;
        if (!stablePosition || player.isSpectator() || player.hasVehicle()
                || player.isTouchingWater() || player.isInLava()
                || player.isFallFlying() || player.isUsingItem()) {
            return;
        }

        ArmorStandEntity cameraEntity =
                new ArmorStandEntity(client.world, player.getX(), player.getY(), player.getZ());
        cameraEntity.copyPositionAndRotation(player);
        cameraEntity.setPosition(player.getX(), player.getY(), player.getZ());

        double eyeOffset = player.getEyeY() - cameraEntity.getEyeY();
        cameraEntity.setPosition(
                cameraEntity.getX(),
                cameraEntity.getY() + eyeOffset,
                cameraEntity.getZ()
        );

        if (client.interactionManager != null) {
            client.interactionManager.cancelBlockBreaking();
        }

        anchorPlayer = player;
        anchorWorld = client.world;
        camera = cameraEntity;
        client.setCameraEntity(camera);
        active = true;
        ChaosClient119.LOGGER.info("Freecam enabled at {}", player.getBlockPos());
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        active = false;

        if (camera != null && client.getCameraEntity() == camera && client.player != null) {
            client.setCameraEntity(client.player);
        }

        camera = null;
        anchorPlayer = null;
        anchorWorld = null;
        ChaosClient119.LOGGER.info("Freecam disabled");
    }
}
