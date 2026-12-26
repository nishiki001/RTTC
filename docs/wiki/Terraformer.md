# Terraformer

**Another climate for the land around you.** Snow for your [sledge](Snow.md), a meadow in the middle of the desert, or a desert where it never rains.

![Snow, meadow and desert next to each other](images/terraformer.png)

## Building It

| | | |
|---|---|---|
| Steel Plate | Snow Block | Steel Plate |
| Oak Sapling | Machine Casing | Cactus |
| Steel Plate | Circuit | Steel Plate |

Any sapling will do.

![Terraformer](images/structures/terraformer.png)

It also takes 7 Machine Casings, 14 Steel Beams, 12 Copper Windings and one Hardened Glass. The Terraformer block is in the middle of the lowest layer at one side, with its front outside. Right-click it, and it shows what is missing. JEI has the plan.

Put an **[Energy Hatch](Electricity.md#energy-hatch)** in place of one of the casings. It takes up to 200 kW from an ordinary cable, or everything at once from a [superconducting](Lightning.md#superconducting-cable) one. It starts with 100 V: its button changes that to 1000 V.

## Using It

1. Choose a climate with the first button on its screen: **Meadow, Forest, Jungle, Desert, Snow** or **As it was**. Nothing happens yet.
2. Choose with the second how far it reaches: 16, 32, 48 or 64 blocks.
3. Press **Start**. It begins 5 seconds later, works from the middle outwards and stops when it has been everywhere once. **Stop** switches it off, and another climate or reach makes it begin anew.

**It takes a lot of power: 1 MJ for every 4 x 4 blocks.** What is already right costs nothing.

| Reach | Energy | With 200 kW | With 4 MW |
|---|---|---|---|
| 16 blocks | 50 MJ | 4 minutes | 13 seconds |
| 32 blocks | 200 MJ | 17 minutes | 50 seconds |
| 48 blocks | 450 MJ | 38 minutes | 2 minutes |
| 64 blocks | 800 MJ | 67 minutes | 3 minutes |

So it is work for a [battery bank](Lightning.md#battery-bank) full of lightning or for a [fusion reactor](Fusion.md). 4 MW is the most that it can use.

## What Changes

- **The weather.** It snows in the snow, and it never rains in the desert. Grass and leaves get the colours of the new climate, and [bees](Bees.md#climate) feel it, too.
- **The natural ground:** grass and dirt become sand, and sand becomes grass. Lakes freeze and melt. Beaches at the water stay.
- **A few plants:** saplings in the forest and the jungle where they have room, grass and flowers in the meadow, now and then a cactus.

**What you have built or planted stays**, also what lies just under the grass. So do trees. Only short grass, ferns and thin snow go, and where it is too warm for it, the snow on rocks and roofs as well.

**Sugar cane is the exception:** in the snow the water beside it freezes, and then it breaks, as in any other snowy land. A torch right beside the water keeps it open.

## Good to Know

- *As it was* brings back the climate that the land had when the world was made. Saplings that have grown since stay.
- It works only in the Overworld. On the Moon and Mars there is no weather to change.
- It loads no land. If some of it is too far away from everybody, it does the rest first and then waits.
- Whoever runs a server can [forbid it](Server-Settings.md).
