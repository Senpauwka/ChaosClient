# CHAOS CLIENT

**One client. Three Minecraft generations. No compromises on version integrity.**

Chaos Client is a Fabric-based client-side project focused on modular gameplay tools, configurable presentation, and a consistent experience across selected Minecraft releases.

> The project is expanding into an isolated multi-version codebase. Each Minecraft target has its own build and compatibility boundary. A feature is not considered delivered until its target artifact builds and the relevant in-game behavior is tested.

**Documentation:** [Русская версия](README_RU.md) · [Compatibility matrix](docs/MULTIVERSION_COMPATIBILITY.md) · [Feature requirements](docs/FEATURE_REQUIREMENTS.md) · [Seed analysis requirements](docs/SEED_ANALYSIS_REQUIREMENTS.md) · [Seed Analysis research](docs/SEED_ANALYSIS_RESEARCH.md) · [26.4 porting plan](docs/26.4_PORTING_PLAN.md) · [Trolling feature roadmap](docs/TROLLING_FEATURE_ROADMAP.md) · [Freecam 1.19 test plan](docs/FREECAM_119_TEST_PLAN.md) · [Container tracker test plan](docs/CONTAINER_TRACKER_119_TEST_PLAN.md) · [Minimap 1.19 test plan](docs/MINIMAP_119_TEST_PLAN.md) · [Minimap 26.1.2 test plan](docs/MINIMAP_2612_TEST_PLAN.md) · [Freecam 26.1.2 test plan](docs/FREECAM_2612_TEST_PLAN.md) · [InvMove 1.19 test plan](docs/INVMOVE_119_TEST_PLAN.md) · [InvMove 26.1.2 test plan](docs/INVMOVE_2612_TEST_PLAN.md) · [Shulker Access 1.19 test plan](docs/SHULKER_ACCESS_119_TEST_PLAN.md) · [ShulkerPeek 1.19 test plan](docs/SHULKER_PEEK_119_TEST_PLAN.md) · [Waypoint test plan](docs/WAYPOINTS_TEST_PLAN.md) · [Explored map test plan](docs/MINIMAP_EXPLORATION_TEST_PLAN.md) · [Coordinates/Direction 26.4 test plan](docs/COORDINATES_DIRECTION_264_TEST_PLAN.md) · [Freecam 26.4](docs/FREECAM_264_TEST_PLAN.md) · [InvMove 26.4](docs/INVMOVE_264_TEST_PLAN.md) · [Shulker Access 26.4](docs/SHULKER_ACCESS_264_TEST_PLAN.md) · [ShulkerPeek 26.4](docs/SHULKER_PEEK_264_TEST_PLAN.md) · [Container tracker 26.1.2 test plan](docs/CONTAINER_TRACKER_2612_TEST_PLAN.md)

## Project direction

| Target | Role | Current state |
|---|---|---|
| **Minecraft 26.1.2** | Existing baseline | Mainline remains untouched; Freecam, minimap/fullscreen map, persistent waypoints and explored terrain, InvMove-style movement, and container tracker are implemented on the isolated work branch and pass CI, runtime validation remains |
| **Minecraft 1.19.0** | Legacy Launcher + OptiFine | Isolated Fabric project; modules/menu, Freecam, InvMove-style movement, persistent settings, container tracker, and first minimap/fullscreen map prototype are implemented; the initial ports passed CI; the new persistent waypoints/exploration port is undergoing its own build, runtime validation remains |
| **Minecraft 26.4** | New-generation target | Isolated module core, persistent config, RU/EN, Coordinates/Direction, Minimap/fullscreen map with waypoints and explored terrain, Freecam, InvMove, Shulker Access and ShulkerPeek are implemented; combined CI passed (run 49382222097, artifact 16803199451), runtime validation remains |

The existing 26.1.2 project is not being replaced. The 1.19.0 work is isolated under versions/1.19/. The 26.4 target is also separate rather than forcing incompatible game APIs into one source set.

## What exists today

The 26.1.2 codebase contains a modular client foundation and these registered modules:

