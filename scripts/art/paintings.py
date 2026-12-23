#!/usr/bin/env python3
"""Paintings for a factory wall, 16 pixels to a block, and the files that tell the game about them. Usage: scripts/art/paintings.py"""
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2] / "src/main/resources"
FRAME = [(58, 38, 20), (104, 72, 38), (140, 100, 56)]
noise = random.Random("paintings")


def canvas(w, h, colour):
    im = Image.new("RGB", (16 * w, 16 * h), colour)
    return im, ImageDraw.Draw(im)


def grain(im, much):
    for x in range(im.width):
        for y in range(im.height):
            d = noise.randint(-much, much)
            im.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in im.getpixel((x, y))))


def gear(d, x, y, r, teeth, colour, hole, turn=0.0):
    for i in range(teeth):
        a = 2 * math.pi * i / teeth + turn
        px, py = x + math.cos(a) * r, y + math.sin(a) * r
        d.rectangle((px - 1, py - 1, px + 1, py + 1), fill=colour)
    d.ellipse((x - r + 1, y - r + 1, x + r - 1, y + r - 1), fill=colour)
    d.ellipse((x - r / 3, y - r / 3, x + r / 3, y + r / 3), fill=hole)


def sunset():
    im, d = canvas(4, 2, (0, 0, 0))
    sky = [(74, 34, 74), (140, 52, 66), (206, 92, 48), (240, 156, 60), (250, 206, 108)]
    for y in range(32):
        at = y / 24 * (len(sky) - 1) + noise.uniform(-0.1, 0.1)
        d.line((0, y, 63, y), fill=sky[max(0, min(len(sky) - 1, round(at)))])
    d.ellipse((38, 12, 50, 24), fill=(255, 236, 160))
    for x, top in ((8, 7), (14, 10), (54, 9)):
        for i in range(7):  # smoke drifts to the right
            d.ellipse((x + i * 2 - 1, top - 3 - i, x + i * 2 + 2 + i // 2, top - i), fill=(94, 60, 78) if i < 4 else (120, 62, 74))
        d.rectangle((x, top, x + 2, 31), fill=(28, 20, 30))
    for x, w, top in ((0, 6, 21), (5, 16, 18), (22, 10, 22), (33, 12, 20), (46, 18, 19)):
        d.rectangle((x, top, x + w, 31), fill=(34, 24, 36))
    for x in range(22, 33, 4):  # a saw-tooth roof
        d.polygon(((x, 22), (x + 3, 18), (x + 3, 22)), fill=(34, 24, 36))
    for x, y in ((8, 22), (11, 22), (17, 25), (36, 24), (40, 24), (50, 23), (53, 23), (58, 26)):
        d.rectangle((x, y, x + 1, y + 1), fill=(252, 200, 92))
    return im


def gears():
    im, d = canvas(2, 2, (222, 206, 166))
    gear(d, 12, 12, 9, 12, (150, 98, 42), (222, 206, 166))
    gear(d, 23, 22, 6, 9, (92, 100, 112), (222, 206, 166), 0.2)
    gear(d, 9, 25, 4, 7, (176, 84, 52), (222, 206, 166))
    grain(im, 6)
    return im


def blueprint():
    im, d = canvas(2, 1, (30, 62, 132))
    for x in range(3, 32, 4):
        d.line((x, 0, x, 15), fill=(42, 76, 150))
    for y in range(3, 16, 4):
        d.line((0, y, 31, y), fill=(42, 76, 150))
    white = (214, 228, 248)
    d.rectangle((5, 8, 20, 12), outline=white)  # a boiler with its chimney
    d.rectangle((7, 3, 9, 8), outline=white)
    d.rectangle((21, 5, 26, 12), outline=white)
    for x in (8, 14, 24):
        d.point((x, 13), fill=white)
    d.line((22, 3, 28, 3), fill=white)
    return im


def locomotive():
    im, d = canvas(2, 1, (196, 214, 206))
    d.rectangle((0, 13, 31, 15), fill=(118, 102, 70))
    d.line((0, 13, 31, 13), fill=(70, 62, 54))
    for i in range(6):
        d.ellipse((24 - i * 3, 1 - i // 4, 28 - i * 2, 4), fill=(238, 238, 232))
    d.rectangle((8, 6, 25, 10), fill=(168, 40, 30))
    d.rectangle((4, 3, 9, 10), fill=(128, 28, 24))
    d.rectangle((5, 4, 7, 6), fill=(244, 214, 130))
    d.rectangle((22, 3, 23, 6), fill=(30, 28, 30))
    d.line((3, 2, 10, 2), fill=(30, 28, 30))
    d.point((25, 8), fill=(250, 230, 140))
    for x in (6, 12, 17, 22):
        d.ellipse((x - 2, 9, x + 1, 12), fill=(30, 28, 30))
        d.point((x, 11), fill=(178, 142, 64))
    return im


def danger():
    im, d = canvas(1, 1, (236, 188, 32))
    d.polygon(((7, 2), (8, 2), (14, 13), (1, 13)), fill=(24, 22, 24))
    d.polygon(((7, 5), (8, 5), (12, 12), (3, 12)), fill=(236, 188, 32))
    d.line((8, 5, 6, 8), fill=(24, 22, 24))
    d.line((6, 8, 9, 8), fill=(24, 22, 24))
    d.line((9, 8, 7, 11), fill=(24, 22, 24))
    return im


def atom():
    im, d = canvas(2, 2, (24, 40, 44))
    for turn in (0, math.pi / 3, 2 * math.pi / 3):
        for i in range(160):
            a = 2 * math.pi * i / 160
            x, y = 12 * math.cos(a), 4.5 * math.sin(a)
            im.putpixel((round(15.5 + x * math.cos(turn) - y * math.sin(turn)), round(15.5 + x * math.sin(turn) + y * math.cos(turn))), (118, 214, 120))
    d.ellipse((13, 13, 18, 18), fill=(236, 214, 84))
    d.point(((15, 15), (16, 16)), fill=(255, 246, 190))
    for x, y in ((27, 15), (9, 5), (10, 26)):
        d.rectangle((x, y, x + 1, y + 1), fill=(224, 250, 214))
    return im


def framed(im):
    d = ImageDraw.Draw(im)
    w, h = im.width - 1, im.height - 1
    d.rectangle((0, 0, w, h), outline=FRAME[1])
    d.line((0, 0, w, 0), fill=FRAME[2])
    d.line((0, h, w, h), fill=FRAME[0])
    d.line((w, 0, w, h), fill=FRAME[0])
    return im


names = []
for paint in (sunset, gears, blueprint, locomotive, danger, atom):
    name, im = paint.__name__, framed(paint())
    names.append(f"rttc:{name}")
    im.save(ROOT / f"assets/rttc/textures/painting/{name}.png", optimize=True)
    variant = {"asset_id": f"rttc:{name}", "width": im.width // 16, "height": im.height // 16}
    (ROOT / f"data/rttc/painting_variant/{name}.json").write_text(json.dumps(variant, indent=2) + "\n")
(ROOT / "data/minecraft/tags/painting_variant/placeable.json").write_text(json.dumps({"values": names}, indent=2) + "\n")
