package dev.chaosclient.morph.network;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.MorphManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

/** Client-side sending and receiving for the optional shared morph mode. */
public final class MorphClientNetworking implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(MorphSyncPayload.TYPE,
                (payload, context) -> RemoteMorphManager.accept(payload));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                client.execute(MorphClientNetworking::sendLocalState));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                RemoteMorphManager.clear());
    }

    public static boolean canShare() {
        return ClientPlayNetworking.canSend(MorphSyncPayload.TYPE);
    }

    public static void sendLocalState() {
        if (!canShare()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        MorphManager manager = ChaosClient.MORPHS;
        var model = manager.getActiveModel();
        boolean shared = manager.isSharedVisibility() && model != null;
        MorphSyncPayload payload = shared
                ? new MorphSyncPayload(client.player.getUUID(), model.id(),
                    manager.getActiveAnimationName(), manager.getVisualScale(), true)
                : new MorphSyncPayload(client.player.getUUID(), "", "", 1.0f, false);
        ClientPlayNetworking.send(payload);
    }
}
