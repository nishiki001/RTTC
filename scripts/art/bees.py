#!/usr/bin/env python3
"""Bees: wild nests, hives and their screen, frames, swarms, combs and what comes of them, the centrifuge, the smoker and the bee that flies around. Usage: scripts/art/bees.py"""
import random
from pathlib import Path

from PIL import Image, ImageDraw

from ramps import COPPER, GOLD, shade

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
PAPER = [(128, 104, 66), (164, 138, 94), (192, 168, 122), (214, 194, 152)]
MOSSY = [(58, 48, 26), (88, 72, 36), (112, 94, 48), (104, 118, 52)]
CLAY = [(158, 128, 82), (188, 158, 106), (210, 182, 130), (226, 202, 154)]
WOOD = [(150, 112, 50), (184, 142, 66), (206, 166, 86), (222, 188, 112)]
WAX = [(176, 128, 40), (222, 178, 74), (244, 214, 116), (252, 238, 170)]
# back, stripe and outline of a bee of each breed
BREEDS = {
    "meadow": ((244, 200, 48), (50, 36, 20)), "forest": ((150, 172, 60), (38, 44, 18)), "dune": ((236, 214, 160), (134, 84, 40)), "orchard": ((236, 110, 70), (70, 26, 18)),
    "golden": ((255, 236, 96), (196, 122, 20)), "dusk": ((128, 116, 190), (34, 28, 62)), "royal": ((255, 214, 64), (112, 32, 120)),
    "smoky": ((132, 128, 122), (30, 28, 28)), "rusty": ((206, 112, 60), (84, 40, 24)), "verdigris": ((92, 190, 150), (150, 78, 40)), "frost": ((236, 246, 255), (96, 150, 206)),
    "ember": ((255, 96, 40), (90, 8, 8)), "gilded": ((255, 226, 110), (250, 250, 240)), "crystal": ((130, 240, 236), (30, 120, 134)), "fallout": ((150, 240, 40), (30, 50, 14)),
    "void": ((60, 160, 130), (14, 10, 26)),
}


def new():
    return Image.new("RGBA", (16, 16))


def banded(ramp, seed, wave):
    """Layers on top of each other."""
    im, noise = new(), random.Random(seed)
    for x in range(16):
        for y in range(16):
            row = (y + (wave[x % len(wave)] if wave else 0)) % 3
            im.putpixel((x, y), (*shade(ramp, (0.95, 0.65, 0.2)[row] + noise.uniform(-0.12, 0.12)), 255))
    return im


def boards(ramp=None):
    im, noise = new(), random.Random(5)
    for x in range(16):
        for y in range(16):
            level = 0.1 if y % 5 == 4 else 0.7
            im.putpixel((x, y), (*shade(ramp or WOOD, level + noise.uniform(-0.12, 0.12)), 255))
    return im


def bee(im, x, y, back, stripe):
    """5 × 4 pixels."""
    for dx, dy, c in ((1, 0, (226, 236, 244)), (2, 0, (196, 212, 226)), (0, 1, back), (1, 1, stripe), (2, 1, back), (3, 1, stripe), (4, 1, back),
                      (0, 2, back), (1, 2, stripe), (2, 2, back), (3, 2, stripe), (4, 2, stripe), (1, 3, stripe), (3, 3, stripe)):
        im.putpixel((x + dx, y + dy), (*c, 255))


def drawn(rows, colours):
    im = new()
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*colours[c], 255))
    return im


banded(PAPER, 1, (0, 0, 1, 1, 1, 0, 0, 2)).save(ASSETS / "block/wild_nest_meadow.png")
banded(MOSSY, 2, (0, 1, 1, 0, 2, 2, 0, 1)).save(ASSETS / "block/wild_nest_forest.png")
banded(CLAY, 4, None).save(ASSETS / "block/wild_nest_dune.png")
boards().save(ASSETS / "block/beehouse.png")
hole = new()
hole.paste((24, 16, 8, 255), (0, 0, 16, 16))
hole.save(ASSETS / "block/hive_hole.png")
for name, (back, stripe) in BREEDS.items():
    im = new()
    for x, y in ((1, 2), (9, 1), (5, 6), (10, 10), (1, 11)):
        bee(im, x, y, back, stripe)
    im.save(ASSETS / f"item/{name}_swarm.png")
one = Image.new("RGBA", (8, 8))
bee(one, 1, 2, *BREEDS["meadow"])
one.save(ASSETS / "particle/bee.png")
drawn(["................", "................", "................", "................", ".....aaaaaa.....", "....abbbbbca....", "...abcccccbca...", "..abcddddcccba..", "..abcccccccbba..", "..aabbbbbbbbaa..", "...aaaaaaaaaa...",
       "................", "................", "................", "................", "................"], dict(zip("abcd", WAX))).save(ASSETS / "item/beeswax.png")
