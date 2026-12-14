# Shulker Access — Minecraft 1.19.0 runtime test plan

Target: exact Minecraft 1.19.0, Java 17, Fabric. The 1.19 screen is a version-specific NBT implementation of the existing 26.1.2 Shulker Access behavior.

## Opening and navigation
1. Place a shulker box item in the hotbar and press O; verify the Shulker Access screen opens.
2. Place a shulker in the main inventory and press O; verify it is found and opened.
3. Open player inventory, place a shulker in it, press O; verify Shulker Access opens and closing returns to the previous inventory screen.
4. Verify O is Shulker Access and AutoTool's default key is F7; both must be rebindable in Controls.
5. Press O with no shulker in inventory; verify no crash and no unrelated screen change.

## Read-only behavior
1. In Survival, inspect a shulker's contents.
2. Left-click a content slot and right-click a player inventory slot; verify the screen reports read-only and no local item transfer is performed.
3. Confirm the UI explains that transfers require Creative or server-side support.

## Creative transfers
1. In Creative, extract one item from the shulker with left-click; verify it moves into an empty player inventory slot and disappears from the shulker.
2. Insert an item with right-click on a player inventory/hotbar slot; verify it moves into the first empty shulker slot.
3. Verify item counts and stack sizes are preserved.
4. Verify no item is lost when the player inventory is full.
5. Verify a full shulker rejects insertion without consuming the source item.
6. Verify a shulker cannot be inserted into itself and nested shulkers are rejected.
7. Verify all 27 slots, including the last row, map to the correct slot.
8. Close/reopen the screen and verify the NBT-backed contents remain correct.
9. In a local Creative world, verify the server accepts the creative slot updates. On multiplayer, behavior depends on server permissions and may be rejected.

## Safety and regression
1. Disconnect or leave the world while the screen is open; verify no crash or stuck screen.
2. Test with all shulker colors and with empty/partially/full containers.
3. Verify ShulkerPeek still works independently and does not interfere with Shulker Access.
4. Verify the screen does not pause the game.
5. Inspect latest.log for exceptions and packet errors.

| Check | Result | Notes |
|---|---|---|
| O opens Shulker Access | ⬜ | |
| O / F7 keybinds do not conflict | ⬜ | |
| Survival is read-only | ⬜ | |
| Creative extract | ⬜ | |
| Creative insert | ⬜ | |
| Full inventory / full container handling | ⬜ | |
| Nested/self insertion blocked | ⬜ | |
| NBT persists after reopen | ⬜ | |
| ShulkerPeek regression | ⬜ | |
| Multiplayer permissions / server response | ⬜ | |
| Logs clean | ⬜ | |
