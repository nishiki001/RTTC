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
  - [x] Force vanilla's built-in `programmer_art` pack: always on, directly above vanilla, not removable
        (`client/ForcedProgrammerArt` + `mixin/client/PackRepositoryMixin`; confirmed in game).
  - [→] Lime Alpha/Beta grass, foliage and vine colours, only in Classic worlds: **moved to M2**. The colours
        go in the `rttc:` biome JSONs, which only exist in Classic, so no client-side signal is needed.
  - [x] Water colour: calibrated against the Alpha reference in M2 (#738EFF); Anton accepted it as is.
- [x] **M2 Classic world preset** (accepted by Anton 2026-11-21): Beta-style terrain, 17 `rttc:` 1.2.5-era biomes, −64..320, no deepslate,
      carver caves only, curated structures. Plan: `docs/plans/m2-classic.md`. Steps: [x] 0 plan  [x] 1 Java  [x] 2 core data +
      spike  [x] 3 G1 biomes  [x] 4 G2 tags  [x] 5 review.
- [ ] **M3 Stone age**: flint tools, work stump, charcoal pit, bloomery. See "M3 plan" below. Steps: [x] 0 plan
      [x] 1 tools/overrides  [x] 3 stump  [x] 4 charcoal pit  [x] 5 bloomery  [x] 2 datagen (moved after the blocks)  [x] 6 art/tests/review. **Code-complete; awaiting Anton's play test.**
- [ ] M4 Steam: boilers, engines, shafts; first visible-item pipes
- [ ] M5 Rails and carts as main logistics; tunnel bore
- [ ] M6 Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI, Jade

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

## M4 draft (NOT approved; from a Claude + Gemini Neon discussion, 2026-12-22)
Starting point for M4's plan mode, after the M3 play test.
- **Boiler:** single block, no steam pipes; engines touch it and share its steam evenly. Takes water from an adjacent
  water block.
- **Shafts:** one power number, not speed + torque. Network per level, marked dirty and rebuilt lazily, never loading chunks and
  never caching BlockEntity references. Too much demand slows all machines equally. Corner/gearbox block from the start.
- **First machine:** mechanical saw (automates the work stump). A bellows for the bloomery is a possible second.
- **Pipes:** visible items, spilling at open ends. Exit chosen on entry, re-checked at the centre and the end; limited
  bounces, capped items per pipe. Current contents are sent to players who come into range.
- **Order:** shafts + saw (GameTests first), then boiler + engine, then pipes.
- **For Anton to decide:** shafts as simple blocks with an animated texture (cheap, old-school) or real 3D spinning;
  boiler/engine with a small furnace-style GUI or no GUI like M3.
