#!/usr/bin/env python3
"""Tin, bronze, steel and uranium: Programmer Art's iron ore, raw iron, ingot and block recoloured, tin to a pale, cold blue, bronze to a brownish gold, steel to a dark blue-grey, uranium to green.

Deepslate only exists in normal worlds, which keep vanilla's texture for it, so that one is the base there.
Usage: scripts/art/metals.py <programmer_art.zip> <minecraft client resources.jar>
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COBALT, COPPER, GOLD, IRON_ORE, LITHIUM, NEODYMIUM, NIOBIUM, SODIUM, STEEL, TIN, TITANIUM, URANIUM, shade, tinted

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
for name, base, ramp in (("tin_ore", iron, TIN), ("deepslate_tin_ore", image(game, "block/deepslate"), TIN), ("uranium_ore", iron, URANIUM),
                         ("deepslate_uranium_ore", image(game, "block/deepslate"), URANIUM)):
    ore = base.copy()
    for at, p in specks.items():
        ore.putpixel(at, (*shade(ramp, 0.45 + 0.55 * (brightness(p) - low) / (high - low)), 255))
    ore.save(OUT / f"block/{name}.png", optimize=True)

for name, ramp, base in (("tin_ingot", TIN, image(art, "item/iron_ingot")), ("raw_tin", TIN, Image.open(RAW_IRON).convert("RGBA")),
                         ("uranium_ingot", URANIUM, image(art, "item/iron_ingot")), ("raw_uranium", URANIUM, Image.open(RAW_IRON).convert("RGBA")),
                         ("bronze_ingot", BRONZE, image(art, "item/iron_ingot")), ("steel_ingot", STEEL, image(art, "item/iron_ingot")),
                         ("titanium_ingot", TITANIUM, image(art, "item/iron_ingot")), ("niobium_ingot", NIOBIUM, image(art, "item/iron_ingot")), ("raw_niobium", NIOBIUM, Image.open(RAW_IRON).convert("RGBA")), ("titanium_dust", TITANIUM, image(art, "item/gunpowder")),
                         ("cobalt_dust", COBALT, image(art, "item/gunpowder")), ("neodymium_dust", NEODYMIUM, image(art, "item/gunpowder")),
                         ("sodium", SODIUM, image(art, "item/iron_ingot")), ("lithium", LITHIUM, image(art, "item/iron_ingot")),
                         *((f"crushed_{metal}", ramp, image(art, "item/gunpowder")) for metal, ramp in
                           (("iron", IRON_ORE), ("copper", COPPER), ("gold", GOLD), ("tin", TIN), ("uranium", URANIUM), ("niobium", NIOBIUM)))):
    solid = {at: p for at, p in pixels(base).items() if p[3]}
    dark, light = min(map(brightness, solid.values())), max(map(brightness, solid.values()))
    for at, p in solid.items():
        base.putpixel(at, (*shade(ramp, (brightness(p) - dark) / (light - dark)), p[3]))
    base.save(OUT / f"item/{name}.png", optimize=True)
tinted(image(art, "block/iron_block"), STEEL, 0.35, 0.75).save(OUT / "block/steel_block.png", optimize=True)
tinted(image(art, "block/iron_block"), TITANIUM, 0.35, 0.85).save(OUT / "block/titanium_block.png", optimize=True)
tinted(image(art, "block/iron_block"), NIOBIUM, 0.35, 0.85).save(OUT / "block/niobium_block.png", optimize=True)
for metal in ("titanium", "neodymium"):
    dust = Image.open(OUT / f"item/{metal}_dust.png").convert("RGBA")
    pile = Image.new("RGBA", (16, 16))
    for y in range(8, 16):
        for x in range(16):
            p = dust.getpixel((x, y))
            if p[3] and (y > 8 or dust.getpixel((max(0, x - 1), y))[3] and dust.getpixel((min(15, x + 1), y))[3]):
                pile.putpixel((x, y), p)
    pile.save(OUT / f"item/{metal}_pile.png", optimize=True)
