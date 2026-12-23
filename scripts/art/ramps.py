"""The colours of our metals, from dark to light, for the other scripts here."""
COPPER = [(64, 28, 16), (124, 60, 38), (168, 88, 60), (200, 112, 80), (228, 148, 112), (248, 192, 162)]
TIN = [(44, 58, 72), (84, 106, 124), (128, 154, 172), (170, 196, 210), (206, 226, 234), (242, 250, 252)]
IRON = [(53, 53, 53), (104, 104, 104), (150, 150, 150), (193, 193, 193), (216, 216, 216), (255, 255, 255)]
BRONZE = [(58, 34, 14), (110, 68, 26), (156, 104, 42), (194, 140, 64), (224, 180, 100), (246, 218, 152)]
STEEL = [(26, 30, 38), (54, 61, 72), (86, 96, 110), (120, 132, 147), (154, 167, 181), (202, 213, 224)]
TITANIUM = [(48, 44, 62), (88, 82, 108), (132, 126, 156), (174, 168, 196), (210, 206, 228), (240, 238, 252)]
NIOBIUM = [(24, 26, 54), (52, 58, 106), (88, 100, 154), (130, 146, 196), (174, 192, 228), (226, 236, 252)]
GOLD = [(84, 48, 8), (150, 96, 16), (206, 150, 28), (240, 200, 48), (252, 232, 104), (255, 250, 190)]
URANIUM = [(18, 34, 14), (38, 72, 26), (64, 114, 42), (98, 160, 62), (146, 206, 96), (208, 244, 164)]
COBALT = [(14, 24, 74), (26, 48, 126), (44, 80, 176), (78, 122, 214), (130, 168, 238), (200, 220, 252)]
NEODYMIUM = [(52, 26, 58), (92, 52, 100), (134, 86, 142), (176, 128, 180), (212, 172, 212), (242, 220, 240)]
SODIUM = [(92, 78, 30), (206, 180, 84), (252, 240, 176)]
LITHIUM = [(78, 40, 74), (184, 112, 170), (248, 212, 238)]
IRON_ORE = [(74, 54, 42), (126, 98, 80), (172, 140, 116), (212, 180, 154), (234, 210, 190), (250, 238, 228)]

# bronze blocks: redder and duller than the ingot, or they would look like planks
BRONZE_BLOCK = [(44, 24, 14), (92, 52, 28), (132, 78, 42), (166, 102, 56), (198, 134, 82), (232, 178, 124)]


def shade(ramp, level):
    """level from 0 (darkest) to 1 (lightest)."""
    at = max(0, min(1, level)) * (len(ramp) - 1)
    i = min(int(at), len(ramp) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(ramp[i], ramp[i + 1]))


def tinted(im, ramp, dark, light):
    """An opaque texture in other colours: its darkest pixel becomes level dark, its lightest one level light."""
    im = im.convert("RGBA")
    grey = {(x, y): sum(im.getpixel((x, y))[:3]) for x in range(im.width) for y in range(im.height)}
    low, high = min(grey.values()), max(grey.values())
    for at, value in grey.items():
        im.putpixel(at, (*shade(ramp, dark + (light - dark) * (value - low) / max(1, high - low)), 255))
    return im
