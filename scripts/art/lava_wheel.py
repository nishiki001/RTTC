"""The bearing of the lava wheel: a machine casing with a steel eye in a ring that glows. Usage: scripts/art/lava_wheel.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
GLOW, NETHER = [(180, 52, 8), (228, 104, 20), (252, 176, 52)], [(30, 14, 18), (52, 26, 32)]
image = Image.open(BLOCKS / "machine_casing.png").convert("RGB")
for y in range(16):
    for x in range(16):
        out = (x - 7.5) ** 2 + (y - 7.5) ** 2
        if out < 6:
            image.putpixel((x, y), shade(STEEL, 0.9 if x + y < 15 else 0.6))
        elif out < 17:
            image.putpixel((x, y), GLOW[(x * 3 + y * 5) % 3])
        elif out < 34:
            image.putpixel((x, y), NETHER[1 if x + y < 15 else 0])
image.save(BLOCKS / "lava_wheel_front.png", optimize=True)
