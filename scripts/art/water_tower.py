"""The front of the Water Tower: our treated planks with an iron flange around the hole for the spout."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/block"
im = Image.open(OUT / "treated_planks.png").convert("RGBA")
for y in range(16):
    for x in range(16):
        far = max(abs(x - 7.5), abs(y - 7.5))
        if far < 3:
            im.putpixel((x, y), (24, 22, 24, 255))
        elif far < 5:
            light = x + y < 14
            im.putpixel((x, y), (206, 210, 216, 255) if light else (132, 136, 146, 255))
for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
    im.putpixel((x, y), (70, 72, 80, 255))
im.save(OUT / "water_tower_front.png", optimize=True)
