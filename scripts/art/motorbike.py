"""The item sprite of the Motorbike."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (206, 40, 34), "R": (146, 24, 22), "k": (28, 28, 32), "K": (62, 62, 68), "i": (196, 198, 206), "I": (136, 138, 146), "s": (122, 80, 46), "y": (250, 214, 90)}
BIKE = """
...kk...........
....i...........
...yki..........
..yykrrr........
...yirrrrsssss..
...i.rRRRssss.r.
..i..kIiIk..rrr.
.kkk.kiIik.kkkr.
kkKkkkIiIkkkKkk.
kKiKk.kkkkkKiKk.
kkKkk.kkiiiiiii.
.kkk.......kkk..""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BIKE, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "motorbike.png", optimize=True)
