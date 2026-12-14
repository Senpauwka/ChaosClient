# Chaos Client — Minecraft 26.4

Isolated Fabric project for the exact Minecraft 26.4 stable release.

## Toolchain

- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.4
- Fabric Loom 1.19-SNAPSHOT
- Gradle 9.8.0

## Ported feature foundation

- Module manager with categories and persistent schema-versioned configuration.
- RU/EN language resources and configurable key mappings.
- Coordinates HUD (N) and Direction HUD (M).
- Minimap toggle (F7), fullscreen map (F8), persistent explored terrain, and world/dimension-scoped waypoints.
- Detached Freecam (F4), movement/packet isolation, and blocked interactions.
- InvMove (I), enabled by default, with text-field guard (Y), modded handled-screen option (V), sneak mode (U), and background tint option (L).
- Shulker Access (O), opened from a held or hovered inventory shulker. Survival is read-only; Creative supports local creative-slot transfers.
- ShulkerPeek (P), with held-item HUD preview and inventory/container hover preview.

The combined 26.4 build passed CI in run 49382222097 and uploaded artifact 16803199451. This verifies compilation and artifact creation, not in-game behavior. Exact-version runtime tests are still required before release.

## Not yet ported

ClickGUI, Container Tracker, remaining Combat/Movement/Player/World modules, the full trolling/morph feature line, and offline Seed Analysis.

## Runtime test plans

- [Coordinates and Direction](../../docs/COORDINATES_DIRECTION_264_TEST_PLAN.md)
- [Minimap, fullscreen map, waypoints and exploration](../../docs/MINIMAP_264_TEST_PLAN.md)
- [Freecam](../../docs/FREECAM_264_TEST_PLAN.md)
- [InvMove](../../docs/INVMOVE_264_TEST_PLAN.md)
- [Shulker Access](../../docs/SHULKER_ACCESS_264_TEST_PLAN.md)
- [ShulkerPeek](../../docs/SHULKER_PEEK_264_TEST_PLAN.md)

Build workflow: `.github/workflows/build-264.yml`.

See [the porting plan](../../docs/26.4_PORTING_PLAN.md) for API migration risks, remaining work, and release gates.
