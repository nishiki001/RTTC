"""The item sprite of the Golden Record."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
DARK, GOLD, LIGHT, SHINE = (140, 92, 20), (222, 168, 40), (248, 208, 80), (255, 240, 170)
im = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        dx, dy = x - 7.5, y - 7.5
        away = (dx * dx + dy * dy) ** 0.5
        if away > 7.2:
            continue
        colour = DARK if away > 6.4 or 2 < away < 2.9 else LIGHT if int(away) % 2 else GOLD
        if away >= 2.9 and away <= 6.4 and abs(dx + dy) < 1.5:
            colour = SHINE
        if away < 1:
            colour = DARK
        im.putpixel((x, y), (*colour, 255))
im.save(OUT / "golden_record.png", optimize=True)
