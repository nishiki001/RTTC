#!/usr/bin/env python3
"""The conveyor belt: leather with seams that run north, between treated planks; and the rope of the winch. Run creosote.py first. Usage: scripts/art/belt.py <programmer_art.zip>"""
import math
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import COPPER, IRON, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
LEATHER = [(84, 46, 24), (134, 78, 44), (170, 104, 62), (194, 124, 78), (218, 152, 104)]  # much lighter than the planks around it
art = zipfile.ZipFile(sys.argv[1])
wood = Image.open(OUT / "treated_planks.png").convert("RGBA")
hide = tinted(Image.open(art.open("assets/minecraft/textures/block/terracotta.png")), LEATHER, 0.35, 0.75)


def tinted_coil(im):
    """The same coil out of copper wire."""
    im = im.copy()
    levels = [sum(im.getpixel((x, y))[:3]) for x in range(im.width) for y in range(im.height) if im.getpixel((x, y))[3]]
    for x in range(im.width):
        for y in range(im.height):
            *rgb, alpha = im.getpixel((x, y))
            if alpha:
                im.putpixel((x, y), (*shade(COPPER, 0.1 + 0.85 * (sum(rgb) - min(levels)) / max(1, max(levels) - min(levels))), 255))
    return im


def top(shift):
    """A seam every 8 pixels; shift moves it to the top edge, which is ahead."""
    im = wood.copy()
    for y in range(16):
        for x in range(2, 14):
            along = (y + shift) % 8
            colour = shade(LEATHER, 0.1) if along == 0 else shade(LEATHER, 0.95) if along == 1 else hide.getpixel((x, (y + shift) % 16))[:3]
            im.putpixel((x, y), (*colour, 255))
        for x in (2, 13):
            im.putpixel((x, y), (*shade(LEATHER, 0), 255))
    return im


def side():
    """The lower half: a plank with the ends of three rollers."""
    im = wood.copy()
    for middle in (3, 8, 13):
        for x, y, level in ((-1, 0, 0.4), (0, 0, 0.75), (-1, 1, 0.2), (0, 1, 0.45)):
            im.putpixel((middle + x, 11 + y), (*shade(IRON, level), 255))
    return im


def end():
    """The belt going around its last roller."""
    im = wood.copy()
    for y in range(8, 16):
        for x in range(2, 14):
            im.putpixel((x, y), (*shade(LEATHER, (0.9, 0.75, 0.6, 0.45, 0.3, 0.15, 0.05, 0)[y - 8]), 255))
    return im


top(0).save(OUT / "conveyor_belt_top.png", optimize=True)
for name, step, frametime in (("slow", 1, 1), ("medium", 2, 1), ("fast", 4, 1)):  # 0.8, 1.6 and 3.2 pixels a tick would be right
    frames = [top(f * step) for f in range(16 // step)]
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * i))
    path = OUT / f"conveyor_belt_top_{name}.png"
    strip.save(path, optimize=True)
    Path(f"{path}.mcmeta").write_text(json.dumps({"animation": {"frametime": frametime}}) + "\n")
side().save(OUT / "conveyor_belt_side.png", optimize=True)
end().save(OUT / "conveyor_belt_end.png", optimize=True)

HEMP = [(92, 70, 38), (130, 102, 58), (166, 134, 82), (196, 164, 108), (218, 190, 138)]
rope = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        rope.putpixel((x, y), (*shade(HEMP, (0.05, 0.55, 0.95, 0.6)[(x + y) % 4]), 255))
rope.save(OUT / "rope.png", optimize=True)

# the zip line's rope as an item: a coil of it with a loose end
coil = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        far = math.hypot((x - 7) / 1.15, y - 7)
        if 2.6 < far < 6.2 or (y in (12, 13) and 8 <= x <= 14):
            strand = (x + y) % 3
            edge = far > 5.4 or 2.6 < far < 3.2
            coil.putpixel((x, y), ((104, 76, 42) if edge or strand == 0 else (164, 126, 74) if strand == 1 else (190, 152, 96)) + (255,))
coil.save(OUT.parent / "item" / "zip_rope.png", optimize=True)
steel = coil.copy()
for y in range(16):
    for x in range(16):
        r, g, b, a = coil.getpixel((x, y))
        grey = int((r * 3 + g * 5 + b * 2) / 10)
        steel.putpixel((x, y), (min(255, int(grey * 1.15)), min(255, int(grey * 1.22)), min(255, int(grey * 1.32)), a))
steel.save(OUT.parent / "item" / "steel_rope.png", optimize=True)
tinted_coil(coil).save(OUT.parent / "item" / "power_line.png", optimize=True)

# records: black, with grooves and a paper label
for name, label in (("waltz", (222, 130, 40)), ("night_shift", (60, 84, 190)), ("assembly_line", (190, 44, 38)), ("moonlight", (222, 218, 190)),
                    ("last_train", (112, 72, 44)), ("deep_shaft", (40, 122, 118)), ("harvest", (228, 190, 60)), ("overdrive", (226, 60, 176))):
    disc = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            far = math.hypot(x - 7.5, (y - 7.5) * 1.15)
            if far < 1:
                disc.putpixel((x, y), (20, 20, 20, 255))
            elif far < 3:
                disc.putpixel((x, y), (*label, 255) if x + y < 15 else (*(int(c * 0.75) for c in label), 255))
            elif far < 7.4:
                grey = 16 if far > 6.4 else 74 if abs(x - y) < 2 and int(far) % 2 else 34 + 14 * (int(far * 1.3) % 2)
                disc.putpixel((x, y), (grey, grey, grey, 255))
    disc.save(OUT.parent / "item" / f"record_{name}.png", optimize=True)
