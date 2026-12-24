#!/usr/bin/env python3
"""Plays the tunes of our records, which we wrote ourselves: notes in, .ogg out. Usage: scripts/sound/records.py [name...]. Needs ffmpeg."""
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


def last_train():
    """A boogie in G on a piano, with the engine under it."""
    tune = Tune(152, 145)
    steps = {"G": ("G2", "B2", "D3", "E3", "F3", "E3", "D3", "B2"), "C": ("C3", "E3", "G3", "A3", "A#3", "A3", "G3", "E3"), "D": ("D3", "F#3", "A3", "B3", "C4", "B3", "A3", "F#3")}
    chords = {"G": ("B4", "D5", "F5"), "C": ("A#4", "C5", "E5"), "D": ("A4", "C5", "F#5")}
    bars = "G C G G C C G G D C G D".split()
    first = ("- 1, D5 0.67, E5 0.33, G5 1, E5 1 | G5 0.67, A5 0.33, A#5 0.67, A5 0.33, G5 1, E5 1 | - 1, D5 0.67, E5 0.33, G5 0.67, E5 0.33, D5 1 | B4 1.67, D5 0.33, G4 2 | "
             "- 1, G5 0.67, A5 0.33, C6 1, A5 1 | C6 0.67, A5 0.33, A#5 0.67, A5 0.33, G5 2 | - 1, D5 0.67, E5 0.33, G5 1, E5 1 | D5 1.67, B4 0.33, G4 2 | "
             "A5 0.67, F#5 0.33, D5 1, C6 0.67, A5 0.33, F#5 1 | G5 0.67, E5 0.33, C5 1, A#5 0.67, G5 0.33, E5 1 | D5 0.67, E5 0.33, G5 0.67, A5 0.33, B5 1, G5 1 | F#5 1, A5 1, D5 2")
    second = ("G5 0.33, B5 0.34, D6 0.33, G5 0.33, B5 0.34, D6 0.33, B5 1, G5 1 | A5 0.67, G5 0.33, E5 1, - 2 | G5 0.33, B5 0.34, D6 0.33, G5 0.33, B5 0.34, D6 0.33, E6 1, D6 1 | B5 0.67, A5 0.33, G5 1, - 2 | "
              "C6 0.67, E6 0.33, C6 0.67, A5 0.33, G5 1, A5 1 | C6 0.67, A5 0.33, G5 1, E5 2 | D6 1, B5 0.67, G5 0.33, A5 1, G5 1 | E5 0.67, D5 0.33, B4 1, D5 2 | "
              "F#5 0.67, A5 0.33, D6 1, C6 1, A5 1 | E5 0.67, G5 0.33, C6 1, A#5 1, G5 1 | B5 0.67, G5 0.33, E5 0.67, D5 0.33, G5 2 | A5 1, C6 1, F#5 1, D5 1")
    for chorus in range(3):
        for bar, chord in enumerate(bars):
            at = 48 * chorus + 4 * bar
            for eighth, note in enumerate(steps[chord]):
                tune.note(at + eighth // 2 + (0.67 if eighth % 2 else 0), 0.5, note, 0.42, PIANO, attack=0.004, fade=5)
                tune.hiss(at + eighth // 2 + (0.67 if eighth % 2 else 0), 0.09, 0.13 if eighth % 4 == 0 else 0.06, 30)
            for beat in (1, 3):
                tune.thump(at + beat - 1, 0.5)
                for note in chords[chord]:
                    tune.note(at + beat, 0.3, note, 0.12, PIANO, attack=0.004, fade=6)
    for chorus, melody in enumerate((first, second, first)):
        tune.line(48 * chorus, parse(melody), 0.42, PIANO, attack=0.004, fade=2.2)
    for at in (0, 46, 94, 142):
        for note in ("D5", "F5", "G#5", "B5"):
            tune.note(at, 1.8 if at != 142 else 2.8, note, 0.07, PIPE, attack=0.12, shiver=0.25)
    return tune


def deep_shaft():
    """Far below: a slow bass, drops of water, and somebody who hammers."""
    tune = Tune(80, 97)
    bass = "D2 1.5, D2 0.5, - 1, F2 1 | D2 1.5, C2 0.5, - 2 | A#2 1.5, A#2 0.5, - 1, A2 1 | G2 1.5, A2 0.5, - 2"
    lead = "- 1, A4 1, D5 1.5, C5 0.5 | A4 3, - 1 | - 1, F4 1, A#4 1.5, A4 0.5 | G4 2, E4 2 | - 1, A4 1, F5 1.5, E5 0.5 | D5 3, - 1 | - 1, D5 1, C5 1, A#4 1 | A4 4"
    chords = ("D3 A3 F4", "D3 A3 E4", "A#2 F3 D4", "G2 D3 A#3")
    for bar in range(24):
        for note in chords[bar % 4].split():
            tune.note(4 * bar, 4.3, note, 0.1, REED, attack=1.0, shiver=0.2)
        if bar >= 4:
            tune.thump(4 * bar, 0.9)
            tune.thump(4 * bar + 2.5, 0.6)
            for echo in range(4):
                tune.clank(4 * bar + 2 + 0.75 * echo, 0.3 * 0.45 ** echo)
    for part in range(1, 6):
        tune.line(16 * part, parse(bass), 0.6, BASS, attack=0.02, fade=0.8)
    drops = random.Random(9)
    for at in range(1, 94, 3):
        note = drops.choice(("D6", "F6", "A6", "C6", "A5"))
        for echo in range(3):
            tune.note(at + 0.5 * drops.randrange(2) + 0.5 * echo, 0.4, note, 0.13 * 0.5 ** echo, GLASS, attack=0.002, fade=9)
    for start in (32, 64):
        for delay, loud in ((0, 0.34), (0.75, 0.14), (1.5, 0.06)):
            tune.line(start + delay, parse(lead)[:None if delay == 0 else -1], loud, PIPE, attack=0.06, fade=0.4, shiver=0.2)
    return tune


def harvest():
    """A jig for a fiddle and a squeeze box. A beat is an eighth."""
    tune = Tune(348, 390)
    one = ("D5 2, F#5 1, A5 2, F#5 1 | B5 1, A5 1, F#5 1, E5 1, D5 1, B4 1 | A4 1, D5 1, F#5 1, E5 1, D5 1, E5 1 | F#5 2, E5 1, E5 3 | "
           "D5 2, F#5 1, A5 2, B5 1 | D6 1, B5 1, A5 1, F#5 1, E5 1, D5 1 | B4 1, D5 1, B4 1, A4 1, B4 1, C#5 1 | D5 3, D5 3")
    two = ("D6 2, A5 1, F#5 1, A5 1, D6 1 | C#6 2, A5 1, E5 1, A5 1, C#6 1 | B5 1, C#6 1, D6 1, B5 1, G5 1, B5 1 | A5 1, B5 1, A5 1, F#5 1, E5 1, D5 1 | "
           "D6 2, A5 1, F#5 1, A5 1, D6 1 | E6 1, D6 1, C#6 1, D6 1, B5 1, A5 1 | G5 1, B5 1, G5 1, E5 1, F#5 1, G5 1 | F#5 1, D5 1, E5 1, D5 3")
    under, over = "D G D A D D G D".split(), "D A G D D A G D".split()
    chords = {"D": ("D3", "F#4", "A4"), "G": ("G2", "G4", "B4"), "A": ("A2", "E4", "A4")}
    bow = (1, 0.55, 0.4, 0.28, 0.18, 0.1)
    for part, (melody, bars) in enumerate(((one, under), (one, under), (two, over), (two, over)) * 2):
        at = 48 * part
        tune.line(at, parse(melody), 0.26, bow, attack=0.02, shiver=0.12)
        if part >= 4:
            tune.line(at, [(note and note[:-1] + str(int(note[-1]) - 1), beats) for note, beats in parse(melody)], 0.2, PIPE, attack=0.02)
        for bar, chord in enumerate(bars):
            low, *high = chords[chord]
            for half in (0, 3):
                tune.note(at + 6 * bar + half, 1.8, low, 0.36, REED, attack=0.02)
                for note in high:
                    tune.note(at + 6 * bar + half + 2, 0.8, note, 0.13, REED, attack=0.015)
                if part >= 1:
                    tune.thump(at + 6 * bar + half, 0.55)
                    tune.hiss(at + 6 * bar + half + 2, 0.08, 0.08, 30)
    for note in ("D3", "A4", "D5", "F#5"):
        tune.note(384, 5, note, 0.2, bow, attack=0.02, fade=0.8)
    return tune


def overdrive():
    """The loud one: a drum on every beat, and chords that duck under it."""
    tune = Tune(142, 177)
    saw = tuple(1 / n for n in range(1, 9))
    chords = (("F2", "G#4", "C5", "F5"), ("G#2", "G#4", "C5", "D#5"), ("D#2", "G4", "A#4", "D#5"), ("A#2", "F4", "A#4", "C#5"))
    runs = ("F5 C5 G#4 C5", "G#5 D#5 C5 D#5", "G5 D#5 A#4 D#5", "F5 C#5 A#4 C#5")
    hook = ("C6 0.75, G#5 0.75, F5 0.5, G5 0.5, G#5 1.5 | D#6 0.75, C6 0.75, G#5 0.5, A#5 1, C6 1 | A#5 0.75, G5 0.75, D#5 0.5, F5 0.5, G5 1.5 | F5 0.5, G5 0.5, G#5 0.5, A#5 0.5, C#6 1, A#5 1 | "
            "C6 0.75, F6 0.75, D#6 0.5, C6 1, G#5 1 | D#6 0.75, C6 0.75, D#6 0.5, F6 1, D#6 1 | G6 0.75, D#6 0.75, A#5 0.5, C6 0.5, A#5 1.5 | G#5 0.5, A#5 0.5, C6 0.5, C#6 0.5, F6 2")

    def drums(first, last):
        for beat in range(4 * first, 4 * last):
            tune.thump(beat, 1.3)
            tune.hiss(beat + 0.5, 0.1, 0.2, 30)
            tune.hiss(beat + 0.25, 0.04, 0.07, 60)
            tune.hiss(beat + 0.75, 0.04, 0.07, 60)
            if beat % 2:
                tune.hiss(beat, 0.18, 0.4, 18)

    def bass(first, last):
        for step in range(8 * first, 8 * last):
            tune.note(step / 2 + (0 if step % 2 else 0.25), 0.24, chords[step // 8 % 4][0], 0.55 if step % 2 else 0.4, saw[:5], attack=0.004, fade=3)

    def pumped(first, last, loud):
        for beat in range(4 * first, 4 * last):
            for note in chords[beat // 4 % 4][1:]:
                tune.note(beat + 0.2, 0.8, note, loud, saw, attack=0.16)

    def arpeggio(first, last, loud, rises=False):
        for step in range(16 * first, 16 * last):
            much = loud * ((step - 16 * first) / (16 * (last - first)) * 0.8 + 0.2 if rises else 1)
            tune.note(step / 4, 0.24, runs[step // 16 % 4].split()[step % 4], much, SQUARE, attack=0.003, fade=9)

    def lead(first, loud):
        for delay, part in ((0, 1), (0.75, 0.3)):
            tune.line(4 * first + delay, parse(hook)[:None if delay == 0 else -1], loud * part, saw, attack=0.008, fade=0.7, shiver=0.08)

    def rise(first, last):
        for step in range(16 * first, 16 * last):
            tune.hiss(step / 4, 0.1, 0.35 * ((step - 16 * first) / (16 * (last - first))) ** 2, 10)

    arpeggio(0, 8, 0.3, rises=True)
    drums(4, 8)
    rise(6, 8)
    tune.hiss(32, 2.5, 0.5, 2)
    drums(8, 24)
    bass(8, 24)
    pumped(8, 24, 0.12)
    arpeggio(8, 24, 0.12)
    lead(8, 0.3)
    lead(16, 0.3)
    for bar in range(24, 28):
        for note in chords[bar % 4]:
            tune.note(4 * bar, 4.2, note, 0.13, PIPE, attack=0.4, shiver=0.2)
    arpeggio(24, 28, 0.3, rises=True)
    rise(24, 28)
    for step in range(16):
        tune.thump(104 + step / 2, 0.3 + step / 16)
    tune.hiss(112, 2.5, 0.5, 2)
    drums(28, 44)
    bass(28, 44)
    pumped(28, 44, 0.12)
    arpeggio(28, 44, 0.12)
    lead(28, 0.3)
    lead(36, 0.33)
    for note in ("F2", "G#4", "C5", "F5"):
        tune.note(176, 1, note, 0.3, saw, fade=3)
    tune.hiss(176, 0.9, 0.4, 3)
    return tune


TUNES = {tune.__name__: tune for tune in (waltz, last_train, night_shift, assembly_line, deep_shaft, harvest, moonlight, overdrive)}
for name in sys.argv[1:] or TUNES:
    samples = TUNES[name]().samples
    gain = 0.2 / math.sqrt(sum(s * s for s in samples) / len(samples))
    samples = [math.tanh(gain * s) for s in samples]  # all of them equally loud
    save(f"record/{name}", samples, RATE)
    print(name, round(len(samples) / RATE, 1), "seconds")
