#!/usr/bin/env python3
"""A grave and a sleeping bag. No arguments."""
import json
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
rng = random.Random(4)
STONE = [(104, 104, 104), (116, 116, 116), (127, 127, 127), (143, 143, 143)]


def drawn(rows, colours):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*colours[c], 255))
    return im


# a headstone: rows of what is carved in
CARVED = """
................
................
................
...##..#..##....
...#.#.#..#.#...
...##..#..##....
...#.#.#..#.....
...#.#.#..#.....
................
....#######.....
................
.....#####......
................
................
................
................""".split()
stone = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        colour = (58, 58, 60) if CARVED[y][x] == "#" else (166, 166, 166) if y and CARVED[y - 1][x] == "#" else rng.choice(STONE)
        stone.putpixel((x, y), (*colour, 255))
stone.save(OUT / "block/grave.png", optimize=True)
ROLL = """
................
................
................
.....ssss.......
...##gGGs###....
..#gGGGGsGGg##..
.#gwwgGGsGGGgg#.
.#wggwgGsGGGGg#.
.#wgwgwgsGGGGg#.
.#wgwwgwsgGGgg#.
.#gwggwgsggggd#.
..#gwwggsgggd#..
...##ddds###....
.....ssss.......
................
................"""
drawn(ROLL, {"#": (24, 44, 16), "g": (62, 98, 34), "G": (84, 126, 46), "d": (42, 70, 24), "w": (206, 200, 182), "s": (112, 74, 40)}).save(OUT / "item/sleeping_bag.png", optimize=True)

# a train schedule: a sheet with a red line of stations
SHEET = """
................
...#########....
...#pppppppd#...
...#prrrrrppd#..
...#pppppppppd..
...#pRpkkkkkpd..
...#prppppppp#..
...#prppppppp#..
...#pRpkkkkpp#..
...#prppppppp#..
...#prppppppp#..
...#pRpkkkkkp#..
...#pppppppppp..
...###########..
................
................"""
drawn(SHEET, {"#": (110, 92, 58), "p": (240, 230, 204), "d": (200, 186, 150), "r": (196, 52, 44), "R": (110, 20, 18), "k": (92, 82, 70)}).save(OUT / "item/train_schedule.png", optimize=True)

# what is in a lava lamp: grey, the game gives it its colour. Each drop goes around once or twice until it all begins again
FRAMES = 48
DROPS = [(7.0, 1.35, 1, 0.0), (9.2, 1.2, 1, 0.45), (7.9, 0.8, 2, 0.2)]  # x, size, rounds, start


def wax(frame):
    im = Image.new("RGBA", (16, 16), (92, 92, 92, 255))
    for y in range(16):
        for x in range(16):
            heat = 0.35 / max(0.2, 11.4 - y) if y < 12 else 2  # what lies at the bottom, and a bit at the top
            heat += 0.15 / max(0.3, y - 2.5)
            for at, size, rounds, start in DROPS:
                height = 7.3 + 4.2 * math.cos(2 * math.pi * (rounds * frame / FRAMES + start))
                heat += size ** 2 / ((x + 0.5 - at) ** 2 + ((y + 0.5 - height) * 0.85) ** 2 + 0.3)
            value = 255 if heat > 1.5 else 215 if heat > 0.85 else 122 if heat > 0.6 else 84
            im.putpixel((x, y), (value, value, value, 255))
    return im


strip = Image.new("RGBA", (16, 16 * FRAMES))
for frame in range(FRAMES):
    strip.paste(wax(frame), (0, 16 * frame))
strip.save(OUT / "block/lava_lamp.png", optimize=True)
(OUT / "block/lava_lamp.png.mcmeta").write_text(json.dumps({"animation": {"frametime": 4, "interpolate": True}}) + "\n")
off = Image.new("RGBA", (16, 16), (86, 86, 86, 255))
for y in range(10, 16):
    for x in range(16):
        value = 128 if y > 10 else 108 if (x * 7) % 5 < 3 else 86
        off.putpixel((x, y), (value, value, value, 255))
off.save(OUT / "block/lava_lamp_off.png", optimize=True)
