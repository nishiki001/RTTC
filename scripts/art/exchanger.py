"""The exchanger: a tool with two blocks that go around each other at its tip. Usage: scripts/art/exchanger.py"""
from pathlib import Path

from PIL import Image

from ramps import COPPER, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
TOOL = """
.........bbbb...
.........bBBb.rr
.........bBBbrRr
........sbbbbrRr
.......sSs..rrrr
......sSkS......
.....sSkSsaaa...
....sSkSs.aAAa..
...ccSSs..aAAa..
..cCccs...aaaa..
.sScCc..........
.dsSc...........
ddsd............
kdd.............
.k..............
................
""".strip().splitlines()
COLOURS = {"s": shade(STEEL, 0.35), "S": shade(STEEL, 0.85), "k": (30, 30, 36), "d": shade(STEEL, 0.1), "c": shade(COPPER, 0.3), "C": shade(COPPER, 0.9),
           "b": (108, 108, 108), "B": (150, 150, 150), "a": (126, 58, 44), "A": (178, 90, 70), "r": (96, 40, 170), "R": (190, 130, 250)}
image = Image.new("RGBA", (16, 16))
for y, row in enumerate(TOOL):
    for x, c in enumerate(row):
        if c != ".":
            image.putpixel((x, y), (*COLOURS[c], 255))
image.save(OUT / "exchanger.png", optimize=True)
