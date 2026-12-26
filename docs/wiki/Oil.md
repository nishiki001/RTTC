# Oil

## Finding it

![A fountain in the desert](images/oil.png)

Look for a **black fountain** that stands in a pool. Most are in **deserts**; elsewhere on land they are rare. Under the fountain, a narrow shaft leads down to a big ball of oil, 20 to 35 blocks deep.

A well holds between **300 and 1000 buckets**, and then it is empty. There is always another desert.

## Getting it out

1. Put a [pump](Steam.md#pump) **into the fountain, at the height of the ground**, so that it is right over the shaft.
2. Turn it. It needs 200 Nm, and far from home a [windmill](Wind-Power.md) does that by itself.
3. Give it a place to put the oil: a big [tank](Tanks.md), or [pipes](Pipes.md#fluid-pipes) to a [tank cart](Trains.md) at a station.

The pump lowers its hose while the oil sinks, and takes everything down to the last block. Half a bucket a second at 1 rad/s, 2 buckets with a steam engine. If it says that there is nothing below it, it isn't over the shaft.

Oil is thick and flows slowly. Don't fall in: you see nothing.

## Distillation Tower

![Distillation Tower](images/structures/distillation_tower.png)

Boils oil and catches what comes out of it. You choose how tall it is, from **one to four levels**. **Each level gives you one more product and needs more power**, and it never takes anything away from the levels below.

| Levels | Height | New product | A second | Power | Steam a second |
|---|---|---|---|---|---|
| 1 | 3 blocks | **Tar** | 20 mB | 2 kW | 50 mB |
| 2 | 5 blocks | **Diesel** | 60 mB | 4 kW | 100 mB |
| 3 | 7 blocks | **Petroleum Gas** | 60 mB | 8 kW | 150 mB |
| 4 | 9 blocks | **Kerosene** | 20 mB | 12 kW | 200 mB |

It always boils 100 mB of oil a second, however tall it is. What has no level of its own is lost, so a taller tower gets more out of a well.

It is 3 blocks wide and deep. You need the **Distillation Tower block** ([recipes](Recipes.md#oil)) and:

| Levels | Machine Casing | Fluid Hatch | Energy Hatch | [Hardened Glass](Factory.md#hardened-glass) | [Steel Beam](Factory.md#steel-beam) |
|---|---|---|---|---|---|
| 1 | 13 | 3 | 1 | 4 | 4 |
| 2 | 21 | 4 | 1 | 8 | 8 |
| 3 | 29 | 5 | 1 | 12 | 12 |
| 4 | 37 | 6 | 1 | 16 | 16 |

`M` is Machine Casing, `H` a Fluid Hatch, `E` an [Energy Hatch](Electricity.md#energy-hatch), `G` Hardened Glass, `B` a Steel Beam, `D` the Distillation Tower block, `.` stays empty. From above:

| Bottom | Each level, first layer | Each level, second layer |
|---|---|---|
| `M H M` | `B G B` | `M H M` |
| `H M E` | `G . G` | `M M M` |
| `M D M` | `B G B` | `M M M` |

Nothing may stand on top of it. To add a level later, just go on building there: it rests until the new level is whole.

- **Oil** goes into the hatch at the back of the bottom layer.
- **Steam** goes into a hatch at a side of the bottom layer, left or right. One small [boiler](Steam.md#boiler) makes enough for the tallest tower: put a [Fluid Extractor Pipe](Pipes.md#taking-things-out) on it, and lead the steam there.
- The power goes into the Energy Hatch, which can take the place of any outer Machine Casing.
- **Each product** waits at the hatch of its own level for a [Fluid Extractor Pipe](Pipes.md#taking-things-out). Tar is the lowest one. A hatch can be **on any side**: put it in the place of any outer Machine Casing of that layer, also more than one. A bucket works too, but not for the gas.
- Through the glass you see how much of each there is, up to 8 buckets.
- **Tar that has no room is burnt off** at the top, so you can ignore it. When anything else is full, the tower **stops**, because a well doesn't last forever. With the button on its screen you can have it **burn off** whatever has no room instead. Then it goes on as long as it has room for one of its products.

## Refinery

![Refinery](images/structures/refinery.png)

Turns **kerosene into rocket fuel**, a bucket into a bucket, 50 mB a second. **[Ethanol](Biofuel.md#fermenter)** does as well, two buckets for one, so that a field can bring you to the Moon. A [rocket to the Moon](Moon.md) takes 16 buckets, or 32 for [the large one](Moon.md#the-large-rocket). You need **12 Machine Casings, 8 Hardened Glass, 2 Fluid Hatches, 1 [Energy Hatch](Electricity.md#energy-hatch) and 1 Refinery block** ([recipes](Recipes.md#oil)).
`M` is Machine Casing, `G` Hardened Glass, `H` a Fluid Hatch, `E` the Energy Hatch, `R` the Refinery block, in the middle of the front. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `M E M` | `G M G` | `M M M` |
| `H R H` | `G M G` | `M M M` |

- **Kerosene or ethanol** goes in at the left when you look at its front, and a [Fluid Extractor Pipe](Pipes.md#taking-things-out) takes the **rocket fuel** out at the right.
- It needs **4 kW**, at the Energy Hatch in its back.
- With the **button on its screen** it makes [biodiesel](Biofuel.md#biodiesel) out of plant oil and a little ethanol instead. That empties the tanks of whatever the other fuel needed.

## Diesel Engine

![Diesel Engine](images/structures/diesel_engine.png)

**16000 Nm at 4 rad/s**, as strong as a [beam engine](Steam.md#beam-engine), but without a boiler. It turns one [Alternator](Electricity.md#alternator), which makes 48 kW of it, or anything else that takes a shaft. You need **22 Steel Casings,
8 Engine Cylinders, 1 Fluid Hatch and 1 Diesel Engine block**. `S` is Steel Casing, `C` an Engine Cylinder, `H` the Fluid Hatch, `D` the Diesel Engine block. From above:

| Bottom | Middle | Top |
|---|---|---|
| `S S S` | `S H S` | `C   C` |
| `S S S` | `S S S` | `C   C` |
| `S S S` | `S S S` | `C   C` |
| `S D S` | `S S S` | `C   C` |

**4 Engine Cylinders**

| | | |
|---|---|---|
| Steel Plate | Piston | Steel Plate |
| Steel Plate | | Steel Plate |
| Steel Plate | Piston | Steel Plate |

- Diesel goes into the hatch at the back. The shaft comes out of the front of the Diesel Engine block. Use **steel shafts**, others break.
- At full power it burns **48 mB of diesel a second**, so one Distillation Tower feeds one engine and has some left. With less to do it burns less, and without work nothing.
- **You hear it 40 blocks away**, so give it a shed of its own.
- It starts **at once**, with a tenth of a bucket. A **redstone signal** at its front block stops it, so it makes a good reserve.

## What else

- **Diesel Locomotive**: half as fast again as the steam locomotive, and it needs no water. See [Trains](Trains.md#diesel-locomotive).
- **Asphalt**: 8 Gravel around a Tar Bucket make 8. You walk about **40 % faster** on it, also on its slabs. A [road car](Roads.md) is even faster.
- **Petroleum Gas** heats a [large boiler](Steam.md#large-boilers) instead of coal. One tower makes just enough for a large boiler of bronze.
- Buckets also burn in furnaces: diesel and kerosene for 64 items, tar for 24.
