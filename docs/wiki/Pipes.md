# Pipes

Pipes carry items, and you can watch them go. They connect by themselves to each other and to everything with an inventory: chests, furnaces,
bloomeries, saws and so on.

- **Extractor Pipe:** pulls items out of the inventories next to it, 8 a second. A **redstone signal stops it**. It takes what a hopper
  could take: from a furnace, bloomery or crucible the finished metal, if it sits **underneath**. At the top or side of a furnace it would pull out
  the ore or the fuel. It never puts anything into an inventory itself, so there must be a normal pipe at the other end.
- **Item Pipe:** carries them on, 2 blocks a second.

Hoppers can also push into pipes, and machines that throw their output out of the front put it into a pipe there: saw, millstone, trip hammer and
steam drill.

## Where items go

1. Into an inventory next to the pipe, if one has room for them. So the **first chest fills up first**.
   Our machines take only what they can use. Furnaces take anything, as they do from a hopper.
2. Otherwise on into another pipe. At a junction they pick one at random.
3. At a dead end they turn round, after a short wait that gets longer each time.

Items never fall out. When everything is full, they wait in the pipes, up to 8 stacks in each, and the extractor stops. Break a pipe and you get what
is in it.

To keep the chest you take from out of the way, don't let a normal pipe touch it, or items go straight back in.
