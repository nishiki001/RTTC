"""The sealed charge: industrial TNT dipped in tar up to its label. Usage: scripts/art/sealed_charge.py"""
from pathlib import Path

from PIL import Image

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
TAR = [(16, 16, 20), (30, 30, 36), (48, 48, 56), (74, 74, 86)]

for side in ("side", "top", "bottom"):
    image = Image.open(BLOCKS / f"industrial_tnt_{side}.png").convert("RGB")
    for y in range(16):
        for x in range(16):
            r, g, b = image.getpixel((x, y))
            if r - b > 60:  # yellow
                image.putpixel((x, y), TAR[min(3, (r + g) // 130)])
    image.save(BLOCKS / f"sealed_charge_{side}.png", optimize=True)
