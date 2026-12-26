# Lightning

**A thunderstorm is a power plant that needs no fuel.** It is over quickly, though, and each strike even quicker.

## Lightning Tower

![The three towers](images/lightning_towers.png)

| | | |
|---|---|---|
| Steel Plate | Copper Coil | Steel Plate |
| Copper Coil | Accumulator | Copper Coil |
| Steel Plate | Machine Casing | Steel Plate |

![Lightning Tower](images/structures/lightning_tower.png)

**Everything above it is copper**, and may turn green or be waxed: legs of Blocks of Copper with Copper Scaffolding between them, standing on arches. This block goes on the ground right under the tip. The coils are over it, and copper leads down to them from the rod. A right-click shows what is still missing, and its pages in JEI show every layer. There are three sizes:

| | Height | Ground | Blocks of Copper | Copper Scaffolding | Coils | A strike brings, with perfect coils |
|---|---|---|---|---|---|---|
| Small | 13 blocks | 7×7 | 34 | 88 | 9 | 1.5 MJ |
| Medium | 22 blocks | 11×11 | 82 | 224 | 18 | 5 MJ |
| Large | 35 blocks | 17×17 | 146 | 468 | 27 | 12 MJ |

**16 Copper Scaffolding**

| | | |
|---|---|---|
| Copper Plate | | Copper Plate |
| | Copper Plate | |
| Copper Plate | | Copper Plate |

