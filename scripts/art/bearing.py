"""The side of a machine casing where a steel axle goes through."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/block"
casing, axle = (Image.open(OUT / f"{name}.png").convert("RGBA").crop((0, 0, 16, 16)) for name in ("machine_casing", "steel_shaft_end"))
for y in range(3, 13):
    for x in range(3, 13):
        edge = max(abs(x - 7.5), abs(y - 7.5))
        casing.putpixel((x, y), (34, 34, 38, 255) if edge > 4 else axle.getpixel((x, y)) if axle.getpixel((x, y))[3] else (90, 90, 96, 255))
casing.save(OUT / "casing_bearing.png", optimize=True)
