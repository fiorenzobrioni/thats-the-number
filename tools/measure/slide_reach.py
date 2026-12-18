"""How far two simple players get in the sliding game, and in how many moves.

A first measure for PLANNING.md §4.10 (18 Dec 2026): the classic rules on boards of three, four
and five, played at random and by a player who only keeps the tiles in a corner (the same
order of directions, always). For each tile, the share of games that reach it and the move at
which they do.

Run: python tools/measure/slide_reach.py
"""
import random, sys
def move_left(b, n):
    moved = False; out = []
    for r in range(n):
        row = [x for x in b[r*n:(r+1)*n] if x]
        res = []; i = 0
        while i < len(row):
            if i+1 < len(row) and row[i] == row[i+1]: res.append(row[i]*2); i += 2
            else: res.append(row[i]); i += 1
        res += [0]*(n-len(res))
        if res != b[r*n:(r+1)*n]: moved = True
        out += res
    return out, moved
def rot(b, n): return [b[(n-1-c)*n + r] for r in range(n) for c in range(n)]
def move(b, n, d):
    for _ in range(d): b = rot(b, n)
    b, m = move_left(b, n)
    for _ in range((4-d) % 4): b = rot(b, n)
    return b, m
def spawn(b, rnd):
    e = [i for i, x in enumerate(b) if x == 0]
    b[rnd.choice(e)] = 2 if rnd.random() < 0.9 else 4
def play(n, strat, rnd):
    b = [0]*(n*n); spawn(b, rnd); spawn(b, rnd); moves = 0; first = {}
    while True:
        opts = [(d, *move(b, n, d)) for d in range(4)]
        opts = [(d, nb) for d, nb, m in opts if m]
        if not opts: break
        if strat == "random": d, nb = rnd.choice(opts)
        else:
            order = {0: 0, 3: 1, 2: 2, 1: 3}
            d, nb = min(opts, key=lambda o: order[o[0]])
        b = nb; spawn(b, rnd); moves += 1
        mx = max(b)
        if mx not in first: first[mx] = moves
    return max(b), moves, first
rnd = random.Random(7)
for n, games in [(4, 400), (3, 400), (5, 60)]:
    for strat in ("random", "corner"):
        res = [play(n, strat, rnd) for _ in range(games)]
        line = f"{n}x{n} {strat}: avg moves {sum(r[1] for r in res)/games:.0f}; "
        for t in (64, 128, 256, 512, 1024, 2048):
            hit = [r[2][t] for r in res if t in r[2]]
            line += f"{t}: {len(hit)/games:.0%}" + (f" (@{sum(hit)/len(hit):.0f} moves) " if hit else " ")
        print(line)