- **Combat:** Projectile Aim, Trigger Bot, Auto Shield.
- **Movement:** Auto Sprint, Auto Jump, Water Walk, Momentum Roll, Wall Cling.
- **Player:** Chat Macro, Freecam.
- **World:** Coordinates, Direction, Scaffold, Auto Tool, Shulker Peek, Minimap, Container Tracker.

InvMove-style inventory movement is integrated into Movement settings (enabled by default, with screen/text-field safeguards). The repository also contains the client GUI, settings screens, RU/EN language resources, and Shulker Access UI for viewing/transferring items from shulkers.

The 1.19.0 branch now includes its own module manager and menu, all 17 matching module classes, Freecam, InvMove-style movement, persistent configuration, a color-coded container tracker, a first minimap/fullscreen map, and a version-specific Shulker Access screen with Creative transfers and Survival read-only behavior. On the isolated work branch, 26.1.2 now also has the minimap/fullscreen map, detached Freecam, InvMove-style inventory movement, and a color-coded container tracker with per-world/per-dimension history. The latest full CI build and artifact upload passed in run 49376349865 (artifact 16800688892); runtime validation remains open.

## What we are building toward

- Preserve and port existing modules, interface, settings, and localization.
- **Freecam** with version-specific behavior and a strict release test matrix: camera control, player-state restoration, death/respawn, dimension changes, disconnects, and recovery from unexpected exits.
- **InvMove-style inventory movement** is now implemented natively on the 26.1.2 work branch and in the 1.19.0 target: enabled by default, with configurable sneak behavior, text-field protection, optional modded-screen support, and optional background handling. Runtime tests remain.
- **Minimap** plus a larger/fullscreen map view — both targets now include locally persisted explored samples and waypoints, isolated by world/server and dimension. The color-coded **container tracker** is also ported to 26.1.2; runtime checks remain for both versions.
- **Coordinates and compass** information that remains readable and configurable.
- **Seed analysis** inspired by SeedCrackerX, subject to independent compatibility, implementation, and license review.
- Persistent settings: module states, keybinds, GUI preferences, and feature options must survive a full game restart.

Feature parity is the goal—not a promise that incompatible Minecraft internals can be made identical. Any unavoidable differences will be documented.

## Minecraft 26.4: functional foundation\n\nThe 26.4 target now has its own module core, persistent config, RU/EN, Coordinates/Direction, Minimap/fullscreen map with waypoints and explored terrain, Freecam, InvMove, Shulker Access and ShulkerPeek. Combined CI passed in run 49382222097 (artifact 16803199451). This is a functional foundation, not a release-ready client: ClickGUI, Container Tracker, remaining modules and Seed Analysis are still outstanding, and all features need runtime validation. The pinned toolchain is Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4, Loom 1.19-SNAPSHOT and Gradle 9.8.0. Rendering, client registries, commands, fluids and sound APIs changed in 26.4, so the 26.1.2 source must be audited rather than copied blindly. See [the 26.4 porting plan](docs/26.4_PORTING_PLAN.md).\n\n## Minecraft 1.19.0: exact target, exact dependencies

The legacy target means **Minecraft 1.19.0**. It does not mean 1.19.1 or 1.19.2.

The isolated project pins Minecraft 1.19, Yarn 1.19+build.4, Fabric Loader 0.14.9, Fabric API 0.58.0+1.19, and Java 17. The latest 1.19.0 and 26.1.2 minimap builds passed GitHub Actions CI; exact-version launch and in-game behavior still require validation.

### OptiFine / Legacy Launcher plan

The intended setup is a separate Legacy Launcher profile containing:
1. Minecraft 1.19.0.
2. A matching OptiFine build for Minecraft 1.19.0.
3. Fabric Loader and a compatible OptiFabric build (the initial exact-1.19 reference is OptiFabric 1.13.8).
4. The Chaos Client 1.19.0 JAR once its build and runtime checks pass.

A normal OptiFine profile is not automatically a Fabric profile. The combined profile must be assembled and tested separately. The existing user profile is to remain untouched. Sodium/Iris are not part of the OptiFine/OptiFabric stack.

## InvMove reference and implementation boundary

