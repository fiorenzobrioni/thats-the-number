"""How far apart the marks' colours stay, for the feedback's board (PLANNING.md §7.2).

For each proposal of the board (Phase 1, step 2): the contrast of the ink on the right place's
ground, of its rim against the dark grounds, and the distance between the right place and
elsewhere, and between the right place and an absent tile, as they are seen with normal sight,
under protanopia, deuteranopia and tritanopia (Machado, Oliveira and Fernandes, 2009, severity 1)
and in grey. The distance is OKLab's, times 100: about 2 is a difference just seen, and the
larger the further apart.

The grounds are the generated dresses' (`core/designsystem/.../theme/Scheme.kt`): an absent tile
stands on `surfaceContainerHighest`, the page is `surface`.

Run: python tools/measure/mark_colours.py
"""
import math

AMBER, AMBER_INK = "#FDB528", "#2B1B00"
PROPOSALS = [
    # name, right place, its rim on a dark page
    ("A ink", "#233A7A", "#9DB0EA"),
    ("B petrol", "#0B4F63", "#8CC9D9"),
    ("C violet", "#55308C", "#C3B1F2"),
]
ABSENT = {
    "Vivid light": "#DBE3EE", "Paper light": "#E5E2DD",
    "Vivid dark": "#2E353D", "Paper dark": "#373430",
}
DARK_GROUNDS = {
    "Vivid page": "#0D141B", "Vivid typed": "#242B32", "Vivid absent": "#2E353D",
    "Paper page": "#16130E", "Paper typed": "#2C2A26", "Paper absent": "#373430",
}
SIGHTS = {
    "normal": [[1, 0, 0], [0, 1, 0], [0, 0, 1]],
    "protanopia": [[0.152286, 1.052583, -0.204868], [0.114503, 0.786281, 0.099216], [-0.003882, -0.048116, 1.051998]],
    "deuteranopia": [[0.367322, 0.860646, -0.227968], [0.280085, 0.672501, 0.047413], [-0.011820, 0.042940, 0.968881]],
    "tritanopia": [[1.255528, -0.076749, -0.178779], [-0.078411, 0.930809, 0.147602], [0.004733, 0.691367, 0.303900]],
    "grey": [[0.2126, 0.7152, 0.0722]] * 3,
}


def linear(hexa):
    """A colour's three channels, linear."""
    channels = [int(hexa.lstrip("#")[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    return [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels]


def luminance(hexa):
    r, g, b = linear(hexa)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a, b):
    """WCAG's contrast ratio."""
    light, dark = sorted([luminance(a), luminance(b)], reverse=True)
    return (light + 0.05) / (dark + 0.05)


def seen(hexa, sight):
    """The colour as [sight] sees it, linear and kept inside the screen's range."""
    rgb = linear(hexa)
    return [min(1.0, max(0.0, sum(SIGHTS[sight][i][j] * rgb[j] for j in range(3)))) for i in range(3)]


def oklab(rgb):
    r, g, b = rgb
    l = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b) ** (1 / 3)
    m = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b) ** (1 / 3)
    s = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b) ** (1 / 3)
    return (
        0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
        1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
        0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s,
    )


def apart(a, b, sight):
    return 100 * math.dist(oklab(seen(a, sight)), oklab(seen(b, sight)))


def main():
    print(f"The dark ink on the amber: {contrast(AMBER_INK, AMBER):.1f}:1\n")
    for name, right, rim in PROPOSALS:
        print(f"{name}  {right}")
        print(f"  white on it: {contrast('#FFFFFF', right):.1f}:1")
        worst = min(DARK_GROUNDS, key=lambda g: contrast(rim, DARK_GROUNDS[g]))
        print(f"  its rim {rim} on the dark grounds: {contrast(rim, DARK_GROUNDS[worst]):.1f}:1 at the least ({worst})")
        print(f"  {'':22}" + "".join(f"{s:>14}" for s in SIGHTS))
        print(f"  {'from the amber':22}" + "".join(f"{apart(right, AMBER, s):14.1f}" for s in SIGHTS))
        for ground, colour in ABSENT.items():
            label = "absent, " + ground
            print(f"  {label:22}" + "".join(f"{apart(right, colour, s):14.1f}" for s in SIGHTS))
        print()


if __name__ == "__main__":
    main()
