#!/usr/bin/env python3
"""Plays the tunes of our records, which we wrote ourselves: notes in, .ogg out. Usage: scripts/sound/records.py [waltz|night_shift|assembly_line|moonlight]. Needs ffmpeg."""
import math
import random
import sys

from ogg import save

RATE = 22050
KEYS = {"C": 0, "C#": 1, "D": 2, "D#": 3, "E": 4, "F": 5, "F#": 6, "G": 7, "G#": 8, "A": 9, "A#": 10, "B": 11}


def hertz(note):
    return 440 * 2 ** ((KEYS[note[:-1]] + 12 * int(note[-1]) - 57) / 12)


class Tune:
    def __init__(self, beats_a_minute, beats):
        self.beat = 60 / beats_a_minute
        self.samples = [0.0] * int(RATE * (beats * self.beat + 1))
        self.noise = random.Random(4)

    def add(self, at, seconds, sample):
        start = int(at * self.beat * RATE)
        for i in range(min(int(seconds * RATE), len(self.samples) - start)):
            self.samples[start + i] += sample(i / RATE)

    def note(self, at, beats, note, loud, tones, attack=0.01, fade=0.0, shiver=0.0):
        """tones: how loud each multiple of the note is. fade: how fast it dies away."""
        seconds, turn = beats * self.beat, 2 * math.pi * hertz(note)

        def sample(t):
            level = loud * min(1, t / attack) * min(1, (seconds - t) / 0.03) * math.exp(-fade * t)
            phase = turn * t + shiver * math.sin(36 * t)
            return level * sum(tone * math.sin((n + 1) * phase) for n, tone in enumerate(tones) if tone)

        self.add(at, seconds, sample)

    def line(self, at, notes, *how, **more):
        for note, beats in notes:
            if note:
                self.note(at, beats * 0.95, note, *how, **more)
            at += beats
        return at

    def hiss(self, at, seconds, loud, fade):
        self.add(at, seconds, lambda t: loud * math.exp(-fade * t) * self.noise.uniform(-1, 1))

    def thump(self, at, loud):
        self.add(at, 0.25, lambda t: loud * math.exp(-14 * t) * math.sin(2 * math.pi * (45 * t + 3.5 * (1 - math.exp(-30 * t)))))

    def clank(self, at, loud):
        self.add(at, 0.4, lambda t: loud * math.exp(-13 * t) * sum(math.sin(2 * math.pi * f * t) for f in (523, 1187, 1741, 2633)) / 3)


def parse(bars):
    """"E5 2, G5 1 | - 3": notes and beats, - is a rest."""
    return [(None if note == "-" else note, float(beats)) for note, beats in (part.split() for part in bars.replace("|", ",").split(","))]


PIPE, REED, PIANO, BASS, SQUARE, GLASS = (1, 0.35, 0.2, 0, 0.08), (1, 0.6, 0.3), (1, 0.25, 0.05, 0.12), (1, 0.4, 0.15), (1, 0, 0.33, 0, 0.2, 0, 0.12), (1, 0, 0, 0.18)


def waltz():
    tune = Tune(172, 99)
    one = "E5 2, G5 1 | A5 2, E5 1 | F5 1, A5 1, C6 1 | B5 2, G5 1 | E5 1, F5 1, G5 1 | C6 2, A5 1 | F5 1, D5 1, B4 1 | C5 3"
    two = "A5 1, C6 1, A5 1 | G5 2, E5 1 | F5 1, D5 1, F5 1 | E5 3 | A5 1, C6 1, D6 1 | E6 2, C6 1 | A5 1, F#5 1, D5 1 | G5 3"
    chords = {"C": ("C3", "E4", "G4"), "Am": ("A2", "E4", "A4"), "F": ("F2", "F4", "A4"), "G": ("G2", "F4", "B4"), "Dm": ("D3", "F4", "A4"), "D": ("D3", "F#4", "C5")}
    under, over = ["C", "Am", "F", "G", "C", "Am", "G", "C"], ["F", "C", "G", "C", "F", "C", "D", "G"]
    at = 0
    for melody, bars in ((one, under), (one, under), (two, over), (one, under)):
        tune.line(at, parse(melody), 0.5, PIPE, attack=0.02, shiver=0.12)
        for bar, chord in enumerate(bars):
            low, *high = chords[chord]
            tune.note(at + 3 * bar, 0.9, low, 0.45, REED, attack=0.02)
            for beat in (1, 2):
                for note in high:
                    tune.note(at + 3 * bar + beat, 0.45, note, 0.16, PIPE, attack=0.02)
        at += 24
    tune.note(at, 2.5, "C6", 0.4, PIPE, attack=0.02, shiver=0.12)
    tune.note(at, 2.5, "C3", 0.45, REED, attack=0.02)
    return tune


