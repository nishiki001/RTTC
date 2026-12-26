# Potions

**Potions by the bucket, through pipes, and in the air.** A brewing stand makes three bottles and wants you beside it for every ingredient. The Brewing Vat does a whole recipe by itself, and the Vaporizer gives a whole room the effect without a bottle.

## Brewing Vat

![A Brewing Vat with a tank beside it](images/brewing_vat.png)

| | | |
|---|---|---|
| Glass | Brewing Stand | Glass |
| Circuit | Machine Casing | Circuit |
| Iron Plate | Iron Plate | Iron Plate |

It needs **1 kW with 100 V**, water, and no blaze powder.

1. **Show it the recipe:** click the blue slots on its screen with the ingredients, in the order in which they go into a brewing stand. Up to four, for example nether wart, sugar and redstone for a long potion of swiftness. The line below says what it makes.
2. **Put in the ingredients.** Each goes into its own slot, so a hopper or a pipe can bring them all mixed up.
3. **Water** comes by bucket, or by a [fluid pipe](Pipes.md#fluid-pipes) at the top, the bottom, the front or the back.

![The screen of a Brewing Vat](images/brewing_vat_screen.png)

**One of each ingredient and a bucket of water make a bucket of potion**, which is **four bottles**. Each ingredient takes 5 seconds.

- **The potion waits at the left and right** for a [Fluid Extractor Pipe](Pipes.md#taking-things-out), which leads to a [tank](Tanks.md) or a Vaporizer. Potions that aren't the same never mix.
- **Bottles and arrows:** put glass bottles in the last slot, and it fills one a second. Or put in arrows: a bottle's worth is enough for **8 tipped arrows**, without dragon's breath.
- It knows every recipe that a brewing stand knows, those of other mods as well. Only gunpowder and dragon's breath don't work: they change the bottle and not the potion.
- A redstone signal stops it.

## Glowcap and the Potion of Haste

![Glowcaps on a mushroom island](images/glowcap.png)

**An orange mushroom that glows.** It only grows in **mushroom fields**, on mycelium, and it is the reason to look for such an island in the ocean.

| Brew | Into | You get |
|---|---|---|
| Glowcap | an awkward potion | **Potion of Haste**: you dig and hit faster, for 3 minutes |
| Redstone Dust | a Potion of Haste | 8 minutes |
| Glowstone Dust | a Potion of Haste | **Haste II**, 90 seconds |

With a [Vaporizer](#vaporizer) in your mine or workshop, everybody there digs faster for as long as the tank lasts. In the Brewing Vat the recipe is Nether Wart, Glowcap and Glowstone Dust.

- **Grow it at home:** take mycelium with you, with a tool that has Silk Touch, and plant one on it. It spreads slowly, in any light, up to five close together, so give each group some room. Bone meal does nothing.
- Mycelium spreads over dirt beside it by itself, if there is light.

## Vaporizer

![A Vaporizer at work](images/vaporizer.png)

| | | |
|---|---|---|
| Iron Bars | Iron Bars | Iron Bars |
| Circuit | Machine Casing | Circuit |
| Iron Plate | Bronze Fluid Pipe | Iron Plate |

**Whoever is within 8 blocks has the effects of the potion in it**, for as long as they stay and 10 to 15 seconds longer. The potion comes from a pipe or from a vat right beside it, on any side. It needs **200 W with 100 V**, and only while a player is near.

A button on its screen says for whom it is:

| For | Good for |
|---|---|
| **Everybody** | a workshop with swiftness, a mine with night vision, a lava pool with fire resistance |
| **Players** | strength or regeneration where you fight, without helping the monsters |
| **Monsters** | slowness, weakness or poison on a wall or in a monster farm |

- **It takes about as much as if everybody in it drank the potion.** A bottle of swiftness lasts one player 3 minutes, so a full tank of 4 buckets lasts 48 minutes. With ten zombies in it that is less than five.
- **Healing and harming don't work**, nor anything else that does everything at once.
- A redstone signal stops it, so a [player detector or a clock](Logic.md) can switch it on when it is needed.
