# Electricity

A **[Dynamo](#dynamo)** makes it from a turning shaft, **[cables](#cables)** carry it, and machines use it. Power is in watts (W), stored energy in joules (J): 1 W for 1 second is 1 J.

## Dynamo

Put it in line with a shaft: the shaft goes in at its front or back and out at the other end, so you can put several behind each other. Cables connect to the other four sides.

| On | Speed | One dynamo makes |
|---|---|---|
| Water wheel (two of them, it needs 400 Nm) | 1 rad/s | 300 W |
| Windmill | 2 rad/s | 600 W |
| Steam engine, beam engine | 4 rad/s | 1200 W |

It needs **400 Nm** and makes 300 W for each rad/s. A steam engine has 2000 Nm, enough for **5 dynamos**. When nothing uses its electricity it turns freely, so the engine burns nothing for it.

## Cables

One Copper Plate makes 3 **Copper Cables**. Cables connect to each other and to every electric block next to them.

- **Every block of cable between a dynamo and a machine costs 1%** of the power, so build them close together.
- If there is too little power, every machine gets the same part of what it wants and **works slower**. Nothing stops.
- **A bare cable hurts** whoever touches it while power flows. **Insulated Copper Cable**, with wool and creosote, doesn't.
- Right-click a cable with an empty hand to see how much is made, used and lost.

## Accumulator

Keeps up to **500 kJ** of what the dynamos have left over, and gives up to 2000 W when they can't keep up. The front shows how full it is, a comparator reads it, and it stays charged when you break it.
Right-click it to **charge** a [battery, drill, chainsaw or jetpack](Gear.md#battery) in the right slot, with 2000 W, or to empty a battery in the left one. Hoppers and pipes put batteries to empty in at the top
and things to charge at the sides, and take what is done out at the bottom.

A single windmill can fill it at night for a whole workshop in the morning.

## Machines

All of them only use power while they work. Right-click for the screen; the gauge at the left shows how much of the power they want arrives. Hoppers, pipes and [actuators](Pipes.md) can fill and empty
them from every side.

| Machine | Power | Time | What it does |
|---|---|---|---|
| **Macerator** | 600 W | 10 s | **1 raw ore → 2 crushed ores**. Also does everything a [millstone](Water-Power.md) does |
| **Electric Furnace** | 600 W | 5 s | Smelts everything a furnace does, twice as fast and without fuel. **It also smelts iron ore**, raw or crushed |
| **Plate Press** | 1200 W | 4 s | **1 ingot → 1 plate**: iron, copper, bronze or steel |
| **Electric Lamp** | 40 W | | Light level 15. A redstone signal turns it off |

## Building it

Electric machines are built into a **Machine Casing** of 4 steel plates and 4 iron plates, so you need [steel](Coke-and-Steel.md) first. Most also need **Copper Coils** and a **Circuit**.
All recipes are on the [Recipes](Recipes.md#electricity) page.
