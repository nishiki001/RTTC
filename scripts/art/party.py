"""Garlands and other things for a party."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"


def save(im, name):
    path = OUT / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path, optimize=True)


# white, the game colours it: a pennant with a seam at the top and weave in it
flag = Image.new("RGBA", (16, 16))
for y in range(10):
    half = 5 - y // 2
    for x in range(8 - half, 8 + half):
        light = 200 if y == 0 else 236 if (x + y) % 2 else 255
        if x == 8 + half - 1:
            light = 205
        flag.putpixel((x, y), (light, light, light, 255))
save(flag, "block/garland_flag")

# the items: a string in a bow, and on it four lights or flags, each a layer of its own
STRING = [(0, 3), (1, 5), (2, 6), (3, 7), (4, 8), (5, 8), (6, 9), (7, 9), (8, 9), (9, 9), (10, 8), (11, 8), (12, 7), (13, 6), (14, 5), (15, 3)]
HANGS = [(1, 5), (5, 8), (9, 9), (13, 6)]
for name in ("string_lights", "bunting"):
    im = Image.new("RGBA", (16, 16))
    for x, y in STRING:
        im.putpixel((x, y), (52, 58, 50, 255) if name == "string_lights" else (170, 160, 140, 255))
        if name == "bunting":
            im.putpixel((x, y - 1), (120, 110, 92, 255))
    save(im, f"item/{name}")
    for number, (x, y) in enumerate(HANGS, 1):
        im = Image.new("RGBA", (16, 16))
        if name == "string_lights":
            for dx, dy, light in ((0, 1, 190), (1, 1, 160), (0, 2, 255), (1, 2, 215), (0, 3, 225), (1, 3, 170)):
                im.putpixel((x + dx, y + dy), (light, light, light, 255))
        else:
            for dx, dy, light in ((-1, 1, 255), (0, 1, 240), (1, 1, 215), (2, 1, 185), (0, 2, 245), (1, 2, 205), (0, 3, 230), (1, 3, 185), (0, 4, 190)):
                im.putpixel((x + dx, y + dy), (light, light, light, 255))
        save(im, f"item/{name}_{number}")
