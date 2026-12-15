# Container Tracker — Minecraft 26.4 runtime test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

## Build status

The current 26.4 source compiles and packages in multi-version CI run [49444147910](https://github.com/Senpauwka/ChaosClient/actions/runs/49444147910) (build commit `6216e329e76024d08e28ca2ea1fd9f71a99dca9a`). Artifact: `chaos-client-minecraft-26.4`, ID `16834983210`, SHA-256 `7c19c0eaf052154d6936632439f2f9ca29711153117619a4bc63cac372994d25`.

The old BufferSource/ShapeRenderer renderer was replaced with Minecraft 26.4's vanilla Gizmos API. A successful build is not runtime acceptance; complete the checks below in the exact game version.


## Status colors
1. Press F6 to enable/disable the tracker; verify outlines and the HUD summary disappear/return. While disabled, outlines and the HUD summary are hidden but passive history collection and persistence continue, matching the 26.1.2 behavior.
2. Place an ordinary chest and verify green (unopened).
3. Open it through normal interaction; after the matching container screen opens, verify yellow (opened).
4. Place/open an Ender Chest; verify it is always black.
5. Place an unopened shulker; verify purple. Open it; verify blue.
6. Break/replace an opened shulker at the same position; verify red. Repeat with a never-opened shulker; verify white.
7. Verify unknown/unverified history is neutral gray, never falsely labelled unopened.

## Additional vanilla containers

The tracker also recognizes barrels, furnaces, blast furnaces, smokers, dispensers, droppers, hoppers, brewing stands, crafters, and chiseled bookshelves. These use the ordinary-container green (unopened) / yellow (opened) classification.

## Double chests and observed history
1. Create a double chest and open either half; verify both halves become opened/yellow.
2. Open one half after chunk reload; verify the partner is updated only when the partner chunk is loaded.
3. Open a container that is not a chest/shulker; verify no container marker is changed.
4. Attempt to click a container but cancel/fail opening; verify it is not marked opened.
5. Verify pending open confirmation expires and does not leak to a later container.

## World/dimension and chunk safety
1. Explore containers in the Overworld, then Nether/End; verify data is isolated by dimension.
2. Join another server/world; verify its data is isolated.
3. Unload a chunk; known entries in it become gray/unknown.
4. Reload the chunk; verify current block entities are re-observed conservatively.
5. Verify chunk scans do not infer historical opened state from current block entities alone.
6. Switch world/dimension while markers are visible; verify stale outlines disappear immediately.

## Persistence and safety
1. Restart and rejoin the same world/server/dimension; verify saved entries return.
2. Inspect config/chaosclient/container-tracker; verify hashed world key, schema version, and atomic temp-file replacement.
3. Test malformed data, wrong schema, and newer schema using a backup; original files must be preserved and not overwritten.
4. Verify saves occur after changes, periodically, on world switch, module disable, and orderly shutdown.
5. Check logs for packet-thread access, concurrent modification, and rendering errors.

| Check | Result | Notes |
|---|---|---|
| F6 toggle | ⬜ | |
| Chest green/yellow | ⬜ | |
| Ender Chest black | ⬜ | |
| Shulker purple/blue | ⬜ | |
| Replaced shulker red/white | ⬜ | |
| Unknown gray | ⬜ | |
| Double chest pair | ⬜ | |
| Failed open not marked | ⬜ | |
| World/server isolation | ⬜ | |
| Dimension isolation | ⬜ | |
| Chunk unload/reload | ⬜ | |
| Persistence / corrupt schema safety | ⬜ | |
| Stale outline cleanup / logs | ⬜ | |

## Scope and known information limits

- Tracked types: ordinary/trapped chests, Ender Chests, all shulker-box colors, barrels, furnaces, blast furnaces, smokers, dispensers, droppers, hoppers, brewing stands, crafters, and chiseled bookshelves.
- History is local to this client and isolated by world/server and dimension.
- The client cannot infer events that happened while disconnected or while a multiplayer chunk was not observed. Uncertain history must remain gray/unknown.
- Shader-pack interaction and always-on-top marker visibility require separate testing.
