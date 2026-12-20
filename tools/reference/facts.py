"""The number's card, as PLANNING.md §4.7 defines it: what is true of a number, said exactly.

The reference the Kotlin card is checked against (Phase 2): `:core:domain`'s tests walk every number
from 1 to 9999 and pin, for each fact, the count and the checksum this script prints, and the whole
card of the numbers it prints in full. Every fact is computed here a second way where one exists
(the Fibonacci numbers by their sequence, the squares by their roots, the divisors by trial over every
number below), so the two implementations do not share a mistake. If the two disagree, one of them
does not follow the plan: the plan is read again, and neither is corrected to agree with the other.
It reads nothing and needs nothing but Python 3.

`tools/measure/notebook.py` imports it to count what the cards say on the numbers the games end on.

Run: python tools/reference/facts.py
"""

WALK = 9999  # every fact is pinned from 1 to here; the games end on numbers up to 999


def divisors(n):
    """Every divisor of n, ascending, by trial over every number up to n: slow, and plainly right."""
    return [d for d in range(1, n + 1) if n % d == 0]


def prime_factors(n):
    """The prime factors with their repeats, ascending; 1 has none."""
    out, left, d = [], n, 2
    while left > 1:
        while left % d == 0:
            out.append(d)
            left //= d
        d += 1
    return out


def powers(factors):
    """The factors gathered as (prime, exponent), ascending: 360 is [(2, 3), (3, 2), (5, 1)]."""
    out = []
    for p in factors:
        if out and out[-1][0] == p:
            out[-1] = (p, out[-1][1] + 1)
        else:
            out.append((p, 1))
    return out


def _upto(limit, make):
    values, k = {}, 1
    while True:
        v = make(k)
        if v > limit:
            return values
        values.setdefault(v, k)
        k += 1


