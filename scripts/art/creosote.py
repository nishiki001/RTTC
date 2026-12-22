#!/usr/bin/env python3
"""Coke, creosote and what it soaks: Programmer Art's coal in light grey, its water bucket and oak planks in a dark, oily brown. Usage: scripts/art/creosote.py <programmer_art.zip>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import IRON, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
CREOSOTE = [(26, 16, 8), (48, 31, 16), (74, 49, 25), (104, 72, 38)]
WOOD = [(30, 20, 13), (62, 43, 28), (92, 66, 44), (122, 91, 62)]
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


bucket = vanilla("item/water_bucket")
for x in range(16):
    for y in range(16):
        r, g, b, a = bucket.getpixel((x, y))
        if a and b > r + 30:
            bucket.putpixel((x, y), (*shade(CREOSOTE, (r + g + b) / 3 / 160), 255))
bucket.save(OUT / "item/creosote_bucket.png", optimize=True)
coke = vanilla("item/coal")
grey = [sum(p[:3]) for p in coke.get_flattened_data() if p[3]]
for x in range(16):
    for y in range(16):
        p = coke.getpixel((x, y))
        if p[3]:
            coke.putpixel((x, y), (*shade(IRON, 0.75 * (sum(p[:3]) - min(grey)) / (max(grey) - min(grey))), 255))
coke.save(OUT / "item/coke.png", optimize=True)
tinted(vanilla("block/oak_planks"), WOOD, 0.1, 0.9).save(OUT / "block/treated_planks.png", optimize=True)
