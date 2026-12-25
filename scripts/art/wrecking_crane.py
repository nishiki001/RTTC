"""The item sprite of the Wrecking Crane."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"y": (246, 200, 50), "Y": (190, 142, 28), "k": (28, 28, 32), "K": (66, 66, 72), "i": (150, 154, 162), "I": (96, 100, 108), "b": (140, 200, 240), "w": (200, 204, 210)}
CRANE = """
..kY............
..kyY...........
..k.yY..........
..k..yY.........
..k...yY........
..k....yY.......
..k.....yYyyy...
.iII.....yybbY..
iwiII....yybbYii
iiiII...YyyyyyII
iiIII...yyyyyyYi
.III...KkKkKkKkK
.......kKIkIkIKk
........KkKkKkK.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(CRANE, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "wrecking_crane.png", optimize=True)
