#!/usr/bin/env python3
"""The front of the export depot: a blackboard in a frame of boards. The game writes on it what is wanted. Usage: scripts/art/export_depot.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
front = Image.open(OUT / "treated_planks.png").convert("RGBA")
for y in range(1, 15):
    for x in range(1, 15):
        edge = x in (1, 14) or y in (1, 14)
        slate = (38, 46, 42) if (x * 5 + y * 3) % 7 else (46, 55, 50)
        front.putpixel((x, y), (*((92, 64, 36) if edge and (y == 14 or x == 14) else (138, 100, 58) if edge else slate), 255))
front.save(OUT / "export_depot_front.png")
