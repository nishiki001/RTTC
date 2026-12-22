# RTTC plan

## Next up (for local Claude Code)
1. Anton tries out the night of 2026-12-23 (list below): pace of the steam stage, looks, sounds.
2. **M6 rails**: settle the design with Anton first.
3. Small leftover check (Anton, whenever convenient): Options → Resource Packs shows "Programmer Art" directly above
   Default and it can't be removed or moved. In-game textures already confirm it's active.

## Overnight 2026-12-23 (asked for by Anton; each step reviewed, tested, in the wiki and committed on its own)
First bronze took Anton 2.5 hours, first iron 1.5 hours with detours: the pace is good.
1. [x] Iron hammer texture from a vanilla tool with a plain rectangular head; iron plate flat, a simple square with a gradient.
2. [x] Bloomery half as fast again: 60 s an ingot, 30 s with bellows, so that two bloomeries are worth it. The crucible stays at 20 s.
3. [x] Metal chests from plates, with more room than a wooden chest (own textures and code, not Iron Chests').
4. [x] Rice: planted in shallow water, two blocks tall, harvest the top; rice bread and rice balls. Flax: seeds, gives string.
5. [x] Leather: log in the millstone -> tanning agent. **Agitated vat**, a wooden tub with a propeller at the bottom, turned by water wheels: up to 4
   buckets of water, 1 tanning agent a bucket, rotten flesh; sneak-right-click seals it with a lid; leather after about 10 minutes. Stops turning =
   the batch starts over (default, not confirmed: ingredients are kept, 4 flesh a bucket -> 4 leather).
6. [x] M5 steam: boiler, engine, trip hammer, pump, drill, item pipes, steam upgrades for bloomery and crucible.
7. [x] Advancements for the whole progression: flint tools, fire starter, bloomery, first iron, ... up to steam.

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
- [x] M4 Water and wind: shafts, water wheel, windmill, saw, bellows, millstone, crucible and bronze.
      Plan: `docs/plans/m4-water-and-wind.md`.
- [x] M5 Steam (built; Anton has not tried it yet): boilers, engines, trip hammer, blower, pump, drill; first visible-item pipes.
      Plan: `docs/plans/m5-steam.md`.
- [ ] M6 Rails and carts as main logistics; tunnel bore
- [ ] M7 Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI (multiblock and bloomery pages done), Jade
