"""The glowcap: three mushrooms with caps like embers. Usage: scripts/art/glowcap.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block/glowcap.png"
STEM, SHADE = (222, 208, 170), (170, 150, 112)
CAP, LIGHT, DARK, SPOT = (244, 152, 34), (255, 206, 72), (184, 92, 18), (255, 246, 190)
image = Image.new("RGBA", (16, 16))


def mushroom(x, top, wide):
    for y in range(top + 3, 16):
        image.putpixel((x, y), (*STEM, 255))
        image.putpixel((x + 1, y), (*SHADE, 255))
    for row, inset in enumerate((2, 1, 0, 0)):
        for i in range(x - wide + inset, x + 2 + wide - inset):
            colour = DARK if row == 3 else LIGHT if i < x and row < 2 else CAP
            image.putpixel((i, top + row), (*colour, 255))
    image.putpixel((x + 1, top + 1), (*SPOT, 255))
    image.putpixel((x - 1, top + 2), (*SPOT, 255))


mushroom(11, 7, 2)
mushroom(3, 9, 2)
mushroom(7, 3, 3)
image.save(OUT, optimize=True)
