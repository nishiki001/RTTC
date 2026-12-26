"""Heaps of dust in the colours of what they are made of, on the one of titanium: sodium and mulch."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures"
RAMPS = {"sodium_dust": [(96, 80, 28), (150, 126, 50), (198, 170, 84), (226, 204, 126), (244, 232, 178)],
         "mulch": [(28, 24, 12), (52, 44, 20), (74, 62, 28), (92, 84, 36), (112, 124, 44)]}
heap = Image.open(OUT / "item/titanium_dust.png").convert("RGBA")
lights = sorted({sum(heap.getpixel((x, y))[:3]) for x in range(16) for y in range(16) if heap.getpixel((x, y))[3]})
for name, ramp in RAMPS.items():
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            r, g, b, a = heap.getpixel((x, y))
            if a:
                k = lights.index(r + g + b) / (len(lights) - 1) * (len(ramp) - 1)
                im.putpixel((x, y), (*ramp[round(k)], 255))
    im.save(OUT / f"item/{name}.png", optimize=True)

# what fills a superconducting cable while it is cold
nitrogen = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        light = ((x * 5 + y * 3) % 7 == 0) + ((x + y * 5) % 11 == 0)
        nitrogen.putpixel((x, y), (150 + 40 * light, 216 + 16 * light, 250, 150 + 35 * light))
nitrogen.save(OUT / "block/superconducting_cable_nitrogen.png", optimize=True)
