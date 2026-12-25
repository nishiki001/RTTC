#!/usr/bin/env python3
"""The store desk: planks with a ledger on top and drawers in front, and its screen. Usage: scripts/art/desk.py <programmer_art.zip>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

from stock_screen import stock_screen

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
art = zipfile.ZipFile(sys.argv[1])
planks = Image.open(io.BytesIO(art.read("assets/minecraft/textures/block/oak_planks.png"))).convert("RGBA").crop((0, 0, 16, 16))
LIGHT, DARK, DARKER, SLOT = (222, 190, 130), (104, 80, 44), (52, 38, 20), (150, 120, 74)
IRON, IRON_DARK = (216, 216, 216), (104, 104, 104)
PAGE, INK, LEATHER = (238, 230, 206), (120, 104, 84), (124, 52, 36)


def framed():
    im = planks.copy()
    ImageDraw.Draw(im).rectangle((0, 0, 15, 15), outline=DARK)
    return im


top = framed()
d = ImageDraw.Draw(top)
d.rectangle((2, 3, 13, 12), fill=LEATHER)
d.rectangle((3, 3, 12, 11), fill=PAGE)
d.line((3, 11, 12, 11), fill=(196, 186, 160))
d.line((7, 3, 7, 11), fill=(196, 186, 160))
for y in (5, 7, 9):
    d.line((4, y, 5 + y % 4 // 2, y), fill=INK)
    d.line((9, y, 11, y), fill=INK)
top.save(OUT / "block/store_desk_top.png", optimize=True)

framed().save(OUT / "block/store_desk_side.png", optimize=True)

front = framed()
d = ImageDraw.Draw(front)
for y in (2, 7):
    for x in (2, 9):
        d.rectangle((x, y, x + 4, y + 3), outline=DARKER)
        d.line((x + 1, y + 1, x + 3, y + 1), fill=LIGHT)
        front.putpixel((x + 2, y + 2), (*IRON, 255))
d.rectangle((2, 12, 13, 13), fill=DARKER)
d.line((3, 12, 12, 12), fill=IRON_DARK)
front.save(OUT / "block/store_desk_front.png", optimize=True)

# the screen: the same planks as the automatic workbench
average = tuple(sum(p[c] for p in planks.get_flattened_data()) // 256 for c in range(3))
stock_screen("store_desk", Image.blend(planks, Image.new("RGBA", (16, 16), (*average, 255)), 0.6), LIGHT, DARK, DARKER, SLOT)

COPPER, COPPER_DARK = (206, 118, 78), (138, 70, 42)

# the interface: planks with an iron frame, and a copper socket for the cable in the middle of each side
socket = framed()
d = ImageDraw.Draw(socket)
for x, y in ((1, 1), (12, 1), (1, 12), (12, 12)):
    d.rectangle((x, y, x + 2, y + 2), fill=IRON, outline=IRON_DARK)
d.rectangle((4, 4, 11, 11), fill=IRON, outline=IRON_DARK)
d.rectangle((6, 6, 9, 9), fill=COPPER, outline=COPPER_DARK)
socket.save(OUT / "block/storage_interface.png", optimize=True)

# the cable: leather, wound with copper wire
cable = Image.new("RGBA", (16, 16), LEATHER)
for x in range(16):
    for y in range(16):
        if (x + y) % 5 == 0:
            cable.putpixel((x, y), (*COPPER, 255))
        elif (x + y) % 5 == 1:
            cable.putpixel((x, y), (*COPPER_DARK, 255))
        elif (x * 7 + y * 3) % 11 == 0:
            cable.putpixel((x, y), (96, 38, 26, 255))
cable.save(OUT / "block/storage_cable.png", optimize=True)
