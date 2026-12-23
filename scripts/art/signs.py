#!/usr/bin/env python3
"""The display board (dark glass in a steel frame) and the alarm's red lens, off and on. Usage: scripts/art/signs.py"""
import math
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
GLASS = [(10, 20, 12), (16, 30, 18)]

board = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        edge = min(x, y, 15 - x, 15 - y)
        if edge == 0:
            colour = shade(STEEL, 0.8 if y == 0 or x == 0 else 0.35)
        else:
            colour = GLASS[(x + 2 * y) % 5 == 0 or (x - y) in (4, 5)]
        board.putpixel((x, y), (*colour, 255))
for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)):
    board.putpixel((x, y), (*shade(STEEL, 0.15), 255))
board.save(OUT / "display_board.png", optimize=True)

OFF = [(58, 8, 8), (104, 14, 12), (150, 24, 18), (196, 60, 44)]
ON = [(170, 22, 10), (232, 52, 24), (255, 120, 60), (255, 226, 170)]
for name, ramp in (("alarm", OFF), ("alarm_on", ON)):
    lens = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            far = math.hypot(x - 6.5, y - 6.5) / 8
            lens.putpixel((x, y), (*ramp[0 if (x + y) % 4 == 3 else 3 if far < 0.18 else 2 if far < 0.4 else 1], 255))
    lens.save(OUT / f"{name}.png", optimize=True)
