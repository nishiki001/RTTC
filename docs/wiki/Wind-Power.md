# Wind Power

In clear weather a windmill makes up to **600 Nm**, three times a water wheel, but only in the right place. It also turns
**twice as fast**, at 2 rad/s, so saws and millstones do twice the work. It uses the same shafts as [water power](Water-Power.md), but
[not together with water wheels](Water-Power.md#speed).

## Building one

![A windmill, its power brought down by a gearbox and a column of shafts](images/windmill.png)

1. Craft a windmill from 4 wool, 4 wooden siding (a [saw](Water-Power.md) cuts 2 from a wooden slab) and a wooden shaft ([recipe](Recipes.md#shafts-and-machines)).
2. Place it against the end of a shaft that lies flat. It is one block, but the sails are **9 blocks across**, so the axle must be at
   least 5 blocks above the ground, with nothing in the way all around.
3. Bring the power down with a gearbox and shafts. A column straight behind the axle takes wind: put it more than
   16 blocks back, or go one block sideways with a second gearbox before going down.
4. Right-click the windmill with an empty hand. It shows its power and every part of the formula.

## The formula

> **Power = 600 Nm × height × space × neighbours × weather × gusts**, rounded to 10 Nm

| Part | How it works |
|---|---|
| Height | 1 − ((y − 137) / 90)², where y is the height of the axle, and never below 0. Then × 0.9, except at y = 137 and every 7th level from there (130, 123, 144, ...) |
| Space | (free blocks / 128)². It looks from 3 blocks above, below, left and right of the axle, 16 blocks to the front and 16 to the back. The first solid block or liquid ends each line |
| Neighbours | 1 / (1 + S). Each other windmill closer than 32 blocks adds 1 − distance / 32 to S |
| Weather | 1 when clear, 1.3 in rain, 2 in a thunderstorm |
| Gusts | 0.85 + 0.15 × sin(360° × t / 7000), with the world's age t in ticks. A slow wave between 0.7 and 1, about 6 minutes long |

It looks around every 5 seconds, so changes take a moment.

Some heights with everything else perfect:

| y | 64 | 74 | 88 | 102 | 116 | 130 | **137** | 144 |
|---|---|---|---|---|---|---|---|---|
| Nm | 180 | 310 | 420 | 510 | 570 | 600 | **600** | 600 |

## Storms

One windmill at its best makes up to 780 Nm in rain, and wooden shafts take 800. In a **thunderstorm** it makes up to 1200, and
wood breaks. Use iron shafts, a [sunshine rocket](Weather-Rockets.md), or a clutch that you open when a storm comes. Two of the best windmills far
enough apart are too much for wood even in clear weather.

## Good to know

- Sails must not touch: side by side, the axles must be at least 9 blocks apart. One close behind the other works, but together
  they make hardly more than one. 32 blocks apart, they don't disturb each other.
- It doesn't work in the Nether or the End.
- Gusts matter for your machines: if the power drops below what they need, [everything stops](Water-Power.md#power) until it picks up.
- Windmills on the same shafts add up, like water wheels do.
