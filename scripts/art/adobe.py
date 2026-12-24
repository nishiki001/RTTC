#!/usr/bin/env python3
"""Adobe and the fronts of the bloomery and crucible, from the sprites in scripts/art/gemini/.

Those were made with Gemini's image model after vanilla's brick item and stone brick layout, then shrunk to 16x16. This
gives all of them one set of colours, so that a brick looks like the block it makes and unfired adobe like damp clay.
Writes into src/main/resources/assets/rttc/textures/. Usage: scripts/art/adobe.py
"""
import random
from pathlib import Path

from PIL import Image

from adobe_colours import FIRE_BRICK, FIRED, KILN_BRICK, WAXED

ROOT = Path(__file__).resolve().parents[2]
TEXTURES = ROOT / "src/main/resources/assets/rttc/textures"
# dark to light, like FIRED
DAMP = [(58, 49, 39), (92, 79, 63), (120, 104, 84), (147, 130, 106), (160, 143, 118), (180, 164, 138)]
STRAW, DAMP_STRAW = (232, 212, 146), (196, 176, 120)
SOOT = [(20, 18, 18), (36, 32, 30), (54, 48, 44)]
GLOW = [(168, 52, 16), (216, 96, 24), (244, 152, 40), (252, 208, 96)]


def brightness(p):
    return sum(p[:3]) / 3


def shade(ramp, level):
    """level 0..1 to a colour on the ramp."""
    at = max(0, min(1, level)) * (len(ramp) - 1)
    i = min(int(at), len(ramp) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(ramp[i], ramp[i + 1]))


def recolour(name, ramp, straw, dark, light):
    """Brightness dark..light becomes the ramp, in steps so that few colours remain; yellow flecks become straw."""
    im = Image.open(ROOT / f"scripts/art/gemini/{name}.png").convert("RGBA")
    for x in range(16):
        for y in range(16):
            p = im.getpixel((x, y))
            if p[3]:
                fleck = straw and p[0] - p[2] > 70 and brightness(p) > 160
                level = round((brightness(p) - dark) / (light - dark) * 15) / 15
                im.putpixel((x, y), (*(straw if fleck else shade(ramp, level)), 255))
    return im


def front(block, lit, left=4, top=7):
    """The block with an arched mouth in the lower middle."""
    im, rng = block.copy(), random.Random(11)
    for y in range(top, 15):
        for x in range(left, 16 - left):
            if y > top or left < x < 15 - left:
                heat = 0.3 + (y - top) / (14 - top) * 0.6 + rng.uniform(-0.25, 0.25)  # hottest at the bottom
                im.putpixel((x, y), (*(shade(GLOW, heat) if lit else shade(SOOT, rng.uniform(0.1, 0.7))), 255))
    return im


def hatch(block):
    """The block with an iron grate where the nozzle of the bellows goes."""
    im, light, iron, dark = block.copy(), (206, 206, 206), (150, 150, 150), (72, 72, 72)
    for y in range(6, 15):
        for x in range(3, 13):
            edge = x in (3, 12) or y in (6, 14)
            bar = x in (6, 9) or y == 10
            colour = (light if x == 3 or y == 6 else iron) if edge else dark if bar else SOOT[0]
            im.putpixel((x, y), (*colour, 255))
    return im


def waxed():
    """Bricks that shine: light falls on each from the top left."""
    im = recolour("adobe_bricks", WAXED, None, 35, 230)
    for left, right, top in ((0, 14, 0), (0, 6, 8), (8, 14, 8)):
        for x in range(left, right + 1):
            im.putpixel((x, top + 6), (*shade(WAXED, 0.42), 255))
            im.putpixel((x, top), (*shade(WAXED, 0.8), 255))
    for i in range(3):  # a streak across the large one, and a glint on one of the others
        for x in (5 - i, 6 - i):
            im.putpixel((x, 2 + i), (*shade(WAXED, 0.97), 255))
    for x, y in ((11, 10), (10, 11)):
        im.putpixel((x, y), (*shade(WAXED, 0.92), 255))
    return im


def grate(block):
    """What water comes out of: an iron grate over a dark hole."""
    im = block.copy()
    for y in range(3, 13):
        for x in range(2, 14):
            edge = x in (2, 13) or y in (3, 12)
            slat = (y - 4) % 3
            colour = ((206, 206, 206) if x == 2 or y == 3 else (112, 112, 112)) if edge else (176, 176, 176) if slat == 0 else (124, 124, 124) if slat == 1 else SOOT[0]
            im.putpixel((x, y), (*colour, 255))
    return im


bricks = recolour("adobe_bricks", FIRED, None, 35, 230)
kiln_bricks = recolour("adobe_bricks", KILN_BRICK, None, 35, 230)
fire_bricks = recolour("adobe_bricks", FIRE_BRICK, None, 35, 230)
for name, im in {
    "block/adobe_bricks": bricks,
    "block/unfired_adobe_bricks": recolour("adobe_bricks", DAMP, None, 35, 230),
    "block/bloomery_front": front(bricks, False),
    "block/bloomery_front_on": front(bricks, True),
    "block/air_hatch_front": hatch(bricks),
    "block/crucible_front": front(bricks, False, 2, 10),
    "block/crucible_front_on": front(bricks, True, 2, 10),
    "block/kiln_bricks": kiln_bricks,
    "block/fire_bricks": fire_bricks,
    "block/waxed_adobe_bricks": waxed(),
    "block/diffuser": grate(waxed()),
    "block/coke_oven_front": front(kiln_bricks, False, 5, 8),
    "block/coke_oven_front_on": front(kiln_bricks, True, 5, 8),
    "block/blast_furnace_front": front(fire_bricks, False, 3, 8),
    "block/blast_furnace_front_on": front(fire_bricks, True, 3, 8),
    "item/adobe": recolour("adobe", DAMP, DAMP_STRAW, 72, 215),
    "item/adobe_brick": recolour("adobe_brick", FIRED, STRAW, 42, 245),
}.items():
    im.save(TEXTURES / f"{name}.png", optimize=True)
    print(f"{name:26} colours={len({p[:3] for p in im.getdata() if p[3]})}")
