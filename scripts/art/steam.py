#!/usr/bin/env python3
"""The steam machines: riveted bronze, a firebox and a flywheel. Usage: scripts/art/steam.py <programmer_art.zip>"""
import math
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, COPPER, IRON, STEEL, TIN, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGBA")


def casing():
    im = tinted(vanilla("iron_block"), BRONZE_BLOCK, 0.52, 0.66)
    for i in range(16):
        for x, y, level in ((i, 0, 0.75), (0, i, 0.75), (i, 15, 0.25), (15, i, 0.25)):
            im.putpixel((x, y), (*shade(BRONZE_BLOCK, level), 255))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        im.putpixel((x, y), (*shade(BRONZE_BLOCK, 0.95), 255))
        im.putpixel((x, y + 1), (*shade(BRONZE_BLOCK, 0.15), 255))
    return im


def front(fire):
    """The furnace's own opening, with a pressure gauge above it."""
    im = casing()
    im.paste(vanilla(fire).crop((3, 8, 13, 14)), (3, 8))
    for x in range(2, 14):
        im.putpixel((x, 7), (*shade(BRONZE_BLOCK, 0.15), 255))
        im.putpixel((x, 14), (*shade(BRONZE_BLOCK, 0.9), 255))
    for y in range(1, 6):
        for x in range(6, 11):
            r = math.hypot(x - 8, y - 3)
            if r < 2.5:
                im.putpixel((x, y), (*((236, 232, 214) if r < 1.6 else shade(IRON, 0.1)), 255))
    im.putpixel((8, 3), (150, 30, 20, 255))
    im.putpixel((9, 2), (150, 30, 20, 255))
    return im


def top():
    im = casing()
    for y in range(4, 12):
        for x in range(4, 12):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 4.2:
                im.putpixel((x, y), (*(shade(IRON, 0) if r < 2 else shade(BRONZE_BLOCK, 0.95 if x + y < 15 else 0.3)), 255))
    return im


def flywheel():
    """Plain cast iron: the model has the rim and the spokes."""
    return tinted(vanilla("iron_block"), IRON, 0.35, 0.6)


def with_opening(colour, x0, y0, x1, y1):
    """A dark or watery window with a bright lower edge."""
    im = casing()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            im.putpixel((x, y), (*(shade(BRONZE_BLOCK, 0.9 if y == y1 else 0.1) if edge else colour(x, y)), 255))
    return im


with_opening(lambda x, y: shade(IRON, 0), 3, 5, 12, 11).save(OUT / "drill_front.png", optimize=True)
with_opening(lambda x, y: (44, 84, 200) if y > 6 and (x + y) % 5 else (96, 140, 236) if y > 5 else (30, 34, 48), 5, 3, 10, 12).save(OUT / "pump_side.png", optimize=True)
WAX = (250, 236, 168), (230, 208, 128)


def pipe(metal, sleeve=None, fluid=False):
    """A cross: the middle 8 pixels are the pipe's core, and the arms reach to the edges, in metal frames around glass.
    A sleeve fills the arms. Those for fluids have a line of wax along the inside of the frame."""
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            across, along = 4 <= x < 12, 4 <= y < 12
            if not (across or along):
                continue
            core = across and along
            edge = x in (4, 11) and (core or across) or y in (4, 11) and (core or along)
            rim = not core and (y in (0, 15) and across or x in (0, 15) and along)
            if edge or rim:
                level = 0.85 if x == 4 or y == 4 else 0.5 if core else 0.65
                im.putpixel((x, y), (*shade(metal, level), 255))
            elif fluid and (x in (5, 10) and across or y in (5, 10) and along):
                im.putpixel((x, y), (*WAX[0 if 5 in (x, y) else 1], 255))
            elif sleeve and not core:
                im.putpixel((x, y), (*sleeve, 255))
            elif core and (x, y) in ((6, 8), (7, 7), (8, 6)):
                im.putpixel((x, y), (232, 244, 250, 255))  # a glint
    return im


STONE = [(52, 52, 52), (88, 88, 88), (116, 116, 116), (136, 136, 136), (160, 160, 160), (184, 184, 184)]
GOLD = [(100, 56, 8), (176, 116, 20), (220, 168, 36), (246, 212, 60), (255, 240, 120), (255, 252, 200)]
WOOD = [(58, 44, 22), (96, 76, 42), (128, 102, 60), (156, 127, 78), (184, 152, 98), (200, 170, 116)]  # as oak planks
DIAMOND = [(12, 76, 74), (28, 128, 124), (52, 184, 176), (110, 226, 216), (190, 250, 244), (230, 255, 252)]
for name, metal in (("stone", STONE), ("item", BRONZE_BLOCK), ("iron", IRON), ("golden", GOLD), ("diamond", DIAMOND), ("tin", TIN), ("fluid", COPPER), ("wooden", WOOD)):
    pipe(metal, fluid=name == "fluid").save(OUT / f"{name}_pipe.png", optimize=True)
