"""The item sprite of the Telegraph Wire: a coil of it."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"c": (224, 128, 80), "C": (176, 88, 52), "d": (120, 56, 32)}
WIRE = """
.....cccccc.....
...ccCCCCCCcc...
..cCCccccccCCc..
.cCccCCCCCCccCd.
.cCcCd....dCcCd.
cCcCd......dCcCd
cCcCd......dCcCd
.cCcCd....dCcCd.
.cCccCCCCCCccCd.
..cCCccccccCCd..
...ddCCCCCCddcc.
.....dddddd...cc
...............c""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(WIRE, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "telegraph_wire.png", optimize=True)
