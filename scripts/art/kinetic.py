#!/usr/bin/env python3
"""Shafts, gearboxes, clutches and the machines, coloured from vanilla's Programmer Art.

Turning parts stand still as models; their textures move, like Better Than Wolves' axles did (drawn from scratch, nothing of it is
used). A new material needs one line in MATERIALS. Usage: scripts/art/kinetic.py <programmer_art.zip>
"""
import json
import math
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import BRONZE_BLOCK, STEEL, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
MATERIALS = {"wooden": "oak_planks", "iron": "iron_block", "bronze": "bronze", "steel": "steel"}
# around the shaft, 6 pixels to a side: a lit edge and a dark groove, so that turning can be seen
AROUND = [0.05, 0.75, 0.95, 0.6, 0.45, 0.3]
art = zipfile.ZipFile(sys.argv[1])


def vanilla(name):
    if name == "bronze":  # vanilla has none
        return tinted(vanilla("iron_block"), BRONZE_BLOCK, 0.4, 0.75).convert("RGB")
    if name == "steel":
        return tinted(vanilla("iron_block"), STEEL, 0.3, 0.75).convert("RGB")
    return Image.open(art.open(f"assets/minecraft/textures/block/{name}.png")).convert("RGB")


def ramp(im):
    """The texture's own colours, from dark to light, with a darker one in front for grooves."""
    colours = sorted((im.getpixel((x, y)) for x in range(16) for y in range(16)), key=sum)
    steps = [colours[round(i / 5 * 255)] for i in range(6)]
    return [tuple(round(c * 0.55) for c in steps[0])] + steps


def shade(colours, level):
    return colours[max(0, min(len(colours) - 1, round(level * (len(colours) - 1))))]


def save(name, frames, frametime=2):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * i))
    strip.save(OUT / f"{name}.png")
    if len(frames) > 1:
        (OUT / f"{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": frametime}}) + "\n")


