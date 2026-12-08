package dev.chaosclient.morph.render;

import dev.chaosclient.ChaosClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public final class MorphRenderStateUtil {
    private MorphRenderStateUtil() {
    }

    public static boolean isLocalMorphActive(AvatarRenderState state) {
        Minecraft client = Minecraft.getInstance();
        return client.player != null
                && state.id == client.player.getId()
                && ChaosClient.MORPHS.getActiveModel() != null;
    }
}
