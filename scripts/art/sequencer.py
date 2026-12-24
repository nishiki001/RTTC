#!/usr/bin/env python3
"""The sequencer: a wooden case, and a dark screen with a grid of lights. Usage: scripts/art/sequencer.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
WOOD, EDGE, LINE = (104, 72, 42), (66, 44, 26), (86, 58, 34)
side = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        edge = x in (0, 15) or y in (0, 15)
        side.putpixel((x, y), EDGE if edge else LINE if y % 4 == 3 or (x * 7 + y * 5) % 13 == 0 else WOOD)
side.save(OUT / "sequencer_side.png", optimize=True)
NOTES = {(3, 9), (5, 7), (7, 5), (9, 7), (11, 3), (5, 11), (9, 11)}
for name, lit, dim in (("sequencer", (52, 110, 48), (20, 40, 22)), ("sequencer_on", (99, 243, 91), (30, 66, 30))):
    im = side.copy()
    for y in range(2, 14):
        for x in range(2, 14):
            frame = x in (2, 13) or y in (2, 13)
            colour = (30, 22, 16) if frame else (255, 194, 60) if lit[0] > 90 and y == 11 and (x, y) in NOTES else lit if (x, y) in NOTES else dim if x % 2 and y % 2 else (10, 20, 12)
            im.putpixel((x, y), colour)
    im.save(OUT / f"{name}.png", optimize=True)
