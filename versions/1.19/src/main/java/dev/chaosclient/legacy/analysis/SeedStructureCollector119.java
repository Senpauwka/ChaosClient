package dev.chaosclient.legacy.analysis;

import dev.chaosclient.legacy.modules.Minimap119;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.BuiltinRegistries;

/** Reads structure starts only from chunks that the client has already received. */
public final class SeedStructureCollector119 {
    private SeedStructureCollector119() {}
    private static String activeKey;
    private static SeedObservationStore119 activeStore;

    public static void register() {
        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world != world) return;
            String identity = Minimap119.seedWorldIdentity(client);
            if (identity == null) return;
            String dimension = world.getRegistryKey().getValue().toString();
            String dimension = dimension;
            String key = identity + "|" + dimension;
            if (!key.equals(activeKey)) {
                activeStore = SeedObservationStore119.open(identity, dimension);
                activeKey = key;
            }
            SeedObservationStore119 store = activeStore;
            for (var entry : chunk.getStructureStarts().entrySet()) {
                StructureStart start = entry.getValue();
                if (start == null || start.getChildren().isEmpty()) continue;
                Identifier id = BuiltinRegistries.STRUCTURE.getId(entry.getKey());
                if (id == null || !"minecraft".equals(id.getNamespace())) continue;
                SeedObservationStore119.StructureType type = fromPath(id.getPath());
                if (type != null) store.addClientObserved(type, chunk.getPos().x, chunk.getPos().z);
            }
        });
    }

    private static SeedObservationStore119.StructureType fromPath(String path) {
        switch (path) {
            case "igloo": return SeedObservationStore119.StructureType.IGLOO;
            case "desert_pyramid": return SeedObservationStore119.StructureType.DESERT_PYRAMID;
            case "jungle_temple": return SeedObservationStore119.StructureType.JUNGLE_TEMPLE;
            case "swamp_hut": return SeedObservationStore119.StructureType.SWAMP_HUT;
            case "shipwreck": return SeedObservationStore119.StructureType.SHIPWRECK;
            case "pillager_outpost": return SeedObservationStore119.StructureType.PILLAGER_OUTPOST;
            case "ocean_monument": return SeedObservationStore119.StructureType.OCEAN_MONUMENT;
            default: return null;
        }
    }
}
