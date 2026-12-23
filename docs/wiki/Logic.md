# Logic Plate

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

## Ideas

- A clock before a [steam cannon](Steam.md#steam-cannon) fires it every 5 seconds.
- To fill a tank only when it is nearly empty: a [gauge](Gauge.md) with its mark at 25% goes through a NOR to the left of a latch, and one with its mark at 100% to the right. The latch is on from low to full.
- With a [radio](Radio.md), gates can be anywhere.
