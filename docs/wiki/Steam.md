# Steam

Steam is stronger and faster than wind: **2000 Nm at 4 rad/s** from one engine, whatever the weather. Everything that also runs on wheels works four
times as fast on steam. You need bronze plates, so build a [crucible](Crucible.md) first.

## Boiler

Give it water with a bucket (it holds 4) and **coal, charcoal, blocks of coal or [dried peat](Farming.md#peat)** by hand or hopper. It lights itself.

- It fills up with steam, 10,000 mB, which takes about 50 seconds from cold to full. Machines start when it is half full.
- What uses the steam **touches the boiler**, and takes it by itself. For anything further away, a [Fluid Extractor Pipe](Pipes.md#taking-things-out) with a Mechanical Actuator takes the steam out at any side, into [fluid pipes](Pipes.md#fluid-pipes). The boiler pushes nothing into pipes or tanks.
- One boiler makes enough for **two** steam users at full work. With more, it runs empty.
- **Water** comes in at any side, too, through a pipe or straight from an extractor pipe.
- When it is full, or nobody uses the steam, the fire goes out and it uses nothing.
- A bucket of water lasts 2.5 minutes of fire, a piece of coal 80 seconds.
- Right-click for its screen: coal, water, steam, and how it is doing. It can't explode.

![The screen of a large boiler: water, heat, steam and coal](images/boiler_screen.png)


## Hot Springs

![A hot spring with a Steam Hood and an engine](images/hot_spring.png)

A round pool with a pale rim of **Sinter**, and a white plume that shoots up now and then. There is about one every 300 blocks, more often on plains than in the hills, and none where it snows. Classic worlds have them as well. Under the middle of the pool is a **Steam Vent**, which nobody can break.

**Steam Hood**

| | | |
|---|---|---|
| | Bronze Plate | |
| Bronze Plate | | Bronze Plate |
| Bronze Plate | Bronze Casing | Bronze Plate |

Put it on the vent. It gives **200 mB of steam a second, as much as a Boiler, without coal or water**: enough for two steam users, for ever.

- What uses the steam **touches the hood**. For anything further away, a [Fluid Extractor Pipe](Pipes.md#taking-things-out) takes it out at the top or at any side, as with a boiler.
- Nobody can carry a vent home. So either you build your workshop at the spring, or you lead the steam to it. For more steam in one place you need boilers, or much later a [Geothermal Well](Nuclear.md#geothermal-well).

## Large Boilers

![Large Boiler](images/structures/large_boiler.png)

A tall kettle on a firebox, **3 wide, 3 deep and 4 high**. **What you build it of decides how strong it is.** So you can start with bronze and change the walls and the firebox for steel later; the block in front stays.

| | Bronze | Steel |
|---|---|---|
| Steam for | **8** users, like 4 small boilers | **16** users, like 8 small boilers |
| Burns the coal of | 3 small boilers | 5 small boilers |
| Holds | 16 buckets of water | 32 buckets of water |
| Hot after | 1 minute of fire | 1.5 minutes of fire |
| `F`, the firebox | 7 Bronze-Encased Adobe Bricks | 7 Steel-Encased Fire Bricks |
| `C`, the walls | 24 Bronze Casings | 24 Steel Casings |
| `H` | 2 Fluid Hatches | 2 Fluid Hatches |

`B` is the block of the boiler itself ([recipes](Recipes.md#shafts-and-machines)), `.` stays empty.

| Layer 1 (ground) | Layers 2 and 3 | Layer 4 (top) |
|---|---|---|
| `F H F` | `C C C` | `C C C` |
| `F F F` | `C . C` | `C H C` |
| `F B F` | `C C C` | `C C C` |

- It has to **heat up**: a cold one makes hardly any steam, and more with every second of fire. A full boiler stays hot. One without coal or water cools down again, four times as slowly.
- **Water** goes in at the hatch at the back, through a pipe or from a pump, or with a bucket at the front.
- **Coal** goes in at the front, by hand, hopper or item pipe.
- **Gas instead of coal**: put a third Fluid Hatch in the place of any `F` and lead [petroleum gas](Oil.md#distillation-tower) into it. The bronze one burns 60 mB a second, the steel one 100 mB. It takes coal only when the gas runs out.
- **Steam** waits at the hatch on top. A [Fluid Extractor Pipe](Pipes.md#taking-things-out) with a Mechanical Actuator takes it out into [fluid pipes](Pipes.md#fluid-pipes). Touching the boiler isn't enough here.
- When a wall is missing it stops, but keeps its water and steam. Right-click the front to see what is missing, or how far it has heated up.

## Smokestack

![Smokestacks of a small and a large boiler](images/smokestack.png)

**Smokestack**, gives 4

| | | |
|---|---|---|
| Brick | | Brick |
| Brick | Bronze Plate | Brick |
| Brick | | Brick |

**A chimney for looks.** It smokes by itself, and one sees that from far away.

- Put it where you like. **Right-click it with more of them**, and they go on top, up to 32 blocks high.
- Right-click it with an **empty hand** to switch the smoke off and on.

## Steam Engine

![The left engine sits on the boiler and turns a saw, and the actuator that pumps steam to the other engine](images/steam.png)

Its back touches a boiler or the end of a steam pipe, and the shaft goes in at the front. It uses steam only while a machine needs its power.
Saws, millstones and trip hammers always turn, even when empty; a [clutch](Water-Power.md#parts) lets go of them.

Two engines on one shaft make 4000 Nm. **Iron shafts break above 3200 Nm**, so use bronze ones, which take 8000 Nm.

Don't connect an engine to water wheels or windmills: they turn at different speeds and jam.

## Beam Engine

![Beam Engine](images/structures/beam_engine.png)

A steam engine as big as a house: **16000 Nm at 4 rad/s**, as much as eight steam engines. At full work it needs all the steam of a large bronze boiler, with less to do it needs less.

You need [steel](Coke-and-Steel.md#steel): **9 Bronze Casings, 2 Blocks of Steel, 1 Fluid Hatch and 1 Beam Engine block** ([recipes](Recipes.md#shafts-and-machines)). `C` is Bronze
Casing, `H` the Fluid Hatch, `S` a Block of Steel, `E` the Beam Engine block. `.` stays empty for the beam and the flywheel; a blank doesn't matter.

| Layer 1 (ground) | Layers 2 and 3 | Layer 4 (top) |
|---|---|---|
| `C H C` | `  C  ` | `  .  ` |
| `C C C` | `  S .` | `  .  ` |
| `C E C` | `  . .` | `  .  ` |

- **Steam** comes in at the back, through a [fluid pipe](Pipes.md#fluid-pipes) from an extractor pipe on top of a large boiler. A boiler that only touches it isn't enough.
- The **shaft** comes out at the front. Use **steel shafts**: it breaks all the others, even when nothing needs its power.
- Right-click the Beam Engine block: it shows what is missing, or how it is doing.

## Trip Hammer

![Trip Hammer](images/structures/trip_hammer.png)

Makes **2 plates from 3 ingots**, for iron, copper and bronze. By hand it takes 4 ingots. It needs 800 Nm and the speed of a steam engine, and takes
2 seconds.

You need **7 Bronze Casings, 1 Block of Iron and 1 Trip Hammer block** ([recipes](Recipes.md#shafts-and-machines)). It is a frame one block thick. `C` is Bronze
Casing, `I` the Block of Iron, `T` the Trip Hammer block, `.` stays empty for the hammer. Seen from the front:

| Front |
|---|
| `C I C` |
| `C . C` |
| `C T C` |

- The shaft goes in at the **back** of the Trip Hammer block, or from below.
- Ingots go into that block, by hand, hopper or [pipe](Pipes.md), or thrown on top. The plates stay in it: take them out with an empty hand, a hopper or an [extractor pipe](Pipes.md#taking-things-out).
- Right-click it: it shows what is missing, or its screen with what goes in and what comes out.

## Stamp Mill

![Stamp Mill](images/structures/stamp_mill.png)

Three iron stamps in a wooden frame. It crushes **2 raw ores into 3 crushed ores**, so there is half as much metal again in everything you dig.

You need **11 [Treated Planks](Coke-and-Steel.md), 2 Blocks of Iron and 1 Stamp Mill block** ([recipes](Recipes.md#shafts-and-machines)). `P` is Treated Planks, `I` a Block of Iron, `S` the
Stamp Mill block; `.` stays empty for the stamps.

| Layer 1 (ground) | Layers 2 and 3 | Layer 4 (top) |
|---|---|---|
| `P I S I P` | `P . . . P` | `P P P P P` |

- **Power:** 1600 Nm on a shaft at the back, at **2 rad/s or more**. One steam engine is enough, or some windmills on an iron shaft.
- 2 ores take 3 seconds with a steam engine, 6 with windmills.
- It takes raw iron, copper, gold and tin, not whole ore blocks. Drop them in, right-click, or use pipes, hoppers or a [belt](Conveyor-Belts.md). The crushed ore stays in it until a hopper, an [extractor pipe](Pipes.md#taking-things-out) or your empty hand takes it.
- Crushed iron goes into a [bloomery](Bloomery.md); crushed copper, gold and tin into a furnace.

## Steam Bloomery

![Steam Bloomery](images/structures/steam_bloomery.png)

A [bloomery](Bloomery.md) on a base of bronze. Steam blows into the charcoal, which then burns much hotter.

| | Bloomery | With bellows | Steam Bloomery |
|---|---|---|---|
| One ingot takes | 60 seconds | 30 seconds | **15 seconds** |
| One charcoal makes | 1 ingot | 1 ingot | **2 ingots** |

You need **7 Bronze-Encased Adobe Bricks, 1 Fluid Hatch, 20 Adobe Bricks blocks and 1 Steam Bloomery block** ([recipes](Recipes.md#shafts-and-machines)). `E` is
Bronze-Encased Adobe Bricks, `H` the
Fluid Hatch, `A` Adobe Bricks, `B` the Steam Bloomery block, `.` stays empty.

| Layer 1 (ground) | Layers 2 and 3 | Layer 4 (top) |
|---|---|---|
| `E H E` | `A A A` | `. A .` |
| `E E E` | `A . A` | `A . A` |
| `E B E` | `A A A` | `. A .` |

The steam comes in at the **Fluid Hatch in the middle of the back**: put a boiler against it from behind, or lead a [fluid pipe](Pipes.md#fluid-pipes) to it.
Otherwise it works like the plain one: raw iron, charcoal, and a click on the flame icon. The small arrow in its screen shows charcoal and steam blending.
Without steam it still works, but only as well as a plain bloomery. It has no place for bellows.

## Steam Crucible

![Steam Crucible](images/structures/steam_crucible.png)

A [crucible](Crucible.md) on a base of bronze ([recipes](Recipes.md#shafts-and-machines)). The steam makes it hot and keeps the metal under pressure, so that nothing is lost: **3 copper + 1 tin = 3 bronze**, every 25
seconds instead of 2 bronze every 40. A charcoal still burns for a minute, so each bronze takes less of it. It needs no bellows.

You need **7 Bronze-Encased Adobe Bricks, 1 Fluid Hatch, 8 Adobe Bricks blocks, 1 Crucible Lining and 1 Steam Crucible block**. `L` is the lining, `B` the Steam Crucible block. The space above the
lining stays empty.

| Layer 1 (ground) | Layer 2 (top) |
|---|---|
| `E H E` | `A A A` |
| `E E E` | `A L A` |
| `E B E` | `A A A` |

Steam comes in at the back here too. Without it, the metal doesn't melt. Both use as much steam as one engine, and only while they burn.

## Pump

![A water wheel turns the pump. Behind the tank, a flood gate fills a pool](images/pump.png)

Stands **right over a source block** of water and fills what is next to it or above it: boilers, [vats](Leather.md), [tanks](Tanks.md) and [fluid pipes](Pipes.md#fluid-pipes). The water
isn't used up. It needs 200 Nm while it works, so a water wheel will do.

The water may also be deeper down: the pump lowers a **hose** through the air below it, up to 128 blocks. It pumps other liquids too, like lava or [oil](Oil.md), but **those it takes away**, block after block, up to 32
blocks to each side.

It pumps **500 mB a second for every rad/s**, so 2 buckets a second with a steam engine. Its screen shows how much.

### Draining

![The water sinks in a glass room at the bottom of a lake, and then it is dry](images/drain.png)

Nothing else takes water away for good. **Drain It Dry** on the pump's screen does: 4 blocks a second at 1 rad/s, from the top down, with all kelp and seagrass in it. Fences and slabs that stand in the water stay.

- **A flooded cave or mine:** close it off from other water, and put the pump over it.
- **A room under water:** build walls, a floor and a roof, leave a hole in the roof and put the pump into it.
- **The water must be closed in.** If it goes on for more than 32 blocks to a side, or is more than 16,000 blocks, the pump says so and takes nothing. So it never empties the sea by mistake.
- It gives the water to what stands next to it. What has no room there is gone, so it needs no tank.
- If water comes back in through a hole, it notices and starts again.

## Flood Gate

| | | |
|---|---|---|
| Bronze Plate | | Bronze Plate |
| Bronze Plate | Bucket | Bronze Plate |
| Iron Bars | Iron Bars | Iron Bars |

**The opposite of the pump**: it pours what [fluid pipes](Pipes.md#fluid-pipes) bring into the hole below it, two buckets a second, **from the bottom up**. For lakes, moats and pools of lava.

- It fills everything connected with the block below it, up to **16 blocks to each side**, and never higher than right below itself. Make sure the hole has walls.
- It needs no power. A **redstone signal shuts it**.
- When all is full, it looks again every 10 seconds, or at once when you click it.
- In the Nether it takes no water.

## Steam Drill

![Steam Drill](images/structures/drill.png)

Finds ores for you. It drills a hole down to bedrock and takes out **every ore up to 7 blocks to each side** of it, so a square of 15 x 15 blocks. The
ground around the ores stays as it is. When it is done, take it down and build it somewhere else.

You need **11 Bronze Casings, 1 Shaft Hatch, 12 Bronze Casing Walls, 1 Block of Iron and 1 Steam Drill block** ([recipes](Recipes.md#shafts-and-machines)). 6 Bronze Casings make 6 walls, like stone ones. `C` is Bronze Casing, `B` a Bronze
Casing Wall, `I` the Block of Iron, `D` the Steam Drill block, which stands in front of the tower. `.` stays empty; a blank doesn't matter. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `C C C` | `B   B` | `B C B` |
| `C . C` | `  .  ` | `C I C` |
| `C C C` | `B   B` | `B C B` |
| `  D  ` | | |

- It needs a shaft with **1000 Nm** from a steam engine. The shaft goes into a **Shaft Hatch**, which takes the place of any `C` in the bottom layer. Its opening looks at you when you place it.
- What it digs comes out at the **front**: put a chest or a [pipe](Pipes.md) there. If there is no room, it waits.
- It drills a block in 4 seconds and takes 3 seconds for each ore. Caves go faster.
- Right-click it to see how deep it is and how many ores it has found.

It digs like an iron pickaxe, so it leaves obsidian alone, and also everything with something in it, like chests.

## Steam Cannon

![A cannon on its boiler, and next to it an organ of Calliope Pipes](images/steam_toys.png)

| | | |
|---|---|---|
| Bronze Plate | | Bronze Plate |
| Bronze Plate | Piston | Bronze Plate |
| Bronze Casing | Bronze Casing | Bronze Casing |

Put it on top of a boiler, or lead a [fluid pipe](Pipes.md#fluid-pipes) with steam to it. A shot takes 1000 mB, and it holds enough for two. Fire it with a **redstone signal** or an **empty hand**.

**What for?** Over a river or a wall it is the quickest way for you, and it brings the output of a mine to a field next to your base without rails or pipes. In short:

1. Boiler below, water and coal in it. Wait until it is half full of steam.
2. Place the cannon so that it looks where you want to go. Aim with sneak and right-click.
3. Stand on top and press a button next to it, or load it with a stack and right-click it with an empty hand.

- **Stand on it** and it shoots you. The landing doesn't hurt, unless you come down lower than the cannon. Animals and monsters fly just as well.
- Right-click with a stack to **load** it, or use a hopper or pipe. It shoots the whole stack in one go.
- **Explosives** go one by one, and lit: TNT and everything from the [explosives page](Explosives.md).
- **Sneak and right-click** to aim. How far it goes on flat ground:

| Aim | Things | You |
|---|---|---|
| 23° | 48 blocks | 31 blocks |
| 45° | 50 blocks | 25 blocks |
| 68° | 30 blocks | 14 blocks |
| 90° | straight up | straight up |
