#!/usr/bin/env python3
"""Crates: planks in a frame of wood, metal or diamond; the front has a panel for the item and a dark sign for the number. Usage: scripts/art/crate.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, COPPER, IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
PLANKS = [(74, 54, 30), (112, 86, 50), (148, 116, 70), (178, 144, 92)]
DARK_WOOD = [(44, 30, 16), (72, 50, 28), (98, 70, 40), (122, 90, 54)]
DIAMOND = [(12, 76, 74), (28, 128, 124), (52, 184, 176), (110, 226, 216), (190, 250, 244)]
SIGN = [(20, 18, 16), (44, 40, 36)]

for name, frame in (("wooden_crate", DARK_WOOD), ("copper_crate", COPPER), ("iron_crate", IRON), ("bronze_crate", BRONZE_BLOCK), ("steel_crate", STEEL), ("diamond_crate", DIAMOND)):
    for front in (False, True):
        noise = random.Random(name)
        im = Image.new("RGBA", (16, 16))
        for y in range(16):
            for x in range(16):
                rim = min(x, y, 15 - x, 15 - y)
                grain = noise.uniform(-0.08, 0.08)
                if rim < 2:
                    corner = x in (1, 14) and y in (1, 14)
                    c = shade(frame, 0.95 if corner else (0.7 if (x == rim or y == rim) and rim == 0 else 0.5) + grain / 2)
                elif rim == 2:
                    c = shade(PLANKS, 0.05)
                elif front and y > 10:
                    c = shade(SIGN, 0.3 + grain)
                elif front:
                    c = shade(PLANKS, 0.85 + grain / 2)
                else:
                    c = shade(PLANKS, 0.15 if y % 4 == 2 else 0.6 + grain)
                im.putpixel((x, y), (*c, 255))
        im.save(OUT / f"{name}{'_front' if front else ''}.png", optimize=True)
