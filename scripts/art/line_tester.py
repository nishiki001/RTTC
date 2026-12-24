#!/usr/bin/env python3
"""The line tester in the hand. Usage: scripts/art/line_tester.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item/line_tester.png"
COLOURS = {"k": (40, 34, 10), "y": (216, 176, 40), "Y": (240, 208, 84), "d": (160, 122, 24), "w": (222, 226, 214), "n": (200, 40, 30), "g": (70, 74, 82), "r": (190, 40, 34), "b": (44, 48, 58), "s": (196, 200, 208)}
ROWS = """
................
.kkkkkkkkk......
kYYYYYYYYyk.....
kYwwwwwwwdk..s..
kYwwwwnwwdk..s..
kYwwwnwwwdk..r..
kYwwnwwwwdk..r..
kyyyyyyyydk..r..
kyyygggyydk..r..
kyygbbbgydk..b..
kyygbYbgydk..b..
kyygbbbgydk..b..
kyyygggyydk.b...
kyryyyyybdkb....
kddddddddrb.....
.kkkkkkkkk......""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT, optimize=True)
