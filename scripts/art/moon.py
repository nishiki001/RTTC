#!/usr/bin/env python3
"""The moon rocket and what it brings home. Usage: scripts/art/moon.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
MOON, WHITE, RED = [(88, 86, 80), (136, 132, 122), (184, 180, 166), (222, 218, 202)], [(150, 152, 158), (196, 198, 204), (232, 233, 237), (252, 252, 252)], [(96, 16, 12), (150, 28, 22), (190, 44, 34), (222, 84, 66)]
CHEESE = [(150, 96, 16), (206, 148, 30), (240, 196, 60), (255, 230, 128)]
noise = random.Random(7)


def save(name, pixel):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = pixel(x, y)
            if c:
                im.putpixel((x, y), (*c, 255))
    (OUT / name).parent.mkdir(parents=True, exist_ok=True)
    im.save(OUT / f"{name}.png", optimize=True)


def panel(ramp):
    """Plates with rivets."""
    def pixel(x, y):
        if y == 15 or x == 15:
            return shade(ramp, 0.1)
        if y == 0 or x == 0:
            return shade(ramp, 0.95)
        return shade(ramp, 0.2 if x in (2, 13) and y in (2, 13) else 0.68 + noise.uniform(-0.04, 0.04))
    return pixel


save("block/rocket_hull", panel(WHITE))
save("block/rocket_red", panel(RED))
CRATERS = ((4, 4, 2.6), (11, 10, 3.2), (12, 2, 1.6), (3, 12, 1.7))


def ground(x, y):
    level = 0.6 + noise.uniform(-0.14, 0.14)
    for cx, cy, size in CRATERS:
        far = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if far < size:
            level = 0.24 if x + y < cx + cy else 0.42
        elif far < size + 0.9:
            level = 0.92 if x + y > cx + cy else 0.7
    return shade(MOON, level)


def bricks(x, y):
    row = y // 4
    if y % 4 == 3 or (x + 4 * (row % 2)) % 8 == 7:
        return shade(MOON, 0.08)
    return shade(MOON, (0.9 if y % 4 == 0 else 0.62) + noise.uniform(-0.08, 0.08))


save("block/moon_stone", ground)
save("block/moon_bricks", bricks)


def screen(x, y):
    """The way to the moon, on green."""
    rim = min(x, y, 15 - x, 15 - y)
    if rim < 2:
        return shade(STEEL, 0.75 if min(x, y) < 1 else 0.25 if max(x, y) > 14 else 0.5)
    if y > 10:  # buttons
        if y == 12 and x % 3 == 1:
            return ((214, 44, 34), (240, 196, 60), (60, 190, 70), (70, 130, 220))[x // 3 - 1]
        return shade(STEEL, 0.35)
    if (x - 11) ** 2 + (y - 4) ** 2 < 3:
        return 236, 232, 210
    if (x, y) in ((3, 9), (4, 8), (5, 7), (6, 6), (7, 5), (8, 4)):
        return 110, 240, 120
    return (12, 46, 24) if (x + y) % 4 else (18, 62, 34)


save("block/mission_control_front", screen)


def rows(name, colours, text):
    lines = text.strip("\n").split("\n")
    top = (16 - len(lines)) // 2
    save(name, lambda x, y: colours.get(lines[y - top][x]) if 0 <= y - top < len(lines) and x < len(lines[y - top]) else None)


rows("item/moon_rock", {c: shade(MOON, v) for c, v in zip("dmlw", (0.02, 0.4, 0.7, 1))}, """
.....dddd.......
...ddwwlldd.....
..dwwllllllmd...
..dwlddllllmmd..
.dwlldmlllllmmd.
.dllllwlldddmmd.
.dllllllldmmwmd.
.dlldllllmwwmmd.
..dmlllllllmmd..
..ddmmllmmmmdd..
....ddddddddd...""")
rows("item/moon_cheese", {c: shade(CHEESE, v) for c, v in zip("dmlw", (0, 0.4, 0.7, 1))}, """
..........dd....
.......dddwwd...
....dddwwwwwld..
.ddwwwwddwwwld..
dwwwwwwwwwwwlld.
dddddddddddddld.
dlllmdllllllldd.
dllmddllllmlldd.
dlllllllldddlld.
dllllllllmddlld.
dlmdlllllllllld.
ddddddddddddddd.""")
rows("item/moon_boots", {**{c: shade(WHITE, v) for c, v in zip("dmlw", (0, 0.25, 0.6, 1))}, "r": shade(RED, 0.6), "k": (52, 54, 62)}, """
..dddd....dddd..
..dwld....dwld..
..drrd....drrd..
..dwld....dwld..
..drrd....drrd..
.ddwld....dwldd.
dwwwld....dwllmd
dwlllm....mlllmd
kkkkkk....kkkkkk
kkkkkk....kkkkkk""")

worn = Image.new("RGBA", (64, 32))
for x in range(16):
    for y in range(24, 32):
        worn.putpixel((x, y), (*((52, 54, 62) if y > 29 else shade(RED, 0.6) if y in (25, 27) else shade(WHITE, 0.7)), 255))
for x in range(8, 12):
    for y in range(16, 20):
        worn.putpixel((x, y), (52, 54, 62, 255))
worn.save(OUT / "models/armor/moon_layer_1.png", optimize=True)