SQUARES = _upto(WALK, lambda k: k * k)  # value -> its root, 1 included
CUBES = _upto(WALK, lambda k: k * k * k)
TRIANGULAR = _upto(WALK, lambda k: k * (k + 1) // 2)  # value -> k, 1 + 2 + ... + k
POWERS_OF_TWO = {2 ** e: e for e in range(WALK.bit_length()) if 2 ** e <= WALK}  # value -> e: 1 is 2^0


def _fibonacci(limit):
    """1, 1, 2, 3, 5, 8..., each the sum of the two before it: value -> the two before it, from 2 on
    (2 is 1 + 1, 144 is 55 + 89). 1 has no two before it, and is the unit (§4.7)."""
    out, a, b = {}, 1, 1
    while a + b <= limit:
        out.setdefault(a + b, (a, b))
        a, b = b, a + b
    return out


FIBONACCI = _fibonacci(WALK)

ROMAN = [(1000, "M"), (900, "CM"), (500, "D"), (400, "CD"), (100, "C"), (90, "XC"), (50, "L"),
         (40, "XL"), (10, "X"), (9, "IX"), (5, "V"), (4, "IV"), (1, "I")]


def roman(n):
    """The numeral, in the standard subtractive form, for 1 to 3999; None past it."""
    if not 1 <= n <= 3999:
        return None
    out = ""
    for value, letters in ROMAN:
        while n >= value:
            out += letters
            n -= value
    return out


def card(n):
    """What the card says of n (§4.7), every fact with what shows it true.

    - `factors`: the prime factors with repeats; `divisors`, their `count` and `aliquot` (the sum of
      the divisors below n);
    - `kind`: "unit" (1), "prime" or "composite";
    - `square`, `cube`, `triangular`, `fibonacci`, `power_of_two`: the k that makes n so, or None.
      1 is each of them trivially (1 x 1, the first triangular, 2 to the 0), and the card lists none
      for it: its kind, the unit, says it (§4.7);
    - `abundance`: "perfect" (the divisors below add up to n), "abundant" (more), "deficient" (less);
    - `palindrome`: two digits at least, the same both ways;
    - `roman` and `binary`.
    """
    ds = divisors(n)
    aliquot = sum(ds) - n
    unit = n == 1
    return {
        "n": n,
        "factors": prime_factors(n),
        "divisors": ds,
        "count": len(ds),
        "aliquot": aliquot,
        "kind": "unit" if n == 1 else ("prime" if len(ds) == 2 else "composite"),
        "square": None if unit else SQUARES.get(n),
        "cube": None if unit else CUBES.get(n),
        "triangular": None if unit else TRIANGULAR.get(n),
        "fibonacci": None if unit else FIBONACCI.get(n),
        "power_of_two": None if unit else POWERS_OF_TWO.get(n),
        "abundance": "perfect" if aliquot == n else ("abundant" if aliquot > n else "deficient"),
        "palindrome": n >= 10 and str(n) == str(n)[::-1],
        "roman": roman(n),
        "binary": bin(n)[2:],
    }


FACTS = ("prime", "square", "cube", "triangular", "fibonacci", "power_of_two", "perfect", "abundant",
         "deficient", "palindrome")


def holds(c, fact):
    """Whether a fact of §4.7's list is true of the card c."""
    if fact == "prime":
        return c["kind"] == "prime"
    if fact in ("perfect", "abundant", "deficient"):
        return c["abundance"] == fact
    if fact == "palindrome":
        return c["palindrome"]
    return c[fact] is not None


def checksum(values):
    """The sum of (place + 1) times the value, over the numbers a fact holds for, in ascending order."""
    return sum((i + 1) * v for i, v in enumerate(values))


def text(c):
    """A card in one line, as the tests pin a few whole."""
    def power(p, e):
        return f"{p}^{e}" if e > 1 else str(p)
    parts = [
        f"{c['n']}: {c['kind']}",
        "factors " + (" * ".join(power(p, e) for p, e in powers(c["factors"])) or "-"),
        f"divisors {c['count']} (below it add up to {c['aliquot']}, {c['abundance']})",
    ]
    for fact in ("square", "cube", "triangular", "fibonacci", "power_of_two"):
        if c[fact] is not None:
            value = c[fact]
            parts.append(f"{fact} {value[0]} + {value[1]}" if fact == "fibonacci" else f"{fact} {value}")
    if c["palindrome"]:
        parts.append("palindrome")
    parts.append(f"roman {c['roman']}")
    parts.append(f"binary {c['binary']}")
    return ", ".join(parts)


SHOWN = (1, 2, 6, 12, 28, 36, 60, 64, 144, 360, 496, 729, 945, 997, 999, 1729, 3999, 4096, 6174, 8128)


def main():
    cards = [card(n) for n in range(1, WALK + 1)]
    print(f"The facts from 1 to {WALK}: how many numbers each holds for, the first, and the checksum")
    for limit in (999, WALK):
        print(f"\n  up to {limit}")
        for fact in FACTS:
            values = [c["n"] for c in cards[:limit] if holds(c, fact)]
            print(f"    {fact:13} {len(values):5}  first {values[:8]}  checksum {checksum(values)}")
    print(f"\n  divisors' counts summed to 999: {sum(c['count'] for c in cards[:999])}, to {WALK}: "
          f"{sum(c['count'] for c in cards)}")
    print(f"  aliquot sums summed to 999: {sum(c['aliquot'] for c in cards[:999])}, to {WALK}: "
          f"{sum(c['aliquot'] for c in cards)}")
    print(f"  the most divisors to 999: {max(c['count'] for c in cards[:999])}, at "
          f"{[c['n'] for c in cards[:999] if c['count'] == max(d['count'] for d in cards[:999])]}")
    print(f"  the longest numeral to 999: "
          f"{max((len(c['roman']), c['n'], c['roman']) for c in cards[:999])}")
    print("\nWhole cards")
    for n in SHOWN:
        print("  " + text(card(n)))


if __name__ == "__main__":
    main()
