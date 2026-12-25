# Storage Crates

| | | |
|---|---|---|
| Oak Planks | Oak Planks | Oak Planks |
| Oak Planks | Chest | Oak Planks |
| Oak Planks | Oak Planks | Oak Planks |

A crate holds **one kind of item, but a lot of it**, and shows on its front what it is and how many. Made for cobblestone, coal and everything else that fills chests.

| Crate | Made from | Holds |
|---|---|---|
| Wooden Crate | 8 Planks around a wooden chest | 32 stacks |
| Copper Crate | 4 Copper Plates around a Wooden Crate | 64 stacks |
| Iron Crate | 4 Iron Plates around a Copper Crate | 128 stacks |
| Bronze Crate | 4 Bronze Plates around an Iron Crate | 256 stacks |
| Steel Crate | 4 Steel Plates around a Bronze Crate | 512 stacks |
| Diamond Crate | 4 Diamonds around a Steel Crate | 2048 stacks |

The bigger one keeps what was in the smaller one, so you can upgrade a full crate.

## On the front

![Crates show what is in them](images/crates.png)

- **Right-click** puts in what you hold. With an **empty hand** it puts in everything of that kind that you carry.
- **Left-click** takes out a stack, **sneak and left-click** a single item.
- **Sneak and right-click with an empty hand** locks the crate: it stays with its kind also when it is empty, and the number turns golden. Good for sorting.
- **The same once more, and it burns what is too much**: the number turns red, and when the crate is full, whatever pipes and machines bring of its kind goes up in smoke. So cobblestone never holds up a quarry over night. What you put in by hand is safe. A third time unlocks it.

To break a full crate, hit it from **another side**. It keeps everything inside, and you can carry it away.

## With machines

Hoppers, [pipes](Pipes.md) and machines put in and take out at every side. A comparator and a [gauge](Gauge.md) show how full it is. Crates don't fit into crates or shulker boxes.

## Hand Truck

![A Hand Truck with a chest on it, next to a row of chests](images/hand_truck.png)

| | | |
|---|---|---|
| Leather | | Leather |
| Iron Ingot | | Iron Ingot |
| Iron Plate | Iron Plate | Iron Plate |

**Moves a chest without emptying it.**

- **Right-click a chest** with it, and the chest is on the Hand Truck, with **everything in it**. Right-click the ground, or another block, to set it down there. It looks at you.
- **You are slow** as long as you have a loaded one with you, wherever it is in your inventory.
- It takes chests, barrels, crates, tanks, kegs, furnaces, hoppers, beehives, boilers, and small machines that work by themselves, like the saw, the millstone or the macerator. Of a double chest it takes one half.
- A loaded one doesn't go into a shulker box, and it can't take a chest that has a loaded one in it.

## Store Desk

| | | |
|---|---|---|
| Iron Plate | Book | Iron Plate |
| Chest | Crafting Table | Chest |
| Oak Planks | Oak Planks | Oak Planks |

![Everything in the store, and a recipe at the left](images/store_desk.png)

Shows **everything in the chests and crates that you connect to it**, up to 128 blocks, and needs no power. Chests that touch the desk itself belong to it at once. For all others, lead a **Storage Cable** to a **Storage Interface**: every chest and crate that touches the interface belongs to the desk, but not the ones behind them. A double chest counts as a whole.

It takes chests of all metals, barrels, crates and shulker boxes, but no machines and no Ender Crates. Interfaces may also touch the desk or each other without any cable. A line has up to 512 pieces.

**12 Storage Cables**

| | | |
|---|---|---|
| Leather | Leather | Leather |
| Copper Plate | Copper Plate | Copper Plate |
| Leather | Leather | Leather |

**2 Storage Interfaces**

| | | |
|---|---|---|
| Oak Planks | Iron Plate | Oak Planks |
| Iron Plate | Storage Cable | Iron Plate |
| Oak Planks | Iron Plate | Oak Planks |

![A desk, its cable and two interfaces between chests](images/storage_cable.png)

- **Click** takes a stack, **right-click** half of one, **shift-click** puts it straight into your inventory. With something in your hand, a click puts it in, and a right-click one of it.
- **Shift-click** in your inventory puts things into the store: first to their own kind, then where there is room. An empty crate stays free until you fill it yourself.
- Type a name into the **search** at the top.
- **The crafting grid at the left fills itself again** out of the store. Shift-click the result for a stack of it. With JEI, the + button of a recipe lays it out.
- When you close it, what is left in the grid goes back.

## Quantum Storage Device

