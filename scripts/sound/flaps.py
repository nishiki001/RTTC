#!/usr/bin/env python3
"""Makes the rattle of a split-flap board: many small plastic clicks that thin out. Needs ffmpeg."""
import math
import random

from ogg import RATE, save

SECONDS = 0.75
random.seed(7)
samples = [0.0] * int(RATE * SECONDS)
for click in range(46):
    at, loud, pitch = SECONDS * 0.85 * random.random() ** 1.6, random.uniform(0.25, 1), random.uniform(1500, 3400)
    for i in range(int(RATE * 0.018)):
        t, place = i / RATE, int(at * RATE) + i
        if place < len(samples):
            samples[place] += loud * math.exp(-t * 420) * (0.6 * random.uniform(-1, 1) + 0.4 * math.sin(2 * math.pi * pitch * t))
save("flaps", samples)
