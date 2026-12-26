#!/usr/bin/env python3
"""Marble and what is made of it, and bricks of basalt. Usage: scripts/art/marble.py <programmer_art.zip>"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
art = zipfile.ZipFile(sys.argv[1])
WHITE = (204, 206, 210), (244, 245, 247)
VEINS = (200, 203, 210), (213, 216, 221)
DARK = (44, 44, 50), (100, 100, 108)


def image(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/block/{name}.png"))).convert("RGB")


def tinted(im, ramp):
    grey = im.convert("L")
    low, high = grey.getextrema()
    out = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            t = (grey.getpixel((x, y)) - low) / max(1, high - low)
            out.putpixel((x, y), tuple(round(a + (b - a) * t) for a, b in zip(*ramp)))
    return out


def marble():
    """Fine grain, and a few veins that run on into the next block."""
    im = tinted(image("stone"), ((226, 228, 231), WHITE[1]))
    rng = random.Random(5)
    for start in (2, 9):
        x = start
        for y in range(16):
            im.putpixel((x % 16, y), VEINS[0] if rng.random() < .6 else VEINS[1])
            if rng.random() < .4:
                im.putpixel(((x + 1) % 16, y), VEINS[1])
            x += 1 if y in (1, 4, 5, 9, 12) else -1 if y in (7, 14, 15) and start == 9 else 0
        # back to where it began, so that it goes on above
    return im


plain = marble()
plain.save(OUT / "marble.png")
smooth = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        p = plain.getpixel((x, y))
        smooth.putpixel((x, y), tuple((c + 2 * w) // 3 for c, w in zip(p, WHITE[1])))
for i in range(16):
    for at in (i, 0), (0, i):
        smooth.putpixel(at, (252, 253, 255))
    for at in (i, 15), (15, i):
        smooth.putpixel(at, WHITE[0])
smooth.save(OUT / "polished_marble.png")
tinted(image("stone_bricks"), ((176, 179, 186), WHITE[1])).save(OUT / "marble_bricks.png")
tinted(image("quartz_pillar"), ((186, 189, 196), (250, 251, 253))).save(OUT / "marble_pillar.png")
tinted(image("quartz_pillar_top"), ((186, 189, 196), (250, 251, 253))).save(OUT / "marble_pillar_top.png")
tinted(image("stone_bricks"), DARK).save(OUT / "basalt_bricks.png")
