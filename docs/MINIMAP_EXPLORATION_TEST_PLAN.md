# Persistent explored terrain — runtime test plan

Targets: Minecraft 26.1.2 and 1.19.0. Minecraft 26.4 receives an independent port.

## Explore and restore
1. Enter a new world and open the fullscreen map at zoom 1.
2. Walk across recognizable terrain (plains, forest, water, desert, hills); verify sampled terrain appears.
3. Pan into an already loaded area and back; verify the map remains responsive.
4. Travel far enough that previously visited chunks unload; verify their sampled terrain remains visible rather than turning unknown.
5. Pan into never-loaded and never-visited territory; verify it remains the neutral unknown color.
6. Close the game normally, relaunch, and rejoin the same world/dimension; verify explored samples return.
7. Repeat at zoom 2, 4, and 8. Verify sampling density follows the selected zoom; zoom 1 is the densest.

## Refresh and isolation
1. Modify a block/terrain surface in a loaded area and wait for the next map refresh; verify its stored sample updates.
2. Switch dimensions; verify the other dimension's exploration does not appear.
3. Join a different single-player world or multiplayer server; verify its map is isolated.
4. Return to the original world/dimension; verify its exploration is restored.
5. Verify the map never loads distant chunks to obtain samples.

## Persistence safety and limits
1. Inspect config/chaosclient/map-exploration. Files must be gzip-compressed and contain the expected signature, schema, and world key.
2. Verify saves occur periodically and on world change, module disable, and orderly game shutdown.
3. Use a backup copy to test malformed data, wrong signature, newer schema, and invalid sample counts. The original file must be preserved and never replaced with an empty map.
4. Explore beyond the configured sample cap; memory and file size must remain bounded, and the map must continue to function.
5. Check logs for I/O errors and confirm no noticeable frame hitch during map refresh/save.

| Check | Result | Notes |
|---|---|---|
| Terrain sampled at zoom 1 | ⬜ | |
| Unloaded explored areas retained | ⬜ | |
| Unknown areas stay unknown | ⬜ | |
| Restart persistence | ⬜ | |
| Live refresh from loaded terrain | ⬜ | |
| World/server isolation | ⬜ | |
| Dimension isolation | ⬜ | |
| No forced chunk loading | ⬜ | |
| Corrupt/newer data preserved | ⬜ | |
| Sample cap / performance | ⬜ | |
