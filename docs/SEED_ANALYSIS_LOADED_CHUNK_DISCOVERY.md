# Seed Analysis — loaded-chunk structure discovery

The first automatic finder reads structure-start metadata already present in client chunks. It does not scan blocks, inspect distant chunks, or infer origin coordinates from the visible structure footprint.

Supported vanilla IDs:
- `minecraft:igloo`
- `minecraft:desert_pyramid`
- `minecraft:jungle_temple`
- `minecraft:swamp_hut`
- `minecraft:shipwreck`
- `minecraft:pillager_outpost`
- `minecraft:ocean_monument`

Each observation stores the origin chunk recorded by the structure start (`getPos` on 1.19.0, `getChunkPos` on modern targets). The currently loading chunk is not assumed to be the origin. Records are tagged `CLIENT_OBSERVED` and `LOW` confidence; they are not solver-ready or verified. Duplicate structure/origin pairs are rejected by the same local store used for manual entries.

The finder is deliberately conservative:
- It runs only on client chunk-load events.
- It reads only structure starts contained in that already-loaded chunk.
- It ignores unknown and non-vanilla structure IDs.
- It ignores empty structure starts.
- The screen and collector share the same in-memory store instance for each world/dimension, using a bounded 32-entry cache. This prevents a stale collector snapshot from overwriting manual screen edits. The collector reacquires the shared store on each chunk event so cache eviction cannot leave it holding an obsolete instance.
- It uses hashed local storage and sends no data over the network.

This does not yet detect structures by looking at their blocks. It also does not calculate information gain or a seed.

If a user manually entered the same structure and origin chunk before the client discovers it, the automatic observation promotes that existing record to `CLIENT_OBSERVED` with `LOW` confidence. It keeps the record ID and rolls back the promotion if persistence fails. This prevents a manual placeholder from masking a later client-side observation.
