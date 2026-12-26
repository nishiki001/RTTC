#!/usr/bin/env python3
"""The shared screen in wood, stone, bronze and coke oven bricks: textures/gui/sprites/panel/background_<skin>.png and slot_<skin>.png. Metal is in electric.py.
Usage: scripts/art/panel_skins.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
PANEL = OUT / "gui/sprites/panel"
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGBA")


def skin(name, block, ink, strength, pale):
    """The same screen out of another block, softened so that text on it stays readable, and a slot to match. pale: how much white. ink: light, dark, darker, middle."""
    lit, shadow, line, hole = ink
    count = block.width * block.height
    mean = tuple(sum(p[c] for p in block.convert("RGB").get_flattened_data()) // count for c in range(3))
    calm = Image.blend(Image.new("RGBA", block.size, (*mean, 255)), block.convert("RGBA"), strength)
    calm = Image.blend(calm, Image.new("RGBA", block.size, (255, 244, 226, 255)), pale)
    im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), calm.getpixel(((x - 8) % 16, (y - 8) % 16)))
    pen = ImageDraw.Draw(im)
    pen.rectangle((0, 0, 31, 31), outline=line)
    pen.rectangle((1, 1, 30, 30), outline=shadow)
    pen.line((1, 1, 29, 1), fill=lit)
    pen.line((1, 1, 1, 29), fill=lit)
    for p in ((0, 0), (31, 0), (0, 31), (31, 31)):
        im.putpixel(p, (0, 0, 0, 0))
    im.save(PANEL / f"background_{name}.png", optimize=True)
    (PANEL / f"background_{name}.png.mcmeta").write_text((PANEL / "background.png.mcmeta").read_text())
    im = Image.new("RGBA", (18, 18), hole)
    pen = ImageDraw.Draw(im)
    pen.line((0, 0, 16, 0), fill=line)
    pen.line((0, 0, 0, 16), fill=line)
    pen.line((17, 1, 17, 17), fill=lit)
    pen.line((1, 17, 17, 17), fill=lit)
    im.save(PANEL / f"slot_{name}.png", optimize=True)


skin("wood", vanilla("oak_planks"), ((222, 190, 130), (104, 80, 44), (52, 38, 20), (150, 120, 74)), 0.6, 0)
skin("stone", vanilla("stone"), ((196, 196, 196), (88, 88, 88), (44, 44, 44), (104, 104, 104)), 0.6, 0.15)
skin("bronze", Image.open(OUT / "block/bronze_casing.png"), ((244, 214, 176), (120, 80, 48), (62, 40, 24), (150, 112, 78)), 0.5, 0.3)
skin("coke_oven", Image.open(OUT / "block/kiln_bricks.png"), ((236, 216, 184), (110, 84, 62), (56, 40, 28), (134, 108, 84)), 0.5, 0.3)
