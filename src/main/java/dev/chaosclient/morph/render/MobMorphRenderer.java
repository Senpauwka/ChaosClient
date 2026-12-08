package dev.chaosclient.morph.render;

import dev.chaosclient.ChaosClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

/**
 * Renders a vanilla entity model at the local player's render origin.
 * The preview entity is never added to the world and therefore cannot
 * participate in collisions, AI, targeting or server-side gameplay.
 */
public final class MobMorphRenderer {
    private static Entity previewEntity;
    private static String previewTypeId;
    private static Object previewLevel;

    private MobMorphRenderer() {}

    public static boolean submit(String entityTypeId, com.mojang.blaze3d.vertex.PoseStack poseStack,
                                 SubmitNodeCollector collector) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return false;

        try {
            if (previewEntity == null || !entityTypeId.equals(previewTypeId)
                    || previewLevel != client.level) {
                previewEntity = createEntity(entityTypeId, client);
                previewTypeId = entityTypeId;
                previewLevel = client.level;
            }
            if (previewEntity == null) return false;

            // The parent AvatarRenderer already supplies the player's body transform.
            previewEntity.absSnapTo(client.player.getX(), client.player.getY(), client.player.getZ(),
                    0.0f, 0.0f);

            EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
            EntityRenderState renderState = dispatcher.extractEntity(previewEntity, 1.0f);
            Camera camera = dispatcher.camera;
            if (camera == null) return false;

            CameraRenderState cameraState = new CameraRenderState();
            camera.extractRenderState(cameraState, 1.0f);
            dispatcher.submit(renderState, cameraState, 0.0, 0.0, 0.0, poseStack, collector);
            return true;
        } catch (RuntimeException exception) {
            ChaosClient.LOGGER.error("Unable to render vanilla mob morph '{}'", entityTypeId, exception);
            previewEntity = null;
            previewTypeId = null;
            previewLevel = null;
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
        previewEntity = null;
        previewTypeId = null;
        previewLevel = null;
    }
}
