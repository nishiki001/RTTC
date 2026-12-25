"""The wheel of the Escapement; turning, it has two pictures. Usage: scripts/art/escapement.py"""
import json
import math
from pathlib import Path

from PIL import Image

from ramps import BRONZE, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"


def wheel(turn):
    image = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7.5, y - 7.5
            far, angle = math.hypot(dx, dy), (math.atan2(dy, dx) / math.tau * 12 + turn) % 1
            tooth = far < 6.3 if angle < 0.5 else far < 5
            spoke = min(abs(dx), abs(dy)) < 1 if turn == 0 else abs(abs(dx) - abs(dy)) < 1.2
            colour = shade(BRONZE, 0.85 if x + y < 14 else 0.55) if tooth and (far > 3.6 or spoke or far < 2) else (34, 24, 16)
            image.putpixel((x, y), colour)
    return image


wheel(0).save(OUT / "escapement_wheel.png", optimize=True)
strip = Image.new("RGB", (16, 32))
strip.paste(wheel(0), (0, 0))
strip.paste(wheel(0.5), (0, 16))
strip.save(OUT / "escapement_wheel_on.png", optimize=True)
(OUT / "escapement_wheel_on.png.mcmeta").write_text(json.dumps({"animation": {"frametime": 10}}) + "\n")