A **Lightning Rod** goes on the very top. The coils are the same as in an [alternator](Electricity.md#alternator), and you can mix them: Copper Windings keep 75% of a strike, Gold Windings 85%, Superconducting Windings 98%.

### How often lightning strikes

Only in a **thunderstorm**, and only with **free sky** above the tip. The higher the tip, the more often:

| Tip above the sea | A strike comes for sure after |
|---|---|
| 0 blocks | 23 to 68 s |
| 100 blocks | 18 to 53 s |
| 200 blocks or more | 13 to 38 s |

So a hill is a good place. Within **64 blocks only the highest tower** draws lightning; a second one next to it gets nothing. A [Storm Rocket](Weather-Rockets.md) brings a storm when you need one, and a [weather station](Weather-Rockets.md#weather-station) says when the next one comes.

### Catching a strike

**A strike lasts for 2 seconds. What nobody has used or stored by then goes into the ground.** It comes out of the tower's block with 1000 V, at any side.

- Ordinary cables take at most **1 MW** out of it, so 2 MJ of a strike. That is enough for all that the small tower brings, but not for the others.
- [Superconducting Cable](#superconducting-cable) takes all of it. The medium and the large tower need it.
- At the other end belongs a [Battery Bank](#battery-bank). An accumulator only takes 2 kW.

## Superconducting Cable

![The cable goes through the cryostat, with a freezer and a compressor beside it](images/superconducting_cable.png)

**16 Superconducting Cables**

| | | |
|---|---|---|
| Hardened Glass | Hardened Glass | Hardened Glass |
| Neodymium Dust | Moon Crystal | Neodymium Dust |
| Hardened Glass | Hardened Glass | Hardened Glass |

**Carries up to 20 MW and loses nothing, but only while it is cold.** It connects only to Lightning Towers, [Energy Hatches](Electricity.md#energy-hatch), Cryostats and [Line Transformers](Electricity.md#line-transformer) with the best coils, never to other cables or machines. While it is cold you see the **nitrogen in it**, pale blue around the alloy. A warm one is empty and carries nothing, but it doesn't break.

It is kept cold by **liquid nitrogen**, which is made out of air:

1. An **Air Compressor** (100 V, 800 W) presses 200 mB of air a second together. A [Fluid Extractor Pipe](Pipes.md#taking-things-out) takes it to the Freezer.
2. A [Freezer](Electricity.md#freezer) (100 V, 800 W) makes as much liquid nitrogen out of it. Another extractor pipe takes that on.
3. The **Cryostat** is a piece of the cable: **the cable goes in at one end and out at the other**. The nitrogen goes in at the other four sides. It keeps the whole cable cold and uses **1 mB a second for each block of cable**, all the time. So one compressor and one freezer are enough for 200 blocks.

The three also work side by side without any pipes, as in the picture.

### How cold it is

![The screen of a cryostat](images/cryostat.png)

The screen of the Cryostat draws the last 16 seconds, and goes on drawing while you watch. The lines always tremble a little, and more when current flows.

- **At the left the temperature.** Liquid nitrogen has 77 K. From **92 K** on, the dashed line, the cable isn't superconducting any more. It warms by about 1 K a second, and a strike of lightning warms it by a few more, up to 5.
- **At the right the current.** Blue is how much the cable could carry: 20,000 A at 77 K, and less the warmer it gets. Orange is how much it does carry.

**Too much current breaks the superconductivity.** Then the cable jumps to 120 K and carries nothing until the Cryostat has cooled it again, two or three seconds later. What was left of the strike is lost. A strike is strongest at first: 12 MW from a large tower with perfect coils, 5 MW from a medium one and 1.5 MW from a small one. So a large tower needs a cable below about 83 K.

A new cable is as warm as the world around it. It takes about 15 seconds to cool down, and four times as much nitrogen in that time. Without any nitrogen a cold one lasts for about 15 seconds. On the [ice cap of Mars](Mars.md#regions) it is all three times as slow, and costs a third.

**Air Compressor**

| | | |
|---|---|---|
| Steel Plate | Piston | Steel Plate |
| Copper Winding | Machine Casing | Copper Winding |
| | Circuit | |

**Cryostat**

| | | |
|---|---|---|
| [Titanium Plate](Titanium.md) | Hardened Glass | [Titanium Plate](Titanium.md) |
| Superconducting Cable | Fluid Hatch | Superconducting Cable |
| [Titanium Plate](Titanium.md) | Hardened Glass | [Titanium Plate](Titanium.md) |

## Battery Bank

![3 x 3 with two rows, 5 x 5 with a row of each kind of cell, 7 x 7 full of lithium](images/battery_banks.png)

![Battery Bank](images/structures/battery_bank.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Accumulator | Machine Casing | Accumulator |
| Steel Plate | Circuit | Steel Plate |

**Stores the power of a whole thunderstorm.** It is a rack of battery cells with a floor and a roof of Machine Casings. This block goes into the middle of the front of the floor.

**Build it as large as you like:** 3×3, 5×5 or 7×7 blocks wide, with **1 to 16 rows** of cells between floor and roof. To make it larger later, take off the roof, add a row and put the roof back on.

| Width | Cells in a row | A row of sodium | of lithium | of niobium |
|---|---|---|---|---|
| 3×3 | 9 | 9 MJ | 36 MJ | 144 MJ |
| 5×5 | 25 | 25 MJ | 100 MJ | 400 MJ |
| 7×7 | 49 | 49 MJ | 196 MJ | 784 MJ |

**Mix the cells** as you like, and replace them one at a time. While one is missing, nothing goes in or out, but nothing is lost. When the bank is whole again it keeps only what its cells can hold. If you break the Battery Bank block, it takes the power along.

### Battery cells

**2 Sodium Cells**

| | | |
|---|---|---|
| Steel Plate | Copper Coil | Steel Plate |
| Sodium Dust | Sodium Dust | Sodium Dust |
| Steel Plate | Circuit | Steel Plate |

**Lithium Cell**

| | | |
|---|---|---|
| | Lithium | |
| Lithium | Sodium Cell | Lithium |
| | Lithium | |

**Niobium Cell** (needs [Mars](Mars.md#niobium))

| | | |
|---|---|---|
| | Niobium Plate | |
| Titanium Plate | Lithium Cell | Titanium Plate |
| | Niobium Plate | |

Sodium and lithium come out of an **Electrolyzer** (100 V, 2 kW, 10 seconds): a bucket of **brine** gives 2 **Sodium Dust**, a block of Clay gives 1 **Lithium**. It also takes liquids by bucket or [fluid pipe](Pipes.md#fluid-pipes): a bucket of **water** gives 1000 mB of **oxygen** for an [Oxygen Vent](Moon.md#oxygen-vent) (as does a block of [Moon Dust](Moon.md#on-the-moon), which gives 1 Moon Rock and 250 mB), and a bucket of **Lunar Solution** makes [titanium](Titanium.md#from-moon-dust-to-an-ingot). Oxygen is pushed into tanks and fluid pipes next to it, and excess escapes if the tank is full. With the button on its screen it keeps the **deuterium** in the water instead, 20 mB out of a bucket, for the [fusion reactor](Fusion.md).

### Evaporator

![Evaporator](images/structures/evaporator.png)

**Brine** is water with a lot of salt in it. The Evaporator boils it down, 2 buckets of water to 1 of brine, **without any power**.

| | | |
|---|---|---|
| Mirror | Mirror | Mirror |
| Copper Plate | Machine Casing | Copper Plate |
| Adobe Bricks | Adobe Bricks | Adobe Bricks |

**4 Mirrors**

| | |
|---|---|
| Glass | Glass |
| Iron Plate | Iron Plate |

It is 5 x 5 blocks: a floor of Adobe Bricks with the Evaporator in the middle of one side, a Fluid Hatch in the middle of the opposite side for the water, and one or two at the other sides for the brine. On top of its edge goes a rim of 16 Mirrors. Right-click it, and it shows what is missing.

- **The sun** makes **50 mB** of brine a second, by day, under the open sky and when it doesn't rain.
- **Fire, lava, magma or a lit campfire under the middle** of the floor makes **25 mB** a second at any time. Both add up.

So a day of sun is enough for about 30 buckets, or 60 Sodium Dust. Do you need more? Build another one next to it.

### The Electrolyzer

**Electrolyzer**

| | | |
|---|---|---|
| Gold Ingot | Copper Coil | Gold Ingot |
| Steel Plate | Machine Casing | Steel Plate |
| | Circuit | |
