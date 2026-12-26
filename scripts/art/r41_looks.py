"""Run after kinetic.py, electric.py and oil.py. The looks that R41 asks for: a palm on the Mechanical Hand, soft Niobium-Tin Coils, a calm Relay, and the Diesel Engine in steel with its cylinders."""
from pathlib import Path
import math

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/block"


def load(name):
    return Image.open(OUT / f"{name}.png").convert("RGBA").crop((0, 0, 16, 16))


def save(im, name):
    im.save(OUT / f"{name}.png", optimize=True)


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


# an open hand, towards whoever looks at it: k outline, 1 light to 4 dark
HAND = """
................
................
......k..k......
.....k1kk1kk....
...kk12k12k1k...
..k1k12k12k12k..
..k1k12k12k12k..
..k12k2k12k12k..
..k122k11122k...
...k12211222k...
...k11122222k...
....k1122233k...
....k1222233k...
.....k22233k....
.....k23334k....
................
""".strip("\n").split("\n")
SKIN = {"k": (52, 28, 14), "1": (222, 156, 98), "2": (196, 126, 72), "3": (164, 98, 52), "4": (130, 74, 38)}
hand = load("mechanical_hand_front")
for y in range(2, 14):
    for x in range(2, 14):
        hand.putpixel((x, y), (30, 30, 30, 255))
for y, row in enumerate(HAND):
    for x, c in enumerate(row):
        if c != "." and 2 <= x <= 13 and 1 <= y <= 14:
            hand.putpixel((x, y), (*SKIN[c], 255))
save(hand, "mechanical_hand_front")

# four turns, each a soft gradient from its shadow to its light and back
DARK, MIDDLE, LIGHT = (88, 92, 138), (140, 148, 198), (192, 200, 236)
coil = Image.new("RGBA", (16, 16))
for y in range(16):
    light = [0.18, 0.66, 1.0, 0.6][y % 4]
    for x in range(16):
        sheen = 0.10 * math.cos((x - 5) / 16 * 2 * math.pi)
        t = max(0, min(1, light + sheen - 0.06))
        coil.putpixel((x, y), (*(mix(DARK, MIDDLE, t * 2) if t < 0.5 else mix(MIDDLE, LIGHT, t * 2 - 1)), 255))
save(coil, "fusion_coil")
top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        ring = max(abs(x - 7.5), abs(y - 7.5))
        t = max(0, min(1, [1.0, 0.6, 0.18, 0.66][int(ring) % 4] - 0.02 * (x + y - 15) / 2))
        top.putpixel((x, y), (*(mix(DARK, MIDDLE, t * 2) if t < 0.5 else mix(MIDDLE, LIGHT, t * 2 - 1)), 255))
save(top, "fusion_coil_top")

# an ender pearl in a whole ring of copper
for name, pearl in (("relay", [(16, 52, 48), (28, 84, 76), (44, 116, 104)]), ("relay_linked", [(24, 120, 104), (52, 190, 160), (150, 250, 220)])):
    relay = load("machine_casing")
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 6.2:
                lit = (x + y) < 15
                c = (92, 44, 24) if d >= 5.4 else ((226, 140, 100) if lit else (178, 96, 62)) if d >= 4.2 else pearl[0] if d >= 3.3 else pearl[2] if x + y < 14 and d < 2.4 else pearl[1]
                relay.putpixel((x, y), (*c, 255))
    save(relay, name)

# what was on the machine casing goes onto steel
casing, steel = load("machine_casing"), load("steel_casing")
for name in ("diesel_engine_front", "diesel_engine_front_on"):
    old = load(name)
    for y in range(16):
        for x in range(16):
            if old.getpixel((x, y)) == casing.getpixel((x, y)):
                old.putpixel((x, y), steel.getpixel((x, y)))
    save(old, name)

# cast iron with cooling fins, and the head on top of it
fins, head = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        round_ = 1 - 0.34 * abs(x - 5.5) / 10.5
        v = [138, 104, 58][y % 3] * round_
        fins.putpixel((x, y), (round(v), round(v), round(v * 1.05), 255))
        v = (150 if x + y < 15 else 128) - (34 if x in (0, 15) or y in (0, 15) else 0)
        if (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
            v = 70
        elif math.hypot(x - 7.5, y - 7.5) < 3.2:
            v = 44
        head.putpixel((x, y), (v, v, min(255, round(v * 1.05)), 255))
save(fins, "engine_cylinder")
save(head, "engine_cylinder_top")
