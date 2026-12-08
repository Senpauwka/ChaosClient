package dev.chaosclient.morph.render;

import dev.chaosclient.ChaosClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Renders a detached vanilla entity at the player's camera-relative world position.
 * The preview is never inserted into the level and cannot participate in gameplay.
 */
public final class MobMorphRenderer {
    private static final Map<String, Entity> PREVIEW_ENTITIES = new HashMap<>();
    private static final Map<String, Long> LAST_UPDATE_NANOS = new HashMap<>();
    private static Object previewLevel;

    private MobMorphRenderer() {}

    public static boolean submit(String entityTypeId, float scale,
                                 SubmitNodeCollector collector, float partialTick) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return false;

        try {
            if (previewLevel != client.level) {
                clear();
                previewLevel = client.level;
            }

            Entity previewEntity = PREVIEW_ENTITIES.computeIfAbsent(
                    entityTypeId, id -> createEntity(id, client));
            if (previewEntity == null) return false;

            Player player = client.player;
            long now = System.nanoTime();
            Long previous = LAST_UPDATE_NANOS.put(entityTypeId, now);
            float deltaTicks = previous == null ? 1.0f
                    : Math.min(3.0f, Math.max(0.0f, (now - previous) / 50_000_000.0f));

            previewEntity.absSnapTo(player.getX(), player.getY(), player.getZ(),
                    player.getYRot(), player.getXRot());
            previewEntity.tickCount = player.tickCount;
            previewEntity.setOnGround(player.onGround());
            previewEntity.setDeltaMovement(player.getDeltaMovement());
            previewEntity.setPose(player.getPose());

            if (previewEntity instanceof LivingEntity living) {
                living.yBodyRot = player.yBodyRot;
                living.yBodyRotO = player.yBodyRotO;
                living.yHeadRot = player.yHeadRot;
                living.yHeadRotO = player.yHeadRotO;
                living.swinging = player.swinging;
                living.swingingArm = player.swingingArm;
                living.swingTime = player.swingTime;
                living.oAttackAnim = player.oAttackAnim;
                living.attackAnim = player.attackAnim;
                living.setSprinting(player.isSprinting());
                living.setSwimming(player.isSwimming());
                living.walkAnimation.update(
                        VanillaMorphAnimationController.getLocomotionSpeed(player),
                        1.0f, deltaTicks);
            }

            EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
            EntityRenderState renderState = dispatcher.extractEntity(previewEntity, partialTick);
            VanillaMorphAnimationController.apply(renderState, player, deltaTicks);

            if (renderState instanceof LivingEntityRenderState livingState) {
                // A preview mob must never inherit a special upside-down player/name state.
                livingState.isUpsideDown = false;
                livingState.scale *= scale;
            }
            renderState.shadowRadius *= scale;

            Camera camera = dispatcher.camera;
            if (camera == null) return false;
            CameraRenderState cameraState = new CameraRenderState();
            camera.extractRenderState(cameraState, partialTick);

            // Render in a clean world-space stack. Reusing the avatar layer's stack
            // inherits its body flip/translation and turns both the mob and its shadow upside down.
            PoseStack renderPose = new PoseStack();
            dispatcher.submit(renderState, cameraState,
                    player.getX() - cameraState.pos.x,
                    player.getY() - cameraState.pos.y,
                    player.getZ() - cameraState.pos.z,
                    renderPose, collector);
            return true;
        } catch (RuntimeException exception) {
            ChaosClient.LOGGER.error("Unable to render vanilla mob morph '{}'", entityTypeId, exception);
            PREVIEW_ENTITIES.remove(entityTypeId);
            LAST_UPDATE_NANOS.remove(entityTypeId);
            return false;
        }
    }

    private static Entity createEntity(String entityTypeId, Minecraft client) {
        EntityType<?> type = EntityType.byString(entityTypeId).orElse(null);
        if (type == null) {
            ChaosClient.LOGGER.warn("Unknown vanilla entity type for morph: {}", entityTypeId);
            return null;
        }
        Entity entity = type.create(client.level, EntitySpawnReason.LOAD);
        if (entity == null) {
            ChaosClient.LOGGER.warn("Could not create vanilla entity for morph: {}", entityTypeId);
            return null;
        }
        return entity;
    }

    public static void clear() {
        PREVIEW_ENTITIES.clear();
        LAST_UPDATE_NANOS.clear();
        previewLevel = null;
    }
}
