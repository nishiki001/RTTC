#!/usr/bin/env python3
"""Backpack, diving helmet, rock drill, and everything with a battery. Usage: scripts/art/gear.py <programmer_art.zip>"""
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE, COPPER, IRON, STEEL, TIN, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
GLASS = [(38, 78, 104), (70, 128, 160), (120, 184, 212), (196, 234, 246)]
art = zipfile.ZipFile(sys.argv[1])

# grey, because leather is dyed: 0 is the outline
BACKPACK = """
................
.....000000.....
....00....00....
...0000000000...
..033333333320..
..032222222210..
..032222222210..
..011111111110..
..000000000000..
..032222222210..
..030000000010..
..030333332010..
..030322221010..
..030111111010..
...0000000000...
................
""".split()
GREYS = {"0": 70, "1": 150, "2": 200, "3": 245}
BUCKLES = [(5, 7), (5, 8), (10, 7), (10, 8), (7, 10), (8, 10)]


def backpack():
    leather, metal = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
    for y, row in enumerate(BACKPACK):
        for x, c in enumerate(row):
            if c != ".":
                leather.putpixel((x, y), (*[GREYS[c]] * 3, 255))
    for i, at in enumerate(BUCKLES):
        metal.putpixel(at, (*shade(BRONZE, 0.95 if i % 2 == 0 else 0.6), 255))
    return leather, metal


def bronzed(name):
    im = Image.open(art.open(f"assets/minecraft/textures/{name}.png")).convert("RGBA")
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3]:
                im.putpixel((x, y), (*shade(BRONZE, sum(p[:3]) / 765), 255))
    return im


def helmet():
    im = bronzed("item/iron_helmet")
    for y in range(7, 11):
        for x in range(5, 11):
            edge = x in (5, 10) or y == 10
            im.putpixel((x, y), (*(shade(BRONZE, 0.35) if edge else shade(GLASS, 0.9 if x + y == 14 else 0.5 if y == 7 else 0.65)), 255))
    for x in range(4, 12):  # the collar
        im.putpixel((x, 11), (*shade(BRONZE, 0.7 if x < 8 else 0.45), 255))
        im.putpixel((x, 12), (*shade(BRONZE, 0), 255))
    return im


def worn():
    """Closed all around, with a window in front and one at each side."""
    im = Image.new("RGBA", (64, 32))
    im.paste(bronzed("models/armor/iron_layer_1").crop((8, 0, 16, 8)), (8, 0))
    for x in range(32):
        for y in range(8, 16):
            im.putpixel((x, y), (*shade(BRONZE, 0.85 if y == 8 else 0.35 if y == 15 else 0.62 - 0.03 * (y - 8)), 255))
    for first, clear in ((10, True), (2, False), (18, False)):  # the front is open: you see the face
        for x in range(first, first + 4):
            for y in range(10, 14):
                corner = x in (first, first + 3) and y in (10, 13)
                im.putpixel((x, y), (*shade(BRONZE, 0.2), 255) if corner else (0, 0, 0, 0) if clear else (*shade(GLASS, 0.3 + 0.1 * (x - first)), 255))
    return im


def rock_drill():
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            along, side = (x + 15 - y) / 2, x - (15 - y)
            wide = abs(side)
            if 9.5 < along <= 15 and wide <= (15.5 - along) / 1.5:
                edge = wide > (15.5 - along) / 1.5 - 1
                colour = shade(STEEL, 0.1 if edge else 0.95 if (x + side) % 3 == 0 else 0.6)
            elif 8.5 <= along <= 9.5 and wide <= 3:
                colour = shade(IRON, 0.35 if wide == 3 else 0.75)
            elif 4 <= along < 8.5 and wide <= 4:
                colour = shade(BRONZE, 0.05 if wide == 4 else 0.85 if side < -1 else 0.65 if side < 2 else 0.4)
            elif 2 <= along < 4 and wide <= 1:
                colour = shade(IRON, 0.25)
            elif 1 <= along < 2 and wide <= 4:
                colour = shade(COPPER, 0.15 if along < 1.5 else 0.4)
            else:
                continue
            im.putpixel((x, y), (*colour, 255))
    return im