![A cube of glass full of storage units, with a workbench at its side](images/qsd.png)

The **QSD** is the big store for late in the game: a cube of glass with racks of storage units inside, that also has things made for you. Its screen is the one of the Store Desk.

![What to build](images/structures/quantum_storage.png)

- The cube is **5, 7 or 9 blocks** along each edge. Its **edges are Machine Casing**, its walls glass, Reinforced Glass or Machine Casing. The **Quantum Storage Terminal** goes into the middle of the front, one above the bottom.
- Inside, put as many **Storage Units** as you like, anywhere. Each has room for **8192 items and 64 kinds**. The small cube holds up to 27 of them, the middle one 125, the large one 343.
- Hatches and ports go anywhere into the walls, but not into the edges.
- Putting things in and taking them out by hand needs no power. The hatches and ports need **5 kW with 100 V**, through an [Energy Hatch](Electricity.md).

**Quantum Storage Terminal**

| | | |
|---|---|---|
| Titanium Plate | Moon Crystal | Titanium Plate |
| Circuit | Store Desk | Circuit |
| Titanium Plate | Ender Pearl | Titanium Plate |

**Storage Unit**

| | | |
|---|---|---|
| Steel Plate | Glass | Steel Plate |
| Glass | Circuit | Glass |
| Steel Plate | Glass | Steel Plate |

**In and out**

- An **Item Hatch** takes in whatever pipes bring.
- An **Export Port** (Item Hatch and Circuit) sends things out, into the pipe or chest in front of it. Right-click it and put pictures of what you want into its slots; it goes on as long as there is some.
- A [Builder](Electricity.md#blueprint-and-builder) right in front of an Export Port **builds straight out of the storage**. What is missing it has made, if there is a workbench for it. Its pictures can stay empty for that.

![A Builder puts up an Electrolysis Hall out of the storage](images/qsd_builder.png)


With a [Storage Tablet](Gear.md#storage-tablet) in your pocket, the stack in your hand **fills up from the storage by itself**, wherever you build.

**Having things made**

![31 planks are on order](images/qsd_order.png)

1. Put a **Crafting Port** (Export Port and Crafting Table) into the wall.
2. Set up an [Automatic Workbench](Water-Power.md#automatic-workbench) with the recipe, and turn it.
3. Click the port and the workbench with a **Linking Tool**.
4. Lead a pipe from the port to the workbench, and another one from the front of the workbench to an Item Hatch of the cube. Right next to the port, the workbench needs no pipe. For a long way take golden pipes: they are five times as fast as stone ones, and the cube sends the ingredients for at most 16 crafts ahead.
5. What it makes now has a **green +** in the terminal. **Middle-click** it, say how many, and press Make.

![Make some, or always keep that many](images/qsd_keep.png)

- One port is for one workbench. If a recipe needs something that another port can make, that is made first, so chests can start with logs.
- It takes **one order at a time**, and tells you what is missing. Below the grid you see how far it is, and can cancel it. What is already on its way still comes back.
- **Keep** instead of Make: it always has that many, and makes more by itself when there are less. The plus is yellow then. Your own orders come first, and it never uses up what it should keep itself. Keep 0 ends it, and so does Cancel while it refills.
- Only exactly the things that you laid out count: a recipe with oak planks doesn't take birch.
- Tools that stay in the workbench, like the hammer, you put in yourself.

**If you break the terminal, everything stays in it**, also as an item. It can't be blown up or burn. If you take out Storage Units, nothing gets lost either, but nothing new goes in until there is room again. Without a whole cube it stays closed.

## Ender Crate

| | | |
|---|---|---|
| Steel Plate | Ender Pearl | Steel Plate |
| Ender Pearl | Chest | Ender Pearl |
| Steel Plate | Ender Pearl | Steel Plate |

**All Ender Crates of the same colour have the same 27 slots**, wherever they are, also in other dimensions and [on the Moon](Moon.md). Right-click one with a dye to change its colour, so there are 16 of these stores. Everybody in the world shares them.

[Pipes](Pipes.md) and hoppers work: put the loot of a far quarry into a red one, and take it out of another red one at home. Taken down, a crate keeps its colour, and nothing is lost: the things aren't in the block.

## Ender Tank

| | | |
|---|---|---|
| Steel Plate | Ender Pearl | Steel Plate |
| Ender Pearl | Glass Tank | Ender Pearl |
| Steel Plate | Ender Pearl | Steel Plate |

The same for liquids: **16 buckets for each colour**. An empty hand tells what is in it. Its colours have nothing to do with those of the crates.
