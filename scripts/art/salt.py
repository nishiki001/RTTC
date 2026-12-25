"""Salt Crust and Salt. Usage: scripts/art/salt.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
SALT = [(168, 160, 156), (204, 198, 192), (230, 227, 222), (250, 249, 246)]
noise = random.Random(4)
plates = [(3, 3), (11, 2), (7, 9), (14, 9), (2, 13), (11, 14)]


def away(a, b, size=16):
    return sum(min(abs(p - q), size - abs(p - q)) ** 2 for p, q in zip(a, b)) ** 0.5


crust = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        first, second = sorted(away((x, y), plate) for plate in plates)[:2]
        crust.putpixel((x, y), shade(SALT, (0.42 if second - first < 0.9 else 0.8) + noise.uniform(-0.1, 0.1)))
crust.save(OUT / "block/salt_crust.png", optimize=True)

PILE = """
......11......
....113321....
...12333321...
..1233323321..
.123323333211.
12333332333221
11223323322211
..1111111111.."""
salt = Image.new("RGBA", (16, 16))
for y, line in enumerate(PILE.strip("\n").split("\n")):
    for x, c in enumerate(line):
        if c != ".":
            salt.putpixel((x + 1, y + 5), shade(SALT, {"1": 0, "2": 0.45, "3": 0.95}[c]) + (255,))
salt.save(OUT / "item/salt.png", optimize=True)
