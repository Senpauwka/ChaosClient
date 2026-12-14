# Chaos Client — Minecraft 1.19.0

This is the isolated Classic build. It targets Minecraft **1.19.0** (not 1.19.1 or 1.19.2), Java 17, Fabric Loader, and Fabric API.

## Build

From this directory:

```bash
gradle --no-daemon clean build
```

The distributable mod JAR is written to `build/libs/`.

## Runtime

Install Minecraft Java Edition 1.19.0 with Java 17, Fabric Loader, and a matching Fabric API release. Copy the built Chaos Client JAR into the instance's `mods` folder.

This build is maintained separately from the root project and the 26.x versions.
