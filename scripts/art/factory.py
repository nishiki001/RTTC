#!/usr/bin/env python3
"""The factory blocks: beams, catwalk, corrugated iron and so on, drawn pixel by pixel in our metals' colours. Usage: scripts/art/factory.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COPPER, IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
RUST = [(48, 28, 18), (82, 48, 30), (116, 70, 44), (142, 92, 62), (164, 114, 82)]
YELLOW, BLACK = [(150, 110, 8), (214, 168, 20), (250, 214, 50)], [(18, 18, 18), (36, 36, 36), (56, 56, 56)]


def draw(name, pixel):
    """pixel gives a ramp and a level, or None for a hole. The same noise each time."""
    noise = random.Random(name)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            level = noise.uniform(-0.05, 0.05)
            found = pixel(x, y)
            if found:
                im.putpixel((x, y), (*shade(found[0], found[1] + level), 255))
    im.save(OUT / f"{name}.png", optimize=True)


def beam(x, y):
    if x % 8 in (2, 3) and y % 8 in (2, 3):  # rivets
        return STEEL, 0.85 if (x + y) % 8 == 4 else 0.3 if (x + y) % 8 == 6 else 0.6
    return STEEL, 0.62 if x == 0 else 0.3 if x == 15 else 0.45


def catwalk(x, y):
    return (STEEL, 0.7 if y % 4 == 0 else 0.5) if x % 4 == 0 or y % 4 == 0 else None


def railing(x, y):
    if y < 2:
        return STEEL, 0.85 - 0.3 * y
    if y == 8:
        return STEEL, 0.55
    return (STEEL, 0.65 if x == 0 else 0.4) if x in (0, 15) else None


def chain_link(x, y):
    if (x + y) % 4 == 0:
        return IRON, 0.75
    return (IRON, 0.5) if (x - y) % 4 == 0 else None


def window(x, y):
    if x in (0, 15) or y in (0, 15) or x == 8 or y == 8:
        return STEEL, 0.6 if x == 0 or y == 0 else 0.3 if x == 15 or y == 15 else 0.45
    return (STEEL, 1) if (x % 8, y % 8) in ((2, 3), (3, 2), (2, 4)) else None


def hazard(x, y):
    stripe = (x + y) % 16 < 8
    return (YELLOW if stripe else BLACK), 0.5


def checker_plate(x, y):
    a, b = x % 8, y % 8
    if (a, b) in ((1, 2), (2, 1), (5, 5), (6, 6)):
        return STEEL, 0.85
    if (a, b) in ((2, 2), (3, 1), (6, 5), (7, 6)):
        return STEEL, 0.28
    return STEEL, 0.55


RIDGE = [0.8, 0.62, 0.35, 0.6]
SPOTS = random.Random("rust")
rust = {(x, y): SPOTS.random() for x in range(16) for y in range(16)}


def rusty(x, y):
    around = sum(rust[(x + i) % 16, (y + j) % 16] for i in (-1, 0, 1) for j in (-1, 0, 1)) / 9
    return (RUST if around > 0.4 else IRON), RIDGE[x % 4]




def scaffolding(x, y):
    """A frame with a cross in it."""
    if x in (0, 15) or y in (0, 15):
        return COPPER, 0.8 if x == 0 or y == 0 else 0.45
    if abs(x - y) <= 1 and (x, y) != (0, 0):
        return COPPER, 0.75 if x > y else 0.5
    return (COPPER, 0.7 if x + y < 15 else 0.45) if abs(x + y - 15) <= 1 else None


draw("steel_beam", beam)
draw("copper_scaffolding", scaffolding)
draw("catwalk", catwalk)
draw("catwalk_railing", railing)
draw("chain_link_fence", chain_link)
draw("factory_window", window)
draw("hazard_block", hazard)
draw("checker_plate", checker_plate)
draw("corrugated_iron", lambda x, y: (IRON, RIDGE[x % 4]))
draw("rusty_corrugated_iron", rusty)
draw("roller_shutter", lambda x, y: (STEEL, RIDGE[y % 4] + 0.1))


def wicker(x, y):
    over = (x // 2 + y // 2) % 2
    return WICKER, (0.7 if over else 0.4) - (0.15 if y % 2 else 0)


WICKER = [(70, 46, 22), (118, 82, 42), (160, 118, 64), (196, 154, 92)]
draw("wicker", wicker)


def crossing_arm(x, y):
    return (IRON, 1) if (x + y) // 4 % 2 else (SIGNAL, 0.6)


def pad(x, y):
    """An arrow to the north on a steel plate with a yellow edge."""
    if x in (0, 15) or y in (0, 15):
        return (YELLOW if (x + y) % 8 < 4 else BLACK), 0.5
    across = abs(x - 7.5)
    if 3 <= y <= 7 and across < y - 2 or 8 <= y <= 12 and across < 2:
        return YELLOW, 0.8
    return STEEL, 0.6 if x == 1 or y == 1 else 0.3 if x == 14 or y == 14 else 0.45


def grate(x, y):
    if x in (0, 15) or y in (0, 15):
        return BRONZE, 0.7 if x == 0 or y == 0 else 0.35
    return (BLACK, 0.2) if x % 4 in (1, 2) and y % 4 in (1, 2) else (IRON, 0.45)


SIGNAL = [(96, 10, 10), (170, 24, 20), (226, 52, 40)]
draw("level_crossing_arm", crossing_arm)
draw("level_crossing_lamp", lambda x, y: (SIGNAL, 0.05))
draw("level_crossing_lamp_on", lambda x, y: ([(255, 40, 24), (255, 90, 60)], 0.5))
draw("launch_pad", pad)
draw("flood_gate_bottom", grate)


def crossing_item(x, y):
    if y >= 13 and 1 <= x <= 5 or x == 3 and y >= 2:
        return STEEL, 0.6 if y < 13 else 0.4
    if y in (3, 4) and x in (1, 2, 4, 5):
        return SIGNAL, 0.9 if x < 3 else 0.1
    return crossing_arm(x, y) if y in (8, 9) and x >= 4 else None


OUT = OUT.parent / "item"
draw("level_crossing", crossing_item)


def gate_side(x, y):
    """Slats in a bronze frame."""
    if x < 2 or y < 2 or x > 13 or y > 13:
        return BRONZE, 0.75 if x == 0 or y == 0 else 0.3 if x == 15 or y == 15 else 0.55
    return IRON, (0.8, 0.55, 0.3, 0.05)[(y - 2) % 4]


OUT = OUT.parent / "block"
draw("flood_gate_side", gate_side)


def tube(x, y):
    """Clear glass in a thin bronze frame, with a bit of shine."""
    if x in (0, 15) or y in (0, 15):
        return BRONZE, 0.75 if x == 0 or y == 0 else 0.4
    return (STEEL, 0.95) if (x, y) in ((3, 5), (4, 4), (5, 3), (3, 6), (4, 5), (11, 12), (12, 11)) else None


draw("passenger_tube", tube)


GLOW = [(80, 164, 24), (132, 226, 48), (206, 255, 120)]


def drain_top(x, y):
    """A grate, and something green shines from below."""
    if x in (0, 15) or y in (0, 15):
        return BRONZE, 0.75 if x == 0 or y == 0 else 0.4
    if x % 3 == 0 or y % 3 == 0:
        return BRONZE, 0.5 if x % 3 and y % 3 != 1 else 0.65
    return GLOW, 0.4 if (x + y) % 5 else 1


def drain_side(x, y):
    if x in (0, 15) or y in (0, 15):
        return BRONZE, 0.75 if x == 0 or y == 0 else 0.4
    if 4 <= x <= 11 and 3 <= y <= 12:
        if x in (4, 11) or y in (3, 12):
            return BRONZE, 0.25
        return GLOW, 0.2 if (x * 2 + y) % 5 else 0.8
    return BRONZE, 0.58


draw("experience_drain_top", drain_top)
draw("experience_drain_side", drain_side)


SIGN = """
................
................
ssssssssssssssss
................
.R..R.RRR..RR.R.
.RR.R.R...R..RR.
.RRRR.RR..R..RR.
.R.RR.R...R..RR.
.R..R.RRR..RR.R.
................
................
ssssssssssssssss
................
................
................
................
"""
sign = Image.new("RGBA", (16, 16))
for y, row in enumerate(SIGN.split()):
    for x, c in enumerate(row):
        if c != ".":
            sign.putpixel((x, y), (*((255, 84, 70) if c == "R" else shade(STEEL, 0.6)), 255))
sign.save(OUT.parent / "item/neon_sign.png")

CREOSOTED, BOARD = [(38, 24, 14), (66, 44, 26), (92, 64, 38), (116, 84, 52)], [(150, 126, 84), (206, 184, 136), (236, 220, 180)]
BLUEPRINT = [(24, 52, 116), (40, 78, 156), (150, 186, 236), (236, 244, 255)]


def office(kind):
    def pixel(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        if rim == 0:
            return CREOSOTED, 0.35
        if kind == "front":
            return (CREOSOTED, 0.1) if rim == 1 else (BOARD, 0.9 if y < 11 else 0.7)
        if kind == "top" and (x in (7, 8) or y in (7, 8)):  # tied up with string
            return BOARD, 0.6
        return CREOSOTED, 0.15 if y % 5 == 0 else 0.7
    return pixel


for kind in ("front", "side", "top"):
    draw(f"parcel_office_{kind}", office(kind))


def plan(x, y):
    """A gear on blue paper."""
    far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
    if x in (1, 14) or y in (1, 14):
        return BLUEPRINT, 0.95
    if 3 < far < 4.4 or far < 1.4 or 4 < far < 5.8 and (x in (7, 8) or y in (7, 8)):
        return BLUEPRINT, 0.9
    return BLUEPRINT, 0.45 if x % 4 == 0 or y % 4 == 0 else 0.22


draw("drafting_table_top", plan)

ROAD_PAINT, CAR = [(168, 168, 160), (208, 208, 200), (232, 232, 226), (248, 248, 244)], [(120, 120, 120), (190, 190, 190), (226, 226, 226), (255, 255, 255)]


def marking(shape):
    """White, a little worn; nothing where there is no paint."""
    def pixel(x, y):
        return (ROAD_PAINT, 0.25 if (x * 7 + y * 13) % 11 == 0 else 0.75) if shape(x, y) else None
    return pixel


P = ("######.", "##..##.", "##..##.", "######.", "##.....", "##.....", "##.....")
draw("finish_line", lambda x, y: (ROAD_PAINT, 0.75) if (x // 4 + y // 4) % 2 == 0 else ([(20, 20, 22), (30, 30, 34), (40, 40, 44)], 0.5))
draw("road_line", marking(lambda x, y: x in (7, 8) and 2 <= y <= 13))
draw("road_arrow", marking(lambda x, y: y <= 7 and abs(x - 7.5) <= y - 1 or 7 < y <= 14 and 6 <= x <= 9))
draw("road_crossing", marking(lambda x, y: x % 4 in (1, 2)))
draw("road_parking", marking(lambda x, y: 1 <= y <= 14 and 1 <= x <= 14 and P[(y - 1) // 2][(x - 1) // 2] == "#"))
draw("car_paint", lambda x, y: (CAR, 0.95 if y == 0 or x == 0 else 0.35 if y == 15 or x == 15 else 0.75))


def drawbridge():
    """Treated planks with two iron bands along the way."""
    image = Image.open(OUT / "treated_planks.png").convert("RGBA")
    for y in range(16):
        for x, grey in ((2, 176), (3, 128), (12, 176), (13, 128)):
            grey = 70 if y % 8 == 3 and x in (2, 12) else grey
            image.putpixel((x, y), (grey, grey, grey, 255))
    image.save(OUT / "drawbridge.png", optimize=True)


drawbridge()
