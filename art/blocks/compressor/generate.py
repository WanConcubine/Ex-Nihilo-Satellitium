#!/usr/bin/env python3
"""Compressor block textures: recolor the electric machine side + draw a press top.

Writes straight into ``src/main/resources/assets/exnihilosatellitium/textures/block``.
The electric / fuel side frames are sampled from the existing machine textures
(our own files) so the compressor reads as part of the same machine family; the
colored band tells the tier apart. The top is a simple plate + piston face drawn
from scratch.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "src/main/resources/assets/exnihilosatellitium/textures/block"

# The band on machine_frame_side_electric is this red; swap it per tier.
BAND = (176, 58, 46)
BANDS = {
    "electric": (60, 170, 95),
    "fuel": (200, 110, 40),
    "solar": (230, 190, 60),
}


def recolor_band(source: Path, target: Path, color: tuple[int, int, int]) -> None:
    image = Image.open(source).convert("RGBA")
    pixels = image.load()
    for y in range(image.height):
        for x in range(image.width):
            r, g, b, a = pixels[x, y]
            if a and (r, g, b) == BAND:
                pixels[x, y] = (*color, a)
    image.save(target)


def top_texture() -> Image.Image:
    size = 32
    image = Image.new("RGBA", (size, size), (126, 134, 141, 255))
    pixels = image.load()
    # outer bevel
    for x in range(size):
        for y in (0, size - 1):
            pixels[x, y] = (55, 61, 66, 255) if y else (203, 210, 215, 255)
    for y in range(size):
        for x in (0, size - 1):
            pixels[x, y] = (55, 61, 66, 255) if x else (203, 210, 215, 255)
    # recessed plate
    for y in range(6, 26):
        for x in range(6, 26):
            pixels[x, y] = (150, 159, 166, 255)
    for y in range(8, 24):
        for x in range(8, 24):
            pixels[x, y] = (118, 126, 133, 255)
    # piston face: dark ring with a light center
    for y in range(10, 22):
        for x in range(10, 22):
            edge = x in (10, 21) or y in (10, 21)
            pixels[x, y] = (62, 68, 74, 255) if edge else (88, 96, 103, 255)
    for y in range(13, 19):
        for x in range(13, 19):
            pixels[x, y] = (203, 210, 215, 255)
    for y in range(14, 18):
        for x in range(14, 18):
            pixels[x, y] = (230, 236, 240, 255)
    return image


def main() -> None:
    source = TEX / "machine_frame_side_electric.png"
    for tier, color in BANDS.items():
        recolor_band(source, TEX / f"machine_frame_side_compressor_{tier}.png", color)
    top_texture().save(TEX / "machine_compressor_top.png")
    print("compressor textures generated")


if __name__ == "__main__":
    main()
