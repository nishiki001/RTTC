#!/usr/bin/env python3
"""The gauge: a cream dial in a brass ring with the needle at each of its 16 places, and the red mark at each quarter. Usage: scripts/art/gauge.py"""
import math
from pathlib import Path

from PIL import Image

from ramps import GOLD, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
CREAM, TICK, NEEDLE, MARK = (232, 224, 196, 255), (120, 108, 84, 255), (40, 32, 28, 255), (208, 36, 24, 255)
MIDDLE, SPAN = 7.5, 130  # degrees to each side of straight up


def at(level, radius):
    angle = math.radians(-SPAN + 2 * SPAN * level / 15)
    return round(MIDDLE + math.sin(angle) * radius), round(MIDDLE - math.cos(angle) * radius)


def dial():
    im = Image.new("RGBA", (16, 16), (*shade(GOLD, 0.3), 255))
    for x in range(2, 14):
        for y in range(2, 14):
            far = math.hypot(x - MIDDLE, y - MIDDLE)
            if far < 5.2:
                im.putpixel((x, y), CREAM)
            elif far < 6.6:
                im.putpixel((x, y), (*shade(GOLD, 0.75 - (x + y - 15) / 30), 255))
    for level in (0, 3.75, 7.5, 11.25, 15):
        im.putpixel(at(level, 4.4), TICK)
    return im


for level in range(16):
    im = dial()
    for step in range(10):
        im.putpixel(at(level, step * 0.42), NEEDLE)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        im.putpixel((x, y), NEEDLE)
    im.save(OUT / f"gauge_{level}.png", optimize=True)
for quarter in range(1, 5):
    im = Image.new("RGBA", (16, 16))
    level = 1 + int(quarter * 14 / 4) if quarter < 4 else 15
    for radius in (4.6, 5.4, 6):
        im.putpixel(at(level, radius), MARK)
    im.save(OUT / f"gauge_mark_{quarter}.png", optimize=True)
