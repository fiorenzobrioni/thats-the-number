"""The Riddle's base level, and the ways to mend it (PLANNING.md §4.9, Open 53 and 54).

The owner chose B (Open 54), which the reference now is. As Phase 1 built it, the base level hid 18 numbers and no other, every one a multiple of 3: its six
clues must each keep fewer numbers than before, at most 85% of them, the last exactly one, and with
the base level's clues only a multiple of 3 from 12 to 60, or 90, has six such clues to give. This
script plays the reference's generator (`tools/reference/games.py`) with the level changed in one
way at a time, the generator itself as it is, and measures over ten years of base dailies:

- the numbers hidden: how many different ones, from which to which, how often the most frequent and
  the least frequent comes, and the share that are multiples of 3;
- the reasoner of §4.9 (it keeps every clue shown and every direction given, and plays the middle
  number still standing): its attempts on average and at the most, and its losses;
- the directions alone (never reading a clue): the share of games they win, which says how much the
  clues are needed;
- the generator's draws, on average and at the most;
- the clues given most, and the first two clues (the ones shown at the start) given most.

Hidden numbers spread over 1 to 100, the directions alone win about 63% in six attempts whatever the
clues (six halvings find 63 numbers of 100) and about 31% in five: so the variants in five attempts.

A variant adds clues the higher levels already have (their ids, tests and sentences are §4.3's and
§7.9's, so nothing new is written), or gives fewer clues in all. Nothing here changes the reference:
the variant is a list of the catalog's clue kinds the base level may give, and a count of clues.

Run: python tools/measure/riddle_base.py (a few minutes; `--days N` for fewer).
"""
import collections
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "reference"))
sys.path.insert(0, os.path.dirname(__file__))
import daily_games  # noqa: E402
import games  # noqa: E402

DAYS = int(sys.argv[sys.argv.index("--days") + 1]) if "--days" in sys.argv else 3650

# The base level's own clue kinds (§4.3, tier 0): the part of an id before its colon.
BASE = {"even", "odd", "multiple:3", "multiple:5", "multiple:10", "digits", "last", "tens", "sum", "below",
        "above"}
NOT_MULTIPLE = {"not_multiple:3", "not_multiple:4", "not_multiple:5"}
PRIME = {"prime", "not_prime"}
DISTINCT = {"distinct", "repeated"}
MULTIPLES = {f"multiple:{k}" for k in (4, 6, 7, 8, 9, 11, 12)}

# (name, the clue kinds, the clues in all, the attempts)
VARIANTS = [
    ("as it was (Phase 1 as built): six clues, six attempts", BASE, 6, 6),
    ("five clues", BASE, 5, 6),
    ("six clues, and not a multiple of 3, 4, 5", BASE | NOT_MULTIPLE, 6, 6),
    ("six clues, and a prime or not", BASE | PRIME, 6, 6),
    ("six clues, and digits all different or not", BASE | DISTINCT, 6, 6),
    ("six clues, and the multiples to 12", BASE | MULTIPLES, 6, 6),
    ("six clues, and a prime or not, digits different or not", BASE | PRIME | DISTINCT, 6, 6),
    ("A: six clues, and not a multiple, a prime or not", BASE | NOT_MULTIPLE | PRIME, 6, 6),
    ("B: A in five attempts (the owner's choice, Open 54: the level since)", BASE | NOT_MULTIPLE | PRIME, 6, 5),
    ("six clues, and not a multiple of 3, 4, 5, in five attempts", BASE | NOT_MULTIPLE, 6, 5),
]

_ORIGINAL = games.catalog


def kind(clue_id):
    """The clue's kind as the variants name it: `multiple:3` keeps its k, `last:7` does not."""
    head, _, _ = clue_id.partition(":")
    return clue_id if head in ("multiple", "not_multiple") else head


def use(allowed, clues, attempts=6):
    """The base level given the clue kinds `allowed`, `clues` clues in all and `attempts` attempts."""
    def catalog(n, level):
        if level != "base":
            return _ORIGINAL(n, level)
        tier = games.RIDDLE_LEVELS["base"]["tier"]
        games.RIDDLE_LEVELS["base"]["tier"] = 2
        try:
            return [c for c in _ORIGINAL(n, "base") if kind(c[0]) in allowed]
        finally:
            games.RIDDLE_LEVELS["base"]["tier"] = tier
    games.catalog = catalog
    games.RIDDLE_LEVELS["base"]["clues"] = clues
    games.RIDDLE_LEVELS["base"]["attempts"] = attempts


def measure(name, allowed, clues, attempts):
    use(allowed, clues, attempts)
    hidden, draws, reasoner, alone = collections.Counter(), [], [], 0
    given, first = collections.Counter(), collections.Counter()
    for day in range(DAYS):
        n, ids, d = games.riddle_puzzle("base", games.seed("riddle", "daily", "base", day))
        hidden[n] += 1
        draws.append(d)
        reasoner.append(daily_games.play_riddle("base", n, ids, True))
        alone += daily_games.play_riddle("base", n, ids, False) > 0
        given.update(kind(c) for c in ids)
        first.update(kind(c) for c in ids[:2])
    won = [a for a in reasoner if a]
    least = min(hidden.values())
    print(f"\n{name}")
    print(f"  numbers hidden: {len(hidden)}, from {min(hidden)} to {max(hidden)}; the most frequent"
          f" {hidden.most_common(1)[0][1]} times, the least {least}; multiples of 3:"
          f" {sum(v for k, v in hidden.items() if k % 3 == 0) / DAYS:.0%} of the days")
    print(f"  never hidden: {sorted(set(range(1, 101)) - set(hidden))}")
    print(f"  the reasoner: {sum(won) / len(won):.2f} attempts on average, {max(won)} at the most,"
          f" {len(reasoner) - len(won)} lost; the directions alone win {alone / DAYS:.0%}")
    print(f"  draws: {sum(draws) / DAYS:.1f} on average, {max(draws)} at the most")
    print(f"  clues given most: {', '.join(f'{k} {v / DAYS:.0%}' for k, v in given.most_common(6))}")
    print(f"  the first two, most: {', '.join(f'{k} {v / DAYS:.0%}' for k, v in first.most_common(5))}")


def main():
    print(f"The Riddle's base level, {DAYS} days of dailies from {games.FIRST_DAILY}:"
          " 1 to 100, two clues at the start")
    for name, allowed, clues, attempts in VARIANTS:
        measure(name, allowed, clues, attempts)
    use(BASE | NOT_MULTIPLE | PRIME, 6, 5)


if __name__ == "__main__":
    main()
