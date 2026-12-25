#!/usr/bin/env python3
"""The moon rocket and what it brings home. Usage: scripts/art/moon.py"""
import random
from pathlib import Path

from PIL import Image

from ramps import NIOBIUM, STEEL, TITANIUM, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
MOON, WHITE, RED = [(88, 86, 80), (136, 132, 122), (184, 180, 166), (222, 218, 202)], [(150, 152, 158), (196, 198, 204), (232, 233, 237), (252, 252, 252)], [(96, 16, 12), (150, 28, 22), (190, 44, 34), (222, 84, 66)]
ORANGE = [(126, 48, 12), (186, 82, 20), (228, 122, 34), (252, 168, 76)]
CHEESE = [(150, 96, 16), (206, 148, 30), (240, 196, 60), (255, 230, 128)]
noise = random.Random(7)


def save(name, pixel):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = pixel(x, y)
            if c:
                im.putpixel((x, y), (*c, 255))
    (OUT / name).parent.mkdir(parents=True, exist_ok=True)
    im.save(OUT / f"{name}.png", optimize=True)


def panel(ramp):
    """Plates with rivets."""
    def pixel(x, y):
        if y == 15 or x == 15:
            return shade(ramp, 0.1)
        if y == 0 or x == 0:
            return shade(ramp, 0.95)
        return shade(ramp, 0.2 if x in (2, 13) and y in (2, 13) else 0.68 + noise.uniform(-0.04, 0.04))
    return pixel


save("block/rocket_hull", panel(WHITE))
save("block/rocket_red", panel(RED))
CRATERS = ((4, 4, 2.6), (11, 10, 3.2), (12, 2, 1.6), (3, 12, 1.7))


def ground(x, y):
    level = 0.6 + noise.uniform(-0.14, 0.14)
    for cx, cy, size in CRATERS:
        far = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if far < size:
            level = 0.24 if x + y < cx + cy else 0.42
        elif far < size + 0.9:
            level = 0.92 if x + y > cx + cy else 0.7
    return shade(MOON, level)


def bricks(x, y):
    row = y // 4
    if y % 4 == 3 or (x + 4 * (row % 2)) % 8 == 7:
        return shade(MOON, 0.08)
    return shade(MOON, (0.9 if y % 4 == 0 else 0.62) + noise.uniform(-0.08, 0.08))


save("block/moon_stone", ground)
save("block/moon_bricks", bricks)


