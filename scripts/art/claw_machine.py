"""The item sprite of the Claw Machine."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/rttc/textures/item"
COLOURS = {"p": (138, 50, 178), "P": (98, 32, 130), "g": (246, 206, 60), "G": (190, 140, 30), "b": (190, 226, 240), "i": (216, 216, 216), "I": (130, 130, 130), "r": (216, 40, 36), "c": (72, 196, 220),
           "o": (240, 140, 40), "k": (26, 26, 30), "l": (255, 244, 170)}
MACHINE = """
..pppppppppppp..
..plpplpplpplP..
..gbbbbIbbbbbG..
..gbbbbIbbbbbG..
..gbbbiiibbbbG..
..gbbibbbibbbG..
..gbbibbbibbbG..
..gbbbcbbbbbbG..
..gbrbccborbbG..
..grrrccoorrbG..
..ggggggggggGG..
..pppppppprprP..
..pkkkppggggGP..
..pkkkpppppppP..
..pkkkpppppppP..
..PPPPPPPPPPPP..""".strip("\n").split("\n")
im = Image.new("RGBA", (16, 16))
for y, row in enumerate(MACHINE):
    for x, c in enumerate(row):
        if c != ".":
            im.putpixel((x, y), (*COLOURS[c], 255))
im.save(OUT / "claw_machine.png", optimize=True)
