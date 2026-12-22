#!/usr/bin/env python3
"""The metal chests: vanilla's old iron block in each metal's colours, in the layout of vanilla's chest model.
Usage: scripts/art/chests.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, COPPER, IRON, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
IRON_BLOCK = Image.open(zipfile.ZipFile(sys.argv[1]).open("assets/minecraft/textures/block/iron_block.png")).convert("RGBA")


def sheet(im, metal, ramp, x, y, width, height):
    """The metal's block with a dark edge, like the edge of a wooden chest. Chest textures are upside down."""
    im.paste(metal.crop((1, 1, 1 + width, 1 + height)).transpose(Image.Transpose.FLIP_TOP_BOTTOM), (x, y))
    for py in range(height):
        for px in range(width):
            if px in (0, width - 1) or py in (0, height - 1):
                im.putpixel((x + px, y + py), (*shade(ramp, 0.1), 255))


def box(im, metal, ramp, y, height):
    """14 x height x 14 pixels: the underside, the top, then the four sides."""
    sheet(im, metal, ramp, 14, y, 14, 14)
    sheet(im, metal, ramp, 28, y, 14, 14)
    for side in range(4):
        sheet(im, metal, ramp, side * 14, y + 14, 14, height)


for name, ramp, low, high in (("copper", COPPER, 0.5, 0.75), ("iron", IRON, 0.55, 0.9), ("bronze", BRONZE_BLOCK, 0.5, 0.75)):
    metal = tinted(IRON_BLOCK, ramp, low, high)
    chest = Image.new("RGBA", (64, 64))
    box(chest, metal, ramp, 0, 5)
    box(chest, metal, ramp, 19, 10)
    for y in range(5):  # the lock
        for x in range(6):
            chest.putpixel((x, y), (*shade(IRON, 0.35 if x in (1, 4) or y in (1, 4) else 0.75), 255))
    (OUT / "entity/chest").mkdir(parents=True, exist_ok=True)
    chest.save(OUT / f"entity/chest/{name}.png", optimize=True)
    metal.save(OUT / f"block/{name}_chest.png", optimize=True)  # only for the bits that fly off
