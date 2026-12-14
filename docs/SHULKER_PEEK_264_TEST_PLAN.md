# ShulkerPeek — Minecraft 26.4 runtime test plan

Target: exact Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.4+26.4.

1. Press J to enable ShulkerPeek; verify a held shulker shows all 27 slots and a filled-count indicator.
2. Test empty, partially filled, and full shulkers, including sparse NBT/component slot positions.
3. Open player inventory and hover a shulker; verify a preview appears beside the cursor.
4. Hover shulkers in chest/container screens; verify the same preview appears.
5. Move the cursor near each screen edge; verify the preview flips/clamps and remains visible.
6. Hover individual contents; verify tooltips work and do not steal normal inventory interactions.
7. Carry an item on the cursor; verify hover preview is suppressed.
8. Press J to disable; verify held and hovered previews disappear immediately.
9. Verify Shulker Access K and all normal inventory interactions remain independent.

| Check | Result | Notes |
|---|---|---|
| J toggle | ⬜ | |
| Held shulker preview | ⬜ | |
| 27-slot / count correctness | ⬜ | |
| Player inventory hover | ⬜ | |
| Container hover | ⬜ | |
| Edge positioning / tooltip | ⬜ | |
| Cursor-stack suppression | ⬜ | |
| Disable cleanup | ⬜ | |
| Shulker Access regression | ⬜ | |
