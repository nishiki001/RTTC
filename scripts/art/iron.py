#!/usr/bin/env python3
"""The iron plate and the hammer, in the colours of vanilla's Programmer Art tools. Usage: scripts/art/iron.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
EDGE, WHITE, LIGHT, MIDDLE = (68, 68, 68), (255, 255, 255), (216, 216, 216), (193, 193, 193)  # the iron shovel's head
COLOURS = {
    "#": EDGE, "w": WHITE, "l": LIGHT, "m": MIDDLE,
    "o": (40, 30, 11), "b": (73, 54, 21), "h": (104, 78, 30), "t": (137, 103, 39),  # its handle
}
HAMMER = """
................
.......###......
......#ww##.....
.....#wwll##....
.....#wlllm##...
......#lllmm##..
.......#llmmm#..
........#lmmm#..
.......bt#mm#...
......bho.##....
.....bto........
....bho.........
..obto..........
..bto...........
...bo...........
................
"""


def hammer():
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(HAMMER.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


def plate(size=12):
    """A flat square, lit from the top left."""
    im = Image.new("RGBA", (16, 16))
    ramp = [WHITE, (236, 236, 236), LIGHT, (204, 204, 204), MIDDLE, (168, 168, 168)]
    margin = (16 - size) // 2
    for y in range(size):
        for x in range(size):
            edge = x in (0, size - 1) or y in (0, size - 1)
            colour = EDGE if edge else ramp[min(5, (x + y - 2) * 6 // (2 * size - 5))]
            im.putpixel((x + margin, y + margin), (*colour, 255))
    return im


hammer().save(OUT / "hammer.png")
plate().save(OUT / "iron_plate.png")
