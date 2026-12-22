# RTTC plan

## Next up (for local Claude Code)
1. **M4 design**: settle with Anton what comes first (wind/water or steam) and which machines the shafts power, then plan mode.
2. Small leftover check (Anton, whenever convenient): Options → Resource Packs shows "Programmer Art" directly above
   Default and it can't be removed or moved. In-game textures already confirm it's active.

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
- [ ] M4 Steam: boilers, engines, shafts; first visible-item pipes
- [ ] M5 Rails and carts as main logistics; tunnel bore
- [ ] M6 Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI (multiblock and bloomery pages done), Jade

## M4 draft (NOT approved; from a Claude + Gemini Neon discussion, 2026-12-22)
Starting point for M4's plan mode, after the M3 play test.
- **Boiler:** single block, no steam pipes; engines touch it and share its steam evenly. Takes water from an adjacent
  water block.
- **Shafts:** one power number, not speed + torque. Network per level, marked dirty and rebuilt lazily, never loading chunks and
  never caching BlockEntity references. Too much demand slows all machines equally. Corner/gearbox block from the start.
- **First machine:** mechanical saw (logs → planks, more than by hand). A bellows for the bloomery is a possible second.
- **Pipes:** visible items, spilling at open ends. Exit chosen on entry, re-checked at the centre and the end; limited
  bounces, capped items per pipe. Current contents are sent to players who come into range.
- **Order:** shafts + saw (GameTests first), then boiler + engine, then pipes.
- **Shafts look (Anton, 2026-12-22):** like Better Than Wolves' axles: the model stands still, the texture is animated.
- **For Anton to decide:** wind/water power before steam (Anton's idea, leaning that way); which machines; screens or not.
