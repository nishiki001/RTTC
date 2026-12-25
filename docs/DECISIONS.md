# Decisions (one line each, newest last)

- 2026-11-21: Minecraft 1.21.1 + NeoForge 21.1.x + ModDevGradle. Frozen forever: new content only, no ports.
- 2026-11-21: Programmer Art is FORCED (not just default). One art style only.
- 2026-11-21: Keep modern combat, hunger, villages, ocean monuments.
- 2026-11-21: Custom "Classic" world preset with Beta-style terrain and modern biomes.
- 2026-11-21: Stages: stone age → steam → electric. Rails = main logistics; visible-item pipes locally.
  Energy: mechanical/steam → electric via generators, no RF/FE soup.
- 2026-11-21: mod_id `rttc`, name "RTTC" (never expanded), package `io.github.nishiki001.rttc`.
- 2026-11-21: Gemini (Antigravity CLI) does bulk, well-specified work; Claude does architecture and review.
- 2026-11-21: Gemini runs via `agy -p --mode accept-edits` (edits auto-approved, shell auto-denied), default model
  `gemini-4-neon-high`. Claude runs gradle/validation afterwards.
- 2026-11-21: License LGPL-3.0-only (addons/forks allowed; modified RTTC must stay open).
- 2026-11-21: Lime grass/foliage/vine colours only in the Classic preset, modern tints elsewhere.
- 2026-11-21: Programmer Art is forced via `AddPackFindersEvent` (no mixin): a `BuiltInPackSource` re-emits
  vanilla's `programmer_art` under the same id with `PackSelectionConfig(required, BOTTOM, fixed)`, replacing
  the vanilla entry (last source wins per id). It sits right above vanilla, so mods and user packs can still override it.
- 2026-11-21: Two-tier Gemini path `scripts/gemini-team.py`, built ourselves. agy 1.5.13 does have built-ins
  (Orchestrator (Neon) model, `/swarm` preview, `run_workflow` tool), but none enforce per-worker file
  ownership or give per-subtask headless results. Flow: Neon plans in plan mode via `--json-schema`
  (disjoint file ownership, validated), then up to 4 Hydrogen (`gemini-4-hydrogen-medium`) workers in parallel,
  each in its own detached git worktree (only owned files are copied back; anything else is logged and dropped),
  then Neon reviews and fixes small issues inside the owned files and returns {status, fixed, unresolved}.
  Log: `.gemini-tasks/<name>.log`. gemini-delegate uses it only for more than ~5 independent files;
  `gemini-task.sh` stays the default. Smoke-tested with 3 JSON files (~15 s per worker), build passed, reverted.
- 2026-11-21: Every commit gemini-delegate makes (single-agent or two-tier path; the scripts never commit
  themselves) carries `Co-Authored-By: Gemini <176961590+gemini-code-assist[bot]@users.noreply.github.com>`
  next to the Claude trailer, so GitHub shows the Gemini avatar. That is Google's official Gemini Code Assist
  app (owner `google`); the `antigravity-agent[bot]` account was rejected because its owner can't be verified.
  The bot is not literally Antigravity, so README states the project is developed with Claude Code and Gemini.
- 2026-11-21: Correction to the Programmer Art entry: `PackSelectionConfig(required, BOTTOM, fixed)` alone put the
  pack BELOW vanilla (`Pack.Position.insert` places fixed BOTTOM packs under non-fixed ones, and vanilla is
  BOTTOM but not fixed). Fixed with our first mixin, `mixin/client/PackRepositoryMixin`: after `rebuildSelected`
  (used by reload/setSelected) and after `addPack`/`removePack` it moves programmer_art to directly after vanilla.
  The pack stays required and fixed (can't be moved or disabled, never saved to options). Order top→bottom: user
  packs, Mod Resources, Programmer Art, Default. Mixins load from `rttc.mixins.json` (client section).
- 2026-11-21: Classic world (M2) decided, replacing "modern biomes" and the open world-height question:
  - Biomes: only a 1.2.5-era set, as our own `rttc:` biomes: plains, forest, birch forest, taiga, swamp, desert,
    jungle (no bamboo), windswept hills, snowy plains, snowy taiga, mushroom fields, river, frozen river, beach,
    ocean, frozen ocean, deep ocean.
  - Lime grass, foliage and water colours live in these biomes' JSON, not code. Since the `rttc:` biomes only
    exist in the Classic preset, this also settles "lime only in Classic" with no client-side signal.
  - Height: vanilla −64..320, with Beta-style noise scaled to use it.
  - No deepslate (stone down to bedrock), no geodes, glow lichen, aquifers or noise caves; carver caves only.
  - Vanilla copper ore is kept and reused as RTTC's copper.
  - Structures kept: villages, ocean monuments, desert and jungle temples, witch huts, mineshafts, strongholds,
    dungeons, igloos. Excluded: trial chambers, ancient cities, pillager outposts, woodland mansions, trail ruins.
- 2026-11-21: Classic world gen keeps vanilla's `NoiseBasedChunkGenerator` and adds two hooks: a density function type
  `rttc:beta_terrain` and a biome source `rttc:classic`. Both read the same `continents`/`river` functions, so coasts
  and rivers match. World-gen data is hand-written JSON, not datagen, so it can be diffed against vanilla's JSON.
- 2026-11-21: Classic aquifers: `aquifers_enabled: false` would flood every carved cave below sea level, so the
  aquifer stays on with its floodedness, spread and lava noises pinned to constants: no underground water or lava
  pockets, dry caves. If that fails the spike, fall back to a small mixin on the fluid picker.
- 2026-11-21: Classic world also excludes ocean ruins, shipwrecks, ruined portals and buried treasure; underground
  blobs are dirt and gravel only. `rttc:` biomes join kept structures' `has_structure/*` tags and `is_overworld`
  directly, and never the `minecraft:is_*` group tags (those pull in the excluded structures).
- 2026-11-21: Classic tuning comes from measured noise spread, not guesswork. NormalNoise σ is about 0.29 for our
  climate noises and 0.31 for continents. Climate stretch is ×3.5, with temperature +0.3. Beta's dry-tundra branch
  is cut from t<0.5 to t<0.3; otherwise ~25% of land is snowy plains. Continents thresholds: deep −0.43, ocean
  −0.16, beach −0.11, hills 0.40 (≈8/30/5/10 %). `base_y` 72.6 puts the terrain's sea-level crossing on the ocean
  threshold. River width is 0.022 (≈5% of land).
- 2026-11-21: `scripts/worldcheck.py` reads region files to check a generated world: surface heights, ocean share,
  biome and structure shares, forbidden blocks, flooded caves, floor holes. Headless runs use a throwaway
  `run/classic-spike` world with a world-local forceload datapack, because gradle doesn't forward stdin to
  `runServer`.
- 2026-11-21: M2 Classic is code-complete. The headless check on a 1296-chunk world found only `rttc:` biomes, 0
  deepslate/tuff/granite/diorite/andesite/geode/glow lichen, dry caves, a village and mineshafts, and none of the
  excluded structures. Kept in sync by hand (nothing enforces it): `river_width` in the terrain `shape` and in the
  biome `thresholds`, and the `ocean`/`beach` thresholds against `base_y`/`height_scale` (coast at
  72.6 − 0.16·60 = 63). Biome spawners are vanilla's (modern mobs included) until Anton decides. The grass and
  foliage colours are starting values.
- 2026-11-21: Classic colours: Alpha-bright lime. Temperate biomes (incl. taiga, jungle, water, mushroom) use grass
  #7FEA45 and foliage #5FD02F. Snowy uses #9AE27A / #77CC58. Desert keeps its dry yellow. Swamp keeps vanilla's
  `swamp` modifier, the only `grass_color_modifier`. Programmer Art leaves still render darker than the grass.
- 2026-11-21: Classic mobs: roughly the 1.12.2 roster. Removed: cod, salmon, dolphin, turtle, drowned, fox, panda,
  frog, glow squid, bogged, plus parrots (Anton). Kept: horses/donkeys, llamas, rabbits, polar bears, strays,
  husks, ocelots; guardians come from monuments. Bee nests on trees (1.15) are still there via vanilla tree features.
- 2026-11-21: Terrain variants A/B/C (Beta ratios / amplified / wild) are compared on a page for Anton. They are
  world-local datapack overrides of `rttc:classic/terrain`, made by scratch scripts. The mod's default terrain is
  unchanged until Anton picks one.
- 2026-11-21: Classic also drops bees, polar bears, llamas, strays and husks (Anton). Stray weight goes to skeletons
  and husk weight to zombies, so snowy plains and desert keep normal undead (as in 1.2.5). Bees come from bee nests
  on vanilla trees, so plains, forest and birch forest use `rttc:trees_plains/trees_birch/trees_birch_and_oak`:
  vanilla placement, nest-free oak/fancy oak/birch. A recursive reference check, controlled against vanilla's bee
  trees, finds no beehive reachable from any rttc: biome. Test world: 0 bee nests, trees intact.
- 2026-11-21: Classic terrain = variant A ("Beta 1.7.3 ratios, 2× vertical"), picked by Anton. Values: noise_amplitude
  2.0, relief 36, selector_sharpness 5.7, below_surface_factor 4, height_scale 25 (smaller continents weight), base_y
  67 (coast at continents −0.16), estimate_offset 15. relief_scale = clamp(1 + 0.8·noise, 0.5, 1.5), Beta's
  per-column "scale". Measured on 2 seeds: cliffs ~2.8%, overhangs ~5%, max height ~180, biome/terrain match 79–87%.
- 2026-11-21: Classic look calibrated against docs/reference/alpha.png (a Mojang screenshot; docs/reference/ is
  gitignored and never committed). Method: patch medians on screen, smooth lighting off, clouds off, noon, FOV 70, in a
  fixed test scene (`/fillbiome rttc:plains`, built by the DevShots `/command` lines), solving
  tint = target / (render / tint) over 3 passes. Final values, ref → ours (RGB distance):
  - grass_color #92E159 (11 temperate biomes): #70AC44 → #70AC44 (0)
  - foliage_color #68FF4B: leaf bright pixels #47B333 → #47AF33 (4)
  - snowy biomes: grass #A6E57D, foliage #80FC6A (temperate mixed 25%/20% toward frost #E0F0E8)
  - sky_color #89BDFF and fog_color #A0C7FD (all 17 biomes): sky at 27° #8EBFFF → #8CBEFF (2), at 3° #9BC5FD → #9DC6FD (2)
  - water_color #738EFF (all except swamp): #4C5DBA → #495B9B (31; blue is capped at 255. Closing the gap needs our
    own water texture, since Programmer Art water is light and semi-transparent over the bottom)
  - water_fog_color #0C1240 (all except swamp): no reference (underwater view); a dark version of the water hue
  Desert keeps its dry grass/foliage; swamp keeps vanilla's swamp modifier, foliage and water.
