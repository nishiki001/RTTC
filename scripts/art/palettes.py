#!/usr/bin/env python3
"""Palettes that recolour Minecraft's own textures while the game loads them (see data/ModSpriteSourceProvider).

`grey` is the key: every grey from 0 to 255. The others say what each grey becomes; colours that aren't grey (a tool's
stick) stay as they are. So flint tools keep the original pixels, and no Mojang file is shipped.

Writes src/main/resources/assets/rttc/textures/palette/*.png. Usage: scripts/art/palettes.py
"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/palette"

PALETTES = {
    "grey": lambda v: (v, v, v),
    "flint": lambda v: (v * 0.52, v * 0.52, v * 0.57),  # darker stone, slightly blue like the flint item
    "steel": lambda v: (v * 0.62, v * 0.69, v * 0.78),  # darker and bluer than iron
}

OUT.mkdir(parents=True, exist_ok=True)
for name, fn in PALETTES.items():
    im = Image.new("RGBA", (16, 16))
    for v in range(256):
        im.putpixel((v % 16, v // 16), (*(min(255, round(c)) for c in fn(v)), 255))
    im.save(OUT / f"{name}.png", optimize=True)
