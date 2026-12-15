# Container tracker — Minecraft 1.19.0 runtime test plan

## Build under test

Use the `chaos-client-minecraft-1.19.0` artifact from the [verified multi-version build](https://github.com/Senpauwka/ChaosClient/actions/runs/49443479996), commit `f850f839ae773be786d5b8a330809b2138e65b98`. Do not use an older artifact when testing fixes listed in this document.

Compilation and artifact upload do not prove runtime behavior.

## Environment

- Minecraft **1.19.0** exactly.
- Java 17 and the project's pinned Fabric Loader / Fabric API.
- First test without OptiFine; test the separate Fabric + OptiFabric + OptiFine profile only after the vanilla Fabric profile is stable.
- Keep existing launcher profiles untouched.

## Controls

- Right Shift — open/close Chaos Client menu.
- Menu → `Containers: ON/OFF` — show or hide outlines.
- Tracker records observations even when its outline display is disabled, so history can continue to accumulate.

## Visual classification

| Container state | Expected outline |
|---|---|
| Newly placed / observed unopened chest | Green |
| Opened chest | Yellow |
| Ender Chest | Black |
| Newly placed / observed unopened shulker | Purple |
| Opened shulker | Blue |
| Replaced shulker whose predecessor was opened | Red |
| Replaced shulker whose predecessor was observed unopened | White |
| Unknown or untrusted history | Neutral grey |

A container first discovered in an already-generated chunk is **unknown**, not confirmed unopened. This is intentional: the client cannot infer what happened before it began observing that container.

## Additional vanilla containers

The tracker also recognizes barrels, furnaces, blast furnaces, smokers, dispensers, droppers, hoppers, and brewing stands. They use the ordinary-container green (unopened) / yellow (opened) classification. Chiseled bookshelves are not part of the 1.19.0 target.

## Runtime checks

1. Place an ordinary chest while tracking is active. Confirm green.
2. Open it and wait for the chest UI. Confirm yellow. Close and reopen it; yellow must persist.
3. Build a double chest. Open either half; both outlines should become yellow.
4. Place and open an Ender Chest. It must remain black.
5. Place a shulker box. Confirm purple; open it and confirm blue.
6. Break that opened shulker and place another shulker at the same position. Confirm red.
7. Place a fresh shulker, do not open it, break it, and place another at the same position. Confirm white.
8. Repeat step 6 with a different shulker color. The replacement lineage must remain red.
9. Disable the module. Outlines should disappear. Re-enable it; known states should return.
10. Exit and relaunch the game in the same single-player world. Confirm recorded states persist.
11. Switch dimensions and return. Confirm the histories do not mix between dimensions.
12. On a multiplayer server, walk far enough for a chunk to unload, then return. Any container whose history could have changed while unobserved must become unknown rather than retaining a false certainty.
13. Disconnect and reconnect. Verify the same conservative uncertainty behavior and confirm no crash or stale outline.
14. Test the same sequence with OptiFine/OptiFabric only in a separate profile.

## Information limits

The client cannot reconstruct events that happened while disconnected or while a multiplayer chunk was outside its tracking range. If a shulker was broken and replaced while unobserved, the tracker must not claim red or white; it should show unknown. This is a deliberate accuracy rule, not a missing feature.
