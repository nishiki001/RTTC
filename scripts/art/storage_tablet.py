"""The storage tablet: a titanium frame around a screen full of items, with the storage's violet light. Usage: scripts/art/storage_tablet.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
TOOL = """
................
..ssssssssssss..
.sSSSSSSSSSSSSd.
.sSkkkkkkkkkkSd.
.sSkrRkgGkcCkSd.
.sSkrrkggkcckSd.
.sSkkkkkkkkkkSd.
.sSkyYkbBkpPkSd.
.sSkyykbbkppkSd.
.sSkkkkkkkkkkSd.
.sSkwWkoOkgGkSd.
.sSkwwkookggkSd.
.sSkkkkkkkkkkSd.
.sSSSSpPPpSSSSd.
..dddddddddddd..
................
""".strip().splitlines()
COLOURS = {"s": shade(STEEL, 0.95), "S": shade(STEEL, 0.65), "d": shade(STEEL, 0.15), "k": (24, 24, 40), "p": (96, 40, 170), "P": (190, 130, 250), "r": (140, 28, 24), "R": (214, 70, 56),
           "g": (44, 112, 40), "G": (104, 190, 84), "c": (140, 78, 44), "C": (222, 146, 96), "y": (176, 134, 30), "Y": (250, 222, 96), "b": (34, 70, 160), "B": (96, 150, 236),
           "w": (150, 150, 150), "W": (232, 232, 232), "o": (92, 62, 32), "O": (160, 116, 66)}
image = Image.new("RGBA", (16, 16))
for y, row in enumerate(TOOL):
    for x, c in enumerate(row):
        if c != ".":
            image.putpixel((x, y), (*COLOURS[c], 255))
image.save(OUT / "storage_tablet.png", optimize=True)
