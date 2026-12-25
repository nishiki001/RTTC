# Logic Plate and Redstone Cable

## Redstone Cable

| | | |
|---|---|---|
| | White Wool | |
| Redstone Dust | Redstone Dust | Redstone Dust |
| | White Wool | |

Gives 12. Other wool gives other colours. 8 cables around a dye change their colour.

It carries a redstone signal **up walls, over ceilings and around corners**, and the signal doesn't get weaker on the way. Up to 512 cables can be connected.

- It only connects to its **own colour**, so different ones can lie side by side.
- It takes the strongest signal of everything it touches, also through a block with a lever or button on it.
- It gives that signal to **every block it touches**, but not through blocks. Lamps, doors and machines work without dust.
- After dust it is one weaker, like the next piece of dust would be.
- Right-click it to see how strong the signal is.

## Logic Plate

| | | |
|---|---|---|
| Redstone Torch | Redstone Dust | Redstone Torch |
| Redstone Dust | Iron Plate | Redstone Dust |
| Stone | Stone | Stone |

Gives 2. **Every redstone gate in one flat block.** Place it like a repeater: the arrow points away from you, and that is where the signal comes out. It takes signals from the left, the right and behind; the red lines on it show which ones
count. Its answer comes after a tenth of a second.

**Right-click** for the next mode:

| Mode | It is on |
|---|---|
| AND | with signals from left **and** right |
| OR | with any signal |
| XOR | with a signal from left or right, but not from both |
| NOR | without any signal. With one input, this turns a signal round |
| Latch | after a signal from the **left**, until one comes from the **right** |
| Toggle | after one signal from behind, off after the next. Makes a lever out of a button |
| Pulse | for a short time when a signal from behind begins, however long that lasts |
| Clock | again and again, by itself. A signal from behind stops it |

**Sneak and right-click** to set the time: 0.1, 0.5, 1 or 5 seconds for a pulse; 0.5, 1, 5 or 30 seconds from one clock pulse to the next.

## Watcher

![One waits for ripe wheat, the other for iron in a chest](images/watcher.png)

| | | |
|---|---|---|
| Iron Plate | Redstone Dust | Iron Plate |
| Glass | Circuit | Redstone Dust |
| Iron Plate | Redstone Dust | Iron Plate |

**It knows what is in front of it.** Place it so that its lens looks at a block, right-click it, and click its slot with an item. The item stays with you. While the Watcher sees that, it gives a **redstone signal to all its other sides**.

| Picture | It sees |
|---|---|
| none | any block |
| a block | that block, for example the end of the way for a [Carrier Motor](Carrier-Frames.md) |
| seeds, or what you plant | that plant; with **Only Ripe** just when you can harvest it |
| any item | a chest, crate or machine with **at least so many** of it: from 1 to 4096 |
| a full bucket | its liquid in front of it, or at least so many buckets of it in a tank |

- **If There** and **If Missing** turn it around. A Watcher at a chest of plates, with 64+ and If Missing, starts your machine only when you run short.
- It looks twice a second and needs no power.

## Step Controller

![Its screen: the first step waits for a signal, then left, a pause, and right](images/step_controller.png)

| | | |
|---|---|---|
| Iron Plate | Glass Pane | Iron Plate |
| Logic Plate | Circuit | Logic Plate |
| Iron Plate | Logic Plate | Iron Plate |

**One thing after the other, by itself**, like the program of a washing machine. It has up to **12 steps** and goes through them again and again.

- Each column is a step. Click the squares to say **which sides give a signal** in it: left, back, right or top, as you see it from the front.
- The row below says **until when**. Click a step there, and change it with the long button: for a time from half a second to 10 minutes, or **until a signal comes or goes**, from below or at the front.
- **Run** starts it with the first step. If that waits for a signal, a button or a [Watcher](#watcher) starts each round.
- It keeps its program when you break it, so you can give it to a friend.

For example, a [gate on frames](Carrier-Frames.md) with a motor for each direction, one at the left of the controller and one at its right, and a button below it:

| Step | Signal | Until |
|---|---|---|
| 1 | none | a signal from below |
| 2 | left | 10 seconds are over |
| 3 | none | 5 seconds are over |
| 4 | right | 10 seconds are over |

**Put a solid block at each end of its way.** The gate stops there by itself, so it always closes at the same place, and 10 seconds are enough for every gate of up to 10 blocks.

## Hourglass

![One is running, the other is through and has lit the lamp](images/hourglass.png)

| | | |
|---|---|---|
| Oak Planks | Glass | Oak Planks |
| | Sand | |
| Oak Planks | Glass | Oak Planks |

**For long waits, and for boiling eggs.** Any planks will do. It needs no power and no metal.

- **Right-click it** to turn it over. When the sand has run through, it gives a **redstone signal to the front**, away from you as you placed it, until it is turned again.
- **A redstone pulse from behind** turns it, too. So a button and an hourglass open a door ten minutes later, and an hourglass that is wired back to itself is a slow clock.
- **Sneak and right-click** for more sand: 10 seconds, 30 seconds, 1, 5, 10 or 20 minutes, and then from the beginning. 20 minutes are one day.
- If you turn it early, only the sand that has already run down runs back.
- A **comparator** sees how much sand is still at the top. The sand also runs while you are far away.

## Tremor Fern

![Both have felt the snowball, and the redstone lights up](images/tremor_fern.png)

**A plant that feels footsteps.** It grows in small groups in **jungles**, also in Classic worlds. When something stirs within **8 blocks**, it folds up for a moment and gives a **redstone signal**, stronger the closer it was. It needs no power.

- It feels steps, doors, chests, broken and placed blocks, minecarts, arrows that hit, and much more. It is exactly what a sculk sensor feels.
- **Whoever sneaks isn't felt**, and a block of **wool** in between swallows everything.
- A **comparator** beside it tells what it was: 1 for a step, 10 for a door that opens, 12 for a broken block, 13 for a placed one.
- Break it to take it along, and plant it on grass or dirt. **Bone meal** makes one more.
- For a door that opens by itself, lamps that go on where you walk, or an [alarm](Control-Room.md) at the back door. A [Radar](Defence.md#radar) reaches further, but sees only monsters.

## Ideas

- A clock set to 5 seconds before a [steam cannon](Steam.md#steam-cannon) keeps it firing.
- To fill a tank only when it is nearly empty: a [gauge](Gauge.md) with its mark at 25% goes through a NOR to the left of a latch, and one with its mark at 100% to the right. The latch is on from low to full.
- With redstone cables, a gate reaches every floor. With a [radio](Radio.md), gates can be anywhere.
