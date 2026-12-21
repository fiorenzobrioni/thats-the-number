"""What Slide's frozen Problems cost to make, for PLANNING.md §4.10 and §6.5 (Phase 4's planning,
21 Dec 2026).

The Problems' rule as §4.10 writes it (the classic's merges; the new tile entering on the side
opposite the push, in the first free cell of that edge read from the top or the left; the tiles to
come a 2 three times in four, otherwise a 4, one a move allowed, N + 1; the goal the highest tile a
search makes in exactly N moves and never in fewer, above every tile at the start), on a board of
sixteen 4-bit exponents in one integer, each move four lookups of a row table. Python's standard
library alone, as every script here. For each level it makes a few problems from fixed seeds and
prints the draws a problem took, the seconds, and what a pool of a thousand would take on one core.

Run: python tools/measure/slide_pool.py [problems a level]
"""
import random
import sys
import time

# A row is four 4-bit exponents, the cell nearest the wall in the low nibble. LEFT[row] slides it
# toward that cell, merging equal neighbours once; a tile made by a merge does not merge again.
def _slide_row(row):
    cells = [(row >> (4 * k)) & 15 for k in range(4)]
    tiles = [c for c in cells if c]
    out, i = [], 0
    while i < len(tiles):
        if i + 1 < len(tiles) and tiles[i] == tiles[i + 1]:
            out.append(tiles[i] + 1)
            i += 2
        else:
            out.append(tiles[i])
            i += 1
    out += [0] * (4 - len(out))
    return sum(e << (4 * k) for k, e in enumerate(out))

def _reverse(row):
    return sum(((row >> (4 * k)) & 15) << (4 * (3 - k)) for k in range(4))

LEFT = [_slide_row(r) for r in range(1 << 16)]
RIGHT = [_reverse(LEFT[_reverse(r)]) for r in range(1 << 16)]

def transpose(b):
    out = 0
    for r in range(4):
        for c in range(4):
            out |= ((b >> (4 * (4 * r + c))) & 15) << (4 * (4 * c + r))
    return out

def _rows(b, table):
    return sum(table[(b >> (16 * r)) & 0xFFFF] << (16 * r) for r in range(4))

def move(b, d):
    if d == 'L':
        return _rows(b, LEFT)
    if d == 'R':
        return _rows(b, RIGHT)
    t = transpose(b)
    return transpose(_rows(t, LEFT if d == 'U' else RIGHT))

EDGE = {'L': (3, 7, 11, 15), 'R': (0, 4, 8, 12), 'U': (12, 13, 14, 15), 'D': (0, 1, 2, 3)}

def enter(b, d, exponent):
    for i in EDGE[d]:
        if not (b >> (4 * i)) & 15:
            return b | (exponent << (4 * i))
    raise AssertionError('a move that changed the board leaves its edge a free cell')

def top(b):
    return max((b >> (4 * i)) & 15 for i in range(16))

def make(rng, moves, tiles, values):
    draws = 0
    while True:
        draws += 1
        cells = rng.sample(range(16), tiles)
        b = 0
        for i in cells:
            b |= rng.choice(values) << (4 * i)
        queue = [1 if rng.random() < 0.75 else 2 for _ in range(moves + 1)]
        start_top = top(b)
        level, first = {b}, {}
        for depth in range(1, moves + 1):
            nxt = set()
            for s in level:
                for d in 'LURD':
                    m = move(s, d)
                    if m != s:
                        nxt.add(enter(m, d, queue[depth - 1]))
            if not nxt:
                break
            for s in nxt:
                t = top(s)
                if t > start_top and t not in first:
                    first[t] = depth
            level = nxt
        goals = [e for e, d in first.items() if d == moves]
        if goals and max(goals) == max(first):
            return draws, 1 << max(goals)

LEVELS = {
    'easy': (5, 7, [1, 1, 1, 2, 2, 2, 3, 3, 4]),
    'intermediate': (7, 9, [1, 1, 2, 2, 2, 3, 3, 4, 4, 5]),
    'advanced': (9, 11, [1, 1, 2, 2, 2, 3, 3, 4, 4, 5]),
}

if __name__ == '__main__':
    count = int(sys.argv[1]) if len(sys.argv) > 1 else 5
    for name, (moves, tiles, values) in LEVELS.items():
        rng = random.Random(f'slide-pool-{name}')
        t0, draws, goals = time.time(), 0, {}
        for _ in range(count):
            d, g = make(rng, moves, tiles, values)
            draws += d
            goals[g] = goals.get(g, 0) + 1
        s = (time.time() - t0) / count
        print(f'{name}: N = {moves}, {tiles} tiles: {draws / count:.1f} draws a problem, {s:.1f} s a problem; '
              f'a thousand {s * 1000 / 3600:.1f} h on one core; goals {dict(sorted(goals.items()))}')
