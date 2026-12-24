# Fusion Reactor

The last power plant you will ever need: **4 MW**, as much as 40 steam turbines, out of water and a little clay. It makes no waste and **can't explode**. But it is hard to light.

![The plasma behind the windows](images/fusion.png)

You need [niobium](Mars.md#niobium) for its coils, so go to **Mars** first.

## Building It

![Fusion Reactor](images/structures/fusion_reactor.png)

**It is huge:** a hollow ring, 21 blocks across and 5 high, with a column of coils in its middle that is 3 x 3 and 7 high:

- 151 **Niobium-Tin Coils**
- 376 **Titanium Shells**
- 136 **Hardened Glass** (or Glass), the windows
- the **Fusion Reactor** in front, which knows when something is missing

A [Builder](Electricity.md#blueprint-and-builder) puts it up from a chest, if you don't want to climb around on it.

The ring begins right behind the Fusion Reactor. In the **lowest layer**, on the outside, any shell can be something else:

- **Bank Terminals**: power goes in and out here. At least one.
- **Fluid Hatches** for deuterium and liquid nitrogen. Each takes both, and gives helium.
- An **Item Hatch** for lithium, if you don't want to put it in by hand.

**Titanium Shell** (makes 16)

| | | |
|---|---|---|
| | Titanium Plate | |
| Titanium Plate | Machine Casing | Titanium Plate |
| | Titanium Plate | |

**Niobium-Tin Coil** (makes 8)

| | | |
|---|---|---|
| | Niobium Plate | |
| Tin Ingot | Copper Winding | Tin Ingot |
| | Niobium Plate | |

**Fusion Reactor**

| | | |
|---|---|---|
| Titanium Shell | Circuit | Titanium Shell |
| Moon Crystal | Niobium-Tin Coil | Moon Crystal |
| Titanium Shell | Circuit | Titanium Shell |

## What It Needs

| | While it burns | Where from |
|---|---|---|
| **Deuterium** | 10 mB a second | An [Electrolyzer](Electricity.md#machines) with water. Press the button on its screen, and it keeps the deuterium instead of the oxygen: **20 mB out of a bucket**. On Mars it is **100 mB**. |
| **Lithium** | 1 a minute | [Clay](Lightning.md#battery-cells) in an electrolyzer. A hopper or pipe has to take it from there to an Item Hatch |
| **Liquid nitrogen** | 20 mB a second, also while it heats up | A [Freezer](Electricity.md#freezer) and an air compressor |

Five electrolyzers keep it going, or a single one on Mars. An [Electrolysis Hall](Electricity.md#electrolysis-hall) makes enough for four reactors. They can hang on one pipe that also brings their water, but give the freezer a pipe of its own, or it fills up with water and makes ice. If nobody needs its power, it only simmers on a tenth of the deuterium and lithium.

## Lighting It

The plasma has to reach **100 million °C**. That takes **8 MJ**, and quickly, because it loses a twentieth of its heat every second.

1. Fill in a bucket of deuterium, 1200 mB of liquid nitrogen and a lithium.
2. Press **Ignite**. Now the terminals take power, for a minute at most.
3. Send it everything you have:
   - from a [battery bank](Lightning.md#battery-bank) with 10 MJ in it, through a cold [superconducting cable](Lightning.md#superconducting-cable). It takes less than a second.
   - or from a strike in a large [lightning tower](Lightning.md), whatever its coils are made of, through the same kind of cable. Press Ignite before the strike.
   - or through **three** terminals on ordinary cables of 1000 V, each with 200 kW. That takes about 25 seconds. With one or two it never gets hot enough.

![The graph on its screen: hot enough above the line](images/fusion_screen.png)

When the pink line crosses the other one, the plasma burns by itself. **The same terminals now give power**, up to 200 kW each into ordinary cables, or 6 MW altogether into superconducting ones. So a battery bank that lights it gets everything back, and more. The reactor holds 20 MJ itself.

A terminal starts with 100 V, like those of a bank. Right-click it for 1000 V before you connect ordinary cables.

## When It Goes Out

It just goes out, and its screen says why: no nitrogen, no deuterium, no lithium, or a broken block. What it has made stays inside. Light it again when you have fixed it.

## Helium

What is left over: 2 mB a second. Pull it out of a fluid hatch with a pump if you want it. If the tank is full, the rest escapes.

## What to Do with 4 MW

A [Core Laser](Core-Laser.md) takes 2 MW and brings up ore forever. A [Matter Fabricator](Electricity.md#matter-fabricator) takes up to 1 MW and copies a diamond every 4 seconds with that. One reactor runs both at once, and the hall that makes its fuel. A [Particle Collider](Particle-Collider.md) takes 2 MW and turns gold into netherite.
