# RTTC plan

## Next up (for local Claude Code)
1. Anton tries out what was built on 2026-12-23 (lists below): pace, looks, sounds, and which of it stays.
2. Small leftover check (Anton, whenever convenient): Options → Resource Packs shows "Programmer Art" directly above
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

## Steam, second half (Anton, 2026-12-23; design checked with Gemini Neon)
1. [x] Numbers: vat 1 leather a bucket and its lid comes off without power; crucible 40 s, 2 bronze.
2. [x] Tanks: clear cubes that show their fluid and keep it when broken: glass, copper, iron, bronze, diamond (16 to 256 buckets).
3. [x] Steam is a real fluid. **Fluid pipes** hold nothing and never tick: a network of them (flood fill shared with the shafts) hands what is pushed in to
   everything at its ends, evenly. Pumps push, boilers push steam out of their **top**, a mechanical actuator empties tanks. Machines that touch a
   boiler still need no pipe. The boiler starts giving at half and stops when empty, so an overloaded one stops everybody.
4. [x] **Steam Bloomery** and **Steam Crucible**: multiblocks of adobe and bronze casing with a hatch for the steam. Bloomery: a second small arrow where
   charcoal and steam blend; faster, less charcoal. Crucible: 3 bronze instead of 2, a bit less charcoal. The steam blower goes, they do its job.
5. [x] **Large boiler**, 3x3x3 of bronze casing: many engines, less coal for each. A second tier when there is steel.
Open: steam hammer as a multiblock (the trip hammer is one block now); ores with a 50% chance of a second one (Anton isn't sure; or leave it to
the macerator in M7). Not wanted: steam compressors and extractors.

## Long session from 2026-12-23 (Anton: "work as long as you can for the next 10 hours, add as much as you can, take design choices")
Anton's feedback, first:
1. [x] Metal chests: simpler texture, old vanilla style.
2. [x] Vat: plain oak planks, much lighter; metal bands 1-2 pixels thin; a stirrer inside that visibly turns, of iron.
3. [x] Hammer item: option number 3 (symmetric head). Rice ball: a plain triangle, no seaweed. Tanks: simpler, thinner borders, less modern.
4. [x] Steam Bloomery and Steam Crucible are *upgrades*: their base layer is **bronze-encased adobe bricks**, a new block, with their own controllers.
5. [x] Pipes: no extractor pipe; a **mechanical actuator** driven by a shaft pulls things out, and more power means more. Pipe materials each have a function, as in
   BuildCraft. Gates that work by themselves come with electricity.
6. [x] Drill: Anton doesn't see how it works or what it is for. Make it useful and explain itself.
7. [x] Trip hammer as a multiblock: Anton isn't sure but leans to it. Bronze's colour stays as it is.

Then new content (talked over with Gemini, `consult-nextbatch`); when the list is finished, make the next one:
8. [x] **Fire bricks and coke oven** (3x3x3, no power, no screen): coal → coke + 250 mB creosote, 30 s. Coke burns twice as long as coal. Creosote makes treated planks.
9. [x] **Blast furnace** (3x3x4 of fire bricks, a hearth): iron ingot + coke → steel, faster with steam. Steel ingot, block, plate, shaft line (20000 Nm), tools.
   No steel chests or tanks.
10. [x] **Beam engine**: a big visible steam engine multiblock for a large boiler, which makes steel shafts worth it.
11. [x] **Conveyor belts** of treated planks and leather on a shaft: carry items, mobs and players; faster shaft, faster belt.
12. [x] **Stamp mill**: 2 raw ore → 3 crushed. Loud, visible, no screen. The macerator (2 for 1) stays for electricity. No washing step.
13. [x] **Lift** (rope and platform) and **fan** (pushes items and mobs, nothing else).
14. [x] **Harvester**: a scythe rotor that cuts and replants crops. **Tree saw**.
15. [x] Fun: leather backpack, bronze diving helmet, steam whistle, rock drill (handheld, on steam).

M6, rails (talked over with Gemini, `consult-rails`):
16. [x] **Trains**: a chain couples any minecarts, up to 10. The first cart moves like vanilla's, the others follow the exact way it took.
17. [x] **Steam locomotive**: coal and water, drives by itself or with a driver, keeps its chunks loaded while it drives.
18. [x] **Stations**: a rail where trains wait until nothing has been loaded or unloaded for a while. Actuators also reach carts (items, fluids, coal and water).
19. [x] **Tank cart**.
20. [x] **Steel rails**, faster on straight track.
22. [x] **Routing rail**: redstone by the locomotive's colour, or full/empty.
21. [x] **Tunnel bore**: drives by itself, digs 3x3, lays rails, pulls chest carts.

M7, electricity (talked over with Gemini, `consult-electric`):
23. [x] **Basics**: dynamo, bare and insulated cables, accumulator, macerator, electric furnace, plate press, lamp. 100 V, 1% lost for each block.
24. [x] **Battery tools**: battery, charging in the accumulator, electric drill, chainsaw, jetpack.
25. [x] **1000 V**: transformer, alternator (multiblock for the beam engine), overvoltage bangs, Tesla coil, breaker switch.
26. [x] **Electric motor**. It also drives the mechanical actuator, so pipes need no gates of their own.
27. [x] **Quarry** with a visible frame and drill head.
28. [x] **Reactor** (`consult-reactor`): uranium, a 5x5 core of rods, channels and reflectors, meltdown, and a steam turbine (96 kW, 1000 V).

M8, what all that power is for:
29. [x] **Teleporter**: pads in pairs, a big gulp of energy for each jump, more for a longer way.
30. [x] **Force field**: keeps monsters and explosions out of a base while it has power.
31. [x] **Automatic workbench** on a shaft; its grid remembers the pattern.
    No gears (as agreed in the M4 plan: speed is what makes windmills and steam worth it) and no flywheel.

M9, oil (talked over with Gemini, `consult-oil`):
32. [x] **World anchor**, which keeps chunks loaded for ender pearls, and **reinforced stone and glass**, which no explosion breaks.
33. [x] **Oil** in the world: a rare fountain in a black pool, with a big ball of it deep below. The pump sucks it up, and lowers its hose as it goes. Finite.
34. [x] **Refinery** (multiblock, 100 V): oil -> diesel and tar. When there is no room for more tar it burns it off, so that never stops the diesel.
35. [x] **Diesel generator**: 24 kW with 1000 V, starts at once, stops with redstone. **Asphalt** from tar: walk faster on it. A **diesel locomotive**.

M10, mischief and comfort:
36. [x] **Dynamite**, industrial TNT and a **nuke**, which works through its crater bit by bit.
37. [x] **Mining laser** with a few modes.
38. [x] **Filler** with landmarks: fill, clear, flatten.
39. [x] **Solar panel**. No geothermal generator (it would make coal and oil pointless; since R26 there is a geothermal well, late and large) and no nano suit (jetpack and force field do that).

M11, factories (talked over with Gemini, `consult-nextbatch2`):
40. [x] **Manual**: the wiki's own pages in the game, with search; H over an item looks it up. One with the first log.
41. [x] **Factory blocks**: steel beams, catwalks with railings that come by themselves, roller shutters of any size, corrugated iron, checker plate, windows, chain link fence, hazard stripes.
42. [x] **Gauge**: a dial that shows how full or fast the machine behind it is, with a redstone signal above a mark.
43. [x] **Radio**: wireless redstone on a frequency of three dyes.
44. [x] **Ore scanner** that says how much ore there is around, not where: to find a place for a quarry.
45. [x] **Steam cannon** for items, dynamite and players.
46. [x] **Hot air balloon**, small as a boat.
    Not: linked chests (they would make trains pointless) and canned food (food stacks anyway).

M12, more to play with (talked over with Gemini, `consult-m12`):
47. [x] **Train signals**: a rail where a train waits while another one is on the stretch ahead.
48. [x] **Storage crate**: a lot of one item, shown on its front.
49. [x] **Block breaker and placer** on a shaft.
50. [x] **Logic plate**: one flat block for all redstone gates.
51. [x] **Matter fabricator**: what to do with a reactor's power in the end.
52. [x] **Ruins** of old sheds and derailed trains in the world.
53. [x] **Jade**: what machines do, by looking at them.
    Not: a car (much work, and jetpack, trains and balloon do the same).

M13 (talked over with Gemini, topic `m13`): things to connect, to travel with and to laugh about.

