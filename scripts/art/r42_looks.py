#!/usr/bin/env python3
"""The end of a shaft in a round bearing. And hatches: only the opening is left of their textures, because the model puts it on the wall that they are in. Runs after steam.py and electric.py. Usage: scripts/art/r42_looks.py"""
from pathlib import Path

from PIL import Image

BLOCK = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"

for name, first, last in (("energy_hatch", 3, 12), ("item_hatch", 3, 12), ("fluid_hatch", 4, 11)):
    im = Image.open(BLOCK / f"{name}.png").convert("RGBA")
    for y in range(16):
        for x in range(16):
            if not (first <= x <= last and first <= y <= last):
                im.putpixel((x, y), (0, 0, 0, 0))
    im.save(BLOCK / f"{name}.png", optimize=True)

im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        light = x + y < 15
        if far < 5.2:  # iron ring, dark gap, square end of the shaft
            level = (206 if light else 104) if far >= 4 else 44
            if 6 <= x <= 9 and 6 <= y <= 9:
                level = 176 if x == 6 or y == 6 else 132
            im.putpixel((x, y), (level, level, level + 2, 255))
im.save(BLOCK / "shaft_hatch.png", optimize=True)

# drills and chainsaws of titanium and niobium: the same tools with another head, and another body so that one can tell them apart
ITEM = BLOCK.parent / "item"
STEEL = ((206, 214, 224), (146, 156, 170), (98, 108, 122))
BODY = ((226, 92, 60), (190, 46, 34), (110, 24, 16))
TIERS = {
    "titanium": (((240, 236, 250), (196, 186, 216), (140, 128, 166)), ((252, 206, 92), (228, 158, 32), (150, 92, 14)), (60, 52, 84)),
    "niobium": (((224, 236, 255), (140, 170, 232), (84, 108, 188)), ((92, 112, 196), (54, 68, 140), (28, 34, 82)), (130, 240, 255)),
}


def nearest(colour, colours):
    return min(range(len(colours)), key=lambda i: sum(abs(a - b) for a, b in zip(colour, colours[i])))


for tool in ("electric_drill", "chainsaw"):
    old = Image.open(ITEM / f"{tool}.png").convert("RGBA")
    for tier, (metal, body, bolt) in TIERS.items():
        im = old.copy()
        for y in range(16):
            for x in range(16):
                r, g, b, a = old.getpixel((x, y))
                if not a or max(r, g, b) < 40 or g > r + 40 or g > 120 and r < 100:
                    continue  # nothing, the outline or the lamp
                if r > 230 and g > 180 and b < 120:
                    new = bolt
                elif r > g + 40:
                    new = body[nearest((r, g, b), BODY)]
                elif b > r + 5:
                    new = metal[nearest((r, g, b), STEEL)]
                else:
                    continue  # the grip
                im.putpixel((x, y), (*new, 255))
        im.save(ITEM / f"{tier}_{'drill' if tool == 'electric_drill' else tool}.png", optimize=True)
