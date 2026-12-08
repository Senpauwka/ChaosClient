package dev.chaosclient.morph.render;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.network.MorphSyncPayload;
import dev.chaosclient.morph.network.RemoteMorphManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class MorphRenderStateUtil {
    private MorphRenderStateUtil() {}

    public static boolean isLocalMorphActive(AvatarRenderState state) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return false;

        if (state.id == client.player.getId()) {
            return ChaosClient.MORPHS.getActiveModel() != null;
        }
        if (client.level == null) return false;
        Entity entity = client.level.getEntity(state.id);
        if (!(entity instanceof Player player)) return false;

        MorphSyncPayload remote = RemoteMorphManager.get(player.getUUID());
        return remote != null && remote.active()
                && ChaosClient.MORPHS.getModel(remote.modelId()) != null;
    }
}
