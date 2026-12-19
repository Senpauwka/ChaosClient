# Minecraft 1.19.0 — runtime acceptance checklist

Run this checklist on a clean Minecraft **1.19.0 + Fabric** profile first. Repeat it on the combined **Fabric + OptiFabric + OptiFine** profile after the Fabric-only pass succeeds.

## Loader and startup

- [ ] The launcher profile is Fabric 1.19.0 (not standalone OptiFine).
- [ ] `latest.log` contains `Chaos Client 2.3.2 for Minecraft 1.19.0 initialized`.
- [ ] Options → Controls contains the Chaos Client keybind category.
- [ ] Right Shift opens and closes the ClickGUI.
- [ ] No missing dependency, mixin, or class-loading errors appear in the log.

## Core client

- [ ] ClickGUI renders and can be closed with Escape.
- [ ] Module toggles work and persist after relaunch.
- [ ] Russian and English UI text render without missing translation keys.
- [ ] Theme and module settings remain usable at the current GUI scale.

## Navigation and world UI

- [ ] Minimap appears and only samples already-loaded chunks.
- [ ] Fullscreen map opens with F8, zooms, pans, and closes.
- [ ] Insert adds a waypoint; Delete removes the nearest eligible waypoint.
- [ ] Waypoints and explored map data remain separated by world/server and dimension.
- [ ] Coordinates and direction HUD can be toggled.

## High-risk modules

- [ ] Freecam enters/exits safely; disconnecting while active restores normal state.
- [ ] Container Tracker records only client-observed containers and does not force-load chunks.
- [ ] InvMove/handled-screen behavior does not interfere with text fields or normal inventory actions.
- [ ] Movement/combat modules can be toggled off immediately and do not leave stuck input.

## OptiFabric compatibility pass

- [ ] The same startup line and keybind category appear with OptiFabric + matching OptiFine installed.
- [ ] ClickGUI and map render without OptiFine-related rendering errors.
- [ ] Freecam and HUD rendering do not produce mixin conflicts.
- [ ] No new crash or repeated exception appears in `latest.log`.

A CI build only proves compilation and packaging. Mark runtime acceptance complete only after these checks are actually performed in-game.
