package dev.chaosclient.morph.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Client-side snapshot of shared morph states received from the compatible server. */
public final class RemoteMorphManager {
    private static final Map<UUID, MorphSyncPayload> STATES = new ConcurrentHashMap<>();

    private RemoteMorphManager() {}

    public static void accept(MorphSyncPayload payload) {
        if (payload.active()) {
            STATES.put(payload.playerId(), payload);
        } else {
            STATES.remove(payload.playerId());
        }
    }

    public static MorphSyncPayload get(UUID playerId) {
        return STATES.get(playerId);
    }

    public static void clear() {
        STATES.clear();
    }
}