54. [x] **Redstone cable**: insulated, in 16 colours, climbs walls.
55. [x] **Zip line**: slide down a rope between two posts.
56. [x] **Ender pouch**: your own ender chest in your pocket. No linked chests: trains must stay worth it.
57. [x] **Display board**: shows what a gauge measures, big enough to read from afar.
58. [x] **Alarm**: a howler for reactors, with a choice of sounds.
59. [x] **Weather rocket**: ends a thunderstorm, or begins one.
60. [x] **Magnet**: pulls in what lies around.
61. [x] **Bunker**: a rare big ruin underground.
    Not: pipe gates (sorting pipes and gauges do it), cooking (a grind), meteorites, mob grinders (the Tesla coil is one).

M14 (talked over with Gemini, topic `m14`): what Tekkit had and we don't yet.

62. Solar panel: we had one already.
63. [x] **Charging pad**: step on it, and everything with a battery fills up.
64. [x] **Recycler and scrap boxes**: junk goes in, a surprise comes out.
65. [x] **Paintings**: posters for a factory wall.
66. [x] **Barbed wire and land mine**.
67. [x] **Neon tubes** in 16 colours.
68. [x] **Blueprint and Builder**: copies a building. Block states only, never what is inside; costs what it costs.
69. [x] **Sentry gun**: shoots arrows at monsters.
70. [x] **Steamboat**, if there is time.
    Not: tiers of solar panels, foam sprayer, mob grinders, cars.

**M15**, talked over with Gemini (topic `m15`):

71. [x] **Electric gear**: goggles for the dark, leggings to run, spring boots. The jetpack stays the chest piece.
72. [x] **Sprinkler**: on a fluid pipe; wets fields, puts out fires, helps crops a little.
73. [x] **Steam calliope**: pipes that play notes with redstone.
74. [x] **Steel door and trapdoor, keypad** with a code that only the server knows.
75. [x] **Station clock**: 1x1, or 3x3 out of the same block.
76. [x] **Tin cans**: small bites that stack, packed in a crafting grid.
    Not: parachute, loading crane, brewery, floodlight (invisible light blocks would be left behind in unloaded chunks).

**M16**, talked over with Gemini (topic `m16`): far away and up in the air.

77. [x] **Power lines** between insulators, up to 48 blocks each. Zip lines and they share `rope/`.
78. [x] **Flood gate**: the pump's opposite.
79. [x] **Level crossing**: a gate with a lamp and a bell, on redstone. The game's own detector rail sees trains.
80. [x] **Launch pad**: throws whoever steps on it.
    Not: submarine, fish trap, concrete in the vat (its batches take ten minutes and tanning agent).

**M17**, talked over with Gemini (topic `m16`): life in the factory.

81. [x] **Feeding trough and shearer**: animals, which had nothing so far.
82. [x] **Paint sprayer**: another colour for whatever is coloured.
83. [x] **Phonograph** and records with our own music.
84. [x] **Radar screen**.
85. [x] **Coffee**.
86. [x] **Tube for people**, with a carrier like the zip line's.
    Not: vending machine, slot machine.

M18, more to do with power (talked over with Gemini):
87. [x] **Freezer**: ice out of water and obsidian out of lava, with electricity.
88. [x] **Monster machine**: put in what a monster drops, and with a lot of power that monster comes out. For sentry guns and Tesla coils.
89. [x] **Liquid experience**: a drain that takes levels and orbs, gives them back, and fills Bottles o' Enchanting. Goes through fluid pipes.
90. [x] **Neon sign**: big glowing letters; the text comes from a name tag, the colour from a dye.
91. [x] **Pipe meter**: items a minute on a gauge or a display board.
    Not: elevator (tubes, zip lines and teleporters are enough, and a floor that moves lets people fall through), weather machine, incinerator (the recycler eats everything), Ferris wheel.

M19, a reason to build it all (talked over with Gemini):
92. [x] **Item collector**: pulls in what lies around it and puts it into a chest or pipe.
93. [x] **Parcel office**: somebody far away wants so many of something, and pays in emeralds. Works with pipes.
94. [x] **Engineer**: a villager who works at a drafting table, buys what we make and sells parts.
95. [x] **Departure board**: a display board on a station rail says when the next train is due.
96. [x] **Moon rocket**: the end goal. A big multiblock that needs every branch of the mod; it takes off, and there is something to bring home.
    Not: vending block, ferry, concrete machine (the flood gate wets powder).

M20, something for the road (talked over with Gemini):
97. [x] **Moon panel**: a solar panel for the night, made with moon rock.
98. [x] **Weather station**: redstone for rain and storms, and says when the weather changes.
99. [x] **Showcase**: one thing under glass.
100. [x] **Road car**: diesel, two seats, only fast on asphalt.
101. [x] **Fuel pump and road markings**.
    Not: track layer (the tunnel bore lays rails), fireworks machine (a dispenser does it), bounce pad (the launch pad), chute.
M21, the Moon itself (talked over with Gemini, which said yes to the smallest whole version: no new metals, mobs or airtight rooms):

102. [x] **The Moon**: a dimension of cratered dust with two ores; black sky, light bodies, nothing to breathe.
103. [x] **Flying along**: one seat during the countdown, a return capsule up there.
104. [x] **Life support and recall device**.
105. [x] **Wrench**: turns machines, takes them down when sneaking.
106. [x] **Moon field and moon lamp**: what else crystals are good for. The road car is fast on moon dust, too.
107. [x] **Moon ruins**: a lander, an outpost and a monolith, each with a chest.

M22, odds and ends (talked over with Gemini):
108. [x] **Ender crate and tank**: 16 colours, each with one content everywhere.
109. [x] **Grappling hook**.
110. [x] **Disco floor**.
111. [x] **Moon greenhouse**: crops need air up there.
    Not: speed upgrades, trash can (the recycler), ticket gate.

M23, a last small batch (talked over with Gemini):
112. [x] **Hang glider**.
113. [x] **Lightning collector** under a lightning rod.
114. [x] **Lava generator**.
115. [x] **Cheese and pizza**.
    Not: tape measure (F3 and the blueprint), scaffold (vanilla has one).

M24, for builders and travellers (talked over with Gemini):
116. [x] **Pocket workbench**.
117. [x] **Horn** for trains and cars (G).
118. [x] **Builder's wand**.
119. [x] **Stairs, slabs and walls** of adobe, fire and moon bricks, moon stone and reinforced stone.
120. [x] **Smoke machine**, in 16 colours.
    Not: mailbox, electric fence, headlights (moving light leaves ghost blocks), ender bucket.

## Anton's review of the tour (2026-12-23), step by step
Liked as it is: chests, tanks, flood gate, lift, crates, teleporter, force field, oil, factory blocks, control room, paintings, disco, showcase, pizza, car, moon, stairs, gear.
Where this differs from older notes, this counts. Big steps (from R3 on) get their own design, talked over with Gemini, before they are built.

**R1, quick fixes**
- [x] Vat: no spinning thing on the lid. The rest stays.
- [x] Steam engine: the wheel's rim looks full of holes; make it solid. Beam engine has the same wheel.
- [x] Pipes don't visibly reach the chest or machine they connect to.
- [x] Conveyor belt: belt and housing have nearly the same colour.
- [x] Fan: it is made of treated planks, so it stays.
- [x] Quarry: the frame's upper corners have artifacts.
- [x] Steam drill: walls of bronze casing at the corners instead of iron bars. Drills that stand already need theirs changed.
- [x] Manual: overlapping title (done in 665dc57).

**R2, extraction and looks**
- [x] **Extractor pipe** as BuildCraft's wooden pipe: it sits at the chest, and the mechanical actuator is the engine at its side that drives it.
- [x] New models: stamp mill, beam engine (crankshaft with bearings, thicker wheel and beam), locomotives (one closed cart, bronze, short chimney), tunnel bore (as big as its tunnel), shearer, steamboat, balloon.
      The diesel generator waits for R6, where it becomes an engine.
- [x] Hardened Glass for multiblocks: from glass in a furnace, only a rim, connected.
- [x] Crates of copper, bronze and diamond.

**R3, bricks and boilers**
- [x] Fire bricks for the blast furnace only after the Nether: brick in the millstone -> brick dust; with clay and blaze powder -> fire clay -> furnace. The coke oven gets a brick of its own, before the Nether.
- [x] Large boiler 3x3x4, and in tiers: bronze, steel, one more later. Slow to heat up.
- [x] Left from R2: fluids visible in pipes, a simpler shearer.

