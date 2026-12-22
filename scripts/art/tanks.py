#!/usr/bin/env python3
"""The tanks: a thin frame of the material around clear glass with a glint. Deterministic. Usage: scripts/art/tanks.py"""
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, COPPER, IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
GLASS = [(70, 92, 98), (120, 150, 158), (168, 198, 206), (208, 230, 236), (232, 246, 250)]
DIAMOND = [(12, 76, 74), (28, 128, 124), (52, 184, 176), (110, 226, 216), (190, 250, 244)]
GLINT = [(3, 6), (4, 5), (5, 4), (6, 3), (3, 8), (4, 7), (11, 12), (12, 11)]

for name, ramp in (("glass", GLASS), ("copper", COPPER), ("iron", IRON), ("bronze", BRONZE_BLOCK), ("diamond", DIAMOND)):
    im = Image.new("RGBA", (16, 16))
    wide = 1 if name == "glass" else 2
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            corner = min(x, 15 - x) < 3 and min(y, 15 - y) < 3
            if edge < wide or corner and name != "glass":
                level = 0.82 if x == 0 or y == 0 else 0.28 if x == 15 or y == 15 else 0.55
                if corner and min(x, 15 - x) == 1 and min(y, 15 - y) == 1 and name != "glass":
                    level = 0.95  # a rivet
                im.putpixel((x, y), (*shade(ramp, level), 255))
            elif (x, y) in GLINT:
                im.putpixel((x, y), (*GLASS[-1], 255))
    im.save(OUT / f"{name}_tank.png", optimize=True)
