#!/usr/bin/env python3
"""Original 16x16 sprites for RTTC's stone age (M3), in the spirit of docs/art-bible.md.

Programmer-Art era feel: flat per-pixel noise, small palettes, light from the top-left, no dark outlines.
Nothing is copied from Mojang; shapes are drawn here from simple geometry. Deterministic (fixed seeds).

Writes into src/main/resources/assets/rttc/textures/{item,block}/. Usage: scripts/art/stone_age.py [--out-root DIR]
"""
from __future__ import annotations

import argparse
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "src/main/resources/assets/rttc/textures"
N = 16
CLEAR = (0, 0, 0, 0)

FLINT = [(0x3B, 0x3B, 0x42), (0x55, 0x55, 0x5E), (0x74, 0x74, 0x7E), (0x98, 0x98, 0xA2), (0xBC, 0xBC, 0xC4)]
STICK = [(0x4E, 0x36, 0x18), (0x6E, 0x4E, 0x26), (0x8E, 0x68, 0x34), (0xA8, 0x80, 0x44)]
WOOD = [(0x6A, 0x4A, 0x26), (0x82, 0x5E, 0x32), (0x9C, 0x74, 0x40), (0xB4, 0x8A, 0x52), (0xC8, 0xA0, 0x64)]
BARK = [(0x30, 0x22, 0x12), (0x42, 0x30, 0x1A), (0x56, 0x40, 0x24), (0x6A, 0x50, 0x2E)]
CHAR = [(0x16, 0x13, 0x12), (0x22, 0x1D, 0x1A), (0x30, 0x29, 0x24), (0x40, 0x37, 0x30)]
EMBER = [(0xB0, 0x40, 0x14), (0xE0, 0x70, 0x20), (0xF8, 0xB0, 0x40)]
COAL = [(0x10, 0x10, 0x12), (0x1C, 0x1C, 0x20), (0x2A, 0x2A, 0x30), (0x3C, 0x3C, 0x44), (0x58, 0x58, 0x60)]
BRICK = [(0x6E, 0x30, 0x22), (0x8A, 0x3E, 0x2A), (0xA2, 0x4C, 0x34), (0xB6, 0x5C, 0x40)]
MORTAR = [(0x8E, 0x86, 0x7C), (0xA6, 0x9E, 0x92)]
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


# ---------------------------------------------------------------- tools (handle bottom-left -> head top-right)
def handle(im, rng, x0=1, y0=14, x1=9, y1=6):
    """1-px diagonal stick with a lighter upper-left edge pixel every other step."""
    for i in range(x1 - x0 + 1):
        x, y = x0 + i, y0 - i
        put(im, x, y, pick(rng, STICK, 0.55 + light(x, y)))
        if i % 2 == 0:
            put(im, x, y - 1, pick(rng, STICK, 0.30))  # darker underside step keeps it chunky


def flint_px(im, rng, pts, base=0.55):
    for x, y in pts:
        put(im, x, y, pick(rng, FLINT, base + light(x, y, 0.25)))


def pickaxe(rng):
    im = blank()
    handle(im, rng, 2, 14, 9, 7)
    # head: a bent bar crossing the stick's top end, tips curving down
    pts = [(5, 2), (6, 1), (7, 1), (8, 1), (9, 1), (10, 2), (11, 2), (12, 3), (13, 4), (13, 5), (14, 6), (14, 7)]
    pts += [(4, 3), (5, 3), (6, 2), (7, 2), (8, 2), (9, 2), (10, 3), (11, 3), (12, 4), (12, 5), (13, 6), (13, 7)]
    pts += [(3, 4), (14, 8), (9, 3), (10, 4), (10, 5), (9, 6)]
    flint_px(im, rng, pts)
    return im


def axe(rng):
    im = blank()
    handle(im, rng, 2, 14, 10, 6)
    pts = []
    for y in range(1, 8):  # blade: a wedge widening to the upper-left of the stick top
        for x in range(6, 12):
            if (x - 6) + (7 - y) >= 2 and (x - 6) + (y - 1) >= 1 and x + y <= 15:
                pts.append((x, y))
    pts += [(11, 3), (12, 4), (11, 5), (12, 2)]
    flint_px(im, rng, pts, 0.58)
    return im