GLASS = {"g": (120, 150, 160), "h": (214, 232, 238), "k": (120, 78, 36), "l": (168, 118, 62), "a": (214, 196, 150), "b": (244, 234, 202), "c": (255, 250, 232), "p": (150, 60, 160)}
drawn(["................", "................", ".....kllllk.....", ".....kkkkkk.....", "....g......g....", "...ghbbbbbbag...", "...gbccbbbbag...", "...gbcbbbbbag...", "...gbppppppag...", "...gbpcpcppag...", "...gbppppppag...",
       "...gabbbbbaag...", "...ggaaaaaagg...", "....gggggggg....", "................", "................"], GLASS).save(ASSETS / "item/royal_jelly.png")
SMOKER = {"a": COPPER[1], "b": COPPER[3], "c": COPPER[4], "d": COPPER[0], "l": (126, 72, 38), "m": (92, 50, 26), "s": (200, 200, 200), "t": (160, 160, 160)}
drawn(["..st............", ".s..s...........", "..aa............", "..abaa..........", "...abbaa........", "...abccba.......", "..abccbba..ll...", "..abcbbba.lmml..", "..abcbbbaalmml..", "..abcbbbaallml..", "..abcbbbaalmml..", "..abcbbba.lmml..",
       "..abbbbaa..ll...", "..ddddddd.......", "................", "................"], SMOKER).save(ASSETS / "item/bee_smoker.png")

# hives and frames
WHITE = [(176, 172, 156), (206, 202, 188), (226, 223, 210), (240, 238, 228)]
BRASS = [(92, 62, 18), (158, 114, 40), (214, 170, 78)]
FRAME = [(84, 56, 28), (124, 86, 44), (160, 116, 64), (192, 148, 90)]
boards(WHITE).save(ASSETS / "block/hive_white.png")


