# Chaos Client — Minecraft 1.19.2

Status: porting branch created; source migration not yet complete.

## Target
- Minecraft Java Edition: 1.19.2
- Loader: Fabric
- Java toolchain: 17
- Fabric API baseline: 0.77.0+1.19.2
- OptiFine: optional compatibility target through a separately tested OptiFabric setup; not a hard dependency.

## Porting rules
- Keep the main branch (26.1.2) unchanged.
- Port features module-by-module; do not copy 26.1.2 bytecode/API assumptions.
- Replace modern HUD, key-mapping, rendering, inventory and networking calls with 1.19.2 equivalents.
- Verify OptiFine compatibility independently. Fabric + Sodium/Iris remains the fallback.
- Do not mark a feature complete until the game launches and the feature is tested in-game.

## Planned feature parity
- Existing Chaos Client modules and red/black GUI.
- Freecam with camera-only movement and reliable return.
- Minimap and fullscreen world map with waypoints.
- Compass, coordinates and dimension display.
- Seed analysis inspired by public SeedCrackerX research, implemented as a compatible independent module.

## Current milestone
Version branch isolation. Build configuration and source port are the next tasks.
