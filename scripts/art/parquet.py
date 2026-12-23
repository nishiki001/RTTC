#!/usr/bin/env python3
"""The woodworking bench, out of Programmer Art's planks. Usage: scripts/art/parquet.py <programmer_art.zip>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
art = zipfile.ZipFile(sys.argv[1])


def planks(kind):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/block/{kind}_planks.png"))).convert("RGBA").crop((0, 0, 16, 16))


oak, spruce, birch = planks("oak"), planks("spruce"), planks("birch")

# the top: a frame of spruce around a piece of work in two woods
top = spruce.copy()
for y in range(3, 13):
    for x in range(3, 13):
        top.putpixel((x, y), (birch if ((x - 3) // 5 + (y - 3) // 5) % 2 else oak).getpixel((x, y)))
for i in range(2, 14):
    for at in ((i, 2), (2, i)):
        top.putpixel(at, (52, 34, 18, 255))
top.save(OUT / "woodworking_bench_top.png", optimize=True)

# the side: a table top, legs of spruce, and a saw that hangs on the oak between them
side = oak.copy()
for y in range(16):
    for x in range(16):
        if y < 3 or x < 2 or x > 13:
            side.putpixel((x, y), spruce.getpixel((x, y)))
        elif y == 3:
            side.putpixel((x, y), (60, 42, 24, 255))
BLADE = ["............", "............", ".hh.........", "hhhbbbbbbb..", "h.hbbbbbbbbb", "hhhbbbbbbbbb", ".hhddddddddd", "...t.t.t.t.t"]
for y, row in enumerate(BLADE):
    for x, c in enumerate(row):
        if c != ".":
            colour = {"h": (120, 60, 30), "b": shade(STEEL, 0.95), "d": shade(STEEL, 0.55), "t": shade(STEEL, 0.4)}[c]
            side.putpixel((x + 2, y + 4), (*colour, 255))
side.save(OUT / "woodworking_bench_side.png", optimize=True)
