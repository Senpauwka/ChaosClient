# Freecam — Minecraft 26.4 runtime test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

## Activation and camera movement
1. Join a normal survival world and press F4. Verify the detached camera activates and the player remains at the original position.
2. Move the camera with WASD, Space and Shift. Verify diagonal movement is normalized.
3. Hold Sprint; verify the faster camera speed. Release Sprint; verify normal speed returns.
4. Rotate the mouse; verify the camera rotates while the player body/head orientation and server position remain anchored.
5. Fly through blocks and return; verify the camera is not collision-bound and the player has not moved.
6. Press F4 again; verify camera returns to the player without teleporting the player to the camera.

## Safety and interaction isolation
1. While active, attempt block mining, block placement, item use, entity attack and entity interaction; verify none reach the server.
2. Verify chat and ordinary GUI opening/closing do not leave the camera detached.
3. Try activation while airborne without creative flight, spectator, riding, in water, in lava, elytra-flying, using an item, or with a screen open; activation must be rejected. Grounded players and players already flying with creative abilities may activate Freecam.
4. Verify no camera entity is spawned into the world or visible to other players.
5. With Freecam active, hold movement, attack, use and module-toggle keys. Verify AutoSprint, AutoJump, AutoTool, AutoShield, TriggerBot, ProjectileAim, WaterWalk, WallCling, MomentumRoll and Scaffold do not modify the anchored player or trigger their actions. Verify Freecam camera controls remain responsive.

## Lifecycle recovery
1. Die while Freecam is active; verify it disables and restores the correct camera.
2. Respawn; verify no stale detached camera remains.
3. Change dimension or world; verify cleanup occurs before old references are reused.
4. Disconnect from a server while active; verify cleanup does not crash when the player/level becomes null.
5. Reconnect and activate again; verify the new camera anchors to the new player instance.
6. Rebind the key in Controls; verify the new key works and F4 is no longer required.

## Regression
- Coordinates, Direction and Minimap continue working while Freecam is inactive.
- F7 minimap toggle and F8 fullscreen map remain functional.
- No Mixin apply errors, packet errors, render exceptions, or stale camera after exit.

| Check | Result | Notes |
|---|---|---|
| F4 activate/deactivate | ⬜ | |
| WASD / vertical / sprint speed | ⬜ | |
| Mouse look routing | ⬜ | |
| Player position remains anchored | ⬜ | |
| Interactions blocked | ⬜ | |
| Invalid activation states rejected | ⬜ | |
| Other modules suspended during Freecam | ⬜ | |
| Death / respawn cleanup | ⬜ | |
| Dimension / world transition cleanup | ⬜ | |
| Disconnect / reconnect cleanup | ⬜ | |
| Key rebinding | ⬜ | |
| Logs clean | ⬜ | |
