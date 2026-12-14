# CHAOS CLIENT

**One client. Three Minecraft generations. No compromises on version integrity.**

Chaos Client is a Fabric-based client-side project focused on modular gameplay tools, configurable presentation, and a consistent experience across selected Minecraft releases.

> The project is expanding into an isolated multi-version codebase. Each Minecraft target has its own build and compatibility boundary. A feature is not considered delivered until its target artifact builds and the relevant in-game behavior is tested.

**Documentation:** [Русская версия](README_RU.md) · [Compatibility matrix](docs/MULTIVERSION_COMPATIBILITY.md)

## Project direction

| Target | Role | Current state |
|---|---|---|
| **Minecraft 26.1.2** | Existing baseline | Current mainline project; existing module/UI code is the behavior baseline to preserve |
| **Minecraft 1.19.0** | Legacy Launcher + OptiFine | Isolated Fabric scaffold exists on work/multiversion-foundation; first CI build passed; feature port and runtime validation remain |
| **Minecraft 26.4** | New-generation target | Planned separate target; compatibility and implementation are not yet validated |

The existing 26.1.2 project is not being replaced. The 1.19.0 work is isolated under versions/1.19/. The 26.4 target will also be separate rather than forcing incompatible game APIs into one source set.

## What exists today

The 26.1.2 codebase contains a modular client foundation and these registered modules:

- **Combat:** Projectile Aim, Trigger Bot, Auto Shield.
- **Movement:** Auto Sprint, Auto Jump, Water Walk, Momentum Roll, Wall Cling.
- **Player:** Chat Macro.
- **World:** Coordinates, Direction, Scaffold, Auto Tool, Shulker Peek.

The repository also contains the client GUI, settings screens, module settings, RU/EN language resources, and shulker interaction UI.

This describes code present in the repository. It does not claim that every feature has passed multiplayer, OptiFine, or cross-version runtime testing.

## What we are building toward

- Preserve and port existing modules, interface, settings, and localization.
- **Freecam** with version-specific behavior and controls.
- **Minimap** plus a larger/fullscreen map view.
- **Coordinates and compass** information that remains readable and configurable.
- **Seed analysis** inspired by SeedCrackerX, subject to independent compatibility, implementation, and license review.
- Consistent visual language and user-facing behavior across all targets wherever game APIs allow it.

Feature parity is the goal—not a promise that incompatible Minecraft internals can be made identical. Any unavoidable differences will be documented.

## Minecraft 1.19.0: exact target, exact dependencies

The legacy target means **Minecraft 1.19.0**. It does not mean 1.19.1 or 1.19.2.

The isolated project currently pins Minecraft 1.19, Yarn 1.19+build.4, Fabric Loader 0.14.9, Fabric API 0.58.0+1.19, and Java 17. Its current entrypoint only confirms initialization; the existing client modules have not yet been ported.

### OptiFine / Legacy Launcher plan

The intended setup is a separate Legacy Launcher profile containing:
1. Minecraft 1.19.0.
2. A matching OptiFine build for Minecraft 1.19.0.
3. Fabric Loader and a compatible OptiFabric build (the initial exact-1.19 reference is OptiFabric 1.13.8).
4. The Chaos Client 1.19.0 JAR once its build and runtime checks pass.

A normal OptiFine profile is not automatically a Fabric profile. The combined profile must be assembled and tested separately. The existing user profile is to remain untouched. Sodium/Iris are not part of the OptiFine/OptiFabric stack.

## Build and verification policy

- Each target has its own dependency set and build workflow.
- The 1.19.0 workflow is defined in .github/workflows/build-119.yml.
- The initial 1.19.0 scaffold has passed GitHub Actions CI: Java 17 setup, Gradle build, and artifact upload all completed successfully.
- The resulting artifact is a bootstrap JAR, not a feature-complete client.
- A successful compilation alone does not prove that the mod works in-game.
- No release JAR will be described as ready until the artifact is built and its target launch is checked.
- OptiFine/OptiFabric compatibility, multiplayer behavior, and individual module behavior require their own tests.

**Current verification status:** 1.19.0 scaffold build — passed in CI. In-game launch, OptiFine/OptiFabric integration, and feature behavior — not yet verified.

## Roadmap

1. **Foundation — CI build passed:** keep 26.1.2 intact; isolate 1.19.0 and pin exact target dependencies.
2. **Core port:** bring over module contracts, settings, translations, keybinds, and client interface using 1.19-specific APIs.
3. **Legacy integration:** validate a separate Fabric + OptiFabric + OptiFine 1.19.0 profile in Legacy Launcher.
4. **Feature expansion:** implement and test Freecam, minimap/fullscreen map, and seed analysis.
5. **Third target:** create the isolated 26.4 build after confirming its official toolchain and dependency compatibility.
6. **Release discipline:** publish separately named artifacts only after target-specific build and runtime checks.

## Repository layout

    .
    ├── src/                         # Existing 26.1.2 client
    ├── versions/
    │   └── 1.19/                    # Isolated Minecraft 1.19.0 project
    ├── docs/
    │   └── MULTIVERSION_COMPATIBILITY.md
    └── .github/workflows/
        ├── build.yml
        ├── ci.yml
        └── build-119.yml

## Development principle

**Build separately. Test honestly. Port deliberately.**

Chaos Client is being developed as a maintained multi-version project—not as one JAR with a pile of incompatible dependencies.
