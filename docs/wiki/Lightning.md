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

This block goes into the foot of a tower of [Steel Beams](Factory.md). A right-click shows what is still missing, and its pages in JEI show every layer. There are three sizes:

| | Height | Steel Beams | Coils | A strike brings, with perfect coils |
|---|---|---|---|---|
| Small | 12 blocks | 59 | 8 | 1.5 MJ |
| Medium | 21 blocks | 128 | 17 | 5 MJ |
| Large | 33 blocks | 218 | 26 | 12 MJ |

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

**A strike lasts for 2 seconds. What nobody has used or stored by then goes into the ground.** It comes out of the tower's block with 1000 V.

- Ordinary cables take at most **1 MW** out of it, so 2 MJ of a strike. That is enough for all that the small tower brings, but not for the others.
- [Superconducting Cable](#superconducting-cable) takes all of it at once. The medium and the large tower need it.
- At the other end belongs a [Battery Bank](#battery-bank). An accumulator only takes 2 kW.

## Superconducting Cable

![Compressor, freezer and cryostat side by side keep the cable at the right cold](images/superconducting_cable.png)

**16 Superconducting Cables**

| | | |
|---|---|---|
| Hardened Glass | Hardened Glass | Hardened Glass |
| Neodymium Dust | Moon Crystal | Neodymium Dust |
| Hardened Glass | Hardened Glass | Hardened Glass |

**Carries as much power as you like and loses nothing, but only while it is cold.** It connects only to Lightning Towers, Bank Terminals and Cryostats, never to other cables or machines. Right-click it with an empty hand to see whether it is too warm. A warm one carries nothing, but it doesn't break.

It is kept cold by **liquid nitrogen**, which is made out of air:

1. An **Air Compressor** (100 V, 800 W) presses 200 mB of air a second into the tanks and [fluid pipes](Pipes.md#fluid-pipes) next to it.
2. A [Freezer](Electricity.md#freezer) (100 V, 800 W) makes as much liquid nitrogen out of it. It comes out at the **front**.
3. A **Cryostat** that touches the cable takes the nitrogen: **1 mB a second for each block of cable**. So one compressor and one freezer are enough for 200 blocks.

The three also work side by side without any pipes, as in the picture.

**Air Compressor**

| | | |
|---|---|---|
| Steel Plate | Piston | Steel Plate |
| Copper Winding | Machine Casing | Copper Winding |
| | Circuit | |

**Cryostat**

| | | |
|---|---|---|
| Steel Plate | Hardened Glass | Steel Plate |
| Hardened Glass | Fluid Hatch | Hardened Glass |
| Steel Plate | Hardened Glass | Steel Plate |

## Battery Bank

![Three sizes; the largest one is full of lithium](images/battery_banks.png)

![Battery Bank](images/structures/battery_bank.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Accumulator | Machine Casing | Accumulator |
| Steel Plate | Circuit | Steel Plate |

**Stores the power of a whole thunderstorm.** It is a rack of battery cells, 3×3 blocks wide, with a floor and a roof of Machine Casings. This block goes into the middle of the front of the floor.

| | Height | Cells | With sodium | With lithium |
|---|---|---|---|---|
| Small | 4 blocks | 18 | 18 MJ | 72 MJ |
| Medium | 6 blocks | 36 | 36 MJ | 144 MJ |
| Large | 8 blocks | 54 | 54 MJ | 216 MJ |

You can mix the cells, and replace them one at a time. While one is missing, nothing goes in or out, but nothing is lost. When the bank is whole again it keeps only what its cells can hold. If you break the Battery Bank block, it takes the power along.

### Bank Terminal

| | | |
|---|---|---|
| Copper Coil | Copper Winding | Copper Coil |
| Copper Winding | Machine Casing | Copper Winding |
| Copper Coil | Circuit | Copper Coil |

**Cables connect here.** It takes the place of any casing in the floor, and there can be several. Power goes in and out:

- **Ordinary cables**: up to 200 kW, as much as a [line transformer](Electricity.md#line-transformer) takes. A button on its screen chooses **100 V or 1000 V**, for each terminal on its own. Look at what is connected before you choose 1000 V: it destroys machines for 100 V.
- **Superconducting cable**: no limit.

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

Both metals come out of an **Electrolyzer** (100 V, 2 kW, 10 seconds): a Dried Kelp Block gives 2 **Sodium**, a block of Clay gives 1 **Lithium**.

**Electrolyzer**

| | | |
|---|---|---|
| Gold Ingot | Copper Coil | Gold Ingot |
| Steel Plate | Machine Casing | Steel Plate |
| | Circuit | |
