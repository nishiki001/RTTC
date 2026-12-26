# Bees

They make **combs**, and a [centrifuge](#centrifuge) spins **beeswax** and **honey** out of those. Wax seals every [pipe for water and steam](Pipes.md#fluid-pipes), so you need a few combs before the age of [steam](Chapter-3-Steam.md). After that it pays to breed: each better kind of bee has **something extra** in its combs.

![Bees between flowers: a Beehouse, an Apiary, a Bee Tower and a Centrifuge](images/bee_garden.png)

## Catching them

![A Wild Nest under the leaves](images/wild_nest.png)

**Wild Nests** hang under the leaves of trees. In the desert they are small mounds in the sand. In a world from before there were bees, look in land where nobody has been yet. You see the bees fly around them.

- **Break one just so**, or take the tree away, and you get 2 or 3 combs, but no bees. When you break the nest itself, they sting and poison you for 5 seconds.
- **Right-click it with a Bee Smoker first.** For half a minute the bees are calm. Break the nest, and you get the combs **and the swarm**.

A Bee Smoker is good for 64 nests. Charcoal does instead of coal.

**Bee Smoker**

| | | |
|---|---|---|
| | Leather | |
| Copper Ingot | Coal | |
| Copper Ingot | Copper Ingot | |

## A home

| | Swarms | Frames | Stacks of combs | A comb with 1 kind of flower | with 5 kinds |
|---|---|---|---|---|---|
| Beehouse | 1 | none | 3 | 8 minutes | 1 minute 40 |
| Apiary | 1 | 1 | 5 | 6 minutes | 1 minute 15 |
| Bee Tower | 2 | 3 | 7 | 6 minutes for each swarm | 1 minute 15 |
| [Grand Apiary](#grand-apiary) | 4 | 6 | 10 | 7½ minutes for each swarm | 1 minute 35 |

**Beehouse**

| | | |
|---|---|---|
| Oak Slab | Oak Slab | Oak Slab |
| Oak Planks | Honeycomb | Oak Planks |
| Oak Planks | Oak Planks | Oak Planks |

Any wood and any comb will do.

**Apiary**

| | | |
|---|---|---|
| Treated Planks | Iron Plate | Treated Planks |
| Beeswax | Beehouse | Beeswax |
| Treated Planks | Treated Planks | Treated Planks |

**Bee Tower**, two blocks high:

| | | |
|---|---|---|
| Bronze Plate | Apiary | Bronze Plate |
| Bronze Plate | Bronze Casing | Bronze Plate |
| Bronze Plate | Apiary | Bronze Plate |

1. Put it down and right-click it with a swarm.
2. Plant **flowers within 5 blocks**, at most 2 higher or lower. Flax and coffee count, too. **Each different kind makes the bees faster, up to 5 kinds.** Ten poppies are still one kind.
3. Right-click it for its screen. On the left are the swarms, then the frames, then the combs. Below that it tells you how the bees are doing.

They stop when the last slot is taken. If you break a hive, you get everything back.

**By itself:** hoppers and [pipes](Pipes.md) put swarms and frames in and take combs and young swarms out, at any side and at both halves of a tower. An [extractor pipe](Pipes.md#taking-things-out) with an actuator does the taking. A comparator shows how full it is.

## Climate

Every place is **cold**, **mild** or **hot**, by its biome. Snow, taiga and windswept hills are cold, deserts, savannas and badlands are hot, and everything else is mild. Wild bees like the place where you find them. The tooltip of a swarm says what it likes.

- In a climate that they like, bees work at full speed.
- One step away, such as Dune Bees in a mild place, they work at **half speed**.
- Two steps away they don't work at all.

An **Insulated Frame** makes it one step less.

## Frames

They make the bees faster and wear out with every comb. Several add up, except that a second Insulated Frame does nothing.

| Frame | What it does | Lasts for |
|---|---|---|
| Wooden Frame | 50% faster | 40 combs |
| Waxed Frame | 50% faster | 160 combs |
| Insulated Frame | One step more heat or cold | 160 combs |
| Royal Frame | 100% faster | 320 combs |

**Wooden Frame**

| | | |
|---|---|---|
| Stick | Stick | Stick |
| Stick | String | Stick |
| Stick | Stick | Stick |

**Waxed Frame:** Wooden Frame and 2 Beeswax, anywhere in the grid.

**Insulated Frame:** Wooden Frame, 2 wool of any colour and Bee Glue, anywhere in the grid.

**Royal Frame**

| | | |
|---|---|---|
| Gold Ingot | Royal Jelly | Gold Ingot |
| Royal Jelly | Waxed Frame | Royal Jelly |
| Gold Ingot | Royal Jelly | Gold Ingot |

## Centrifuge

| | | |
|---|---|---|
| Oak Planks | Glass | Oak Planks |
| Glass | Wooden Frame | Glass |
| Oak Planks | Wooden Shaft | Oak Planks |

It needs **200 Nm**, which is one water wheel. A comb takes 5 seconds on a water wheel, and less on anything faster. Right-click it with combs, or drop them on top or let a hopper or pipe bring them. What it makes stays inside until your empty hand, a hopper or an [extractor pipe](Pipes.md#taking-things-out) takes it. Behind the glass you see six frames turn, and which combs are in them.

Every comb gives **1 Beeswax and 1 Honey**, and some have more in them:

| Comb | From | Also in it | What that is good for |
|---|---|---|---|
| Honeycomb | Meadow Bees | nothing | |
| Sticky Comb | Forest Bees | Bee Glue, every 2nd time | Instead of a slimeball in Sticky Dynamite, spring boots and launch pads; with a piston a sticky piston; 2 with 6 Copper Cables insulate them |
| Dusty Comb | Dune Bees | Saltpetre, every 2nd time | 2 with coal or charcoal make 3 Gunpowder |
| Pollen Comb | Orchard Bees | Pollen, every 2nd time | Bone meal for 3×3 plants at once |
| Golden Comb | Golden Bees | a 2nd Beeswax and a 2nd Honey | |
| Glowing Comb | Dusk Bees | Glowstone Dust, every 2nd time | |
| Royal Comb | Royal Bees | Royal Jelly, every 4th time | Royal Frames. Eaten, it heals you for 10 seconds and gives you 2 more hearts for a minute |

## Breeds

Nothing about a swarm is hidden: two of the same breed are the same.

| Bees | From | Climate | Air | What is special |
|---|---|---|---|---|
| Meadow | Trees in plains, savannas and swamps | mild, hot | fresh | They work by day, when it is dry |
| Forest | Trees in forests, taigas and jungles | cold, mild | damp | They work in the rain, too |
| Dune | Mounds in deserts | hot | dry | They work at night, too |
| Orchard | Meadow and Forest | mild | fresh | 2 combs at a time |
| Golden | Meadow and Dune | mild, hot | dry | Twice as fast |
| Dusk | Forest and Dune | any | fresh | Day and night, in any weather |
| Royal | Orchard and Dusk | mild | damp | 2 combs at a time, day and night, in any weather |

## Breeding

It takes **5 minutes** of work, and the parents stay.

- **In a Bee Tower:** put two swarms in. The young one lies among the combs. The next one comes when you, a pipe or a hopper took that out. With only one swarm in it, the second parent may live in another hive within 5 blocks.
- **In simple hives:** two hives with bees and an empty one, all within 5 blocks of each other. The young bees move into the empty one.

**Two breeds that go together** make the new one from the table, and **two of the same** another swarm of that breed. Others, such as Meadow and Dusk, don't have young ones, and some pairs only in a [Grand Apiary](#bees-that-dig). The screen shows who is coming and how far it is. Keep other hives further away, or the wrong pair may use the empty one.

## Grand Apiary

![Grand Apiary](images/structures/grand_apiary.png)

A building for **4 swarms** and **6 frames**. Its bees fly **8 blocks** far and 4 high to their flowers. All frames count for everybody, but each comb wears out **only one** of them, in turn.

| | | |
|---|---|---|
| Steel Plate | Bee Tower | Steel Plate |
| Circuit | Machine Casing | Circuit |
| Steel Plate | Bee Tower | Steel Plate |

It takes 58 Treated Planks, 24 Hardened Glass or Glass, 18 Honeycomb Blocks and 8 Bronze Casings. The Grand Apiary itself is in the middle of the lowest layer, with its front outside. Right-click it, and it shows what is missing. JEI has the plan.

![The screen: swarms, frames and combs, and the sliders for warmth and air](images/grand_apiary_screen.png)

**Climate:** switch it on with the button at the top, and set it with the two sliders. **Warmth** is cold, mild or hot, as in the biomes. **Air** is dry, fresh or damp: in the air that a breed likes it works **half again as fast**, and any other air does no harm. The tooltip of a swarm says what it likes.

This takes **400 W** through an **[Energy Hatch](Electricity.md#energy-hatch)** in the lowest layer, and there are lamps in it, too: **the bees work day and night, in any weather**. Switched off, or without enough power, it is as outside.

An **Item Hatch** in the lowest layer lets pipes put swarms and frames in and take combs and young swarms out.

### Bees that dig

These are bred **and work only in a Grand Apiary**. Everything else is as in a Bee Tower: two swarms that go together have young ones after 5 minutes. If there are several pairs, they take turns, as long as you take the young ones out.

| Bees | From | Climate | Air | A comb also gives |
|---|---|---|---|---|
| Smoky | Forest and Golden | mild, hot | dry | Coal, every 2nd time |
| Rusty | Dune and Smoky | hot | damp | Raw Iron, 35 of 100 |
| Verdigris | Orchard and Rusty | mild | damp | Raw Copper, every 2nd time |
| Frost | Forest and Royal | cold | fresh | Nether Quartz, 40 of 100 |
| Ember | Dusk and Rusty | hot | dry | Redstone, 3 of 4 times |
| Gilded | Royal and Rusty | mild, hot | fresh | Raw Gold, 20 of 100 |
| Crystal | Frost and Ember | mild | dry | Diamond, 4 of 100 |
| Fallout | Ember and Gilded | hot | fresh | Raw Uranium, 10 of 100 |
| Void | Dusk and Crystal | cold | damp | Ender Pearl, 10 of 100 |

From wild bees to **Void Bees** it takes ten pairs, so 50 minutes of breeding: Orchard, Golden, Dusk, Royal, Smoky, Rusty, Frost, Ember, Crystal, Void. One swarm of each is enough, as the parents stay.

**Frost and Ember Bees** like opposite climates. Set it to *Mild*, and both work at half speed; with an **Insulated Frame** both work at full speed.

## What else to make

| You get | From |
|---|---|
| 8 [Fluid Pipes](Pipes.md#fluid-pipes) | Beeswax in the middle of 8 Stone, Bronze or Golden Pipes |
| 2 Candles | String over Beeswax |
| Honey Bottle | 3 Honey and a Glass Bottle |
