#!/usr/bin/env python3
"""Makes the steam whistle's sound: three pipes that are a bit out of tune, and hissing steam. Needs ffmpeg."""
import math
import random

from ogg import RATE, save

SECONDS = 2.2
PIPES = ((392.0, 1.0), (466.2, 0.8), (587.3, 0.7))
random.seed(1)

samples, phases, hiss = [], [0.0] * len(PIPES), 0.0
for i in range(int(RATE * SECONDS)):
    t = i / RATE
    loud = min(1, t / 0.09) * min(1, max(0, SECONDS - 0.05 - t) / 0.5)
    pressure = 1 - 0.07 * math.exp(-t * 14) - 0.05 * max(0, t - SECONDS + 0.6) / 0.6 + 0.0025 * math.sin(2 * math.pi * 5.5 * t)  # the pitch rises, then sags
    tone = 0.0
    for p, (hertz, volume) in enumerate(PIPES):
        phases[p] += 2 * math.pi * hertz * pressure / RATE
        tone += volume * (math.sin(phases[p]) + 0.25 * math.sin(2 * phases[p]) + 0.12 * math.sin(3 * phases[p]))
    hiss = 0.6 * hiss + 0.4 * random.uniform(-1, 1)
    samples.append(loud * (0.24 * tone + 0.22 * hiss * (1 + 2 * math.exp(-t * 12))))
save("steam_whistle", samples)
