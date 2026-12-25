"""The screen for a stock with a crafting grid beside it. Used by desk.py and qsd.py."""
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/gui"
W, H, LEFT, LOW = 254, 204, 69, 109  # below LOW the left part is missing


def stock_screen(name, plate, light, dark, darker, slot_colour):
    """plate is the pattern of its background, 16 by 16."""
    gui = Image.new("RGBA", (256, 256))
    for y in range(H):
        for x in range(0 if y < LOW else LEFT, W):
            gui.putpixel((x, y), plate.getpixel((x % 16, y % 16)))
    d = ImageDraw.Draw(gui)
    edge = [(0, 0), (W - 1, 0), (W - 1, H - 1), (LEFT, H - 1), (LEFT, LOW - 1), (0, LOW - 1), (0, 0)]
    d.line(edge, fill=darker)
    d.line([(W - 2, 1), (W - 2, H - 2), (LEFT + 1, H - 2)], fill=dark)
    d.line([(LEFT, LOW - 2), (1, LOW - 2)], fill=dark)
    d.line([(W - 3, 1), (1, 1), (1, LOW - 3)], fill=light)
    d.line([(LEFT + 1, LOW - 1), (LEFT + 1, H - 3)], fill=light)
    for p in ((0, 0), (W - 1, 0), (W - 1, H - 1), (LEFT, H - 1), (0, LOW - 1)):
        gui.putpixel(p, (0, 0, 0, 0))

    def slot(x, y, width=18, height=18):
        d.rectangle((x, y, x + width - 1, y + height - 1), fill=slot_colour)
        d.line((x, y, x + width - 2, y), fill=darker)
        d.line((x, y, x, y + height - 2), fill=darker)
        d.line((x + width - 1, y + 1, x + width - 1, y + height - 1), fill=light)
        d.line((x + 1, y + height - 1, x + width - 1, y + height - 1), fill=light)

    for i in range(9):
        slot(8 + i % 3 * 18, 18 + i // 3 * 18)
    slot(22, 80, 26, 26)
    d.line((34, 74, 34, 77), fill=darker)
    d.line((35, 74, 35, 77), fill=darker)
    d.line((32, 77, 37, 77), fill=darker)
    d.line((33, 78, 36, 78), fill=darker)
    for i in range(45):
        slot(76 + i % 9 * 18, 18 + i // 9 * 18)
    slot(76 + 9 * 18, 18, 9, 90)
    for i in range(27):
        slot(76 + i % 9 * 18, 121 + i // 9 * 18)
    for i in range(9):
        slot(76 + i * 18, 179)
    gui.save(OUT / f"{name}.png", optimize=True)
