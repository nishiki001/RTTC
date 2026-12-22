# Water Power

Shafts carry power from a water wheel to machines. Power is measured in **Nm**. It has nothing to do with real newton metres.

## Your first saw

1. Craft a water wheel, a saw, a few wooden shafts and a bucket ([recipes](Recipes.md#shafts-and-machines)). Together that is 7 iron.
2. Place the water wheel. It is one block, but the wheel is 3 blocks high and 3 wide, so **leave the 8 blocks around it free**.
3. Let **flowing** water run along the paddles: a stream under it, or a waterfall down one side.
4. Continue the axle with shafts: click the wheel or a shaft with the next shaft and the line gets longer (sneak to place it
   sideways). Put the saw at the end. Shafts go into any side except the top and the front with the opening.
5. Right-click the saw with logs. Planks come out of the front.

**It doesn't turn?** Right-click the wheel with an empty hand and it tells you why. The usual ones:
- *Needs flowing water*: still water doesn't push.
- *Pushes it both ways*: water poured on top runs down both sides and cancels out. Wall off one side.
- *Something is in the way*: a solid block is where the paddles go.

## Parts

| Part | What it does |
|---|---|
| Shaft | Carries power in a straight line. Can stand in water |
| Gearbox | Connects all 6 sides: corners, splits and crossings |
| Clutch | A shaft that lets go while it has a redstone signal. A lever fits on a gearbox next to it |
| Water Wheel | Makes 200 Nm |
| Saw | Needs 200 Nm. 1 log → 6 planks in 3 seconds (by hand you get 4). Bamboo blocks give 3 instead of 2 |

Shafts, gearboxes and clutches come in wood and iron, and they all fit together.

## Power

- Wheels on the same shafts **add up**. Machines only use power while they work.
- **Too little power** slows all machines down equally. Nothing stops completely.
- **Too much power breaks things.** Wood takes 800 Nm, iron takes 3200. Above that, the weakest part near a wheel creaks, and
  after about 5 seconds it breaks and is lost. What counts is the power made, used or not. Four water wheels are fine on
  wood, five are not.
- Right-click any part with an empty hand to see how much power is made and used.
- Up to 512 parts can be connected.

## Automating the saw

- Logs go in by hand, by hopper from any side, or by falling on top.
- Planks go into a chest or other inventory in front of the opening. Without one they drop out.
- If the opening is blocked or the chest is full, the saw waits. A hopper underneath can also take the planks.
