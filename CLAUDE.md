# RTTC

Casual old-Minecraft tech mod: a "Tekkit Classic revival" inspired by IC2 Classic, BuildCraft and Railcraft.
It's NOT a copy of them and NOT a realism/GregTech/TFC mod. The name RTTC is never expanded.

## Hard rules
- **Minecraft 1.21.1, NeoForge 21.1.x, ModDevGradle, Java 21. Frozen forever.** Never suggest porting.
- **One art style: Programmer Art.** Vanilla's built-in pack is forced on. Every texture we add follows
  `docs/art-bible.md`. Never produce modern-style textures.
- Keep it casual: no long processing chains, no realism grind.
- Read `docs/PLAN.md` at the start of a session; update it and `docs/DECISIONS.md` when things change.
  Keep the player wiki in `docs/wiki/` true: any change to recipes, items, numbers or progression updates it in the same
  commit. Check each fact against the code or data, and that every step is reachable from the one before.
  `DECISIONS.md` is long: search it for the topic at hand. Finished milestone plans move to `docs/plans/`.

## Code quality (Anton: "crucially important")
The mod must be fast, free of bugs and uniform.
- **Known, proven ways first:** vanilla's or NeoForge's own mechanism, then the pattern established mods use. Invent only
  when neither fits, and note why in `DECISIONS.md`.
- **One system per job.** Before writing something, look for ours and extend it. When a second machine needs what the first
  one has (inventory, fuel, progress, screen parts), move it into shared code instead of copying it.
- **Cheap ticks.** Idle machines do next to nothing. No scans, allocations or chunk loading every tick; spread periodic work out.
  Measure anything that runs often, don't guess.
- **Server decides, client shows.** Never trust the client; sync only what the screen or renderer needs.
- **Think of the edges:** unloaded chunks, chunk borders, world height, breaking while running, reload, two players at once.
- **Every system has GameTests,** including the ways it can go wrong. No dead code or leftovers.

## Layout (`io.github.nishiki001.rttc`)
- `RTTC` main class (`MODID`, `LOGGER`, `RTTC.id(path)`).
- `registry/`: `ModRegistries` holds all DeferredRegisters. Content goes in `ModBlocks`, `ModItems`, etc.
  A new item also goes into `ModCreativeTabs.everything`; it finds its tab by its kind.
- `client/`: client-only code (`RTTCClient` is a `dist = CLIENT` @Mod). Common code never imports from here.
- `data/`: datagen providers. Prefer datagen over hand-written JSON (`./gradlew runData`, output in `src/generated`).
- `content/<stage>/`: gameplay by stage or topic (`stoneage/`, `kinetic/`, `steam/`, `pipe/`, ...), with its GameTests next to it.
- `machine/HangingBlock`: small things on a wall, floor or ceiling (gauge, display board, alarm, neon tube).
- `rope/`: ropes and wires between two blocks: what they hang on extends `RopeEnd` (zip line post, power line insulator).
- `multiblock/`: the shared multiblock system. Declare a `MultiblockPattern`; never write a shape check for one machine. The
  controller's block implements `MultiblockController`, which also gives it a 3D page in JEI; it can have several `sizes`. Pipes, cables and shafts connect to a `FluidHatchBlock`, `ItemHatchBlock`, `electric/EnergyHatchBlock` or `kinetic/ShaftHatchBlock` (`ShaftHatchOwner`), never to the controller. Hatches take the look of the wall around them (`HatchWall`: a new wall block goes in there).
- `hearth/`: multiblocks with a charcoal fire and a screen (bloomery, crucible, and their steam versions in `content/steam/`). A new one extends `HearthBlock`, `HearthBlockEntity`, `HearthMenu`
  and `client/HearthScreen`.
- `network/`: connected blocks found by flood fill, one `BlockNetworks` per kind and level. Shafts, fluid pipes and cables use it.
- `content/rail/`: trains. `Trains` finds them from the `Couplings` on minecarts, `Train` moves them, `Autopilot` drives by a `Schedule`, `Crossing` takes a train through a portal. Our own carts are placed by `CartItem`.
- `kinetic/`: the shared power system. Shafts and the like extend `TransmissionBlock` and come in every `KineticMaterial`; a source
  is a `KineticMachine`, and one with something big turning around it extends `RotorBlock`; a machine that turns one item into another extends `ProcessorBlock` and `ProcessorBlockEntity`.
  Shared helpers there: `Neighbours` (inventories and tanks next to a block), `Ejector` (output at the front), `MachineFilling` (right-click with items),
  `Spin`, `AirSupply`. Machines on steam use `content/steam/SteamSupply`.
