"""The pocket room: its block, and the walls, ports and way out on the inside."""
import random
from pathlib import Path

from PIL import Image

from ramps import STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
PURPLE = [(58, 34, 74), (104, 68, 122), (150, 106, 164), (196, 156, 204)]
PALE = [(150, 146, 116), (192, 188, 150), (220, 222, 164), (240, 242, 196)]
noise = random.Random(61)


def save(name, pixel):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), (*pixel(x, y), 255))
    im.save(OUT / f"{name}.png")


def rim(x, y):
    return min(x, y, 15 - x, 15 - y)


def frame(x, y):
    """Purple, like a shulker box, lit from the top left."""
    return shade(PURPLE, 0.85 if min(x, y) == 0 else 0.1 if max(x, y) == 15 else 0.5 + noise.uniform(-0.12, 0.12))


def room(x, y):
    """A small room behind a window: floor, back wall and two side walls."""
    if rim(x, y) < 3:
        return frame(x, y) if rim(x, y) < 2 else (34, 20, 44)
    if 6 <= x <= 9 and 6 <= y <= 9:
        return shade(PALE, 0.95)
    if abs(x - 7.5) == abs(y - 7.5):
        return shade(PALE, 0.05)
    return shade(PALE, 0.3 if y > 9 and abs(x - 7.5) < y - 7.5 else 0.75 if y < 6 and abs(x - 7.5) < 7.5 - y else 0.5)


def top(x, y):
    if rim(x, y) in (4, 5):
        return shade(PURPLE, 0.05 if rim(x, y) == 4 else 0.8)
    return frame(x, y)


def wall(x, y):
    """Bright tiles, so that one sees how far it is."""
    return shade(PALE, 0.35 if x == 15 or y == 15 else 0.95 if x == 0 or y == 0 else 0.72 + noise.uniform(-0.08, 0.08))


def port(x, y):
    far = max(abs(x - 7.5), abs(y - 7.5))
    if far > 6:
        return wall(x, y)
    if far > 4:
        return shade(STEEL, 0.85 if min(x, y) == 2 else 0.1 if max(x, y) == 13 else 0.5)
    return shade(PURPLE, 0.05 if far > 3 else 0.5 if far > 2 else 0.25 if far > 1 else 0.9)


def way_out(x, y):
    """A door."""
    if not 3 <= x <= 12 or y < 1:
        return wall(x, y)
    if x in (3, 12) or y == 1:
        return shade(PURPLE, 0.1)
    if x == 10 and y in (8, 9):
        return (250, 214, 90)
    return shade(PURPLE, 0.75 if x == 4 or y == 2 else 0.3 if x in (7, 8) and 4 <= y <= 13 else 0.55)


for name, pixel in {"pocket_room": room, "pocket_room_top": top, "pocket_wall": wall, "room_port": port, "room_exit": way_out}.items():
    save(name, pixel)
