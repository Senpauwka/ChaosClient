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

## 4. Acceptance policy
A feature is not complete because it compiles. Completion requires:
1. target-specific CI build;
2. launch in the exact target Minecraft version;
3. behavior tests above;
4. settings persistence test across a full game restart;
5. regression test that existing modules and UI still work.
