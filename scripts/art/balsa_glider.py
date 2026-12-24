#!/usr/bin/env python3
"""The balsa glider in the hand: the wood, and its coloured wing tips in greys. Usage: scripts/art/balsa_glider.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
WOOD = {"w": (226, 198, 142), "W": (242, 220, 170), "d": (176, 142, 90), "k": (110, 84, 50)}
CLOTH = {"p": (225, 225, 225), "P": (255, 255, 255), "q": (170, 170, 170)}
ROWS = """
..........pp....
.........pPPq...
........wPPq....
........Wwq.....
.......wWw....kk
.......Wwd...kdk
......wWwd..kWd.
......WwwdkkWd..
......wWwdWWd...
.....pwwWWWd....
....pPkWWWWwwwp.
...qPkWWdwWwwpPp
...qkWWdkdddqPPq
..kWWdk.....qqq.
pPWdk...........
.qPp............""".strip("\n").split("\n")
for name, colours in (("balsa_glider_paint", CLOTH), ("balsa_glider", WOOD)):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(ROWS):
        for x, c in enumerate(row):
            if c in colours:
                im.putpixel((x, y), (*colours[c], 255))
    im.save(OUT / f"{name}.png", optimize=True)
