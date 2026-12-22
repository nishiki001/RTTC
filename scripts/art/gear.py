#!/usr/bin/env python3
"""Backpack, diving helmet and rock drill. Usage: scripts/art/gear.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COPPER, IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
GLASS = [(38, 78, 104), (70, 128, 160), (120, 184, 212), (196, 234, 246)]
art = zipfile.ZipFile(sys.argv[1])

# grey, because leather is dyed: 0 is the outline
BACKPACK = """
................
.....000000.....
....00....00....
...0000000000...
..033333333320..
..032222222210..
..032222222210..
..011111111110..
..000000000000..
..032222222210..
..030000000010..
..030333332010..
..030322221010..
..030111111010..
...0000000000...
................
""".split()
GREYS = {"0": 70, "1": 150, "2": 200, "3": 245}
BUCKLES = [(5, 7), (5, 8), (10, 7), (10, 8), (7, 10), (8, 10)]


def backpack():
    leather, metal = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
    for y, row in enumerate(BACKPACK):
        for x, c in enumerate(row):
            if c != ".":
                leather.putpixel((x, y), (*[GREYS[c]] * 3, 255))
    for i, at in enumerate(BUCKLES):
        metal.putpixel(at, (*shade(BRONZE, 0.95 if i % 2 == 0 else 0.6), 255))
    return leather, metal


def bronzed(name):
    im = Image.open(art.open(f"assets/minecraft/textures/{name}.png")).convert("RGBA")
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3]:
                im.putpixel((x, y), (*shade(BRONZE, sum(p[:3]) / 765), 255))
    return im


def helmet():
    im = bronzed("item/iron_helmet")
    for y in range(7, 11):
        for x in range(5, 11):
            edge = x in (5, 10) or y == 10
            im.putpixel((x, y), (*(shade(BRONZE, 0.35) if edge else shade(GLASS, 0.9 if x + y == 14 else 0.5 if y == 7 else 0.65)), 255))
    for x in range(4, 12):  # the collar
        im.putpixel((x, 11), (*shade(BRONZE, 0.7 if x < 8 else 0.45), 255))
        im.putpixel((x, 12), (*shade(BRONZE, 0), 255))
    return im


def worn():
    """Closed all around, with a window in front and one at each side."""
    im = Image.new("RGBA", (64, 32))
    im.paste(bronzed("models/armor/iron_layer_1").crop((8, 0, 16, 8)), (8, 0))
    for x in range(32):
        for y in range(8, 16):
            im.putpixel((x, y), (*shade(BRONZE, 0.85 if y == 8 else 0.35 if y == 15 else 0.62 - 0.03 * (y - 8)), 255))
    for first, clear in ((10, True), (2, False), (18, False)):  # the front is open: you see the face
        for x in range(first, first + 4):
            for y in range(10, 14):
                corner = x in (first, first + 3) and y in (10, 13)
                im.putpixel((x, y), (*shade(BRONZE, 0.2), 255) if corner else (0, 0, 0, 0) if clear else (*shade(GLASS, 0.3 + 0.1 * (x - first)), 255))
    return im


def rock_drill():
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            along, side = (x + 15 - y) / 2, x - (15 - y)
            wide = abs(side)
            if 9.5 < along <= 15 and wide <= (15.5 - along) / 1.5:
                edge = wide > (15.5 - along) / 1.5 - 1
                colour = shade(STEEL, 0.1 if edge else 0.95 if (x + side) % 3 == 0 else 0.6)
            elif 8.5 <= along <= 9.5 and wide <= 3:
                colour = shade(IRON, 0.35 if wide == 3 else 0.75)
            elif 4 <= along < 8.5 and wide <= 4:
                colour = shade(BRONZE, 0.05 if wide == 4 else 0.85 if side < -1 else 0.65 if side < 2 else 0.4)
            elif 2 <= along < 4 and wide <= 1:
                colour = shade(IRON, 0.25)
            elif 1 <= along < 2 and wide <= 4:
                colour = shade(COPPER, 0.15 if along < 1.5 else 0.4)
            else:
                continue
            im.putpixel((x, y), (*colour, 255))
    return im


leather, metal = backpack()
leather.save(OUT / "item/backpack.png", optimize=True)
metal.save(OUT / "item/backpack_overlay.png", optimize=True)
helmet().save(OUT / "item/diving_helmet.png", optimize=True)
rock_drill().save(OUT / "item/rock_drill.png", optimize=True)
(OUT / "models/armor").mkdir(parents=True, exist_ok=True)
worn().save(OUT / "models/armor/diving_layer_1.png", optimize=True)
