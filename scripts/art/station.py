#!/usr/bin/env python3
"""Steel door and trapdoor, keypad, station clock and tin cans, drawn pixel by pixel. Usage: scripts/art/station.py"""
import math
import random
from pathlib import Path

from PIL import Image

from ramps import IRON, STEEL, TIN, shade

TEXTURES = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
YELLOW, BLACK = (214, 168, 20), (36, 36, 36)


def draw(name, width, height, pixel):
    """pixel gives a ramp and a level, a colour, or None for a hole. The same noise each time."""
    noise = random.Random(name)
    im = Image.new("RGBA", (width, height))
    for y in range(height):
        for x in range(width):
            grain = noise.uniform(-0.04, 0.04)
            found = pixel(x, y)
            if found:
                im.putpixel((x, y), (*(found if len(found) == 3 else shade(found[0], found[1] + grain)), 255))
    im.save(TEXTURES / f"{name}.png", optimize=True)
    return im


def stripes(x, y):
    return YELLOW if (x + y) % 6 < 3 else BLACK


def door(x, y):
    if x in (0, 15) or y in (0, 31):
        return STEEL, 0.62 if x == 0 or y == 0 else 0.22
    if 5 <= x <= 10 and 5 <= y <= 9:  # a slit to look through
        return (STEEL, 0.18) if x in (5, 10) or y in (5, 9) else (92, 122, 138) if (x + y) % 5 else (150, 178, 190)
    if y in (14, 15, 16):
        return stripes(x, y)
    if 11 <= x <= 13 and 18 <= y <= 21:  # handle
        return STEEL, 0.9 if x == 11 or y == 18 else 0.2
    if (x in (2, 13) and y in (2, 12, 23, 29)):  # rivets
        return STEEL, 0.85
    if x in (3, 12) and 23 < y < 29 or y in (24, 28) and 3 <= x <= 12:
        return STEEL, 0.3
    return STEEL, 0.46


def trapdoor(x, y):
    edge = min(x, y, 15 - x, 15 - y)
    if edge == 0:
        return STEEL, 0.62 if x == 0 or y == 0 else 0.22
    if edge == 1:
        return stripes(x, y)
    if x in (3, 12) and y in (3, 12):
        return STEEL, 0.85
    if 6 <= x <= 9 and 6 <= y <= 9:
        return STEEL, 0.25 if x in (6, 9) or y in (6, 9) else 0.7
    return STEEL, 0.4 if (x + y) % 4 == 0 else 0.5


def keypad(lamp):
    def pixel(x, y):
        x, y = x - 4, y - 4
        if not (0 <= x < 8 and 0 <= y < 8):
            return STEEL, 0.4
        if x in (0, 7) or y in (0, 7):
            return STEEL, 0.6 if x == 0 or y == 0 else 0.25
        if y == 1:
            return lamp
        return (IRON, 0.85) if x % 2 == 1 and y % 2 == 1 and x < 7 else (STEEL, 0.12)
    return pixel


def dial(size):
    """A white disc with marks in a steel frame."""
    middle, scale = size / 2 - 0.5, size / 16

    def pixel(x, y):
        dx, dy = x - middle, y - middle
        far = math.hypot(dx, dy) / scale
        if min(x, y, size - 1 - x, size - 1 - y) < 1:
            return STEEL, 0.6 if x == 0 or y == 0 else 0.22
        if far > 7.2:
            return STEEL, 0.42
        if far > 6.3:
            return STEEL, 0.12
        hour = (math.degrees(math.atan2(dx, -dy)) / 30) % 12
        off = abs(hour - round(hour)) * math.radians(30) * far * scale  # in pixels
        quarter = round(hour) % 3 == 0
        if size > 16:
            if far > (4.4 if quarter else 5.2) and far < 6 and off < (1.3 if quarter else 0.7):
                return BLACK
        elif quarter and 4.6 < far < 6 and off < 1:
            return BLACK
        return IRON, 0.9
    return pixel


def can(label):
    def pixel(x, y):
        if not 4 <= x <= 11 or not 3 <= y <= 13 or (y in (3, 13) and x in (4, 11)):
            return None
        light = 0.65 if x == 4 else 0.9 if x <= 7 else 0.7 if x <= 9 else 0.45
        if y in (3, 4):
            return TIN, 0.95 if y == 3 else 0.35
        if y in (12, 13):
            return TIN, light - (0.3 if y == 13 else 0)
        if label and 5 < y < 12:
            red = [(74, 14, 10), (140, 30, 22), (196, 52, 38), (232, 110, 88)]
            return ([(140, 120, 84), (214, 196, 150), (244, 232, 200)], light) if y in (8, 9) and 5 <= x <= 9 else (red, light)
        return TIN, light - (0.18 if y % 2 else 0)
    return pixel


whole = draw("item/steel_door", 16, 32, door)
for name, top in (("top", 0), ("bottom", 16)):
    whole.crop((0, top, 16, top + 16)).save(TEXTURES / f"block/steel_door_{name}.png", optimize=True)
icon = Image.new("RGBA", (16, 16))
icon.paste(whole.resize((8, 16), Image.NEAREST), (4, 0))
icon.save(TEXTURES / "item/steel_door.png", optimize=True)
draw("block/steel_trapdoor", 16, 16, trapdoor)
draw("block/keypad", 16, 16, keypad((150, 26, 20)))
draw("block/keypad_on", 16, 16, keypad((90, 240, 80)))
draw("block/station_clock", 16, 16, dial(16))
draw("block/station_clock_big", 48, 48, dial(48))
draw("item/tin_can", 16, 16, can(False))
draw("item/canned_food", 16, 16, can(True))
