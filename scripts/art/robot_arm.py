#!/usr/bin/env python3
"""Orange paint with a darker edge, for the robot arm. Usage: scripts/art/robot_arm.py"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
noise = random.Random("robot_arm")
im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        level = noise.uniform(0.92, 1.04) * (1.1 if x == 0 or y == 0 else 0.72 if x == 15 or y == 15 else 1)
        if (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):  # bolts
            level = 0.45
        im.putpixel((x, y), tuple(min(255, int(c * level)) for c in (226, 122, 28)) + (255,))
im.save(OUT / "robot_arm.png", optimize=True)
