#!/usr/bin/env python3
"""Bees: wild nests, skep, beehouse, swarms, smoker, wax, royal jelly and the bee that flies around. Usage: scripts/art/bees.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import COPPER, shade

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
STRAW = [(110, 78, 24), (160, 122, 44), (200, 162, 70), (226, 194, 104)]
PAPER = [(128, 104, 66), (164, 138, 94), (192, 168, 122), (214, 194, 152)]
MOSSY = [(58, 48, 26), (88, 72, 36), (112, 94, 48), (104, 118, 52)]
CLAY = [(158, 128, 82), (188, 158, 106), (210, 182, 130), (226, 202, 154)]
WOOD = [(150, 112, 50), (184, 142, 66), (206, 166, 86), (222, 188, 112)]
WAX = [(176, 128, 40), (222, 178, 74), (244, 214, 116), (252, 238, 170)]
# back, stripe and outline of a bee of each breed
BREEDS = {
    "meadow": ((244, 200, 48), (50, 36, 20)), "forest": ((150, 172, 60), (38, 44, 18)), "dune": ((236, 214, 160), (134, 84, 40)), "orchard": ((236, 110, 70), (70, 26, 18)),
    "golden": ((255, 236, 96), (196, 122, 20)), "dusk": ((128, 116, 190), (34, 28, 62)), "royal": ((255, 214, 64), (112, 32, 120)),
}


def new():
    return Image.new("RGBA", (16, 16))


def banded(ramp, seed, wave):
    """Layers on top of each other."""
    im, noise = new(), random.Random(seed)
    for x in range(16):
        for y in range(16):
            row = (y + (wave[x % len(wave)] if wave else 0)) % 3
            im.putpixel((x, y), (*shade(ramp, (0.95, 0.65, 0.2)[row] + noise.uniform(-0.12, 0.12)), 255))
    return im


def straw():
    im, noise = new(), random.Random(3)
    for x in range(16):
        for y in range(16):
            level = (0.9, 0.6, 0.1)[y % 3]
            if y % 3 != 2 and (x + y // 3 * 2) % 5 == 0:  # what holds the coils together
                level -= 0.35
            im.putpixel((x, y), (*shade(STRAW, level + noise.uniform(-0.08, 0.08)), 255))
    return im


def boards():
    im, noise = new(), random.Random(5)
    for x in range(16):
        for y in range(16):
            level = 0.1 if y % 5 == 4 else 0.7
            im.putpixel((x, y), (*shade(WOOD, level + noise.uniform(-0.12, 0.12)), 255))
    return im


def bee(im, x, y, back, stripe):
    """5 × 4 pixels."""
    for dx, dy, c in ((1, 0, (226, 236, 244)), (2, 0, (196, 212, 226)), (0, 1, back), (1, 1, stripe), (2, 1, back), (3, 1, stripe), (4, 1, back),
                      (0, 2, back), (1, 2, stripe), (2, 2, back), (3, 2, stripe), (4, 2, stripe), (1, 3, stripe), (3, 3, stripe)):
        im.putpixel((x + dx, y + dy), (*c, 255))


def drawn(rows, colours):
    im = new()
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*colours[c], 255))
    return im


banded(PAPER, 1, (0, 0, 1, 1, 1, 0, 0, 2)).save(ASSETS / "block/wild_nest_meadow.png")
banded(MOSSY, 2, (0, 1, 1, 0, 2, 2, 0, 1)).save(ASSETS / "block/wild_nest_forest.png")
banded(CLAY, 4, None).save(ASSETS / "block/wild_nest_dune.png")
straw().save(ASSETS / "block/skep.png")
boards().save(ASSETS / "block/beehouse.png")
hole = new()
hole.paste((24, 16, 8, 255), (0, 0, 16, 16))
hole.save(ASSETS / "block/hive_hole.png")
for name, (back, stripe) in BREEDS.items():
    im = new()
    for x, y in ((1, 2), (9, 1), (5, 6), (10, 10), (1, 11)):
        bee(im, x, y, back, stripe)
    im.save(ASSETS / f"item/{name}_swarm.png")
one = Image.new("RGBA", (8, 8))
bee(one, 1, 2, *BREEDS["meadow"])
one.save(ASSETS / "particle/bee.png")
drawn(["................", "................", "................", "................", ".....aaaaaa.....", "....abbbbbca....", "...abcccccbca...", "..abcddddcccba..", "..abcccccccbba..", "..aabbbbbbbbaa..", "...aaaaaaaaaa...",
       "................", "................", "................", "................", "................"], dict(zip("abcd", WAX))).save(ASSETS / "item/beeswax.png")
GLASS = {"g": (120, 150, 160), "h": (214, 232, 238), "k": (120, 78, 36), "l": (168, 118, 62), "a": (214, 196, 150), "b": (244, 234, 202), "c": (255, 250, 232), "p": (150, 60, 160)}
drawn(["................", "................", ".....kllllk.....", ".....kkkkkk.....", "....g......g....", "...ghbbbbbbag...", "...gbccbbbbag...", "...gbcbbbbbag...", "...gbppppppag...", "...gbpcpcppag...", "...gbppppppag...",
       "...gabbbbbaag...", "...ggaaaaaagg...", "....gggggggg....", "................", "................"], GLASS).save(ASSETS / "item/royal_jelly.png")
SMOKER = {"a": COPPER[1], "b": COPPER[3], "c": COPPER[4], "d": COPPER[0], "l": (126, 72, 38), "m": (92, 50, 26), "s": (200, 200, 200), "t": (160, 160, 160)}
drawn(["..st............", ".s..s...........", "..aa............", "..abaa..........", "...abbaa........", "...abccba.......", "..abccbba..ll...", "..abcbbba.lmml..", "..abcbbbaalmml..", "..abcbbbaallml..", "..abcbbbaalmml..", "..abcbbba.lmml..",
       "..abbbbaa..ll...", "..ddddddd.......", "................", "................"], SMOKER).save(ASSETS / "item/bee_smoker.png")
