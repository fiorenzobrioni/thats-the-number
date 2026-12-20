#!/usr/bin/env python3
"""Draws That's The Number's launcher mark: the adaptive icon's three layers in
app/src/main/res/drawable.

    python tools/draw_launcher_icon.py

The mark is THE PRODUCT (the owner's choice on a board of four, 19 Dec 2026; PLANNING.md §7.10 and
§15, «The mark and the app's colour»): two white tiles, 2 and 3, and on them the tile they make,
6, amber and still turned by 10 degrees, as if it had just been set down. It is Factors in its
smallest case: a number is the primes that compose it, and the last tile to land is the number.

The series' rules, the same in every app of the family:
- the badge's ground is the app's own colour, here the pavone, from its light tone at the upper left
  to its deep tone at the lower right; the symbol is white with one amber accent;
- every shape is lit from the upper left: a linear ramp from its light tone at the upper left of
  its box to a darker one at the lower right, over the box's larger side; no shadow (the store and
  the launchers add their own); the two white tiles are lit as one shape, over the whole symbol's
  box;
- the symbol stays inside the keyline, a circle of KEYLINE around the centre: 56 dp of the 72
  that show, so a round mask leaves 8 dp of air all round and no mask of any launcher reaches it.

The tiles are the game's: a corner 22% of the side, a symbol half the side high. The three stand so
that the circle through the base's lower corners and the top tile's upper corners is the badge's
own, which leaves their weight 0.4 units above the centre.

The digits are cut out of their tiles (the ground shows through them, in the themed icon too):
their outlines are Google Sans Bold's, the family's face (SIL Open Font License 1.1, licenses/),
with its overlapping contours merged, written below in font units centred on their bounds, so the
script needs only Python's standard library.

Re-running this script IS the drawing: ic_launcher_background.xml, ic_launcher_foreground.xml and
ic_launcher_monochrome.xml are its output and are not edited by hand.
"""

import math
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res/drawable"

CENTRE = 54.0
KEYLINE = 28.0  # the symbol's reach from the centre: measured 27.9

# The family's palette, the tones this mark uses: (light, base, deep). PAVONE is the app's colour, a
# peacock blue: the owner's, on a second board (20 Dec 2026), where the first, a viola, stood too near
# the berry beside it (PLANNING.md §7.10; tools/measure/app_colour.py). Its light and deep tones are
# the base's, moved along OKLab's lightness as the family's are.
PAVONE = ("40859B", "0A6880", "004558")
SUN = ("FFD36A", "FDB528", "F28C17")
WHITE = ("FFFFFF", "F4F7FB", "E3EAF4")

# The drawing, on the 108 grid: two tiles side by side and a third on them.
TILE = 20.5
GAP = 3.4
CORNER = TILE * 0.22  # the game's tile: its corner 22% of its side, as GameTile's
SYMBOL = TILE * 0.5  # a digit's height on its tile
TURN = 10.0  # the last tile's turn, in degrees: just set down
BASE = ("2", "3")  # the white tiles, left to right
LAST = "6"  # the amber one, their product
CAP = 716  # Google Sans' capital height, which is its digits', in its units

