# Bloomery

The bloomery turns raw iron or iron ore into iron ingots. It's a small tower, 3 wide, 3 deep and 4 high, with a solid base,
hollow above it and open at the top.

## Build it

![Bloomery](images/structures/bloomery.png)

You need **28 Adobe Bricks blocks and 1 Bloomery block** ([recipes](Recipes.md#bloomery)). `A` is Adobe Bricks, `B` is the Bloomery
block, `.` stays empty.

| Layer 1 (ground) | Layers 2 and 3 | Layer 4 (top) |
|---|---|---|
| `A A A` | `A A A` | `. A .` |
| `A A A` | `A . A` | `A . A` |
| `A B A` | `A A A` | `. A .` |

- The mouth of the Bloomery block must face **outwards**. It does if you stand outside when you place it.
- Any side will do.
- With [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) installed, point at the Bloomery in your inventory or in
  JEI's list and press **U**. The tab with the Adobe Bricks shows the tower in 3D. Drag to turn it, and click the button to step through the layers.
- **Not finished?** Right-click the Bloomery block. Green sparkles show where bricks are missing, and smoke shows what is
  in the way inside.

## Use it

1. Right-click the Bloomery block to open it.
2. Put **raw iron** (or iron ore) in the slot left of the arrow.
3. Put **charcoal** in the slot under the fuel bar. It moves into the bar, which holds 16. Coal doesn't work.
4. Pick up a [fire starter](Recipes.md#fire-starter) or flint and steel and **click the flame icon** with it. A fire starter
   can fail, so click again.

- **1 raw iron + 1 charcoal = 1 iron ingot**, every minute. [Bellows](Water-Power.md#bellows) with an Air Hatch halve the time.
  The [Steam Bloomery](Steam.md#steam-bloomery) is faster still and saves charcoal.
- You can add more while it burns. It goes out when it runs out of iron or charcoal, when 64 ingots are waiting, or when a
  wall is broken.
- **The embers stay hot for a minute.** If it has what it was missing before they are cold, it lights again by itself. After that
  you have to light it again.
- If you break the Bloomery block, everything in it drops, but a charcoal that was already burning is lost. Use a pickaxe, or
  the block itself won't drop.
- It pauses if part of the tower is in an area that isn't loaded.
- Hoppers work: one pointing into the mouth adds raw iron and charcoal, and one under the Bloomery block takes the ingots.
