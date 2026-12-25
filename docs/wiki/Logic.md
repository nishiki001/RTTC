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
