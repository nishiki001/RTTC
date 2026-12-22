#!/usr/bin/env python3
"""The electric machines: riveted steel plates with something to look at in front, cables, and the one screen they share.
Usage: scripts/art/electric.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

from ramps import COPPER, GOLD, IRON, STEEL, TIN, shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
art = zipfile.ZipFile(sys.argv[1])
BLACK = (24, 24, 28)
COLOURS = {
    "k": BLACK, "d": shade(STEEL, 0.25), "s": shade(STEEL, 0.5), "S": shade(STEEL, 0.75), "w": shade(STEEL, 1),
    "c": shade(COPPER, 0.35), "C": shade(COPPER, 0.6), "o": shade(COPPER, 0.85),
    "r": (150, 32, 16), "R": (232, 84, 24), "y": (255, 176, 48), "Y": (255, 236, 140),
    "g": (32, 96, 40), "G": (72, 200, 80), "b": (70, 52, 34), "B": (108, 82, 52), "n": (46, 36, 28),
    "i": shade(IRON, 0.35), "I": shade(IRON, 0.8), "t": shade(TIN, 0.6), "T": shade(TIN, 0.9), "e": (190, 24, 24),
}


def vanilla(name, kind="block"):
    return Image.open(art.open(f"assets/minecraft/textures/{kind}/{name}.png")).convert("RGBA")


def draw(rows, onto=None):
    im = onto.copy() if onto else Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        assert len(row) == 16, (y, row)
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


def casing():
    im = tinted(vanilla("iron_block"), STEEL, 0.62, 0.74)
    for i in range(16):
        for x, y, level in ((i, 0, 0.9), (0, i, 0.9), (i, 15, 0.3), (15, i, 0.3)):
            im.putpixel((x, y), (*shade(STEEL, level), 255))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        im.putpixel((x, y), (*shade(STEEL, 1), 255))
        im.putpixel((x, y + 1), (*shade(STEEL, 0.2), 255))
    return im


def save(im, name, kind="block"):
    im.save(OUT / kind / f"{name}.png", optimize=True)


CASING = casing()
save(CASING, "machine_casing")

MACERATOR = """
................
................
................
...kkkkkkkkkk...
...kIIkIIkIIk...
...kiIkiIkiIk...
...kkIkkIkkIk...
...kkkkkkkkkk...
...kIkkIkkIkk...
...kIikIikIik...
...kIIkIIkIIk...
...kkkkkkkkkk...
................
.....dddddd.....
................
................"""
save(draw(MACERATOR, CASING), "macerator_front")
save(draw(MACERATOR.replace("kkIkkIkkIk", "RkIRkIRkIk").replace("...kkkkkkkkkk...\n...kIkkIkkIkk...", "...krykyrkyrk...\n...kIkkIkkIkk...").replace("dddddd", "GGGGGG"), CASING), "macerator_front_on")

FURNACE = """
................
................
................
...kkkkkkkkkk...
...kccccccccck..
...kkkkkkkkkk...
...kccccccccck..
...kkkkkkkkkk...
...kccccccccck..
...kkkkkkkkkk...
...kccccccccck..
...kkkkkkkkkk...
................
.....dddddd.....
................
................""".replace("kccccccccck..", "kcccccccck...")
save(draw(FURNACE, CASING), "electric_furnace_front")
save(draw(FURNACE.replace("kcccccccck", "kRyYyyYyRk").replace("kkkkkkkkkk", "krrrrrrrrk").replace("dddddd", "GGGGGG"), CASING), "electric_furnace_front_on")

PRESS = """
................
................
................
...kkkkkkkkkk...
...kkkkIIkkkk...
...kkkkiIkkkk...
...kIIIIIIIIk...
...kiiiiiiiik...
...kkkkkkkkkk...
...kkkkkkkkkk...
...kIIIIIIIIk...
...kiiiiiiiik...
................
.....dddddd.....
................
................"""
save(draw(PRESS, CASING), "plate_press_front")
save(draw(PRESS.replace("...kkkkkkkkkk...\n...kkkkkkkkkk...\n...kIIIIIIIIk", "...kRyyyyyyRk...\n...kkkkkkkkkk...\n...kIIIIIIIIk").replace("dddddd", "GGGGGG"), CASING), "plate_press_front_on")

ACCUMULATOR = """
................
.....kkkkkk.....
.....koooCk.....
...kkkkkkkkkk...
...k........k...
...k........k...
...k........k...
...k........k...
...k........k...
...k........k...
...k........k...
...k........k...
...kkkkkkkkkk...
................
................
................"""
for charge in range(9):
    im = draw(ACCUMULATOR, CASING)
    for row in range(8):
        for x in range(4, 12):
            full = 7 - row < charge
            colour = (COLOURS["G"] if x < 6 else (52, 160, 64)) if full else COLOURS["n"]
            im.putpixel((x, 4 + row), (*(COLOURS["g"] if full and row % 2 else colour), 255))
    save(im, f"accumulator_front_{charge}")

# the shaft goes in here, with the windings around it
save(draw("""
................
................
....cCoooCcc....
...cCkkkkkkCc...
..cCkddssddkCc..
..Ckdkkkkkkdkc..
..okdk....kdkC..
..oksk....kskC..
..oksk....kskC..
..okdk....kdkC..
..Ckdkkkkkkdkc..
..cCkddssddkCc..
...cCkkkkkkCc...
....cccCCCcc....
................
................""".replace("....kdk", "ddddkdk").replace("....ksk", "ddddksk"), CASING), "dynamo_front")
coil = draw("\n".join(["................"] * 3 + ["." + "cCoCc"[i % 5] * 14 + "." for i in range(10)] + ["................"] * 3), CASING)
save(coil, "dynamo_side")

lamp = Image.new("RGBA", (16, 16))
for lit in (False, True):
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            inner = x in (1, 14) or y in (1, 14)
            r = max(abs(x - 7.5), abs(y - 7.5)) + min(abs(x - 7.5), abs(y - 7.5)) / 2
            if edge:
                colour = shade(STEEL, 0.75 if x == 0 or y == 0 else 0.3)
            elif inner:
                colour = shade(STEEL, 0.2)
            elif lit:
                colour = (255, 255, 236) if r < 4 else (255, 240, 170) if r < 7 else (244, 208, 112)
            else:
                colour = (150, 142, 116) if r < 4 else (116, 110, 94) if r < 7 else (92, 88, 78)
            lamp.putpixel((x, y), (*colour, 255))
    save(lamp, "electric_lamp_on" if lit else "electric_lamp")

# cables: only the middle of the texture is used
cable = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        cable.putpixel((x, y), (*shade(COPPER, 0.45 + 0.25 * (((x + y) % 4) in (0, 1)) + 0.1 * (x * 7 + y * 3) % 3 / 10), 255))
save(cable, "copper_cable")
for y in range(16):
    for x in range(16):
        colour = COLOURS["n"] if (x + 2 * y) % 5 else COLOURS["b"]
        cable.putpixel((x, y), (*colour, 255))
save(cable, "insulated_copper_cable")

ROLL = """
................
................
....xxxxxxx.....
...xoCoCoCox....
..xCcccccccCx...
..xoc.....cox...
..xCc.....cCx...
..xoc.....cox...
..xCc.....cCx...
..xocccccccox...
...xCoCoCoCCx...
....xxxxxxxCCx..
..........xxoCx.
............xCx.
.............x..
................"""
COLOURS["x"] = shade(COPPER, 0.05)
save(draw(ROLL), "copper_cable", "item")
COLOURS |= {"x": (16, 14, 12), "o": COLOURS["B"], "C": COLOURS["b"], "c": COLOURS["n"]}
save(draw(ROLL.replace("xoCx.\n............xCx.", "xoIx.\n............xIx.").replace("I", "R")), "insulated_copper_cable", "item")
COLOURS |= {"c": shade(COPPER, 0.35), "C": shade(COPPER, 0.6), "o": shade(COPPER, 0.85), "x": BLACK}
save(draw("""
................
......xxxx......
.....xIIIix.....
.....xIiiix.....
...xxxxxxxxxx...
...xoCoCoCoCx...
...xCcccccccx...
...xoCoCoCoCx...
...xCcccccccx...
...xoCoCoCoCx...
...xCcccccccx...
...xxxxxxxxxx...
.....xIiiix.....
.....xiiiix.....
......xxxx......
................"""), "copper_coil", "item")
save(draw("""
................
................
..xxxxxxxxxxxx..
.xBBoBBBBoBBBbx.
.xBBoBkkkoooBbx.
.xoooBkSkBBoBbx.
.xBBBBkkkBBoBbx.
.xBReBBoBBBoBbx.
.xBeeBBoBkkoBbx.
.xBoBBBoBkSkBbx.
.xBoooooBkkkBbx.
.xBBBBoBBBoBBbx.
.xbbbbobbbobbbx.
..xxxxxxxxxxxx..
................
................"""), "circuit", "item")

# the screen: steel plates with rivets, slots as in vanilla
W, H = 176, 166
gui = Image.new("RGBA", (256, 256))
plate = tinted(vanilla("iron_block"), STEEL, 0.82, 0.86)
for y in range(H):
    for x in range(W):
        gui.putpixel((x, y), plate.getpixel((x % 16, y % 16)))
d = ImageDraw.Draw(gui)
light, dark, darker = shade(STEEL, 1), shade(STEEL, 0.4), shade(STEEL, 0.1)
d.rectangle((0, 0, W - 1, H - 1), outline=darker)
d.rectangle((1, 1, W - 2, H - 2), outline=dark)
d.line((1, 1, W - 3, 1), fill=light)
d.line((1, 1, 1, H - 3), fill=light)
for x, y in ((4, 4), (W - 6, 4), (4, H - 6), (W - 6, H - 6), (4, 78), (W - 6, 78)):
    d.rectangle((x, y, x + 1, y + 1), fill=light)
    d.line((x, y + 2, x + 1, y + 2), fill=darker)
for p in ((0, 0), (W - 1, 0), (0, H - 1), (W - 1, H - 1)):
    gui.putpixel(p, (0, 0, 0, 0))


def slot(x, y, size=18):
    d.rectangle((x, y, x + size - 1, y + size - 1), fill=shade(STEEL, 0.55))
    d.line((x, y, x + size - 2, y), fill=darker)
    d.line((x, y, x, y + size - 2), fill=darker)
    d.line((x + size - 1, y + 1, x + size - 1, y + size - 1), fill=light)
    d.line((x + 1, y + size - 1, x + size - 1, y + size - 1), fill=light)


for row in range(3):
    for column in range(9):
        slot(7 + column * 18, 83 + row * 18)
for column in range(9):
    slot(7 + column * 18, 141)
gui.save(OUT / "gui/inventory_steel.png", optimize=True)
plain = gui.copy()
slot(55, 34)
slot(111, 30, 26)
d.rectangle((24, 19, 37, 68), fill=darker)  # the gauge
d.rectangle((23, 18, 38, 69), outline=dark)
gui.save(OUT / "gui/electric_machine.png", optimize=True)

d = ImageDraw.Draw(plain)
slot(25, 34)
slot(133, 34)
d.rectangle((75, 19, 100, 68), fill=darker)
d.rectangle((74, 18, 101, 69), outline=dark)
d.rectangle((82, 15, 93, 18), fill=shade(COPPER, 0.6))
d.line((82, 15, 93, 15), fill=shade(COPPER, 0.95))
plain.save(OUT / "gui/accumulator.png", optimize=True)

SPRITES = OUT / "gui/sprites/electric"
SPRITES.mkdir(parents=True, exist_ok=True)
gauge = Image.new("RGBA", (12, 48))
for y in range(48):
    for x in range(12):
        level = 1 - y / 47
        colour = (232, 72, 32) if level < 0.25 else (244, 196, 48) if level < 0.6 else (88, 208, 88)
        gauge.putpixel((x, y), (*(tuple(round(c * 0.6) for c in colour) if y % 4 == 3 or x == 11 else colour), 255))
gauge.save(SPRITES / "gauge.png", optimize=True)
charge = Image.new("RGBA", (24, 48))
for y in range(48):
    for x in range(24):
        charge.putpixel((x, y), (*(COLOURS["g"] if y % 6 == 5 else COLOURS["G"] if x < 6 else (52, 160, 64)), 255))
charge.save(SPRITES / "charge.png", optimize=True)
for name, fill, rim in (("arrow", shade(STEEL, 0.5), shade(STEEL, 0.25)), ("arrow_full", (255, 214, 64), (200, 120, 16))):
    arrow = Image.new("RGBA", (24, 17))
    for y in range(17):
        for x in range(24):
            inside = x < 14 and 5 <= y <= 11 or x >= 14 and abs(y - 8) <= 22 - x
            if inside:
                border = x < 14 and (y in (5, 11) or x == 0) or x >= 14 and (abs(y - 8) == 22 - x or x == 14 and abs(y - 8) > 3)
                arrow.putpixel((x, y), (*(rim if border else fill), 255))
    arrow.save(SPRITES / f"{name}.png", optimize=True)
