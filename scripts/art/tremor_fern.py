"""The tremor fern: fronds that hang open, and the same ones folded up. Usage: scripts/art/tremor_fern.py"""
from pathlib import Path

from PIL import Image

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
STEM, DARK, LEAF, PALE, TIP = (40, 58, 24), (28, 84, 52), (44, 124, 74), (86, 172, 104), (222, 92, 150)


def fern(name, fronds):
    """Each frond bends from the root to its tip, by way of a third point."""
    image = Image.new("RGBA", (16, 16))

    def dot(x, y, colour):
        if 0 <= x < 16 and 0 <= y < 16:
            image.putpixel((x, y), (*colour, 255))

    for (bx, by), (tx, ty), leaf in fronds:
        steps, before = 24, None
        for i in range(steps + 1):
            t = i / steps
            x = round((1 - t) ** 2 * 7.5 + 2 * t * (1 - t) * bx + t * t * tx)
            y = round((1 - t) ** 2 * 15 + 2 * t * (1 - t) * by + t * t * ty)
            if (x, y) == before:
                continue
            before = (x, y)
            if leaf and t > 0.2 and (x + y) % 2 == 0:  # leaflets on both sides
                dot(x, y + 1, DARK)
                dot(x, y - 1, PALE)
            dot(x, y, STEM if t < 0.25 else LEAF if t < 0.9 else TIP)
        dot(tx, ty, TIP)
    image.save(BLOCKS / f"{name}.png", optimize=True)


fern("tremor_fern", [((7, 6), (8, 1), True), ((3, 4), (3, 3), True), ((12, 4), (13, 3), True), ((2, 7), (0, 9), True), ((13, 7), (15, 9), True)])
fern("tremor_fern_folded", [((7, 10), (8, 5), False), ((5, 11), (6, 6), False), ((9, 11), (10, 6), False), ((4, 12), (5, 9), True), ((11, 12), (11, 9), True)])
