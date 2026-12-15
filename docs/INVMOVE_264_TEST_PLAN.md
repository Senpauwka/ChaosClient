# InvMove — Minecraft 26.4 runtime test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

## Core movement
1. Join a world and open player inventory; verify WASD movement continues.
2. Open a chest, crafting table, furnace, anvil, and other vanilla handled screens; verify movement continues.
3. Verify diagonal movement is normalized and jump/sprint behave normally.
4. Verify movement stops when the inventory/container screen closes.
5. Verify pause screens and unrelated screens do not enable movement.

## Safety and settings
1. Focus a text field in a supported screen; verify movement is suppressed while typing.
2. Toggle text-field guard with Y; verify configured behavior and persistence.
3. Toggle modded-screen support with V; verify vanilla handled screens always work and supported third-party handled screens only work when enabled.
4. Cycle sneak mode with B between OFF and MAINTAIN; verify Shift behavior matches the selected mode.
5. Toggle background tint with T; verify only the container background is affected and item slots/tooltips remain legible.
6. Toggle the module with I; verify movement can be disabled and re-enabled.
7. Restart the game and verify module state and all settings persist in config/chaosclient/26.4.properties.

## Interaction and regression
- Shift-click, drag, split-stack, number-key swaps, and cursor item movement remain normal.
- Typing in chat, signs, anvil names, search boxes, and book fields must not cause accidental movement.
- Freecam F4, Minimap F7/F8, Coordinates N, and Direction M remain independent.
- Malformed/newer config must not be overwritten.

| Check | Result | Notes |
|---|---|---|
| Inventory movement | ⬜ | |
| Vanilla container screens | ⬜ | |
| Normalized diagonal / jump / sprint | ⬜ | |
| Text-field guard | ⬜ | |
| Modded-screen option | ⬜ | |
| Sneak OFF / MAINTAIN | ⬜ | |
| Background tint | ⬜ | |
| Module toggle / config persistence | ⬜ | |
| Shift-click / drag / swap regression | ⬜ | |
| Other module keybind regression | ⬜ | |
