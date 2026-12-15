# Container tracker — Minecraft 26.1.2 runtime test plan

## Build under test

Use the latest successful 26.1.2 artifact from the [build workflow](https://github.com/Senpauwka/ChaosClient/actions/workflows/build.yml). A successful compile does not prove correct runtime tracking or rendering.

## Expected colors

| Container | Expected outline |
|---|---|
| Ordinary chest / trapped chest | Green before observed open; yellow after opening |
| Ender chest | Black |
| Shulker box | Purple before observed open; blue after opening |
| Shulker broken/replaced while observed | White if never opened; red if previously opened |
| State uncertain after chunk unload/reload | Neutral gray, not a guessed opened/unopened state |

The tracker only records events observed by this client. It cannot know whether another player opened a container before the client first saw it.

## Additional vanilla containers

The tracker also recognizes barrels, furnaces, blast furnaces, smokers, dispensers, droppers, hoppers, brewing stands, crafters, and chiseled bookshelves. These use the ordinary-container green (unopened) / yellow (opened) classification.

## Runtime checks

1. Launch a new world and confirm the ContainerTracker module is ON by default in ClickGUI → World.
2. Place an ordinary chest while its chunk is loaded; because the placement update is observed, confirm a green outline appears. A chest first encountered during chunk loading must instead be gray until opened or observed being placed.
3. Open it, close it, and confirm the outline changes to yellow.
4. Repeat with a trapped chest and Ender chest; Ender chest remains black.
5. Place a double chest. Confirm both halves are marked consistently when either half is opened.
6. Place a shulker box while its chunk is loaded. Confirm purple before opening and blue after opening. A shulker first discovered in a loaded chunk must be gray until its history becomes known.
7. Break an unopened shulker while the chunk remains loaded; confirm the white replacement marker.
8. Open and then break a shulker while the chunk remains loaded; confirm the red replacement marker.
9. Replace an opened chest with a different container type (for example, a barrel). Confirm the new container starts unopened/green because its block ID changed; do not inherit the previous container's opened state. If the transition was not observed, its history must be unknown.
10. Leave the area until the chunk unloads, then return. Confirm uncertain history becomes gray rather than being asserted as opened/unopened or broken/replaced.
11. Open containers on a multiplayer server. Confirm only a successful matching container screen marks the clicked block as opened.
12. Disconnect, reconnect, and confirm the per-world history file reloads without cross-world or cross-dimension contamination.
13. Enter the Nether and End. Confirm each dimension has separate history.
14. Disable the module. Confirm outlines disappear while passive tracking and persistence continue. Re-enable it and confirm current markers return.
15. Toggle the module OFF, exit, relaunch, and confirm the module state persists.
16. Test double chests, chunk borders, rapid break/place at one coordinate, and server lag.
17. Confirm no crashes, Mixin errors, render warnings, or noticeable tick/render performance drops.

## Data location

History is stored in separate JSON files under `config/chaosclient/container-tracker/`, keyed by local save path or server address plus dimension. Files are written through a temporary file and atomic move where supported.

## Acceptance

Mark complete only after:
- 26.1.2 CI build and artifact upload succeed;
- the client launches without Mixin errors;
- outline colors and open-state transitions pass;
- chunk unload/reload stays conservative;
- world/dimension data remains isolated;
- module state and tracker history survive a full restart;
- existing Freecam, InvMove, and minimap behavior remains intact.
