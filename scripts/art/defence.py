#!/usr/bin/env python3
"""Barbed wire, the land mine and the neon tube, which the game colours. Usage: scripts/art/defence.py"""
import math
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
wire = Image.new("RGBA", (16, 16))
for middle, phase in ((4, 0.0), (11, 1.6)):
    for i in range(96):  # coils
        a = i / 96 * 6 * math.pi + phase
        x, y = i / 6, middle + 3.4 * math.sin(a)
        wire.putpixel((int(x), round(y)), (*shade(STEEL, 0.45 + 0.4 * math.cos(a)), 255))
    for x in range(1, 16, 5):  # barbs
        for dx, dy in ((0, -1), (0, 1), (1, 0), (-1, 0)):
            wire.putpixel(((x + dx) % 16, middle + dy), (*shade(STEEL, 0.95 if dy < 0 else 0.3), 255))
wire.save(OUT / "barbed_wire.png", optimize=True)

mine = Image.new("RGBA", (16, 16))
GREEN = [(26, 30, 18), (52, 60, 34), (78, 88, 50), (106, 118, 70)]
for y in range(16):
    for x in range(16):
        far = math.hypot(x - 7.5, y - 7.5)
        level = 0.15 if 2.6 < far < 3.6 else 0.75 - (x + y - 15) / 40 + (0.08 if (x * 7 + y * 3) % 5 == 0 else 0)
        mine.putpixel((x, y), (*shade(GREEN, level), 255))
for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
    mine.putpixel((x, y), (190, 40, 28, 255))
mine.save(OUT / "land_mine.png", optimize=True)

for name, rows in (("neon_tube", (190, 255, 255, 170)), ("neon_tube_off", (84, 120, 104, 66))):
    tube = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            tube.putpixel((x, y), (*(rows[(y + 2) % 4],) * 3, 255))
    tube.save(OUT / f"{name}.png", optimize=True)
