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

## Distillation Tower

![Distillation Tower](images/structures/distillation_tower.png)

Boils oil and catches what comes out of it. You choose how tall it is, from **one to four levels**. **Each level gives you one more product and needs more power**, and it never takes anything away from the levels below.

| Levels | Height | New product | A second | Power | Steam a second |
|---|---|---|---|---|---|
| 1 | 4 blocks | **Tar** | 20 mB | 2 kW | 50 mB |
| 2 | 6 blocks | **Diesel** | 60 mB | 4 kW | 100 mB |
| 3 | 8 blocks | **Petroleum Gas** | 60 mB | 8 kW | 150 mB |
| 4 | 10 blocks | **Kerosene** | 20 mB | 12 kW | 200 mB |

It always boils 100 mB of oil a second, however tall it is. What has no level of its own is lost, so a taller tower gets more out of a well.

It is 3 blocks wide and deep. You need the **Distillation Tower block** ([recipes](Recipes.md#oil)) and:

| Levels | Machine Casing | Fluid Hatch | [Hardened Glass](Factory.md#hardened-glass) | [Steel Beam](Factory.md#steel-beam) |
|---|---|---|---|---|
| 1 | 14 | 3 | 4 | 5 |
| 2 | 22 | 4 | 8 | 9 |
| 3 | 30 | 5 | 12 | 13 |
| 4 | 38 | 6 | 16 | 17 |

`M` is Machine Casing, `H` a Fluid Hatch, `G` Hardened Glass, `B` a Steel Beam, `D` the Distillation Tower block, `.` stays empty. From above:

| Bottom | Each level, first layer | Each level, second layer | Very top |
|---|---|---|---|
| `M H M` | `B G B` | `M H M` | `. . .` |
| `H M M` | `G . G` | `M M M` | `. B .` |
| `M D M` | `B G B` | `M M M` | `. . .` |

To add a level later, take the beam off the top and go on building there.

- **Oil** goes into the hatch at the back of the bottom layer.
- **Steam** goes into a hatch at a side of the bottom layer, left or right. One small [boiler](Steam.md#boiler) with a [fluid pipe](Pipes.md#fluid-pipes) on top makes enough for the tallest tower.
- The power, with **100 V**, goes to the Distillation Tower block.
- **Each product** comes out of the hatch of its own level, into the pipes or tanks there. Tar is the lowest one. A hatch can be **on any side**: put it in the place of any outer Machine Casing of that layer, also more than one. A bucket works too, but not for the gas.
- Through the glass you see how much of each there is, up to 8 buckets.
- **Tar that has no room is burnt off** at the top, so you can ignore it. When anything else is full, the tower **stops**, because a well doesn't last forever. With the button on its screen you can have it **burn off** whatever has no room instead. Then it goes on as long as it has room for one of its products.

## Refinery

![Refinery](images/structures/refinery.png)

Turns **kerosene into rocket fuel**, a bucket into a bucket, 50 mB a second. **[Ethanol](Biofuel.md#fermenter)** does as well, two buckets for one, so that a field can bring you to the Moon. A [rocket to the Moon](Moon.md) takes 16 buckets, or 32 for [the large one](Moon.md#the-large-rocket). You need **13 Machine Casings, 8 Hardened Glass, 3 Fluid Hatches and 1 Refinery block** ([recipes](Recipes.md#oil)).
`M` is Machine Casing, `G` Hardened Glass, `H` a Fluid Hatch, `R` the Refinery block, which stands in front. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `M H M` | `G M G` | `M M M` |
| `H M H` | `G M G` | `M M M` |
| `  R  ` | | |

- **Kerosene or ethanol** goes in at the back, and **rocket fuel** comes out on both sides.
- It needs **4 kW with 100 V**. The cable goes to the Refinery block.

## Diesel Engine

![Diesel Engine](images/structures/diesel_engine.png)

**16000 Nm at 4 rad/s**, as strong as a [beam engine](Steam.md#beam-engine), but without a boiler. It turns one [Alternator](Electricity.md#alternator), which makes 48 kW of it, or anything else that takes a shaft. You need **16 Machine Casings,
4 Hardened Glass, 1 Fluid Hatch and 1 Diesel Engine block**. `M` is Machine Casing, `G` Hardened Glass, `H` the Fluid Hatch, `D` the Diesel Engine block. `.` stays empty: the pistons move there. From above:

| Bottom | Top |
|---|---|
| `M M M` | `M H M` |
| `M M M` | `G . G` |
| `M M M` | `G . G` |
| `M D M` | `M M M` |

- Diesel goes into the hatch at the back. The shaft comes out of the front of the Diesel Engine block. Use **steel shafts**, others break.
- At full power it burns **48 mB of diesel a second**, so one Distillation Tower feeds one engine and has some left. With less to do it burns less, and without work nothing.
- It starts **at once**, with a tenth of a bucket. A **redstone signal** at its front block stops it, so it makes a good reserve.

## Gas in Caves

![Somebody came near a gas seam with a torch](images/cave_gas.png)

Deep down, in the lowest 50 blocks of the world, gas leaks out of black **Gas Seams** in the floors of caves. You hear it hiss and see a pale haze. **Whoever comes within 4 blocks with a torch in a hand sets it off.** The flash hurts up to 5 hearts, less from further away or in armor, and burns for a moment. It never breaks a block.

**Safety Lamp**

| | | |
|---|---|---|
| | Bronze Plate | |
| Glass Pane | Lantern | Glass Pane |
| | Bronze Plate | |

- Hold the **Safety Lamp**, also in the other hand: within **16 blocks** of a seam its flame turns blue, and it says how far away the gas is.
- **Lanterns** and electric light are safe. Torches, fire and lighters aren't.
- After a flash it takes **2 minutes** until there is enough gas again. Where a torch keeps standing nearby, the gas burns off quietly.
- **Any solid block on top** shuts a seam for good. Nobody can break the seam itself.
- Monsters get hurt as well.

**Gas for ever:** put a [Steam Hood](Steam.md#hot-springs) on the seam. It catches **20 mB of petroleum gas a second** and gives it to [pipes](Pipes.md#fluid-pipes) and [tanks](Tanks.md). Three seams heat a [Large Bronze Boiler](Steam.md#large-boilers) without coal and without a distillation tower.

## What else

- **Diesel Locomotive**: half as fast again as the steam locomotive, and it needs no water. See [Trains](Trains.md#diesel-locomotive).
- **Asphalt**: 8 Gravel around a Tar Bucket make 8. You walk about **40 % faster** on it, also on its slabs. A [road car](Roads.md) is even faster.
- **Petroleum Gas** heats a [large boiler](Steam.md#large-boilers) instead of coal. One tower makes just enough for a Large Bronze Boiler.
- Buckets also burn in furnaces: diesel and kerosene for 64 items, tar for 24.
