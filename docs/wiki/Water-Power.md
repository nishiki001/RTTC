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
| Windmill | Makes up to 600 Nm in clear weather, at 2 rad/s, see [Wind Power](Wind-Power.md) |
| Bellows | Needs 100 Nm while the fire burns. Makes a [bloomery](Bloomery.md) twice as fast, and a [crucible](Crucible.md) hot |
| Millstone | Always needs 400 Nm, so two water wheels. Grinds one item in 5 seconds |
| Agitated Vat | Needs 200 Nm while its lid is on. Makes [leather](Leather.md) |
| Printing Press | Always needs 200 Nm. Prints a [newspaper](#printing-press) about your world |
| Automatic Workbench | Needs 200 Nm while it crafts, see [below](#automatic-workbench) |
| Block Breaker, Block Placer | Need 200 Nm while they have something to do, see [below](#block-breaker-and-block-placer) |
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
| Any log or stem | 1 Sawdust, for [leather](Leather.md) and as a weak fuel |

It takes items and gives them out just like the saw.

## Printing Press

It prints **The Daily Block**, a newspaper about your own world: one Paper gives one Newspaper, in 3 seconds at 1 rad/s, with 200 Nm.

![A printing press with paper on its rollers](images/printing_press.png)

Right-click with the newspaper to read it. In it are:

- how long it will rain or stay dry, and what the moon will be like tonight
- who died in the last three days and of what, who got an advancement, and which boss has fallen: the 8 newest
- an advertisement

There is **one edition a day**. It is made up when the first one of the day is printed, and what happens after that is in tomorrow's. If nothing happens, the paper complains.

It takes paper like the saw takes logs. The newspapers stay in it until your empty hand, a hopper or an [extractor pipe](Pipes.md#taking-things-out) takes them.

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

![The palm of a Mechanical Hand, with its shaft at the side](images/mechanical-hand.png)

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
| A hoe | tills dirt. Coarse dirt becomes dirt first, and farmland with the next use: let it look down with a block of air in between |
| Dye | dyes sheep |
| What a machine takes when you click it | puts it in |

- It holds one stack: right-click it, use its slot, or let hoppers and pipes fill it. One use a second at 1 rad/s, for 200 Nm.
- Tools wear as in your own hand.
- A **redstone signal stops** it. With a [Step Controller](Logic.md#step-controller) it works only when you want.
- **Dirt out of gravel:** 2 dirt and 2 gravel make 4 coarse dirt. A [Block Placer](#block-breaker-and-block-placer) puts it down, the hand hoes it, a Block Breaker digs it up. Farmland gives dirt, too, so the timing doesn't matter.
- It **doesn't** pull levers, push buttons, trade or hit, and it can't use what you have to hold down, like food or a bow. It takes no leads.

## Automating the saw and millstone

- Items go in by hand, by hopper from any side, or by falling on top.
- The result goes into a chest or other inventory in front of the opening. Without one it drops out.
- If the opening is blocked or the chest is full, the machine waits. A hopper underneath can also take the result.
