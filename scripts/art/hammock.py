"""The item sprite of the Hammock."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"r": (178, 44, 40), "R": (132, 30, 28), "w": (232, 232, 232), "W": (184, 184, 184), "l": (200, 164, 84), "d": (96, 72, 40), "D": (66, 48, 26)}
HAMMOCK = """
dD............dD
dDl..........ldD
dD.l........l.dD
dD.rl......lr.dD
dD.wrr....rrw.dD
dD.rwwrrrrwwr.dD
dD.RrrwwwwrrR.dD
dD..WRrrrrRW..dD
dD...RWWWWR...dD
dD.....RR.....dD
dD............dD
ddD..........ddD""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(HAMMOCK, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "hammock.png", optimize=True)