- 2026-11-21: Original Alpha-spirit textures generated by scripts/art/alpha_foliage.py (deterministic, nothing copied
  from Mojang): grass_block_top (6 greys, mean 204), grass_block_side_overlay (covers vanilla's baked green fringe),
  oak/birch/jungle leaves (palette 140–255, ~45% clustered holes), spruce (darker palette). Brightness is set by
  the calibration: Programmer Art has no grass_block_top, and vanilla's (mean 147) made the reference green
  unreachable. Open points: birch/spruce leaf tints are fixed in vanilla code (#80A755/#619961); grass_block_side's
  dirt is still the modern texture.
- 2026-11-21: Classic leaves use Programmer Art's own textures again; Anton prefers their slightly darker look under the
  bright foliage tint. Our Alpha-style grass_block_top/side_overlay stay. scripts/art/alpha_foliage.py now writes
  only the grass textures; its leaf generator is kept but unused.
- 2026-11-21: Classic biome colour groups (Anton picked "option 1"), as grass / foliage:
  - lime: plains, forest, birch forest, jungle, mushroom fields, ocean, deep ocean: #92E159 / #68FF4B
  - cold (Beta-colormap style): windswept hills, taiga #69B083 / #4EBE6E; snowy taiga, snowy plains, frozen river,
    frozen ocean #6FB09A / #55B48C
  - dry: desert #C4D15C / #B4BE46; beach #B4D263 / #A6C84A (its own share of the blend)
  - swamp: vanilla (swamp grass modifier, foliage #6A7039, murky water)
- 2026-11-21: Rivers and beaches take their grass/foliage tint from neighbouring land. Client mixin
  `mixin/client/ClientLevelTintMixin` wraps the biome lookup in `ClientLevel.calculateBlockTint` (grass and foliage
  resolvers only). A sample in `#rttc:tint_borrows_neighbors` (river, frozen river) is swapped for the nearest
  non-borrowing biome (8 directions, steps of 4 up to 48 blocks). For `#rttc:tint_blends_neighbors` (beach), 60% of
  sample positions (fixed hash) do the same, so vanilla's biome blend averages to ~60% neighbour / 40% own. Water
  colour is untouched. Verified with built test scenes (taiga|river|plains, plains|beach|desert).
- 2026-11-21: M1 and M2 accepted by Anton after in-game review. The dirt band on grass block sides stays the modern
  texture, and the water (#738EFF, ~31 short in blue vs Alpha) is accepted as is. No own water texture is planned.
  Next milestone: M3 stone age.
- 2026-11-21: M3 stone age (Anton): punching logs stays, but flint tools replace wooden tools (wooden tool recipes
  off); the bloomery is the only early iron (furnace/blast iron recipes off) and gives ingots directly; the charcoal
  pit is a classic log pile covered with dirt-like blocks, lit at a vent face; the work stump only splits logs
  (6 planks per log). These rules are global, not Classic-only. The furnace's log → charcoal recipe stays. Gravel
  drops flint at [0.33, 0.5, 0.75, 1.0] by fortune level so the opening isn't a grind.
- 2026-11-21: RTTC loads AFTER neoforge (`ordering="AFTER"` in neoforge.mods.toml). NeoForge's own data pack ships
  copies of some vanilla recipes (e.g. wooden tools, tag-ified), and child packs in `mod_data` follow mod load order:
  our `neoforge:false` overrides were below NeoForge's copies and lost, so wooden tools stayed craftable. Found by the
  M3 GameTest (`StoneAgeTests.recipesMatchTheStoneAge`), which now checks every disabled recipe.
- 2026-11-21: GameTests live next to the content (`content/stoneage/StoneAgeTests`) and use the empty template
  `data/rttc/structure/empty.nbt` (made by scripts/dev/empty_structure.py). Run with `./gradlew runGameTestServer`.
  Block/registry changes always get a boot check, because `./gradlew build` never instantiates blocks: the stump's
  `ofFullCopy(OAK_LOG)` crashed at registration while the build passed.
- 2026-11-21: M3 review fixes.
  - Charcoal pit: only a pile that is already ≥75% covered, with an open vent face, counts as a pit attempt and gets
    a "needs cover at x,y,z" hint. Trees, cabins, lone logs and piles over 64 logs keep vanilla flint-and-steel fire.
    The player must be allowed to use items there (spawn protection/adventure); unloaded chunks are never loaded.
  - Bloomery: right-click inserts as much ore/fuel as fits (sneak+item skips block use in vanilla, so no sneak
    variant); it only ticks while lit and pauses at 64 finished ingots; output and drops are split into ≤64 stacks.
  - Work stump: creative mode keeps its log.
  - Smouldering log pile and charcoal pile intentionally have no item form (world-only blocks).
- 2026-12-22: Agent setup refreshed for the Claude 5.6 models. Agent files use model aliases (`haiku`, `sonnet`) plus an
  explicit `effort`, and Gemini commits carry a version-free `Co-Authored-By: Claude <noreply@anthropic.com>`, so model
  releases need no edits. Both Gemini paths re-tested with agy 1.6.1 (same models and flags). File modes had flipped to
  755 across the whole tree, which made git see it as dirty and both Gemini scripts refuse to run; restored to 644.
- 2026-12-22: Claude discusses big or complicated problems with Gemini Neon High before deciding (Anton), through
  `scripts/gemini-consult.py` (agy plan mode, read-only, conversation resumed per topic). Claude makes the final call.
- 2026-12-22: Work stump removed (Anton): too much for the old Tekkit/Minecraft feel. Logs give vanilla's 4 planks. Flint
  tools still replace wooden tools. New content should feel like something from that era.
- 2026-12-22: Flint tools and grass use Minecraft's own textures (Anton), recoloured at load time with vanilla's
  `paletted_permutations` atlas source, so no Mojang file is shipped. Flint = Programmer Art stone tools with the greys
  darkened. Grass = vanilla's grass_block_top and Programmer Art's side overlay, brightened ×1.384 to the mean of 204 the
  calibrated lime tints assume, so the biome colours stay the same. Our drawn flint and grass textures are gone.
- 2026-12-22: Extra recipe raw iron + flint → flint and steel. Vanilla's needs an iron ingot, but the bloomery (the only
  early source of ingots) is lit with flint and steel, so first iron was unreachable in normal play. Found while writing
  the wiki; the GameTests had lit the bloomery from code. Torches were rejected as a lighter: placing one on a log in a
  stone wall would turn it into charcoal.
- 2026-12-22: Player wiki in `docs/wiki/` (Anton), kept true with every content change, laid out so it can move to a
  GitHub wiki later.
- 2026-12-22: Foliage matched to docs/reference/alpha.png again after Anton's play test (leaves were about half as bright as the
  reference; this replaces the November choice of plain, darker Programmer Art leaves). Our atlas source
  `rttc:brighten` (`client/BrightenedTextures`) brightens vanilla's textures in place at load time: grass block, grass
  tufts and ferns ×1.384, leaves and vines ×1.364, spruce ×1.656. It replaces the grass block model/blockstate overrides.
  - Birch and spruce follow the biome's foliage tint, slightly shifted (vanilla hardcodes an olive and a dark blue-green);
    foliage items use the plains colours (`client/FoliageColors`).
  - Lime grass #92E159 → #9DEE62; beach uses the lime group instead of its olive. Taiga, snowy, desert, swamp unchanged.
  - Measured in Anton's test world at noon: grass mean (117,177,73), same as the reference; median green of a whole view
    136 vs 134. The brightening applies in every world type, the lime tints only in Classic.
  - Judge colours in a real world with trees and tufts, not on a flat grass scene: the flat scene had looked right.
- 2026-12-22: The Alpha greens are Classic-only (Anton); this corrects the entry above, where brightening applied everywhere.
  `rttc:brighten` now makes separate sprites (`rttc:classic/block/...`) and leaves the originals alone. The server tells the
  client at login whether the world is Classic (`ClassicWorldPayload`), and `client/ClassicLook` + `ClassicLookModel` swap
  the sprites, tints and item colours only then. In Classic, leaves are drawn without smooth lighting, which darkens them
  and didn't exist in Alpha. Dev screenshots: add `@smooth` to the viewpoint file to see what players see.
  - Anton suggested saving recoloured Mojang textures in the mod. Kept load-time recolouring: any colour is reachable
    either way, and the repo is public, so it shouldn't contain Mojang's files.
- 2026-12-22: Classic grass fitted to Alpha shade by shade (Anton: too yellow, too warm). The average already matched, but one tint
  gives every shade the same hue, while Alpha's dark grass is greener and its light grass paler; our dark shades looked olive.
  `rttc:brighten` now takes a gain and an exponent per channel, and grass uses fitted curves.
  - The grass block is drawn without smooth lighting in Classic, like leaves: it darkened the grass towards olive.
  - Every rttc: biome's grass_color got ×1.22 blue, and the curve takes it back out, so the lightest shades have room for blue
    (without it they turn yellow). Average colours stay; lime is now #9DEE78. The vanilla swamp tint has no such correction.
  - Birch leaves are darker and duller. Taiga keeps its blue-green (Anton: fine).
  - Compare shades (percentiles) and hue, not only the mean: the mean hid this.
- 2026-12-22: Classic worlds get the old pinkish gravel and deep blue water (Anton). Gravel is our own drawing
  (`scripts/art/old_gravel.py`): Programmer Art only has the later grey one. Water is Beta's average blue, #2A5EFF, in every
  rttc: biome except swamp.
- 2026-12-22: Programmer Art now sits above the mods' resources, not below them (reverses the M1 order). Sodium ships its own
  copies of the modern leaf textures, which replaced ours. User packs still win over it.
- 2026-12-22: Sodium, Iris, JEI and a shader pack are in Anton's local `run/` only, not a dependency of the mod.
  `runServer` and `runGameTestServer` use `run/server` and `run/gametest`, because Sodium crashes a server.
- 2026-12-22: Newer vanilla blocks and items (copper, raw ores, deepslate...) use textures from Programmer Art+ v2.6.0 by
  Crackers0106, CC BY 4.0 (Anton's idea: borrow a pack and credit it). In every world, since the art style is mod-wide.
  - 588 block and item textures, by `scripts/art/import_programmer_art_plus.py`. Left out: everything Programmer Art has, the
    foliage Classic recolours, and 36 textures more than half identical to Mojang's. Those keep the modern look for now.
  - Rejected PACP (bigger, but its author asks not to put it in mods) and Golden Days, Programmer Art Fix (all rights reserved).
- 2026-12-22: Single Mojang textures may be shipped in the mod (Anton). This replaces the earlier "never commit Mojang's
  pixels" rule. Mojang's EULA only rules out a "substantial part" of their content, so keep it to single textures.
  - The 36 Programmer Art+ textures left out for being close to Mojang's are now in (621 from the pack).
  - Copper ore, deepslate copper ore and copper ingot are Programmer Art's iron ones in orange, like the old tech mods had
    (`scripts/art/classic_copper.py`). Drawn from Minecraft's textures, not from IC2's, which belong to its authors.
  - Classic's gravel is now Beta's real one instead of our lookalike. Load-time recolouring stays where it already works.
- 2026-12-22: Plain copper, like in the old tech mods (Anton): one orange block made of 9 ingots that never weathers, in every
  world. `mixin/DataMapHooksMixin` removes vanilla copper's stages and waxing (emptying the data maps isn't enough: NeoForge
  falls back to vanilla's tables). Other mods' weathering blocks still work.
  - The other copper blocks lose their recipes (`ModDisabledRecipeProvider`) and their creative menu entries, but stay
    registered: trial chambers in normal worlds are built from them. Classic worlds have no trial chambers.
  - Advancements wax_on, wax_off and lighten_up are off, since nobody could get them. The lightning rod stays.
- 2026-12-22: The Classic look and plain copper are for Classic worlds only (Anton); this corrects the two entries above that say
  "every world". Normal worlds keep plain Programmer Art, modern textures for newer things, and vanilla copper.
  - The Programmer Art+ and copper textures are a built-in resource pack, `resourcepacks/classic` (`client/ClassicTextures`).
    The client is told the world's kind while joining (`ClassicWorldPayload`, now a configuration task) and enters once the
    textures are loaded. The last state is kept in `config/rttc-classic-textures.txt`, so only switching kinds reloads.
  - `ClassicWorld.active()` drives the copper rules. Recipes are filtered at runtime (`PlainCopper`), not by JSON overrides,
    and the three copper advancements are back to vanilla (they can't be earned in Classic).
- 2026-12-22: Bloomery redone as a 3x3x4 adobe tower with a screen, and a fire starter for the early game (Anton's design,
  checked with Gemini Neon). This replaces M3's "single block, no GUI" bloomery.
  - Adobe works like vanilla bricks (Anton): adobe and adobe brick are items, 4 bricks make a block. The bloomery costs 144
    smelts, 24 min in one furnace. It was one smelt per block at first, to save time.
  - No dummy blocks: the controller checks the shell when opened, when lit, and once a second while burning. Snow and plants in
    the shaft are fine. If part of the shell isn't loaded, the fire just goes on.
  - Charcoal only, so charcoal pits matter. Same rate as before: 1 charcoal, 15 s per ingot.
  - Fire starter: 8 uses, 40% chance (about 3 fires for 2 sticks). It rolls on the server only, and a failed try on a charcoal
    pit must cancel the click, or vanilla would set the pit on fire.
  - The raw iron + flint → flint and steel recipe is gone; flint and steel now comes after the first iron.
- 2026-12-22: One shared multiblock system, `multiblock/` (Anton: robust, fast, uniform; checked with Gemini Neon). It replaces
  `BloomeryShape` and the shape notes in the entry above.
  - `MultiblockPattern` (shape as text layers, turned for 4 facings once at startup), `MultiblockWatch` (re-check once a second
    while running, spread over ticks), `MultiblockFeedback` (sparkles and message). No base class, so a machine can be anything.
  - Checked on a timer, not on block-change events: it can't miss a change and keeps no list of machines to leak. If big
    reactors make this too slow, change `MultiblockWatch`; the machines won't notice.
  - Not loaded is its own answer: a machine on a chunk border pauses instead of going out.
  - Not vanilla's `BlockPattern`: it tries every orientation and can't say what is missing.
  - Open for M7 (electric; was M6): walls that take cables or pipes need to know their controller, which this doesn't do yet.
- 2026-12-22: Adobe textures are made with Gemini's image model after vanilla's brick item and stone brick layout: big, calm,
  pale bricks with lighter mortar (Anton picked this over a recolour of vanilla's small bricks). `scripts/art/adobe.py` gives
  item, block and bloomery the same colours; unfired adobe is a step darker and greyer. Same in every world type.
- 2026-12-22: Bloomery: solid base, a bigger screen (200x208) with animated sprites (`scripts/art/bloomery_gui.py`), and JEI
  pages (checked with Gemini Neon).
  - JEI finds multiblocks by `MultiblockController` on the controller's block, so there is no list to keep up to date.
  - `client/multiblock/StructureView` draws a pattern in 3D and doesn't know JEI. It uses the inventory's lighting and render
    types, not the world's, so shader mods don't break it. Block models only, no block entity renderers.
  - The fire starter is a Gemini sprite (a hand drill) in the browns of vanilla's stick.
  - Only JEI's API is in the build. To see it in a dev run, put JEI's jar in `run/mods`.
  - The screen's panel is softened adobe brick instead of vanilla's grey (Anton: it should match what the machine is made of).
- 2026-12-22: M3 accepted. Shafts for M4 look like Better Than Wolves' axles: static model, animated texture (Anton).
- 2026-12-22: Water and wind come before steam, as their own milestone M4 (Anton). Steam is M5, rails M6, electric M7; older entries
  use the old numbers. Bronze is alloyed in a crucible stoked by bellows, not milled and mixed, so kinetic power leads to steam.
- 2026-12-22: Kinetic system (M4 step 1), after a talk with Gemini Neon.
  - Shafts have no block entities; the blocks are the truth and a network is only a cache of places, found by flood fill and dropped on
    any change next to it. Finding one with the most parts allowed takes about 0.2 ms, asking for its speed 59 ns.
  - Networks hang on the level as an attachment that isn't saved. Chunks at the edge are remembered, so a network grows back when they load.
  - All shafts of a network start and stop in the same tick. Spreading it out would rebuild the same chunk sections several times.
  - Strain counts the power made, not used, so a storm can break shafts even when nothing runs. A broken part is lost.
  - The wheel's 3x3 is only drawn, no dummy blocks: it checks the places now and then and says what is wrong.
  - Water wheel: any clear push gives full power; water on both sides cancels out and has its own message.
  - Strain is remembered per part outside the network, and heals as fast as it builds up. Otherwise a redstone clock on a nearby clutch
    would renew the network and save the shaft forever (found in review).
  - Wheels and machines have no limit of their own, so machines placed directly against each other pass on any power. Left like that for now.
- 2026-12-22: Play test of M4 step 1 in survival (by Claude, with simulated keys and mouse): wheel on a natural waterfall, gearbox, clutch with a
  lever, saw into a chest, leaving and coming back, overload. All worked. Placing a shaft against a shaft's side turned it sideways,
  so shafts and clutches now continue the line, with scaffolding's `updatePlacementContext`.
- 2026-12-22: Bellows look for a `Stokable` within 2 blocks of the wall they point at, every 2 seconds, so walls stay plain blocks. The
  bloomery does a second tick of work per tick of air: faster, not cheaper, and capped at twice however many bellows there are.
- 2026-12-22: The millstone gives twice what crafting gives (a test checks this). Gravel gives only sand: vanilla's one-in-one-out recipe has no
  chances, and gravel already drops flint.
- 2026-12-22: Iron plates (Anton): 2 ingots → 1 with the hammer, 3 → 2 with steam, 1 → 1 with electricity. They go into the hopper (10 iron
  by hand) and the crucible's lining. The hammer can't be repaired: vanilla's repair recipe would also hand back both hammers.
- 2026-12-22: Wheels on one network that lie along the same axis turn the same way, and opposite ones cancel out (Anton). Not traced through
  gearboxes: one direction per axis is simple and looks right. All wheels take their angle from the level's clock.
- 2026-12-22: Saw and millstone always need their power, and too much demand stops the whole network instead of slowing it (Anton). Bellows still
  only need theirs while the fire burns, because they stand still otherwise. Power made still strains shafts while they are stalled.
- 2026-12-22: Water wheel and windmill share `RotorBlock`, `RotorBlockEntity` and `RotorRenderer`. The windmill's formula is in `Wind`, and printed
  in the wiki. Tuned so that one perfect windmill always turns a millstone, survives rain on wood and breaks wood in a thunderstorm.
  Windmills find each other through a set on the level that they add themselves to, so nothing scans for them.
- 2026-12-22: Tin ore generates in every overworld biome, normal and Classic, through one NeoForge biome modifier; 10 veins of 8 per chunk against
  copper's 16 of 10. It smelts in a furnace like copper; only iron needs the bloomery.
- 2026-12-22: Rotation speed, so that windmills are a step up from water wheels (Anton). A source has a fixed speed: water wheel 1 rad/s, windmill 2.
  - Machines work as fast as they turn at the same Nm. Bellows only care if the fire asks for a speed (the crucible will want 2).
  - Sources of different speeds jam. Running at the slowest one's speed would be a trap: adding a wheel for more power would halve it (Gemini).
  - No gear ratios, or cheap wheels would become fast ones. Materials keep one limit (Nm); top speeds may come with bronze and steam.
  - Gemini preferred no speed at all and weaker or dearer water wheels. That only makes wheels worse and gives windmills no job of their own.
  - A windmill takes siding, which only the saw makes (Anton).
- 2026-12-22: Crucible: 3x3x2 of adobe with an iron lining (5 plates, one for each side of an open cube) and a charcoal fire.
  - Bloomery and crucible share `hearth/`: inventory, fuel, fire, menu, screen. Saved bloomeries load as before.
  - Heat follows the bellows: 600, 800 or 1200 °C with none, one or two, 2 °C a tick up and 1 down; metal melts at 1000. So a lull pauses the work instead
    of ruining it. `Stokable.airSpeed()` makes the bellows need 2 rad/s, which only a windmill has.
  - Alloys are recipes (`rttc:alloying`, two sized ingredients). An input slot never takes what the other one holds, or one hopper would jam it.
  - The molten metal is part of the controller's own model, which may reach one block further. So it needs no renderer and no second block to keep in step.
- 2026-12-22: Bellows blow through an air hatch, not into solid brick (Anton). It may replace any outer brick in the bottom layer of a bloomery or crucible.
  - `MultiblockPattern` places can name a second block that is as good. The hatch is optional: a bloomery without bellows needs none.
  - It has a front, and only bellows at its grate work. 4 iron bars and a brick block, cheap because a crucible needs two.
- 2026-12-22: The crucible gives 3 bronze for 4 ingots of metal (Anton), so that a later alloy furnace can be better. The bloomery still gives 1 for 1.
- 2026-12-22: Bloomery and crucible work half as fast (Anton): 30 s an ingot, 20 s a batch of bronze, so that bellows are worth it. A charcoal also burns
  twice as long (30 s), so nothing costs more fuel.
- 2026-12-23: The bloomery is half as fast again (Anton): 60 s an ingot, 30 s with bellows, so that a second one is worth it. A charcoal burns a
  minute, still one per ingot; the shared fire makes the crucible use half as much charcoal.
- 2026-12-23: The hammer is vanilla's shovel handle with a plain block as its head, the plate a flat square (Anton: keep it simple).
- 2026-12-23: Metal chests (Anton): copper 45, iron 63, bronze 84 slots, 4 plates around the chest before. Our own code and textures; the idea is Iron
  Chests'. They use vanilla's chest model, lid and renderer, and stay single. At most 7 rows, or the screen is higher than the smallest window.
- 2026-12-23: Flax and rice (Anton). Rice is two blocks: the lower one contains its water like seagrass and stays, the ears above are the harvest. Hoes till
  under exactly one block of water through NeoForge's tool event, because vanilla only tills under air. Both seeds come from grass (6% each).
- 2026-12-23: Agitated vat (Anton's design). 10 minutes at 1 rad/s, 200 Nm only while sealed. Without power for 3 s the batch starts over and nothing is
  lost (our default, Anton was asked); if part of the network isn't loaded it only waits (`KineticNetwork.isComplete`, from Gemini's review).
  It uses NeoForge's `ItemStackHandler` and `FluidTank`, not `ProcessorBlockEntity`, because it has several inputs, water and no ejecting.
- 2026-12-23: Steam (design ours with Gemini; Anton asked for it overnight). A boiler stores pressure and only burns while there is room for more, so it
  needs no on/off switch and idle ones cost nothing. Users touch it, no steam pipes. Engine 2000 Nm at 4 rad/s. The trip hammer needs 4 rad/s
  (`minSpeed` in `ProcessorBlockEntity`): that is what gates the 3 to 2 plates behind steam, because 800 Nm alone could come from water wheels.
- 2026-12-23: Bronze blocks use `BRONZE_BLOCK`, redder than the ingot: in the ingot's colours they looked like oak planks.
- 2026-12-23: Steam blower = the steam upgrade for bloomery and crucible (Anton's idea of early machines that waste and later ones that don't): at
  1300 °C the crucible gives as many ingots as went in. `MAX_HEAT` is now 1400, so the thermometer's notch sits lower.
- 2026-12-23: The drill digs a 3x3 shaft down and not a single block in front, which would only be a worse cobblestone generator. It posts NeoForge's
  `BreakEvent` with the fake player, so protection mods can stop it. Gemini would have left the drill out.
- 2026-12-23: The pump never uses up water: one source block is enough, like an infinite spring in vanilla.
- 2026-12-23: Item pipes: nearest inventory with room first, dead ends turn items round, nothing ever spills. The draft had items spilling at open
  ends like early BuildCraft; that only makes lag and lost items. Pipes ask each other directly, everything else goes through `ItemHandler`.
  Only a new route is sent to players, as a block entity packet without a block update. Items that turn round wait longer each time (8 to 128 ticks),
  or a full line would send them to and fro, with a packet each time. Double chests aren't cached, see `Neighbours`.
- 2026-12-23: Advancements: one tab along the progression, with vanilla's triggers (item in the inventory, block placed). Only "finished multiblock"
  is our own trigger, fired when a player opens a complete one. Title and text sit next to each entry in `ModAdvancements`.
- 2026-12-23: The boiler, not each user, remembers whether there is pressure, so too many users all stop together instead of whoever ticks last.
  Gemini's review also suggested counting how long a melt was above 1300 °C before giving the 4th bronze, and no power for empty machines. Not done:
  the first only saves an owner of a steam blower a little steam, the second is Anton's rule (a clutch switches them off).
- 2026-12-23 (Anton): Vat: 1 bucket + 1 tanning agent + 1 flesh = 1 leather, 4 a batch. Without power the lid comes off, contents stay. Crucible: 40 s,
  and 2 bronze from 3 copper + 1 tin; steam gives 3.
- 2026-12-23: Tanks don't join into bigger ones: bigger materials do that job. The upgrade recipe is our own type, because a plain shaped recipe would
  lose the fluid. A tank tells players about its fluid only in 64 steps.
- 2026-12-23: Fluid pipes hold nothing and have no block entity; pumps, boilers and extractors push through them. The flood fill for shafts moved to
  `network/` and both use it. Machines are served before tanks, or a tank on a steam line would starve the engines. Boilers push only out of the top, so
  that water pipes at the sides never get steam.
- 2026-12-23: Steam Bloomery and Steam Crucible extend the plain ones and share their screens, with a second small arrow for charcoal and steam. Bloomery: 15 s
  and half the charcoal an ingot; crucible: 3 bronze in 25 s. The steam blower is gone, they do its job. A `FluidHatchBlock` never ticks: it hands fluids to the
  controller, which implements `HatchedMultiblock`. It has one fixed place in the shape, so a finished multiblock always has its inlet. One plate a bronze casing,
  so that the big shapes stay casual.
- 2026-12-23: The large boiler is the small one with a size (4 boilers' steam for 3 boilers' coal), not a second machine. Its steam comes only out of the top hatch.
- 2026-12-23: After Anton's look at the pictures: hammer with a symmetric head, rice ball without seaweed, metal chests are vanilla's old iron block in each metal, tanks
  are vanilla's old glass with a 1-pixel edge, the vat is oak with 1-pixel bands and a crank that turns on its lid. The base of both steam hearths is
  bronze-encased adobe bricks; plain bronze casing is only for the large boiler.
- 2026-12-23: Boilers push steam into tanks only above half pressure; "machines first" within one push wasn't enough, a tank still emptied the boiler. Blocks
  with a capability but no block entity (fluid pipes) must call `invalidateCapabilities` when they come and go, as vanilla's composter does.
- 2026-12-23: No extractor pipes any more (Anton). The mechanical actuator pulls items and fluids and needs a shaft; the player sets the force in steps of two,
  because taking "whatever power is left" would make two of them fight over it. Pipe materials stand for functions: stone slow, bronze plain, gold fast, iron
  one way, diamond sorts. A sorted item never goes elsewhere, even if its goal is full. Old worlds get plain pipes for extractors through registry aliases.
- 2026-12-23: The steam drill is a multiblock (derrick of iron bars) that takes every ore 7 blocks around a hole, instead of digging a 3x3 shaft that gave mostly
  cobblestone. It scans one layer (225 blocks) each time it gets a block deeper, never in between. Its bottom is the first block that can't be broken.
- 2026-12-23: The trip hammer is a multiblock (frame of bronze casing, one block thick) with a big visible head; 2 s instead of 3 s because it costs more.
  Machines without a screen use `MultiblockFeedback.check` when clicked.
- 2026-12-23: Coke oven: no screen, no fuel, one front, creosote out of a fluid hatch on top. When its tank is full it goes on and the rest is lost, because an oven
  that stops because of its waste is a chore. Hatches now also let fluids out; what they allow is up to the machine (`TankAccess`). Fire bricks are adobe blocks
  smelted once more, so there is no new brick item. Coke doesn't burn in charcoal hearths.
- 2026-12-23: The blast furnace is a hearth that burns coke (`HearthFuel`), so 1 iron + 1 coke = 1 steel falls out of the fuel bar. Steel tools are iron's textures with a
  palette, like flint. Steel gets tools, plates, blocks and shafts, but no chest, tank or armor: a tier on everything would be a grind.
- 2026-12-23: Beam engine = 8 steam engines = one large boiler, so there is no counting. It is the reason for steel shafts. A steam engine's steam follows its share of the
  work; for a single small engine that is still all or nothing. Moving parts of machines are drawn through `client/MovingPartRenderer`.
- 2026-12-23: Conveyor belts are kinetic parts without a block entity; what lies on them stays an ordinary entity, moved in `entityInside` on both sides. The network writes its
  speed into the block state (`KineticPart.SPEED`) and `KineticPart.load()` is the power a part without a block entity takes. Machines lay their output onto belts and slabs instead of
  throwing it (`Ejector`).
- 2026-12-23: Stamp mill: always 3 crushed from 2 raw, no luck and no washing. 1600 Nm at 2 rad/s, so steam or several windmills. Crushed ore is only a stand-in for raw ore. It
  shares `PounderBlock(Entity)` with the trip hammer, and `FacingMachineBlock` now tells players what a multiblock is missing.
- 2026-12-23: Fan: pushes and lifts entities, nothing else (no smelting or washing in its air). It has a ticker only while it turns, on both sides, because clients move their own
  player. Machines that face all six ways extend `DirectionalMachineBlock`.
- 2026-12-23: Lift: one block wide, and you ride the cage like a minecart. Moving platforms you stand on jitter and drop people when the server lags; a vehicle is vanilla's own way.
  The winch does all the work and saves the direction, the cage is an ordinary saved entity that discards itself unless its winch claims it. Two stops only.
- 2026-12-23: Harvester and tree saw. The harvester fits vanilla's 9x9 field with water in the middle. The tree saw only fells what has natural leaves, and tells trees apart by the
  leaves' own distance count. Both share `GathererBlockEntity` with the drill: break, hold, eject, need no power while full.
- 2026-12-23: Gear. The backpack is a stack with vanilla's container component and `ChestMenu`; its own slot is locked while open. The diving helmet uses `LivingBreatheEvent`. The rock drill
  takes steam in mB (`FluidHandlerItemStack`), only from boilers and tanks, never gives it back. Our first own sound (whistle) is made by a script, `scripts/sound/`, not downloaded.
- 2026-12-23: Review of the steel batch. Lift: vanilla lets riders out anywhere and has no floor under a cage, so stepping in means riding, `EntityMountEvent` refuses to let you out over the
  shaft, and logging out puts you at a stop. Tree saw: refuses whole clusters that look like a building (logs beside the trunk's foot, or more than 4 far from leaves). Not fixed: a fluid
  hatch shared by two machines serves one of them.
- 2026-12-23: Trains. No springs or pulling between carts, which jitters and derails: the first cart moves with vanilla's rail code, and every other cart is put on the recorded way of the first,
  1.6 blocks behind the one before it (`Train`). Going backwards, the last cart becomes the first. Couplings are a synced attachment, so any mod's cart works. A train with a cart in an
  unloaded chunk stands still. `AbstractMinecartMixin` stops carts of one train from pushing each other. A driving locomotive keeps 3x3 chunks loaded.
- 2026-12-23: Stations need no loader blocks: hoppers work as in vanilla, and actuators reach carts on a rail through NeoForge's entity capabilities (`Neighbours` with a cart capability). A
  station only watches whether the cargo changes. At a dead end the locomotive turns round, so a single track is a line. Steel rails have no corners, because fast carts leave them.
- 2026-12-23: A routing rail only gives redstone; the junction stays vanilla's. It keeps its signal until the next train, so a train can't switch the junction under its own carts.
- 2026-12-23: The tunnel bore is a `Locomotive` that digs where the rails end, with rails and filling from its chest carts. It breaks blocks through `Digging`, like drill, harvester and tree
  saw, so claims are respected. It never breaks blocks with a block entity.
- 2026-12-23, from a review of the trains: all locomotives of a train start, stop and pull together. Going through a portal takes a cart off its chain. The chunks a locomotive kept
  loaded are given back when it isn't there a minute after the world has started. Machines also ask before they place blocks (`Digging.place`). Known and left: a chain is lost when its
  second cart is not loaded while the first one is broken.
- 2026-12-23: Electricity (M7), talked over with Gemini. Watts, volts and joules, honest with the shafts: a dynamo makes 3/4 of torque times speed. Two voltages, 100 V and 1000 V.
  - No limit for the current in a cable (Gemini's point): it would throttle whole workshops for a reason nobody sees. Loss alone, 1% or 0.1% for each block, is what makes 1000 V worth it. It is counted from
    every source by its share, so a small dynamo next to a machine can't hide that the power comes from far away.
  - Too little power makes machines slower instead of stopping everything as on a shaft: progress is counted in joules, so this needs no rule of its own.
  - `ElectricPort` is our own NeoForge block capability, no FE. One network runs once a tick, started by its sources and storages; a net without them costs nothing.
  - The dynamo has a store of 2 seconds with a gap between on and off, so it needs torque only while something uses power, and doesn't flicker.
  - The electric furnace smelts iron: whoever has steel has made enough iron in bloomeries.
- 2026-12-23: Battery tools: `EnergyItem` for everything with a battery, `PoweredToolItem` for tools that run on something (the rock drill moved onto it). Charging happens in the accumulator, no charger of its own.
  The chainsaw breaks each log as its player, so claims and spawn protection hold; tree and house are told apart by `Trees`, shared with the tree saw.
  The jetpack moves the player on the client, like all movement in vanilla. The server hears only "on" and "off", uses the energy itself and resets the counter that kicks for floating (accessor mixin, no other way in).
- 2026-12-23: 1000 V. The voltage of a net is that of its strongest source; machines for less blow up, machines for more do nothing. An idle alternator already counts, so a mistake shows at once.
  `ElectricBlock` is the base of blocks with a port, `GeneratorBlockEntity` of dynamo and alternator. The Power Terminal holds the energy and is the source, so the reactor can use it as well.
  Lightning is one small packet with two ends; the client draws the zigzag itself (dust particles looked like a dotted line). A casing recipe gives 2, because the alternator takes 10.
- 2026-12-23: Quarry: the frame and the head are only drawn, so nothing has to be cleaned up when it is broken or its chunk unloads. Landmarks as in BuildCraft, because everybody knows them. It doesn't keep chunks loaded: its power
  has to come from loaded chunks anyway. Every block costs the same, so nobody needs to think about hardness. No gates for pipes: the motor on an actuator does it.
- 2026-12-23: Reactor: heat is counted for each rod by itself, so channels in a cold corner can't cool a hot middle (Gemini's point). No waste, no enrichment, no control rods: redstone stops it. Excess steam blows off, so only a bad core or
  no water leads to a meltdown, never a full battery. The meltdown is a crater of about 9 blocks, not IC2's; Gemini wanted a config switch for a bigger one, left out: one behaviour is enough. The screen counts the core itself with
  `ReactorCore`, so nothing about it needs to be sent. The turbine makes the alternator unnecessary for large boilers, on purpose: it comes later and costs more.
- 2026-12-23: Teleporter: always in pairs, because a list of names would need a screen. A player starts it by standing on it, animals and items only with redstone, or every chicken would cost 50 kJ. It loads the other place like a portal.
  Minecarts don't go, they belong to trains.
- 2026-12-23: Force field: a ball of 16 blocks that only stops monsters, their shots, and explosions from outside. Not other players: that is for claim mods. An explosion inside still breaks everything, or it would make the reactor harmless.
  Review of M7: a block's power limit now holds for all cables that touch it together; a quarry keeps its size when the landmarks are picked up.
- 2026-12-23: Automatic workbench: one grid that remembers what lay where, instead of a separate blueprint and store (BuildCraft) or slots to lock (vanilla's crafter). It takes power only while it crafts, and tools stay in their slot.
  No flywheel: machines need the same power all the time, so there is nothing for it to even out.
- 2026-12-23: World anchor: ender pearls instead of electricity, so that it also serves steam and trains; the pearls are what limits how many a server has.
- 2026-12-23: Oil wells are finite and only on land. They don't burn: a lightning bolt would empty one before anybody sees it. The pump stays the one from the steam age, but has a hose now; it also takes lava. It finds the liquid once with a flood fill of at
  most 4096 blocks and then works through that list from the top.
- 2026-12-23: Refinery: tar that has no room is burnt off instead of stopping it (a second output that blocks the first is the most common annoyance in tech mods). Diesel is worth 1 MJ a bucket, so one refinery feeds almost three generators.
  Fluid hatches give fluids to whatever stands next to them (`FluidHatchBlockEntity.push`) and take buckets. Each fluid with a block and a bucket is one `Liquid`.
- 2026-12-23: Diesel locomotive: 1.5 times the speed the rail allows, but never more than 0.95 blocks a tick, or it could jump over a station or signal. Only the first cart's speed counts. Asphalt uses vanilla's `speedFactor`.
- 2026-12-23: A force field projector that is loaded but not ticking still protects: accepted.
- 2026-12-23: Nuke: vanilla's explosion does everything in one tick and drops every block, so `Crater` works in steps: 31,000 rays grow a block a tick, then the rim gets its updates. It posts NeoForge's explosion events for each step, so force fields and
  claim mods protect as usual. Nothing drops. Shears disarm it (NeoForge's `SHEARS_DISARM`). Dynamite and industrial TNT count stone as much softer, or they would be no use for mining.
- 2026-12-23: The tank of a machine is a `SavedTank`, which marks the chunk whoever changes it. The pump stops for 10 seconds when it isn't allowed to take a block.
- 2026-12-23: The mining laser hits at once instead of shooting a slow projectile, stops at every block entity so that nobody shoots their own machines, and has no exploding mode (that is dynamite's job).
- 2026-12-23: Filler: no screen and no inventory of its own, it works with the chests around it; it goes through its space once. Flatten leaves caves alone, or it would swallow stone without anybody seeing why. `Landmarks` finds the marked space for it and the quarry.
- 2026-12-23: Solar panel: 200 W at noon, two thirds of a dynamo on two water wheels: for lamps or an outpost, not instead of steam.
- 2026-12-23: The manual shows `docs/wiki` itself: the build copies the pages into the assets, `Manual` reads the bit of Markdown they use, and `ManualTests` checks every link and that recipe tables name real items. No Patchouli: it needs its own copy of every text.
  The first manual is the reward of the root advancement (vanilla's own way).
- 2026-12-23: A nuke that is saved halfway keeps all its rays, and asks the explosion events also for its fire and for whom it hurts.
- 2026-12-23: The big gate is a roller shutter, not a 3x3 sliding door: every block of it only has a state (open, top), so nothing moves, and a gate can have any size. One signal anywhere opens all of it.
- 2026-12-23: The gauge has no block entity: the needle is a block state, read again every 10 ticks by a scheduled tick. What it reads is in `Reading`; a block entity that knows better than its capabilities implements `Reading.Source`.
- 2026-12-23: Radios keep what each transmitter sent last in a `SavedData` per dimension, so unloaded ones stay on the air. Receivers follow with a scheduled tick, never within the same call: a loop of radios can then only blink, not recurse.
- 2026-12-23: The ore scanner gives numbers and heights, never places, and counts by the palettes of the chunk sections, not block by block. It groups ores by their `c:ores/...` tag, so ores of other mods work.
- 2026-12-23: The steam cannon lights explosives through `Explosives.light`. A player it shoots takes no fall damage down to the cannon's own height, by the mechanism of vanilla's wind charge.
- 2026-12-23: The hot air balloon stays (Gemini would have left it out): one entity the size of a tall boat, moved by the pilot's client with vanilla's own vehicle packets, so no code of ours goes over the network. It says it has no gravity, or servers that forbid flying would kick the pilot.
- 2026-12-23: Signals look at the rails ahead only when a train asks, instead of keeping stretches in memory (Gemini's idea was a cache that rail changes invalidate). For stretches that aren't loaded from end to end, `Signals` saves which signals trains went between and which stretch each has entered. Rails that aren't loaded and that no train has passed yet count as free.
- 2026-12-23: Crates show pipes and hoppers one stack in the first slot and an always empty second slot, not the real number in one slot: vanilla's hopper takes a slot at its limit for full, and other mods save what they see in a slot. Three sizes, no filter for what is too much (Gemini wanted one).
- 2026-12-23: Clicks on a crate's front go through `LeftClickBlock`, which comes before vanilla's checks for reach and spawn protection, so the crate checks both itself.
- 2026-12-23: The logic plate extends vanilla's `DiodeBlock` and keeps everything in its state, also whether there was a signal before; every change goes through a scheduled tick. No counter: it would need a second input for the reset, and a number to show.
- 2026-12-23: The matter fabricator copies an item that stays in it, instead of making a "matter" item with crafting patterns: one block, one recipe type (`rttc:copying`), and JEI shows it all. Every round costs the same 4 MJ, the recipe
  says how many copies that gives. Fuels, uranium and netherite are left out. Watts go to the screen in two halves, because menu data only has 16 bits.
- 2026-12-23: Ruins are one vanilla jigsaw structure with a single piece from a pool. `RuinProvider` draws the structure files from text at datagen, a processor list ages them. `size` must be 1: with 0, vanilla places nothing at all, and `/locate`
  searches forever. The loot helps with the first machines, but no step of the progression can be skipped with it.
- 2026-12-23: Machines without a screen implement `Described`: one line about how they are doing, for a right-click and for Jade alike. It replaced a dozen copies of the same `useWithoutItem`. Asking must not change anything, a test asks every block.
- 2026-12-23: Redstone cables hold their signal in the network, not in their block states: a change doesn't touch the blocks. They settle once at the end of a tick (`SettlingNetworks`, which shafts use as well), so no loop can run away.
  While they listen they are silent themselves, and what dust says counts one less, or the two would keep each other on for ever. They give no strong power, so nothing passes through blocks.
- 2026-12-23: A zip line is an invisible seat that moves along a fixed curve (`ZipLine`, the same for the drawing and the ride), no physics. Both posts know a rope; one whose partner went away while it was unloaded notices at the next click.
- 2026-12-23: The magnet pulls only what can be picked up and fits, five times a second, and respects `PreventRemoteMovement`, the flag other mods put on items that must stay. The ender pouch opens vanilla's own ender chest, so there is no storage of ours to lose.
- 2026-12-23: Gauge, display board and alarm share `machine/HangingBlock` (flat things on the side of a block). A board is linked with the item itself (sneak-click, then hang), not with another tool. The alarm's sound is played by the server every two seconds, like the reactor's warning, rather than looped by the client: nothing to leave hanging when a chunk unloads.
- 2026-12-23: Weather rockets are vanilla projectiles that always fly up. They fall back as an item where they can't work: a roof, another dimension, or `doWeatherCycle` off, which an admin set on purpose.
- 2026-12-23: The bunker is one template with its shaft in the middle, because a jigsaw piece takes the height of the ground at its middle. A structure of its own (own set and rarity), but drawn and placed like the ruins.
- 2026-12-23: The recycler takes 8 of one item for a scrap instead of IC2's chance of one in eight: the same on average, and it fits the shared machine. Scrap doesn't speed up the matter fabricator (Gemini's idea); one use is enough. The charging pad ticks like a pressure plate, only while somebody is on it.
- 2026-12-23: Review of M13: a redstone cable also weakens dust that it hears through a block, and a cable of more than 512 parts is dead like the other networks. Of the two posts of a zip line only the one that sees the other gone drops the rope.
- 2026-12-23: Neon tubes need no electricity: they are decoration, and a hundred consumers on one cable would be a nuisance. Land mines break no blocks, so that a creeper chase doesn't cost the garden. Blocks in 16 colours are registered with `ModBlocks.inAllColours`.
- 2026-12-23: Blueprints: the item has only an id, the size and a list of what it needs; the blocks are in a `SavedData` file for each blueprint, like vanilla's maps. Of block states only a list of properties is kept (facing, half, shape...), because everything else could be worth something (grown crops, full cauldrons, glow berries). Fences and walls join by themselves when they are placed. The builder doesn't dig, and leaves out what is missing until the end instead of stopping at the first block. It shares `AreaMachineBlockEntity` with the filler.
- 2026-12-23: The sentry gun shoots real arrows out of its slot, made the way a dispenser makes them, so every mod's arrows work. It tells the clients where it aims with block events, only when it shoots. `Targets` finds monsters for it and the Tesla coil.
- 2026-12-23: The steamboat is vanilla's boat with a chest, with more push while it burns coal out of that chest. No water tank and no screen of its own. Its deck is above the water line, so it needs no water mask.
- 2026-12-23: Electric clothes use vanilla's attributes through `ItemAttributeModifierEvent`, only while charged, and drain at most once a second, or the stack would be synced all the time. Everything worn with a battery is a `PoweredArmorItem`.
- 2026-12-23: The sprinkler wets 8 random places a second instead of going through its field. Whistle and calliope share `BlownBlock`.
- 2026-12-23: From the review of M14: the id of a blueprint is a hash of its blocks, so copies of one building share a file. The sentry hurts what touches its muzzle directly, because an arrow never hits what it starts in.
  Paintings stay hand-written JSON, made by `scripts/art/paintings.py` together with their pictures.
- 2026-12-23: The keypad's buttons go to the server as vanilla's menu buttons (as in the enchanting table), and the client only hears how many digits were typed. There is no owner: whoever breaks it can set a new code, like with everything here.
  Food is canned in a crafting grid, not in a machine, so the Automatic Workbench does it too. The nine clocks of a big one know their place from a block state; nothing ticks.
- 2026-12-23: Power lines are part of the cable network: `BlockNetwork.farParts` gives parts that don't touch. A wire counts only if both ends know it, so one whose other end went while it wasn't loaded carries nothing.
  Losses go by the shortest way with weights, no longer by the number of parts. Ropes and wires share `rope/` (`RopeEnd`, `RopeItem`, `RopeLine`, `client/RopeRenderer`).
- 2026-12-23: From the review of M15: several sprinklers over one field add up, each for its own water. At point-blank range the sentry does an arrow's plain damage, without the effect of a tipped one.
- 2026-12-23: The level crossing's arm only warns: a collision shape that reaches over several blocks isn't found by the game, and blocks put there for it could be left behind. Its countdown is in the block state, with scheduled ticks, so it costs nothing while open.
- 2026-12-23: The flood gate lists its places once, lowest first, and looks at most at 16384 blocks. `machine/Launching` is shared by steam cannon and launch pad.
- 2026-12-23: The feeding trough uses no AI of its own: it sends two animals to itself and lets vanilla do the rest once both are there. It feeds them only together, so one alone behind a fence doesn't eat everything up.
- 2026-12-23: The paint sprayer finds the colours of a block by name and only takes blocks of which there are all 16, so red sandstone stays red. Blocks with a block entity are left out.
- 2026-12-23: Records are vanilla jukebox songs (hand-written JSON next to the paintings), so they work in every jukebox. The tunes are our own, notes in `scripts/sound/records.py`. The phonograph uses vanilla's `JukeboxSongPlayer` and only ticks with a record in it.
- 2026-12-23: The radar looks once a second and sends its dots with the block entity's own update, only when they have changed. 8 blocks up and down, or every cave would set off the alarm.
- 2026-12-23: The passenger tube carries the player with an entity of its own like the zip line does (both extend `machine/Carrier`), lying down (NeoForge's forced pose), because pushing a player through it would fight with their own game's prediction. No power needed: it only takes people.
- 2026-12-23: The monster machine takes what a monster drops (data map `rttc:monster_bait`) instead of a caught monster: nothing about an entity has to be stored, and packs can add more. It needs no player and no dark, but 40 kJ for each, and stops at 8 of a kind.
- 2026-12-23: Every item pipe can say how much goes through it, but it only starts to count when a gauge or a board asks, so that the others pay nothing.
- 2026-12-23: Experience: 20 mB a point, as in most mods. Points are counted from the level and its bar, not from vanilla's total, which also keeps what was spent. The drain takes orbs with `stepOn`, so it never ticks.
- 2026-12-23: A neon sign gets its text from a name tag instead of a screen of its own: no packet, and vanilla's anvil already limits the length.
- 2026-12-23: A carrier (tube, zip line) tells the player's own game itself where they got off: vanilla only does it when the vehicle is still there a tick later.
- 2026-12-23: Parcel orders are a data map on items (`rttc:parcel_orders`: how many, how many emeralds). A minute between two orders and the small numbers keep it from being an emerald machine; the office waits with a scheduled tick, not by ticking.
- 2026-12-23: A gauge reading may bring its own big text for the display board (time of the next train, items a minute); without one it is the percentage. A station's timetable is only what it has seen since the level was loaded.
- 2026-12-23: The Moon rocket isn't made of blocks and has no entity: Mission Control keeps a phase and the time it began, and its renderer draws the rocket from that. So a flight goes on in unloaded chunks and over a restart, and nothing can get lost. The rocket is built once and only the supplies are used up, or nobody would fly twice.
- 2026-12-23: Road car: the driver's own game moves it, as with vanilla's boats, but it always goes where it points (no drift) and climbs a block like a horse; boat physics would hang on every slab. What makes a road fast is the speed factor of the block, so it needs no list. It pushes, it doesn't hurt: running over people would only be a weapon.
- 2026-12-23: Items that put down a vehicle are `machine/VehicleItem`. What the vehicle keeps is in vanilla's `ENTITY_DATA` component.
- 2026-12-23: Parcel orders of things that villagers sell pay less than those cost, or one could trade in a circle.
- 2026-12-23: **The Moon** is a data-only dimension (`rttc:moon`, noise generator, one biome), with our own feature for craters. The time is fixed at noon and `MoonSky` draws black, stars and the earth, so light and solar panels need nothing special. Air is a `LivingBreatheEvent` listener before the helmet's; only the server knows where there is air (`AirSupplies`, not saved, whatever makes air reports once a second), so the client never counts down by itself. No airtight rooms: a radius is casual and costs nothing.
- 2026-12-23: Travellers sit in a `RocketSeat` (a `Carrier`) and change dimension when Mission Control's flight is out of sight. The way back is a capsule that nobody can break, so nobody is stuck. Climbing out on the way up brings one back to the pad instead of letting them fall. GameTests have no moon (their server only makes the flat preset), so the trip itself was checked in the real game.
- 2026-12-23: The **wrench** asks two block tags, which datagen fills from what our blocks can do (a facing or an axis; a block entity, shaft, pipe or cable). Fronts of multiblocks, what hangs on a wall, chests and shutters are left out: turned, they would lose what they belong to. It works in `onItemUseFirst`, so no block needs to know about it, and takes blocks down through the player's own `destroyBlock`, so protection works as for mining.
- 2026-12-23: The **moon field** gives a mob effect like a beacon, instead of changing attributes itself: vanilla ends it when somebody leaves or logs out. It shares `AreaMachineBlock` with the life support.
- 2026-12-23: **Moon ruins** are a second pool for the ruin system. Craters look for structure references in the chunks at their four corners and leave them out, because the ground of a structure is measured before any crater is dug.
- 2026-12-23: Review of M20 and M21: water breathing doesn't count on the Moon (a turtle shell would have given endless air). On the client air is only counted down for the last breath, so life support under water shows right and drowning still makes bubbles. Mission Control refuses on the Moon. Car and diesel locomotive share `DieselTank`.
- 2026-12-23: **Ender crate and tank** have no block entity: the channels are one `SavedData` in the overworld, and the block only offers them as a capability, by its colour. So nothing can be lost or doubled with the block. Public for everybody, as Ender Storage was in Tekkit. A change of colour invalidates the capability.
- 2026-12-23: The **grappling hook** is an entity that only knows its owner. The owner's own game sets their speed, as vanilla does with a riptide trident, so walls stop them; the server ends it after 3 seconds or when they get no nearer, before vanilla would kick them for flying.
- 2026-12-23: The **disco floor** is an animated texture with four variants, chosen by position. No ticks and no block entity.
- 2026-12-23: The **hang glider** works as the jetpack does: the player's own game steers, the server takes the fall away, and only once they are slow: from a fast fall that takes 5 to 7 blocks, so it must be out before the ground is near. It sinks 0.08 blocks a tick: with less than 0.031 the server would kick them for flying. No durability: it only makes the way down nicer.
- 2026-12-23: The **lightning collector** listens for the lightning itself (as it joins the level), not for the rod, which any redstone trick could switch. 500 kJ for a strike: in a storm that is about as much as a diesel generator, and nothing without one.
- 2026-12-23: The **lava generator** makes 100 kJ of a bucket, a tenth of diesel: lava is free in the Nether and from dripstone.
- 2026-12-23: The **wrench** only works from the main hand: vanilla asks the main hand's tool what a block drops, so from the other hand machines vanished. After turning something that gives a signal it updates what is around, and Quarry (before it began) and Builder start over on their new side.
- 2026-12-23: The **builder's wand** uses the block's item once for each place, as the player would by hand: so claims, events, sounds and rules for placing all work without code of ours. Not for blocks with a block entity.
- 2026-12-23: The **horn** is a packet without content; the server looks what the player rides. The smoke machine's fog is only on the clients (`animateTick`), so it costs the server nothing.
- 2026-12-23: The builder's wand asks `mayInteract` for every block, because the game only asks for the clicked one (spawn protection, world border). The grappling hook remembers the item that threw it, or switching the slot would save it from wearing out.
- 2026-12-23: Anton reviewed everything that was built in the long session. The points and their order are in `PLAN.md` (R1 to R9); they replace older decisions where they differ (refinery, harvester and tree saw, diesel generator, extractor pipe, airtight rooms).
- 2026-12-23: Item pipes draw two more pixels in front of a chest (`ItemPipeRenderer`), because a chest is smaller than its block. In the renderer and not in the block state: a third value for each side would make 729 states for each pipe.
- 2026-12-23: Known and not ours to fix: with Sodium 0.8.13, chests (vanilla ones too) are drawn dark after loading a world until the first animal or other entity comes into view. Without Sodium it does not happen. Not tried: Sodium without RTTC.
- 2026-12-23: Extractor pipes are back (Anton), like BuildCraft's wooden pipe: the pipe sits at the chest, and the actuator at its side is the engine. What it takes only goes on into other pipes, and the fluid network doesn't push
  into tanks next to one. The actuator still moves things by itself as before, for old worlds and because it is what loads and empties carts. The ids are `wooden_pipe` and `wooden_fluid_pipe`: the old names are aliases for plain pipes.
- 2026-12-23: Hardened Glass draws a bar along each edge that isn't shared with more of it (multipart model, six properties like a pipe), so it needs no mod for connected textures. Plain glass stays valid in the multiblocks, for
  machines that already stand. Reinforced Glass is something else: no explosion breaks it.
- 2026-12-23: Crates for copper, bronze and diamond. Each is still made from the one before, so an iron crate now needs a copper one first.
- 2026-12-23: Locomotives are closed carts as long as vanilla's (Anton: the old one looked like a toy), and share their tub, frame and wheels. The tunnel bore has its own body, nearly as big as its tunnel; only its looks changed.
- 2026-12-23: In a block model, anything above 16 pixels needs `largeBox` or `turnedBox`: `box` takes its texture from the place in the block and gets something of another texture out there.
- 2026-12-23: From the review of R2: an extractor pipe takes nothing without a pipe to lead on; a fluid network counts the same tank once, since two ender tanks of a colour share one and liquid was lost when its room counted twice.
- 2026-12-23: Fluid pipes show what flows through them (Anton asked). A block entity on every pipe holds only the look: the network tells its pipes when something else starts to flow, and a scheduled tick of each pipe
  takes it away again some seconds (5 to 15) after the last of it. So nothing ticks in an idle line, and a steady flow sends nothing. Quarry, filler and tunnel bore now leave fluid pipes alone, like item pipes. The direction isn't shown, because a line may have several sources.
- 2026-12-23: Bricks: Kiln Bricks (adobe fired twice) for the coke oven, before the Nether; Fire Bricks for steel need blaze powder or magma cream (Anton: like in Railcraft). A fire clay gives a whole block, or 39 blocks would
  be 156 smelts. Coke ovens of fire bricks stay valid.
- 2026-12-23: Large boilers are a `BoilerTier` (bronze, steel, room for more) with one shape of 3x3x4, and heat up. A full one stays hot, or with little to do it would burn its coal cold. A 3x3x3 boiler from before misses its new parts and says which. The steel one feeds two beam engines or a steam turbine.
- 2026-12-23: The shearer is a box with a spinning roller of blades (Anton: the shears were overcomplicated).
- 2026-12-23: The steel boiler's firebox is of Steel-Encased Fire Bricks, like the bronze one's of bronze-encased adobe (Anton). The first large boiler is called Large Bronze Boiler; its id stays `large_boiler`.
- 2026-12-23: Every pipe for fluids has a pale yellow line, one pixel wide, along its edges, pipes for items have none. Copper and bronze look nearly the same, so the metal alone didn't tell them apart. Blue collars looked wrong (Anton); yellow is the wax that is going to seal them once there are bees.
- 2026-12-23: The manual shows pictures (`![caption](images/x.png)` on a line of its own). One in `images/structures/` is named after a controller: the web shows the file, the game leaves it out of the jar and draws the live
  `StructureView` that JEI uses, to turn and to take apart by layers, with what it needs beside it. A test wants every multiblock on some page. Pictures are PNG with few colours, 560 pixels wide.
- 2026-12-23: The wiki has a chapter for each age (idea, first steps, how it fits together, usual mistakes, when to go on), and the other pages stay the reference with all numbers. `_Sidebar.md` groups them under headings.
- 2026-12-23: Bees (Anton asked for them, "in a forestry way" but not copied): seven breeds with one clear strength each and nothing hidden, no queens, drones, genes or analyser. They breed in the world: two hives and an empty one close together.
  Wild nests are our own block because Classic worlds have no vanilla ones. No breed makes metals or mob drops, so mining stays worth it. Combs are vanilla's Honeycomb.
- 2026-12-23: Every Fluid Pipe needs beeswax: copper plates, glass and wax, 8 for one. Not bronze pipes and wax, because pipes for fluids stay copper. One nest gives enough for the first lines, so nobody waits for bees.
- 2026-12-23: Hives have no block entity ticker. A scheduled tick every 10 seconds looks at 605 blocks around, and only when there are bees in it and they are awake; an empty hive does nothing.
- 2026-12-23: World-gen of ours goes by `c:` biome tags: the Classic biomes are in those, but not in `minecraft:is_forest` and the like.
- 2026-12-23: Bees, second round (Anton): no skep, three homes instead: Beehouse (no frames), Apiary (1 frame) and the two blocks high Bee Tower (2 swarms, 3 frames, bronze). All are one `HiveBlock` with a `HiveTier`, one block entity, menu and screen. A multiblock may come later.
- 2026-12-23: Combs go into a centrifuge on a shaft, not into a furnace. `RecipeMachineBlockEntity` can have several outputs for it, each extra in a slot of its own. A breed's comb has an extra that technical players want; none of them is a metal. This replaces "no mob drops": Bee Glue and Saltpetre stand in for slimeballs and gunpowder, by a detour.
- 2026-12-23: Climate is cold, mild or hot by the biome's base temperature, without humidity. One step off means half speed, not a stop, so that all wild bees can be bred at one place.
- 2026-12-23: A Bee Tower keeps at most one young swarm of a kind among its combs, so that it never clogs, and needs no switch for breeding.
- 2026-12-23: Hives are of wood, also the expensive one (Anton: metal belongs in its recipe, not in its looks). The slots for combs form a comb themselves: 3, 5 and 7. The centrifuge is a wooden box with glass, and a renderer turns six frames in it with the picture of whatever comb is inside.
- 2026-12-23: Fruit trees (apple, lemon, mango) are small, use vanilla's logs and aren't generated in the world: the first fruit falls out of leaves, and with an oak sapling it is a sapling. Every third leaf by its place bears fruit, so nothing has to be stored or searched.
- 2026-12-23: Tea comes from ferns, is picked like sweet berries and is brewed in the coffee machine, so there is no second machine for drinks. It is the opposite of coffee: it takes bad effects away.
- 2026-12-23: The big farm is the **Cultivator**: one multiblock tower instead of a machine per kind of plant. The field is square and has four quarters that are as large as each other; the item in a quarter decides what it becomes, so there is no switch for modes. Harvester and Tree Saw are removed (Anton).
- 2026-12-23: The Cultivator visits one place at a time, never more than one in a tick: a larger tower and motors make it faster, up to 20 a second. Growing faster is done with random ticks, as vanilla would, so every plant works without a special case.
- 2026-12-23: The Cultivator is a hollow tower of waxed adobe bricks, 5 high, in three fixed sizes, 3, 4 and 5 wide (7 looked too big), that set the size of the field and how fast it is (the user's design; replaces the roof add-ons and the boom). Hatches and modules take the place of any brick; the ring of diffusers is what one recognises it by.
- 2026-12-23: Multiblocks can have several fixed sizes (`MultiblockController.sizes`) and walls with options (`MultiblockPattern.Builder.wall`). Still only fixed shapes. An unfinished one is compared with the size of which most is there.
- 2026-12-23: An Energy Hatch has its own small store that the controller empties, like the Power Terminal the other way round: cables always connect, and too many volts only destroy the hatch. Fluid and item hatches hold nothing; the Cultivator tells them that they are its own.
- 2026-12-23: Fruit trees in the Cultivator are cut at first, or picked, by a button for each quarter in its colour: the sapling can't tell what the player wants. Only for trees that we know how to pick. All other saplings, also from other mods, are cut for wood.
- 2026-12-23: Plans of the Cultivator end only by a player's hand. Pipes may refill a quarter with what it has already, never decide it. A quarter without room waits alone, and one kind of item takes at most 3 of 9 slots, so seeds can't clog it.
- 2026-12-23: **Round 6, power**, talked over with Gemini. The diesel generator became the **Diesel Engine**: fuel makes motion, and an alternator makes electricity from it. 16000 Nm, although Gemini wanted 8000: less can't turn the alternator. It burns 48 mB a second for that, so a bucket is worth as much as before. Old ones become engines by a registry alias and only miss one casing.
  Taken from Gemini: solar panels are kept from cables where they connect, not by a voltage; the reactor that exists keeps its 5x5 places and gets a smaller and a larger one beside it; no new Overworld ore for the magnets.
- 2026-12-23: **Better dynamos** are the same block with another `DynamoMagnet`: 400, 1000 and 2000 Nm, so 5, 2 or 1 of them on a steam engine, and 75, 80 and 85% efficient. The alternator with good coils must stay better than eight of the best. Cobalt and neodymium are chance extras of the macerator (Anton agreed), not ores: worlds that are explored already have everything.
  Extras of recipes moved from the centrifuge into `ProcessingRecipe`; an electric machine can have a second output slot, and the menu tells the client how many slots there are.
- 2026-12-23: **Coils of the alternator**: copper 75%, gold 85%, superconducting 98% (Anton: the bearings still lose some, as in real ones), counted one by one when the shape is looked at (`MultiblockWatch` has a hook for that). The best one needs copper, neodymium and a Moon Crystal: Anton's joke about a REBCO coil, without a bismuth ore. An Electric Motor takes 5 kW for 4 kW, so even with these nobody gets energy for nothing.
- 2026-12-23: **Rotors of the steam turbine**: an item in the controller, kept as a block state, so the renderer needs no packets. Bronze 96 kW, steel 110 kW, later one of Moon metal; the ceiling is 128 kW, what beam engines could make of the same steam. The Builder copies turbines without a rotor.
- 2026-12-23: **Inverter**: panels are plain blocks without a block entity and form a `SolarField` (a `BlockNetwork`, never through their glass). Inverters at it ask every 2 seconds what it makes and share it, 10 kW each. Cables don't connect because a panel has no `ElectricPort`; the inverter has one only at its front (Anton: one side with the copper emblem is the output). No screen, a right-click tells everything.
- 2026-12-23: **No rules for old worlds** while the mod is in beta (Anton): no aliases, no migrations. The ones for the extractor pipes, the diesel generator and turbines without a rotor are gone.
- 2026-12-23: **Power lines** have 10,000 V (`Voltage.LINE`, 0.01% a block) and are apart from cables where they connect: a cable asks for `ElectricPort.CAPABILITY`, an insulator for `ElectricPort.LINE`, and only a line transformer has the latter. It shares its block entity with the ordinary transformer, 200 kW, redstone says which end sends. It is a multiblock (Anton): three coils on an iron core, copper keeps 95%, gold 97%, superconducting 99.5%, so with copper a line beats a cable from 100 blocks on. The small transformer stays one block without loss. Wires are 2 pixels thick (Anton).
- 2026-12-23: **Reactor sizes** 3, 5 and 7: `ReactorCore` always has 7x7 places and smaller reactors use the middle, so a core survives when its reactor grows. Best cores found by a search: 32, 124 and 256 heat (53 are one turbine). Blast 1.8 for each block of width, so 5x5 keeps the 9 it had.
- 2026-12-23: **Every machine but the crudest has a screen** (Anton). One shared panel (`machine/Panel`, `PanelMenu`, `PanelScreen`): the machine lists its slots, gauges and buttons, the server sends what they show, only to who looks and only when a pixel or a word changes. It opens like a furnace, with anything in the hand; sneak to place blocks against a machine. The sneak-click shortcuts became buttons and slots. Without a screen: bellows, fan, winch, millstone, wheels, shafts, cables, trough.
- 2026-12-23: The **lightning tower** replaces the lightning collector. Three sizes calculated from one curve, 1.5/5/12 MJ a strike times what its coils keep (their watts of an alternator's 3200). Between strikes 45 s at sea level down to 25 s from
  200 blocks up: less spread than first planned, so that a mountain helps but isn't needed. Only the highest of the loaded towers within 64 blocks works (Gemini's point: else people pack them side by side). A strike is there for 2 s, then lost;
  ordinary cables get 1 MW out of it. That limit is the tower's port, not the cables', so the network code still knows no limits. Large tower in a storm without end (rockets are cheap): about 340 kW, less than a 7x7 reactor.
- 2026-12-23: **Superconducting cable** has a port of its own (`ElectricPort.SUPERCONDUCTING`), like the power lines, so it needs no limits in the network code and never mixes with copper. Being cold belongs to the whole network, not to blocks: a
  Cryostat pays 1 mB of nitrogen a block for each second. Air and nitrogen are fluids that only exist in tanks and pipes, like steam. Gemini wanted to drop the compressor; Anton had asked for it, so it stayed as one simple block.
- 2026-12-23: **Battery bank**: the controller only counts cells, its terminals are the ports. Each terminal offers its share of the charge, or two on the same cables would sell it twice. Sodium comes from dried kelp and lithium from
  clay (electrolyzer), so no new ore. No electrolyzer recipe for neodymium: nothing it could come from is easier to get than uranium ore.
- 2026-12-23: After Anton's look at it: the **lightning tower** is copper (blocks and a scaffolding of our own) on arches, with its controller under the tip. The **cryostat** is a part of the cable (`CableBlock` with an axis) instead of a
  block beside it, and its cable has a temperature (`Cooling`): worked out only when somebody asks, so it costs no ticks. The limit falls with the square of the temperature, as a real critical current does; 20 MW lets the largest strike through.
  The panel system got **graphs** for its screen. The coils in machines need no nitrogen (casual); the electrolyzer stays and can split water later.
- 2026-12-23: Too much current **quenches** a superconducting cable (120 K, nothing flows) instead of being cut to the limit; for that a strike leaves the tower as a pulse, twice the average at first, instead of all at once. The graphs
  tremble on purpose, more under load: only what the cryostat's screen shows, never the real temperature.
- 2026-12-23: **Distillation tower** (R7), talked over with Gemini. Each level only adds: nobody should lose diesel by building higher. Its idea: anything but tar without room stops the tower, because wells are finite, and a button burns it off
  instead. Hatches may be on any side; the tower claims them, so they need no search over ten blocks. Against its advice the liquids are shown (we had the drawing), and old worlds don't count. The **refinery** stays, but makes rocket
  fuel of kerosene, 1:1; an oxidizer can come with the electrolyzer in R9. `RefiningBlockEntity` is what both share. **Gas** goes into large boilers: 1 mB is a tick of a small boiler's fire, so one tower heats one bronze boiler.
- 2026-12-23: Anton on the distillation tower: corners of **steel beams**, not copper scaffolding, and it needs **steam** too: 50 mB a second for each level, so a small boiler is enough for four. Oil at the back of the foot and steam at its
  sides, so that no hatch has to tell two fluids apart.
- 2026-12-24: R8, balance. **Nuke**: twice as far (about 50 blocks of stone, 90 of air), so four times the rays, and at most 8000 blocks a tick, because a whole shell of that size at once would stop the server for a moment.
- 2026-12-24: The **sentry gun** needs our own Bullets instead of arrows, and 1 kJ a shot. They hit at once, like the Tesla coil, so all the aiming ahead is gone, and Endermen feel them. **Monster machine**: 1000 V and 16 kW, one in 4 seconds, up to
  16 of a kind, and diamond blocks and an Eye of Ender in its recipe. **Passenger tube**: 64 tubes far, one upwards counts as 4 (Anton: endless ones would make the lift useless); whoever runs out of air is back at the entrance, so nobody is
  stuck in a shaft. Counted during the ride, so nothing has to search the tubes beforehand.
- 2026-12-24: **Oxygen and sealed rooms**: the electrolyzer splits water buckets and moon dust into piped oxygen (excess escapes so a full tank never stops it), and the **Oxygen Vent** floods up to 4096 blocks with vanilla's `Shapes.mergedFaceOccludes` plus `#rttc:airtight` for pipes, cables and shafts through walls, keeping air for 10 seconds when a door opens.
- 2026-12-24: **Moon Dust to titanium**: the Mixing Tank extends `RefiningBlockEntity` (hatches anywhere in bottom/top except bottom middle; `HatchBlockEntity.find` shared by fluid and item hatches; saved dust remainder), titanium dust smelts in furnaces and blast furnaces, and the Titanium Turbine Rotor makes 122 kW.
- 2026-12-24: **Volt Suit** (`PoweredSuit.Tier`, built for Eclipse/Nova to follow): uncharged pieces use leather stats on the material and `ItemAttributeModifierEvent` adds diamond armour and toughness while charged; `LivingDamageEvent.Pre` takes 20% off post-armour hits and drains `1000 * d * (1 + d / 20)` J for the damage before armour, without what a shield or the invulnerable moment kept off; nothing ticks.
- 2026-12-24: **Electrolyzer takes fluids**: `ElectrolyzingRecipe` takes an item or a fluid (validated in the codec) with optional result, extras and oxygen; `RecipeMachineBlockEntity` gained `findOther`/`takeOther`/`otherInputChanged` hooks, and the electrolyzer caches fluid recipes per `RecipeManager`, prefers items over liquid, accepts buckets via `MachineFilling` on `ElectricMachineBlock`, and replaces the water-bucket recipe with piped/bucketed water plus Lunar Solution -> titanium/neodymium piles.
- 2026-12-24: **Eclipse Suit** (`PoweredSuit.Tier.ECLIPSE`): netherite charged stats (+0.1 knockback resistance per piece) and 40% reduction; upgrades from Volt via `UpgradeRecipe` (now matching same-family items so a filled Glass Tank isn't copied); chestplate holds 2000 mB oxygen in `ModDataComponents.FLUID` via `FluidHandlerItemStack` (`ElectrolyzerBlockEntity.bucketTank` now exposes `fluids` so right-clicking it fills oxygen), breathed through `Moon.onBreathe`/`breathe` at 1 mB/s and auto-refilled at 20 mB/s in an active `OxygenVentBlockEntity` room via `AirSupplies.ventAt`.
- 2026-12-24: **Large launch pad and rocket**: `MissionControlBlock` gained a 7x7 second size with two back fluid hatches (either hatch routes rocket fuel and oxygen into the right tank), all rocket differences live in one `Rocket` enum (`SMALL`/`LARGE`, 1.5x scale, 50 kW charge rate via `StorePort.rate()`, 2 independent `RocketSeat` entities), switching pads while `ON_THE_PAD` keeps overlapping parts and drops the rest in front while in-flight size never changes, and `MultiblockTrigger` gained an optional `size` field for `big_rocket`.
- 2026-12-24: **Mars**: `Planet` holds what differs between places without air (level, gravity, fall, sun, flight time), and `Moon`'s rules, solar panels, gliders and windmills ask it. Mission Control stores a destination and one capsule for each planet; only `Rocket.LARGE` reaches Mars, and the robot cargo never has niobium, so that somebody has to go. The land is one 2D density function (`mars/relief`) under an even gradient, so its height can be worked out without making chunks; dust is left off between the plain and the plateaus so that the bands in the cliffs show. Panels with more than three buttons put them in two rows.
- 2026-12-24: **Mars, second look** (reviewed with Gemini): a panel's block entity is sent before its screen opens, or a pad that has just been rebuilt had other buttons on the client; craters only where the ground is flat and dusty; edges of dust and ice follow the surface noise. Left as they are: ruins on slopes (vanilla's do that, too) and up to a second without air on arrival (damage starts after 15).
- 2026-12-24: **Nova Suit** (designed with Gemini): `Tier.NOVA`, 85% off for 2500 J a point, so that it drains and is no god mode. `ElectricGear` asks whether a stack has the gear, as an item or built into its tier. Suits and boots that can't pay only help for the part that they can. `UpgradeRecipe` takes the components of the item with the largest battery, not of the first that has any. Night vision is switched with a key (`NightVision`, stored on the helmet) instead of by the light, which would flicker. The Charging Pad takes in 10 kW instead of 2, or a suit would need hours.
- 2026-12-24: **Zero-G Chestplate** (`ZeroGItem`): one piece only, `Tier.NOVA` with a look of its own. NeoForge's `CREATIVE_FLIGHT` attribute does the flying, given while there is charge, so the game mode stays alone; 2 kJ for each second in the air, slow falling when it runs dry. The lithium cells' and the jetpack's charge is lost, as with all upgrades.
- 2026-12-24: **Niobium Cell**: 16 MJ, four times a Lithium Cell, out of one with two plates each of niobium and titanium; a large bank holds 864 MJ. Test rooms are open and stand side by side, so a test with a gun or anything else that reaches far needs walls.
- 2026-12-24: **String lights, bunting**: garlands are ropes (`RopeEnd`). An end now keeps the item each rope is made of, says which items it `takes`, and draws its own `line`, so that one hook holds several kinds in several colours. The lights are drawn, only the hooks give light.
- 2026-12-24: **Lasers, confetti**: the beams follow from the world's time alone, so nothing is saved or sent; each client looks for what stops them once a tick, only while it draws them. No confetti cannon block: a vanilla dispenser shoots confetti. `DyedMachineBlock` is what the smoke machine and the projector share.
- 2026-12-24: **Arcade machine**: the games run in ticks and whole numbers with their own dice. The client shows its game at once and sends the keys of each tick; the server plays the same game from the same seed, and only its score counts. Scores are saved once for the whole world. `TwoHigh` is what the bee tower and the arcade machine share about their two halves.
- 2026-12-24: **Finish line**: the first block of a line keeps the laps and the times (`BestList`, shared with the arcade machine) and hands them on when it goes. Only while somebody is on a lap it looks each tick (twice a second if all are far away) whether the way of the last tick crossed the line, since a boat on blue ice is too fast to touch it. Laps are saved, as the line may unload on a long track. Lists on a display board come from `Reading.list`, no board of its own.
- 2026-12-24: **Walnut, maple**: `Timber` registers a whole wood at once (no signs, no boats), and vanilla's `BlockFamily` makes the recipes. They sound and open like oak. The walnut is one more `Fruit`. A tree tap has no block entity: it fills by random ticks, like fruit, and only then looks up the trunk for leaves that have grown there.
- 2026-12-24: **Trampoline, sofa**: both are a `DyedBlock`. The trampoline works as vanilla's slime block does, but gives players more speed than they came with, up to a limit. A sofa seats one with a `SofaSeat`, which is a `Carrier` like the zip line's: never saved, and gone when the sofa is.
- 2026-12-24: **Sleeping bag**: a `BedBlock`, so all that knows beds knows it. NeoForge's `PlayerSetSpawnEvent` keeps the bed at home. Vanilla has one height for all sleepers and no hook for it, hence the mixin into `LivingEntity.setPosToBed`.
- 2026-12-24: **Graves** take what `LivingDropsEvent` has left at the lowest priority, so other mods and `keepInventory` go first. Anybody may open one: friends fetch each other's things, and before they lay around for all as well. Experience isn't kept. Switched off with the game rule `rttcGraves`.
- 2026-12-25: **Train schedules**: junctions are vanilla's plain rails, set by the `Autopilot` just before the first cart gets there, without neighbour updates, or redstone would set them back. A side counts only if the rail there leads to the junction, so parallel tracks aren't one. `RouteSearch` keeps nothing about the rails between searches (Gemini's idea was a saved graph): it looks at 128 rails a tick, asks for chunks that aren't loaded and goes on when they are there. Found ways are remembered for a day per start and goal, and thrown away when a junction isn't as expected. Trains stay really there and keep their chunks loaded; nothing is moved on paper.
- 2026-12-25: The schedule is the item itself inside the locomotive, and comes out with the wrench. Names of stations are kept per dimension in `Stations`, given by name tags like the neon sign's text.
- 2026-12-25: **Trains through portals** (replaces that a portal takes a cart off its chain): `Trains.onTravel` cancels vanilla's trip of the one cart, and `Crossing` sends all carts in the same tick with vanilla's `changeDimension`, so passengers and other mods' carts work as usual. They come out stacked on the first rail, and the usual catching up spreads them. The portal itself says where it leads, and may build its other side, as in vanilla. `RailMap` saves where portals lead once a train has been through, because looking for one costs a search over many chunks; the way back is assumed and corrected by the first train that finds otherwise.
- 2026-12-25: **Greenhouse** in any shape: a room found by the oxygen vent's own flood (`GreenhouseBlockEntity` extends its block entity), not a `MultiblockPattern`, since size and shape should be free. The control stands in for the many plants: it draws as many random ones a second as gives each three times its usual random ticks, so a large house costs hardly more than a small one. On a planet it only makes air (Anton: normal growth there). Pipes through glass are the ordinary pipe classes with a full shape.
- 2026-12-25: **Biofuel**: three machines, no more (plant oil, ethanol, biodiesel). What ferments is NeoForge's own data map of compostables, so every mod's plants work; what has oil in it is our data map `rttc:plant_oil`. Biodiesel is worth exactly as much as diesel, and a `DieselTank` turns whichever comes in into what it holds, so nobody has to empty a tank. The mixing tank and the fermenter share `StirredTankBlockEntity`, the lava and the combustion generator are one `FluidGeneratorBlock` with two kinds.
- 2026-12-25: **Fusion reactor**: a ring calculated by a distance formula into the usual `MultiblockPattern`. The jolt to light it comes through ordinary Bank Terminals: `TerminalOwner` is what a battery bank and the reactor have in common, and the terminals change from machine to source when it lights. 8 MJ, cooling by 5 % a second: a gold lightning tower, a bank, or three 200 kW terminals manage it, less never does. 4 MW (Gemini advised 2, so that banks don't fill at once; kept, because it is the end of the game and idles cheaply). It never explodes, since real ones don't and the nuclear one does. The electrolyzer gives oxygen or deuterium, never both, so two gases can't meet in one pipe. Tritium is only implied by the lithium. A superconducting cable now also warms up when storages push too much into machines, which was missing.
- 2026-12-25: **Loading station**: a gantry that serves the whole train (`Trains.trainOf`) through each cart's own capabilities, because carts stand 1.6 blocks apart and actuators never line up with all of them. It takes no power, so that it works at a well in the middle of nowhere. It only looks for carts twice a second, in the one block between its legs.
- 2026-12-25: **Parquet**: both kinds of planks are block state properties (14 × 14 for each of 12 patterns), drawn by a multipart model out of flat pieces that datagen cuts from `ParquetPattern`. So there are no block entities and no renderer, pistons and claims just work, and a whole floor costs what planks cost. Only vanilla's and our planks, not other mods'. The item keeps its state in vanilla's `block_state` component, and `ParquetItemModel` shows the block's own model for it. The bench is a menu like the stonecutter's, without a block entity.
- 2026-12-25: **Furniture** comes from the woodworking bench: everything in `ModBlocks.WOODWORK` is a `TwoWoodsBlock`, with both woods in its state, and has a button there. Curtains and roller shutters share `GateBlock` (all that touch open together), chairs and sofas share `Seat`.
- 2026-12-25: **Grand Apiary** is a fourth `HiveTier`, so hives keep one block entity, menu and screen; only climate, light and the walls are overridden. The bees that make raw materials (`BeeBreed.isPicky`) live only there, so that the building is the goal and a row of beehouses doesn't replace mining. Its frames wear in turn, or six royal ones would be gone in minutes.
- 2026-12-25: **Core Laser**: what it finds are loot tables, `rttc:core_laser/<namespace>/<path>` of the dimension, so a data pack can change them and another mod's dimension only needs a table. The sample re-rolls up to 8 times instead of having weights of its own: rare things stay rare. It costs about as much energy for a diamond as the matter fabricator does. Its power comes through bank terminals (`TerminalOwner`), because an energy hatch only takes 100 V.
- 2026-12-25: **Export depot**: goods and amounts are two data maps (`rttc:export_goods` on items and on fluids), presents are the loot tables `rttc:export_depot/1` to `/5`, so packs can change all of it. It only counts what comes and holds no goods, so an order may be thousands of items. The rank is in the block, not the player: a depot belongs to everybody on the server. Settling pays in proportion but gives no presents, or one could fish for them.
- 2026-12-25: A sentry gun's bullet says where it comes from. Without that vanilla throws the monster in a random direction, sometimes behind an animal, and then the gun has to stop.
- 2026-12-25: The **vat** waits without power instead of starting over, and takes 5 minutes: one more machine on the same shaft can stall it, and then all of the time was lost. The **large rocket** seats four and brings 48 to 64 moon dust, so a group flies together and titanium can be automatic. The small one still brings none: somebody has to go for the first titanium.
- 2026-12-25: **Cable car**: a cabin is a `Carrier`, which can now have several riders, and is gone when it arrives; each station always has an empty one. So nobody calls a cabin from an end that isn't loaded, and there is nothing to save. Cabins keep to the right, on one of two ropes that a `RopeEnd` may draw, so they pass each other and the tower. Station and pylon share one block entity type because ropes only join the same type. The way is checked when the rope is tied (`RopeEnd.objection`), and again while riding, or a wall built later would swallow the riders.
- 2026-12-25: **Bowling pins** are one block, and which of them fall is worked out row by row when the ball comes: ten entities that push each other would be slow and never fair. The ball is a real entity, so a crooked lane matters. Things to play with share `GameBlockEntity`, and lists of the best print themselves (`BestList.tell`, `reading`).
- 2026-12-25: **Airship**, car and hot air balloon share `machine/DrivenVehicle` (colour, steering by the pilot's own game, getting out, keeping what they know as an item). Machines with several tanks give pipes a `SeveralTanks` instead of a handler of their own. Fuel pumps also take helium, so that it needs no bucket or machine of its own. The key for sprinting sinks, because sneak gets out.
- 2026-12-25: **Balloons** are entities on vanilla's leash (`Leashable`), only that the balloon pulls. They lift with levitation and slow falling, which work for animals and players alike and don't get anybody kicked for flying. Not for lamps or crates: blocks that move need a system of their own.
- 2026-12-25: The wiki has **eight chapters**. Rocket fuel used to need an oil well that no step had led to; now a Refinery also takes **ethanol**, two buckets for one, so that a farm is enough.
- 2026-12-25: No quest system. The manual **ticks off a short list at the start of each chapter**, out of our advancements. In the wiki it is a comment, `<!-- goals: iron plate -->`, which nobody sees on the web.
- 2026-12-25: **Odd crops instead of crop breeding.** `OddCropBlock` has one `Need`, checked in its random tick and for bone meal, so Greenhouse, Sprinkler and Cultivator keep to it by themselves. Bees set the age directly and don't; that is fine.
- 2026-12-25: A **keg** after all, though a brewery was turned down: one block, no power, no pipes, nothing ticks. It stores the game time from which it is ready. What it is for is drinking together (`Cheers`).
- 2026-12-25: Things on a table are a block of their own above it (`LaidTableBlock`), so tables stay plain blocks. Only our tables take them: on any floor, people who sneak and eat would put their food down.
- 2026-12-25: Crates have three modes instead of a lock: open, locked, locked and **burns what is too much**. Only for machines, never by hand. The macerator still stops when nobody takes its extras: losing neodymium silently would be worse.
- 2026-12-25: **Store Desk** has no block entity and no network: it looks at the chests that touch only while somebody has it open, twice a second (1 ms for 125 full barrels), and every take asks the real chest, so there is nothing that could be out of step or doubled. Blocks are in the tag `rttc:desk_reaches`; no machines, or their inputs would be raided. It never claims an empty crate and never burns.
- 2026-12-25: **Raid siren** instead of attacks that come by themselves: nobody who builds in peace is disturbed. The raiders' goal is the siren, not only the player, so that defences matter and hiding doesn't win. It counts who leaves the world (`Raider.onLeave`), whatever the reason; a wave that never ends is lost after 5 minutes. The level belongs to the block and starts at 1 again, so many sirens don't give more. No vanilla raid: that needs a village and an omen.
- 2026-12-25: A raider that gets no closer for 15 s starts again from another place, or one on a cliff or a roof would cost the raid. It isn't taken away, or a high wall would win every raid.
- 2026-12-25: A tank with one input slot (`StirredTankBlockEntity`) takes in what is too little for a second of work: one seed (30 mB of 50) used to keep the wheat out that waited in the pipe, for ever. Found by simulating three hours of Cultivator, press, Fermenter and Bio Refinery.
- 2026-12-25: The Cultivator says when a quarter has no ground for its plants, after a whole round without a single place. It used to say "It is working" over bare stone.
- 2026-12-25: **Signal Rails can be one-way** (Wrench), as in Railcraft and OpenTTD. Three scheduled trains on 600 blocks with a passing place blocked each other for ever without it, because both directions take the shorter track; with it they brought 110 buckets a minute for half an hour (simulated). A train at a signal that points against it looks for another way.
- 2026-12-25: A signal explores a stretch that isn't loaded once, before it lets the first train in (`Signals.explore`), with the same chunk tickets as `RouteSearch`. Before, it learned the other end only from a train that had been through, so the first two trains could meet. Known portals are ends of a stretch, and what is behind them belongs to it.
- 2026-12-25: `Locomotive.follow`: at a right angle (a diesel takes a curve in one tick) the way of the last tick decides where the front is. A rounding error used to decide, so that diesel trains now and then turned round in a curve. Only at right angles: just behind a portal the last way can't be trusted.
- 2026-12-24: **Asteroid belt** (`rttc:belt`, `Planet.BELT`): a noise dimension whose density is -1 everywhere and only 16 blocks high, because flat worlds without layers place no features. `AsteroidFeature` makes the rocks and keeps away from wrecks. A tenth of the weight: a jump takes about 45 ticks until one falls faster than the server's flying check allows for, below its 80, so no mixin is needed.
- 2026-12-24: Falling out of the belt doesn't kill: the damage below the world is cancelled there (`Moon.onFallOut`), and the player goes back to the capsule of their last landing (attachment `belt_capsule`). Nothing looks at the height of players every tick. Star crystals never come with an empty rocket, like niobium, and a Core Laser finds nothing there.
- 2026-12-24: **Light bridge and air curtain** are one system (`LightEmitterBlock`, `LightBlock`): each piece of light lays the next with a scheduled tick and vanishes when the one behind it is gone, like a plant without ground. No block entity, nothing ticks at rest, and a gap closes itself. The curtain has no shape but is `forceSolidOn`, which keeps water out, and is in `rttc:airtight`.
- 2026-12-24: The **tractor beam** never holds players (a toy for one is a nuisance for the other), bosses, or carts, which belong to their trains. Star crystals make toys and comfort, no new tier.
- 2026-12-24: What locomotives had of their own (heading, paint, how they stand on the rails) is `PaintedCart` now, also for the **passenger carriage**, and one renderer draws them all. The carriage takes only players: picking up every animal on the way, as vanilla's minecart does, would fill it with pigs.
- 2026-12-24: **Mini golf**: the ball is an entity that rolls and bounces by its own few rules, and the hole is a real cup in the block's shape. Whether it falls in follows from that; only the hop over the far edge is a rule of its own. The score is on the ball's item, so a course needs no setup. A bowling ball and a golf ball share `PlayersBall`.
- 2026-12-24: **What the mod costs**, measured on Anton's computer: an idle machine takes 10 to 165 ns a tick (all 96 that tick). Busy: 20 cable networks with 220 lamps, 880 shafts, 880 fluid pipes or 860 item pipes are each lost in the noise (below 0.3 ms); 20 running trains of 5 take 0.2 ms; 440 items on 880 belts take 2 ms, nearly all of it vanilla moving items. Placing and breaking a cable in a net of 900 every tick doesn't show either. `IdleTests` keeps the idle part so: it measures memory instead of time, because that doesn't depend on the computer.
- 2026-12-24: The **departure board** is the display board that there was, on a station rail: trains with a schedule tell where they are headed (`Train.visits`) and the board lists them. The time is the rest of the way at the present speed, in steps of 5 seconds, so that a board only changes that often.
- 2026-12-24: The **rail map** never looks for rails. Each train notes the 4 x 4 square it is in (`Tracks`), and a square without a train for 20 days is forgotten; that costs nearly nothing and works far from every player. The boards aren't a multiblock but a rectangle that the one at the bottom left finds (`MapBoardBlock.size`), like paintings nobody has to form. Trains are sent once a second, lines only when they change, and nothing while nobody is within 48 blocks.
- 2026-12-24: The **water turbine** adds up how high each block of the lake is above it, at most 20, for the highest 1024 connected ones (`WaterRights`). So a thin pillar of water or a high ditch on a low lake brings only what it holds. Each block works for one turbine, or a row of them would multiply one lake. 20 kW is less than half an alternator, but needs no fuel. The lake is looked at every 10 seconds, and only while somebody needs power; what isn't loaded doesn't count against it.
- 2026-12-24: `ReachableTests` **plays the whole mod on paper**: what one finds in a Classic world, then every recipe whose machine and ingredients are there, and a list of steps for what isn't a recipe (bees, fluids, flights, kegs). A new item without a way to it fails the test, with the name of what is missing. Trades and scrap don't count, the ruins only for the Mars Potato. It found that Classic worlds had no **sodium**, because they have no kelp: now a cactus gives one, too.
- 2026-12-24: the **Sequencer** has no ticking block entity: while it plays, it schedules one block tick for each step. The step comes from the game time, not from when it was switched on, so all sequencers with the same speed play together without knowing of each other. The screen has only buttons, like the keypad. The tune stays in the item.
- 2026-12-24: the **Sledge** turns height into speed (each block down adds 0.04 to the square of its speed in blocks a tick), measured from one touch of the ground to the next, so steps, slopes and jumps all count the same. It slides on the block tag `rttc:sledge_runs`. **Ice Skates** have one speed modifier that changes with the ground, looked at only while they are worn. The wobble of a hit vehicle and the rest of an empty one are shared by all vehicles now.
- 2026-12-24: the **Notice Board** has no text editor of its own: one pins a Book and Quill to it, so writing works as everywhere in the game. Clients only get the page that is shown. How boards join to a big one is in `machine/WallBoardBlock` now, shared with the rail map, and `client/WallBoards` draws the frame. **Blueprints** are copied as vanilla copies books; a copy points to the same plan on the server.
- 2026-12-24: **ServerSettings** has three switches only (blasts, chunks around trains, World Anchors): what an owner of a server may have to forbid. Balance isn't in there. Texts name **keys** by `Component.keybind`, so they show what the player has set. A block without a block entity says how it is doing by `Described.ByPlace`.
- 2026-12-24: **What we draw** was measured one renderer at a time and as time per frame. Nearly all cost less than a vanilla chest. Items in pipes are only drawn within 32 blocks. No mesh caches of our own: they break with Sodium and Iris, and nothing needs them.
- 2026-12-24: **The race gate** extends the block entity of the finish line, so there is one clock for laps. It does nothing until somebody starts a race, and has two posts because paint holds neither on water nor on rails. No checkpoints: friends don't cheat.
- 2026-12-24: **The toy train** doesn't exist on the server: a block entity knows since when it drives, and each client finds the place on the rails (`ToyLine`). Its rails aren't in vanilla's rail tag, so carts, `RailMap` and `Trains` never see them.
- 2026-12-24: GameTests that send a **mock player far away** need a batch of their own: it picks up items in other tests. That was the rare failure of `waitsAtFullChest`.
- 2026-12-24: **The shooting gallery** looks for its ducks only when a round begins, and a duck finds its round when it is hit. Ducks have no block entity. A round isn't saved.
- 2026-12-24: **The hot tub** is a `Seat` like the sofa: only somebody who sits in it makes it look for its fire, every two seconds. No heat from pipes or cables: those only flow to machines that use something up.
- 2026-12-24: **Blueprints of multiblocks** come from the same `MultiblockPattern` that the machine checks, so they can never be out of date. Walls instead of hatches, because nobody knows where the pipes will be.
- 2026-12-24: **Filters** are picture slots of the shared panel (`Panel.pictures`), like those of the sorting pipe. A filled container stands for its liquid, so one filter does for both.
- 2026-12-24: **The coffee machine** wakes up when something in it changes and has no ticker. Rockets keep their coffee and food even without a crew: both are automatic now.
- 2026-12-24: **Freight** belongs to the launch site and the planet and is saved with the world, like the ender channels: a landing rocket loads no chunks. Items only: a pipe for liquids would share the hatches with the fuel.
- 2026-12-24: **2 MW through a power line** only with superconducting coils and cold cable at both ends, so that the cryostat stays the way to large power. Common cables get 200 kW, as before.
- 2026-12-24: **Adobe** is 4 for 2 clay and 2 sand, and four of them can be fired as one block. 144 clay balls, 72 crafts and 24 minutes of smelting before the first iron were a grind without a decision in it.
- 2026-12-24: **A written blueprint** is only written over by the next size of the same machine. Filters keep only the kind of an item, never what is inside, except for a liquid.
- 2026-12-24: **The vat seals itself** only if told to: somebody who fills it by hand decides when it is full.
- 2026-12-24: **Embers**: every hearth can light itself again for a minute after it has run out of something. Longer would make the fire starter pointless, and none at all is a click for every load.
- 2026-12-24: **Kite**: works like a fishing rod (the item stays in the hand, the entity is never saved), so nothing gets lost. Balloon and kite share `OnString`. It shows the height part of the wind formula only; the windmill itself tells the rest.
- 2026-12-24: **Draughts** are played by clicking the fields of the block, without a screen, so that others can watch. The table never ticks: it asks for one tick when it has to think, four moves ahead. English rules, because they are the shortest.
- 2026-12-24: **Pipes count the tank, not the hatch**: two Fluid Hatches of a machine on one pipe promised its room twice, and what a machine pushed out could be lost. `TankAccess.behind` finds the real tank.
- 2026-12-24: **Presents** hold one stack, in vanilla's own container component, and can't go into each other. So they are no better for carrying things than a chest. Clients never learn what is in one.
- 2026-12-24: **Signals see every cart**, also single ones: a train ran into what was uncoupled and left behind. They look from all loaded ends of a stretch, so the tail of a train past the far signal counts. A cart that had entered and was pushed away since no longer holds the stretch.
- 2026-12-24: A train waits before a portal until the **entities** on the other side are loaded (they come after the blocks), or it could come out in a parked train. A stopped train gives up its platform, and one with unloaded carts can't be coupled. After a crash a locomotive gives back chunks it doesn't know of.
- 2026-12-24: **Terraformer** changes biomes as vanilla's `/fillbiome` does (`fillBiomesFromNoise`, then `resendBiomesForChunks`), once for each finished chunk, because clients draw nine chunks again for it. Only a natural top block with air or weeds above changes, down to the first thing that isn't natural, so pipes under the grass stay. Doing a place again changes nothing and costs nothing, so its progress isn't saved: after a restart it goes over the land again. In Classic worlds it uses our biomes, elsewhere vanilla's; the old colours stay exclusive to Classic (Gemini would have offered them everywhere). It loads no chunks.
- 2026-12-24: **Telescope**: finds ruins with vanilla's search for treasure maps (each found only once) and puts them on a compass with vanilla's `LodestoneTracker`. No item or map of our own. Its picture is a screen that clients open themselves; the server is only asked for compasses.
- 2026-12-24: **Bulldozer**: a slow `RoadCar` with a blade. It takes only what is in the tag `rttc:bulldozed` (ground and plants) and grown trees, so a wrong turn never costs somebody their base. It asks as its driver, not as a machine. Filling holes is what makes it more than a drill: the Filler and the tunnel bore stay what they are, for areas and for rails. The hold of a vehicle is `machine/CargoHold` now, shared with the airship.
- 2026-12-24: **Street lamp**: one block that stacks: under another one it is a post, since steel beams were far too thick for that. It looks at the sky with a scheduled tick every 4 to 7 seconds instead of a block entity, and needs no power, since a road is far from any cable.
- 2026-12-24: **Lighthouse**: keeps monsters from appearing in the same way as the force field, a set of places per level that the spawn event asks. Only under the open sky, so that caves and mob farms stay what they are. It throws nobody out: that is what the dear force field is for.
- 2026-12-24: From Gemini's review of R25: a search with the telescope pauses also when it finds nothing, and looks 8 squares far; the bulldozer asks about one tree a look and remembers walls of logs, places as its driver, and takes what fits even without an empty slot; cars burn nothing in water. Spawn events that come from chunk generation are ignored by lighthouses and force fields, since they come from another thread.
- 2026-12-24: **Northern lights**: only on the client, from the time and the biome that it knows anyway, so all players see the same ones and nothing is sent. Drawn after vanilla's sky, 240 flat stripes, and nothing at all while there are none.
- 2026-12-24: **Bumper cars** (Gemini's idea) drive on the disco floor instead of a floor of their own: it is lit, and redstone already switches it off. The server decides what is a bump, and tells the game of the driver, which moves the car, with vanilla's own packet for motion. Empty ones look for a driver once a second and otherwise stand still.
- 2026-12-24: **Aquarium** keeps its fish as the buckets that they came in, not as entities: nothing ticks on the server, none gets lost or despawns, and any mod's fish in a water bucket works. The client draws them the way vanilla draws what is in a spawner. Fish off the rod go in as well, since no fish swim in Classic worlds. Not a fish farm: they give nothing.
- 2026-12-24: **Cooling tower**: one way, not a loop. Water in, cooling water out, and a turbine that gets some makes a quarter more. Winning the steam back as water would be true to life, but a pump gives water for nothing, so nobody would build it, and a closed loop can run dry. The hatch of the turbine is optional and takes the place of a corner at the height of its controller, because hatches look for their controller at their own height or below.
- 2026-12-24: **Wind turbine**: the look around moved out of the windmill into `WindRotor`, which both have, and the level now knows the axis and size of every rotor, so nobody has to look at the block of another one. The mast has three fixed heights, as sizes of one multiblock, instead of any height. It brakes in a thunderstorm: twice the power would make storms the best weather, and a windmill already shows what breaks. It turns also while nobody needs the power, because one that stands still looks broken.
- 2026-12-24: Gemini's review of bumper cars, aquarium and cooling tower. Accepted: too little cooling water is no longer used up for nothing, a bump has a direction and a top speed and is sent to the driver only, no buckets for fish in creative mode, the tower's outlets take turns and its light no longer flickers. Not taken: `MultiblockWatch` for the tower, which looks once a second as well; it just looks no more while it is empty.
- 2026-12-24: **Electricity meter**: a machine for one cable and a source for the other, like the transformer, so the cables needed no change. It has the voltage of the cable that feeds it. It counts what leaves it, not what comes in, so the losses on the way to it are the power plant's. With one cable on both sides it stops, because the power would go in circles. No owner and no payment: whoever sells power can use a keypad and a chest.
- 2026-12-24: **Ride-on mower**: what it shares with the bulldozer (one seat, a hold, a tool that goes down with the jump key, work while driving) is in `WorkVehicle` now. The lawn is a block of its own that never grows back by itself, because mowing again and again would be a chore; bone meal undoes it. Cut grass is vanilla's short grass, which the fermenter already takes, so there is no new item. Flowers stay, since nobody mows those on purpose.
- 2026-12-24: **Balsa glider**: flown with the two equations of a model glider (lift and drag with the square of the speed, `Gliding`), not with vanilla's elytra, which needs a player who steers. So loops and bobbing come by themselves. Only the server flies it and sends it every tick, since it is in the air for some seconds. It lies where it lands, because fetching it is part of the game.
- 2026-12-24: Gemini's review of meter, wind turbine and mower. Accepted: the meter follows the voltage of its cable every tick (a second later was too late: with 1000 V behind it, it blew up, and unplugged it kept its 1000 V), a blocked turbine looks every 5 seconds like the others, the mower stops at water. Not taken: a turbine in an unloaded chunk takes no wind from others, as with the windmills.
- 2026-12-24: **Pager** (Gemini's idea): the radio tells the pagers when a channel begins, so a pager costs nothing until then, and no machine needs to know about it: a gauge with a mark and a radio make the alarm. It writes into the chat, not above the hotbar, so one can read it later. At most every 5 seconds for each channel. It crosses dimensions, unlike radios, because the reactor at home matters most when one is on Mars.
- 2026-12-24: **Line tester** (Gemini's idea): it uses the networks that are there already, so it knows nothing about cables or pipes and costs nothing until a click. The places go only to the player who asked. One line at a time, for 10 seconds. The server says which parts are connected, so wires of power lines are drawn as well, and lines side by side are not.
- 2026-12-24: **Speakers**: the phonograph and the sequencer keep a list of theirs and give them the same events, so a speaker has no block entity and never ticks. No radio channel as Gemini had it: one click on what it should play is easier to understand. Offsets instead of places, so that a room copied by the Builder has its own speakers. A new one makes the record begin again: vanilla can't start a sound in the middle.
- 2026-12-24: The terraformer takes dead bushes away with the desert (a test found one standing in the snow).
- 2026-12-24: **Signal flare**: one item that is shot from the hand or a dispenser, instead of a gun with cartridges (Gemini's idea). It is an entity, not only particles, so that one who comes nearer later sees it, too. It lights nothing up. Far away it is drawn larger, or nobody would see it.
- 2026-12-24: **Orrery** (Gemini's idea): the client works everything out from the time, so it has no ticker and sends nothing. The moon stands as vanilla's phases are; the years of the planets are made up. No rockets on it: that is what Mission Control is for.
- 2026-12-24: Gemini's review of pager, line tester, speakers and flare. Accepted: a speaker has a block entity after all (it never ticks), because another one hung in the same place would have played for the wrong phonograph; a broken one stops its record; the line tester does the same on both sides; a quiet phonograph no longer looks for a signal every tick.
- 2026-12-24: **Remote control** (Gemini's idea): a pulse of a second, like a button, not a switch, so nothing can stay on by mistake. The waves only remember when it was; each receiver looks again when it is over. Shares its tuning with the pager (`TunedItem`), and lets pagers beep, so friends can call each other.
- 2026-12-24: **Sky sign** (from Gemini's banner idea): the airship is only drawn by the client, so it can neither collide nor get lost; it uses the hull of the real one. Text and colour are shared with the neon sign (`LetteredBlockEntity`).
- 2026-12-24: **Trailer:** it follows a `Hitch` and is not a passenger. Server and clients each work out its place from the car, so it doesn't lag behind the driver; the server alone says what is hitched. Whichever of the two ticks first, the trailer moves after the car.
- 2026-12-24: **Taken back after Anton's review:** cheaper adobe and unfired blocks, the vat that seals itself and its 5 minutes (10 again). The first evenings are meant to take their time. No Totems of Undying as rewards: Classic worlds have no mansions.
- 2026-12-24: **Grand Apiary** has two sliders (Anton): warmth as before, and air. The right air only makes bees faster, so that the family tree stays as easy to breed; other hives don't know humidity. The hexagons are drawn with two pixels along and one down.
- 2026-12-24: **Terraformer** takes 1 MJ for each place (was 5 kJ) through Bank Terminals (Anton: work for the lightning tower or the fusion reactor), at most 4 MW.
- 2026-12-24: Vanilla's **crafter** can't be made any more (Anton): the Automatic Workbench does that. The block still exists, only its recipe is gone.
- 2026-12-24: **Sodium** comes only from brine (Anton: like Mekanism does it, no cactus); kelp went, too, so that there is one way in every world. Salt itself is no item: nothing else would need it.
- 2026-12-24: **Records only from the Export Depot** (Anton). Higher ranks keep the records of the lower ones, because a rank never goes down again and the others would be lost. "Jetstream!" stays out until its artist says yes.
- 2026-12-24: **Display boards are split-flap boards** (Anton: no green screens). `Flaps` only knows letters and times, and a flap falls by getting flatter: half letters would need their own font renderer. Boards join like rail maps (`WallBoardBlock`), but only if they show the same block, so that a control room keeps its many small ones.
- 2026-12-24: **Rail map like that of an underground** (Anton: black, coloured lines, zoom). `Tracks` remembers which square a train came from, so tracks side by side aren't connected on the map, and which dyes have driven there. `RailChart` cuts corners to 45 degrees and is the same for wall and screen. The colour of a line is that of its locomotives, so there is nothing to set up. The wall still shows everything; only the screen zooms.
- 2026-12-24: **Fusion reactor 21 blocks across** (Anton: late machines should be huge), with the plasma 8 from the middle and room for it inside. Shells come 16 and coils 8 at a time, so it costs as much metal as the small one did, for three times as many blocks. Its power stays, because everything around it is made for 4 MW.
- 2026-12-24: **Wind and water turbines give kinetic power** (Anton: like everything else, an alternator converts it), up to 10000 and 16000 Nm at 2 rad/s. Both extend `LargeRotorBlock`. The water turbine is a wheel of 9 blocks under a flume. Its controller is the bearing, because that is where the shaft is; the dam on the left or right are its two "sizes".
- 2026-12-24: **An alternator takes what is left on the shaft** (`KineticMachine.takes()`) instead of stalling it, because wind and lakes rarely bring exactly 16000 Nm. Dynamos and everything else still stall: that is what the early game is about.
- 2026-12-24: **Geothermal well** (Anton's idea; replaces the old "no geothermal generator"). It isn't cheap power: the hole of a steam drill, a cube of bronze at the bottom, a derrick at the top, and for a whole turbine lava on all sides. It lowers its own pipes, because nobody wants to place a hundred by hand in a hole. Lava isn't used up. Depth counts from the bottom of the world, so it works in every kind of world.
- 2026-12-24: **Space elevator instead of freight by rocket** (Anton). The hold of the return capsule is gone: the capsule only takes people home. The elevator is priced for a fusion reactor: 40 MJ to open, 1 MW to hold, 4 MJ a load. One price for a load, however full, so there is no counting of single items. What is on the way is kept in saved data (`SkyLanes`), like the ender crates, so neither end loads the other. The Linking Tool works on everything that is `Linkable`.
- 2026-12-24: **The Store Desk only sees what is connected by hand** (Anton): what touches the desk or a Storage Interface, and interfaces hang on Storage Cable. Nothing spreads from chest to chest any more. The desk follows the cable when somebody looks (twice a second while its screen is open), so cables need no network of their own and cost nothing otherwise.
- 2026-12-24: **Quantum Storage Device** (Anton's idea; talked over with Gemini, topic `r28`). Its contents are a file of their own per terminal (`QuantumStore`, saved data like vanilla's maps), because hundreds of kinds neither fit into an item nor should be written again with every chunk. The terminal's item only carries the number, and the file knows which terminal may open it, so a copy made in creative mode gets nothing. The recipe is entered in the workbench and nowhere else: a crafting port is `Linkable` with it and reads what it makes. An order is worked out once, for exact kinds, one at a time; what comes in at any hatch counts for it; it never sends anything twice by itself. Left out on purpose: several orders at once, other machines than the workbench, keeping a number in stock. The desk's screen works with any `Stock`.
- 2026-12-24: **Keep in stock** for the QSD, left out of it at first. Three rules keep it harmless: a refill only uses what is there beyond the numbers that are kept (or blocks and ingots would become each other for ever), a player's order pushes it aside, and cancelling a refill also ends the keeping, because it would begin again at once. It looks every 6 seconds, only while nothing is on order.
- 2026-12-24: **R27** talked over with Gemini (topic `r29`): late machines that were single blocks become large ones, most worth it first (Matter Fabricator, then the electrolyzer). The Matter Fabricator counts joules instead of time, so that it can take the power of any plant; the price of a copy stays at 4 MJ. It has Bank Terminals like everything else that takes hundreds of kilowatts. Not taken from Gemini: scrap as fuel (turned down before) and a pod from orbit for now.
- 2026-12-24: **Electrolysis Hall** beside the electrolyzer, not instead of it: the small one is how titanium and life support begin. It counts joules like the Matter Fabricator. Both gases at once are possible because each has its own side of the roof, so they can't meet in a pipe. `TakeOnly` (slots that pipes can only take from) and the renderer's `Glow` are shared now. Chambers with something floating or bubbling in them demand air inside (`clear`).
- 2026-12-24: **People in the space elevator** go like a teleporter's passengers: a countdown, one price for all, and the other end is loaded and looked at before anybody is lifted. They arrive beside the tunnel instead of a "not again" flag. A trip takes no suit into account, like the rockets, but says that there is no air.
- 2026-12-24: **Builder at the QSD** instead of a list of orders at its terminal, which Gemini suggested: it needs no screen and nobody carries anything. The port only knows its storage while that has power, and the Builder orders one kind at a time, never while a player's order runs.
- 2026-12-24: **Power through the space elevator.** The dock asks for what it has room for and the tower sends it a second later through the same saved lane as the items, so neither end loads the other. 1 MW at most and a fifth lost: enough for a whole base, but solar panels and a reactor up there stay worth it. No button: a dock without a terminal never asks. The tower keeps enough for a second of tunnel and a load.
- 2026-12-24: **Measured after R27** (test server, one of each block with a ticker, 12000 ticks without power or work): none takes more than 0.45 µs a tick, most less than 0.15. The dearest are the alternator, space elevator and Cultivator. Looking at the shape of a multiblock takes 15 µs for the fusion reactor (1131 places) and under 6 for every other, at most once a second. Nothing to improve there.
- 2026-12-24: **Mock players in tests must stand where they board** (`setPos` first). For one tick a rider touches everything in the box between where they stood and their seat. `ServerPlayer` is seated at once, so the game itself is fine, but a `makeMockPlayer` begins in the middle of the world and swept up things in other arenas: that was the saw's test that failed now and then.
- 2026-12-24: **Supply Cannon.** The load is in the pod's block from the moment the flare is lit and what falls is only drawn, so nothing can get lost in unloaded chunks. The chunks that the cannon stands in are loaded once, for the player's click (a shape check never loads any itself, so a cannon across a chunk border would have looked broken). Whether there is sky comes from the height map: light lags behind a roof that was just built. Only in one world, so that the rocket and the elevator keep their job. 15 MJ is four seconds of a fusion reactor.
- 2026-12-24: **Called from afar:** `MultiblockPattern.load` loads what a multiblock stands in, for a flare or for somebody who steps into the elevator. Before, a dock across a chunk border that nobody held loaded turned people away as blocked.
- 2026-12-24: **The rail map of a huge network** (28,000 squares, 454 stations, 8 x 5 boards): 3.8 ms to draw every 10 s with somebody near, 44 KB to each player when a line changes. No need to draw it in parts.
- 2026-12-24: **The Terraformer freezes the water beside sugar cane**, and the cane breaks. Leaving that water alone would not help, because vanilla's own weather freezes it soon after. Light of 10 or more prevents both, so the wiki names the torch.
- 2026-12-24: **Signals look at a whole stretch**, up to 20000 rails, no longer only at the first 1024: a cart behind those was not seen, and the train was let in. 3000 rails take 3 ms, so a waiting train asks again after 1 s and 1 tick more for every 50 rails.
- 2026-12-24: **Limits that gave wrong answers**, found by going through all of them. A lake: the search for water stopped after 8192 blocks, so the seventh turbine at one lake got little and the next ones nothing. It needs no limit, as it ends at 1024 free blocks and only steps over what other turbines have (the 12th: 5 ms every 10 s). Train routes: 100000 places instead of 20000, still 128 a tick.
- 2026-12-24: **The flood gate looks at all it can reach**, without a limit of blocks: at 16384 a lake as wide as it reaches was only searched up to 15 layers from its bottom, and the gate said that all is full. The places are bits in a box of 33 x 33, layer by layer, so 24 layers take 8 ms (before: more than 20 ms for 15), and it looks again only after 64 blocks or a rest.
- 2026-12-24: **The Terraformer leaves earth over holes** where sand would fall, no longer sandstone: nobody can tell that from sandstone that somebody has built with, so it never turned back. One layer of snow melts on every block if the new climate is too warm for it, as nothing else would ever take it away.
- 2026-12-25: **Maglev is a glide on top of the wheels**, because a cart of vanilla's moves one rail in a tick at most. After vanilla has moved the first cart, `Maglev` puts it further along rails that it has looked at one by one (5 a tick, 48 ahead), so it always knows how long it may brake. The train carries its charge itself, instead of a network along the track: then a line also works far away, where only the chunks around the train are loaded. Level and straight only: signals, stations and points are never jumped over.
- 2026-12-25: **The hovercraft is a `RoadCar` with its own `drive`**, so seats, diesel, paint and getting out are shared. It rides a little above the water, so that a bank level with the water is no step, and it can't pull a trailer, which has wheels.
- 2026-12-25: **The drawbridge is a `GateBlock` that lies flat**, like the roller shutter: its blocks stay where they are and only have a state, and what swings is drawn. So nothing can get lost when the game stops half-way. The raised deck is not solid; the gap is what keeps people out.
- 2026-12-25: **The hologram table is drawn by the client alone**, from the height maps and map colours of the chunks it has anyway; the server only takes the power. 48 x 48 squares, looked at again every two seconds and only while somebody sees them: 0.1 to 0.25 ms a frame. It shows no monsters, that is what the radar is for.
- 2026-12-25: **What is see-through and stands in or over water is drawn after the level's water** (`RenderLevelStageEvent`, after the particles) and doesn't write depth, as `FountainJetRenderer` does. A block entity's own turn comes before the water, and then the water behind it is missing.
- 2026-12-25: **Large machines that work in rounds share one frame**, `content/bank/TerminalMachineBlockEntity` and its block: shape, terminals, hatches, slots, energy per round, going idle. The Matter Fabricator, the Electrolysis Hall and the Arc Furnace only say what a round costs and does. A new one of this kind extends it.
- 2026-12-25: **The horse mill never changes its animal**, it only knows its UUID and puts it on the circle every tick. No AI is switched off and no leash is faked, so nothing is left on the animal when the mill is gone. The lead stays in the mill. It is as strong as a water wheel at most, so it makes nothing in the early game shorter, it only makes it possible without a river.
- 2026-12-25: **Inclined belts are single blocks that touch only at their edges**, so the shaft network links them diagonally with `farParts`, the hook that power lines already use. Entities climb steps of 2 pixels with vanilla's own stepping; items can't step, so the belt has no collision for them while it runs and guides them along the slope. The highest belt that somebody touches moves them, because their front stands on the next one long before their middle does.
- 2026-12-25: **Star projector:** each client looks up where the stars fall, a tenth of them every tick and half a second ahead, and moves them in a straight line in between. Nothing is sent. What shines only while it is paid for (hologram table, star projector) shares `electric/PaidLightBlockEntity`.
- 2026-12-25: **Chain lift rail:** a rail that is also a `KineticPart`, linked along the slope with `farParts` like the inclined belt. It works in `onMinecartPass`, where vanilla lets rails act, so trains need nothing special: their first cart moves like any other. Level ones don't pull, or a chain would need a direction there.
- 2026-12-25: **Dominoes** are block states and scheduled ticks only, no block entity and no renderer: a row may be a thousand long. Nobody topples them by walking, or building a row would be a pain.
- 2026-12-25: **Swing:** the server only tells how far it swings; the angle follows from the seat's age, so every game draws the same pendulum without a packet for each move. Whoever is thrown off gets the push one tick later, because vanilla puts a player in place after a dismount and that would cancel it.
- 2026-12-25: **Robot arm:** fixed sides (behind to in front) instead of places that one has to set, so it needs no tool and one look tells what it does. It takes only what fits, so it never stands there with a stack that nobody wants, unless somebody fills the chest meanwhile. The server says when a turn starts; the client works out the joints.
- 2026-12-25: **Biplane:** a `RoadCar` on the ground, and in the air one formula (`Biplane.next`) for speed, height and lift, so it can be tested without a sky. Jump and sprint climb and dive as with the airship (`machine/Flyer`), not the mouse: a passenger or pilot who looks around shouldn't crash. A crash only stops it; nobody gets hurt, as with our other vehicles.
- 2026-12-25: **Water slide:** its shape follows from where the water comes in, as rails do it, so there is one block and no tool. Riders sit on a `Carrier` that knows the exact line, instead of being pushed as items on a belt: at this speed they would hit the walls of the bends. `Carrier.throwOff` now throws people out of slides, swings and passenger tubes alike; from a tube the push used to get lost.
- 2026-12-25: **Searchlight:** the server only says at whom it shines; the beam's way there is worked out by each client. The mark is vanilla's Glowing, so sentry guns and players need nothing new to see it. The cone of light is shared with the lighthouse (`Glow.cone`).
- 2026-12-25: **Carousel:** the server only tells when it speeds up or slows down; the angle follows from that and the time, so each game moves the horses and their riders by itself and the ride is smooth. All but the post is drawn, so its place must be free but holds no hidden blocks. The horses are vanilla's own model. The tune is ours, played with note block sounds, and only while somebody rides.
- 2026-12-25: **Bucket-wheel excavator:** the bulldozer's digging moved into `EarthMover`, so both leave alone what is built and know trees. The boom swings by itself on both sides, and the server only tells when it starts or stops and where it was. It takes at most 20 blocks in a look, five times a second. When the hold is full, it grinds a stack of stone, earth, sand or gravel to dust, because a hill has thousands of those. What is too big for a block model is drawn with `client/Cuboids`, with textures as large as on blocks.
- 2026-12-25: **Walker:** a `RoadCar` that turns where its driver looks, so it needs no steering keys and goes to the side as well. The stomp hangs on vanilla's own fall distance, and the fist on the horn key, because every vehicle already has that one. It never hits other players or tamed animals. The cab lets a quarter of the damage through.
- 2026-12-25: **Bicycle:** driving on wheels moved out of `RoadCar` into `WheeledVehicle`, which knows nothing of diesel; `RoadCar` adds the engine and the hitch. The bicycle is fast on anything that a pickaxe mines, planks and paths, so that early roads of cobblestone are worth building. Asphalt stays the only road for cars.
- 2026-12-25: **Pinball** reckons with fractions, unlike the other arcade games. That is safe: Java works out + - * / and `Math.sqrt` alike on every computer, and sine and cosine come from `StrictMath`. The server still plays every game again.
- 2026-12-25: **Smokestack:** its foot looks every 2 seconds for a lit block of the tag `rttc:smokes` that it touches, or whose multiblock pattern has a wall there. So machines know nothing of chimneys, but for the boiler, which it tells how much coal to save. The smoke is drawn by the client alone, from the state of the foot.
- 2026-12-25: **Handcar:** no locomotive (no schedule, no loaded chunks), only a cart that gives itself a push while somebody holds forward. A train already takes what pushes any of its carts, so it needed nothing new.
- 2026-12-25: **Warp Gate:** one door with two ends, not a network with addresses: the Linking Tool already does pairs. It opens only while a player is near, and that end alone looks, pays, and keeps the other loaded with a portal ticket, so with nobody near both are idle. Either end's power is enough, or a dead gate on the Moon would strand people. Everything comes out at the front, so nothing lands back in the ring. In one world a vehicle is moved with its passengers and the driver's game is told (`ClientboundMoveVehiclePacket`); between worlds vanilla's `changeDimension` does it. Trailers are moved with their car.
- 2026-12-25: **Linking Tool** works in `onItemUseFirst`: with `useOn`, a block with a screen opened that instead, unless the player sneaked.
- 2026-12-25: **Snow Plough:** clears only what is in the block tag `rttc:ploughed` (snow, leaves, grass, cobwebs), so that it never eats a build or a crop. It looks at the 27 places in front once for each block that it moves on, and only while it rolls forwards. It hurts nobody: a farm animal on the track is no reason to lose it. The wrench that turns a cart around is shared with the carriage in `PaintedCart`.
- 2026-12-25: **Lava Lamp:** the table lamp with another model. The wax is an animated texture and not a renderer, so a whole shelf of them costs nothing; in return all of them move alike.
- 2026-12-25: **Newspaper:** the vanilla book contents and book screen, on an item of our own. The edition is put together once a day and kept, so all papers of a day stack and printing costs nothing. The news are what the chat announces anyway (deaths, advancements, with the same game rules) and bosses by NeoForge's tag. Lecterns don't take it: vanilla's block entity only knows its own two books, and a mixin isn't worth it.
- 2026-12-25: **Particle Collider:** a `TerminalMachineBlockEntity` with recipes of its own type (`colliding`), so JEI and data packs work as everywhere. Netherite Scrap is in it although the Matter Fabricator leaves it out: a block of gold and 100 MJ for each is not a copy, and it comes after everything that netherite is good for. What the client knows about a round (`progress`, `show`) moved from the fabricator into the shared class.
- 2026-12-25: **Micro Black Hole:** pulls only monsters, items and experience, on the server, with one search a tick for 6 seconds. No people: being dragged around by somebody else's toy is no fun, and their own game moves them anyway. No blocks, for the same reason as every other toy.
- 2026-12-25: **Pogo Stick:** the player's own game bounces, as with the hang glider, and only after a jump, so that carrying it around is no nuisance. A turntable for trains was looked at and dropped: trains go both ways, and a wrench turns a cart.
- 2026-12-25: **Wind Chimes:** play in `animateTick`, so each player's own game does it and the server has nothing to do. `Wind.now` is the part of the wind that is the same everywhere.
- 2026-12-25: **Forklift:** takes only what is in the block tag `rttc:forklift`: blocks of one piece that keep all they know in their block entity. No monster spawners, nothing of a multiblock, nothing that others know by its place. It can't be broken while loaded, because a chest inside an item inside a chest is how worlds get broken. The key for jumping is now handled once in `RoadCar` for all of them.
- 2026-12-25: **Flamethrower:** places no fire blocks, so nobody loses a house to it; what it clears is in the block tag `rttc:burns_away`. The drill, the suits and it share one tank for things one carries, `machine/ItemTank`.
- 2026-12-25: **Water Tower:** only for locomotives, so that a tank train that comes for oil doesn't leave with water. Which train stands somewhere is now decided once, in `Trains.standing`.
- 2026-12-25: **Scarecrow:** found through the game's points of interest, as a villager finds a workplace, and only when somebody would trample a field. So hundreds of them cost nothing.
- 2026-12-25: **Rope Bridge:** made of ordinary blocks in eight heights, so that everybody, animals too, can walk on it, and it costs nothing. Its curve is `RopeLine`, as for all other ropes.
- 2026-12-25: No **semaphore signal**: a Signal Rail only works out whether the line is free when a train asks, so its arm could only repeat the red rail, or would have to search the line all the time.
- 2026-12-25: **Hammock:** a sleeping bag for the day. It only uses NeoForge's sleep events, so the rule for how many players must sleep is the same as at night.
- 2026-12-25: **Telegraph:** its wires are ropes (`RopeEnd`), but which ones belong together is saved per dimension in `TelegraphLines`, not found by `BlockNetworks`: that only knows loaded blocks, and a line should work across land that isn't. It is only gone through when a wire or a key changes.
- 2026-12-25: **Popcorn Machine:** the same as the coffee machine inside, so both now extend `machine/ServingMachineBlock` and `ServingMachineBlockEntity`: something in, steam, and a cup or bag that is filled.
- 2026-12-25: **Claw Machine:** played in the world, without a screen, so that others can watch. Where the claw is follows from the time that a phase began, so it only sends something when a player presses. Whoever stops it over a prize always gets it: no luck.
- 2026-12-25: **Helicopter:** what hangs on its hook is an ordinary passenger, so vanilla saves and syncs it. Before it moves, its way is also checked for the box of the load. No minecarts (trains move those) and nothing that a player sits in.
- 2026-12-25: **Periscope:** the view is only a matter of the client: a screen that makes the game look out of a marker (vanilla's camera entity, as for spectators). The screen keeps the player from walking and digging meanwhile, and gives the camera back whatever closes it.
- 2026-12-25: **Fire Engine:** the way of the water is worked out the same on both sides (`FireEngine.path`), so only on and off is sent. What water does to a block is `Watering`, shared with the sprinkler. A vehicle with more than diesel overrides `RoadCar.inlet`.
- 2026-12-25: **Treadwheel:** 150 Nm, between a cow and a horse, for a trap and a villager instead of a lead. Like the horse mill it only puts its monster in place every tick; the one thing it changes on it is that it no longer despawns.
- 2026-12-25: **Laser Satellite:** each belongs to who launched it and to one dimension, and is only a time in a `SavedData` (when it is charged), so nothing ticks. Its blocks are gone without drops, so that it is no quarry. The owner is asked for as the one who breaks them, so protected land stays whole. Rockets that go straight up share `SkyRocket`.
- 2026-12-25: **Sauna:** the closed room is the one of the Oxygen Vent (`AirRoom`), the fire that of the hot tub. How long somebody has sweated is only the length of a mob effect, which vanilla saves and shows.
- 2026-12-25: **Theremin:** every client works out the tone by itself from who stands near and where they look, so nothing is sent and the server does nothing. Its tone is our first looping sound.
- 2026-12-25: **Vault Door:** no `GateBlock`, because it has one size and is one item: nine parts that hold each other as the halves of a door do, and a block entity in the middle, which only ticks while it is open or moves. While it swings one can walk through, and it only gets solid when nobody is in it.
- 2026-12-25: **Motorbike:** it moves on in the same tick when vanilla has stopped it at the second step of some stairs, and only so it is fast enough up there to jump. The car keeps vanilla's way: it is made for roads.
- 2026-12-25: **Radio Telescope and saucer:** the saucer entity stands still at its place and knows only when it came and when it leaves; clients draw the flight from that, so nothing moves over the network. Prices are recipes (`TradingRecipe`), so JEI shows them. It is saved, and one whose time has passed while nobody was there is simply gone.
- 2026-12-25: **Light that things stay visible in** is `Glow.CLEAR` (it was the lighthouse's own): vanilla's lightning layer hides what is drawn after it, such as a cow in a beam.
- 2026-12-25: **Tractor:** what a tool reaches beside and behind a vehicle is `WorkVehicle.strip`, shared with the mower. It never waters, so the Cultivator and the sprinkler keep their jobs.
- 2026-12-25: **Caravan:** sleeping without a bed block works through NeoForge's `CanContinueSleepingEvent`: vanilla does all the rest, also the counting of who sleeps. The caravan only remembers who is in it, and sets them down beside its door. How long its bar is belongs to each kind of trailer now.
- 2026-12-25: **Wrecking Crane:** only the length of the rope and two times are sent; server and clients work out the angle from them (`WreckingCrane.angle`). Unlike the excavator it may break what players have built, but only with the driver's own rights and nothing with an inventory.
- 2026-12-25: **Monster Truck:** what it drives through is the block tag `flattened_by_monster_truck`. The server breaks it a bit ahead of the truck, because the driver's own game would stop at it otherwise.
- 2026-12-25: **Hourglass:** it has no ticker. It keeps when it was turned and how much sand was at the top; a scheduled tick wakes it only when a comparator would see a difference.
- 2026-12-25: **Leaching Plant:** acid is a number inside the plant and not a liquid of its own, so there is no extra machine and no pipe for it. Sulphur is what limits it: it has to come from the Nether. Three crushed ores and never the rare extras, so the macerator stays useful. (Gemini agreed with both.)
