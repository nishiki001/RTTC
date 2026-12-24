#!/usr/bin/env python3
"""The carousel in the hand. Usage: scripts/art/carousel.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (178, 36, 32), "R": (214, 62, 52), "w": (222, 222, 222), "W": (246, 246, 246), "y": (250, 214, 74), "g": (206, 150, 34), "i": (150, 154, 164), "h": (236, 232, 222), "b": (126, 84, 46), "k": (40, 30, 26),
           "p": (170, 136, 82), "q": (120, 94, 54)}
ROWS = """
.......yy.......
......RWWR......
....RRWWWWRR....
..RRRWWRRWWRRR..
.RRRWWRRRRWWRRR.
rrywwyrryrrywwyr
rr.ww.rr.rr.ww.r
...i...gg...i...
.h.i...yy.b.i...
hhhih..gg.bbib..
..hihh.yy..bibb.
..hhhh.gg..bbbb.
..kh.h.yy..kb.b.
...i...gg...i...
pppppppppppppppp
gqqqqqqqqqqqqqqg""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "carousel.png", optimize=True)
