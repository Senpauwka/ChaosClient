# Chaos Client — standalone OptiFine bootstrap (Minecraft 1.19.0)

Separate path for a standalone OptiFine profile: no Fabric, Forge, or OptiFabric.

## First milestone
A Java agent is attached through `-javaagent`. It instruments the Minecraft 1.19.0 keyboard handler and writes Right Shift events to `chaosclient-optifine.log`. This is a bootstrap test only; the in-game ClickGUI and modules are not yet ported.

## Build
Use Java 17 and Gradle from this directory: `gradle clean jar`.
Output: `build/libs/chaos-client-optifine-1.19-0.1.0.jar`.

## Attach to standalone OptiFine
Add to the profile JVM arguments (replace with the actual absolute JAR path):
```
-javaagent:/absolute/path/chaos-client-optifine-1.19-0.1.0.jar
```
Launch the regular standalone OptiFine 1.19.0 profile. After the title screen appears, press Right Shift once and inspect `chaosclient-optifine.log` in the game directory.

Success requires both lines:
- `SUCCESS: injected key hook into eeu.a(JIIII)V`
- `Right Shift key event received by Chaos Client bootstrap`

If the injection line is absent, that exact OptiFine build has a different runtime layout and the transformer must be adapted. This hook is version-specific.

For Minecraft 1.19.0, official mappings identify the keyboard class as `eeu` and callback as `a(JIIII)V`. Later versions need separate mapping-specific hooks.
