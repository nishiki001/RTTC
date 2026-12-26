"""The thick end of the extractor pipes, where they take things out: as the iron pipe's, in wood. Run after the pipes have been drawn."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/block"


def load(name):
    return Image.open(OUT / f"{name}.png").convert("RGBA")


thin, thick, wood = load("iron_pipe"), load("iron_pipe_out"), load("wooden_pipe").getpixel((4, 0))
for name in "wooden_pipe", "choosing_pipe", "wooden_fluid_pipe":
    im = load(name)
    for y in range(16):
        for x in range(16):
            if thick.getpixel((x, y)) != thin.getpixel((x, y)) and not im.getpixel((x, y))[3]:
                im.putpixel((x, y), wood)
    im.save(OUT / f"{name}_source.png", optimize=True)
