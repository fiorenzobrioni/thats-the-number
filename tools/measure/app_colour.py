"""How far the app's colour stands from the family's six, for the mark's board (PLANNING.md §7.10).

For each ground of the board (19 Dec 2026): the two nearest of the family's colours with normal
sight, the nearest under protanopia, deuteranopia and tritanopia, the contrast of white on it and
its distance from the amber of the accent. Then the family's own colours among themselves, to say
how near two of them already stand. Every colour is a base tone, the middle of the three a
launcher mark's ground is made of. The distance is OKLab's, times 100, as in mark_colours.py:
about 2 is a difference just seen, and the larger the further apart.

Run: python tools/measure/app_colour.py
"""
from mark_colours import apart, contrast

AMBER = "#FDB528"
FAMILY = {
    "sky": "#2F7FE6", "green": "#27A35A", "laguna": "#079390",
    "coral": "#F0604A", "indigo": "#4750BC", "berry": "#AE3790",
}
GROUNDS = [
    # the board's name, its base tone
    ("viola (chosen)", "#853DC2"),
    ("petrol", "#0A6880"),
    ("garnet", "#B61537"),
    ("slate", "#445163"),
    ("the placeholder", "#007DB6"),
]
BLIND = ("protanopia", "deuteranopia", "tritanopia")


def main():
    for name, ground in GROUNDS:
        near = sorted((apart(ground, colour, "normal"), sister) for sister, colour in FAMILY.items())
        blind = min((apart(ground, colour, sight), sister, sight) for sister, colour in FAMILY.items() for sight in BLIND)
        print(f"{name}  {ground}")
        print(f"  the nearest two: {near[0][1]} {near[0][0]:.1f}, {near[1][1]} {near[1][0]:.1f}")
        print(f"  the nearest under a colour blindness: {blind[1]} {blind[0]:.1f} ({blind[2]})")
        print(f"  white on it: {contrast('#FFFFFF', ground):.1f}:1; from the amber: {apart(ground, AMBER, 'normal'):.1f}")
        print()
    print("The family among itself, the nearest pairs:")
    names = list(FAMILY)
    pairs = sorted(
        (apart(FAMILY[a], FAMILY[b], "normal"), a, b) for i, a in enumerate(names) for b in names[i + 1:]
    )
    for distance, a, b in pairs[:3]:
        print(f"  {a} and {b}: {distance:.1f}")


if __name__ == "__main__":
    main()
