#!/usr/bin/env python3
"""The board of the draughts table: 8 x 8 fields of two pixels. Usage: scripts/art/draughts.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
LIGHT, DARK = ((214, 184, 128), (204, 172, 116)), ((84, 56, 34), (74, 48, 28))
board = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        board.putpixel((x, y), (DARK if (x // 2 + y // 2) % 2 else LIGHT)[(x * 5 + y * 3) % 7 < 2])
board.save(OUT / "block/draughts_board.png", optimize=True)
