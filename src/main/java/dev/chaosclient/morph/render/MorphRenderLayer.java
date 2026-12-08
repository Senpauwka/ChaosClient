package dev.chaosclient.morph.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.geometry.MorphModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public final class MorphRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static String playingModelId;
    private static String playingAnimationId;
    private static long animationStartedAt;

    public MorphRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId()
                || state.isInvisible || state.isInvisibleToPlayer) {
            return;
        }

        MorphModel model = ChaosClient.MORPHS.getActiveModel();
        if (model == null) return;

        float scale = ChaosClient.MORPHS.getVisualScale();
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
            var animation = ChaosClient.MORPHS.getActiveAnimation();
            float elapsedSeconds = 0;
            if (animation != null) {
                if (!model.id().equals(playingModelId) || !animation.id().equals(playingAnimationId)) {
                    playingModelId = model.id();
                    playingAnimationId = animation.id();
                    animationStartedAt = System.nanoTime();
                }
                elapsedSeconds = (System.nanoTime() - animationStartedAt) / 1_000_000_000.0f;
            } else {
                playingModelId = null;
                playingAnimationId = null;
            }
            BedrockGeometryRenderer.submit(model.geometries().getFirst(), texture,
                    poseStack, collector, light, animation, elapsedSeconds);
        } catch (RuntimeException exception) {
            ChaosClient.LOGGER.error("Morph rendering failed safely for model '{}'", model.id(), exception);
        } finally {
            poseStack.popPose();
        }
    }
}
