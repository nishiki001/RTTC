# Oil

## Finding it

![A fountain in the desert](images/oil.png)

Look for a **black fountain** that stands in a pool. Most are in **deserts**; elsewhere on land they are rare. Under the fountain, a narrow shaft leads down to a big ball of oil, 20 to 35 blocks deep.

A well holds between **300 and 1000 buckets**, and then it is empty. There is always another desert.

## Getting it out

1. Put a [pump](Steam.md#pump) **into the fountain, at the height of the ground**, so that it is right over the shaft.
2. Turn it. It needs 200 Nm, and far from home a [windmill](Wind-Power.md) does that by itself.
3. Give it a place to put the oil: a big [tank](Tanks.md), or [pipes](Pipes.md#fluid-pipes) to a [tank cart](Trains.md) at a station.

The pump lowers its hose while the oil sinks, and takes everything down to the last block. A bucket a second at 1 rad/s, 4 with steam. If it says that there is nothing below it, it isn't over the shaft.

Oil is thick and flows slowly. Don't fall in: you see nothing.

## Refinery

![Refinery](images/structures/refinery.png)

Turns oil into **diesel** and **tar**. You need **13 Machine Casings, 8 Hardened Glass, 3 Fluid Hatches and 1 Refinery block** ([recipes](Recipes.md#oil)). `M` is Machine Casing, `G` [Hardened Glass](Factory.md#hardened-glass), `H` a Fluid Hatch, `R` the
Refinery block, which stands in front. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `M H M` | `G M G` | `M M M` |
| `H M H` | `G M G` | `M M M` |
| `  R  ` | | |

- **Oil** goes in at the back. Seen from the front, **diesel** comes out on the left and **tar** on the right, into the pipes or tanks at those hatches. A bucket works on a hatch too.
- It needs **4 kW with 100 V**. The cable goes to the Refinery block.
- A bucket of oil becomes **700 mB of diesel and 200 mB of tar** in 10 seconds.
- Through the glass you see how much of both is in it: up to 8 buckets each.
- Tar that has no room is **burnt off** at the top, so you can ignore it. When there is no room for diesel, the refinery stops.

## Diesel Generator

![Diesel Generator](images/structures/diesel_generator.png)

**24 kW with 1000 V**, out of 24 mB of diesel a second. One refinery is enough for almost three of them. You need **15 Machine Casings, 4 Hardened Glass, 1 Power Terminal, 1 Fluid Hatch and 1 Diesel Generator block**. `M` is
Machine Casing, `G` Hardened Glass, `T` the Power Terminal, `H` the Fluid Hatch, `D` the Diesel Generator block. `.` stays empty: the pistons move there. From above:

| Bottom | Top |
|---|---|
| `M T M` | `M H M` |
| `M M M` | `G . G` |
| `M M M` | `G . G` |
| `M D M` | `M M M` |

- Diesel goes into the hatch at the back, [cables](Electricity.md#1000-volts) connect to the terminal below it.
- It starts **at once** and only burns diesel when somebody needs power. A **redstone signal** at its front block stops it, so it makes a good reserve.

## What else

- **Diesel Locomotive**: half as fast again as the steam locomotive, and it needs no water. See [Trains](Trains.md#diesel-locomotive).
- **Asphalt**: 8 Gravel around a Tar Bucket make 8. You walk about **40 % faster** on it, also on its slabs. A [road car](Roads.md) is even faster.
- Diesel and tar buckets also burn in furnaces: 64 and 24 items.
