#!/usr/bin/env python3
"""Tin: Programmer Art's iron ore, raw iron and ingot recoloured to a pale, cold blue.

Deepslate only exists in normal worlds, which keep vanilla's texture for it, so that one is the base there.
Usage: scripts/art/tin.py <programmer_art.zip> <minecraft client resources.jar>
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

RESOURCES = Path(__file__).resolve().parents[2] / "src/main/resources"
OUT = RESOURCES / "assets/rttc/textures"
RAW_IRON = RESOURCES / "resourcepacks/classic/assets/minecraft/textures/item/raw_iron.png"
# dark to light
TIN = [(44, 58, 72), (84, 106, 124), (128, 154, 172), (170, 196, 210), (206, 226, 234), (242, 250, 252)]
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def image(source, name):
    return Image.open(io.BytesIO(source.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def tin(level):
    at = max(0, min(1, level)) * (len(TIN) - 1)
    i = min(int(at), len(TIN) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(TIN[i], TIN[i + 1]))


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
        ore.putpixel(at, (*tin(0.45 + 0.55 * (brightness(p) - low) / (high - low)), 255))
    ore.save(OUT / f"block/{name}.png", optimize=True)

for name, base in (("tin_ingot", image(art, "item/iron_ingot")), ("raw_tin", Image.open(RAW_IRON).convert("RGBA"))):
    solid = {at: p for at, p in pixels(base).items() if p[3]}
    dark, light = min(map(brightness, solid.values())), max(map(brightness, solid.values()))
    for at, p in solid.items():
        base.putpixel(at, (*tin((brightness(p) - dark) / (light - dark)), p[3]))
    base.save(OUT / f"item/{name}.png", optimize=True)
