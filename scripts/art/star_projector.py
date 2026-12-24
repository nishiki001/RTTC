#!/usr/bin/env python3
"""The ball of the star projector: dark metal with holes, and light in them while it runs. Usage: scripts/art/star_projector.py"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
HOLES = [(2, 3), (6, 1), (10, 4), (13, 2), (4, 7), (8, 8), (12, 9), (1, 11), (6, 12), (10, 13), (14, 13), (3, 15)]
noise = random.Random("star_projector")
ball, holes = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        grey = 58 + noise.randint(-7, 7) + (10 if (x + y) % 8 == 0 else 0)
        ball.putpixel((x, y), (14, 14, 20, 255) if (x, y) in HOLES else (grey, grey, grey + 12, 255))
for hole in HOLES:
    holes.putpixel(hole, (255, 246, 190, 255))
ball.save(OUT / "star_projector.png", optimize=True)
holes.save(OUT / "star_projector_holes.png", optimize=True)
