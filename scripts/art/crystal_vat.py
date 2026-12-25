"""The crystal vat: a window with a crystal in its casing, dark and lit, and the pale facets that the game tints. Usage: scripts/art/crystal_vat.py"""
from pathlib import Path

from PIL import Image

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
CRYSTAL = [(66, 92, 126), (112, 160, 200), (170, 214, 238), (232, 248, 255)]


def front(lit):
    image = Image.open(BLOCKS / "machine_casing.png").convert("RGB")
    for y in range(3, 13):
        for x in range(4, 12):
            edge = x in (4, 11) or y in (3, 12)
            half = min(2, (y - 3) // 2)  # a point at the top, then a prism
            inside = abs(x - 7.5) < half + 0.6 and y > 3
            colour = (38, 42, 50) if edge else (24, 34, 52)
            if inside and not edge:
                colour = CRYSTAL[(3 if x < 7 else 2 if x < 9 else 1) - (0 if lit else 1)]
            image.putpixel((x, y), colour)
    image.save(BLOCKS / f"crystal_vat_front{'_on' if lit else ''}.png", optimize=True)


front(False)
front(True)
facets = Image.new("RGB", (16, 16))
for y in range(16):
    for x in range(16):
        level = 224 - 5 * y + (22 if (x + y // 3) % 7 == 0 else 0) - (26 if (x * 2 + y) % 11 == 0 else 0)
        level = min(255, level)
        facets.putpixel((x, y), (level, level, level))
facets.save(BLOCKS / "crystal.png", optimize=True)