- `electric/`: cables and everything on them. A block offers an `ElectricPort` capability (usually a `StorePort` on an `EnergyStore`), and a source or storage runs its `Outlets` every tick. A machine
  that turns one item into another extends `ElectricProcessorBlockEntity`; block and screen are shared. Slots for Speed Cards are `SpeedCards`, for any machine. Energy is in joules a tick inside, watts for the player.
- Large electric machines (oil machines, fabricator, elevator, fusion) take power through an Energy Hatch in their wall, never through the controller, and items or liquids through hatches: the controller's block entity
  implements `electric/EnergyHatchOwner` and `multiblock/HatchedMultiblock`, and `MultiblockWatch` looks at the shape. One that works in rounds for so much energy each (fabricator, arc furnace) extends `content/bank/TerminalMachineBlockEntity`. A shape check never loads chunks: what a player calls from afar uses `MultiblockPattern.load` first.
- `content/cultivator/`: the big farm. `Plan` says what an item becomes, `FieldWork` is one visit to one place, `Field` the geometry, `Tower` what is in its walls.
- `content/manual/`: the wiki in the game. It only knows the Markdown that the pages use; a table without a header is a recipe. A picture in `images/structures/`
  is named after a multiblock's controller, and the game draws it in 3D instead.
- Every machine but the crudest has a screen. Implement `machine/Panelled` and list its slots, gauges, numbers to type and buttons in `panel(Panel)`; menu, sync and screen are shared. Write a screen of your own only for
  something that a panel can't show (the reactor's core).
- `machine/`: what machines share whatever drives them: `RecipeMachineBlockEntity`, `MachineMenu`, `Described` (one line about how it is doing, for a right-click and for Jade).
  What a gauge measures is `content/gauge/Reading`; crafting that keeps what is inside is `content/storage/UpgradeRecipe`.
- `compat/<mod>/`: optional mods, only their API at compile time. Nothing outside may refer to it.
- `content/pipe/`: item and fluid pipes. Things that are ordered have an address: `StationPipeBlockEntity` is a pipe where they begin or end, `PipeNetwork` knows the way, `PipePlan` works out what has to be made.
  Whoever waits for something (`ConsumerPipeBlockEntity`) has it sent until it is there; nobody remembers what is on its way, that is counted in the pipes.
- `content/cover/`: plates on the sides of whatever extends `PipeShapeBlock`. `PipeCovers` hangs on the chunk; ask `isClosed` before letting anything into a pipe from a side.
- `content/road/`: what drives. `WheeledVehicle` is how it handles, `RoadCar` adds a diesel engine. One with a hold and a tool that the driver lowers extends `WorkVehicle` (mower).
- `content/worldgen/`: ruins. `data/RuinProvider` draws them as text.
- `world/classic/`: the Classic world preset. World-gen JSON is hand-written in `src/main/resources`, not datagen.
- `mixin/`: mixins, listed in `rttc.mixins.json`.

## Commands
- `./gradlew build`: compile and test (CI runs this on push).
- `./gradlew runGameTestServer`: GameTests. Also run it after any block or registry change: `build` never
  instantiates blocks, so a startup crash passes it.
- `./gradlew runClient` / `runServer` / `runData`.

## Working efficiently
- Use plan mode per milestone; keep plans in `docs/PLAN.md`, not in chat.
- Delegate: `build-runner` for any gradle run (never read raw build logs yourself), `explorer` for broad
  searches of the repo or the decompiled MC/NeoForge sources, `reviewer` before committing a milestone, `gemini-delegate`
  for bulk well-specified work (JSON, lang, datagen, repetitive registrations, tags).
  Do small lookups and edits directly.
- For big or complicated problems (a milestone's architecture, a new system, a bug that survived two fixes), discuss it
  with Gemini Neon High before settling: `scripts/gemini-consult.py <topic> <message-file>`, read-only, same topic
  continues the talk. State your own position first and argue back where you disagree, usually 2-3 rounds. You make
  the final call; check its claims about MC/NeoForge APIs against the sources, and tell the user where you
  disagreed. Skip it for routine work.
- Keep for yourself: architecture, mixins, world gen, energy/network systems, rendering hooks, and reviewing
  Gemini's output.
- Don't re-read large files you already summarised. Never dump build/run logs or other bulk output from
  `build/`, `run/` or `.gradle/` into context. Reading the decompiled sources jar under
  `build/moddev/artifacts/` (or `~/.gradle/caches/`) is fine: list it, then read only the classes you need.
- Commit after each working step with a clear message.
