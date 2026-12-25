# Electricity

A **[Dynamo](#dynamo)** makes it from a turning shaft, **[cables](#cables)** carry it, and machines use it. Power is in watts (W), stored energy in joules (J): 1 W for 1 second is 1 J. If these words are new to you, [chapter 5](Chapter-5-Electricity.md) begins at the beginning.

## Dynamo

![A steam engine with a dynamo, and a small workshop](images/electric.png)

Put it in line with a shaft: the shaft goes in at its front or back and out at the other end, so you can put several behind each other. Cables connect to the other four sides.

| On | Speed | One dynamo makes |
|---|---|---|
| Water wheel (two of them, it needs 400 Nm) | 1 rad/s | 300 W |
| Windmill | 2 rad/s | 600 W |
| Steam engine, beam engine | 4 rad/s | 1200 W |

It needs **400 Nm** and makes 300 W for each rad/s. A steam engine has 2000 Nm, enough for **5 dynamos**. When nothing uses its electricity it turns freely, so the engine burns nothing for it.

### Better dynamos

![Dynamo, Cobalt Dynamo and Neodymium Dynamo](images/dynamos.png)

Stronger magnets take more power from the shaft and waste less of it. All of them make 100 V, and you build each from the one before ([recipes](Recipes.md#electricity)).

| | Needs | Makes for each rad/s | On a steam engine | Of the power it keeps |
|---|---|---|---|---|
| **Dynamo** | 400 Nm | 300 W | 5 of them: 6 kW | 75% |
| **Cobalt Dynamo** | 1000 Nm | 800 W | 2 of them: 6.4 kW | 80% |
| **Neodymium Dynamo** | 2000 Nm | 1700 W | 1 of them: 6.8 kW | 85% |

- **If the shaft has less than a dynamo needs, everything on it stands still**, so check what your water wheels or windmill give before you put a better one there.
- **Cobalt Dust** is in 15 of 100 raw iron or copper ores, **Neodymium Dust** in 25 of 100 raw [uranium](Nuclear.md) ores. Only a [Macerator](#machines) finds it, not a stamp mill. 3 dust and an Iron Ingot make a magnet, and a dynamo takes two.

## Cables

One Copper Plate makes 3 **Copper Cables**. Cables connect to each other and to every electric block next to them.

- **Every block of cable between a dynamo and a machine costs 1%** of the power, so build them close together.
- If there is too little power, every machine gets the same part of what it wants and **works slower**. Nothing stops.
- **A bare cable hurts** whoever touches it while power flows. **Insulated Copper Cable**, with wool and creosote, doesn't.
- Right-click a cable with an empty hand to see how much is made, used and lost.

## Power lines

![A power line: a line transformer at each end, insulators on steel beams in between](images/long_power_line.png)

**4 Power Line Insulators**

| | | |
|---|---|---|
| | Iron Plate | |
| Brick | Brick | Brick |
| Brick | Copper Cable | Brick |

**2 Power Lines**

| | | |
|---|---|---|
| Copper Cable | Copper Cable | Copper Cable |
| Copper Cable | Steel Plate | Copper Cable |
| Copper Cable | Copper Cable | Copper Cable |

**2 Aluminium Lines**

| | | |
|---|---|---|
| | Aluminium Plate | |
| Aluminium Plate | Steel Plate | Aluminium Plate |
| | Aluminium Plate | |

**Wires through the air**, for very long ways, with **10,000 V**. For short ones cables are enough.

1. Build a [Line Transformer](#line-transformer) at each end, and put an insulator on top of it. Cables with 1000 V go to its front or back.
2. In between, put insulators on fences, walls or [steel beams](Factory.md#steel-beam). Click one with a Power Line, then the next one, up to **48 blocks** away. Up to 6 wires fit on each.
3. Give the transformer that **sends** a redstone signal, such as a lever. The one at the other end gets none.

- **Aluminium Lines** are light enough for **128 blocks** at once, over a valley or a bay. They go on the same insulators and lose just as little, and copper and [aluminium](#aluminium) may meet on one insulator.
- 100 blocks of wire lose only **1%**, a cable with 1000 V 10%. The two transformers lose some, too, so with copper coils a line is worth it **from about 100 blocks on**.
- **Insulators don't connect to cables or machines**, only to each other and to line transformers.
- Nothing may be in the way of the wire. It is safe to touch, however much flows through it.
- Break an insulator and its wires drop. If the other end is too far away to be loaded, the wire waits there until you click or break that one.
- Power gets only through those that are loaded, like with everything here. For a line across the world you need a [World Anchor](Gear.md#world-anchor) now and then.

## Accumulator

Keeps up to **500 kJ** of what the dynamos have left over, and gives up to 2000 W when they can't keep up. The front shows how full it is, a comparator reads it, and it stays charged when you break it.
Right-click it to **charge** a [battery, drill, chainsaw or jetpack](Gear.md#battery) in the right slot, with 2000 W, or to empty a battery in the left one. Hoppers and pipes put batteries to empty in at the top
and things to charge at the sides, and take what is done out at the bottom.

A single windmill can fill it at night for a whole workshop in the morning.

## Electricity Meter

![Electricity Meter](images/electricity_meter.png)

| | | |
|---|---|---|
| | Gauge | |
| Insulated Copper Cable | Machine Casing | Insulated Copper Cable |
| | Copper Coil | |

**Counts the power that goes through it**, so friends on one power plant can see who uses how much. Put it between two cables: when you look at its front, the power goes **from the left to the right**, like the arrow.

- It works with 100 V and with 1000 V, whatever the cable at its left has, and lets up to 100 kW through.
- Its screen shows the **kWh** since the last reset, and a graph of the last 5 minutes. 1 kWh is 3600 kJ: 1000 W for an hour, or about 7 full accumulators.
- **Limit**: after 1, 5, 10, 50, 100 or 500 kWh it cuts the power off, until somebody presses **Reset**.
- A [gauge](Gauge.md) on it shows how much of the limit is used. Without a limit its needle goes around once for each kWh. A [display board](Control-Room.md#display-board) shows the number.

There must be no other cable around it. If the same cable is on both sides, it lets nothing through and says so. The same if the cable behind it has 1000 V and the one before it only 100 V.

## Lava Generator

| | | |
|---|---|---|
| Steel Plate | Glass | Steel Plate |
| Copper Coil | Glass Tank | Copper Coil |
| Steel Plate | Machine Casing | Steel Plate |

**1 kW with 100 V out of lava**, almost as much as a dynamo at full speed. A bucket lasts 100 seconds, 8 fit in. Right-click it with a bucket, or connect a [fluid pipe](Pipes.md): a pump in the Nether and an [ender tank](Crates.md#ender-tank) keep it going for a very long time. It rests while nobody needs power.

## Thermopile

| | | |
|---|---|---|
| Copper Plate | Iron Plate | Copper Plate |
| Iron Plate | Copper Coil | Iron Plate |
| Copper Plate | Iron Plate | Copper Plate |

![Thermopiles between lava and packed ice](images/thermopile.png)

**A little power for ever, out of something hot on one side and something cold on the opposite side.** It uses neither up, and makes 100 V.

| Hot | | Cold | |
|---|---|---|---|
| Lava, [Smoker Vent](Deep-Sea.md) | 4 | Blue Ice | 4 |
| [Steam Vent](Steam.md#hot-springs), Soul Fire, Soul Campfire | 3 | Packed Ice | 3 |
| Magma Block, Fire, Campfire | 2 | Ice, Snow Block, Powder Snow | 2 |
| | | Water | 1 |

**8 W × hot × cold.** Lava and water make 32 W, lava and packed ice 96 W, lava and blue ice 128 W.

- **All three pairs of sides count:** left and right, front and back, top and bottom. Only one of them has to stay free for the cable, so 256 W is the most that you get out of one.
- **A block of lava or ice serves every thermopile that touches it.** So build a pattern: ice, thermopile, lava, thermopile, ice.
- Only a **source** counts of lava or water, and a campfire must burn.
- Plain ice **melts** beside lava. Packed ice doesn't.
- Two of them keep a few [lamps](#machines) burning day and night, where the sun doesn't reach: in the Nether, in a cave, under the sea.

## Machines

All of them only use power while they work. Right-click for the screen; the gauge at the left shows how much of the power they want arrives. Hoppers, pipes and [actuators](Pipes.md) can fill and empty
them from every side.

| Machine | Power | Time | What it does |
|---|---|---|---|
| **Macerator** | 600 W | 10 s | **1 raw ore → 2 crushed ores**, and now and then some [cobalt or neodymium](#better-dynamos) in the slot at the right: empty that too, or it stops when something else belongs there. Also does everything a [millstone](Water-Power.md) does |
| **Electric Furnace** | 600 W | 5 s | Smelts everything a furnace does, twice as fast and without fuel. **It also smelts iron ore**, raw or crushed |
| **Electrolyzer** | 2 kW | 10 s | Gets [sodium and lithium](Lightning.md#battery-cells) out of [brine](Lightning.md#evaporator) and clay (or lithium out of [Mars Potatoes](Farming.md#odd-crops)), [titanium](Titanium.md) out of Lunar Solution, and makes oxygen or [deuterium](Fusion.md#what-it-needs) from water (by bucket or pipe), or oxygen from Moon Dust |
| **Plate Press** | 1200 W | 4 s | **1 ingot → 1 plate**: iron, copper, bronze or steel |
| **Recycler** | 200 W | 3 s | **8 of anything → 1 scrap**, see [below](#recycler-and-scrap-boxes) |
| **Electric Lamp** | 40 W | | Light level 15. A redstone signal turns it off |
| **Electric Motor** | up to 5 kW | | Turns a shaft at its front with **1000 Nm at 4 rad/s**, half as much as a steam engine. With less to do it uses less |

**Power Switch:** a piece of cable that you cut and connect again with a right-click. A redstone signal cuts it, too.

### Filler

![A filler fills up a hole](images/filler.png)

**Changes a whole piece of land**, block by block. Put **three Landmarks in an L** on the ground, up to 34 blocks apart, and the Filler right beside the middle one. A yellow box shows where it is going to work. Choose with the **button on its screen**:

| Mode | What it does | How high without a fourth landmark |
|---|---|---|
| Flatten | Digs away what is above the ground, then fills the holes, up to 8 deep. Caves stay. | 16 |
| Clear | Digs everything away | 16 |
| Fill | Fills everything, also water | 1 |
| Walls | Builds walls along the edge | 4 |

- A **fourth Landmark above the middle one**, on a block that floats there, says how high it goes: up to right below it.
- It takes blocks from **chests next to it**, always the first ones it finds, but only whole ones, no stairs or machines. What it digs comes out at its front. With a chest there it uses its own dirt for the holes.
- Every block takes 0.5 kJ. With its full 4 kW it does **8 blocks a second**. 100 V.
- It stops with a redstone signal, waits while its chunks aren't loaded or somebody stands in the way, and leaves chests and machines alone. Right-click it to see what it is doing.

### Blueprint and Builder

**Copies a building.** What you have built once, you can have again, here or somewhere else.

1. Put **three Landmarks in an L** around the building, on the ground, up to 34 blocks apart.
2. Stand in front of the building, look at it, and use a **Blueprint** on the middle Landmark. It copies what is between them, up to 16 high. A fourth Landmark above the middle one sets another height.
3. Put down a **Builder** and right-click it with the Blueprint. A **yellow box behind the machine** shows where the building goes: its front edge touches the Builder, its lowest layer is as high as the Builder.
4. Put chests with the blocks next to the Builder. The Blueprint lists what you need. Later it can also stand in front of an Export Port of a [Quantum Storage Device](Crates.md#quantum-storage-device), take everything from there and even have it made.

![A Builder puts up a fusion reactor](images/builder_multiblock.png)

**Large machines without counting blocks:** use a Blueprint on the **main block** of any large machine, for example a [Lightning Tower](Lightning.md) or a [Reactor](Nuclear.md). It draws the whole machine, even if nothing else stands there yet, and lists every block that it takes. Use it on the same block again for the **next size**. The Builder puts up walls everywhere: swap some for hatches afterwards.

- Every block costs what it costs you, and 0.5 kJ. With its full 4 kW the Builder does **8 blocks a second**. 100 V.
- If something is missing, it builds the rest first, and then waits. Right-click it to see what it needs.
- What is already there **stays**. Clear the ground with a [Filler](#filler) first.
- What is inside of chests and machines isn't copied. Neither are water, vines, plants in pots and paintings. Crops begin as seeds.
- A redstone signal stops it. Right-click to see what it still needs, and to take the Blueprint out.
- **Copies for friends:** craft a written Blueprint together with blank ones. You keep the original.

### Recycler and Scrap Boxes

**Finally a use for all that cobblestone.** The Recycler grinds everything, even other machines, but always 8 of the same item for 1 **Scrap**. Of tools and other things that don't stack, one is enough.
It refuses crates and backpacks that aren't empty.

9 Scrap make a **Scrap Box**. **Right-click** to open it: mostly sticks, dirt and rotten flesh, but also ores, gunpowder or a cake, and with much luck a diamond. A dispenser opens boxes, too.

### Charging Pad

**Stand on it, and everything with a battery fills up**, whether you carry or wear it: drill, chainsaw, laser, magnet, jetpack, batteries. It keeps up to 200 kJ, which it takes from the cables with 10 kW and gives away
twice as fast. 100 V. Put it in front of your door.

### Solar Panel

![Solar panels, moon panels, a lightning rod and a weather station](images/sky.png)

Makes up to **200 W** out of nothing but sunlight, so about 10 of them for a small workshop. It is weaker in the morning, in the evening and in the rain, and makes nothing at night, so add an [accumulator](#accumulator). It must see the sky.

**Cables don't connect to it.** Panels that touch each other are one field, and it needs an [inverter](#inverter).

### Inverter

![A field of solar and moon panels with two inverters, and a cable at the copper contact](images/inverter.png)

Goes **between solar panels and cables**. Put it beside or under any panel of a field, and it collects what the whole field makes. The cable goes to the side with the **copper contact**, which faces you when you put it down, and gets **100 V**; a [wrench](Gear.md#wrench) turns it. One lets 10 kW through, as much as 50 solar panels make; two at
one field share it. A field can have up to 512 panels, solar and [moon panels](#moon-panel) mixed. A right-click says how much it gets and from how many panels.

### Moon Panel

1 Solar Panel and 4 [Moon Rocks](Moon.md#what-it-brings) make 1. It works at night: up to **400 W** under a full moon, less each night after that, and still 160 W at new moon. By day it makes nothing, so put it next to your solar panels: they are one field then, with the same inverter.

### Robot Arm

![Three arms load a conveyor belt](images/robot_arm.png)

| | | |
|---|---|---|
| Iron Plate | Iron Plate | Copper Winding |
| Iron Plate | | Circuit |
| Machine Casing | Copper Winding | |

**It takes a stack behind it, swings round and puts it down in front.** Like a conveyor belt, it works the way you look when you place it. No pipes needed.

- On each side it uses the **first chest, machine or [conveyor belt](Conveyor-Belts.md) within 3 blocks**, at its own height. It reaches over whatever else is between.
- It only takes **what there is room for**. So nothing piles up in a machine, and it waits for a gap on a belt.
- Its screen has five places for **pictures** of what it should take. Click them with an item in hand, and you keep the item. Without any, it takes everything. Several arms with different pictures along one belt sort what comes by.
- Up to a stack every 2 seconds. It needs 100 V, and 200 W only while it moves. A redstone signal stops it.
- Cables don't go through it: lead them past it with a branch to each arm.

### Item Collector

| | | |
|---|---|---|
| | Hopper | |
| Copper Winding | Machine Casing | Copper Winding |
| | Circuit | |

Once a second it puts **everything that lies within 6 blocks** (3 up and down) into the chests and pipes that touch it. For farms, [monster machines](Defence.md#monster-machine) and quarries that throw things on the ground. It needs 100 V, and only 50 J for each stack. A redstone signal stops it. It also takes things off [conveyor belts](Conveyor-Belts.md), so keep it away from those.

### Freezer

| | | |
|---|---|---|
| Copper Winding | Circuit | Copper Winding |
| Iron Plate | Machine Casing | Iron Plate |

Makes **Ice** out of a bucket of water and **Obsidian** out of a bucket of lava, one in 5 seconds. Out of the air of an Air Compressor it makes [liquid nitrogen](Lightning.md#superconducting-cable). It needs 100 V and 800 W. Fill it with buckets or a [fluid pipe](Pipes.md#fluid-pipes); what it makes comes out at the front, into a chest or a pipe if there is one. It keeps going with one kind at a time: the tank has to be empty before the other goes in.

### Melter

![A Melter fills a tank with lava](images/melter.png)

| | | |
|---|---|---|
| Copper Winding | Circuit | Copper Winding |
| Steel Plate | Machine Casing | Steel Plate |
| Steel Plate | Magma Block | Steel Plate |

**The opposite of the Freezer.** Put something solid in, by hand, hopper or pipe, and the liquid flows into [pipes](Pipes.md#fluid-pipes) and [tanks](Tanks.md) on any side. Or take it out with a bucket. It needs **4 kW** at 100 V.

| In | Out | Time |
|---|---|---|
| Ice | 1 bucket of water | 2 s |
| Packed Ice | 9 buckets of water | 18 s |
| Snow Block | half a bucket of water | 1 s |
| Stone, Cobblestone, Netherrack, Obsidian, Moon Rock | 1 bucket of lava | 50 s |

- **Water on the Moon and Mars** by pipe: ice from the lava tubes, the pole or an [Asteroid Catcher](Asteroid-Belt.md).
- **Lava without the Nether:** out of the cobblestone that a quarry brings anyway, for the jacket of a [Geothermal Well](Nuclear.md#geothermal-well) or for [thermopiles](#thermopile).
- A bucket of lava costs **200 kJ**, twice what a [Lava Generator](#lava-generator) makes of it. So that isn't a way to get power.

## 1000 volts

![Large boiler, beam engine, alternator, transformer, and machines for 100 V behind it](images/chain.png)

Everything so far runs on 100 V. With 1000 V, cables lose **only 0.1%** for each block instead of 1%, so power can come from far away. But **machines for 100 V blow up** when they are on the same cable: only the
casing is left. A bare cable with 1000 V hurts six times as much, too.

### Alternator

![Alternator](images/structures/alternator.png)

Turns the 16000 Nm of a whole [beam engine](Steam.md#beam-engine) or [diesel engine](Oil.md#diesel-engine) into **48 kW** with 1000 V, as much as 40 dynamos. The steel shaft goes in at the front of the controller, and the cable connects to the Power Terminal at
the back. It takes 10 Machine Casings, 5 Copper Windings, 1 Block of Steel and 1 Power Terminal:

| Layer | Back | Middle | Front |
|---|---|---|---|
| Bottom | Casing, **Terminal**, Casing | Winding, Block of Steel, Winding | Casing, **Alternator**, Casing |
| Top | 3 Casings | 3 Windings | 3 Casings |

**With less than 16000 Nm it makes less**, instead of stopping like other machines. So a [wind turbine](Wind-Power.md#wind-turbine) or a [water turbine](#water-turbine) can turn it, too. What else is on the shaft comes first, and the alternator gets the rest.

**Better coils** make more out of the same shaft. They go in the places of the Copper Windings, and each one counts for itself, so you can replace them one by one:

| All five | Makes | Of the power it keeps |
|---|---|---|
| **Copper Winding** | 48 kW | 75% |
| **Gold Winding** | 54.4 kW | 85% |
| **Superconducting Winding** | 62.7 kW | 98%, the bearings lose the rest |

You make each from the one before: gold with 4 Gold Ingots, the superconducting one with a [Moon Crystal](Moon.md#what-it-brings), [Neodymium Dust](#better-dynamos) and 2 Copper Coils ([recipes](Recipes.md#electricity)).

### Transformer

The front, with the yellow stripes, is for 1000 V, all other sides are for 100 V. It makes 100 V out of 1000 V, up to 10 kW. **With a redstone signal** it does the opposite and makes 1000 V, so you can also send the
power of some dynamos a long way without an alternator.

### Line Transformer

![Line Transformer](images/structures/line_transformer.png)

The end of a [power line](#power-lines): **10,000 V** at the top, where an insulator stands, and 1000 V at the front and back, where the cables go. It lets **200 kW** through, more than a [steam turbine](Nuclear.md#steam-turbine) makes. Without a signal it
takes power from the line, **with a redstone signal** it sends power into it.

A core of 5 Blocks of Iron holds **three coils**, the same as in an [alternator](#alternator), and they decide how much gets lost. Each one counts for itself.

| All three | Loses | A line with two of these |
|---|---|---|
| **Copper Winding** | 5% | 10% |
| **Gold Winding** | 3% | 6% |
| **Superconducting Winding** | 0.5% | 1% |

**Megawatts across the land:** with **three Superconducting Windings** at both ends, a cold [superconducting cable](Lightning.md#superconducting-cable) can go to the front or back, and **2 MW** get through instead of 200 kW. So one [fusion reactor](Fusion.md) can feed the [battery banks](Lightning.md#battery-bank) of a whole neighbourhood. Common cables still carry 200 kW from it.

![The end that sends, with a lever, and an insulator on top](images/line_transformer.png)

### Tesla Coil

![Tesla Coil](images/structures/tesla_coil.png)

**Strikes monsters with lightning**: up to 3 of them every second, within 10 blocks, if it can see them. Each strike does 5 hearts of damage and takes 5 kJ. It needs 1000 V, and nothing while there are no monsters. A
redstone signal turns it off. On top of the Tesla Coil go 2 Copper Windings and a Block of Copper.

### Quarry

![A quarry at work](images/quarry.png)

**Digs everything away, down to bedrock**, and puts it out at its front: into a chest, a pipe or a conveyor belt. Yellow and black beams show what it will dig, and the space between them is cleared as well.

- Without anything else it digs the **9×9 blocks** behind it.
- For another size, put **three Landmarks in an L**, up to 34 blocks apart, and the Quarry right beside the middle one, facing away from the L. It digs what is between them, up to 33×33 blocks. Right-click it before it
  begins if you put down the landmarks later.
- Every block takes 2 kJ. With its full 16 kW it digs **8 blocks a second**, with less power it is slower. It needs 1000 V.
- It leaves chests and other blocks with something inside alone, and water and lava stay. It gets what a diamond pickaxe gets.
- It only digs while its chunks are loaded.
- Much later a [Core Laser](Core-Laser.md) finds ore without a hole like this.

### Landmark

A Torch and a Lapis Lazuli. Three of them in an L tell a [Quarry](#quarry), a [Filler](#filler) or a [Blueprint](#blueprint-and-builder) where to work.

### Teleporter

**Stand on it, and after a moment you are at the other one.** Link two of them with a **Linking Tool**: right-click the first, then the second. They always lead to each other, also in another dimension.

- A jump takes **50 kJ, and 5 kJ more for every 100 blocks**, but never more than 500 kJ. To another dimension it is always 500 kJ. Only the one you leave from pays.
- It takes 1000 V and charges with up to 50 kW, so the longest jump needs 10 seconds. It is lit when it has enough. Right-click it to see where it leads.
- Every player, animal and item on it goes along for the same price. With a redstone signal it also sends animals and items without you.
- Much later a [Warp Gate](Warp-Gate.md) takes you with your car, and without a countdown.
- Get off your horse or out of the boat first. Step off before you want to go back. The other one needs two free blocks above it.

### Relay

| | | |
|---|---|---|
| | Ender Pearl | |
| Circuit | Machine Casing | Circuit |
| | Ender Pearl | |

![A hopper fills a chest through one relay, a battery feeds a melter through the other](images/relay.png)

Makes 2. **A machine's six sides once more, up to 16 blocks away.** For when a machine has no side left, or no room for pipes around it. Right-click the relay with a [Linking Tool](#teleporter), then the machine, chest or tank.

- What you connect to a side of the relay is connected to the **same side** of the machine: what goes into its top goes in at the top. Pipes, cables, belts and hoppers don't notice the difference.
- **Generators and batteries** work through it too, so a cable can begin at a relay.
- One machine can have several relays. A relay doesn't lead to another relay.
- It takes no power. Right-click it with an empty hand, and sparks show the way to its machine.
- It doesn't carry shafts, and a machine that pushes out its work only does so at its own front.

### Force Field Projector

**Keeps monsters out of everything within 16 blocks**, in a ball around it. Those that are inside get thrown out, and a shock every second until they are. No new ones appear, and what monsters shoot in soon vanishes.

- **Explosions outside don't break blocks inside.** Against one inside, a creeper at your feet or your own reactor, it doesn't help.
- It takes **40 kW with 1000 V** all the time. A redstone signal turns it off.
- Monsters with a name tag may stay, and bosses don't care, unless there is [helium](#a-cage) in it. Zombie villagers are monsters too: name one that you want to cure.

#### A Cage

![A cage of force with zombies in it](images/force_cage.png)

**Turn it around on its screen, and it keeps monsters in.** The lines become red. Whoever comes to the edge is pushed back, and what they shoot vanishes there. You walk in and out as you like.

- Monsters may appear inside, and a creeper that blows up breaks nothing outside. So it is an **arena without walls**, or a safe place for a spawner.
- **Helium** makes it strong enough for **the Wither**, in both directions. Lead it in through a [pipe](Pipes.md#fluid-pipes) from the [fusion reactor](Fusion.md). It takes 10 mB a second, and only while a boss is near, so 8 buckets last for 13 minutes of fighting.
- With helium, the Wither **breaks no blocks** inside the field, neither when it appears nor with its skulls. The nether star is yours, and your base still stands.
- Only the Ender Dragon goes where it likes.

## Water Turbine

![A dam with its wheel](images/dam.png)

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Water Wheel | Machine Casing | Water Wheel |
| Steel Plate | Steel Shaft | Steel Plate |

**Build a dam, and the lake turns a steel wheel, 9 blocks across, forever and without fuel.** Its shaft gives up to **16000 Nm at 2 rad/s**, just what one [alternator](#alternator) takes: up to 24 kW with copper coils, 31 kW with the best ones.

![Water Turbine](images/structures/water_turbine.png)

It takes 22 Machine Casings, 46 Stone Bricks and 3 Iron Bars. The Water Turbine itself is the **bearing** at the end of the axle: the shaft comes out of its front, the wheel is behind it, and the dam may be on its left or its right.

- **Two piers of stone bricks**, 5 high, carry the axle. The wheel itself appears when everything is there.
- The **flume** on the top is made of casings and begins with the three **Iron Bars**, 11 blocks above the ground. They must touch the water, so leave a hole in the dam there.
- The place of the wheel and of the falling water must be free. A pool below it is fine, if it isn't higher than the feet of the piers.
- Take a **steel** shaft: bronze breaks at 8000 Nm. Lead it to the front of an alternator.

**Every block of still water counts by how high it is above the feet of the piers**, up to 20 blocks high. The highest 1024 blocks count. The water isn't used up.

| Lake | How high the water stands | Makes about | With copper coils |
|---|---|---|---|
| 10 x 10 | 11 blocks | 5100 Nm | 7.6 kW |
| 20 x 20 | 11 blocks | 8100 Nm | 12 kW |
| 32 x 32 | 20 blocks | 16000 Nm | 24 kW |

- Each block of water works for **one turbine only**. Two of them need a lake twice as large to make twice as much.
- It looks at the lake every 10 seconds. Right-click the bearing to see what it makes.
- It turns as fast as a [wind turbine](Wind-Power.md#wind-turbine), so they can share a shaft, as long as it isn't more than 20000 Nm together.
- A [Flood Gate](Steam.md#flood-gate) fills a lake for you.

## Arc Furnace

**A hundred electric furnaces in one.** Lightning jumps from three electrodes of coal into an open bowl of molten metal.

![Arcs over the melt](images/arc_furnace.png)

It is 7 blocks wide, 7 deep and 7 high:

![Arc Furnace](images/structures/arc_furnace.png)

- **Fire Bricks** for the bowl, with windows of **Glass** or Reinforced Glass, **Machine Casings** for the edges and the frame above it, and three electrodes of **Block of Coal**, each 2 blocks long. On top of each sit a **Block of Steel** and a **Winding**.
- It smelts what an [Electric Furnace](#machines) smelts, **a whole stack at a time**, and each item takes the same 3 kJ. With **60 kW**, the most that it takes, a stack is done in **3.2 seconds**. With less power it only takes longer.
- Power and items go into the edge of its floor: a [Bank Terminal](Lightning.md#bank-terminal) and as many **Item Hatches** as you like. A hatch takes things in and hands out what is done.
- It has 4 slots for what goes in and works on one after the other. If there is no room for what one of them makes, it goes on with the next.
- **Don't climb into it.** While it works it burns everybody who stands in the bowl.

## Electrolysis Hall

**Twenty electrolyzers in one**, with a bath behind glass. While it works its electrodes glow, and bubbles rise along them.

![The bath with its electrodes of gold and steel](images/electrolysis_hall.png)

It is 7 blocks wide, 5 deep and 5 high:

![Electrolysis Hall](images/structures/electrolysis_hall.png)

- **Machine Casings** for the edges and the roof, **Smooth Stone** under the bath, **Glass** or Reinforced Glass for the walls, and four electrodes that hang into the bath: two of **Block of Gold** on the left and two of **Block of Steel** on the right, each 2 blocks long.
- It splits the same things as an [Electrolyzer](#machines), and each round takes the same 20 kJ. With **40 kW**, the most that it takes, that makes **2 rounds a second**.
- **Water gives both gases at once**, so there is no button. Seen from the front, **oxygen** comes out at the **left** side of the roof and **deuterium** at the **right**. Put a **Fluid Hatch** there in place of a casing. A gas that nobody takes escapes, and it only stops when both are full.
- Everything else goes into the edge of its floor: a [Bank Terminal](Lightning.md#bank-terminal) for power, a **Fluid Hatch** for what it splits, and an **Item Hatch** for clay and Moon Dust. The Item Hatch also hands out what it makes.
- What lies in its slot goes first, then the bath.

## Leaching Plant

**Three ingots from every ore.** A basin of acid with a rake that turns in it. A macerator makes two crushed ores from a raw one, this makes **three**.

![The rake turns in the acid](images/leaching_plant.png)

It is round, 7 blocks wide and 3 high:

![Leaching Plant](images/structures/leaching_plant.png)

- **Machine Casings** for the lower edge, the rim and the pillar in the middle, **Smooth Stone** for the floor and **Glass** or Reinforced Glass between.
- It needs **raw ore, water and [sulphur](#sulphur)**. One sulphur and one bucket of water become acid by themselves, enough for **4 ores**. So a stack of ore takes 16 sulphur.
- With **20 kW** it does **one ore a second**.
- It takes iron, copper, gold, tin, uranium and niobium. Smelt what comes out, as usual.
- **It never finds cobalt or neodymium**: the acid eats them up. For those you still need a [Macerator](#machines).
- In the lower edge: a [Bank Terminal](Lightning.md#bank-terminal) for power, a **Fluid Hatch** for the water, and an **Item Hatch** for ore and sulphur, which also hands out what it makes.

The controller:

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Macerator | Machine Casing | Macerator |
| Steel Plate | Circuit | Steel Plate |

### Sulphur

![Sulphur ore in the Nether](images/sulphur.png)

You get it early from the slopes of a **[volcano](Volcano.md)**. **Sulphur Ore** is in the **Nether**, below height 56 and mostly around the lava. Any pickaxe will do. Each gives 2 or 3 Sulphur, and more with Fortune.

A Sulphur, a [Saltpetre](Bees.md) and a coal or charcoal make **4 Gunpowder**.

### Aluminium

![Bauxite in a desert](images/bauxite.png)

**Bauxite** is red earth with pale grains. It lies in big lumps in hot lands: deserts, jungles and savannas, between height 50 and 95. Many of them show as red patches in the sand, in the grass or on a cliff. You need any pickaxe.

An [Electrolyzer](#machines) or an [Electrolysis Hall](#electrolysis-hall) turns a Bauxite into an **Aluminium Ingot**. That takes 20 kJ, seven times as much as an [Electric Furnace](#machines) needs for an iron ingot. Ingots become plates and blocks as usual.

It is light, so it makes [power lines](#power-lines) that hang over **128 blocks** instead of 48.

## Crystal Vat

![A crystal grows in the brine](images/crystal_vat.png)

**Plant a crystal and wait.** Put in one piece as a seed, and a crystal grows on it until it fills the whole vat. The seed stays for the next one.

![Crystal Vat](images/structures/crystal_vat.png)

| Seed | A whole crystal | With 50 kW |
|---|---|---|
| Nether Quartz | 128 | 11 minutes |
| Amethyst Shard | 64 | 11 minutes |
| Moon Crystal | 12 | 43 minutes |

- A whole crystal takes **32 [Moon Rocks](Moon.md#what-it-brings)** and **4 buckets of [brine](Lightning.md#evaporator)**.
- **The larger it is, the faster it gets larger.** Halfway it is worth a quarter. The button on its screen cuts it at any time and says what you get, but patience pays. A whole one is cut by itself.
- With less than **50 kW** it only takes longer. When something runs out it waits, and nothing is lost.
- It is 5 x 5 blocks and 6 high: a floor of Smooth Stone in an edge of **Machine Casings**, 4 layers of **Glass** or Reinforced Glass between posts of casings, and a rim of casings. It is open at the top.
- In the lower edge: a [Bank Terminal](Lightning.md#bank-terminal) for power, a **Fluid Hatch** for the brine, and an **Item Hatch** for the seed and the Moon Rock, which also hands out the crystals.
- Diamonds and emeralds don't grow in it.

The controller:

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Moon Crystal | Machine Casing | Moon Crystal |
| Steel Plate | Circuit | Steel Plate |

## Matter Fabricator

**Makes something out of nothing.** Put one thing in, and it makes copies of it for as long as it has power. The original stays.

![A diamond between two jets of plasma, with its copy beside it](images/matter_fabricator.png)

It is a chamber of 5 x 5 x 5 blocks:

![Matter Fabricator](images/structures/matter_fabricator.png)

- **Machine Casings** for the edges, **Glass** or Reinforced Glass for the walls, **Reactor Casings** in floor and roof with a **Copper Winding** in the middle of both.
- Power comes in at a [Bank Terminal](Lightning.md#bank-terminal) in place of a casing in the edge of its floor. An **Item Hatch** there hands the copies to a pipe or chest.
- **Every round costs 4 MJ**, and more power makes it faster: 50 seconds with the 80 kW of a [steam turbine](Nuclear.md#steam-turbine), 4 seconds with **1 MW**, the most that it takes. Ordinary cables carry up to 200 kW to each terminal, superconducting cable all of it.
- One round gives:

| Copies | How many |
|---|---|
| Diamond, Emerald | 1 |
| Ender Pearl | 2 |
| Raw Gold | 4 |
| Raw Iron, Slime Ball, Obsidian, Amethyst Shard, Prismarine Crystals | 8 |
| Raw Copper, Raw Tin | 12 |
| Redstone, Lapis Lazuli, Nether Quartz, Glowstone Dust | 16 |
| Clay Ball | 32 |

It can't copy anything that burns, uranium or netherite.

## Building it

Electric machines are built into a **Machine Casing** of 4 steel plates and 4 iron plates, so you need [steel](Coke-and-Steel.md) first. Most also need **Copper Coils** and a **Circuit**.
All recipes are on the [Recipes](Recipes.md#electricity) page.
