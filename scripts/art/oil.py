#!/usr/bin/env python3
"""Oil: vanilla's water, black and opaque, and what holds it. Usage: scripts/art/oil.py <programmer_art.zip> <minecraft_resources.jar>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
TAR = [(12, 8, 6), (24, 17, 12), (38, 28, 20), (62, 48, 34)]
DIESEL = [(110, 70, 12), (164, 112, 24), (212, 158, 48), (240, 200, 96)]
KEROSENE = [(150, 134, 70), (198, 182, 110), (236, 224, 156), (252, 246, 204)]
ROCKET_FUEL = [(104, 16, 12), (160, 30, 22), (214, 62, 44), (246, 128, 96)]
LUNAR_SOLUTION = [(88, 92, 98), (126, 131, 138), (154, 160, 168), (186, 192, 200)]
BRINE = [(112, 158, 156), (150, 196, 192), (184, 222, 216), (232, 246, 242)]
EXPERIENCE = [(44, 104, 8), (88, 164, 20), (132, 220, 44), (206, 255, 120)]
ASPHALT = [(22, 22, 25), (38, 38, 42), (54, 54, 59), (74, 74, 80)]
YELLOW = [(120, 78, 12), (176, 122, 20), (222, 164, 32), (248, 200, 64)]
OIL = [(6, 6, 8), (14, 14, 18), (24, 24, 30), (44, 44, 54)]
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def vanilla(name, source=art):
    return Image.open(io.BytesIO(source.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def liquid(name, colours):
    for flow in ("still", "flow"):
        water = vanilla(f"block/water_{flow}", game)
        levels = [sum(p[:3]) for p in water.get_flattened_data()]
        low, high = min(levels), max(levels)
        im = Image.new("RGBA", water.size)
        im.putdata([(*shade(colours, (v - low) / max(1, high - low)), 255) for v in levels])
        im.save(OUT / f"block/{name}_{flow}.png", optimize=True)
        (OUT / f"block/{name}_{flow}.png.mcmeta").write_bytes(game.read(f"assets/minecraft/textures/block/water_{flow}.png.mcmeta"))


def bucket(name, colours):
    im = vanilla("item/water_bucket")
    for x in range(16):
        for y in range(16):
            r, g, b, a = im.getpixel((x, y))
            if a and b > r + 30:
                im.putpixel((x, y), (*shade(colours, (r + g + b) / 3 / 160), 255))
    im.save(OUT / f"item/{name}_bucket.png", optimize=True)


for name, colours in (("oil", OIL), ("tar", TAR)):
    liquid(name, colours)
    bucket(name, colours)
bucket("diesel", DIESEL)
bucket("kerosene", KEROSENE)
bucket("ethanol", [(120, 128, 112), (178, 186, 166), (222, 228, 208), (246, 250, 238)])
bucket("plant_oil", [(124, 92, 4), (188, 146, 10), (232, 200, 28), (252, 236, 110)])
bucket("biodiesel", [(60, 88, 10), (104, 144, 22), (156, 200, 44), (206, 236, 112)])
bucket("rocket_fuel", ROCKET_FUEL)
bucket("lunar_solution", LUNAR_SOLUTION)
bucket("brine", BRINE)
bucket("liquid_experience", EXPERIENCE)

gravel = vanilla("block/gravel")
asphalt = Image.new("RGBA", (16, 16))
asphalt.putdata([(*shade(ASPHALT, sum(p[:3]) / 3 / 190), 255) for p in gravel.get_flattened_data()])
asphalt.save(OUT / "block/asphalt.png", optimize=True)

grille = Image.new("RGBA", (16, 16))
grille.putdata([(*shade(STEEL, 0.1 if y % 2 else 0.75), 255) for y in range(16) for x in range(16)])
grille.save(OUT / "block/diesel_grille.png", optimize=True)
paint = Image.new("RGBA", (16, 16))
iron = vanilla("block/iron_block")
for y in range(16):
    for x in range(16):
        level = sum(iron.getpixel((x, y))[:3]) / 765
        paint.putpixel((x, y), (*shade(YELLOW if y not in (5, 6) else OIL, level if y not in (5, 6) else 0.6), 255))
paint.save(OUT / "block/diesel_paint.png", optimize=True)

hose = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        ring = y % 8 == 0
        level = (0.35, 0.6, 0.85, 0.5)[x % 4] if ring else (0.05, 0.2, 0.35, 0.12)[x % 4]
        hose.putpixel((x, y), (*shade(BRONZE, level), 255) if ring else (round(90 * level + 20), round(90 * level + 20), round(96 * level + 22), 255))
hose.save(OUT / "block/pump_hose.png", optimize=True)
