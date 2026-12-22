# Steam

Steam is stronger and faster than wind: **2000 Nm at 4 rad/s** from one engine, whatever the weather. Everything that also runs on wheels works four
times as fast on steam. You need bronze plates, so build a [crucible](Crucible.md) first.

## Boiler

Give it water with a bucket (it holds 4) and **coal, charcoal or blocks of coal** by hand or hopper. It lights itself.

- It builds up pressure, which takes about 50 seconds from cold to full. Machines start at half pressure.
- What uses the steam either **touches the boiler**, or gets it through [fluid pipes](Pipes.md#fluid-pipes). Steam goes into pipes only at the
  **top of the boiler**.
- One boiler makes enough for **two** steam users at full work. With more, the pressure drops.
- Machines come first: a [tank](Tanks.md) only gets the steam above half pressure.
- When it is full, or nobody uses the steam, the fire goes out and it uses nothing.
- A bucket of water lasts 2.5 minutes of fire, a piece of coal 80 seconds.
- Right-click with an empty hand to see how it is doing. It can't explode.

## Large Boiler

As much steam as four boilers, enough for **eight** users, with the coal of three. It holds 16 buckets of water.

You need **23 Bronze Casings, 2 Fluid Hatches and 1 Large Boiler block** ([recipes](Recipes.md#shafts-and-machines)). `C` is Bronze Casing, `H` a Fluid Hatch, `B` the
Large Boiler block, `.` stays empty.

| Layer 1 (ground) | Layer 2 | Layer 3 (top) |
|---|---|---|
| `C H C` | `C C C` | `C C C` |
| `C C C` | `C . C` | `C H C` |
| `C B C` | `C C C` | `C C C` |

- **Water** goes in at the hatch at the back, through a pipe or from a pump, or with a bucket at the front.
- **Coal** goes in at the front, by hand, hopper or item pipe.
- **Steam** comes out of the hatch on top, into a [fluid pipe](Pipes.md#fluid-pipes). Touching the boiler isn't enough here.
- When a wall is missing it stops, but keeps its water and steam. Right-click the front to see what is missing.

## Steam Engine

Its back touches a boiler or the end of a steam pipe, and the shaft goes in at the front. It uses steam only while a machine needs its power.
Saws, millstones and trip hammers always turn, even when empty; a [clutch](Water-Power.md#parts) lets go of them.

Two engines on one shaft make 4000 Nm. **Iron shafts break above 3200 Nm**, so use bronze ones, which take 8000 Nm.

Don't connect an engine to water wheels or windmills: they turn at different speeds and jam.

## Trip Hammer

Makes **2 plates from 3 ingots**, for iron, copper and bronze. By hand it takes 4 ingots. It needs 800 Nm and the speed of a steam engine, and takes
3 seconds. Ingots go in at the top, by hand or by hopper, and plates come out at the front.

## Steam Bloomery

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

Stands **on top of a water source block** and fills what is next to it or above it: boilers, [vats](Leather.md), [tanks](Tanks.md) and [fluid pipes](Pipes.md#fluid-pipes). The water
isn't used up. It needs 200 Nm while it works, so a water wheel will do.

## Steam Drill

Digs a hole **3 x 3 blocks wide straight down**, to the bottom of the world, like an iron pickaxe would. What it digs comes out at the front, so put a
chest there. If the chest is full, it waits. It needs 1000 Nm at the speed of a steam engine. A layer of stone takes 9 seconds.

It leaves chests and other blocks with something in them alone, also what an iron pickaxe gets nothing from, like obsidian, and goes through water and lava without stopping them: they can flow into the hole.
