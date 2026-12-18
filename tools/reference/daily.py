"""The daily's pools, orders and numbers, as PLANNING.md §4.6 and §6 define them.

The reference the Kotlin engine is checked against: `:core:domain`'s tests pin the values this
script prints (the generator's first outputs, each pool's count, the first numbers of each
order, each order's checksum, the three numbers of a few dates). If the two disagree, one of
them does not follow the plan. It reads nothing and needs nothing but Python 3.

Run: python tools/reference/daily.py
"""

import datetime
import itertools
import math

MASK = (1 << 64) - 1
FIRST_DAILY = datetime.date(2026, 12, 18)


class SeededRandom:
    """SplitMix64. `next_int(bound)` takes the high 32 bits, times the bound, shifted down."""

    def __init__(self, seed):
        self.state = seed & MASK

    def next(self):
        self.state = (self.state + 0x9E3779B97F4A7C15) & MASK
        z = self.state
        z = ((z ^ (z >> 30)) * 0xBF58476D1CE4E5B9) & MASK
        z = ((z ^ (z >> 27)) * 0x94D049BB133111EB) & MASK
        return z ^ (z >> 31)

    def next_int(self, bound):
        return ((self.next() >> 32) * bound) >> 32


def shuffled(pool, seed):
    """Fisher-Yates from the last place down, over the pool in ascending order."""
    order = sorted(pool)
    rnd = SeededRandom(seed)
    for i in range(len(order) - 1, 0, -1):
        j = rnd.next_int(i + 1)
        order[i], order[j] = order[j], order[i]
    return order


def checksum(order):
    """h = h * 31 + value over the order, from 17, as a Kotlin Long (wrapping, signed)."""
    h = 17
    for value in order:
        h = (h * 31 + value) & MASK
    return h - (1 << 64) if h >> 63 else h


def is_prime(n):
    return n > 1 and all(n % q for q in range(2, math.isqrt(n) + 1))


def roman(n):
    out = ""
    for value, letters in [(1000, "M"), (900, "CM"), (500, "D"), (400, "CD"), (100, "C"), (90, "XC"),
                           (50, "L"), (40, "XL"), (10, "X"), (9, "IX"), (5, "V"), (4, "IV"), (1, "I")]:
        while n >= value:
            out += letters
            n -= value
    return out


FACTORS_KEYS = [2, 3, 5, 7, 11, 13, 17, 19, 23]
FACTORS_BELOW = 100_000  # the daily hides a number of five digits at the most (PLANNING §15, Open 14)
FOUR_DIGITS = range(1000, 10000)

# name -> (seed, pool). The seeds are arbitrary and frozen with the orders.
POOLS = {
    "factors": (101, [n for n in (math.prod(c) for c in itertools.combinations_with_replacement(FACTORS_KEYS, 5))
                      if n < FACTORS_BELOW]),
    "digits/multiples of 9": (201, [n for n in FOUR_DIGITS if n % 9 == 0]),
    "digits/multiples of 11": (202, [n for n in FOUR_DIGITS if n % 11 == 0]),
    "digits/multiples of 7": (203, [n for n in FOUR_DIGITS if n % 7 == 0]),
    "digits/triangular": (204, [n * (n + 1) // 2 for n in range(1, 200) if 1000 <= n * (n + 1) // 2 <= 9999]),
    "digits/squares": (205, [n * n for n in range(32, 100)]),
    "digits/multiples of 13": (206, [n for n in FOUR_DIGITS if n % 13 == 0]),
    "digits/primes": (207, [n for n in FOUR_DIGITS if is_prime(n)]),
    "numerals": (301, [n for n in range(1, 4000) if 5 <= len(roman(n)) <= 7]),
}
# Monday first, as java.time's DayOfWeek.
WEEK = ["digits/multiples of 9", "digits/multiples of 11", "digits/multiples of 7", "digits/triangular",
        "digits/squares", "digits/multiples of 13", "digits/primes"]
ORDERS = {name: shuffled(pool, seed) for name, (seed, pool) in POOLS.items()}


def daily(date):
    day = (date - FIRST_DAILY).days
    factors = ORDERS["factors"]
    numerals = ORDERS["numerals"]
    family = WEEK[date.weekday()]
    digits = ORDERS[family]
    return {
        "number": day + 1,
        "factors": factors[day % len(factors)],
        "digits": (family.split("/")[1], digits[(day // 7) % len(digits)]),
        "numerals": numerals[day % len(numerals)],
    }


def factorisation(n):
    out = []
    for p in FACTORS_KEYS:
        while n % p == 0:
            out.append(p)
            n //= p
    return out


if __name__ == "__main__":
    rnd = SeededRandom(0)
    print("SeededRandom(0).next():", ", ".join(f"0x{rnd.next():016X}" for _ in range(4)))
    rnd = SeededRandom(101)
    print("SeededRandom(101).next_int(803):", [rnd.next_int(803) for _ in range(5)])
    print()
    for name, order in ORDERS.items():
        print(f"{name}: {len(order)} numbers, from {min(order)} to {max(order)}; "
              f"order starts {order[:5]}; checksum {checksum(order)}")
    print()
    for offset in (0, 1, 2, 3, 4, 5, 6, 7, 14, 365, 803, 1653):
        date = FIRST_DAILY + datetime.timedelta(days=offset)
        d = daily(date)
        print(f"{date} ({date.strftime('%a')}) #{d['number']}: factors {d['factors']} = "
              f"{' x '.join(map(str, factorisation(d['factors'])))}; digits {d['digits'][1]} ({d['digits'][0]}); "
              f"numerals {d['numerals']} = {roman(d['numerals'])}")
