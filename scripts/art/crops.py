#!/usr/bin/env python3
"""Flax and rice: the plants are drawn here, seeds and bread are vanilla's in other colours.

Usage: scripts/art/crops.py <programmer_art.zip> <minecraft client resources.jar>
"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
GREEN = [(20, 62, 10), (38, 98, 18), (62, 134, 30), (96, 168, 50)]
STRAW = [(98, 84, 24), (150, 134, 42), (196, 178, 74), (228, 212, 120)]
BARK = [(52, 36, 20), (78, 56, 32), (100, 74, 44), (118, 90, 56)]
LEAF = [(16, 48, 16), (28, 72, 24), (42, 96, 34)]
CHERRY = [(140, 20, 18), (200, 36, 30), (240, 96, 80)]
BLUE = [(48, 70, 168), (92, 122, 222), (150, 178, 250)]
GOLD = [(132, 92, 20), (186, 142, 40), (222, 184, 78), (246, 222, 138)]
RICE = [(120, 108, 84), (188, 176, 146), (232, 224, 204), (255, 252, 242)]
FLAX_SEED = [(44, 26, 10), (88, 56, 24), (134, 90, 44), (176, 128, 74)]
CRUST = [(110, 82, 44), (176, 146, 96), (222, 200, 154), (248, 236, 206)]
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def stem(im, noise, x, height, ramp, lean=0):
    """From the ground up; returns where it ends."""
    for i in range(height):
        px = x + round(lean * i / 15)
        if 0 <= px < 16:
            im.putpixel((px, 15 - i), (*noise.choice(ramp[:3] if i < height // 2 else ramp[1:]), 255))
    return x + round(lean * (height - 1) / 15), 16 - height


def put(im, x, y, colour):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), (*colour, 255))


def flax(stage):
    im, noise = Image.new("RGBA", (16, 16)), random.Random(7)
    for i, x in enumerate((2, 5, 8, 11, 14)):
        height = (3, 7, 11, 13)[stage] + (0, 1, -1, 1, 0)[i]
        tx, ty = stem(im, noise, x, height, GREEN)
        for y in range(ty + 2 + i % 2, 15, 3):  # small leaves
            put(im, x + (1 if (y // 3 + i) % 2 else -1), y, noise.choice(GREEN[1:]))
        if stage == 3:
            for dx, dy, c in ((0, -1, 1), (-1, 0, 1), (1, 0, 0), (0, 0, 2), (0, 1, 0)):
                put(im, tx + dx, max(0, ty + dy), BLUE[c])
    return im


def coffee(stage):
    """A dark bush, at last with red cherries."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(11)
    height, wide = ((4, 2), (8, 3), (12, 5), (13, 6))[stage]
    stem(im, noise, 7, height, BARK)
    stem(im, noise, 8, height - 1, BARK)
    for y in range(16 - height, 15):
        reach = wide - abs(y - (16 - height * 0.6)) * wide / height
        for x in range(16):
            if abs(x - 7.5) <= reach and noise.random() < 0.72:
                put(im, x, y, noise.choice(LEAF if y < 12 else LEAF[:2]))
    if stage == 3:
        for x, y in ((4, 7), (10, 6), (7, 9), (12, 10), (3, 11), (9, 12), (6, 5)):
            put(im, x, y, CHERRY[1])
            put(im, x + 1, y, CHERRY[0])
            put(im, x, y - 1, CHERRY[2])
    return im


def bean(ramp):
    im = Image.new("RGBA", (16, 16))
    for cx, cy in ((5, 6), (10, 9), (5, 12)):
        for x in range(cx - 3, cx + 4):
            for y in range(cy - 2, cy + 3):
                far = ((x - cx) / 3.2) ** 2 + ((y - cy) / 2.3) ** 2
                if far <= 1:
                    put(im, x, y, ramp[0] if far > 0.72 or y == cy and x != cx - 2 else ramp[2] if y < cy and x <= cx else ramp[1])
    return im


