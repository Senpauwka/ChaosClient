# Seed analysis — product and implementation requirements

## Goal

Build a native Chaos Client feature inspired by the public behavior of [SeedCrackerX](https://github.com/19MisterX98/SeedcrackerX): collect reliable world-generation observations, measure how much information has been gathered, and calculate/verify candidate world seeds.

This is a reference for behavior and compatibility, not permission to copy source code. The upstream project is MIT-licensed; any future reuse of code or libraries still requires a separate provenance and license review.

## Non-negotiable privacy rule

- All collection, candidate generation, and verification must run locally.
- Do not upload seeds, structure coordinates, biome samples, server addresses, or world identifiers to any remote service.
- Do not add a Google Sheets/community seed database or telemetry upload.
- No network access is required for normal seed analysis.
- Persist observations only in the user's local version-scoped config directory, separated by world/server and dimension.
- Provide clear controls to clear or export the local observation set.

## Version compatibility\n\nCurrent upstream compatibility findings and clean-room research notes are maintained in [`SEED_ANALYSIS_RESEARCH.md`](SEED_ANALYSIS_RESEARCH.md). As of 14 December 2026, the upstream version table lists 1.19–1.19.2 and 26.1–26.1.2 lines, but does not list 26.4. This does not block our independent implementation, but it means 26.4 constants and fixtures must be verified separately.

SeedCrackerX's official version table lists a 1.19–1.19.2 release line and a 26.1–26.1.2 release line. These are useful compatibility references for our exact targets, but they do not prove that the Chaos Client implementation is compatible. Every target must use its own verified world-generation constants and tests.

- Minecraft 1.19.0: exact target, never silently substitute 1.19.1 or 1.19.2.
- Minecraft 26.1.2: separate modern adapter.
- Minecraft 26.4: separate future adapter after its world-generation data is verified.

## Observation collection

- Collect only structures/chunks the client has already received or loaded; never force-load distant chunks. The first finder reads structure-start records already present in each newly loaded client chunk; it does not scan blocks or infer a structure from its visible footprint.
- Store the structure's generation-origin chunk from its start record, not the chunk currently loading and not every chunk intersecting the bounding box.
- Automatically discovered records are tagged `CLIENT_OBSERVED` with `LOW` confidence until independent version-specific checks exist. Only the seven explicitly mapped vanilla structure IDs are accepted; unknown and modded structure IDs are ignored.
- Allow manual coordinate entry for observations that cannot be recognized automatically.
- Record structure type, exact generation version, dimension, observed position/chunk, confidence, source, and timestamp.
- Distinguish a structure's visible bounding box from its true generation origin chunk. Complex structures may span or offset across chunk boundaries.
- Reject duplicate observations and flag contradictory observations rather than silently accepting them.
- Keep observations across disconnect/reconnect and separate them by world/server and dimension.
- Unknown or ambiguous structure recognition must remain unverified until enough evidence exists.

## Initial structure families

Use the current upstream SeedCrackerX documentation as a reference for modern 1.18+ structure-based workflows. Candidate families include:

- Igloo
- Desert Pyramid
- Jungle Temple
- Swamp Hut
- Shipwreck
- Pillager Outpost
- Ocean Monument

The upstream documentation describes separate regular and liftable information thresholds (commonly 32 regular bits and 40 liftable bits in its current workflow). These are reference milestones, not universal constants: actual information gain depends on structure type, world-generation version, and independence of observations. The client must calculate progress from the selected version's verified model rather than hardcode a misleading percentage.

## Analysis pipeline

1. **Collect:** detect or manually enter structure observations.
2. **Validate:** check coordinates, structure type, dimension, and version-specific plausibility.
3. **Measure:** show verified information/progress and explain which observations contribute.
4. **Generate candidates:** run a cancellable, bounded local solver with progress and elapsed time.
5. **Verify:** validate candidates against independent observations and the exact target version's generation model.
6. **Report:** distinguish a verified seed, a candidate set, insufficient data, and contradictory observations. Never label an unverified candidate as the world seed.

## User interface

- A dedicated Seed Analysis screen, not an always-open overlay.
- Clear status: collecting, insufficient observations, solving, candidates found, verified, cancelled, or inconsistent data.
- Display the number and types of observations, information progress, and what additional structure types would help.
- Allow pause/cancel and resume where practical.
- Provide local-only export/import of observation data.
- Provide a one-action clear-data control with confirmation.
- Do not expose a server seed in chat or send it to a server automatically.

## Implementation milestones

1. Build the version-specific observation model and local persistence.
2. Add manual coordinate input and safe structure recognition for already-loaded chunks.
3. Add information accounting and a progress UI.
4. Implement the local solver and independent candidate verification.
5. Add regression fixtures with known seeds/structure positions for each target version.
6. Port the adapter to the next Minecraft version only after its generation constants and tests are confirmed.

## Runtime acceptance

- Test known single-player worlds with known seeds and compare observed structure coordinates.
- Test each supported structure family independently and in mixed sets.
- Test invalid, duplicated, contradictory, and manually entered observations.
- Confirm the solver is cancellable and does not freeze the client.
- Confirm candidate seeds are verified against independent observations.
- Disconnect/reconnect and switch dimensions; confirm data separation.
- Restart the game and confirm local observations persist.
- Inspect network activity: seed analysis must not send data externally.
- Test exact Minecraft 1.19.0 and 26.1.2 separately; no version inherits a pass result.
