#!/usr/bin/env python3
"""The quantum storage and its parts: a frame of titanium around a dark plate, with cyan lights. Usage: scripts/art/qsd.py"""
from pathlib import Path

from PIL import Image

from ramps import TITANIUM, shade
from stock_screen import stock_screen

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
CYAN, TEAL, NIGHT, PLATE, VIOLET = (112, 240, 232), (32, 122, 134), (16, 18, 32), (46, 46, 66), (150, 92, 226)
SEAM, SHINE = (30, 30, 46), (66, 66, 92)


def plate():
    im = Image.new("RGBA", (16, 16), (*PLATE, 255))
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                im.putpixel((x, y), (*shade(TITANIUM, 0.9 if x == 0 or y == 0 else 0.2), 255))
            elif edge == 1:
                im.putpixel((x, y), (*shade(TITANIUM, 0.55), 255))
            elif edge == 2:
                im.putpixel((x, y), (*(SEAM if x == 2 or y == 2 else SHINE), 255))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        im.putpixel((x, y), (*shade(TITANIUM, 0.1), 255))
    return im


def paint(name, rows, lit=True, colours=None):
    """Twelve by twelve in the middle."""
    im = plate()
    table = {"c": CYAN if lit else TEAL, "t": TEAL if lit else (22, 58, 70), "v": VIOLET if lit else (60, 44, 92), "n": NIGHT, "w": (236, 255, 255) if lit else TEAL} | (colours or {})
    for y, row in enumerate(rows.strip("\n").split("\n")):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x + 2, y + 2), (*table[c], 255))
    im.save(OUT / f"block/{name}.png", optimize=True)


EYE = """
............
...nnnnnn...
..nttttttn..
.nttccccvvn.
.ntcvvvvcvn.
.ntcvwwvcvn.
.nvcvwwvctn.
.nvcvvvvctn.
.nvvccccttn.
..nttttttn..
...nnnnnn...
............"""
paint("quantum_storage_front", EYE, lit=False)
paint("quantum_storage_front_on", EYE)
paint("quantum_casing", """
............
.nnnnnnnnnn.
............
.nnnnnnnnnn.
............
tttttttttttt
cccccccccccc
............
.nnnnnnnnnn.
............
.nnnnnnnnnn.
............""")
paint("storage_unit", """
............
.nnnnnnnnnn.
.nttttttncn.
.nnnnnnnnnn.
............
.nnnnnnnnnn.
.nttttttncn.
.nnnnnnnnnn.
............
.nnnnnnnnnn.
.nttttttnvn.
.nnnnnnnnnn.""")
paint("export_port", """
............
.nnnnnnnnnn.
.nnnnncnnnn.
.nnnnnccnnn.
.nnnnncccnn.
.ncccccccccn
.ncccccccccn
.nnnnncccnn.
.nnnnnccnnn.
.nnnnncnnnn.
.nnnnnnnnnn.
............""")
paint("crafting_port", """
............
.nnnnnnnnnn.
.ncctcctccn.
.ncctcctccn.
.ntttttttt n
.ncctvvtccn.
.ncctvvtccn.
.ntttttttt n
.ncctcctccn.
.ncctcctccn.
.nnnnnnnnnn.
............""".replace("tttttttt n", "ttttttttn."))

sheet = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        sheet.putpixel((x, y), (*shade(TITANIUM, 0.66 if (x // 4 + y * 5) % 9 else 0.62), 255))
stock_screen("quantum_storage", sheet, shade(TITANIUM, 0.92), shade(TITANIUM, 0.25), shade(TITANIUM, 0), shade(TITANIUM, 0.4))
