#!/usr/bin/env python3
"""Makes one note of the steam calliope, an F sharp: a breathy pipe that chirps when the steam comes. Needs ffmpeg."""
import math
import random

from ogg import RATE, save

SECONDS, HERTZ = 0.9, 739.99
random.seed(2)
samples, phase, hiss = [], 0.0, 0.0
for i in range(int(RATE * SECONDS)):
    t = i / RATE
    loud = min(1, t / 0.02) * min(1, max(0, SECONDS - 0.02 - t) / 0.35)
    phase += 2 * math.pi * HERTZ * (1 - 0.05 * math.exp(-t * 45) + 0.004 * math.sin(2 * math.pi * 6 * t)) / RATE
    tone = math.sin(phase) + 0.35 * math.sin(2 * phase) + 0.2 * math.sin(3 * phase) + 0.08 * math.sin(5 * phase)
    hiss = 0.5 * hiss + 0.5 * random.uniform(-1, 1)
    samples.append(loud * (0.5 * tone + hiss * (0.09 + 0.5 * math.exp(-t * 40))))
save("calliope", samples)
