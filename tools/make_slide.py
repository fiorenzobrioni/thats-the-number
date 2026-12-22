"""Slide's six frozen files, PLANNING.md §4.10 and §6.5 (Phase 4, step 1).

Writes `core/domain/src/main/resources/slide/problems-1.txt` to `-3.txt` and `quotients-1.txt` to
`-3.txt`, a thousand lines each, one file a level (1 base, 2 intermediate, 3 advanced). Run by hand,
once, never by the build: a thousand advanced Problems take about three hours on one core, so
`--jobs` spreads the lines over the machine's cores. Every line is drawn from its own fixed seed
(`slide-problems-3-417`), so the same lines come at every run and whatever the jobs; `SlideFilesTest`
checks what it wrote, and `tools/reference/slide.py` prints what the test pins. From 1.0.0, the first
release, the files never change (§6.3).

A Problem's line: the start's sixteen cells (row by row from the top left, 0 for empty), the tiles
to come (N + 1), the goal, N and one way of N pushes, a letter a push (`l` `u` `r` `d`):

    2 0 0 4 0 0 8 0 0 2 0 0 16 0 4 0 | 2 2 4 2 2 2 | 64 | 5 | lurdl

A Quotients board's line: its sixteen cells, its fewest pushes and one way that empties it.

The rules are §4.10's: the classic's joins for a Problem (on `tools/measure/slide_pool.py`'s board of
sixteen 4-bit exponents in one integer), the next tile entering in the first free cell of the edge
the tiles left; the goal the highest tile a search makes in exactly N pushes and never in fewer,
above every tile of the start. A Quotients board is pairs that vanish, some split into a multiple
and its divisor, placed at random, kept when a search empties it within twelve pushes in its level's
fewest or more, and at the advanced level only when a hundred games of random pushes empty it thirty
times or fewer (the prototype's own rule, `tools/prototype/slide.html`, which the owner played).

Python's standard library alone.

Run: python tools/make_slide.py [--jobs 8] [--only problems-3] [--count 1000]
"""

import argparse
import multiprocessing
import pathlib
import random
import sys
import time

OUT = pathlib.Path(__file__).resolve().parent.parent / "core" / "domain" / "src" / "main" / "resources" / "slide"
COUNT = 1000
PUSHES = "lurd"  # the order every search tries them in

# ---------------------------------------------------------------------------------------------
# The Problems: a board of sixteen 4-bit exponents, cell i (row by row) in bits 4i to 4i + 3.
# A row is four cells, the one nearest the wall in the low nibble.


def _slide_row(row):
    cells = [(row >> (4 * k)) & 15 for k in range(4)]
    tiles = [c for c in cells if c]
    out, i = [], 0
    while i < len(tiles):
        if i + 1 < len(tiles) and tiles[i] == tiles[i + 1]:
            out.append(tiles[i] + 1)  # a tile made by a join does not join again: i jumps past it
            i += 2
        else:
            out.append(tiles[i])
            i += 1
    out += [0] * (4 - len(out))
    return sum(e << (4 * k) for k, e in enumerate(out))


def _reverse(row):
    return sum(((row >> (4 * k)) & 15) << (4 * (3 - k)) for k in range(4))


LEFT = [_slide_row(r) for r in range(1 << 16)]
RIGHT = [_reverse(LEFT[_reverse(r)]) for r in range(1 << 16)]


def _transpose(b):
    out = 0
    for r in range(4):
        for c in range(4):
            out |= ((b >> (4 * (4 * r + c))) & 15) << (4 * (4 * c + r))
    return out


def _rows(b, table):
    return sum(table[(b >> (16 * r)) & 0xFFFF] << (16 * r) for r in range(4))


def push(b, p):
    if p == "l":
        return _rows(b, LEFT)
    if p == "r":
        return _rows(b, RIGHT)
    t = _transpose(b)
    return _transpose(_rows(t, LEFT if p == "u" else RIGHT))


# The edge the tiles left, read from the top or from the left (§4.10's `Entry.opposite`).
EDGE = {"l": (3, 7, 11, 15), "r": (0, 4, 8, 12), "u": (12, 13, 14, 15), "d": (0, 1, 2, 3)}


