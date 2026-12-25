"""The carrier frame, a lattice of steel, the rail with holes, and the motor with an arrow. Usage: scripts/art/carrier.py"""
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
YELLOW, DARK = (240, 196, 48, 255), (*shade(STEEL, 0.1), 255)


def edge(image):
    for i in range(16):
        for near, level in ((0, 0.95), (1, 0.55)):
            for at in ((i, near), (near, i)):
                image.putpixel(at, (*shade(STEEL, level), 255))
            for at in ((i, 15 - near), (15 - near, i)):
                image.putpixel(at, (*shade(STEEL, 0.15 if near == 0 else 0.45), 255))


frame = Image.new("RGBA", (16, 16))
for i in range(2, 14):
    for x in (i, 15 - i):
        frame.putpixel((x, i), (*shade(STEEL, 0.75), 255))
        frame.putpixel((min(x + 1, 13), i), (*shade(STEEL, 0.35), 255))
edge(frame)
frame.save(OUT / "carrier_frame.png")

casing = Image.open(OUT / "machine_casing.png").convert("RGBA")
side = casing.copy()
for y in range(3, 13):
    wide = min(y - 2, 5) if y < 8 else 2
    for x in range(8 - wide, 8 + wide):
        side.putpixel((x, y), YELLOW)
    for x in (7 - wide, 8 + wide):
        side.putpixel((x, y), DARK)
side.save(OUT / "carrier_motor_side.png")
front, back = casing.copy(), casing.copy()
for y in range(16):
    for x in range(16):
        far = (x - 7.5) ** 2 + (y - 7.5) ** 2
        if far < 30:
            front.putpixel((x, y), DARK if far > 18 or far < 4 else YELLOW)
        if far < 18:
            back.putpixel((x, y), DARK if far > 9 else (*shade(STEEL, 0.4), 255))
front.save(OUT / "carrier_motor_front.png")
back.save(OUT / "carrier_motor_back.png")

rail, end = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(2, 14):
        rim = x in (2, 13)
        hole = 6 <= x <= 9 and y % 8 in (2, 3, 4, 5)
        level = 0.85 if x == 2 else 0.2 if x == 13 else 0.05 if hole else 0.65 if x in (3, 10) else 0.5
        rail.putpixel((x, y), (*shade(STEEL, level), 255) if x not in (4, 11) else YELLOW)
        if 2 <= y < 14:
            edge_of = min(x - 2, 13 - x, y - 2, 13 - y)
            end.putpixel((x, y), (*shade(STEEL, 0.3 if edge_of == 0 else 0.6 if edge_of < 4 else 0.05), 255))
rail.save(OUT / "carrier_rail.png")
end.save(OUT / "carrier_rail_end.png")
