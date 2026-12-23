"""Writes samples as an .ogg among the mod's sounds. Needs ffmpeg."""
import struct
import subprocess
from pathlib import Path

RATE = 44100
OUT = Path(__file__).resolve().parents[2] / "src/main/resources/assets/rttc/sounds"


def save(name, samples, rate=RATE):
    top = max(map(abs, samples)) / 0.9
    (OUT / name).parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "s16le", "-ar", str(rate), "-ac", "1", "-i", "-", "-map_metadata", "-1", "-fflags", "+bitexact",
                    "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "3", str(OUT / f"{name}.ogg")],
                   input=b"".join(struct.pack("<h", int(32767 * s / top)) for s in samples), check=True)
