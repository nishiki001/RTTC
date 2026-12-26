# Pipes

Item pipes let you watch the items go. They connect by themselves to each other and to everything with an inventory: chests, furnaces,
bloomeries, saws and so on. What a pipe is **made of** decides what it does. For water and steam there are [fluid pipes](#fluid-pipes).

| Pipe | What it does |
|---|---|
| **Stone Pipe** | Carries items 1 block a second. You can make it from the start |
| **Bronze Pipe** | Carries items 2 blocks a second |
| **Golden Pipe** | Carries items 5 blocks a second |
| **Iron Pipe** | One way: items only leave at its **solid end**. Right-click it with an empty hand or a [wrench](Gear.md#wrench) to turn it |
| **Tin Pipe** | [Shares out evenly](#sharing-out) |
| **Diamond Pipe** | [Sorts](#sorting) |
| **Extractor Pipe** | [Takes items out](#taking-things-out) of a chest or machine. Made of wood |
| **Choosing Extractor Pipe** | The same, but [only what you choose](#only-what-you-choose) |
| **Obsidian Pipe** | [Picks up](#picking-things-up) what lies on the ground |
| **Redstone Pipe** | [Gives a signal](#redstone-pipe) when something passes |
| **Provider, Storage, Request, Supplier and Crafting Pipe** | [Bring what you order](#request-pipes), from any chest to any other |

Stone and bronze pipes don't connect to each other, so two lines can lie side by side. The others connect to both.

Hoppers can push into pipes too. Machines that throw their output out of the front put it into a pipe there: saw, millstone and whatever digs or gathers, like the steam drill.

**All others keep what they make** until an extractor pipe or a hopper takes it: trip hammer, stamp mill and centrifuge, boilers with their steam, and everything with electricity. Only pumps push into a pipe by themselves.

## Taking things out

![The actuator drives the Extractor Pipe on the chest](images/item_pipes.png)

Other pipes don't pull anything out of a chest. For that you need two things:

1. An **Extractor Pipe** that touches the chest. It takes things out at its **thick end** and hands them to the pipe next to it. **Without a pipe** they go straight into whatever else it touches: a chest, a machine, a boiler. If it touches several chests, a [wrench](Gear.md#wrench) turns the thick end to the next one.
2. A **[Mechanical Actuator](#mechanical-actuator)** at a side of the Extractor Pipe. It is the engine: without it, the pipe takes nothing. Place it by clicking the pipe, and lead a shaft to it.

Only actuators put something into an Extractor Pipe: for hoppers, pumps and machines that push things out, use another pipe. With nothing to lead to it takes nothing.

Then go on with any other pipe; two Extractor Pipes don't connect to each other. For tanks there is the **Fluid Extractor Pipe**, which goes on into [fluid pipes](#fluid-pipes) and works the same way.

### Only what you choose

A **Choosing Extractor Pipe** has nine slots for **pictures** of what it should take. Right-click it, and click a slot with the item: you keep it. A [Sorting Card](#sorting-card) stands for everything of a kind. Without any picture it takes everything.

Make it out of an Extractor Pipe, a Gold Ingot and Redstone Dust, anywhere in the grid.

## Picking things up

An **Obsidian Pipe** picks up what lies on the ground **right next to it**, and sends it on into the next pipe or chest. It needs no power for that. For farms, [monster machines](Defence.md#monster-machine) and quarries that throw things on the ground.

Put a **[Mechanical Actuator](#mechanical-actuator)** at its side, and it reaches further. It then takes as many items a stroke as the actuator says:

| Force | Reaches |
|---|---|
| 200 Nm | 3 blocks |
| 400 Nm | 4 blocks |
| 800 Nm | 5 blocks |
| 1600 Nm | 6 blocks |
| 3200 Nm | 7 blocks |

- That is to every side, and at most 3 blocks up and down.
- It only takes what can go on from there. If everything is full, things stay on the ground.
- It also takes things off [conveyor belts](Conveyor-Belts.md), so keep it away from those.

## Redstone Pipe

It carries items like a Bronze Pipe, and **gives a redstone signal while something is in it**. So a lamp blinks for every stack that goes by, or a [logic plate](Logic.md#logic-plate) switches something when it does. If the signal stays on, the items can't go on: a warning that a chest is full.

Make it out of a Bronze Pipe and Redstone Dust, anywhere in the grid.

## Request Pipes

With these five you order things, and they come to you **through your ordinary pipes**. Each belongs to one chest or machine, and they find each other over any pipes in between. They need no power and no actuator, but [Circuits](Electricity.md).

| Pipe | Colour | What it does |
|---|---|---|
| **Provider Pipe** | blue | Offers what is in the chest next to it. Nothing leaves before somebody asks |
| **Storage Pipe** | cyan | Offers it as well, and also **takes in whatever comes along without an address** |
| **Request Pipe** | pink | Right-click it to **order**. It comes into the chest next to it, or into one at another Request Pipe |
| **Supplier Pipe** | violet | **Always keeps** so much of something in a chest or machine |
| **Crafting Pipe** | green | Has things **made** by the machine next to it |

![A store, a provider, two workbenches and a furnace with Crafting Pipes, and a Request Pipe at the right](images/request_pipes.png)

**The smallest one:** a chest with a Provider Pipe, some Bronze Pipes, and a Request Pipe on another chest.

- What is on order has an **address**. It takes the shortest way, past all other chests, and never gets lost: if you break a pipe on the way, it goes to a Storage Pipe or drops, and the same is sent again.
- If the chest is full, the order waits, and goes on when there is room.
- Iron Pipes stay one way for it too. Diamond and Tin Pipes just let it through.
- The whole network must be loaded, or it waits. It has up to 2048 pipes.
- For long ways take Golden Pipes in between.

### Provider and Storage Pipe

**4 Provider Pipes**

| | | |
|---|---|---|
| Bronze Pipe | Redstone Dust | Bronze Pipe |
| Redstone Dust | Lapis Lazuli | Redstone Dust |
| Bronze Pipe | Redstone Dust | Bronze Pipe |

For **4 Storage Pipes** put a Chest in the middle instead, for **4 Supplier Pipes** a Hopper.

They work on chests, barrels and [crates](Crates.md), and on anything else that a hopper could empty. Things without an address, say from your [quarry](Electricity.md#quarry), go **first to a store that has some of their kind already**, then to any that has room.

### Ordering

A **Request Pipe** is a Bronze Pipe, a Circuit and a Book, anywhere in the grid. Put it on a chest and right-click it:

![Four orders are on their way](images/request_screen.png)

- You see **everything** in the chests with Provider and Storage Pipes, without what is on order already. Type a name into the **search**.
- **Click** something, say how many, and press Order.
- **To another chest:** the button "To the chest here" goes through all Request Pipes on the same pipes, the nearest first. So one place to order is enough, and things go to the workshop, the furnace room or the train station. Give a chest a **name** on an anvil before you put it down, and you see that instead of where it stands. For a stock that anybody can take from again, put a Storage Pipe on the same chest.
- What has a **green +** can be made. If something is missing for it, it tells you what, and nothing starts.
- At the left are your orders, up to 6 at a time. The small button next to one cancels it. An order that went to another chest is listed there.

### Supplier Pipe

Right-click it, and click a slot with as many of something as there should always be: 64 coal for a boiler, 16 of each block for a [Builder](Electricity.md#blueprint-and-builder). A right click makes it one more, or with an empty hand one less. It looks every 2 seconds and orders what is missing. What can be made is made.

### Crafting Pipe

A Bronze Pipe, a Circuit and a Crafting Table, anywhere in the grid. There are two ways to use it:

- **At the front of an [Automatic Workbench](Water-Power.md#automatic-workbench)**, where the result comes out. Lay out the recipe in the workbench once, and you are done. Tools that stay in the workbench, like the hammer, you put in yourself.
- **On any other machine**, for example a furnace or a macerator. Right-click the pipe: at the left you say what the machine takes for one round, at the right what comes out. Click with as many as it is, as with the Supplier Pipe. Fuel and power are up to you.

The pipe fetches the ingredients, up to 16 rounds ahead, and takes back what is made. **If an ingredient can be made as well, that is made first**, so chests can start with logs. Only exactly the things that you laid out count: a recipe with oak planks doesn't take birch.

What is left over, like the last planks of a log, goes to a Storage Pipe, or stays in the Crafting Pipe until somebody needs it.

## Covers

![Bricks and glass over a pipe in a wall, planks over a cable](images/covers.png)

**A thin plate that looks like a block**, for one side of a pipe or cable. An **Iron Plate and any whole block** make **8 Covers** of that block: stone, planks, bricks, glass and so on, only nothing that has something inside.

- **Right-click** a side of an item pipe, a fluid pipe, a cable or a redstone cable with it. You can walk on it, and a covered bare cable can't hurt you from there.
- **A covered side is closed.** Nothing connects there, so two pipes of the same kind can lie next to each other. **Sneak** and click on an arm to put the cover at its end.
- A **[Wrench](Gear.md#wrench)** takes a cover off again. If you break the pipe, you get its covers back. If you put a better pipe in its place, they stay.
- Things with a screen, like a [Diamond Pipe](#sorting), still open through a cover.

## Mechanical Actuator

Its **mouth** drives an Extractor Pipe or an Obsidian Pipe. It turns its mouth to the block you click when you place it.

It can also do without the pipe: then it pulls things out of what its mouth touches and pushes them out at the **other end**, into a pipe or straight into another inventory. That is handy next to [rails](Trains.md#stations),
where it empties and fills carts. Both ways work for items and for fluids.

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
- It takes what a hopper could take: from a furnace, bloomery or crucible the finished metal, if it sits **underneath**. At the top or side of a
  furnace it would pull out the ore or the fuel.

## Where items go

1. Into an inventory next to the pipe, if one has room for them. So the **first chest fills up first**.
   Our machines take only what they can use. Furnaces take anything, as they do from a hopper.
2. Otherwise on into another pipe. At a junction they pick one at random.
3. At a dead end they turn round, after a short wait that gets longer each time.

Items never fall out. When everything is full, they wait in the pipes, up to 8 stacks in each, and the actuator stops. Break a pipe and you get what
is in it.

Don't let any pipe but the Extractor Pipe touch the chest you take from, or items go straight back in.

## How much goes through

Put a [gauge](Gauge.md) on a pipe, or link a [display board](Control-Room.md#display-board) to it: it shows how many **items a minute** went through. It counts from the moment it is there. A full gauge is 1200 items a minute.

## Sharing out

![One line of ore for three furnaces](images/tin_pipe.png)

Other pipes fill the first chest before the next one gets anything. A **Tin Pipe** splits what comes in into **equal parts for all its other sides**, pipes and inventories alike. So a row of furnaces, coke ovens or boilers gets its coal at the same time.

- A single item goes to one side after the other.
- A side that is full gets nothing, and the others share its part.
- For a row of machines, put a Tin Pipe behind each. The first one keeps a part and hands on the rest, so fewer reach the end. With **one Tin Pipe in the middle** and a line to each machine, everybody gets the same.

## Sorting

Each arm of a Diamond Pipe has a colour. Right-click the pipe: there is a row for each colour. Click a slot with an item to put a picture of it
there; you keep the item. Click with an empty hand to clear it.

- What is in a row goes to the side of that colour **and nowhere else**. If there is no room, it waits and may hold up the pipe.
- Everything else goes to the sides whose rows are **empty**.

### Sorting Card

![Enchanted gear, other gear, food and the rest each go into a chest of their own](images/sorting-card.png)

| | | |
|---|---|---|
| | Paper | |
| Paper | Redstone Dust | Paper |
| | Paper | |

**A picture for everything of a kind.** Makes 4. Right-click with it in your hand to choose the kind, and sneak to go back. Then click with it on a filter: in a Diamond Pipe, a [Robot Arm](Electricity.md#robot-arm), a [Loading Station](Trains.md#loading-station) or a [Watcher](Logic.md#watcher). You keep the card.

| Kind | What it is |
|---|---|
| Enchanted | enchanted things and books: for the [Engraver](Experience.md) |
| Worn | what is damaged |
| Gear | all tools, weapons and armour |
| Ores | ores and raw metals |
| Metals | ingots and nuggets |
| Food | what you can eat |
| Plants | seeds, crops, saplings and flowers |
| Fuel | what burns in a furnace |
| Blocks | what you can place |

In a Diamond Pipe an item's own picture is stronger than a card. If several cards fit, the one that is **higher in this table** counts: an enchanted sword goes to Enchanted, a plain one to Gear.

## Fluid pipes

![Water flows from one tank to the other](images/fluid_pipes.png)

**Pipes for items and a little [beeswax](Bees.md) make pipes for fluids:** water, steam, lava and everything else. The wax is the thin **pale yellow line** along their edges. They hold nothing themselves, but the first of it takes a while to the other end: you see it run. A line that nobody pushes into for five seconds is empty again.

| | Carries at most | Runs | Enough for |
|---|---|---|---|
| **Stone** | 20 mB a tick, 400 a second | 4 blocks a second | two small boilers |
| **Bronze** | 50 mB a tick, 1000 a second | 7 blocks a second | a [large boiler](Steam.md#large-boilers) of bronze, and every steam machine on it |
| **Golden** | 200 mB a tick, 4000 a second | 10 blocks a second | two [steam turbines](Nuclear.md#steam-turbine) |
| **Diamond** | as much as gold | at once | [sorts](#diamond-fluid-pipe) |
| **Titanium** | 1000 mB a tick, 20 buckets a second | 20 blocks a second | whatever you have |

- **The weakest pipe of a line decides for all of it.** So don't mend a golden line with bronze.
- The limit is for everything together that goes into one line. Two lines side by side carry twice as much. Stone and bronze don't connect to each other, so they can lie next to each other.
- Hold a pipe over a slot to read its limit. A [Line Tester](Gear.md#line-tester) tells you that of a whole line.

Eight Stone, Bronze or Golden Pipes with a Beeswax in the middle make eight for fluids. The best is made like a pipe for items:

**8 Titanium Fluid Pipes**

| | | |
|---|---|---|
| | Beeswax | |
| Titanium Plate | Glass | Titanium Plate |

 You can **see what flows** through the holes in
their walls; some seconds after the last of it they look empty again.

[Pumps](Steam.md#pump) push into them. Out of [boilers](Steam.md#boiler), tanks and machines a [Fluid Extractor Pipe](#taking-things-out) takes it. It goes to everything the pipes touch, in
equal shares. **Machines come first**, and tanks get what is left.

A line can have up to 512 pipes in all. Use separate lines for water and steam: an empty tank takes whatever comes first. A tank on a steam line stores
steam, but it only gives it back through a [Fluid Extractor Pipe](#taking-things-out) or a Mechanical Actuator.

## Diamond Fluid Pipe

**Sorts fluids**, as the Diamond Pipe sorts items: a Diamond Pipe and a Beeswax, anywhere in the grid. Right-click it. Each side has a colour, and in the screen a row of that colour. **Click a row with a full bucket**, and that fluid goes to that side and nowhere else. You keep the bucket. Every other fluid goes to the sides whose rows are empty.

- So the four products of a [Distillation Tower](Oil.md#distillation-tower) can share one line and part at the end of it.
- If a side is full, only its own fluid has to wait.
- It joins no lines: each side counts for itself.

## Fluid Valve

![One valve open, one shut, and one for the overflow](images/fluid_valve.png)

| | | |
|---|---|---|
| | Lever | |
| Copper Plate | Bronze Fluid Pipe | Copper Plate |

**Decides what flows where.** Put it between two fluid pipes, or right in front of a machine or tank. It lets water, steam and everything else through **only the way its arrow points**: away from the pipe that you clicked. A [wrench](Gear.md#wrench) turns it.

- **Right-click** opens and shuts it. The wheel is **green** while it is open and **red** when it is shut.
- A **redstone signal turns it round**: it shuts an open one, and opens one that you have shut.
- **Sneak and right-click** makes it an **overflow**, with a blue arrow. Then it only lets through what no machine and no tank before it wants. So the boiler gets its water first, and what is left goes to the garden.
- It joins no lines: each side counts its 512 pipes for itself.

## Fluid Spout

![Gravel comes out of the chest at the left, and asphalt drops into the one below](images/fluid_spout.png)

| | | |
|---|---|---|
| Copper Plate | Bronze Fluid Pipe | Copper Plate |
| Copper Plate | Bucket | Copper Plate |
| Iron Plate | Iron Plate | Iron Plate |

**Where pipes for fluids and pipes for items meet.** It needs no power. Things go in and come out by hand, hopper or [pipe](#where-items-go), and it does two of them a second.

- **It fills** whatever holds a fluid: buckets, glass bottles with water or a [potion](Potions.md), and the tanks of tools and suits. A tool stays until it is full.
- **It pours.** Every recipe with a full bucket in the middle and **8 of the same around it** works in here without any bucket: planks and creosote become **Treated Planks**, gravel and tar **[Asphalt](Oil.md)**. It takes 8 items and one bucket of fluid at a time.
- **It empties**, when you press the button on its screen. What comes out goes into the pipes and tanks that touch it.
- What it can't fill any further goes through, so nothing gets stuck.
