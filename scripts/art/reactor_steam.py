"""Widens the reactor's screens for a third gauge, steam at the right. Run once on what electric.py draws."""
from pathlib import Path

from PIL import Image

GUI = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/gui"
MORE = 16  # the same as in ReactorMenu

for n in (3, 5, 7):
    file = GUI / f"reactor_{n}.png"
    old = Image.open(file).convert("RGBA")
    w, h = max(176, 18 * n + 86), 18 * n + 122
    if old.getpixel((w + 2, h // 2))[3]:
        continue  # done before
    new = Image.new("RGBA", old.size)
    top, gauge = 18 * n + 22, w - 26
    new.paste(old.crop((0, 0, gauge + MORE, top)), (0, 0))
    new.paste(old.crop((gauge, 0, w, top)), (gauge + MORE, 0))
    side = 5  # the frame
    new.paste(old.crop((side, top, side + 1, h)).resize((w + MORE - 2 * side, h - top)), (side, top))
    new.paste(old.crop((0, top, side, h)), (0, top))
    new.paste(old.crop((w - side, top, w, h)), (w + MORE - side, top))
    new.paste(old.crop((side, top, w - side, h)), (side + MORE // 2, top))
    new.save(file, optimize=True)

water = Image.open(GUI / "sprites/electric/water.png").convert("RGBA")
steam = Image.new("RGBA", water.size)
for x in range(water.width):
    for y in range(water.height):
        r, g, b, a = water.getpixel((x, y))
        light = 150 + (r + g + b) // 3 * 90 // 255
        steam.putpixel((x, y), (light, light, min(255, light + 6), a))
steam.save(GUI / "sprites/electric/steam.png", optimize=True)
