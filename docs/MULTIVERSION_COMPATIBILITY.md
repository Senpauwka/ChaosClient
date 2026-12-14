# Chaos Client — multiversion compatibility plan

## Safety rules
- Keep the existing `main` branch and Minecraft 26.1.2 build unchanged until a replacement is proven.
- Develop each Minecraft target in an isolated source set/build module; do not assume one compiled JAR can span incompatible game APIs.
- Share design, settings format, module contracts, translations and algorithms where practical; isolate Minecraft/Fabric adapters by target version.
- Build and test each target independently in CI before publishing artifacts.

## Targets
| Target | Status | Runtime |
|---|---|---|
| Minecraft 26.1.2 | Existing baseline on `main`; preserve | Java 25, Fabric |
| Minecraft 1.19.x | New compatibility target; exact patch must be confirmed | Java 17, Fabric |
| Minecraft 26.4 | Current stable Java Edition target (2026-12-14); new compatibility target | Java 25, Fabric |

## Initial repository audit
The current root project is not version-neutral:
- `gradle.properties` pins Minecraft 26.1.2, Fabric Loader 0.19.5, Fabric API 0.155.3+26.1.2 and Loom 1.18.2.
- `build.gradle` compiles with Java 25.
- `fabric.mod.json` hard-pins Minecraft 26.1.2 and Java 25.
- The entrypoint and HUD use modern APIs such as `Identifier`, `HudElementRegistry`, `KeyMapping.Category`, and modern packet/game-mode methods. These require version-specific adapters for 1.19.x.
- Existing modules and GUI are valuable behavioral references, but they cannot safely be copied wholesale into a 1.19 source set without API adaptation.

## Feature parity targets
- Existing client modules and GUI/settings.
- Freecam.
- Minimap and fullscreen map.
- Coordinates and compass/direction HUD.
- Seed analysis inspired by documented SeedCrackerX behavior; do not bundle an unverified third-party JAR or transmit discovered seeds to external services.
- Keep optional rendering compatibility separate from core logic. OptiFine/OptiFabric support must be verified on the exact Minecraft patch; Fabric + Sodium/Iris is the fallback path.

## SeedCrackerX compatibility reference
The official SeedCrackerX version table lists:
- Minecraft 1.19–1.19.2: SeedCrackerX 2.13.
- Minecraft 26.1–26.1.2: SeedCrackerX 2.16.0.
The exact compatibility entry for 26.4 is not listed in the checked table yet. This project will implement its own analysis module or a clearly isolated optional integration only after algorithm and license review.

## Next implementation sequence
1. Confirm the exact 1.19 patch and the target's OptiFine/OptiFabric setup.
2. Extract version-independent module contracts and settings without changing the 26.1.2 runtime.
3. Bring up the 1.19 Fabric build with Java 17 and compile-time API adapters.
4. Bring up 26.4 independently.
5. Implement and test Freecam, map/minimap, compass/coordinates, then seed analysis.
6. Run independent CI builds and publish clearly labeled JARs per game version.
