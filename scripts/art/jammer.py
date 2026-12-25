"""The Teleport Jammer. Usage: scripts/art/jammer.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
EYE = [(8, 40, 34), (18, 92, 74), (44, 160, 122), (150, 236, 190)]
for name, on in (("teleport_jammer", False), ("teleport_jammer_on", True)):
    image = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            rim = min(x, y, 15 - x, 15 - y)
            far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if rim < 2:
                colour = shade(STEEL, 0.85 if min(x, y) == 0 else 0.15 if max(x, y) == 15 or rim == 1 else 0.5)
            elif abs(x - y) <= 1:  # a bar across, as on a sign that forbids something
                colour = shade([(70, 14, 14), (150, 28, 24), (226, 60, 44)], (0.9 if x == y else 0.5) if on else 0.1)
            elif far < 5.2:
                colour = (12, 16, 18) if far < 1.8 else shade(EYE, (0.95 if far < 3.4 else 0.6) if on else (0.35 if far < 3.4 else 0.1))
            else:
                colour = (40, 20, 52) if on else (28, 28, 34)
            image.putpixel((x, y), colour)
    image.save(OUT / f"{name}.png", optimize=True)
