"""The front of the dredge: tarred planks around a bronze chute. Usage: scripts/art/dredge.py"""
from pathlib import Path

from PIL import Image

BLOCKS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
image = Image.open(BLOCKS / "treated_planks.png").convert("RGB")
frame = Image.open(BLOCKS / "bronze_casing.png").convert("RGB")
for y in range(3, 15):
    for x in range(2, 14):
        edge = x in (2, 13) or y in (3, 14)
        image.putpixel((x, y), frame.getpixel((x, y)) if edge or y < 7 else (34, 30, 28) if y < 11 else (150, 156, 168) if (x * 5 + y * 3) % 7 else (118, 122, 134))
image.save(BLOCKS / "dredge_front.png", optimize=True)
