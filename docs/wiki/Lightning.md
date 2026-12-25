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

**Everything above it is copper**: legs of Blocks of Copper with Copper Scaffolding between them, standing on arches. This block goes on the ground right under the tip. The coils are over it, and copper leads down to them from the rod. A right-click shows what is still missing, and its pages in JEI show every layer. There are three sizes:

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

| Tip above the sea | One strike about every |
|---|---|
| 0 blocks | 45 s |
| 100 blocks | 35 s |
| 200 blocks or more | 25 s |

So a hill is a good place. Within **64 blocks only the highest tower** draws lightning; a second one next to it gets nothing. A [Storm Rocket](Weather-Rockets.md) brings a storm when you need one, and a [weather station](Weather-Rockets.md#weather-station) says when the next one comes.

### Catching a strike

**A strike lasts for 2 seconds. What nobody has used or stored by then goes into the ground.** It comes out of the tower's block with 1000 V, at any side.

- Ordinary cables take at most **1 MW** out of it, so 2 MJ of a strike. That is enough for all that the small tower brings, but not for the others.
- [Superconducting Cable](#superconducting-cable) takes all of it. The medium and the large tower need it.
- At the other end belongs a [Battery Bank](#battery-bank). An accumulator only takes 2 kW.

### Northern Lights

![A tower under the northern lights](images/tower_lights.png)

**Where it snows, the tower works on clear nights, too.** It draws a steady stream out of the [northern lights](Snow.md#northern-lights), two nights out of three, from dusk to dawn:

| | With perfect coils | With Copper Windings |
|---|---|---|
| Small | 8 kW | 6 kW |
| Medium | 24 kW | 18 kW |
| Large | 64 kW | 48 kW |

- Ordinary cables are enough for it. Keep it in a [Battery Bank](#battery-bank) for the day.
- It needs free sky here as well, and only the highest tower within 64 blocks gets something.
- So the best place for a tower is a **snowy** one. In a storm it draws lightning there like everywhere else.

## Superconducting Cable

![The cable goes through the cryostat, with a freezer and a compressor beside it](images/superconducting_cable.png)

**16 Superconducting Cables**

| | | |
|---|---|---|
| Hardened Glass | Hardened Glass | Hardened Glass |
| Neodymium Dust | Moon Crystal | Neodymium Dust |
| Hardened Glass | Hardened Glass | Hardened Glass |

**Carries up to 20 MW and loses nothing, but only while it is cold.** It connects only to Lightning Towers, Bank Terminals, Cryostats and [Line Transformers](Electricity.md#line-transformer) with the best coils, never to other cables or machines. Right-click it with an empty hand to see whether it is too warm. A warm one carries nothing, but it doesn't break.

It is kept cold by **liquid nitrogen**, which is made out of air:

1. An **Air Compressor** (100 V, 800 W) presses 200 mB of air a second into the tanks and [fluid pipes](Pipes.md#fluid-pipes) next to it.
2. A [Freezer](Electricity.md#freezer) (100 V, 800 W) makes as much liquid nitrogen out of it. It comes out at the **front**.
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

![Three sizes; the largest one is full of lithium](images/battery_banks.png)

![Battery Bank](images/structures/battery_bank.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Accumulator | Machine Casing | Accumulator |
| Steel Plate | Circuit | Steel Plate |

**Stores the power of a whole thunderstorm.** It is a rack of battery cells, 3×3 blocks wide, with a floor and a roof of Machine Casings. This block goes into the middle of the front of the floor.

| | Height | Cells | With sodium | With lithium | With niobium |
|---|---|---|---|---|---|
| Small | 4 blocks | 18 | 18 MJ | 72 MJ | 288 MJ |
| Medium | 6 blocks | 36 | 36 MJ | 144 MJ | 576 MJ |
| Large | 8 blocks | 54 | 54 MJ | 216 MJ | 864 MJ |

You can mix the cells, and replace them one at a time. While one is missing, nothing goes in or out, but nothing is lost. When the bank is whole again it keeps only what its cells can hold. If you break the Battery Bank block, it takes the power along.

### Bank Terminal

| | | |
|---|---|---|
| Copper Coil | Copper Winding | Copper Coil |
| Copper Winding | Machine Casing | Copper Winding |
| Copper Coil | Circuit | Copper Coil |

**Cables connect here.** It takes the place of any casing in the floor, and there can be several. Power goes in and out:

- **Ordinary cables**: up to 200 kW, as much as a [line transformer](Electricity.md#line-transformer) takes. A button on its screen chooses **100 V or 1000 V**, for each terminal on its own. Look at what is connected before you choose 1000 V: it destroys machines for 100 V.
- **Superconducting cable**: all that the cable carries.

### Battery cells

**2 Sodium Cells**

| | | |
|---|---|---|
| Steel Plate | Copper Coil | Steel Plate |
| Sodium | Sodium | Sodium |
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

Sodium and lithium come out of an **Electrolyzer** (100 V, 2 kW, 10 seconds): a bucket of **brine** gives 2 **Sodium**, a block of Clay gives 1 **Lithium**. It also takes liquids by bucket or [fluid pipe](Pipes.md#fluid-pipes): a bucket of **water** gives 1000 mB of **oxygen** for an [Oxygen Vent](Moon.md#oxygen-vent) (as does a block of [Moon Dust](Moon.md#on-the-moon), which gives 1 Moon Rock and 250 mB), and a bucket of **Lunar Solution** makes [titanium](Titanium.md#from-moon-dust-to-an-ingot). Oxygen is pushed into tanks and fluid pipes next to it, and excess escapes if the tank is full. With the button on its screen it keeps the **deuterium** in the water instead, 20 mB out of a bucket, for the [fusion reactor](Fusion.md).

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
- **Fire, lava, magma or a lit campfire under the middle** of the floor makes **25 mB** a second at any time. Both together make 75.

So a day of sun is enough for about 30 buckets, or 60 sodium.

### Salt Flats

![A salt flat with pools of brine](images/salt_flat.png)

**White plains with a cracked ground** in dry lands: deserts, savannas and badlands, wherever it is flat. They are in Classic worlds, too.

- **The pools are brine already.** A [pump](Steam.md#pump) over one empties it, a bucket works as well. That is enough for your first sodium, before you build an Evaporator.
- **Salt Crust** gives 2 to 4 **Salt** when you dig it up, or itself with Silk Touch. 4 Salt make a Salt Crust again.
- **An Evaporator that stands on it** (the 3 x 3 blocks under its middle) makes **100 mB** in the sun instead of 50.
- **Salt in a [Solar Tower](Nuclear.md#solar-tower)** keeps the heat for the night.
- Snow doesn't stay on Salt Crust, so it makes a good path in the cold.

### The Electrolyzer

**Electrolyzer**

| | | |
|---|---|---|
| Gold Ingot | Copper Coil | Gold Ingot |
| Steel Plate | Machine Casing | Steel Plate |
| | Circuit | |
