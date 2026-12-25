"""Peat, wet and dried. Usage: scripts/art/peat.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
WET = [(30, 20, 14), (48, 33, 22), (66, 47, 30), (88, 64, 40)]
DRY = [(70, 48, 30), (102, 72, 45), (128, 94, 60), (156, 120, 80)]
FIBRES = [(1, 2, 5), (9, 1, 4), (5, 5, 6), (12, 7, 4), (0, 9, 4), (7, 10, 7), (2, 13, 5), (11, 14, 4)]
for name, ramp, cracks in (("peat", WET, False), ("dried_peat", DRY, True)):
    noise = random.Random(9)
    image = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            image.putpixel((x, y), shade(ramp, 0.5 + noise.uniform(-0.35, 0.3)))
    for x, y, long in FIBRES:
        for i in range(long):
            image.putpixel(((x + i) % 16, (y + (i > long // 2)) % 16), ramp[3])
    if cracks:
        for x, y in [(4, 0), (4, 1), (5, 2), (5, 3), (4, 4), (3, 4), (2, 5), (1, 5), (0, 6), (6, 4), (7, 5), (8, 5), (9, 6), (9, 7), (10, 8), (10, 9), (9, 10), (8, 11), (8, 12), (7, 13), (6, 14), (5, 15), (11, 8), (12, 9), (13, 9), (14, 10), (15, 10)]:
            image.putpixel((x, y), (46, 30, 18))
    image.save(OUT / f"{name}.png", optimize=True)
