# Chaos Client — Minecraft 1.19.0

This is the isolated Classic build. It targets Minecraft **1.19.0 exactly** (not 1.19.1 or 1.19.2) and Java 17.

## Supported launch profiles

### 1. Fabric (without OptiFine)

Install Minecraft 1.19.0, Fabric Loader, and a matching Fabric API release. Put the Chaos Client JAR in this profile's `mods` folder.

### 2. Fabric + OptiFabric + OptiFine

This is the OptiFine-compatible route for this Fabric build:

1. Create a **Fabric 1.19.0** profile in Legacy Launcher.
2. Install a Fabric API release compatible with Minecraft 1.19.0.
3. Add **OptiFabric 1.13.8 for Minecraft 1.19** to the profile's `mods` folder.
4. Add an **OptiFine build for Minecraft 1.19.0** (not 1.19.1/1.19.2).
5. Add the Chaos Client JAR to the same `mods` folder.
6. Launch the **Fabric** profile, not the standalone `OptiFine_1.19_...` profile.

OptiFabric is a compatibility layer that runs OptiFine through Fabric; it is not included in this project and does not replace Fabric Loader. Compatibility between OptiFabric, OptiFine, Fabric Loader, and other mods is not guaranteed by a successful Chaos Client build, so the combined profile still requires an in-game check.

**Important:** a standalone OptiFine profile does not load Fabric mods. The Chaos Client 1.19.0 artifact is a Fabric mod, so placing it in a standalone OptiFine profile's `mods` folder will not load it.

## Build

From this directory:

```bash
gradle --no-daemon clean build
```

The distributable remapped mod JAR is written to `build/libs/`.

## Runtime confirmation

After launching the correct Fabric profile, check `logs/latest.log` for:

```
Chaos Client 2.3.2 for Minecraft 1.19.0 initialized
```

Then open **Options → Controls → Key Binds** and look for the **Chaos Client** category. The menu key is **Right Shift** by default. If the startup line or keybind category is missing, the mod was not loaded; do not treat that run as a client runtime test.

This build is maintained separately from the root project and the 26.x versions.
