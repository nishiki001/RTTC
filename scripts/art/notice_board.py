#!/usr/bin/env python3
"""The dark slate of the notice board, with a little old chalk and no edge, so that many are one. Usage: scripts/art/notice_board.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/notice_board.png"
im = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        im.putpixel((x, y), (46, 62, 54) if (x * 5 + y * 11) % 23 == 0 else (34, 50, 42) if (x * 3 + y * 7) % 17 < 3 else (38, 54, 46))
im.save(OUT, optimize=True)
