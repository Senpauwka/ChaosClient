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


## Information-accounting source review — 19 December 2026

A clean-room review of the public upstream implementation clarifies that its progress display is not a simple count of structures:

- Regular information is calculated from the version-specific structure feature's placement parameter: uniform placements use the square of their offset, while triangular placements use the square of their peak; the result is a base-2 logarithm.
- Liftable information is a separate pool. The upstream model adds the placement-offset contribution for its older structure family and shipwrecks.
- Pillager outposts are excluded from the regular pool and contribute to the liftable pool.
- For modern versions, the upstream accounting function excludes decorator observations from this structure-bit calculation.
- The public README describes common contribution values of 9 bits for igloos, desert pyramids, jungle temples, swamp huts, and outposts; 8 for shipwrecks; and 9 regular bits for ocean monuments. Its commonly cited milestones are 32 regular bits and 40 liftable bits.

References:
- Public behavior and contribution table: https://github.com/19MisterX98/SeedcrackerX#118x-and-higher
- Upstream information-accounting implementation for review of the mathematical model: https://github.com/19MisterX98/SeedcrackerX/blob/master/src/main/java/kaptainwutax/seedcrackerX/cracker/storage/DataStorage.java
- Upstream version-specific feature registration: https://github.com/19MisterX98/SeedcrackerX/blob/master/src/main/java/kaptainwutax/seedcrackerX/Features.java

This review is a behavioral and mathematical reference only. Do not copy upstream source or bundle its binary. Before Chaos Client displays numeric progress, it must independently pin the exact placement parameters for each target version and prove them with generated-world fixtures. The 1.19.0 and 26.1.2 targets are within the upstream's published compatibility ranges; the current upstream version list does not establish 26.4 support. Do not borrow 26.1.2 constants for 26.4.

### Rules for Chaos Client's own accounting

1. Keep regular and liftable totals separate; never combine them into one percentage.
2. Count only observations that have passed the target-version plausibility/identity checks. UNVERIFIED manual entries and CLIENT_OBSERVED / LOW entries do not contribute.
3. Deduplicate by exact structure identity and generation-origin chunk before summing information.
4. Calculate each contribution from a version adapter's verified placement model, not from hard-coded per-type labels alone.
5. If any structure family or target version lacks verified placement data, show progress as unavailable for that subset; do not silently substitute another version's values.
6. Reaching a bit threshold is only permission to attempt candidate reduction. It is not proof that a seed has been found.


### Exact placement parameters reviewed

The historical 1.19 SeedCrackerX 2.13 dependency points to mc_feature commit `ef939c0dd7d66ab1bd290d6aab1e42a12cb3dbf1`; the later 2.16.0 dependency points to `755d3611ac1c499c28289ccca5b738af6a5859b7`. In both reviewed snapshots, the relevant feature model has:

- Old structures: spacing 32, separation 8, uniform offset 24. This covers igloo, desert pyramid, jungle pyramid, swamp hut, and pillager outpost.
- Shipwreck: version map uses spacing 24, separation 4 from 1.16 onward, offset 20.
- Monument: spacing 32, separation 5, triangular peak 27.

The formula therefore yields 9.169925 bits for offset 24, 8.643856 bits for offset 20, and 9.509775 bits for peak 27. Pillager outpost remains excluded from the regular pool and included in the liftable pool. These are source-derived model values, not yet validated Chaos Client runtime values.

Caution: the public README currently lists 26.1–26.1.2 against SeedCrackerX 2.16.0, but the 2.16.0 tag's build metadata reports Minecraft 26.2. Treat that published table as a compatibility claim with a metadata discrepancy, not as a substitute for our exact-version fixtures. The 1.19.0 release metadata explicitly targets 1.19.
