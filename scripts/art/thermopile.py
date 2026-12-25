"""The Thermopile: strips of two metals. Usage: scripts/art/thermopile.py"""
from pathlib import Path

from PIL import Image

from ramps import COPPER, IRON, STEEL, shade

image = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        rim = min(x, y, 15 - x, 15 - y)
        if rim < 2:
            colour = shade(STEEL, 0.85 if min(x, y) == 0 else 0.15 if max(x, y) == 15 or rim == 1 else 0.5)
        else:
            strip, at = divmod(x - 2, 3)
            light = 0.8 if at == 0 else 0.55 if at == 1 else 0.15
            colour = shade(COPPER if strip % 2 == 0 else IRON, light)
            if y in ((2, 3) if strip % 2 == 0 else (12, 13)) and at == 2:  # joined at the top and the bottom by turns
                colour = shade(COPPER, 0.7)
        image.putpixel((x, y), colour)
image.save(Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/thermopile.png", optimize=True)
