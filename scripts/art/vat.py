#!/usr/bin/env python3
"""The agitated vat: upright oak planks in two thin iron hoops, and the tanning agent. Usage: scripts/art/vat.py <programmer_art.zip>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
BARK = [(38, 22, 12), (74, 46, 26), (112, 72, 42), (150, 102, 62)]
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


planks = vanilla("block/oak_planks").transpose(Image.Transpose.ROTATE_90)
side = planks.copy()
for top in (3, 12):
    for x in range(16):
        side.putpixel((x, top), (*shade(IRON, 0.7), 255))
        r, g, b, _ = side.getpixel((x, top + 1))
        side.putpixel((x, top + 1), (r * 3 // 4, g * 3 // 4, b * 3 // 4, 255))  # its shadow
side.save(OUT / "block/agitated_vat_side.png", optimize=True)
planks.save(OUT / "block/agitated_vat_planks.png", optimize=True)

powder = vanilla("item/gunpowder")
solid = {(x, y): sum(powder.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if powder.getpixel((x, y))[3]}
low, high = min(solid.values()), max(solid.values())
for at, level in solid.items():
    powder.putpixel(at, (*shade(BARK, (level - low) / (high - low)), 255))
powder.save(OUT / "item/tanning_agent.png", optimize=True)
