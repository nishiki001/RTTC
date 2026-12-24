#!/usr/bin/env python3
"""The road car in the hand. Usage: scripts/art/car.py"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"k": (20, 20, 24), "g": (74, 76, 84), "r": (190, 44, 34), "R": (232, 96, 76), "d": (120, 22, 18), "w": (226, 228, 234), "s": (134, 96, 58), "y": (250, 214, 90), "i": (168, 172, 182)}
ROWS = """
.....www........
....w..w.s......
....w...ws......
...w....ss......
RRRRRRddssRRRRR.
rrrrrrrrrrrrrrrr
yrrrrrrrrrrrrrrd
rrkkkrrrrrkkkrrd
ikgggkiiikgggkii
.kgwgk...kgwgk..
.kgggk...kgggk..
..kkk.....kkk...""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(ROWS, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "road_car.png", optimize=True)

AIRSHIP = """
.....RRRRRR.....
...RRwwwwwwRR...
dRRRrrrrrrrrRRR.
ddRwwwwwwwwwwwRR
dddrrrrrrrrrrrrr
ddrwwwwwwwwwwwrr
d.ddrrrrrrrrrd..
....ddddddddd...
....i.......i...
....i.......i...
...kssssssssss..
.i.gsyssyssyss..
.igksssssssss...
.i..iiiiiiii....""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(AIRSHIP, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "airship.png", optimize=True)

BULLDOZER = """
......yyyyy.....
......i...i.....
......i.s.i.....
k.....i.ssi.....
g.yyyyyyyyy.....
gkYYYYYYYYYY....
ggyyyyyyyyyyy...
g.yyyyyyyyyyy...
gkkkkkkkkkkkkk..
gkgwgkgwgkgwgk..
gkgggkgggkgggk..
g.kkkkkkkkkkk...""".strip("\n").split("\n")
YELLOW = {**COLOURS, "y": (222, 172, 34), "Y": (250, 214, 90), "g": (120, 124, 134)}
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BULLDOZER, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*YELLOW[c], 255))
im.save(OUT / "bulldozer.png", optimize=True)

MOWER = """
...........kk...
......k....ss...
.......k...ss...
.......k...ss...
.nnnnn.k.ssss...
nNNNNNNksssskiii
ynnnnnnn.gg.kkkk
innnnnnnggggkkkk
.kkknnnngkkkkkkk
kgggkNNNkgggkkkk
kgwgknnnkgwgk...
kgggkiiikgggk...
.kkk.....kkk....""".strip("\n").split("\n")
GREEN = {**COLOURS, "n": (58, 108, 34), "N": (92, 152, 58)}
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(MOWER, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*GREEN[c], 255))
im.save(OUT / "mower.png", optimize=True)

FORKLIFT = """
..k.kkkkkkkk....
..k.k......k....
..k.k......k....
..k.k..sk..k....
..k.k..sk..k....
g.k.k..sk..k....
g.k.k.ssk.yyyy..
g.kk.kssyyyyyyy.
g.k.yyyyyyyyyyy.
g.kYYYYYYYYyyyy.
ggkkkkyyyykkkyy.
ggkgggkyykgggk..
...kgk....kgk...""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(FORKLIFT, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*YELLOW[c], 255))
im.save(OUT / "forklift.png", optimize=True)

BUMPER_CAR = """
............y...
............i...
............i...
............i...
.......k....i...
......k..ss.i...
.....kk..ssRi...
.RRRRRR.sssRRR..
RrrrrrrrrrrrrrR.
rwwrrrrrrrrrwwr.
rwwrrrrrrrrrwwr.
kkkkkkkkkkkkkkk.
gkkkkkkkkkkkkkg.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BUMPER_CAR, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "bumper_car.png", optimize=True)

TRAILER = """
................
................
....bbbb........
....bBBb.bbbbb..
....bBBb.bBBBb..
.r..bbbb.bbbbbr.
.rrrrrrrrrrrrrr.
.rRRRRRRRRRRRRr.
.rRRRRRRRRRRRRr.
irrrrrrrrrrrrrr.
iiiiii.kkk......
..i...kgggk.....
......kgwgk.....
......kgggk.....
.......kkk......
................""".strip("\n").split("\n")
LOADED = {**COLOURS, "b": (104, 78, 47), "B": (159, 132, 77), "r": (122, 24, 24), "R": (170, 42, 38)}
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(TRAILER):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*LOADED[c], 255))
im.save(OUT / "trailer.png", optimize=True)

HOVERCRAFT = """
...........iiii.
..........iwwwwi
..w.......iwggwi
.w...ss...iwggwi
.w...ss...iwwwwi
.w...sss..kiiii.
RRRRRRRRRRRkkRRR
yrrrrrrrrrrrrrrr
ddddddddddddddrr
kkkkkkkkkkkkkkkk
kgkkgkkgkkgkkgkk
.kkkkkkkkkkkkkk.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(HOVERCRAFT, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "hovercraft.png", optimize=True)

BIPLANE = """
..RRRRRRRRRR....
...s..k..s......
...s.kkk.s....R.
...s..w..s...RR.
.kRRRkkkksRRRRw.
kirrrrrrrrrrrrw.
kirrrrrrrrrdd...
.kdddddddd......
..RRRRRRRRRR....
...kk......i....
..kggk..........
...kk...........""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BIPLANE, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "biplane.png", optimize=True)

EXCAVATOR = """
.......www......
.k.k...wgw......
kiiik..www......
iggigk.kkk...k..
kigigiyyyyyyyyk.
igiggiYYYYyyyykk
kigigiyyyyyyyykk
iggigk..iiyyyykk
kiiik...iiyyyy..
.k.k...iiiiiii..
......kkkkkkkkk.
.....kgigigigigk
......kkkkkkkkk.""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(EXCAVATOR, 2):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*YELLOW[c], 255))
im.save(OUT / "excavator.png", optimize=True)

WALKER = """
...yyyyyyyyyy...
...i........i...
...i........i...
...i..kkkk..i...
.y.yyyyyyyyyy.y.
yyyyYYYYYYYYyyyy
yy.ywyiiiiywy.yy
gg.yyyiiiiyyy.gg
ii..iikkkkii..ii
ii..yy....yy..ii
....yy....yy....
....ii....ii....
....gg....gg....
...yyyy..yyyy...
...kkkk..kkkk...""".strip("\n").split("\n")
ORANGE = {**COLOURS, "y": (206, 96, 30), "Y": (240, 146, 66)}
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(WALKER, 1):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*ORANGE[c], 255))
im.save(OUT / "walker.png", optimize=True)

BICYCLE = """
...........ii...
..sss.....i.....
...r......rr....
...rrrrrrrrr....
...rr....r.r....
.kkkr...r.kkkk..
k..krr.r.k.r..k.
k.i.kri..k..r.k.
k..rrrgg.k..i.k.
k...k.g..k....k.
.kkk......kkkk..""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(BICYCLE, 3):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "bicycle.png", optimize=True)
