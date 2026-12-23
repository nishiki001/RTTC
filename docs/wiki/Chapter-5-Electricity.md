# 5. Electricity

**The goal: machines anywhere, without a shaft to each of them.** Two ingots out of every ore, tools with batteries, and a quarry.

## The idea: what are all these words?

Think of water in a pipe.

- **Watts (W)** say how much flows. A machine that needs 600 W wants that much, all the time it works.
- **Joules (J)** are an amount, like a bucket. 600 W for 10 seconds are 6000 J, or 6 kJ. **k** means a thousand, **M** a million.
- **Volts (V)** are the pressure. There are only two kinds here: **100 V**, for your workshop, and **1000 V**, for long ways and very big machines.

Only one thing about it is dangerous: **a machine for 100 V on a cable with 1000 V blows up.**

Too little power is never bad. All machines then get the same part of what they want, and work slower.

## How to make it

Electricity always begins with something that you already know:

> something that **turns a shaft** → **dynamo** or **alternator** → cables

| You have | You add | You get |
|---|---|---|
| 2 water wheels | 1 dynamo | 300 W, 100 V |
| Windmill | 1 dynamo | 600 W, 100 V |
| Steam engine | 5 dynamos in a row | 6 kW, 100 V |
| Beam engine, or later a [diesel engine](Oil.md#diesel-engine) | 1 alternator | 48 kW, 1000 V |

**A dynamo and an alternator do the same job.** The [dynamo](Electricity.md#dynamo) is one block and makes 100 V. The [alternator](Electricity.md#alternator) is a big machine, as good as 40 dynamos, and makes 1000 V. It isn't only for the Tesla coil: behind a [transformer](Electricity.md#transformer) it feeds everything you have.

Some sources need no shaft at all: [solar panels](Electricity.md#solar-panel) with an [inverter](Electricity.md#inverter), and the [lava generator](Electricity.md#lava-generator), both with 100 V.

## 1. The first workshop

![Steam engine, dynamo, cables on top, and the machines side by side](images/electric.png)

1. **Machine Casings**: 4 steel plates and 4 iron plates make 2. Every electric machine has one inside.
2. **Copper Cable**, from copper plates: 3 from each. Coils are made of cable and iron, circuits of cable, tin, redstone and a Treated Plank.
3. A **dynamo**, in line with a shaft of your steam engine.
4. An **Electric Furnace**. It smelts everything without fuel, also **iron ore**, so your bloomery can retire.
5. A **Macerator**: 2 crushed ores from every raw ore, and sometimes cobalt for [better dynamos](Electricity.md#better-dynamos).
6. A **Plate Press**: 1 plate from 1 ingot. Never lose metal again.

Those three together want 2.4 kW: two dynamos. Put the machines next to each other and one cable on top of them. **Each block of cable costs 1%**, so don't go far with 100 V.

**Get out of the way of bare cables**, they hurt. With wool and creosote they are insulated.

## 2. Save some for later

An [accumulator](Electricity.md#accumulator) on the same cable keeps 500 kJ of what is left over, and gives it back when it is needed: enough for a Macerator for almost 14 minutes. It also charges [batteries and tools](Gear.md#battery): an electric drill, a chainsaw, a jetpack and a [Volt Suit](Gear.md#volt-suit).

## 3. The big one: 1000 volts

![Alternator](images/structures/alternator.png)

A windmill or two is enough for a workshop. A quarry needs up to 16 kW. This is how it goes together:

![From the left: the large boiler makes steam, the pipe brings it to the beam engine, that turns the alternator, and behind the transformer everything runs on 100 V](images/chain.png)

1. **Large boiler → pipe → beam engine**, from the last chapter.
2. Its **steel shaft** goes into the front of the **alternator**.
3. At the back of the alternator is the **Power Terminal**. The cable there has **1000 V**.
4. Machines for 1000 V go right onto that cable.
5. For all others put a **transformer** between: its striped front to the 1000 V, any other side to the 100 V. One lets 10 kW through; take more of them for more.

**Which machine needs what?**

| 1000 V | 100 V |
|---|---|
| Quarry, Tesla Coil, Teleporter, Force Field Projector, Matter Fabricator, Mission Control | everything else |

## 4. Over long ways

With 1000 V a cable loses only a tenth of what it does with 100 V. If you have no alternator, a [transformer](Electricity.md#transformer) with a redstone signal makes 1000 V out of 100 V, and one without a signal makes 100 V again at the other end.

For really long ways there are [power lines](Electricity.md#power-lines) with **10,000 V**: 100 blocks of wire lose only 1%, and the transformers a little, depending on their coils. So: **a line transformer with a lever at the start, insulators and wires, a line transformer at the end**, and cables with 1000 V before and behind it.

![A power line: a line transformer at each end, insulators on steel beams in between](images/long_power_line.png)

## 5. Dig everything

![A quarry at work. The black and yellow beams show what it is going to dig](images/quarry.png)

The [Quarry](Electricity.md#quarry) digs down to bedrock and brings everything home. The [Filler](Electricity.md#filler) flattens land, and the [Builder](Electricity.md#blueprint-and-builder) copies a house.

## Usual mistakes

- **My machine is gone, only a casing is left**: it was on 1000 V.
- **It works, but slowly**: too little power, or too long a cable. Right-click a cable with an empty hand: it says how much is made, used and lost.
- **The transformer does nothing**: its front with the stripes must touch the 1000 V side.
- **It all stops at night**: solar panels need an accumulator.

## You are ready for the next chapter when

the alternator runs. For the reactor you need about 50 steel plates, for its turbine another 60, 2 diamonds and [uranium](Nuclear.md#uranium).

## On the side

A [Cultivator](Farming.md#cultivator), which does all of the farming. [Oil](Oil.md): a distillation tower, a generator that starts at once, roads and a car. [Defence](Defence.md) against monsters, a [control room](Control-Room.md), and a [teleporter](Electricity.md#teleporter).

Next: **[6. The Atom and the Moon](Chapter-6-Atom-and-Moon.md)**
