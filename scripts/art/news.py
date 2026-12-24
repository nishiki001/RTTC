#!/usr/bin/env python3
"""Newsprint for the printing press, and the newspaper. No arguments."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures"
COLOURS = {"p": (232, 228, 214), "P": (244, 241, 230), "s": (206, 200, 182), "S": (168, 160, 140), "i": (98, 95, 90), "g": (176, 171, 158), "x": (84, 78, 66)}


def drawn(rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), (*COLOURS[c], 255))
    return im


# goes on at all four edges
drawn("""
pppppppppppppppp
piiipiipiiiipiip
piiipiipiiiipiip
pppppppppppppppp
pgggggpppggggggp
pppppppppppppppp
pgggpgpiiiiiiiip
pppppppiggigsgip
pggggppigiiggsip
pppppppiiiiiiiip
pgpgggpppppppppp
ppppppppggpggggp
pgggggpppppppppp
ppppppppgggggpgp
pggpggpppppppppp
pppppppppppppppp""").save(OUT / "block/newsprint.png", optimize=True)

drawn("""
................
................
..xxxxxxxxxxx...
.xPPPPPPPPPPPx..
.xPiiPiiiPiiPxx.
.xPiiPiiiPiiPxsx
.xPPPPPPPPPPPxsx
.xPgggPiiiiiPxsx
.xPPPPPigigiPxsx
.xPgggPiiiiiPxsx
.xPPPPPPPPPPPxsx
.xPggPgggPggPxsx
.xPPPPPPPPPPPxsx
.xSSSSSSSSSSSxx.
..xxxxxxxxxxx...
................""").save(OUT / "item/newspaper.png", optimize=True)
