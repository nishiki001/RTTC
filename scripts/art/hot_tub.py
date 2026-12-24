#!/usr/bin/env python3
"""The staves of the hot tub with two iron bands. Usage: scripts/art/hot_tub.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/hot_tub.png"
im = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        c = (108, 72, 42) if x % 4 == 3 else (166, 116, 70) if (x * 7 + y * 3) % 13 < 2 else (150, 102, 60)
        if y in (5, 12):
            c = (150, 154, 162) if x % 5 else (188, 192, 200)
        elif y in (6, 13):
            c = (92, 96, 104)
        im.putpixel((x, y), c)
im.save(OUT, optimize=True)
