"""The look of our machines, after the old mods: BuildCraft's pipes in one flat colour, GregTech's casings with one sheen from corner to corner.

The scripts from before 2026-12-26 still draw blue-gray casings with bevels. Run this once over what one of them has drawn:
    python3 scripts/art/look.py macerator_front macerator_front_on item/circuit
"""
import collections
import colorsys
import re
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).parent
OUT = HERE.parents[1] / "src/main/resources/assets/rttc/textures"
CASINGS = {"machine_casing": (206, 208, 208), "bronze_casing": (208, 124, 48), "reactor_casing": (222, 225, 222), "titanium_shell": (186, 178, 208),
           "steel_casing": (140, 141, 143)}
RIVETS = (2, 2), (13, 2), (2, 13), (13, 13)
PIPES = {"item_pipe": (233, 160, 84), "golden_pipe": (245, 218, 98), "stone_pipe": (129, 129, 129), "tin_pipe": (203, 217, 221), "iron_pipe": (178, 178, 178),
         "iron_pipe_out": (178, 178, 178), "wooden_pipe": (172, 137, 90),
         "obsidian_pipe": (72, 58, 104), "redstone_pipe": (150, 60, 52), "redstone_pipe_on": (255, 72, 56),
         "provider_pipe": (74, 120, 226), "storage_pipe": (70, 206, 206), "request_pipe": (222, 84, 190), "supplier_pipe": (150, 92, 236), "crafting_pipe": (74, 184, 74)}
# With plates at the corners: where things with an address begin and end.
STATIONS = "provider_pipe", "storage_pipe", "request_pipe", "supplier_pipe", "crafting_pipe"
CABLES = {"copper_cable": ((222, 128, 72), .74), "insulated_copper_cable": ((58, 52, 48), .6), "superconducting_cable": ((150, 200, 224), .74)}
WINDINGS = {"copper_winding": (220, 110, 48), "gold_winding": (240, 196, 44)}
# Made from the pipe for items, which has to be drawn first.
FLUID_PIPES = {"fluid_pipe": "item_pipe", "wooden_fluid_pipe": "wooden_pipe", "stone_fluid_pipe": "stone_pipe", "golden_fluid_pipe": "golden_pipe",
               **{"diamond_fluid_pipe" + side: "diamond_pipe" + side for side in ("", "_down", "_up", "_north", "_south", "_west", "_east")}}
TITANIUM_PIPE = (170, 176, 216)
WAX = (246, 232, 160, 255)


# On a casing of steel: the big generators.
STEEL_FRONTS = "steam_turbine_front", "alternator_front"
# Hardly any casing to see, but there is one.
FORCED = ("lava_generator_front", "life_support", "life_support_on", "life_support_top", "lightning_tower_front", "lightning_tower_top", "moon_field", "moon_field_on")
# Metal of their own that only happens to have the colours of a casing.
OWN_METAL = re.compile(r"shaft|gearbox|clutch|conveyor|keypad|steel_|roller_shutter|weather_station|encased|corrugated|solar_panel_side|rocket")
# Blue or violet because of what they are.
BLUE = re.compile(r"niobium|titan|super|moon|mars|mirror|ion_|force|air_|aquarium|glass|tank|steam$|ice|cobalt|neodym|tin_|aluminium|ore$|quantum|orbital|space|star|mare|crystal")


def shade(colour, k):
    return tuple(max(0, min(255, int(c * k))) for c in colour) + (255,)


def casing(name):
    colour = CASINGS[name]
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(colour, 1.16 - .36 * ((x + y) // 2) / 15))
    for i in range(16):
        for p in (i, 0), (0, i), (i, 15), (15, i):
            im.putpixel(p, shade(colour, 1.02 if 0 in p else .66))
    for x, y in RIVETS:
        if name == "reactor_casing":  # yellow corners
            inward = (1 if x < 8 else -1), (1 if y < 8 else -1)
            for p in (x, y), (x + inward[0], y), (x, y + inward[1]):
                im.putpixel(p, (226, 196, 60, 255))
        else:
            im.putpixel((x, y), shade(colour, .72))
    return im


def winding(colour):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(colour, (1.12, 1, .8, .36)[y % 4]))
    return im


def cable(colour, dark):
    """The model shows the columns and rows 6 to 9: a flat strand with dark edges."""
    im = Image.new("RGBA", (16, 16), colour + (255,))
    for i in range(16):
        if not 6 < i < 9:
            for edge in 6, 9:
                im.putpixel((i, edge), shade(colour, dark))
                im.putpixel((edge, i), shade(colour, dark))
    return im


def waxed(pipe):
    """The version for fluids: a line of beeswax inside the frame."""
    im = pipe.copy()
    for i in range(16):
        for j in 5, 10:
            for p in (i, j), (j, i):
                if im.getpixel(p)[3] < 200:
                    im.putpixel(p, WAX)
    return im


def choosing(pipe):
    """The extractor pipe that chooses: a frame of gold around its middle."""
    im = pipe.copy()
    for i in range(4, 12):
        for p in (i, 4), (i, 11), (4, i), (11, i):
            im.putpixel(p, (*PIPES["golden_pipe"], 255))
    return im


def hsv(p):
    return colorsys.rgb_to_hsv(*(c / 255 for c in p[:3]))


def flat(im, colour=None):
    """One colour for every hue, no light and shadow, and no ring at the open ends: two of them made a thick border."""
    im = im.convert("RGBA")
    groups, where = collections.defaultdict(list), {}
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] < 9:
                continue
            h, s, v = hsv(p)
            key = "dark" if v < .3 else "gray" if s < .14 else round(h * 12) % 12
            groups[key].append(p)
            where[x, y] = key
    for key, pixels in groups.items():
        h, s, v = hsv([sum(p[i] for p in pixels) / len(pixels) for i in range(3)])
        groups[key] = tuple(int(c * 255) for c in colorsys.hsv_to_rgb(h, min(1, s * 1.25), min(1, v * 1.05)))
    for (x, y), key in where.items():
        alpha = im.getpixel((x, y))[3]
        glint = 6 <= x <= 9 and 6 <= y <= 9
        im.putpixel((x, y), (colour if colour and alpha > 200 and not glint else groups[key]) + (alpha,))
    for i in range(16):
        for end, inside in (0, 1), (15, 14):
            if im.getpixel((i, inside))[3] < 200:
                im.putpixel((i, end), (0, 0, 0, 0))
            if im.getpixel((inside, i))[3] < 200:
                im.putpixel((end, i), (0, 0, 0, 0))
    return im


