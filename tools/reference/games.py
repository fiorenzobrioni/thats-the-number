"""Target and Riddle, the daily's two games, as PLANNING.md §4 and §6 define them.

The reference the Kotlin engine is checked against: `:core:domain`'s tests pin the values this
script prints (the generator's first outputs, the puzzles of a few dates and of the first free
games of every level, the clues each riddle is given, the shortest way to each target). If the two
disagree, one of them does not follow the plan: the plan is read again, and neither is corrected
to agree with the other. It reads nothing and needs nothing but Python 3.

What §6.3 fixes for good from 1.0.0 it prints whole, as checksums: the Riddle's catalog for every
number of every range, ten years of days and the first thousand free games of every level that is
generated. From 1.0.0 neither this script nor the engine may print another value.

`tools/measure/daily_games.py` imports it to measure what each level asks.

Run: python tools/reference/games.py (a minute on four cores)
"""

import datetime
import math
import zlib
from multiprocessing import Pool

MASK = (1 << 64) - 1
FIRST_DAILY = datetime.date(2026, 12, 18)  # PLANNING §4.5: #1, never moved
LEVELS = ("base", "intermediate", "advanced")


class SeededRandom:
    """SplitMix64 (§4.5). `next_int(bound)` takes the high 32 bits, times the bound, shifted down."""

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

    def shuffle(self, values):
        """Fisher-Yates from the last place down (§4.5), on a copy."""
        out = list(values)
        for i in range(len(out) - 1, 0, -1):
            j = self.next_int(i + 1)
            out[i], out[j] = out[j], out[i]
        return out


# The seeds (§6.1): a game at a level has one base for its dailies and one for its free games.
# A puzzle's seed is the base times 2^32 plus the day (a daily) or plus n (the n-th free game).
SEEDS = {
    ("target", "daily"): {"base": 401, "intermediate": 402, "advanced": 403},
    ("target", "free"): {"base": 411, "intermediate": 412, "advanced": 413},
    ("riddle", "daily"): {"base": 501, "intermediate": 502, "advanced": 503},
    ("riddle", "free"): {"base": 511, "intermediate": 512, "advanced": 513},
}


def seed(game, mode, level, index):
    return (SEEDS[(game, mode)][level] << 32) + index


# ---------------------------------------------------------------------------------------------
# Target (§4.2)

PLUS, MINUS, TIMES, DIVIDED = "+", "-", "*", "/"
OPERATIONS = (PLUS, MINUS, TIMES, DIVIDED)  # the order the search tries them in

TARGET_LEVELS = {
    # small: how many, from, to; big: how many, from which; operations; steps drawn; targets;
    # fewest steps: no shorter way may exist.
    "base": dict(small=(4, 1, 9), big=(0, ()), ops=(PLUS, MINUS, TIMES), steps=(2, 2),
                 targets=(11, 60), fewest=2),
    "intermediate": dict(small=(4, 1, 10), big=(1, (10, 15, 20, 25)), ops=OPERATIONS, steps=(3, 3),
                         targets=(40, 200), fewest=3),
    "advanced": dict(small=(4, 1, 10), big=(2, (25, 50, 75, 100)), ops=OPERATIONS, steps=(3, 4),
                     targets=(101, 999), fewest=3),
}


