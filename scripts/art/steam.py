#!/usr/bin/env python3
"""The steam machines: riveted bronze, a firebox and a flywheel. Usage: scripts/art/steam.py <programmer_art.zip>"""
import math
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, IRON, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGBA")


def casing():
    im = tinted(vanilla("iron_block"), BRONZE_BLOCK, 0.52, 0.66)
    for i in range(16):
        for x, y, level in ((i, 0, 0.75), (0, i, 0.75), (i, 15, 0.25), (15, i, 0.25)):
            im.putpixel((x, y), (*shade(BRONZE_BLOCK, level), 255))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        im.putpixel((x, y), (*shade(BRONZE_BLOCK, 0.95), 255))
        im.putpixel((x, y + 1), (*shade(BRONZE_BLOCK, 0.15), 255))
    return im


def front(fire):
    """The furnace's own opening, with a pressure gauge above it."""
    im = casing()
    im.paste(vanilla(fire).crop((3, 8, 13, 14)), (3, 8))
    for x in range(2, 14):
        im.putpixel((x, 7), (*shade(BRONZE_BLOCK, 0.15), 255))
        im.putpixel((x, 14), (*shade(BRONZE_BLOCK, 0.9), 255))
    for y in range(1, 6):
        for x in range(6, 11):
            r = math.hypot(x - 8, y - 3)
            if r < 2.5:
                im.putpixel((x, y), (*((236, 232, 214) if r < 1.6 else shade(IRON, 0.1)), 255))
    im.putpixel((8, 3), (150, 30, 20, 255))
    im.putpixel((9, 2), (150, 30, 20, 255))
    return im


def top():
    im = casing()
    for y in range(4, 12):
        for x in range(4, 12):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 4.2:
                im.putpixel((x, y), (*(shade(IRON, 0) if r < 2 else shade(BRONZE_BLOCK, 0.95 if x + y < 15 else 0.3)), 255))
    return im


def flywheel():
    """A heavy rim, a hub and four spokes, dark in between."""
    im = tinted(vanilla("iron_block"), IRON, 0.35, 0.6)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if 2.6 < r < 5.2 and 7 > x or 2.6 < r < 5.2 and x > 8:
                if y not in (7, 8):
                    im.putpixel((x, y), (*shade(IRON, 0.05), 255))
    return im


def with_opening(colour, x0, y0, x1, y1):
    """A dark or watery window with a bright lower edge."""
    im = casing()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            im.putpixel((x, y), (*(shade(BRONZE_BLOCK, 0.9 if y == y1 else 0.1) if edge else colour(x, y)), 255))
    return im


with_opening(lambda x, y: shade(IRON, 0), 3, 5, 12, 11).save(OUT / "drill_front.png", optimize=True)
with_opening(lambda x, y: (44, 84, 200) if y > 6 and (x + y) % 5 else (96, 140, 236) if y > 5 else (30, 34, 48), 5, 3, 10, 12).save(OUT / "pump_side.png", optimize=True)
bit = tinted(vanilla("iron_block"), IRON, 0.25, 0.45)
for y in range(16):
    for x in range(16):
        if (x + y) % 4 == 0:  # grooves around it
            bit.putpixel((x, y), (*shade(IRON, 0.02), 255))
bit.save(OUT / "drill_bit.png", optimize=True)
casing().save(OUT / "bronze_casing.png", optimize=True)
front("furnace_front").save(OUT / "boiler_front.png", optimize=True)
front("furnace_front_on").save(OUT / "boiler_front_on.png", optimize=True)
top().save(OUT / "boiler_top.png", optimize=True)
flywheel().save(OUT / "flywheel.png", optimize=True)
