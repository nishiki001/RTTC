#!/usr/bin/env python3
"""The duck and the striped counter of the shooting gallery. Usage: scripts/art/gallery.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
COLOURS = {"y": (240, 200, 48), "Y": (255, 232, 110), "d": (196, 146, 26), "o": (226, 112, 26), "k": (24, 22, 20), "w": (244, 244, 240), "r": (196, 40, 32)}
DUCK = """
.........yyyy...
........yYYyyy..
........yYkyyyoo
........yyyyyyoo
........yyyyyd..
.........yyyd...
yy......yyyyd...
yYy...yyyyyyyd..
yYYyyyyyyyyyyyd.
yYyyywwwwwyyyyd.
yyyywwrrrwwyyyd.
.yyywwrrrwwyyyd.
.dyyywwwwwyyyd..
..dyyyyyyyyyd...
...ddddddddd....
....dd...dd....."""
duck = Image.new("RGBA", (16, 16))
for y, row in enumerate(DUCK.strip("\n").split("\n")):
    for x, c in enumerate(row):
        if c != ".":
            duck.putpixel((x, y), (*COLOURS[c], 255))
duck.save(OUT / "pop_up_target.png", optimize=True)
for name in ("side", "front"):
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            red = x // 2 % 2 == 0
            if y < 5 or y == 5 and x % 4 in (0, 1) or y == 5 and x % 4 == 2:  # the awning, with a wavy edge
                c = (196, 40, 32) if red else (238, 236, 230)
                im.putpixel((x, y), tuple(v - (18 if y == 4 else 0) for v in c))
            else:
                line = y in (9, 13)
                im.putpixel((x, y), (74, 52, 32) if line else (122, 88, 54) if (x * 5 + y * 3) % 11 else (104, 74, 44))
    if name == "front":
        small = duck.resize((8, 8), Image.NEAREST)
        im.paste(small, (4, 7), small)
    im.save(OUT / f"gallery_{name}.png", optimize=True)
