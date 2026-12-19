# Seed Analysis — versioned fixture protocol

This document defines the evidence required before a structure placement model or information score may be enabled.

## Fixture record

Each fixture must record all of the following:

- Exact Minecraft version, including patch version (for example, `1.19.0` or `26.1.2`).
- Dimension and world-generation settings (seed, world type, generator settings, datapacks).
- Whether the world is strictly vanilla; record loader, mod list, and datapack list even when empty.
- Structure registry identifier and the structure-start chunk coordinates read from the generated world.
- The structure's region coordinates and the candidate placement region used by the model.
- The in-game evidence used to identify the structure and the independent method used to establish its start chunk.
- A fixture ID and provenance note so the same observation cannot be counted twice.

Do not store player names, server addresses, access tokens, or other credentials in fixtures.

## Required independent checks

1. Generate a fresh world using a recorded exact game version and known seed.
2. Keep the world-generation settings and datapacks fixed and record them.
3. Identify the structure in-game, then establish its start chunk independently of the candidate placement implementation.
4. Record the structure registry ID and start chunk. Do not substitute the chunk where a visible piece happens to appear.
5. Repeat with multiple seeds and multiple placements for every supported structure type.
6. Include negative examples: regions where the model predicts no placement and the independently inspected world confirms none.
7. Compare generated fixture results with the exact version's vanilla implementation, not with a different patch release or a third-party library's rounded README values.
8. Have a second independent check reproduce a subset of fixtures before accepting the model.

## Acceptance gates

A version/structure pair remains **unsupported** until its fixtures cover:

- Multiple independent seeds.
- Positive and negative placement cases.
- Region-boundary cases, including negative region coordinates.
- Chunk-coordinate conversion and start-chunk identity.
- The exact version's spacing, separation, spread type, salt, and any version-specific placement changes.

No information score, candidate count, or seed-confidence label may be shown for an unsupported pair. A threshold such as 32 or 40 bits is not proof that a seed has been recovered.

## Version isolation

Fixtures are partitioned by exact Minecraft version. A fixture for 26.1.2 must never validate 26.4 or another patch release. If a target version's generation implementation cannot be inspected and independently checked, that target stays unsupported rather than inheriting constants from a nearby version.

## Suggested fixture file layout

```text
docs/seed-analysis/fixtures/
  1.19.0/
    manifest.json
    observations.jsonl
  26.1.2/
    manifest.json
    observations.jsonl
  26.4/
    manifest.json
    observations.jsonl
```

The layout is a proposal; no fixture is considered valid merely because a file exists. Each record must pass the provenance and independent-check requirements above.
