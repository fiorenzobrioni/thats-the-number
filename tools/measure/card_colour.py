"""Which of the family's seven card colours stands nearest the pavone (PLANNING.md §8, Phase 3).

The home-screen card wears the family's card (the twin's ADR 0004): its grounds are light, dark, as
the phone, or one of seven dark colours, hex for hex the family's, each under white ink. The card's
default colour is this app's to propose: the one nearest the app's own colour, the pavone, so the
card on a home screen reads as this app's beside the twin's (whose default is clay). For each of
the seven: its distance from the pavone's base tone and from its deep tone (the mark's ground, a
dark card's own depth), the contrast of white on it, and how the mark of a game found stands on it
(the ink blue's light tone, the twin's `CardPalette.found`, which a dark card draws): its distance
and its contrast, 3:1 being what a mark that is not text needs. The distance is OKLab's, times 100,
as in `mark_colours.py`: about 2 is a difference just seen.

Run: python tools/measure/card_colour.py
"""
from mark_colours import apart, contrast

PAVONE = "#0A6880"  # §7.10, the mark's base tone
PAVONE_DEEP = "#004558"  # §7.10, the mark's ground
FOUND = "#9DB0EA"  # the ink blue's light tone, a game found on a dark card (the twin's)
CARD_COLOURS = {  # the twin's ADR 0004, decision 1: the family's seven, hex for hex
    "blue": "#0F3B6B", "azure": "#0F5580", "green": "#17572E", "teal": "#0F5B5B",
    "plum": "#4A2C63", "clay": "#7A3320", "ochre": "#5C4A0E",
}


def near(a, b):
    return apart(a, b, "normal")


def main():
    print("colour   hex      from the pavone  from its deep tone  white on it  found: apart, on it")
    for name, hex_ in sorted(CARD_COLOURS.items(), key=lambda kv: near(PAVONE, kv[1])):
        print(f"{name:8} {hex_}  {near(PAVONE, hex_):15.1f}  {near(PAVONE_DEEP, hex_):18.1f}"
              f"  {contrast('#FFFFFF', hex_):9.1f}:1  {near(FOUND, hex_):13.1f}  {contrast(FOUND, hex_):5.2f}:1")


if __name__ == "__main__":
    main()
