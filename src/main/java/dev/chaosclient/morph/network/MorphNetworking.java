package dev.chaosclient.morph.network;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.MorphManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared morphs are relayed by a compatible server running Chaos Client.
 * The server validates and relays visual state only; it does not change hitboxes.
 */
public final class MorphNetworking implements ModInitializer, ClientModInitializer {
    private static final Map<UUID, MorphSyncPayload> SERVER_STATES = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(MorphSyncPayload.TYPE, MorphSyncPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MorphSyncPayload.TYPE, MorphSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(MorphSyncPayload.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            if (!sender.getUUID().equals(payload.playerId())) return;

            MorphSyncPayload accepted;
            if (!payload.active()) {
                SERVER_STATES.remove(sender.getUUID());
                accepted = new MorphSyncPayload(sender.getUUID(), "", "", 1.0f, false);
            } else {
                if (!validModelId(payload.modelId()) || payload.animationId().length() > 128
                        || !Float.isFinite(payload.scale())
                        || payload.scale() < 0.25f || payload.scale() > 3.0f) {
                    return;
                }
                accepted = new MorphSyncPayload(sender.getUUID(), payload.modelId(),
                        payload.animationId(), payload.scale(), true);
                SERVER_STATES.put(sender.getUUID(), accepted);
            }
            broadcast(sender, accepted);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joiningPlayer = handler.player;
            for (MorphSyncPayload state : SERVER_STATES.values()) {
                if (!state.playerId().equals(joiningPlayer.getUUID())
                        && ServerPlayNetworking.canSend(joiningPlayer, MorphSyncPayload.TYPE)) {
                    ServerPlayNetworking.send(joiningPlayer, state);
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer leavingPlayer = handler.player;
            MorphSyncPayload removed = SERVER_STATES.remove(leavingPlayer.getUUID());
            if (removed != null) {
                broadcast(leavingPlayer, new MorphSyncPayload(
                        leavingPlayer.getUUID(), "", "", 1.0f, false));
            }
        });
    }

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(MorphSyncPayload.TYPE,
                (payload, context) -> RemoteMorphManager.accept(payload));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                client.execute(MorphNetworking::sendLocalState));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                RemoteMorphManager.clear());
    }

    public static boolean canShare() {
        return ClientPlayNetworking.canSend(MorphSyncPayload.TYPE);
    }

    public static void sendLocalState() {
        if (!canShare()) return;
        var client = net.minecraft.client.Minecraft.getInstance();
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

    private static boolean validModelId(String modelId) {
        return modelId != null && !modelId.isBlank() && modelId.length() <= 128
                && modelId.matches("[a-zA-Z0-9_.-]+");
    }

    private static void broadcast(ServerPlayer source, MorphSyncPayload payload) {
        for (ServerPlayer recipient : PlayerLookup.world(source.level())) {
            if (ServerPlayNetworking.canSend(recipient, MorphSyncPayload.TYPE)) {
                ServerPlayNetworking.send(recipient, payload);
            }
        }
    }
}
