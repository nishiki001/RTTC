#!/usr/bin/env python3
"""The pager in the hand. Usage: scripts/art/pager.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item/pager.png"
COLOURS = {"k": (20, 20, 24), "d": (44, 46, 54), "m": (66, 70, 80), "l": (96, 100, 112), "g": (118, 142, 86), "G": (152, 178, 110), "t": (44, 58, 34), "r": (200, 44, 34), "w": (214, 216, 222), "c": (176, 104, 66)}
ROWS = """
............cc..
............cc..
............cc..
.kkkkkkkkkkkkkk.
klllllllllllllmk
klkkkkkkkkkkkkmk
klkGGGGGGGGGgkmk
klkGtttGtGtGgkmk
klkGGGGGGGGGgkmk
klkGttGttttGgkmk
klkgggggggggGkmk
klkkkkkkkkkkkkmk
klmwwmwwmwwmrrmk
kdmmmmmmmmmmmmdk
.kkkkkkkkkkkkkk.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT, optimize=True)
