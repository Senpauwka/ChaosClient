package dev.chaosclient.v264.analysis;

import dev.chaosclient.v264.modules.Minimap264;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** Reads structure starts only from chunks that the client has already received. */
public final class SeedStructureCollector264 {
    private SeedStructureCollector264() {}
    private static String activeKey;
    private static SeedObservationStore264 activeStore;

    public static void register() {
        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.level != world) return;
            String identity = Minimap264.seedWorldIdentity(client);
            if (identity == null) return;
            String dimension = world.dimension().toString();
            String key = identity + "|" + dimension;
            if (!key.equals(activeKey)) {
                activeStore = SeedObservationStore264.open(identity, dimension);
                activeKey = key;
            }
            SeedObservationStore264 store = activeStore;
            for (var entry : chunk.getAllStarts().entrySet()) {
                StructureStart start = entry.getValue();
                if (start == null || start.getPieces().isEmpty()) continue;
                Identifier id = client.level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(entry.getKey());
                if (id == null || !"minecraft".equals(id.getNamespace())) continue;
                SeedObservationStore264.StructureType type = fromPath(id.getPath());
                if (type != null) store.addClientObserved(type, start.getChunkPos().x(), start.getChunkPos().z());
            }
        });
    }

    private static SeedObservationStore264.StructureType fromPath(String path) {
        return switch (path) {
            case "igloo" -> SeedObservationStore264.StructureType.IGLOO;
            case "desert_pyramid" -> SeedObservationStore264.StructureType.DESERT_PYRAMID;
            case "jungle_temple" -> SeedObservationStore264.StructureType.JUNGLE_TEMPLE;
            case "swamp_hut" -> SeedObservationStore264.StructureType.SWAMP_HUT;
            case "shipwreck" -> SeedObservationStore264.StructureType.SHIPWRECK;
            case "pillager_outpost" -> SeedObservationStore264.StructureType.PILLAGER_OUTPOST;
            case "ocean_monument" -> SeedObservationStore264.StructureType.OCEAN_MONUMENT;
            default -> null;
        };
    }
}
