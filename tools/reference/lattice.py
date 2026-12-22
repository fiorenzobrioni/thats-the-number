"""The Lattice, as PLANNING.md §4.11 and §6.5 define it: the reference its engine is checked against.

`:core:domain`'s Lattice tests pin what this script prints: each file's count, first line and checksum;
how many grids of each kind have a number given and how many cells they show at a time; the keys in the
number's shape; the app's notes on the first grids; and the help followed from an empty grid to a full
one, where it is, why and what led there, whole for a few grids and as one checksum for each file.
Written apart from the engine and from `tools/make_lattice.py`, on sets of divisors where they have bits,
with a second solver that tries numbers and counts the solutions where they reason: if the two disagree,
the plan is read again, and neither is corrected to agree with the other. From 1.0.0 the files are fixed
for good (§6.3). Python's standard library alone.

Run: python tools/reference/lattice.py (a minute on four cores)
"""

import pathlib
import zlib
from itertools import combinations
from multiprocessing import Pool

FILES = pathlib.Path(__file__).resolve().parent.parent.parent / "core" / "domain" / "src" / "main" / "resources" / "lattice"
LADDER = {8: (10, 10), 6: (10,), 12: (50, 50, 50), 18: (50, 50, 50), 24: (50, 50, 50), 30: (50, 50, 50), 36: (50, 50, 50)}


def divisors(n):
    return [d for d in range(1, n + 1) if n % d == 0]


def relation(a, b):
    """What the border between a and b, side by side or one above the other, says."""
    if b % a == 0:
        return "divides"
    if a % b == 0:
        return "divided"
    return "neither"


def stands(a, b, said):
    return a != b and relation(a, b) == said


class Grid:
    def __init__(self, number, line):
        level, cells, *given = line.split(" ")
        self.number, self.level, self.d = number, int(level), divisors(number)
        self.n = len(self.d)
        self.solution = [self.d[int(c)] for c in cells]
        self.given = [] if given == ["-"] else [int(p) for p in given]
        n = self.n
        self.lines = [("r", [r * n + c for c in range(n)]) for r in range(n)]
        self.lines += [("c", [r * n + c for r in range(n)]) for c in range(n)]
        # (from, to, what `from` is to `to`), the first cell of a border first, then the border read back.
        self.borders = []
        for p in range(n * n):
            for q in ([p + 1] if (p + 1) % n else []) + ([p + n] if p + n < n * n else []):
                a, b = self.solution[p], self.solution[q]
                self.borders += [(p, q, relation(a, b)), (q, p, relation(b, a))]
        self.mates = [{q for _, line in self.lines if p in line for q in line} for p in range(n * n)]
        self.near = [[(a, said) for a, b, said in self.borders if b == p] for p in range(n * n)]


def left_by_numbers(g, numbers):
    """What the numbers on the grid and the borders leave each open cell: the app's notes."""
    may = []
    for p in range(g.n * g.n):
        if numbers[p]:
            may.append(None)
            continue
        ok = set(g.d) - {numbers[q] for q in g.mates[p]}
        for a, said in g.near[p]:
            others = [numbers[a]] if numbers[a] else g.d
            ok = {x for x in ok if any(stands(y, x, said) for y in others)}
        may.append(ok)
    return may


def next_number(g, numbers):
    """(cell, divisor, how it is told, what led there), the easiest step always first."""
    may, led = left_by_numbers(g, numbers), ""
    while True:
        for p, ok in enumerate(may):
            if ok is not None and len(ok) == 1:
                return p, min(ok), "h", led
        for name, line in g.lines:
            for d in g.d:
                at = [p for p in line if may[p] is not None and d in may[p]]
                if len(at) == 1:
                    return at[0], d, name, led
        if narrow_by_border(g, may):
            led = led or "b"
            continue
        group = narrow_by_group(g, may)
        if group is None:
            return None
        led = group


def narrow_by_border(g, may):
    for a, b, said in g.borders:
        if may[a] is not None and may[b] is not None:
            ok = {x for x in may[b] if any(stands(y, x, said) for y in may[a])}
            if ok != may[b]:
                may[b] = ok
                return True
    return False


