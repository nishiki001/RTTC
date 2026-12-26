#!/usr/bin/env python3
"""The end of a shaft in a round bearing. And hatches: only the opening is left of their textures, because the model puts it on the wall that they are in. Runs after steam.py and electric.py. Usage: scripts/art/r42_looks.py"""
from pathlib import Path

from PIL import Image

BLOCK = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"

for name, first, last in (("energy_hatch", 3, 12), ("item_hatch", 3, 12), ("fluid_hatch", 4, 11)):
    im = Image.open(BLOCK / f"{name}.png").convert("RGBA")
    for y in range(16):
        for x in range(16):
            if not (first <= x <= last and first <= y <= last):
                im.putpixel((x, y), (0, 0, 0, 0))
    im.save(BLOCK / f"{name}.png", optimize=True)

im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        light = x + y < 15
        if far < 5.2:  # iron ring, dark gap, square end of the shaft
            level = (206 if light else 104) if far >= 4 else 44
            if 6 <= x <= 9 and 6 <= y <= 9:
                level = 176 if x == 6 or y == 6 else 132
            im.putpixel((x, y), (level, level, level + 2, 255))
im.save(BLOCK / "shaft_hatch.png", optimize=True)
