#!/usr/bin/env python3
"""Track and feeder of the maglev line. Usage: scripts/art/maglev.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
GLOW = [(20, 70, 110), (40, 160, 220), (190, 245, 255)]


def steel(light):
    return (*shade(STEEL, light), 255)


rail = Image.new("RGBA", (16, 16))
for y in range(16):
    for x, light in ((1, 0.25), (2, 0.8), (3, 0.6), (4, 0.2), (11, 0.2), (12, 0.8), (13, 0.6), (14, 0.25)):
        rail.putpixel((x, y), steel(light))
    for x in range(5, 11):
        if y % 4 < 2:
            rail.putpixel((x, y), steel(0.45 if y % 4 == 0 else 0.25))
    for x, tone in ((7, 1), (8, 1)):
        rail.putpixel((x, y), (*GLOW[2 if y % 4 == 0 else tone], 255))
rail.save(OUT / "maglev_rail.png", optimize=True)

side = Image.open(OUT / "machine_casing.png").convert("RGBA")
for y in range(4, 12):  # a coil behind a window
    for x in range(3, 13):
        edge = x in (3, 12) or y in (4, 11)
        side.putpixel((x, y), steel(0.1) if edge else (*GLOW[(1, 2, 1, 0)[(x + y) % 4]], 255))
side.save(OUT / "maglev_feeder.png", optimize=True)
top = Image.open(OUT / "machine_casing.png").convert("RGBA")
for y in range(3, 13):
    for x in range(3, 13):
        ring = max(abs(x - 7.5), abs(y - 7.5))
        top.putpixel((x, y), steel(0.1) if ring > 4 else (*GLOW[1 if ring > 3 else 0 if ring > 2 else 1 if ring > 1 else 2], 255))
top.save(OUT / "maglev_feeder_top.png", optimize=True)
