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
| Neighbours | 1 / (1 + S). Each other windmill or [wind turbine](#wind-turbine) closer than 32 blocks adds 1 − distance / 32 to S |
| Weather | 1 when clear, 1.3 in rain, 2 in a thunderstorm |
| Gusts | 0.85 + 0.15 × sin(360° × t / 7000), with the world's age t in ticks. A slow wave between 0.7 and 1, about 6 minutes long. **Always 1 on windswept hills** |

It looks around every 5 seconds, so changes take a moment.

So **windswept hills** are the best place: the ground is high already, and the wind never gets weaker. What needs all the power of a windmill doesn't stop there every few minutes.

Some heights with everything else perfect:

| y | 64 | 74 | 88 | 102 | 116 | 130 | **137** | 144 |
|---|---|---|---|---|---|---|---|---|
| Nm | 180 | 310 | 420 | 510 | 570 | 600 | **600** | 600 |

## Wind Turbine

![Wind Turbine](images/structures/wind_turbine.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Windmill | Machine Casing | Windmill |
| Steel Plate | Steel Shaft | Steel Plate |

**A windmill for a whole factory: up to 10000 Nm at 2 rad/s.** The mast is **12, 18 or 24 blocks** of white concrete on a foot of 8 machine casings, with one more casing on the top. The blades come by themselves when it is whole, 13 blocks across, right above the front block. The shaft comes out of the front block, too.

An [alternator](Electricity.md#alternator) makes **15 kW** of that with copper coils, and 19.6 kW with the best ones. Use steel shafts: bronze breaks at 8000 Nm.

![Wind turbines on a hill](images/wind_turbines.png)

It uses [the formula above](#the-formula) with 10000 Nm instead of 600, and these differences:

- What counts is the height of the **blades**, 13, 19 or 25 blocks above the front block. On flat land at y = 64 with the highest mast that is 4500 to 6400 Nm, depending on the gusts, and on a mountain more.
- It looks for free air 5 blocks left, right and above its middle. The mast doesn't disturb it.
- In a **thunderstorm it brakes** and makes nothing. Nothing breaks.
- Windmills and wind turbines take each other's wind, so keep them 32 blocks apart. They can share a shaft, because they turn at the same speed.

Gusts come and go. The alternator doesn't mind and makes less for a while, but other machines on the shaft stop if they get too little. Right-click the front block to see every part of the formula.

## Kite

![A kite beside a windmill](images/kite.png)

| | | |
|---|---|---|
| | Paper | |
| Paper | Stick | Paper |
| | String | |

**Look for a place before you build.** A kite tells you how high it is, and what a windmill up there would make at most, in clear weather and with nothing around it. Right-click to fly it, and again to take it in.

- It begins with 8 blocks of string. **Sneak and right-click** for 8 more, up to 32, and then it starts again with 8. So you see from the ground what a tower would be worth.
- It comes down when you put it away. It can't get lost.
- **Dye** it in the crafting grid.
- In a **thunderstorm** lightning finds it about once a minute. That hurts a lot, but it puts 50 kJ into the [batteries and tools](Gear.md#battery) you carry.

## Balsa Glider

![A glider on its way](images/balsa_glider.png)

| | | |
|---|---|---|
| Oak Slab | Stick | Oak Slab |
| | Paper | |

A toy that really flies, out of any wooden slabs. **Hold right-click and let go** to throw it: the longer you hold, the harder.

- A soft throw, straight ahead, glides evenly: 8 blocks forward for each block down. So a tower or a hill makes long flights.
- A harder one bobs up and down, and with all your strength it turns a **loop**.
- When it is down, it tells you how far it came, and it **remembers its best flight**. Walk over it to pick it up, or right-click it if it hangs in a tree.
- **Dye** it in the crafting grid. On the Moon it falls like a stone, because there is no air.

## Storms

One windmill at its best makes up to 780 Nm in rain, and wooden shafts take 800. In a **thunderstorm** it makes up to 1200, and
wood breaks. Use iron shafts, a [sunshine rocket](Weather-Rockets.md), or a [clutch](Water-Power.md#parts) that you open when a storm comes. A [weather station](Weather-Rockets.md#weather-station) beside the clutch does that by itself, but in rain, too. Two of the best windmills far
enough apart are too much for wood even in clear weather.

## Good to know

- Sails must not touch: side by side, the axles must be at least 9 blocks apart. One close behind the other works, but together
  they make hardly more than one. 32 blocks apart, they don't disturb each other.
- It doesn't work in the Nether or the End.
- Gusts matter for your machines: if the power drops below what they need, [everything stops](Water-Power.md#power) until it picks up.
- Windmills on the same shafts add up, like water wheels do.