# Google Sans Bold's outlines, overlaps merged, in font units, centred on their bounds, y down.
GLYPHS = {
    "2": (
        "M-224 366L-224 247Q-222 245 -206 228.5Q-190 212 -165.5 186Q-141 160 -112.5 130Q-84 100 -56.5 "
        "71.5Q-29 43 -7 20Q15 -3 25 -14Q60 -51 74 -82.5Q88 -114 88 -148Q88 -170 77 -192Q66 -214 44.5 "
        "-228.5Q23 -243 -7 -243Q-37 -243 -58 -231Q-79 -219 -92 -200Q-105 -181 -112 -159L-230 "
        "-208Q-222 -235 -204 -263Q-186 -291 -158 -314.5Q-130 -338 -91.5 -352Q-53 -366 -5 -366Q65 -366 "
        "115.5 -336Q166 -306 193.5 -258Q221 -210 221 -154Q221 -112 206.5 -71.5Q192 -31 167.5 5Q143 41 "
        "113 73Q99 89 80.5 108Q62 127 43 147.5Q24 168 6 187Q-12 206 -26.5 221.5Q-41 237 -50 245L-47 "
        "251L230 251L230 366Z"
    ),
    "3": (
        "M2.5 374Q-52.5 374 -102 354Q-151.5 334 -188 294Q-224.5 254 -242.5 194L-118.5 145Q-106.5 194 "
        "-75 220.5Q-43.5 247 2.5 247Q30.5 247 54.5 235Q78.5 223 93.5 201.5Q108.5 180 108.5 150Q108.5 "
        "119 93 96.5Q77.5 74 50 61.5Q22.5 49 -15.5 49L-74.5 49L-74.5 -70L-20.5 -70Q7.5 -70 31 "
        "-81.5Q54.5 -93 69.5 -115Q84.5 -137 84.5 -166Q84.5 -191 73.5 -211Q62.5 -231 42.5 -242.5Q22.5 "
        "-254 -4.5 -254Q-34.5 -254 -54.5 -240.5Q-74.5 -227 -87 -207Q-99.5 -187 -105.5 -167L-224.5 "
        "-216Q-212.5 -250 -184.5 -286.5Q-156.5 -323 -111.5 -348.5Q-66.5 -374 -3.5 -374Q62.5 -374 112 "
        "-347.5Q161.5 -321 189.5 -277Q217.5 -233 217.5 -181Q217.5 -141 204.5 -108.5Q191.5 -76 172 "
        "-53.5Q152.5 -31 130.5 -20L130.5 -12Q162.5 0 187.5 25Q212.5 50 227.5 84.5Q242.5 119 242.5 "
        "162Q242.5 221 212.5 269.5Q182.5 318 128.5 346Q74.5 374 2.5 374Z"
    ),
    "6": (
        "M2.5 377Q-54.5 377 -101 356.5Q-147.5 336 -179.5 302Q-210.5 270 -227 224.5Q-243.5 179 -243.5 "
        "133Q-243.5 64 -214.5 4Q-185.5 -56 -146.5 -118Q-127.5 -148 -107.5 -181Q-87.5 -214 -66 "
        "-247.5Q-44.5 -281 -23.5 -314Q-2.5 -347 18.5 -377L120.5 -307Q105.5 -283 87.5 -254.5Q69.5 -226 "
        "50 -196Q30.5 -166 12.5 -138Q-5.5 -110 -20.5 -87L-14.5 -81Q-3.5 -86 9.5 -88.5Q22.5 -91 37.5 "
        "-91Q89.5 -91 136.5 -61Q183.5 -31 213.5 20.5Q243.5 72 243.5 138Q243.5 189 224 233Q204.5 277 "
        "170.5 309Q136.5 341 93 359Q49.5 377 2.5 377ZM-0.5 257Q30.5 257 56.5 241.5Q82.5 226 99 "
        "199Q115.5 172 115.5 139Q115.5 105 99 77.5Q82.5 50 56 34Q29.5 18 -0.5 18Q-29.5 18 -56 "
        "34Q-82.5 50 -99 77.5Q-115.5 105 -115.5 139Q-115.5 172 -99 199Q-82.5 226 -56.5 241.5Q-30.5 "
        "257 -0.5 257Z"
    ),
}

HEADER = """<?xml version="1.0" encoding="utf-8"?>
<!-- Written by tools/draw_launcher_icon.py: change the script and run it, never this file.
     {what} -->
"""


def f(v):
    return f"{v:.2f}"


def places():
    """The tiles' middles: the two of the base, then the one on them. The foot of the base is as
    far under the centre as the circle through the base's lower corners and the top tile's upper
    corners asks, for that circle to be the badge's own."""
    step = (TILE + GAP) / 2
    half_base, half_top, height = TILE + GAP / 2, TILE / 2, 2 * TILE + GAP
    foot = CENTRE + (half_top**2 + height**2 - half_base**2) / (2 * height)
    base_y = foot - TILE / 2
    return (CENTRE - step, base_y), (CENTRE + step, base_y), (CENTRE, base_y - TILE - GAP)


def lit(box):
    """A shape's light: from the upper-left corner of its box to the lower-right one, along the
    diagonal of a square on the box's larger side, so every shape is lit at the same angle."""
    x0, y0, x1, y1 = box
    cx, cy, r = (x0 + x1) / 2, (y0 + y1) / 2, max(x1 - x0, y1 - y0) / 2
    return (cx - r, cy - r), (cx + r, cy + r)


def ramp(attr, box, light, deep, indent="    "):
    (sx, sy), (ex, ey) = lit(box)
    return (
        f'{indent}<aapt:attr name="android:{attr}">\n'
        f'{indent}    <gradient android:type="linear" android:startX="{f(sx)}" android:startY="{f(sy)}" '
        f'android:endX="{f(ex)}" android:endY="{f(ey)}">\n'
        f'{indent}        <item android:offset="0" android:color="#FF{light}"/>\n'
        f'{indent}        <item android:offset="1" android:color="#FF{deep}"/>\n'
        f"{indent}    </gradient>\n{indent}</aapt:attr>\n"
    )


def rrect(x0, y0, x1, y1, r):
    return (
        f"M {f(x0 + r)},{f(y0)} H {f(x1 - r)} A {f(r)},{f(r)} 0 0 1 {f(x1)},{f(y0 + r)} "
        f"V {f(y1 - r)} A {f(r)},{f(r)} 0 0 1 {f(x1 - r)},{f(y1)} H {f(x0 + r)} "
        f"A {f(r)},{f(r)} 0 0 1 {f(x0)},{f(y1 - r)} V {f(y0 + r)} A {f(r)},{f(r)} 0 0 1 {f(x0 + r)},{f(y0)} Z"
    )


