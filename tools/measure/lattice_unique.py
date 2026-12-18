"""Whether a Lattice grid with one solution can be generated at every size.

A first measure for PLANNING.md §4.11 (18 Dec 2026): for a number N it fills a Latin square with
N's divisors, puts a "divides" sign on every border that can carry one, adds given numbers
until the solution is the only one, then takes away signs and givens while it stays so.
The squares are shuffled cyclic ones: enough to answer the question, not the game's generator.

Run: python tools/measure/lattice_unique.py
"""
import random, sys, time
sys.setrecursionlimit(10000)

def divisors(N): return [d for d in range(1, N+1) if N % d == 0]

class Puzzle:
    def __init__(self, N, rnd):
        self.D = divisors(N); self.n = n = len(self.D); self.N = N
        D = self.D
        # allowed[rel][i] = mask of j such that (D[i], D[j]) satisfies rel
        self.lt = [sum(1 << j for j in range(n) if j != i and D[j] % D[i] == 0) for i in range(n)]  # D[i] | D[j]
        self.gt = [sum(1 << j for j in range(n) if j != i and D[i] % D[j] == 0) for i in range(n)]
        self.co = [sum(1 << j for j in range(n) if j != i and D[i] * D[j] == N) for i in range(n)]  # complementary
        base = [[(r + c) % n for c in range(n)] for r in range(n)]
        rows = list(range(n)); cols = list(range(n)); sym = list(range(n))
        rnd.shuffle(rows); rnd.shuffle(cols); rnd.shuffle(sym)
        self.sol = [sym[base[rows[r]][cols[c]]] for r in range(n) for c in range(n)]
        # a few random intercalate-free scrambles are not needed for a feasibility check
        self.edges = []
        for r in range(n):
            for c in range(n):
                a = r*n + c
                for b in ([a+1] if c+1 < n else []) + ([a+n] if r+1 < n else []):
                    x, y = D[self.sol[a]], D[self.sol[b]]
                    if y % x == 0: self.edges.append((a, b, 'lt'))
                    elif x % y == 0: self.edges.append((a, b, 'gt'))
        self.peers = [[q for q in range(n*n) if q != p and (q // n == p // n or q % n == p % n)] for p in range(n*n)]

    def count(self, givens, clues, limit=2, budget=200000):
        n = self.n; full = (1 << n) - 1
        dom = [full]*(n*n)
        for p in givens: dom[p] = 1 << self.sol[p]
        adj = [[] for _ in range(n*n)]
        for a, b, rel in clues:
            adj[a].append((b, rel)); adj[b].append((a, 'gt' if rel == 'lt' else 'lt'))
        tab = {'lt': self.lt, 'gt': self.gt}
        self.nodes = 0; self.guessed = False
        def support(mask, rel):
            t = tab[rel]; out = 0; m = mask; i = 0
            while m:
                if m & 1: out |= t[i]
                m >>= 1; i += 1
            return out
        def propagate(dom, queue):
            while queue:
                p = queue.pop()
                d = dom[p]
                if d == 0: return False
                if d & (d-1) == 0:
                    for q in self.peers[p]:
                        if dom[q] & d:
                            dom[q] &= ~d
                            if dom[q] == 0: return False
                            queue.append(q)
                for q, rel in adj[p]:
                    nd = dom[q] & support(d, rel)
                    if nd != dom[q]:
                        dom[q] = nd
                        if nd == 0: return False
                        queue.append(q)
            # hidden singles in rows/cols
            changed = False
            for line in self.lines:
                for v in range(n):
                    bit = 1 << v; where = [p for p in line if dom[p] & bit]
                    if not where: return False
                    if len(where) == 1 and dom[where[0]] != bit:
                        dom[where[0]] = bit; queue.append(where[0]); changed = True
            return propagate(dom, queue) if changed else True
        self.lines = [[r*n+c for c in range(n)] for r in range(n)] + [[r*n+c for r in range(n)] for c in range(n)]
        def search(dom):
            self.nodes += 1
            if self.nodes > budget: return limit
            best = None
            for p in range(n*n):
                k = dom[p].bit_count()
                if k > 1 and (best is None or k < best[0]): best = (k, p)
            if best is None: return 1
            self.guessed = True
            tot = 0; p = best[1]
            for v in range(n):
                if dom[p] >> v & 1:
                    nd = dom[:]; nd[p] = 1 << v
                    if propagate(nd, [p]): tot += search(nd)
                    if tot >= limit: break
            return tot
        if not propagate(dom, list(range(n*n))): return 0
        return search(dom)

def make(N, rnd, minimise=True, tlimit=40):
    P = Puzzle(N, rnd); n = P.n
    clues = P.edges[:]; givens = []
    cells = list(range(n*n)); rnd.shuffle(cells)
    while P.count(givens, clues) != 1:
        givens.append(cells.pop())
    start_g = len(givens); t0 = time.time()
    if minimise:
        order = [('c', c) for c in clues] + [('g', g) for g in givens]; rnd.shuffle(order)
        for kind, x in order:
            if time.time() - t0 > tlimit: break
            if kind == 'c':
                rest = [c for c in clues if c != x]
                if P.count(givens, rest) == 1: clues = rest
            else:
                rest = [g for g in givens if g != x]
                if P.count(rest, clues) == 1: givens = rest
    P.count(givens, clues); logic = not P.guessed
    return P, n, len(P.edges), start_g, len(clues), len(givens), logic

rnd = random.Random(3)
for N, reps, tl in [(8, 5, 20), (6, 5, 20), (16, 4, 20), (12, 4, 30), (18, 3, 30), (64, 2, 40), (30, 2, 60), (24, 2, 60), (36, 2, 90)]:
    for _ in range(reps):
        t = time.time()
        P, n, alledges, g0, c, g, logic = make(N, rnd, tlimit=tl)
        print(f"N={N} divisors={P.D} grid {n}x{n}: comparable edges {alledges}/{2*n*(n-1)}, givens needed with all signs {g0}; minimised to {c} signs + {g} givens ({time.time()-t:.0f}s)")
    sys.stdout.flush()
