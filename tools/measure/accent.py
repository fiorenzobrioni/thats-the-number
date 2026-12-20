"""The pavone's tones inside the app (PLANNING.md §7.10, §7.13; the owner, §15, 20 Dec 2026).

The mark's ground is the pavone, a peacock blue, `#0A6880`, lit from `#40859B` to `#004558`. A page wears it in
three tones, each measured against every ground of the two generated dresses
(`core/designsystem/.../theme/Scheme.kt`) with WCAG's contrast:

- on a light page, one tone for a button's ground under white words and for a line's ink;
- on a dark page, a button's ground under white words, standing 3:1 from the card it lies on;
- on a dark page, a line's ink.

The candidates are the pavone moved along OKLab's lightness, its hue kept. The chosen three are
printed last, with their distance from the amber and from the right place's ink blue (OKLab's,
times 100, as mark_colours.py: about 2 is a difference just seen).

Run: python tools/measure/accent.py
"""
import math

from mark_colours import apart, contrast, linear, oklab

PAVONE = "#0A6880"
# A line's ink on a dark page keeps the hue at this chroma, the most the lit tones hold inside the screen's range.
LIT = 0.10
WHITE = "#FFFFFF"
LIGHT = {
    "Paper surface": "#FCF9F3", "Paper container": "#F1EDE8", "Paper high": "#EBE8E2",
    "Paper highest": "#E5E2DD", "Paper low": "#F7F3EE", "Vivid surface": "#F6FAFF",
    "Vivid container": "#E6EFF9", "Vivid high": "#E1E9F3", "Vivid highest": "#DBE3EE",
    "Vivid low": "#ECF4FF", "lowest": "#FFFFFF",
}
DARK = {
    "Paper surface": "#16130E", "Paper container": "#221F1B", "Paper high": "#2C2A26",
    "Paper highest": "#373430", "Paper low": "#1E1B17", "Vivid surface": "#0D141B",
    "Vivid container": "#192028", "Vivid high": "#242B32", "Vivid highest": "#2E353D",
    "Vivid low": "#151C23",
}
# A button lies on a card, the dress's surfaceContainer.
DARK_CARDS = {"Paper container": "#221F1B", "Vivid container": "#192028"}
CHOSEN = {"light: button and ink": "#026279", "dark: button": "#1F748C", "dark: ink": "#59B9D8"}


def hexed(lab):
    """OKLab back to sRGB, kept inside the screen's range."""
    big_l, a, b = lab
    l_ = (big_l + 0.3963377774 * a + 0.2158037573 * b) ** 3
    m_ = (big_l - 0.1055613458 * a - 0.0638541728 * b) ** 3
    s_ = (big_l - 0.0894841775 * a - 1.2914855480 * b) ** 3
    rgb = (4.0767416621 * l_ - 3.3077115913 * m_ + 0.2309699292 * s_,
           -1.2684380046 * l_ + 2.6097574011 * m_ - 0.3413193965 * s_,
           -0.0041960863 * l_ - 0.7034186147 * m_ + 1.7076147010 * s_)

    def encode(c):
        c = min(1.0, max(0.0, c))
        return round(255 * (12.92 * c if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055))

    return "#%02X%02X%02X" % tuple(encode(c) for c in rgb)


def least(colour, grounds):
    return min(contrast(colour, g) for g in grounds.values())


def main():
    lightness, a, b = oklab(linear(PAVONE))
    chroma, hue = math.hypot(a, b), math.atan2(b, a)
    print(f"The pavone {PAVONE}: white on it {contrast(WHITE, PAVONE):.1f}:1, "
          f"as an ink on the light grounds {least(PAVONE, LIGHT):.2f}:1 at the least")
    print("\nDeeper, for a light page (a button's ground and a line's ink):")
    for step in (0, -0.02, -0.04, -0.06):
        tone = hexed((lightness + step, chroma * (1 + step) * math.cos(hue), chroma * (1 + step) * math.sin(hue)))
        print(f"  {step:+.2f} {tone}: white {contrast(WHITE, tone):.1f}:1, ink {least(tone, LIGHT):.2f}:1")
    print("\nLighter, a button on a dark page (white on it, and from its card):")
    for step in (0, 0.02, 0.04, 0.06, 0.08):
        tone = hexed((lightness + step, a, b))
        print(f"  {step:+.2f} {tone}: white {contrast(WHITE, tone):.2f}:1, from the card {least(tone, DARK_CARDS):.2f}:1")
    print("\nLit, a line's ink on a dark page:")
    for level in (0.70, 0.72, 0.74, 0.76):
        tone = hexed((level, LIT * math.cos(hue), LIT * math.sin(hue)))
        print(f"  L {level:.2f} {tone}: {least(tone, DARK):.2f}:1 on every dark ground")
    print("\nChosen:")
    for name, tone in CHOSEN.items():
        print(f"  {name} {tone}: white {contrast(WHITE, tone):.2f}:1, on light {least(tone, LIGHT):.2f}:1, "
              f"on dark {least(tone, DARK):.2f}:1, from the dark cards {least(tone, DARK_CARDS):.2f}:1; "
              f"from the amber {apart(tone, '#FDB528', 'normal'):.1f}, "
              f"from the ink blue {apart(tone, '#233A7A', 'normal'):.1f} "
              f"({apart(tone, '#233A7A', 'protanopia'):.1f} under protanopia)")


if __name__ == "__main__":
    main()
