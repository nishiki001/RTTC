#!/usr/bin/env python3
"""The tanks: vanilla's old glass with a thin edge of the material. Usage: scripts/art/tanks.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, COPPER, IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
GLASS = [(70, 92, 98), (120, 150, 158), (168, 198, 206), (208, 230, 236), (232, 246, 250)]
DIAMOND = [(12, 76, 74), (28, 128, 124), (52, 184, 176), (110, 226, 216), (190, 250, 244)]
glass = Image.open(zipfile.ZipFile(sys.argv[1]).open("assets/minecraft/textures/block/glass.png")).convert("RGBA")

for name, ramp in (("glass", GLASS), ("copper", COPPER), ("iron", IRON), ("bronze", BRONZE_BLOCK), ("diamond", DIAMOND)):
    im = glass.copy()
    for i in range(16):
        for at in ((i, 0), (0, i), (i, 15), (15, i)):
            im.putpixel(at, (*shade(ramp, 0.7 if 0 in at and 15 not in at else 0.45), 255))
    im.save(OUT / f"{name}_tank.png", optimize=True)
