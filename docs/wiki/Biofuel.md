# Biofuel

Diesel from your own fields. A field, some water and a little power run engines, [cars](Roads.md) and [locomotives](Trains.md#diesel-locomotive) for ever, without a drop of [oil](Oil.md).

![Rapeseed and the machines](images/biofuel.png)

1. A **[Seed Press](#seed-press)** makes plant oil out of seeds, best out of **[rapeseed](#rapeseed)**.
2. A **[Fermenter](#fermenter)** makes ethanol out of any crops and water.
3. A **[Bio Refinery](#bio-refinery)** makes biodiesel out of both.

A small **[Combustion Generator](#combustion-generator)** burns all of them, so you can begin with only a seed press.

## Rapeseed

Sometimes in **tall grass**, like flax seeds and rice. It grows like wheat, in yellow fields that [bees](Bees.md) like. The seeds are the harvest: a ripe plant gives 1 to 4. The [Cultivator](Farming.md#cultivator) can look after it, and it grows faster in a [Greenhouse](Farming.md#greenhouse).

## Seed Press

| | | |
|---|---|---|
| Iron Plate | Piston | Iron Plate |
| Circuit | Machine Casing | Circuit |
| Iron Plate | Glass Tank | Iron Plate |

Presses two seeds a second with **500 W at 100 V**. The **plant oil** goes into the pipes and tanks next to it, or into a bucket.

| Seed | Plant oil |
|---|---|
| Sunflower | 100 mB |
| Walnut | 80 mB |
| Rapeseed | 50 mB |
| Pumpkin Seeds, Cocoa Beans, Torchflower Seeds | 40 mB |
| Flax Seeds | 30 mB |
| Wheat Seeds, Beetroot Seeds, Melon Seeds | 20 mB |

## Fermenter

![Fermenter](images/structures/fermenter.png)

| | | |
|---|---|---|
| Treated Planks | Circuit | Treated Planks |
| Barrel | Machine Casing | Barrel |
| Treated Planks | Circuit | Treated Planks |

A big wooden vat. It makes **ethanol** out of water and **anything that you could put into a composter**: 50 mB a second with **1 kW at 100 V**. The better it composts, the more there is in it: 30 mB from seeds, leaves and saplings, 50 mB from sugar cane, 65 mB from wheat, apples and potatoes, 85 mB from bread, 100 mB from a cake.

You need **22 Treated Planks, 8 Hardened Glass, 2 Fluid Hatches, 1 Item Hatch and 1 Fermenter block**. `P` is Treated Planks, `G` Hardened Glass, `H` a Fluid Hatch, `I` an Item Hatch, `F` the Fermenter block, `.` stays empty. From above:

| Bottom | 2nd and 3rd layer | Top |
|---|---|---|
| `P P P` | `P G P` | `P P P` |
| `H P H` | `G . G` | `P I P` |
| `P F P` | `P G P` | `P P P` |

- Water goes in and ethanol comes out through any Fluid Hatch, plants go in through the Item Hatch or its screen. The hatches can be in any place of the bottom and top layer except the middle of the bottom.
- Ethanol also makes **rocket fuel**, in a [Refinery](Oil.md#refinery): two buckets for one.
- Every 2 buckets of ethanol leave a **[Fertilizer](Farming.md#fertilizer)**. Pipes take it out of an Item Hatch, for example back to the Cultivator.

## Bio Refinery

![Bio Refinery](images/structures/bio_refinery.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Plant Oil Bucket | Machine Casing | Ethanol Bucket |
| Steel Plate | Circuit | Steel Plate |

Makes 50 mB of **biodiesel** a second out of **40 mB of plant oil and 10 mB of ethanol**, with **2 kW at 100 V**. It is built exactly like a [Refinery](Oil.md#refinery), with the Bio Refinery block in its place: **12 Machine Casings, 8 Hardened Glass and 3 Fluid Hatches**.

- **Plant oil and ethanol** go in at the sides. It doesn't matter which one goes where, and both can come through one pipe.
- **Biodiesel** comes out at the back.

**Biodiesel is as good as diesel**: in [diesel engines](Oil.md#diesel-engine), [fuel pumps](Roads.md), cars and diesel locomotives. You can fill one into a tank that has the other. One Bio Refinery keeps one diesel engine at full power: 48 kW for about one rapeseed a second and ten wheat a minute.

## An engine that never stops

One [Cultivator](Farming.md#cultivator) can feed one Bio Refinery, and that one diesel engine, for as long as you like:

1. Build the **largest Cultivator with two Cultivator Motors** and give it water. Plant **three quarters with rapeseed and one with wheat**, with 64 seeds in each. The first harvest takes about five minutes, and after half an hour at the latest the refinery runs all the time.
2. One [Extractor Pipe](Pipes.md#taking-things-out) at an Item Hatch takes all of it out. A **Diamond Pipe** sends the rapeseed into the Seed Press, and the wheat with its seeds goes on to the Fermenter.
3. **Burn the ethanol that is too much.** A quarter of wheat makes twice what the refinery needs. If nothing uses it, the Fermenter fills up after an hour, the wheat stays in the pipe, and the rapeseed behind it can't get through. **Two Combustion Generators** at the Fermenter use it up, and their 4 kW run the press, the Fermenter and the refinery.

The Fermenter's fertilizer makes the field grow faster still.

## Combustion Generator

| | | |
|---|---|---|
| Steel Plate | Piston | Steel Plate |
| Copper Coil | Machine Casing | Copper Coil |
| Steel Plate | Copper Tank | Steel Plate |

One block that makes **2 kW with 100 V**, but only while somebody needs it. Fill it with buckets or pipes.

| Fuel | A bucket lasts |
|---|---|
| Diesel, Biodiesel, Kerosene | 5 minutes |
| Ethanol, Plant Oil | 2½ minutes |

A diesel engine with an alternator gets nearly twice as much out of the same fuel, but it is a lot bigger.
