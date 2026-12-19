# Seed Analysis — information model and release gates

## Purpose

Define the information-accounting milestone before implementation. This document describes the expected behavior from public references; it does not claim that Chaos Client currently calculates information bits.

## Reference model

The public SeedCrackerX implementation uses a version-specific feature-placement model rather than counting each structure as one point:

- Uniform placement contribution: \(log_2(offset^2)\). For the reviewed old-structure placement (spacing 32, separation 8), offset is 24 and the contribution is 9.169925 bits.
- Shipwreck placement (spacing 24, separation 4 in the reviewed version maps) has offset 20 and contributes 8.643856 bits to each applicable pool.
- Triangular placement contribution: \(log_2(peak^2)\). For the reviewed monument placement (spacing 32, separation 5), peak is 27 and the contribution is 9.509775 bits.
- Liftable information is accumulated separately from regular information.
- Pillager outposts contribute to the liftable pool, not the regular pool.
- Shipwrecks contribute to both the regular and liftable pools.
- Modern decorator observations are outside this structure-bit calculation.

Its public documentation describes the following common values and milestones:

| Structure | Regular pool | Liftable pool |
|---|---:|---:|
| Igloo | 9.169925 | 9.169925 |
| Desert Pyramid | 9.169925 | 9.169925 |
| Jungle Temple | 9.169925 | 9.169925 |
| Swamp Hut | 9.169925 | 9.169925 |
| Shipwreck | 8.643856 | 8.643856 |
| Pillager Outpost | — | 9.169925 |
| Ocean Monument | 9.509775 | — |

Common reference milestones: 32 regular bits and 40 liftable bits. These are upstream behavior references, not proof that a Chaos Client adapter has the right constants. The integer values often shown in the public README are rounded descriptions; the reviewed accounting formula produces fractional values and Chaos Client should preserve that precision.

## Chaos Client counting rules

- Count only validated observations. Manual UNVERIFIED entries and automatic CLIENT_OBSERVED / LOW entries contribute zero until independently validated.
- Deduplicate by structure type and true generation-origin chunk.
- Keep regular and liftable totals separate.
- Calculate contributions from exact, version-specific placement parameters.
- Do not use 26.1.2 placement data for 26.4.
- A threshold reached means only that candidate reduction may be attempted; it does not mean the seed is known.
- If an observation cannot be mapped confidently, retain it in storage but exclude it from numeric progress and explain why.

## Required fixtures before implementation is enabled

For each target (1.19.0, 26.1.2, 26.4):

1. Generate local worlds with known seeds on that exact Minecraft version.
2. Record origin chunks for every supported structure family.
3. Independently compare expected region placement and feature offsets against the adapter.
4. Include edge-of-region, negative-coordinate, duplicate, contradictory, and cross-dimension cases.
5. Confirm that each fixture's regular/liftable contribution matches the model.
6. Verify that unknown or low-confidence observations never increase progress.

## Release gate

Do not show a numeric percentage or "ready to solve" state until the adapter has exact placement parameters and passing fixtures for that version. Until then the UI must state that information accounting is unavailable, rather than inventing a progress estimate.

## Source references

- Public structure contribution table and threshold description: https://github.com/19MisterX98/SeedcrackerX#118x-and-higher
- Public mathematical accounting model for review: https://github.com/19MisterX98/SeedcrackerX/blob/master/src/main/java/kaptainwutax/seedcrackerX/cracker/storage/DataStorage.java
- Public feature/version registration for review: https://github.com/19MisterX98/SeedcrackerX/blob/master/src/main/java/kaptainwutax/seedcrackerX/Features.java

These are references to public behavior and mathematics only. Do not copy source code or bundle upstream binaries.
