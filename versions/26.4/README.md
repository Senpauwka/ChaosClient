# Chaos Client — Minecraft 26.4

This is an isolated Fabric project for the exact Minecraft 26.4 stable release.

- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.4
- Fabric Loom 1.19-SNAPSHOT
- Gradle 9.8.0

The current source is only a bootstrap entrypoint. Existing modules are not yet ported or runtime-validated. Do not install this bootstrap as a feature-complete Chaos Client release.

Build workflow: `.github/workflows/build-264.yml`.

See [the porting plan](../../docs/26.4_PORTING_PLAN.md) for the API migration audit and feature order.
