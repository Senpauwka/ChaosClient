# Chaos Client — multiversion compatibility plan

## Safety rules
- Keep the existing main branch and Minecraft 26.1.2 build unchanged.
- Each game version gets an isolated Gradle project and version-specific Minecraft/Fabric adapters.
- Share design, settings format, module behavior and algorithms where practical; never compile 26.1.2 Minecraft API calls into the 1.19.0 artifact.
- Publish a JAR only after its own build and runtime checks pass.

## Exact targets
| Target | Status | Runtime |
|---|---|---|
| Minecraft **1.19.0** (not 1.19.1 or 1.19.2) | Isolated project; module parity, Freecam, InvMove-style movement, container tracker, Shulker Access/Peek, minimap/fullscreen map, persistent waypoints and explored terrain implemented; CI passed in run 49376349959, runtime tests pending | Java 17, Fabric Loader 0.14.9, Fabric API 0.58.0+1.19 |
| Minecraft 26.1.2 | Existing modules preserved; Freecam, minimap/fullscreen map, InvMove-style movement, container tracker, persistent waypoints and explored terrain implemented on isolated work branch; CI passed in run 49376349865, runtime tests pending | Java 25, Fabric Loader 0.19.5, Fabric API 0.155.3+26.1.2 |
| Minecraft 26.4 | Isolated module core/config, RU/EN, Coordinates/Direction, Minimap/fullscreen map, waypoints/exploration, Freecam, InvMove, Shulker Access and ShulkerPeek ported; CI passed in run 49382222097, runtime tests pending | Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4 |

## Minecraft 26.4 functional foundation

The isolated project under `versions/26.4/` now includes its own module manager, schema-versioned module-state configuration, RU/EN translations and key mappings. Coordinates (N), Direction (M), Minimap (F7), and fullscreen map (F8) have been ported. The map includes persistent local explored-terrain samples and world/dimension-scoped waypoints. The first map port uses 26.4's single-argument HUD/screen extraction APIs and `GuiPipeline.TEXTURED`. CI must pass before this revision is considered build-verified; runtime checks remain. See `docs/26.4_PORTING_PLAN.md` and `docs/MINIMAP_264_TEST_PLAN.md`.

## 1.19.0 + OptiFine compatibility
The user's Legacy Launcher profile is specifically Minecraft 1.19.0 with OptiFine. Do not substitute any 1.19.1/1.19.2 dependency or artifact.

Verified exact-version starting points:
- Minecraft: 1.19 (the 1.19.0 release).
- Java: 17.
- Fabric API: 0.58.0+1.19, published for Minecraft 1.19.
- Fabric Loader: 0.14.6 was the official recommended baseline at 1.19 launch; the isolated project currently pins 0.14.9.
- OptiFabric: 1.13.8 explicitly lists Minecraft 1.19; this is the initial exact-1.19 reference.
- OptiFine must remain the user's Minecraft 1.19.0 build. OptiFabric is only a Fabric bridge; it does not include OptiFine.

Important launcher distinction: a standalone OptiFine profile is not automatically a Fabric profile. The combined profile must load Fabric Loader plus OptiFabric plus the matching OptiFine JAR. Keep the user's current profile intact and test the combined setup as a separate Legacy Launcher profile. Do not mix Sodium/Iris with OptiFine/OptiFabric.

## Build verification
- Workflow: .github/workflows/build-119.yml.
- Latest completed 1.19.0 feature build: run 49376349959, commit 6f50e33176f5f72075fa0fde4abf2288d3ae4eff; includes persistent waypoints and explored-terrain sampling.
- Result: success. Java 17 setup, Gradle build, and artifact upload all completed successfully.
- Artifact: `chaos-client-minecraft-1.19.0` (artifact ID 16800809938). Includes Freecam disconnect recovery, persistent InvMove-style settings, container tracker, Shulker Access/Peek, and minimap/fullscreen map with zoom, panning, heading marker, waypoints and explored terrain.
- 26.1.2 workflow: `.github/workflows/build.yml` and `.github/workflows/ci.yml` now also run on `work/multiversion-foundation`.
- Latest 26.1.2 full CI compile/test and artifact upload: run 49376349865, commit `6f50e33176f5f72075fa0fde4abf2288d3ae4eff`.
- Artifact: `chaos-client-6f50e33176f5f72075fa0fde4abf2288d3ae4eff` (artifact ID 16800688892). Includes minimap/fullscreen map, detached Freecam, InvMove-style movement, color-coded container tracker, persistent waypoints and explored terrain.
- 26.4 first minimap port build: rerun of workflow run 49377013332 is in progress. Runtime verification remains open. See `docs/FREECAM_119_TEST_PLAN.md`, `docs/FREECAM_2612_TEST_PLAN.md`, `docs/CONTAINER_TRACKER_119_TEST_PLAN.md`, `docs/CONTAINER_TRACKER_2612_TEST_PLAN.md`, `docs/INVMOVE_119_TEST_PLAN.md`, `docs/INVMOVE_2612_TEST_PLAN.md`, `docs/SHULKER_ACCESS_119_TEST_PLAN.md`, `docs/MINIMAP_119_TEST_PLAN.md`, `docs/MINIMAP_2612_TEST_PLAN.md`, `docs/MINIMAP_264_TEST_PLAN.md`, `docs/WAYPOINTS_TEST_PLAN.md`, and `docs/MINIMAP_EXPLORATION_TEST_PLAN.md`.

