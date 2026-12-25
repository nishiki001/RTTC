"""Peat, wet and dried: vanilla's dirt, darker, and dried with cracks. Usage: scripts/art/peat.py <minecraft client jar>"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
CRACKS = [(4, 0), (4, 1), (5, 2), (5, 3), (4, 4), (3, 4), (2, 5), (1, 5), (0, 6), (6, 4), (7, 5), (8, 5), (9, 6), (9, 7), (10, 8), (10, 9), (9, 10), (8, 11), (8, 12), (7, 13), (6, 14), (5, 15), (11, 8), (12, 9), (13, 9), (14, 10), (15, 10)]
dirt = Image.open(io.BytesIO(zipfile.ZipFile(sys.argv[1]).read("assets/minecraft/textures/block/dirt.png"))).convert("RGB")
for name, tint, cracks in (("peat", (0.47, 0.45, 0.47), []), ("dried_peat", (0.8, 0.78, 0.76), CRACKS)):
    image = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            image.putpixel((x, y), tuple(round(part * by) for part, by in zip(dirt.getpixel((x, y)), tint)))
    for spot in cracks:
        image.putpixel(spot, tuple(part // 2 for part in image.getpixel(spot)))
    image.save(OUT / f"{name}.png", optimize=True)
