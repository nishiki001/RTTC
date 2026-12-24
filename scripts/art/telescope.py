#!/usr/bin/env python3
"""The worlds as a telescope shows them, 32 x 32. Usage: scripts/art/telescope.py"""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/environment"
MOON = [(74, 74, 82), (120, 120, 128), (160, 160, 166), (196, 196, 200), (226, 226, 226)]
MARS = [(84, 34, 20), (134, 58, 30), (176, 84, 44), (206, 112, 62), (230, 146, 90)]
ROCK = [(46, 42, 40), (76, 70, 66), (108, 100, 94), (142, 134, 126), (172, 164, 154)]


def ball(im, ramp, cx, cy, r, spots, seed, squash=1.0):
    rnd = random.Random(seed)
    craters = [(rnd.uniform(-r, r) * 0.8, rnd.uniform(-r, r) * 0.8, rnd.uniform(r / 8, r / 3.6)) for _ in range(spots)]
    for y in range(32):
        for x in range(32):
            dx, dy = x + 0.5 - cx, (y + 0.5 - cy) / squash
            if dx * dx + dy * dy > r * r:
                continue
            light = 3.2 - 2.4 * (dx + dy) / (2 * r) - 1.1 * (dx * dx + dy * dy) / (r * r)
            for a, b, c in craters:
                far = math.hypot(dx - a, dy - b)
                if far < c:
                    light -= 1.3 if dx - a + dy - b < 0 else 0.5
                elif far < c + 1 and dx - a + dy - b > 0:
                    light += 0.7
            im.putpixel((x, y), ramp[max(0, min(4, round(light)))] + (255,))


moon = Image.new("RGBA", (32, 32))
ball(moon, MOON, 16, 16, 14.6, 9, 4)
moon.save(OUT / "telescope_moon.png", optimize=True)

mars = Image.new("RGBA", (32, 32))
ball(mars, MARS, 16, 16, 12.6, 3, 11)
for y in range(32):
    for x in range(32):
        if not mars.getpixel((x, y))[3]:
            continue
        if y < 6 or y > 26:  # ice
            mars.putpixel((x, y), (236, 240, 244, 255) if x < 18 else (186, 196, 208, 255))
        elif abs(y - 17 - 1.6 * math.sin(x / 3)) < 0.9 and 7 < x < 25:  # the canyon
            mars.putpixel((x, y), MARS[0] + (255,))
mars.save(OUT / "telescope_mars.png", optimize=True)

belt = Image.new("RGBA", (32, 32))
rnd = random.Random(5)
for i in range(13):
    along = -1 + 2 * i / 12
    ball(belt, ROCK, 16 + 13 * along + rnd.uniform(-1, 1), 16 - 8 * along + rnd.uniform(-4, 4), rnd.choice((1.2, 1.6, 2.4, 3.4)), 2, i, 0.8)
belt.save(OUT / "telescope_belt.png", optimize=True)

# what is around it when somebody looks through: black, with a rim of brass
RIM = [(66, 44, 18), (150, 106, 42), (206, 158, 74), (110, 76, 30)]
scope = Image.new("RGBA", (128, 128))
for y in range(128):
    for x in range(128):
        far = math.hypot(x - 63.5, y - 63.5)
        if far >= 60:
            scope.putpixel((x, y), (0, 0, 0, 255))
        elif far >= 56:
            scope.putpixel((x, y), RIM[int(far - 56)] + (255,))
scope.save(OUT / "telescope.png", optimize=True)
