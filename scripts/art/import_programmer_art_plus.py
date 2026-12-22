#!/usr/bin/env python3
"""Imports block and item textures from Programmer Art+ (Crackers0106, CC BY 4.0) for things Programmer Art doesn't cover.

Skipped: textures Programmer Art already has, textures Minecraft 1.21.1 doesn't use, the ones Classic recolours
(client/ClassicLook, tuned to vanilla's pixels), and copies or near copies of Mojang's own textures, which we don't publish.

Writes src/main/resources/assets/minecraft/textures/{block,item} and licenses/programmer-art-plus.
Usage: scripts/art/import_programmer_art_plus.py <pack.zip> <1.21.1 client.jar> <programmer_art.zip>
"""
import io
import re
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RESOURCES = ROOT / "src/main/resources"
PREFIX = "assets/minecraft/textures/"
MAX_SAME = 0.5  # at most this share of visible pixels may equal Mojang's texture

pack, vanilla, art = (zipfile.ZipFile(p) for p in sys.argv[1:4])


def textures(z):
    return {n for n in z.namelist() if re.fullmatch(PREFIX + r"(block|item)/[\w/]+\.png", n)}


def image(z, name):
    return Image.open(io.BytesIO(z.read(name))).convert("RGBA")


def same(a, b):
    if a.size != b.size:
        return 0
    seen = [(x, y) for x, y in zip(a.getdata(), b.getdata()) if x[3] or y[3]]
    return sum(x == y for x, y in seen) / max(1, len(seen))


look = (ROOT / "src/main/java/io/github/nishiki001/rttc/client/ClassicLook.java").read_text()
tuned = {PREFIX + "block/" + n + ".png" for n in re.findall(r'"([a-z_]+)"', look)}
mojang = [(z, n) for z in (vanilla, art) for n in textures(z)]
pixels = {}
for z, n in mojang:
    im = image(z, n)
    pixels.setdefault((im.size, im.tobytes()), n)

for kind in ("block", "item"):
    shutil.rmtree(RESOURCES / PREFIX / kind, ignore_errors=True)
kept, copies, odd = 0, [], []
for name in sorted((textures(pack) & textures(vanilla)) - textures(art) - tuned):
    im, original = image(pack, name), image(vanilla, name)
    if (im.size, im.tobytes()) in pixels or same(im, original) > MAX_SAME:
        copies.append(name.removeprefix(PREFIX))
        continue
    meta = name + ".mcmeta"
    if im.size != original.size and meta not in pack.namelist() and im.size[0] != im.size[1]:
        odd.append(name.removeprefix(PREFIX))  # would need an animation file it doesn't have
        continue
    out = RESOURCES / name
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(pack.read(name))
    if meta in pack.namelist():
        out.with_name(out.name + ".mcmeta").write_bytes(pack.read(meta))
    kept += 1
credits = RESOURCES / "licenses/programmer-art-plus"
credits.mkdir(parents=True, exist_ok=True)
(credits / "CREDITS.txt").write_bytes(pack.read("CREDITS.txt"))
print(f"kept {kept}; skipped as Mojang copies {len(copies)}: {copies}; skipped for size {odd}")
