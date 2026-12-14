# Chaos Client — trolling feature roadmap

This document preserves the previously agreed feature scope. These are roadmap items, not claims about current implementation. They are separate from the 17 existing modules and must be considered when measuring full client parity across Minecraft targets.

## 2.3.1 — Morph foundation

- Player/entity appearance transformation foundation.
- Configurable orientation and facing behavior.
- Shadow handling.
- Natural-looking leg animation.
- Wings and swimming behavior.
- Reusable transformation profiles.

## 2.4.0 — Interaction/action foundation

Before adding individual interaction modules, establish shared infrastructure for:
- Target selection and validation.
- Configurable distance and visibility checks.
- Resource/item requirements.
- Action sequences and timing delays.
- Cancellation and safe abort behavior.
- Clear feedback for unavailable or invalid actions.

## 2.4.x — First interaction modules

- **Puppet Master:** controlled entity/player presentation and interaction workflows.
- **Trap Architect:** configurable trap construction sequences.
- **Bounce House:** controlled bounce/launch interaction behavior.

## 2.5.0+ — Advanced interaction modules

- **Predator:** target-oriented interaction workflow.
- **Trap Network:** coordinated trap placement/activation logic.
- **Bumper:** controlled knockback/bump interaction.

## Later — User-defined scripting

A user-authored sequence system may be considered after the shared action engine and built-in modules are stable. It must include bounded execution, cancellation, validation, and explicit user control.

## Multi-version acceptance

- Do not copy implementation code across incompatible Minecraft APIs without version-specific review.
- Keep shared behavior/configuration semantics consistent where possible.
- Each target requires its own CI build, runtime tests, and regression pass.
- Do not enable a module by default merely because its class exists.
- Any action that depends on server permissions or server-side support must report that limitation honestly.
- Keep this roadmap visible in progress reports; completing Freecam, maps, or the current 17-module parity does not complete the entire Chaos Client roadmap.
