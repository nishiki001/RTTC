"""The item sprite of the Dining Car: the Passenger Carriage with an awning, a laid table and a chimney."""
from pathlib import Path
from PIL import Image

ITEMS = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
WHITE, RED, FOOD, DARK = (236, 236, 236), (200, 40, 36), (224, 168, 60), (23, 23, 26)
im = Image.open(ITEMS / "passenger_carriage.png").convert("RGBA")
for x in range(1, 15):
    im.putpixel((x, 3), (*(RED if x // 2 % 2 else WHITE), 255))
    im.putpixel((x, 4), (*(RED if x // 2 % 2 else WHITE), 255))
for y in range(6, 9):  # the bench in front makes room for the table
    for x in range(3, 13):
        im.putpixel((x, y), (0, 0, 0, 0))
for x in range(4, 12):
    im.putpixel((x, 7), (*WHITE, 255))
for x in (5, 6, 9, 10):
    im.putpixel((x, 6), (*FOOD, 255))
for x in (7, 8):
    im.putpixel((x, 8), (*DARK, 255))
im.save(ITEMS / "dining_car.png", optimize=True)
