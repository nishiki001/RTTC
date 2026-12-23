#!/usr/bin/env python3
"""The road car in the hand. Usage: scripts/art/car.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"k": (20, 20, 24), "g": (74, 76, 84), "r": (190, 44, 34), "R": (232, 96, 76), "d": (120, 22, 18), "w": (226, 228, 234), "s": (134, 96, 58), "y": (250, 214, 90), "i": (168, 172, 182)}
ROWS = """
.....www........
....w..w.s......
....w...ws......
...w....ss......
RRRRRRddssRRRRR.
rrrrrrrrrrrrrrrr
yrrrrrrrrrrrrrrd
rrkkkrrrrrkkkrrd
ikgggkiiikgggkii
.kgwgk...kgwgk..
.kgggk...kgggk..
..kkk.....kkk...""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "road_car.png", optimize=True)

AIRSHIP = """
.....RRRRRR.....
...RRwwwwwwRR...
dRRRrrrrrrrrRRR.
ddRwwwwwwwwwwwRR
dddrrrrrrrrrrrrr
ddrwwwwwwwwwwwrr
d.ddrrrrrrrrrd..
....ddddddddd...
....i.......i...
....i.......i...
...kssssssssss..
.i.gsyssyssyss..
.igksssssssss...
.i..iiiiiiii....""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(AIRSHIP, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "airship.png", optimize=True)
