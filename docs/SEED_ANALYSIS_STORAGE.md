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

The local store, manual-entry screen, review/removal/confirmed-clear controls, pagination, and loaded-chunk structure-start collector are implemented for all three targets. The collector is registered during each target's client initialization. It reads only received chunks and records the origin chunk from the structure-start metadata with `LOW` confidence. These behaviors still require in-game runtime testing.

Information-bit accounting, candidate generation, and exact seed solving are not implemented. In particular, 26.4 must not inherit 26.1.2 generation constants without independent fixtures.

## Next implementation steps

1. Runtime-test collection, persistence, duplicate handling, and world/dimension isolation on each exact target version.
2. Build known-seed fixtures for each structure family and target version.
3. Add version-specific plausibility checks and information accounting only after the fixtures are verified.
4. Implement a bounded, cancellable local solver and independent candidate verification.
