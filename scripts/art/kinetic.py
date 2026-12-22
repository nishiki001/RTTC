#!/usr/bin/env python3
"""Shafts, gearboxes, clutches and the saw, coloured from vanilla's Programmer Art planks and iron block.

Turning parts stand still as models; their textures move, like Better Than Wolves' axles did (drawn from scratch, nothing of it is
used). A new material needs one line in MATERIALS. Usage: scripts/art/kinetic.py <programmer_art.zip>
"""
import json
import math
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
MATERIALS = {"wooden": "oak_planks", "iron": "iron_block"}
# around the shaft, 6 pixels to a side: a lit edge and a dark groove, so that turning can be seen
AROUND = [0.05, 0.75, 0.95, 0.6, 0.45, 0.3]
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGB")


def ramp(im):
    """The texture's own colours, from dark to light, with a darker one in front for grooves."""
    colours = sorted((im.getpixel((x, y)) for x in range(16) for y in range(16)), key=sum)
    steps = [colours[round(i / 5 * 255)] for i in range(6)]
    return [tuple(round(c * 0.55) for c in steps[0])] + steps


def shade(colours, level):
    return colours[max(0, min(len(colours) - 1, round(level * (len(colours) - 1))))]


def save(name, frames, frametime=2):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * i))
    strip.save(OUT / f"{name}.png")
    if len(frames) > 1:
        (OUT / f"{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": frametime}}) + "\n")


def shaft(colours, frame):
    """The length is up and down, the way around is left and right."""
    im, rng = Image.new("RGBA", (16, 16)), random.Random(3)
    noise = [[rng.uniform(-0.13, 0.13) for _ in range(6)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            around = (x - 5 - frame) % 6
            im.putpixel((x, y), (*shade(colours, AROUND[around] + noise[y][around]), 255))
    return im


def hub(im, colours, frame):
    """The end of a shaft in the middle of a face, with a cross that turns a quarter in 4 frames."""
    for y in range(5, 11):
        for x in range(5, 11):
            dx, dy = x - 7.5, y - 7.5
            angle = (math.degrees(math.atan2(dy, dx)) - frame * 22.5) % 90
            level = 0.1 if min(angle, 90 - angle) < 18 and max(abs(dx), abs(dy)) > 1 else 0.75
            im.putpixel((x, y), (*shade(colours, level), 255))
    return im


def ring(im, colours, lo, hi, level):
    for i in range(lo, hi + 1):
        for x, y in ((i, lo), (lo, i), (i, hi), (hi, i)):
            im.putpixel((x, y), (*shade(colours, level + (0.2 if x == lo or y == lo else 0)), 255))


def casing(name, colours, frame):
    """A full block with a frame around it and a bearing in the middle."""
    im = vanilla(name).convert("RGBA")
    ring(im, colours, 0, 15, 0.25)
    ring(im, colours, 4, 11, 0.0)
    return hub(im, colours, frame)


def blade(frame):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r, tooth = math.hypot(dx, dy), (math.degrees(math.atan2(dy, dx)) + frame * 7.5) % 30 / 30
            if r < 6.2 + tooth * 1.4:
                level = 0.6 if r > 5.6 else 0.0 if r < 1.5 else 0.2 + 0.2 * ((x * 7 + y * 5) % 3 == 0)
                im.putpixel((x, y), (*shade(ramps["iron"], level), 255))
    return im


ramps = {m: ramp(vanilla(t)) for m, t in MATERIALS.items()}
for m, texture in MATERIALS.items():
    colours = ramps[m]
    save(f"{m}_shaft", [shaft(colours, 0)])
    save(f"{m}_shaft_turning", [shaft(colours, f) for f in range(6)])
    save(f"{m}_shaft_end", [hub(vanilla(texture).convert("RGBA"), colours, 0)])
    save(f"{m}_gearbox", [casing(texture, colours, 0)])
    save(f"{m}_gearbox_turning", [casing(texture, colours, f) for f in range(4)], 3)
    plate = vanilla(texture).convert("RGBA")
    ring(plate, colours, 2, 13, 0.25)
    save(f"{m}_clutch", [plate])

wood, iron = ramps["wooden"], ramps["iron"]
save("saw_side", [casing("oak_planks", wood, 0)])
save("saw_side_turning", [casing("oak_planks", wood, f) for f in range(4)], 3)
front = vanilla("oak_planks").convert("RGBA")
ring(front, wood, 0, 15, 0.25)
ring(front, iron, 3, 12, 0.5)
for y in range(4, 12):
    for x in range(4, 12):
        front.putpixel((x, y), (*shade(wood, 0.0 if y > 4 else 0.1), 255))
save("saw_front", [front])
top = vanilla("iron_block").convert("RGBA")
ring(top, iron, 0, 15, 0.3)
for y in range(1, 15):
    for x in (7, 8):
        top.putpixel((x, y), (*shade(iron, 0.0), 255))
save("saw_top", [top])
save("saw_blade", [blade(0)])
save("saw_blade_turning", [blade(f) for f in range(4)], 1)
