# Building Chaos Client for Minecraft 26.4

This directory is an independent Fabric project for **Minecraft Java 26.4**. It is not the root 26.1.2 project and must be built separately.

## Requirements

- Java 25 (JDK)
- Gradle 9.8.0
- Internet access for Gradle to resolve Minecraft, Fabric Loom, Loader, and Fabric API dependencies

## Build

Run these commands from this directory:

```bash
gradle --no-daemon clean build
```

The distributable mod JAR is written to:

```
build/libs/
```

## CI

The repository workflow `.github/workflows/build-264.yml` builds this project on pushes or pull requests that change files under `versions/26.4/`, and uploads the JAR as a workflow artifact.

## Runtime verification

A successful Gradle build confirms compilation and packaging only. Before treating a release as game-tested, launch Minecraft 26.4 with a matching Fabric Loader and Fabric API, then verify startup, keybind registration, Freecam, InvMove, map/HUD rendering, shulker preview/access, and container tracking in a client world and on a multiplayer server.
