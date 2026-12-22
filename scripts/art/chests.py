#!/usr/bin/env python3
"""The metal chests: plates with rivets, in the layout of vanilla's chest model. Usage: scripts/art/chests.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COPPER, IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"


def plate(im, ramp, noise, x, y, width, height, level=0.6):
    """A sheet of metal with a frame, a rivet in each corner and light from above. Chest textures are upside down."""
    for py in range(height):
        for px in range(width):
            edge = px in (0, width - 1) or py in (0, height - 1)
            inner = not edge and (px in (1, width - 2) or py in (1, height - 2))
            tone = 0.12 if edge else level + (0.16 if py == height - 2 else -0.12 if inner and py == 1 else 0)
            if not edge:
                tone += noise.choice((-0.06, 0, 0, 0.06))
            if min(px, width - 1 - px) == 2 and min(py, height - 1 - py) == (2 if height > 5 else 1):
                tone = 0.95 if height > 5 or py > height // 2 else tone
            im.putpixel((x + px, y + py), (*shade(ramp, tone), 255))


def box(im, ramp, noise, y, height, up, down):
    """14 x height x 14 pixels: the underside, the top, then the four sides."""
    plate(im, ramp, noise, 14, y, 14, 14, down)
    plate(im, ramp, noise, 28, y, 14, 14, up)
    for side in range(4):
        plate(im, ramp, noise, side * 14, y + 14, 14, height)


for name, ramp in (("copper", COPPER), ("iron", IRON), ("bronze", BRONZE)):
    noise = random.Random(name)
    chest = Image.new("RGBA", (64, 64))
    box(chest, ramp, noise, 0, 5, 0.68, 0.2)
    box(chest, ramp, noise, 19, 10, 0.2, 0.5)
    for y in range(5):  # the lock
        for x in range(6):
            chest.putpixel((x, y), (*shade(IRON if ramp is not IRON else BRONZE, 0.85 if (x, y) in ((1, 3), (2, 3)) else 0.55), 255))
    (OUT / "entity/chest").mkdir(parents=True, exist_ok=True)
    chest.save(OUT / f"entity/chest/{name}.png", optimize=True)
    block = Image.new("RGBA", (16, 16))  # only for the bits that fly off
    plate(block, ramp, noise, 0, 0, 16, 16)
    block.save(OUT / f"block/{name}_chest.png", optimize=True)
