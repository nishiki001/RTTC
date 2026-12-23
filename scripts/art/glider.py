#!/usr/bin/env python3
"""Hang glider, lightning collector, lava generator, cheese and pizza. Usage: scripts/art/glider.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import COPPER, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
LAVA = [(120, 24, 6), (200, 70, 10), (240, 140, 30), (255, 226, 110)]
CLOTH = [(120, 24, 24), (176, 40, 36), (214, 66, 54), (240, 120, 96)]
CREAM = [(150, 130, 90), (206, 190, 146), (234, 222, 184), (252, 246, 224)]
CHEESE = [(150, 96, 16), (206, 148, 30), (240, 196, 60), (255, 230, 128)]
CRUST = [(110, 62, 20), (164, 104, 40), (206, 146, 70), (234, 186, 110)]
TOMATO = [(110, 18, 12), (166, 32, 20), (204, 56, 32), (232, 100, 60)]
noise = random.Random(23)


def save(name, pixel):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = pixel(x, y)
            if c:
                im.putpixel((x, y), (*c, 255))
    im.save(OUT / f"{name}.png", optimize=True)


def rows(name, colours, text):
    lines = text.strip().split("\n")
    save(name, lambda x, y: colours.get(lines[y][x]))


def casing(x, y):
    """The edge that all our electric machines have, or None inside of it."""
    rim = min(x, y, 15 - x, 15 - y)
    return shade(STEEL, 0.8 if min(x, y) == 0 else 0.15 if max(x, y) == 15 or rim == 2 else 0.5) if rim < 3 else None


def lava_front(on):
    def pixel(x, y):
        if casing(x, y):
            return casing(x, y)
        if y in (5, 8, 11):
            return shade(STEEL, 0.3)
        return shade(LAVA, 0.35 + 0.09 * (y - 3) * 0.6 + noise.uniform(-0.2, 0.2)) if on else (34, 26, 28)
    return pixel


def coil(x, y):
    if casing(x, y):
        return casing(x, y)
    if x in (3, 12):
        return shade(STEEL, 0.05)
    return shade(COPPER, (0.9, 0.55, 0.15)[y % 3] - (0.2 if x in (4, 11) else 0))


def coil_top(x, y):
    if casing(x, y):
        return casing(x, y)
    far = max(abs(x - 7.5), abs(y - 7.5))
    return shade(COPPER, 0.85) if far < 2 else shade(COPPER, 0.3) if far < 3 else (28, 34, 44)


save("block/lava_generator_front", lava_front(False))
save("block/lava_generator_front_on", lava_front(True))
save("block/lightning_collector", coil)
save("block/lightning_collector_top", coil_top)
save("block/hang_glider", lambda x, y: shade(CLOTH if (x // 4) % 2 == 0 else CREAM, (0.25 if y in (0, 15) else 0.7) + noise.uniform(-0.08, 0.08)))

toppings = {(4, 4), (11, 5), (5, 11), (10, 10), (8, 3), (3, 8), (12, 9), (8, 13)}


def pizza(raw):
    def pixel(x, y):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        near = min((x - a) ** 2 + (y - b) ** 2 for a, b in toppings)
        if max(abs(x - 7.5), abs(y - 7.5)) > 5.6 or far > 7.6:
            return shade(CREAM if raw else CRUST, 0.75 + noise.uniform(-0.2, 0.15))
        if near == 0:
            return shade(TOMATO, 0.9)
        if near < 2:
            return shade(TOMATO, 0.45)
        return shade(CREAM if raw else CHEESE, 0.7 + noise.uniform(-0.25, 0.25))
    return pixel


def round_one(raw):
    """Seen from the side a bit, as an item."""
    top = pizza(raw)

    def pixel(x, y):
        def inside(a, b):
            return ((a - 7.5) / 8) ** 2 + ((b - 7) / 5.4) ** 2 < 1
        if inside(x, y):
            return top(x, min(15, max(0, round(7.5 + (y - 7) * 1.35))))
        return shade(CREAM if raw else CRUST, 0.2) if inside(x, y - 1) or inside(x, y - 2) else None
    return pixel


save("block/pizza_top", pizza(False))
save("block/pizza_side", lambda x, y: shade(CRUST, 0.75 if y < 15 else 0.3))
save("block/pizza_inside", lambda x, y: shade(CHEESE, 0.8) if y == 14 else shade(CRUST, 0.95))
save("item/pizza", round_one(False))
save("item/raw_pizza", round_one(True))
rows("item/cheese", {c: shade(CHEESE, v) for c, v in zip("dmlw", (0, 0.4, 0.7, 1))}, """
................
................
................
.........ddd....
.......ddlwwd...
.....ddlwwwwwd..
...ddlwwwwwwwwd.
..dwwwwwwwwwwwwd
..dddddddddddddd
..dlldmmllllldld
..dllmmmlldmmlld
..dllllllldmmlld
..dlmdlllllllmmd
..dlmmllldmlllmd
..dddddddddddddd
................""")
rows("item/hang_glider", {"r": shade(CLOTH, 0.7), "R": shade(CLOTH, 0.25), "c": shade(CREAM, 0.8), "C": shade(CREAM, 0.3), "s": (104, 72, 38), "d": (66, 44, 22)}, """
................
.......RR.......
......RrrR......
.....RrccrR.....
...RRrrccrrRR...
..RrrrrccrrrrR..
.RrrrrcCCcrrrrR.
RrrccRR..RRccrrR
RRRR...sd...RRRR
......s..d......
......s..d......
.....s....d.....
.....s....d.....
....sssssddd....
................
................""")


def fog_top(x, y):
    if casing(x, y):
        return casing(x, y)
    return (24, 26, 32) if (x + y) % 3 == 0 else shade(STEEL, 0.35)


def fog_band(x, y):
    """In grey, for the colour of its fog."""
    return (255, 255, 255) if y == 6 else (208, 208, 208) if y in (7, 8) else (140, 140, 140) if y == 9 else None


save("block/smoke_machine_top", fog_top)
save("block/smoke_machine_band", fog_band)
WOOD = {"d": (66, 44, 22), "b": (104, 72, 38), "l": (150, 110, 64), "w": (190, 148, 94)}
rows("item/builders_wand", {**WOOD, "S": shade(STEEL, 0.1), "s": shade(STEEL, 0.6), "h": shade(STEEL, 0.95), "g": (70, 200, 190), "G": (170, 250, 240)}, """
...........SSS..
..........ShsgS.
.........ShsgGgS
.........SsgGgsS
..........SgssS.
.........lbSSS..
........lbd.....
.......lbd......
......lbd.......
.....lbd........
....lbd.........
...lbd..........
..lbd...........
.lbd............
.bd.............
................""")
rows("item/pocket_workbench", {**WOOD, "s": shade(STEEL, 0.6), "r": (170, 50, 40)}, """
................
......dddd......
.....d....d.....
..dddddddddddd..
..dwwlwwlwwlwd..
..dwllwllwllbd..
..dlllllllllbd..
..dddddddddddd..
..dlldwlldwlbd..
..dlldsssdwlbd..
..dlldrlldwlbd..
..dlldrlldslbd..
..dlldrlldslbd..
..dbbdrbbdbbbd..
..dddddddddddd..
................""")