def enter(b, p, exponent):
    for i in EDGE[p]:
        if not (b >> (4 * i)) & 15:
            return b | (exponent << (4 * i))
    raise AssertionError("a push that changed the board leaves its edge a free cell")


def top(b):
    return max((b >> (4 * i)) & 15 for i in range(16))


def cells_of(b):
    return [(1 << e) if e else 0 for e in ((b >> (4 * i)) & 15 for i in range(16))]


# N, the tiles at the start and their exponents, drawn alike (§4.10's table: 2 to 16, 2 to 32).
PROBLEM_LEVELS = {
    1: (5, 7, [1, 1, 1, 2, 2, 2, 3, 3, 4]),
    2: (7, 9, [1, 1, 2, 2, 2, 3, 3, 4, 4, 5]),
    3: (9, 11, [1, 1, 2, 2, 2, 3, 3, 4, 4, 5]),
}


def problem(level, index):
    """The line `index` of the level's Problems: drawn until a goal is made in exactly N and never sooner."""
    moves, tiles, values = PROBLEM_LEVELS[level]
    rng = random.Random(f"slide-problems-{level}-{index}")
    while True:
        b = 0
        for i in rng.sample(range(16), tiles):
            b |= rng.choice(values) << (4 * i)
        queue = [1 if rng.random() < 0.75 else 2 for _ in range(moves + 1)]
        start_top = top(b)
        # Each depth's boards, in the order first met, with the board and the push they came from.
        levels = [{b: None}]
        first = {}  # a tile's exponent above the start's -> (depth, the board it was first on)
        for depth in range(1, moves + 1):
            nxt = {}
            for s in levels[-1]:
                for p in PUSHES:
                    m = push(s, p)
                    if m == s:
                        continue  # no move
                    e = enter(m, p, queue[depth - 1])
                    if e not in nxt:
                        nxt[e] = (s, p)
            if not nxt:
                break
            levels.append(nxt)
            for s in nxt:
                t = top(s)
                if t > start_top and t not in first:
                    first[t] = (depth, s)
        if not first:
            continue
        goal = max(first)
        depth, end = first[goal]
        if depth != moves:
            continue
        way = []
        for d in range(moves, 0, -1):
            end, p = levels[d][end]
            way.append(p)
        way.reverse()
        return _problem_line(b, queue, 1 << goal, moves, "".join(way))


def _problem_line(b, queue, goal, moves, way):
    # Played again before it is written: the way makes the goal at its last push, not before.
    s = b
    for k, p in enumerate(way):
        m = push(s, p)
        assert m != s
        s = enter(m, p, queue[k])
        assert (1 << top(s) == goal) == (k == len(way) - 1)
    cells = " ".join(str(v) for v in cells_of(b))
    tiles = " ".join(str(1 << e) for e in queue)
    return f"{cells} | {tiles} | {goal} | {moves} | {way}"


# ---------------------------------------------------------------------------------------------
# Quotients: a board of sixteen numbers in a tuple, 0 for empty. Equal tiles vanish, a tile that
# divides another makes their quotient, else they stay apart; a pair that vanishes leaves room.

LINES = {}
for _p in PUSHES:
    LINES[_p] = []
    for _line in range(4):
        LINES[_p].append(tuple(
            (_line * 4 + k if _p == "l" else _line * 4 + 3 - k if _p == "r" else k * 4 + _line if _p == "u"
             else (3 - k) * 4 + _line)
            for k in range(4)))


def _join(a, b):
    if a == b:
        return 0
    if a % b == 0:
        return a // b
    if b % a == 0:
        return b // a
    return None


def push_quotients(b, p):
    out = [0] * 16
    for cells in LINES[p]:
        stack, made = [], []
        for i in cells:
            v = b[i]
            if not v:
                continue
            r = _join(stack[-1], v) if stack and not made[-1] else None
            if r is None:
                stack.append(v)
                made.append(False)
            elif r == 0:
                stack.pop()
                made.pop()
            else:
                stack[-1] = r
                made[-1] = True
        for k, v in enumerate(stack):
            out[cells[k]] = v
    return tuple(out)


