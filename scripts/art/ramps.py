"""The colours of our metals, from dark to light, for the other scripts here."""
COPPER = [(64, 28, 16), (124, 60, 38), (168, 88, 60), (200, 112, 80), (228, 148, 112), (248, 192, 162)]
TIN = [(44, 58, 72), (84, 106, 124), (128, 154, 172), (170, 196, 210), (206, 226, 234), (242, 250, 252)]
IRON = [(53, 53, 53), (104, 104, 104), (150, 150, 150), (193, 193, 193), (216, 216, 216), (255, 255, 255)]
BRONZE = [(58, 34, 14), (110, 68, 26), (156, 104, 42), (194, 140, 64), (224, 180, 100), (246, 218, 152)]


def shade(ramp, level):
    """level from 0 (darkest) to 1 (lightest)."""
    at = max(0, min(1, level)) * (len(ramp) - 1)
    i = min(int(at), len(ramp) - 2)
    return tuple(round(a + (b - a) * (at - i)) for a, b in zip(ramp[i], ramp[i + 1]))
