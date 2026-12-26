# 3. Steam

**The goal: power wherever you want it**, in any weather, and pipes that do the carrying for you.

<!-- goals: boiler steam_engine actuator pipes pump trip_hammer drill -->

## The idea: fire, water, steam

A **boiler** burns coal and turns water into **steam**. Steam does two things: it turns a **steam engine**, which drives shafts like a windmill does, only more than three times as strong and twice as fast. And it heats: the steam bloomery and the steam crucible use it directly, without any shaft.

![The left engine sits on the boiler and turns a saw, and the actuator that pumps steam to the other engine](images/steam.png)

| Source | Nm | rad/s | Runs on |
|---|---|---|---|
| Water wheel | 200 | 1 | flowing water |
| Windmill | up to 600 | 2 | a good place |
| **[Steam engine](Steam.md#steam-engine)** | 2000 | 4 | half a small boiler |
| [Beam engine](Steam.md#beam-engine) (next chapter) | 16000 | 4 | a large boiler |

## 1. Boiler and engine

1. Make a **boiler** and a **steam engine**. Together they take 12 bronze plates, so 24 bronze, and you need **bronze shafts** (3 bronze make 4).
2. Put the engine's back against the boiler, and a shaft into its front.
3. Fill in a bucket of water and some coal. After less than a minute it turns.

One boiler feeds **two** engines or other steam users. A bucket of water lasts for 2.5 minutes of fire.

**Two engines break iron shafts.** Take bronze ones, and one kind of source on each line: engines, windmills and water wheels don't go together.

## 2. The trip hammer: cheaper plates

![Trip Hammer](images/structures/trip_hammer.png)

Everything from here on is made of plates, so build this first. It makes **2 plates from 3 ingots**; by hand they would take 4. It needs 800 Nm, and only a steam engine is fast enough for it.

## 3. Better bronze, better iron

![Steam Crucible](images/structures/steam_crucible.png)

The [Steam Crucible](Steam.md#steam-crucible) makes **3 bronze** out of the same metal that gave you 2, and needs no bellows. The [Steam Bloomery](Steam.md#steam-bloomery) makes an ingot in 15 seconds and burns half the charcoal. Both take the steam at the hatch in the middle of their back.

## 4. Pipes

There are two families, and they don't connect to each other:

![Behind, pipes for items: stone, bronze, golden, iron, diamond and the wooden Extractor Pipe. In front, pipes for liquids and steam, with the yellow line](images/pipe_kinds.png)

- **Pipes for items** carry them from chest to chest and into machines. You see the items go.
- **Pipes for liquids and steam** have a thin **pale yellow line** of [wax](Bees.md) along their edges. You see through the holes what flows.

![The actuator drives the Extractor Pipe on the chest. A Diamond Pipe sorts what comes](images/item_pipes.png)

**Pipes push, they don't pull.** To take something out of a chest, put an **Extractor Pipe** on it, and a **Mechanical Actuator** at the side of that pipe, with a shaft. The actuator is the engine that pulls. Machines that throw out what they make, like the saw, need none of that: just put a pipe at their front. All about it on the [Pipes](Pipes.md) page.

## 5. Never carry water again

**Fluid pipes are sealed with wax**, so go and look for [bees](Bees.md) first. Wild Nests hang under the leaves of trees. Smoke one with a **Bee Smoker** (copper, coal and a piece of leather) and break it: the bees come along with 2 or 3 combs. A [centrifuge](Bees.md#centrifuge) on a water wheel spins the wax out, enough for 16 pipes. With a **Beehouse** and some flowers you never run out.

A [pump](Steam.md#pump) over a pond fills the boiler through a fluid pipe. It needs 200 Nm, so a water wheel in the same pond will do.

![A water wheel turns the pump, and the pipe brings the water away](images/pump.png)

## 6. A large boiler

![Large Boiler](images/structures/large_boiler.png)

As soon as you have more than two things on steam. It feeds **eight** of them and burns only the coal of three small ones, but it has to heat up for a minute first. Steam goes out through the hatch on top, water comes in at the back. It takes about 47 bronze plates.

## 7. Ores without digging

![Steam Drill](images/structures/drill.png)

The [Steam Drill](Steam.md#steam-drill) goes down to bedrock and takes every ore within 7 blocks. Then you build it up somewhere else.

## Usual mistakes

- **A boiler pushes no steam into pipes.** What touches it takes it by itself; for a pipe you need a Fluid Extractor Pipe with an actuator.
- **The steam runs out**: too many users for one boiler. Right-click it to see.
- **Water and steam in one line**: a tank takes whatever comes first. Use two lines.
- **The Extractor Pipe does nothing**: it needs the actuator with a turning shaft, and a pipe, chest or machine to lead to.

## You are ready for the next chapter when

the trip hammer and the Steam Crucible run, and you have 30 Adobe Bricks blocks to spare.

## On the side

The first [locomotive](Trains.md), a [steam cannon](Steam.md#steam-cannon) that shoots you over the river, a [steam organ](Gear.md#calliope-pipe), [coffee](Farming.md#coffee), and [gauges](Gauge.md) on everything.

Next: **[4. Steel and Rails](Chapter-4-Steel-and-Rails.md)**
