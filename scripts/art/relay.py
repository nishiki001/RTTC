"""The relay: a machine casing with a round window, dark or lit. Usage: scripts/art/relay.py"""
from pathlib import Path

from PIL import Image

from ramps import COPPER, STEEL, shade

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
WINDOW = """
...cccccc...
..cdddddDc..
.cdxxxxxxDc.
cdxxyyyyxxDc
cdxyyzzyyxDc
cdxyzzzzyxDc
cdxyzzzzyxDc
cdxyyzzyyxDc
cdxxyyyyxxDc
.cdxxxxxxDc.
..cDDDDDDc..
...cccccc...
""".strip().splitlines()
for name, inside in (("relay", ((30, 24, 42), (44, 34, 62), (62, 48, 86))), ("relay_linked", ((84, 32, 132), (160, 78, 222), (238, 206, 255)))):
    image = Image.open(OUT / "machine_casing.png").convert("RGBA")
    colours = {"c": shade(COPPER, 0.65), "d": shade(STEEL, 0.1), "D": shade(STEEL, 0.75), **dict(zip("xyz", inside))}
    for y, row in enumerate(WINDOW):
        for x, c in enumerate(row):
            if c != ".":
                image.putpixel((x + 2, y + 2), (*colours[c], 255))
    image.save(OUT / f"{name}.png", optimize=True)
