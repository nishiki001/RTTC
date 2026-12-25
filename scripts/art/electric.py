#!/usr/bin/env python3
"""The electric machines: riveted steel plates with something to look at in front, cables, and the one screen they share.
Usage: scripts/art/electric.py <programmer_art.zip>"""
import math
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw

from ramps import BRONZE, COBALT, COPPER, GOLD, IRON, LITHIUM, NIOBIUM, NEODYMIUM, SODIUM, STEEL, TIN, TITANIUM, URANIUM, shade, tinted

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


def draw(rows, onto=None, colours=None):
    im = onto.copy() if onto else Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        assert len(row) == 16, (y, row)
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*(colours or COLOURS)[c], 255))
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

COOLING_TOWER = """
................
.....TTTTTT.....
....TtTTTTtT....
.....TTTTTT.....
...ktttttttk....
...kTttttsSk....
....kTttsSk.....
....kTttsSk.....
....kTttsSk.....
...kTtttsSSk....
...kTtttsSSk....
..kTttttssSSk...
..kkkkkkkkkkk...
..kddddddddk....
................
................"""
WET = {**COLOURS, "d": (64, 132, 232)}
for name, colours in (("cooling_tower_front", COLOURS), ("cooling_tower_front_on", WET)):
    rows = COOLING_TOWER if colours is WET else COOLING_TOWER.replace("TtTTTTtT", "........").replace(".....TTTTTT.....", "." * 16)
    save(draw(rows, CASING, colours), name)

EVAPORATOR = """
................
.......y........
...y...y...y....
....y.yyy.y.....
.....yYYYy......
..yyyyYYYyyyy...
.....yYYYy......
....y.yyy.y.....
................
..kkkkkkkkkkkk..
..kmddddddddmk..
..kmwdwwdwdwmk..
..kmmmmmmmmmmk..
..kkkkkkkkkkkk..
................
................"""
DULL = {**COLOURS, "y": (150, 132, 84), "Y": (176, 156, 98), "d": (92, 122, 132), "w": (150, 160, 160), "m": (176, 158, 128)}
for name, colours in (("evaporator_front", DULL), ("evaporator_front_on", {**DULL, "y": (244, 190, 50), "Y": (255, 236, 130), "d": (116, 186, 200), "w": (244, 250, 250)})):
    save(draw(EVAPORATOR, CASING, colours), name)

SOLAR_TOWER = """
................
.kkkkkkkkkkkkkk.
.kddddddddddddk.
.kdddddYYdddddk.
.kddddyYYyddddk.
.kdddddwwdddddk.
.kdddddwwdddddk.
.kdydddwwdddydk.
.kddydwwwwdyddk.
.kdddywwwwydddk.
.kddddwwwwddddk.
.kSSddwwwwddSSk.
.kdSSdwwwwdSSdk.
.kddddwwwwddddk.
.kkkkkkkkkkkkkk.
................"""
for name, colours in (("solar_tower_front", {**COLOURS, "d": (34, 44, 62), "y": (34, 44, 62), "Y": (70, 74, 82)}), ("solar_tower_front_on", {**COLOURS, "d": (74, 122, 170)})):
    save(draw(SOLAR_TOWER, CASING, colours), name)

GEOTHERMAL_WELL = """
................
.......kk.......
......kssk......
.....ks..sk.....
.....k.ww.k.....
....ks.ww.sk....
....k..ww..k....
...ks..ww..sk...
...k...ww...k...
..kkkkkwwkkkkk..
..kbbbbwwbbbbk..
..kbBbbwwbBbbk..
..kbbbbwwbbbbk..
..krrRyYYyRrrk..
..kkkkkkkkkkkk..
................"""
for name, colours in (("geothermal_well_front", {**COLOURS, "r": (70, 40, 34), "R": (92, 52, 40), "y": (112, 66, 46), "Y": (128, 78, 52)}), ("geothermal_well_front_on", COLOURS)):
    save(draw(GEOTHERMAL_WELL, CASING, colours), name)

fins, lid, pipe = (Image.new("RGBA", (16, 16)) for _ in range(3))
for y in range(16):
    for x in range(16):
        edge = min(x, y, 15 - x, 15 - y)
        fins.putpixel((x, y), (*(shade(COPPER, 0.3) if edge == 0 else shade(COPPER, (0.9, 0.65, 0.2)[y % 3])), 255))
        hole = max(abs(x - 7.5), abs(y - 7.5))
        lid.putpixel((x, y), (*(BLACK if hole < 3 else shade(STEEL, 0.8) if hole < 4 else fins.getpixel((x, y))[:3]), 255))
        round_ = 1 - abs(x - 6) / 11
        pipe.putpixel((x, y), (*(shade(COPPER, 0.4 + 0.4 * round_) if y % 8 in (3, 4) else shade(STEEL, 0.15 + 0.75 * round_)), 255))
save(fins, "heat_exchanger")
save(lid, "heat_exchanger_top")
save(pipe, "well_pipe")

mirror = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        edge, glare = min(x, y, 15 - x, 15 - y), (x + y) % 16
        mirror.putpixel((x, y), (*((92, 98, 106) if edge == 0 else (206, 212, 220) if edge == 1 and (x == 1 or y == 1) else (140, 148, 158) if edge == 1
                else (236, 248, 252) if glare in (4, 5, 7) else (190 - 2 * y, 220 - 2 * y, 236 - y)), 255))
save(mirror, "mirror")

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
# turbine rotors: eight bent blades around a hub
for metal, ramp in (("bronze", BRONZE), ("steel", STEEL), ("titanium", TITANIUM)):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            far = math.hypot(x - 7.5, y - 7.5)
            turn = (math.atan2(y - 7.5, x - 7.5) / math.tau * 8 + far * 0.12) % 1
            if far < 1.5:
                im.putpixel((x, y), (*COLOURS["k"], 255))
            elif far < 3.2:
                im.putpixel((x, y), (*shade(IRON, 0.8 if x + y < 15 else 0.45), 255))
            elif far < 8 and turn < 0.72:
                im.putpixel((x, y), (*shade(ramp, 0.12 if far > 7.2 else 0.95 - turn), 255))
    save(im, f"{metal}_rotor", "item")
# better dynamos have a ring and two bands in the colour of their magnets
MAGNET = """
................
.kkkk......kkkk.
kwwIk......kIwwk
kwIik......kiIwk
kkkkk......kkkkk
kMMmk......kmMMk
kMMmk......kmMMk
kMMmk......kmMMk
kMMmmk....kmmMMk
kLMMmmkkkkmmMMLk
.kLMMmmmmmmMMLk.
.kLLMMMMMMMMLLk.
..kkLLMMMMLLkk..
....kkLLLLkk....
......kkkk......
................"""
for metal, ramp in (("cobalt", COBALT), ("neodymium", NEODYMIUM)):
    COLOURS |= {"m": shade(ramp, 0.4), "M": shade(ramp, 0.65), "L": shade(ramp, 0.85)}
    save(draw(MAGNET), f"{metal}_magnet", "item")
    for part, rows in (("front", range(16)), ("side", (4, 5, 10, 11))):
        im = Image.open(OUT / f"block/dynamo_{part}.png").convert("RGBA")
        for y in rows:
            for x in range(16):
                r, g, b, _ = im.getpixel((x, y))
                if r > b + 30:
                    im.putpixel((x, y), (*shade(ramp, (r + g + b) / 600), 255))
        save(im, f"{metal}_dynamo_{part}")

