#!/usr/bin/env python3
"""Original sprites and the bloomery screen for RTTC's stone age (M3), in the spirit of docs/art-bible.md.

Programmer-Art era feel: flat per-pixel noise, small palettes, light from the top-left, no dark outlines.
Nothing is copied from Mojang; shapes are drawn here from simple geometry. Deterministic (fixed seeds).

Writes into src/main/resources/assets/rttc/textures/. Usage: scripts/art/stone_age.py [--out-root DIR]
"""
from __future__ import annotations

import argparse
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "src/main/resources/assets/rttc/textures"
N = 16
CLEAR = (0, 0, 0, 0)

CHAR = [(0x16, 0x13, 0x12), (0x22, 0x1D, 0x1A), (0x30, 0x29, 0x24), (0x40, 0x37, 0x30)]
EMBER = [(0xB0, 0x40, 0x14), (0xE0, 0x70, 0x20), (0xF8, 0xB0, 0x40)]
COAL = [(0x10, 0x10, 0x12), (0x1C, 0x1C, 0x20), (0x2A, 0x2A, 0x30), (0x3C, 0x3C, 0x44), (0x58, 0x58, 0x60)]
MUD = [(0x7E, 0x62, 0x44), (0x8C, 0x6E, 0x4C), (0x9A, 0x7A, 0x56), (0xA6, 0x86, 0x60)]
STRAW = [(0xC8, 0xAE, 0x6A), (0xB4, 0x98, 0x58)]
ADOBE = [(0xA8, 0x74, 0x48), (0xB8, 0x82, 0x52), (0xC6, 0x90, 0x5E), (0xD2, 0x9E, 0x6C)]
JOINT = [(0x7C, 0x58, 0x3C), (0x8A, 0x64, 0x44)]
STICK = [(0x28, 0x1E, 0x0B), (0x68, 0x4E, 0x1E), (0x89, 0x67, 0x27), (0x49, 0x36, 0x15)]
SOOT = [(0x14, 0x12, 0x12), (0x24, 0x20, 0x1E), (0x36, 0x30, 0x2C)]
GLOW = [(0xA8, 0x34, 0x10), (0xD8, 0x60, 0x18), (0xF4, 0x98, 0x28), (0xFC, 0xD0, 0x60)]


def pick(rng: random.Random, pal, bias: float = 0.5, spread: float = 0.35):
    v = min(0.999, max(0.0, bias + (rng.random() - 0.5) * 2 * spread))
    return pal[int(v * len(pal))]


def light(x: int, y: int, strength: float = 0.15) -> float:
    """Top-left light: +strength at (0,0), -strength at (15,15)."""
    return strength * (1 - (x + y) / (N - 1))


def blank() -> Image.Image:
    return Image.new("RGBA", (N, N), CLEAR)


def put(im: Image.Image, x: int, y: int, rgb) -> None:
    if 0 <= x < N and 0 <= y < N:
        im.putpixel((x, y), (*rgb, 255))


# ---------------------------------------------------------------- blocks
def smouldering(rng):
    im = blank()
    for y in range(N):
        for x in range(N):
            put(im, x, y, pick(rng, CHAR, 0.5 + light(x, y, 0.1)))
    for _ in range(14):  # ember cracks
        x, y = rng.randrange(N), rng.randrange(N)
        put(im, x, y, pick(rng, EMBER, 0.5, 0.5))
        if rng.random() < 0.5:
            put(im, (x + 1) % N, y, EMBER[0])
    return im


def charcoal_pile(rng):
    im = blank()
    for y in range(N):
        for x in range(N):
            put(im, x, y, COAL[1])
    for _ in range(11):  # lumps: 3x3 to 4x3 blobs with a top-left highlight
        cx, cy = rng.randrange(N), rng.randrange(N)
        w, h = rng.choice((3, 4)), 3
        for dy in range(h):
            for dx in range(w):
                x, y = (cx + dx) % N, (cy + dy) % N
                v = 0.75 if (dx == 0 or dy == 0) else 0.35
                put(im, x, y, pick(rng, COAL, v, 0.15))
    return im


def adobe(rng):
    return brick(rng, MUD, straw=6)


