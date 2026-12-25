#!/usr/bin/env python3
"""The superconducting locomotive: white with a blue stripe. Usage: scripts/art/superconducting_locomotive.py"""
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
WHITE, BLUE = [(120, 126, 136), (176, 184, 194), (222, 228, 234), (250, 252, 254)], [(14, 40, 96), (24, 72, 160), (48, 116, 214), (110, 176, 250)]
paint = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        level = 0.95 if y == 0 else 0.35 if y == 15 else 0.72 + 0.1 * ((x * 7 + y * 3) % 5 == 0)
        stripe = y in (4, 5, 6)
        paint.putpixel((x, y), (*shade(BLUE if stripe else WHITE, 0.6 if stripe and y < 6 else 0.35 if stripe else level), 255))
paint.save(OUT / "block/superconducting_paint.png", optimize=True)

ITEM = """
................
................
.....xxxxxxx....
...xxWWWWWWx....
..xkkWkkWkkx....
.xkkWWkkWkkx....
.xWWWWWWWWWxxxx.
xWWWWWWWWWWWWWWx
xBBBBBBBBBBBBBBx
.xxxxxxxxxxxxxx.
IxWcccWcccWccwxI
.xwCCCwCCCwCCwx.
.xwwwwwwwwwwwwx.
..xxxxxxxxxxxx..
..xIIx....xIIx..
...xx......xx...
""".split()
COLOURS = {"x": (22, 24, 30), "k": (36, 44, 60), "W": shade(WHITE, 0.9), "w": shade(WHITE, 0.45), "B": shade(BLUE, 0.6), "I": (200, 200, 204), "c": (232, 144, 90), "C": (170, 88, 48)}
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ITEM):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "item/superconducting_locomotive.png", optimize=True)
