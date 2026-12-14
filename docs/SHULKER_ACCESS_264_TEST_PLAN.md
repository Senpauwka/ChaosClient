# Shulker Access — Minecraft 26.4 runtime test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

1. Hold a populated shulker in the main hand and press K; verify the custom 27-slot Shulker Access screen opens.
2. Hold a shulker in the offhand and press K; verify the correct item is selected and its contents display.
3. Open player inventory, hover a shulker in the player's inventory/hotbar, and press K; verify the correct slot is selected.
4. In Survival, verify contents are visible but extraction/insertion is read-only and no client-only packet pretends to authorize a transfer.
5. In Creative, left-click a populated shulker slot; verify the item moves to an empty player inventory slot and the shulker contents update.
6. In Creative, right-click a player inventory/hotbar item; verify it is inserted into an empty shulker slot.
7. Verify nested shulkers and self-insertion are rejected.
8. Test empty/full shulkers, full player inventory, offhand shulker, and a shulker moved/replaced while the screen is open.
9. Close with Escape; verify the previous inventory screen is restored.
10. Inspect logs and server inventory; verify no item duplication/loss after close/reconnect.

| Check | Result | Notes |
|---|---|---|
| K opens from main hand | ⬜ | |
| K opens from offhand | ⬜ | |
| K opens hovered inventory shulker | ⬜ | |
| Survival read-only | ⬜ | |
| Creative extract | ⬜ | |
| Creative insert | ⬜ | |
| Nested/self-insert blocked | ⬜ | |
| Full/empty/stale slot handling | ⬜ | |
| Return screen restoration | ⬜ | |
| No duplication/loss | ⬜ | |
