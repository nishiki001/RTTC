#!/usr/bin/env python3
"""The factory blocks: beams, catwalk, corrugated iron and so on, drawn pixel by pixel in our metals' colours. Usage: scripts/art/factory.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
RUST = [(48, 28, 18), (82, 48, 30), (116, 70, 44), (142, 92, 62), (164, 114, 82)]
YELLOW, BLACK = [(150, 110, 8), (214, 168, 20), (250, 214, 50)], [(18, 18, 18), (36, 36, 36), (56, 56, 56)]


def draw(name, pixel):
    """pixel gives a ramp and a level, or None for a hole. The same noise each time."""
    noise = random.Random(name)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            level = noise.uniform(-0.05, 0.05)
            found = pixel(x, y)
            if found:
                im.putpixel((x, y), (*shade(found[0], found[1] + level), 255))
    im.save(OUT / f"{name}.png", optimize=True)


def beam(x, y):
    if x % 8 in (2, 3) and y % 8 in (2, 3):  # rivets
        return STEEL, 0.85 if (x + y) % 8 == 4 else 0.3 if (x + y) % 8 == 6 else 0.6
    return STEEL, 0.62 if x == 0 else 0.3 if x == 15 else 0.45


def catwalk(x, y):
    return (STEEL, 0.7 if y % 4 == 0 else 0.5) if x % 4 == 0 or y % 4 == 0 else None


def railing(x, y):
    if y < 2:
        return STEEL, 0.85 - 0.3 * y
    if y == 8:
        return STEEL, 0.55
    return (STEEL, 0.65 if x == 0 else 0.4) if x in (0, 15) else None


def chain_link(x, y):
    if (x + y) % 4 == 0:
        return IRON, 0.75
    return (IRON, 0.5) if (x - y) % 4 == 0 else None


def window(x, y):
    if x in (0, 15) or y in (0, 15) or x == 8 or y == 8:
        return STEEL, 0.6 if x == 0 or y == 0 else 0.3 if x == 15 or y == 15 else 0.45
    return (STEEL, 1) if (x % 8, y % 8) in ((2, 3), (3, 2), (2, 4)) else None


def hazard(x, y):
    stripe = (x + y) % 16 < 8
    return (YELLOW if stripe else BLACK), 0.5


def checker_plate(x, y):
    a, b = x % 8, y % 8
    if (a, b) in ((1, 2), (2, 1), (5, 5), (6, 6)):
        return STEEL, 0.85
    if (a, b) in ((2, 2), (3, 1), (6, 5), (7, 6)):
        return STEEL, 0.28
    return STEEL, 0.55


RIDGE = [0.8, 0.62, 0.35, 0.6]
SPOTS = random.Random("rust")
rust = {(x, y): SPOTS.random() for x in range(16) for y in range(16)}


def rusty(x, y):
    around = sum(rust[(x + i) % 16, (y + j) % 16] for i in (-1, 0, 1) for j in (-1, 0, 1)) / 9
    return (RUST if around > 0.4 else IRON), RIDGE[x % 4]


draw("steel_beam", beam)
draw("catwalk", catwalk)
draw("catwalk_railing", railing)
draw("chain_link_fence", chain_link)
draw("factory_window", window)
draw("hazard_block", hazard)
draw("checker_plate", checker_plate)
draw("corrugated_iron", lambda x, y: (IRON, RIDGE[x % 4]))
draw("rusty_corrugated_iron", rusty)
draw("roller_shutter", lambda x, y: (STEEL, RIDGE[y % 4] + 0.1))


def wicker(x, y):
    over = (x // 2 + y // 2) % 2
    return WICKER, (0.7 if over else 0.4) - (0.15 if y % 2 else 0)


WICKER = [(70, 46, 22), (118, 82, 42), (160, 118, 64), (196, 154, 92)]
draw("wicker", wicker)
