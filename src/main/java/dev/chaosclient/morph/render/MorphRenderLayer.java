package dev.chaosclient.morph.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.animation.BedrockAnimationLoader;
import dev.chaosclient.morph.geometry.MorphModel;
import dev.chaosclient.morph.network.MorphSyncPayload;
import dev.chaosclient.morph.network.RemoteMorphManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

public final class MorphRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private record Playback(String modelId, String animationId, long startedAt) {}
    private static final Map<Integer, Playback> PLAYBACK = new HashMap<>();

    public MorphRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.isInvisible || state.isInvisibleToPlayer) return;

        boolean local = state.id == client.player.getId();
        MorphModel model;
        float scale;
        BedrockAnimationLoader.Clip animation;

        if (local) {
            model = ChaosClient.MORPHS.getActiveModel();
            scale = ChaosClient.MORPHS.getVisualScale();
            animation = ChaosClient.MORPHS.getActiveAnimation();
        } else {
            if (client.level == null) return;
            Entity entity = client.level.getEntity(state.id);
            if (!(entity instanceof Player player)) return;
            MorphSyncPayload remote = RemoteMorphManager.get(player.getUUID());
            if (remote == null || !remote.active()) return;
            model = ChaosClient.MORPHS.getModel(remote.modelId());
            if (model == null) return;
            scale = remote.scale();
            animation = ChaosClient.MORPHS.getAnimation(model, remote.animationId());
        }
        if (model == null) return;

        float elapsedSeconds = 0;
        if (animation != null) {
            Playback playback = PLAYBACK.get(state.id);
            if (playback == null || !playback.modelId().equals(model.id())
                    || !playback.animationId().equals(animation.id())) {
                playback = new Playback(model.id(), animation.id(), System.nanoTime());
                PLAYBACK.put(state.id, playback);
            }
            elapsedSeconds = (System.nanoTime() - playback.startedAt()) / 1_000_000_000.0f;
        } else {
            PLAYBACK.remove(state.id);
        }

        poseStack.pushPose();
        try {
            poseStack.translate(0.0, 1.5, 0.0);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0.0, -1.5, 0.0);

            if (model.mobTypeId() != null) {
                MobMorphRenderer.submit(model.mobTypeId(), poseStack, collector);
                return;
            }
            if (model.geometries().isEmpty()) return;

            Identifier fallback = state.skin.body().texturePath();
            Identifier texture = MorphTextureCache.getTexture(model, fallback);
            BedrockGeometryRenderer.submit(model.geometries().getFirst(), texture,
                    poseStack, collector, light, animation, elapsedSeconds);
        } catch (RuntimeException exception) {
            ChaosClient.LOGGER.error("Morph rendering failed safely for model '{}'", model.id(), exception);
        } finally {
            poseStack.popPose();
        }
    }
}
