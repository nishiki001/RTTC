"""Sulphur and its ore: Programmer Art's coal and netherrack with the specks of its iron ore, in yellow. Usage: scripts/art/sulphur.py <programmer_art.zip>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
SULPHUR = [(140, 132, 20), (204, 200, 36), (236, 236, 72), (252, 252, 160)]
art = zipfile.ZipFile(sys.argv[1])


def image(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def recolour(target, spots):
    low, high = min(spots.values()), max(spots.values())
    for at, light in spots.items():
        target.putpixel(at, (*shade(SULPHUR, 0.15 + 0.85 * (light - low) / (high - low)), 255))
    return target


def spots(im, wanted):
    return {(x, y): sum(im.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if wanted(im.getpixel((x, y)))}


specks = spots(image("block/iron_ore"), lambda p: max(p[:3]) - min(p[:3]) > 12)
crust = {((x + dx) % 16, y): 0.7 * light for (x, y), light in specks.items() for dx in (-1, 1)} | specks  # wider than gold ore's
recolour(image("block/netherrack"), crust).save(OUT / "block/sulphur_ore.png", optimize=True)
coal = image("item/coal")
recolour(coal.copy(), spots(coal, lambda p: p[3] > 0)).save(OUT / "item/sulphur.png", optimize=True)
