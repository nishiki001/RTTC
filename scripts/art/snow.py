#!/usr/bin/env python3
"""Sledge, ice skates and snowball gun. Usage: scripts/art/snow.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
COLOURS = {"f": (240, 120, 24), "y": (255, 216, 80), "k": (30, 26, 24), "i": (168, 172, 182), "I": (222, 226, 232), "g": (104, 108, 118), "s": (134, 96, 58), "S": (168, 126, 80), "d": (92, 62, 36), "r": (190, 44, 34), "R": (232, 96, 76), "w": (240, 246, 250), "b": (186, 206, 224)}
SLEDGE = """
.............ii.
............i..i
...............i
.RRRRRRRRR.....i
.rrrrrrrrrr...i.
SSSSSSSSSSSSSSi.
ssssssssssssss..
..d.......d..i..
..d.......d.i...
iiiiiiiiiiiii...
gggggggggggg...."""
SKATES = """
..RRR..RRR......
..rrr..rrr......
..rrr..rrr......
..rrw..rrw......
..rrrr.rrrr.....
..rrwrrrrwrr....
..rrrrrrrrrrr...
..kkkkkkkkkkk...
...g.g..g.g.....
.IIIIIIIIIIIIi..
..iiiiiiiiiii..."""
GUN = """
.....bw.........
....bwww........
....wwwb........
.....kk.....k...
IIIIIIIIIIIIi...
wkiiiiiiiiiigSS.
ggggggggggggsSs.
......i...i.sss.
......i..i...ss.
.......ii....sd.
.............dd."""

FLAMETHROWER = """
.............ff.
............fyyf
............fyf.
IIIIIIIIIIIIif..
iiiiiiiiiiiikk..
gggg.rr..g.g....
sSS..rRrrrrr....
.ss..rRrrrrr....
.sd..rrrrrrr....
.dd...kkkkk....."""


def draw(name, picture, top):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(picture.strip("\n").split("\n"), top):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    im.save(OUT / f"item/{name}.png", optimize=True)


draw("sledge", SLEDGE, 3)
draw("skates", SKATES, 3)
draw("snowball_gun", GUN, 3)
draw("flamethrower", FLAMETHROWER, 3)
worn = Image.new("RGBA", (64, 32))
for y in range(25, 32):  # the legs of a model: four sides next to each other
    for x in range(16):
        c = "i" if y == 31 else "k" if y == 30 else "w" if x in (5, 6) and y in (27, 29) else "R" if y == 25 else "r"
        worn.putpixel((x, y), (*COLOURS[c], 255))
for y in range(16, 20):  # soles
    for x in range(8, 12):
        worn.putpixel((x, y), (*COLOURS["i" if x in (9, 10) else "k"], 255))
worn.save(OUT / "models/armor/skates_layer_1.png", optimize=True)
