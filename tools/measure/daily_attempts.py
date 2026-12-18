"""How many attempts the daily's three scripts ask of a near-optimal player.

A first measure for PLANNING.md §4 (18 Dec 2026), not the game's engine: for each pool of
solutions it counts the numbers and plays every game with a greedy solver, which picks the
attempt that leaves the fewest candidates on average (sampled above 300 candidates, so the
figures move a little with the seed). A person needs about one attempt more.

Run: python tools/measure/daily_attempts.py
"""
import itertools, math, random, sys
from collections import Counter, defaultdict

def fb(guess, sol):
    n = len(sol); r = [0]*n; rem = Counter()
    for i in range(n):
        if guess[i] == sol[i]: r[i] = 2
        else: rem[sol[i]] += 1
    for i in range(n):
        if r[i] == 0 and rem[guess[i]] > 0:
            r[i] = 1; rem[guess[i]] -= 1
    return tuple(r)

def solve_stats(sols, guesses, tries=6, sample=None, seed=1):
    # greedy: minimise expected remaining candidates; guess pool limited for speed
    rnd = random.Random(seed)
    targets = sols if sample is None or len(sols) <= sample else rnd.sample(sols, sample)
    gp = guesses if len(guesses) <= 400 else rnd.sample(guesses, 400)
    dist = Counter()
    first = None
    for t in targets:
        cand = sols; k = 0
        while True:
            k += 1
            if len(cand) == 1: g = cand[0]
            elif k == 1 and first is not None: g = first
            else:
                pool = (cand if len(cand) <= 300 else rnd.sample(cand, 300))
                best = None
                for g0 in list(pool[:150]) + gp[:150]:
                    c = Counter(fb(g0, s) for s in pool)
                    score = sum(v*v for v in c.values()) - (0.5 if g0 in cand else 0)
                    if best is None or score < best[0]: best = (score, g0)
                g = best[1]
                if k == 1: first = g
            f = fb(g, t)
            if all(x == 2 for x in f): break
            cand = [s for s in cand if fb(g, s) == f]
            if k > 12: break
        dist[k] += 1
    tot = sum(dist.values())
    avg = sum(k*v for k, v in dist.items())/tot
    fail = sum(v for k, v in dist.items() if k > tries)/tot
    return avg, fail, dict(sorted(dist.items())), first

def primes_upto(n): return [p for p in range(2, n+1) if all(p % q for q in range(2, int(p**.5)+1))]

print("== FACTORS ==")
for k, pmax, cap in [(4, 11, None), (4, 13, 999), (5, 23, 9999), (5, 23, 99999), (5, 23, None), (5, 47, 9999), (6, 47, 99999), (6, 97, 99999)]:
    ps = primes_upto(pmax)
    sols = [c for c in itertools.combinations_with_replacement(ps, k) if cap is None or math.prod(c) <= cap]
    avg, fail, dist, first = solve_stats(sols, sols, sample=300)
    print(f"tiles={k} primes<={pmax} ({len(ps)} keys) cap={cap}: {len(sols)} numbers; greedy avg={avg:.2f} fail>6={fail:.1%} dist={dist} first={first}={math.prod(first)}")

print("example", fb((2,2,3,5,7), (2,3,3,7,11)))

print("== NUMERALS ==")
def roman(n):
    out = ""
    for v, s in [(1000,"M"),(900,"CM"),(500,"D"),(400,"CD"),(100,"C"),(90,"XC"),(50,"L"),(40,"XL"),(10,"X"),(9,"IX"),(5,"V"),(4,"IV"),(1,"I")]:
        while n >= v: out += s; n -= v
    return out
bylen = defaultdict(list)
for n in range(1, 4000): bylen[len(roman(n))].append(tuple(roman(n)))
print({L: len(v) for L, v in sorted(bylen.items())})
for L in (4, 5, 6, 7, 8):
    sols = bylen[L]
    avg, fail, dist, first = solve_stats(sols, sols, sample=300)
    print(f"len={L}: {len(sols)} numerals; avg={avg:.2f} fail>6={fail:.1%} dist={dist} first={''.join(first)}")

print("== DIGITS (families, 4 digits) ==")
def isprime(n): return n > 1 and all(n % q for q in range(2, int(n**.5)+1))
fams = {
 "multiples of 9": [n for n in range(1000, 10000) if n % 9 == 0],
 "multiples of 11": [n for n in range(1000, 10000) if n % 11 == 0],
 "multiples of 7": [n for n in range(1000, 10000) if n % 7 == 0],
 "multiples of 13": [n for n in range(1000, 10000) if n % 13 == 0],
 "squares": [n*n for n in range(32, 100)],
 "triangular": [n*(n+1)//2 for n in range(1, 200) if 1000 <= n*(n+1)//2 <= 9999],
 "palindromes": [n for n in range(1000, 10000) if str(n) == str(n)[::-1]],
 "primes": [n for n in range(1000, 10000) if isprime(n)],
 "cubes": [n**3 for n in range(10, 22)],
 "squares, 3 digits": [n*n for n in range(10, 32)],
 "primes, 3 digits": [n for n in range(100, 1000) if isprime(n)],
}
for name, nums in fams.items():
    sols = [tuple(str(n)) for n in nums]
    avg, fail, dist, first = solve_stats(sols, sols, sample=300)
    print(f"{name}: {len(sols)}; avg={avg:.2f} fail>6={fail:.1%} dist={dist} first={''.join(first)}")
