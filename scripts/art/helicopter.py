"""The item sprite of the Helicopter."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (196, 44, 38), "R": (142, 26, 24), "k": (36, 36, 40), "y": (240, 200, 50), "g": (190, 226, 240), "i": (190, 190, 190), "I": (120, 120, 120), "w": (236, 236, 236), "s": (110, 70, 40)}
CRAFT = """
................
ykkkkkkkkkkkky..
......ii........
.....kkkk.......
...rrrrrrr....w.
..iggirrrr...ww.
.iggsirrrrrrrrwk
.iggsirrrrRRRRRk
.rrrrrrrrrR...k.
.rrrrrrrrRR.....
..RRRRRRRR......
...I....I.......
.iiiiiiiiiii....
................""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(CRAFT, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "helicopter.png", optimize=True)