## Initial repository audit
The current root project is pinned to 26.1.2:
- gradle.properties: Minecraft 26.1.2, Fabric Loader 0.19.5, Fabric API 0.155.3+26.1.2 and Loom 1.18.2.
- build.gradle: Java 25.
- fabric.mod.json: Minecraft 26.1.2 and Java 25.
- Current entrypoint/HUD uses newer APIs including HudElementRegistry, KeyMapping.Category, and modern packet/game-mode methods. These cannot be copied as-is into 1.19.0.

## Feature parity targets
- Existing client modules, GUI, settings and RU/EN translations.
- Freecam.
- Minimap and fullscreen map, persistent explored terrain, and world/dimension-scoped waypoints.
- InvMove-style inventory movement.
- Color-coded container tracker with conservative unknown-state handling.
- Coordinates and compass/direction HUD.
- Seed analysis inspired by SeedCrackerX; use a native, version-specific implementation and review any library licenses before use. Processing and storage must remain local/offline; no external seed uploads. See `docs/SEED_ANALYSIS_REQUIREMENTS.md`.
- Same user-facing behavior across all three targets where technically possible; document any version-specific limitation.

## Module parity audit\n\nThe current root 26.1.2 module inventory contains 17 modules. The isolated 1.19.0 project has a matching version-specific class for each of those 17 modules: AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, MomentumRoll, WallCling, WaterWalk, ChatMacro, Freecam, AutoTool, ContainerTracker, Coordinates, Direction, Minimap, Scaffold and ShulkerPeek. This confirms source-level inventory parity only; it does not prove behavioral parity. Each target still needs its own build/runtime and regression tests.\n\n## Shulker Access parity\n\nThe 26.1.2 project includes a dedicated Shulker Access screen. A separate Minecraft 1.19.0 implementation has now been added using that version's item NBT format and creative inventory packet. ShulkerPeek also now supports both the held-item HUD preview and a hover preview in handled screens. It keeps Survival read-only unless server-side support exists, blocks nested/self insertion, and uses O as the default open key (AutoTool moves to F7 to avoid a conflict). The new implementation requires its own runtime acceptance pass; see `docs/SHULKER_ACCESS_119_TEST_PLAN.md`.\n\n## SeedCrackerX reference
The project's version table lists SeedCrackerX 2.13 for Minecraft 1.19–1.19.2, which includes 1.19.0. This is a compatibility reference, not a reason to target 1.19.2. The exact 26.4 entry is not confirmed.

## Additional planned scope: Trolling features\n\nThe full client roadmap also includes the previously agreed Morph and interaction feature line. These features are not part of the current 17-module inventory and are not implemented yet. Preserve their scope and track them separately: `docs/TROLLING_FEATURE_ROADMAP.md`. Finishing the current Freecam/map/container/InvMove work or source-level parity does not complete the entire client roadmap.\n\n## Implementation order
1. Keep the existing 26.1.2 project untouched and maintain the isolated 1.19.0 project.
2. Use the successful bootstrap CI build as the baseline; port the module framework, settings, translations, keybinds, and GUI through 1.19-specific APIs.
3. Validate OptiFine + OptiFabric 1.13.8 in a separate Legacy Launcher profile.
4. Port and test Freecam, minimap/fullscreen map, persistent waypoints/exploration, InvMove-style movement, and the container tracker on each supported target; then continue compass/coordinates and seed analysis.
5. Build the independent 26.4 target without touching 26.1.2.
6. Publish three clearly named JARs only after independent CI/runtime validation.
