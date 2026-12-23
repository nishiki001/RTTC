"""Garlands and other things for a party."""
import json
import random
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

# the arcade machine: a dark blue cabinet with a stripe
noise = random.Random(11)
BLUE = [(26, 28, 66), (32, 36, 84), (40, 46, 102)]


def cabinet():
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), (*noise.choice(BLUE), 255))
    return im


side = cabinet()
for y in range(16):
    for colour, x in (((226, 70, 140), 5), ((240, 190, 60), 7), ((70, 200, 220), 9)):
        side.putpixel(((x + y // 2) % 16, y), (*colour, 255))
save(side, "block/arcade_side")
front = cabinet()
for y in range(5, 14):
    for x in range(4, 12):
        rim = x in (4, 11) or y in (5, 13)
        front.putpixel((x, y), (*(STEEL[1] if rim else (24, 24, 30)), 255))
for x in (6, 9):
    front.putpixel((x, 7), (240, 190, 60, 255))
    front.putpixel((x, 8), (240, 190, 60, 255))
    front.putpixel((x, 10), (*STEEL[3], 255))
save(front, "block/arcade_front")
deck = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        deck.putpixel((x, y), (*((34, 34, 42) if noise.random() < 0.7 else (44, 44, 54)), 255))
for x, colour in ((9, (240, 190, 60)), (11, (88, 200, 90)), (13, (70, 160, 230))):
    deck.putpixel((x, 1), (*colour, 255))
save(deck, "block/arcade_deck")
sign = Image.new("RGBA", (16, 16), (150, 24, 60, 255))
for x in range(16):
    sign.putpixel((x, 0), (244, 200, 70, 255))
    sign.putpixel((x, 3), (244, 200, 70, 255))
    if x % 3 == 1:
        sign.putpixel((x, 1), (255, 244, 200, 255))
        sign.putpixel((x, 2), (250, 150, 180, 255))
save(sign, "block/arcade_sign")
# on the screen a buggy jumps over a rock, 8 pictures
FRAMES = 8
screen = Image.new("RGBA", (16, 16 * FRAMES))
for frame in range(FRAMES):
    top, up = 16 * frame, (0, 0, 2, 4, 5, 4, 2, 0)[frame]
    for y in range(16):
        for x in range(16):
            rim = min(x, y, 15 - x, 15 - y) == 0
            screen.putpixel((x, top + y), (*((20, 20, 26) if rim else (180, 180, 188) if y >= 12 else (14, 14, 34)), 255))
    for x, y in ((3, 3), (8, 2), (12, 5), (6, 6)):
        screen.putpixel((x, top + y), (220, 220, 240, 255))
    rock = 13 - frame * 2
    for x in (rock, rock + 1):
        if 1 <= x <= 14:
            screen.putpixel((x, top + 11), (110, 110, 120, 255))
    for x in range(3, 7):
        screen.putpixel((x, top + 10 - up), (232, 200, 70, 255))
    screen.putpixel((5, top + 9 - up), (100, 210, 230, 255))
    for x in (3, 6):
        screen.putpixel((x, top + 11 - up), (230, 70, 70, 255))
save(screen, "block/arcade_screen")
(OUT / "block/arcade_screen.png.mcmeta").write_text(json.dumps({"animation": {"frametime": 4}}) + "\n")
item = Image.new("RGBA", (16, 16))
for y in range(1, 16):
    for x in range(4, 12):
        colour = BLUE[(x + y) % 3] if x < 11 else BLUE[0]
        if y in (1, 2):
            colour = (244, 200, 70) if (x + y) % 2 else (190, 40, 80)
        elif 3 <= y <= 7 and 5 <= x <= 10:
            colour = (180, 180, 188) if y == 7 else (232, 200, 70) if (x, y) in ((6, 6), (7, 6)) else (14, 14, 34)
        elif y == 11 and 6 <= x <= 9:
            colour = (240, 190, 60)
        item.putpixel((x, y), (*colour, 255))
for x in range(3, 12):
    item.putpixel((x, 8), (*STEEL[1], 255))
    item.putpixel((x, 9), (34, 34, 42, 255))
item.putpixel((5, 8), (226, 60, 50, 255))
save(item, "item/arcade_machine")

# the trampoline: a black mat of woven bands, and springs along its rim that the game colours
rng = random.Random(8)
mat, pad = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        dark = (24, 26, 32) if (x // 2 + y // 2) % 2 else (38, 40, 48)
        mat.putpixel((x, y), (*(c + rng.randrange(6) for c in dark), 255))
        light = 178 if x % 8 == 0 else 252 if x % 8 == 1 else 222 + rng.randrange(18)
        pad.putpixel((x, y), (light, light, light, 255))
save(mat, "block/trampoline_mat")
save(pad, "block/trampoline_pad")

# the dart board: rings as DartBoardBlockEntity counts them, in a black frame
rng = random.Random(3)
RINGS = [(1.2, (206, 40, 34)), (2.5, (44, 132, 52)), (4, (226, 208, 164)), (5.5, (44, 132, 52)), (7, (206, 40, 34))]
board, side = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        colour = next((c for r, c in RINGS if far <= r), (30, 28, 30))
        light = rng.randrange(-8, 9)
        board.putpixel((x, y), (*(max(0, min(255, c + light)) for c in colour), 255))
        side.putpixel((x, y), (*(c + rng.randrange(10) for c in (34, 32, 34)), 255))
save(board, "block/dart_board")
save(side, "block/dart_board_side")

# a dart, as an item and, laid out as vanilla's arrow is, in the air: feathers, shaft, tip
dart, flying = Image.new("RGBA", (16, 16)), Image.new("RGBA", (32, 32))
for i in range(11):
    x, y = 3 + i, 12 - i
    dart.putpixel((x, y), (*((206, 206, 214) if i > 8 else (120, 120, 130) if i > 5 else (96, 66, 34)), 255))
    if i < 4:
        for dx, dy, colour in ((-1, 0, (206, 40, 34)), (0, 1, (150, 24, 22)), (-1, 1, (206, 40, 34) if i else (150, 24, 22))):
            dart.putpixel((x + dx, y + dy), (*colour, 255))
    elif 5 < i < 9:
        dart.putpixel((x, y + 1), (74, 74, 84, 255))
for x in range(4, 16):
    flying.putpixel((x, 2), (*((206, 206, 214) if x > 13 else (120, 120, 130) if x > 9 else (96, 66, 34)), 255))
    if 9 < x < 14:
        flying.putpixel((x, 3), (74, 74, 84, 255))
for x in range(4, 8):
    for y in (0, 1, 3, 4):
        flying.putpixel((x, y), (*((206, 40, 34) if y in (1, 3) or x > 4 else (150, 24, 22)), 255))
for i in range(5):
    flying.putpixel((i, 5 + i), (206, 40, 34, 255))
    flying.putpixel((i, 9 - i), (206, 40, 34, 255))
save(dart, "item/dart")
save(flying, "entity/dart")

# the bowling ball: dark blue with swirls
ball = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        swirl = (x * 2 + y * 3 + (x * y) // 5) % 11
        ball.putpixel((x, y), (*((74, 96, 196) if swirl == 0 else (44, 58, 140) if swirl < 4 else (28, 36, 96)), 255))
save(ball, "block/bowling_ball")

# a balloon, painted by the game: its skin with a light spot, and as an item full and empty
rng = random.Random(4)
skin, full, string, empty = (Image.new("RGBA", (16, 16)) for _ in range(4))
for y in range(16):
    for x in range(16):
        g = 226 - y * 3 + rng.randrange(8)
        skin.putpixel((x, y), (*([255] * 3 if x in (4, 5) and y in (5, 6, 7) else [g] * 3), 255))
        far = ((x - 7.5) ** 2 + ((y - 5.5) * 0.9) ** 2) ** 0.5
        if far < 5.2:
            g = 255 if (x, y) in ((5, 2), (5, 3), (4, 3), (4, 4)) else 232 if x + y < 12 else 190 if x + y < 17 else 160
            full.putpixel((x, y), (g, g, g, 255))
full.putpixel((7, 11), (170, 170, 170, 255))
full.putpixel((8, 11), (150, 150, 150, 255))
for x, y in ((7, 12), (8, 13), (8, 14), (7, 15)):
    string.putpixel((x, y), (222, 216, 200, 255))
for y, row in enumerate(("..rrr..", ".rRRrr.", ".rRrrd.", ".rrrrd.", "..rrd..", "...d...", "..rdr..", "...s...", "..s....", "..ss...", "....s.."), 3):
    for x, c in enumerate(row, 4):
        if c != ".":
            empty.putpixel((x, y), (*{"r": (196, 48, 40), "R": (238, 120, 104), "d": (134, 28, 24), "s": (222, 216, 200)}[c], 255))
save(skin, "block/balloon")
save(full, "item/balloon")
save(string, "item/balloon_string")
save(empty, "item/empty_balloon")