EMPTY = (0,) * 16
# Tiles, pairs that vanish, the fewest pushes kept, the most random pushes may empty of a hundred.
QUOTIENTS_LEVELS = {1: (6, 2, 3, None), 2: (8, 3, 4, None), 3: (10, 3, 6, 30)}
DEPTH, CAP = 12, 40000  # the search's pushes and the boards a depth may hold (the prototype's)


def _empties(b):
    """The fewest pushes that empty [b] and one way, or None within DEPTH pushes and CAP boards a depth."""
    levels = [{b: None}]
    for _ in range(DEPTH):
        nxt = {}
        for s in levels[-1]:
            for p in PUSHES:
                m = push_quotients(s, p)
                if m == s or m in nxt:
                    continue
                nxt[m] = (s, p)
                if m == EMPTY:
                    levels.append(nxt)
                    way, end = [], m
                    for d in range(len(levels) - 1, 0, -1):
                        end, q = levels[d][end]
                        way.append(q)
                    return "".join(reversed(way))
        if not nxt or len(nxt) > CAP:
            return None
        levels.append(nxt)
    return None


def _random_empties(b, rng):
    """Of a hundred games of random pushes (sixty at most), how many empty [b]."""
    won = 0
    for _ in range(100):
        s = b
        for _ in range(60):
            options = [m for m in (push_quotients(s, p) for p in PUSHES) if m != s]
            if not options:
                break
            s = options[rng.randrange(len(options))]
            if s == EMPTY:
                won += 1
                break
    return won


def quotients(level, index):
    tiles, pairs, fewest, most = QUOTIENTS_LEVELS[level]
    rng = random.Random(f"slide-quotients-{level}-{index}")
    while True:
        values = []
        for _ in range(pairs):
            x = rng.randint(2, 9)
            values += [x, x]
        for _ in range(50):
            if len(values) >= tiles:
                break
            j, y = rng.randrange(len(values)), rng.randint(2, 5)
            if values[j] * y <= 99:
                values[j:j + 1] = [values[j] * y, y]
        if len(values) < tiles:
            continue
        cells = list(range(16))
        rng.shuffle(cells)
        board = [0] * 16
        for k, v in enumerate(values):
            board[cells[k]] = v
        board = tuple(board)
        way = _empties(board)
        if way is None or len(way) < fewest:
            continue
        if most is not None and _random_empties(board, rng) > most:
            continue
        s = board
        for p in way:
            s = push_quotients(s, p)
        assert s == EMPTY
        return f"{' '.join(str(v) for v in board)} | {len(way)} | {way}"


# ---------------------------------------------------------------------------------------------

MAKERS = {"problems": problem, "quotients": quotients}


def _line(job):
    kind, level, index = job
    return MAKERS[kind](level, index)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--jobs", type=int, default=1)
    parser.add_argument("--only", action="append", help="a file's name, problems-3; again for more")
    parser.add_argument("--count", type=int, default=COUNT, help="lines a file (a smaller run to try)")
    parser.add_argument("--out", type=pathlib.Path, default=OUT)
    args = parser.parse_args()
    names = args.only or [f"{k}-{lv}" for k in ("problems", "quotients") for lv in (1, 2, 3)]
    args.out.mkdir(parents=True, exist_ok=True)
    with multiprocessing.Pool(args.jobs) as pool:
        for name in names:
            kind, level = name.split("-")
            jobs = [(kind, int(level), i) for i in range(args.count)]
            t0, lines = time.time(), []
            for line in pool.imap(_line, jobs, chunksize=1):
                lines.append(line)
                if len(lines) % 50 == 0:
                    print(f"{name}: {len(lines)}/{args.count}, {time.time() - t0:.0f} s", file=sys.stderr, flush=True)
            (args.out / f"{name}.txt").write_bytes(("\n".join(lines) + "\n").encode("ascii"))
            print(f"{name}: {len(lines)} lines in {time.time() - t0:.0f} s", flush=True)


if __name__ == "__main__":
    main()
