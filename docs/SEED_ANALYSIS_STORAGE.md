# Seed Analysis — local observation storage

## Implemented foundation

The first storage layer is version-isolated and local-only:

- 1.19.0: `legacy.analysis.SeedObservationStore119`
- 26.1.2: `analysis.SeedObservationStore`
- 26.4: `v264.analysis.SeedObservationStore264`

Each adapter writes under Fabric's config directory:

`chaosclient/seed-analysis/<exact-game-version>/<world-hash>-<dimension-hash>.json`

The world identity and dimension are SHA-256 hashed for filenames. Neither the raw world identity nor a server address is written into the file. The caller must provide a stable identity; credentials and player names must never be included.

## Observation format

Coordinates are **chunk X/Z**, not block coordinates. Every entry stores:

- structure family;
- chunk X/Z;
- dimension;
- exact Minecraft generation version;
- source (`MANUAL` or `CLIENT_OBSERVED`);
- confidence (`UNVERIFIED` through `VERIFIED`);
- creation timestamp and stable entry ID.

Manual entries start as `UNVERIFIED`. Adding an entry does not imply that a structure exists there or that it contributes any solver information.

Supported initial structure labels: igloo, desert pyramid, jungle temple, swamp hut, shipwreck, pillager outpost, ocean monument.

## Safety and data integrity

- Exact duplicates (same structure family and chunk) are rejected.
- Chunk coordinates are range-checked.
- The store is scoped to one world identity, exact game version, and dimension.
- Files use a temporary write followed by an atomic replacement where supported.
- Malformed, incompatible, duplicate-containing, or unsupported-schema files are preserved and opened read-only; they are never silently overwritten with defaults.
- The store has a bounded capacity of 4,096 observations.
- Clearing affects only the active world/dimension store. A future UI must require confirmation before calling it.
- No network calls, telemetry, remote lookup, or automatic seed sharing are part of this layer.

## Current boundary

This commit adds the storage/model API only. It does **not** yet collect structures automatically, expose the manual-entry screen, calculate information bits, or solve seeds. Those features must be layered on after UI integration and exact-version generation validation. In particular, 26.4 must not inherit 26.1.2 structure constants without independent fixtures.

## Next implementation steps

1. Add a dedicated Seed Analysis screen with manual structure type and chunk X/Z entry.
2. Connect the active world/dimension lifecycle to the correct store and show the observation list.
3. Add review/removal and confirmed clear controls.
4. Add safe recognition of structures in already-loaded chunks.
5. Build exact-version test fixtures before information accounting or candidate solving.
