# 6. The Atom and the Moon

**The goal: more power than you can use, and then a use for it.**

## The idea: heat without fire

A reactor is a boiler without coal. **Fuel rods** make heat, **coolant channels** take it away and make steam out of it, and a **steam turbine** turns that steam into electricity, with no shaft in between. How good it is depends only on how you lay out its core.

![The steam goes from the top of the reactor into the turbine](images/reactor.png)

## 1. The building

![Nuclear Reactor](images/structures/nuclear_reactor.png)

Find **uranium** first: small veins between the bottom of the world and height 16. Then walls of Reactor Casing, windows of Hardened Glass, water in at the back, steam out at the top. The [smallest](Nuclear.md#the-reactor) is only 3 blocks wide and good for a bit more than half a turbine; this page builds the one with 5.

## 2. The core

![The screen of a reactor. Red rods are too hot, green ones are cooled](images/core.png)

Right-click the controller. There are 5×5 places, as many in a row as the reactor is wide. Three rules are enough:

- A **fuel rod** makes 4 heat, and 4 more for each other rod that touches it. So rods together make far more out of the same uranium.
- A **coolant channel** takes 6 heat from each rod it touches.
- All heat that nobody takes stays in the reactor. **At 100 % it explodes.**

Start with four rods in a square and channels all around: that is 48 heat, nearly enough for one turbine. The screen says how good a core is **before** you turn it on, so try things out. [Nuclear Power](Nuclear.md) has the rest.

**Before you walk away:** a [gauge](Gauge.md) with its mark at 75% on the controller and a [redstone cable](Logic.md) to an [alarm](Control-Room.md#alarm). A redstone signal at the controller stops the reactor.

## 3. The turbine

![Steam Turbine](images/structures/steam_turbine.png)

Right-click its front block with a **rotor**: one of bronze makes **96 kW with 1000 V**, twice an alternator with copper coils, one of steel 110 kW, and one of [titanium](Titanium.md) 122 kW. It takes any steam: two large boilers of bronze or one of steel drive it, too, if you don't trust the atom.

## 4. What to do with it

- The [Matter Fabricator](Electricity.md#matter-fabricator) makes copies of diamonds, one every 50 seconds with 80 kW.
- The [Force Field Projector](Electricity.md#force-field-projector) keeps monsters out of your whole base, for 40 kW.
- A [nuke](Explosives.md) makes a lake.

## 5. The Moon

![Mission Control](images/structures/mission_control.png)

It takes something from every chapter: steel, circuits, uranium, [rocket fuel](Oil.md#refinery), 1000 V, [canned food](Farming.md#canned-food) and [coffee](Farming.md#coffee). Send the rocket for Moon Rock, or **climb in yourself**.

![A base on the Moon: life support, solar panels and the capsule that brings you home](images/moon.png)

Take a [diving helmet](Gear.md#diving-helmet): there is nothing to breathe. You find cheese there, crystals that make a [device to come home from anywhere](Moon.md#recall-device), and what others have left behind. Everything about it is on [To the Moon](Moon.md).

## 6. Mars

Moon Dust becomes [titanium](Titanium.md), and titanium becomes a [larger rocket](Moon.md#the-large-rocket) for two. That one also reaches **[Mars](Mars.md)**, where the niobium is.

![A canyon on Mars](images/mars.png)

## 7. A star of your own

Niobium makes the coils of the **[fusion reactor](Fusion.md)**, the last and largest power plant: 4 MW out of water and clay.

![The plasma behind the windows](images/fusion.png)
