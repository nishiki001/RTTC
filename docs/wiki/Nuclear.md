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
