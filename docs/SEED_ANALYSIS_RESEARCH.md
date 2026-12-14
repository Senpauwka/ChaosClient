# Seed Analysis — research notes and implementation boundary

Research snapshot: 14 December 2026. Upstream references are used to understand behavior and version support, not to copy source code.

## Verified upstream compatibility snapshot

The official SeedCrackerX version table currently lists:
- Minecraft 1.19–1.19.2: SeedCrackerX 2.13. Our exact target 1.19.0 is inside this range.
- Minecraft 26.1–26.1.2: SeedCrackerX 2.16.0. Our exact target 26.1.2 is inside this range.
- Minecraft 26.4: no 26.4 line is listed in the table as of this research date. Do not infer support from 26.1.2 or 26.3. A 26.4 adapter requires independently verified generation constants and test fixtures.

Reference: https://github.com/19MisterX98/SeedcrackerX

## Observed algorithm shape

The current upstream implementation separates the pipeline into:
1. Finders that inspect available client-side block/chunk observations and infer candidate structures.
2. A storage layer that deduplicates observations and keeps structure, biome, pillar, and hashed-seed information distinct.
3. An information model that estimates regular and liftable information separately.
4. A candidate-reduction/verification pipeline that can request more observations when the evidence is insufficient.

For the modern structure workflow, the README describes 32 regular bits and 40 liftable bits as common starting thresholds. It lists igloos, desert pyramids, jungle temples, swamp huts, shipwrecks, pillager outposts, and ocean monuments. The upstream implementation derives information from version-specific structure spacing/offset data; it does not merely count each structure as one fixed point. Some structure families contribute to the liftable pool separately, and outposts are not counted in the same regular pool.

These values are reference behavior only. Chaos Client must calculate information from its own verified target-version model and must not show a misleading percentage when the model is incomplete.

## Clean-room implementation rules

- Do not copy upstream source files or bundle its binary into Chaos Client as a shortcut.
- Use only the public behavioral model as a reference. Review any third-party solver/library license before adding it.
- Do not initialize, call, or port the upstream Google Sheets/database feature. Its README explicitly describes an optional remote seed-submission database; this conflicts with Chaos Client's local-only requirement.
- No telemetry, remote candidate lookup, automatic server seed sharing, or external persistence.
- Structure observations must carry the exact game-generation version and dimension; a structure's visible bounding box must not be confused with its actual generation-origin chunk.
- Keep unknown, contradictory, or low-confidence detections out of the verified candidate set.
- Keep solver work cancellable, bounded, and off the render thread.

## Test data required before solver release

For every supported target:
- A set of known local test worlds with known seeds, generated on the exact Minecraft version.
- Recorded observations for each supported structure family and dimension.
- Negative cases: visually similar structures, partial structures, chunk-edge structures, duplicates, contradictory positions, and structures observed after chunk reload.
- Candidate verification tests where one observation is intentionally held back and used only for independent verification.
- Regression tests proving no network calls occur during collection, solving, save, load, export, or import.

No seed result may be labelled verified unless it passes independent observations using the exact target version's generation model.
