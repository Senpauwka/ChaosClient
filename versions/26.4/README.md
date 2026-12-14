# Chaos Client — Minecraft 26.4

This is an isolated Fabric project for the exact Minecraft 26.4 stable release.

- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.4
- Fabric Loom 1.19-SNAPSHOT
- Gradle 9.8.0

The isolated module core, schema-versioned module-state configuration, RU/EN translations, and key mappings are ported. Coordinates and Direction HUD modules are implemented. The minimap/fullscreen map is now ported with F7/F8 controls, persistent world waypoints, and local explored-terrain storage. This remains an early feature subset: ClickGUI, Freecam, container tracker, InvMove, shulker tools, remaining modules, and runtime validation are not complete. Do not install this bootstrap as a feature-complete Chaos Client release.

Build workflow: `.github/workflows/build-264.yml`.

See [the porting plan](../../docs/26.4_PORTING_PLAN.md) for the API migration audit and feature order.
