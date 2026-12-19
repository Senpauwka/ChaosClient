# Chaos Client — standalone OptiFine (Minecraft 1.19.0)

This is a separate build for the regular standalone OptiFine profile. It does not require Fabric, Forge, or OptiFabric.

## Current milestone

- A Java agent attaches through `-javaagent`.
- The agent hooks the Minecraft 1.19.0 keyboard callback.
- Right Shift opens and closes a generated Chaos Client `Screen`.
- Escape uses the normal Minecraft screen close behavior.
- The current screen is an initial ClickGUI shell with the Chaos Client panel and category layout. Functional module controls are the next implementation step.

The build has an automated smoke test that launches a small mapped-client test harness, verifies the Right Shift hook, creates the custom screen, checks its rendered labels/panels, and verifies that Right Shift closes it. This does not replace a real launch test against the user's installed OptiFine build.

## Build and smoke test

Use Java 17 and Gradle 8.10.2 from this directory:

```bash
gradle --no-daemon clean agentSmokeTest
```

Output:

`build/libs/chaos-client-optifine-1.19-0.1.0.jar`

## Attach to standalone OptiFine

Add this to the profile JVM arguments, replacing the path with the actual absolute JAR path:

```
-javaagent:/absolute/path/chaos-client-optifine-1.19-0.1.0.jar
```

Launch the regular standalone OptiFine 1.19.0 profile and press Right Shift in-game. The agent writes `chaosclient-optifine.log` in the game working directory.

Expected log entries:

- `SUCCESS: injected key hook into eeu.a(JIIII)V`
- `Right Shift key event received by Chaos Client bootstrap`
- `Chaos Client custom Screen class generated`
- `Chaos Client screen opened`

Press Right Shift again to close the menu. Escape should also close it.

If the injection line is absent, that exact OptiFine build has a different runtime layout and the version-specific hook must be adapted. The official 1.19.0 mappings identify the keyboard class as `eeu`, the callback as `a(JIIII)V`, MinecraftClient as `eev`, and Screen as `ekj`.