def narrow_by_group(g, may):
    for name, line in g.lines:
        cells = [p for p in line if may[p] is not None]
        for size in (2, 3):
            for group in combinations(cells, size):
                shared = set().union(*(may[p] for p in group))
                others = [p for p in cells if p not in group and may[p] & shared]
                if len(shared) == size and others:
                    for p in others:
                        may[p] = may[p] - shared
                    return name + ".".join(map(str, group))
        for x, y in combinations(g.d, 2):
            at, too = [p for p in cells if x in may[p]], [p for p in cells if y in may[p]]
            if len(at) == 2 and at == too and any(may[p] != {x, y} for p in at):
                for p in at:
                    may[p] = {x, y}
                return name + ".".join(map(str, at))
    return None


def start(g):
    return [x if p in g.given else 0 for p, x in enumerate(g.solution)]


def walk(g):
    """The help followed to the end: `cell=number`, how, and after `<` what led there."""
    numbers, said = start(g), []
    while not all(numbers):
        p, x, how, led = next_number(g, numbers)
        assert g.solution[p] == x
        numbers[p] = x
        said.append(f"{p}={x}{how}" + (f"<{led}" if led else ""))
    return " ".join(said)


def solutions(g, most=2):
    """How many grids the signs and the given numbers allow, counted by trying."""
    numbers, found = start(g), 0

    def fits(p, x):
        if any(numbers[q] == x for q in g.mates[p]):
            return False
        return all(not numbers[a] or stands(numbers[a], x, said) for a, said in g.near[p])

    def go():
        nonlocal found
        best = None
        for p, x in enumerate(numbers):
            if not x:
                choices = [d for d in g.d if fits(p, d)]
                if best is None or len(choices) < len(best[1]):
                    best = p, choices
                    if len(choices) < 2:
                        break
        if best is None:
            found += 1
            return
        for x in best[1]:
            numbers[best[0]] = x
            go()
            numbers[best[0]] = 0
            if found >= most:
                return

    go()
    return found


def shape(number):
    """The keys: a step right multiplies by one prime, a step down by the other; a third prime doubles the rows."""
    primes, x = {}, number
    for p in range(2, number + 1):
        while x % p == 0:
            primes[p], x = primes.get(p, 0) + 1, x // p
    order = sorted(primes, key=lambda p: (-primes[p], p))
    if len(order) == 1:
        return [divisors(number)]
    down = order[-1] if len(order) > 2 else order[1]
    across = number // down ** primes[down]
    return [[r * c for c in divisors(across)] for r in divisors(down ** primes[down])]


def look(job):
    number, line = job
    g = Grid(number, line)
    return solutions(g), walk(g)


def main():
    with Pool() as pool:
        for number, counts in LADDER.items():
            lines = (FILES / f"{number}.txt").read_text(encoding="ascii").splitlines()
            looked = pool.map(look, [(number, line) for line in lines], chunksize=5)
            assert [sum(line.startswith(f"{k + 1} ") for line in lines) for k in range(len(counts))] == list(counts)
            assert all(found == 1 for found, _ in looked), f"{number}: a grid has not one solution"
            print(f"{number}: {len(lines)} grids, CRC-32 {zlib.crc32(chr(10).join(lines).encode())}")
            print(f"  first: {lines[0]}")
            print(f"  the help's walks, CRC-32: {zlib.crc32(chr(10).join(w for _, w in looked).encode())}")
            print(f"  keys: {' / '.join(' '.join(map(str, row)) for row in shape(number))}")
            for level in range(1, len(counts) + 1):
                grids = [Grid(number, line) for line in lines if line.startswith(f"{level} ")]
                given = [len(g.given) for g in grids]
                walks = [w for line, (_, w) in zip(lines, looked) if line.startswith(f"{level} ")]
                print(f"  level {level}: given {min(given)} to {max(given)}; first walk: {walks[0]}")
            g = Grid(number, lines[-1])
            notes = left_by_numbers(g, start(g))
            print(f"  the last grid's notes: {' '.join('-' if ok is None else '.'.join(map(str, sorted(ok))) for ok in notes)}")


if __name__ == "__main__":
    main()
