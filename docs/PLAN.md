# RTTC plan

## Next up (for local Claude Code)
1. **M3 play test (Anton)**: from a fresh world, play to first iron. Check flint from gravel → flint tools →
   stump → charcoal pit (logs covered by dirt/stone/sand, light the vent face) → bricks → bloomery. Aim for under
   an hour. Look at the sprites (flint axe head is a candidate for a redraw).
2. Small leftover check (Anton, whenever convenient): Options → Resource Packs shows "Programmer Art" directly above
   Default and it can't be removed or moved. In-game textures already confirm it's active.

## Milestones
- [x] M0 Bootstrap: renamed template, CLAUDE.md, agents, docs
- [x] M0.5 Gemini wired up and smoke-tested (`agy`, lang-key smoke test passed and reverted)
- [x] M0.6 Two-tier Gemini path (`scripts/gemini-team.py`: Neon plans/reviews, parallel Hydrogen workers), smoke-tested and reverted
- [x] **M1 The Look** (closed 2026-11-21; colours and textures finished in M2)
  - [x] Force vanilla's built-in `programmer_art` pack: always enabled, above vanilla, not removable
        in the pack screen. (`client/ForcedProgrammerArt` + `mixin/client/PackRepositoryMixin`; log confirms order
        `vanilla, programmer_art, mod_resources`; confirmed in game.) Original task: Have `explorer` check how vanilla registers it (`BuiltInPackSource` /
        `ServerPacksSource`/`ClientPackSource`, `PackRepository`, `Options.resourcePacks`), then pick
        the cleanest hook (NeoForge `AddPackFindersEvent` with a required/fixed `PackSelectionConfig`
        vs. a small mixin). Record the choice in DECISIONS.
  - [→] Lime Alpha/Beta grass, foliage and vine colours, only in Classic worlds: **moved to M2**. The colours
        go in the `rttc:` biome JSONs, which only exist in Classic, so no client-side signal is needed.
  - [x] Water colour: calibrated against the Alpha reference in M2 (#738EFF); Anton accepted it as is.
- [x] **M2 Classic world preset** (accepted by Anton 2026-11-21): Beta-style terrain, 17 `rttc:` 1.2.5-era biomes, −64..320, no deepslate,
      carver caves only, curated structures. See "M2 plan" below. Steps: [x] 0 plan  [x] 1 Java  [x] 2 core data +
      spike  [x] 3 G1 biomes  [x] 4 G2 tags  [x] 5 review. **Code-complete; awaiting Anton's in-game check (list below).**
- [ ] **M3 Stone age**: flint tools, work stump, charcoal pit, bloomery. See "M3 plan" below. Steps: [x] 0 plan
      [x] 1 tools/overrides  [x] 3 stump  [x] 4 charcoal pit  [x] 5 bloomery  [x] 2 datagen (moved after the blocks)  [x] 6 art/tests/review. **Code-complete; awaiting Anton's play test.**
- [ ] M4 Steam: boilers, engines, shafts; first visible-item pipes
- [ ] M5 Rails and carts as main logistics; tunnel bore
- [ ] M6 Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI, Jade

## M2 plan (approved 2026-11-21)

### Context
M2 adds the "Classic" world type: Beta-style terrain on vanilla's −64..320 height, using only a 1.2.5-era set of 17
`rttc:` biomes, with lime colours set in biome JSON, no deepslate, carver caves only, and a curated set of structures.
The decisions are recorded in DECISIONS.md (2026-11-21). Answers from Anton during planning:
- Ocean ruins, shipwrecks, ruined portals and buried treasure are **excluded** too.
- Underground blobs are **dirt and gravel only**: no granite, diorite, andesite or tuff.

This also settles the M1 lime-grass item. The colours live in the `rttc:` biomes, which only exist in Classic worlds,
so no client-side "is this Classic" signal is needed.

### Architecture (Claude-owned)
We keep vanilla's `NoiseBasedChunkGenerator`, so carvers, surface rules, features, structures and the beardifier keep
working unchanged. We add two Java hooks plus data.

1. **Density function type `rttc:beta_terrain`** (`world/ClassicTerrain.java`, `DensityFunction.SimpleFunction`
   with a `mapAll` that re-wires its noises).
   - Beta 1.7.3's shape: lerp between min-limit and max-limit octave noise, chosen by the main noise, minus a vertical
     falloff around a base height. It is scaled to the tall world by codec params `base_y` and `vertical_scale`
     (start: sea level 63, about 2× Beta's relief, tuned in-game), plus a bottom slide so the floor is solid down to
     −64.
   - Noises are `NoiseHolder`s that point at our own `worldgen/noise/classic/*.json`, so they are seeded per world by
     `RandomState`. Inputs are DF arguments: `continents` (2D base height) and `river` (river channels pull the
     terrain down to about sea level − 3).
   - It is wrapped in `minecraft:interpolated` in the JSON, so it is evaluated at 4×8×4 cell corners, the same grid
     Beta used.
   - This is "Beta-style", not seed-exact Beta. Vanilla noise classes are used, not a port of Beta's code.
2. **Biome source type `rttc:classic`** (`world/ClassicBiomeSource.java`).
   - It reads the router climate values through the sampler (quart coords):
     | Router field | Meaning here |
     |---|---|
     | `continentalness` | the same `continents` DF the terrain uses |
     | `erosion` | the river DF |
     | `temperature`, `vegetation` | Beta-like climate noises |
     | `weirdness` | a rare mushroom-island noise |
   - Selection: deep ocean → ocean/frozen ocean → beach → river/frozen river → hills (windswept hills) → a
     temperature × humidity table (snowy plains/taiga, taiga, plains, forest, birch forest, swamp, jungle, desert).
   - Mushroom fields appear where the mushroom noise peaks, and the `continents` JSON adds a matching island bump.
   - The thresholds and the role → biome map are codec fields in the dimension JSON, so they can be tuned without code.
   - Because the terrain and the biomes read the same `continents`/`river` functions, coasts and rivers line up.
3. **Registration:** `registry/ModWorldgen` has DeferredRegisters on `Registries.DENSITY_FUNCTION_TYPE` and
   `Registries.BIOME_SOURCE`, registered from `ModRegistries.register`.
4. **Core data, hand-written by me** under `src/main/resources/data/`:
   - **`rttc/worldgen/noise_settings/classic.json`**:
     - `noise` −64/384, size 1/2; stone/water; sea level 63; `ore_veins_enabled: false` (removes the tuff and
       deepslate-iron veins).
     - The router points `final_density` and the climate fields at the functions above.
     - The surface rule is a copy of vanilla's minus the `deepslate` gradient, so it's stone to the bedrock floor.
       It adds Beta sand and gravel beaches near sea level.
   - **Aquifers:** a plain `aquifers_enabled: false` would flood every carved cave below y 63 with water, because the
     disabled aquifer fills air below sea level. That would be most of the world. Plan: keep the aquifer code on but
     pin `fluid_level_floodedness`, `fluid_level_spread` and `lava` to constants, so underground water and lava
     pockets never form, caves stay dry and oceans still fill at the surface. Step 2 checks this first. Fallback: a
     small mixin on the fluid picker, limited to our settings.
   - `rttc/worldgen/density_function/classic/{continents,river,temperature,vegetation,mushroom}.json`, plus
     `rttc/worldgen/noise/classic/*.json`.
   - `rttc/worldgen/world_preset/classic.json`: our overworld plus vanilla's nether and end.
     `minecraft/tags/worldgen/world_preset/normal.json` (`replace: false`) adds it to the world-type list.
     Lang key `generator.rttc.classic` = "Classic".
   - These are hand-written JSON rather than datagen: world-gen data is easiest to diff against vanilla's JSON. I'll
     note this in DECISIONS.

### Gemini-team tasks (more than 5 independent files each, so `scripts/gemini-team.py`)
- **G1, biome JSONs:** `data/rttc/worldgen/biome/<id>.json` × 17. Each is based on its vanilla counterpart's JSON
  (spawns, climate, features), but:
  - drop geodes, glow lichen, tuff/granite/diorite/andesite blobs, dripstone, sculk, bamboo (jungle), and any
    1.13+ vegetation the spec lists;
  - keep ores (incl. `ore_copper`), dirt/gravel blobs, `monster_room`/`monster_room_deep` (dungeons), lakes and
    springs;
  - carvers: `cave`, `cave_extra_underground`, `canyon`;
  - colours: the spec gives a starting lime table of `grass_color`/`foliage_color` by biome group, and swamp keeps
    `grass_color_modifier: swamp`. `water_color` stays vanilla's 4159204 except swamp, until Anton picks the old
    water from screenshots (the M1 item).
- **G2, tags (`replace: false`):**
  - `has_structure/` for the kept structures:
    | Tag | Biomes |
    |---|---|
    | `village_plains` | plains |
    | `village_desert` | desert |
    | `village_snowy` | snowy plains |
    | `village_taiga` | taiga |
    | `ocean_monument` | deep ocean |
    | `desert_pyramid` | desert |
    | `jungle_temple` | jungle |
    | `swamp_hut` | swamp |
    | `igloo` | snowy plains, snowy taiga |
    | `mineshaft` | all 17 |
  - `is_overworld` (all 17; strongholds use it) and `stronghold_biased_to` (land biomes).
  - Behaviour and effect tags mirror each vanilla counterpart's memberships (e.g. `water_on_map_outlines`,
    `plays_underwater_music`, `without_patrol_spawns`, `more_frequent_drowned_spawns`).
  - NeoForge `c:` convention tags are fine to add.
  - **Never** add our biomes to `minecraft:is_*` group tags (`is_ocean`, `is_beach`, `is_forest`, `is_mountain`,
    …) or to the excluded structures' tags. Those are what pull in outposts, shipwrecks, treasure, ocean ruins and
    ruined portals. The acceptance check greps for this.
- Each run goes through gemini-delegate: build, Claude reviews the diff, then commit with both co-author trailers.

### Steps (commit after each)
0. Copy this plan into PLAN.md; mark the M1 lime item as "moved to M2"; add a DECISIONS line (hand JSON for world
   gen; aquifer approach).
1. Java: `ModWorldgen`, `ClassicTerrain`, `ClassicBiomeSource`. Build.
2. Core data, with the biome map pointing at **vanilla** biomes for now so terrain can be tested before G1. Spike:
   create a world, check caves below sea level are dry, oceans are filled, the floor is solid, there's no deepslate
   and the relief looks right. Tune `vertical_scale`/thresholds.
3. G1 biome JSONs (gemini-team), then switch the biome map to the `rttc:` biomes.
4. G2 tags (gemini-team).
5. Reviewer on the M2 diff, then PLAN/DECISIONS update and commit.

### Verification
- `./gradlew build` (build-runner) after each step.
- **Headless:** `runServer` with `level-type=rttc\:classic` in `run/server.properties`. The log must show no
  world-gen/codec errors and the spawn chunks must generate. Then stop it.
- `runClient` log: "Classic" registers, there are no datapack errors, and the pack order is unchanged.
- **For Anton in-game** (I can't see the screen):
  - "Classic" is in the world-type list.
  - Lime grass and leaves; Beta-style hills and cliffs, beaches and rivers.
  - Stone down to bedrock; dry carver caves and ravines, no noise caves.
  - `/locate structure` finds the villages, monument, temples, swamp hut, igloo, stronghold and mineshaft, and
    *fails* for trial chambers, ancient city, outpost, mansion, trail ruins, shipwreck, ocean ruins, ruined portal
    and buried treasure.
  - `/locate biome` only finds `rttc:` biomes.
  - The normal world type is unchanged (vanilla tags were only extended).

## M3 plan (approved 2026-11-21)

### Context
M3 is RTTC's opening: 30–60 minutes of play, light, no grind. It ends with the player's first iron. Anton chose:
- **Start:** trees can still be punched, but flint tools replace wooden tools.
- **Iron:** the bloomery is the only early source of iron; the vanilla furnace can't smelt iron.
- **Charcoal:** a classic log-pile charcoal pit.
- **Work stump:** only splits logs.

Consequences:
- No bloom hammering: the bloomery gives ingots directly.
- The crafting table stays vanilla.

These rules are global, since RTTC is the whole game. Unlike the Classic biomes, they apply in every world type.

### Player loop (target ~30–60 min)
punch logs → planks/sticks → gravel → flint (drop chance raised) → **flint tools** → stone → stone tools →
**work stump** (6 planks per log instead of 4) → **charcoal pit** (logs → charcoal) → clay → bricks (vanilla furnace)
→ **bloomery** → **iron ingots**.

### Content (package `content/stoneage/`, entries via `registry/ModBlocks`, `ModItems`, `ModBlockEntities`)
1. **Flint tools:** pickaxe, axe, shovel, hoe, sword.
   - `SimpleTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 96, 2.5F, 0.5F, 12, flint)`: wood's harvest level, a bit
     tougher than wood (59 uses).
   - Vanilla tool-shaped recipes, with flint in place of planks.
2. **No wooden tools:**
   - Five `neoforge:false` overrides: `data/minecraft/recipe/wooden_{pickaxe,axe,shovel,hoe,sword}.json`.
   - The items still exist, from loot only.
3. **Flint from gravel:** override `minecraft:blocks/gravel` with flint chances `[0.33, 0.5, 0.75, 1.0]`
   (vanilla `[0.1, 0.14, 0.25, 1.0]`). That's about 9 gravel for a first pickaxe instead of about 30.
4. **Work stump** (block + block entity + renderer):
   - Crafted from 2 logs stacked (`#minecraft:logs`).
   - Right-click with a log: it sits on top, drawn by a `BlockEntityRenderer`.
   - Right-click with an axe: the log splits into 6 planks of its type, and the axe takes 1 damage.
   - The planks come from the log's own vanilla planks recipe (looked up in the recipe manager), so modded woods work too.
   - Sneak with an empty hand: takes the log back.
5. **Charcoal pit** (no GUI, no block entity):
   - Ignite: use flint and steel (or a fire charge) on a log in `#minecraft:logs_that_burn`.
     - We flood-fill the connected log pile, up to 64 logs.
     - Every outer face must touch a block in `#rttc:charcoal_pit_cover`: dirt-like blocks, sand, gravel, clay,
       stone, cobblestone. The face you clicked is the vent and may stay open.
     - If a face is open, nothing happens and an action-bar message names the gap.
   - Burn: the logs become `rttc:smouldering_log_pile` (`stage` 0–7, scheduled tick every 400 ticks, smoke particles),
     about 2.7 minutes total, then `rttc:charcoal_pile`.
   - Yield: the charcoal pile drops 1–2 charcoal (furnace: 1 per log), and an axe breaks it fastest.
   - Casual: breaking the cover while it smoulders has no penalty.
   - The furnace's log → charcoal recipe stays.
6. **Bloomery** (block + block entity, no GUI, interaction like a campfire):
   - Recipe: 8 bricks around 1 charcoal.
   - Load: right-click with `#rttc:bloomery_ores` (raw iron, iron ore, deepslate iron ore) and with
     `#rttc:bloomery_fuel` (`#minecraft:coals`, so coal and charcoal). Up to 8 of each; sneak to insert a stack.
   - Fill shows in the blockstate.
   - Light with flint and steel when ore ≥ 1 and fuel ≥ ore. Each ore takes 15 s and gives 1 iron ingot.
   - While lit: light level 13, flame and smoke particles. Right-click with an empty hand takes the ingots.
   - Contents drop if the block is broken. No hopper support yet; that comes with the M4/M5 logistics.
7. **No iron from furnaces:** `neoforge:false` overrides for `iron_ingot_from_{smelting,blasting}_{raw_iron,iron_ore,deepslate_iron_ore}`.
8. **Creative tab** "RTTC" in `ModRegistries.CREATIVE_TABS` with all M3 items.

### Art (Claude; Gemini can't draw)
`scripts/art/stone_age.py` generates original 16×16 sprites in the style of `docs/art-bible.md`, with nothing copied
from Mojang:
- 5 flint tools: a grey flint head and our own stick;
- work stump: top with rings, bark sides;
- smouldering log pile: charred with embers;
- charcoal pile;
- bloomery: brick sides, a front that is dark when unlit and glowing when lit, top.

I'll check them in a contact sheet, then in game.

### Data: first datagen in the project (CLAUDE.md prefers datagen)
- **Me:**
  - `data/RTTCDataGen` (a `GatherDataEvent` listener) with provider skeletons: recipes, blockstates and models,
    item models, `en_us` lang, block loot, block and item tags.
  - The existing hand-written `assets/rttc/lang/en_us.json` moves into the lang provider, so the generated file
    doesn't clash with it.
  - World-gen JSON stays hand-written (earlier decision).
- **Gemini (`gemini-delegate`, single-agent path; a few tightly coupled provider files):** fill in every entry from
  an exact spec:
  - ids and recipe shapes;
  - loot (stump drops itself; smouldering pile drops nothing; charcoal pile 1–2 charcoal; bloomery itself);
  - tags (`mineable/axe` and `mineable/pickaxe`, the `rttc:` tags above);
  - lang names;
  - item models (handheld).
- **Hand-written vanilla overrides:** the 11 `neoforge:false` recipe files and the gravel loot table.
- Run `./gradlew runData` (build-runner), then commit the `src/generated` output.

### Steps (commit after each)
0. Plan into PLAN.md; DECISIONS lines (choices above, global scope, furnace charcoal kept, gravel flint chance).
1. Registries + flint tier/tools + creative tab + overrides (wooden tools, iron smelting, gravel). Build.
2. Datagen skeleton + Gemini fills entries + `runData`. Build.
3. Work stump (block, BE, renderer, interaction). Build.
4. Charcoal pit (ignite/flood-fill, smouldering + charcoal pile blocks, ticks). Build.
5. Bloomery (block, BE, interaction, particles). Build.
6. Art + models wired. Then GameTests (below), reviewer on the M3 diff, PLAN/DECISIONS update.

### Verification
- **GameTests** (`gameTestServer` via build-runner; a tiny empty structure template written once by script):
  - Charcoal pit: enclosed pile → charcoal piles after the ticks; an open face → refuses to light.
  - Bloomery: 3 ore + 3 fuel, lit → 3 ingots after 45 s of ticks.
  - Work stump: log + axe → 6 planks of the right wood.
  - Recipes: no wooden tool and no furnace iron recipe; the flint tool recipes exist.
- `./gradlew build` after every step.
- **devshots** test scene (bloomery lit and unlit, stump with a log, pit smouldering, flint tools in item frames),
  screenshots added to a page for Anton, with no clicks needed.
- **Anton in game:** play the loop once from a fresh world, aiming for under an hour to first iron.
