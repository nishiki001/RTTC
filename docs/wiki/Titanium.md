# Titanium

A light metal from the Moon. You get it from **Moon Dust**, which is brought home by whoever [flies along to the Moon](Moon.md#fly-along). Later the [Large Rocket](Moon.md#the-large-rocket) brings some by itself.

## Mixing Tank

![Mixing Tank](images/structures/mixing_tank.png)

| | | |
|---|---|---|
| Hardened Glass | Agitated Vat | Hardened Glass |
| Circuit | Machine Casing | Circuit |
| Steel Plate | Bucket | Steel Plate |

This is the **Mixing Tank** block, the front of a multiblock **3 wide, 3 deep and 4 high**. It dissolves Moon Dust in water into **Lunar Solution**. You need **13 Machine Casings, 16 [Hardened Glass](Factory.md#hardened-glass), 2 Fluid Hatches, 1 Item Hatch, 1 [Energy Hatch](Electricity.md#energy-hatch) and 1 Mixing Tank block**.

`M` is Machine Casing, `H` a Fluid Hatch, `I` an Item Hatch, `E` an Energy Hatch, `G` Hardened Glass, `T` the Mixing Tank block, `.` stays empty. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `M E M` | `G G G` | `M M M` |
| `H M H` | `G . G` | `M I M` |
| `M T M` | `G G G` | `M M M` |

- Any Machine Casing in the bottom or top layer, **except the middle block of the bottom**, may be replaced with a hatch of any kind.
- **Water** goes in and **Lunar Solution** comes out through every Fluid Hatch, with buckets or [fluid pipes](Pipes.md#fluid-pipes). It holds 8 buckets of each, and a [Fluid Extractor Pipe](Pipes.md#taking-things-out) takes only Lunar Solution out.
- **Moon Dust** goes in by hand on its screen, or with hoppers and [pipes](Pipes.md) through an Item Hatch.
- Power goes into the Energy Hatch. It uses **2 kW** and turns **100 mB of water into 100 mB of Lunar Solution** every second. One block of Moon Dust is enough for **250 mB**.

## From Moon Dust to an Ingot

1. Put **Moon Dust** and **water** into a Mixing Tank: **4 Moon Dust and 1 bucket of water** make **1 bucket of Lunar Solution**.
2. Send the Lunar Solution to an [Electrolyzer](Electricity.md#machines) (by bucket or [fluid pipe](Pipes.md#fluid-pipes)): **1 bucket of Lunar Solution** splits into **2 Small Piles of Titanium Dust**, and in **1 of 4 cases** also a **Small Pile of Neodymium Dust**.
3. Craft **4 Small Piles** in a 2×2 square into **1 Titanium Dust** (or **Neodymium Dust**).
4. Smelt **Titanium Dust** in a furnace, blast furnace or Electric Furnace to get a **Titanium Ingot**.

In all, **8 Moon Dust** (and 2 buckets of water) make **1 Titanium Ingot**.

## From Ilmenite

The [dark plains of the Moon](Moon.md#dark-plains) have **Ilmenite Ore**. An Electrolyzer makes **2 Small Piles of Titanium Dust** out of one Ilmenite, with no water and no Mixing Tank, so **2 Ilmenite** are **1 Titanium Ingot**. It gives no neodymium: for that you still need Moon Dust.

## What to Make of It

- **Titanium Plate**: hammered by hand, in a Trip Hammer (3 ingots → 2 plates) or in a Plate Press (1 ingot → 1 plate), like steel.
- **Block of Titanium**: 9 Titanium Ingots, and back again.
- **[Titanium Turbine Rotor](Recipes.md#nuclear-power)**: 8 Titanium Plates around a Steel Shaft. In a [Steam Turbine](Nuclear.md#steam-turbine) it makes **122 kW** from the same steam as bronze (96 kW) or steel (110 kW).
- **[Cryostat](Lightning.md#superconducting-cable)**: 4 Titanium Plates. It keeps a superconducting cable cold.
- **[Eclipse Suit](Gear.md#eclipse-suit)**: upgraded from a Volt Suit with Titanium Plates and Moon Crystals ([recipes](Recipes.md#electricity)). Protects like netherite with 40% off hits, and carries 2000 mB of oxygen for the Moon and under water.
- **[The Large Rocket](Moon.md#the-large-rocket)**: 32 Titanium Plates. Seats four and brings back twice as much cargo, plus Moon Crystals and enough Moon Dust for 6 to 8 Titanium Ingots.
