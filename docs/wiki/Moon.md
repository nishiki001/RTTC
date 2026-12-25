# To the Moon

The biggest thing there is to build. It needs [steel](Coke-and-Steel.md), [rocket fuel](Oil.md#refinery), [uranium](Nuclear.md), [circuits](Electricity.md), 1000 V, canned food and [coffee](Farming.md#coffee). In return there is something from the moon.

## Telescope

![A telescope at night, and what it shows](images/telescope.png)

| | | |
|---|---|---|
| | | Glass |
| Bronze Plate | Bronze Plate | |
| Stick | Stick | Stick |

Have a look before you go. It needs **a clear night and the open sky** above it.

- **Right-click** with an empty hand to look at another world. **Sneak and right-click** to turn it to the next: the Moon, [Mars](Mars.md) or the [Asteroid Belt](Asteroid-Belt.md).
- **Right-click with a Compass**, and it will point to a [ruin](#ruins) there, with its coordinates on it. Every compass gets another ruin. It takes a moment until you can look for the next.
- Rockets land at the same coordinates that they start from, so put the telescope next to your launch pad.

## Orrery

![An orrery on a table](images/orrery.png)

| | | |
|---|---|---|
| | Glowstone Dust | |
| Bronze Plate | Clock | Bronze Plate |
| Oak Slab | Oak Slab | Oak Slab |

The sun, the earth with its moon, Mars and the asteroid belt, in bronze. It **moves with the days**: when the moon stands behind the earth, there is a **full moon** tonight. **Right-click** to read the day and how long that takes. With a **redstone signal** it runs fast.

Any wooden slabs will do. The arms are longer than the block, so leave **one block free** on all sides.

## Launch Pad

![Mission Control and its pad](images/structures/mission_control.png)

| | | |
|---|---|---|
| Glass Pane | Radar | Glass Pane |
| Circuit | Machine Casing | Circuit |
| Steel Plate | Accumulator | Steel Plate |

This is **Mission Control**, the front of the pad. The pad takes, too:

- 14 Asphalt around the edge and 8 Fire Bricks inside it
- 1 Reactor Casing in the middle
- 1 Fluid Hatch in the middle of the back, for rocket fuel
- 8 Machine Casings and 2 Iron Bars for the two towers at the back

JEI shows it in 3D, and a right-click tells what is missing. **Above the pad there must be nothing but sky.**

## Rocket

![The rocket on its pad](images/rocket.png)

The rocket isn't made of blocks. **Bring the parts to Mission Control**, by hand or with [pipes](Pipes.md), and it grows on the pad:

| Part | How many |
|---|---|
| Steel Plate | 64 |
| Circuit | 16 |
| Battery | 4 |
| Uranium Ingot | 4 |

It comes back in one piece, so that is needed only **once**. Each flight takes:

| Supplies | How much |
|---|---|
| Canned Food | 8 |
| Coffee | 4 |
| [Rocket fuel](Oil.md#refinery) | 16 buckets, through the hatch or by hand |
| Power | 1000 V, 1 MJ. At most 20 kW, so at least 50 seconds |

## Launch

1. Right-click: its screen says what is missing, or **All systems go**.
2. Press **Launch**, or give it a redstone signal. With a signal that stays on, it launches as soon as it can.
3. Ten seconds to go. **Get off the pad!** The fire hurts.
4. It is back **after about 5 minutes**. It lands by itself, even if nobody is near when it is due.
5. Press **Unload**. Hoppers and [actuators](Pipes.md#mechanical-actuator) can do that, too.

If the pad is damaged during the countdown, the launch is called off and nothing is used up. If you break Mission Control, you get all parts of the rocket back, but not the fuel and the power.

A [gauge](Gauge.md) or a [display board](Control-Room.md#display-board) shows how much is loaded, and then how far the countdown or the flight is.

## Fly Along

There is a seat for one. Launch, and then **press Climb in while it counts down**. You need nothing with you, but better take a [diving helmet](Gear.md#diving-helmet) — or an [Eclipse Suit](Gear.md#eclipse-suit) once you have [titanium](Titanium.md) — or a life support, blocks and a pickaxe.

After the climb you stand on the Moon, next to your **Return Capsule**. It stays there for good, and nobody can break it. **Right-click it to go home**, whenever you like; you come out next to Mission Control. The rocket doesn't wait for you: it lands by itself and brings its cargo as always. If you climb out on the way up, or the launch is called off, you are back on the ground.

If Mission Control is gone, the capsule brings you to your bed.

## Space Elevator

![The tunnel of a space elevator reaches up into the sky](images/space_elevator.png)

**A tunnel of plasma that carries items, people and power to your base on another planet and back**, without any rocket. It takes as much power as a [Fusion Reactor](Fusion.md) can spare, so it is something for the very end.

It has two ends. The **Space Elevator** at home is a tower 11 blocks wide and 22 high:

| | | |
|---|---|---|
| Titanium Shell | Niobium-Tin Coil | Titanium Shell |
| Circuit | Electric Motor | Circuit |
| Titanium Shell | Niobium-Tin Coil | Titanium Shell |

The **Orbital Dock** stands on the Moon, on Mars or in the asteroid belt. It is smaller and needs no power of its own:

| | | |
|---|---|---|
| Titanium Shell | Niobium-Tin Coil | Titanium Shell |
| Circuit | Machine Casing | Circuit |
| Titanium Shell | Niobium-Tin Coil | Titanium Shell |

![Space Elevator](images/structures/space_elevator.png)

![Orbital Dock](images/structures/orbital_dock.png)

![A dock high above the Moon](images/orbital_dock.png)

1. **Build both.** Their JEI pages show every layer. Nothing may be above the coil in their middle, all the way up to the sky.
2. **Link them** with a [Linking Tool](Electricity.md#linking-tool): right-click one, fly to the other, right-click that. Each tower has one dock.
3. **Power** goes into the tower through [Bank Terminals](Lightning.md#bank-terminal) in place of casings in the edge of its floor. Superconducting cable carries the most.
4. Press **Open Tunnel**.
5. **Items** go in at the Item Hatch on the left and come out at the one on the right, at both ends, by [pipe](Pipes.md) or by hand in the screen.

| | Energy |
|---|---|
| Opening the tunnel | 40 MJ |
| Holding it open | 1 MW |
| Each load, up and down together | 4 MJ |
| Each trip with people | 4 MJ |
| Power for the dock | 1.25 J for each J that arrives |

- **Step into the tunnel** at either end, and after 3 seconds you are at the other one, with everybody else who stood in it. You come out beside the tunnel. It asks for no suit, so think of the [air](#oxygen-vent) yourself.
- A load is up to **9 stacks each way** and goes every **5 seconds**. If there is nothing to carry, only the holding costs something.
- **Power for the base up there:** put a [Bank Terminal](Lightning.md#bank-terminal) in place of a casing in the edge of the dock's floor, too. Up to **1 MW** comes up through the tunnel, as much as is used, and a fifth of it is lost on the way. The tunnel itself and the next load come first, so nothing is sent while the tower has less than 5 MJ. The dock keeps 4 MJ, which last a while if the tunnel closes.
- With all of its 4 MW it opens after 10 seconds. If the power runs out, the tunnel collapses and has to be opened again.
- Both ends only work while they are loaded, so give each a [World Anchor](Gear.md#world-anchor). What is on the way waits safely if one isn't.

## On the Moon

![Life support, solar panels, a lander and an outpost](images/moon.png)

- **There is nothing to breathe.** After 15 seconds you begin to lose health. There is air for 8 blocks around the Return Capsule, around a running [life support](#life-support), inside a closed room with an [oxygen vent](#oxygen-vent), in a charged [Eclipse Suit](Gear.md#eclipse-suit) (helmet and chestplate, 33 minutes on one tank of oxygen), and in a diving helmet for as long as it lasts. The helmet fills up again where there is air.
- A potion of Water Breathing or a Turtle Shell doesn't help: there is nothing to breathe in the water, either.
- **Everything alive is light**: you jump more than twice as high, and may fall 8 blocks further. Moon boots come on top of that.
- The sun always shines, so a Solar Panel always gives 200 W, a Moon Panel nothing. There is no wind for a windmill, and beds explode.
- **Crops and trees only grow where there is air**, and bone meal does nothing without it, so build a [greenhouse](Farming.md#greenhouse), or put a life support or an oxygen vent next to them. A life support only runs while somebody is within 12 blocks, and so do your crops.
- No monsters.

| Block | Where | Gives |
|---|---|---|
| Moon Dust | on top | Melts into Glass, or makes [Titanium](Titanium.md) in a Mixing Tank |
| Moon Stone | below | Moon Rock; with Silk Touch, itself |
| Moon Cheese Ore | height 16 to 80, common | Moon Cheese |
| Moon Crystal Ore | height 6 to 48, rare, needs an iron pickaxe | Moon Crystal |
| Mare Stone | the ground of the [dark plains](#dark-plains) | itself |
| Ilmenite Ore | in the dark plains, height 8 to 54, common, needs an iron pickaxe | Ilmenite, for [Titanium](Titanium.md#from-ilmenite) |
| Ice | deep in the dark plains | Water |

### Dark Plains

![A dark plain on the Moon](images/mare.png)

The dark spots that one sees from home: **maria**, wide and flat basins where lava has set, lower than the pale highlands around them. There is one within 1500 blocks of where you land. They are the place for a base:

- **Ilmenite Ore** gives [titanium without a Mixing Tank and without water](Titanium.md#from-ilmenite).
- **Lava tubes**: long caves below the ground, the only ones on the Moon. Some are open to the sky. Close off a piece of one and put an [oxygen vent](#oxygen-vent) in, and you have a hall without building one. It is dark in there, so bring lamps.
- **Ice** in the walls of the tubes and around them. Break a block of it without Silk Touch and it is a **water source**. Two of them in a trench, with one block between them, fill the middle again and again, so nobody has to fly water to the Moon for [Lunar Solution](Titanium.md) or [oxygen](#life-support).

### Ruins

You aren't the first. About one every 250 blocks stands what others have left:

- **A lander**, with a flag beside it. The chest is in the cabin.
- **An outpost** out of moon bricks, with a hole in its roof. The life support, the accumulator four solar panels and their inverter are still good.
- **A black monolith**, very rarely. Look below it.

There is canned food, coffee, circuits, steel plates and batteries, and always one better thing: moon crystals, diamonds, a [diving helmet](Gear.md#diving-helmet), moon boots, a [magnet](Gear.md#magnet) or a record.

### Life Support

| | | |
|---|---|---|
| Oak Leaves | Glass | Oak Leaves |
| Circuit | Machine Casing | Circuit |
| Steel Plate | Battery | Steel Plate |

Any leaves will do. It makes air for 8 blocks around it, on the Moon and under water. **300 W at 100 V**, but only while somebody is near, and it stores enough for a minute. Two Solar Panels and an [Inverter](Electricity.md#inverter) keep it going.

### Oxygen Vent

| | | |
|---|---|---|
| Steel Plate | Iron Bars | Steel Plate |
| Glass Tank | Machine Casing | Glass Tank |
| Steel Plate | Circuit | Steel Plate |

Fills a **closed room** of up to 4096 blocks with air, on the Moon and under water. Put its grille facing into the room, and bring **200 W at 100 V** and **oxygen** (from an [Electrolyzer](Lightning.md#battery-cells)) to any other side. It uses 1 mB of oxygen a second for each 100 blocks, and only runs while somebody is within 64 blocks. A redstone signal switches it off.

- **Build a sealed room:** solid walls, floor and roof, glass windows, closed doors and trapdoors all hold. Slabs hold as a floor or a roof, but not in a wall. Glass panes, fences and bars let air through. Pipes, cables, redstone cables and shafts can go through a wall without letting air out.
- **Opening a door** doesn't cut the air off at once: the room keeps its air for 10 more seconds, long enough to walk through and shut it behind you.
- Standing in its air also refills a worn [Eclipse Chestplate](Gear.md#eclipse-suit) at 20 mB a second from the vent's tank.
- Right-click it to see how many blocks it fills, or where a leak is open to the sky.

### Atmosphere Spire

![A dome of air on the Moon with a garden below it](images/atmosphere_spire.png)

![Atmosphere Spire](images/structures/atmosphere_spire.png)

**Air under the open sky.** The Spire holds a dome of air **48 blocks around it**: no walls, no roof, no suit. Below it you build a whole town, a launch pad or an orchard, on the Moon, on Mars, in the [Asteroid Belt](Asteroid-Belt.md), and also on the floor of the sea.

| | | |
|---|---|---|
| Titanium Shell | Star Crystal | Titanium Shell |
| Circuit | Life Support | Circuit |
| Titanium Shell | Star Crystal | Titanium Shell |

For the tower, which is 13 blocks high:

- 59 Titanium Shells, 28 Fusion Coils, 21 Blocks of Iron and a Sea Lantern
- 15 Machine Casings, among them at least a [Bank Terminal](Lightning.md#bank-terminal) and a Fluid Hatch

It needs **200 kW** and **100 mB of oxygen a second**, and up to twice as much while it builds up its reserve.

- The dome goes up after about 10 seconds. It keeps **a minute of air in reserve**: when power or oxygen fail, look at its screen and hurry.
- Crops and trees grow below it as at home. It runs whether somebody is there or not, as long as the place is loaded.
- A **redstone signal** switches it off.
- One [Electrolyzer](Electricity.md#machines) makes just the oxygen that it needs, an [Electrolysis Hall](Electricity.md#electrolysis-hall) enough for 20 of them. For a small base, an [oxygen vent](#oxygen-vent) in a closed room is far cheaper.

### Moon Field

| | | |
|---|---|---|
| Steel Plate | Moon Crystal | Steel Plate |
| Circuit | Machine Casing | Circuit |
| Steel Plate | Copper Winding | Steel Plate |

Within 8 blocks of it, **everything alive is as light as on the Moon**, also your cows. 500 W at 100 V while somebody is near. A redstone signal switches it off. On the Moon it does nothing.

### Moon Lamp

A Moon Crystal with Glass on its four sides makes 4. As bright as glowstone, without any power.

### Recall Device

| | | |
|---|---|---|
| Moon Crystal | Eye of Ender | Moon Crystal |
| Circuit | Linking Tool | Circuit |
| Steel Plate | Battery | Steel Plate |

**Brings you to a [Warp Gate](Warp-Gate.md), from anywhere**, also from the Moon. Right-click the Warp Gate block with it once, charge it like any electric tool, then hold right-click for 2 seconds. It costs 50 kJ and 50 J for each block of the way, at most 500 kJ, which is also the price from another dimension. It holds 1 MJ. One gate is enough for that. It needs no power and no link to a second one, but it has to be whole.

## What It Brings

- **24 to 40 Moon Rocks**
- **4 to 8 Moon Cheese**: good food, and you fall slowly for 30 seconds after it

### Moon Boots

| | | |
|---|---|---|
| Moon Rock | Leather Boots | Moon Rock |
| Moon Rock | | Moon Rock |

With these on you are only half as heavy: you jump about twice as high, fall slowly, and falls of up to 9 blocks don't hurt.

### Moon Stone

4 Moon Rocks in a square make 4 Moon Stone, and 4 of that make 4 Moon Bricks.

## The Large Rocket

![The small and the large rocket on their launch pads](images/large_rocket.png)

The same **Mission Control** block also builds a **7×7 launch pad** for a larger, four-seat titanium rocket:

- 21 Asphalt around the edge and 24 Fire Bricks inside it
- 1 Reactor Casing in the middle
- 2 Fluid Hatches at the back (left and right of the middle; either hatch takes both rocket fuel and oxygen)
- 14 Machine Casings and 2 Iron Bars for the two taller towers at the back (7 casings high plus bars)

Both sizes are shown in JEI. If you rebuild the pad in the other size while the rocket is on it, parts that both rockets need stay up to the new limit and the rest drops in front of Mission Control; fuel and power stay up to the new limit. While a rocket is in flight, its size never changes even if the pad is taken apart.

| Part (once) | Small | Large |
|---|---|---|
| [Titanium Plate](Titanium.md) | — | 32 |
| Steel Plate | 64 | 32 |
| Circuit | 16 | 16 |
| Battery | 4 | 8 |
| Uranium Ingot | 4 | 4 |

| Each flight | Small | Large |
|---|---|---|
| Canned Food | 8 | 16 |
| [Coffee](Farming.md#coffee) | 4 | 8 |
| [Rocket fuel](Oil.md#refinery) | 16 buckets | 32 buckets |
| [Oxygen](Electricity.md#machines) | — | 32 buckets |
| Power (1000 V) | 1 MJ (up to 20 kW) | 4 MJ (up to 50 kW) |
| Seats | 1 | 4 |
| Cargo | 24–40 Moon Rocks, 4–8 Moon Cheese | 48–80 Moon Rocks, 8–16 Moon Cheese, 2–4 Moon Crystals, 48–64 Moon Dust |

During the countdown, **four players** can press **Climb in**. All of them see the climb and arrive beside the same Return Capsule, and each goes home on their own. One climbing out on the way doesn't throw the others out.

The large rocket can also fly to **[Mars](Mars.md)** and to the **[Asteroid Belt](Asteroid-Belt.md)**: choose that on Mission Control's screen. If you rebuild the pad in the small size, it goes back to the Moon.