def neutral(im, stronger=1.0):
    """Plain gray instead of blue-gray; the other colours a little stronger if wanted."""
    im = im.convert("RGBA")
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3]:
                h, s, v = hsv(p)
                s = s * .12 if .5 < h < .72 and s < .32 else min(1, s * stronger) if s > .18 else s
                im.putpixel((x, y), tuple(int(round(c * 255)) for c in colorsys.hsv_to_rgb(h, s, v)) + (p[3],))
    return im


def far(p, q):
    return sum(abs(p[i] - q[i]) for i in range(3))


def on_casing(im, on=None, enough=55):
    """What is on an old casing goes on the new one; None if there is no casing in it. Works for every frame of an animation."""
    strip = Image.open(HERE / "old_casings.png").convert("RGBA")
    old = {name: strip.crop((i * 16, 0, i * 16 + 16, 16)) for i, name in enumerate(list(CASINGS)[:4])}
    im = im.convert("RGBA")
    if im.width != 16 or im.height % 16 or im.getextrema()[3][0] < 255:
        return None
    cells = [(x, y) for x in range(16) for y in range(16)]
    name = max(old, key=lambda n: sum(far(im.getpixel(c), old[n].getpixel(c)) < 26 for c in cells))
    if sum(far(im.getpixel(c), old[name].getpixel(c)) < 26 for c in cells) <= enough:
        return None
    new, out = casing(on or name), neutral(im, 1.15)
    for frame in range(0, im.height, 16):
        for x, y in cells:
            gap = far(im.getpixel((x, y + frame)), old[name].getpixel((x, y)))
            rim = x in (0, 15) or y in (0, 15)
            if gap < 26 or rim and gap < 120 or x in (2, 13) and y in (2, 3, 12, 13) and gap < 90:
                out.putpixel((x, y + frame), new.getpixel((x, y)))
    return out


def restyle(name, im):
    if name in CASINGS:
        return casing(name)
    if name in WINDINGS:
        return winding(WINDINGS[name])
    if name in CABLES:
        return cable(*CABLES[name])
    if name == "choosing_pipe":
        return choosing(Image.open(OUT / "block/wooden_pipe.png").convert("RGBA"))
    if im is None and name in PIPES:  # one of those that only differ in their colour
        im = Image.open(OUT / "block/iron_pipe.png")
    if name == "titanium_fluid_pipe":  # there is none for items
        return waxed(flat(Image.open(OUT / "block/item_pipe.png"), TITANIUM_PIPE))
    if name in FLUID_PIPES:
        return waxed(Image.open(OUT / f"block/{FLUID_PIPES[name]}.png").convert("RGBA"))
    if name in STATIONS:
        im, colour = flat(im, PIPES[name]), shade(PIPES[name], .55)
        for x, y in ((5, 5), (6, 5), (5, 6), (10, 5), (9, 5), (10, 6), (5, 10), (6, 10), (5, 9), (10, 10), (9, 10), (10, 9)):
            im.putpixel((x, y), colour)
        return im
    if name in PIPES or name.startswith("diamond_pipe"):
        return flat(im, PIPES.get(name))
    if name.startswith(("bronze_shaft", "bronze_gearbox", "bronze_clutch", "conveyor_belt")):
        return neutral(im, 1.15)
    if not OWN_METAL.search(name):
        new = on_casing(im, "steel_casing" if name.startswith(STEEL_FRONTS) else None, 20 if name in FORCED else 55)
        if new:
            return new
    return im if BLUE.search(name) else neutral(im)


if __name__ == "__main__":
    for arg in sys.argv[1:]:
        path = OUT / f"{arg if '/' in arg else 'block/' + arg}.png"
        restyle(path.stem, Image.open(path) if path.exists() else None).save(path, optimize=True)