# a superconductor is a black ceramic in thin bands, with frost on it
SUPERCONDUCTOR = [(16, 18, 34), (34, 40, 66), (52, 72, 104), (84, 132, 160), (146, 208, 222), (226, 250, 252)]
for metal, ramp in (("copper", COPPER), ("gold", GOLD), ("superconducting", SUPERCONDUCTOR)):
    winding = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            level = (0.3, 0.6, 0.9, 0.55)[y % 4] - (0.2 if x in (0, 15) else 0) + 0.06 * ((x * 5 + y // 4 * 3) % 4 == 0)
            winding.putpixel((x, y), (*shade(ramp, max(0, level)), 255))
    save(winding, f"{metal}_winding")
    top = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            ring = int(max(abs(x - 7.5), abs(y - 7.5)))
            colour = shade(IRON, 0.75 if x + y < 14 else 0.45) if ring < 3 else shade(ramp, (0.3, 0.85, 0.5)[ring % 3] - (0.15 if x + y > 16 else 0))
            top.putpixel((x, y), (*colour, 255))
    save(top, f"{metal}_winding_top")
KNOB = """
................
................
................
.....nnnnnn.....
....nBBBBBbn....
...nBrrrrrrbn...
...nBrooookbn...
...nBroCCckbn...
...nBroCCckbn...
...nBroccckbn...
...nBrkkkkkbn...
....nbbbbbbn....
.....nnnnnn.....
................
................
................"""
COLOURS |= {"r": (92, 40, 24), "B": (176, 92, 66), "b": (124, 58, 40), "n": (60, 26, 18)}
save(draw(KNOB, CASING), "power_terminal")
save(draw("""
................
................
................
...oC......oC...
...oC......oC...
...oC.nBbn.oC...
...oC.BoCb.oC...
...oC.BCcb.oC...
...oC.nbbn.oC...
...cc......cc...
................
.....yyyyyy.....
.....k.kk.k.....
.....yyyyyy.....
................
................""", CASING), "transformer_front")
save(draw("""
................
..kkkkkkkkkkkk..
..kTTkTTkTTkRk..
..kTTkTTkTTkRk..
..kkkkkkkkkkkk..
....kkkkkkkk....
...kTTTTTTTTk...
...kTkkkkeeTk...
...kTTTTTTTTk...
....kkkkkkkk....
.........y......
.........yy.....
...yyyyyyyyy....
.........yy.....
.........y......
................""", CASING), "electricity_meter_front")
CERAMIC = [(40, 22, 14), (70, 40, 26), (100, 60, 38), (132, 84, 54), (166, 112, 74)]
line = CASING.copy()  # rings of ceramic around the contact
for y in range(16):
    for x in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if far < 6.1:
            line.putpixel((x, y), (*(COLOURS["o"] if far < 1.5 else COLOURS["c"] if far < 2.2 else CERAMIC[max(0, (0, 4, 2, 0, 3)[int(far) % 5] - (1 if x + y > 16 else 0))]), 255))
save(line, "line_transformer_top")
for name, up in (("line_transformer", False), ("line_transformer_up", True)):
    im = CASING.copy()  # three thick coils, and the light above them
    for y in range(4, 14):
        for x in range(1, 14):
            im.putpixel((x, y), (*(COLOURS["k"] if x % 4 == 1 or y in (4, 13) else shade(COPPER, (0.35, 0.8)[y % 2] - (0.2 if x % 4 == 0 else 0))), 255))
    for x in (7, 8):
        im.putpixel((x, 2), (*(COLOURS["R"] if up else COLOURS["G"]), 255))
    save(im, name)
for name, up in (("transformer", False), ("transformer_up", True)):
    im = CASING.copy()
    for y in range(3, 13):
        for x in range(3, 13):
            wire = x < 7 or x > 8
            im.putpixel((x, y), (*(shade(COPPER, (0.35, 0.8)[y % 2] - (0.15 if x in (6, 12) else 0)) if wire else COLOURS["d"]), 255))
    for x in range(3, 13):
        for y in (2, 13):
            im.putpixel((x, y), (*COLOURS["d"], 255))
    for x in (7, 8):
        im.putpixel((x, 7), (*(COLOURS["R"] if up else COLOURS["G"]), 255))
        im.putpixel((x, 8), (*(COLOURS["e"] if up else COLOURS["g"]), 255))
    save(im, name)
im = CASING.copy()
for y in range(16):
    for x in range(16):
        r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if r < 7.3:
            colour = (shade(STEEL, 0.55) if x + y < 15 else shade(STEEL, 0.4)) if r < 3 else BLACK if r < 3.8 else COLOURS["o" if (x + 2 * y) % 5 < 2 else "C"] if r < 6.5 else COLOURS["k"]
            im.putpixel((x, y), (*colour, 255))
save(im, "alternator_front")
save(draw("""
................
................
.......yy.......
......yYy.......
.....yYy........
....yYYyyy......
.....yyYYy......
......yYy.......
.....yYy........
.....yy.........
................
..oCoCoCoCoCoC..
..cccccccccccc..
..oCoCoCoCoCoC..
................
................""", CASING), "tesla_coil")
for name, light, dark in (("power_switch", "G", "g"), ("power_switch_off", "R", "e")):
    save(draw(f"""
................
................
................
....SSSSSSSS....
...SSSSSSSSss...
...S{light}{light}{dark}SkkSss...
...S{light}{dark}{dark}SwkSss...
...SSSSSwwSss...
...SSSSSkkSss...
...SSSSSkkSss...
...SSSSSSSSss...
...SSSSSSSSss...
....ssssssss....
................
................
................""", CASING), name)

COLOURS |= {"r": (150, 32, 16), "b": (70, 52, 34), "B": (108, 82, 52), "n": (46, 36, 28)}
im = CASING.copy()
for y in range(3, 13):
    for x in range(1, 15):
        im.putpixel((x, y), (*shade(STEEL, (0.15, 0.55, 0.85)[y % 3]), 255))
for y, row in enumerate(["..yy", ".yy.", "yyyy", ".yy.", "yy.."]):
    for x, c in enumerate(row):
        if c == "y":
            im.putpixel((6 + x, 5 + y), (*COLOURS["y"], 255))
save(im, "electric_motor")
save(draw("""
................
.yykkyykkyykkyy.
.kyykkyykkyykky.
................
......SSSS......
......swwS......
.....dSwSSd.....
.....kssSSk.....
......kwSk......
......ksSk......
.......ks.......
.......kk.......
................
.yykkyykkyykkyy.
.kyykkyykkyykky.
................""", CASING), "quarry_front")
save(draw("""
................
.yykkyykkyykkyy.
.kyykkyykkyykky.
................
...kkkkkkkkkk...
...kBBBkkBBBk...
...kBbBkkBbBk...
...kBBBkkBBBk...
...kkkkkkkkkk...
...kBBBkkyyyk...
...kBbBkkyYyk...
...kBBBkkyyyk...
...kkkkkkkkkk...
................
.yykkyykkyykkyy.
................""", CASING), "filler_front")
COLOURS |= {"Z": (30, 62, 132), "z": (190, 208, 240)}
save(draw("""
................
.yykkyykkyykkyy.
.kyykkyykkyykky.
................
...kkkkkkkkkk...
...kZZZZZZZZk...
...kZzzzzzzZk...
...kZzZZZZzZk...
...kZzZzzzzZk...
...kZzZzZZzZk...
...kZzzzZZzZk...
...kZZZZZZZZk...
...kkkkkkkkkk...
................
.yykkyykkyykkyy.
................""", CASING), "builder_front")
panel = Image.new("RGBA", (16, 16))
CELL = [(22, 30, 74), (34, 50, 118), (52, 80, 164), (110, 146, 214)]
for y in range(16):
    for x in range(16):
        cx, cy = x % 8, y % 8
        colour = shade(STEEL, 0.8 if x in (0, 15) or y in (0, 15) else 0.55) if x in (0, 15) or y in (0, 15) or cx in (0, 7) and 0 < x < 15 or cy in (0, 7) and 0 < y < 15 else CELL[3 if cx + cy == 5 else 2 if cx + cy in (4, 6) else 0 if cx == 3 or cy == 4 else 1]
        panel.putpixel((x, y), (*colour, 255))
save(panel, "solar_panel_top")
moon = panel.copy()
for y in range(16):  # the same with cells of silver
    for x in range(16):
        c = panel.getpixel((x, y))[:3]
        if c in CELL:
            moon.putpixel((x, y), (*((48, 40, 74), (92, 84, 124), (150, 144, 178), (226, 224, 240))[CELL.index(c)], 255))
save(moon, "moon_panel_top")
side = CASING.copy()
for x in range(16):  # only the lowest 6 rows show
    for y, level in ((10, 0.9), (11, 0.6), (12, 0.6), (13, 0.55), (14, 0.5), (15, 0.25)):
        side.putpixel((x, y), (*shade(STEEL, level - (0.25 if x % 4 == 1 and 10 < y < 15 else 0)), 255))
save(side, "solar_panel_side")
inverter = CASING.copy()
for y in range(4, 12):
    for x in range(2, 14):
        edge = x in (2, 13) or y in (4, 11)
        inverter.putpixel((x, y), (*(shade(STEEL, 0.2) if edge else (16, 36, 26)), 255))
for x, y in enumerate((8, 7, 6, 6, 7, 8, 9, 9, 8, 7)):
    inverter.putpixel((x + 3, y), (*COLOURS["G"], 255))
for x in range(4, 12, 3):
    inverter.putpixel((x, 13), (*COLOURS["y"], 255))
    inverter.putpixel((x + 1, 13), (*COLOURS["y"], 255))
save(inverter, "inverter")
frame = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        yellow = (x + y) % 8 < 4
        level = 1 - 0.18 * ((x * 7 + y * 13) % 5 == 0) - (0.2 if (x + y) % 4 == 3 else 0)
        frame.putpixel((x, y), (*(round(c * level) for c in ((236, 180, 40) if yellow else (52, 50, 54))), 255))
save(frame, "quarry_frame")
mark = vanilla("redstone_torch")
for y in range(16):
    for x in range(16):
        r, g, b, a = mark.getpixel((x, y))
        if a and r > 1.6 * g:
            mark.putpixel((x, y), (g // 2, (r + g) // 3, r, a))
save(mark, "landmark")

# what no explosion breaks: steel bars in stone and in glass
stone, glass = vanilla("stone"), vanilla("glass")
for i in range(16):
    for x, y, level in ((i, 0, 0.75), (0, i, 0.75), (i, 15, 0.3), (15, i, 0.3)):
        stone.putpixel((x, y), (*shade(STEEL, level), 255))
        glass.putpixel((x, y), (*shade(STEEL, level), 255))
for corner in ((2, 2), (13, 2), (2, 13), (13, 13)):
    stone.putpixel(corner, (*shade(STEEL, 1), 255))
    stone.putpixel((corner[0], corner[1] + 1), (*shade(STEEL, 0.1), 255))
for i in range(1, 15):
    for x, y in ((i, 7), (7, i)):
        glass.putpixel((x, y), (*shade(STEEL, 0.55), 255))
save(stone, "reinforced_stone")
save(glass, "reinforced_glass")
rim = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        level = 214 + (x * 7 + y * 5) % 3 * 8
        rim.putpixel((x, y), (level - 14, level, level + 4, 255))
save(rim, "hardened_glass")
for on in (False, True):
    anchor = vanilla("obsidian")
    for i in range(16):
        for x, y, level in ((i, 0, 0.8), (0, i, 0.8), (i, 15, 0.3), (15, i, 0.3)):
            if min(max(x, 15 - x), max(y, 15 - y)) > 11:  # golden corners
                anchor.putpixel((x, y), (*shade(GOLD, level), 255))
    pearl = vanilla("ender_pearl", "item")
    for x in range(16):
        for y in range(16):
            r, g, b, a = pearl.getpixel((x, y))
            if a:
                anchor.putpixel((x, y), (min(255, round(r * 1.5 + 30)), min(255, round(g * 1.3 + 30)), min(255, round(b * 1.4 + 30)), 255) if on else (r // 2, g // 2, b // 2, 255))
    save(anchor, "world_anchor" + ("_on" if on else ""))

REACTOR = tinted(CASING, STEEL, 0.18, 0.62)
for x, y in ((7, 2), (8, 2), (7, 13), (8, 13), (2, 7), (2, 8), (13, 7), (13, 8)):
    REACTOR.putpixel((x, y), (*shade(STEEL, 0.1), 255))
save(REACTOR, "reactor_casing")
for on, name in ((False, "reactor_front"), (True, "reactor_front_on")):
    im = REACTOR.copy()
    for y in range(3, 13):
        for x in range(3, 13):
            if (x in (3, 12)) + (y in (3, 12)) == 2:
                continue
            dx, dy = x - 7.5, y - 7.5
            far = (dx * dx + dy * dy) ** 0.5
            angle = (math.degrees(math.atan2(dy, dx)) + 360) % 360
            blade = 1.9 < far < 4.9 and (angle < 30 or angle > 330 or 90 < angle < 150 or 210 < angle < 270)
            dot = far < 1
            im.putpixel((x, y), (*(BLACK if blade or dot else (252, 220, 60) if on else (190, 148, 32)), 255))
    if on:
        for x in range(5, 11):
            im.putpixel((x, 14), (*COLOURS["G"], 255))
    save(im, name)
save(draw("""
................
................
.....kkkkkk.....
...kkIkSSkIkk...
...kSkIkkIkSk...
..kSSkkIIkkSSk..
..kIkSkIIkSkIk..
..kkIIIYYIIIkk..
..kkIIIYYIIIkk..
..kIkSkIIkSkIk..
..kSSkkIIkkSSk..
...kSkIkkIkSk...
...kkIkSSkIkk...
.....kkkkkk.....
................
................""", CASING), "steam_turbine_front")
save(draw("""
................
................
.....kkkkkk.....
...kkddddddkk...
...kddTTddddk...
..kdddTTdddddk..
..kdddTTdddddk..
..kddddTTddddk..
..kddddTTTTTdk..
..kdddTTdTTTdk..
..kddTTddddddk..
...kTTTddddkk...
...kkTddddkk....
.....kkkkkk.....
................
................""", CASING), "wind_turbine_front")
COLOURS |= {"q": (47, 84, 196), "u": (140, 176, 244)}  # water
save(draw("""
................
................
.....kkkkkk.....
...kkSSSSSSkk...
...kSSSSSSSSk...
..kSSSSSSSSSSk..
..kSqSSqSSqSSk..
..kqqqqqqqqqqk..
..kuqquqquqquk..
..kquuquuquuqk..
..kqqqqqqqqqqk..
...kqqqqqqqqk...
...kkqqqqqqkk...
.....kkkkkk.....
................
................""", CASING), "water_turbine_front")
for name, ramp, band in (("reactor_fuel_rod", URANIUM, 0.7), ("reactor_channel", COPPER, 0.35), ("reactor_reflector", STEEL, 0.2)):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            level = band + 0.3 * (1 - abs(x - 7.5) / 3) if 5 <= x <= 10 else band
            colour = shade(STEEL, 0.55 if y in (0, 15) else 0.3) if y in (0, 1, 14, 15) else (90, 130, 240) if name == "reactor_channel" and y % 4 < 2 else shade(ramp, level)
            im.putpixel((x, y), (*colour, 255))
    save(im, name)


def rod(inside, caps, wide=2):
    """An item like a rod from the lower left to the upper right."""
    im = Image.new("RGBA", (16, 16))
    for i in range(2, 14):
        for w in range(-wide - 1, wide + 2):
            for x, y in ((i + (w + 20) // 2 - 10, 15 - i + (w + 21) // 2 - 10),):
                if 0 <= x < 16 and 0 <= y < 16:
                    end = i in (2, 3, 12, 13)
                    edge = abs(w) == wide + 1 or i in (2, 13)
                    im.putpixel((x, y), (*(BLACK if edge else shade(caps, 0.75 if w < 0 else 0.45) if end else inside(i, w)), 255))
    return im


save(rod(lambda i, w: shade(URANIUM, 0.95 if w < 0 else 0.75 if w == 0 else 0.5), STEEL), "fuel_rod", "item")
save(rod(lambda i, w: shade(STEEL, 0.2 if w else 0.3), STEEL), "empty_fuel_rod", "item")
save(rod(lambda i, w: (98, 140, 250) if i % 3 == 0 else shade(COPPER, 0.8 if w < 0 else 0.5), COPPER), "coolant_channel", "item")
save(draw("""
................
................
..kkkkkkkkkkkk..
..kSSSSSSSSSsk..
..kSnnnnnnnnsk..
..kSnkkkkkknsk..
..kSnkddddknsk..
..kSnkdkkdknsk..
..kSnkdkkdknsk..
..kSnkddddknsk..
..kSnkkkkkknsk..
..kSnnnnnnnnsk..
..kssssssssssk..
..kkkkkkkkkkkk..
................
................""".replace("n", "t")), "neutron_reflector", "item")

for on in (False, True):
    COLOURS |= {"P": (120, 230, 214) if on else (30, 84, 82), "p": (52, 158, 150) if on else (22, 58, 58), "Q": (226, 255, 248) if on else (44, 112, 108)}
    suffix = "_on" if on else ""
    save(draw("""
................
.kkkkkkkkkkkkkk.
.kpppppkkpppppk.
.kpkkkkppkkkkpk.
.kpkPPPPPPPPkpk.
.kpkPppppppPkpk.
.kpkPpQQQQpPkpk.
.kkpPpQQQQpPpkk.
.kkpPpQQQQpPpkk.
.kpkPpQQQQpPkpk.
.kpkPppppppPkpk.
.kpkPPPPPPPPkpk.
.kpkkkkppkkkkpk.
.kpppppkkpppppk.
.kkkkkkkkkkkkkk.
................""", CASING), f"teleporter{suffix}_top")
    save(draw("""
................
................
................
................
................
.kkkkkkkkkkkkkk.
.kPPPPPPPPPPPPk.
.kppppppppppppk.
.kkkkkkkkkkkkkk.
................
................
................
................
................
................
................""", CASING), f"teleporter{suffix}_side")
save(draw("""
................
................
...........kkk..
..........kPPQk.
.........kpPPPk.
.........kppPPk.
........kSkppk..
.......kwskkk...
......kwsk......
.....kSsk.......
....kSsk........
...kBok.........
..kBok..........
..kbk...........
...k............
................"""), "linking_tool", "item")

for on in (False, True):
    COLOURS |= {"P": (120, 180, 255) if on else (36, 56, 100), "p": (60, 104, 220) if on else (26, 38, 72), "Q": (232, 244, 255) if on else (60, 88, 140)}
    suffix = "_on" if on else ""
    save(draw("""
................
................
.....kkkkkk.....
...kkppppppkk...
...kpPPPPPPpk...
..kpPPkkkkPPpk..
..kpPkkQQkkPpk..
..kpPkQQQQkPpk..
..kpPkQQQQkPpk..
..kpPkkQQkkPpk..
..kpPPkkkkPPpk..
...kpPPPPPPpk...
...kkppppppkk...
.....kkkkkk.....
................
................""", CASING), f"force_field_projector{suffix}_top")
    save(draw("""
................
.kkkkkkkkkkkkkk.
.kPPPPPPPPPPPPk.
.kkkkkkkkkkkkkk.
................
....kkkkkkkk....
....kpkppkpk....
....kpkppkpk....
....kPkPPkPk....
....kPkPPkPk....
....kpkppkpk....
....kpkppkpk....
....kkkkkkkk....
................
................
................""", CASING), f"force_field_projector{suffix}_side")
field = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        line = x == y or x == 15 - y  # diamonds
        field.putpixel((x, y), (150, 205, 255, 200) if line else (70, 130, 240, 40))
save(field, "force_field")
dome = Image.new("RGBA", (32, 32))
for dome_x in range(32):
    for dome_y in range(32):
        rib = dome_x in (0, 31) or dome_y in (0, 31)
        dome.putpixel((dome_x, dome_y), (190, 236, 255, 200) if rib else (120, 196, 255, 54 + (dome_x * 7 + dome_y * 3) % 5 * 3))
save(dome, "air_dome")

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
light, dark, darker, middle = shade(STEEL, 1), shade(STEEL, 0.4), shade(STEEL, 0.1), shade(STEEL, 0.55)
plate = tinted(vanilla("iron_block"), STEEL, 0.82, 0.86)


def slot(x, y, size=18):
    d.rectangle((x, y, x + size - 1, y + size - 1), fill=middle)
    d.line((x, y, x + size - 2, y), fill=darker)
    d.line((x, y, x, y + size - 2), fill=darker)
    d.line((x + size - 1, y + 1, x + size - 1, y + size - 1), fill=light)
    d.line((x + 1, y + size - 1, x + size - 1, y + size - 1), fill=light)


def screen(height):
    """With the player's inventory at the bottom. slot() draws on the last one."""
    global d
    gui = Image.new("RGBA", (256, 256))
    for y in range(height):
        for x in range(W):
            gui.putpixel((x, y), plate.getpixel((x % 16, y % 16)))
    d = ImageDraw.Draw(gui)
    d.rectangle((0, 0, W - 1, height - 1), outline=darker)
    d.rectangle((1, 1, W - 2, height - 2), outline=dark)
    d.line((1, 1, W - 3, 1), fill=light)
    d.line((1, 1, 1, height - 3), fill=light)
    for x, y in ((4, 4), (W - 6, 4), (4, height - 6), (W - 6, height - 6), (4, height - 88), (W - 6, height - 88)):
        d.rectangle((x, y, x + 1, y + 1), fill=light)
        d.line((x, y + 2, x + 1, y + 2), fill=darker)
    for p in ((0, 0), (W - 1, 0), (0, height - 1), (W - 1, height - 1)):
        gui.putpixel(p, (0, 0, 0, 0))
    for row in range(3):
        for column in range(9):
            slot((W - 162) // 2 + column * 18, height - 83 + row * 18)
    for column in range(9):
        slot((W - 162) // 2 + column * 18, height - 25)
    return gui


gui = screen(H)
plain = gui.copy()
slot(55, 34)
slot(111, 30, 26)
d.rectangle((24, 19, 37, 68), fill=darker)  # the gauge
d.rectangle((23, 18, 38, 69), outline=dark)
gui.save(OUT / "gui/electric_machine.png", optimize=True)
gui.crop((55, 34, 73, 52)).save(OUT / "gui/sprites/electric/slot.png", optimize=True)  # for what only some machines have

d = ImageDraw.Draw(plain)
slot(25, 34)
slot(133, 34)
d.rectangle((75, 19, 100, 68), fill=darker)
d.rectangle((74, 18, 101, 69), outline=dark)
d.rectangle((82, 15, 93, 18), fill=shade(COPPER, 0.6))
d.line((82, 15, 93, 15), fill=shade(COPPER, 0.95))
plain.save(OUT / "gui/accumulator.png", optimize=True)

# the workbench is made of planks
steel = light, dark, darker, middle, plate
planks = vanilla("oak_planks")
light, dark, darker, middle = (222, 190, 130), (104, 80, 44), (52, 38, 20), (150, 120, 74)
average = tuple(sum(p[c] for p in planks.get_flattened_data()) // 256 for c in range(3))
plate = Image.blend(planks, Image.new("RGBA", (16, 16), (*average, 255)), 0.6)  # calm enough to read on
gui = screen(H)
for i in range(9):
    slot(29 + i % 3 * 18, 16 + i // 3 * 18)
slot(119, 30, 26)
gui.save(OUT / "gui/automatic_workbench.png", optimize=True)
light, dark, darker, middle, plate = steel
(OUT / "gui/sprites/workbench").mkdir(parents=True, exist_ok=True)
for name, back in (("clear", (150, 120, 74)), ("clear_highlighted", (196, 164, 108))):
    im = Image.new("RGBA", (12, 12), (*back, 255))
    ImageDraw.Draw(im).rectangle((0, 0, 11, 11), outline=(52, 38, 20))
    for i in range(3, 9):
        for x in (i, 11 - i):
            im.putpixel((x, i), (150, 24, 16, 255))
            im.putpixel((x, i + (1 if i < 8 else 0)), (150, 24, 16, 255))
    im.save(OUT / f"gui/sprites/workbench/{name}.png", optimize=True)

for n in (3, 5, 7):  # the same sums as in ReactorMenu
    W = max(176, 18 * n + 86)
    gui = screen(18 * n + 122)
    for i in range(n * n):
        slot((W - 20 - 18 * n) // 2 - 1 + i % n * 18, 16 + i // n * 18)
    middle_y, apart = 17 + 9 * n, min(27, 9 * n - 9)
    slot(W - 47, middle_y - apart - 10)
    slot(W - 47, middle_y + apart - 10)
    for x in (11, W - 23):
        d.rectangle((x - 1, 17, x + 12, 16 + 18 * n), fill=darker)
        d.rectangle((x - 2, 16, x + 13, 17 + 18 * n), outline=dark)
    long = min(10, apart - 11)
    for y in range(middle_y - long, middle_y + long):  # from the fresh rods to the empty ones
        half = min(7, middle_y + long - 1 - y) if y >= middle_y + long - 8 else 1
        d.line((W - 39 - half, y, W - 38 + half, y), fill=dark)
    gui.save(OUT / f"gui/reactor_{n}.png", optimize=True)
W = 176

PANEL = OUT / "gui/sprites/panel"  # the parts of the screen that all simple machines share
PANEL.mkdir(parents=True, exist_ok=True)
back = Image.new("RGBA", (32, 32))
for y in range(32):
    for x in range(32):
        back.putpixel((x, y), plate.getpixel(((x - 8) % 16, (y - 8) % 16)))
pen = ImageDraw.Draw(back)
pen.rectangle((0, 0, 31, 31), outline=darker)
pen.rectangle((1, 1, 30, 30), outline=dark)
pen.line((1, 1, 29, 1), fill=light)
pen.line((1, 1, 1, 29), fill=light)
for x, y in ((4, 4), (26, 4), (4, 26), (26, 26)):
    pen.rectangle((x, y, x + 1, y + 1), fill=light)
    pen.line((x, y + 2, x + 1, y + 2), fill=darker)
for p in ((0, 0), (31, 0), (0, 31), (31, 31)):
    back.putpixel(p, (0, 0, 0, 0))
back.save(PANEL / "background.png", optimize=True)
(PANEL / "background.png.mcmeta").write_text('{"gui": {"scaling": {"type": "nine_slice", "width": 32, "height": 32, "border": 8}}}\n')
im = Image.new("RGBA", (12, 50))
for y in range(50):
    for x in range(12):
        im.putpixel((x, y), (*shade(COPPER, 0.35 if y % 4 == 3 or x == 11 else 0.9 if x == 1 else 0.7), 255))
im.save(PANEL / "shaft.png", optimize=True)

SPRITES = OUT / "gui/sprites/electric"
SPRITES.mkdir(parents=True, exist_ok=True)
im = Image.new("RGBA", (12, 88))
for y in range(88):
    for x in range(12):
        c = ((232, 40, 24), (244, 150, 32), (250, 220, 90))[min(2, 3 * y // 88)]
        im.putpixel((x, y), (*(tuple(round(v * 0.7) for v in c) if y % 4 == 3 or x == 11 else c), 255))
im.save(SPRITES / "heat.png", optimize=True)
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

COLOURS |= {"f": (212, 158, 48), "F": (164, 112, 24), "z": (38, 28, 20), "Z": (62, 48, 34)}
REFINERY = """
................
................
..kkkkk..kkkkk..
..kffFk..kzZzk..
..kffFk..kzzzk..
..kffFk..kzzzk..
..kffFk..kzzzk..
..kffFk..kzzzk..
..kkkkk..kkkkk..
....C......C....
....CCCCCCCC....
.......C........
.....kkCkkk.....
.....kdddsk.....
.....kkkkkk.....
................"""
FUELS = COLOURS | {"f": (236, 224, 156), "F": (198, 182, 110), "z": (214, 62, 44), "Z": (246, 128, 96), "p": (232, 160, 80), "P": (250, 206, 140), "o": (212, 158, 48), "O": (240, 200, 96), "t": (38, 28, 20), "T": (78, 60, 44)}
TOWER = """
................
......kkkk......
......kfFk......
......kffk..CC..
......kkkkCCC...
......kPpk......
......kppk..CC..
......kkkkCCC...
......kOok......
......kook..CC..
......kkkkCCC...
......kTtk......
......kttk..CC..
......kkkkCCC...
...dsd..........
................"""
for name, picture in (("refinery", REFINERY), ("distillation_tower", TOWER)):
    save(draw(picture, CASING, FUELS), f"{name}_front")
    save(draw(picture.replace("dddsk", "GGGsk").replace("dsd", "GsG"), CASING, FUELS), f"{name}_front_on")

GENERATOR = """
................
................
...kkkkkkkkkk...
...kIkIkkIkIk...
...kIkIkkIkIk...
...kkkkkkkkkk...
...kIIIIIIIIk...
...kkkkkkkkkk...
...kIIIIIIIIk...
...kkkkkkkkkk...
...kIIIIIIIIk...
...kkkkkkkkkk...
................
.....dddddd.....
................
................"""
save(draw(GENERATOR, CASING), "diesel_engine_front")
save(draw(GENERATOR.replace("kIkIkkIkIk", "kRkIkkIkRk", 1).replace("dddddd", "GGGGGG"), CASING), "diesel_engine_front_on")

FABRICATOR = """
................
................
.....dddddd.....
....dkkkkkkd....
...dkkbbbbkkd...
..dkkb....bkkd..
..dkb..kk..bkd..
..dkb.kCCk.bkd..
..dkb.kCCk.bkd..
..dkb..kk..bkd..
..dkkb....bkkd..
...dkkbbbbkkd...
....dkkkkkkd....
.....dddddd.....
................
................"""
for suffix, ring, core, inner in (("", "s", "c", "k"), ("_on", "Y", "T", "R")):
    save(draw(FABRICATOR.replace("b", ring).replace("C", core).replace("." * 4 + ring, inner * 4 + ring).replace(ring + "..kk..", ring + inner * 2 + "kk" + inner * 2)
              .replace(ring + ".k", ring + inner + "k").replace("k." + ring, "k" + inner + ring), CASING), f"matter_fabricator_front{suffix}")

RECYCLER = """
................
................
.....dddddd.....
................
...kkkkkkkkkk...
...kIiIiIiIik...
...kikikikiik...
...kkkkkkkkkk...
...kkkkkkkkkk...
...kikikikiik...
...kIiIiIiIik...
...kkkkkkkkkk...
................
....kkkkkkkk....
................
................"""
save(draw(RECYCLER, CASING), "recycler_front")
save(draw(RECYCLER.replace("dddddd", "GGGGGG").replace("...kkkkkkkkkk...\n...kkkkkkkkkk...", "...krykyrkyrk...\n...kyrkyrkykk..."), CASING), "recycler_front_on")
for suffix, edge, bolt in (("", "p", "s"), ("_on", "G", "Y")):
    save(draw("""
................
.kkkkkkkkkkkkkk.
.keeeeeeeeeeeek.
.kekkkkkkkkkkek.
.kekkkkkkbkkkek.
.kekkkkkbbkkkek.
.kekkkkbbkkkkek.
.kekkkbbbbbkkek.
.kekkkkkbbkkkek.
.kekkkkbbkkkkek.
.kekkkkbkkkkkek.
.kekkkkkkkkkkek.
.kekkkkkkkkkkek.
.keeeeeeeeeeeek.
.kkkkkkkkkkkkkk.
................""".replace("e", edge).replace("b", bolt), CASING), f"charging_pad{suffix}")
# the radar: a round dark green screen with rings and a cross
im = CASING.copy()
for y in range(16):
    for x in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if far < 6:
            ring = 2.6 < far < 3.4 or far > 5.2
            im.putpixel((x, y), (30, 74, 28, 255) if ring else (20, 52, 20, 255) if x in (7, 8) or y in (7, 8) else (10, 30, 12, 255))
        elif far < 7:
            im.putpixel((x, y), (28, 28, 30, 255) if x + y < 15 else (120, 120, 126, 255))
save(im, "radar_front")


def front(name, pixel):
    """pixel gives a colour or None for the casing."""
    im = CASING.copy()
    for y in range(16):
        for x in range(16):
            if pixel(x, y):
                im.putpixel((x, y), (*pixel(x, y), 255))
    save(im, name)


def freezer(x, y):
    """A frosted window with a snowflake, and the slot where the ice comes out."""
    if 3 <= x <= 12 and 12 <= y <= 13:
        return (20, 24, 30)
    if not (2 <= x <= 13 and 2 <= y <= 10):
        return None
    if x in (2, 13) or y in (2, 10):
        return (60, 74, 92)
    dx, dy = abs(x - 7), abs(y - 6)
    if x < 12 and (dx == 0 and dy < 4 or dy == 0 and dx < 4 or dx == dy and dx < 3):
        return (244, 252, 255)
    return (120, 174, 214) if (x * 3 + y * 5) % 4 else (142, 194, 228)


def monsters(x, y):
    """Behind bars, two red eyes."""
    if not (2 <= x <= 13 and 3 <= y <= 12):
        return None
    if x in (2, 13) or y in (3, 12):
        return (52, 52, 56)
    if x in (4, 7, 8, 11):
        return (134, 134, 140) if x in (4, 8) else (96, 96, 102)
    return (226, 38, 28) if x in (5, 6, 9, 10) and y == 6 or x in (6, 9) and y == 7 else (16, 12, 20)


def melter(x, y):
    """The freezer's window, with something hot that drips."""
    if 3 <= x <= 12 and 12 <= y <= 13:
        return (250, 170, 50) if 6 <= x <= 9 else (40, 24, 18)
    if not (2 <= x <= 13 and 2 <= y <= 10):
        return None
    if x in (2, 13) or y in (2, 10):
        return (92, 62, 52)
    level = {3: 6, 4: 5, 5: 5, 6: 8, 7: 8, 8: 5, 9: 4, 10: 6, 11: 7, 12: 5}[x]
    if y <= level:
        return (112, 108, 104) if (x * 3 + y * 5) % 4 else (138, 134, 128)
    return (255, 226, 120) if y == level + 1 else (246, 146, 36) if (x + y) % 3 else (222, 92, 20)


front("freezer_front", freezer)
front("melter_front", melter)
front("monster_machine_front", monsters)

ENGRAVER = """
.kkkkkkkkkkkk.
.kvvvvssvvvvk.
.kvvvvsSvvvvk.
.kvvvvsSvvvvk.
.kvvvvvdvvvvk.
.kvppppdppppk.
.kpgggpkpppbk.
.kppppgkppppk.
.kbbbbbkbbbbk.
.kkkkkkkkkkkk."""


def engraver(x, y):
    """A needle over an open book, and the letters glow."""
    lines = ENGRAVER.strip("\n").split("\n")
    c = lines[y - 3][x - 1] if 3 <= y <= 12 and 1 <= x <= 14 else "."
    return {"k": (30, 22, 34), "v": (58, 40, 74), "s": (120, 124, 134), "S": (188, 192, 200), "p": (224, 214, 178), "g": (122, 220, 60), "d": (92, 224, 214), "w": (244, 244, 236), "b": (92, 26, 30)}.get(c)


front("engraver_front", engraver)

VAT = """
....kkkkkk....
...kCCccccd...
..kgggggggggk.
.kgwggggggggk.
.kgwgggggbggk.
.kgwppppppppk.
.kgPppbpppppk.
.kgpppppPbppk.
.kgpbppppppDk.
..kpppPpppDk..
...kccccccd...
....kkkkkk...."""


def vat(x, y):
    """A round glass with a potion that bubbles."""
    lines = VAT.strip("\n").split("\n")
    c = lines[y - 2][x - 1] if 2 <= y <= 13 and 1 <= x <= 14 else "."
    return {"k": (30, 30, 36), "C": shade(COPPER, 0.9), "c": shade(COPPER, 0.55), "d": shade(COPPER, 0.2), "g": (96, 116, 128), "w": (214, 232, 238), "b": (250, 196, 240), "P": (226, 104, 206), "p": (178, 52, 160),
            "D": (120, 26, 112)}.get(c)


front("brewing_vat_front", vat)


def post(x, y):
    """An emerald between an arrow to the right and one to the left."""
    if min(x, y, 15 - x, 15 - y) < 2:
        return None
    green = [(6, 72, 30), (16, 140, 62), (40, 206, 104), (164, 250, 196)]
    across = abs(x - 7.5)
    if y in range(5, 11) and across < (1.6 if y in (5, 10) else 2.6):
        return shade(green, 0.95 if x + y < 13 else 0.65 if x < 8 else 0.35)
    if y == 3 and 3 <= x <= 12 or (x, y) in ((11, 2), (11, 4), (10, 4)):
        return (236, 190, 70)
    if y == 12 and 3 <= x <= 12 or (x, y) in ((4, 11), (4, 13), (5, 11)):
        return (120, 176, 220)
    return (62, 42, 26) if y % 4 == 1 else (92, 64, 38)


front("trading_post_front", post)


def vaporizer(on):
    """Slots, and out of them comes what is inside."""
    def pixel(x, y):
        if not 2 <= x <= 13 or not 3 <= y <= 12:
            return None
        if x in (2, 13) or y in (3, 12):
            return (30, 30, 36)
        if y % 3 == 0:
            return shade(STEEL, 0.85)
        if y % 3 == 1:
            return shade(STEEL, 0.45)
        return ((250, 196, 240) if (x * 5 + y) % 4 == 0 else (178, 52, 160)) if on else (44, 40, 52)
    return pixel


front("vaporizer", vaporizer(False))
front("vaporizer_on", vaporizer(True))


def funnel(x, y):
    """Into the dark."""
    rim = min(x, y, 15 - x, 15 - y)
    return None if rim < 2 else (70, 72, 78) if rim == 2 else (44, 45, 50) if rim == 3 else (24, 24, 28) if rim < 6 else (8, 8, 10)


def slits(x, y):
    return None if not (3 <= x <= 12 and 4 <= y <= 11) else (18, 18, 20) if y % 3 == 1 else (92, 94, 102) if y % 3 == 2 else None


front("collector_top", funnel)
front("collector_side", slits)


def dial(x, y):
    """Sun, cloud and lightning, on the lower half."""
    if y in (8, 15) or x in (3, 12):
        return 44, 45, 50
    if 9 <= y <= 14 and 4 <= x <= 11:
        if (x, y) in ((5, 10), (6, 10), (5, 11), (6, 11), (4, 9), (7, 9), (4, 12), (7, 12)):
            return 250, 204, 60
        if y in (10, 11) and 9 <= x <= 11 or (x, y) == (10, 9):
            return 190, 200, 214
        if (x, y) in ((10, 12), (9, 13), (10, 13), (9, 14)):
            return 250, 204, 60
        return 34, 52, 84
    return None


front("weather_station_dial", dial)


def pump(face):
    def pixel(x, y):
        rim = min(x, y, 15 - x, 15 - y)
        if rim == 0:
            return None
        if face and 3 <= x <= 12 and 2 <= y <= 5:
            return (24, 26, 30) if x in (3, 12) or y in (2, 5) else (236, 232, 210)
        if face and x == 11 and 7 <= y <= 12 or face and (x, y) in ((10, 7), (9, 7), (10, 12), (9, 13), (12, 8)):
            return 18, 18, 20
        return (150, 28, 22) if y == 14 or x == 14 else (222, 84, 66) if y == 1 or x == 1 else (190, 44, 34)
    return pixel


front("fuel_pump_front", pump(True))
front("fuel_pump_side", pump(False))


# the cultivator: a sheaf on a steel sign in the wall of waxed bricks (adobe.py makes those)
SHEAF = """
....lg....
.lg.gg.lg.
.gg.lg.gg.
.lg.gg.lg.
.gg.lg.gg.
..s.gg.s..
..ss.sss..
...ssss...
....ss....
....ss....
"""


WAXED = Image.open(OUT / "block/waxed_adobe_bricks.png").convert("RGBA")


def sign(on):
    grain, light, stalk = ((226, 184, 60), (252, 228, 120), (110, 160, 52)) if on else ((136, 116, 62), (166, 146, 86), (70, 84, 50))
    ear = SHEAF.split()

    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return WAXED.getpixel((x, y))[:3]
        if x in (2, 13) or y in (2, 13):
            return tuple(darker[:3])
        return {".": (38, 44, 52), "g": grain, "l": light, "s": stalk}[ear[y - 3][x - 3]]
    return pixel


front("cultivator_front", sign(False))
front("cultivator_front_on", sign(True))


def in_wall(colours):
    """A steel frame around something."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return WAXED.getpixel((x, y))[:3]
        if x in (2, 13) or y in (2, 13):
            return tuple((light if x == 2 or y == 2 else darker)[:3])
        return (24, 26, 30) if x in (3, 12) or y in (3, 12) else colours(x, y)
    return pixel


def water_gauge(x, y):
    mark = x > 8 and y in (5, 7, 9)
    return (24, 26, 30) if mark else (60, 120, 232) if y > 8 or y == 8 and x in (4, 5, 8) else (214, 226, 236)


def acid_gauge(x, y):
    scale = ((206, 40, 36), (236, 140, 40), (240, 220, 60), (170, 206, 60), (110, 186, 66), (52, 140, 148), (60, 96, 176), (90, 60, 160))[x - 4]
    needle = (x, y) in ((8, 11), (8, 10), (9, 9), (9, 8), (10, 7))
    return (24, 26, 30) if needle else scale if y < 7 else (230, 232, 226)


def motor_vent(x, y):
    return ((232, 148, 104), (196, 104, 68), (128, 58, 38))[(y - 4) % 3] if 4 < x < 11 else (76, 80, 88)


front("hygrometer", in_wall(water_gauge))
front("acidity_sensor", in_wall(acid_gauge))
front("cultivator_motor", in_wall(motor_vent))
BOLT = """
....yy
...yy.
..yy..
.yyyy.
...yy.
..yy..
.yy...
.y....
"""


def plug(x, y):
    if not (3 <= x <= 12 and 3 <= y <= 12):
        return None
    if x in (3, 12) or y in (3, 12):
        return (232, 148, 104) if x == 3 or y == 3 else (128, 58, 38)
    bolt = BOLT.split()
    return (252, 220, 60) if 5 <= x <= 10 and bolt[y - 4][x - 5] == "y" else (24, 26, 30)


front("energy_hatch", plug)
bronze = Image.open(OUT / "block/bronze_casing.png").convert("RGB")


def funnel(x, y):
    if not (3 <= x <= 12 and 3 <= y <= 12):
        return bronze.getpixel((x, y))
    ring = min(x - 3, 12 - x, y - 3, 12 - y)
    lit = x - 3 == ring or y - 3 == ring
    return ((206, 206, 206) if lit else (96, 96, 96), (84, 84, 84) if lit else (150, 150, 150), (60, 60, 62), (20, 20, 22), (20, 20, 22))[ring]


front("item_hatch", funnel)

ICE = [(40, 84, 120), (120, 190, 226), (236, 250, 255)]


def compressor(x, y):
    """A round fan behind a grille, and a pressure gauge."""
    if 10 <= x <= 13 and 2 <= y <= 5:
        return (196, 40, 30) if (x, y) in ((12, 3), (11, 4)) else (232, 232, 224)
    dx, dy = x - 6.5, y - 8.5
    far = (dx * dx + dy * dy) ** 0.5
    if far > 5.2:
        return None
    if far > 4.3:
        return (62, 66, 74)
    return (150, 156, 166) if y % 2 else (30, 32, 38)


def cryostat(x, y):
    """The cable behind a long window, in a bath that boils. The texture stands upright, and so does the cable in it."""
    if not 3 <= x <= 12 or y in (0, 15):
        return None
    if x in (3, 12):
        return (60, 74, 92)
    if x in (7, 8):
        return shade(SUPERCONDUCTOR, (0.35, 0.65, 0.95, 0.6)[y % 4])
    return (244, 252, 255) if (x * 5 + y * 3) % 11 == 0 else shade(ICE, 0.35 + 0.3 * ((x * 3 + y * 5) % 7) / 6)


def cryostat_end(x, y):
    """Where the cable goes in."""
    ring = max(abs(x - 7.5), abs(y - 7.5))
    return None if ring > 4 else (60, 74, 92) if ring > 3 else shade(SUPERCONDUCTOR, 0.7 if x + y < 15 else 0.4)


def bank(x, y):
    """Its meter: three bars, and a bolt."""
    if not (2 <= x <= 13 and 3 <= y <= 12):
        return None
    if x in (2, 13) or y in (3, 12):
        return (52, 52, 56)
    if x in (4, 5, 7, 8, 10, 11) and 5 <= y <= 10:
        return (96, 214, 70) if y % 2 else (60, 150, 44)
    return (20, 24, 26)


def terminal(x, y):
    """A copper bolt in a socket of porcelain."""
    ring = max(abs(x - 7.5), abs(y - 7.5))
    if ring > 5:
        return None
    if ring > 3:
        return (236, 232, 220) if x + y < 15 else (176, 170, 156)
    return shade(COPPER, 0.9 if x + y < 14 else 0.55) if ring < 2 else (30, 28, 30)


def electrolyzer(lit):
    def pixel(x, y):
        if not (2 <= x <= 13 and 3 <= y <= 13):
            return None
        if x in (2, 13) or y in (3, 13):
            return (62, 66, 74)
        if x in (5, 10) and y < 11:
            return (226, 186, 70) if x == 5 else (150, 154, 164)
        if y < 6:
            return (22, 26, 32)
        if lit and (x * 5 + y * 3) % 7 == 0:
            return (232, 250, 255)
        return shade(ICE, 0.5 if lit else 0.2)
    return pixel


front("air_compressor_front", compressor)
front("cryostat", cryostat)
front("cryostat_end", cryostat_end)
front("battery_bank_front", bank)
front("bank_terminal", terminal)
front("electrolyzer_front", electrolyzer(False))
front("electrolyzer_front_on", electrolyzer(True))


def hall(lit):
    """A round window: gold on the left, steel on the right, and what rises from them."""
    def pixel(x, y):
        away = (x - 7.5) ** 2 + (y - 7.5) ** 2
        if away > 42:
            return None
        if away > 28:
            return shade(TITANIUM, 0.85 if x + y < 15 else 0.45)
        if x in (5, 10) and y < 11:
            return (226, 186, 70) if x == 5 else (150, 154, 164)
        if y < 5:
            return (22, 26, 32)
        if lit and (x * 3 + y * 5) % 7 == 0:
            return (232, 250, 255)
        return shade(ICE, 0.65 if lit else 0.25)
    return pixel


def leaching(lit):
    """The basin from above: acid, and the arm of the rake across it."""
    def pixel(x, y):
        away = (x - 7.5) ** 2 + (y - 7.5) ** 2
        if away > 42:
            return None
        if away > 28:
            return shade(TITANIUM, 0.85 if x + y < 15 else 0.45)
        if away < 3:
            return (40, 42, 48)
        if abs(x - y) < 1 or abs(x - y) == 1 and away < 12:
            return (150, 154, 164)
        if lit and (x * 3 + y * 5) % 7 == 0:
            return (252, 250, 190)
        return (214, 220, 60) if lit else (112, 116, 42)
    return pixel


front("leaching_plant_front", leaching(False))
front("leaching_plant_front_on", leaching(True))


def spire(lit):
    """The tower below its dome."""
    def pixel(x, y):
        if not (1 <= x <= 14 and 2 <= y <= 13):
            return None
        if y == 13:
            return shade(TITANIUM, 0.6)
        away = ((x - 7.5) ** 2 + (y - 12.5) ** 2) ** 0.5
        if 5.6 < away < 6.7 or y == 12 and away < 6.7:
            return ((150, 226, 255) if (x + y) % 3 else (222, 248, 255)) if lit else (62, 84, 100)
        if x in (7, 8) and y > 7 or y == 9 and 5 < x < 10:
            return shade(TITANIUM, 0.95 if x < 8 else 0.7)
        return (24, 44, 74) if lit and away < 6 else (12, 14, 24)
    return pixel


front("atmosphere_spire_front", spire(False))
front("atmosphere_spire_front_on", spire(True))


def induction(lit):
    """The coil with its ring, and arcs on both sides."""
    def pixel(x, y):
        if not (1 <= x <= 14 and 2 <= y <= 13):
            return None
        if y == 13:
            return shade(TITANIUM, 0.6)
        if x in (7, 8) and y in (2, 3):
            return (240, 220, 255) if lit else (116, 52, 190)
        if y in (4, 5) and 4 <= x <= 11:
            return shade(TITANIUM, 0.95 if y == 4 else 0.45)
        if 6 <= x <= 9 and y > 5:
            return shade(COPPER, 0.9 if y % 2 else 0.35)
        if lit and (x, y) in {(3, 6), (2, 7), (3, 8), (2, 9), (3, 10), (12, 6), (13, 7), (12, 8), (13, 9), (12, 10)}:
            return (214, 170, 255)
        return (30, 18, 52) if lit else (12, 14, 24)
    return pixel


front("induction_spire_front", induction(False))
front("induction_spire_front_on", induction(True))


def catcher(lit):
    """A rock in the beam, above the open jaws."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if y >= 10 and (x - 2 <= y - 9 or 13 - x <= y - 9) or y >= 13:
            return shade(TITANIUM, 0.8 if y < 12 else 0.5)
        if (x - 7.5) ** 2 + (y - 6.5) ** 2 < 8:
            return (96, 226, 150) if lit and (x, y) in ((7, 6), (9, 7)) else (140, 131, 120) if x + y < 14 else (92, 86, 80)
        if 5 <= x <= 10:
            return (128, 214, 238) if lit else (40, 58, 72)
        return (14, 16, 26)
    return pixel


front("asteroid_catcher_front", catcher(False))
front("asteroid_catcher_front_on", catcher(True))
front("electrolysis_hall_front", hall(False))
front("electrolysis_hall_front_on", hall(True))


def arc_furnace(lit):
    """Three electrodes over a bowl: dark, or with sparks over a white-hot melt."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if x in (2, 13) or y in (2, 13):
            return shade(STEEL, 0.4 if x == 2 or y == 2 else 0.85)
        if x in (4, 7, 8, 11) and y < 8:
            return (70, 70, 76) if x in (4, 7) else (44, 44, 50)
        if y > 10:
            return ((255, 236, 150) if (x + y) % 3 else (255, 176, 60)) if lit else (62, 40, 34)
        if lit and y > 7 and (x + y * y) % 4 == 0:
            return (214, 226, 255)
        return (52, 34, 40) if lit else (24, 24, 28)
    return pixel


front("arc_furnace_front", arc_furnace(False))
front("arc_furnace_front_on", arc_furnace(True))


def oxygen_vent(lit):
    """A round grille with dark slats in a light frame, lit pale blue while running."""
    def pixel(x, y):
        far = math.hypot(x - 7.5, y - 7.5)
        if far > 6.2:
            return None
        if far > 5.1:
            return shade(STEEL, 0.95 if x + y < 15 else 0.65)
        if far > 4.6:
            return (44, 48, 54)
        if y % 2 == 0:
            return (54, 58, 66)
        return ((216, 238, 252) if far < 2.6 else (164, 208, 238)) if lit else (20, 24, 28)
    return pixel


front("oxygen_vent_front", oxygen_vent(False))
front("oxygen_vent_front_on", oxygen_vent(True))


def mixing_tank(lit):
    """A round window with a grey swirl, and a status bar below it."""
    def pixel(x, y):
        if y == 14 and 5 <= x <= 10:
            return COLOURS["G"] if lit else COLOURS["d"]
        dx, dy = x - 7.5, y - 6.5
        far = math.hypot(dx, dy)
        if far >= 6.1:
            return None
        if far >= 5.0:
            return (28, 28, 30) if dx + dy < 0 else (120, 120, 126)
        if far < 1.1:
            return (70, 74, 82) if lit else (54, 58, 64)
        swirl = math.sin(2 * math.atan2(dy, dx) + far * 1.1 + (0.8 if lit else 0))
        if lit:
            return (196, 202, 210) if swirl > 0.25 else (154, 160, 168) if swirl > -0.35 else (110, 116, 124)
        return (142, 148, 156) if swirl > 0.25 else (108, 114, 122) if swirl > -0.35 else (74, 79, 86)
    return pixel


front("mixing_tank_front", mixing_tank(False))
front("mixing_tank_front_on", mixing_tank(True))
for name, ramp in (("sodium", SODIUM), ("lithium", LITHIUM), ("niobium", NIOBIUM)):
    front(f"{name}_cell", lambda x, y: None if x in (0, 15) or y in (0, 15) else (44, 46, 52) if x % 5 == 0 or y in (1, 14)
          else shade(ramp, 0.85 - 0.18 * (x % 5)) if y > 3 else (150, 154, 162))
front("battery_cell_top", lambda x, y: None if x in (0, 15) or y in (0, 15) else (44, 46, 52) if x % 5 == 0 or y % 5 == 0
      else (206, 210, 216) if x % 5 in (2, 3) and y % 5 in (2, 3) else (104, 108, 116))
alloy = Image.new("RGBA", (16, 16))
glass = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        alloy.putpixel((x, y), (*shade(SUPERCONDUCTOR, (0.4, 0.7, 0.95, 0.6)[(x + y) % 4]), 255))
        if x in (5, 10) or y in (5, 10) or (x + y) % 11 == 3:
            glass.putpixel((x, y), (196, 226, 236, 255))
save(alloy, "superconducting_cable")
save(glass, "superconducting_cable_glass")
COLOURS |= {"x": (52, 70, 84), "o": (196, 226, 236), "C": (150, 196, 214), "c": SUPERCONDUCTOR[3]}
save(draw(ROLL), "superconducting_cable", "item")


def greenhouse(lit):
    """A leaf behind glass in a light frame; the glass is bright while it looks after a greenhouse."""
    leaf = ["..........", "......ggg.", "....ggGGg.", "...gGGgGg.", "..gGGgGGg.", "..gGgGGg..", "..ggGGg...", "..kggg....", ".k........", ".........."]
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if x in (2, 13) or y in (2, 13):
            return shade(STEEL, 0.95 if x + y < 15 else 0.65)
        c = leaf[y - 3][x - 3]
        if c == ".":
            return ((150, 206, 150) if (x + y) % 5 == 0 else (112, 176, 116)) if lit else (24, 34, 26)
        return {"g": (40, 110, 26), "G": (92, 168, 48), "k": (84, 62, 34)}[c] if lit else {"g": (30, 62, 24), "G": (52, 88, 36), "k": (50, 40, 26)}[c]
    return pixel


front("greenhouse_control_front", greenhouse(False))
front("greenhouse_control_front_on", greenhouse(True))

# greenhouse glass: a white frame with a thin bar across, and hardly any glint
im = Image.new("RGBA", (16, 16))
for i in range(16):
    for at, level in ((0, 1.0), (15, 0.72)):
        im.putpixel((i, at), (*[int(v * level) for v in (236, 238, 232)], 255))
        im.putpixel((at, i), (*[int(v * level) for v in (236, 238, 232)], 255))
for x, y in ((3, 5), (4, 4), (5, 3), (10, 12), (11, 11), (12, 10), (4, 5), (5, 4)):
    im.putpixel((x, y), (226, 244, 238, 90))
save(im, "greenhouse_glass")


def window(x1, y1, x2, y2, inside):
    """A framed hole in the casing."""
    def pixel(x, y):
        if not (x1 <= x <= x2 and y1 <= y <= y2):
            return None
        if x in (x1, x2) or y in (y1, y2):
            return (28, 28, 30) if x == x1 or y == y1 else (120, 120, 126)
        return inside(x, y)
    return pixel


def seed_press(lit):
    """A plate comes down on seeds, and oil drips out of the tray."""
    low = 7 if lit else 5
    def inside(x, y):
        if y < low:
            return shade(STEEL, 0.75 if x % 3 else 0.5) if 6 <= x <= 9 else (30, 30, 34)
        if y == low:
            return shade(STEEL, 0.95)
        if y >= 11:
            return ((252, 236, 110) if (x + y) % 4 == 0 else (232, 200, 28)) if lit else (84, 66, 12)
        return ((20, 16, 18), (76, 62, 58), (44, 36, 38))[(x * 5 + y * 3) % 3] if y >= 8 else (30, 30, 34)
    return window(2, 2, 13, 13, inside)


def fermenter(lit):
    """A round glass with bubbles."""
    bubbles = {(5, 5), (9, 4), (7, 7), (10, 8), (4, 9), (8, 10)} if lit else {(6, 10), (9, 10)}
    def pixel(x, y):
        far = math.hypot(x - 7.5, y - 7.5)
        if far >= 6.4:
            return None
        if far >= 5.2:
            return (28, 28, 30) if x + y < 15 else (120, 120, 126)
        if (x, y) in bubbles:
            return (250, 252, 240)
        if y < (4 if lit else 8):
            return (34, 36, 34)
        return ((214, 204, 132) if (x + y) % 3 else (188, 174, 100)) if lit else (110, 102, 62)
    return pixel


def bio_refinery(lit):
    """Yellow and clear run together into green."""
    def inside(x, y):
        if y >= 9:
            return ((206, 236, 112) if (x * 3 + y) % 5 == 0 else (156, 200, 44)) if lit else (50, 66, 18)
        if x in (4, 5):
            return (232, 200, 28) if lit else (84, 66, 12)
        if x in (10, 11):
            return (222, 228, 208) if lit else (80, 84, 76)
        return (30, 30, 34)
    return window(2, 2, 13, 13, inside)


def combustion_generator(lit):
    """Two pistons over a fire box."""
    def inside(x, y):
        left = x < 8
        top = (4 if left else 6) if lit else 5
        if x in (7, 8):
            return shade(STEEL, 0.4)
        if y < top:
            return shade(STEEL, 0.55) if x in (4, 5, 10, 11) else (30, 30, 34)
        if y < top + 2:
            return shade(STEEL, 0.95)
        if y >= 10 and lit:
            return ((255, 236, 120), (250, 168, 40), (220, 90, 20))[(x * 2 + y) % 3]
        return (40, 34, 32) if y >= 10 else (22, 22, 26)
    return window(2, 2, 13, 13, inside)


for name, picture in (("seed_press", seed_press), ("fermenter", fermenter), ("bio_refinery", bio_refinery), ("combustion_generator", combustion_generator)):
    front(f"{name}_front", picture(False))
    front(f"{name}_front_on", picture(True))


# fusion: the casing in titanium, with a seam across; bands of niobium-tin wire between copper
shell = tinted(CASING, TITANIUM, 0.2, 0.95)
for i in range(2, 14):
    shell.putpixel((i, 7), (*shade(TITANIUM, 0.25), 255))
    shell.putpixel((i, 8), (*shade(TITANIUM, 0.95), 255))
save(shell, "titanium_shell")
coil = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        band = (0.2, 0.75, 1.0, 0.6)[y % 4]
        coil.putpixel((x, y), (*shade(COPPER if y // 4 % 2 else NIOBIUM, max(0, band - (0.12 if (x + y // 4) % 5 == 0 else 0))), 255))
save(coil, "fusion_coil")
top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        ring = max(abs(x - 7.5), abs(y - 7.5))
        top.putpixel((x, y), (*(shade(TITANIUM, 0.8 if x + y < 15 else 0.4) if ring < 3 else shade(COPPER if int(ring) // 2 % 2 else NIOBIUM, 0.35 if int(ring) % 2 else 0.9)), 255))
save(top, "fusion_coil_top")


def fusion(lit):
    """The ring from above."""
    def pixel(x, y):
        far = math.hypot(x - 7.5, y - 7.5)
        if far >= 6.6:
            return None
        if far >= 5.6:
            return (28, 28, 30) if x + y < 15 else (120, 120, 126)
        if 2.9 <= far < 4.7:
            return ((255, 236, 255) if 3.4 <= far < 4.2 else (240, 112, 216)) if lit else (70, 44, 84)
        return shade(COPPER, 0.8) if far < 1.2 else (30, 26, 40)
    return pixel


front("fusion_reactor_front", fusion(False))
front("fusion_reactor_front_on", fusion(True))


def core(lit):
    """The lens at the top, the beam, and the ground that it goes into."""
    def pixel(x, y):
        if not (3 <= x <= 12 and 2 <= y <= 13):
            return None
        if y in (2, 3) and abs(x - 7.5) < 4 - (y - 2):
            return shade(TITANIUM, 0.9 if y == 2 else 0.55)
        if abs(x - 7.5) < 1 and y >= 4:
            return ((255, 214, 190) if y % 4 else (255, 120, 90)) if lit else (70, 30, 28)
        if y >= 8:
            return ((210, 60, 40) if lit and abs(x - 7.5) < 2 else shade([(58, 44, 34), (96, 74, 54), (128, 102, 76)], ((x * 5 + y * 3) % 7) / 7))
        return (22, 20, 28)
    return pixel


def warp_gate(lit):
    """The ring, seen from its front, with what glows inside."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        far = ((x - 7.5) ** 2 + (y - 8) ** 2) ** 0.5
        if y >= 12 or far > 5.6:
            return shade(TITANIUM, 0.35) if y >= 12 else (22, 20, 28)
        if far > 4.2:
            return shade(TITANIUM, 0.95 if y < 8 else 0.6)
        return ((210, 244, 255) if far < 1.5 else (90, 190, 255) if int(far * 1.6 + x * 0.3) % 2 else (40, 120, 235)) if lit else (34, 38, 54)
    return pixel


def collider(lit):
    """The ring from above, with a crash in its detector at the bottom."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if y >= 11 and 5 <= x <= 10:
            crash = abs(x - 7.5) + abs(y - 12) < 1.6
            return ((255, 255, 255) if lit else (70, 72, 88)) if crash else shade(TITANIUM, 0.95 if y == 11 else 0.6)
        if 4 <= far < 5.2:
            return ((90, 200, 255) if x < 7.5 else (255, 140, 80)) if lit else (52, 56, 74)
        return shade(TITANIUM, 0.8 if y < 8 else 0.5) if 3 <= far < 6.4 else (22, 20, 28)
    return pixel


def terraformer(lit):
    """A window: snow, meadow and desert next to each other, under the sun."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 3 <= y <= 12):
            return None
        land = 9 if x < 6 else 8 if x < 10 else 9
        if y >= land:
            ground = ((236, 244, 250), (196, 212, 226)) if x < 6 else ((96, 176, 60), (68, 132, 44)) if x < 10 else ((226, 210, 154), (196, 176, 120))
            return ground[(x * 5 + y * 3) % 4 == 0] if lit else tuple(c // 2 for c in ground[(x * 5 + y * 3) % 4 == 0])
        if x == 8 and y in (6, 7) or x == 7 and y == 6:
            return (44, 104, 34) if lit else (22, 52, 17)
        if x == 12 and y in (7, 8):
            return (30, 120, 40) if lit else (15, 60, 20)
        if 9 <= x <= 11 and 4 <= y <= 5:
            return (255, 226, 90) if lit else (90, 84, 60)
        return ((120, 180, 240) if (x, y) not in ((3, 5), (4, 5), (4, 4)) else (250, 250, 250)) if lit else (40, 52, 70)
    return pixel


front("terraformer_front", terraformer(False))
front("terraformer_front_on", terraformer(True))
def tunnel(lit, tower):
    """A tunnel of plasma between two legs, up from the ground or down out of the sky."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if y == (13 if tower else 2) or y == (4 if tower else 11) and x not in (6, 7, 8, 9):
            return shade(TITANIUM, 0.8 if x % 3 else 0.4)
        if x in (3, 12) and (y > 4 if tower else y > 10):
            return shade(TITANIUM, 0.55)
        if 6 <= x <= 9:
            core = x in (7, 8)
            return ((250, 236, 255) if core and (y + x) % 5 else (200, 110, 255) if core else (140, 50, 215)) if lit else ((58, 40, 70) if core else (40, 28, 50))
        return (240, 240, 250) if (x * 7 + y * 5) % 23 == 0 else (16, 16, 30)
    return pixel


for name, tower in (("space_elevator", True), ("orbital_dock", False)):
    front(name + "_front", tunnel(False, tower))
    front(name + "_front_on", tunnel(True, tower))
def cannon(lit):
    """A barrel with coils that points at the sky."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if y == 13 or x in (4, 11) and y > 10:
            return shade(TITANIUM, 0.4)
        if 6 <= x <= 9 and y > 3:
            if y in (5, 8, 11):
                return (200, 240, 255) if lit else shade(COPPER, 0.6)
            return (96, 200, 255) if lit and x in (7, 8) else shade(TITANIUM, 0.85 if x == 6 else 0.6 if x < 9 else 0.35)
        if x in (5, 10) and y in (5, 8, 11):
            return (96, 200, 255) if lit else shade(COPPER, 0.35)
        return (240, 240, 250) if (x * 7 + y * 5) % 23 == 0 else (16, 16, 30)
    return pixel


front("supply_cannon_front", cannon(False))
front("supply_cannon_front_on", cannon(True))

FLARE_RED, POD_RED = (206, 52, 40), (190, 60, 44)
im = Image.new("RGBA", (16, 16))
for y in range(6, 16):  # where the model of a torch looks for it
    for x in (7, 8):
        im.putpixel((x, y), (*((255, 250, 220) if y == 6 else (255, 190, 90) if y == 7 else (230, 230, 226) if y == 11 else tuple(c - 40 * (x - 7) for c in FLARE_RED)), 255))
save(im, "supply_flare_lit")
im = draw("""
................
...........yY...
..........yYYy..
.........rRYy...
........rRRr....
.......rRRr.....
......wRRr......
.....rwwr.......
....rRRw........
...rRRr.........
...kRr..........
....k...........
................
................
................
................""", colours={**COLOURS, "r": (140, 30, 24), "R": FLARE_RED})
save(im, "supply_flare", "item")


def pod_side(x, y):
    """A capsule, scorched below, with a red stripe and a hatch."""
    if y in (0, 15) or x in (0, 15):
        return shade(TITANIUM, 0.3)
    if y in (4, 5):
        return POD_RED
    if 5 <= x <= 10 and 7 <= y <= 12:
        return shade(TITANIUM, 0.35) if x in (5, 10) or y in (7, 12) else shade(TITANIUM, 0.95 if x + y < 17 else 0.8)
    level = 0.8 if (x * 5 + y * 3) % 7 else 0.65
    return shade(TITANIUM, max(0.15, level - max(0, y - 11 + (x * 3 % 4)) * 0.12))


def pod_end(x, y):
    away = max(abs(x - 7.5), abs(y - 7.5))
    return shade(TITANIUM, 0.3) if away > 7 else POD_RED if 4 < away < 6 else shade(TITANIUM, 0.8 if away > 2 else 0.45)


front("supply_pod", pod_side)
front("supply_pod_end", pod_end)

CYAN, CYAN_DARK, NIGHT = (96, 232, 226), (30, 116, 128), (14, 22, 34)


def terminal(lit):
    """A screen full of small items."""
    kinds = [(214, 90, 70), (236, 200, 80), (120, 200, 90), (226, 226, 226), (110, 160, 240), (190, 130, 80), (200, 110, 220)]
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if x in (2, 13) or y in (2, 13):
            return CYAN if lit else CYAN_DARK
        if (x - 3) % 3 < 2 and (y - 3) % 3 < 2 and y < 12:
            colour = kinds[((x - 3) // 3 * 3 + (y - 3) // 3 * 5) % 7]
            return colour if lit else tuple(c // 3 for c in colour)
        return NIGHT
    return pixel


def port(crafting):
    """An arrow out of a dark hole; for crafting out of a grid."""
    def pixel(x, y):
        if not (2 <= x <= 13 and 2 <= y <= 13):
            return None
        if x in (2, 13) or y in (2, 13):
            return CYAN_DARK
        if crafting:
            if 3 <= x <= 8 and 5 <= y <= 10:
                return (198, 156, 96) if (x - 3) % 2 == 0 and (y - 5) % 2 == 0 else (96, 66, 34)
            return CYAN if y in (7, 8) and x >= 9 or x == 11 and 5 <= y <= 10 else NIGHT
        return CYAN if y in (7, 8) and x >= 4 or x == 10 and 4 <= y <= 11 or x == 11 and 5 <= y <= 10 or x == 9 and 3 <= y <= 12 and y not in (5, 6, 9, 10) else NIGHT
    return pixel


front("quantum_storage_front", terminal(False))
front("quantum_storage_front_on", terminal(True))
front("export_port", port(False))
front("crafting_port", port(True))
unit = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        edge = min(x, y, 15 - x, 15 - y)
        lamp = 3 <= x <= 12 and y in (4, 7, 10) and (x - 3) % 3 < 2
        unit.putpixel((x, y), (*(shade(STEEL, 0.35) if edge == 0 else shade(STEEL, 0.6) if edge == 1 else (CYAN if (x // 3 + y) % 4 else CYAN_DARK) if lamp else NIGHT), 255))
save(unit, "storage_unit")
front("particle_collider_front", collider(False))
front("particle_collider_front_on", collider(True))


def dish(lit):
    """A small dish on a dark screen, and waves that go out from it while it sends."""
    rows = ["..............",
            ".........1....",
            "......1...1...",
            ".w.....1..1...",
            ".ww.....1..1..",
            ".www..r.1..1..",
            "..www.r..1.1..",
            "..wwwr...1.1..",
            "...www...1....",
            "...wwwww......",
            "....w.wwww....",
            "....i.........",
            "...iii........",
            ".............."]
    colours = {"w": (226, 228, 232), "i": (120, 124, 132), "r": (206, 48, 40), "1": (110, 255, 150) if lit else (30, 62, 42)}
    return lambda x, y: colours.get(rows[y - 1][x - 1], (14, 20, 18)) if 2 <= x <= 13 and 2 <= y <= 13 else None


front("radio_telescope_front", dish(False))
front("radio_telescope_front_on", dish(True))
front("warp_gate_front", warp_gate(False))
front("warp_gate_front_on", warp_gate(True))
front("core_laser_front", core(False))
front("core_laser_front_on", core(True))
glass = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        glass.putpixel((x, y), (*((255, 200, 180) if (x + y) % 9 == 0 else (214, 46, 34) if (x + y) % 9 < 5 else (168, 26, 24)), 255))
save(glass, "laser_lens")

# the counter of the export depot: a list with ticks and a stamp, on boards
depot = Image.open(OUT / "block" / "treated_planks.png").convert("RGBA")
for y in range(2, 14):
    for x in range(3, 13):
        paper = shade([(190, 176, 140), (222, 210, 178), (240, 232, 206)], 0.9 - 0.25 * ((x * 3 + y * 5) % 4 == 0))
        if x in (3, 12) or y in (2, 13):
            paper = (150, 134, 100)
        elif y in (4, 6, 8) and x >= 6:
            paper = (84, 76, 62)
        elif y in (4, 6) and x == 4:
            paper = (48, 130, 44)
        elif y in (10, 11) and 8 <= x <= 10:
            paper = (186, 44, 36)
        depot.putpixel((x, y), (*paper, 255))
save(depot, "export_depot_front")


def loading(x, y):
    """An arrow down into a cart, on bronze."""
    if not (2 <= x <= 13 and 2 <= y <= 13):
        return bronze.getpixel((x, y))
    if y >= 10 and 4 <= x <= 11 and (x in (4, 11) or y == 12) and y <= 12 or y == 13 and x in (5, 10):
        return (190, 190, 194) if y < 13 else (110, 110, 114)
    if 7 <= x <= 8 and 3 <= y <= 6 or 7 <= y <= 9 and abs(x - 7.5) <= 9.5 - y:
        return (255, 196, 40)
    return (40, 36, 32)


front("loading_station_front", loading)
