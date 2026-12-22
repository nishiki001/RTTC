#!/usr/bin/env python3
"""Original 16x16 block sprites for RTTC's stone age (M3), in the spirit of docs/art-bible.md.

Programmer-Art era feel: flat per-pixel noise, small palettes, light from the top-left, no dark outlines.
Nothing is copied from Mojang; shapes are drawn here from simple geometry. Deterministic (fixed seeds).

Writes into src/main/resources/assets/rttc/textures/block/. Usage: scripts/art/stone_age.py [--out-root DIR]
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


# name -> (seed, painter)
SPRITES = {
    "block/smouldering_log_pile": (3007, smouldering), "block/charcoal_pile": (3008, charcoal_pile),
    "block/bloomery_side": (3009, bricks), "block/bloomery_top": (3010, bloomery_top),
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
