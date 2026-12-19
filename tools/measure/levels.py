"""How many attempts each level asks, with the Hard option and without (PLANNING.md §4.9, Phase 2).

For every pool free play would draw from (Open 17's proposals) and for the daily's, every number is
hidden in turn and found by the solver `MeasuresTest` uses in `:core:domain`: it plays the row of
the pool that leaves the fewest numbers standing on average, one still standing when two leave as
few. Nothing is sampled, so the figures are exact for this solver.

Then the same with Hard (§4.4): a row must keep every tile found in its place, and hold every tile
found elsewhere as many times as a row had it marked. The solver plays the best row Hard allows,
and the script says the fewest rows Hard ever left it: never none, since the hidden number always
keeps the rule (§4.4).

A person needs about one attempt more than this solver. Run: python tools/measure/levels.py
(about a minute; `--fast` leaves out Factors' advanced pool, the slow one).
"""
import itertools
import math
import sys
from collections import Counter, defaultdict


def marks(row, hidden):
    """The feedback of §4.2 as one number, a digit in base three a tile: 2 right, 1 elsewhere, 0 absent."""
    n = len(hidden)
    out = [0] * n
    left = Counter()
    for i in range(n):
        if row[i] == hidden[i]:
            out[i] = 2
        else:
            left[hidden[i]] += 1
    for i in range(n):
        if out[i] == 0 and left[row[i]] > 0:
            out[i] = 1
            left[row[i]] -= 1
    code = 0
    for m in out:
        code = code * 3 + m
    return code


def measure(rows, hard):
    """Every row of [rows] hidden in turn: the attempts each took, and the fewest rows Hard left."""
    n = len(rows)
    tiles = len(rows[0])
    table = [[marks(rows[a], rows[b]) for b in range(n)] for a in range(n)]
    counts = [Counter(r) for r in rows]
    found = [0] * n
    fewest = [n]

    def allowed(r, fixed, need):
        return all(rows[r][i] == s for i, s in fixed.items()) and all(counts[r][s] >= k for s, k in need.items())

    def solve(standing, attempt, fixed, need):
        legal = [r for r in range(n) if allowed(r, fixed, need)] if hard else range(n)
        if hard:
            fewest[0] = min(fewest[0], len(legal))
        if len(standing) == 1:
            row = standing[0]
        else:
            alive = set(standing)
            row, least = -1, None
            for r in legal:
                c = Counter(table[r][h] for h in standing)
                score = 2 * sum(v * v for v in c.values()) - (1 if r in alive else 0)
                if least is None or score < least:
                    row, least = r, score
        groups = defaultdict(list)
        for h in standing:
            groups[table[row][h]].append(h)
        for code, group in groups.items():
            if code == table[row][row]:
                found[row] = attempt
                continue
            digits = [(code // 3 ** (tiles - 1 - i)) % 3 for i in range(tiles)]
            fixed2, need2, here = dict(fixed), dict(need), Counter()
            for i, m in enumerate(digits):
                if m == 2:
                    fixed2[i] = rows[row][i]
                if m > 0:
                    here[rows[row][i]] += 1
            for s, k in here.items():
                need2[s] = max(need2.get(s, 0), k)
            solve(group, attempt + 1, fixed2, need2)

    solve(list(range(n)), 1, {}, {})
    return found, fewest[0]


def primes_to(n):
    return [p for p in range(2, n + 1) if all(p % q for q in range(2, math.isqrt(p) + 1))]


def factors(count, top, below=None):
    return [c for c in itertools.combinations_with_replacement(primes_to(top), count)
            if below is None or math.prod(c) < below]


def roman(n):
    out = ""
    for v, s in [(1000, "M"), (900, "CM"), (500, "D"), (400, "CD"), (100, "C"), (90, "XC"), (50, "L"),
                 (40, "XL"), (10, "X"), (9, "IX"), (5, "V"), (4, "IV"), (1, "I")]:
        while n >= v:
            out += s
            n -= v
    return out


def digits(numbers):
    return [tuple(str(n)) for n in numbers]


def is_prime(n):
    return n > 1 and all(n % q for q in range(2, math.isqrt(n) + 1))


THREE, FOUR = range(100, 1000), range(1000, 10000)
NUMERALS = defaultdict(list)
for x in range(1, 4000):
    NUMERALS[len(roman(x))].append(tuple(roman(x)))

# name, rows, attempts given (Open 18's proposals; the daily's as §4.3 has them)
POOLS = [
    ("Factors, base: four primes to 11", factors(4, 11), 6),
    ("Factors, intermediate (the daily)", factors(5, 23, 100_000), 6),
    ("Factors, advanced: six primes to 47, below 100 000", factors(6, 47, 100_000), 8),
    ("Digits, base: three-digit multiples of 9", digits(n for n in THREE if n % 9 == 0), 6),
    ("Digits, base: three-digit multiples of 11", digits(n for n in THREE if n % 11 == 0), 6),
    ("Digits, base: three-digit multiples of 7", digits(n for n in THREE if n % 7 == 0), 6),
    ("Digits, base: three-digit multiples of 13", digits(n for n in THREE if n % 13 == 0), 6),
    ("Digits, four-digit multiples of 9", digits(n for n in FOUR if n % 9 == 0), 6),
    ("Digits, four-digit multiples of 11", digits(n for n in FOUR if n % 11 == 0), 6),
    ("Digits, four-digit multiples of 7", digits(n for n in FOUR if n % 7 == 0), 6),
    ("Digits, four-digit triangular numbers", digits(n * (n + 1) // 2 for n in range(1, 200)
                                                     if 1000 <= n * (n + 1) // 2 <= 9999), 6),
    ("Digits, four-digit squares", digits(n * n for n in range(32, 100)), 6),
    ("Digits, four-digit multiples of 13", digits(n for n in FOUR if n % 13 == 0), 6),
    ("Digits, four-digit primes", digits(n for n in FOUR if is_prime(n)), 6),
] + [(f"Numerals, {k} letters", NUMERALS[k], 5 if k == 4 else 4) for k in (4, 5, 6, 7, 8, 9, 10)]


def line(found, given):
    lost = sum(1 for f in found if f > given)
    return (f"{sum(found) / len(found):.2f} on average, {max(found)} at the most, "
            f"{lost} beyond the {given} attempts ({lost / len(found):.1%})")


if __name__ == "__main__":
    fast = "--fast" in sys.argv
    for name, rows, given in POOLS:
        if fast and len(rows) > 1300 and name.startswith("Factors"):
            continue
        plain, _ = measure(rows, hard=False)
        hard, fewest = measure(rows, hard=True)
        print(f"{name}: {len(rows)} numbers, {given} attempts")
        print(f"  as it comes: {line(plain, given)}; {sorted(Counter(plain).items())}")
        print(f"  in Hard: {line(hard, given)}; the fewest rows Hard left: {fewest}")
