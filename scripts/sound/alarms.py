#!/usr/bin/env python3
"""Makes the four sounds of the alarm, each exactly two seconds long so that it can go on and on. Needs ffmpeg."""
import math

from ogg import RATE, save

SECONDS = 2.0


def make(name, hertz, loud, harsh):
    """hertz and loud are functions of the time in seconds; harsh is how strong the overtones are."""
    samples, phase = [], 0.0
    for i in range(int(RATE * SECONDS)):
        t = i / RATE
        phase += 2 * math.pi * hertz(t) / RATE
        tone = sum(math.sin(n * phase) * (1 if n == 1 else harsh / n) for n in range(1, 8))
        edge = min(1, t / 0.01, (SECONDS - t) / 0.01)  # no clicks
        samples.append(edge * loud(t) * math.tanh(1.5 * tone))
    save(name, samples)


def pulse(t, period, on):
    """1 for the first part of every period, with soft edges."""
    t %= period
    return max(0, min(1, t / 0.008, (on - t) / 0.02))


make("alarm_siren", lambda t: 420 + 330 * (0.5 - 0.5 * math.cos(math.pi * t)), lambda t: 1, 0.5)
make("alarm_klaxon", lambda t: 175 + 60 * min(1, (t % 1.0) / 0.25) - 40 * max(0, (t % 1.0) - 0.55), lambda t: pulse(t, 1.0, 0.8), 1.6)
make("alarm_beeper", lambda t: 1500 if t % 1.0 < 0.25 else 1900, lambda t: pulse(t, 0.25, 0.14) * (t % 1.0 < 0.75), 0.2)
make("alarm_two_tone", lambda t: 587 if t % 1.0 < 0.5 else 440, lambda t: 1, 0.7)
