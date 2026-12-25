"""The watcher, with a lens at the front and a lamp at its other sides, and the step controller with its red grid. Usage: scripts/art/controls.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/block"
casing = Image.open(OUT / "machine_casing.png").convert("RGB")
RIM, RED, DIM = (34, 34, 38), (255, 59, 43), (92, 24, 20)
for name, lamp in (("", DIM), ("_on", RED)):
    front, side, back = casing.copy(), casing.copy(), casing.copy()
    for y in range(16):
        for x in range(16):
            far = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if far < 5.6:
                front.putpixel((x, y), RIM if far > 4.4 else lamp if far < 1.6 else (150, 208, 232) if x + y < 13 else (74, 132, 170))
            if 6 <= x <= 9 and 6 <= y <= 9:
                back.putpixel((x, y), lamp)
            elif 5 <= x <= 10 and 5 <= y <= 10:
                back.putpixel((x, y), RIM)
            if 7 <= x <= 8 and 3 <= y <= 9: # points to where it looks
                side.putpixel((x, y), lamp)
            if y in (4, 5) and 9 - y <= abs(2 * x - 15) // 2 + 4 and abs(2 * x - 15) <= 2 * (y - 2):
                side.putpixel((x, y), lamp)
    front.save(OUT / f"watcher_front{name}.png", optimize=True)
    side.save(OUT / f"watcher_side{name}.png", optimize=True)
    back.save(OUT / f"watcher_back{name}.png", optimize=True)
LIT = {(0, 0), (1, 1), (2, 1), (3, 2), (0, 3), (3, 3)}
for name in ("", "_on"):
    im = casing.copy()
    for y in range(2, 14):
        for x in range(2, 14):
            step, row = (x - 3) // 3, (y - 3) // 3
            gap = x in (2, 13) or y in (2, 13) or (x - 3) % 3 == 2 or (y - 3) % 3 == 2
            im.putpixel((x, y), RIM if gap or step > 3 or row > 3 else (RED if name else (150, 40, 32)) if (step, row) in LIT else (58, 20, 18))
    im.save(OUT / f"step_controller{name}.png", optimize=True)
