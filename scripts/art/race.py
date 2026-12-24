#!/usr/bin/env python3
"""The chequered pole of a race gate and its lamp: off, red and green. Usage: scripts/art/race.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
pole = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        light = (x // 2 + y // 2) % 2
        pole.putpixel((x, y), ((226, 226, 222) if (x * 3 + y * 5) % 7 else (206, 206, 202)) if light else ((38, 36, 38) if (x * 5 + y * 3) % 7 else (54, 52, 54)))
pole.save(OUT / "race_post.png", optimize=True)
for name, dark, middle, bright in (("off", (58, 52, 50), (74, 68, 64), (92, 86, 82)), ("red", (150, 24, 16), (222, 48, 32), (255, 148, 116)), ("green", (24, 116, 24), (56, 204, 48), (176, 255, 142))):
    lamp = Image.new("RGB", (16, 16), (70, 70, 74))
    for y in range(1, 9):  # the model shows ten by ten of it
        for x in range(1, 9):
            lamp.putpixel((x, y), bright if 2 <= x <= 4 and 2 <= y <= 4 and x + y < 8 else dark if x == 8 or y == 8 else middle)
    lamp.save(OUT / f"race_lamp_{name}.png", optimize=True)
