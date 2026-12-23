#!/usr/bin/env python3
"""The screens of the bloomery and crucible, their steam versions, the blast furnace and the cultivator: textures/gui/<name>.png and their moving parts in textures/gui/sprites/hearth/.

A panel of the adobe block's own bricks, softened so that slots and text stay readable. On it an adobe chamber of charcoal that glows while lit, and a channel in which molten iron runs to the ingot. The positions
match HearthMenu, HearthScreen and CrucibleScreen. Deterministic. Run adobe.py and steam.py first. Usage: scripts/art/hearth_gui.py
"""
import json
import random
from pathlib import Path

from PIL import Image, ImageDraw

from adobe_colours import FIRED, WAXED

GUI = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/gui"
W, H = 200, 208
FUEL, ARROW, FLAME = (21, 21, 22, 58), (87, 35, 52, 25), (101, 70, 24, 24)  # x, y, width, height
MIX = (50, 76, 46, 13)  # the small arrow from the charcoal to the fire
HEAT, MELTS = (181, 21, 8, 58), (1000 - 20) / (1400 - 20)  # the thermometer, and how far up metal melts
# the panel and its slots: vanilla's greys, but in clay
PANEL, SLOT, WHITE, SHADE, DARK = (212, 196, 163), (150, 132, 104), (246, 240, 226), (112, 94, 69), (70, 57, 41)
BLOCK = GUI.parent / "block/adobe_bricks.png"
CLAY, MORTAR = FIRED[1:5], FIRED[5]
SOOT = [(30, 26, 24), (38, 33, 30), (46, 40, 36)]
COAL = [(24, 22, 24), (36, 34, 37), (50, 47, 51), (68, 64, 69), (92, 88, 92)]
GLOW = [(120, 28, 8), (176, 52, 12), (224, 96, 20), (248, 152, 40), (255, 206, 92), (255, 240, 176)]


def shade(ramp, level):
    return ramp[int(max(0, min(0.999, level)) * len(ramp))]


def box(d, x, y, w, h, fill, top, bottom):
    d.rectangle((x, y, x + w - 1, y + h - 1), fill=fill)
    d.line((x, y, x + w - 2, y), fill=top)
    d.line((x, y, x, y + h - 2), fill=top)
    d.line((x + w - 1, y + 1, x + w - 1, y + h - 1), fill=bottom)
    d.line((x + 1, y + h - 1, x + w - 1, y + h - 1), fill=bottom)


