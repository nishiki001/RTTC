# RTTC plan

## Next up (for local Claude Code)
1. **M5 steam** (draft below): settle the design with Anton first.
2. Small leftover check (Anton, whenever convenient): Options → Resource Packs shows "Programmer Art" directly above
   Default and it can't be removed or moved. In-game textures already confirm it's active.

## Overnight 2026-12-23 (asked for by Anton; each step reviewed, tested, in the wiki and committed on its own)
First bronze took Anton 2.5 hours, first iron 1.5 hours with detours: the pace is good.
1. [x] Iron hammer texture from a vanilla tool with a plain rectangular head; iron plate flat, a simple square with a gradient.
2. [x] Bloomery half as fast again: 60 s an ingot, 30 s with bellows, so that two bloomeries are worth it. The crucible stays at 20 s.
3. [ ] Metal chests from plates, with more room than a wooden chest (own textures and code, not Iron Chests').
4. [ ] Rice: planted in shallow water, two blocks tall, harvest the top; rice bread and rice balls. Flax: seeds, gives string.
5. [ ] Leather: log in the millstone -> tanning agent. **Agitated vat**, a wooden tub with a propeller at the bottom, turned by water wheels: up to 4
   buckets of water, 1 tanning agent a bucket, rotten flesh; sneak-right-click seals it with a lid; leather after about 10 minutes. Stops turning =
   the batch starts over (default, not confirmed: ingredients are kept, 4 flesh a bucket -> 4 leather).
6. [ ] M5 steam (below): boiler, engine, trip hammer, pump, drill, item pipes, steam upgrades for bloomery and crucible.
7. [ ] Advancements for the whole progression: flint tools, fire starter, bloomery, first iron, ... up to steam.

## Milestones
- [x] M0 Bootstrap: renamed template, CLAUDE.md, agents, docs
- [x] M0.5 Gemini wired up and smoke-tested (`agy`, lang-key smoke test passed and reverted)
- [x] M0.6 Two-tier Gemini path (`scripts/gemini-team.py`: Neon plans/reviews, parallel Hydrogen workers), smoke-tested and reverted
- [x] **M1 The Look** (closed 2026-11-21; colours and textures finished in M2)
  - [x] Force vanilla's built-in `programmer_art` pack: always on, directly above the mods' resources, not removable
        (`client/ForcedProgrammerArt` + `mixin/client/PackRepositoryMixin`; confirmed in game).
  - [→] Lime Alpha/Beta grass, foliage and vine colours, only in Classic worlds: **moved to M2**. The colours
        go in the `rttc:` biome JSONs, which only exist in Classic, so no client-side signal is needed.
  - [x] Water colour: calibrated against the Alpha reference in M2 (#738EFF); Anton accepted it as is.
- [x] **M2 Classic world preset** (accepted by Anton 2026-11-21): Beta-style terrain, 17 `rttc:` 1.2.5-era biomes, −64..320, no deepslate,
      carver caves only, curated structures. Plan: `docs/plans/m2-classic.md`. Steps: [x] 0 plan  [x] 1 Java  [x] 2 core data +
      spike  [x] 3 G1 biomes  [x] 4 G2 tags  [x] 5 review.
- [x] **M3 Stone age** (accepted by Anton 2026-12-22, tried but no full playthrough): flint tools, charcoal pit, bloomery.
      Plan: `docs/plans/m3-stone-age.md`.
- [x] M4 Water and wind (built; Anton has not tried all of it yet): shafts, water wheel, windmill, saw, bellows, millstone, crucible and bronze
- [ ] M5 Steam: boilers, engines, trip hammer, pump, drill; first visible-item pipes
- [ ] M6 Rails and carts as main logistics; tunnel bore
- [ ] M7 Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI (multiblock and bloomery pages done), Jade

## M4 plan: water and wind (design with Anton, checked with Gemini Neon, 2026-12-22; approved by Anton)
iron → water wheel, shafts, saw → bellows (faster bloomery), millstone → windmill → tin and the crucible → bronze → M5 steam.

### Content
- **Power:** one number, called Nm for the sound of it. Sources on a network add up; if the machines need more than there is,
  everything stops (Anton). Saw and millstone always need theirs, because they always turn.
  Speed (Anton) gives windmills their point: water wheels turn at 1 rad/s, windmills at 2, and machines work as fast as they turn. No gears;
  different speeds jam. First guess: water wheel 200, windmill 600, steam engine 2000; bellows 100, saw 200, millstone 400, trip hammer 800+.
- **Shaft, gearbox:** like Better Than Wolves' axles: static model, animated texture. Only wheels have a direction: opposite ones on the same axis cancel out. The gearbox
  connects all 6 sides.
- **Materials (Anton):** shafts, gearboxes and clutches come in every `KineticMaterial` and all connect. Each has a limit: wood 800 Nm,
  iron 3200. More power than the weakest part takes breaks it after 5 seconds of creaking.
- **Clutch (Anton):** lets go on redstone, for example to save a windmill's shafts in a storm.
- **Wind (Anton):** more in rain and much more in thunderstorms, enough to break wooden shafts. The formula should be a pain on purpose,
  so that players work out the best spot: height with an odd best value, free space around it, neighbours stealing wind, a slow
  wobble over the day. The windmill shows its factors on right-click, and the wiki prints the whole formula.
- **Water wheel, windmill:** the only things that really turn (block entity renderer). Forgiving about where the water is.
- **Machines have no screen.** Right-click with an empty hand on any part shows for example "200 / 300 Nm (67%)". Items are thrown in,
  put in by hand or by hopper; the output goes into an inventory next to it, or drops. Blocked output pauses the machine.
- **Saw:** 6 planks per log. **Millstone:** bone → 6 bone meal, cobblestone → gravel → sand, flowers → 2x
  dye, sugar cane → 2 sugar, wheat → flour → more bread. No ore doubling: that is the macerator's job.
- **Bellows:** pointing at an air hatch (Anton) in the bottom layer of a bloomery, doubles its speed for the same charcoal. Any fire can be `Stokable`.
- **Iron plates (Anton):** 2 ingots → 1 plate with an iron hammer (tag `rttc:hammers`), 3 → 2 with steam, 1 → 1 with electricity. Vanilla's
  hopper takes 5 plates.
- **Tin ore** in every world type, only in new chunks.
- **Crucible:** wide, low adobe multiblock on `multiblock/`, with an iron lining (hollow cube, open top, iron plates) as a part
  inside it. Screen: two metal slots, charcoal, heat. 3 copper + 1 tin → 3 bronze (one lost on purpose). Gets hot enough only with two bellows
  running at 2 rad/s, so from a windmill. Bronze is for steam parts, not tools.

### Code (`kinetic/`, shared by every machine)
- Shafts and gearboxes are plain blocks without block entities and can't be pushed by pistons. Only sources and machines have one.
- `KineticNetworks`, one per level, not saved. A network is found by flood fill when somebody asks and nothing valid is cached. It
  keeps the places only: shafts, sources, consumers. Supply and demand are added up at most once a tick, from those that work.
- Never loads chunks. A network also remembers the unloaded chunks at its edge, and is dropped when any of its chunks loads or
  unloads, or a block in or next to it changes.
- Over 512 shafts it stops and says so, instead of silently splitting.
- `TURNING` on shafts drives the animated texture and flips for the whole network at once (rare, only between none and some power).
- Saw and millstone share one base and use real recipe types, with one JEI page kind.

### Steps (each one playable, reviewed and tested before its commit)
1. [x] Network, materials, shaft, gearbox, clutch, water wheel, saw
2. [x] Bellows, millstone, hammer, iron plates, hopper recipe, wheels that turn as one
3. [x] Windmill with its formula and storms
4. [x] Tin ore
5. [x] Rotation speed, siding
6. [x] Crucible, bronze

## M5 draft: steam (from a Claude + Gemini Neon discussion, 2026-12-22)
- **Boiler:** single block, no steam pipes; engines touch it and share its steam evenly. Takes water from an adjacent water block. Made
  with bronze. Engines feed the M4 shaft network.
- **Machines that need steam:** trip hammer (3 ingots → 2 plates; an electric machine in M7 makes 1 from 1), pump, drill.
- **Idea (Anton, not decided):** early machines waste a little, later ones do not: steam upgrades for the bloomery and crucible, and a better
  alloy furnace that gives all 4 bronze.
- **Pipes:** visible items, spilling at open ends. Exit chosen on entry, re-checked at the centre and the end; limited
  bounces, capped items per pipe. Current contents are sent to players who come into range.
