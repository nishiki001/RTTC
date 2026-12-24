#!/usr/bin/env python3
"""The chain lift rail: a rail with a chain in its middle, which runs north, or south for slopes that climb that way. Usage: scripts/art/chain_lift.py <programmer_art.zip>"""
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import IRON, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
base = Image.open(zipfile.ZipFile(sys.argv[1]).open("assets/minecraft/textures/block/rail.png")).convert("RGBA")
# a link seen from above, and the next one seen from its side; one in four has a hook
LINKS = [".xx.", "x..x", "x..x", ".xx."]


def frame(shift):
    im = base.copy()
    for y in range(16):
        along = (y + shift) % 16
        for x, c in enumerate(LINKS[along % 4], 6):
            hook = along in (1, 2)
            if c == "x" or hook:
                level = 0.95 if hook and x in (7, 8) else 0.75 if along % 4 in (0, 1) else 0.3
                im.putpixel((x, y), (*shade(IRON, level), 255))
            else:
                im.putpixel((x, y), (*shade(IRON, 0), 255))
    return im


frame(0).save(OUT / "chain_lift_rail.png", optimize=True)
for name, step in (("slow", 1), ("medium", 2), ("fast", 4)):
    for suffix, way in (("", 1), ("_back", -1)):
        frames = 16 // step
        strip = Image.new("RGBA", (16, 16 * frames))
        for i in range(frames):
            strip.paste(frame(way * i * step), (0, 16 * i))
        path = OUT / f"chain_lift_rail_{name}{suffix}.png"
        strip.save(path, optimize=True)
        Path(f"{path}.mcmeta").write_text(json.dumps({"animation": {"frametime": 1}}) + "\n")
