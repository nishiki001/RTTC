#!/usr/bin/env python3
"""Wrapping paper: on a present, in greys that get dyed, and as a roll in the hand. Usage: scripts/art/present.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
paper = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        dot = (x % 8, y % 8) in ((1, 2), (2, 1), (2, 2), (2, 3), (3, 2), (5, 6), (6, 5), (6, 6), (6, 7), (7, 6))
        grey = 255 if dot else 196 if (x * 3 + y * 5) % 11 < 2 else 206
        paper.putpixel((x, y), (grey,) * 3)
paper.save(OUT / "block/present.png", optimize=True)

COLOURS = {"o": (92, 20, 18), "r": (190, 44, 34), "R": (226, 84, 66), "w": (244, 238, 226), "g": (214, 170, 60), "k": (120, 92, 60), "e": (226, 206, 170)}
ROLL = """
................
............ooo.
...........oeeko
..........oRekeo
.........orRRkeo
........owrrRRo.
.......orwwrro..
......orrrwwo...
.....ggrrrro....
....owggrro.....
...orwwggo......
..oRrrwwo.......
.oekRrro........
.okerRo.........
.oeeko..........
..ooo..........."""
roll = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROLL.strip("\n").split("\n")):
    for x, c in enumerate(row):
        if c != ".":
            roll.putpixel((x, y), COLOURS[c] + (255,))
roll.save(OUT / "item/wrapping_paper.png", optimize=True)