def glyph(symbol, cx, cy):
    """The symbol's outline, scaled to SYMBOL and centred on (cx, cy). Its commands are M, L, Q
    and Z, all absolute, every number one of an (x, y) pair."""
    s = SYMBOL / CAP
    out, axis = [], 0
    for token in re.findall(r"[A-Za-z]|-?\d+(?:\.\d+)?", GLYPHS[symbol]):
        if token.isalpha():
            out.append(token)
            axis = 0
            continue
        out.append(f(cx + float(token) * s) if axis == 0 else f(cy + float(token) * s))
        axis = 1 - axis
    return " ".join(out)


def tile_path(symbol, cx, cy):
    """A tile with its symbol as a hole: drawn with the even-odd rule."""
    h = TILE / 2
    return f"{rrect(cx - h, cy - h, cx + h, cy + h, CORNER)} {glyph(symbol, cx, cy)}"


def reach():
    """The symbol's farthest point from the centre: a tile's corner arcs, the last one turned."""
    far = 0.0
    inner = TILE / 2 - CORNER
    *base, top = places()
    for (cx, cy), turn in [(p, 0.0) for p in base] + [(top, math.radians(TURN))]:
        for sx, sy in ((-1, -1), (1, -1), (1, 1), (-1, 1)):
            dx, dy = sx * inner, sy * inner
            x = cx + dx * math.cos(turn) - dy * math.sin(turn)
            y = cy + dx * math.sin(turn) + dy * math.cos(turn)
            far = max(far, math.hypot(x - CENTRE, y - CENTRE) + CORNER)
    return far


def weight():
    """How far under the centre the three tiles' common middle stands (above it, if negative)."""
    return sum(y for _, y in places()) / 3 - CENTRE


def vector(body, aapt=True):
    ns = '\n    xmlns:aapt="http://schemas.android.com/aapt"' if aapt else ""
    return (
        f'<vector xmlns:android="http://schemas.android.com/apk/res/android"{ns}\n'
        f'    android:width="108dp"\n    android:height="108dp"\n'
        f'    android:viewportWidth="108"\n    android:viewportHeight="108">\n'
        f"{body}</vector>\n"
    )


def turned(body, cx, cy):
    return (
        f'<group android:rotation="{TURN}" android:pivotX="{f(cx)}" android:pivotY="{f(cy)}">\n'
        f"{body}</group>\n"
    )


def whites():
    *base, _ = places()
    return " ".join(tile_path(symbol, cx, cy) for symbol, (cx, cy) in zip(BASE, base))


def background():
    body = f'<path android:pathData="M 0,0 H 108 V 108 H 0 Z">\n{ramp("fillColor", (0, 0, 108, 108), PAVONE[0], PAVONE[2])}</path>\n'
    return HEADER.format(what="The badge's ground: the app's pavone, lit from the upper left.") + vector(body)


def foreground():
    h = TILE / 2
    (left, base_y), (right, _), (cx, cy) = places()
    box = (left - h, cy - h, right + h, base_y + h)
    body = f'<path android:pathData="{whites()}" android:fillType="evenOdd">\n{ramp("fillColor", box, WHITE[0], WHITE[2])}</path>\n'
    last_box = (cx - h, cy - h, cx + h, cy + h)
    last = f'<path android:pathData="{tile_path(LAST, cx, cy)}" android:fillType="evenOdd">\n{ramp("fillColor", last_box, SUN[0], SUN[2])}</path>\n'
    body += turned(last, cx, cy)
    what = "The mark: two tiles, 2 and 3, and on them the one they make, 6, amber, just set down."
    return HEADER.format(what=what) + vector(body)


def monochrome():
    *_, (cx, cy) = places()
    body = f'<path android:pathData="{whites()}" android:fillType="evenOdd" android:fillColor="#FFFFFFFF"/>\n'
    last = f'<path android:pathData="{tile_path(LAST, cx, cy)}" android:fillType="evenOdd" android:fillColor="#FFFFFFFF"/>\n'
    body += turned(last, cx, cy)
    return HEADER.format(what="The themed icon's layer: the same tiles in one ink, their digits cut out.") + vector(
        body, aapt=False
    )


def main():
    measured = reach()
    assert measured <= KEYLINE, f"the symbol reaches {measured:.1f}, past the keyline {KEYLINE}"
    RES.mkdir(parents=True, exist_ok=True)
    (RES / "ic_launcher_background.xml").write_text(background(), encoding="utf-8", newline="\n")
    (RES / "ic_launcher_foreground.xml").write_text(foreground(), encoding="utf-8", newline="\n")
    (RES / "ic_launcher_monochrome.xml").write_text(monochrome(), encoding="utf-8", newline="\n")
    print(
        f"launcher mark written; the symbol reaches {measured:.1f} of {KEYLINE}, "
        f"its weight {abs(weight()):.1f} {'under' if weight() > 0 else 'above'} the centre"
    )


if __name__ == "__main__":
    main()
