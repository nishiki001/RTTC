# Pipes

Item pipes let you watch the items go. They connect by themselves to each other and to everything with an inventory: chests, furnaces,
bloomeries, saws and so on. What a pipe is **made of** decides what it does. For water and steam there are [fluid pipes](#fluid-pipes).

| Pipe | What it does |
|---|---|
| **Stone Pipe** | Carries items 1 block a second. You can make it from the start |
| **Bronze Pipe** | Carries items 2 blocks a second |
| **Golden Pipe** | Carries items 5 blocks a second |
| **Iron Pipe** | One way: items only leave at its **solid end**. Right-click it with an empty hand to turn it |
| **Diamond Pipe** | [Sorts](#sorting) |

Stone and bronze pipes don't connect to each other, so two lines can lie side by side. The others connect to both.

Pipes don't pull anything out of a chest. A [Mechanical Actuator](#mechanical-actuator) does that, and hoppers can push into pipes too. Machines that
throw their output out of the front put it into a pipe there: saw, millstone, trip hammer and steam drill.

## Mechanical Actuator

Pulls things out of what its **mouth** touches and pushes them out at the **other end**, into a pipe or straight into another inventory. It works for
items and for fluids, so it also empties [tanks](Tanks.md). It turns its mouth to the block you click when you place it.

Lead a shaft to one of its four sides. **The more force, the more it moves**: sneak and right-click it with an empty hand to choose.

| Force | Items a stroke | Fluid a stroke |
|---|---|---|
| 200 Nm | 4 | half a bucket |
| 400 Nm | 8 | 1 bucket |
| 800 Nm | 16 | 2 buckets |
| 1600 Nm | 32 | 4 buckets |
| 3200 Nm | 64 | 8 buckets |

The speed of the shaft decides how often: on a water wheel a stroke takes 2 seconds, on a windmill 1 second, on a steam engine half a second.

- It only needs power while there is something to move and room for it.
- A **redstone signal stops it**.
- It takes what a hopper could take: from a furnace, bloomery or crucible the finished metal, if the mouth is **underneath**. At the top or side of a
  furnace it would pull out the ore or the fuel.

## Where items go

1. Into an inventory next to the pipe, if one has room for them. So the **first chest fills up first**.
   Our machines take only what they can use. Furnaces take anything, as they do from a hopper.
2. Otherwise on into another pipe. At a junction they pick one at random.
3. At a dead end they turn round, after a short wait that gets longer each time.

Items never fall out. When everything is full, they wait in the pipes, up to 8 stacks in each, and the actuator stops. Break a pipe and you get what
is in it.

Don't let a pipe touch the chest you take from, or items go straight back in.

## How much goes through

Put a [gauge](Gauge.md) on a pipe, or link a [display board](Control-Room.md#display-board) to it: it shows how many **items a minute** went through. It counts from the moment it is there. A full gauge is 1200 items a minute.

## Sorting

Each arm of a Diamond Pipe has a colour. Right-click the pipe: there is a row for each colour. Click a slot with an item to put a picture of it
there; you keep the item. Click with an empty hand to clear it.

- What is in a row goes to the side of that colour **and nowhere else**. If there is no room, it waits and may hold up the pipe.
- Everything else goes to the sides whose rows are **empty**.

## Fluid pipes

Copper pipes carry water, steam, lava and everything else that is fluid. They hold nothing themselves: what goes in at one end is at the others at once.

[Pumps](Steam.md#pump) push into them, and [boilers](Steam.md#boiler) push steam into a pipe on **top** of them. It goes to everything the pipes touch, in
equal shares. **Machines come first**, and tanks get what is left.

A line can have up to 512 pipes in all. Use separate lines for water and steam: an empty tank takes whatever comes first. A tank on a steam line stores
steam, but it only gives it back through a [Mechanical Actuator](#mechanical-actuator).