def brick(rng, colours, straw=0):
    """One loose brick, seen from above at an angle: light top, darker front edge."""
    im = blank()
    top = [(x, y) for y in range(4, 10) for x in range(5 - (y - 4) // 2, 15 - (y - 4) // 2)]
    for x, y in top:
        put(im, x, y, pick(rng, colours, 0.95 if y == 4 else 0.7, 0.3))
    for x in range(3, 13):
        for y in (10, 11):
            put(im, x, y, pick(rng, colours, 0.1, 0.15))
    for y in range(5, 11):  # right-hand side
        put(im, 15 - (y - 4) // 2, y, colours[0])
    for x, y in rng.sample([p for p in top if 5 <= p[0] <= 11 and p[1] > 4], straw):
        put(im, x, y, STRAW[rng.randrange(2)])
    return im


def bricks(rng):
    im = blank()
    for y in range(N):
        offset = 0 if y // 4 % 2 == 0 else 4
        for x in range(N):
            if y % 4 == 3 or (x + offset) % 8 == 7:
                put(im, x, y, pick(rng, JOINT, 0.5 + light(x, y)))
            else:
                edge = 0.2 if y % 4 == 0 else 0.0
                put(im, x, y, pick(rng, ADOBE, 0.45 + edge + light(x, y), 0.3))
    return im


def fire_starter(rng):
    """Two crossed sticks, smoking where they meet."""
    im = blank()
    for flip in (False, True):
        for i in range(3, 14):
            x, y = (i, i) if flip else (i, 16 - i)
            put(im, x, y, STICK[1 + rng.randrange(2)])
            put(im, x + 1, y, STICK[3])
            put(im, x, y + 1, STICK[0])
    for x, y, c in ((7, 8, 1), (8, 8, 2), (8, 7, 3), (9, 8, 1), (8, 9, 0), (7, 7, 0), (9, 7, 1)):
        put(im, x, y, GLOW[c])
    for x, y in ((8, 5), (9, 3), (8, 1)):
        put(im, x, y, (0x8A, 0x8A, 0x8A))
    return im


def flame(im, x0, y0, colours):
    shape = ("....#.......", "....##......", "...###..#...", "..####..##..", "..#####.##..", ".#########..",
             ".####oo####.", "####oooo####", "###ooiioo###", "###oiiiio##.", ".##oiiiio##.", "..##oiio##..")
    for y, row in enumerate(shape):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x0 + x, y0 + y), (*colours["#oi".index(c)], 255))


def bloomery_gui(rng):
    """The screen: 176x166 in vanilla's plain grey, with the moving parts to the right of it."""
    im = Image.new("RGBA", (256, 256), CLEAR)
    d = ImageDraw.Draw(im)
    grey, white, shade, black = (198, 198, 198), (255, 255, 255), (85, 85, 85), (0, 0, 0)

    def box(x, y, w, h, fill, top, bottom):
        d.rectangle((x, y, x + w - 1, y + h - 1), fill=fill)
        d.line((x, y, x + w - 2, y), fill=top)
        d.line((x, y, x, y + h - 2), fill=top)
        d.line((x + w - 1, y + 1, x + w - 1, y + h - 1), fill=bottom)
        d.line((x + 1, y + h - 1, x + w - 1, y + h - 1), fill=bottom)

    d.rounded_rectangle((0, 0, 175, 165), 3, fill=black)
    d.rounded_rectangle((1, 1, 174, 164), 2, fill=white)
    d.rounded_rectangle((3, 3, 174, 164), 2, fill=shade)
    d.rectangle((3, 3, 172, 162), fill=grey)
    slots = [(62, 27), (26, 53), (124, 27)]
    slots += [(8 + c * 18, y) for y in (84, 102, 120, 142) for c in range(9)]
    for x, y in slots:
        box(x - 1, y - 1, 18, 18, (139, 139, 139), (55, 55, 55), white)
    box(27, 16, 14, 34, (58, 52, 48), (55, 55, 55), white)  # fuel bar

    def arrow(x0, y0, colour):
        d.rectangle((x0, y0 + 7, x0 + 14, y0 + 9), fill=colour)
        for i in range(9):
            d.line((x0 + 14 + i, y0 + i, x0 + 14 + i, y0 + 16 - i), fill=colour)

    arrow(89, 27, (139, 139, 139))
    for y in range(32):  # glowing charcoal
        for x in range(12):
            put_at = (176 + x, y)
            im.putpixel(put_at, (*pick(rng, GLOW, 0.25 + (x < 4) * 0.25, 0.3), 255))
    arrow(176, 32, white)
    cold = ((112, 112, 112), (128, 128, 128), (150, 150, 150))
    hot = (GLOW[1], GLOW[2], GLOW[3])
    box(176, 49, 18, 18, (139, 139, 139), (55, 55, 55), white)
    flame(im, 179, 52, cold)
    box(194, 49, 18, 18, (170, 150, 120), white, shade)  # raised: click me
    flame(im, 197, 52, ((120, 70, 40), (170, 100, 50), (210, 150, 90)))
    box(212, 49, 18, 18, (70, 40, 30), (55, 55, 55), white)
    flame(im, 215, 52, hot)
    return im


def bloomery_front(rng, lit: bool):
    im = bricks(rng)
    # arched mouth in the lower middle
    for y in range(7, 15):
        for x in range(4, 12):
            if y == 7 and x in (4, 11):
                continue
            if lit:
                heat = (y - 7) / 7  # hottest at the bottom
                put(im, x, y, pick(rng, GLOW, 0.3 + heat * 0.6, 0.25))
            else:
                put(im, x, y, pick(rng, SOOT, 0.4, 0.3))
    for x in range(4, 12):  # sill
        put(im, x, 15, pick(rng, JOINT, 0.3))
    return im


# name -> (seed, painter)
SPRITES = {
    "block/smouldering_log_pile": (3007, smouldering), "block/charcoal_pile": (3008, charcoal_pile),
    "block/adobe_bricks": (3009, bricks), "item/adobe": (3010, adobe),
    "item/adobe_brick": (3015, lambda r: brick(r, ADOBE)), "item/fire_starter": (3013, fire_starter),
    "gui/bloomery": (3014, bloomery_gui),
    "block/bloomery_front": (3011, lambda r: bloomery_front(r, False)),
    "block/bloomery_front_on": (3012, lambda r: bloomery_front(r, True)),
}


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out-root", type=Path, default=OUT)
    a = ap.parse_args()
    for name, (seed, fn) in SPRITES.items():
        im = fn(random.Random(seed))
        path = a.out_root / f"{name}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        im.save(path, optimize=True)
        colours = {p[:3] for p in im.getdata() if p[3]}
        print(f"{name:30} colours={len(colours)}")


if __name__ == "__main__":
    main()
