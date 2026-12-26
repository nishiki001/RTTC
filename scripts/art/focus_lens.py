"""The focus lens of the core laser: a titanium ring, and the glass in it that the game tints."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
RING = {0: (60, 58, 74), 1: (196, 190, 214), 2: (132, 126, 152)}
ring, glass = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if d < 7.3:
            if d >= 6.3:
                ring.putpixel((x, y), (*RING[0], 255))
            elif d >= 5.2:
                ring.putpixel((x, y), (*RING[1 if x + y < 15 else 2], 255))
            elif d >= 4.4:
                ring.putpixel((x, y), (*RING[0], 255))
            else:
                light = 255 if (x, y) in ((5, 6), (6, 5), (5, 5), (6, 6), (7, 5)) else 214 if x + y < 14 else 176 if x + y < 18 else 146
                glass.putpixel((x, y), (light, light, light, 255))
ring.save(OUT / "focus_lens.png", optimize=True)
glass.save(OUT / "focus_lens_glass.png", optimize=True)
