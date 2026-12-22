#!/usr/bin/env python3
"""Oil: vanilla's water, black and opaque, and what holds it. Usage: scripts/art/oil.py <programmer_art.zip> <minecraft_resources.jar>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
OIL = [(6, 6, 8), (14, 14, 18), (24, 24, 30), (44, 44, 54)]
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def vanilla(name, source=art):
    return Image.open(io.BytesIO(source.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


for flow in ("still", "flow"):
    water = vanilla(f"block/water_{flow}", game)
    levels = [sum(p[:3]) for p in water.get_flattened_data()]
    low, high = min(levels), max(levels)
    oil = Image.new("RGBA", water.size)
    oil.putdata([(*shade(OIL, (v - low) / max(1, high - low)), 255) for v in levels])
    oil.save(OUT / f"block/oil_{flow}.png", optimize=True)
    (OUT / f"block/oil_{flow}.png.mcmeta").write_bytes(game.read(f"assets/minecraft/textures/block/water_{flow}.png.mcmeta"))


def bucket(name, colours):
    im = vanilla("item/water_bucket")
    for x in range(16):
        for y in range(16):
            r, g, b, a = im.getpixel((x, y))
            if a and b > r + 30:
                im.putpixel((x, y), (*shade(colours, (r + g + b) / 3 / 160), 255))
    im.save(OUT / f"item/{name}_bucket.png", optimize=True)


bucket("oil", OIL)

hose = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        ring = y % 8 == 0
        level = (0.35, 0.6, 0.85, 0.5)[x % 4] if ring else (0.05, 0.2, 0.35, 0.12)[x % 4]
        hose.putpixel((x, y), (*shade(BRONZE, level), 255) if ring else (round(90 * level + 20), round(90 * level + 20), round(96 * level + 22), 255))
hose.save(OUT / "block/pump_hose.png", optimize=True)
