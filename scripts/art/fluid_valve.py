"""The fluid valve: a copper body with an arrow, and a wheel to turn. Usage: scripts/art/fluid_valve.py"""
from pathlib import Path

from PIL import Image

from ramps import COPPER, IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
ARROW = """
...yy...
..yyyy..
.yyyyyy.
...yy...
...yy...
...yy...
""".strip().splitlines()
OVER = """
...bb...
..bbbb..
.bbbbbb.
...bb...
bbbbbbbb
.bb..bb.
""".strip().splitlines()
WHEEL = """
..rRRr..
.r.dd.r.
r..dd..r
RddwwddR
RddwwddR
r..dd..r
.r.dd.r.
..rRRr..
""".strip().splitlines()


def body(arrow):
    image = Image.new("RGBA", (16, 16), (*shade(COPPER, 0.6), 255))
    for i in range(16):
        for x, y, level in ((i, 4, 0.9), (3, i, 0.9), (i, 11, 0.2), (12, i, 0.2), (i, 0, 0.9), (i, 15, 0.2)):
            image.putpixel((x, y), (*shade(COPPER, level), 255))
    for y, row in enumerate(arrow):
        for x, c in enumerate(row):
            if c != ".":
                image.putpixel((4 + x, 5 + y), (250, 236, 168, 255) if c == "y" else (120, 190, 250, 255))
    return image


def wheel(rim, bright):
    image = Image.new("RGBA", (16, 16), (*shade(IRON, 0.3), 255))
    colours = {"r": rim, "R": bright, "d": shade(IRON, 0.35), "w": shade(IRON, 0.9), ".": None}
    for y, row in enumerate(WHEEL):
        for x, c in enumerate(row):
            image.putpixel((4 + x, 4 + y), (*colours[c], 255) if colours[c] else (0, 0, 0, 0))
    return image


body(ARROW).save(OUT / "fluid_valve.png", optimize=True)
body(OVER).save(OUT / "fluid_valve_overflow.png", optimize=True)
wheel((58, 128, 52), (104, 186, 84)).save(OUT / "fluid_valve_open.png", optimize=True)
wheel((140, 28, 24), (206, 58, 44)).save(OUT / "fluid_valve_shut.png", optimize=True)