The feature is based on the publicly documented behavior of [InvMove](https://github.com/PieKing1215/InvMove): movement, jumping and sprinting inside inventories/screens, with careful key forwarding, per-screen rules, text-field protection, and optional background handling. InvMove is LGPL-3.0-only. Chaos Client uses it as a behavioral/architectural reference and implements its own native feature; source code will not be copied or bundled without satisfying the license obligations. Inventory movement is client-side and may trigger server anti-cheat.

## Build and verification policy

- Each target has its own dependency set and build workflow.
- The 1.19.0 workflow is defined in .github/workflows/build-119.yml.
- The 1.19.0 feature-port build is run independently; the new waypoint and explored-terrain changes are awaiting their final build result.
- A successful compilation alone does not prove that the mod works in-game.
- No release JAR will be described as ready until the artifact is built and its target launch and feature tests are checked.
- OptiFine/OptiFabric compatibility, multiplayer behavior, Freecam recovery, InvMove-style screen handling, and settings persistence require separate runtime tests.

**Current verification status:**
- 1.19.0: CI passed in run 49322409489, commit 05a74fa; artifact SHA-256 `9ef61094b4a85ef1e2cd312ce76d3b5f294d45ebd3830a7cc83a140178307e28`.
- 26.1.2: latest full CI compile/test and artifact upload passed in run 49334663990, commit `c0d581f50defc33faed06b68a793c53770f10203`; artifact ID `16780736348`. [Open build and download artifact](https://github.com/Senpauwka/ChaosClient/actions/runs/49334663990).
- Runtime launch, Freecam behavior on both targets, container classification, InvMove behavior, map rendering/performance, settings persistence after relaunch, and OptiFine/OptiFabric integration — not yet verified.
Runtime checklists: [Freecam 1.19](docs/FREECAM_119_TEST_PLAN.md) · [Freecam 26.1.2](docs/FREECAM_2612_TEST_PLAN.md) · [Container tracker 1.19](docs/CONTAINER_TRACKER_119_TEST_PLAN.md) · [Container tracker 26.1.2](docs/CONTAINER_TRACKER_2612_TEST_PLAN.md) · [InvMove 1.19](docs/INVMOVE_119_TEST_PLAN.md) · [InvMove 26.1.2](docs/INVMOVE_2612_TEST_PLAN.md) · [Shulker Access 1.19](docs/SHULKER_ACCESS_119_TEST_PLAN.md) · [Minimap 1.19](docs/MINIMAP_119_TEST_PLAN.md) · [Minimap 26.1.2](docs/MINIMAP_2612_TEST_PLAN.md).

## Roadmap

1. **Foundation — initial CI build passed:** keep 26.1.2 intact; isolate 1.19.0 and pin exact target dependencies.
2. **Core port:** bring over module contracts, settings, translations, keybinds, and client interface using 1.19-specific APIs; preserve settings across restarts.
3. **Inventory movement:** implemented on both targets; complete the runtime test matrix and address any compatibility findings.
4. **Legacy integration:** validate a separate Fabric + OptiFabric + OptiFine 1.19.0 profile in Legacy Launcher.
5. **Feature expansion:** runtime-test Freecam on both targets, both container trackers, InvMove and both minimap prototypes; then expand the map with waypoints/persistent exploration and continue seed analysis on each target.
6. **Third target:** port and validate the full feature set in the isolated 26.4 project using `docs/26.4_PORTING_PLAN.md`.
7. **Release discipline:** publish separately named artifacts only after target-specific build and runtime checks.

## Repository layout

    .
    ├── src/                         # Existing 26.1.2 client
    ├── versions/
    │   ├── 1.19/                    # Isolated Minecraft 1.19.0 project\n    │   └── 26.4/                   # Isolated Minecraft 26.4 project
    ├── docs/
    │   ├── MULTIVERSION_COMPATIBILITY.md
    │   └── FEATURE_REQUIREMENTS.md
    └── .github/workflows/
        ├── build.yml
        ├── ci.yml
        ├── build-119.yml\n        └── build-264.yml

## Development principle

**Build separately. Test honestly. Port deliberately.**

Chaos Client is being developed as a maintained multi-version project—not as one JAR with a pile of incompatible dependencies.
