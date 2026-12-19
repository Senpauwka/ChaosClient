# CHAOS CLIENT

**One client. Three isolated Minecraft targets.**

Chaos Client is a Fabric client project with version-specific builds. The existing Minecraft 26.1.2 baseline is preserved; Minecraft 1.19.0 and 26.4 live in separate Gradle projects.

> A green CI build proves compilation and packaging. It does not prove that a feature works correctly in-game. Runtime acceptance remains a separate release gate.

## Current build status

The multi-version workflow `.github/workflows/ci.yml` builds each target independently with its own Java/Gradle toolchain and uploads a separate JAR artifact.

| Target | Source-level status | Latest confirmed build |
|---|---|---|
| **Minecraft 26.1.2** | Existing 17-module client plus the current AutoTool, Scaffold, combat and movement parity work on `work/multiversion-foundation`. | **Last confirmed pass:** CI run [50520223185](https://github.com/Senpauwka/ChaosClient/actions/runs/50520223185), commit `6d928148`. Later changes have not been build-verified. |
| **Minecraft 1.19.0** | Exact legacy target; isolated project with 17 matching module classes, Freecam, configurable InvMove-style movement, MomentumRoll and WallCling settings, map, waypoints, Shulker Access/Peek and container tracker. | **Last confirmed pass:** CI run [50520223185](https://github.com/Senpauwka/ChaosClient/actions/runs/50520223185), commit `6d928148`. Later changes have not been build-verified. |
| **Minecraft 26.4** | All 17 core modules are registered, plus InvMove, category ClickGUI, settings, Shulker Access and Seed Analysis observation workflow. | **Last confirmed pass:** CI run [50520223185](https://github.com/Senpauwka/ChaosClient/actions/runs/50520223185), commit `6d928148`. Later changes have not been build-verified. |

CI run 50520223185 is the latest confirmed three-target compile/package pass. Subsequent runs (407–416) ended before reporting any job steps; GitHub exposed no build logs, so these failures cannot currently be attributed to compilation or to a specific source change. **The current branch head is not build-verified, and no target is runtime-verified or release-ready.** Work remains on `work/multiversion-foundation`; it has not been merged into `main`.

## Exact targets and toolchains

| Minecraft | Java | Loader | Fabric API |
|---|---:|---:|---:|
| **1.19.0** (not 1.19.1 or 1.19.2) | 17 | 0.14.9 | 0.58.0+1.19 |
| **26.1.2** | 25 | 0.19.5 | 0.155.3+26.1.2 |
| **26.4** | 25 | 0.20.1 | 0.169.4+26.4 |

Each target has an independent Gradle project and version-specific Minecraft/Fabric adapters. Do not copy incompatible APIs across targets blindly.

## Feature parity

- **26.1.2:** 17 registered modules — AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling, ChatMacro, Freecam, AutoTool, Coordinates, Direction, Scaffold, ShulkerPeek, Minimap and ContainerTracker. InvMove-style movement is integrated into the client settings.
- **1.19.0:** matching version-specific implementations of those 17 modules, plus InvMove-style movement, its own map and tracker adapters, and a dedicated Shulker Access screen.
- **26.4:** all 17 modules matching the 26.1.2 inventory are now implemented and registered: AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling, ChatMacro, Freecam, AutoTool, Coordinates, Direction, Scaffold, ShulkerPeek, Minimap and ContainerTracker. InvMove is exposed as an additional module. The category-based ClickGUI, module toggles, settings screen, Shulker Access and Seed Analysis observation workflow are present. Remaining work is feature-by-feature parity review, runtime validation and Seed Analysis candidate generation/solving; no target is marked game-tested.

## Next development priorities

1. Restore a fully observable three-target CI run and confirm the current branch head compiles/packages.
2. Continue feature-by-feature behavior and settings/keybind parity audits across 1.19.0, 26.1.2 and 26.4.
3. Implement offline Seed Analysis only after exact-version generation data and known-seed fixtures are independently verified.
4. Continue the agreed Morph and trolling feature roadmap; it is separate from the current 17-module inventory.
5. Complete runtime testing for Freecam, InvMove, movement/combat modules, maps, waypoints/exploration, container history, Shulker Access/Peek, persistence and multiplayer behavior.
6. Assemble the separate Minecraft 1.19.0 + Fabric + OptiFabric + OptiFine Legacy Launcher profile and test it without changing the user's existing profile.

## Documentation

- [Russian README](README_RU.md)
- [Multiversion compatibility matrix](docs/MULTIVERSION_COMPATIBILITY.md)
- [26.4 porting plan](docs/26.4_PORTING_PLAN.md)
- [Feature requirements](docs/FEATURE_REQUIREMENTS.md)
- [Seed Analysis requirements](docs/SEED_ANALYSIS_REQUIREMENTS.md)
- [Seed Analysis research](docs/SEED_ANALYSIS_RESEARCH.md)
- [Trolling feature roadmap](docs/TROLLING_FEATURE_ROADMAP.md)
- [Container Tracker 1.19 test plan](docs/CONTAINER_TRACKER_119_TEST_PLAN.md)
- [Container Tracker 26.1.2 test plan](docs/CONTAINER_TRACKER_2612_TEST_PLAN.md)
- [Container Tracker 26.4 test plan](docs/CONTAINER_TRACKER_264_TEST_PLAN.md)
- [Freecam 1.19 test plan](docs/FREECAM_119_TEST_PLAN.md)
- [InvMove 1.19 test plan](docs/INVMOVE_119_TEST_PLAN.md)
- [Freecam 26.1.2 test plan](docs/FREECAM_2612_TEST_PLAN.md)
- [Freecam 26.4 test plan](docs/FREECAM_264_TEST_PLAN.md)
- [Minimap and exploration test plans](docs/MINIMAP_EXPLORATION_TEST_PLAN.md)
- [Combat modules test plan](docs/COMBAT_MODULES_TEST_PLAN.md)
- [Movement modules test plan](docs/MOVEMENT_MODULES_TEST_PLAN.md)

## Build policy

- Build each Minecraft target independently.
- Preserve the exact Minecraft version and matching dependencies.
- Treat CI success as compile/package verification only.
- Do not call a build game-tested until the exact version has been launched and its feature checklist completed.
- Do not publish or merge a release without the required review and approval.
