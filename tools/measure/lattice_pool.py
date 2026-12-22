"""What the Lattice's frozen grids cost to make, and what its ladder asks (PLANNING.md 4.11, Phase 5).

The rules the owner took on the prototype (Open 10 and 87, 22 Dec 2026), written in Python's standard
library as `tools/make_lattice.py` will be: every border speaks (a sign where one cell divides the
other, none where neither does), no boxes, numbers given until the reasoning finishes the grid and
then taken away while it still does. A level is the hardest step a grid asks:
  1  a cell with one divisor left, or a divisor with one cell left in a line, from the numbers on
     the grid and the borders beside them;
  2  a border between two open cells: what one may be narrows the other;
  3  two or three cells of a line that share as many divisors, or two divisors that share two cells.
It prints, for every number and level: the draws a grid took, its seconds, the numbers given, the
steps asked, how many cells are open at a time (the mean of a grid, its median and its range, which
orders the grids of a level), and how many of the grids made are different, one turned, mirrored or
with its primes exchanged being the same.

Run: python tools/measure/lattice_pool.py [grids of each kind, 20] [processes, 4]
"""
import random
import sys
import time
from collections import Counter
from concurrent.futures import ProcessPoolExecutor
from itertools import permutations
from statistics import median

LADDER = {8: 2, 6: 1, 12: 3, 18: 3, 24: 3, 30: 3, 36: 3}  # number: its levels


class Frame:
    def __init__(self, number):
        self.d = d = [x for x in range(1, number + 1) if number % x == 0]
        self.n = n = len(d)
        self.full = (1 << n) - 1
        rows = [[r * n + c for c in range(n)] for r in range(n)]
        self.lines = rows + [list(c) for c in zip(*rows)]
        self.peers = [sorted({q for l in self.lines if p in l for q in l} - {p}) for p in range(n * n)]
        self.borders = []
        for p in range(n * n):
            if p % n < n - 1:
                self.borders.append((p, p + 1))
            if p + n < n * n:
                self.borders.append((p, p + n))
        kinds = {'<': lambda a, b: a < b and b % a == 0, '>': lambda a, b: a > b and a % b == 0,
                 ' ': lambda a, b: a % b and b % a}
        one = {k: [sum(1 << j for j, b in enumerate(d) if test(a, b)) for a in d] for k, test in kinds.items()}
        # may[kind][mask]: what the other side may be when this side is one of the mask's
        self.may = {k: [0] * (1 << n) for k in kinds}
        for k, table in self.may.items():
            for mask in range(1, 1 << n):
                low = (mask & -mask).bit_length() - 1
                table[mask] = table[mask & (mask - 1)] | one[k][low]


FLIP = {'<': '>', '>': '<', ' ': ' '}


def square(f, rnd):
    """A whole grid at random: the cell with the fewest choices first, its choices in any order."""
    size = f.n * f.n
    while True:
        value, may, nodes = [-1] * size, [f.full] * size, [0]

        def fill(left):
            if not left:
                return True
            nodes[0] += 1
            if nodes[0] > 5000:
                return False
            few = min(may[p].bit_count() for p in range(size) if value[p] < 0)
            if not few:
                return False
            p = rnd.choice([q for q in range(size) if value[q] < 0 and may[q].bit_count() == few])
            choices = [i for i in range(f.n) if may[p] >> i & 1]
            rnd.shuffle(choices)
            for i in choices:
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


def signs(f, solution):
    out = []
    for p, q in f.borders:
        a, b = f.d[solution[p]], f.d[solution[q]]
        out.append('<' if b % a == 0 else '>' if a % b == 0 else ' ')
    return out


