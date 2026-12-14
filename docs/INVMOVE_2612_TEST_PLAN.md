# Inventory movement — Minecraft 26.1.2 runtime test plan

## Build under test

Use the latest successful Chaos Client artifact from the [26.1.2 build workflow](https://github.com/Senpauwka/ChaosClient/actions/workflows/build.yml). Build success alone does not prove runtime behavior.

## Defaults and settings

- Inventory movement is enabled on first launch.
- Sneak mode defaults to OFF.
- Modded container screens default to OFF.
- Background tint removal defaults to OFF.
- Text-field movement guard defaults to ON.
- Settings are stored in `config/chaosclient.properties` and saved immediately.

Open Chaos Client with Right Shift → Movement → Module tuning. Confirm all InvMove settings appear and their values survive a full game restart.

## Runtime checks

1. Open the player inventory and move with W/A/S/D. Confirm movement is smooth and the inventory stays open.
2. While the inventory is open, jump and sprint. Confirm both work.
3. Open a chest, barrel, crafting table, furnace, and shulker screen. Confirm movement works in each.
4. Close the screen while moving. Confirm ordinary movement resumes without stuck keys.
5. Focus the creative inventory search field. Type letters that match movement keys; the player must not move. Remove focus and confirm movement resumes.
6. Open an anvil or another container screen with a text field. Confirm the text-field guard blocks movement while that field is focused.
7. Open chat, pause menu, sign editor, and other non-container screens. Confirm movement is not injected.
8. Test Sneak = OFF. Opening inventory while sneaking must not keep the player crouched through the screen.
9. Test Sneak = MAINTAIN. Open inventory while already sneaking; confirm the sneak state is preserved. A new Shift press while the inventory is open must not be forwarded as a live sneak input.
10. Toggle Modded screens ON and test a modded container screen. With it OFF, movement should remain disabled on that screen.
11. Toggle Hide tint ON/OFF and confirm only container background dimming/blur changes; the inventory and container UI remain visible.
12. Disable InvMove, close/reopen inventory, and confirm movement no longer occurs. Re-enable it and confirm behavior returns.
13. Change every setting, exit the game, relaunch, and verify values persist.
14. Test on a multiplayer server. Confirm no stuck input, inventory desynchronization, or unexpected item movement.

## Safety and compatibility

Inventory movement is client-side input behavior. Multiplayer servers may restrict it or flag it with anti-cheat; it does not grant server-side movement authority. Do not test on a server where the feature is prohibited.

## Acceptance

Mark complete only after:
- 26.1.2 CI build and artifact upload succeed;
- the game launches with no Mixin errors;
- the applicable runtime checks above pass;
- settings survive a full restart;
- existing Freecam, map, and other modules still work.
