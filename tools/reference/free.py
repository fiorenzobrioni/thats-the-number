"""Free play's levels, pools and orders, as PLANNING.md §4.13 and §6.6 propose them (Phase 2).

The reference the Kotlin engine is checked against, as daily.py is the daily's: `:core:domain`'s
tests pin the values this script prints (each level's pools with their counts, ends, first numbers
and checksums; the first free games of each script at each level). It follows the plan as written
in Phase 2's planning session, on the proposals of Open 17 to 20: a proposal the owner changes is
changed here first, and the tests after it. It reads nothing and needs nothing but Python 3.

Run: python tools/reference/free.py
"""

import itertools
import math

from daily import POOLS, checksum, is_prime, roman, shuffled


def primes_to(n):
    return [p for p in range(2, n + 1) if is_prime(p)]


def products(primes, count, below=None):
    return sorted(n for n in (math.prod(c) for c in itertools.combinations_with_replacement(primes, count))
                  if below is None or n < below)


THREE_DIGITS = range(100, 1000)
FOUR_DIGITS = range(1000, 10000)

# (script, level) -> list of (name, seed, pool); a level of Digits has one pool a family, in the
# week's order, and its free games take them in turn. The seeds are arbitrary, written out, and
# frozen with the orders: none is a daily's, so free play never walks a daily's order.
LEVELS = {
    ("factors", "base"): [("four primes to 11", 111, products(primes_to(11), 4))],
    ("factors", "intermediate"): [("the daily's", 112, POOLS["factors"][1])],
    ("factors", "advanced"): [("six primes to 47, below 100 000", 113, products(primes_to(47), 6, 100_000))],
    ("digits", "base"): [
        ("multiples of 9", 211, [n for n in THREE_DIGITS if n % 9 == 0]),
        ("multiples of 11", 212, [n for n in THREE_DIGITS if n % 11 == 0]),
        ("multiples of 7", 213, [n for n in THREE_DIGITS if n % 7 == 0]),
        ("multiples of 13", 214, [n for n in THREE_DIGITS if n % 13 == 0]),
    ],
    ("digits", "intermediate"): [
        (name.split("/")[1], 221 + i, POOLS[name][1])
        for i, name in enumerate([
            "digits/multiples of 9", "digits/multiples of 11", "digits/multiples of 7", "digits/triangular",
            "digits/squares", "digits/multiples of 13", "digits/primes",
        ])
    ],
    ("digits", "advanced"): [
        ("multiples of 7", 231, POOLS["digits/multiples of 7"][1]),
        ("multiples of 13", 232, POOLS["digits/multiples of 13"][1]),
        ("primes", 233, POOLS["digits/primes"][1]),
    ],
    ("numerals", "base"): [("four letters", 311, [n for n in range(1, 4000) if len(roman(n)) == 4])],
    ("numerals", "intermediate"): [("the daily's", 312, POOLS["numerals"][1])],
    ("numerals", "advanced"): [("eight and nine letters", 313, [n for n in range(1, 4000) if len(roman(n)) in (8, 9)])],
}
ORDERS = {key: [(name, shuffled(pool, seed)) for name, seed, pool in pools] for key, pools in LEVELS.items()}


def free(script, level, n):
    """The n-th free game (from 0) of a script at a level: its family in Digits, and its number."""
    pools = ORDERS[(script, level)]
    name, order = pools[n % len(pools)]
    return name, order[(n // len(pools)) % len(order)]


def spelled(script, number):
    if script == "numerals":
        return roman(number)
    if script == "factors":
        out, left = [], number
        for p in primes_to(47):
            while left % p == 0:
                out.append(p)
                left //= p
        return " x ".join(map(str, out))
    return str(number)


if __name__ == "__main__":
    for (script, level), pools in ORDERS.items():
        for name, order in pools:
            print(f"{script}/{level}/{name}: {len(order)} numbers, from {min(order)} to {max(order)}; "
                  f"order starts {order[:5]}; checksum {checksum(order)}")
    print()
    for (script, level) in ORDERS:
        games = [free(script, level, n) for n in range(8)]
        print(f"{script}/{level}, the first free games: "
              + "; ".join(f"{number} = {spelled(script, number)}" + (f" ({name})" if script == "digits" else "")
                          for name, number in games))
