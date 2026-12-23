#!/usr/bin/env python3
"""The engineer's clothes: the toolsmith's, with everything brown in blue. Usage: scripts/art/engineer.py <minecraft_resources.jar>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/entity"
OVERALL = [(20, 30, 58), (36, 54, 98), (56, 82, 138), (92, 122, 178)]
game = zipfile.ZipFile(sys.argv[1])
for villager in ("villager", "zombie_villager"):
    im = Image.open(io.BytesIO(game.read(f"assets/minecraft/textures/entity/{villager}/profession/toolsmith.png"))).convert("RGBA")
    for x in range(im.width):
        for y in range(im.height):
            r, g, b, a = im.getpixel((x, y))
            if a and r >= b:
                im.putpixel((x, y), (*shade(OVERALL, (r + g + b) / 3 / 150), a))
    (OUT / villager / "profession").mkdir(parents=True, exist_ok=True)
    im.save(OUT / villager / "profession/engineer.png", optimize=True)
