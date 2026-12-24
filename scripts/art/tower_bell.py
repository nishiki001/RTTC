#!/usr/bin/env python3
"""The bronze of the tower bell: darker bands around it, and old marks. Usage: scripts/art/tower_bell.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import BRONZE, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/tower_bell.png"
BANDS = {0: 0.85, 1: 0.6, 2: 0.3, 7: 0.75, 8: 0.35}
noise = random.Random("tower_bell")
im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        level = BANDS.get(y, 0.58) + noise.uniform(-0.06, 0.06) - (0.1 if x in (0, 15) else 0)
        im.putpixel((x, y), (*shade(BRONZE, max(0, min(1, level))), 255))
im.save(OUT, optimize=True)
