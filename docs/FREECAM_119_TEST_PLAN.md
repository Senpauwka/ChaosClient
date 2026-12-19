# Freecam — Minecraft 1.19.0 runtime test plan

## Build under test

- Branch: `work/multiversion-foundation`
- GitHub Actions run: [49444147910](https://github.com/Senpauwka/ChaosClient/actions/runs/49444147910)
- Artifact: `chaos-client-minecraft-1.19.0`
- Build commit: `6216e329e76024d08e28ca2ea1fd9f71a99dca9a`
- Artifact SHA-256: `1dfd668fb981388c825bdbfd9cab56dc5a6f5d19b2681d27530a85f459f2d077`

Compilation and artifact upload succeeded. This does not yet prove runtime behavior.

## Environment

Use Minecraft **1.19.0**, not 1.19.1 or 1.19.2.

The legacy branch is built for Fabric Loader 0.14.9, Fabric API 0.58.0+1.19, and Java 17. If testing with OptiFine, use a separate Fabric + OptiFabric profile and keep the existing OptiFine-only profile intact. Do not combine OptiFine/OptiFabric with Sodium or Iris.

## Controls

- Right Shift — open/close Chaos Client menu.
- F4 — toggle Freecam (rebindable in Settings → Controls → Key Binds → Chaos Client).
- WASD — move the camera.
- Space / Shift — move up / down.
- Sprint key — move faster.
- Mouse — rotate the camera.

Freecam starts only when the player is on solid ground or already flying with creative abilities. It waits rather than activating in mid-air, in water/lava, in a vehicle, while fall-flying, or while using an item.

## Recovery hardening added

The current implementation includes a client-thread disconnect recovery hook. Disconnect testing remains required; CI compilation does not prove that the camera is restored correctly during a live disconnect.

## Runtime checks

1. Stand on a solid, flat surface and enable Freecam with F4.
2. Move the camera in all four horizontal directions, then up and down. Test normal and accelerated speed. Repeat horizontal movement while looking steeply up and down; WASD must remain horizontal, with Space / Shift controlling altitude.
3. Rotate the camera through a full turn and look vertically in both directions.
4. Confirm the player remains at the starting position while the camera moves.
5. Disable Freecam. Confirm the view returns to the player and the player is not moved to the camera's location.
6. While Freecam is active, try mining, placing blocks, attacking an entity, and using an item. These world interactions should be blocked; ordinary inventory slot clicks are not part of this restriction.
7. Open the Chaos Client menu while Freecam is active, close it, and confirm camera movement resumes. Toggle Freecam off from the menu and confirm the player view is restored.
8. Try enabling Freecam while airborne, in water/lava, in a vehicle, and while fall-flying. It should remain inactive until the player reaches a supported state. Creative flight is an allowed start state.
9. Test death, respawn, dimension change, disconnect, and reconnect. Freecam should stop safely and must not leave the camera attached to a stale entity.
10. After disabling Freecam, confirm other enabled Chaos Client modules resume.

## Known limitations to verify

- The camera does not move the server-side player and does not request new chunks from the server. Visibility is limited by chunks already loaded around the player.
- Server-side knockback, teleports, moving platforms, and other authoritative corrections can still change the player's real position. Freecam must never copy the camera position onto the player.
- Freecam runtime behavior has not yet been tested in the game client. Do not treat a successful CI build as a 100% runtime guarantee.