**R4, manual**: explains the whole mod by itself.
- [x] A chapter for each of the six ages, contents grouped by topic, Progression as the whole mod on one page.
- [x] Every multiblock in 3D, to turn and to take apart; 42 pictures.
- [x] Explained: volts and watts, dynamo and alternator, steam cannon, melodies on the calliope, parcel office, how trains keep time.
- [x] Steel-encased bricks for the steel boiler, Large Bronze Boiler, a pale yellow line on all fluid pipes.

**R4b, bees** (asked for on 2026-12-23; a style of our own, not Forestry's; talked over with Gemini). Wax seals the pipes for fluids.
- [x] Wild nests in Classic worlds too, a smoker, swarms as items with a breed and nothing hidden.
- [x] Skep (straw, early) and Beehouse (treated planks, pipes). They want flowers nearby; the more kinds, the faster.
- [x] Breeding in the world: two different breeds close together, an empty skep or beehouse beside them, and progress that can be read.
- [x] Combs become wax and honey. Fluid pipes = copper plates + glass + wax. No breeds that make metals or mob drops.
- [x] Second round: Beehouse, Apiary and Bee Tower with frames and a screen, climate, a centrifuge on a shaft, extras in the combs, everything automatic.
- Later: a multiblock for bees, more breeds with their extras (one for the cold, Nether), pollination with the farm (R5), tea with honey.

**R5, the big farm** (instead of harvester and tree saw; own name, not "multi-farm"): modular and square, needs electricity, water and fertilizer. Modes: crops, fruit trees, forest. Sprinklers on top. Upgrades from
electronics (hygrometer, acidity sensor). Fruit trees: apple, mango, more. Tea plant and brewed tea.
- [x] Step A, plants: fruit trees (apple, lemon, mango), tea with lemon and honey, fertilizer
- [x] Step B, the **Cultivator**: a tower in the middle of a square field, four quarters with a plan each. Harvester and Tree Saw are gone
- [x] Step C, the tower as the user wants it: waxed adobe bricks, three sizes, hatches and modules in its walls, a ring of Diffusers
- [x] Step D, a colour for every quarter, and a button for each: cut the trees for wood, or pick the fruit
- Later, new trees with a wood of their own: **walnut** (nuts) and **maple** (syrup, collected from the trunk). In the Cultivator they get the same button.
- Later (the user's idea, to talk over first): a **greenhouse**, a glass house around the field in which everything grows faster, together with the Cultivator.

**R6, power** (talked over with Gemini on 2026-12-23), one commit for each step, with tests:
- [x] A. **Diesel Engine** instead of the diesel generator: 16000 Nm at 4 rad/s, as strong as a beam engine, so it turns one alternator. 48 mB of diesel a second at full load, less with less to do.
- [x] B. **Dynamos in three tiers by their magnets**: iron as now, cobalt, neodymium. Better ones get more out of the same shaft and take more torque. No new ore in the Overworld that explored worlds would lack: the metals come out of the macerator (cobalt from iron and copper ore, neodymium from uranium ore). Maybe later an electrolyzer as a second way to neodymium.
- [x] C. **Alternator coils** to choose: copper, gold, superconducting (copper, neodymium and Moon Crystal). Mixed ones count one by one, so they can be replaced one at a time.
- [x] D. **Turbine rotors** to choose: bronze 96 kW, steel 110 kW from the same steam. The best one (about 122 kW) comes with the Moon metal in R9.
- [x] E. **Inverter**: solar and moon panels connect only to each other and to an inverter, never to cables. Decided where they connect, not by a voltage: a network joins first and looks at volts later.
- [x] F. **Power lines** with 10,000 V and a line transformer (200 kW) at each end, a multiblock whose coils decide what gets lost. Insulators don't connect to ordinary cables. Very long, little loss.
- [x] G. **Reactor sizes**: 3x3, 5x5 and 7x7 places, as wide as the reactor.
- [x] G2. **Screens** for every machine but the crudest (asked for on 2026-12-23): one shared panel.
- [x] H. **Lightning tower** (Anton, 2026-12-23): a multiblock in 3 tiers shaped like the Eiffel Tower, taller and wider with each; some logic behind the height as in GregTech, but no fences to count. Coils
      at its foot keep more of each strike. A strike is a huge burst: what the cables can't take is lost.
- [x] I. **Battery bank**: a multiblock store that takes in as much as comes and gives it out at a voltage of choice; dearer than transformers, so it doesn't replace them. Better cells with better materials (sodium, lithium).
- [x] J. **Liquid nitrogen**: something that compresses air, the freezer cools it down, and pipes bring it to a **superconducting cable** (our alloy inside glass) that carries any power as long as it is cold.
      Tiers 2 and 3 of the tower need it.
- [x] K. Maybe an **electrolyzer** for lithium and sodium, and as a second way to neodymium.

- [x] L. Second look: copper tower, cable through the cryostat, graphs of temperature and current.
- Later: more for the **electrolyzer**, such as splitting water (oxygen and rocket fuel, R9) and separating powders.

**R7, oil** (done 2026-12-23, with steam): **distillation tower** instead of the refinery: every layer more gives one more product and needs more power: tar, diesel, gas, kerosene. Kerosene becomes rocket fuel in a refinery.

**R8, balance** (done 2026-12-24): much bigger nuke; monster machine stronger and more expensive; sentry gun with bullets and power; passenger tube with a limit, so that the lift stays worth it.

**R9, space** (Claude writes the code, Gemini Neon only advises):
- [x] A. **Oxygen and sealed rooms**: the electrolyzer splits water or Moon Dust; an Oxygen Vent fills a closed room, and what water can't flow through holds air. An open door is fine for 10 seconds.
- [x] B. **Titanium** (Anton: Moon Dust in water, then split): a Mixing Tank makes Lunar Solution, the electrolyzer splits it into small piles of titanium and sometimes neodymium. For the best turbine rotor and the bigger rocket.
  - [x] B2. In the **Cryostat** instead of steel (its cable needs a Moon Crystal already, so nobody loses anything).
- [x] C. **Bigger launch pad** and a second rocket that burns rocket fuel with oxygen.
- [x] D. **Mars**, with **niobium** (real fusion magnets are niobium and tin): the large rocket's second destination, canyons with ice, ruins, half the sun.

**R9b, powered armour** (Anton: three tiers like IC2's nano and quantum armour, one before the Moon, one after it, one after Mars, and the gravity suit made out of the last; names of our own, not after the metals; no code or textures from IC2 or GraviSuite). Each suit is made out of the one before and keeps its charge. A hit takes charge in proportion to its damage, and heavy hits more than that: no god mode.
- [x] E. **Volt Suit** (before the Moon: steel, circuits, batteries): about as good as diamond while charged.
- [x] F. **Eclipse Suit** (Moon: titanium): better than netherite, and with its own oxygen, so it is the space suit.
- [x] G. **Nova Suit** (Mars: niobium): takes nearly every hit, and has what goggles, electric leggings and spring boots do.
- [x] H. **Zero-G Suit** (made out of the Nova Suit, a jetpack and a Moon Field): real flight like in creative mode while it is charged.

**R9c, fusion reactor**: the absolute last thing in the mod. Needs Mars: titanium shell, niobium-tin coils, nitrogen cooling, a jolt from a lightning tower or battery bank to start.
- [x] **Niobium cell** for the battery bank, the third after sodium and lithium: titanium and niobium (real batteries use the two together). Big enough to hold what fusion makes. Mars is enough for it, so that a bank of them can start the reactor.

**R11, for the fun of it** (Anton, 2026-12-24: like old Tekkit worlds, long play with friends, not a race to fusion; free choice of extras):
- [x] A. **String lights** and **bunting** between two hooks, in all colours.
- [x] B. **Laser projector** and **confetti** (thrown, or shot by a dispenser) for the disco.
- [x] C. **Arcade machine**: little games of our own on a screen in the game, with a list of the best scores that everybody on the server sees.
- [x] D. **Race track**: a finish line that times laps on foot, by car, boat or horse, with a board of the best.
- [x] E. **Walnut and maple** (see the farm): wood, nuts, syrup and pancakes.
- [x] F. **Trampoline** and **sofa** for a base.
- [x] G. Quality of life: a **sleeping bag**, and a **grave** that keeps your things.

**R10, self-driving trains** (asked for on 2026-12-23, after R1; talk the design over with Gemini first)
- [x] Schedules like in Create: a list of named stations with a condition for leaving each (time, loaded, empty, redstone), given to a locomotive, which then finds its own way over switches. Own design, no code or textures of Create.
- [x] Trains go through portals to other dimensions, whole, with their couplings and cargo.
- [x] A chime and the name of the station for everybody on board.
- [x] Decided: running locomotives keep their chunks loaded and really drive, and signal rails keep trains apart. Was: what a train does in unloaded chunks (keep them loaded, or move it on paper like the Moon rocket), and how two trains on one track don't crash.

**R12, the long list** (Anton, 2026-12-25: free hand, keep going, keep a log in `docs/LOG.md` to review afterwards)
- [x] A. **Greenhouse**: a multiblock of its own, glass around a field. Faster growth on Earth; on the Moon and Mars normal growth, and only with oxygen. Pipes and cables go in through its walls (sprinklers inside).
- [x] B. **Fusion reactor** (R9c), with deuterium out of water from the electrolyzer.
- [x] A2. **Biofuel** (Anton, 2026-12-25): crops into ethanol, seeds into plant oil, both into biodiesel, which runs engines and cars. Renewable power together with the Cultivator, sprinklers and the greenhouse.
- [x] C. **Loading station** for trains, and a guide how to ship oil home over a long way.
- [x] D. **Woodworking bench**: patterns to choose from that mix two kinds of planks.
- [x] E. More **furniture**: chairs, tables, cupboards, lamps, curtains.
- [x] F. A **storage terminal**: came as the Store Desk (R15 B).
- [x] F2. **Multiblock apiary** (Anton): climate control, many frames, and new breeds that give resources.
- [x] G. Late automatic mining that is worth 4 MW of fusion power: the **Core Laser**.

**R13, goals and toys** (Claude with Gemini Neon, 2026-12-25; still Anton's free hand)
- [x] A. **Export depot**: large orders for a whole factory, delivered by train or pipe, with a reputation that grows and rewards that one can't make. The goal after the fusion reactor.
- [x] B. **Chores**: the leather vat takes 5 minutes and waits without power, the large rocket has four seats and brings moon dust.
- [x] C. **Cable car**: a cabin for four on a rope between two stations, uphill, too.
- [x] D. **Dart board and bowling lane**.
- [x] E. **Airship** with room for four and cargo, on diesel; helium from the fusion reactor makes it better.
- [x] F. **Balloons on a string** with helium or deuterium: on fences, animals and friends.
- Not: automatic crafting (the workbench does it), submarine, billiards, a camera (server storage), a storage terminal for now (came later as the Store Desk, R15).

**R14, a road through all of it** (Claude with Gemini Neon, 2026-12-25; still Anton's free hand)
- [x] A. **Eight chapters** instead of six: fuel has one of its own, before the rocket needs it, and so have Mars and fusion. Rocket fuel also out of ethanol, so that nobody has to find oil.
- [x] B. **The manual ticks off** what a player has done: a short list at the start of each chapter, out of the advancements that exist.
- [x] C. **Four odd crops**, each with one clear rule of its own (lava, night, darkness, Mars Dust). The Cultivator and the Greenhouse keep to the rules. One from Mars gives lithium.
- [x] D. A **keg**: six drinks, tables that can be laid, and something extra for drinking together.
- Not: crop breeding (the bees do that), a theme park (loops fight the trains), a weather and time machine (bad for others on a server).

**R15, long evenings** (Claude with Gemini Neon, 2026-12-25; still Anton's free hand)
- [x] A. **Nothing stands still over night**: a crate can burn what is too much.
- [x] B. **Store Desk**: shows and hands out what is in all the chests and crates that touch, with a crafting grid that fills itself from them. Anton's own "maybe": no disks, no network, only the chests that are there.
- [x] C. **Raid siren**: calls monsters in waves, only when somebody asks for it, so that turrets, coils, wire and mines get something to do.
- Not: submarine and deep sea (rejected twice), a project of the whole server in stages (that is the export depot), pipes that fetch things on request (slow, and nobody is keen on it).

**R16, played by machine** (Claude, 2026-12-25): whole chains that nobody has tried by hand (`docs/LOG.md`), run for a long time as a simulation, as with the raids. Fix what comes up; no new blocks before that.
- [x] A. Cultivator to biofuel engine for some hours: does anything fill up or run dry? Three hours at full speed, after a fix: one last seed blocked the Fermenter for ever.
- [x] B. A long oil railway with several scheduled trains and signals, also through a portal. Fixed: fast locomotives turned round in curves, two first trains met on a long stretch, trains blocked each other at passing places (one-way signals) and in portals.
- [x] C. The fuel supply of the fusion reactor, and the Core Laser on it: 40 minutes at 4 MW with five electrolyzers, one freezer and one air compressor. Nothing to fix.
- [x] D. The bee family tree from wild bees to Void Bees in a Grand Apiary: ten pairs, 50 minutes in all. Nothing to fix; it is a test now (`familyTreeReachesVoidBees`).

**R17, far out** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Asteroid belt**: a third place for the large rocket, with rocks of stone, metal, ice and crystal, wrecks, and a line that pulls back whoever falls out.
- [x] B. What **Star Crystals** are for, no new tier: a **light bridge** on redstone, an **air curtain** that one walks through while the air stays in, and a **tractor beam** for creatures, boats and things.
- [x] C. **Passenger carriage** for trains, for four.
- [x] D. **Mini golf**: club, ball, and a hole with a flag that counts strokes.
- Not: rubber from trees (nothing needs it here), meteorites (turned down before: they hit what people have built).

**R18, built to last** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Everything at once**: what each block entity, network and train costs, idle and busy. Nothing to fix; the idle part is a test now (`IdleTests`).
- [x] B. **Network map**: a wall of rail maps with all lines, stations, portals and trains. No launch pads on it: nothing knows where they are, and they aren't far from their rockets.
- [x] C. **Train times** on a display board at a station: which trains come, and when.
- [x] D. **Dam**: a water turbine of 3 x 3 x 3 whose power follows from the lake behind it and how high that is, up to 20 kW.
- Not: a rover (the road car drives on the Moon), a helper robot (finding its way is a source of bugs, and carrying is solved).

**R19, no dead ends** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Reachable**: a test that starts with nothing, follows all recipes and drops, and proves that every item can be made in a Classic world, which has less than a normal one.
- [x] B. **Sequencer**: 16 steps that play notes and switch lights in time, for the disco.
- [x] C. **Snow**: a sledge for two, ice skates, a snowball gun.
- [x] D. **Notice board** that one can read from across the room, and copies of blueprints for friends.
- [x] E. **Easier to read**: colours also as words, the real keys in the hints, a few switches for whoever runs a server.
- Not: a fish farm (one farm too many, and Classic worlds have no cod), a switchboard for the whole power network (every machine would need a switch).

**R20, race day** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Frame rate of a very large base**, measured: 800 full tanks 0.4 ms a frame, 800 full fluid pipes 0.8 ms, 1600 items in pipes 2 ms. All of it cheaper now.
- [x] B. **Race gate**: two posts with a start light, over roads, water, rails or snow, for several rounds and several friends.
- [x] C. What `docs/LOG.md` lists as not tried by hand and a test can do: two at one Store Desk, a whole game of bowling for two, four passengers through a portal, lightning into the fusion reactor. All of it worked; only the wiki was wrong about the coils.
- Not: a firework mortar (a dispenser does it), a snow cannon (its snow would stay in a desert for ever, and lie on rails and fields).

**R21, the hobby room** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Toy railway** for tables and floors, with curves and crossings.
- [x] B. **Shooting gallery**: targets that pop up, a button that starts a round, and the best on a display board.
- [x] C. **Hot tub**: as large as you like, warm from a fire below, better with friends.
- Not: paintball (nothing to do alone, and rounds that follow players everywhere).

**R22, less clicking, more reasons to come back** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Large machines from a blueprint**: draw any multiblock from its controller, and the Builder puts it up.
- [x] B. **Loading Station with a filter**, so that a mixed train can stop at several places.
- [x] C. **Coffee machine on pipes**: cups in, coffee out.
- [x] D. **Freight from the colonies**: rockets bring home what your bases on the Moon and Mars have made.
- [x] E. **Megawatts over land**: line transformers that take superconducting cable.

**R23, the first evenings** (Claude, 2026-12-24; still Anton's free hand)
- [x] A. **Adobe without the grind**: half the clay, and whole blocks go into the furnace.
- [x] B. **A vat that seals itself**, so that leather needs no babysitter.
- [x] C. **Embers**: a bloomery that has just finished lights again by itself.
- [x] D. **Kite**: a toy that shows what a windmill would make up there.

**R24, a second look** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. The older systems read once more as strictly as the new ones: pipes, trains, shafts, cables.
- [x] B. **Draughts table**: real rules, played on the block itself, also against the table.
- [x] C. **Presents**: wrap something up for a friend, who unwraps it with confetti.

**R25, land and sky** (Claude with Gemini Neon, 2026-12-24; still Anton's free hand)
- [x] A. **Terraformer**: another climate for the land around it, as in the days of Tekkit.
- [x] B. **Telescope**: other worlds at night, and compasses to the ruins there.
- [x] C. **Bulldozer**: a level way through the hills, for roads and rails, which also lays asphalt.
- [x] D. **Street lamp** that turns itself on at dusk.
- [x] E. **Lighthouse**: a beam that turns, seen from far away, and no monsters under it.
- [x] F. **Northern lights** over snowy land.
- [x] G. **Bumper cars** on the disco floor.
- [x] H. **Aquarium**: tanks that join, with fish from a bucket.
- [x] I. **Cooling tower**: cooling water for steam turbines, and a plume over the power plant.
- [x] J. **Wind turbine**: three blades on a tall mast, in the same wind as the windmill.
- [x] K. **Electricity meter**: counts what goes through a cable, and cuts off after so many kWh.
- [x] L. **Ride-on mower**: stripes in the lawn, and grass for the fermenter.
- [x] M. **Balsa glider**: a toy that flies by itself, and knows its longest flight.
- [x] N. **Pager**: beeps in the pocket when a radio begins to send, across all worlds.
- [x] O. **Line tester**: lights up a whole line of cables, pipes or shafts through walls.
- [x] P. **Speakers**: play what a phonograph or a sequencer plays, all over the house.
- [x] Q. **Signal flare**: burns high over the land, so that friends find you.
- [x] R. **Orrery**: a model of the worlds that moves with the days.
- [x] S. **Remote control**: a radio button for the pocket.
- [x] T. **Sky sign**: a small airship on a rope with big letters over the base.
- [x] U. **Trailer**: a hold on wheels behind a car, a bulldozer, a mower or another trailer.

**R26, Anton's review of everything since Christmas** (2026-12-24)
- [x] A. **Taken back:** cheaper adobe, the vat that seals itself, leather in 5 minutes, totems as rewards.
- [x] B. **Small looks:** cable car cabin of oak and metal instead of red; the comb slots of the bee machines are too narrow (flatter honeycomb: 2 pixels along, 1 down); the hot tub's healing is easier to notice; the greenhouse doesn't show or need ordinary bricks (adobe instead) and its pictures show the pipes in glass.
- [x] C. **Terraformer** takes a lot of power, work for a lightning tower or a fusion reactor.
- [x] D. **Sodium from salt:** an evaporator (sun, mirrors or heat) turns water into brine and salt, electrolysis makes sodium of it. The cactus recipe goes.
- [x] E. **Our own discs** for the phonograph, only from the Export Depot. "Jetstream!" by Dimrain47 only with the artist's permission (its page: "Please contact me if you would like to use this in a project").
- [x] F. **Display board** as a split-flap board: white letters on black plastic that flip over. **Rail map** as a plain graphic screen: black, coloured lines, zoom.
- [x] G. **Grand Apiary:** a larger screen with two sliders, temperature (blue to red) and humidity (yellow to green), instead of the climate button.
- [x] H. **Fusion reactor** with a clearly larger radius.
- [x] I. **Dam** reworked: a huge wheel on a horizontal axis, water pouring over it, mist.
- [x] J. **Wind turbine** gives kinetic power, and an alternator makes electricity of it (Claude's call).
- [x] K. **Geothermal power:** a deep bore with a heat exchanger, water pumped down comes back as steam for a turbine.
- [x] L. **Space elevator** instead of freight by return capsule: huge, a lot of energy, a plasma tunnel up into space that carries items.
- [x] M. **Quantum Storage Device (QSD):** a glass-walled cube with storage units inside, a terminal, and input and output ports flush in the walls. Automatic crafting: it sends ingredients through a chosen pipe to an Automatic Workbench and takes the result back.
- [x] N. **Store Desk** stays as the crude version, but storage is connected by hand with cable and interfaces instead of by touching.
- [x] O. The vanilla **crafter** goes, we have the Automatic Workbench.
- Unsure, stay for now: raid siren, balsa glider, coffee by pipe, passenger carriage.

**R27, after the review** (2026-12-24)
- [x] A. **Tried for real:** the space elevator between home and the Moon in the game, the largest QSD in a test.
- [x] B. **Keep in stock:** the QSD orders by itself when there is less of something than the player wants.
- [x] C. **Matter Fabricator** as a large chamber with plasma, for up to 1 MW.
- [x] D. **Electrolysis Hall:** a bath behind glass with glowing electrodes and bubbles, instead of five small boxes for one fusion reactor. The small one stays for the start.
- [x] E. **People in the space elevator:** step into the tunnel, and it takes you up.
- [x] F. **The Builder at the QSD:** in front of an export port it takes its blocks from the storage and orders what is missing.
- [x] G. **A whole plant as a test:** hall, fluid pipe, burning reactor, cold cable, Matter Fabricator, for a minute.
- [x] H. **Power up the space elevator:** a Bank Terminal at the dock brings up to 1 MW from home.
- [x] I. **Checked over:** tests that depended on lucky timing, leftovers, and what every idle machine costs (see `DECISIONS.md`).
- [x] J. **Supply Cannon:** a flare calls nine stacks from home, anywhere in the same world.
- [x] K. **Checked over again:** what is reached from afar while nobody is there, and tests over the whole mod: every block and vehicle keeps and drops what is in it, hatches work in all directions, nothing loads chunks, inventories and tanks do for pipes what a dry run promises, no way round through the recipes gives more than it takes, a mixed goods train serves three stops, a geothermal well drives a turbine, water becomes sodium, a large reactor runs five turbines with a cooling tower, a long power line beats a cable, coffee gets to the rocket by pipe, and wild clicking in any screen neither makes nor loses an item.
- Not: a huge air liquefier. One compressor and one freezer already make ten times the nitrogen that a fusion reactor uses.

**R28, new things again** (2026-12-25; Anton: "keep adding stuff")
- [x] A. **Maglev:** rails and feeders on which every train does 40 blocks a second.
- [x] B. **Hovercraft:** 13 blocks a second over land and water, and it slides in curves.
- [x] C. **Drawbridge:** up to 16 blocks long from each bank, by hand or by redstone.
- [x] D. **Hologram Table:** the land around the base as a model of light, with everybody who moves on it.
- [x] E. **Fountain Jet:** as high as its signal is strong, in every colour, for water shows with the sequencer.
- [x] F. **Tower Bell:** rings by hand and by redstone, and strikes four times a day; with the big station clock it makes a clock tower. Not: a tower clock of its own (nine station clocks are one).
- [x] G. **Arc Furnace:** smelts a stack at a time under three electrodes with real arcs, for what a hundred electric furnaces use.
- [x] H. **Horse Mill:** an animal on a lead walks in a circle and turns the shafts, where there is no river.
- [x] I. **Inclined Belt:** belts that go up and down slopes, for items and as an escalator.
- [x] J. **Star Projector:** a planetarium, with a sky that turns on the walls of a dark room.
- [x] K. **Chain Lift Rail:** a chain driven by a shaft pulls carts and trains uphill; also for roller coasters.
- [x] L. **Dominoes:** rows that fall around corners, over steps and both ways at a branch, with a signal at the end.
- [x] M. **Swing:** hangs from anything up to 16 blocks above, swings higher with the forward key, and throws you off with a jump.
- [x] N. **Robot Arm:** carries stacks from the chest, machine or belt behind it to the one in front.
- [x] O. **Biplane:** needs a runway, glides without its engine, and leaves smoke in its colour.
- [x] P. **Water Slide:** open channels with slopes and bends that find their shape by themselves, and end in a pool.
- [x] Q. **Searchlight:** sweeps over the land at night, stays on the nearest monster and marks it for people and sentry guns.
- [x] R. **Carousel:** six horses under a striped roof, turned by a shaft, with a waltz of its own.
- [x] S. **Cuckoo Clock:** its bird calls at dawn, at noon and when one can go to bed, with a redstone pulse for each call. Not: a road roller (the bulldozer lays asphalt), a catapult (the steam cannon), a weather vane (weather station and kite).
- [x] T. **Bucket-Wheel Excavator:** as big as a house, takes hills away 11 blocks wide and 7 high. It shares `EarthMover` with the bulldozer.
- [x] U. **Walker:** a machine on two legs that steps over two blocks, jumps, walks on the ground of the sea, stomps and punches.
- [x] V. **Bicycle:** for two, without fuel, long before the first car.
- [x] W. **Pinball:** the fourth game of the arcade machine. Not: a marble run (the water slide and the dominoes once more).
- [x] X. **Smokestack:** a tall brick chimney for anything with a fire; its draught saves a boiler up to a fifth of its coal.
- [x] Y. **Handcar:** pumped by hand, by one or two, for the time before the first locomotive.
- [x] Z. **Warp Gate:** a ring as high as a house; two of them are one door that cars drive through, also to other planets. Not: trains through it (rails would have to go on in another world, as portals already do).
- [x] AA. **Snow Plough:** a cart for the front of a train that throws snow, leaves and animals off the track.
- [x] BB. **Lava Lamp:** a second lamp for a table, with wax that goes up and down.
- [x] CC. **Printing Press:** a newspaper about what happened in your own world.
- [x] DD. **Particle Collider:** a ring 25 blocks wide for after fusion, and the Micro Black Hole that comes out of it.
- [x] EE. **Pogo Stick:** bounces up to 7 blocks high.
- [x] FF. **Wind Chimes:** play in the wind of the windmills.
- [x] GG. **Forklift:** carries a chest or a small machine with everything in it.
- [x] HH. **Flamethrower:** a stream of burning diesel.
- [x] II. **Chandelier:** three blocks wide, with coloured candles.
- [x] JJ. **Water Tower:** collects rain for steam locomotives.
- [x] KK. **Scarecrow:** nobody tramples the field around it.
- [x] LL. **Rope Bridge:** hangs over a ravine after two clicks.
- [x] MM. **Hammock:** sleep through the day and wake up in the evening.
- [x] NN. **Telegraph:** redstone over poles and wires, before radio.
- [x] OO. **Maize and Popcorn Machine:** a new crop, and a steam cart for the fair.
- [x] PP. **Dining Car:** serves everybody on the train who gets hungry.
- [x] QQ. **Claw Machine:** stop the claw over a prize and win it.
- [x] RR. **Helicopter:** hovers, and lifts animals, boats and cars on a hook.
- [x] SS. **Periscope:** look out of a bunker from below.
- [x] TT. **Fire Engine:** a water cannon that follows where you look, siren and blue lights.
- [x] UU. **Treadwheel:** a monster runs in it and turns shafts, as long as it sees somebody.
- [x] VV. **Laser Satellite:** launch it, point, and a beam comes down from the sky.
- [x] WW. **Sauna:** water on hot stones in a closed room, and then a jump into cold water.
- [x] XX. **Theremin:** an instrument played without touching it.
- [x] YY. **Vault Door:** a round steel door of 3 by 3 blocks, for the keypad.
- [x] ZZ. **Motorbike:** faster than the car, and it jumps off ramps.
- [x] AAA. **Radio Telescope:** a huge dish sends a golden record to the stars, and a flying saucer comes to trade.
- [x] BBB. **Tractor:** ploughs, sows and harvests 5 blocks wide, between the hoe and the Cultivator.
- [x] CCC. **Caravan:** a trailer with two beds and a cupboard.
- [x] DDD. **Wrecking Crane:** an iron ball on a rope that swings through walls.
- [x] EEE. **Monster Truck:** no road needed; climbs two blocks and flattens plants, fences and monsters.
- [x] FFF. **Hourglass:** a timer for the early game, from 10 seconds to 20 minutes.

### R29 Functional things (Anton, 2026-12-25)
"Refrain from adding more vehicles and redundant things such as tractors, and focus on functional things instead (machines, biomes, materials, new gameplay mechanics)." Each one must let the player do something that nothing else does.
- [x] A. **Sulphur:** a yellow ore in the Nether, for acid and gunpowder.
- [x] B. **Leaching Plant:** a large machine that gets three ingots out of an ore with acid, instead of two.
- [x] C. **Mars has regions:** volcanic highlands and polar ice beside the desert, each with a reason to go there.
- [x] D. **Hot springs:** a little steam without fuel, long before the Geothermal Well.
- [x] E. **Aluminium:** light metal that needs a lot of power, for power lines with a much longer span.
- [x] F. **Thermite Charge:** melts a shaft straight down and smelts the ores it meets.
- [x] G. **Solar Tower:** a field of aluminium mirrors that makes steam, and keeps heat for the night.
- [x] H. **The dark plains of the Moon:** basins with lava tubes, ice and titanium ore.
- [x] I. **Engraver:** enchants with liquid experience, lifts enchantments off onto books, and mends worn gear.
- [x] J. **Draining:** the pump empties flooded caves and rooms under water, but only water that is closed in.
- [x] K. **Asteroid Catcher:** a huge funnel in the Asteroid Belt that pulls rocks in with a beam and grinds them up, for metal, ice or star crystals without end.
- [x] L. **Salt flats:** white plains in dry lands with pools of brine. Salt keeps the heat in a Solar Tower for the night, and an evaporator works twice as fast on it.
- [x] M. **Potions:** a Brewing Vat that does whole recipes by the bucket, potions in pipes and tanks, tipped arrows, and a Vaporizer that keeps an effect in the air.
- [x] N. **Pocket Room:** a block with a room of 9x9x9 inside, out of things from the End. Its six sides are ports in the walls.
- [x] O. **Black smokers:** chimneys on the floor of the deep sea, and a Mineral Trap that catches metal out of them for ever.
- [x] P. **Teleport Jammer:** holds endermen and shulkers, and stops pearls and chorus fruit.
- [x] Q. **Trading Post:** trades with the villagers around it, by pipe: sells the harvest and buys what you show it.
- [x] R. **Thermopile:** a little power for ever between something hot and something cold.
- [x] S. **Weight Drum and Escapement:** storage for shafts, a heavy weight in a deep shaft.
- [x] T. **Gas in caves:** seams deep in caves that can be capped, a safety lamp that warns of them, and a flash for who carries a torch.
- [x] V. **Melter:** ice to water, stone to lava, by pipe. The opposite of the Freezer.
- [x] W. **Peat:** in the ground of swamps; dries in the sun to a fuel like coal, and grows in flooded dirt.
- [x] X. **Atmosphere Spire:** a dome of air under the open sky, for colonies on the Moon and Mars.
- [x] Y. **Stasis Capsule:** carries one animal or villager, also through a warp gate.
- [x] Z. **Exchanger:** a tool that replaces walls in place, without letting air out or water in.
- [x] AA. **Sorting Gate:** lets only players, animals, young ones, monsters or items through.
- [x] AB. **Relay:** the six sides of a machine again, up to 16 blocks away.

### R30 Places and habits (2026-12-25)
The next round of functional things. Six ideas from Gemini's advice, four taken; a sound damper is put aside.
- [x] A. **Dust storms on Mars:** solar panels fade, wind turbines turn, and a weather station warns.
- [→] B. Portal power link: dropped. An Ender Tank with fuel and a generator do the same already.
- [x] C. **Brazier:** no monsters appear in halls and caves around it.
- [x] D. **Restock (Supply Link):** an empty hand is filled again from the Quantum Storage.
- [x] E. **Ion Cloud and Induction Spire:** a region in the Asteroid Belt with a crystal of its own, for charging what you wear without a cable.

### R31 The middle of the game (2026-12-25)
Space got a lot lately, so this round is for steam, steel, the first electricity, the Nether and the End.
- [x] A. **Fluid Valve:** opens, shuts, one way, and an overflow that comes last.
- [x] B. **Tin Pipe:** shares items out evenly.
- [x] C. **Bartering:** the Trading Post gives gold to piglins, so that a factory in the Nether makes sense.
- D. Coupling Rail: dropped. Loading stations empty a train where it stands, and there is enough about trains.
- [x] E. **Storage Tablet:** the storage's screen in your hand, with something from the End.
- F. Carbon fibre out of tar: dropped. All it could do is done by steel, reinforced stone or the suits.

### R32 Fire and water (2026-12-25)
- [x] A. **Volcano** in the Overworld, with eruptions, sulphur and Volcanic Soil. Everybody remembers those of Tekkit Classic.
- [x] B. **Fluid Spout:** fills and empties buckets, bottles and tools from a pipe, and pours tar on gravel and creosote on planks.
- [x] C. **A reason to live in the End:** the Void Wheel, a power station that throws stones into the void.

### R33 Out of the water and the rock (2026-12-25)
Ideas talked over with Gemini. Dropped: gas vents in the Nether (gas in caves does that already), a freeze dryer (food doesn't go bad), growing diamonds.
- [x] A. **Dredge:** a ladder of buckets on shafts, for clay, sand and gravel out of a river, and small finds out of the sea.
- [x] B. **Crystal Vat:** quartz, amethyst and Moon Crystals grow by themselves out of Moon Rock, so that Moon Rock is good for something.
- [x] C. **A charge for under water** (Sealed Charge): out of tar and saltpetre. TNT does nothing there.
- D. Sun Tube: dropped. A shaft with glass on top leads daylight down as far as one likes, without anything of ours. A Salvage Furnace: dropped, the Recycler is there.

### R34 Places with a reason (2026-12-25)
Ideas talked over with Gemini. Dropped: frozen gas in the snow (gas in caves does that already), a mycelium that turns waste into something useful (the Fermenter does).
- [x] A. **Tremor Fern** in the jungle: feels footsteps and gives a redstone signal. Classic worlds have no sculk.
- [x] B. **Lava Wheel** in the lava sea of the Nether: power on shafts where there is neither water nor wind.
- [x] C. **Rising air:** campfires, lava and the volcano carry a hang glider up. Better than fixed places in the hills, because players can build them.
- [x] D. **A cage of force:** the Force Field Projector can keep monsters in instead of out, and with helium it holds even the Wither.

### R35 Creatures, bees and weather at work (2026-12-25)
Ideas talked over with Gemini. Dropped: Moon Stone as insulation, which only makes machines a little better.
- [x] A. **Bait Post:** calls animals or monsters, so that herds go through gates and into traps by themselves.
- [x] B. **Northern lights for the Lightning Tower:** where it snows, it draws power from them at night.
- C. Pollination: dropped. A busy hive helps the field of a Cultivator already.
- [x] D. **Steady wind on the ridges:** no gusts on windswept hills. (Cliffs that carry a hang glider: dropped, campfires do that.)

### R36 Carrier Frames (2026-12-25)
- [x] A. Carrier Frame and Carrier Motor: what is built on frames moves as one, one block a second, with what is inside
- [x] B. It slides on the screen, and players ride along

### R37 Machines that look after themselves (2026-12-25)
- [x] A. **Engraver puts books on:** the fourth job, by the rules of an anvil, without "Too Expensive!"
- [x] B. **Watcher:** a sensor that knows one block or item in front of it
- [x] C. **Step Controller:** goes through a list of steps: wait, wait for a signal, switch a side

### R38 Places with a reason (2026-12-25)
- [x] A. **Glowcap:** a mushroom of the mushroom fields that brews a Potion of Haste
- [x] B. **Mechanical Hand:** uses what it holds on the animal or block in front of it
- [x] C. **Sorting Card:** a picture for a whole kind, in every filter there is

### R39 Anton's review of all 192 new things (2026-12-25)
Numbers are those of the PDF. What isn't named here stays as it is.
- [x] A. **Remove, vehicles:** bicycle (103), motorbike (104), hovercraft (105), monster truck (106), walker (107), tractor (109), bulldozer (110), bucket-wheel excavator (111), wrecking crane (112), fire engine (114), caravan (116), biplane (117), helicopter (118), dining car (98)
- [x] B. **Remove, power and machines:** treadwheel (2), lava wheel (6), void wheel (7), power from the northern lights (15; the lights themselves stay), asteroid catcher (28)
- [x] C. **Remove, world and animals:** volcano (71), gas in caves with the safety lamp (73), black smokers with the mineral trap (74), tremor fern (75), bait post (63), sorting gate (64)
- [x] D. **Remove, house and toys:** rope bridge (135), pogo stick (137), chandelier (140), vault door (142), drawbridge (143), claw machine (158), dominoes (163), carousel (166), swing (168), theremin (171), balsa glider (176)
- [ ] E. **Remove, other:** raid siren and raids (130, 188), telegraph (134), embers (184), the saucer of the radio telescope (89) (all gone but the saucer: what else the telescope does has to be asked)
- [x] F. **Smokestack** (5): decoration only, saves no coal
- [x] G. **Forklift** (113) becomes an item that carries a chest and slows you down
- [x] H. **Carrier Frames** (49) slide along a fixed bar only
- [x] I. **Maglev** (93) needs a superconducting locomotive
- [x] J. **QSD** (36): new block textures, and a screen that isn't wooden
- [x] K. **Inclined belt** (45): meets the flat belt at its foot without a gap
- [x] L. **Looks:** leaching plant less yellow (18), peat like dark dirt (72), no red on the cable car's wheel (120)
- [x] M. **Wind turbine** (10): less power
- [x] N. **Supply Link** (38) goes, its job stays in the Storage Tablet
- [x] O. **Supply Cannon** (55): a place can be chosen
- [x] P. Drills mine 3x3 (asked for instead of the bulldozer)
- [x] Q. **Gone as well:** weight drum, salt flats, micro black hole, small teleporter (the Recall Device leads to a warp gate now), airship, radio telescope
- Open: solar tower (11)
- Later, together and in detail: dam and water turbine (9), biofuel (14); maybe dredge (24)

### R40 Review against Tekkit (2026-12-25)
Anton: Tekkit Classic is the main benchmark for the vibe, GregTech 4 the right kind of GregTech, GTNH not. Answer of 2026-12-26 to the review; **go given the same day: build all of it**, in this order: textures, removals, pipes and machines.
- **Textures** (the main point): casings, coils and pipes are too soft and modern. Mock-ups shown; the direction is open. No painting of machines
- Yes: upgrade cards, one large boiler (casings decide), refinery with the bio recipes, several creative tabs, covers, marble, basalt in the Overworld, electric sword, Implosion Compressor (Industrial TNT)
- Remove: Electrolysis Hall (after the upgrade cards), Solar Tower, Particle Collider, Leaching Plant with the tripling, Atmosphere Spire, Supply Cannon, Chain Lift Rail, Hologram Table, Bumper Cars, Water Slide, Shooting Gallery
- Don't touch: early game, Steam Bloomery and Crucible, Geothermal Well with Heat Exchanger, Terraformer, Robot Arm, Induction Spire. No minimap
- Decided on 2026-12-26: request pipes (Provider, Request, Crafting, Supplier, Storage) replace Quantum Storage and Store Desk; Obsidian Pipe replaces the Item Collector; Redstone Pipe; an Extractor Pipe that takes only what you choose; Implosion Compressor with gem powders, and diamonds from coal, but so dear that it is only for a pinch; Arc Furnace stays; Dredge goes; Warp Gate stays the only teleporter; Fermenter and Mixing Tank stay multiblocks (Anton really likes them)
- Textures: the third round is nearly right (scripts and rules move to `scripts/art` when it is built). Casings with one diagonal sheen and four quiet rivets, as GregTech; pipes and cables in one flat, slightly pale colour, pipes without a ring at the open end; no red; no stripes on the Reactor Casing (yellow corners suggested); fronts as they are, only neutral gray instead of blue-gray
- Fluid pipes as in BuildCraft: item pipe + beeswax for stone, bronze (replaces the copper one), golden and diamond, and a tier above gold; the wooden one exists; iron and tin aren't needed. **Every one has a limit in mB a tick**, also the best
- Implosion Compressor out of Machine Casings with one striped block on top. Reactor Casing with yellow corners, no stripe on the reactor's controller either. The refinery's controller flush with the machine. Turbine and alternator steel gray

Progress:
- [x] 1. Textures, Steel Casing, refinery flush
- [x] 2a. Removed: Solar Tower, Particle Collider, Leaching Plant, Atmosphere Spire, Supply Cannon, Dredge, Chain Lift Rail, Hologram Table, Bumper Cars, Water Slide, Shooting Gallery
- [x] 2b. One large boiler (its walls decide), one refinery (a button decides)
- [x] 3a. Fluid pipes of stone, bronze, gold, titanium and a sorting one of diamond, with limits. Also fixed: a cable car that left while its engine was still starting crept along all the way
- [x] 3b. Obsidian, Redstone and Choosing Extractor Pipe; the Item Collector is gone
- [x] 4. Request pipes; Quantum Storage, Store Desk and Storage Tablet are gone
- [x] 5a. Speed Cards; the Electrolysis Hall is gone
- [x] 5b. Covers
- [x] 5c. Electric sword
- [x] 6. Implosion Compressor, marble, basalt, creative tabs, Export Depot as one block, dam screen (the Seed Press was one block already)
- [x] 7. New pictures in the wiki, report

### R41 Anton's walk through the showcase world (2026-12-26)
"You have done a great job otherwise … other than that, I think we should be done with this mod." So: fix and make uniform, add little.

**1. One rule for all (the biggest complaint: "you need to be consistent")**
- [x] Early machines on shafts have no screen, like the Millstone: Saw and Agitated Vat lose theirs. The line of text when you look at them is enough.
- [x] A screen looks like its machine: wooden planks (Printing Press), stone (Block Breaker, Block Placer, Mechanical Hand), bronze (everything on steam: boilers, engine, Trip Hammer, Stamp Mill, coffee, popcorn; the same one as the Steam Bloomery), coke oven bricks (Coke Oven), metal (electric). Also the Fluid Spout.
- [x] Liquids are in millibuckets everywhere: screens, looking at a block, right-click. "4 buckets", "0.8 of 0 buckets" (coffee and popcorn machine) and "16.0 of 16" go.
- [x] Boilers and reactor show steam as a tank of steam, not "Pressure 99%". Heat in degrees or explained, not a bare percentage. "4 buckets of water, 64 coal" has to be understandable.
- [x] Electric multiblocks take power through a terminal or hatch in the wall, never through the controller: Distillation Tower, Refinery, Mixing Tank and any other. Geothermal Well as well: one way, not three.
- [x] Nothing pushes items or liquids out by itself, except pumps: Air Compressor, Crystal Vat, Matter Fabricator, item and fluid hatches. That is what the extractor pipe is for.

**2. Bugs**
- [x] Hopper doesn't put anything on the Conveyor Belt.
- [x] Flood Gate says that everything below is full, and the pump that nothing next to it has room, though a pipe is connected. Then it suddenly worked.
- [x] Shaft of the steam engine and the shaft to the Saw turn in opposite directions (Hot Spring station).
- [x] Refinery: the liquid drawn inside is shifted by one block. Hatch at the back though there is one at the side.
- [x] Zip line: goes through blocks; a second trolley appears at the post and stays; which way it takes at a fork is unreliable. (The second trolley was the cable car: two cabins change places now.)
- [x] Carrier Frame gets stuck when both directions are on.
- [x] Mars: the small return rocket at the landing place sends you home at a click. It should be the rocket you came with: it lands with you, needs fuel, and flies back.
- [x] Two race posts for one track count separately (finish line and start post).
- [x] Brewing Vat says "Empty, holds 16" while it shows liquid.
- [x] Steam Turbine asks for a "large boiler" when it runs on a reactor, and shows "Empty 0 of 1 buckets".
- [x] Light bridge and air curtain break like glass.
- [x] Sticky comb: JEI doesn't say which bees give it. Check all combs.
- [x] Crystal Vat: "Cut it now, 72" does nothing visible and nobody understands it.
- [x] Terraformer: one button for the climate, another for on and off. Its idle Bank Terminal talks about a Battery Bank.
- [x] Name on the airships reaches under the tail fin: smaller text.
- [x] Toolbox, wool and other odd names in the gallery: check when passing.

**3. Changes**
- [x] Extractor pipes (items and fluids) show which side they take from, and a wrench chooses it, as in BuildCraft. How fast they are depends on the speed of the actuator.
- [x] Liquids take time to travel through pipes instead of being there at once.
- [x] Item pipes: better materials carry more (check what there is).
- [x] Ordering: next to "send it to me", a way to have it sent to a chosen chest.
- [x] Tanning Agent is called Sawdust and is a weak fuel.
- [x] Undercrate and slowness for heavy crates are good; the Undercrate maybe later, behind steel.
- [x] Solar Panel weaker: 200 W is much beside a Dynamo. Beehives and the Grand Apiary too fast.
- [x] Pump and quarry speed: check.
- [x] Core Laser: coloured focus lenses choose the ore, as in MineFactory Reloaded, instead of a sample.
- [x] Fermenter leaves mulch, a fertilizer.
- [x] Evaporator: mirrors stack up to 4 layers instead of standing around it.
- [x] Cultivator: the larger, the larger its field.
- [x] Lightning Tower: in a thunderstorm it is struck for sure, every so often between a least and a longest time.
- [x] Superconducting Cable shows the nitrogen in it.
- [x] Reactor and cooling: say clearly that steam comes out, that the turbine gives back water and what the Cooling Tower is for.
- [x] Sodium is a dust, not an ingot.
- [x] Water turbine: controller at the front, wheel on one side, shaft on the other.
- [x] Space Elevator is for items mostly, the Warp Gate for people: what is each for, beside the Ender Crate and Ender Tank?
- [x] Life Support against Oxygen Vent, Tesla Coil against Sentry Gun, Brazier against Lighthouse: each needs its reason or price.
- [x] The flight to Mars takes longer.
- [x] Bowling and darts go away.
- [x] Progression and balance once over: is the Dynamo early enough, is every step reachable? The Dynamo is the first thing one makes with steel (two steel plates in its casing), a test proves that every item can be made.

**4. Looks**
- [x] Progress arrow of the saw as a blade (only if something keeps a screen). Mechanical Hand: a palm at the front. Steam Whistle: new model. Niobium-tin coils like the other new coils, softer, like the old GregTech ones.
- [x] Diesel Engine: bulky and closed, with big cylinders on top. Big rocket: all of titanium, not only the lower half.
- [x] Relay looks odd. Steam plume on the Distillation Tower is odd.

**Liked, leave alone:** Automatic Workbench, fans, crates, woodworking bench, newspaper, sorting pipe, supplier pipe, covers, pocket room, Matter Fabricator, lawn mower, car, race track, lighthouse, steamboat, balloons, hang glider, trains, maglev, radio, arcade, golf, catwalks, bunker, fusion reactor.

### R42 Second walk, through RTTC Showcase 2 (2026-12-26)
**Bugs**
- [x] Water doesn't go into a boiler through a pipe with an extractor.
- [x] Steam Engine: facing west or north the shaft turns against the wheel.
- [x] Cable car: its speed differs with the end that drives it, and is far too fast on an electric motor.
- [x] Cable car needs 3 blocks of room, not 2; its recipe uses red wool.
- [x] Electric Motor can't point up or down.

**One rule for all**
- [x] Trip Hammer, Stamp Mill and all boilers don't push out by themselves. Millstone, Saw and the simple pump may.
- [x] Wind Turbine: its shaft comes out of a Shaft Hatch, not of the controller. The Steam Drill takes its shaft the same way.
- [x] Hatches take on the texture of the multiblock that they are part of.

**Changes**
- [x] Mechanical Actuator: no holes on its sides and back; a redstone signal stops it.
- [ ] Diesel Engine sounds like an engine, and loud.
- [ ] Evaporator with one rim of mirrors again.
- [ ] Battery Bank: 3 x 3, 5 x 5 or 7 x 7, any height, cells mixed.
- [ ] Cultivator: a larger field for the 5 x 5 one.
- [ ] Brazier and Life Support go; Lighthouse and Oxygen Vent stay.
- [ ] Electric Drill and Chainsaw in three tiers: steel, titanium (3 x 3, whole trees), niobium (5 x 5).
- [ ] Coarse dirt to dirt with a hoe in the Mechanical Hand: check. Acidity Sensor, Cultivator Motor, 7.9 of 20 at the Water Turbine: say clearly what they are.
**Only of the showcase:** some gates, shutters and setups stand the wrong way round.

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
- [x] M6 (16-22 above) Rails and carts as main logistics; tunnel bore
- [x] M7 (23-28 above) Electric tier (voltage tiers, cable loss, overvoltage explosions, macerator), then the reactor puzzle
- [x] M8 (29-31 above) What all that power is for
- [x] M9 (32-35 above) Oil
- [x] M10 (36-39 above) Mischief and comfort
- [x] M11 (40-46 above) Factories
- [x] M12 (47-53 above) More to play with
- [x] M13-M17 (54-86 above) More of everything: see the list
- [x] M18 (87-91 above) More to do with power
- [x] M19 (92-96 above) A reason to build it all: the rocket
- [x] M20 (97-101 above) Something for the road
- [x] M21 (102-107 above) The Moon itself
- [x] M22 (108-111 above) Odds and ends
- [x] M23 (112-115 above) Hang glider, lightning, lava, pizza
- [x] M24 (116-120 above) For builders and travellers
- [ ] Ongoing: programmer-art textures for post-1.14 vanilla blocks (list in art-bible.md, Gemini can compile it)
- [ ] Compat: JEI (multiblock and bloomery pages done), Jade