def screen(x, y):
    """The way to the moon, on green."""
    rim = min(x, y, 15 - x, 15 - y)
    if rim < 2:
        return shade(STEEL, 0.75 if min(x, y) < 1 else 0.25 if max(x, y) > 14 else 0.5)
    if y > 10:  # buttons
        if y == 12 and x % 3 == 1:
            return ((214, 44, 34), (240, 196, 60), (60, 190, 70), (70, 130, 220))[x // 3 - 1]
        return shade(STEEL, 0.35)
    if (x - 11) ** 2 + (y - 4) ** 2 < 3:
        return 236, 232, 210
    if (x, y) in ((3, 9), (4, 8), (5, 7), (6, 6), (7, 5), (8, 4)):
        return 110, 240, 120
    return (12, 46, 24) if (x + y) % 4 else (18, 62, 34)


save("block/mission_control_front", screen)


def rows(name, colours, text):
    lines = text.strip("\n").split("\n")
    top = (16 - len(lines)) // 2
    save(name, lambda x, y: colours.get(lines[y - top][x]) if 0 <= y - top < len(lines) and x < len(lines[y - top]) else None)


rows("item/moon_rock", {c: shade(MOON, v) for c, v in zip("dmlw", (0.02, 0.4, 0.7, 1))}, """
.....dddd.......
...ddwwlldd.....
..dwwllllllmd...
..dwlddllllmmd..
.dwlldmlllllmmd.
.dllllwlldddmmd.
.dllllllldmmwmd.
.dlldllllmwwmmd.
..dmlllllllmmd..
..ddmmllmmmmdd..
....ddddddddd...""")
rows("item/moon_cheese", {c: shade(CHEESE, v) for c, v in zip("dmlw", (0, 0.4, 0.7, 1))}, """
..........dd....
.......dddwwd...
....dddwwwwwld..
.ddwwwwddwwwld..
dwwwwwwwwwwwlld.
dddddddddddddld.
dlllmdllllllldd.
dllmddllllmlldd.
dlllllllldddlld.
dllllllllmddlld.
dlmdlllllllllld.
ddddddddddddddd.""")
rows("item/moon_boots", {**{c: shade(WHITE, v) for c, v in zip("dmlw", (0, 0.25, 0.6, 1))}, "r": shade(RED, 0.6), "k": (52, 54, 62)}, """
..dddd....dddd..
..dwld....dwld..
..drrd....drrd..
..dwld....dwld..
..drrd....drrd..
.ddwld....dwldd.
dwwwld....dwllmd
dwlllm....mlllmd
kkkkkk....kkkkkk
kkkkkk....kkkkkk""")

worn = Image.new("RGBA", (64, 32))
for x in range(16):
    for y in range(24, 32):
        worn.putpixel((x, y), (*((52, 54, 62) if y > 29 else shade(RED, 0.6) if y in (25, 27) else shade(WHITE, 0.7)), 255))
for x in range(8, 12):
    for y in range(16, 20):
        worn.putpixel((x, y), (52, 54, 62, 255))
worn.save(OUT / "models/armor/moon_layer_1.png", optimize=True)


def dust(x, y):
    return shade(MOON, 0.72 + noise.uniform(-0.16, 0.16))


CRYSTAL = [(20, 70, 110), (50, 140, 190), (120, 215, 240), (225, 252, 255)]


def ore(ramp, stone=ground):
    """Bits of it in the stone, dark below and bright above."""
    bits = {(cx + dx, cy + dy): v for cx, cy in ((3, 3), (10, 2), (6, 8), (12, 10), (3, 12), (9, 13)) for dx, dy, v in ((0, 0, 0.95), (1, 0, 0.7), (0, 1, 0.6), (1, 1, 0.35), (-1, 1, 0.3), (2, 0, 0.15))}
    return lambda x, y: shade(ramp, bits[x, y]) if (x, y) in bits else stone(x, y)


save("block/moon_dust", dust)
save("block/moon_cheese_ore", ore(CHEESE))
save("block/moon_crystal_ore", ore(CRYSTAL))
LEAF = [(20, 60, 16), (40, 104, 30), (70, 150, 46), (120, 200, 80)]


def support(on):
    """A plant behind glass."""
    def pixel(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        if rim < 3:
            return shade(STEEL, 0.8 if min(x, y) == 0 else 0.15 if max(x, y) == 15 or rim == 2 else 0.5)
        if y > 10:
            return (92, 62, 38) if (x + y) % 3 else (70, 46, 28)
        if (x - 7.5) ** 2 + (y - 7) ** 2 < 11 + noise.uniform(-3, 3) or x in (7, 8) and y > 8:
            return shade(LEAF, (0.75 if on else 0.35) + noise.uniform(-0.2, 0.2))
        return (190, 236, 200) if on else (52, 66, 74)
    return pixel


save("block/life_support", support(False))
save("block/life_support_on", support(True))
save("block/life_support_top", lambda x, y: shade(STEEL, 0.8 if min(x, y) == 0 else 0.15 if max(x, y) == 15 else 0.5 if min(x, y) < 3 or max(x, y) > 12 else 0.05 if y % 2 else 0.6))
rows("item/moon_crystal", {c: shade(CRYSTAL, v) for c, v in zip("dmlw", (0, 0.35, 0.65, 1))}, """
.......dd.......
......dwld......
......dwld..dd..
.dd..dwwlmddwld.
.dwd.dwllmddwmd.
.dwldddwlmdwlmd.
..dwlmdwlmdwmd..
..dwllmwlmwlmd..
...dwlmwlmlmd...
...ddwlwlmmd....
....ddddddd.....""")
rows("item/recall_device", {**{c: shade(STEEL, v) for c, v in zip("dsw", (0, 0.45, 0.9))}, "c": shade(CRYSTAL, 0.6), "C": shade(CRYSTAL, 1), "r": (214, 44, 34), "g": (60, 190, 70)}, """
.......dd.......
......dCcd......
......dccd......
....dddccddd....
...dwwwwwwwsd...
...dwsssssssd...
...dsdddddd.d...
...dsdcCccdsd...
...dsdccCcdsd...
...dsddddddsd...
...dsssssssdd...
...dsgsssrssd...
...dsssssssdd...
...ddddddddd....""".replace("dsdddddd.d", "dsddddddsd").replace("dsssssssdd", "dssssssssd").replace("dsgsssrssd", "dssgssrssd").replace("...ddddddddd....", "...dddddddddd..."))


def earth(x, y):
    """The whole of it, lit from the top left."""
    far = ((x - 15.5) ** 2 + (y - 15.5) ** 2) ** 0.5
    if far > 15.5:
        return None
    land = any(((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 < 1 for cx, cy, rx, ry in ((9, 10, 6, 5), (12, 20, 3.5, 7), (22, 9, 7, 5), (24, 18, 4, 4), (27, 25, 3, 2)))
    colour = (238, 242, 246) if y < 3 or y > 28 or (3 * x + 7 * y) % 41 < 4 and 5 < y < 27 else (66, 142, 58) if land else (40, 86, 186)
    light = 1 if x + y < 34 else 0.72 if x + y < 44 else 0.45
    return tuple(int(c * light) for c in colour)


globe = Image.new("RGBA", (32, 32))
for x in range(32):
    for y in range(32):
        if earth(x, y):
            globe.putpixel((x, y), (*earth(x, y), 255))
(OUT / "environment").mkdir(exist_ok=True)
globe.save(OUT / "environment/earth.png", optimize=True)


def field(on):
    """A ball that floats above a plate."""
    def pixel(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        if rim < 3:
            return shade(STEEL, 0.8 if min(x, y) == 0 else 0.15 if max(x, y) == 15 or rim == 2 else 0.5)
        if (x - 7.5) ** 2 + (y - (6 if on else 9.5)) ** 2 < 7:
            return shade(MOON, 0.9 if x + y < 13 else 0.5)
        if y > 11:
            return shade(CRYSTAL, 0.8 if on else 0.2)
        return ((60, 150, 196) if y % 3 == 0 else (26, 84, 122)) if on else (28, 34, 44)
    return pixel


save("block/moon_field", field(False))
save("block/moon_field_on", field(True))
save("block/moon_lamp", lambda x, y: shade(CRYSTAL, 0.25 if min(x, y) == 0 or max(x, y) == 15 else 1 - 0.09 * max(abs(x - 7.5), abs(y - 7.5)) + noise.uniform(-0.06, 0.06)))
rows("item/wrench", {c: shade(STEEL, v) for c, v in zip("dsw", (0, 0.5, 0.95))}, """
..........dd....
.........dwd....
........dwsd..d.
........dwsd.dwd
........dwssdwsd
........ddwwwssd
.......dwsdsssd.
......dwsddddd..
.....dwsd.......
....dwsd........
...dwsd.........
..dwsd..........
.dwsd...........
.dssd...........
..dd............""")
effect = Image.new("RGBA", (18, 18))
for x in range(18):
    for y in range(18):
        if (x - 8.5) ** 2 + (y - 8.5) ** 2 < 56 and (x - 12) ** 2 + (y - 6.5) ** 2 > 38:
            effect.putpixel((x, y), (*shade(MOON, 0.95 if x < 5 else 0.65), 255))
(OUT / "mob_effect").mkdir(exist_ok=True)
effect.save(OUT / "mob_effect/moon_gravity.png", optimize=True)
save("block/rocket_titanium", panel(TITANIUM))
save("block/rocket_orange", panel(ORANGE))
MARS = [(70, 24, 14), (118, 46, 24), (164, 74, 38), (206, 116, 66)]


PEBBLES = ((3, 3, 2.4, 1.3), (11, 2, 2.8, 1.2), (7, 7, 3, 1.4), (13, 9, 2, 1.3), (3, 11, 2.6, 1.3), (10, 13, 2.8, 1.2))


def mars(x, y):
    """Rubble baked together: flat stones, light above and dark below."""
    for cx, cy, rx, ry in PEBBLES:
        far = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
        if far < 1:
            return shade(MARS, (0.7 if y <= cy else 0.55) + noise.uniform(-0.05, 0.05))
        if far < 2.2 and y > cy:
            return shade(MARS, 0.26 + noise.uniform(-0.05, 0.05))
    return shade(MARS, 0.46 + noise.uniform(-0.09, 0.09))


def bands(x, y):
    """The same rock with two darker layers that have crumbled a little."""
    at = (y + (x * 5 // 7) % 3 % 2) % 8
    return shade(MARS, (0.12 if at < 3 else 0.3 if at < 4 else 0.4) + noise.uniform(-0.11, 0.11))


save("block/mars_stone", mars)
save("block/banded_mars_stone", bands)
save("block/mars_dust", lambda x, y: shade(MARS, 0.8 + noise.uniform(-0.13, 0.13)))
save("block/mars_bricks", lambda x, y: shade(MARS, 0.06 if y % 4 == 3 or (x + 4 * (y // 4 % 2)) % 8 == 7 else (0.86 if y % 4 == 0 else 0.6) + noise.uniform(-0.07, 0.07)))
save("block/niobium_ore", ore(NIOBIUM, mars))
ASTEROID, STAR_GREEN = [(50, 46, 46), (84, 77, 74), (120, 112, 106), (158, 149, 140)], [(24, 84, 20), (62, 156, 40), (150, 224, 80), (238, 255, 184)]


def asteroid(x, y):
    """Dark and pitted, like the moon without its dust."""
    level = 0.52 + noise.uniform(-0.12, 0.12)
    for cx, cy, size in ((3, 12, 2.4), (11, 4, 2.9), (5, 4, 1.5), (12, 12, 1.8)):
        far = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if far < size:
            level = 0.08 if x + y < cx + cy else 0.3
        elif far < size + 0.9:
            level = 0.86 if x + y > cx + cy else 0.62
    return shade(ASTEROID, level)


save("block/asteroid_stone", asteroid)
save("block/star_crystal_ore", ore(STAR_GREEN, asteroid))
rows("item/star_crystal", {c: shade(STAR_GREEN, v) for c, v in zip("dmlw", (0, 0.35, 0.65, 1))}, """
.......dd.......
.......dd.......
......dwld......
......dwld......
..dd..dwld..dd..
..dwddwwlmddmd..
...dwwwwlllmd...
....dwwwllmd....
...dwwwlllmmd...
..dwllllmmmmmd..
..ddddllmmdddd..
.....dllmd......
......dlmd......
......dmmd......
.......dd.......""")

BASALT, SULPHUR = [(26, 22, 24), (48, 42, 44), (74, 66, 66), (104, 94, 92)], [(140, 132, 20), (204, 200, 36), (236, 236, 72), (252, 252, 160)]


def volcanic(x, y):
    """Lava that has set: dark, with little bubbles in it."""
    if (x * 7 + y * 11) % 23 < 2:
        return shade(BASALT, 0.05)
    if (x * 7 + (y - 1) * 11) % 23 < 2:
        return shade(BASALT, 0.9)
    return shade(BASALT, 0.5 + noise.uniform(-0.16, 0.16))


def crust(x, y):
    """Crumbs of sulphur with the stone between them."""
    for cx, cy, rx, ry in PEBBLES:
        far = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
        if far < 1.5:
            return shade(SULPHUR, (0.95 if y < cy else 0.6) + noise.uniform(-0.1, 0.05))
        if far < 2.6 and y > cy:
            return shade(SULPHUR, 0.1)
    return volcanic(x, y)


save("block/volcanic_stone", volcanic)
save("block/sulphur_crust", crust)

MARE = [(38, 38, 46), (60, 60, 70), (86, 86, 98), (120, 120, 132)]


def mare(x, y):
    """The ground of the Moon, but dark and smoother."""
    level = 0.5 + noise.uniform(-0.16, 0.16)
    for cx, cy, size in ((5, 10, 2.2), (12, 4, 1.7)):
        far = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if far < size:
            level = 0.27 if x + y < cx + cy else 0.38
        elif far < size + 0.9 and x + y > cx + cy:
            level = 0.7
    return shade(MARE, level)


ILMENITE = {c: shade(TITANIUM, v) for c, v in zip("dmlw", (0.05, 0.4, 0.75, 1))}
SPECKS = """
................
..dmm...........
.dmlwd....dmd...
.dllmd...dmlwd..
..ddd....dllmd..
..........ddd...
................
.....dmmd.......
....dmlwld......
....dlllmd...dd.
.....dddd...dlwd
............dmld
..dmd........dd.
.dmlwd..........
.dllmd...dmd....
..ddd....dlwd..."""


def ilmenite(x, y):
    return ILMENITE.get(SPECKS.strip("\n").split("\n")[y][x]) or mare(x, y)


save("block/mare_stone", mare)
save("block/ilmenite_ore", ilmenite)
rows("item/ilmenite", {**ILMENITE, "k": shade(MARE, 0), "g": shade(MARE, 0.5)}, """
.....kkkk.......
...kkmllgkk.....
..kgmwlldmgk....
..kmlldkgmllk...
.kgmmdkggmwllk..
.kggkkgmmdllmk..
.kmlmggmlmddgk..
.kmwlmkgmmkggk..
..kddmmkkkgmk...
...kkggmlmgk....
.....kkkkkk.....""")

ION = [(58, 20, 104), (116, 52, 190), (176, 112, 246), (240, 220, 255)]


def ion_block(x, y):
    """Crystals grown together: slanted facets with bright edges."""
    if x in (0, 15) or y in (0, 15):
        return shade(ION, 0.2 if x == 15 or y == 15 else 0.75)
    facet = (x + 2 * y) // 7 + (2 * x - y) // 9
    return shade(ION, 0.95 if (x + 2 * y) % 7 == 0 else (0.35, 0.55, 0.45, 0.65)[facet % 4])


save("block/ion_crystal_ore", ore([ION[1], ION[2], (214, 170, 255), (255, 248, 255)], asteroid))
save("block/ion_crystal_block", ion_block)
rows("item/ion_crystal", {c: shade(ION, v) for c, v in zip("dmlw", (0, 0.35, 0.65, 1))}, """
.........dd.....
........dwld....
...d....dwld....
..dld...dwlld...
..dwld..dwlld...
..dwlld.dwllmd..
..dwllmddwllmd..
...dwlmddwlmmd..
...dwllmdwlmd...
....dwlmdwlmd...
....dwllmwmd....
.....dwlmwmd....
.....ddlmmd.....
......dddd......""")
