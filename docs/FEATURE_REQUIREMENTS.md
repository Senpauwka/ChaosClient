# Feature requirements — Freecam, InvMove-style movement, and persistent settings

This document records accepted product requirements. It is a specification, not a claim that every feature is already implemented.

## 1. Freecam — release gate for every target

Freecam must be implemented and validated independently for Minecraft 1.19.0, 26.1.2, and 26.4. No version inherits a pass result from another.

### Required behavior
- Camera movement is independent of the player's movement input while active.
- Camera movement and look controls are responsive and configurable.
- Enabling/disabling does not teleport the player or overwrite legitimate player state.
- On exit, restore the original camera entity, perspective, input state, and player control.
- Handle death, respawn, dimension changes, disconnect, world unload, screen changes, and unexpected exceptions without leaving the camera detached.
- No persistent invisible player movement, duplicate entities, stuck keys, or frozen controls after exit.
- Clear visual indication that Freecam is active.
- Explicitly document single-player and multiplayer limitations. Client-side Freecam must not be represented as server-authoritative movement or a way to bypass server rules.

### Test matrix (each supported Minecraft target)
1. Toggle on/off repeatedly, including rapid toggles.
2. Move in all six directions; test diagonal movement and sprint/slow movement if supported.
3. Look around at yaw/pitch limits; test mouse sensitivity and key rebinding.
4. Open/close inventory and pause screens while active.
5. Die/respawn, change dimension, disconnect/reconnect, and unload/reload world while active.
6. Exit while moving and verify the player remains at the correct server-authoritative position.
7. Test with OptiFine/OptiFabric on the 1.19.0 profile.
8. Verify no crash, stuck input, camera lock, duplicate entity, or player position corruption in logs and gameplay.

A target is marked complete only after build success plus the full applicable runtime matrix. “100%” is the reliability target; absolute bug-free operation cannot be guaranteed in advance.

## 2. InvMove-style inventory movement — always enabled by default

