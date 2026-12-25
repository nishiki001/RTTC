"""Volcanic soil, and the vent under a volcano's lake. Usage: scripts/art/volcano.py"""
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
random.seed(1883)
SOIL = [(40, 30, 28), (52, 40, 36), (64, 50, 44), (78, 60, 50)]


def soil(x, y):
    return (118, 104, 92) if random.random() < 0.05 else random.choices(SOIL, (2, 4, 4, 2))[0]


def top(x, y):
    if y % 4 == 3:
        return SOIL[0]
    return (118, 104, 92) if random.random() < 0.03 else SOIL[3 if y % 4 == 0 else 2] if random.random() < 0.75 else SOIL[1]


def vent(x, y):
    far = max(abs(x - 7.5), abs(y - 7.5))
    if far < 3:
        return random.choice([(255, 214, 90), (255, 170, 40), (240, 120, 20)])
    if far < 4:
        return (150, 44, 16)
    return random.choice([(34, 30, 32), (44, 40, 42), (56, 50, 52)]) if (x * 7 + y * 3) % 11 else (190, 70, 20)


for name, draw in (("volcanic_soil", soil), ("volcanic_soil_top", top), ("volcanic_vent", vent)):
    image = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            image.putpixel((x, y), draw(x, y))
    image.save(OUT / f"{name}.png", optimize=True)
