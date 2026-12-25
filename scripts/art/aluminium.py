"""Aluminium out of our niobium and copper pictures, and the bauxite it comes from. Run metals.py and belt.py first. Usage: scripts/art/aluminium.py <programmer_art.zip>"""
import io
import random
import sys
import zipfile
from pathlib import Path

from PIL import Image

from ramps import shade, tinted

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
ALUMINIUM = [(92, 98, 104), (144, 150, 156), (190, 196, 200), (222, 227, 230), (244, 247, 249), (255, 255, 255)]
BAUXITE = [(84, 34, 18), (132, 58, 30), (174, 88, 48), (210, 132, 84)]
BEAD = [(150, 98, 66), (206, 160, 118), (236, 204, 166)]
art = zipfile.ZipFile(sys.argv[1])
noise = random.Random(13)

for old, new in (("niobium_ingot", "aluminium_ingot"), ("niobium_plate", "aluminium_plate"), ("power_line", "aluminium_line")):
    im = Image.open(OUT / f"item/{old}.png").convert("RGBA")
    solid = {(x, y): sum(im.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if im.getpixel((x, y))[3]}
    low, high = min(solid.values()), max(solid.values())
    for at, light in solid.items():
        im.putpixel(at, (*shade(ALUMINIUM, (light - low) / (high - low)), im.getpixel(at)[3]))
    im.save(OUT / f"item/{new}.png", optimize=True)
tinted(Image.open(io.BytesIO(art.read("assets/minecraft/textures/block/iron_block.png"))).convert("RGBA"), ALUMINIUM, 0.35, 0.95).save(OUT / "block/aluminium_block.png", optimize=True)

# red earth with round grains in it
im = Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        im.putpixel((x, y), shade(BAUXITE, 0.45 + noise.uniform(-0.22, 0.22)))
for cx, cy in ((2, 2), (8, 1), (13, 4), (5, 6), (10, 8), (1, 10), (14, 11), (6, 12), (11, 14)):
    for dx, dy, light in ((0, 0, 1), (1, 0, 0.6), (0, 1, 0.5), (1, 1, 0.1)):
        im.putpixel(((cx + dx) % 16, (cy + dy) % 16), shade(BEAD, light))
im.save(OUT / "block/bauxite.png", optimize=True)

# thermite: a grey can with a band that warns, and a fuse in its lid
HOT = [(120, 40, 8), (196, 84, 16), (244, 148, 32), (255, 216, 96)]
FLAME = ("......#.........", ".....##...#.....", "....###..##.....", "....####.###....", "...#########....", "....#######.....")
side, top = Image.new("RGB", (16, 16)), Image.new("RGB", (16, 16))
for x in range(16):
    for y in range(16):
        rib = 0.05 if y in (0, 15) else 0.95 if y in (1, 12) else 0.55 if y < 4 or y > 11 else 0
        side.putpixel((x, y), shade(ALUMINIUM, 0.75 * rib + noise.uniform(-0.03, 0.03)) if rib else (34, 28, 26) if 5 <= y <= 10 and FLAME[y - 5][x] == "#" else shade(HOT, 0.62 + noise.uniform(-0.08, 0.08)))
        far = max(abs(x - 7.5), abs(y - 7.5))
        top.putpixel((x, y), shade(ALUMINIUM, 0.08 if far > 7 else 0.8 if far > 6 else 0.45 + noise.uniform(-0.04, 0.04)))
side.save(OUT / "block/thermite_side.png", optimize=True)
top.save(OUT / "block/thermite_bottom.png", optimize=True)
for x in range(5, 11):
    for y in range(5, 11):
        top.putpixel((x, y), shade(HOT, 0.1 if x in (5, 10) or y in (5, 10) else 0.8))
for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
    top.putpixel((x, y), (34, 28, 26))
top.save(OUT / "block/thermite_top.png", optimize=True)
