# Trains

The best way to move a lot over a long distance. Normal rails, powered rails and minecarts all work as you know them.

## Coupling carts

Right-click a minecart with a **Chain** to couple it to the closest cart (at most 2.5 blocks away). Any cart will do: chest, hopper, furnace, empty ones to sit in.

- A cart can be coupled at both ends, and a train can have up to **10 carts**, the locomotive included.
- **Sneak and right-click** with a chain to take a cart off. You get the chains back.
- The carts follow the first one exactly, around corners, over hills and through switches.

## Handcar

![Two handcars](images/handcar.png)

| | | |
|---|---|---|
| Stick | Lever | Stick |
| Oak Planks | Minecart | Oak Planks |

Any planks will do. **The first train you can have, and it runs on nothing but you.** It seats two.

- **Hold forward to pump** towards where you look, back for the other way. Let go and it rolls on for a while.
- **5 blocks a second alone, and 8 if both of you pump.** It makes you a third as hungry as running.
- Chain a chest cart or two to it, and it takes them along, but slower.
- **Dye** paints it. Sneak to get off, and hit it to pick it up.

## Steam Locomotive

![A train with a tank cart, chests and a seat](images/train.png)

Made of a Boiler, a Steam Engine, a Bronze Plate and a Minecart ([recipe](Recipes.md#gear)). Place it on a rail.

1. Right-click it with **coal** (charcoal and coke work too) and **water buckets**. It holds a stack of coal and 8 buckets.
2. Couple your carts to it. It can also stand in the middle or at the end of the train, and push.
3. **Sneak and right-click** to start it. It goes the way you are looking. Do it again to stop it.

Or get in: **forward** drives the way you look, **back** stops. Get out and it goes on by itself.

- It drives 8 blocks per second, also uphill. A coal lasts for 640 blocks, a bucket of water for 800.
- While it drives, it **keeps the chunks around it loaded**, so the train arrives even when you are far away.
- A **powered rail without power is a stop**: the whole train waits there. Give the rail power and it goes on.
- If a part of the train is in a place that isn't loaded, the rest waits for it.

## Water Tower

![A steam locomotive under the spout of a water tower](images/water_tower.png)

**Fills steam locomotives, and itself.** Its tank is open, and collects 3 buckets of water in every minute of rain. As soon as a train stands with one cart under the spout, all its steam locomotives get as much as they can hold, 2 buckets a second.

![Water Tower](images/structures/water_tower.png)

Four legs of 4 **Oak Logs**, a floor of 20 **Treated Planks** without its corners, and 3 rows of 12 more on its edge. The **Water Tower** itself is in the front of the floor. The rails run 2 blocks in front of it, on the height of the legs' feet.

| | | |
|---|---|---|
| Treated Planks | Iron Plate | Treated Planks |
| Treated Planks | Bucket | Iron Plate |
| Treated Planks | Iron Plate | Treated Planks |

- It holds **64 buckets**, enough for 50,000 blocks of track.
- Where it seldom rains, put a **Fluid Hatch** into the middle of the floor and a pipe under it. Water can come out there again, too.
- Put a **Station Rail** under the spout, so that the train stops in the right place.

## Diesel Locomotive

Works like the steam locomotive, but takes only [diesel](Oil.md#distillation-tower): 16 buckets, and each lasts for 2400 blocks. It drives **12 blocks per second**, and 19 on steel rails. Build it from 2 Pistons, 2 Steel Plates, a Copper Tank
and a Minecart ([recipe](Recipes.md#oil)). Put it in front: when a normal cart is the first one, the train goes only as fast as that.

## Horn

**Press G in any cart of a train with a locomotive**, and its horn sounds. The [road car](Roads.md) has one as well. The key can be changed in the controls.

## Stations

![A station with a display board and a big clock](images/station.png)

A **Station Rail** makes a train wait when its first cart drives onto it. It leaves

- when **nothing has been loaded or unloaded for 5 seconds**, or
- at once when the rail gets a **redstone signal**.

So a train has no timetable: it goes on when it is done. If it should wait longer, keep something loading, slowly. If it should go now, give the rail a signal.

**When does the next train come?** Link a [display board](Control-Room.md#display-board) to the station rail. After two trains it knows how often they come, and counts down to the next one. Hang more boards beside it for a long one. It says HERE while one waits.

![Which trains come next, and where they go](images/departures.png)

**With [schedules](#schedules) it is a real departure board:** for each train that comes to this station next it shows where it goes from here, and in how many minutes and seconds it comes. That also works for trains from other dimensions. All platforms with the same name show the same trains.

**Where are they all?** A [rail map](Control-Room.md#rail-map) shows the whole network with every train on it.

**Where the rails end behind the station, the locomotive turns round** and goes back. So one track with a station at each end is already a working line.

Load and unload with

- **hoppers** under or above the rails, as always, or
- a **[Mechanical Actuator](Pipes.md) next to the rail**: with its mouth to the rail it empties carts, with its back to the rail it fills them. It moves items and fluids, and it can also
  fill a locomotive with coal and water. Leave room for one actuator per cart: carts of a train are 1.6 blocks apart, or
- a **[Loading Station](#loading-station)**, which does a whole train at once.

## Loading Station

![Two Tank Carts and a chest under the arm](images/loading_station.png)

A gantry over the rails. As soon as one cart of a train stands under it, it fills or empties **all of its carts**, with items and liquids: 8 stacks and 8 buckets a second. It needs no power.

![Loading Station](images/structures/loading_station.png)

Two feet of 3 **Bronze Casings** each, with the rails between them, 3 blocks from foot to foot. Four posts of 2 **Steel Beams**, and 9 more Bronze Casings on top. The **Loading Station** itself is in the middle of one foot. Put **Fluid Hatches** and **Item Hatches** instead of the other casings of the feet.

| | | |
|---|---|---|
| Steel Plate | Hopper | Steel Plate |
| Mechanical Actuator | Bronze Casing | Mechanical Actuator |
| Steel Plate | Hopper | Steel Plate |

- The button on its screen says whether it **loads** or **unloads** trains.
- It holds 64 buckets of one liquid and 9 stacks, so it can collect while no train is there.
- **The blue slots are a filter.** Click one with an item, and only what is in the filter is loaded or unloaded; the item stays with you. A **full bucket** stands for its liquid, and a [tank](Tanks.md) with some of it for a gas. So a mixed train can bring coal to one stop, iron to the next and diesel to the last. Tell it to leave when it is **done**, not when it is empty.
- Loading, it also gives locomotives their fuel and water. Unloading, it leaves them alone.
- What it unloads goes by itself into the pipes, tanks and chests at its hatches.
- Put a **Station Rail** right under it. The first cart stops there, whichever way the train comes, and one cart under the crane is enough for the whole train.
  A few blocks further only works if trains always come from the same side: on a line that goes back and forth, they come home tail first and would stop beside it.

## Oil from Far Away

Oil is rarely where you live. A train brings it home, and nobody has to be there:

1. **At the well:** lead the oil with [fluid pipes](Pipes.md#fluid-pipes) into a fluid hatch of a loading station. A [tank](Tanks.md) in between fills up while the train is away.
2. **At home:** a second loading station, set to **unload**, with pipes to your [distillation tower](Oil.md).
3. **The rails:** one track is enough. Put a Station Rail at each end and name them, for example *Well* and *Home*. At the end of the rails the locomotive turns round.
4. **The train:** a locomotive and up to nine [Tank Carts](#tank-cart), 32 buckets each. It keeps the land around itself loaded while it runs.
5. **The [schedule](#schedules):** *Well*, until full. *Home*, until empty.
6. **Fuel:** put a [Diesel Locomotive](#diesel-locomotive) in front and a [Mechanical Actuator](Pipes.md) with diesel beside it at home, where you make it.

**Faster:** at a dead end the locomotive turns round and then **pushes** its carts, at only 8 blocks a second. Let the track end in a **loop** instead, with the station in it, and put a one-way [Signal Rail](#signal-rail) behind the station, where the train leaves the loop. Then it always drives round, and the locomotive stays in front.

**More trains:** a train with four Tank Carts brings about 40 buckets a minute over 600 blocks. For three of them build two platforms with the same name at each end, a Signal Rail where each one begins, and a place [to pass each other](#signal-rail) in the middle: 110 buckets a minute.

The pump at the well needs its chunks loaded, too: a [World Anchor](Gear.md#world-anchor) does that. The tank then fills up while you are far away.

## Schedules

![A schedule with three stops](images/schedule.png)

With a **Train Schedule** a train finds its own way through your whole network, and sets the junctions by itself. The network may have some 50 km of track; on a very large one a train thinks for up to a minute before it goes. Make one from a Book, a Redstone Dust and a Bronze Plate.

1. **Name your stations.** Write a name on a Name Tag in an anvil and right-click the Station Rail with it. The tag isn't used up. A right-click with an empty hand shows the name.
2. **Write the schedule.** Right-click with it. Click a station on the left to add it as a stop, up to 16. Click on what the train waits for to change it.
3. **Right-click the locomotive** with the schedule to put it in, then start the locomotive as always.

It drives from stop to stop, and after the last one it begins again. At a stop it waits

- **until done**: nothing has been moved for 5 seconds, as without a schedule,
- **until full** or **until empty**: every slot and tank of all its carts,
- **until redstone**, or
- for **10 seconds** up to **5 minutes**.

A redstone signal at the station rail always sends it on. All other stations it drives through without stopping.

- A junction is a **normal, level rail with rails on three or four sides**. Put at least one other rail between two junctions. Nothing else is needed, no levers and no redstone.
- **Platforms:** give several station rails the same name, and the train takes the nearest one that is free.
- It takes the shortest way, and turns round at the start if that is better.
- Everybody on board hears a chime and reads the name of the station when the train stops, and the next stop when it leaves.
- When there is no way, it waits, tells you so when you right-click it, and looks again every 10 seconds.
- Several trains still need [Signal Rails](#signal-rail), also in front of junctions, and as many platforms at every stop as could be needed.
- To take the schedule out, right-click the locomotive with a **Wrench**.

## Through portals

![A train on its way to the Nether](images/train_portal.png)

**A train goes through a Nether portal as a whole**, with its chains, its cargo and everybody in it. A tunnel through the Nether is eight times shorter than the way above it.

1. Lay the rails straight up to the portal, so that the last one touches it.
2. Go through yourself and lay rails on the other side, also from right next to the portal. A train comes out on the side it was going to; if there are no rails, it takes those on the other one.
3. Drive a train through **once**. From then on all trains know where the portal leads, and schedules can have stations in both dimensions.

Build a tunnel of stone around the rails in the Nether, above all where trains wait: lava from the ceiling burns a locomotive like any other minecart.

If there are no rails on the other side, or a cart stands on the first one, the train waits before the portal. Right-click the locomotive to see why. A single minecart without a chain goes through as in vanilla.

## Signal Rail

For **more than one train on the same track**. A train stops on a Signal Rail as long as another train or a cart is on the rails ahead, up to the next Signal Rail or the end. Then it goes on by itself. While it waits, the
rail is red and gives a redstone signal.

- It works both ways, so put one at **each end of a single track**, and trains take turns.
- All rails that are connected belong together, also behind junctions. The more signals, the more trains can be on their way.
- **One way:** right-click it with a **Wrench**, and trains may only go the way you are looking; an arrow shows it. Do it again to let them go both ways. Trains with a [schedule](#schedules) plan their way by the arrows.
- **To let trains pass each other**, build two tracks side by side with a Signal Rail at both ends of each, and make one track one-way in one direction and the other one in the other. Without the arrows, trains from both sides take the shorter track, meet, and block each other.
- The first train on a long new line may wait at the signal for a few seconds: it looks at the whole stretch once.
- A stretch goes on behind a [portal](#through-portals) that trains have been through, so trains don't meet in it either.
- **A single minecart counts, too**, but only while its chunk is loaded. If a signal stays red, look for a forgotten cart.

![Two trains pass each other on one-way tracks](images/train_passing.png)

2 of them from 2 Rails, a Bronze Plate and a Redstone Torch.

## Level Crossing

**2 Level Crossings**

| | | |
|---|---|---|
| Redstone Torch | Note Block | Redstone Torch |
| White Dye | Iron Plate | Red Dye |
| | Iron Plate | |

Where a road goes over the rails. With a **redstone signal** its arm comes down, the lamps blink and the bell rings, and that goes on for **3 seconds** after the signal, until the whole train has passed.

- Put a **Detector Rail** on the track on each side, a few dozen blocks before the road, and lead its signal here with redstone or a [redstone cable](Logic.md). One more next to the road keeps it shut for long trains.
- The arm reaches **away from you** when you place it, two and a half blocks over the road. For a wide road put one on each side.
- It only warns. Nobody is stopped by it.

## Tank Cart

A Minecart and a Copper Tank: **32 buckets** of one fluid. Use buckets on it, or actuators. Broken, it keeps what is inside.

## Passenger Carriage

![Piglins on their way to work](images/passenger_carriage.png)

| | | |
|---|---|---|
| Iron Plate | Iron Plate | Iron Plate |
| Iron Bars | | Iron Bars |
| Oak Stairs | Minecart | Oak Stairs |

Stairs of any wood will do.

**Four seats under a roof**, for you and your friends. Chain it to a train like any other cart, as many as you like. Right-click it to get in, and sneak to get out.

- **Dye** paints it, like a locomotive.
- If the benches look backwards, a **wrench** turns the carriage around.
- Only players get in. Animals and villagers ride in vanilla's minecarts, which you can chain to the same train.
- On a train with a [schedule](#schedules) everybody on board hears the chime and reads which station is next.

## Snow Plough

![A snow plough at work](images/snow_plough.png)

| | | |
|---|---|---|
| Iron Plate | | |
| Iron Plate | Iron Plate | |
| Iron Plate | Iron Plate | Minecart |

**Chain it to the front of a train, and nothing stays on the track.** While it rolls forwards it clears snow, leaves, tall grass and cobwebs, 3 blocks wide and 3 high. Animals and monsters that stand in the way are thrown aside, unhurt.

- It has no engine: the train pushes it. A [handcar](#handcar) is enough.
- It leaves everything else alone, also crops and flowers beside the rails.
- A wrench turns it around, and **dye** paints it.

## Steel Rail

For long ways: carts can go **16 blocks per second** on it, twice as fast as on other rails. It only goes straight, up and down, so use normal rails for the corners; trains slow down for
them by themselves. 16 rails from 6 Steel Ingots and Treated Planks. Much later there is the [maglev](#maglev).

## Chain Lift Rail

![A pig on its way up](images/chain_lift.png)

| | | |
|---|---|---|
| Rail | Chain | Rail |
| Rail | Iron Shaft | Rail |
| Rail | Chain | Rail |

**A chain that pulls carts up a slope**, without powered rails and without a locomotive. This makes 6 of them.

1. Lay them on the slope, like any other rail. They only go straight and up.
2. Put a turning shaft next to **any one** of them. They pass the power on to each other, also up the slope. Each needs 20 Nm.
3. A cart that reaches the slope is taken over the top.

- It goes **2 blocks a second for each rad/s** of the shaft, up to 8. Whatever is faster by itself stays faster.
- A cart **never rolls back**. When the chain stops, it stays where it is and goes on later. So the chain is one way: what comes from above is pulled up again.
- A [train](#coupling-carts) goes up as soon as its first cart has reached the chain.
- On level ground they are like normal rails and only pass the power on.
- **A roller coaster:** a chain lift, then [Steel Rails](#steel-rail) down the other side, because on those a cart gets twice as fast.

## Maglev

![A train on a Maglev line across a valley](images/maglev.png)

**The fastest train there is: 40 blocks a second.** It needs a special track, a special locomotive, and a lot of power. The carts behind it are the ones you have.

**Superconducting Locomotive**

| | | |
|---|---|---|
| Titanium Plate | Titanium Plate | Circuit |
| Superconducting Cable | Superconducting Winding | Superconducting Cable |
| Titanium Plate | Minecart | Titanium Plate |

**6 Maglev Rails**

| | | |
|---|---|---|
| Steel Rail | Steel Rail | Steel Rail |
| Superconducting Cable | Superconducting Cable | Superconducting Cable |
| Steel Rail | Steel Rail | Steel Rail |

**Maglev Feeder**

| | | |
|---|---|---|
| Steel Plate | Superconducting Cable | Steel Plate |
| Copper Coil | Machine Casing | Copper Coil |
| Steel Plate | Superconducting Cable | Steel Plate |

1. Lay **Maglev Rails** on the level, straight parts of a long line. Curves, slopes, stations and signals stay as they are.
2. Put a **Maglev Feeder** right **below the track** at the station where the train waits, and give it **1000 V**. It works below every kind of rail, and charges the locomotive while it stands there or comes by.
3. Put a **Superconducting Locomotive** on it, and start it like any other. It takes a [schedule](#schedules), too.

- A full charge is **512 kJ** and lasts for **over 400 blocks** at full speed. On a longer line, put another feeder every 300 blocks or so. Sneak and right-click the locomotive to see how full it is.
- The train speeds up over about 50 blocks, and **brakes by itself** over as many before the Maglev Rails end. So it is worth it from about 200 blocks on.
- **On all other rails** it drives on its wheels, as fast as a [diesel locomotive](#diesel-locomotive), for about ten minutes with one charge. It always keeps the last tenth of its power for that, to get to the next feeder.
- A [Battery](Gear.md#battery) helps if it stands somewhere without power: right-click the locomotive with it.
- **Other trains** drive over Maglev Rails as over steel rails.
- A feeder holds enough for two locomotives and is full again after 51 seconds with 20 kW.
- It stops behind a cart that stands on the track, but the best way to keep trains apart are [signals](#signal-rail).

## Routing Rail

Sends trains different ways. Right-click a locomotive with a **dye** to paint it, and the rail with a dye to tell it what to look for.

- With a colour, it gives a redstone signal if the last train had a locomotive in **that colour**.
- Without a colour, it gives a signal if the last train was **loaded**.
- The signal stays until the next train comes. Put it a few blocks before a junction and lead redstone to the junction's rail, which then turns the other way, as in vanilla.

It is made of a Detector Rail and a Bronze Plate.

## Tunnel Bore

![It digs, and lays its own rails](images/bore.png)

A locomotive with a big wheel of teeth. It drives on rails like any other, but **where the rails end it goes on by itself**: it digs a tunnel 3 wide and 3 high and lays rails in it.

1. Couple at least one Minecart with Chest behind it, with **Rails** and some **Cobblestone, Stone or Dirt** in it.
2. Give the bore coal and water, stand behind it, look where it should go, and start it like a locomotive.

- What it digs goes into the chest carts. When they are full, it waits.
- It fills gaps under the rails and keeps water and lava out with the blocks from its carts.
- It digs straight on and level, like an iron pickaxe. It stops at obsidian, bedrock and everything with something inside, such as chests and spawners.
- When it waits for something, right-click it with an empty hand to see what.