pipe(WOOD, fluid=True).save(OUT / "wooden_fluid_pipe.png", optimize=True)
pipe(IRON, shade(IRON, 0.45)).save(OUT / "iron_pipe_out.png", optimize=True)  # the way out
for side, colour in (("down", 0x3C3C40), ("up", 0xE8E8E8), ("north", 0x3C64D2), ("south", 0xC83232), ("west", 0x3CA03C), ("east", 0xE6C832)):  # as in SortingPipeScreen
    pipe(DIAMOND, (colour >> 16, colour >> 8 & 255, colour & 255)).save(OUT / f"diamond_pipe_{side}.png", optimize=True)


def plate(inner):
    """An iron plate with a dark edge; inner says how bright what is set into it is, or None."""
    im = tinted(vanilla("iron_block"), IRON, 0.42, 0.62)
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            level = inner(x, y) if edge else 0.68 if x == 0 or y == 0 else 0.2
            if level is not None:
                im.putpixel((x, y), (*shade(IRON, level), 255))
    return im


def socket(x, y):
    r = math.hypot(x - 7.5, y - 7.5)
    return 0.02 if r < 2.6 else 0.8 if r < 4 and x + y < 15 else 0.25 if r < 4 else None


def opening(x, y):
    ring = max(abs(x - 7.5), abs(y - 7.5))
    return 0.0 if ring < 3 else 0.12 if ring < 4 else 0.85 if ring < 5 and x + y < 15 else 0.3 if ring < 5 else None


plate(socket).save(OUT / "actuator_side.png", optimize=True)
plate(opening).save(OUT / "actuator_end.png", optimize=True)
cloud = Image.new("RGBA", (16, 16))  # soft white blots that tile
for y in range(16):
    for x in range(16):
        puff = math.sin((x + y) * math.pi / 8) + math.sin((x - 2 * y) * math.pi / 8 + 1) + math.sin((3 * x + y) * math.pi / 8 + 2)
        level = max(0, min(3, int((puff + 3) / 6 * 4)))
        cloud.putpixel((x, y), (*((198, 206, 212), (214, 221, 226), (230, 235, 238), (246, 249, 250))[level], 205))
cloud.save(OUT / "steam.png", optimize=True)
bit = tinted(vanilla("iron_block"), IRON, 0.25, 0.45)
for y in range(16):
    for x in range(16):
        if (x + y) % 4 == 0:  # grooves around it
            bit.putpixel((x, y), (*shade(IRON, 0.02), 255))
bit.save(OUT / "drill_bit.png", optimize=True)
casing().save(OUT / "bronze_casing.png", optimize=True)
front("furnace_front").save(OUT / "boiler_front.png", optimize=True)
front("furnace_front_on").save(OUT / "boiler_front_on.png", optimize=True)
top().save(OUT / "boiler_top.png", optimize=True)
flywheel().save(OUT / "flywheel.png", optimize=True)


def encased(name, plain="adobe_bricks", metal=BRONZE_BLOCK):
    """A block of bricks in a frame of metal with a rivet in each corner. Its mouth, if it has one, stays free."""
    im, bricks = (Image.open(OUT / f"{n}.png").convert("RGBA") for n in (name, plain))
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            corner = min(x, 15 - x) < 3 and min(y, 15 - y) < 3
            if (edge < 2 or corner) and im.getpixel((x, y)) == bricks.getpixel((x, y)):
                rivet = min(x, 15 - x) == 1 and min(y, 15 - y) == 1
                level = 0.95 if rivet else 0.75 if x == 0 or y == 0 else 0.25 if x == 15 or y == 15 else 0.55
                im.putpixel((x, y), (*shade(metal, level), 255))
    return im


encased("fire_bricks", "fire_bricks", STEEL).save(OUT / "encased_fire_bricks.png", optimize=True)
encased("adobe_bricks").save(OUT / "encased_adobe_bricks.png", optimize=True)
for hearth in ("bloomery_front", "bloomery_front_on", "crucible_front", "crucible_front_on"):
    encased(hearth).save(OUT / f"steam_{hearth}.png", optimize=True)
hatch = casing()  # a copper ring, where the copper pipes connect
for y in range(4, 12):
    for x in range(4, 12):
        rim = x in (4, 11) or y in (4, 11)
        hatch.putpixel((x, y), (*(shade(COPPER, 0.85 if x == 4 or y == 4 else 0.5) if rim else shade(IRON, 0.05 if (x + y) % 3 else 0.3)), 255))
hatch.save(OUT / "fluid_hatch.png", optimize=True)
for name, fire in (("large_boiler_front", "furnace_front"), ("large_boiler_front_on", "furnace_front_on")):
    im = front(fire)  # the same firebox, but as wide as the block
    mouth = im.crop((4, 8, 12, 14))
    im.paste(mouth, (1, 8))
    im.paste(mouth, (7, 8))
    im.save(OUT / f"{name}.png", optimize=True)
    steel = Image.open(OUT / "encased_fire_bricks.png").convert("RGBA")
    steel.paste(im.crop((0, 0, 16, 16)).crop((1, 8, 15, 14)), (1, 8))
    steel.paste(im.crop((6, 1, 11, 6)), (6, 1))
    steel.save(OUT / f"{name.replace('large', 'steel')}.png", optimize=True)
