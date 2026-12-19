# Combat modules — runtime test plan

Run the checks separately on Minecraft 1.19.0, 26.1.2 and 26.4. Use a private test world or a controlled server with consenting participants. These checks verify client behavior only; they do not establish server-side acceptance.

## AutoShield

1. Hold a shield in the main hand; repeat with the offhand.
2. Approach a hostile mob that is facing the player and within five blocks. Confirm the shield raises.
3. Turn the mob away or move it out of range. Confirm the automatically raised shield is released.
4. Repeat with a teammate/allied entity nearby. It must not trigger AutoShield.
5. Confirm unrelated passive mobs do not trigger it.
6. While AutoShield is active, physically hold the Use key. Confirm the player's input takes ownership and the module does not release the player's held input.
7. Open a GUI or remove the shield while AutoShield is active. Confirm the module releases only the input it owns.
8. Disable AutoShield while it is raising the shield. Confirm no stuck Use input remains.
9. Rebind Use to a keyboard key and then to a mouse button; repeat the physical-input ownership check.

## ProjectileAim

1. Test a bow while drawing it. Confirm aiming starts only after the minimum charge threshold and stops when the bow is no longer being used.
2. Test a charged crossbow while holding Use. Confirm aiming works; an uncharged crossbow must not activate aiming.
3. Test a trident while charging it. Confirm aiming does not run when the trident is merely held but not being used.
4. Test snowballs, eggs, ender pearls, splash potions and lingering potions while Use is held.
5. Test a moving target at several distances and directions. Confirm the aim leads the target rather than aiming at its previous position.
6. Test an allied player and a visible teammate. Confirm the module ignores allied targets.
7. Test a target behind an opaque obstacle and a target beyond 64 blocks. Neither should be selected.
8. Start with the view outside the 55-degree acquisition cone. Confirm the module does not snap to the target from outside the cone.
9. Confirm rotation advances gradually and does not exceed the configured per-tick yaw/pitch step.

## TriggerBot

1. Hold Attack while aiming at a visible hostile living target within 4.4 blocks. Confirm an attack occurs only when attack cooldown reaches the ready threshold.
2. Keep Attack held; confirm attacks respect the weapon cooldown rather than firing every tick.
3. Aim at an allied player or teammate. Confirm no attack is sent.
4. Aim at a target behind an opaque obstacle or outside the 18-degree aim cone. Confirm no attack occurs.
5. Aim at a target beyond 4.4 blocks. Confirm no attack occurs.
6. Open a GUI or begin using an item. Confirm TriggerBot stops.
7. Release Attack. Confirm the module immediately stops initiating attacks.

## Regression and cleanup

- Disable each module and re-enable it; no stuck key state or unexpected rotation should remain.
- Switch dimensions, respawn and reconnect; no stale target reference should be retained.
- Compare the three target versions for the same scenario and note any differences in behavior.
- CI compilation/package success is not a substitute for these in-game checks.
