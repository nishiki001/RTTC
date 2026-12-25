"""The bearing of the void wheel: a machine casing with a dark eye and a ring of end stone. Usage: scripts/art/void_wheel.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
image = Image.open(BLOCKS / "machine_casing.png").convert("RGB")
for y in range(16):
    for x in range(16):
        out = (x - 7.5) ** 2 + (y - 7.5) ** 2
        if out < 6:
            image.putpixel((x, y), shade(STEEL, 0.9 if x + y < 15 else 0.6))
        elif out < 17:
            image.putpixel((x, y), (22, 12, 34) if (x * 3 + y * 5) % 7 else (112, 60, 150))
        elif out < 34:
            image.putpixel((x, y), (222, 226, 164) if x + y < 15 else (178, 182, 122))
image.save(BLOCKS / "void_wheel_front.png", optimize=True)