class Reasoner:
    """What each cell may be, and the easiest step there is, over and over. No step guesses."""

    def __init__(self, f, beside, given):
        self.f, self.beside = f, beside
        self.may = [f.full] * (f.n * f.n)
        self.open = set(range(f.n * f.n))
        for near in beside:
            for q, table in near:
                self.may[q] &= table[f.full]
        for p, i in given:
            self.put(p, i)

    def put(self, p, i):
        self.open.discard(p)
        self.may[p] = 1 << i
        for q in self.f.peers[p]:
            if q in self.open:
                self.may[q] &= ~(1 << i)
        for q, table in self.beside[p]:
            if q in self.open:
                self.may[q] &= table[1 << i]

    def singles(self):
        may, out = self.may, {}
        for p in sorted(self.open):
            if may[p].bit_count() == 1:
                out[p] = may[p].bit_length() - 1
        for line in self.f.lines:
            once = twice = 0
            cells = [p for p in line if p in self.open]
            for p in cells:
                twice |= once & may[p]
                once |= may[p]
            alone = once & ~twice
            if alone:
                for p in cells:
                    if may[p] & alone:
                        out.setdefault(p, (may[p] & alone).bit_length() - 1)
        return out

    def by_borders(self):
        for p in sorted(self.open):
            for q, table in self.beside[p]:
                if q in self.open and self.may[q] & ~table[self.may[p]]:
                    self.may[q] &= table[self.may[p]]
                    return True
        return False

    def by_groups(self):
        may = self.may
        for line in self.f.lines:
            cells = [p for p in line if p in self.open]
            for size in (2, 3):
                if len(cells) <= size:
                    continue
                few = [p for p in cells if may[p].bit_count() <= size]
                for i, a in enumerate(few):
                    for j in range(i + 1, len(few)):
                        two = may[a] | may[few[j]]
                        sets = [((a, few[j]), two)] if size == 2 else [
                            ((a, few[j], c), two | may[c]) for c in few[j + 1:]]
                        for group, mask in sets:
                            if mask.bit_count() != size:
                                continue
                            hit = [q for q in cells if q not in group and may[q] & mask]
                            if hit:
                                for q in hit:
                                    may[q] &= ~mask
                                return True
            where = [tuple(p for p in cells if may[p] >> i & 1) for i in range(self.f.n)]
            for i in range(self.f.n):
                for j in range(i + 1, self.f.n):
                    if len(where[i]) == 2 and where[i] == where[j]:
                        pair = 1 << i | 1 << j
                        hit = [p for p in where[i] if may[p] & ~pair]
                        if hit:
                            for p in hit:
                                may[p] &= pair
                            return True
        return False

    def finish(self, level):
        """(whether it fills the grid, the steps 2 and 3 it took, the cells open at each number)"""
        used, at = [0, 0, 0, 0], []
        while self.open:
            if any(not self.may[p] for p in self.open):
                return False, used, at
            ready = self.singles()
            if ready:
                at.append(len(ready))
                p = min(ready)
                self.put(p, ready[p])
                used[1] += 1
            elif level > 1 and self.by_borders():
                used[2] += 1
            elif level > 2 and self.by_groups():
                used[3] += 1
            else:
                return False, used, at
        return True, used, at


def make(number, level, seed):
    rnd, f, draws = random.Random(seed), Frame(number), 0
    cells = range(f.n * f.n)
    while True:
        draws += 1
        solution = square(f, rnd)
        beside = [[] for _ in cells]
        for (p, q), s in zip(f.borders, signs(f, solution)):
            beside[p].append((q, f.may[s]))
            beside[q].append((p, f.may[FLIP[s]]))
        run = lambda given: Reasoner(f, beside, [(p, solution[p]) for p in given])
        given = []
        while True:
            r = run(given)
            if r.finish(level)[0]:
                break
            given.append(rnd.choice(sorted(r.open)))
        for p in rnd.sample(given, len(given)):
            if run([q for q in given if q != p]).finish(level)[0]:
                given.remove(p)
        r = run(given)
        _, used, at = r.finish(level)
        if [m.bit_length() - 1 for m in r.may] != solution:
            raise AssertionError(f'{number}: the reasoning ends on another grid')
        if level == 1 or used[level]:
            return draws, solution, len(given), used, sum(at) / len(at)


def same(number, grid):
    """One name for a grid and every grid that is it seen another way."""
    d = Frame(number).d
    n = len(d)
    primes = [p for p in d if len([q for q in d if p % q == 0]) == 2]
    ways = []
    for order in permutations(primes):
        def turned(x):
            y = 1
            for p, q in zip(primes, order):
                while x % p == 0:
                    x, y = x // p, y * q
            return y
        way = [turned(x) for x in d]
        if sorted(way) == d:
            ways.append([d.index(x) for x in way])
    rows = [grid[r * n:r * n + n] for r in range(n)]
    seen = []
    for _ in range(4):
        rows = [list(c) for c in zip(*rows[::-1])]
        for r in (rows, rows[::-1]):
            seen += [tuple(way[x] for row in r for x in row) for way in ways]
    return min(seen)


def one(job):
    start = time.process_time()
    return job[:2], make(*job), time.process_time() - start


if __name__ == '__main__':
    each = int(sys.argv[1]) if len(sys.argv) > 1 else 20
    jobs = [(n, l, f'lattice|{n}|{l}|{k}') for n, levels in LADDER.items() for l in range(1, levels + 1) for k in range(each)]
    found = {}
    with ProcessPoolExecutor(int(sys.argv[2]) if len(sys.argv) > 2 else 4) as pool:
        for kind, grid, seconds in pool.map(one, jobs, chunksize=2):
            found.setdefault(kind, []).append((*grid, seconds))
    for (number, level), grids in found.items():
        draws, whole, given, used, at, seconds = zip(*grids)
        print(f'{number} level {level}: draws {sum(draws) / each:.1f} (most {max(draws)}); {sum(seconds) / each:.2f} s '
              f'(most {max(seconds):.1f}); given {dict(sorted(Counter(given).items()))}; '
              f'steps 2 and 3, median {median(u[2] for u in used):.0f} and {median(u[3] for u in used):.0f}; '
              f'cells open {median(at):.1f} ({min(at):.1f} to {max(at):.1f}); '
              f'different grids {len({same(number, g) for g in whole})} of {each}')
    print(f'{len(jobs)} grids, {sum(s for g in found.values() for *_, s in g):.0f} s of one core')
