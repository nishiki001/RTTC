"""The item sprite of the Fire Engine."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (206, 40, 34), "R": (146, 24, 22), "k": (26, 26, 30), "g": (90, 92, 100), "y": (246, 206, 60), "w": (232, 232, 232), "i": (176, 180, 188), "b": (80, 140, 255), "s": (134, 96, 58), "c": (150, 206, 240)}
ENGINE = """
c...............
.cc.............
...cii..........
.....iii........
.......kb.......
.www...ki.......
.wwwrrrrki......
rwwwwwwwri.s....
wrwrwrwrrisrrrrr
wwwwwwwwrirrrrry
yyyyyyyyyrrrrrry
rkkkrkkkrrrkkkRi
RkgkRkgkRRRkgkRi
.kkk.kkk...kkk..""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ENGINE, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "fire_engine.png", optimize=True)
