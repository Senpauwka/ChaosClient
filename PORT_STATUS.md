# Chaos Client — Minecraft 26.4

Status: porting branch created; source migration not yet complete.

## Target
- Minecraft Java Edition: 26.4 (stable release, 2026-12-08)
- Loader: Fabric
- Java toolchain: 25
- Fabric API baseline: 0.169.4+26.4
- Keep mappings and APIs aligned with the 26.4 Fabric toolchain.

## Porting rules
- Keep the main branch (26.1.2) unchanged.
- Update dependencies only after checking the matching Fabric Loom and Loader release.
- Port and compile the existing source against 26.4 before adding feature work.
- Do not mark a feature complete until the game launches and the feature is tested in-game.

## Planned feature parity
- Existing Chaos Client modules and red/black GUI.
- Freecam with camera-only movement and reliable return.
- Minimap and fullscreen world map with waypoints.
- Compass, coordinates and dimension display.
- Seed analysis inspired by public SeedCrackerX research, implemented as a compatible independent module.

## Current milestone
Version branch isolation. Build configuration and source compatibility audit are the next tasks.
