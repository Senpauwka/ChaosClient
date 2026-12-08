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
        if (model == null || model.geometries().isEmpty()) return;

        Identifier fallback = state.skin.body().texturePath();
        Identifier texture = MorphTextureCache.getTexture(model, fallback);
        var animation = model.animationClips().isEmpty() ? null : model.animationClips().getFirst();
        float elapsedSeconds = 0;
        if (animation != null) {
            if (!model.id().equals(playingModelId)) {
                playingModelId = model.id();
                animationStartedAt = System.nanoTime();
            }
            elapsedSeconds = (System.nanoTime() - animationStartedAt) / 1_000_000_000.0f;
        } else {
            playingModelId = null;
        }
        float scale = ChaosClient.MORPHS.getVisualScale();
        poseStack.pushPose();
        poseStack.translate(0.0, 1.5, 0.0);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0, -1.5, 0.0);
        BedrockGeometryRenderer.submit(model.geometries().getFirst(), texture,
                poseStack, collector, light, animation, elapsedSeconds);
        poseStack.popPose();
    }
}
