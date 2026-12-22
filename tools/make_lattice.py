"""The Lattice's seven frozen files, PLANNING.md §4.11 and §6.5 (Phase 5, step 1).

Writes `core/domain/src/main/resources/lattice/8.txt`, `6.txt`, `12.txt`, `18.txt`, `24.txt`,
`30.txt` and `36.txt`, one a number of the ladder, 780 grids in all. A line a grid, its level's grids
together and in the ladder's order: the level (1 base, 2 intermediate, 3 advanced), the solution (a
digit a cell, row by row: the divisor's place among the number's, from 0) and the given cells, with a
space between, or `-` with none:

    2 0312... 7 22

It takes half a minute of one core, so CI makes them again: `--check` fails if a file in the build is
not what this writes. Never edit a file by hand: change this script and run it. Until 1.0.0,
the first release, the levels may be calibrated and the files made again, the version saying so in
CHANGELOG.md; from it on they never change (§6.3).

A grid is drawn from its own fixed seed (`lattice-12-2-17`, the number, the level and the draw), so the
same lines come at every run and whatever `--jobs`: a whole grid at random, its borders, numbers given
one at a time until the level's steps of reasoning finish it, then each taken away while they still do.
A grid that never asked its level's step is drawn again. One that is a grid already kept turned,
mirrored or with its primes exchanged is left out, and the next draw takes its place. Within a level
they stand from the one with the most cells to tell at a time to the one with the fewest.

Python's standard library alone, and of `random` only `random()`, the one method whose sequence is
promised to stay the same from a version of Python to the next.

Run: python tools/make_lattice.py [--check] [--jobs 4]
"""

import argparse
import itertools
import multiprocessing
import os
import pathlib
import random
import sys
from fractions import Fraction

OUT = pathlib.Path(__file__).resolve().parent.parent / "core" / "domain" / "src" / "main" / "resources" / "lattice"

# The ladder (§4.11, Open 91): the number, how many levels it can have, the grids at each.
LADDER = [(8, 2, 10), (6, 1, 10), (12, 3, 50), (18, 3, 50), (24, 3, 50), (30, 3, 50), (36, 3, 50)]

FLIP = {"<": ">", ">": "<", " ": " "}


class Frame:
    """A number's divisors, its lines, each cell's peers, the borders, and what a border leaves the other side."""

    def __init__(self, number):
        self.divisors = d = [x for x in range(1, number + 1) if number % x == 0]
        self.side = n = len(d)
        self.full = (1 << n) - 1
        rows = [[r * n + c for c in range(n)] for r in range(n)]
        self.lines = rows + [list(c) for c in zip(*rows)]
        self.peers = [sorted({q for line in self.lines if p in line for q in line} - {p}) for p in range(n * n)]
        # In the order the reasoning reads them: by the first cell, the one on its right before the one below.
        self.borders = []
        for p in range(n * n):
            if p % n < n - 1:
                self.borders.append((p, p + 1))
            if p + n < n * n:
                self.borders.append((p, p + n))
        kinds = {
            "<": lambda a, b: a < b and b % a == 0,
            ">": lambda a, b: a > b and a % b == 0,
            " ": lambda a, b: a % b != 0 and b % a != 0,
        }
        # may[sign][mask]: what the second cell may be when the first is one of the mask's divisors.
        self.may = {}
        for sign, holds in kinds.items():
            one = [sum(1 << j for j, b in enumerate(d) if holds(a, b)) for a in d]
            table = [0] * (1 << n)
            for mask in range(1, 1 << n):
                table[mask] = table[mask & (mask - 1)] | one[_low(mask)]
            self.may[sign] = table


def _low(mask):
    return (mask & -mask).bit_length() - 1


class Dice:
    """Draws made from `random()` alone (see the module's words)."""

    def __init__(self, seed):
        self._next = random.Random(seed).random

    def pick(self, items):
        return items[int(self._next() * len(items))]

    def shuffled(self, items):
        out = list(items)
        for i in range(len(out) - 1, 0, -1):
            j = int(self._next() * (i + 1))
            out[i], out[j] = out[j], out[i]
        return out


