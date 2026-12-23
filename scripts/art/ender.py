#!/usr/bin/env python3
"""Ender crate and tank, grappling hook and disco floor. Usage: scripts/art/ender.py"""
import json
import random
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
OBSIDIAN = [(8, 6, 16), (22, 16, 38), (44, 32, 70), (78, 60, 116)]
EYE = [(6, 42, 38), (18, 104, 88), (60, 190, 150), (190, 250, 215)]
GREY = [(110, 110, 110), (170, 170, 170), (220, 220, 220), (255, 255, 255)]
noise = random.Random(11)


def save(name, pixel, height=16):
    im = Image.new("RGBA", (16, height))
    for x in range(16):
        for y in range(height):
            c = pixel(x, y)
            if c:
                im.putpixel((x, y), (*c, 255))
    im.save(OUT / f"{name}.png", optimize=True)


def edge(x, y):
    return 1 if min(x, y) == 0 else 0.05 if max(x, y) == 15 else None


def crate(x, y):
    if edge(x, y) is not None or min(x, y) < 2 or max(x, y) > 13:
        return shade(STEEL, 0.9 if min(x, y) == 0 else 0.1 if max(x, y) == 15 else 0.45)
    return shade(OBSIDIAN, 0.1 if x % 4 == 1 else 0.5 + noise.uniform(-0.2, 0.2))


def crate_front(x, y):
    far = ((x - 7.5) / 3.6) ** 2 + ((y - 7.5) / 2.6) ** 2
    if far < 1:
        return (6, 20, 18) if x in (7, 8) else shade(EYE, 0.95 - 0.6 * far)
    return crate(x, y)


def tank(x, y):
    if edge(x, y) is not None or min(x, y) < 2 or max(x, y) > 13:
        return shade(STEEL, 0.9 if min(x, y) == 0 else 0.1 if max(x, y) == 15 else 0.45)
    if x in (4, 5) and y < 12:
        return shade(EYE, 0.8)
    return shade(EYE, 0.12 + 0.35 * (y > 7) + noise.uniform(-0.08, 0.08))


def band(rows, latch):
    def pixel(x, y):
        if y not in rows or latch and 4 <= x <= 11:
            return None
        return shade(GREY, 0.95 if y == rows[0] else 0.3 if y == rows[-1] else 0.7)
    return pixel


save("block/ender_crate", crate)
save("block/ender_crate_side", crate_front)
save("block/ender_crate_band", band(range(6, 10), True))
save("block/ender_tank", tank)
save("block/ender_tank_band", band(range(11, 14), False))

# eight colours, a different order for each of the four tiles
COLOURS = [(236, 60, 60), (248, 150, 40), (250, 230, 60), (90, 210, 70), (60, 210, 220), (70, 100, 240), (170, 70, 230), (244, 100, 180)]
for tile, (start, step) in enumerate(((0, 3), (2, 5), (5, 1), (7, 7))):
    def disco(x, y):
        colour, row = COLOURS[(start + step * (y // 16)) % 8], y % 16
        light = 0.35 if min(x, row) == 0 or max(x, row) == 15 else 1.12 - 0.035 * ((x - 7.5) ** 2 + (row - 7.5) ** 2) ** 0.5 * 1.6
        return tuple(min(255, int(c * light)) for c in colour)
    save(f"block/disco_floor_{tile}", disco, 128)
    (OUT / f"block/disco_floor_{tile}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": 10}}) + "\n")
save("block/disco_floor", lambda x, y: (26, 26, 30) if min(x, y) == 0 or max(x, y) == 15 else tuple(int(62 + 10 * ((x + y) % 5 == 0) + 0 * c) for c in range(3)))

COLOUR = {"d": shade(STEEL, 0), "s": shade(STEEL, 0.5), "w": shade(STEEL, 0.95), "r": (150, 110, 64), "R": (104, 72, 38)}
HOOK = """
..........ddd...
.........dwwsd..
........dwd.dsd.
.dd.....dd...dsd
dwsd........ddsd
dsd.......ddwsd.
dwd......dwwsd..
.dwdd..ddwsddsd.
..dwwddwwsd..dsd
...ddwwwsd..dwsd
.....dwsd..dwsd.
....rRdd....dd..
...rR...........
.rrR............
rR..............
R...............""".strip().split("\n")
save("item/grappling_hook", lambda x, y: COLOUR.get(HOOK[y][x]))
