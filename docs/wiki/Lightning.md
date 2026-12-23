# Lightning

**A thunderstorm is a power plant that needs no fuel.** It is over quickly, though, and each strike even quicker.

## Lightning Tower

![The three towers](images/lightning_towers.png)

| | | |
|---|---|---|
| Steel Plate | Copper Coil | Steel Plate |
| Copper Coil | Accumulator | Copper Coil |
| Steel Plate | Machine Casing | Steel Plate |

![Lightning Tower](images/structures/lightning_tower.png)

This block goes into the foot of a tower of [Steel Beams](Factory.md). A right-click shows what is still missing, and its pages in JEI show every layer. There are three sizes:

| | Height | Steel Beams | Coils | A strike brings, with perfect coils |
|---|---|---|---|---|
| Small | 12 blocks | 59 | 8 | 1.5 MJ |
| Medium | 21 blocks | 128 | 17 | 5 MJ |
| Large | 33 blocks | 218 | 26 | 12 MJ |

A **Lightning Rod** goes on the very top. The coils are the same as in an [alternator](Electricity.md#alternator), and you can mix them: Copper Windings keep 75% of a strike, Gold Windings 85%, Superconducting Windings 98%.

### How often lightning strikes

Only in a **thunderstorm**, and only with **free sky** above the tip. The higher the tip, the more often:

| Tip above the sea | One strike about every |
|---|---|
| 0 blocks | 45 s |
| 100 blocks | 35 s |
| 200 blocks or more | 25 s |

So a hill is a good place. Within **64 blocks only the highest tower** draws lightning; a second one next to it gets nothing. A [Storm Rocket](Weather-Rockets.md) brings a storm when you need one, and a [weather station](Weather-Rockets.md#weather-station) says when the next one comes.

### Catching a strike

**A strike lasts for 2 seconds. What nobody has used or stored by then goes into the ground.** It comes out of the tower's block with 1000 V.

- Ordinary cables take at most **1 MW** out of it, so 2 MJ of a strike. That is enough for all that the small tower brings, but not for the others.
- An accumulator only takes 2 kW. You need many of them, or something hungry that is waiting for the storm.
