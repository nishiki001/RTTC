#!/usr/bin/env python3
"""Tin and bronze: Programmer Art's iron ore, raw iron and ingot recoloured, tin to a pale, cold blue and bronze to a brownish gold.

Deepslate only exists in normal worlds, which keep vanilla's texture for it, so that one is the base there.
Usage: scripts/art/metals.py <programmer_art.zip> <minecraft client resources.jar>
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, TIN, shade

RESOURCES = Path(__file__).resolve().parents[2] / "src/main/resources"
OUT = RESOURCES / "assets/rttc/textures"
RAW_IRON = RESOURCES / "resourcepacks/classic/assets/minecraft/textures/item/raw_iron.png"
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def image(source, name):
    return Image.open(io.BytesIO(source.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def brightness(p):
    return sum(p[:3]) / 3


def pixels(im):
    return {(x, y): im.getpixel((x, y)) for x in range(16) for y in range(16)}


iron = image(art, "block/iron_ore")
specks = {at: p for at, p in pixels(iron).items() if max(p[:3]) - min(p[:3]) > 12}
low, high = min(map(brightness, specks.values())), max(map(brightness, specks.values()))
for name, base in (("tin_ore", iron), ("deepslate_tin_ore", image(game, "block/deepslate"))):
    ore = base.copy()
    for at, p in specks.items():
        ore.putpixel(at, (*shade(TIN, 0.45 + 0.55 * (brightness(p) - low) / (high - low)), 255))
    ore.save(OUT / f"block/{name}.png", optimize=True)

for name, ramp, base in (("tin_ingot", TIN, image(art, "item/iron_ingot")), ("raw_tin", TIN, Image.open(RAW_IRON).convert("RGBA")),
                         ("bronze_ingot", BRONZE, image(art, "item/iron_ingot"))):
    solid = {at: p for at, p in pixels(base).items() if p[3]}
    dark, light = min(map(brightness, solid.values())), max(map(brightness, solid.values()))
    for at, p in solid.items():
        base.putpixel(at, (*shade(ramp, (brightness(p) - dark) / (light - dark)), p[3]))
    base.save(OUT / f"item/{name}.png", optimize=True)
