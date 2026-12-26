# RTTC

A casual old-Minecraft tech mod for Minecraft 1.21.1 (NeoForge): forced Programmer Art, lime grass,
Beta-style worlds, and a steam → rails → electricity progression inspired by the Tekkit Classic era.

**RTTC is meant to be played in a world of the type Classic.** Other world types, the default one included, have not been tested.

New here? Read the [player wiki](docs/wiki/Home.md): progression, recipes and how things work.

Still a beta: back up your world before you update. Plans are in `docs/PLAN.md`.

Developed with Claude Code and Gemini.

## Install
You need Minecraft 1.21.1 with [NeoForge](https://neoforged.net/) 21.1.267 or a newer 21.1 version, and Java 21.

1. Download `rttc-<version>.jar` from the [releases](https://github.com/nishiki001/RTTC/releases/latest).
2. Put it in the folder `mods` of your game. RTTC needs no other mods; JEI and Jade are optional.
3. When you create a world, set the world type to **Classic**.

On a server: the same jar goes in the server's folder `mods`, and every player needs it, too. See
[Server Settings](docs/wiki/Server-Settings.md) for the Classic world there.

## Development
- JDK 21, IntelliJ IDEA (open `build.gradle` as a project).
- `./gradlew runClient` to launch, `./gradlew build` to build.

## License
RTTC is licensed under the GNU Lesser General Public License v3.0 only (`LGPL-3.0-only`); see
`COPYING.LESSER` and `COPYING`. Addons and modpacks are welcome. Files from the NeoForge MDK
template remain under `TEMPLATE_LICENSE.txt` (MIT).

## Credits
Old-style textures for newer blocks and items (copper, raw ores, deepslate and more) are from
[Programmer Art+](https://modrinth.com/resourcepack/programmer-art-plus) by Crackers0106 and contributors, used under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Thank you! They keep that license; details are in
[`src/main/resources/licenses/programmer-art-plus`](src/main/resources/licenses/programmer-art-plus).

Some textures (copper ore, ingot and block, Classic's gravel, adobe bricks and the bloomery, parts of the pack above) are
Mojang's or based on Mojang's. They belong to Mojang and aren't covered by RTTC's license. RTTC is not an official Minecraft
product and is not approved by or associated with Mojang or Microsoft.
