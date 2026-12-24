"""The item sprite of the Rope Bridge."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (200, 164, 84), "R": (150, 116, 48), "p": (188, 152, 98), "P": (150, 118, 72), "d": (96, 72, 40)}
BRIDGE = """
d..............d
dr............rd
d.rr........rr.d
d...rrrrrrrr...d
d...R..RR..R...d
dP..R..RR..R..Pd
dPP.R..RR..R.PPd
dppPR..RR..RPppd
..dppP.RR.PppPd.
...ddppPPpppd...
.....ddddddd....""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BRIDGE, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "rope_bridge.png", optimize=True)