def cells(im, ramp, box, seed=1):
    """A comb: rows of cells that are shifted by half, some of them full."""
    noise, (x0, y0, x1, y1) = random.Random(seed), box
    full = {}
    for y in range(y0, y1):
        for x in range(x0, x1):
            row = (y - y0) // 3
            at = x - x0 + (row % 2) * 2
            wall = at % 4 == 3 or (y - y0) % 3 == 2
            cell = full.setdefault((row, at // 4), noise.random())
            im.putpixel((x, y), (*shade(ramp, 0.85 if wall else 0.1 if cell < 0.4 else 0.5), 255))


def frame(ramp, inside):
    im, noise = new(), random.Random(8)
    for y in range(2, 14):
        for x in range(1, 15):
            if y in (2, 3, 12, 13) or x in (2, 3, 12, 13):
                if y > 3 and x in (1, 14):
                    continue
                im.putpixel((x, y), (*shade(ramp, (0.9 if y in (2, 12) or x in (2, 12) else 0.45) + noise.uniform(-0.1, 0.1)), 255))
    inside(im)
    return im


def wires(im):
    for y in (6, 9):
        for x in range(4, 12):
            im.putpixel((x, y), (206, 206, 206, 255))


def wool(im):
    noise = random.Random(2)
    for y in range(4, 12):
        for x in range(4, 12):
            v = 214 + noise.randrange(-16, 28)
            im.putpixel((x, y), (v, v, min(255, v + 4), 255))


ROYAL = [(92, 28, 100), (132, 48, 142), (176, 84, 184), (220, 150, 226)]
frame(FRAME, wires).save(ASSETS / "item/wooden_frame.png")
frame(FRAME, lambda im: cells(im, WAX, (4, 4, 12, 12))).save(ASSETS / "item/waxed_frame.png")
frame(FRAME, wool).save(ASSETS / "item/insulated_frame.png")
frame(GOLD, lambda im: cells(im, ROYAL, (4, 4, 12, 12))).save(ASSETS / "item/royal_frame.png")
shelf = new()  # the ends of the frames in a dark box
for x in range(16):
    for y in range(16):
        shelf.putpixel((x, y), (*(shade(WAX, 0.35 + 0.4 * ((x + y) % 3 == 0)) if x % 3 == 1 else shade(FRAME, 0.7) if x % 3 == 0 else (28, 18, 10)), 255))
shelf.save(ASSETS / "block/hive_frames.png")

# combs
COMB = ["................", "......####......", "....########....", "...##########...", "..############..", "..#############.", ".##############.", ".##############.", ".##############.", ".#############..",
        "..############..", "..###########...", "...#########....", "....######......", "................", "................"]
COMBS = {
    "forest": [(66, 52, 16), (116, 98, 30), (156, 140, 48), (196, 184, 84)], "dune": [(134, 102, 58), (184, 150, 96), (216, 186, 132), (240, 220, 176)],
    "orchard": [(150, 56, 28), (212, 104, 52), (240, 152, 88), (252, 200, 144)], "golden": [(176, 104, 8), (236, 168, 24), (255, 216, 64), (255, 244, 160)],
    "dusk": [(52, 44, 96), (92, 80, 156), (240, 204, 96), (255, 240, 176)], "royal": ROYAL,
    "smoky": [(24, 22, 22), (50, 48, 46), (86, 82, 78), (134, 128, 120)], "rusty": [(84, 40, 24), (150, 78, 44), (206, 120, 72), (236, 176, 134)],
    "verdigris": [(30, 84, 66), (62, 142, 112), (196, 116, 70), (226, 158, 112)], "frost": [(96, 130, 176), (160, 196, 228), (214, 234, 248), (255, 255, 255)],
    "ember": [(84, 6, 6), (170, 20, 12), (236, 70, 24), (255, 170, 60)], "gilded": [(150, 90, 10), (222, 160, 30), (255, 224, 90), (255, 255, 210)],
    "crystal": [(24, 104, 116), (60, 176, 184), (130, 236, 232), (224, 255, 252)], "fallout": [(34, 60, 12), (74, 130, 20), (140, 216, 36), (214, 255, 110)],
    "void": [(10, 8, 22), (24, 52, 58), (36, 112, 96), (110, 214, 176)],
}
for name, ramp in COMBS.items():
    whole, im = new(), new()
    cells(whole, ramp, (0, 0, 16, 16), 3)
    for y, row in enumerate(COMB):
        for x, c in enumerate(row):
            if c == "#":
                edge = any(not (0 <= x + dx < 16) or COMB[y + dy][x + dx] != "#" for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                im.putpixel((x, y), (*shade(ramp, 0), 255) if edge else whole.getpixel((x, y)))
    im.save(ASSETS / f"item/{name}_comb.png")

# the front of the grand apiary: a landing board under three holes, and a thermometer
front = Image.open(ASSETS / "block/treated_planks.png").convert("RGBA")
draw = ImageDraw.Draw(front)
draw.rectangle((0, 0, 15, 15), outline=(*BRASS[0], 255))
draw.line((1, 1, 14, 1), fill=(*BRASS[2], 255))
draw.line((1, 14, 14, 14), fill=(*BRASS[1], 255))
for x in (2, 5, 8):
    draw.rectangle((x, 6, x + 1, 8), fill=(20, 12, 6, 255))
draw.line((2, 9, 9, 9), fill=(*WAX[2], 255))
draw.line((2, 10, 9, 10), fill=(*WAX[0], 255))
draw.rectangle((11, 3, 13, 12), fill=(*BRASS[0], 255))
draw.line((12, 4, 12, 7), fill=(226, 232, 236, 255))
draw.line((12, 8, 12, 11), fill=(208, 40, 28, 255))
bee(front, 3, 2, *BREEDS["meadow"])
front.save(ASSETS / "block/grand_apiary_front.png")

# what comes of them
HONEY = {"a": (150, 78, 8), "b": (224, 138, 20), "c": (250, 184, 48), "d": (255, 232, 150)}
DROP = ["................", ".......a........", "......aba.......", "......aba.......", ".....abcba......", ".....abcba......", "....abccbba.....", "...abdccbbba....", "...abdcccbba....", "...abdcccbba....", "...abccccbba....", "....abcccba.....",
        ".....aaaaa......", "................", "................", "................"]
drawn(DROP, HONEY).save(ASSETS / "item/honey.png")
GLUE = ["................", "................", ".....aaaa.......", "....abccbaa.....", "...abcddcbba....", "...abcdcccbba...", "..abccccccbba...", "..abccccbccba...", "..abbcccccbbaa..", "...abbccccbbba..", "...aabbbbbbbba..", "....aaabbbaaa...",
        "......aaaa......", "................", "................", "................"]
drawn(GLUE, {"a": (62, 34, 12), "b": (110, 64, 24), "c": (152, 98, 42), "d": (206, 160, 96)}).save(ASSETS / "item/bee_glue.png")
for name, ramp, seed in (("saltpetre", [(150, 150, 148), (196, 196, 192), (226, 226, 222), (252, 252, 250)], 1), ("pollen", [(190, 116, 16), (232, 168, 36), (250, 208, 76), (255, 238, 150)], 2)):
    im, noise = new(), random.Random(seed)
    for y in range(4, 13):  # a heap
        reach = (y - 3) * 0.75
        for x in range(16):
            if abs(x - 7.5) <= reach and (abs(x - 7.5) < reach - 0.8 or noise.random() < 0.6):
                im.putpixel((x, y), (*shade(ramp, 0.75 - (y - 4) * 0.05 + (0.15 if x < 7 else -0.15) + noise.uniform(-0.25, 0.25)), 255))
    im.save(ASSETS / f"item/{name}.png")

# the wooden tap of the centrifuge, in the corner
tap = new()
for y, row in enumerate(("kwwwwk", "wkkkkw", ".khhk.", "..hb..")):
    for x, c in enumerate(row):
        if c != ".":
            tap.putpixel((x, y), (*{"k": (52, 32, 14), "w": (124, 86, 44), "h": HONEY["c"], "b": HONEY["b"]}[c], 255))
tap.save(ASSETS / "block/centrifuge_tap.png")

# the screen: honey-coloured boards, and at x 180 the slots that HiveScreen draws on it: plain, with a bee, with a frame, and the bar; at 200 a cell of a comb
PANEL = [(196, 146, 66), (214, 166, 84), (228, 184, 104), (240, 204, 132)]
SLOT, DARK, LIGHT = (150, 104, 44), (84, 52, 18), (252, 228, 172)


def hive_screen(w, h, inventory_x, inventory_y):
    gui, noise = Image.new("RGBA", (256, 256)), random.Random(21)
    d = ImageDraw.Draw(gui)
    for y in range(h):
        for x in range(w):
            joint = y % 17 == 16 or (x + y // 17 * 61) % 97 == 0
            gui.putpixel((x, y), (*shade(PANEL, 0.35 if joint else 0.72 + noise.uniform(-0.06, 0.06)), 255))
    d.rectangle((0, 0, w - 1, h - 1), outline=(40, 24, 8))
    d.line((1, 1, w - 3, 1), fill=LIGHT)
    d.line((1, 1, 1, h - 3), fill=LIGHT)
    d.line((2, h - 2, w - 2, h - 2), fill=DARK)
    d.line((w - 2, 2, w - 2, h - 2), fill=DARK)
    for p in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        gui.putpixel(p, (0, 0, 0, 0))
    for column in range(9):
        for row in (0, 18, 36, 58):
            slot(d, inventory_x - 1 + column * 18, inventory_y + row - 1)
    return gui, d


def slot(d, x, y):
    d.rectangle((x, y, x + 17, y + 17), fill=SLOT)
    d.line((x, y, x + 16, y), fill=DARK)
    d.line((x, y, x, y + 16), fill=DARK)
    d.line((x + 17, y + 1, x + 17, y + 17), fill=LIGHT)
    d.line((x + 1, y + 17, x + 17, y + 17), fill=LIGHT)


gui, d = hive_screen(176, 192, 8, 110)
for kind in range(3):
    slot(d, 180, kind * 18)
ghost = Image.new("RGBA", (16, 16))
bee(ghost, 5, 6, (118, 78, 28), (104, 66, 22))
gui.paste(ghost, (181, 19), ghost)
for x, y, x1, y1 in ((3, 3, 12, 4), (3, 11, 12, 12), (3, 3, 4, 12), (11, 3, 12, 12)):
    d.rectangle((181 + x, 37 + y, 181 + x1, 37 + y1), fill=(118, 78, 28))
for y in range(14):
    d.line((181, 60 + y, 184, 60 + y), fill=(*shade([HONEY["b"], HONEY["c"], HONEY["d"]], 1 - y / 13), 255))
for x in range(20):  # slopes of two pixels along and one down, so that rows 18 apart fit into each other
    slope = (9 - x if x < 10 else x - 10) // 2
    for y in range(slope, 22 - slope):
        edge = y == slope or x == 0
        far = y == 21 - slope or x == 19
        gui.putpixel((200 + x, y), (*(DARK if edge else LIGHT if far else SLOT), 255))
d.rectangle((180, 80, 186, 92), fill=(236, 226, 204), outline=(40, 24, 8))  # the handle of a slider
d.line((183, 83, 183, 89), fill=(120, 96, 60))
gui.save(ASSETS / "gui/hive.png", optimize=True)

# the grand apiary's, with the scales of its two sliders
gui, d = hive_screen(230, 239, 35, 157)
for top, scale in ((89, [(70, 120, 220), (150, 190, 230), (236, 220, 170), (240, 140, 60), (206, 40, 28)]), (107, [(236, 206, 70), (196, 206, 80), (120, 186, 80), (52, 146, 74), (24, 104, 72)])):
    d.rectangle((69, top - 1, 170, top + 8), fill=DARK)
    for x in range(100):
        at = x / 99 * (len(scale) - 1)
        low = min(int(at), len(scale) - 2)
        d.line((70 + x, top, 70 + x, top + 7), fill=tuple(round(a + (b - a) * (at - low)) for a, b in zip(scale[low], scale[low + 1])))
gui.save(ASSETS / "gui/grand_apiary.png", optimize=True)
