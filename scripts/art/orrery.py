#!/usr/bin/env python3
"""The earth and the sun of the orrery, for small cubes. Usage: scripts/art/orrery.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
COLOURS = {"b": (44, 92, 190), "B": (58, 112, 214), "g": (76, 160, 58), "G": (98, 184, 72), "y": (206, 190, 120), "w": (240, 244, 250)}
ROWS = """
wwwwwwwwwwwwwwww
wwBwwwwwwwbwwwww
bGGGwbbBwGGGGGGb
bGGgGBbbGGGgGGgB
BbGggbBbGgGGggbb
bbbGgbbbbyyggGbB
bBbbgGbbyyyybGbb
bbbBbGGbyygGgbbB
BbbbgGGgbGggbbbb
bbBbGGgbbbggbBbb
bbbbGgbbBbgbbbGG
bBbbGbbbbbbbbbGg
bbbbgbBbbbbBbbbb
wbbbbbbbbbbbbbbw
wwwwbbwwwwwbwwww
wwwwwwwwwwwwwwww""".strip("\n").split("\n")
im = Image.new("RGB", (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        im.putpixel((x, y), COLOURS[c])
im.save(OUT / "orrery_earth.png", optimize=True)
SUN = [(255, 214, 64), (255, 228, 104), (255, 190, 44), (255, 242, 160)]
im = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        im.putpixel((x, y), SUN[(x // 3 * 7 + y // 3 * 5 + x // 3 * (y // 3)) % 4])
im.save(OUT / "orrery_sun.png", optimize=True)
