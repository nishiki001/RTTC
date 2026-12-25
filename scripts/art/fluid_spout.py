"""The fluid spout: a riveted copper tank with a gauge glass. Usage: scripts/art/fluid_spout.py"""
from pathlib import Path

from PIL import Image

from ramps import COPPER, IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
image = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        level = 0.6 if (x + y) % 5 else 0.5
        if x in (0, 15) or y in (0, 7):
            level = 0.9 if x == 0 or y == 0 else 0.2
        if (x in (2, 13)) and y in (2, 5):
            level = 1
        image.putpixel((x, y), shade(COPPER, level))
for y in range(1, 7):
    for x in range(5, 11):
        edge = x in (5, 10) or y in (1, 6)
        image.putpixel((x, y), shade(IRON, 0.35) if edge else (52, 96, 190) if y > 2 else (190, 214, 226))
for y in range(8, 16):  # the lower half: iron, for the frame and the nozzle
    for x in range(16):
        image.putpixel((x, y), shade(IRON, 0.75 if y == 8 or x % 4 == 0 else 0.2 if x % 4 == 3 else 0.45))
image.save(OUT / "fluid_spout.png", optimize=True)
