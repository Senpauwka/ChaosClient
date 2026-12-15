# Minimap — Minecraft 1.19.0 runtime test plan

## Build under test

Use the `chaos-client-minecraft-1.19.0` artifact from the [verified multi-version build](https://github.com/Senpauwka/ChaosClient/actions/runs/49443479996), commit `f850f839ae773be786d5b8a330809b2138e65b98`. CI compilation does not prove that the map renders correctly in-game.

## Controls

- Right Shift — open Chaos Client menu.
- Menu → `Minimap: ON/OFF` — show or hide the HUD minimap.
- F8 — open/close the fullscreen map.
- Fullscreen map: mouse wheel or `+` / `-` — zoom.
- Fullscreen map: left mouse drag or arrow keys — pan; Home — reset to player.
- Fullscreen map: Insert — add waypoint; Delete / Backspace — remove the nearest waypoint within 64 blocks.
- Insert is used instead of B so adding a waypoint does not also toggle AutoJump.

## Runtime checks

1. Enable Minimap and enter an overworld with several nearby loaded chunks.
2. Confirm a square terrain map appears in the upper-right HUD, with the player marker centered.
3. Confirm water, grass, sand, stone, and other surfaces use recognizable vanilla map colors.
4. Confirm terrain elevation changes produce visible but restrained shading.
5. Walk in each cardinal direction. The map should recenter on the player and update without a large frame hitch.
6. Open the fullscreen map with F8. It must not pause the game; the player should remain safe and stationary while the screen is open.
7. Zoom with the mouse wheel and with plus/minus. Verify the four scales: 1, 2, 4, and 8 blocks per pixel.
8. Pan in all four directions with the arrow keys, then drag the map with the left mouse button. Confirm the player marker moves relative to terrain; press Home to center the map on the player again. Close the map and verify the HUD minimap recenters.
9. Close with F8 and with Escape. Verify the HUD map remains visible while the module is enabled.
10. Disable Minimap from the Chaos Client menu. The HUD map should disappear and F8 should not open the fullscreen map.
11. Re-enable it. The map should recover after its next refresh.
12. Walk to the edge of loaded chunks. Unloaded areas should be neutral/dark, not fabricated terrain; the map must not force-load chunks.
13. Change dimension, disconnect, and reconnect. Verify the map updates to the current world and does not retain the old world's terrain.
14. Press Insert to add a waypoint. Verify it appears on the map and AutoJump does not toggle; press Delete near it to remove it. Restart the game and confirm remaining waypoints persist for that world.

## Current scope and limits

The map samples vanilla block map colors and surface height from already-loaded chunks; it never force-loads distant chunks. It supports four zoom levels, arrow-key and mouse-drag panning, persistent per-world/per-dimension waypoints, and locally saved explored terrain samples. It does not yet include player/entity markers, cave layers, or a full unbounded world atlas. Areas never sampled remain unknown.
