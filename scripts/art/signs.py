#!/usr/bin/env python3
"""The display board (black flaps) and the alarm's red lens, off and on. Usage: scripts/art/signs.py"""
import math
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"

# black flaps, without an edge, so that many are one
board = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        board.putpixel((x, y), (10, 10, 11) if x % 4 == 3 or y % 8 == 7 else (18, 18, 20) if y % 8 == 3 else (32, 33, 35) if y % 8 < 3 else (27, 28, 30))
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