def night_shift():
    tune = Tune(76, 50)
    melody = ("E5 1.5, G5 0.5, A5 1, - 1 | A5 0.67, G5 0.33, F5 1, D5 2 | C5 1, D5 0.67, E5 1.33, - 1 | - 2, G4 0.67, A4 0.33, C5 1 | D5 1.5, F5 0.5, A5 1, C6 1 | A5 2, F5 1, D5 1 | "
              "E5 1, C5 1, A4 2 | - 1, C5 0.67, D5 0.33, E5 0.67, G5 0.33, A5 1 | C6 1.5, A5 0.5, F5 1, A5 1 | G#5 1, B5 1, E5 2 | A5 1, G5 0.67, E5 0.33, C5 1, A4 1 | B4 1, G#4 1, E4 2")
    chords = {"Am": ("A2 C3 E3 G3", "G4 C5 E4"), "Dm": ("D3 F3 A3 C4", "F4 A4 C5"), "F": ("F2 A2 C3 D#3", "A4 C5 D#4"), "E": ("E2 G#2 B2 D3", "G#4 B4 D4")}
    tune.line(0, parse(melody), 0.45, PIANO, attack=0.006, fade=1.6, shiver=0.1)
    for bar, chord in enumerate(("Am", "Dm", "Am", "Am", "Dm", "Dm", "Am", "Am", "F", "E", "Am", "E")):
        walk, high = chords[chord]
        for beat, note in enumerate(walk.split()):
            tune.note(4 * bar + beat, 0.9, note, 0.5, BASS, fade=2.2)
            tune.hiss(4 * bar + beat, 0.12, 0.05 if beat % 2 == 0 else 0.11, 22)
            tune.hiss(4 * bar + beat + 0.67, 0.06, 0.04, 40)
        for beat in (1, 2.67):
            for note in high.split():
                tune.note(4 * bar + beat, 0.8, note, 0.11, PIANO, fade=3)
    for note in ("A2", "E4", "G4", "C5"):
        tune.note(48, 2, note, 0.25, PIANO, fade=1.5)
    return tune


def assembly_line():
    tune = Tune(126, 97)
    roots = (("E2", "E3", "G2", "B2"), ("G2", "G3", "B2", "D3"), ("C2", "C3", "E2", "G2"), ("D2", "D3", "F#2", "A2"))
    melody = "E5 0.5, G5 0.5, B5 1, A5 0.5, G5 0.5, F#5 1 | D5 0.5, G5 0.5, B5 1, D5 2 | C5 0.5, E5 0.5, G5 1, F#5 0.5, E5 0.5, D5 1 | D5 0.5, F#5 0.5, A5 1, B5 2"
    answer = "B5 1, G5 0.5, E5 0.5, B5 1, G5 1 | D6 1, B5 0.5, G5 0.5, D5 2 | C6 1, G5 0.5, E5 0.5, C6 1, E5 1 | A5 0.5, B5 0.5, A5 0.5, F#5 0.5, D5 2"
    for bar in range(24):
        a, b, c, d = roots[bar % 4]
        for eighth, note in enumerate((a, a, b, a, c, a, d, b)):
            tune.note(4 * bar + eighth / 2, 0.42, note, 0.4, SQUARE, fade=4)
        for beat in range(4):
            tune.thump(4 * bar + beat, 0.9)
            tune.hiss(4 * bar + beat + 0.5, 0.15, 0.16, 25)
            if beat % 2 and bar >= 2:
                tune.clank(4 * bar + beat, 0.28)
        if bar % 4 == 3:
            tune.hiss(4 * bar + 3, 0.45, 0.3, 5)
    for bar, notes in ((4, melody), (8, answer), (16, melody), (20, answer)):
        tune.line(4 * bar, parse(notes), 0.24, SQUARE, attack=0.008, fade=1.5)
    tune.note(96, 1, "E2", 0.5, SQUARE, fade=3)
    tune.clank(96, 0.4)
    return tune


def moonlight():
    """Slow and far away: long notes, each with two echoes."""
    tune = Tune(66, 66)
    chords = ("C3 G3 E4 B4", "A2 E3 C4 G4", "F2 C3 A3 E4", "G2 D3 B3 A4")
    melody = "G5 3, E5 1 | B5 2, A5 2 | C6 3, B5 0.5, A5 0.5 | G5 4 | E5 3, G5 1 | A5 2, C6 1, B5 1 | E5 3, D5 1 | D5 4"
    for bar in range(16):
        for i, note in enumerate(chords[bar % 4].split()):
            tune.note(4 * bar, 4.4, note, 0.13, GLASS, attack=1.2, shiver=0.3)
            for eighth in range(i, 8, 4):
                tune.note(4 * bar + eighth / 2, 1, note, 0.07, PIANO, fade=3)
    for start in (16, 32):
        for delay, loud in ((0, 0.3), (0.75, 0.12), (1.5, 0.05)):
            tune.line(start + delay, parse(melody if start == 16 else melody.replace("D5 4", "C5 4"))[:None if delay == 0 else -1], loud, GLASS, attack=0.05, fade=0.5, shiver=0.25)
    for note in ("C3", "G3", "E4", "C5"):
        tune.note(64, 2, note, 0.18, GLASS, attack=0.1, fade=1, shiver=0.2)
    return tune


TUNES = {"waltz": waltz, "night_shift": night_shift, "assembly_line": assembly_line, "moonlight": moonlight}
for name in sys.argv[1:] or TUNES:
    samples = TUNES[name]().samples
    save(f"record/{name}", samples, RATE)
    print(name, round(len(samples) / RATE, 1), "seconds")
