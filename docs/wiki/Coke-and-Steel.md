# Coke and Steel

## Kiln Bricks

Adobe Bricks **fired a second time**: put the blocks into a furnace, one gives one. The coke oven is built of them.

## Coke Oven

![Coke Oven](images/structures/coke_oven.png)

Bakes coal into **coke**, which burns twice as long as coal. It needs no fuel and no power, only a [Fluid Hatch](Steam.md#large-boilers), so you need bronze first.

You need **24 Kiln Bricks blocks, 1 Fluid Hatch and 1 Coke Oven block** ([recipes](Recipes.md#coke-and-steel)). `F` is Kiln Bricks, `H` the Fluid Hatch, `O` the Coke
Oven block, `.` stays empty. An old oven of Fire Bricks still works.

| Layer 1 (ground) | Layer 2 | Layer 3 (top) |
|---|---|---|
| `F F F` | `F F F` | `F F F` |
| `F F F` | `F . F` | `F H F` |
| `F O F` | `F F F` | `F F F` |

| In | Out | Creosote |
|---|---|---|
| Coal | Coke | 250 mB |
| Log | Charcoal | 100 mB |

- One takes **30 seconds**. Several ovens side by side are worth their bricks.
- **By hand:** right-click the front with coal or logs, with an empty hand to take out what is done, and with a bucket for the creosote.
- **With machines:** hoppers and [pipes](Pipes.md) bring coal to the front. A [Mechanical Actuator](Pipes.md#mechanical-actuator) takes out the coke at the front or from below, and the creosote at the hatch on top.
- It holds 8 buckets of creosote. When it is full, it goes on, and the rest burns off.
- With an empty hand it also shows what is missing, or how it is doing.

## Creosote

Dark oil. 1 bucket and 8 planks make 8 **Treated Planks**, which never burn. There are stairs and slabs of them too. A bucket of creosote also burns as long as 3 coal in a furnace.

## Fire Bricks

They stand the heat that makes steel, and for that they need something **from the Nether**: blaze powder or magma cream.

1. Grind bricks (the item, from clay balls in a furnace) into **Brick Dust** in a [millstone](Water-Power.md) or macerator.
2. Craft 4 Clay Balls, 4 Brick Dust and 1 Blaze Powder or Magma Cream into 4 **Fire Clay**.
3. Smelt it: each gives a Fire Bricks **block**.

The blast furnace takes 39 of them: 80 clay balls (half of them for the bricks) and 10 blaze powder, which is 3 blaze rods in a millstone.

## Blast Furnace

![Blast Furnace](images/structures/blast_furnace.png)

Turns **iron ingots and coke into steel**, 1 steel from 1 iron and 1 coke.

You need **31 Fire Bricks blocks, 1 Fluid Hatch and 1 Blast Furnace block** ([recipes](Recipes.md#coke-and-steel)), which takes a bloomery. `F` is Fire Bricks, `H` the
Fluid Hatch, `B` the Blast Furnace block, `.` stays empty.

| Layer 1 (ground) | Layers 2 and 3 | Layers 4 and 5 (top) |
|---|---|---|
| `F H F` | `F F F` | `. F .` |
| `F F F` | `F . F` | `F . F` |
| `F B F` | `F F F` | `. F .` |

- It works like a [bloomery](Bloomery.md), but burns coke instead of charcoal: put in iron and coke and click the flame icon.
- An ingot takes **60 seconds**, or **20 with steam**. Steam comes in at the back: put a boiler against the hatch, or lead a [fluid pipe](Pipes.md#fluid-pipes) to it. It uses as
  much steam as one engine.

## Steel

- **Tools** last three times as long as iron ones (750 uses) and dig faster, but can't dig obsidian. They use the usual shapes.
- **Shafts, gearboxes and clutches** take 20000 Nm, more than twice as much as bronze.
- **Plates** come from the hammer or the [trip hammer](Steam.md#trip-hammer), like all others. 9 ingots make a block, which also works under a beacon.
