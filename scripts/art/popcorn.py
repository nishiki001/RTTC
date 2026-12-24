"""Maize, as a plant and an item, and popcorn, as a bag and as a heap."""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures"
GREEN = [(20, 62, 10), (38, 98, 18), (62, 134, 30), (96, 168, 50)]
COLOURS = {"y": (246, 206, 60), "Y": (214, 162, 32), "o": (160, 112, 20), "g": GREEN[2], "G": GREEN[1], "l": GREEN[3], "w": (252, 248, 224), "W": (232, 214, 156), "s": (204, 172, 100),
           "r": (200, 40, 36), "R": (146, 26, 26), "p": (236, 236, 236), "P": (196, 196, 196)}
MAIZE = """
...........yy...
..........yYyy..
.........yyYyYy.
........yYyyYyY.
.......yyYyyYyo.
......yYyyYyyo..
..l..yyYyyYyo...
..gl.yYyyYyo.l..
..Ggl.yyYyoggl..
...GglyYyogGl...
...GgglyogGl....
....GgglgGl.....
...lgGgGGl......
..lgG.GG........
..gG............"""
BAG = """
.....ww.wW......
...wWwwWwwwW....
..wwswWwwswwW...
..WwwwwswwWww...
.wwWwswwwWwwsW..
.WswwwWwswwwww..
..rppRrpprrpP...
..rppRrpprrpP...
..rppRrpprrpP...
...rpRrpprpP....
...rpRrpprpP....
...rpRrpprpP....
...rpRrpprpP....
...RPRRPPRPP...."""


def rows(text, top):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(text.strip("\n").split("\n"), top):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


def plant(stage):
    im, noise = Image.new("RGBA", (16, 16)), random.Random(9)
    height = (4, 8, 13, 15)[stage]
    for x in (3, 8, 13):
        top = 16 - height + (x == 3) + 2 * (x == 13)
        for y in range(top, 16):
            im.putpixel((x, y), (*noise.choice(GREEN[1:3]), 255))
        for i, y in enumerate(range(top + 1, 15, 3)):  # long leaves that hang over
            side = 1 if (i + x) % 2 else -1
            for d, dy in ((1, 0), (2, -1), (3, 0)):
                if 0 <= x + side * d < 16 and 0 <= y + dy < 16:
                    im.putpixel((x + side * d, y + dy), (*GREEN[3 if d == 2 else 2], 255))
        if stage >= 2:
            im.putpixel((x, max(0, top - 1)), (*COLOURS["s"], 255))
        if stage == 3:
            for y in range(6, 11):
                for dx in (0, 1):
                    im.putpixel((x - 1 + dx, y), (*COLOURS["yY"[(y + dx) % 2]], 255))
            im.putpixel((x - 1, 11), (*GREEN[3], 255))
    return im


def heap():
    im, noise = Image.new("RGBA", (16, 16), (*COLOURS["W"], 255)), random.Random(4)
    for _ in range(46):
        x, y = noise.randrange(16), noise.randrange(16)
        for dx, dy, c in ((0, 0, "w"), (1, 0, "w"), (0, 1, "w"), (1, 1, "s")):
            im.putpixel(((x + dx) % 16, (y + dy) % 16), (*COLOURS[c], 255))
    return im


for stage in range(4):
    plant(stage).save(OUT / f"block/maize_stage{stage}.png", optimize=True)
heap().save(OUT / "block/popcorn.png", optimize=True)
rows(MAIZE, 0).save(OUT / "item/maize.png", optimize=True)
rows(BAG, 1).save(OUT / "item/popcorn.png", optimize=True)
