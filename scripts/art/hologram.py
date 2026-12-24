#!/usr/bin/env python3
"""The top of the hologram table, dark and shining: our machine casing with a lens in it. Usage: scripts/art/hologram.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
DARK = {"rim": (24, 28, 34), "glass": (38, 58, 70), "line": (54, 92, 108), "middle": (84, 132, 148)}
LIGHT = {"rim": (24, 60, 74), "glass": (58, 168, 196), "line": (120, 226, 244), "middle": (232, 254, 255)}
for name, colours in (("hologram_table_top", DARK), ("hologram_table_top_on", LIGHT)):
    im = Image.open(OUT / "machine_casing.png").convert("RGBA")
    for y in range(3, 13):
        for x in range(3, 13):
            away = max(abs(x - 7.5), abs(y - 7.5))
            part = "rim" if away > 4 else "middle" if away < 1 else "line" if away == 2.5 else "glass"
            im.putpixel((x, y), (*colours[part], 255))
    im.save(OUT / f"{name}.png", optimize=True)
