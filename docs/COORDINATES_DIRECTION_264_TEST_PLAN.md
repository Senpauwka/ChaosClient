# Coordinates and Direction — Minecraft 26.4 test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

1. Launch the client and confirm the mod initializes without errors.
2. Press N; verify the XYZ HUD line appears and updates while walking, jumping, and changing Y level.
3. Press N again; verify the line disappears.
4. Press M; verify cardinal direction appears.
5. Rotate through the four cardinal directions and diagonal boundaries; verify direction labels change at the expected yaw thresholds.
6. Press M again; verify the line disappears.
7. Change both toggles, exit the world and game, relaunch, and verify enabled states persist.
8. Inspect config/chaosclient/26.4.properties: schema must be 1 and module values must match the saved states.
9. Test missing config, malformed config, and a newer schema in a backup copy; defaults must remain usable and unknown/newer data must not be overwritten.
10. Switch dimensions and servers; HUD modules must continue to function without retaining world references.

| Check | Result | Notes |
|---|---|---|
| Client startup | ⬜ | |
| Coordinates toggle and live update | ⬜ | |
| Direction toggle and yaw thresholds | ⬜ | |
| Config persistence | ⬜ | |
| Malformed/newer config safety | ⬜ | |
| World/dimension transitions | ⬜ | |
