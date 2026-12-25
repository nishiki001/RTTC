#!/usr/bin/env python3
"""The sorting card: a punched card with a picture for each kind. Usage: scripts/art/sorting_card.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
PAPER, LIGHT, EDGE, LINE = (222, 208, 172), (240, 230, 200), (140, 120, 84), (188, 170, 130)
# colours: dark, middle, light
KINDS = {
    "enchanted": (((92, 30, 140), (150, 70, 210), (214, 160, 255)), ["...c...", "...c...", "..bcb..", "ccccccc", "..bcb..", "...c...", "...c..."]),
    "worn": (((110, 40, 30), (180, 70, 50), (230, 130, 100)), ["....cb.", "...cb..", "..cb...", ".......", "..cb...", ".ab....", "aa....."]),
    "gear": (((60, 60, 66), (130, 130, 138), (210, 210, 216)), [".....cc", "....ccb", "...ccb.", "a.ccb..", ".aab...", ".aaa...", "aa..a.."]),
    "ores": (((60, 60, 60), (125, 125, 125), (226, 192, 60)), [".bbbbb.", "bbcbbbb", "bccbbcb", "bbbbbcb", "bcbbbbb", "bcbccbb", ".abbba."]),
    "metals": (((120, 84, 20), (214, 160, 40), (252, 226, 110)), [".......", "..ccccc", ".cbbbba", "ccccbba", "bbbbbaa", "bbbbba.", "......."]),
    "food": (((120, 20, 20), (200, 40, 36), (240, 130, 110)), ["...a...", "..a....", ".bbbbb.", "bccbbbb", "bcbbbbb", "bbbbbba", ".abbba."]),
    "plants": (((30, 84, 24), (64, 150, 44), (130, 206, 84)), ["cc...cc", "bcc.ccb", ".bcbcb.", "..bbb..", "...b...", "...a...", "..aaa.."]),
    "fuel": (((190, 60, 16), (240, 140, 30), (255, 222, 90)), ["...a...", "..aa...", "..aba..", ".abbaa.", ".abcba.", "abcccba", ".abcba."]),
    "blocks": (((84, 58, 34), (134, 96, 60), (104, 170, 64)), ["...c...", ".ccccc.", "ccccccc", "bccccca", "bbbcaaa", "bbbbaaa", "..bba.."]),
}
for name, (colours, picture) in KINDS.items():
    im = Image.new("RGBA", (16, 16))
    for y in range(1, 15):
        for x in range(2, 14):
            if x + (y - 1) < 4:  # the cut corner
                continue
            rim = x in (2, 13) or y in (1, 14) or x + (y - 1) == 4
            c = EDGE if rim else LIGHT if y == 2 or x == 3 else PAPER
            if y == 12 and not rim and x % 2:
                c = LINE  # punched holes
            im.putpixel((x, y), (*c, 255))
    for y, row in enumerate(picture):
        for x, letter in enumerate(row):
            if letter != ".":
                im.putpixel((x + 5, y + 4), (*colours["abc".index(letter)], 255))
    im.save(OUT / f"sorting_card_{name}.png")
