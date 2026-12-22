#!/usr/bin/env python3
"""Palettes that recolour Minecraft's own textures while the game loads them (see data/ModSpriteSourceProvider).

`grey` is the key: every grey from 0 to 255. The others say what each grey becomes; colours that aren't grey (a tool's
stick) stay as they are. So flint tools and the lime-ready grass keep the original pixels, and no Mojang file is shipped.

Writes src/main/resources/assets/rttc/textures/palette/*.png. Usage: scripts/art/palettes.py
"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/palette"

# Vanilla grass is too dark (mean 147) to reach the lime we calibrated against Alpha; the tints assume a mean of 204.
GRASS_GAIN = 204 / 147.4
PALETTES = {
    "grey": lambda v: (v, v, v),
    "flint": lambda v: (v * 0.52, v * 0.52, v * 0.57),  # darker stone, slightly blue like the flint item
    "bright": lambda v: (v * GRASS_GAIN,) * 3,
}

OUT.mkdir(parents=True, exist_ok=True)
for name, fn in PALETTES.items():
    im = Image.new("RGBA", (16, 16))
    for v in range(256):
        im.putpixel((v % 16, v // 16), (*(min(255, round(c)) for c in fn(v)), 255))
    im.save(OUT / f"{name}.png", optimize=True)
