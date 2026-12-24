#!/usr/bin/env python3
"""What star crystals are for: light bridge, air curtain and tractor beam. Usage: scripts/art/light.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import STEEL, TITANIUM, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
GREEN = [(24, 84, 20), (62, 156, 40), (150, 224, 80), (238, 255, 184)]
DARK = (34, 40, 38)
noise = random.Random(17)


def save(name, pixel, height=16):
    im = Image.new("RGBA", (16, height))
    for x in range(16):
        for y in range(height):
            c = pixel(x, y)
            if c:
                im.putpixel((x, y), c if len(c) == 4 else (*c, 255))
    im.save(OUT / f"{name}.png", optimize=True)


def casing(x, y):
    rim = min(x, y, 15 - x, 15 - y)
    if rim == 0:
        return shade(TITANIUM, 0.95 if y == 0 or x == 0 else 0.1)
    return shade(TITANIUM, 0.2 if x in (2, 13) and y in (2, 13) else 0.64 + noise.uniform(-0.04, 0.04))


def lens(slit, on):
    """A window in the casing: a slit for the bridge, a square for the curtain."""
    def pixel(x, y):
        inside = (2 < x < 13 and 10 < y < 14) if slit else (3 < x < 12 and 3 < y < 12)
        edge = (1 < x < 14 and 9 < y < 15) if slit else (2 < x < 13 and 2 < y < 13)
        if inside:
            return shade(GREEN, 0.95 if y in (12, 7, 8) and 4 < x < 11 else 0.7) if on else shade(GREEN, 0.12 if (x + y) % 5 else 0.3)
        return DARK if edge else casing(x, y)
    return pixel


def side(x, y):
    if 6 < y < 10 and 0 < x < 15:
        return shade(GREEN, 0.35 if y == 8 else 0.12)
    return casing(x, y)


for name, slit in (("light_bridge", True), ("air_curtain", False)):
    save(f"block/{name}", lens(slit, False))
    save(f"block/{name}_on", lens(slit, True))
save("block/light_emitter_side", side)


def bridge(x, y):
    """Bright rims along the way, and bars across it."""
    if x in (0, 15):
        return (*shade(GREEN, 0.95), 230)
    if x in (1, 14) or y % 8 == 0:
        return (*shade(GREEN, 0.75), 190)
    return (*shade(GREEN, 0.55), 120)


FRAMES = 8


def curtain(x, y):
    """Streaks that run down, some faster than others."""
    frame, y = divmod(y, 16)
    speed, start, long = ((1, 3, 6), (2, 9, 4), (1, 12, 5), (2, 1, 7))[x % 4]
    streak = (y - 2 * speed * frame - start - 5 * (x // 4)) % 16 < long
    return (*shade(GREEN, 0.8 if streak else 0.5), 90 if streak else 40)


save("block/light_bridge_light", bridge)
save("block/air_curtain_light", curtain, 16 * FRAMES)
(OUT / "block/air_curtain_light.png.mcmeta").write_text('{\n  "animation": {\n    "frametime": 3\n  }\n}\n')

PICTURE = """
..............gg
.dd..........glg
dmld........glg.
dmmldddd...glg..
.dmmmmmlddglgdd.
..dmGGmmldgdmld.
..dmGLGmmddmmmd.
...dmGGmmmmmmd..
....dmmmmmmmd...
.....ddmmdddd...
.....dmmd.......
....dmmd........
....dmld........
...dmmd.........
...dddd.........
................"""
PAINT = {"d": shade(STEEL, 0.1), "m": shade(TITANIUM, 0.5), "l": shade(TITANIUM, 0.9), "G": shade(GREEN, 0.5), "L": shade(GREEN, 1), "g": shade(GREEN, 0.55)}
rows = PICTURE.strip("\n").splitlines()
save("item/tractor_beam", lambda x, y: PAINT.get(rows[y][x] if not (rows[y][x] == "l" and x > 10 and y < 5) else "L"))