CUP = """
................
................
................
................
..##########....
..#cccccccc#....
..#wccccccl###..
..#wwwwwwll#.#..
..#wwwwwlll#.#..
..#wwwwwlll###..
..#wwwwllll#....
...#wwwlll#.....
...########.....
................
................
................
"""


def cup(inside):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(CUP.split()):
        for x, c in enumerate(row):
            if c != ".":
                put(im, x, y, {"#": (92, 84, 74), "w": (240, 236, 226), "l": (204, 196, 182), "c": inside[(x + y) % 2]}[c])
    return im


def rice(stage):
    """The part under water."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(3)
    for x in (2, 4, 6, 9, 11, 13)[:: 1 if stage else 2]:
        stem(im, noise, x, (5, 9, 14, 16)[stage] - (noise.randrange(3) if stage < 3 else 0), GREEN, noise.choice((-1, 0, 1)) if stage < 3 else 0)
    return im


def ears(stage):
    """Above the water; they bend over when ripe."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(5)
    for i, x in enumerate((2, 4, 6, 9, 11, 13)):
        ramp = STRAW if stage == 3 else GREEN
        tx, ty = stem(im, noise, x, (4, 8, 11, 12)[stage] + noise.choice((-1, 0, 1)), ramp)
        if stage < 2:
            continue
        side = -1 if i % 2 else 1
        for step in range(5 if stage == 3 else 3):
            grain = noise.choice(GOLD[1:] if stage == 3 else GREEN[2:])
            put(im, tx + side * min(2, (step + 1) // 2), ty - 1 + step, grain)
            if stage == 3 and step:
                put(im, tx + side * min(3, step // 2 + 1), ty - 1 + step, noise.choice(GOLD[:3]))
    return im


def recoloured(name, ramp):
    path = f"assets/minecraft/textures/item/{name}.png"
    source = art if path in art.namelist() else game  # the pack leaves out what never changed
    im = Image.open(io.BytesIO(source.read(path))).convert("RGBA")
    solid = [(x, y) for x in range(16) for y in range(16) if im.getpixel((x, y))[3]]
    levels = {at: sum(im.getpixel(at)[:3]) for at in solid}
    low, high = min(levels.values()), max(levels.values())
    for at in solid:
        im.putpixel(at, (*shade(ramp, (levels[at] - low) / (high - low)), 255))
    return im


BALL = """
................
................
......####......
.....#wwww#.....
....#wwwlww#....
....#wlwwww#....
...#wwwwwwlw#...
...#wwlwwwww#...
..#wwwwwwwwlw#..
..#wlwwwlwwwl#..
.#wwwwwwwlwwww#.
.#wlwwwwwwwlwl#.
.#lwwlwwwwwwll#.
..############..
................
................
"""
BALL_COLOURS = {"#": RICE[0], "w": RICE[3], "l": RICE[2]}


def ball():
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(BALL.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*BALL_COLOURS[c], 255))
    return im


for i in range(4):
    coffee(i).save(OUT / f"block/coffee_plant_stage{i}.png", optimize=True)
    flax(i).save(OUT / f"block/flax_stage{i}.png", optimize=True)
    rice(i).save(OUT / f"block/rice_stage{i}.png", optimize=True)
    ears(i).save(OUT / f"block/rice_ears_stage{i}.png", optimize=True)
recoloured("wheat_seeds", FLAX_SEED).save(OUT / "item/flax_seeds.png", optimize=True)
recoloured("wheat_seeds", RICE).save(OUT / "item/rice.png", optimize=True)
recoloured("bread", CRUST).save(OUT / "item/rice_bread.png", optimize=True)
ball().save(OUT / "item/rice_ball.png", optimize=True)
bean([(56, 76, 36), (112, 134, 72), (160, 178, 112)]).save(OUT / "item/coffee_beans.png", optimize=True)
bean([(34, 18, 8), (78, 44, 22), (122, 76, 42)]).save(OUT / "item/roasted_coffee_beans.png", optimize=True)
cup([(176, 168, 154), (188, 180, 166)]).save(OUT / "item/cup.png", optimize=True)
cup([(62, 34, 16), (86, 50, 26)]).save(OUT / "item/coffee.png", optimize=True)
