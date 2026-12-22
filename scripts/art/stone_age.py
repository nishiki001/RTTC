#!/usr/bin/env python3
"""Original sprites for RTTC's stone age (M3), in the spirit of docs/art-bible.md.

Programmer-Art era feel: flat per-pixel noise, small palettes, light from the top-left, no dark outlines.
Deterministic (fixed seeds).

Writes into src/main/resources/assets/rttc/textures/. Usage: scripts/art/stone_age.py [--out-root DIR]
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
STICK = [(0x28, 0x1E, 0x0B), (0x49, 0x36, 0x15), (0x68, 0x4E, 0x1E), (0x89, 0x67, 0x27)]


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


def fire_starter(rng):
    """A stick spun in a notch: Gemini's sprite (docs/art-bible.md) in the browns of vanilla's stick."""
    im = Image.open(ROOT / "scripts/art/gemini/fire_starter.png").convert("RGBA")
    for y in range(N):
        for x in range(N):
            r, g, b, a = im.getpixel((x, y))
            if a and r < 220:  # the ember keeps its colours
                put(im, x, y, STICK[min(3, max(0, (r - 25) * 4 // 145))])
    return im


# name -> (seed, painter)
SPRITES = {
    "block/smouldering_log_pile": (3007, smouldering), "block/charcoal_pile": (3008, charcoal_pile),
    "item/fire_starter": (3013, fire_starter),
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
