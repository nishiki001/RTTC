#!/usr/bin/env python3
"""Dominoes in grey, for the game to tint: the face at the left, the edge beside it, the top below. Usage: scripts/art/domino.py"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
FACE = """
nnnnnnno
nwwwwwwd
nwkwwkwd
nwwwwwwd
nwkwwkwd
nddddddd
nwwwwwwd
nwkwwwwd
nwwkwwwd
nwwwkwwd
nwwwwwwd
oddddddd
""".split()
LIGHT = {"n": 255, "w": 236, "o": 215, "d": 190, "k": 40}
noise = random.Random("domino")
im = Image.new("RGBA", (16, 16))


def put(x, y, light):
    im.putpixel((x, y), (light,) * 3 + (255,))


for y, row in enumerate(FACE):
    for x, c in enumerate(row):
        put(x, y, LIGHT[c] - (noise.randint(0, 8) if c == "w" else 0))
    put(8, y, 205)
    put(9, y, 180)
for x in range(8):
    put(x, 12, 250)
    put(x, 13, 225)
im.save(OUT / "domino.png", optimize=True)
