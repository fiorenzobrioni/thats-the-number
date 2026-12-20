"""The guided first game's puzzle (PLANNING.md §4.17, Phase 3): which base Target forgives most.

The guided game is one fixed puzzle of the base pool (§4.2, §6.2), played by somebody who has never
seen the game, who should win it without reading a rule (§11, Phase 3's acceptance). A base puzzle
is two steps long; what makes one kind to a first hand is how many of the first steps it allows
keep the target one step away. This script walks the whole pool and measures, for every puzzle:

- `first`: the first steps the game plays (every pair of places, every base operation, the larger
  first; a subtraction of equals refused, as `apply` refuses it; a step by 1 counted, as the game
  plays it);
- `good`: those after which one more step reaches the target;
- `ways`: the distinct winning pairs of steps (a step written larger first, so 3 + 4 and 4 + 3 are
  one).

It prints the pool's spread, then the puzzles that suit a first game best: four different numbers
(no two tiles alike, no subtraction to zero to meet before its line), a target no larger than 30
(a sum a person sees), ordered by the share of good first steps, then by the ways. It reads
nothing and imports `tools/reference/games.py`, the rules the engine is pinned against.

Run: python tools/measure/guided.py
"""

import itertools
import statistics
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "reference"))
import games  # noqa: E402

OPS = games.TARGET_LEVELS["base"]["ops"]


def steps(numbers):
    """Every step the game plays on a table: (larger, op, smaller, result, the table after)."""
    out = []
    for i, j in itertools.combinations(range(len(numbers)), 2):
        a, b = numbers[i], numbers[j]
        rest = [numbers[k] for k in range(len(numbers)) if k not in (i, j)]
        for op in OPS:
            made = games.apply(max(a, b), op, min(a, b))
            if made is None:
                continue
            out.append((made[0], op, made[1], made[2], sorted(rest + [made[2]])))
    return out


def measure(numbers, target):
    first = steps(numbers)
    good = 0
    ways = set()
    for big, op, small, made, table in first:
        wins = [s for s in steps(table) if s[3] == target]
        if wins:
            good += 1
        for w in wins:
            ways.add(((big, op, small), (w[0], w[1], w[2])))
    return len(first), good, len(ways)


def main():
    pool = games.target_base_pool()
    rows = []
    for numbers, target in pool:
        first, good, ways = measure(numbers, target)
        rows.append((numbers, target, first, good, ways))
    shares = [good / first for _, _, first, good, _ in rows]
    print(f"Base pool: {len(rows)} puzzles")
    print(f"  share of first steps that keep the target one step away: "
          f"mean {statistics.mean(shares):.1%}, median {statistics.median(shares):.1%}, "
          f"max {max(shares):.1%}, min {min(shares):.1%}")
    one_good = sum(1 for _, _, _, good, _ in rows if good == 1)
    print(f"  puzzles with a single good first step: {one_good} ({one_good / len(rows):.1%})")

    fit = [r for r in rows if len(set(r[0])) == 4 and r[1] <= 30]
    fit.sort(key=lambda r: (-r[3] / r[2], -r[4], r[1], r[0]))
    print(f"\nFour different numbers, a target up to 30: {len(fit)} puzzles. The twenty kindest:")
    print("  numbers        target  good/first  share  ways  a shortest way")
    for numbers, target, first, good, ways in fit[:20]:
        way = games.shortest(numbers, target, 2, OPS)
        print(f"  {str(numbers):14} {target:6}  {good:4}/{first:<5}  {good / first:5.1%}  {ways:4}  "
              f"{games.way_text(way)}")


if __name__ == "__main__":
    main()
