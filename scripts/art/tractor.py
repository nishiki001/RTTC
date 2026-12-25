"""The item sprite of the Tractor."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (206, 40, 34), "R": (146, 24, 22), "k": (28, 28, 32), "K": (62, 62, 68), "y": (246, 206, 60), "i": (176, 180, 188), "s": (122, 80, 46), "l": (255, 240, 160)}
TRACTOR = """
...i............
...k............
...k...k........
...i....k...s...
...i...k....s...
.rrrrrrr.ssss...
lrrrrrrrrkkkk...
irrrrrrrkkKKkk..
iRRRRRRkkKyyKkk.
.kkkkkkkKyyyyKk.
.kKKkkkkKyyyyKk.
kKyyKk.kkKyyKkk.
kKyyKk..kkKKkk..
.kKKk....kkkk...""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(TRACTOR, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "tractor.png", optimize=True)
