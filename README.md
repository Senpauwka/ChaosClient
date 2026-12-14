# CHAOS CLIENT

**A modular client-side toolkit for Minecraft Java Edition.**

Chaos Client is a Fabric-based project built around configurable gameplay modules, a custom interface, and a consistent experience across selected Minecraft versions.

> Development is split into isolated version targets. A feature is considered complete only after its target build succeeds and its in-game behavior has been tested. A successful compilation alone is not a release guarantee.

**Русский:** [README на русском](README_RU.md)  
**Project documentation:** [Version compatibility](docs/MULTIVERSION_COMPATIBILITY.md) · [Feature requirements](docs/FEATURE_REQUIREMENTS.md)

---

## Supported targets and development status

| Minecraft version | Status | Notes |
|---|---|---|
| **26.1.2** | Existing baseline | Original project line. Its modules, GUI, settings and localization are the reference for compatibility work. |
| **1.19.0** | Active legacy port | Developed separately in `work/multiversion-foundation`, under `versions/1.19/`. The latest CI build passed. In-game testing and OptiFine-profile compatibility still need verification. |
| **26.4** | Planned | Separate target. Implementation and compatibility are not yet validated. |

The default `main` branch remains the existing project baseline. Multi-version development is isolated in its own branch so unfinished ports do not replace the established code.

## Existing feature set

The 26.1.2 codebase includes these registered modules:

- **Combat:** Projectile Aim, Trigger Bot, Auto Shield.
- **Movement:** Auto Sprint, Auto Jump, Water Walk, Momentum Roll, Wall Cling.
- **Player:** Chat Macro.
- **World:** Coordinates, Direction, Scaffold, Auto Tool, Shulker Peek.

The project also includes a custom client GUI, module settings, RU/EN language resources, and shulker interaction UI.

### Minecraft 1.19.0 port

The isolated 1.19.0 project currently contains:

- AutoSprint and AutoJump.
- Coordinates and Direction HUD modules.
- AutoTool and WaterWalk.
- ShulkerPeek: a 27-slot preview for a shulker held in the main hand.
- A compact module menu with Russian and English key names.
- Persistent module enabled states and the Inventory Movement setting.
- An InvMove-inspired inventory movement implementation for supported handled screens.

The 1.19.0 port is still in progress. Some behavior is intentionally narrower than the full feature set of the original project or third-party mods. In particular, inventory movement does not yet reproduce every InvMove option, and ShulkerPeek currently previews a held shulker rather than every shulker displayed in an inventory.

## Roadmap

1. Complete and validate the 1.19.0 foundation, settings persistence, and inventory movement.
2. Port the remaining compatible modules and keep the interface behavior consistent.
3. Implement **Freecam** separately for each game version. Its release checks must cover camera control, player-state restoration, death/respawn, dimension changes, disconnects, and unexpected exits.
4. Implement a **minimap** with a larger/fullscreen map view.
5. Improve **coordinates and compass** presentation and configuration.
6. Investigate **seed analysis** inspired by SeedCrackerX, with independent compatibility and license review.
7. Bring the same feature set to the planned 26.4 target.
8. Add a nearby chest/container tracker after the foundational work is complete.

Feature parity is the goal, not a claim that different Minecraft internals are identical. Version-specific limitations will be documented.

## Minecraft 1.19.0 build details

The legacy target is exactly **Minecraft 1.19.0**—not 1.19.1 or 1.19.2.

The isolated project currently pins:

- Minecraft: `1.19`
- Yarn mappings: `1.19+build.4`
- Fabric Loader: `0.14.9`
- Fabric API: `0.58.0+1.19`
- Java: `17`

Build workflow: [Build Chaos Client — Minecraft 1.19.0](.github/workflows/build-119.yml).

The project does not bundle OptiFine. Compatibility with an OptiFine/OptiFabric profile must be checked separately; keep an existing OptiFine installation/profile untouched while testing a separate Fabric profile.

## Build and downloads

GitHub Actions runs the version-specific build workflows. To obtain a development build:

1. Open the repository's **Actions** tab.
2. Select the workflow for the desired Minecraft version.
3. Open a successful run.
4. Download its artifact from the **Artifacts** section.

CI artifacts are development builds, not necessarily stable public releases. Check the workflow result and target version before installing. Do not mix JAR files built for different Minecraft versions.

## Configuration and safety

- Chaos Client is a **client-side** project.
- A client-side feature cannot reveal server-side information that the server never sends to the client.
- Inventory movement and other unusual client behavior may be restricted by individual servers or trigger anti-cheat systems. Follow the rules of the server you join.
- Settings persistence and feature behavior are version-specific and must be tested after updates.

## Repository layout

```text
.
├── src/                 # Existing mainline client (26.1.2)
├── versions/
│   └── 1.19/            # Isolated Minecraft 1.19.0 project
├── docs/                # Compatibility and feature specifications
└── .github/workflows/   # Automated builds
```

## Project principles

- Keep each Minecraft target isolated.
- Preserve the existing mainline while ports are unfinished.
- Prefer predictable behavior and recoverable player state over risky shortcuts.
- Document limitations honestly.
- Treat successful compilation and in-game validation as separate milestones.
