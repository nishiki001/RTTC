"""Black smokers and the filter of the mineral trap. Usage: scripts/art/seafloor.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import BRONZE, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
DARK = [(22, 22, 26), (44, 44, 50), (68, 66, 72), (100, 96, 100)]
SPOTS = [(150, 84, 38), (196, 134, 50), (92, 130, 104)]
GLOW = [(120, 36, 10), (206, 84, 18), (250, 160, 40), (255, 232, 130)]
WOOL = [(150, 146, 134), (186, 182, 168), (214, 210, 198), (236, 234, 224)]
noise = random.Random(71)
stone = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        lump = (x * 5 + y * 3 + (x * y) % 7) % 9
        stone.putpixel((x, y), shade(DARK, (0.15 if lump < 2 else 0.8 if lump == 8 else 0.45) + noise.uniform(-0.15, 0.15)))
for x, y, c in ((3, 2, 0), (4, 2, 1), (11, 5, 1), (11, 6, 0), (6, 9, 2), (13, 12, 0), (2, 13, 1), (3, 13, 0), (9, 14, 2)):
    stone.putpixel((x, y), SPOTS[c])
stone.save(OUT / "smoker_stone.png", optimize=True)
for x in range(16):
    for y in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5 + noise.uniform(-0.5, 0.5)
        if far < 5.5:
            stone.putpixel((x, y), shade(GLOW, 1 - far / 5) if far < 4 else (14, 12, 14))
stone.save(OUT / "smoker_vent.png", optimize=True)
mesh = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        bar = x % 5 == 0 or y % 5 == 0
        mesh.putpixel((x, y), shade(BRONZE, 0.75 if x % 5 == 0 else 0.35) if bar else shade(WOOL, 0.5 + noise.uniform(-0.3, 0.3)))
for x, y, c in ((2, 3, 1), (8, 7, 0), (12, 2, 0), (3, 12, 0), (13, 13, 1), (7, 11, 1)):
    mesh.putpixel((x, y), SPOTS[c])
mesh.save(OUT / "mineral_filter.png", optimize=True)
