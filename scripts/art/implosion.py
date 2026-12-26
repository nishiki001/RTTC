#!/usr/bin/env python3
"""The front of the Implosion Compressor, in the frame of the arc furnace, and the gem powders out of the cobalt dust. Usage: scripts/art/implosion.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
COLOURS = {"k": (24, 22, 26), "r": (150, 34, 16), "R": (206, 62, 24), "o": (238, 128, 32), "y": (252, 208, 84), "w": (255, 250, 220), "c": (120, 226, 232), "C": (64, 178, 196)}
OFF = """
rkkkkkkkkr
krkkkkkkrk
kkkkrrkkkk
kkkrCcrkkk
kkrCccCrkk
kkrCccCrkk
kkkrCCrkkk
kkkkrrkkkk
krkkkkkkrk
rkkkkkkkkr""".split()
ON = """
RkkyRkkykR
kRoyookoRk
kooyyyyook
RyywwwwyoR
koywccwyyk
kyywccwyok
RoywwwwyyR
kooyyyyook
kRokooyoRk
RkykkRykkR""".split()
for name, picture in (("", OFF), ("_on", ON)):
    front = Image.open(OUT / "block/arc_furnace_front.png").convert("RGBA")
    for y, row in enumerate(picture):
        assert len(row) == 10, (y, row)
        for x, letter in enumerate(row):
            front.putpixel((x + 3, y + 3), (*COLOURS[letter], 255))
    front.save(OUT / f"block/implosion_compressor_front{name}.png")

RAMPS = {"diamond": ((20, 96, 104), (96, 226, 222), (226, 255, 252)), "emerald": ((8, 84, 34), (42, 200, 92), (208, 255, 220)),
         "quartz": ((130, 112, 104), (224, 214, 204), (255, 255, 252)), "moon_crystal": ((40, 78, 130), (132, 196, 238), (236, 250, 255))}
for name, (dark, middle, light) in RAMPS.items():
    dust = Image.open(OUT / "item/cobalt_dust.png").convert("RGBA")
    solid = {(x, y): sum(dust.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if dust.getpixel((x, y))[3]}
    low, high = min(solid.values()), max(solid.values())
    for at, value in solid.items():
        t = 2 * (value - low) / (high - low)
        a, b, t = (dark, middle, t) if t < 1 else (middle, light, t - 1)
        dust.putpixel(at, (*(round(p + (q - p) * t) for p, q in zip(a, b)), 255))
    dust.save(OUT / f"item/{name}_powder.png")
