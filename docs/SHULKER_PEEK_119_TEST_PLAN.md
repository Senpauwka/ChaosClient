# ShulkerPeek — Minecraft 1.19.0 runtime test plan

Target: exact Minecraft 1.19.0, Java 17, Fabric.

## Held-item preview
1. Enable ShulkerPeek and hold each shulker color in the main hand.
2. Verify a 27-slot panel appears in the HUD without placing or opening the shulker.
3. Verify the filled count is correct for empty, partially filled, and full shulkers.
4. Verify item icons and stack counts match the NBT contents.
5. Switch away from the shulker or disable the module; verify the panel disappears.

## Inventory hover preview
1. Open player inventory and hover a shulker; verify the contents panel appears near the cursor.
2. Hover a shulker in a chest/container screen; verify the same preview appears.
3. Move the cursor near the right/bottom screen edges; verify the panel flips/clamps and remains fully visible.
4. Hover individual item icons inside the preview; verify their tooltips appear without replacing the underlying screen's normal interaction.
5. Pick up an item on the cursor; verify the preview is suppressed while the cursor stack is non-empty.
6. Move off the shulker; verify the hover panel disappears immediately.
7. Disable ShulkerPeek while a shulker is hovered; verify the panel disappears.

## Data correctness and regression
1. Test empty shulkers with no BlockEntityTag, and populated shulkers with sparse/non-sequential Slot values.
2. Verify all 27 slot positions render in the correct order.
3. Verify the held-item HUD preview does not appear over an open screen.
4. Verify Shulker Access and ShulkerPeek can be used independently.
5. Inspect latest.log for mixin application errors or rendering exceptions.

| Check | Result | Notes |
|---|---|---|
| Held shulker preview | ⬜ | |
| Filled count and slot contents | ⬜ | |
| Hover preview in player inventory | ⬜ | |
| Hover preview in containers | ⬜ | |
| Edge positioning / tooltip | ⬜ | |
| Cursor-stack suppression | ⬜ | |
| Disable/close cleanup | ⬜ | |
| Shulker Access regression | ⬜ | |
| Logs clean | ⬜ | |

The feature is not runtime-complete until this exact-version checklist has been run in-game.
