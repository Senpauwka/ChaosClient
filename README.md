# Chaos Client

A Fabric client mod for **Minecraft Java 26.1.2**. Built with Java 25.

## Install

1. Install Fabric Loader for Minecraft 26.1.2 and launch the instance once.
2. Download `chaos-client-2.4.0.jar` from the GitHub Release.
3. Put the JAR in that instance's `mods` folder.
4. Launch the game.

## Morph Library

Open **Trolling → Morph Library** in the client.

### Import a Bedrock-style model

A model folder should contain:

```text
MyMorph/
  geometry.geo.json
  texture.png
  animations.animation.json   (optional)
```

- Import a folder by placing it under `config/chaosclient/morphs/`.
- Or place a ZIP in `config/chaosclient/morphs/imports/` and use **Import ZIPs** in Morph Library.
- ZIPs with a single wrapper folder are supported.
- Select the imported model in Morph Library. Visual scale and available animation can be changed there.

The importer validates file paths and applies size and file-count limits before extracting an archive.

### Use a vanilla mob model

A vanilla mob morph can be a metadata-only folder containing `morph.json`:

```json
{
  "entity": "minecraft:pig"
}
```

Replace `minecraft:pig` with a vanilla entity ID such as `minecraft:zombie` or `minecraft:creeper`. The client uses Minecraft's own entity renderer and assets for that mob.

### Visibility

- **Local** — only your client renders your morph.
- **Shared** — a compatible Chaos Client server relays your selected morph to other compatible clients.

Shared mode requires Chaos Client to be installed on the server and on the clients that should see the morph. Every viewing client must also have the same morph pack installed under the same model ID. A vanilla server cannot relay these custom morph states.

## Vanilla morph animation profiles

Vanilla mob morphs reuse Minecraft's native renderers and animation models. The client supplies player-driven motion and species-specific visual states without adding a real mob to the world or running its AI.

Initial specialized profiles include:

- **Flight and wings:** allay, bat, bee, chicken
- **Swimming and body motion:** axolotl, dolphin, squid, guardian
- **Jumping and gait:** rabbit, wolf, and the standard vanilla walking cycles
- **Action poses:** shulker shell opening, sheep grazing, creeper fuse pulse, warden sniff/tendrils, iron golem and ravager attack poses, slime compression

Some visual actions are mapped to player input: crouching opens the shulker and makes the sheep graze; sprinting triggers selected threat/attack poses. These are cosmetic only and do not cause explosions, attacks, damage, or other gameplay effects.

## Important limitations

- Morphs are visual. Changing visual scale does **not** change the server-authoritative player hitbox, reach, collision, or movement.
- Custom Bedrock geometry currently renders the first geometry entry in a file.
- First-person hands are still rendered by Minecraft; the morph is applied to the third-person avatar.
- Vanilla mob morphs use Minecraft's native entity renderers with player-driven movement and species-specific visual animation profiles. They do not spawn a real mob, run its AI, or gain mob gameplay abilities.
- Shared visibility sends only visual selection data. It does not grant gameplay abilities or alter server state.

## Build from source

Requirements: Java 25, Fabric Loom, Gradle.

```bash
gradle --no-daemon clean build
```

The distributable JAR is written to `build/libs/`.

## Version

**2.4.0** · Minecraft **26.1.2** · Fabric
