#!/usr/bin/env python3
"""The black glass of the rail map, without an edge, so that many are one. Usage: scripts/art/map_board.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/map_board.png"
im = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        im.putpixel((x, y), (11, 11, 14) if (x + 2 * y) % 7 else (15, 15, 19))
im.save(OUT, optimize=True)
