#!/usr/bin/env python3
"""Draws Classic's gravel: random pinkish speckle in the spirit of Alpha and Beta gravel.

Programmer Art only has the later grey gravel, and recolouring that can't give the old look. This is our own drawing (noise
with a similar spread of brightness and tint), not a copy of Mojang's file.

Writes src/main/resources/assets/rttc/textures/classic/block/gravel.png. Usage: scripts/art/old_gravel.py
"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/classic/block/gravel.png"
SIZE = 16

rng = random.Random(7)
n = SIZE * SIZE
# evenly spread brightness with thinner ends, shuffled, so every seed has the same contrast
levels = [72 + 118 * (0.5 + (q - 0.5) * (0.78 + 0.88 * (q - 0.5) ** 2)) for q in ((i + 0.5) / n for i in range(n))]
rng.shuffle(levels)

im = Image.new("RGB", (SIZE, SIZE))
for i, level in enumerate(levels):
    red = max(-2, rng.gauss(9, 4))
    if rng.random() < 0.04:
        red += rng.uniform(12, 24)  # a few brick-red pebbles
    blue = rng.gauss(0, 3.5)
    green = level - (red + blue) / 3
    im.putpixel((i % SIZE, i // SIZE), tuple(max(0, min(255, round(c))) for c in (green + red, green, green + blue)))
OUT.parent.mkdir(parents=True, exist_ok=True)
im.save(OUT, optimize=True)
