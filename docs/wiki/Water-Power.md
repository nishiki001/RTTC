# Water Power

Shafts carry power from a water wheel to machines. Power is measured in **Nm**, and how fast it
turns in **rad/s**. Neither has much to do with real physics.

## Your first saw

![Water runs under the wheel, the wheel turns the saw](images/first_saw.png)

1. Craft a water wheel, a saw, a few wooden shafts and a bucket ([recipes](Recipes.md#shafts-and-machines)). Together that is 7 iron.
2. Place the water wheel. It is one block, but the wheel is 3 blocks high and 3 wide, so **leave the 8 blocks around it free**.
3. Let **flowing** water run along the paddles: a stream under it, or a waterfall down one side.
4. Continue the axle with shafts: click the wheel or a shaft with the next shaft and the line gets longer (sneak to place it
   sideways). Put the saw at the end. Shafts go into any side except the top and the front with the opening.
5. Right-click the saw with logs. Planks come out of the front.

**It doesn't turn?** Right-click the wheel with an empty hand and it tells you why. The usual ones:
- *Needs flowing water*: still water doesn't push.
- *Pushes it both ways*: water poured on top runs down both sides and cancels out. Wall off one side.
- *Its water pushes against the other wheels*, or *The wheels push against each other*: see [Power](#power).
- *Something is in the way*: a solid block is where the paddles go.

## Parts

| Part | What it does |
|---|---|
| Shaft | Carries power in a straight line. Can stand in water |
| Gearbox | Connects all 6 sides: corners, splits and crossings |
| Clutch | A shaft that lets go while it has a redstone signal. A lever fits on a gearbox next to it |
| Water Wheel | Makes 200 Nm at 1 rad/s |
| Horse Mill | Makes 100 or 200 Nm at 1 rad/s, without water, see [below](#horse-mill) |
| Treadwheel | Makes 150 Nm at 1 rad/s, with a monster in it, see [below](#treadwheel) |
| Windmill | Makes up to 600 Nm in clear weather, at 2 rad/s, see [Wind Power](Wind-Power.md) |
| Bellows | Needs 100 Nm while the fire burns. Makes a [bloomery](Bloomery.md) twice as fast, and a [crucible](Crucible.md) hot |
| Weight Drum, Escapement | Store power, see [below](#weight-drum) |
| Millstone | Always needs 400 Nm, so two water wheels. Grinds one item in 5 seconds |
| Agitated Vat | Needs 200 Nm while its lid is on. Makes [leather](Leather.md) |
| Printing Press | Always needs 200 Nm. Prints a [newspaper](#printing-press) about your world |
| Automatic Workbench | Needs 200 Nm while it crafts, see [below](#automatic-workbench) |
| Block Breaker, Block Placer | Need 200 Nm while they have something to do, see [below](#block-breaker-and-block-placer) |
| Dredge | Needs 800 Nm. Brings up clay, sand and gravel, see [below](#dredge) |
| Saw | Always needs 200 Nm. 1 log → 6 planks in 3 seconds (by hand you get 4). Bamboo blocks give 3 instead of 2 |

Shafts, gearboxes and clutches come in wood, iron and bronze, and they all fit together.

## Power

- Wheels on the same shafts turn as one and **add up**.
- The saw and the millstone always turn, so they **always use their power**, even with nothing to do. Bellows only use it while there is
  a fire. A [clutch](#parts) switches machines off.
- Let the water push all wheels in a row **the same way**. One that is pushed the other way takes its 200 Nm off instead, and the
  stronger side decides the direction. If both sides are equal, everything stands still.
- **Too little power stops everything** on the shafts. Add a wheel or switch a machine off, and it goes on by itself.
- **Too much power breaks things.** Wood takes 800 Nm, iron takes 3200, bronze takes 8000, steel 20000. Above that, the weakest part near a wheel creaks, and
  after about 5 seconds it breaks and is lost. What counts is the power made, used or not. Four water wheels are fine on
  wood, five are not.
- Right-click any part with an empty hand to see how much power is made and used.
- Up to 512 parts can be connected.

## Speed

- A water wheel turns at **1 rad/s**, a [windmill](Wind-Power.md) at **2 rad/s**. That never changes, and there are no gears.
- Saws and millstones work as fast as they turn: at 2 rad/s they are **twice as fast**, for the same Nm. The times in this wiki and in
  JEI are for 1 rad/s.
- Water wheels and windmills **can't share shafts**: they jam each other and nothing turns. Give each its own line, or part them with an
  open clutch.

## Horse Mill

![A horse walks around the mill and turns a saw](images/horse_mill.png)

**No river near your base?** Let an animal do it. The mill turns as fast as a water wheel, so both can share shafts.

1. Place it on flat ground with **3 free blocks on every side**, so 7 x 7. The ground must be solid all around, and high enough above it for the animal.
2. Put an animal on a **lead**, walk to the mill and right-click it. The animal starts to walk, and the mill keeps the lead.
3. Continue with shafts **above or below** it. A gearbox takes the power around the corner, over the animal's head or under the floor.

| Animal | Power |
|---|---|
| Horse, Donkey, Mule, Llama, Camel, or another one as wide | 200 Nm |
| Cow, Sheep, Pig, Goat | 100 Nm |

- Chickens, wolves, cats and young animals are too small.
- **Sneak and right-click** to let the animal go. You get the lead back. You can also just take it away with another lead.
- It only walks while the shafts turn, it never tires, and it needs no food.
- Recipe: [Shafts and machines](Recipes.md#shafts-and-machines).

## Treadwheel

![A zombie runs in a treadwheel](images/treadwheel.png)

**Let the monsters work for once.** A wheel of 5 x 5 blocks, one block thick, that makes **150 Nm** and turns as fast as a water wheel.

1. Place its axle **two blocks above the ground**, against a shaft. The wheel needs 5 x 5 free blocks.
2. Stand on the other side of it at night, so that a **zombie, skeleton or spider walks through its bottom** to get to you. The wheel catches it. Creepers and other monsters up to 2 blocks high work as well, but a creeper still blows up.
3. It runs as long as it **sees a player or a villager** within 10 blocks. So put a villager behind a fence or glass, not too close.

- **One is not enough for a saw**, which needs 200 Nm. Several wheels can share one shaft, with a block of room between them.
- It never tires and never disappears.
- **Zombies and skeletons burn in the sun,** so build a roof.
- **Sneak and right-click** the axle to let it go.
- Recipe: [Shafts and machines](Recipes.md#shafts-and-machines).

## Bellows

![Bellows against the Air Hatch of a bloomery](images/bellows.png)

They blow through an **Air Hatch** ([recipe](Recipes.md#shafts-and-machines)):

1. Swap a brick in the **bottom layer** of the bloomery for an Air Hatch, with the grate facing outwards. It does if you stand outside.
2. Place the bellows against the grate: the nozzle points at the block you click.
3. Connect a shaft to the back, a side or the bottom.

While the bloomery burns it works twice as fast, for the same charcoal: an ingot every 30 seconds. More bellows don't make
it faster still. They only use power while there is a fire.

A [crucible](Crucible.md) needs two of them, and at 2 rad/s, so on a windmill.

## Millstone

It gives twice the bone meal, dye, sugar and blaze powder you get by hand, and 3 times the bread.

| Put in | Get |
|---|---|
| Bone | 6 Bone Meal |
| Any flower that makes dye, or Beetroot | 2 dye, or 4 from flowers two blocks high |
| Sugar Cane | 2 Sugar |
| Wheat | 1 Flour. Bake it in a furnace or smoker for 1 Bread, instead of 3 Wheat |
| Cobblestone | 1 Gravel |
| Gravel | 1 Sand |
| Blaze Rod | 4 Blaze Powder |
| Brick | 1 Brick Dust, for [Fire Clay](Coke-and-Steel.md#fire-bricks) |
| Any log or stem | 1 Tanning Agent, for [leather](Leather.md) |

It takes items and gives them out just like the saw.

## Printing Press

It prints **The Daily Block**, a newspaper about your own world: one Paper gives one Newspaper, in 3 seconds at 1 rad/s, with 200 Nm.

![A printing press with paper on its rollers](images/printing_press.png)

Right-click with the newspaper to read it. In it are:

- how long it will rain or stay dry, and what the moon will be like tonight
- who died in the last three days and of what, who got an advancement, and which boss has fallen: the 8 newest
- an advertisement

There is **one edition a day**. It is made up when the first one of the day is printed, and what happens after that is in tomorrow's. If nothing happens, the paper complains.

It takes paper and gives newspapers out just like the saw.

## Automatic Workbench

A crafting table that a shaft turns: **one craft in 4 seconds** at 1 rad/s, with 200 Nm. It needs no power while it waits.

1. Lay out a recipe in its grid, as on a crafting table. In JEI, the **+** does that for you.
2. Turn it. The result comes out of the front, into a chest if there is one.
3. The grid **remembers the pattern**. Hoppers and pipes can fill it from every side, and everything goes only where it belongs, spread evenly.

- Empty buckets come out with the result. A tool that is used up slowly, like the hammer, stays in its place until it breaks.
- Click an empty slot with an empty hand to forget what belongs there. The **red cross** takes everything out and forgets it all.
- If there is no room in front, it waits.

## Block Breaker and Block Placer

The **Block Breaker** breaks whatever is in front of it, like an iron pickaxe, again and again: 1.5 seconds for stone at 1 rad/s, at 2 rad/s half of that. What it gets comes out at the **back**, into a chest,
[crate](Crates.md) or pipe if there is one. With lava and water that is a cobblestone machine. It leaves alone what has something inside, and what an iron pickaxe gets nothing from.

The **Block Placer** puts blocks in front of it **whenever there is room**, one a second at 1 rad/s. It holds one stack: right-click it with blocks, use its slot, or let hoppers and pipes fill it.
It also plants saplings and seeds.

- Shafts go into the four sides between front and back.
- A **redstone signal stops** them.
- Recipes: [Shafts and machines](Recipes.md#shafts-and-machines).

## Mechanical Hand

![One hand spreads bone meal on wheat, another shows its claw, and a third has stripped a log](images/mechanical-hand.png)

| | | |
|---|---|---|
| Bronze Plate | Piston | Bronze Plate |
| Iron Shaft | Iron Gearbox | Iron Shaft |
| Cobblestone | Iron Plate | Cobblestone |

**It uses what it holds, like you with a right-click.** First on an animal in front of it, else on the block there. If there is only air, it reaches one block further. What it gets comes out at the **back**, into a chest or a pipe.

| It holds | It does |
|---|---|
| Bucket | milks cows, and takes up water and lava |
| Wheat, seeds, carrots | feeds the animals that stand there |
| Bone Meal | makes crops grow, and stops when they are ripe |
| An axe | strips logs, for example those that a Block Placer puts there |
| A hoe | tills dirt: let it look down with a block of air in between |
| Dye | dyes sheep |
| What a machine takes when you click it | puts it in |

- It holds one stack: right-click it, use its slot, or let hoppers and pipes fill it. One use a second at 1 rad/s, for 200 Nm.
- Tools wear as in your own hand.
- A **redstone signal stops** it. With a [Step Controller](Logic.md#step-controller) it works only when you want.
- It **doesn't** pull levers, push buttons, trade or hit, and it can't use what you have to hold down, like food or a bow. It takes no leads.

## Dredge

![A dredge on the shore, with its ladder in the water](images/dredge.png)

| | | |
|---|---|---|
| Treated Planks | Iron Shaft | Treated Planks |
| Bucket | Bronze Casing | Bucket |
| Treated Planks | Bronze Plate | Treated Planks |

**Clay, sand and gravel for ever, and no holes in the river.** Its buckets go down into the water and come up full. The bottom stays as it is.

![Dredge](images/structures/dredge.png)

1. Build it on the shore, with its **back to the water**: 10 [Treated Planks](Coke-and-Steel.md#creosote), 2 Bronze Casings, 4 Bronze Casing Walls, and the Dredge itself in the middle of the front. The two arms reach out over the water.
2. Behind it there must be **open water, 7 blocks wide and long and 3 deep**. It begins right at the end of the arms. Right-click the Dredge, and it tells you how much of it is there.
3. The **shaft goes in at the top** and gives **800 Nm**, which is four water wheels.
4. Put a chest or a [pipe](Pipes.md) at the **front**, where things come out.

At 1 rad/s it empties a bucket every **4 seconds**, and a windmill makes it twice as fast.

| Of 100 buckets | |
|---|---|
| In a river or a lake | 35 with 2 to 4 Clay Balls, 25 with Gravel, 25 with Sand, 5 with Gold Nuggets, 4 with Iron Nuggets, 4 with a Bone, 2 with Peat |
| In the sea | 40 with Sand, 25 with Gravel, 17 with Clay Balls, 10 with Prismarine Shards, 5 or 6 with Prismarine Crystals, 1 or 2 with a Nautilus Shell, nearly 1 with a Wet Sponge, and one Heart of the Sea in 1000 |

So a dredge by the river has the clay for [fire bricks](Coke-and-Steel.md#fire-bricks), and one at the coast saves you the fight for a sponge.

## Lava Wheel

![A lava wheel on the shore of the lava sea](images/lava_wheel.png)

| | | |
|---|---|---|
| Steel Plate | Magma Block | Steel Plate |
| Fire Bricks | Machine Casing | Fire Bricks |
| Steel Plate | Steel Shaft | Steel Plate |

**Power on shafts in the Nether**, where there is neither water nor wind. The lava sea turns it for ever, without fuel: **8000 Nm at 2 rad/s**, as much as 40 water wheels. With an [alternator](Electricity.md#alternator) that is 12 kW.

![Lava Wheel](images/structures/lava_wheel.png)

1. Build it on the shore of the lava sea, with its **back to the lava**: 9 [Machine Casings](Electricity.md#machines), 8 blocks of Nether Bricks, and the Lava Wheel in the middle of the front. The back of the bearing stands **right at the edge**, and the wheel comes by itself behind it, over the lava, 11 blocks across.
2. The Lava Wheel must be **2 blocks above the lava**, so that the paddles dip into it. The sea ends at y = 31, so put it at **y = 33**.
3. Below the wheel it needs lava 11 blocks wide, 5 long and 4 deep, and not more than a quarter of it may be missing. No rock may be in the way of the paddles. Right-click it, and it tells you what is wrong.
4. The shaft comes out at the front. Take steel: bronze is at its limit there.

Anywhere else, lava is as thick as honey, and the wheel stands still.

## Weight Drum

![A weight of iron on its rope, and an Escapement beside the drum](images/weight_drum.png)

**Keeps the power of a wheel for later.** The drum lifts a heavy weight with what your machines leave over. When you need it, the weight sinks and turns a shaft, and much stronger than the wheel that lifted it: **one water wheel can wind up all night what drives a millstone by day.**

**Weight Drum**

| | | |
|---|---|---|
| Treated Planks | Iron Plate | Treated Planks |
| String | Iron Shaft | String |
| Treated Planks | Iron Plate | Treated Planks |

**Escapement**

| | | |
|---|---|---|
| Treated Planks | Iron Plate | Treated Planks |
| Iron Plate | Iron Shaft | Iron Plate |
| Treated Planks | Iron Plate | Treated Planks |

1. Put the **drum over an open shaft, 3 blocks wide and 3 long**, up to 64 deep. It may also stand on a tower.
2. Lead a shaft from your wheels to its side or top. It takes up to 1600 Nm, but only what the machines on that shaft don't need.
3. Right-click it and put up to 64 blocks in as a **weight**.
4. Put the **Escapement** beside the drum. The shaft at its front turns at **1 rad/s**, and it has nothing to do with the shaft that winds.

| Weight | Turns with, for 64 | Holds, for each block that it sinks |
|---|---|---|
| Stone, Cobblestone, Stone Bricks | 960 Nm | 12.8 kJ |
| Block of Iron, Copper or Steel | 2880 Nm | 38.4 kJ |
| Block of Gold | 6720 Nm | 89.6 kJ |

- **The heavier the weight, the stronger. The deeper the shaft, the longer.** 64 stones are 8 blocks high, so in a shaft of 40 blocks they sink 32: that is 410 kJ, or a millstone for 17 minutes. A water wheel lifts them in 34.
- It only uses what the machines take. When they stand still, the weight hangs still.
- Once the weight is down, the Escapement waits until a tenth of the way is wound up again.
- A **redstone signal** stops the Escapement. With a [lever or a clock](Logic.md) you save the power for when you want it.
- **Mind the shafts:** an iron one takes 3200 Nm. A heavy weight of gold needs bronze.
- Anything in the shaft shortens the way, and what the weight had above that is lost.

## Automating the saw and millstone

- Items go in by hand, by hopper from any side, or by falling on top.
- The result goes into a chest or other inventory in front of the opening. Without one it drops out.
- If the opening is blocked or the chest is full, the machine waits. A hopper underneath can also take the result.
