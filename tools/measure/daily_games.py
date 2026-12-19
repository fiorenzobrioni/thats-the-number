"""What each level of Target and Riddle asks (PLANNING.md §4.9), on the reference's own puzzles.

Ten years of dailies of every level (3650 days from the first), through `tools/reference/games.py`:

- Target: how many steps the shortest way takes; how many draws the generator needed (§4.2: a draw
  that fails is drawn again, so this says how long a day's puzzle takes to make; the base level is a
  frozen order and draws once); how many days in the ten years repeat a puzzle already given (the
  same numbers and target). Then the base level as it would be if it were generated as the others
  (§4.2's generator on its own seeds): the days it would repeat a puzzle, why it is a frozen pool
  instead (Open 39).
- Riddle: a reasoner who keeps every clue shown and every direction given and plays the middle number
  still standing: its attempts, on average and at the most, and its losses (none, by §4.3's rule);
  a player of the directions alone, who never reads a clue: the share of games won, which says how
  much the clues are needed (at 100% they are not needed at all). A person needs more attempts than
  the reasoner. Also the generator's draws, and the clues' kinds as they are given.

Run: python tools/measure/daily_games.py (about two minutes; `--days N` for fewer).
"""
import collections
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "reference"))
import games  # noqa: E402

DAYS = int(sys.argv[sys.argv.index("--days") + 1]) if "--days" in sys.argv else 3650


def play_riddle(level, n, clues, use_clues):
    c = games.RIDDLE_LEVELS[level]
    low, high, missed = c["low"], c["high"], 0
    tests = [games.clue_test(k) for k in clues]
    for attempt in range(1, c["attempts"] + 1):
        shown = min(len(clues), c["start"] + missed) if use_clues else 0
        cand = [x for x in range(low, high + 1) if all(t(x) for t in tests[:shown])]
        guess = cand[(len(cand) - 1) // 2]
        if guess == n:
            return attempt
        missed += 1
        if n > guess:
            low = guess + 1
        else:
            high = guess - 1
    return 0


def main():
    print(f"Target, {DAYS} days a level")
    for level in games.LEVELS:
        steps, draws, seen, repeats = collections.Counter(), [], set(), 0
        for day in range(DAYS):
            numbers, target, way, d = games.target_daily(level, day)
            steps[len(way)] += 1
            draws.append(d)
            key = (tuple(numbers), target)
            repeats += key in seen
            seen.add(key)
        shares = ", ".join(f"{k} steps {100 * v / DAYS:.0f}%" for k, v in sorted(steps.items()))
        print(f"  {level:12} shortest: {shares}; draws {sum(draws) / DAYS:.1f} on average, {max(draws)} at the most;"
              f" days repeating a puzzle: {repeats}")
    seen, repeats = set(), 0
    for day in range(DAYS):
        numbers, target, _, _ = games.target_puzzle("base", games.seed("target", "daily", "base", day))
        repeats += (tuple(numbers), target) in seen
        seen.add((tuple(numbers), target))
    print(f"  base, if it were generated: days repeating a puzzle: {repeats}")
    print(f"Riddle, {DAYS} days a level")
    for level in games.LEVELS:
        total, most, lost, alone, draws, kinds = 0, 0, 0, 0, [], collections.Counter()
        for day in range(DAYS):
            n, clues, d = games.riddle_puzzle(level, games.seed("riddle", "daily", level, day))
            draws.append(d)
            kinds.update(k.partition(":")[0] for k in clues)
            a = play_riddle(level, n, clues, True)
            if a:
                total += a
                most = max(most, a)
            else:
                lost += 1
            alone += play_riddle(level, n, clues, False) > 0
        won = DAYS - lost
        top = ", ".join(f"{k} {v}" for k, v in kinds.most_common(6))
        print(f"  {level:12} reasoner {total / won:.2f} on average, {most} at the most, lost {lost};"
              f" directions alone win {100 * alone / DAYS:.0f}%; draws {sum(draws) / DAYS:.1f} on average,"
              f" {max(draws)} at the most; clues most given: {top}")


if __name__ == "__main__":
    main()