def whole(f, dice):
    """A whole grid at random: the cell with the fewest choices first, its choices in any order."""
    size = f.side * f.side
    while True:
        value, may, tried = [-1] * size, [f.full] * size, [0]

        def fill(left):
            if not left:
                return True
            tried[0] += 1
            if tried[0] > 5000:
                return False
            few = min(may[p].bit_count() for p in range(size) if value[p] < 0)
            if not few:
                return False
            p = dice.pick([q for q in range(size) if value[q] < 0 and may[q].bit_count() == few])
            for i in dice.shuffled([i for i in range(f.side) if may[p] >> i & 1]):
                hit = [q for q in f.peers[p] if value[q] < 0 and may[q] >> i & 1]
                value[p] = i
                for q in hit:
                    may[q] ^= 1 << i
                if fill(left - 1):
                    return True
                value[p] = -1
                for q in hit:
                    may[q] ^= 1 << i
            return False

        if fill(size):
            return value


def beside(f, solution):
    """For each border of the grid, both ways: the cell it is read from, the other, what the other may be."""
    arcs = []
    for p, q in f.borders:
        a, b = f.divisors[solution[p]], f.divisors[solution[q]]
        sign = "<" if b % a == 0 else ">" if a % b == 0 else " "
        arcs += [(p, q, f.may[sign]), (q, p, f.may[FLIP[sign]])]
    return arcs


class Reasoner:
    """What each open cell may be, and the easiest step there is, over and over (§4.11). No step guesses."""

    def __init__(self, f, arcs, given):
        self.f, self.arcs = f, arcs
        self.near = [[] for _ in range(f.side * f.side)]
        self.may = [f.full] * (f.side * f.side)
        self.open = [True] * (f.side * f.side)
        self.left = len(self.open)
        for p, q, table in arcs:
            self.near[p].append((q, table))
            self.may[q] &= table[f.full]
        for p, i in given:
            self.put(p, i)

    def put(self, p, i):
        self.open[p] = False
        self.left -= 1
        self.may[p] = 1 << i
        for q in self.f.peers[p]:
            if self.open[q]:
                self.may[q] &= ~(1 << i)
        for q, table in self.near[p]:
            if self.open[q]:
                self.may[q] &= table[1 << i]

    def told(self):
        """Step 1: the cells whose number is told by itself, the easiest first: {cell: divisor's place}."""
        may, out = self.may, {}
        for p, still in enumerate(self.open):
            if still and may[p].bit_count() == 1:
                out[p] = _low(may[p])
        for line in self.f.lines:
            cells = [p for p in line if self.open[p]]
            once = twice = 0
            for p in cells:
                twice |= once & may[p]
                once |= may[p]
            alone = once & ~twice
            while alone:
                i = _low(alone)
                alone &= alone - 1
                out.setdefault(next(p for p in cells if may[p] >> i & 1), i)
        return out

    def by_border(self):
        """Step 2: the first border between two open cells that narrows its other side."""
        for p, q, table in self.arcs:
            if self.open[p] and self.open[q] and self.may[q] & ~table[self.may[p]]:
                self.may[q] &= table[self.may[p]]
                return True
        return False

    def _keep(self, cells, mask):
        hit = [p for p in cells if self.may[p] & ~mask]
        for p in hit:
            self.may[p] &= mask
        return bool(hit)

    def by_group(self):
        """Step 3: in the first line that has one, two cells that share two divisors, three that share
        three, or two divisors that share two cells."""
        may, n = self.may, self.f.side
        for line in self.f.lines:
            cells = [p for p in line if self.open[p]]
            for size in (2, 3):
                if len(cells) <= size:
                    continue
                few = [p for p in cells if may[p].bit_count() <= size]
                for group in itertools.combinations(few, size):
                    mask = 0
                    for p in group:
                        mask |= may[p]
                    if mask.bit_count() == size and self._keep([p for p in cells if p not in group], ~mask):
                        return True
            where = [[p for p in cells if may[p] >> i & 1] for i in range(n)]
            for i, j in itertools.combinations(range(n), 2):
                if len(where[i]) == 2 and where[i] == where[j] and self._keep(where[i], 1 << i | 1 << j):
                    return True
        return False

    def finish(self, level):
        """(whether it fills the grid, the hardest step it took, the mean of the cells told at each number)"""
        hardest, moments, cells = 1, 0, 0
        while self.left:
            if not all(self.may):
                return False, hardest, None
            told = self.told()
            if told:
                moments += 1
                cells += len(told)
                self.put(*next(iter(told.items())))
            elif level > 1 and self.by_border():
                hardest = max(hardest, 2)
            elif level > 2 and self.by_group():
                hardest = 3
            else:
                return False, hardest, None
        return True, hardest, Fraction(cells, moments)


