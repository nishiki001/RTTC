#!/usr/bin/env python3
"""Adobe and the bloomery's front: Programmer Art's bricks recoloured pale and sandy, with grains and bits of straw.

Writes into src/main/resources/assets/rttc/textures/. Usage: scripts/art/adobe.py <programmer_art.zip>
"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

TEXTURES = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
# ramps, dark to light
FACE = [(160, 138, 104), (192, 170, 132), (210, 191, 154)]
JOINT = [(200, 188, 163), (226, 216, 193)]
BRICK = [(74, 62, 46), (112, 95, 70), (160, 139, 104), (188, 167, 128), (212, 193, 154)]
WET = [(58, 48, 38), (88, 73, 56), (122, 103, 79), (142, 122, 94), (160, 140, 110)]
GRAIN, WET_GRAIN = (148, 125, 92), (84, 69, 52)
STRAW, WET_STRAW = (222, 204, 146), (198, 178, 116)
SOOT = [(20, 18, 18), (36, 32, 30), (54, 48, 44)]
GLOW = [(168, 52, 16), (216, 96, 24), (244, 152, 40), (252, 208, 96)]

art = zipfile.ZipFile(sys.argv[1])


def original(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA")


def brightness(p):
    return sum(p[:3]) / 3


def shade(ramp, level):
    """level 0..1 to a colour on the ramp."""
    at = max(0, min(1, level)) * (len(ramp) - 1)
    i = min(int(at), len(ramp) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(ramp[i], ramp[i + 1]))


def sprinkle(im, spots, seed, grains, straws):
    """grains and straws are (colour, count)."""
    colours = [c for colour, count in (grains, straws) for c in [colour] * count]
    for at, colour in zip(random.Random(seed).sample(spots, len(colours)), colours):
        im.putpixel(at, (*colour, 255))


def block():
    im, faces = original("block/bricks"), []
    for x in range(16):
        for y in range(16):
            p = im.getpixel((x, y))
            if max(p[:3]) - min(p[:3]) > 40:  # red brick; the mortar is grey
                faces.append((x, y))
                colour = shade(FACE, (brightness(p) - 78) / 40)
            else:
                colour = shade(JOINT, (brightness(p) - 138) / 26)
            im.putpixel((x, y), (*colour, 255))
    sprinkle(im, faces, 5, (GRAIN, 13), (STRAW, 8))
    return im


def item(ramp, seed, grain, straw):
    im, faces = original("item/brick"), []
    for x in range(16):
        for y in range(16):
            p = im.getpixel((x, y))
            if p[3]:
                im.putpixel((x, y), (*shade(ramp, (brightness(p) - 28) / 85), p[3]))
                if brightness(p) > 75:
                    faces.append((x, y))
    sprinkle(im, faces, seed, (grain, 4), (straw, 4))
    return im


def front(lit):
    """The block with an arched mouth in the lower middle."""
    im, rng = block(), random.Random(11)
    for y in range(7, 15):
        for x in range(4, 12):
            if y > 7 or 4 < x < 11:
                heat = 0.3 + (y - 7) / 7 * 0.6 + rng.uniform(-0.25, 0.25)  # hottest at the bottom
                im.putpixel((x, y), (*(shade(GLOW, heat) if lit else shade(SOOT, rng.uniform(0.1, 0.7))), 255))
    for x in range(4, 12):  # sill
        im.putpixel((x, 15), (*GRAIN, 255))
    return im


for name, im in {
    "block/adobe_bricks": block(),
    "block/bloomery_front": front(False),
    "block/bloomery_front_on": front(True),
    "item/adobe": item(WET, 7, WET_GRAIN, WET_STRAW),
    "item/adobe_brick": item(BRICK, 3, GRAIN, STRAW),
}.items():
    im.save(TEXTURES / f"{name}.png", optimize=True)
