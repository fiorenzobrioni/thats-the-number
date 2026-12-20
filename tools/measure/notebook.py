"""What the Notebook and the number's card will hold (PLANNING.md §4.7, §4.14, Open 8, Open 47 to 52).

Ten years of dailies of every level (3650 days from the first), through `tools/reference/games.py`,
and the cards through `tools/reference/facts.py`:

- The numbers the games end on: Target's target, the Riddle's hidden number, at each level; how many
  different ones ten years give.
- A player who plays both games of every day at one level (the intermediate is the level until
  changed), or all six: how many numbers their Notebook holds after a month, a year, ten; on which
  day it reaches a hundred (the vision's milestone); on which day every number from 1 to 100 is in
  it; and the share of a year's games that end on a number already met.
- What the cards say on those numbers: the share of the games whose number is prime, a square, a
  cube, triangular, a Fibonacci number, a power of two, perfect, abundant, a palindrome, and the
  share with nothing to say past its factors and divisors.
- How often a number with a note would end a game, for Open 8's candidates (`NOTED`).

Free play is left out: a free game's number comes from its count, not the date, and a player who
plays it meets more numbers sooner than these figures say.

Run: python tools/measure/notebook.py (about two minutes; `--days N` for fewer).
"""
import collections
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "reference"))
import facts  # noqa: E402
import games  # noqa: E402

GOALS = (50, 60, 70, 80, 90, 95, 100)  # Open 55: how many numbers the milestone could ask
DAYS = int(sys.argv[sys.argv.index("--days") + 1]) if "--days" in sys.argv else 3650

# Open 8's candidates: numbers up to 999 with a story (PLANNING §15). A proposal, not a promise.
NOTED = (6, 8, 9, 10, 11, 12, 15, 17, 25, 26, 28, 30, 36, 37, 55, 60, 64, 70, 81, 89, 113, 127,
         144, 153, 163, 196, 210, 216, 220, 233, 256, 284, 360, 365, 370, 371, 407, 495, 496, 541, 561,
         641, 666, 720, 729, 945, 987, 997, 100, 120)



def numbers_of_day(day):
    """The six numbers a day ends on: (game, level) -> number."""
    out = {}
    for level in games.LEVELS:
        out[("target", level)] = games.target_daily(level, day)[1]
        out[("riddle", level)] = games.riddle_puzzle(level, games.seed("riddle", "daily", level, day))[0]
    return out


def free_of_day(d, per_day, level):
    """The numbers of a player's free games of day d: `per_day` of each game at `level`, in their count."""
    out = []
    for k in range(d * per_day, (d + 1) * per_day):
        out.append(games.target_free(level, k)[1])
        out.append(games.riddle_puzzle(level, games.seed("riddle", "free", level, k))[0])
    return out


def play(days, keys, free=None):
    """A player who plays the games `keys` of every day, and `free[d]` besides: the notebook's growth."""
    met, first_hundred, hundred_on, all_hundred_on, again = set(), set(), None, None, collections.Counter()
    sizes, reached = {}, {}
    for d, day in enumerate(days):
        for n in [day[key] for key in keys] + (free[d] if free else []):
            year = d // 365
            again[(year, n in met)] += 1
            met.add(n)
            if n <= 100:
                first_hundred.add(n)
        if hundred_on is None and len(met) >= 100:
            hundred_on = d + 1
        if all_hundred_on is None and len(first_hundred) == 100:
            all_hundred_on = d + 1
        if d + 1 in (30, 365, 3650):
            sizes[d + 1] = len(met)
        for goal in GOALS:
            if goal not in reached and len(met) >= goal:
                reached[goal] = d + 1
    return sizes, hundred_on, all_hundred_on, again, reached


def main():
    days = [numbers_of_day(d) for d in range(DAYS)]
    print(f"made {DAYS} days", flush=True)
    print(f"{DAYS} days of dailies from {games.FIRST_DAILY}")

    print("\nThe numbers the games end on, by game and level: how many different, the smallest, the largest")
    for game in ("target", "riddle"):
        for level in games.LEVELS:
            values = [day[(game, level)] for day in days]
            print(f"  {game:6} {level:12} {len(set(values)):4} different, from {min(values)} to {max(values)}")

    print("\nA player's Notebook: its size after 30, 365 and 3650 days; the day it holds 100; the day"
          " every number from 1 to 100 is in it; a year's games ending on a number already met")
    plans = {f"both games, {level}": [("target", level), ("riddle", level)] for level in games.LEVELS}
    plans["all six"] = [(g, lv) for g in ("target", "riddle") for lv in games.LEVELS]
    plays = {name: (keys, None) for name, keys in plans.items()}
    for level in ("base", "intermediate"):
        free = [free_of_day(d, 2, level) for d in range(DAYS)]
        plays[f"both, {level}, 2 free of each"] = ([("target", level), ("riddle", level)], free)
    for name, (keys, free) in plays.items():
        sizes, hundred_on, all_hundred_on, again, reached = play(days, keys, free)
        first_year = again[(0, True)] / (again[(0, True)] + again[(0, False)])
        tenth = again[(9, True)] / max(1, again[(9, True)] + again[(9, False)])
        print(f"  {name:34} {sizes.get(30)}, {sizes.get(365)}, {sizes.get(3650)}; 100 on day {hundred_on};"
              f" 1 to 100 on day {all_hundred_on}; met before: {first_year:.0%} the first year,"
              f" {tenth:.0%} the tenth")
        print(f"  {'':34} the day it holds " + ", ".join(f"{g}: {reached.get(g, 'never')}" for g in GOALS))

    print("\nWhat the cards say, over the games of every level (the share of games whose number is so)")
    cards = {n: facts.card(n) for n in range(1, 1000)}
    for game in ("target", "riddle"):
        for level in games.LEVELS:
            values = [day[(game, level)] for day in days]
            shares = []
            for fact in facts.FACTS:
                share = sum(1 for v in values if facts.holds(cards[v], fact)) / len(values)
                shares.append(f"{fact} {share:.0%}")
            plain = sum(1 for v in values if not any(
                facts.holds(cards[v], f) for f in facts.FACTS if f not in ("abundant", "deficient"))) / len(values)
            print(f"  {game:6} {level:12} " + ", ".join(shares) + f"; nothing but factors and divisors {plain:.0%}")

    print("\nThe numbers from 1 to 999 (each once): the share each fact holds for")
    print("  " + ", ".join(f"{f} {sum(1 for c in cards.values() if facts.holds(c, f)) / 999:.1%}" for f in facts.FACTS))

    print(f"\nOpen 8's candidates ({len(NOTED)} numbers): the share of games ending on one of them")
    noted = set(NOTED)
    for game in ("target", "riddle"):
        for level in games.LEVELS:
            values = [day[(game, level)] for day in days]
            share = sum(1 for v in values if v in noted) / len(values)
            print(f"  {game:6} {level:12} {share:.1%}")
    everything = [v for day in days for v in day.values()]
    print(f"  all six            {sum(1 for v in everything if v in noted) / len(everything):.1%};"
          f" candidates never met in {DAYS} days: {sorted(noted - set(everything))}")


if __name__ == "__main__":
    main()
