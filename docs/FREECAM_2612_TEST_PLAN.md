# Freecam — Minecraft 26.1.2 runtime test plan

## Build under test

Use the latest successful `chaos-client-<commit>` artifact from the [Build Chaos Client workflow](https://github.com/Senpauwka/ChaosClient/actions/workflows/build.yml). This is separate from the 1.19.0 artifact.

## Controls

- F4 — toggle Freecam (rebindable in Settings → Controls → Key Binds → Chaos Client).
- WASD — horizontal camera movement.
- Space / Shift — vertical movement.
- Sprint key — faster camera movement.
- Mouse — camera look.

## Runtime checks

1. Launch the exact Minecraft 26.1.2 Fabric profile and enter a safe, flat area.
2. Enable Freecam with F4. Confirm the camera detaches while the player remains at the starting position.
3. Look in all directions. Confirm mouse movement rotates the detached camera, not the player.
4. Test W/A/S/D, Space, Shift, diagonal movement, and sprint acceleration.
5. Fly through blocks and terrain. The camera should not collide or move the player.
6. Try mining, placing blocks, using items, attacking, and interacting with entities while active. None should reach the world.
7. Disable with F4. Confirm the view returns to the player at the original server-side position; no teleport to the camera position.
8. Open and close an inventory or ClickGUI while Freecam is active. Camera movement should pause while a screen is open and resume after closing it.
9. Verify other Chaos Client modules do not run while Freecam is active.
10. Attempt activation while airborne without creative flight, in water, riding a vehicle, fall-flying, using an item, spectator mode, or with another screen open. Activation should be rejected safely. Grounded players and players already flying with creative abilities may activate Freecam.
11. Test death, respawn, dimension change, disconnect, and reconnect. The camera must return to the player/default view without a crash or stale detached camera.
12. Repeat on a multiplayer server and inspect server-side player position. Client-side Freecam must not move the server-side player.

## Safety and verification limits

The implementation suppresses local player movement and movement packets and blocks world interactions while active. CI only confirms compilation and artifact creation. Mouse routing, packet suppression, camera reset, and multiplayer behavior must be validated in the actual game. Server anti-cheat behavior is server-dependent; do not assume every server permits client-side Freecam.
