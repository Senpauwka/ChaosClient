# Minimap, fullscreen map, waypoints and exploration — Minecraft 26.4 test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

## HUD and controls
1. Launch the client and confirm the minimap appears in the upper-right HUD.
2. Press F7 to disable/re-enable the minimap; verify the HUD disappears/returns and the setting persists after restart.
3. Press F8 to open the fullscreen map; verify the game does not pause.
4. Use scroll and +/- to test zoom levels 1, 2, 4, and 8.
5. Drag the map with the left mouse button and pan with arrows; reset with Home. Close with F8/Escape and verify the HUD map recenters.
6. Verify unloaded, never-explored areas remain neutral unknown; no distant chunks are force-loaded.

## Waypoints
1. Press Insert to add a marker at the current block position.
2. Move and pan/zoom; verify the marker remains at its correct relative position.
3. Return within 64 blocks and press Delete; verify the nearest marker is removed.
4. Verify duplicate positions are rejected and the cap of 128 is respected.
5. Restart the game and verify waypoints are restored only in their original world/server and dimension.

## Persistent explored terrain
1. Explore at zoom 1, then travel far enough for earlier chunks to unload; verify their sampled terrain remains visible.
2. Explore at zoom 2/4/8 and verify sampling density follows the active zoom.
3. Change a surface block in a loaded area and verify the stored sample updates on a map refresh.
4. Restart and rejoin the same world/dimension; verify explored samples are restored.
5. Change world/server/dimension; verify the saved maps are isolated.
6. Inspect gzip files under config/chaosclient/map-exploration; verify signature/schema/world-key validation and atomic saves.
7. Test malformed/newer schema data in a backup copy; verify original files are preserved.

## Regression
- Coordinates (N) and Direction (M) remain functional.
- Minimap F7 and fullscreen F8 key mappings are configurable in Controls. Insert adds waypoints without triggering the InvMove sneak-mode key.
- RU/EN key labels are present.
- No crash, visible render exception, forced chunk load, or significant hitch during map refresh/save.

| Check | Result | Notes |
|---|---|---|
| Startup / HUD map | ⬜ | |
| F7 toggle / persistence | ⬜ | |
| F8 fullscreen / no pause | ⬜ | |
| Zoom / pan / reset | ⬜ | |
| Waypoint add / remove | ⬜ | |
| Waypoint persistence / isolation | ⬜ | |
| Explored terrain persistence | ⬜ | |
| Unknown area / no forced chunks | ⬜ | |
| Corrupt data preservation | ⬜ | |
| Coordinates / Direction regression | ⬜ | |