def arrow_rows(shape):
    """For every row of the arrow, the x where it ends (exclusive), and whether it has a shaft."""
    _, _, w, h = shape
    middle, head = h // 2, h // 2 + 1
    return [(w - abs(y - middle) - 1, abs(y - middle) <= h // 4, w - head - 1) for y in range(h)]


def in_arrow(x, y, inset=0, shape=ARROW):
    rows = arrow_rows(shape)

    def inside(px, py):
        if not (0 <= py < len(rows)):
            return False
        end, shaft, head = rows[py]
        return (0 if shaft else head) <= px < end
    return all(inside(x + dx, y + dy) for dx in range(-inset, inset + 1) for dy in range(-inset, inset + 1)
               if abs(dx) + abs(dy) <= inset)


def chamber(im, rng, place, wall, notches):
    """A wall of small adobe bricks around a sooty shaft."""
    x0, y0, w, h = place
    notch = 3 if w > 10 else 2
    for y in range(-wall, h + wall):
        for x in range(-wall, w + wall):
            if 0 <= x < w and 0 <= y < h:
                colour = shade(SOOT, rng.random())
                if y in notches and (x < notch or x >= w - notch):
                    colour = CLAY[0]
            else:
                row = (y + wall) // 4
                joint = (y + wall) % 4 == 3 or (x + wall + (row % 2) * 4) % 8 == 7
                colour = MORTAR if joint else shade(CLAY[1:], 0.55 + rng.uniform(-0.3, 0.3))
            im.putpixel((x0 + x, y0 + y), (*colour, 255))
    d = ImageDraw.Draw(im)
    d.rectangle((x0 - wall, y0 - wall, x0 + w + wall - 1, y0 + h + wall - 1), outline=CLAY[0])
    d.rectangle((x0 - 1, y0 - 1, x0 + w, y0 + h), outline=CLAY[0])


def thermometer(rng):
    """From dull red at the bottom to white hot; the notch stays visible."""
    _, _, w, h = HEAT
    im = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            level = 1 - y / h + rng.uniform(-0.05, 0.05) - (0.12 if x in (0, w - 1) else 0)
            notch = y == round(h * (1 - MELTS)) and (x < 2 or x >= w - 2)
            im.putpixel((x, y), (*(CLAY[0] if notch else shade(GLOW, level)), 255))
    return im


def panel(w, h, block, strength, colour=PANEL):
    im = Image.new("RGBA", (256, 256))
    d = ImageDraw.Draw(im)
    d.rounded_rectangle((0, 0, w - 1, h - 1), 3, fill=(0, 0, 0))
    d.rounded_rectangle((1, 1, w - 2, h - 2), 2, fill=WHITE)
    d.rounded_rectangle((3, 3, w - 2, h - 2), 2, fill=SHADE)
    bricks = Image.open(block).convert("RGB")
    for y in range(3, h - 3):
        for x in range(3, w - 3):
            brick = bricks.getpixel(((x - 4) % 16, (y - 1) % 16))
            im.putpixel((x, y), (*(round(p + (b - p) * strength) for p, b in zip(colour, brick)), 255))
    return im


def background(rng, inputs, heat=False, block=BLOCK, strength=0.55):
    im = panel(W, H, block, strength)
    d = ImageDraw.Draw(im)
    slots = inputs + [(24, 90)] + [(20 + c * 18, y) for y in (126, 144, 162, 184) for c in range(9)]
    for x, y in slots:
        box(d, x - 1, y - 1, 18, 18, SLOT, DARK, WHITE)
    box(d, 147, 35, 26, 26, SLOT, DARK, WHITE)

    chamber(im, rng, FUEL, 5, {y for y in range(FUEL[3]) if y % 15 == 13})  # a notch for every 4 charcoal
    if heat:
        chamber(im, rng, HEAT, 4, {round(HEAT[3] * (1 - MELTS))})
    return im


def cultivator():
    """Matches CultivatorMenu and CultivatorScreen. The slot at the right goes over the field, which the screen draws."""
    im = panel(176, 226, BLOCK.with_name("waxed_adobe_bricks.png"), 0.6, WAXED[4])
    d = ImageDraw.Draw(im)
    slot, light, dark = (166, 134, 84), WAXED[5], WAXED[0]
    for x in (11, 28):
        d.rectangle((x - 2, 17, x + 13, 108), fill=WAXED[1], outline=dark)
        d.rectangle((x, 19, x + 11, 106), fill=(38, 32, 24))
        for y in range(19 + 11, 106, 11):  # marks, which the filled part has, too
            d.line((x + (6 if (y - 19) % 22 else 4), y, x + 11, y), fill=(92, 78, 56))
    d.rectangle((44, 17, 135, 108), fill=WAXED[1], outline=dark)
    for x, y in [(147, 55), (176 + 1, 1)] + [(8 + i * 18, y) for y in (112, 144, 162, 180, 202) for i in range(9)]:
        box(d, x - 1, y - 1, 18, 18, slot, dark, light)
    d.rectangle((146, 74, 163, 78), fill=(38, 32, 24), outline=dark)
    return im


BASKET = """
.....g..
....gg..
..rrgr..
.rwrrrr.
.rrrrrr.
.rrrrrd.
.rrrrdd.
..rrdd..
"""
AXE = """
..iiw...
.iiiib..
.iidibi.
.iidbii.
....b...
...b....
..b.....
.b......
"""


def button(picture):
    im = Image.new("RGBA", (12, 12))
    box(ImageDraw.Draw(im), 0, 0, 12, 12, WAXED[3], WAXED[5], WAXED[0])
    colours = {"g": (74, 140, 48), "r": (212, 44, 36), "w": (250, 236, 226), "d": (148, 24, 24), "i": (206, 210, 214), "b": (112, 74, 34)}
    for y, row in enumerate(picture.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x + 2, y + 2), (*colours[c], 255))
    return im


def cylinder(colour):
    """12 wide and 88 tall, full, with a mark at every eighth. colour takes how far round it is, 0 to 11, and how far up, 0 to 1."""
    im = Image.new("RGBA", (12, 88))
    for y in range(88):
        for x in range(12):
            mark = y and y % 11 == 0 and x >= (6 if y % 22 else 4)
            im.putpixel((x, y), (*(round(c * (0.62 if mark else 1)) for c in colour(x, 1 - y / 87)), 255))
    return im


def water(x, up):
    ramp = [(30, 58, 150), (40, 84, 196), (56, 112, 224), (92, 150, 244), (150, 196, 255), (92, 150, 244), (56, 112, 224), (50, 102, 214), (44, 92, 204), (40, 84, 196), (34, 70, 172), (30, 58, 150)]
    return [c * (0.78 + 0.22 * up) for c in ramp[x]]


def charge(x, up):
    """Red when nearly empty, then yellow, green when full."""
    low, high, part = ((214, 60, 36), (240, 184, 52), up * 2) if up < 0.5 else ((240, 184, 52), (92, 196, 84), up * 2 - 1)
    light = (0.55, 0.72, 0.88, 1.05, 1.25, 1.05, 0.92, 0.85, 0.78, 0.7, 0.62, 0.52)[x]
    return [min(255, (a + (b - a) * part) * light) for a, b in zip(low, high)]


def channel(rng, shape=ARROW):
    """Empty: a clay rim around a sooty bed."""
    _, _, w, h = shape
    im = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            if in_arrow(x, y, 2, shape):
                im.putpixel((x, y), (*shade(SOOT, rng.random()), 255))
            elif in_arrow(x, y, 0, shape):
                rim = CLAY[0] if not in_arrow(x, y, 1, shape) else shade(CLAY[1:], 0.6 + rng.uniform(-0.3, 0.3))
                im.putpixel((x, y), (*rim, 255))
    return im


def charcoal(rng, frames):
    """Lumps of charcoal; with frames > 1 embers pulse between them."""
    _, _, w, h = FUEL
    owner = {}
    centres = [(x + rng.uniform(-1.6, 1.6), y + rng.uniform(-1.2, 1.2), rng.uniform(0, 1))
               for row, y in enumerate(range(0, h + 5, 5)) for x in range(-3 + 3 * (row % 2), w + 5, 6)]
    for y in range(h):
        for x in range(w):
            near = sorted((((x - cx) ** 2 + ((y - cy) * 1.15) ** 2) ** 0.5, cx, cy, tone) for cx, cy, tone in centres)
            owner[x, y] = (near[1][0] - near[0][0], near[0][1] - x + near[0][2] - y, near[0][3])
    im = Image.new("RGBA", (w, h * frames))
    for f in range(frames):
        for (x, y), (gap, light, tone) in owner.items():
            if gap < 0.9:
                colour = COAL[0]
                if frames > 1:
                    pulse = 0.12 * [0, 1, 2, 1][(f + int(tone * 4)) % 4]
                    colour = shade(GLOW, 0.4 + pulse + 0.3 * (0.9 - gap))
            else:
                colour = shade(COAL, 0.35 + light * 0.11 + tone * 0.2)
                if frames > 1 and gap < 2:
                    colour = shade(GLOW, 0.02 + 0.09 * [0, 1, 2, 1][(f + int(tone * 4)) % 4])
            im.putpixel((x, y + f * h), (*colour, 255))
    return im


def molten(rng, frames=8):
    """Iron running to the right, two pixels a frame over a pattern that repeats every 16."""
    _, _, w, h = ARROW
    noise = [[rng.random() for _ in range(16)] for _ in range(h)]
    im = Image.new("RGBA", (w, h * frames))
    for f in range(frames):
        for y in range(h):
            for x in range(w):
                if in_arrow(x, y, 2):
                    at = (x - 2 * f) % 16
                    streak = (noise[y][at] + noise[y][(at + 1) % 16] + noise[y][(at + 2) % 16]) / 3
                    level = 0.76 - abs(y - h // 2) * 0.055 + (streak - 0.5) * 0.7
                    im.putpixel((x, y + f * h), (*shade(GLOW[1:], level), 255))
    return im


def mix(rng, frames=8):
    """White puffs drift over embers, which glow brighter towards the fire."""
    _, _, w, h = MIX
    noise = [[rng.random() for _ in range(16)] for _ in range(h)]
    empty = channel(random.Random(4), MIX)
    im = Image.new("RGBA", (w, h * frames))
    for f in range(frames):
        im.paste(empty, (0, f * h))
        for y in range(h):
            for x in range(w):
                if in_arrow(x, y, 2, MIX):
                    at = (x - 2 * f) % 16
                    puff = (noise[y][at] + noise[y][(at + 1) % 16] + noise[(y + 1) % h][at]) / 3
                    ember = shade(GLOW, x / w * 0.75 + noise[y][x % 16] * 0.25)
                    im.putpixel((x, y + f * h), (*((226, 232, 236) if puff > 0.62 else (178, 184, 188) if puff > 0.54 else ember), 255))
    return im


FLAMES = (
    ("......#.........", "......##........", ".....###...#....", "....####...##...", "....#####..##...", "...######.###...",
     "..####o######...", "..###ooo#####.#.", ".####ooo##o####.", ".###oooo#ooo###.", ".###ooiooooo###.", ".###oiiioioo###.",
     "..##oiiiiioo##..", "..###oiiiio###..", "...###oiio###...", ".....######....."),
    (".........#......", "........##......", "...#....###.....", "..##...####.....", "..##..#####.....", "..###.######....",
     "...#####o####...", ".#.####ooo###...", ".####o##ooo####.", ".###ooo#oooo###.", ".###oooooioo###.", ".###ooioiiio###.",
     "..##ooiiiiio##..", "..###oiiiio###..", "...###oiio###...", ".....######....."),
)


def flame_button(colours, fill, raised, frames=1):
    _, _, w, h = FLAME
    im = Image.new("RGBA", (w, h * frames))
    d = ImageDraw.Draw(im)
    for f in range(frames):
        box(d, 0, f * h, w, h, fill, WHITE if raised else DARK, DARK if raised else WHITE)
        for y, row in enumerate(FLAMES[f % 2]):
            for x, c in enumerate(row):
                if c != ".":
                    im.putpixel((4 + x, f * h + 4 + y), (*colours["#oi".index(c)], 255))
    return im


def save(name, im, frames=1, frametime=0, height=0, interpolate=False):
    path = GUI / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path, optimize=True)
    if frames > 1:
        animation = {"width": im.width, "height": height, "frametime": frametime, "interpolate": interpolate}
        Path(f"{path}.mcmeta").write_text(json.dumps({"animation": animation}, indent=2) + "\n")


hot = (GLOW[2], GLOW[3], GLOW[5])
save("bloomery", background(random.Random(1), [(62, 40)]))
save("crucible", background(random.Random(1), [(62, 31), (62, 49)], heat=True))
BRONZE = BLOCK.with_name("bronze_casing.png")
save("steam_bloomery", background(random.Random(1), [(62, 40)], block=BRONZE, strength=0.4))
save("steam_crucible", background(random.Random(1), [(62, 31), (62, 49)], heat=True, block=BRONZE, strength=0.4))
save("blast_furnace", background(random.Random(1), [(62, 40)], block=BLOCK.with_name("fire_bricks.png"), strength=0.7))
save("sprites/hearth/mix_channel", channel(random.Random(4), MIX))
save("sprites/hearth/mix", mix(random.Random(6)), 8, 3, MIX[3])
save("sprites/hearth/heat", thermometer(random.Random(5)))
save("sprites/hearth/fuel", charcoal(random.Random(2), 1))
save("sprites/hearth/fuel_lit", charcoal(random.Random(2), 4), 4, 10, FUEL[3], True)
save("sprites/hearth/channel", channel(random.Random(4)))
save("sprites/hearth/progress", molten(random.Random(3)), 8, 3, ARROW[3])
save("sprites/hearth/flame_cold", flame_button(((112, 112, 112), (128, 128, 128), (150, 150, 150)), SLOT, False))
save("sprites/hearth/flame_ready", flame_button(((128, 74, 40), (178, 108, 52), (222, 166, 100)), CLAY[2], True))
save("sprites/hearth/flame_lit", flame_button(hot, (64, 36, 26), False, 2), 2, 6, FLAME[3])
save("cultivator", cultivator())
save("sprites/cultivator/pick", button(BASKET))
save("sprites/cultivator/cut", button(AXE))
save("sprites/electric/water", cylinder(water))
save("sprites/electric/tall_energy", cylinder(charge))
