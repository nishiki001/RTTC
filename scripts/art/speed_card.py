#!/usr/bin/env python3
"""The speed card: a green board with gold contacts and two arrows. Usage: scripts/art/speed_card.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"x": (20, 48, 28), "B": (44, 110, 56), "b": (32, 84, 44), "l": (74, 146, 80), "g": (226, 176, 48), "G": (252, 226, 110), "o": (150, 104, 24), "r": (214, 60, 36), "R": (250, 130, 84), "d": (130, 28, 20)}
PICTURE = """
................
................
.xxxxxxxxxxxxxx.
.xlllllllllllbx.
.xlRrBBBRrBBBbx.
.xlBRrBBBRrBBbx.
.xlBBRrBBBRrBbx.
.xlBBBRrBBBRrbx.
.xlBBrdBBBrdBbx.
.xlBrdBBBrdBBbx.
.xlrdBBBrdBBBbx.
.xbbbbbbbbbbbbx.
.xxxxxxxxxxxxxx.
..GgoGgoGgoGgo..
..ggoggoggoggo..
................""".split()
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(PICTURE):
    for x, letter in enumerate(row):
        if letter != ".":
            im.putpixel((x, y), (*COLOURS[letter], 255))
im.save(OUT / "speed_card.png")
