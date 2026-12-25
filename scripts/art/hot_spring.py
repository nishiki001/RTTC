"""Sinter, and the vent in it. Usage: scripts/art/hot_spring.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
SINTER = [(150, 128, 98), (192, 172, 138), (222, 208, 178), (244, 236, 214)]
HOLE = [(18, 14, 12), (52, 40, 30), (110, 84, 56), (176, 120, 60)]
noise = random.Random(12)
base = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        layer = (y + (x * 3 // 5) % 2) % 5
        base.putpixel((x, y), shade(SINTER, (0.35 if layer == 4 else 0.85 if layer == 0 else 0.65) + noise.uniform(-0.12, 0.12)))
base.save(OUT / "sinter.png", optimize=True)
for x in range(16):
    for y in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5 + noise.uniform(-0.4, 0.4)
        if far < 5.5:
            base.putpixel((x, y), shade(HOLE, 0.05 if far < 3 else (far - 2) / 3.5))
base.save(OUT / "steam_vent.png", optimize=True)
