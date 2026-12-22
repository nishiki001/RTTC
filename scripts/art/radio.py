#!/usr/bin/env python3
"""The radio: a case of dark wood with a cloth grille, a lamp and three white knobs that the game colours. Usage: scripts/art/radio.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import GOLD, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
WOOD = [(30, 20, 13), (62, 43, 28), (92, 66, 44), (122, 91, 62)]
CLOTH = [(96, 78, 48), (176, 150, 100)]
noise = random.Random("radio")


def case():
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        row = noise.uniform(-0.12, 0.12)  # the grain
        for x in range(16):
            im.putpixel((x, y), (*shade(WOOD, 0.55 + row + noise.uniform(-0.05, 0.05)), 255))
    return im


side = case()
side.save(OUT / "radio_side.png", optimize=True)
for name, lamp in (("radio_front", (74, 22, 14)), ("radio_front_on", (255, 92, 40))):
    im = side.copy()
    for x in range(1, 15):  # the front is 14 x 10, at the bottom of the texture
        for y in (6, 15):
            im.putpixel((x, y), (*shade(WOOD, 0.9 if y == 6 else 0.1), 255))
    for x in range(3, 13):
        for y in range(8, 11):
            im.putpixel((x, y), (*shade(CLOTH, 0.2 if (x + y) % 2 else 0.8), 255))
    im.putpixel((2, 7), (*lamp, 255))
    im.putpixel((13, 7), (*shade(GOLD, 0.6), 255))
    im.save(OUT / f"{name}.png", optimize=True)
knob = Image.new("RGBA", (16, 16), (255, 255, 255, 255))
for i in range(16):
    knob.putpixel((i, 15), (170, 170, 170, 255))
    knob.putpixel((15, i), (170, 170, 170, 255))
knob.save(OUT / "radio_knob.png", optimize=True)
