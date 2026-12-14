# Persistent world waypoints — runtime test plan

Targets: Minecraft 26.1.2 and 1.19.0. Minecraft 26.4 receives an independent port and checklist after its client foundation is implemented.

## Add, display, and remove
1. Join a single-player world and open the fullscreen map with F8.
2. Press B. Verify a yellow marker named "Waypoint 1" appears at the player's exact X/Y/Z.
3. Move away, pan the map, and verify the marker remains at the correct relative world position.
4. Zoom through 1, 2, 4, and 8 blocks per pixel; verify the marker position scales with the map.
5. Return within 64 blocks of the waypoint and press Delete. Verify the nearest waypoint is removed.
6. Press Delete while farther than 64 blocks; verify no waypoint is removed.
7. Add two waypoints at different positions and verify both remain independently visible.
8. Try adding a duplicate at the same block position; verify no duplicate is created.
9. Add waypoints up to the configured cap; verify additional additions are safely rejected.

## Persistence and isolation
1. Exit and relaunch the game; rejoin the same world and verify waypoints are restored.
2. Join a second single-player world; verify the first world's waypoints are not shown.
3. Join a server; verify its waypoints are separate from single-player and other server addresses.
4. Change dimension; verify dimension-specific data is isolated.
5. Return to the original world/dimension; verify its original waypoints return.
6. Inspect config/chaosclient/map-waypoints: each file must have a schema version and matching world key.
7. Simulate malformed/unknown-schema data in a test copy; verify it is preserved and never overwritten by an empty list.

## Regression
- Minimap and fullscreen map remain non-pausing.
- Existing pan, zoom, Home reset, F8 close, and HUD map behavior remain unchanged.
- No chunks are force-loaded for waypoint rendering.
- No network request or remote storage is used.

| Check | Result | Notes |
|---|---|---|
| Add waypoint | ⬜ | |
| Render / pan / zoom | ⬜ | |
| Remove nearest | ⬜ | |
| Duplicate / cap handling | ⬜ | |
| Restart persistence | ⬜ | |
| World/server isolation | ⬜ | |
| Dimension isolation | ⬜ | |
| Malformed-file preservation | ⬜ | |
| Map regression | ⬜ | |
