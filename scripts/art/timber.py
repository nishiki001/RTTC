#!/usr/bin/env python3
"""Walnut and maple: oak from Programmer Art in other colours, what they give, and the syrup. Usage: scripts/art/timber.py <programmer_art.zip>"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
art = zipfile.ZipFile(sys.argv[1])
WOODS = {  # inside, bark
    "walnut": ([(42, 24, 16), (78, 48, 32), (104, 66, 44), (128, 86, 58)], [(28, 22, 18), (54, 44, 36), (80, 66, 54), (104, 88, 72)]),
    "maple": ([(150, 92, 46), (196, 138, 80), (220, 166, 104), (238, 192, 134)], [(66, 60, 54), (104, 96, 88), (138, 130, 120), (168, 160, 150)]),
}


def vanilla(name):
    return Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/{name}.png"))).convert("RGBA").crop((0, 0, 16, 16))


def light(p):
    return sum(p[:3])


def coloured(im, ramp, keep=lambda p: False):
    """In the colours of the ramp, from the darkest to the lightest pixel; what is grey, like a handle, stays."""
    seen = [light(im.getpixel((x, y))) for x in range(16) for y in range(16) if im.getpixel((x, y))[3] and not keep(im.getpixel((x, y)))]
    low, high = min(seen), max(seen)
    out = im.copy()
    for x in range(16):
        for y in range(16):
            p = im.getpixel((x, y))
            if p[3] and not keep(p):
                out.putpixel((x, y), (*shade(ramp, (light(p) - low) / max(1, high - low)), p[3]))
    return out


def grey(p):
    return max(p[:3]) - min(p[:3]) < 12


def save(im, name):
    im.save(OUT / f"{name}.png", optimize=True)


for name, (inside, bark) in WOODS.items():
    save(coloured(vanilla("block/oak_planks"), inside), f"block/{name}_planks")
    save(coloured(vanilla("block/oak_log"), bark), f"block/{name}_log")
    top, rim = coloured(vanilla("block/oak_log_top"), inside), coloured(vanilla("block/oak_log"), bark)
    save(coloured(vanilla("block/stripped_oak_log_top"), inside), f"block/stripped_{name}_log_top")
    for x in range(16):
        for y in range(16):
            if min(x, y, 15 - x, 15 - y) == 0:
                top.putpixel((x, y), rim.getpixel((x, y)))
    save(top, f"block/{name}_log_top")
    save(coloured(vanilla("block/stripped_dark_oak_log"), inside), f"block/stripped_{name}_log")
    for part in ("block/oak_door_top", "block/oak_door_bottom", "block/oak_trapdoor", "item/oak_door"):
        save(coloured(vanilla(part), inside, grey), part.replace("oak", name))

MAPLE_LEAVES = [(110, 26, 12), (176, 54, 20), (214, 92, 28), (240, 146, 48)]
save(coloured(vanilla("block/oak_leaves"), MAPLE_LEAVES), "block/maple_leaves")
sapling = vanilla("block/oak_sapling")
for x in range(16):
    for y in range(16):
        r, g, b, a = sapling.getpixel((x, y))
        if a and g > r:
            sapling.putpixel((x, y), (*shade(MAPLE_LEAVES, (g - 50) / 130), 255))
save(sapling, "block/maple_sapling")
noise = random.Random(5)
SYRUP = [(104, 40, 8), (146, 66, 14), (178, 90, 22)]
syrup = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        syrup.putpixel((x, y), (*noise.choice(SYRUP), 255))
save(syrup, "block/maple_syrup")

pail = Image.new("RGBA", (16, 16))  # staves of grey metal with a dark rim and a hoop
for x in range(16):
    for y in range(16):
        level = 0.28 if y in (7, 12) else 0.75 if x % 3 == 0 else 0.55 if x % 3 == 1 else 0.48
        pail.putpixel((x, y), (*shade(IRON, level), 255))
save(pail, "block/tree_tap")


def drawn(rows, colours):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*colours[c], 255))
    return im


BOTTLE = """
................
......bbbb......
......cccc......
.......gg.......
......g..g......
......g..g......
.....g.w..g.....
....g.w....g....
....gssssssg....
....gsLsssdg....
....gsLsssdg....
....gsssssdg....
....gsssssdg....
.....gddddg.....
......gggg......
................"""
save(drawn(BOTTLE, {"b": (128, 90, 54), "c": (96, 64, 36), "g": (176, 200, 212), "w": (240, 250, 252), "s": (170, 80, 18), "L": (228, 144, 56), "d": (118, 48, 8)}), "item/maple_syrup")
NUT = """
................
................
................
......####......
....##abba##....
...#abbcbbba#...
...#bbcbbcbb#...
..#abcbbcbbba#..
..#bbbcbbbcbb#..
..#bcbbbcbbcd#..
..#bbcbbbcbbd#..
...#bbbcbbdd#...
...#dbbbbddd#...
....##dddd##....
......####......
................"""
save(drawn(NUT, {"#": (62, 38, 18), "a": (232, 194, 134), "b": (202, 156, 96), "c": (140, 96, 52), "d": (164, 118, 68)}), "item/walnut")
cookie = vanilla("item/cookie")
for x, y in ((6, 6), (9, 5), (10, 9), (6, 10), (8, 8)):
    if cookie.getpixel((x, y))[3]:
        cookie.putpixel((x, y), (232, 200, 146, 255))
        if cookie.getpixel((x + 1, y))[3]:
            cookie.putpixel((x + 1, y), (150, 104, 58, 255))
save(cookie, "item/walnut_cookie")
STACK = """
................
................
................
......yyy.......
....ssYyyss.....
...ssssssssss...
..#sPssPPPsPs#..
..#PsPPPPPsPP#..
...#osoooosp#...
..#PsPPPPPPPP#..
..#ooooooosoo#..
...#PPPPPPsP#...
..#ooooooooooo..
.wwwwwwwwwwwwww.
..vvvvvvvvvvvv..
................"""
save(drawn(STACK, {"#": (122, 72, 24), "y": (250, 228, 110), "Y": (255, 246, 180), "s": (150, 62, 12), "P": (238, 190, 108), "p": (214, 160, 84), "o": (188, 122, 52), "w": (236, 236, 232), "v": (178, 178, 176)}), "item/pancakes")
