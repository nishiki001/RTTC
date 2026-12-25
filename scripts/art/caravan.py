"""The item sprite of the Caravan."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"w": (234, 234, 230), "W": (196, 198, 200), "r": (206, 40, 34), "R": (146, 24, 22), "b": (140, 200, 240), "B": (96, 150, 200), "o": (170, 132, 80), "O": (120, 90, 52), "k": (28, 28, 32), "i": (150, 154, 162)}
CARAVAN = """
...wwwwwwwwww...
..wwwwwwwwwwwW..
.wwwwwwwwwwwwwW.
.wbbbbwwoooowwW.
.wbbbBwwobboOwW.
.wbbBBwwobBoOwW.
.wwwwwwwooooOwW.
.rrrrrrroooiOrR.
.rrrrrrrooooOrR.
.wwwwwwwooooOwW.
.WWWWkkkOOOOOWW.
iikkkkikkkkkkk..
.....kkk........""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(CARAVAN, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "caravan.png", optimize=True)