def apply(a, op, b):
    """Two numbers and an operation, the larger first for a subtraction and a division.

    The result, or None where the game refuses it: a subtraction that makes zero, a division that
    is not exact. Never a number below 1.
    """
    if op in (MINUS, DIVIDED) and b > a:
        a, b = b, a
    if op == PLUS:
        return a, b, a + b
    if op == TIMES:
        return a, b, a * b
    if op == MINUS:
        return (a, b, a - b) if a > b else None
    return (a, b, a // b) if a % b == 0 else None


def _search(numbers, target, depth, ops, seen):
    """Depth-first over ascending lists, pairs in index order, the operations in their order."""
    n = len(numbers)
    for i in range(n):
        for j in range(i + 1, n):
            small, large = numbers[i], numbers[j]
            rest = numbers[:i] + numbers[i + 1:j] + numbers[j + 1:]
            for op in ops:
                if op in (TIMES, DIVIDED) and small == 1:
                    continue
                made = apply(large, op, small)
                if made is None:
                    continue
                step = (made[0], op, made[1], made[2])
                if made[2] == target:
                    return [step]
                if depth > 1:
                    after = tuple(sorted(rest + (made[2],)))
                    key = (depth, after)
                    if key in seen:
                        continue
                    seen.add(key)
                    tail = _search(after, target, depth - 1, ops, seen)
                    if tail is not None:
                        return [step] + tail
    return None


def shortest(numbers, target, most, ops):
    """A shortest way to the target in `most` steps at the most, or None: §4.2's search."""
    if target in numbers:
        return []
    numbers = tuple(sorted(numbers))
    for depth in range(1, min(most, len(numbers) - 1) + 1):
        found = _search(numbers, target, depth, ops, set())
        if found is not None:
            return found
    return None


_BASE_POOL = None


def target_base_pool():
    """Every base puzzle (§4.2, §6.2): four numbers from 1 to 9 in ascending order and a target from
    11 to 60 that is not one of them, reached in two steps and not in one, ordered by the numbers
    and then the target."""
    global _BASE_POOL
    if _BASE_POOL is None:
        import itertools
        c = TARGET_LEVELS["base"]
        pool = []
        for numbers in itertools.combinations_with_replacement(range(1, 10), 4):
            for target in range(c["targets"][0], c["targets"][1] + 1):
                if target in numbers or shortest(numbers, target, 1, c["ops"]) is not None:
                    continue
                if shortest(numbers, target, 2, c["ops"]) is not None:
                    pool.append((list(numbers), target))
        _BASE_POOL = pool
    return _BASE_POOL


def target_puzzle(level, puzzle_seed):
    """§4.2's generator, for the intermediate and advanced levels.

    Returns (numbers as shown, target, a shortest way, draws taken)."""
    c = TARGET_LEVELS[level]
    rnd = SeededRandom(puzzle_seed)
    count, low, high = c["small"]
    big_count, bigs = c["big"]
    draws = 0
    while True:
        draws += 1
        small = sorted(low + rnd.next_int(high - low + 1) for _ in range(count))
        big = sorted(rnd.shuffle(bigs)[:big_count])
        numbers = small + big
        order = rnd.shuffle(numbers)
        steps = c["steps"][0] + rnd.next_int(c["steps"][1] - c["steps"][0] + 1)
        made = order.pop()
        good = True
        for _ in range(steps):
            other = order.pop()
            op = c["ops"][rnd.next_int(len(c["ops"]))]
            if op in (TIMES, DIVIDED) and min(made, other) == 1:
                good = False
                break
            step = apply(made, op, other)
            if step is None or step[2] < 2:
                good = False
                break
            made = step[2]
        if not good or not (c["targets"][0] <= made <= c["targets"][1]) or made in numbers:
            continue
        if shortest(numbers, made, c["fewest"] - 1, c["ops"]) is not None:
            continue
        way = shortest(numbers, made, c["steps"][1], c["ops"])
        return numbers, made, way, draws


def target_daily(level, day):
    """A day's Target at a level (§4.5): the base level's frozen order, the generator above it."""
    return _target(level, "daily", day)


def target_free(level, n):
    """The n-th free Target at a level (§4.6), counted from 0."""
    return _target(level, "free", n)


def _target(level, mode, index):
    if level == "base":
        pool = target_base_pool()
        order = SeededRandom(SEEDS[("target", mode)]["base"]).shuffle(range(len(pool)))
        numbers, target = pool[order[index % len(pool)]]
        return numbers, target, shortest(numbers, target, 2, TARGET_LEVELS["base"]["ops"]), 1
    return target_puzzle(level, seed("target", mode, level, index))


def pool_checksum(pool):
    """The sum over the pool of (place + 1) times the puzzle written as one number, its four digits
    then its target: what a test pins so that the whole pool, in its order, is checked."""
    total = 0
    for i, (numbers, target) in enumerate(pool):
        a, b, c, d = numbers
        total += (i + 1) * ((((a * 10 + b) * 10 + c) * 10 + d) * 100 + target)
    return total


def order_checksum(order):
    """The sum over an order of (place + 1) times what stands there."""
    return sum((i + 1) * v for i, v in enumerate(order))


def way_text(way):
    signs = {PLUS: "+", MINUS: "-", TIMES: "x", DIVIDED: "/"}
    return "; ".join(f"{a} {signs[op]} {b} = {r}" for a, op, b, r in way)


# ---------------------------------------------------------------------------------------------
# Riddle (§4.3)

RIDDLE_LEVELS = {
    # the range, attempts, clues shown at the start, clues in all, the clues' tier
    # The base level: five attempts and, beside its tier's clues, "not a multiple" and "a prime or
    # not" (Open 53 and 54): with its tier's alone, only 18 numbers had six clues to give.
    "base": dict(low=1, high=100, attempts=5, start=2, clues=6, tier=0),
    "intermediate": dict(low=1, high=200, attempts=5, start=1, clues=5, tier=1),
    "advanced": dict(low=100, high=999, attempts=5, start=1, clues=5, tier=2),
}


def is_prime(x):
    return x > 1 and all(x % q for q in range(2, math.isqrt(x) + 1))


def is_square(x):
    return x > 1 and math.isqrt(x) ** 2 == x


def is_cube(x):
    c = round(x ** (1 / 3))
    return x > 1 and any((c + d) ** 3 == x for d in (-1, 0, 1))


def is_triangular(x):
    return math.isqrt(8 * x + 1) ** 2 == 8 * x + 1


def divisor_count(x):
    return sum(1 for d in range(1, x + 1) if x % d == 0)


def digit_sum(x):
    return sum(int(c) for c in str(x))


def is_palindrome(x):
    return x >= 10 and str(x) == str(x)[::-1]


def distinct_digits(x):
    return len(set(str(x))) == len(str(x))


def catalog(n, level):
    """Every clue true of n at the level, in the catalog's order (§4.3's table).

    A clue is (id, group, test): its id is what is stored (§5), its group limits how many of its
    kind one riddle is given. A clue of a tier is given at that level and the ones above; one marked
    `at_base` is given at the base level too (Open 54).
    """
    c = RIDDLE_LEVELS[level]
    out = []

    def add(tier, group, clue_id, test, at_base=False):
        if (tier <= c["tier"] or (at_base and level == "base")) and test(n):
            out.append((clue_id, group, test))

    add(0, "parity", "even" if n % 2 == 0 else "odd", lambda x, p=n % 2: x % 2 == p)
    for k in (3, 4, 5, 6, 7, 8, 9, 10, 11, 12):
        add(0 if k in (3, 5, 10) else 1, "multiple", f"multiple:{k}", lambda x, k=k: x % k == 0)
    for k in (3, 4, 5):
        add(2, "multiple", f"not_multiple:{k}", lambda x, k=k: x % k != 0, at_base=True)
    add(0, "digits", f"digits:{len(str(n))}", lambda x, d=len(str(n)): len(str(x)) == d)
    if n >= 10:
        add(0, "last", f"last:{n % 10}", lambda x, d=n % 10: x >= 10 and x % 10 == d)
        add(0, "tens", f"tens:{n // 10 % 10}", lambda x, d=n // 10 % 10: x >= 10 and x // 10 % 10 == d)
    if n >= 100:
        add(1, "hundreds", f"hundreds:{n // 100}", lambda x, d=n // 100: x >= 100 and x // 100 == d)
    if n >= 10:
        add(0, "sum", f"sum:{digit_sum(n)}", lambda x, s=digit_sum(n): x >= 10 and digit_sum(x) == s)
    for v in range(10 * (c["low"] // 10 + 1), c["high"], 10):
        if n < v:
            add(0, "bound", f"below:{v}", lambda x, v=v: x < v)
        elif n > v:
            add(0, "bound", f"above:{v}", lambda x, v=v: x > v)
    add(1, "prime", "prime" if is_prime(n) else "not_prime", lambda x, p=is_prime(n): is_prime(x) == p,
        at_base=True)
    add(1, "square", "square", is_square)
    add(2, "cube", "cube", is_cube)
    add(2, "divisors", f"divisors:{divisor_count(n)}", lambda x, d=divisor_count(n): divisor_count(x) == d)
    add(2, "triangular", "triangular", is_triangular)
    add(1, "palindrome", "palindrome", is_palindrome)
    if n >= 10:
        d = distinct_digits(n)
        add(1, "distinct", "distinct" if d else "repeated", lambda x, d=d: x >= 10 and distinct_digits(x) == d)
    return out


def _farther(kept, left, cand):
    """How far a clue keeping `kept` of `cand` with `left` clues to come is from the ideal, as a
    fraction (numerator, denominator) >= 1: kept^left against cand^(left-1), exact integers."""
    a, b = kept ** left, cand ** (left - 1)
    return (a, b) if a >= b else (b, a)


def riddle_puzzle(level, puzzle_seed):
    """§4.3's generator. Returns (n, the clue ids in the order they are given, draws taken)."""
    c = RIDDLE_LEVELS[level]
    rnd = SeededRandom(puzzle_seed)
    everything = list(range(c["low"], c["high"] + 1))
    total = c["clues"]
    draws = 0
    while True:
        draws += 1
        n = c["low"] + rnd.next_int(c["high"] - c["low"] + 1)
        clues = catalog(n, level)
        cand = everything
        given, used_groups = [], {}
        good = True
        for s in range(total):
            last = s == total - 1
            left = total - s
            options = []
            for clue_id, group, test in clues:
                if clue_id in given or used_groups.get(group, 0) >= (2 if group == "multiple" else 1):
                    continue
                kept = [x for x in cand if test(x)]
                if last:
                    if len(kept) != 1:
                        continue
                elif len(kept) < 2 or 20 * len(kept) > 17 * len(cand):
                    continue
                options.append((clue_id, group, kept))
            if not options:
                good = False
                break
            # Nearest the ideal first; the catalog's order breaks a tie (a stable sort).
            def nearness(o):
                num, den = _farther(len(o[2]), left, len(cand))
                return _Fraction(num, den)
            options.sort(key=nearness)
            chosen = options[rnd.next_int(min(3, len(options)))]
            given.append(chosen[0])
            used_groups[chosen[1]] = used_groups.get(chosen[1], 0) + 1
            cand = chosen[2]
        if good:
            return n, given, draws


class _Fraction:
    """Compares num/den exactly, by cross-multiplying, as the Kotlin code does with BigInteger."""

    def __init__(self, num, den):
        self.num, self.den = num, den

    def __lt__(self, other):
        return self.num * other.den < other.num * self.den


def clue_test(clue_id):
    """A stored clue id read back as its test (§5): what the page and the reasoner apply."""
    kind, _, value = clue_id.partition(":")
    v = int(value) if value else None
    return {
        "even": lambda x: x % 2 == 0,
        "odd": lambda x: x % 2 == 1,
        "multiple": lambda x: x % v == 0,
        "not_multiple": lambda x: x % v != 0,
        "digits": lambda x: len(str(x)) == v,
        "last": lambda x: x >= 10 and x % 10 == v,
        "tens": lambda x: x >= 10 and x // 10 % 10 == v,
        "hundreds": lambda x: x >= 100 and x // 100 == v,
        "sum": lambda x: x >= 10 and digit_sum(x) == v,
        "below": lambda x: x < v,
        "above": lambda x: x > v,
        "prime": is_prime,
        "not_prime": lambda x: not is_prime(x),
        "square": is_square,
        "cube": is_cube,
        "divisors": lambda x: divisor_count(x) == v,
        "triangular": is_triangular,
        "palindrome": is_palindrome,
        "distinct": lambda x: x >= 10 and distinct_digits(x),
        "repeated": lambda x: x >= 10 and not distinct_digits(x),
    }[kind]


# ---------------------------------------------------------------------------------------------

# What §6.3 fixes, whole (Phase 6, step 6)

DAYS = 3650
FREE = 1000


def checksum(lines):
    """CRC-32 of the lines joined by a newline, as the frozen files' (tools/reference/slide.py)."""
    return zlib.crc32("\n".join(lines).encode("ascii"))


def catalog_lines(level):
    """A line a number of the level's range: the number, then its catalog's ids in their order."""
    c = RIDDLE_LEVELS[level]
    return [f"{n}: {' '.join(clue_id for clue_id, _, _ in catalog(n, level))}" for n in range(c["low"], c["high"] + 1)]


def puzzle_line(asked):
    """A puzzle on a line: "5 5 5 7 15 = 93", or "50: even above:40 …"."""
    game, mode, level, index = asked
    if game == "target":
        numbers, target, _, _ = _target(level, mode, index)
        return f"{' '.join(map(str, numbers))} = {target}"
    n, clues, _ = riddle_puzzle(level, seed("riddle", mode, level, index))
    return f"{n}: {' '.join(clues)}"


def generated():
    """The levels with a generator: Target's base level is a pool, pinned by its own checksums."""
    return [(game, level) for game in ("target", "riddle") for level in LEVELS if (game, level) != ("target", "base")]


# ---------------------------------------------------------------------------------------------

DATES = [FIRST_DAILY + datetime.timedelta(days=d) for d in (0, 1, 2, 13, 14, 365, 1000)]


def main():
    rnd = SeededRandom(0)
    print("SeededRandom(0), first outputs:", ", ".join(hex(rnd.next()) for _ in range(3)))
    pool = target_base_pool()
    print(f"Target's base pool: {len(pool)} puzzles, from {pool[0]} to {pool[-1]}")
    print(f"  its checksum: {pool_checksum(pool)}")
    for mode in ("daily", "free"):
        order = SeededRandom(SEEDS[("target", mode)]["base"]).shuffle(range(len(pool)))
        print(f"  its {mode} order: {order[:5]}..., its checksum: {order_checksum(order)}")
    for date in DATES:
        day = (date - FIRST_DAILY).days
        print(f"\n{date.isoformat()} #{day + 1}")
        for level in LEVELS:
            numbers, target, way, _ = target_daily(level, day)
            print(f"  target {level:12} {numbers} -> {target}   [{way_text(way)}]")
        for level in LEVELS:
            n, clues, _ = riddle_puzzle(level, seed("riddle", "daily", level, day))
            print(f"  riddle {level:12} {n}: {' '.join(clues)}")
    print("\nFree play, the first three games of each level")
    for level in LEVELS:
        for k in range(3):
            numbers, target, way, _ = target_free(level, k)
            print(f"  target {level:12} n={k} {numbers} -> {target}   [{way_text(way)}]")
    for level in LEVELS:
        for k in range(3):
            n, clues, _ = riddle_puzzle(level, seed("riddle", "free", level, k))
            print(f"  riddle {level:12} n={k} {n}: {' '.join(clues)}")
    print("\nThe help: a shortest way from a position a player can reach")
    for numbers, target, ops in [((3, 4, 6, 1), 24, OPERATIONS), ((75, 50, 2, 3, 8, 7), 812, OPERATIONS),
                                 ((25, 2, 7), 1, OPERATIONS), ((5, 5), 7, OPERATIONS)]:
        way = shortest(numbers, target, len(numbers) - 1, ops)
        print(f"  {numbers} -> {target}: {way_text(way) if way is not None else 'none'}")
    print("\nThe Riddle's catalog, a line a number, checksums")
    for level in LEVELS:
        lines = catalog_lines(level)
        print(f"  {level:12} {len(lines)} numbers: {checksum(lines)}")
    print(f"\nThe generators, a line a puzzle, checksums: {DAYS} days, and {FREE} free games")
    with Pool() as pool:
        for game, level in generated():
            for mode, count in (("daily", DAYS), ("free", FREE)):
                lines = pool.map(puzzle_line, [(game, mode, level, i) for i in range(count)], chunksize=25)
                print(f"  {game} {level:12} {mode:5} {checksum(lines)}, the last: {lines[-1]}")


if __name__ == "__main__":
    main()
