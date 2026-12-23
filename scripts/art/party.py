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

# the laser projector's front: a dark plate with a lens, and in the middle of it the light, which the game colours
STEEL = [(66, 68, 74), (104, 108, 114), (142, 146, 152), (178, 182, 188), (212, 216, 220)]
front, lens = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        rim, far = min(x, y, 15 - x, 15 - y), ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        colour = STEEL[3 if min(x, y) == 0 else 1 if max(x, y) == 15 or rim == 2 else 2] if rim < 3 else (30, 32, 38) if (x + y) % 3 else (40, 42, 50)
        if far < 4.6:
            colour = STEEL[3 if x + y < 14 else 1]
        if far < 3.6:
            colour = (18, 18, 24)
            light = 255 if far < 1.2 else 214 if x + y < 15 else 168
            if far < 2.6:
                lens.putpixel((x, y), (light, light, light, 255))
        front.putpixel((x, y), (*colour, 255))
save(front, "block/laser_projector")
save(lens, "block/laser_projector_lens")

# a bit of paper in white, and a handful of them as the item
paper = Image.new("RGBA", (4, 4))
for y in range(4):
    for x in range(4):
        if (x, y) not in ((0, 0), (3, 3)):
            light = 255 if x + y < 4 else 214
            paper.putpixel((x, y), (light, light, light, 255))
save(paper, "particle/confetti")
COLOURS = {"r": (222, 58, 52), "y": (242, 200, 56), "g": (88, 188, 66), "b": (62, 134, 226), "p": (220, 92, 190), "o": (240, 132, 52), "w": (240, 240, 236)}
HANDFUL = """
................
....r.....b.....
....rr...bb..y..
..g.....y....yy.
..gg..p.yy......
......pp...r....
...b.......rr.g.
...bb.oo.w...gg.
.y.....o.ww.....
.yy.r.....bb.p..
....rr.gg..b.pp.
..p.....g.y.....
..pp.ww..yy.rr..
......w.oo...r..
....bb...o......
................"""
handful = Image.new("RGBA", (16, 16))
for y, row in enumerate(HANDFUL.split()):
    for x, c in enumerate(row):
        if c != ".":
            shade = 0.8 if x and row[x - 1] == c else 1
            handful.putpixel((x, y), tuple(int(v * shade) for v in COLOURS[c]) + (255,))
save(handful, "item/confetti")