def shaft(colours, frame):
    """The length is up and down, the way around is left and right."""
    im, rng = Image.new("RGBA", (16, 16)), random.Random(3)
    noise = [[rng.uniform(-0.13, 0.13) for _ in range(6)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            around = (x - 5 - frame) % 6
            im.putpixel((x, y), (*shade(colours, AROUND[around] + noise[y][around]), 255))
    return im


def hub(im, colours, frame):
    """The end of a shaft in the middle of a face, with a cross that turns a quarter in 4 frames."""
    for y in range(5, 11):
        for x in range(5, 11):
            dx, dy = x - 7.5, y - 7.5
            angle = (math.degrees(math.atan2(dy, dx)) - frame * 22.5) % 90
            level = 0.1 if min(angle, 90 - angle) < 18 and max(abs(dx), abs(dy)) > 1 else 0.75
            im.putpixel((x, y), (*shade(colours, level), 255))
    return im


def ring(im, colours, lo, hi, level):
    for i in range(lo, hi + 1):
        for x, y in ((i, lo), (lo, i), (i, hi), (hi, i)):
            im.putpixel((x, y), (*shade(colours, level + (0.2 if x == lo or y == lo else 0)), 255))


def casing(name, colours, frame):
    """A full block with a frame around it and a bearing in the middle."""
    im = vanilla(name).convert("RGBA")
    ring(im, colours, 0, 15, 0.25)
    ring(im, colours, 4, 11, 0.0)
    return hub(im, colours, frame)


def blade(frame):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r, tooth = math.hypot(dx, dy), (math.degrees(math.atan2(dy, dx)) + frame * 7.5) % 30 / 30
            if r < 6.2 + tooth * 1.4:
                level = 0.6 if r > 5.6 else 0.0 if r < 1.5 else 0.2 + 0.2 * ((x * 7 + y * 5) % 3 == 0)
                im.putpixel((x, y), (*shade(ramps["iron"], level), 255))
    return im


ramps = {m: ramp(vanilla(t)) for m, t in MATERIALS.items()}
for m, texture in MATERIALS.items():
    colours = ramps[m]
    save(f"{m}_shaft", [shaft(colours, 0)])
    save(f"{m}_shaft_turning", [shaft(colours, f) for f in range(6)])
    save(f"{m}_shaft_end", [hub(vanilla(texture).convert("RGBA"), colours, 0)])
    save(f"{m}_gearbox", [casing(texture, colours, 0)])
    save(f"{m}_gearbox_turning", [casing(texture, colours, f) for f in range(4)], 3)
    plate = vanilla(texture).convert("RGBA")
    ring(plate, colours, 2, 13, 0.25)
    save(f"{m}_clutch", [plate])

wood, iron = ramps["wooden"], ramps["iron"]
save("saw_side", [casing("oak_planks", wood, 0)])
save("saw_side_turning", [casing("oak_planks", wood, f) for f in range(4)], 3)
front = vanilla("oak_planks").convert("RGBA")
ring(front, wood, 0, 15, 0.25)
ring(front, iron, 3, 12, 0.5)
for y in range(4, 12):
    for x in range(4, 12):
        front.putpixel((x, y), (*shade(wood, 0.0 if y > 4 else 0.1), 255))
save("saw_front", [front])
top = vanilla("iron_block").convert("RGBA")
ring(top, iron, 0, 15, 0.3)
for y in range(1, 15):
    for x in (7, 8):
        top.putpixel((x, y), (*shade(iron, 0.0), 255))
save("saw_top", [top])
save("saw_blade", [blade(0)])
save("saw_blade_turning", [blade(f) for f in range(4)], 1)

# the crafting table on a shaft: iron corners, and a hole for what it made
for side in ("front", "side", "top"):
    im = vanilla("crafting_table_" + side).convert("RGBA")
    for x in range(16):
        for y in range(16):
            edge = min(x, 15 - x), min(y, 15 - y)
            if max(edge) < 5 and min(edge) < 2:
                im.putpixel((x, y), (*shade(iron, 0.25 if max(edge) == 4 or min(edge) == 1 else 0.8 if edge == (0, 2) or edge == (2, 0) else 0.55), 255))
    if side == "front":
        for y in range(6, 13):
            for x in range(4, 12):
                rim = x in (4, 11) or y in (6, 12)
                im.putpixel((x, y), (*(shade(iron, 0.7 if y == 6 or x == 4 else 0.3) if rim else shade(wood, 0.0)), 255))
    if side == "side":
        ring(im, iron, 4, 11, 0.3)
        hub(im, iron, 0)
    save("automatic_workbench_" + side, [im])

stone = ramp(vanilla("stone"))
hide = Image.open(art.open("assets/minecraft/textures/item/leather.png")).convert("RGBA")
leather = sorted({p[:3] for _, p in hide.getcolors() if p[3]}, key=sum)


def runner(frame):
    """The turning upper stone, seen from above: grooves that turn an eighth in 4 frames."""
    im = vanilla("stone").convert("RGBA")
    ring(im, wood, 0, 15, 0.3)
    for y in range(1, 15):
        for x in range(1, 15):
            dx, dy = x - 7.5, y - 7.5
            r, angle = math.hypot(dx, dy), (math.degrees(math.atan2(dy, dx)) - frame * 11.25) % 45
            if r > 7:
                colour = shade(wood, 0.0)
            elif r < 2:
                colour = shade(stone, 0.0)
            elif angle < 9 + 14 / r:
                colour = shade(stone, 0.15)
            else:
                continue
            im.putpixel((x, y), (*colour, 255))
    return im


def mill_side(frame):
    """Two stones on top of each other, with a bearing for the shaft."""
    im = vanilla("stone").convert("RGBA")
    ring(im, stone, 0, 15, 0.3)
    for x in range(16):
        im.putpixel((x, 3), (*shade(stone, 0.0), 255))
    ring(im, wood, 4, 11, 0.0)
    return hub(im, wood, frame)


save("millstone_side", [mill_side(0)])
save("millstone_side_turning", [mill_side(f) for f in range(4)], 3)
front = vanilla("stone").convert("RGBA")
ring(front, stone, 0, 15, 0.3)
for x in range(16):
    front.putpixel((x, 3), (*shade(stone, 0.0), 255))
ring(front, wood, 3, 12, 0.5)
for y in range(4, 12):
    for x in range(4, 12):
        front.putpixel((x, y), (*shade(wood, 0.0 if y > 4 else 0.1), 255))
save("millstone_front", [front])
save("millstone_top", [runner(0)])
save("millstone_top_turning", [runner(f) for f in range(4)], 3)

pleats, rng = Image.new("RGBA", (16, 16)), random.Random(5)
for y in range(16):
    for x in range(16):
        pleats.putpixel((x, y), (*shade(leather, (0.9, 0.65, 0.4, 0.15)[y % 4] + rng.uniform(-0.12, 0.12)), 255))
save("bellows_leather", [pleats])
nozzle = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        nozzle.putpixel((x, y), (*shade(iron, 0.05 if 7 <= x <= 8 and 11 <= y <= 12 else 0.2 + rng.uniform(-0.05, 0.15)), 255))
save("bellows_nozzle", [nozzle])

cloth = [(176, 170, 154), (203, 197, 180), (221, 216, 200), (233, 229, 215), (243, 240, 229)]
sail = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        weave = 0.75 if (x + y) % 2 else 0.6
        sail.putpixel((x, y), (*shade(cloth, weave + rng.uniform(-0.2, 0.3)), 255))
save("windmill_sail", [sail])

flour = Image.open(art.open("assets/minecraft/textures/item/sugar.png")).convert("RGBA")
for y in range(16):
    for x in range(16):
        r, g, b, a = flour.getpixel((x, y))
        flour.putpixel((x, y), (round(r * 0.97), round(g * 0.91), round(b * 0.76), a))
flour.save(OUT.parent / "item" / "flour.png")
for name, source, dark, light in (("brick_dust", "gunpowder", (92, 40, 28), (206, 116, 88)), ("fire_clay", "clay_ball", (112, 84, 62), (238, 208, 168))):
    im = Image.open(art.open(f"assets/minecraft/textures/item/{source}.png")).convert("RGBA")
    greys = [sum(p[:3]) / 3 for p in im.getdata() if p[3]]
    for y in range(16):
        for x in range(16):
            *rgb, a = im.getpixel((x, y))
            if a:
                level = (sum(rgb) / 3 - min(greys)) / (max(greys) - min(greys))
                im.putpixel((x, y), (*(round(d + (l - d) * level) for d, l in zip(dark, light)), a))
    im.save(OUT.parent / "item" / f"{name}.png", optimize=True)

lining = vanilla("iron_block").convert("RGBA")
for y in range(16):
    for x in range(16):
        r, g, b, _ = lining.getpixel((x, y))
        lining.putpixel((x, y), (round(r * 0.72), round(g * 0.72), round(b * 0.74), 255))
ring(lining, iron, 0, 15, 0.35)
for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
    lining.putpixel((x, y), (*shade(iron, 0.1), 255))  # rivets
save("crucible_lining", [lining])

# siding: three thin boards, each lapping over the one below
planks = vanilla("oak_planks").convert("RGBA")
siding = Image.new("RGBA", (16, 16))
for board in range(3):
    top = 2 + 4 * board
    for y in range(4):
        for x in range(1, 15):
            edge = x in (1, 14) or y == 3
            r, g, b, _ = planks.getpixel((x, 4 * board + min(y, 2)))
            light = 0.55 if edge else 1.12 if y == 0 else 1
            siding.putpixel((x, top + y), (*(min(255, round(c * light)) for c in (r, g, b)), 255))
siding.save(OUT.parent / "item" / "siding.png")


HOLE = (24, 24, 28)


FINGERS = """
.aab....aab.
.abc....abc.
.abc....abc.
.cccc..cccc.
..aab..aab..
..abc..abc..
...cc..cc...
............
....aaab....
....abbc....
....cccc....
....abbc...."""  # two and a thumb


def arm(part):
    """Block breaker, placer and mechanical hand: stone in an iron frame, with the drill, the opening or the shaft's hole in the middle."""
    stone, iron, bronze = vanilla("cobblestone"), ramp(vanilla("iron_block")), ramp(vanilla("bronze"))
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            rim = min(x, y, 15 - x, 15 - y)
            dx, dy = x - 7.5, y - 7.5
            far = math.hypot(dx, dy)
            c = stone.getpixel((x, y))
            if rim < 2:
                c = shade(iron, 0.95 if x == 0 or y == 0 else 0.45 if x == 15 or y == 15 else 0.75)
            elif part == "side" and far < 3.6:
                c = shade(iron, 0.9) if far < 1.5 else HOLE
            elif part == "breaker" and far < 5.6:
                tooth = abs(abs(dx) - abs(dy)) < 1.1 or min(abs(dx), abs(dy)) < 1
                c = shade(iron, 1 if far < 1.5 else 0.9 if dx + dy < 0 else 0.55) if tooth else HOLE
            elif part == "placer" and rim > 3:
                c = shade(iron, 0.35) if rim == 4 else HOLE
            elif part == "hand" and rim > 1:
                c = {"a": shade(bronze, 0.95), "b": shade(bronze, 0.7), "c": shade(bronze, 0.3)}.get(FINGERS.split()[y - 2][x - 2], HOLE)
            elif part == "back" and rim > 5:
                c = HOLE
            im.putpixel((x, y), (*c, 255))
    return im


for name, part in (("arm_side", "side"), ("arm_back", "back"), ("block_breaker_front", "breaker"), ("block_placer_front", "placer"), ("mechanical_hand_front", "hand")):
    save(name, [arm(part)])
