# Chaos Client Current — first in-game test checklist

Target: **Minecraft Java 26.4 exactly**, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

Build under test: [GitHub Actions run 49444147910](https://github.com/Senpauwka/ChaosClient/actions/runs/49444147910)  
Build commit: `6216e329e76024d08e28ca2ea1fd9f71a99dca9a`  
Artifact: `chaos-client-minecraft-26.4`, ID `16834983210`  
Artifact SHA-256: `7c19c0eaf052154d6936632439f2f9ca29711153117619a4bc63cac372994d25`

CI confirms compilation and packaging, not runtime behavior. Test in a separate 26.4 Fabric installation and keep other profiles/worlds untouched.

## Startup and interface

- [ ] Launch exact Minecraft 26.4 with Java 25 and the pinned Fabric dependencies.
- [ ] Reach the title screen without a crash; inspect `latest.log` for Mixin errors.
- [ ] Right Shift opens/closes ClickGUI.
- [ ] All 18 modules appear in their categories and can be toggled.
- [ ] Settings persist after restart.
- [ ] RU/EN language and RED/PURPLE/BLUE themes change correctly.
- [ ] The Module Settings button appears only in the Movement category.

## Default controls

| Key | Action |
|---|---|
| Right Shift | ClickGUI |
| F4 | Freecam |
| F6 | Container Tracker |
| F7 | Minimap toggle |
| F8 | Fullscreen map |
| Insert | Add waypoint while map is open |
| Delete / Backspace | Remove nearest waypoint within 64 blocks |
| I | InvMove toggle |
| B | InvMove sneak mode |
| V | Allow modded inventory screens |
| Y | Text-field guard |
| T | Hide inventory background tint |
| O | Shulker Access |
| P | ShulkerPeek |
| N / M | Coordinates / Direction |
| U | WaterWalk |
| R | Momentum Roll |
| H | ChatMacro |
| L | Scaffold |

- [ ] Confirm Insert adds a waypoint and does not change InvMove sneak mode.
- [ ] Confirm all default keys are independent and can be rebound in Controls.

## Maps and tracker

- [ ] Minimap appears in the HUD; F7 hides/shows it.
- [ ] F8 opens the fullscreen map without pausing the game.
- [ ] Zoom, drag, arrow panning, Home reset, waypoint add/remove all work.
- [ ] Waypoints and explored terrain persist for the correct world/server and dimension.
- [ ] Unloaded, never-explored areas remain unknown; no distant chunks are force-loaded.
- [ ] Container Tracker outlines and HUD summary toggle with F6.
- [ ] Test chests, double chests, Ender Chests, shulkers, replaced shulkers, barrels, furnaces, dispensers, droppers, hoppers, brewing stands, crafters, and chiseled bookshelves.
- [ ] Failed/cancelled container opens are not marked as opened; uncertain history stays gray.

## Freecam and InvMove

- [ ] F4 activates detached camera; WASD, vertical movement, sprint speed, and mouse look work.
- [ ] Player stays at the anchor position; mining, placing, item use, and attacks are blocked.
- [ ] F4 restores the player camera; test death, respawn, dimension changes, disconnect, and reconnect.
- [ ] InvMove works in vanilla handled screens, with normalized diagonal movement and jump/sprint.
- [ ] Text fields block movement when the guard is enabled.
- [ ] Sneak OFF/MAINTAIN, modded-screen policy, and background tint settings work and persist.
- [ ] Shift-click, drag, split stacks, number-key swaps, and cursor item interactions remain normal.

## Shulker features

- [ ] P toggles held-item and inventory-hover ShulkerPeek previews.
- [ ] O opens Shulker Access from main hand, offhand, or a hovered player-inventory shulker.
- [ ] Survival is read-only and clearly explains the restriction.
- [ ] Creative transfers preserve item counts and NBT; test all 27 slots, full inventory, full shulker, and nested/self-shulker rejection.
- [ ] Close/reopen the screen; contents remain correct.

## Other modules — smoke pass

- [ ] AutoSprint and AutoJump behave only under their intended movement conditions.
- [ ] AutoTool chooses the appropriate mining tool and restores the previous slot.
- [ ] AutoShield respects physical use input and releases automatically when danger passes.
- [ ] WaterWalk, WallCling, MomentumRoll, and Scaffold behave predictably and do not leave stuck movement.
- [ ] ProjectileAim and TriggerBot do not activate unexpectedly; verify settings before testing around other players.
- [ ] ChatMacro sends only the configured next line.

## Report format

For each failure, send the module/check name, expected behavior, actual behavior, repeatability, and any relevant `latest.log` excerpt or screenshot.

Detailed procedures are in `docs/*_264_TEST_PLAN.md`. A successful build is not a runtime pass.
