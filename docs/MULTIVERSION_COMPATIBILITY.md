# Chaos Client — multiversion compatibility

## Exact targets

| Target | Java | Fabric Loader | Fabric API | Latest confirmed build |
|---|---:|---:|---:|---|
| **Minecraft 1.19.0** (not 1.19.1/1.19.2) | 17 | 0.14.9 | 0.58.0+1.19 | CI run 49427442237 passed; artifact `chaos-client-minecraft-1.19.0`, ID 16827392344 |
| **Minecraft 26.1.2** | 25 | 0.19.5 | 0.155.3+26.1.2 | CI run 49427766809 passed; artifact `chaos-client-minecraft-26.1.2`, ID 16825698930 |
| **Minecraft 26.4** | 25 | 0.20.1 | 0.169.4+26.4 | CI run 49427766809 passed; artifact `chaos-client-minecraft-26.4`, ID 16825923835 |

All three projects compile and package independently on branch `work/multiversion-foundation`. Runtime acceptance is still pending for every target. The branch has not been merged into `main`.

## Isolation rules

- Keep the existing 26.1.2 source baseline intact.
- Each target has its own Gradle project, dependencies, resources, mixins and Minecraft API adapters.
- Share feature behavior and data formats where practical, not incompatible API calls.
- Never substitute Minecraft 1.19.1 or 1.19.2 for the exact 1.19.0 target.
- A successful build is not proof of correct in-game behavior.
- Do not publish a release artifact until the exact target launches and passes its runtime acceptance plan.

## Feature inventory

### Minecraft 26.1.2

The existing project has 17 registered modules:
AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling, ChatMacro, Freecam, AutoTool, Coordinates, Direction, Scaffold, ShulkerPeek, Minimap and ContainerTracker.

Also present on the isolated work branch:
- InvMove-style inventory movement with text-field safeguards and screen options.
- Minimap and fullscreen map.
- World/dimension-scoped waypoints and locally persisted explored terrain.
- Container history with conservative UNKNOWN state handling.
- Detached Freecam with F4.

### Minecraft 1.19.0

The isolated `versions/1.19/` project has version-specific implementations of the same 17 modules, plus:
- InvMove-style movement through the 1.19 input/mixin path.
- Minimap/fullscreen map, waypoints and explored terrain.
- Container tracker and conservative unknown-state handling.
- Shulker Access screen and ShulkerPeek.
- Freecam with F4.

OptiFine/OptiFabric compatibility is a separate Legacy Launcher profile task. The normal OptiFine profile is not automatically a Fabric profile.

### Minecraft 26.4

The isolated `versions/26.4/` project currently includes:
- Coordinates, Direction, Freecam, InvMove, Minimap, ShulkerPeek and ContainerTracker.
- Fullscreen map, waypoints and locally persisted explored terrain.
- Shulker Access screen.
- Container marker rendering migrated to the vanilla `Gizmos` API for 26.4.

Still missing compared with the 26.1.2/1.19.0 module inventory:
- AutoShield, ProjectileAim, TriggerBot.
- AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling.
- ChatMacro, AutoTool, Scaffold.
- Full ClickGUI/settings interface.
- Offline Seed Analysis.

The agreed Morph and trolling feature line remains a separate roadmap: `docs/TROLLING_FEATURE_ROADMAP.md`.

## Build verification and artifacts

The matrix workflow `.github/workflows/ci.yml` builds:
- Root project in `.` with Java 25 / Gradle 9.7.1.
- `versions/1.19` with Java 17 / Gradle 7.5.1.
- `versions/26.4` with Java 25 / Gradle 9.8.0.

Each matrix leg uploads a separately named artifact. The latest confirmed three-target run is [49427766809](https://github.com/Senpauwka/ChaosClient/actions/runs/49427766809). The 1.19.0 leg in this run was still running when this status file was updated; its previous completed build is run 49427442237. Recheck the workflow before using a newer 1.19.0 artifact.

## Runtime acceptance still required

- Exact-version launch and clean shutdown for each target.
- Freecam camera/player-state restoration, death/respawn, dimension changes, disconnects and recovery.
- InvMove movement, text-field protection, screen safety and multiplayer behavior.
- Minimap/fullscreen map rendering, zoom, panning, waypoints, exploration persistence and chunk-load limits.
- Container classification, open confirmation, double chests, shulker replacement, UNKNOWN state, chunk unload/reload and data isolation.
- Shulker Access/Peek behavior in Creative and Survival.
- Settings persistence, malformed-config recovery, keybind conflicts and RU/EN.
- OptiFine + OptiFabric compatibility on the exact 1.19.0 profile.

Relevant test plans:
- `docs/FREECAM_119_TEST_PLAN.md`, `docs/FREECAM_2612_TEST_PLAN.md`, `docs/FREECAM_264_TEST_PLAN.md`
- `docs/INVMOVE_119_TEST_PLAN.md`, `docs/INVMOVE_2612_TEST_PLAN.md`, `docs/INVMOVE_264_TEST_PLAN.md`
- `docs/CONTAINER_TRACKER_119_TEST_PLAN.md`, `docs/CONTAINER_TRACKER_2612_TEST_PLAN.md`, `docs/CONTAINER_TRACKER_264_TEST_PLAN.md`
- `docs/MINIMAP_119_TEST_PLAN.md`, `docs/MINIMAP_2612_TEST_PLAN.md`, `docs/MINIMAP_264_TEST_PLAN.md`
- `docs/SHULKER_ACCESS_119_TEST_PLAN.md`, `docs/SHULKER_ACCESS_264_TEST_PLAN.md`, `docs/SHULKER_PEEK_119_TEST_PLAN.md`, `docs/SHULKER_PEEK_264_TEST_PLAN.md`
- `docs/COORDINATES_DIRECTION_264_TEST_PLAN.md`, `docs/WAYPOINTS_TEST_PLAN.md`, `docs/MINIMAP_EXPLORATION_TEST_PLAN.md`

## Seed Analysis

Seed Analysis is not yet implemented. It must remain offline/local, use exact-version generation data, and be validated against known-seed fixtures. Do not assume SeedCrackerX's 1.19 compatibility establishes 26.4 compatibility. See `docs/SEED_ANALYSIS_REQUIREMENTS.md` and `docs/SEED_ANALYSIS_RESEARCH.md`.

## Release discipline

A target is not release-ready until its exact artifact builds, launches in the exact game version, and passes its runtime checklist. Keep artifacts version-labelled. Do not merge or publish a release without review and approval.
