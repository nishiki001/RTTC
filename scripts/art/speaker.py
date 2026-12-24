#!/usr/bin/env python3
"""The front of a speaker, 12 pixels wide, and its wooden sides. Usage: scripts/art/speaker.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/speaker.png"
COLOURS = {"f": (62, 42, 26), "F": (84, 58, 36), "c": (40, 40, 44), "C": (52, 52, 58), "r": (24, 24, 26), "g": (74, 74, 80), "d": (108, 108, 114), "b": (178, 108, 62)}
ROWS = """
FFFFFFFFFFFFFFFF
FfffffffffffffFf
FffffffffffffFFf
FfcCcCcCcCcCcffF
FfCcCrrrrCcCcffF
FfcCrgggdrcCcffF
FfCcrgbbgrCcCffF
FfcCrgbbgrcCcffF
FfCcrdgggrCcCffF
FfcCcrrrrCcCcffF
FfCcCcCcCcrrCffF
FfcCcCcCcrdgrffF
FfCcCcCcCrggrffF
FfcCcCcCcCrrcffF
FfffffffffffffFF
FFFFFFFFFFFFFFFF""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT, optimize=True)
