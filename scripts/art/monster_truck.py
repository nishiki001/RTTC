"""The item sprite of the Monster Truck."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (206, 40, 34), "R": (146, 24, 22), "o": (240, 130, 30), "y": (250, 210, 60), "k": (28, 28, 32), "K": (66, 66, 72), "i": (170, 174, 182), "b": (140, 200, 240)}
TRUCK = """
....y.y.........
...rrrrr........
...rb.br.i......
...rb.br.i......
rrrrrrrrrrrrrrrr
yrooroorrorrrrrR
iyyoyyoyyoyrRRRi
.KkkkK..iiKkkkK.
KkkkkkK..KkkkkkK
kkKiKkkiikkKiKkk
kkiiikkiikkiiikk
kkKiKkk..kkKiKkk
KkkkkkK..KkkkkkK
.KkkkK....KkkkK.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(TRUCK, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "monster_truck.png", optimize=True)
