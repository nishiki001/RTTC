#!/usr/bin/env python3
"""Makes the sound of the Diesel Engine: eight cylinders that knock one after the other, over the rumble of the exhaust. It is played again every 2 seconds and fades into itself. Needs ffmpeg."""
import math
import random

from ogg import RATE, save

SECONDS, FADE = 2.2, 0.2
FIRE = 0.05  # seconds from one cylinder to the next: 40 of them in 2 seconds, so the next one goes on in step
# how loud and how late each cylinder is; no two are the same, which is what one hears as an engine
CYLINDERS = ((1.0, 0.0), (0.72, 0.002), (0.88, -0.001), (0.66, 0.003), (0.95, 0.001), (0.7, -0.002), (0.84, 0.002), (0.6, 0.0))
random.seed(7)

total = int(RATE * SECONDS)
samples = [0.0] * total
for n in range(-4, int(SECONDS / FIRE) + 1):
    loud, late = CYLINDERS[n % 8]
    start = int((n * FIRE + late) * RATE)
    knock, low = 0.0, 0.0
    for i in range(int(0.16 * RATE)):
        if not 0 <= start + i < total:
            random.random()
            continue
        t = i / RATE
        attack = min(1, t / 0.002)
        thump = math.sin(2 * math.pi * (62 * t + 0.55 * (1 - math.exp(-t * 60)))) * math.exp(-t * 34)  # the pressure in the exhaust
        body = math.sin(2 * math.pi * 128 * t + 0.4) * math.exp(-t * 34) + 0.6 * math.sin(2 * math.pi * 247 * t) * math.exp(-t * 48)  # the block rings
        noise = 2 * random.random() - 1
        knock += 0.35 * (noise - knock)  # two filters leave the hard clatter of the fuel
        low += 0.06 * (knock - low)
        clatter = (knock - low) * math.exp(-t * 95)
        puff = low * math.exp(-t * 20)
        samples[start + i] += loud * attack * (0.95 * thump + 0.6 * body + 0.9 * clatter + 1.4 * puff)
for i in range(total):
    t = i / RATE
    s = math.tanh(1.5 * samples[i])  # as loud as it gets
    samples[i] = s * min(1, t / FADE, (SECONDS - t) / FADE)
save("diesel_engine", samples)
