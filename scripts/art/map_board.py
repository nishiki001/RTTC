#!/usr/bin/env python3
"""The dark glass of the rail map: a faint grid without an edge, so that many are one. Usage: scripts/art/map_board.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/map_board.png"
im = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        im.putpixel((x, y), (16, 32, 19) if x % 8 == 0 or y % 8 == 0 else (10, 20, 12))
im.save(OUT, optimize=True)
