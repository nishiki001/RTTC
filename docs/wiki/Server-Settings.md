# Server Settings

A few switches for whoever runs a server. They are in the file `config/rttc-server.toml` in the folder of the server (or of the game, when you play alone), and all of them are on at first. A copy of it in the folder `serverconfig` of a world counts for that world only.

- `blastsBreakBlocks`: whether [mining charges, nukes](Explosives.md), [laser satellites](Defence.md#laser-satellite) and [reactors](Nuclear.md) that melt down break blocks. Without it they only hurt.
- `trainsLoadChunks`: whether running [trains](Trains.md) keep the land around them loaded. Without it they stop where nobody is near.
- `worldAnchors`: whether [World Anchors](Gear.md#world-anchor) work.
- `terraformers`: whether [Terraformers](Terraformer.md) may change the land.

## Setting up a server

1. Install a NeoForge server for Minecraft 1.21.1, version 21.1.267 or newer.
2. Put the RTTC jar in its folder `mods`. Every player needs the same jar.
3. Write `level-type=rttc\:classic` in `server.properties` **before the first start**. See [Classic World](Classic-World.md). RTTC is meant to be played in a Classic world. Without this line you get Minecraft's default world, which has not been tested.
