# Minimap — Minecraft 26.1.2 runtime test plan

## Build under test

Use the latest successful `chaos-client` artifact from the [Build Chaos Client workflow](https://github.com/Senpauwka/ChaosClient/actions/workflows/build.yml). Do not use the 1.19.0 artifact for this test.

## Controls

- Right Shift — open/close Chaos Client ClickGUI.
- World category → `Minimap` — toggle HUD minimap.
- F8 — open/close fullscreen map.
- Fullscreen map: mouse wheel or `+` / `-` — zoom.
- Arrow keys — pan; Home — reset to player.
- Minimap enabled state is stored in the client preferences file.

## Runtime checks

1. Launch the 26.1.2 Fabric profile and enter a world.
2. Confirm the minimap appears in the upper-right HUD when enabled.
3. Check recognizable terrain colors and surface-height shading.
4. Walk in all cardinal directions and verify the map follows the player without noticeable frame hitches.
5. Open fullscreen map with F8. Confirm the game does not pause.
6. Test all four zoom levels: 1, 2, 4, and 8 blocks per pixel.
7. Pan in all four directions. Confirm the player marker moves relative to terrain; Home resets the view.
8. Close with F8 and Escape. Confirm the HUD minimap recenters.
9. Disable Minimap in ClickGUI. Confirm the HUD map disappears and F8 no longer opens the map.
10. Re-enable it, exit the game, and relaunch. Confirm the enabled state persists.
11. Walk to the edge of loaded chunks. Unknown areas should remain neutral/dark and must not force-load chunks.
12. Change dimension, disconnect, and reconnect. Confirm the map refreshes for the current world.

## Current scope and limits

This is the first 26.1.2 terrain-map prototype. It uses vanilla map colors and a surface heightmap from chunks already loaded by the game. It does not yet include waypoints, player/entity markers, cave layers, or persistent explored-world tiles. Runtime behavior and performance still need in-game validation.