def shovel(rng):
    im = blank()
    handle(im, rng, 1, 14, 9, 6)
    pts = [(x, y) for y in range(1, 7) for x in range(9, 15) if abs((x - 12) - (y - 3.5)) < 2.6 and abs((x - 12) + (y - 3.5)) < 3.2]
    flint_px(im, rng, pts, 0.6)
    return im


def hoe(rng):
    im = blank()
    handle(im, rng, 2, 14, 10, 6)
    pts = [(8, 2), (9, 2), (10, 2), (11, 2), (12, 2), (8, 3), (9, 3), (10, 3), (11, 3), (12, 3), (12, 4), (13, 4), (13, 5)]
    flint_px(im, rng, pts, 0.55)
    return im


def sword(rng):
    im = blank()
    # grip and pommel
    for i, (x, y) in enumerate([(1, 14), (2, 13), (3, 12), (4, 11)]):
        put(im, x, y, pick(rng, STICK, 0.6 if i % 2 else 0.35))
    # guard (perpendicular to the blade)
    for x, y in [(3, 9), (4, 10), (5, 11), (6, 12), (2, 8), (7, 13)]:
        put(im, x, y, pick(rng, STICK, 0.4))
    # blade: 2 px wide diagonal, lighter edge on the upper-left
    for i in range(9):
        x, y = 5 + i, 10 - i
        put(im, x, y, pick(rng, FLINT, 0.75 + light(x, y, 0.2)))
        put(im, x + 1, y, pick(rng, FLINT, 0.45))
    put(im, 14, 1, pick(rng, FLINT, 0.9))
    return im


# ---------------------------------------------------------------- blocks
def stump_top(rng):
    im = blank()
    for y in range(N):
        for x in range(N):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 6.9 or x in (0, 15) or y in (0, 15):
                put(im, x, y, pick(rng, BARK, 0.5 + light(x, y)))
            else:
                ring = int(d * 1.15) % 2  # alternating growth rings
                put(im, x, y, pick(rng, WOOD, (0.35 if ring else 0.7) + light(x, y), 0.2))
    put(im, 7, 7, WOOD[0]); put(im, 8, 8, WOOD[0])
    return im


def stump_side(rng):
    im = blank()
    cols = [rng.random() for _ in range(N)]  # vertical bark furrows
    for y in range(N):
        for x in range(N):
            put(im, x, y, pick(rng, BARK, 0.25 + 0.5 * cols[x] + light(x, y), 0.25))
    return im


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


def bricks(rng, im=None):
    im = im or blank()
    for y in range(N):
        row = y // 4
        offset = 0 if row % 2 == 0 else 4
        for x in range(N):
            if y % 4 == 3 or (x + offset) % 8 == 7:
                put(im, x, y, pick(rng, MORTAR, 0.5 + light(x, y)))
            else:
                put(im, x, y, pick(rng, BRICK, 0.5 + light(x, y, 0.2), 0.3))
    return im


def bloomery_top(rng):
    im = bricks(rng)
    for y in range(5, 11):
        for x in range(5, 11):
            edge = x in (5, 10) or y in (5, 10)
            put(im, x, y, pick(rng, SOOT, 0.7 if edge else 0.2, 0.2))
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
        put(im, x, 15, pick(rng, MORTAR, 0.3))
    return im


SPRITES = {
    "item/flint_pickaxe": pickaxe, "item/flint_axe": axe, "item/flint_shovel": shovel,
    "item/flint_hoe": hoe, "item/flint_sword": sword,
    "block/work_stump_top": stump_top, "block/work_stump_side": stump_side,
    "block/smouldering_log_pile": smouldering, "block/charcoal_pile": charcoal_pile,
    "block/bloomery_side": bricks, "block/bloomery_top": bloomery_top,
    "block/bloomery_front": lambda r: bloomery_front(r, False),
    "block/bloomery_front_on": lambda r: bloomery_front(r, True),
}


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--out-root", type=Path, default=OUT)
    a = ap.parse_args()
    for i, (name, fn) in enumerate(SPRITES.items()):
        im = fn(random.Random(3000 + i))
        path = a.out_root / f"{name}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        im.save(path, optimize=True)
        colours = {p[:3] for p in im.getdata() if p[3]}
        print(f"{name:30} colours={len(colours)}")


if __name__ == "__main__":
    main()