leather, metal = backpack()
leather.save(OUT / "item/backpack.png", optimize=True)
metal.save(OUT / "item/backpack_overlay.png", optimize=True)
helmet().save(OUT / "item/diving_helmet.png", optimize=True)
rock_drill().save(OUT / "item/rock_drill.png", optimize=True)
(OUT / "models/armor").mkdir(parents=True, exist_ok=True)
worn().save(OUT / "models/armor/diving_layer_1.png", optimize=True)

COLOURS = {
    "k": (24, 24, 28), "d": shade(STEEL, 0.15), "s": shade(STEEL, 0.45), "S": shade(STEEL, 0.75), "w": shade(STEEL, 1), "i": shade(IRON, 0.35), "I": shade(IRON, 0.9),
    "c": shade(COPPER, 0.35), "C": shade(COPPER, 0.6), "o": shade(COPPER, 0.9), "g": (32, 96, 40), "G": (72, 200, 80), "l": (52, 160, 64), "t": shade(TIN, 0.5), "T": shade(TIN, 0.85),
    "r": (110, 24, 16), "R": (190, 48, 32), "p": (224, 92, 60), "y": (255, 214, 64),
}


def draw(rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        assert len(row) == 16, (y, row)
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


draw("""
................
......kkkk......
......koCk......
....kkkkkkkk....
....kTTTTttk....
....kTTTTttk....
....kkkkkkkk....
....kGlllggk....
....kGllyggk....
....kGlyyggk....
....kGyyyygk....
....kGlyyggk....
....kGlylggk....
....kGlllggk....
....kkkkkkkk....
................""").save(OUT / "item/battery.png", optimize=True)
draw("""
..............kk
............kkwk
..........kkwSk.
.........kwSsk..
.......kkkSsk...
......kpRkkk....
.....kpRRRrk....
....kpRyRRrk....
...kpRyyyRrk....
...kRRRyRrk.....
...kRRRRrk......
..kkkrrrk.......
.kIikkkk........
.kiikGgk........
kIikkkkk........
kkk.............""").save(OUT / "item/electric_drill.png", optimize=True)
draw("""
............kkk.
...........kwSwk
..........kSkkSk
.........kwkSkwk
........kSkSkSk.
.......kwkSkwk..
......kSkSkSk...
.....kwkSkwk....
...kkkkSkSk.....
..kpRRkkwk......
.kpRyRRkk.......
.kRyyyRrk.......
kkkRyRRrk.......
kIikRrrkk.......
.kIikkkGk.......
..kkk.kkk.......""").save(OUT / "item/chainsaw.png", optimize=True)
draw("""
.....kkkkkk.....
...kkRwRRwRkk...
..kRRwRRRRwRRk..
..kRRwRRRRwRRk..
.kpRRwRRRRwRRrk.
.kpRRwRRRRwRRrk.
.kpRRwRRRRwRRrk.
..kRRwRRRRwRrk..
..kRRwRRRRwRrk..
...kRwRRRRwrk...
....kwRRRRwk....
.....kkyykk.....
.....k.yy.k.....
.....kkkkkk.....
.....kttttk.....
.....kkkkkk.....""").save(OUT / "item/hot_air_balloon.png", optimize=True)
draw("""
..ko........ok..
..kC........Ck..
..kkkkkkkkkkkk..
.kwSSSSSSSSSSsk.
.kSggggggggggsk.
.kSgglggglgggsk.
.kSglGlglGlggsk.
.kSgglggglgglsk.
.kSgggglgggggsk.
.kSggglGlggggsk.
.kSgggglgggggsk.
.kSssssssssssdk.
.kSyysRRskkksdk.
.kSyysRRskkksdk.
.kssssssssssddk.
..kkkkkkkkkkkk..""").save(OUT / "item/ore_scanner.png", optimize=True)
draw("""
................
..kkkk....kkkk..
.kpRRrk..kpRRrk.
.kwSSsk..kwSSsk.
.kwSSskkkkwSSsk.
.kwSSskGgkwSSsk.
.kwSSskGgkwSSsk.
.kwSSskkkkwSSsk.
.kwSSskoCkwSSsk.
.kwSSskkkkwSSsk.
.kpRRrk..kpRRrk.
..kkkk....kkkk..
..kiik....kiik..
.kiIIik..kiIIik.
.kkkkkk..kkkkkk.
................""").save(OUT / "item/jetpack.png", optimize=True)

# worn: straps in front, two bottles at the back
worn = Image.new("RGBA", (64, 32))
for y in range(20, 32):
    for x in (21, 26):  # the front of the body is 20-27
        worn.putpixel((x, y), (*COLOURS["d" if y % 4 == 3 else "s"], 255))
    for left in (32, 37):  # its back is 32-39
        for i, c in enumerate("wSs" if 21 < y < 28 else "pRr" if y < 30 else "iIi"):
            worn.putpixel((left + i, y), (*COLOURS[c], 255))
    if 22 < y < 27:
        for x in (35, 36):
            worn.putpixel((x, y), (*COLOURS["l" if x == 35 else "g"], 255))
for x in range(20, 28):
    worn.putpixel((x, 26), (*COLOURS["d"], 255))
for x in (21, 26):  # over the shoulders
    for y in range(16, 20):
        worn.putpixel((x, y), (*COLOURS["s"], 255))
worn.save(OUT / "models/armor/jetpack_layer_1.png", optimize=True)
draw("""
................
................
..............R.
............kkpk
..........kkRyRk
....kkk.kkwRyRk.
...kggGkwSSkRk..
..kgGGkwSsskk...
...kkkwSsssk....
....kSSsskk.....
...kSSsskkk.....
..kSssskrRk.....
.kSssskkRrk.....
.kddkk.kkk......
.kdk............
..k.............""").save(OUT / "item/mining_laser.png", optimize=True)

# the manual: vanilla's book in green with a gear on it
im = Image.open(art.open("assets/minecraft/textures/item/book.png")).convert("RGBA")
for x in range(16):
    for y in range(16):
        r, g, b, a = im.getpixel((x, y))
        if a and r > 1.5 * b:
            im.putpixel((x, y), (round(r * 0.35), round(r * 0.75), round(r * 0.4), a))
im.save(OUT / "item/manual.png", optimize=True)

COLOURS.update({"E": (22, 70, 62), "e": (12, 40, 38), "V": (36, 104, 88), "T": (44, 205, 177), "O": (8, 14, 16), "h": (190, 24, 24), "H": (232, 70, 50), "D": (120, 12, 14), "W": (232, 236, 240), "Q": (150, 158, 168)})
draw("""
................
.....OOOOOO.....
....OVEEEEVO....
.....OWWWWO.....
....OEQQQQEO....
...OVEEEEEEEO...
..OVEEEEEEEEeO..
..OVEEOOOOEEeO..
..OEEOTTTTOEeO..
..OEEOTOOTOEeO..
..OEEOTTTTOEeO..
..OEEEOOOOEEeO..
..OeEEEEEEEeeO..
...OeeeeeeeeO...
....OOOOOOOO....
................""").save(OUT / "item/ender_pouch.png", optimize=True)
draw("""
................
................
...OOOO..OOOO...
...OWWO..OWWO...
...OWQO..OWQO...
...OHhO..OHhO...
...OHhO..OHhO...
...OHhO..OHhO...
...OHhO..OHhO...
...OHhhOOhhDO...
...OHhhhhhhDO...
....OhhhhhDO....
.....ODDDDO.....
......OOOO......
................
................""").save(OUT / "item/magnet.png", optimize=True)

COLOURS.update({"B": (30, 62, 132), "b": (44, 82, 160), "w": (214, 228, 248), "o": (16, 32, 74), "L": (70, 112, 190)})
draw("""
................
................
..oooooooooooo..
.oLLLLLLLLLLLLo.
.obBBbBBbBBbBBo.
.oBwwwwwwwwwBBo.
.oBwBBwBBBBwbBo.
.obwbBwbBbBwBBo.
.oBwBBwwwBBwBBo.
.oBwBBBBwBBwbBo.
.obwbBbBwbBwBBo.
.oBwwwwwwwwwBBo.
.oBBbBBbBBbBBBo.
.oooooooooooooo.
................
................""").save(OUT / "item/blueprint.png", optimize=True)

COLOURS.update({"k": (24, 22, 24), "g": (196, 196, 200), "C": (200, 112, 80), "c": (124, 60, 38), "T": (122, 84, 48), "t": (84, 56, 32), "R": (168, 40, 30), "r": (112, 24, 20), "s": (214, 214, 214)})
draw("""
......ss........
.....ss.s.......
....s...........
...kkk..........
...kkk..........
...kkk..........
...kkk..........
..CCCCCC........
..CCCCCCc..TTT..
..cccccccc.Ttt..
TTTTTTTTTTTTTTT.
tTTTttkktTTTttt.
.RRRtkggktRRRR..
.rRRkgkkgkRRRr..
..rrkgkkgkrrr...
.....kggk.......""").save(OUT / "item/steamboat.png", optimize=True)


def electric_clothes():
    """What goggles, leggings and boots look like when worn: layer 1 is for head and feet, layer 2 for the legs."""
    first, second = Image.new("RGBA", (64, 32)), Image.new("RGBA", (64, 32))
    for x in range(32):  # a strap around the head, with two lenses in front
        for y in (11, 12):
            first.putpixel((x, y), (*shade(STEEL, 0.25 if y == 12 else 0.4), 255))
    for left in (8, 12):
        for x in range(left, left + 4):
            for y in range(10, 14):
                edge = x in (left, left + 3) or y in (10, 13)
                first.putpixel((x, y), (*shade(STEEL, 0.6 if y == 10 else 0.15), 255) if edge else (120, 240, 110, 255) if x + y == left + 12 else (48, 170, 60, 255))
    for x in range(16):
        for y in range(24, 32):  # boots with a spring
            coil = 28 <= y <= 30
            first.putpixel((x, y), (*(shade(COPPER, 0.9 if (x + y) % 3 else 0.3) if coil else shade(STEEL, 0.8 if y == 24 else 0.5)), 255))
        for y in range(20, 32):  # legs with a red stripe and motors at the knees
            colour = shade(COPPER, 0.8 if y == 25 else 0.5) if 25 <= y <= 27 and x % 4 in (1, 2) else shade(STEEL, 0.65 - 0.03 * (y - 20))
            second.putpixel((x, y), (*((168, 40, 30) if x == 1 or x == 9 else colour), 255))
    for x in range(4, 12):
        for y in range(16, 20):
            first.putpixel((x, y), (*shade(STEEL, 0.2), 255))
    for x in range(16, 40):  # the belt
        for y in range(28, 32):
            second.putpixel((x, y), (*shade(STEEL, 0.25 if y == 28 else 0.45), 255))
    return first, second


for number, layer in enumerate(electric_clothes(), 1):
    layer.save(OUT / f"models/armor/electric_layer_{number}.png", optimize=True)
COLOURS.update({"k": (24, 28, 34), "S": (154, 167, 181), "s": (86, 96, 110), "w": (202, 213, 224), "l": (110, 72, 42), "L": (150, 102, 62), "G": (48, 170, 60), "g": (120, 240, 110), "e": (24, 96, 36), "R": (190, 40, 28),
                "C": (200, 112, 80), "c": (124, 60, 38)})
draw("""
................
................
................
................
.kkk........kkk.
kLlk........klLk
kLk..........kLk
kLkkkkk..kkkkkLk
klkwSSskkwSSsklk
.kwggGsSSwgGGsk.
.kSgGGeSSSGGesk.
.kSGGeesssGeesk.
.ksGeesk.kseesk.
..kssskk.kksssk.
...kkk....kkk...
................""").save(OUT / "item/goggles.png", optimize=True)
draw("""
................
..kkkkkkkkkkkk..
..kwSSSRRSSSsk..
..kSssssssssk...
..kwSSRkkRSSsk..
..kSSSRkkRSSsk..
..kSSsRkkRSssk..
..kCCcRkkRCCck..
..kCccRkkRCcck..
..kSSsRkkRSSsk..
..kSSsk..kSSsk..
..kSSsk..kSSsk..
..kSssk..kSssk..
..kssskk.kssskk.
..kkkkk..kkkkk..
................""").save(OUT / "item/electric_leggings.png", optimize=True)
draw("""
................
................
................
.kkkkk...kkkkk..
.kwSsk...kwSsk..
.kSSsk...kSSsk..
.kSSsk...kSSsk..
.kSSskkk.kSSskkk
.kwSSSSsk.wSSSsk
.kSSSssskSSSssk.
.kkkkkkkkkkkkkkk
..cCcCc..cCcCc..
...cCcC...cCcC..
..cCcCc..cCcCc..
.kkkkkkk.kkkkkk.
................""").save(OUT / "item/spring_boots.png", optimize=True)
draw("""
................
................
...kkkk.........
..kwSSskkk......
..kSSSssSSk.....
..kSSSsskk......
...kSsk.........
..kksskk........
.kwSSSssk.......
.k......k.......
.k......k.......
.k......k.......
.k......k.......
.kSSssssk.......
.kkkkkkkk.......
................""").save(OUT / "item/paint_sprayer.png", optimize=True)
paint = Image.new("RGBA", (16, 16))
for y, row in enumerate(((235, 255, 235, 200, 190, 170), (225, 245, 215, 205, 180, 165), (235, 235, 220, 195, 185, 160), (215, 225, 205, 190, 170, 150))):
    for x, grey in enumerate(row):
        paint.putpixel((2 + x, 9 + y), (grey, grey, grey, 255))
paint.save(OUT / "item/paint_sprayer_paint.png", optimize=True)


ECLIPSE = [(10, 11, 16), (20, 22, 30), (34, 38, 48), (52, 56, 70), (74, 80, 96)]


def powered_suit(ramp, seam, accent, dim, core, pattern):
    """Worn layers for tiered powered armour. pattern is 'volt' (live wires + round chest light) or 'eclipse' (pale gold rim + crescent visor + chest ring + oxygen bottles); 'nova' is the latter with a wide bright visor and a star."""
    first, second = Image.new("RGBA", (64, 32)), Image.new("RGBA", (64, 32))
    visor, bottle, bottle_hi = (14, 18, 28, 255), (88, 106, 122, 255), (148, 174, 194, 255)
    eclipse, nova = pattern != "volt", pattern == "nova"

    def plate(x, y, base=0.30):
        noise = ((x * 7 + y * 13) % 5 - 2) * 0.03
        return (*shade(ramp, base + noise), 255)

    # helmet (layer 1: top 8..15 x 0..7, sides/front/back 0..31 x 8..15)
    for x in range(8, 16):
        for y in range(0, 8):
            border = x in (8, 15) or y in (0, 7)
            if eclipse:
                colour = accent if border and (x in (8, 15) or y == 0) else seam if border else plate(x, y, 0.36)
            else:
                colour = accent if x in (11, 12) and 1 <= y <= 6 else seam if border else plate(x, y, 0.34)
            first.putpixel((x, y), colour)
    for x in range(32):
        for y in range(8, 16):
            if eclipse:
                if nova and 8 <= x <= 15 and 10 <= y <= 12:  # one band of light, brightest in the middle
                    colour = seam if x in (8, 15) else core if y == 11 and 10 <= x <= 13 else accent
                elif 9 <= x <= 14 and 10 <= y <= 13 and not nova:  # dark visor with a crescent of light on the left arc
                    colour = core if (x == 9 and y in (11, 12)) else accent if (x == 10 and y in (10, 13)) else visor
                elif 9 <= x <= 14 and y in (9, 14):
                    colour = seam
                elif y == 8:
                    colour = accent if x % 8 not in (0, 7) else dim
                elif y == 15 or x % 8 == 0:
                    colour = seam
                else:
                    colour = plate(x, y, 0.34 - 0.015 * (y - 8))
            else:
                if 9 <= x <= 14 and y == 11:
                    colour = accent
                elif 9 <= x <= 14 and y in (10, 12):
                    colour = seam
                elif (x < 8 or x >= 16) and y == 11:
                    colour = accent if x % 8 not in (0, 7) else dim
                elif y in (8, 15) or x % 8 == 0:
                    colour = plate(x, y, 0.14)
                else:
                    colour = plate(x, y, 0.32 - 0.015 * (y - 8))
            first.putpixel((x, y), colour)

    # chestplate torso (layer 1: shoulders 20..27 x 16..19, wrap 16..39 x 20..31)
    for x in range(20, 28):
        for y in range(16, 20):
            if eclipse:
                first.putpixel((x, y), accent if y == 16 else plate(x, y, 0.36))
            else:
                first.putpixel((x, y), accent if x in (21, 26) else plate(x, y, 0.36))
    for x in range(16, 40):
        for y in range(20, 32):
            if 20 <= x <= 27:  # front
                if eclipse:
                    if nova and (y in (23, 24) and 21 <= x <= 26 or x in (23, 24) and 21 <= y <= 27):  # a star with four long rays
                        colour = core if x in (23, 24) and y in (23, 24) else accent
                    elif nova and 22 <= x <= 25 and 22 <= y <= 25:
                        colour = dim
                    elif x in (23, 24) and y in (23, 24):
                        colour = seam  # dark centre of the eclipse ring
                    elif (x in (22, 25) and y in (23, 24)) or (x in (23, 24) and y in (22, 25)):
                        colour = core if y <= 23 else accent  # ring of light
                    elif y == 20 or y == 31:
                        colour = accent if 21 <= x <= 26 else dim
                    elif x in (20, 27):
                        colour = seam
                    else:
                        colour = plate(x, y, 0.32)
                else:
                    if x in (23, 24) and y in (23, 24):
                        colour = core
                    elif (x in (22, 25) and y in (23, 24)) or (x in (23, 24) and y in (22, 25)):
                        colour = seam
                    elif (x in (21, 26) and y in (20, 21, 27, 28, 29)) or (x in (22, 25) and y == 22):
                        colour = accent
                    elif y in (20, 31) or x in (20, 27):
                        colour = plate(x, y, 0.16)
                    else:
                        colour = plate(x, y, 0.32)
            elif 32 <= x <= 39:  # back
                if eclipse:
                    if x in (33, 34, 37, 38) and 22 <= y <= 29:  # two small oxygen bottles
                        colour = seam if y in (24, 28) else bottle_hi if x in (33, 37) else bottle
                    elif x in (33, 34, 37, 38) and y == 21:
                        colour = accent  # valves
                    elif y in (20, 31):
                        colour = dim
                    else:
                        colour = plate(x, y, 0.28)
                else:
                    colour = accent if x in (35, 36) and 21 <= y <= 29 else seam if x in (34, 37) and 21 <= y <= 29 else plate(x, y, 0.28)
            else:  # sides
                colour = dim if eclipse and y in (20, 31) else accent if not eclipse and x in (17, 29) and 22 <= y <= 29 else plate(x, y, 0.24)
            first.putpixel((x, y), colour)

    # chestplate arms (layer 1: top 44..47 x 16..19, sleeves 40..55 x 20..29)
    for x in range(44, 48):
        for y in range(16, 20):
            first.putpixel((x, y), accent if eclipse and y == 16 else plate(x, y, 0.42 if y == 16 else 0.32))
    for x in range(40, 56):
        for y in range(20, 30):
            if y in ((21, 28) if eclipse else (22, 28)):
                colour = accent if x % 4 in (1, 2) else dim
            elif y in (20, 29):
                colour = seam
            else:
                colour = plate(x, y, 0.32 - 0.01 * (y - 20))
            first.putpixel((x, y), colour)

    # boots (layer 1: wrap 0..15 x 25..31, sole 8..11 x 16..19)
    for x in range(16):
        for y in range(25, 32):
            if y == (25 if eclipse else 26):
                colour = accent if x % 4 in (1, 2) else dim
            elif eclipse and y == 30:
                colour = dim if x % 4 in (1, 2) else seam
            elif y >= 30:
                colour = seam if (x + y) % 2 == 0 else plate(x, y, 0.14)
            else:
                colour = plate(x, y, 0.34 if y == 25 else 0.26)
            first.putpixel((x, y), colour)
    for x in range(8, 12):
        for y in range(16, 20):
            first.putpixel((x, y), seam)

    # leggings (layer 2: belt 16..39 x 27..31, legs 0..15 x 20..30)
    for x in range(28, 36):
        for y in range(16, 20):
            second.putpixel((x, y), plate(x, y, 0.22))
    for x in range(16, 40):
        for y in range(27, 32):
            if x in (23, 24) and y in (28, 29):
                colour = core if eclipse and y == 28 else accent
            elif y == (28 if eclipse else 29):
                colour = dim if x % 2 == 0 else plate(x, y, 0.22)
            elif y == 27:
                colour = seam
            else:
                colour = plate(x, y, 0.28)
            second.putpixel((x, y), colour)
    for x in range(4, 8):
        for y in range(16, 20):
            second.putpixel((x, y), plate(x, y, 0.26))
    for x in range(16):
        for y in range(20, 31):
            if not eclipse and x == 1 and 21 <= y <= 29:
                colour = accent
            elif eclipse and x in (0, 3) and 21 <= y <= 29:
                colour = dim
            elif y in (25, 26) and 4 <= x <= 7:
                colour = accent if x in (5, 6) and y == 25 else seam
            elif y == 20 or x % 4 == 0:
                colour = plate(x, y, 0.18)
            else:
                colour = plate(x, y, 0.30 - 0.01 * (y - 20))
            second.putpixel((x, y), colour)
    return first, second


for number, layer in enumerate(powered_suit(STEEL, (18, 22, 28, 255), (186, 242, 42, 255), (118, 178, 28, 255), (242, 255, 160, 255), "volt"), 1):
    layer.save(OUT / f"models/armor/volt_layer_{number}.png", optimize=True)
for number, layer in enumerate(powered_suit(ECLIPSE, (8, 9, 13, 255), (246, 220, 136, 255), (176, 146, 74, 255), (255, 248, 206, 255), "eclipse"), 1):
    layer.save(OUT / f"models/armor/eclipse_layer_{number}.png", optimize=True)
COLOURS.update({"k": (18, 22, 28), "d": shade(STEEL, 0.12), "s": shade(STEEL, 0.28), "S": shade(STEEL, 0.48), "w": shade(STEEL, 0.68),
                "v": (118, 178, 28), "V": (186, 242, 42), "L": (242, 255, 160)})
draw("""
................
................
....kkkkkkkk....
...kwSSVVSssk...
..kwSSsVVssddk..
..kSskssssksdk..
..kSVkSssSkVdk..
..kSVkddddkVdk..
..kSkvVVVVvkdk..
..kSkkvvvvkkdk..
..kSsskkkkssdk..
..kSSsk..ksddk..
...kssk..kddk...
....kkk..kkk....
................
................""").save(OUT / "item/volt_helmet.png", optimize=True)
draw("""
................
..kkkk....kkkk..
.kwSSsk..ksSSdk.
kwwSSSVkkVSSSddk
kwSSskVssVkssddk
kSSsskVkkVssdddk
kSsskSkLLkSksddk
.kkkksVLLVskkkk.
...kSsVkkVsdk...
...kSssvvssdk...
...kSVksskVdk...
...kSVsSSsVdk...
...kSsskkssdk...
...kssddddsdk...
....kkkkkkkk....
................""").save(OUT / "item/volt_chestplate.png", optimize=True)
draw("""
................
..kkkkkkkkkkkk..
..kwSSsVVsSSdk..
..kSSskvvksddk..
..kSVsskkssVdk..
..kSVSk..kSVdk..
..kSssk..ksddk..
..kSVSk..kSVdk..
..kwVsk..kSVdk..
..kSVsk..ksVdk..
..kSssk..ksddk..
..kSSsk..ksddk..
..kSVsk..ksVdk..
..kssdk..kdddk..
..kkkkk..kkkkk..
................""").save(OUT / "item/volt_leggings.png", optimize=True)
draw("""
................
................
................
..kkkk....kkkk..
..kwSk....kSdk..
..kVVk....kVVk..
..kSSk....kSdk..
..kSVk....kVdk..
.kwSSk....kSddk.
kwwSSk....kSSddk
kSVSSk....kSSVdk
kSvvSk....kSvvdk
kssssk....kddddk
kkkkkk....kkkkkk
................
................""").save(OUT / "item/volt_boots.png", optimize=True)

COLOURS.update({"k": (8, 9, 13), "d": (18, 20, 28), "s": (32, 36, 46), "S": (50, 56, 70), "u": (12, 16, 26),
                "g": (176, 146, 74), "G": (246, 220, 136), "L": (255, 248, 206), "b": (92, 114, 132), "B": (156, 184, 204)})
draw("""
................
................
....kGGGGGGk....
...kGSSssSSgk...
..kGSssddssSgk..
..kSskkkkkksdk..
..kSkGLLuuukdk..
..kSkGLuuuukdk..
..kSkGLuuuukdk..
..kSkGLLuuukdk..
..kSskkkkkksdk..
..kssgddddgsdk..
...kssddddsdk...
....kkkkkkkk....
................
................""").save(OUT / "item/eclipse_helmet.png", optimize=True)
draw("""
................
..kGGk....kGGk..
.kGSskkBBkksSgk.
kGSssSsbbsSssSgk
kSssddkkkkddssdk
kSssdkGLLGkdsddk
kssdkGLddLGkdddk
.kkkkGLddLGkkkk.
...ksdGLLGddk...
...kSsdkkdsdk...
...kSssddssdk...
...kGSsddsSgk...
...kssddddsdk...
...kgGGGGGGgk...
....kkkkkkkk....
................""").save(OUT / "item/eclipse_chestplate.png", optimize=True)
draw("""
................
..kkkkkkkkkkkk..
..kGGGGLLGGGGk..
..kSssddddssdk..
..kGSsskkssSgk..
..kGssk..ksdgk..
..kSsdk..kdddk..
..kGssk..ksdgk..
..kGLGk..kGLGk..
..kSsdk..kdddk..
..kGssk..ksdgk..
..kSsdk..kdddk..
..kSsdk..kdddk..
..kgGGk..kGGgk..
..kkkkk..kkkkk..
................""").save(OUT / "item/eclipse_leggings.png", optimize=True)
draw("""
................
................
................
..kkkk....kkkk..
..kGGk....kGGk..
..kSsk....ksdk..
..kSdk....kddk..
..kGsk....ksgk..
.kGSsk....ksSgk.
kGLSsk....ksSLgk
kSssdk....kddsdk
ksdddk....kddddk
kGGGGk....kGGGGk
kkkkkk....kkkkkk
................
................""").save(OUT / "item/eclipse_boots.png", optimize=True)

# the Nova Suit: the Eclipse Suit's cut in niobium with violet light, and its own visor and star
NOVA_LIGHT = {"g": (134, 54, 172), "G": (214, 104, 246), "L": (255, 226, 255)}
for number, layer in enumerate(powered_suit([(22, 24, 48), (44, 50, 92), (74, 86, 138), (110, 126, 180), (156, 174, 216)], (14, 14, 32, 255), (*NOVA_LIGHT["G"], 255), (*NOVA_LIGHT["g"], 255), (*NOVA_LIGHT["L"], 255), "nova"), 1):
    layer.save(OUT / f"models/armor/nova_layer_{number}.png", optimize=True)
NOVA = {COLOURS[letter]: colour for letter, colour in (NOVA_LIGHT | {"k": (14, 14, 32), "d": (44, 50, 92), "s": (80, 92, 146), "S": (124, 142, 196), "u": (214, 104, 246), "b": (92, 114, 132), "B": (156, 184, 204)}).items()}
for piece in ("helmet", "chestplate", "leggings", "boots"):
    im = Image.open(OUT / f"item/eclipse_{piece}.png").convert("RGBA")
    for x in range(16):
        for y in range(16):
            r, g, b, a = im.getpixel((x, y))
            if a:
                im.putpixel((x, y), (*NOVA[r, g, b], a))
    if piece == "chestplate":
        for x in range(5, 11):  # a star with four rays in place of the ring
            for y in range(5, 11):
                ray, middle = x in (7, 8) or y in (7, 8), x in (7, 8) and y in (7, 8)
                corner = x in (6, 9) and y in (6, 9)
                im.putpixel((x, y), (*(NOVA_LIGHT["L" if middle else "G" if ray else "g"] if ray or corner else (44, 50, 92)), 255))
    im.save(OUT / f"item/nova_{piece}.png", optimize=True)

# the Zero-G Chestplate: the Nova Chestplate in white, to stand out from the rest of the suit
WHITE = [(104, 110, 138), (158, 164, 190), (206, 210, 226), (234, 236, 244), (252, 252, 255)]
powered_suit(WHITE, (44, 46, 72, 255), (*NOVA_LIGHT["G"], 255), (*NOVA_LIGHT["g"], 255), (*NOVA_LIGHT["L"], 255), "nova")[0].save(OUT / "models/armor/zero_g_layer_1.png", optimize=True)
im = Image.open(OUT / "item/nova_chestplate.png").convert("RGBA")
TO_WHITE = {(14, 14, 32): (44, 46, 72), (44, 50, 92): (118, 124, 152), (80, 92, 146): (178, 184, 206), (124, 142, 196): (232, 236, 246)}
for x in range(16):
    for y in range(16):
        *colour, a = im.getpixel((x, y))
        im.putpixel((x, y), (*TO_WHITE.get(tuple(colour), colour), a))
im.save(OUT / "item/zero_g_chestplate.png", optimize=True)
