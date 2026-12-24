#!/usr/bin/env python3
"""A kite: its cloth in greys that get dyed, its frame, a bow of the tail, and the item. Usage: scripts/art/kite.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
WOOD, DARK, STRING = (134, 96, 58, 255), (92, 62, 36, 255), (226, 226, 226, 255)


def half(y, cross, height):
    """How wide the cloth is to each side in this row."""
    return round(7 * y / cross) if y <= cross else round(7 * (height - y) / (height - cross))


cloth, frame = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    w = half(y, 5, 15)
    for x in range(7 - w, 9 + w):
        edge = x in (7 - w, 8 + w)
        grey = 170 if edge else 255 if (x < 8) == (y < 5) else 214
        cloth.putpixel((x, y), (grey, grey, grey, 255))
    frame.putpixel((7, y), WOOD)
    frame.putpixel((8, y), DARK)
for x in range(1, 15):
    frame.putpixel((x, 5), WOOD if x % 5 else DARK)
cloth.save(OUT / "block/kite.png", optimize=True)
frame.save(OUT / "block/kite_frame.png", optimize=True)

bow = Image.new("RGBA", (16, 16))
for x in range(5):
    for y in range(x, 9 - x):
        grey = 255 if y < 4 else 206
        bow.putpixel((3 + x, 4 + y), (grey, grey, grey, 255))
        bow.putpixel((12 - x, 4 + y), (grey, grey, grey, 255))
bow.save(OUT / "block/kite_bow.png", optimize=True)

# The item leans to the right, with its string at the lower left.
item, sticks = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))


def inside(x, y):
    along, across = (15 - x) + y, (15 - x) - y
    return 0 <= along <= 20 and abs(across) <= (along if along <= 7 else (20 - along) * 7 / 13)


for x in range(16):
    for y in range(16):
        if inside(x, y):
            edge = not all(inside(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            grey = 140 if edge else 250 if ((15 - x) > y) == ((15 - x) + y < 7) else 205
            item.putpixel((x, y), (grey, grey, grey, 255))
for i in range(1, 10):
    sticks.putpixel((15 - i, i), WOOD if i % 3 else DARK)
for i in range(1, 7):
    sticks.putpixel((8 + i, i), WOOD if i % 3 else DARK)
for x, y in ((5, 10), (4, 11), (4, 12), (3, 13), (2, 13), (1, 14), (2, 15), (3, 15)):
    sticks.putpixel((x, y), STRING)
item.save(OUT / "item/kite.png", optimize=True)
sticks.save(OUT / "item/kite_frame.png", optimize=True)
