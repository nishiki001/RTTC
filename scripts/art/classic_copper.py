#!/usr/bin/env python3
"""Old tech-mod style copper: Programmer Art's iron ore, ingot and block recoloured orange, and Beta's gravel.

Writes copper_ore, deepslate_copper_ore, copper_ingot and copper_block to src/main/resources/resourcepacks/classic, and the gravel that
Classic worlds use. Usage: scripts/art/classic_copper.py <programmer_art.zip> <b1.7.3 client.jar>
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

RESOURCES = Path(__file__).resolve().parents[2] / "src/main/resources"
TEXTURES = RESOURCES / "resourcepacks/classic/assets/minecraft/textures"
# dark to light
COPPER = [(92, 40, 16), (150, 70, 30), (196, 98, 44), (226, 128, 66), (246, 170, 108), (255, 214, 168)]

art, beta = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def art_image(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def copper(level):
    """level 0..1 to a colour on the copper ramp."""
    at = max(0, min(1, level)) * (len(COPPER) - 1)
    i = min(int(at), len(COPPER) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(COPPER[i], COPPER[i + 1]))


def brightness(p):
    return sum(p[:3]) / 3


def save(im, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path, optimize=True)


iron, stone = art_image("block/iron_ore"), art_image("block/stone")
specks = {(x, y): iron.getpixel((x, y)) for x in range(16) for y in range(16)
          if max(iron.getpixel((x, y))[:3]) - min(iron.getpixel((x, y))[:3]) > 12}
low, high = min(map(brightness, specks.values())), max(map(brightness, specks.values()))
deepslate = Image.open(TEXTURES / "block/deepslate.png").convert("RGBA")
for name, base in (("copper_ore", iron), ("deepslate_copper_ore", deepslate)):
    ore = base.copy()
    for at, p in specks.items():
        ore.putpixel(at, (*copper(0.3 + 0.55 * (brightness(p) - low) / (high - low)), 255))
    save(ore, TEXTURES / f"block/{name}.png")

ingot = art_image("item/iron_ingot")
ingot.putdata([(*copper(brightness(p) / 255), p[3]) if p[3] else p for p in ingot.getdata()])
save(ingot, TEXTURES / "item/copper_ingot.png")

block = art_image("block/iron_block")
shades = [brightness(p) for p in block.getdata()]
dark, light = min(shades), max(shades)
block.putdata([(*copper(0.42 + 0.4 * (s - dark) / (light - dark)), 255) for s in shades])  # iron's is almost white
save(block, TEXTURES / "block/copper_block.png")

terrain = Image.open(io.BytesIO(beta.read("terrain.png"))).convert("RGB")
save(terrain.crop((48, 16, 64, 32)), RESOURCES / "assets/rttc/textures/classic/block/gravel.png")
