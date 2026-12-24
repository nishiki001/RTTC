#!/usr/bin/env python3
"""The top of a mown lawn, light and dark, in grey: the biome colours it. Usage: scripts/art/lawn.py"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
for name, mean in (("lawn_light", 160), ("lawn_dark", 126)):  # grass itself is 147, and much rougher
    dice = random.Random(name)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            grey = mean + dice.choice((-9, -4, 0, 0, 4, 9))
            im.putpixel((x, y), (grey, grey, grey, 255))
    im.save(OUT / f"{name}.png", optimize=True)
