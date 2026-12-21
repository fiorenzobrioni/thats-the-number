"""Slide's tiles, their tones (PLANNING.md §7.2; Open 72), drawn on Phase 4's board (step 3).

The ink blue is Target's tile, `#233A7A`. A Slide tile takes its tone by the power of two it is: from
2 to 128 the ink blue's own, the lightest at 2 and the ink blue itself at 128; 256, 512 and 1024
three deeper blues, toward the night; 2048 and beyond the amber. Each tone is the ink blue moved
along OKLab's lightness, its hue kept and its chroma growing with its depth.

Printed for each: its numeral's contrast on it (4.5:1 at the least), its contrast from the board's
cells under it, light and dark, how far it stands from the tone before it (OKLab's distance, times
100: about 2 is a difference just seen) with normal sight and in grey, and its edge.

Run: python tools/measure/slide_tones.py
"""
import math

from accent import hexed
from mark_colours import apart, contrast, linear, oklab

INK_BLUE = "#233A7A"
AMBER, AMBER_INK = "#FDB528", "#2B1B00"
WHITE = "#FFFFFF"
RIM = "#9DB0EA"
# What a tile stands on: the board's cells, sunk in the quiet ground. Light: the dress's
# surfaceContainerHighest, a black of 9% over it; dark: its surfaceContainerLowest.
CELLS_LIGHT = {"Paper": "#D0CEC9", "Vivid": "#C7CFD9"}
CELLS_DARK = {"Paper": "#110E07", "Vivid": "#060F17"}
# The tiles, their lightness and their chroma as a share of the ink blue's: 128 is the ink blue.
STEPS = [
    (2, 0.925, 0.30), (4, 0.872, 0.48), (8, 0.815, 0.68), (16, 0.752, 0.88), (32, 0.560, 1.12),
    (64, 0.462, 1.10), (128, None, 1.0), (256, 0.303, 0.86), (512, 0.250, 0.70), (1024, 0.195, 0.52),
]
LIP = 0.72


def tones():
    lightness, a, b = oklab(linear(INK_BLUE))
    for value, level, share in STEPS:
        yield value, INK_BLUE if level is None else hexed((level, a * share, b * share))


def edge(tone):
    """A tile's edge: its tone a step deeper."""
    lightness, a, b = oklab(linear(tone))
    return hexed((lightness * LIP if lightness < 0.5 else lightness - 0.11, a, b))


def main():
    before = None
    print("tile  tone     edge     numeral          light cells  dark cells  rim on it  from the tone before (grey)")
    for value, tone in list(tones()) + [(2048, AMBER)]:
        ink = AMBER_INK if value >= 2048 else INK_BLUE if value <= 16 else WHITE
        light = min(contrast(tone, c) for c in CELLS_LIGHT.values())
        dark = min(contrast(tone, c) for c in CELLS_DARK.values())
        step = "" if before is None else f"{apart(tone, before, 'normal'):5.1f} ({apart(tone, before, 'grey'):.1f})"
        print(f"{value:4}  {tone}  {edge(tone)}  {ink} {contrast(ink, tone):4.1f}:1  {light:8.2f}:1  {dark:7.2f}:1"
              f"  {contrast(RIM, tone):6.2f}:1  {step}")
        before = tone
    print(f"\nThe rim {RIM} on the dark cells: {min(contrast(RIM, c) for c in CELLS_DARK.values()):.2f}:1 at the least")
    for name, cells in ("light", CELLS_LIGHT), ("dark", CELLS_DARK):
        print(f"The tile of 2 from the {name} cells: "
              + ", ".join(f"{dress} {apart(next(tones())[1], c, 'normal'):.1f}" for dress, c in cells.items()))


if __name__ == "__main__":
    main()
