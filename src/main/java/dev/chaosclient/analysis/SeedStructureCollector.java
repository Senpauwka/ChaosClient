package dev.chaosclient.analysis;

import dev.chaosclient.modules.world.MinimapModule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** Reads structure starts only from chunks that the client has already received. */
public final class SeedStructureCollector {
    private SeedStructureCollector() {}
    private static String activeKey;
    private static SeedObservationStore activeStore;

    public static void register() {
        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.level != world) return;
            String identity = MinimapModule.seedWorldIdentity(client);
            if (identity == null) return;
            String dimension = world.dimension().toString();
            String key = identity + "|" + dimension;
            if (!key.equals(activeKey)) {
                activeStore = SeedObservationStore.open(identity, dimension);
                activeKey = key;
            }
            SeedObservationStore store = activeStore;
            for (var entry : chunk.getAllStarts().entrySet()) {
                StructureStart start = entry.getValue();
                if (start == null || start.getPieces().isEmpty()) continue;
                Identifier id = client.level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(entry.getKey());
                if (id == null || !"minecraft".equals(id.getNamespace())) continue;
                SeedObservationStore.StructureType type = fromPath(id.getPath());
                if (type != null) store.addClientObserved(type, start.getChunkPos().x(), start.getChunkPos().z());
            }
        });
    }

    private static SeedObservationStore.StructureType fromPath(String path) {
        return switch (path) {
            case "igloo" -> SeedObservationStore.StructureType.IGLOO;
            case "desert_pyramid" -> SeedObservationStore.StructureType.DESERT_PYRAMID;
            case "jungle_temple" -> SeedObservationStore.StructureType.JUNGLE_TEMPLE;
            case "swamp_hut" -> SeedObservationStore.StructureType.SWAMP_HUT;
            case "shipwreck" -> SeedObservationStore.StructureType.SHIPWRECK;
            case "pillager_outpost" -> SeedObservationStore.StructureType.PILLAGER_OUTPOST;
            case "ocean_monument" -> SeedObservationStore.StructureType.OCEAN_MONUMENT;
            default -> null;
        };
    }
}
