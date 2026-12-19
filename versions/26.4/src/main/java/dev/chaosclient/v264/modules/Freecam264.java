package dev.chaosclient.v264.modules;

import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class Freecam264 extends ClientModule264 {
    private static Freecam264 instance;

    private Entity camera;
    private LocalPlayer anchorPlayer;
    private Object anchorLevel;

    public Freecam264() {
        super("Freecam", "Detached camera movement without moving the player", ModuleCategory264.PLAYER);
        instance = this;
    }

    @Override
    protected void onEnable() {
        Minecraft client = Minecraft.getInstance();
        if (!canStart(client)) {
            setEnabled(false);
            return;
        }

        LocalPlayer player = client.player;
        EntityType<?> cameraType = BuiltInRegistries.ENTITY_TYPE.getValue(
                Identifier.withDefaultNamespace("armor_stand"));
        Entity detachedCamera = cameraType == null ? null
                : cameraType.create(client.level, EntitySpawnReason.LOAD);
        if (detachedCamera == null) {
            setEnabled(false);
            return;
        }

        detachedCamera.setNoGravity(true);
        detachedCamera.setInvisible(true);
        detachedCamera.setInvulnerable(true);
        detachedCamera.setPos(player.getX(),
                player.getEyeY() - detachedCamera.getEyeHeight(), player.getZ());
        detachedCamera.setYRot(player.getYRot());
        detachedCamera.setXRot(player.getXRot());
        detachedCamera.setOldPosAndRot();

        camera = detachedCamera;
        anchorPlayer = player;
        anchorLevel = client.level;
        client.gameMode.stopDestroyBlock();
        client.setCameraEntity(camera);
    }

    @Override
    protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (camera != null && client.getCameraEntity() == camera && client.player != null) {
            client.setCameraEntity(client.player);
        }
        camera = null;
        anchorPlayer = null;
        anchorLevel = null;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (camera == null) {
            setEnabled(false);
            return;
        }

        if (client.player == null || client.level == null
                || client.player != anchorPlayer || client.level != anchorLevel
                || !anchorPlayer.isAlive()) {
            setEnabled(false);
            return;
        }

        if (client.gui.screen() != null) {
            return;
        }

        moveCamera(client);
    }

    private boolean canStart(Minecraft client) {
        LocalPlayer player = client.player;
        boolean stablePosition = player != null && (player.onGround() || player.getAbilities().flying);
        return player != null && client.level != null && client.gameMode != null
                && stablePosition && client.gui.screen() == null
                && !player.isSpectator()
                && !player.isPassenger()
                && !player.isInWater()
                && !player.isInLava()
                && !player.isFallFlying()
                && !player.isUsingItem();
    }

    private void moveCamera(Minecraft client) {
        double yaw = Math.toRadians(camera.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);

        double moveX = 0.0D;
        double moveZ = 0.0D;
        if (client.options.keyUp.isDown()) {
            moveX += forwardX;
            moveZ += forwardZ;
        }
        if (client.options.keyDown.isDown()) {
            moveX -= forwardX;
            moveZ -= forwardZ;
        }
        if (client.options.keyRight.isDown()) {
            moveX += rightX;
            moveZ += rightZ;
        }
        if (client.options.keyLeft.isDown()) {
            moveX -= rightX;
            moveZ -= rightZ;
        }

        double length = Math.sqrt(moveX * moveX + moveZ * moveZ);
        if (length > 0.0D) {
            moveX /= length;
            moveZ /= length;
        }

        double speed = client.options.keySprint.isDown() ? 0.9D : 0.35D;
        double vertical = 0.0D;
        if (client.options.keyJump.isDown()) {
            vertical += speed;
        }
        if (client.options.keyShift.isDown()) {
            vertical -= speed;
        }

        camera.setPos(camera.getX() + moveX * speed,
                camera.getY() + vertical,
                camera.getZ() + moveZ * speed);
        camera.setOldPosAndRot();
    }

    public static boolean isActive() {
        return instance != null && instance.isEnabled() && instance.camera != null;
    }

    public static Entity getCameraEntity() {
        return instance == null ? null : instance.camera;
    }
}
