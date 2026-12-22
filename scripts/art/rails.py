#!/usr/bin/env python3
"""Sprites of our carts and rails. Usage: scripts/art/rails.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, GOLD, IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
DARK = [(16, 16, 18), (40, 40, 44), (72, 72, 78), (110, 110, 118)]
art = zipfile.ZipFile(sys.argv[1])

LOCOMOTIVE = """
................
..xxx...........
...x............
...x..gg........
.xxxxxxxx....xx.
.xBBBBBBBx..xBx.
xkBbbbbbbx..xbx.
xkBbbbbbbxxxxbx.
xkBbbbbbbBBBBbx.
xkbdddddddddddx.
.xxxxxxxxxxxxxx.
xiiiiiiiiiiiiiix
.xIIxxIIxxIIxx..
.IixIIixIIixII..
.xiixxiixxiix...
................
""".split()
COLOURS = {"x": shade(DARK, 0.1), "k": shade(DARK, 0.7), "B": shade(BRONZE, 0.9), "b": shade(BRONZE, 0.6), "d": shade(BRONZE, 0.3),
           "g": shade(GOLD, 0.8), "i": shade(IRON, 0.3), "I": shade(IRON, 0.8)}


def drawn(rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


drawn(LOCOMOTIVE).save(OUT / "item/locomotive.png", optimize=True)
