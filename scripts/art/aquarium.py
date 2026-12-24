"""The glass of an aquarium, with water behind it: flat blue and vanilla's streaks."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/block"
im = Image.new("RGBA", (16, 16), (70, 130, 235, 64))
for x, y in ((3, 6), (4, 5), (5, 4), (4, 7), (5, 6), (6, 5), (10, 12), (11, 11), (12, 10)):
    im.putpixel((x, y), (200, 226, 255, 90))
im.save(OUT / "aquarium_glass.png", optimize=True)
