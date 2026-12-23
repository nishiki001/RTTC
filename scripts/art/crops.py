#!/usr/bin/env python3
"""Flax, rice, coffee, tea and fruit trees: the plants are drawn here, seeds, bread, leaves and saplings are vanilla's in other colours.

Usage: scripts/art/crops.py <programmer_art.zip> <minecraft client resources.jar>
"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
GREEN = [(20, 62, 10), (38, 98, 18), (62, 134, 30), (96, 168, 50)]
STRAW = [(98, 84, 24), (150, 134, 42), (196, 178, 74), (228, 212, 120)]
BARK = [(52, 36, 20), (78, 56, 32), (100, 74, 44), (118, 90, 56)]
LEAF = [(16, 48, 16), (28, 72, 24), (42, 96, 34)]
CHERRY = [(140, 20, 18), (200, 36, 30), (240, 96, 80)]
BLUE = [(48, 70, 168), (92, 122, 222), (150, 178, 250)]
GOLD = [(132, 92, 20), (186, 142, 40), (222, 184, 78), (246, 222, 138)]
RICE = [(120, 108, 84), (188, 176, 146), (232, 224, 204), (255, 252, 242)]
RAPE = [(176, 132, 8), (232, 196, 24), (252, 232, 72)]
RAPE_SEED = [(20, 16, 18), (44, 36, 38), (76, 62, 58), (120, 100, 84)]
FLAX_SEED = [(44, 26, 10), (88, 56, 24), (134, 90, 44), (176, 128, 74)]
CRUST = [(110, 82, 44), (176, 146, 96), (222, 200, 154), (248, 236, 206)]
art, game = (zipfile.ZipFile(p) for p in sys.argv[1:3])


def stem(im, noise, x, height, ramp, lean=0):
    """From the ground up; returns where it ends."""
    for i in range(height):
        px = x + round(lean * i / 15)
        if 0 <= px < 16:
            im.putpixel((px, 15 - i), (*noise.choice(ramp[:3] if i < height // 2 else ramp[1:]), 255))
    return x + round(lean * (height - 1) / 15), 16 - height


def put(im, x, y, colour):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), (*colour, 255))


def flax(stage):
    im, noise = Image.new("RGBA", (16, 16)), random.Random(7)
    for i, x in enumerate((2, 5, 8, 11, 14)):
        height = (3, 7, 11, 13)[stage] + (0, 1, -1, 1, 0)[i]
        tx, ty = stem(im, noise, x, height, GREEN)
        for y in range(ty + 2 + i % 2, 15, 3):  # small leaves
            put(im, x + (1 if (y // 3 + i) % 2 else -1), y, noise.choice(GREEN[1:]))
        if stage == 3:
            for dx, dy, c in ((0, -1, 1), (-1, 0, 1), (1, 0, 0), (0, 0, 2), (0, 1, 0)):
                put(im, tx + dx, max(0, ty + dy), BLUE[c])
    return im


def rapeseed(stage):
    """Like flax, but with broad leaves and at last a crown of yellow flowers that hides the stems."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(5)
    for i, x in enumerate((1, 4, 7, 10, 13)):
        height = (3, 6, 11, 13)[stage] + (0, 1, -1, 1, 0)[i]
        tx, ty = stem(im, noise, x, height, GREEN)
        for y in range(ty + 3 + i % 2, 15, 3):
            side = 1 if (y // 3 + i) % 2 else -1
            put(im, x + side, y, noise.choice(GREEN[1:]))
            put(im, x + 2 * side, y - 1, noise.choice(GREEN[2:]))
        if stage == 3:
            for dx, dy, c in ((0, -1, 2), (-1, 0, 1), (1, 0, 2), (0, 0, 2), (0, 1, 1), (-1, 2, 1), (1, 2, 0), (0, 3, 0)):
                put(im, tx + dx, max(0, ty + dy), RAPE[c])
    return im


def coffee(stage):
    """A dark bush, at last with red cherries."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(11)
    height, wide = ((4, 2), (8, 3), (12, 5), (13, 6))[stage]
    stem(im, noise, 7, height, BARK)
    stem(im, noise, 8, height - 1, BARK)
    for y in range(16 - height, 15):
        reach = wide - abs(y - (16 - height * 0.6)) * wide / height
        for x in range(16):
            if abs(x - 7.5) <= reach and noise.random() < 0.72:
                put(im, x, y, noise.choice(LEAF if y < 12 else LEAF[:2]))
    if stage == 3:
        for x, y in ((4, 7), (10, 6), (7, 9), (12, 10), (3, 11), (9, 12), (6, 5)):
            put(im, x, y, CHERRY[1])
            put(im, x + 1, y, CHERRY[0])
            put(im, x, y - 1, CHERRY[2])
    return im


def bean(ramp):
    im = Image.new("RGBA", (16, 16))
    for cx, cy in ((5, 6), (10, 9), (5, 12)):
        for x in range(cx - 3, cx + 4):
            for y in range(cy - 2, cy + 3):
                far = ((x - cx) / 3.2) ** 2 + ((y - cy) / 2.3) ** 2
                if far <= 1:
                    put(im, x, y, ramp[0] if far > 0.72 or y == cy and x != cx - 2 else ramp[2] if y < cy and x <= cx else ramp[1])
    return im


CUP = """
................
................
................
................
..##########....
..#cccccccc#....
..#wccccccl###..
..#wwwwwwll#.#..
..#wwwwwlll#.#..
..#wwwwwlll###..
..#wwwwllll#....
...#wwwlll#.....
...########.....
................
................
................
"""


def cup(inside):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(CUP.split()):
        for x, c in enumerate(row):
            if c != ".":
                put(im, x, y, {"#": (92, 84, 74), "w": (240, 236, 226), "l": (204, 196, 182), "c": inside[(x + y) % 2]}[c])
    return im


def rice(stage):
    """The part under water."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(3)
    for x in (2, 4, 6, 9, 11, 13)[:: 1 if stage else 2]:
        stem(im, noise, x, (5, 9, 14, 16)[stage] - (noise.randrange(3) if stage < 3 else 0), GREEN, noise.choice((-1, 0, 1)) if stage < 3 else 0)
    return im


def ears(stage):
    """Above the water; they bend over when ripe."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(5)
    for i, x in enumerate((2, 4, 6, 9, 11, 13)):
        ramp = STRAW if stage == 3 else GREEN
        tx, ty = stem(im, noise, x, (4, 8, 11, 12)[stage] + noise.choice((-1, 0, 1)), ramp)
        if stage < 2:
            continue
        side = -1 if i % 2 else 1
        for step in range(5 if stage == 3 else 3):
            grain = noise.choice(GOLD[1:] if stage == 3 else GREEN[2:])
            put(im, tx + side * min(2, (step + 1) // 2), ty - 1 + step, grain)
            if stage == 3 and step:
                put(im, tx + side * min(3, step // 2 + 1), ty - 1 + step, noise.choice(GOLD[:3]))
    return im


def recoloured(name, ramp):
    path = f"assets/minecraft/textures/item/{name}.png"
    source = art if path in art.namelist() else game  # the pack leaves out what never changed
    im = Image.open(io.BytesIO(source.read(path))).convert("RGBA")
    solid = [(x, y) for x in range(16) for y in range(16) if im.getpixel((x, y))[3]]
    levels = {at: sum(im.getpixel(at)[:3]) for at in solid}
    low, high = min(levels.values()), max(levels.values())
    for at in solid:
        im.putpixel(at, (*shade(ramp, (levels[at] - low) / (high - low)), 255))
    return im


BALL = """
................
................
......####......
.....#wwww#.....
....#wwwlww#....
....#wlwwww#....
...#wwwwwwlw#...
...#wwlwwwww#...
..#wwwwwwwwlw#..
..#wlwwwlwwwl#..
.#wwwwwwwlwwww#.
.#wlwwwwwwwlwl#.
.#lwwlwwwwwwll#.
..############..
................
................
"""
BALL_COLOURS = {"#": RICE[0], "w": RICE[3], "l": RICE[2]}


def ball():
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(BALL.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*BALL_COLOURS[c], 255))
    return im


for i in range(4):
    coffee(i).save(OUT / f"block/coffee_plant_stage{i}.png", optimize=True)
    rapeseed(i).save(OUT / f"block/rapeseed_stage{i}.png", optimize=True)
    flax(i).save(OUT / f"block/flax_stage{i}.png", optimize=True)
    rice(i).save(OUT / f"block/rice_stage{i}.png", optimize=True)
    ears(i).save(OUT / f"block/rice_ears_stage{i}.png", optimize=True)
recoloured("wheat_seeds", FLAX_SEED).save(OUT / "item/flax_seeds.png", optimize=True)
recoloured("wheat_seeds", RAPE_SEED).save(OUT / "item/rapeseed.png", optimize=True)
recoloured("wheat_seeds", RICE).save(OUT / "item/rice.png", optimize=True)
recoloured("bread", CRUST).save(OUT / "item/rice_bread.png", optimize=True)
ball().save(OUT / "item/rice_ball.png", optimize=True)
bean([(56, 76, 36), (112, 134, 72), (160, 178, 112)]).save(OUT / "item/coffee_beans.png", optimize=True)
bean([(34, 18, 8), (78, 44, 22), (122, 76, 42)]).save(OUT / "item/roasted_coffee_beans.png", optimize=True)
cup([(176, 168, 154), (188, 180, 166)]).save(OUT / "item/cup.png", optimize=True)
cup([(62, 34, 16), (86, 50, 26)]).save(OUT / "item/coffee.png", optimize=True)


# tea
def tea_bush(stage):
    im, noise = Image.new("RGBA", (16, 16)), random.Random(11)
    top, wide = (9, 5, 2, 1)[stage], (3, 5, 6.5, 7)[stage]
    for y in range(top, 15):
        reach = wide * (1 - ((y - top) / (15 - top) - 0.45) ** 2 * 1.4)
        for x in range(16):
            if abs(x - 7.5) <= reach and noise.random() < 0.88:
                put(im, x, y, noise.choice(LEAF if y > top + 5 else LEAF[1:] + [(58, 116, 46)]))
    for x in (7, 8):
        put(im, x, 15, BARK[2])
        put(im, x, 14, BARK[1])
    if stage == 3:  # the young tips are what is picked
        for x, y in ((3, 4), (6, 1), (10, 2), (13, 5), (5, 7), (9, 6), (12, 9), (2, 9)):
            for dx, dy, c in ((0, 0, (196, 226, 104)), (1, 0, (150, 196, 70)), (0, 1, (150, 196, 70))):
                put(im, x + dx, y + dy, c)
    return im


def drawn(rows, colours):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                put(im, x, y, colours[c])
    return im


SPRIG = """
................
.......##.......
......#ab#......
......#ab#......
......#aab#.....
..###.#abb#.###.
.#aab##ab##aab#.
.#abbb#ab#abbb#.
..#abbb##abbb#..
...##bb#bbb##...
.....##b##......
.......#........
.......#........
......#.........
................
................
"""
HEAP = """
................
................
................
................
................
......a.b.......
....b.cab.c.....
...acbbcabca....
..bcabcbacbcb...
..acbcabcbacca..
.bcabacbcabcbab.
.acbcbbacbcabca.
..aabacabbacaa..
................
................
................
"""
LEMON = """
................
................
..........#.....
.......####.....
.....##bbb##....
....#bbaabbb#...
...#bbaabbbbc#..
...#baabbbbbc#..
..#bbabbbbbcc#..
..#bbbbbbbbc#...
..#bbbbbbbcc#...
..#cbbbbccc#....
.#cccccccc#.....
.##.######......
................
................
"""
MANGO = """
................
........##......
........#.......
.....####.......
...##aabb##.....
..#aaabbbbb#....
..#aabbbbbcc#...
.#aabbbbbbccc#..
.#abbbbbbcccc#..
.#bbbbbbcccdd#..
..#bbbbcccddd#..
..#bbbcccdddd#..
...#bcccdddd#...
....##cddd##....
......####......
................
"""
SALAD = """
................
................
................
.....ll..rr.....
...rrlLmmrRmm...
..rRrLLmMmrMmm..
.#mmrllMmmllmr#.
.##############.
.#wwwwwwwwwwww#.
.#wbbbbbbbbbbw#.
..#bbbbbbbbbb#..
..#bbbbbbbbbb#..
...#bbbbbbbb#...
....########....
................
................
"""
SACK = """
................
.....#....#.....
.....##..##.....
......#ss#......
.....#tttt#.....
....#sSSSss#....
...#sSSSSsss#...
..#sSSSgSssss#..
..#sSSggGssss#..
..#sSggGGGsss#..
..#sSSGGGssss#..
..#sssSGsssss#..
..#ssssGssssd#..
...#ddddddddd#..
....########....
................
"""
for i in range(4):
    tea_bush(i).save(OUT / f"block/tea_bush_stage{i}.png", optimize=True)
drawn(SPRIG, {"#": LEAF[0], "a": (120, 178, 66), "b": (72, 132, 44)}).save(OUT / "item/tea_leaves.png", optimize=True)
drawn(HEAP, {"a": (38, 26, 14), "b": (74, 50, 26), "c": (62, 70, 32)}).save(OUT / "item/dried_tea.png", optimize=True)
cup([(172, 92, 24), (190, 108, 34)]).save(OUT / "item/tea.png", optimize=True)
lemon_tea = cup([(214, 148, 44), (226, 166, 58)])
honey_tea = cup([(198, 110, 16), (222, 138, 28)])
xs = [(x, y) for y, row in enumerate(CUP.split()) for x, c in enumerate(row) if c == "c"]
for x, y in xs[1:3] + xs[len(xs) // 2:len(xs) // 2 + 2]:
    put(lemon_tea, x, y, (255, 240, 90))
    put(honey_tea, x, y, (255, 206, 84))
lemon_tea.save(OUT / "item/lemon_tea.png", optimize=True)
honey_tea.save(OUT / "item/honey_tea.png", optimize=True)

# fruit
drawn(LEMON, {"#": (128, 98, 8), "a": (255, 252, 190), "b": (252, 226, 60), "c": (222, 180, 28)}).save(OUT / "item/lemon.png", optimize=True)
drawn(MANGO, {"#": (92, 40, 14), "a": (255, 214, 92), "b": (252, 168, 40), "c": (232, 104, 36), "d": (186, 52, 40)}).save(OUT / "item/mango.png", optimize=True)
drawn(SALAD, {"#": (58, 36, 16), "w": (150, 108, 62), "b": (118, 82, 44), "r": (206, 32, 30), "R": (255, 120, 110), "l": (252, 226, 60), "L": (255, 250, 180), "m": (250, 160, 40), "M": (255, 206, 100)}).save(OUT / "item/fruit_salad.png", optimize=True)
drawn(SACK, {"#": (66, 48, 26), "s": (190, 160, 110), "S": (216, 190, 142), "d": (156, 126, 80), "t": (120, 62, 30), "g": (110, 176, 60), "G": (58, 122, 36)}).save(OUT / "item/fertilizer.png", optimize=True)

SPOTS = [(3, 3), (11, 5), (6, 11), (13, 13)]
TREES = {  # leaves, blossom, ripe fruit
    "apple": ("oak", [(22, 58, 14), (52, 104, 32), (84, 146, 54)], ((255, 214, 226), (244, 150, 180)), ((214, 24, 24), (255, 128, 120), (128, 8, 12))),
    "lemon": ("birch", [(18, 66, 30), (48, 120, 54), (98, 172, 84)], ((255, 255, 255), (238, 224, 130)), ((250, 222, 50), (255, 250, 170), (176, 132, 10))),
    "walnut": ("oak", [(34, 62, 16), (72, 104, 34), (112, 140, 58)], ((206, 214, 120), (160, 176, 76)), ((150, 100, 52), (206, 158, 98), (84, 52, 24))),
    "mango": ("jungle", [(14, 46, 20), (32, 84, 34), (66, 122, 50)], ((250, 226, 150), (216, 160, 80)), ((248, 150, 36), (255, 212, 100), (178, 48, 30))),
}


def fruits(im, stage, blossom, ripe):
    im = im.copy()
    for x, y in SPOTS:
        if stage == 1:
            for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)):
                put(im, x + dx, y + dy, blossom[0])
            put(im, x, y, blossom[1])
            continue
        middle, light, dark = ripe if stage == 3 else ((120, 170, 50), (170, 210, 90), (60, 100, 24))
        size = 3 if stage == 3 else 2
        for dx in range(size):
            for dy in range(size):
                put(im, x - 1 + dx, y - 1 + dy, dark if dx + dy >= 2 * size - 3 + (size == 2) else middle)
        put(im, x - 1, y - 1, light)
        put(im, x, y - 2, BARK[1])
    return im


for name, (wood, leaves, blossom, ripe) in TREES.items():
    source = Image.open(io.BytesIO(art.read("assets/minecraft/textures/block/oak_leaves.png"))).convert("RGBA")
    grey = {(x, y): sum(source.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if source.getpixel((x, y))[3]}
    low, high = min(grey.values()), max(grey.values())
    plain = Image.new("RGBA", (16, 16))
    for at, value in grey.items():
        plain.putpixel(at, (*shade(leaves, (value - low) / (high - low)), 255))
    plain.save(OUT / f"block/{name}_leaves.png", optimize=True)
    for stage in (1, 2, 3):
        fruits(plain, stage, blossom, ripe).save(OUT / f"block/{name}_leaves_{stage}.png", optimize=True)
    sapling = Image.open(io.BytesIO(art.read(f"assets/minecraft/textures/block/{wood}_sapling.png"))).convert("RGBA")
    for i, (x, y) in enumerate(((5, 5), (10, 3), (11, 8), (6, 9))):
        put(sapling, x, y, ripe[0])
        put(sapling, x + 1, y, ripe[0])
        put(sapling, x, y + 1, ripe[2])
        put(sapling, x + 1, y + 1, ripe[2])
    sapling.save(OUT / f"block/{name}_sapling.png", optimize=True)


# the odd ones
PEPPER = [(110, 14, 8), (196, 34, 14), (246, 92, 24), (255, 196, 72)]
BELL = [(70, 74, 150), (128, 140, 220), (192, 206, 252), (248, 252, 255)]
SLIME = [(40, 92, 34), (78, 146, 62), (118, 190, 92), (176, 232, 146)]
RUST = [(74, 34, 20), (122, 58, 32), (168, 88, 50), (206, 128, 82)]
DUSK = [(24, 44, 52), (38, 72, 76), (58, 104, 98), (90, 140, 124)]


def fire_pepper(stage):
    im, noise = Image.new("RGBA", (16, 16)), random.Random(9)
    for i, x in enumerate((3, 8, 13)):
        height = (3, 7, 10, 11)[stage] + (0, 2, -1)[i]
        stem(im, noise, x, height, GREEN)
        for y in range(16 - height, 14, 2):
            for side in (-1, 1):
                put(im, x + side, y + (side + 1) // 2, noise.choice(GREEN[1:]))
                if stage and noise.random() < 0.6:
                    put(im, x + 2 * side, y + 1, noise.choice(GREEN[:3]))
        if stage >= 2:
            ramp = PEPPER if stage == 3 else GREEN
            for dx, y in ((-2, 17 - height), (2, 19 - height), (-1, 22 - height)):
                for step in range(4 if stage == 3 else 2):
                    put(im, x + dx, y + step, ramp[(2, 1, 1, 0)[step]])
    return im


def moonbell(stage):
    """Hanging bells on a bent stem."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(4)
    for i, x in enumerate((2, 7, 12)):
        height, side = (3, 6, 10, 12)[stage] + (0, 2, -1)[i], 1 if i % 2 else -1
        tx, ty = stem(im, noise, x, height, DUSK)
        for y in range(ty + 4, 15, 3):
            put(im, x - side, y, noise.choice(DUSK[1:]))
            put(im, x - 2 * side, y - 1, noise.choice(DUSK[1:]))
        if stage >= 2:
            put(im, tx + side, ty, DUSK[2])
            for dx, dy, c in ((1, 1, 1), (2, 1, 1), (1, 2, 2), (2, 2, 2), (0, 3, 1), (1, 3, 3), (2, 3, 2), (3, 3, 1)) if stage == 3 else ((1, 1, 0), (1, 2, 1)):
                put(im, tx + side * dx, ty + dy, BELL[c])
    return im


def slime_bulb(stage):
    """Round lumps that get fatter."""
    im = Image.new("RGBA", (16, 16))
    size = (1.2, 2.0, 2.8, 3.6)[stage]
    for cx, lift in ((4, 0), (11.5, 0), (7.5, (0, 0, 4, 6)[stage])):
        cy = 16 - size - lift
        for x in range(16):
            for y in range(16):
                far = (x - cx) ** 2 + (y + 0.5 - cy) ** 2
                if far <= size ** 2:
                    light = (cx - x) + (cy - y)
                    put(im, x, y, SLIME[0] if far > (size - 0.9) ** 2 else SLIME[3] if light > size * 0.7 else SLIME[1] if light < -size * 0.5 else SLIME[2])
        if stage == 3:
            put(im, round(cx), round(cy), SLIME[0])
    return im


def mars_potato(stage):
    """Broad dark leaves close to the ground, at last with pale flowers and the first potatoes to be seen."""
    im, noise = Image.new("RGBA", (16, 16)), random.Random(6)
    for cx, lift in ((3, 0), (12, 1), (8, 2)):
        height = (3, 6, 8, 9)[stage] + (lift if stage else 0)
        stem(im, noise, cx, height, DUSK)
        for k, y in enumerate(range(16 - height, 15, 2)):
            for side in (-1, 1):
                for step in range(1, (2, 3, 4, 4)[stage]):
                    put(im, cx + side * step, y + (step - 1) // 2 + (side + 1) // 2, (DUSK[3], DUSK[2], DUSK[1])[step - 1])
        if stage == 3:
            for dx, dy, c in ((0, -1, 3), (-1, 0, 2), (1, 0, 2), (0, 0, 3)):
                put(im, cx + dx, 16 - height + dy, ((0, 0, 0), (0, 0, 0), (226, 196, 214), (250, 238, 244))[c])
            for dx, dy, c in ((-1, 14, 2), (0, 14, 3), (1, 14, 1), (-1, 15, 1), (0, 15, 1), (1, 15, 0)):
                put(im, cx + dx + 1, dy, RUST[c])
    return im


PEPPERS = """
................
...........##...
..........#ff#..
.........#ff#...
........#ff##...
......##gg##....
.....#dcggb#....
....#dccbbb#....
....#ccbbbb#....
...#ccbbbba#....
...#cbbbba#.....
..#cbbbba#......
..#bbbaa#.......
.#bbaa##........
.#a###..........
.##.............
"""
BELLS = """
................
......####......
.....#ffff#.....
....#f####f#....
....#f#...#f#...
...##f##...#f#..
..#abba#...###..
..#bccb#..#ab#..
.#abdcba#.#bcb#.
.#bcddcb#.#bdc#.
.#bcddcb#.#cdc#.
#abcdccba#abcba#
#bb#cc#bb##b#b#.
.##.##.##..#.#..
................
................
"""
BULB = """
................
.......##.......
......#ff#......
.....##ff#......
......#ff##.....
....##bbbb##....
...#bdddbbba#...
..#bdddbbbbba#..
..#bddbbbbbba#..
.#bbdbbbbbbbaa#.
.#bbbbbbbbbbaa#.
.#abbbbbbbbbaa#.
..#abbbbbbaaa#..
...#aaaaaaaa#...
....########....
................
"""
for i in range(4):
    for plant in (fire_pepper, moonbell, slime_bulb, mars_potato):
        plant(i).save(OUT / f"block/{plant.__name__}_stage{i}.png", optimize=True)
drawn(PEPPERS, {"#": (62, 10, 8), "a": PEPPER[0], "b": PEPPER[1], "c": PEPPER[2], "d": PEPPER[3], "f": GREEN[2], "g": GREEN[1]}).save(OUT / "item/fire_pepper.png", optimize=True)
drawn(BELLS, {"#": (30, 34, 76), "a": BELL[0], "b": BELL[1], "c": BELL[2], "d": BELL[3], "f": DUSK[2]}).save(OUT / "item/moonbell.png", optimize=True)
drawn(BULB, {"#": (22, 54, 20), "a": SLIME[1], "b": SLIME[2], "d": SLIME[3], "f": GREEN[2]}).save(OUT / "item/slime_bulb.png", optimize=True)
recoloured("potato", RUST).save(OUT / "item/mars_potato.png", optimize=True)

for name, inside in (("cider", ((224, 164, 52), (242, 190, 82))), ("ale", ((250, 240, 214), (232, 214, 170))), ("mead", ((240, 180, 60), (252, 206, 96))), ("mango_punch", ((255, 138, 42), (255, 170, 70))),
                     ("firewater", ((200, 40, 16), (250, 110, 30))), ("moonshine", ((190, 206, 255), (232, 240, 255)))):
    cup(inside).save(OUT / f"item/{name}.png", optimize=True)
