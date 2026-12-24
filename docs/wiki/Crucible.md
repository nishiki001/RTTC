# Crucible

The crucible melts copper and tin together into **bronze**. It's a wide, low hearth of adobe with an iron pot in the middle, and it
gets hot enough only with **two bellows on a [windmill](Wind-Power.md)**. Later there is a better one that runs on steam, the [Steam Crucible](Steam.md#steam-crucible).

## Build it

![Crucible](images/structures/crucible.png)

You need **16 Adobe Bricks blocks, 1 Crucible Lining and 1 Crucible block** ([recipes](Recipes.md#crucible)). `A` is Adobe Bricks, `L` is
the lining, `C` is the Crucible block. The space above the lining stays empty.

| Layer 1 (ground) | Layer 2 (top) |
|---|---|
| `A A A` | `A A A` |
| `A A A` | `A L A` |
| `A C A` | `A A A` |

The mouth of the Crucible block must face outwards. Right-click it to see what is missing, just like the [bloomery](Bloomery.md#build-it).

## Make it hot

![Two bellows on one windmill](images/windmill.png)

1. Swap **two bricks** in the **bottom layer** for [Air Hatches](Water-Power.md#bellows), at the sides or the back, with the grates outwards. Put
   **bellows** against each grate.
2. Drive both from a windmill. They need 200 Nm together, and 2 rad/s. A water wheel turns too slowly: the bellows then stand still, and
   tell you so when you right-click them.
3. Right-click the Crucible block. Put 3 **copper** and 1 **tin** in the two slots left of the arrow, in any order, and **charcoal** in the slot under
   the fuel bar.
4. Click the flame icon with a fire starter or flint and steel.

The thermometer on the right shows the heat. Metal melts at the notch, at 1000 °C.

| Fire with | Gets to |
|---|---|
| No bellows | 600 °C |
| One | 800 °C |
| Two or more | 1200 °C |

From cold it takes about 25 seconds to get hot enough. Then you can see the molten metal in the pot.

## Good to know

- **3 copper + 1 tin = 2 bronze**, every 40 seconds. Two ingots are lost: the crucible is a simple machine. The
  [Steam Crucible](Steam.md#steam-crucible) makes **3**.
- A charcoal burns for a minute, hot or not. So get the windmill going before you light it, and fill in a lot of metal at once.
- When the wind drops and the bellows stop, it stays hot for a while. If it gets too cold, the work waits and goes on later.
- It goes out when it runs out of metal or charcoal, when there is no room for more bronze, or when a wall is broken. It then cools down slowly, and for a minute it lights again by itself when it gets what it was missing.
- Hoppers work: one pointing into the mouth adds copper, tin and charcoal, and one under the Crucible block takes the bronze.
- Bronze is for [steam](Steam.md) machines and for the [bronze chest](Recipes.md#metal-chests).
