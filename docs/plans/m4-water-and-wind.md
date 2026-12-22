# M4 plan: water and wind (design with Anton, checked with Gemini Neon, 2026-12-22; approved by Anton)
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
