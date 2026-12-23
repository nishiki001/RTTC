#!/usr/bin/env python3
"""The logic plate's tops, one for each mode, off and on: a stone plate with redstone lines from its inputs over a sign to the front (up). Usage: scripts/art/logic.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import GOLD, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
STONE = [(120, 120, 120), (150, 150, 150), (172, 172, 172)]
SIGNS = {
    "and": ("LR", ["#####", "#...#", "#...#", ".#.#.", "..#.."][::-1]),
    "or": ("LRB", ["..#..", ".#.#.", ".#.#.", "#.#.#", "##.##"]),
    "xor": ("LR", ["#...#", ".#.#.", "..#..", ".#.#.", "#...#"]),
    "nor": ("LRB", [".###.", "#...#", "#####", "#...#", ".###."]),
    "latch": ("LR", [".###.", ".#.#.", "#####", "#####", "#####"]),
    "toggle": ("B", ["..##.", "..#..", ".###.", "..#..", ".##.."]),
    "pulse": ("B", ["..#..", ".###.", ".#.#.", ".#.#.", "##.##"]),
    "clock": ("B", [".###.", "#.#.#", "#.###", "#...#", ".###."]),
}

for name, (inputs, sign) in SIGNS.items():
    for on in (False, True):
        noise = random.Random("logic")
        line = (255, 60, 30) if on else (110, 10, 6)
        im = Image.new("RGBA", (16, 16))
        for y in range(16):
            for x in range(16):
                rim = min(x, y, 15 - x, 15 - y)
                im.putpixel((x, y), (*shade(STONE, (0.25 if rim == 0 else 0.7) + noise.uniform(-0.2, 0.2)), 255))
        lines = [(x, y) for x in (7, 8) for y in range(0, 4)]
        lines += [(x, y) for x in range(0, 4) for y in (7, 8)] if "L" in inputs else []
        lines += [(x, y) for x in range(12, 16) for y in (7, 8)] if "R" in inputs else []
        lines += [(x, y) for x in (7, 8) for y in range(12, 16)] if "B" in inputs else []
        for at in lines:
            im.putpixel(at, (*line, 255))
        for x in (6, 9):  # an arrow head, so that the front can be told
            im.putpixel((x, 1), (*line, 255))
        for y in range(4, 12):
            for x in range(4, 12):
                im.putpixel((x, y), (*((30, 30, 34) if min(x - 4, y - 4, 11 - x, 11 - y) else (62, 62, 68)), 255))
        for y, row in enumerate(sign):
            for x, c in enumerate(row):
                if c == "#":
                    im.putpixel((5 + x, 5 + y), (*(shade(GOLD, 0.95) if on else shade(GOLD, 0.45)), 255))
        im.save(OUT / f"logic_plate_{name}{'_on' if on else ''}.png", optimize=True)

# the insulation of redstone cables, white because the game colours it: a coarse weave
noise = random.Random("cable")
im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        grey = round((255 if (x // 2 + y // 2) % 2 else 222) - noise.uniform(0, 16))
        im.putpixel((x, y), (grey, grey, grey, 255))
im.save(OUT / "redstone_cable.png", optimize=True)
