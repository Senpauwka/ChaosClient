# InvMove-style movement — Minecraft 1.19.0 runtime test plan

Target: **Minecraft 1.19.0**, Java 17, Fabric Loader 0.14.9, Fabric API 0.58.0+1.19.
This plan applies only to the isolated `versions/1.19` project. A pass on 26.1.2 does not count as a pass here.

## Preconditions
- Launch the exact 1.19.0 Fabric profile with Chaos Client.
- Confirm the standalone OptiFine profile still exists and is unchanged.
- For the OptiFine compatibility pass, use a separate Fabric + OptiFabric + matching OptiFine profile.
- Back up `config/chaosclient/settings-1.19.json` before persistence and malformed-file tests.

## Core movement
1. Confirm inventory movement is enabled by default after a clean first launch.
2. Open player inventory; verify forward/back/left/right movement and diagonal input.
3. Verify jump and sprint work while inventory is open.
4. Open a normal chest, ender chest, crafting table, furnace, and other vanilla handled screens; verify movement remains responsive.
5. Verify closing the screen immediately returns control to normal gameplay without a stuck key or residual movement.
6. Verify movement remains disabled when there is no player or world, and on screens that pause the game.
7. Verify unknown/modded screens follow the configured allow/deny policy rather than receiving unrestricted input.

## Input safety
1. Focus a text field (chat, anvil rename, sign editor, search field where present); verify movement is blocked while typing.
2. Type movement letters into a focused field; verify they are not converted into player movement.
3. Press Shift while an inventory is open; verify live Shift is not forwarded into slot interactions.
4. Set sneak mode to OFF; verify the player does not sneak while the screen is open.
5. Set sneak mode to MAINTAIN, reopen the screen while already sneaking, and verify the captured sneak state is maintained.
6. Reopen the screen while not sneaking; verify MAINTAIN does not begin sneaking spontaneously.
7. Toggle sneak while the same screen remains open; verify the initial captured state is not replaced by a live Shift press.

## Configuration and persistence
1. Change enabled state, sneak mode, modded-screen policy, and text-field safety setting.
2. Exit the world and fully close Minecraft; relaunch and verify every value persists.
3. Inspect the JSON and confirm the schema version is present and the file is stored under the version-scoped config path.
4. Test missing keys; defaults must be applied without resetting unrelated settings.
5. Test malformed JSON; the client must recover safely and must not crash during startup.
6. Test an unknown newer schema; do not overwrite or silently destroy settings that cannot be safely interpreted.
7. Confirm writes use a temporary file/atomic move where supported and that the previous valid file survives a failed write.

## Regression and compatibility
1. Test container interaction and slot movement in single-player.
2. Test on a multiplayer server; observe whether server anti-cheat rejects movement. Do not treat client-side input as server authority.
3. Test mounts/vehicles, death/respawn, dimension changes, disconnect, and reconnect.
4. Test with Freecam both disabled and enabled; Freecam must take priority and inventory movement must not leak input into the player.
5. Test the separate OptiFine + OptiFabric profile. Record exact OptiFine build and launcher profile; do not change the user's standalone OptiFine profile.
6. Check latest.log for mixin errors, exceptions, or repeated warnings.

## Result sheet

| Check | Result | Notes |
|---|---|---|
| Default enabled | ⬜ | |
| Vanilla inventory/container screens | ⬜ | |
| Movement + diagonal + jump + sprint | ⬜ | |
| Text-field safety | ⬜ | |
| Shift-click safety / sneak modes | ⬜ | |
| Modded-screen policy | ⬜ | |
| Settings persistence | ⬜ | |
| Malformed/unknown schema recovery | ⬜ | |
| Freecam interaction | ⬜ | |
| Multiplayer / anti-cheat behavior | ⬜ | |
| OptiFine + OptiFabric profile | ⬜ | |
| Logs clean | ⬜ | |

A feature is not marked runtime-complete until all applicable checks have been run in the exact target version. Build success alone is not a pass.
