# M3 plan: stone age (accepted by Anton 2026-12-22)

### Context
M3 is RTTC's opening: 30–60 minutes of play, light, no grind. It ends with the player's first iron. Anton chose:
- **Start:** trees can still be punched, but flint tools replace wooden tools.
- **Iron:** the bloomery is the only early source of iron; the vanilla furnace can't smelt iron.
- **Charcoal:** a classic log-pile charcoal pit.

Consequences:
- No bloom hammering: the bloomery gives ingots directly.
- The crafting table stays vanilla.

These rules are global, since RTTC is the whole game. Unlike the Classic biomes, they apply in every world type.

### Player loop (target ~30–60 min)
punch logs → planks/sticks → gravel → flint (drop chance raised) → **flint tools** → stone → stone tools →
2 sticks = **fire starter** → **charcoal pit** (logs → charcoal) → clay + sand → **adobe bricks** (vanilla furnace)
→ **bloomery** tower → **iron ingots** → flint and steel (vanilla recipe).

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
4. ~~Work stump~~: built, then removed 2026-12-22 (Anton: too much, not old-Minecraft enough). Planks come from vanilla crafting.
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
6. **Bloomery** (redone 2026-12-22, Anton's design; the first version was a single block without a screen):
   - 3x3x4 tower of 28 adobe bricks, solid base, hollow above, open top without corners, controller in the middle of a side at the bottom
     (`BloomeryBlock.PATTERN`, on the shared `multiblock/` system). Controller recipe: 8 adobe bricks around a furnace.
   - Screen: ore slot, fuel bar (16 charcoal) with its slot, output, and a flame icon clicked with a fire starter or flint
     and steel (`BloomeryMenu.clickMenuButton`).
   - 1 ore + 1 charcoal → 1 iron ingot in 15 s. Charcoal only (`#rttc:bloomery_fuel`).
   - **Fire starter:** 2 sticks, 8 uses, 40% chance.
7. **No iron from furnaces:** `neoforge:false` overrides for `iron_ingot_from_{smelting,blasting}_{raw_iron,iron_ore,deepslate_iron_ore}`.
8. **Creative tab** "RTTC" in `ModRegistries.CREATIVE_TABS` with all M3 items.

### Art
16×16 sprites in the style of `docs/art-bible.md`, from `scripts/art/stone_age.py`, `adobe.py` and `bloomery_gui.py`, some
starting from Gemini's images (`scripts/art/gemini/`):
- (flint tools: no longer drawn; vanilla's stone tools darkened at load time, see DECISIONS 2026-12-22);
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
  - loot (smouldering pile drops nothing; charcoal pile 1–2 charcoal; bloomery itself);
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
  - Recipes: no wooden tool and no furnace iron recipe; the flint tool recipes exist.
- `./gradlew build` after every step.
- **devshots** test scene (bloomery lit and unlit, pit smouldering, flint tools in item frames),
  screenshots added to a page for Anton, with no clicks needed.
- **Anton in game:** play the loop once from a fresh world, aiming for under an hour to first iron.
