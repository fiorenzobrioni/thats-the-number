"""Slide, as PLANNING.md §4.10, §6.1 and §6.5 define it: the reference its engine is checked against.

`:core:domain`'s Slide tests pin what this script prints: Make the 256's first tiles on seven dates
and whole games of it and of the classic played by a fixed player (every push, every tile drawn,
every end), the twelve orders of the Problems' and Quotients' files, and each file's count, first
line and checksum. Written apart from the engine and from `tools/make_slide.py`, on a board of
sixteen numbers: if the two disagree, the plan is read again, and neither is corrected to agree
with the other. From 1.0.0 the day's tiles, the files and their orders are fixed for good (§6.3).
Python's standard library alone.

Run: python tools/reference/slide.py
"""

import datetime
import pathlib
import zlib

from games import FIRST_DAILY, SeededRandom, order_checksum

FILES = pathlib.Path(__file__).resolve().parent.parent.parent / "core" / "domain" / "src" / "main" / "resources" / "slide"
PUSHES = "lurd"
SIDE = 4


def line_cells(p, line):
    """Push p's line, its four cells from the wall."""
    out = []
    for k in range(SIDE):
        far = SIDE - 1 - k
        out.append({"l": line * SIDE + k, "r": line * SIDE + far, "u": k * SIDE + line, "d": far * SIDE + line}[p])
    return out


def join(a, b, rule):
    if rule == "sum":
        return a + b if a == b else None
    if a == b:
        return 0
    if a % b == 0:
        return a // b
    if b % a == 0:
        return b // a
    return None


def push(board, p, rule):
    """(the board after, the sum of the tiles made, whether it changed)."""
    out, made = [0] * 16, 0
    for line in range(SIDE):
        cells = line_cells(p, line)
        settled = []  # [value, made in this push]
        for i in cells:
            v = board[i]
            if not v:
                continue
            r = join(settled[-1][0], v, rule) if settled and not settled[-1][1] else None
            if r is None:
                settled.append([v, False])
            elif r == 0:
                settled.pop()
            else:
                settled[-1] = [r, True]
                made += r
        for k, (v, _) in enumerate(settled):
            out[cells[k]] = v
    return out, made, out != list(board)


def drawn(board, seed, n):
    """The n-th tile from seed: two draws, the cell among the empties in reading order, then 4 one time in ten."""
    rnd = SeededRandom(seed)
    for _ in range(2 * n):
        rnd.next()
    empties = [i for i, v in enumerate(board) if not v]
    cell = empties[rnd.next_int(len(empties))]
    return cell, 4 if rnd.next_int(10) == 0 else 2


def start(seed):
    board = [0] * 16
    for n in (0, 1):
        cell, value = drawn(board, seed, n)
        board[cell] = value
    return board


CORNER = "ldru"  # the player: the first of these that changes the board (slide_reach.py's)


def corner_game(seed, goal=None, most=100000):
    """A game from seed by the corner player: until goal is made, or no push changes the board."""
    board, score, way = start(seed), 0, []
    while len(way) < most:
        for p in CORNER:
            after, made, changed = push(board, p, "sum")
            if changed:
                break
        else:
            return board, score, way, "blocked"
        cell, value = drawn(after, seed, len(way) + 2)
        after[cell] = value
        board, score = after, score + made
        way.append(p)
        if goal and max(board) >= goal:
            return board, score, way, "made"
    return board, score, way, "cut"


def day_seed(date):
    return (601 << 32) + (date - FIRST_DAILY).days


ORDERS = {("problems", True): 611, ("problems", False): 621, ("quotients", True): 631, ("quotients", False): 641}


def lines(name):
    return [s for s in (FILES / f"{name}.txt").read_text(encoding="ascii").splitlines() if s.strip()]


def checksum(file_lines):
    """CRC-32 of the lines joined by a newline: what the test computes, whatever the file's line ends."""
    return zlib.crc32("\n".join(file_lines).encode("ascii"))


def board_text(board):
    return " / ".join(" ".join(str(v) for v in board[r * SIDE:(r + 1) * SIDE]) for r in range(SIDE))


DATES = [FIRST_DAILY + datetime.timedelta(days=d) for d in (0, 1, 2, 13, 14, 365, 1000)]


def main():
    print("Make the 256, the corner player (l, d, r, u: the first that changes the board)")
    for date in DATES:
        seed = day_seed(date)
        board, score, way, end = corner_game(seed, goal=256)
        print(f"  {date.isoformat()} seed {seed}: starts {board_text(start(seed))}")
        print(f"    {end} after {len(way)} pushes, score {score}, highest {max(board)}; ends {board_text(board)}")
    print("The classic, the corner player to its end")
    for seed in (0, 1, -7, 123456789):
        board, score, way, end = corner_game(seed)
        print(f"  seed {seed}: {end} after {len(way)} pushes, score {score}, highest {max(board)}; ends {board_text(board)}")
        print(f"    its pushes' checksum {zlib.crc32(''.join(way).encode('ascii'))}")
    print("Quotients' pushes on 3 2 2 6 / 12 3 0 0 / 2 4 8 0 / 5 7 0 0")
    board = [3, 2, 2, 6, 12, 3, 0, 0, 2, 4, 8, 0, 5, 7, 0, 0]
    for p in PUSHES:
        after, made, changed = push(board, p, "quotient")
        print(f"  {p}: {board_text(after)}, made {made}, changed {changed}")
    print("The files")
    for name in ("problems", "quotients"):
        for level in (1, 2, 3):
            ls = lines(f"{name}-{level}")
            print(f"  {name}-{level}: {len(ls)} lines, checksum {checksum(ls)}; first {ls[0]}")
            for daily in (True, False):
                base = ORDERS[(name, daily)] + level - 1
                order = SeededRandom(base).shuffle(range(len(ls)))
                print(f"    {'daily' if daily else 'free'} order ({base}): {order[:5]}..., its checksum {order_checksum(order)}")


if __name__ == "__main__":
    main()
