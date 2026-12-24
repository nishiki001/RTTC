#!/usr/bin/env python3
"""Toy rails: straight, curve and cross, and the toy train as an item. Usage: scripts/art/toy.py"""
import math
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
WOOD, DARK, RAIL, SHADE = (134, 96, 58, 255), (92, 62, 36, 255), (190, 194, 200, 255), (112, 114, 120, 255)


def straight(im):
    for y in range(1, 16, 4):
        for x in range(4, 12):
            im.putpixel((x, y), WOOD)
            im.putpixel((x, y + 1), DARK)
    for y in range(16):
        for x in (6, 9):
            im.putpixel((x, y), RAIL if y % 4 != 3 else SHADE)


rails = Image.new("RGBA", (16, 16))
straight(rails)
rails.save(OUT / "block/toy_rails.png", optimize=True)

curve = Image.new("RGBA", (16, 16))  # from the south to the east
for y in range(16):
    for x in range(16):
        far, angle = math.hypot(15.5 - x, 15.5 - y), math.degrees(math.atan2(15.5 - y, 15.5 - x))
        if 4 <= far < 12 and (angle + 4) % 22.5 < 10:
            curve.putpixel((x, y), WOOD if (angle + 4) % 22.5 < 6 else DARK)
        if 6 <= far < 7 or 9 <= far < 10:
            curve.putpixel((x, y), RAIL if (x + y) % 5 else SHADE)
curve.save(OUT / "block/toy_rails_curve.png", optimize=True)

cross = Image.new("RGBA", (16, 16))
straight(cross)
over = cross.rotate(90)
cross.alpha_composite(over)
for a in range(16):
    for b in (6, 9):
        cross.putpixel((b, a), RAIL)
        cross.putpixel((a, b), RAIL)
cross.save(OUT / "block/toy_rails_cross.png", optimize=True)

COLOURS = {"r": (190, 44, 34), "R": (232, 96, 76), "k": (30, 28, 30), "K": (66, 62, 64), "i": (168, 172, 182), "g": (104, 108, 118)}
TRAIN = """
..........kk....
kkkkk.....kk....
.RRRr.....kk....
.RkRr.RRRRRRRr..
.RkRr.RrrrrrrrK.
.RRRrRrrrrrrrrK.
.RrrrrrrrrrrrrK.
.rrrrrrrrrrrrr..
kkkkkkkkkkkkkkkk
.igi..igi..igi..
.gig..gig..gig..
.igi..igi..igi.."""
train = Image.new("RGBA", (16, 16))
for y, row in enumerate(TRAIN.strip("\n").split("\n"), 2):
    for x, c in enumerate(row):
        if c != ".":
            train.putpixel((x, y), (*COLOURS[c], 255))
train.save(OUT / "item/toy_train.png", optimize=True)
