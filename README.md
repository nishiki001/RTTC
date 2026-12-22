# RTTC

A casual old-Minecraft tech mod for Minecraft 1.21.1 (NeoForge): forced Programmer Art, lime grass,
Beta-style worlds, and a steam → rails → electricity progression inspired by the Tekkit Classic era.

New here? Read the [player wiki](docs/wiki/Home.md): progression, recipes and how things work.

Work in progress. See `docs/PLAN.md`.

Developed with Claude Code and Gemini.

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
