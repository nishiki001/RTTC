# 2. Water and Wind

**The goal: bronze.** On the way you build your first machines, and learn how turning power works. Everything later stands on that.

<!-- goals: plate water_wheel saw windmill tin crucible bronze -->

## The idea: turning power

A **source** turns a **shaft**, and the shaft turns **machines**. Two numbers say how well:

- **Nm** is how strong it turns. Each machine needs some, and all machines on the shafts share what the sources make.
- **rad/s** is how fast it turns. A machine on a faster shaft works faster, for the same Nm.

That is all. There are no gears and no other rules, but one: **if the machines need more Nm than there are, everything stands still.** Add a source or take a machine off, and it goes on.

| Source | Nm | rad/s |
|---|---|---|
| [Water wheel](Water-Power.md) | 200 | 1 |
| [Horse mill](Water-Power.md#horse-mill), with an animal and no river | 100 or 200 | 1 |
| [Windmill](Wind-Power.md) | up to 600 | 2 |

**Right-click any of it with an empty hand**, and it says how much is made and how much is used. Do that first whenever something stands still.

## 1. A saw on a stream

![Water runs under the wheel, the wheel turns the shaft, the shaft turns the saw. Logs come from above, planks go into the chest](images/first_saw.png)

1. Make a **water wheel** (8 planks around a wooden shaft), a few **wooden shafts** and a **saw** (4 iron).
2. Dig a ditch, one block deep. Pour water in at one end, so that it **flows**.
3. Put the wheel over it, so that its lowest paddles are in the ditch. All 8 blocks around the wheel must be free.
4. Click the wheel with shafts to make its axle longer, and put the saw at the end.
5. Right-click the saw with logs. You get **6 planks from a log** instead of 4.

A hopper above and a chest in front, and it works by itself. It takes 200 Nm, which is one wheel.

## 2. Bellows: iron twice as fast

![The wheel turns the bellows, the bellows blow through the grate into the bloomery](images/bellows.png)

Swap a brick in the lowest layer of your bloomery for an **Air Hatch**, put **bellows** against it, and turn them. They need 100 Nm. An ingot now takes 30 seconds instead of 60. You need 3 leather; without cows, see [Leather](Leather.md).

## 3. Millstone

It grinds: twice the bone meal, dye and sugar, 3 times the bread, gravel and sand out of cobblestone. It needs **400 Nm, so two water wheels** on the same shafts. Both must turn the same way.

## 4. A windmill

It makes up to three times as much as a water wheel and turns twice as fast, but only **high up and with much room around it**. The [Wind Power](Wind-Power.md) page has the whole formula. In short:

- The axle at least 5 blocks above the ground, better on a hill. From **height 76** on (F3 shows it as Y) it always makes enough for the crucible, also between two gusts. A [kite](Wind-Power.md#kite) tells you what a place is worth before you build.
- Nothing in front of it and behind it for 16 blocks.
- The next windmill 32 blocks away.

**Never put water wheels and windmills on the same shafts.** They turn at different speeds and block each other.

Beware of thunderstorms: then a good windmill is too strong for wooden shafts, and they break. Iron ones hold.

## 5. The crucible: bronze

![Crucible](images/structures/crucible.png)

Bronze is copper and tin, melted together. **Tin** is a pale blue ore, most of it around height 40. You need a windmill now, because the crucible gets hot enough only with **two bellows at 2 rad/s**.

![The windmill turns a shaft that runs down the tower and to both bellows](images/windmill.png)

1. Bring the power down from the windmill with gearboxes and shafts.
2. Build the crucible, and swap two bricks of the lowest layer for Air Hatches, at the sides or the back.
3. Bellows against both, and shafts to both. Together they take 200 Nm.
4. Put in copper, tin and charcoal, and light it. **3 copper and 1 tin make 2 bronze.** The [Crucible](Crucible.md) page has everything about the heat.

**Shopping list from the saw to the bronze:** about 30 iron (4 for the saw, 3 for a bucket, 5 for a hammer, 6 for Iron Bars, 12 for the crucible's plates), 24 Adobe Bricks blocks, 9 leather (3 for the bloomery's bellows, 6 for the crucible's), 4 wool and a lot of wood.

## Usual mistakes

- **Still water doesn't turn a wheel.** It must flow, and only one way: water poured on top runs down both sides and cancels out.
- **Bellows on a water wheel** are fine for the bloomery, but too slow for the crucible.
- **The saw always takes its 200 Nm**, also when it is empty. A [clutch](Water-Power.md#parts) with a lever switches it off.

## You are ready for the next chapter when

you have about **30 bronze** and a hammer. For the first 28 the crucible needs 42 copper, 14 tin and ten minutes.

## On the side

A [Store Desk](Crates.md#store-desk) turns the chests that you connect to it into one store with a search, an [automatic workbench](Water-Power.md#automatic-workbench) crafts by itself, a [block breaker](Water-Power.md#block-breaker-and-block-placer) makes endless cobblestone, and a [hot air balloon](Balloon.md) shows you where the hills for your windmills are.

Next: **[3. Steam](Chapter-3-Steam.md)**