FRAMES = {}


def frame(number):
    if number not in FRAMES:
        FRAMES[number] = Frame(number)
    return FRAMES[number]


def grid(job):
    """The draw `k` of a number and level: (its solution, its given cells, how many cells to tell at a time)."""
    number, level, k = job
    f, dice = frame(number), Dice(f"lattice-{number}-{level}-{k}")
    while True:
        solution = whole(f, dice)
        arcs = beside(f, solution)

        def run(given):
            reasoner = Reasoner(f, arcs, [(p, solution[p]) for p in given])
            return reasoner, reasoner.finish(level)

        given = []
        while True:
            reasoner, (done, *_) = run(given)
            if done:
                break
            given.append(dice.pick([p for p, still in enumerate(reasoner.open) if still]))
        for p in dice.shuffled(given):
            fewer = [q for q in given if q != p]
            if run(fewer)[1][0]:
                given = fewer
        reasoner, (_, hardest, told) = run(given)
        if [_low(m) for m in reasoner.may] != solution:
            raise AssertionError(f"{number}, level {level}, draw {k}: the reasoning ends on another grid")
        if hardest == level:
            return solution, sorted(given), told


def same(f, solution):
    """One name for a grid and every grid that is it turned, mirrored or with its primes exchanged."""
    d, n = f.divisors, f.side
    primes = [p for p in d[1:] if all(p % q for q in d[1:] if q < p)]
    renamings = []
    for order in itertools.permutations(primes):
        renamed = []
        for x in d:
            y = 1
            for p, q in zip(primes, order):
                while x % p == 0:
                    x, y = x // p, y * q
            renamed.append(y)
        if sorted(renamed) == d:
            renamings.append([d.index(y) for y in renamed])
    rows, names = [solution[r * n:r * n + n] for r in range(n)], []
    for _ in range(4):
        rows = [list(c) for c in zip(*rows[::-1])]
        for seen in (rows, rows[::-1]):
            names += [tuple(way[i] for row in seen for i in row) for way in renamings]
    return min(names)


def line(level, solution, given):
    return f"{level} {''.join(map(str, solution))} {' '.join(map(str, given)) or '-'}"


def files(jobs):
    """Every file's name and its bytes, in the ladder's order."""
    with multiprocessing.Pool(jobs) as pool:
        for number, levels, count in LADDER:
            lines = []
            for level in range(1, levels + 1):
                kept, names, k = [], set(), 0
                while len(kept) < count:
                    # A batch at a time, taken in its order: which draws are kept does not hang on the jobs.
                    batch = [(number, level, k + i) for i in range(count)]
                    for made in pool.imap(grid, batch):
                        name = same(frame(number), made[0])
                        if name not in names and len(kept) < count:
                            names.add(name)
                            kept.append(made)
                    k += count
                kept.sort(key=lambda made: -made[2])  # stable: a tie stands in the order drawn
                lines += [line(level, solution, given) for solution, given, _ in kept]
            yield f"{number}.txt", ("\n".join(lines) + "\n").encode("ascii")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="write nothing; fail if a file would be another")
    parser.add_argument("--jobs", type=int, default=os.cpu_count() or 1)
    args = parser.parse_args()
    wrong = []
    for name, data in files(args.jobs):
        path = OUT / name
        if args.check:
            # A copy whose line ends a checkout changed is the same file.
            if not path.exists() or path.read_bytes().replace(b"\r\n", b"\n") != data:
                wrong.append(name)
        else:
            OUT.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
            print(f"{name}: {len(data.splitlines())} grids, {len(data)} bytes", flush=True)
    if wrong:
        sys.exit(f"not what tools/make_lattice.py writes: {', '.join(wrong)}. Run it, never edit a file by hand.")
    if args.check:
        print("The Lattice's files are what tools/make_lattice.py writes.")


if __name__ == "__main__":
    main()
