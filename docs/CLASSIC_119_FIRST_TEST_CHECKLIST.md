# Chaos Client Classic — first in-game test checklist

Target: **Minecraft Java 1.19.0 exactly**, Java 17, Fabric Loader 0.14.9, Fabric API 0.58.0+1.19.

Build under test: [GitHub Actions run 49443479996](https://github.com/Senpauwka/ChaosClient/actions/runs/49443479996)  
Source commit: `f850f839ae773be786d5b8a330809b2138e65b98`  
Artifact: `chaos-client-minecraft-1.19.0`  
Artifact SHA-256: `6aac442d0a082c34c878b871645a7991ee238401b9971ab97b52dbe6da8307d1`

CI confirms compilation and packaging. It does **not** confirm runtime behavior. This checklist is for the first real game pass.

## Before launch

- [ ] Create a separate launcher installation for Minecraft 1.19.0 + Fabric + Java 17.
- [ ] Do not change or overwrite existing Minecraft profiles, worlds, or OptiFine installations.
- [ ] Start with plain Fabric; add OptiFine/OptiFabric only after the plain Fabric pass is stable.
- [ ] Back up any test world before using automation modules.
- [ ] Install the JAR from the artifact above into this profile's `mods` folder.

## Startup and interface

- [ ] Game reaches the title screen without a crash.
- [ ] Enter a test world; no mixin errors or repeated exceptions appear in `latest.log`.
- [ ] Right Shift opens and closes the Chaos Client menu.
- [ ] All modules appear in the menu and can be toggled.
- [ ] Restart the game; module settings persist.
- [ ] Open Options → Controls → Key Binds → Chaos Client; every key can be rebound.

## Key controls

| Key | Action |
|---|---|
| Right Shift | Client menu |
| F4 | Freecam |
| F8 | Fullscreen map (Minimap must be enabled) |
| Insert | Add map waypoint while fullscreen map is open |
| Delete / Backspace | Remove nearest waypoint within 64 blocks |
| O | Shulker Access |
| P | Toggle ShulkerPeek |
| F7 | Toggle AutoTool |
| B | Toggle AutoJump |

- [ ] Confirm Insert adds a waypoint and does **not** toggle AutoJump.
- [ ] Confirm Delete removes the nearest waypoint and does not affect other modules.
- [ ] Confirm F4 and F8 do not conflict.

## Maps and container tracker

- [ ] Minimap appears when enabled and disappears when disabled.
- [ ] Map terrain updates while exploring; unloaded chunks are not falsely shown as explored.
- [ ] F8 opens the fullscreen map; zoom, drag, arrow-key panning, and Home reset work.
- [ ] Add a waypoint with Insert; it appears on the map.
- [ ] Close/reopen the map and restart the game; waypoint remains in the same world.
- [ ] Container tracker outlines appear and disappear with its toggle.
- [ ] Test an unopened chest, opened chest, double chest, Ender Chest, shulker, and replaced shulker.
- [ ] Change dimension, disconnect/reconnect, and verify histories do not become falsely certain.

## Freecam

- [ ] On solid ground, F4 activates Freecam.
- [ ] WASD moves the camera; Space / Shift move vertically; mouse rotates it; Sprint increases speed.
- [ ] The player remains at the anchor position.
- [ ] Mining, placing, attacking, and item use are blocked while Freecam is active.
- [ ] F4 restores the player camera without moving the player to the camera position.
- [ ] Test menu open/close, death, respawn, dimension change, disconnect, and reconnect.

## Inventory movement (InvMove-style)

- [ ] Open player inventory and a chest; WASD movement remains responsive.
- [ ] Jump and sprint work while a handled inventory screen is open.
- [ ] Typing in chat, anvil rename, or another text field does not move the player.
- [ ] Shift-clicking and sneak state do not become stuck or trigger unintended slot interactions.
- [ ] Close the screen; movement returns to normal immediately.
- [ ] Settings persist after restart; modded screens remain blocked unless explicitly allowed.

## Shulker features

- [ ] Enable ShulkerPeek; held shulkers show their contents.
- [ ] Hover a shulker in player inventory and a container; preview and item tooltips work.
- [ ] Press O with a shulker in hotbar or main inventory; Shulker Access opens.
- [ ] In Survival, the screen is read-only and clearly explains the restriction.
- [ ] In Creative single-player, test extracting and inserting items, full inventory, full shulker, stack sizes, all 27 slots, and nested/self-shulker rejection.
- [ ] Close and reopen the screen; contents remain correct.

## Other modules — basic smoke pass

- [ ] AutoTool selects a suitable hotbar tool while mining and restores the previous slot.
- [ ] AutoShield raises the shield for an approaching threat and releases it safely.
- [ ] AutoSprint and AutoJump toggle without stuck movement.
- [ ] Coordinates and Direction HUD toggles render correctly.
- [ ] WaterWalk, WallCling, MomentumRoll, and Scaffold activate only in their intended conditions.
- [ ] TriggerBot and ProjectileAim do not activate unexpectedly; verify their settings before testing near other players.
- [ ] ChatMacro sends only the configured next line and does not send unexpectedly.

## Report format

For each failed check, send:
1. Check name / module.
2. What you expected.
3. What actually happened.
4. Whether it happened once or every time.
5. The relevant `latest.log` excerpt or screenshot, if available.

Do not mark a feature runtime-complete based on CI alone. Detailed procedures are in the matching `*_119_TEST_PLAN.md` files in `docs/`.
