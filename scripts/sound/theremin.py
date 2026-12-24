#!/usr/bin/env python3
"""One second of a theremin's A, which can be repeated without a gap: everything in it goes round a whole number of times. Needs ffmpeg."""
import math

from ogg import RATE, save

HERTZ, VIBRATO = 440, 5
samples = []
for i in range(RATE):
    t = i / RATE
    phase = 2 * math.pi * HERTZ * t + 0.55 * math.sin(2 * math.pi * VIBRATO * t)
    samples.append((math.sin(phase) + 0.22 * math.sin(2 * phase) + 0.1 * math.sin(3 * phase)) * (1 + 0.08 * math.sin(2 * math.pi * VIBRATO * t)))
save("theremin", samples)
