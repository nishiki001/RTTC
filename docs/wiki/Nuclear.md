# Nuclear power

The strongest source of electricity, and the only one that can take your base along. You need [1000 V](Electricity.md) and steel in quantity first.

## Uranium

**Uranium Ore** is deep down, from the bottom of the world up to height 16, in small veins. It takes an iron pickaxe. Smelt the Raw Uranium in any furnace, or crush it first in a stamp mill or macerator like other ores.

## The reactor

![Nuclear Reactor](images/structures/nuclear_reactor.png)

A multiblock out of **Reactor Casing**, with windows of [Hardened Glass](Factory.md#hardened-glass) and two **Fluid Hatches**. It comes in three sizes, and its pages in JEI show every layer:

| Size | Places in the core | The best cores make steam for |
|---|---|---|
| 3 wide, 3 deep, 3 high | 3×3 | more than half a [turbine](#steam-turbine) |
| 5 wide, 5 deep, 4 high | 5×5 | more than two |
| 7 wide, 7 deep, 5 high | 7×7 | nearly five |

![The three sizes](images/reactors.png)

You can build a larger one around the same controller later: the core stays in the middle.

- **Water** goes in at the hatch at the back, **steam** comes out of the hatch at the top, into pipes.
- Right-click the controller for the core. Three kinds of parts go into it.

| Part | What it does |
|---|---|
| **Fuel Rod** | Makes 4 heat, and **4 more for each** rod or reflector beside it |
| **Coolant Channel** | Takes 6 heat from **each** rod beside it. That heat becomes steam: 30 mB a second, out of 1 mB of water |
| **Neutron Reflector** | Counts as a rod for its neighbours, but burns no fuel |

"Beside" means left, right, above and below, not across corners. Rods on **green** are cooled, rods on **red** are too hot. The screen also says how many turbines the steam is enough for, already while you are planning.

A rod burns for an hour whether it works hard or not. So rods close together give much more for the same uranium, but only as many as the channels can cool. A square of four rods with channels around it is
a good start in the middle size: 48 heat, nearly enough for a turbine. In the small one, two or three rods in a row with channels beside them do.

### Heat

![Red rods are too hot, green ones are cooled](images/core.png)

Heat that no channel takes away stays in the reactor. **At 100 % it melts down**: a big explosion, and lava where it stood. The larger the reactor, the larger the crater.

- From 70 % it sounds an **alarm**.
- A **redstone signal** at the controller stops it, and it cools down by itself.
- A **comparator** at the controller reads the heat. The alarm begins at 10. Together they make a reactor that switches itself off.
- **Without water nothing is cooled.** A full tank lasts two minutes in the middle size, and only one for the best cores in the large one.
- Steam that nobody uses blows off at the top. That is a waste, but not dangerous.

### Changing the rods

Put fresh rods into the upper slot at the side. They take the place of empty ones by themselves, and the empty ones go into the lower slot. Pipes and hoppers only reach these two slots. An empty rod can be filled with
uranium again.

## Steam turbine

![Steam Turbine](images/structures/steam_turbine.png)

A multiblock 3 wide, 3 high and 4 deep. Steam goes in at the top, and a cable at the **Power Terminal** at the back gets the power, with 1000 V and no shaft in between. It uses 1600 mB of steam a second, as much as two large
bronze boilers or one of steel make, so it works without a reactor too. While nobody needs power it uses no steam.

It needs a **rotor**: right-click the front block with one. A better one makes more of the same steam:

| Rotor | Makes |
|---|---|
| **Bronze Turbine Rotor** | 96 kW, twice as much as an alternator with copper coils |
| **Steel Turbine Rotor** | 110 kW |
| **Titanium Turbine Rotor** | 122 kW |

A right-click with another rotor swaps them, and you get the old one back. All of them are made of 8 plates around a steel shaft ([recipes](Recipes.md#nuclear-power)).

With [cooling water](#cooling-tower) every rotor makes a quarter more.

## Cooling Tower

![Cooling Tower](images/structures/cooling_tower.png)

| | | |
|---|---|---|
| Steel Plate | Fan | Steel Plate |
| Copper Tank | Machine Casing | Copper Tank |
| Steel Plate | Circuit | Steel Plate |

**A quarter more power from the same steam**, for up to **four steam turbines**. It is 7 blocks wide, 8 high and hollow, and takes 108 blocks of concrete, light gray or white. It needs no power.

1. **Water** goes into the Fluid Hatch at the back of its foot, 400 mB a second for four turbines.
2. **Cooling water** comes out of the hatches at the left and right. One of them is enough: the other one can be concrete.
3. Swap one of the **corners** of the turbine, beside its front block or at the other end at the same height, for a Fluid Hatch, and lay a pipe there. A turbine takes 100 mB a second.

| Rotor | Without | With cooling water |
|---|---|---|
| Bronze | 96 kW | 120 kW |
| Steel | 110 kW | 137 kW |
| Titanium | 122 kW | 152 kW |

It only works as much as the turbines need. You see the plume from far away while it does.

![A cooling tower at work beside a turbine](images/cooling_tower_plume.png)

Use pipes of their own for cooling water, or it ends up where the steam should go.

## Solar Tower

![A solar tower with its field of mirrors](images/solar.png)

**Steam out of sunlight, without fuel.** Mirrors all around throw the sun on the top of a tower until it glows. Every mirror counts, so you can begin with ten and add more whenever you have aluminium.

| | | |
|---|---|---|
| Steel Plate | Mirror | Steel Plate |
| Copper Plate | Machine Casing | Copper Plate |
| Steel Plate | Circuit | Steel Plate |

![Solar Tower](images/structures/solar_tower.png)

It is 18 blocks high: a foot of Machine Casings, a hollow shaft of light gray or white concrete, three layers of **black concrete** at the top, and a lid. It needs no power.

**4 Heliostats**

| | | |
|---|---|---|
| Mirror | Mirror | Mirror |
| Aluminium Plate | Aluminium Plate | Aluminium Plate |
| Steel Plate | Circuit | Steel Plate |

1. **Water** goes into the Fluid Hatch at the back. **Steam** comes out of the hatches at the left and right; one of them can be a Machine Casing.
2. Put up Heliostats, **4 to 32 blocks away** from the tower. They find it by themselves within some seconds and turn with the sun. Each must see the sky and the top of the tower. One that lies flat does nothing: right-click it.
3. Each makes **25 mB of steam a second** in full sun, less in the morning, in the evening and in the rain. The tower takes up to **128**: that is 3200 mB, two [steam turbines](#steam-turbine).

**At night it goes on, with salt.** What the tower doesn't need by day it keeps as heat: a minute of full sun by itself, and **five with 64 [Salt](Lightning.md#salt-flats)** in the slot on its screen. The salt is never used up. So a full field runs **two turbines by day, or, with salt, one day and night**.

Aluminium comes from [bauxite](Electricity.md#aluminium).

## Geothermal Well

![A derrick with its plume](images/geothermal.png)

**Steam out of the heat of the world, forever and without fuel.** Water goes down a pipe to the hot rock and comes back up as steam: up to **1600 mB a second**, just what one [steam turbine](#steam-turbine) takes. It takes a deep hole and a lot of metal.

| | | |
|---|---|---|
| Steel Plate | Circuit | Steel Plate |
| Pump | Machine Casing | Pump |
| Steel Plate | Well Pipe | Steel Plate |

**16 Well Pipes**

| | | |
|---|---|---|
| Steel Plate | Copper Plate | Steel Plate |
| Steel Plate | Copper Plate | Steel Plate |
| Steel Plate | Copper Plate | Steel Plate |

**Heat Exchanger**

| | | |
|---|---|---|
| Copper Plate | Well Pipe | Copper Plate |
| Copper Plate | Bronze Casing | Copper Plate |
| Copper Plate | Copper Plate | Copper Plate |

1. **Drill a hole.** A [Steam Drill](Steam.md#steam-drill) makes one down to bedrock, exactly wide enough, and brings you ore on the way. When it is done, take it down.
2. **Go down and build the Heat Exchanger** at the end of the hole: a cube of 26 Bronze Casings, 3 blocks wide, with the Heat Exchanger in the middle of the top, right below the hole.
3. **Build the derrick over the hole.** The Geothermal Well stands in the middle of one side. Its JEI page shows every layer. The pipe in its middle must be over the hole.
4. **Put Well Pipes into its slot.** It lowers two a second by itself, also through water and lava, until they reach the exchanger. From a meadow that takes about 125 of them, two stacks, and from a hill more. If something is in the way, it says at which height.
5. **Water** goes in at the Fluid Hatch on the left, **steam** comes out on the right. Its pump takes **5 kW with 100 V**, from a cable at the Energy Hatch at the back. A turbine takes the steam at the **top**.

![Derrick](images/structures/geothermal_well.png)

![Heat Exchanger](images/structures/heat_exchanger.png)

![A cut through the rock: the exchanger in a lava lake](images/geothermal_lava.png)

**How hot it is** depends on two things. Right-click the Heat Exchanger to see it:

- **Depth:** the lowest 16 blocks of the world give 100%. Every block above costs 2%, so more than 65 blocks above the bottom there is nothing.
- **Lava** around the exchanger gives up to as much again. 53 blocks can touch it, and each block of lava counts. Build it in a lava lake, or fill up the cave around it.

| | Heat | Steam | With a bronze rotor |
|---|---|---|---|
| Deep down, no lava | 100% | 800 mB | 48 kW |
| Half in a lava lake | 150% | 1200 mB | 72 kW |
| Lava on all sides | 200% | 1600 mB | 96 kW |

- 100% needs 27 mB of water a second. The lava isn't used up.
- It works in the Overworld and the Nether. The Moon, Mars and the asteroids are cold inside.
- When nobody takes the steam, it rests and needs no power.
- To move it, press **Raise Pipes**: they come back up into the slot.
