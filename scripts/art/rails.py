#!/usr/bin/env python3
"""Sprites of our carts and rails. Usage: scripts/art/rails.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COPPER, GOLD, IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
DARK = [(16, 16, 18), (40, 40, 44), (72, 72, 78), (110, 110, 118)]
art = zipfile.ZipFile(sys.argv[1])

LOCOMOTIVE = """
................
.xxxxx..........
.xBBBx..........
..xxx...........
..xxx..xx.......
..xxx..xx.xxxx..
.xxxxxxxxxxxxxx.
xBBBBBBBBBBBBBBx
xbbbbbbbbbbbbbbx
.xxxxxxxxxxxxxx.
IxBBBBBBBBBBBbxI
.xBbbbbbbbbbbbx.
.xbbbbbbbbbbbbx.
..xxxxxxxxxxxx..
..xIIx....xIIx..
...xx......xx...
""".split()
COLOURS = {"x": shade(DARK, 0.1), "k": shade(DARK, 0.7), "B": shade(BRONZE, 0.9), "b": shade(BRONZE, 0.6), "d": shade(BRONZE, 0.3),
           "g": shade(GOLD, 0.8), "i": shade(IRON, 0.3), "I": shade(IRON, 0.8)}


def drawn(rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


TANK_CART = """
................
...cccccccccc...
...c12212222c...
...c1ww1www2c...
...cwwwwwwwwc...
...cwwwwwwwwc...
...cwwwwwwwwc...
.xxxxxxxxxxxxxx.
.xIIIIIIIIIIIix.
.xIiiiiiiiiiiix.
.xIiiiiiiiiiiix.
.xiiiiiiiiiiiix.
.xxxxxxxxxxxxxx.
..xIIx....xIIx..
..xiix....xiix..
................
""".split()
COLOURS |= {"c": shade(COPPER, 0.5), "1": (225, 240, 245), "2": (170, 200, 215), "w": (47, 86, 200)}


def vanilla(name):
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGBA")


def recoloured(im, colour):
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            if a:
                im.putpixel((x, y), (*colour(r, g, b), 255))
    return im


def is_metal(r, g, b):
    return max(r, g, b) - min(r, g, b) < 12


recoloured(vanilla("rail"), lambda r, g, b: shade(STEEL, 0.35 + 0.6 * r / 255) if is_metal(r, g, b) else (r * 11 // 20, g * 11 // 20, b * 11 // 20)) \
    .save(OUT / "block/steel_rail.png", optimize=True)
station = vanilla("detector_rail")
for y in range(5, 11):
    for x in range(5, 11):
        edge = x in (5, 10) or y in (5, 10)
        station.putpixel((x, y), (*(shade(BRONZE, 0.15) if edge else shade(BRONZE, 0.95 if x + y < 14 else 0.65)), 255))
station.save(OUT / "block/station_rail.png", optimize=True)
for name, lamp in (("signal_rail", [(90, 220, 70), (40, 150, 40)]), ("signal_rail_red", [(255, 80, 50), (190, 20, 20)])):
    signal = vanilla("rail")
    for y in range(6, 10):
        for x in range(5, 11):
            edge = x in (5, 10) or y in (6, 9)
            signal.putpixel((x, y), (*((24, 24, 28) if edge else lamp[y - 7]), 255))
    signal.save(OUT / f"block/{name}.png", optimize=True)
    arrow = vanilla("rail")  # for one way only
    for y, row in enumerate("...xx... ..xLLx.. .xLLLLx. xLLLLLLx xxxLLxxx ..xLLx.. ..xLLx.. ..xxxx..".split()):
        for x, c in enumerate(row):
            if c != ".":
                arrow.putpixel((x + 4, y + 4), (*((24, 24, 28) if c == "x" else lamp[0]), 255))
    for way, im in (("up", arrow), ("down", arrow.transpose(Image.FLIP_TOP_BOTTOM))):
        im.save(OUT / f"block/{name.replace('signal_rail', 'signal_rail_' + way)}.png", optimize=True)
vanilla("rail").save(OUT / "block/routing_rail.png", optimize=True)
for name, edge in (("routing_rail_plate", (70, 10, 10)), ("routing_rail_plate_on", (255, 40, 30))):  # tinted, so the plate itself is grey
    plate = Image.new("RGBA", (16, 16))
    for y in range(4, 12):
        for x in range(4, 12):
            rim = x in (4, 11) or y in (4, 11)
            grey = 255 if x + y < 13 else 205
            plate.putpixel((x, y), (*(edge if rim else (grey, grey, grey)), 255))
    plate.save(OUT / f"block/{name}.png", optimize=True)
TUNNEL_BORE = """
.xsx.xxx........
.xsx..x..x......
xIsxxxxxxxxxxxx.
.xsxBBBBBBBBBBx.
xIsxBbbbbbbbbbx.
.xsxbbsssssbbbx.
xIsxbbxxxxxbbbx.
xsssbbsssssbbbx.
xIsxbbxxxxxbbbx.
.xsxbbbbbbbbbbx.
xIsxbbbbbbbbbbx.
.xsxxxxxxxxxxxx.
xIsx.xIIx.xIIx..
.xsx.xiix.xiix..
.xsx..xx...xx...
................
""".split()
COLOURS |= {"s": shade(STEEL, 0.6)}
drawn(TUNNEL_BORE).save(OUT / "item/tunnel_bore.png", optimize=True)
drawn(TANK_CART).save(OUT / "item/tank_cart.png", optimize=True)
drawn(LOCOMOTIVE).save(OUT / "item/locomotive.png", optimize=True)
COLOURS |= {"y": (222, 164, 32), "Y": (248, 200, 64), "o": (176, 122, 20)}
DIESEL_LOCOMOTIVE = """
................
................
....xx.xx.......
....xx.xx.......
.xxxxxxxxxx.....
.xIIIIIIIIx.....
.xsxsxsxsIxxxxx.
xYYYYYYYYYYYYYYx
xyyyyyyyyyyyyyyx
.xxxxxxxxxxxxxx.
IxYYYYYYYYYYYyxI
.xYyyyyyyyyyyyx.
.xooooooooooyox.
..xxxxxxxxxxxx..
..xIIx....xIIx..
...xx......xx...
""".split()
drawn(DIESEL_LOCOMOTIVE).save(OUT / "item/diesel_locomotive.png", optimize=True)
CARRIAGE = """
xxxxxxxxxxxxxxxx
xRRRRRRRRRRRRRRx
xrrrrrrrrrrrrrrx
.xxxxxxxxxxxxxx.
..g..........g..
..g..........g..
..g.oo....oo.g..
..g.oo....oo.g..
..g.ooooo.ooog..
.xxxxxxxxxxxxxx.
.xRRRRRRRRRRRRx.
.xggggggggggggx.
.xrrrrrrrrrrrrx.
.xxxxxxxxxxxxxx.
..xIIx....xIIx..
...xx......xx...
""".split()
COLOURS |= {"R": (168, 36, 36), "r": (128, 24, 26)}
drawn(CARRIAGE).save(OUT / "item/passenger_carriage.png", optimize=True)
paint = Image.new("RGBA", (16, 16))  # with a golden line, as on old carriages
iron = vanilla("iron_block")
for y in range(16):
    for x in range(16):
        level = sum(iron.getpixel((x, y))[:3]) / 765
        paint.putpixel((x, y), (*(COLOURS["g"] if y == 2 else (int(190 * level), int(42 * level), int(42 * level))), 255))
paint.save(OUT / "block/carriage_paint.png", optimize=True)

HANDCAR = """
................
oo............oo
xIIx........xIIx
..xIIx....xIIx..
....xIIxxIIx....
......xIIx......
......xRRx......
......xRRx......
.....xRRRRx.....
.....xRrrRx.....
xoooooooooooooox
xRRRRRRRRRRRRRRx
xrrrrrrrrrrrrrrx
.xxxxxxxxxxxxxx.
..xIIx....xIIx..
...xx......xx...
""".split()
drawn(HANDCAR).save(OUT / "item/handcar.png", optimize=True)

COLOURS |= {"m": shade(DARK, 0.95), "n": (198, 198, 198), "N": (232, 232, 232), "u": (143, 111, 66), "U": (176, 141, 87)}
SNOW_PLOUGH = """
................
........oo......
.......xxxxxxxx.
..xx...xUUUUUUx.
..xNx..xUkkUUUx.
..xNNx.xUkkUUUx.
..xNnNxxuuuuuux.
..xNnnNxUUUUUUx.
.xNNnnnxUUUUUUx.
.xNnnnnxuuuuuux.
xNNnnnnxUUUUUUx.
xNnnnnnxxxxxxxxx
xnnnnnnnxkxxxkx.
xxxxxxxxxkkxkkx.
.......xkIkxkIkx
........xkx.xkx.
""".split()
drawn(SNOW_PLOUGH).save(OUT / "item/snow_plough.png", optimize=True)
