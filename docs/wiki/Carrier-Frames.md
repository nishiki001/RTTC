# Carrier Frames

![A harvester on frames goes over a field, along its rail](images/carrier.png)

**Whatever you build on frames slides along a rail as one**: walls, doors, whole rows of machines, with everything that is inside them. For it you need steel and a little [electricity](Electricity.md).

**8 Carrier Frames**

| | | |
|---|---|---|
| Treated Planks | Steel Plate | Treated Planks |
| Steel Plate | | Steel Plate |
| Treated Planks | Steel Plate | Treated Planks |

**16 Carrier Rails**

| | | |
|---|---|---|
| Steel Plate | Steel Plate | Steel Plate |
| Treated Planks | Treated Planks | Treated Planks |
| Steel Plate | Steel Plate | Steel Plate |

**Carrier Motor**

| | | |
|---|---|---|
| Steel Plate | Carrier Frame | Steel Plate |
| Carrier Frame | Electric Motor | Carrier Frame |
| Steel Plate | Circuit | Steel Plate |

## How It Works

1. Build a skeleton out of **frames**. They hold on to each other.
2. Put your machines against it. **Every block that touches a frame comes along.** What only touches another block stays behind, so each one needs a frame next to it.
3. Lay a line of **Carrier Rails** next to it, from where it starts to where it should stop. They stay where they are. They lie the way you look, and one that you put at the end of another goes on with it. They can go up and down, too.
4. Put a **Carrier Motor** on the **side of the rail**, so that it also touches a frame. The arrow shows where it goes, always along the rail: the way you look when you place it. A button on its screen turns it around.
5. Give the motor power and a **redstone signal**. Everything moves **one block a second** while the signal lasts, and stops **at the end of the rail**. A lever on the motor goes along with it.

- A step takes **10 J for each block**, so 100 blocks need 1 kW. The motor stores 20 kJ, runs on 100 V, and moves up to **512 blocks**. An [accumulator](Electricity.md#accumulator) with a cable to the motor can come along, too.
- Frames **don't hold on to natural ground**: dirt, stone, sand, ores, logs and leaves. So you can build on the ground, and nothing gets torn out.
- Who stands on it rides along. Plants and water in front give way.
- **There and back:** press **Without a signal** on the motor's screen, and it comes back when the signal ends, to the other end of the rail. So one motor and one lever are enough for a gate. To stop before the end of the rail, let a [Watcher](Logic.md#watcher) look for a certain block.

## When It Doesn't Move

Right-click the motor. It says which block is the reason, and where, and that block sparks.

- **The rail ends**, or there is none that touches the motor from the side and goes the way of the arrow. Only the motor needs it, the frames don't.
- **Something solid is in the way.** It never breaks anything by itself. [Block Breakers](Water-Power.md#block-breaker-and-block-placer) in front can do that.
- **It can't be moved:** large machines of many blocks and their hatches, [power lines](Electricity.md#power-lines) and other ropes, and what is linked to a place, such as a [quarry](Electricity.md#quarry), a [relay](Electricity.md#relay) or a [World Anchor](Gear.md#world-anchor). A piston that is out can't, either.
- **Two motors pull against each other.** Switch one of them off.
- **Links are lost:** a workbench or display board that was linked to a chest on the frames looks for it at the old place. Link it again.
- **The land there isn't loaded.** It waits until somebody comes near.

Cables, pipes and shafts let go of their neighbours when they leave, and connect to whatever they come to. So a machine on frames can go from one [pipe](Pipes.md) to the next.

## Ideas

- **A gate:** iron blocks **in front of** the wall, frames behind them, and the rail behind those, exactly as long as the gate slides. One motor that comes back without a signal opens and shuts it. Keep the frames one block away from the wall, or they take the wall along.

![The gate from behind](images/carrier_gate.png)

- **A lift for a whole room**, up and down along a rail in the wall of its shaft.
- **A harvester:** a row of frames mows a field along a rail at its edge, because plants give way and drop what they have. An [Obsidian Pipe](Pipes.md#picking-things-up) with a chest on the frames picks up what falls next to it. You have to sow again.
- **A bridge** that comes out of the bank when you need it.
