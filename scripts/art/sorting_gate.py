"""The sorting gate: bars with a sign of who may pass. Usage: scripts/art/sorting_gate.py"""
from pathlib import Path

from PIL import Image

from ramps import IRON, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
SIGNS = {
    "players": ("hhhhhhhh hhhhhhhh hssssssh ssssssss swbssbws sssnnsss ssmmmmss ssmmmmss", {"h": (58, 38, 20), "s": (198, 150, 118), "w": (255, 255, 255), "b": (72, 58, 150), "n": (150, 104, 76), "m": (112, 66, 44)}),
    "adults": ("gbbbbbbg gbbwwbbg bbbwwbbb kwbwwbwk bbbwwbbb bbppppbb bbpkkpbb bbppppbb", {"g": (200, 200, 190), "b": (76, 56, 38), "w": (228, 228, 228), "k": (16, 16, 16), "p": (214, 160, 150)}),
    "young": ("...yyyy. ..yyyyyy ..ykyyyy oooyyyyy ooyyyyyy ..yyyyYY ...yyYY. ...o.o..", {"y": (250, 222, 72), "Y": (214, 172, 40), "k": (16, 16, 16), "o": (236, 128, 32)}),
    "monsters": ("gGgggGgg ggggGggg gkkggkkg gkkggkkg GggkkggG ggkkkkgg gGkkkkgg ggkggkgG", {"g": (88, 176, 72), "G": (124, 206, 104), "k": (12, 20, 12)}),
    "items": ("........ ..cccc.. .cCwCcc. ccwCccdd .cCccdd. ..ccdd.. ...cd... ........", {"c": (74, 214, 206), "C": (150, 244, 236), "w": (255, 255, 255), "d": (32, 144, 142)}),
}
for name, (rows, colours) in SIGNS.items():
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            if y in (0, 15):
                colour = shade(STEEL, 0.7 if y == 0 else 0.3)
            elif 3 <= x <= 12 and 3 <= y <= 12:
                colour = shade(IRON, 0.85 if x == 3 or y == 3 else 0.25) if x in (3, 12) or y in (3, 12) else (44, 46, 54)
            elif x % 4 in (1, 2):
                colour = shade(IRON, 0.75 if x % 4 == 1 else 0.35)
            else:
                continue
            image.putpixel((x, y), (*colour, 255))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                image.putpixel((x + 4, y + 4), (*colours[c], 255))
    image.save(OUT / f"sorting_gate_{name}.png", optimize=True)