Reference project: [InvMove](https://github.com/PieKing1215/InvMove), by PieKing1215. It is a client-side mod that allows walking, strafing, jumping and sprinting while inventory/screens are open, with optional per-screen background tint behavior. It also distinguishes recognized and unrecognized screens, supports a text-field safety rule, and limits which keybinds are forwarded.

### Chaos Client implementation requirements
- Implement the behavior as a native Chaos Client feature, not as a required second mod.
- Default state: enabled automatically on every launch; no repeated manual activation.
- Preserve the ability to configure it in Chaos Client settings, including a deliberate opt-out.
- Allow movement in ordinary inventory/container screens; allow jumping by default.
- Keep movement disabled when a text/search/anvil input field has focus, to prevent typing from triggering movement.
- Do not force movement in screens that pause the game, during missing player/world state, or in screens explicitly classified as unsafe.
- Keep allowed key handling narrow: forward vanilla movement/sprint/jump/sneak keys only; do not indiscriminately replay every keybind.
- Sneak policy is configurable: OFF by default to avoid Shift-click side effects, or MAINTAIN to preserve the player's sneak state captured when the screen opens. Never forward a live Shift press into inventory interactions.
- Per-screen policy: known vanilla screens first, then safe fallback for unknown/modded screens; persist user overrides.
- Optional background tint handling is a separate setting from movement, with a conservative default and per-screen support.
- Test chest/container interaction, crafting, player inventory, creative inventory, chat, signs, anvils/search fields, pause menus, modded screens, mounts, toggle-sneak, and multiplayer.
- Show a clear warning in documentation: client-side inventory movement may trigger server anti-cheat. It does not grant server-side movement authority.

### Licensing / implementation boundary
InvMove is licensed LGPL-3.0-only. Study its public behavior and architecture as a reference. Do not copy or bundle its source/binary into Chaos Client casually. A clean-room implementation of the described behavior is preferred; if any InvMove code is reused or modified, first comply with LGPL-3.0 obligations (license notices, source availability and relinking/modification requirements as applicable) and document the provenance. Do not imply endorsement by the InvMove author.

## 3. Persistent settings — all targets

- Settings must survive game exit, crash-safe normal shutdown, and relaunch.
- Save changes immediately when a user changes a toggle/value; also flush on orderly shutdown.
- Load saved values before modules/HUD/keybind behavior begins.
- Persist module enabled states, keybind overrides, GUI preferences, feature options, and per-screen InvMove policies.
- Use version-scoped config paths and a schema version. Unknown keys must be ignored safely; missing keys use defaults; malformed files must not crash the game.
- Preserve existing user settings when updating the client. Never silently reset all preferences on a feature update.
- Each target uses a compatible adapter but shares the same logical setting names/defaults wherever possible.

## 4. Container tracker — observed history, not guessed server history

### Required behavior
- Track ordinary/trapped chests, Ender Chests, and all shulker-box colors as separate container types.
- Render a compact outline with the agreed colors: unopened chest green, opened chest yellow, Ender Chest black, unopened shulker purple, opened shulker blue, replaced previously-opened shulker red, replaced never-opened shulker white.
- Treat a newly discovered container with no reliable local history as UNKNOWN (neutral grey), never as confirmed unopened.
- Record an opening only after the client receives an open-screen response following an interaction with that container.
- Record shulker destruction/replacement only from observed block-state transitions. A replacement at the same position is not the same container.
- Persist history separately by world/server and dimension; use atomic file replacement and schema versioning.
- When a multiplayer chunk unloads, mark its unobserved history uncertain. On reload, do not claim that a same-position container remained unchanged if the client missed updates.
- Track both halves of a double chest as opened when the combined chest screen opens.
- Keep Ender Chests black regardless of their open history.

### Information limits
A client cannot recover historical events that happened while it was disconnected or outside the server's tracking/synchronization range. The tracker must communicate uncertainty rather than inventing a container's past. A shulker replaced while its chunk was not observed cannot be confidently classified as red or white.

### Runtime acceptance
1. Place/open/close an ordinary chest and verify green → yellow.
2. Open one half of a double chest and verify both halves become yellow.
3. Verify Ender Chest remains black.
4. Place/open shulker boxes of different colors and verify purple → blue.
5. Break and replace an opened shulker at the same position; verify red.
6. Break and replace an observed unopened shulker; verify white.
7. Repeat with chunk unload/reload, reconnect, dimension change, and full game restart; verify unknown cases remain neutral.
8. Verify outlines disappear when the module is disabled and do not render stale positions.

## 5. Minimap and fullscreen world map

### Required behavior
- Render a compact HUD minimap and provide a fullscreen map view.
- Use vanilla block map colors and terrain height shading as the initial surface renderer.
- Keep north-up orientation and rotate the player marker to match the player's heading.
- Support zoom levels of 1, 2, 4, and 8 blocks per pixel.
- Fullscreen map supports keyboard panning and reset-to-player; closing the screen recenters the HUD minimap.
- Sample only chunks already loaded by the game. Never force-load distant chunks for map rendering.
- Mark unavailable/unloaded areas as unknown rather than inventing terrain.
- Throttle texture refreshes and cache loaded-chunk checks to avoid per-frame world scans.
- Do not pause single-player while the map is open.
- Persist user waypoints by world/server and dimension, with atomic writes and schema validation. B adds a waypoint at the player's current block; Delete removes the nearest waypoint within 64 blocks. Waypoints render in both minimap and fullscreen map.
- Persist explored terrain samples locally by world/server and dimension. Samples include surface height and map color, are restored for unloaded areas, and are refreshed from loaded chunks only. Data is gzip-compressed, schema-versioned, atomically replaced, and capped at 262,144 sampled block columns per world/dimension. Sampling density follows the active map zoom; zoom 1 gives the densest exploration record.
- Future extensions: entity/player markers, cave layers, and richer map navigation/editing.

### Runtime acceptance
1. Confirm minimap appears and can be disabled/re-enabled from the client menu.
2. Check recognizable terrain colors and height shading across plains, forests, water, deserts, and mountains.
3. Walk in all cardinal directions and verify map recentering.
4. Open fullscreen map with F8; verify it does not pause the game.
5. Test all zoom levels with scroll and plus/minus.
6. Pan with arrow keys, verify the player marker shifts correctly, and reset with Home.
7. Close with F8 and Escape; verify the HUD minimap recenters.
8. Verify unloaded chunks remain unknown and are not force-loaded.
9. Switch dimensions, disconnect, and reconnect; verify no stale map is displayed after refresh.
10. Verify no noticeable frame hitch or sustained performance loss during map refresh.

## 6. Acceptance policy
A feature is not complete because it compiles. Completion requires:
1. target-specific CI build;
2. launch in the exact target Minecraft version;
3. behavior tests above;
4. settings persistence test across a full game restart;
5. regression test that existing modules and UI still work.


## Shulker interaction features

### ShulkerPeek
- Show all 27 contents of a held shulker without placing/opening it.
- Show a hover preview when the cursor is over a shulker in player inventory or a handled container screen.
- Render correct slot indices from the target version's item data format; handle empty shulkers without a crash.
- Suppress hover preview while the cursor is carrying an item.
- Clamp the preview panel to screen bounds and preserve normal inventory interaction.
- Module disable, cursor movement, and screen close must remove the preview immediately.

### Shulker Access
- Open a dedicated 27-slot contents/inventory view from a shulker item.
- Survival mode is read-only unless explicit server-side support exists; never pretend a client-only packet can authorize survival transfers.
- Creative transfers must preserve item counts and stack data, map player inventory slots correctly, and reject self-insertion and nested shulkers.
- Handle full containers, full player inventory, stale/moved shulker items, and world disconnect safely.
- Keep the 1.19 NBT implementation and 26.1.2 data-component implementation separate.
- Validate each target independently with its own ShulkerPeek and Shulker Access runtime checklists.
