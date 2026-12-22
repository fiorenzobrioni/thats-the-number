// What the Lattice's prototype asks of its player (PLANNING.md §15, 22 Dec 2026, «The Lattice's
// prototype»; Open 10): the prototype's own engine, read from the page as `slide_prototype.mjs` reads
// Slide's, makes the first grids the page gives at every number, rule of the signs and level.
//   1. What a grid shows: its signs, those of the pair that makes N, the numbers given.
//   2. What it asks: how many times the solver had to narrow a cell by a sign between two open cells
//      (step 2) or by a group of a line (step 3), how many cells can be told at once, on average,
//      looking only at the numbers and the signs beside them, and at how many moments none can.
//   3. That it is right: a second solver, which shares nothing with the first and only counts, finds
//      one solution and no other, and it is the grid's own.
// Run: node tools/measure/lattice_prototype.mjs [grids of each kind, 20] [only this number]
import fs from 'fs';
import path from 'path';
import {fileURLToPath} from 'url';

const page = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'prototype', 'lattice.html');
const html = fs.readFileSync(page, 'utf8');
const cut = (a, b) => html.slice(html.indexOf(a), html.indexOf(b));
const {makeGrid, frame, begin, put, singles, step, STEPS, levelsOf, SPARE} = new Function(
  cut('/* engine:start */', '/* engine:end */') + cut('const STEPS', 'const KEY') +
  '; return {makeGrid, frame, begin, put, singles, step, STEPS, levelsOf, SPARE};')();

const EACH = Number(process.argv[2]) || 20, ONLY = Number(process.argv[3]);
const median = a => a.slice().sort((x, y) => x - y)[a.length >> 1];
const range = a => `${Math.min(...a)} to ${Math.max(...a)}`;

/* The second solver: it searches and counts, where the first reasons; its rules are written again from
   the plan's words, on the divisors themselves. */
function solutions(g) {
  const D = []; for (let d = 1; d <= g.N; d++) if (g.N % d === 0) D.push(d);
  const n = D.length, every = [...Array(n * n).keys()], found = [], beside = every.map(() => []);
  // Two neighbours share a line, so they are never the same number.
  const holds = {'<': (a, b) => a < b && b % a === 0, '>': (a, b) => a > b && a % b === 0, x: (a, b) => a !== b && a * b === g.N, n: (a, b) => a % b !== 0 && b % a !== 0};
  // table[s][side][i]: what the other cell may be when the cell on that side of the sign is D[i]
  const table = {}, set = test => D.reduce((m, x, j) => test(x) ? m + 2 ** j : m, 0);
  for (const s in holds) table[s] = [D.map(x => set(y => holds[s](x, y))), D.map(x => set(y => holds[s](y, x)))];
  let k = 0;
  for (const p of every) for (const q of [(p + 1) % n ? p + 1 : -1, p + n < n * n ? p + n : -1]) {
    if (q < 0) continue;
    const s = g.signs[k++]; if (s !== '.') { beside[p].push([q, table[s][0]]); beside[q].push([p, table[s][1]]) }
  }
  const box = p => Math.floor(p / n / 3) * 3 + Math.floor(p % n / 3), lines = [];
  for (let i = 0; i < n; i++) { lines.push(every.filter(p => Math.floor(p / n) === i), every.filter(p => p % n === i)); if (g.boxes) lines.push(every.filter(p => box(p) === i)) }
  const mates = every.map(p => new Set(lines.filter(l => l.includes(p)).flat().filter(q => q !== p)));
  const one = m => (m & (m - 1)) === 0;
  // Takes away what cannot stand until nothing changes; false when a cell or a number has no place.
  const settle = may => {
    for (let again = true; again;) {
      again = false;
      for (const p of every) {
        if (one(may[p])) for (const q of mates[p]) if (may[q] & may[p]) { may[q] &= ~may[p]; again = true; if (!may[q]) return false }
        for (const [q, t] of beside[p]) {
          let out = 0; for (let i = 0; i < n; i++) if (may[p] >> i & 1) out |= t[i];
          if (may[q] & ~out) { may[q] &= out; again = true; if (!may[q]) return false }
        }
      }
      for (const l of lines) for (let i = 0; i < n; i++) {
        const at = l.filter(p => may[p] >> i & 1); if (!at.length) return false;
        if (at.length === 1 && !one(may[at[0]])) { may[at[0]] = 1 << i; again = true }
      }
    }
    return true;
  };
  const go = may => {
    if (!settle(may)) return;
    let p = -1, size = 99;
    for (const q of every) { const c = D.filter((_, i) => may[q] >> i & 1).length; if (c > 1 && c < size) { p = q; size = c } }
    if (p < 0) { found.push(may); return }
    for (let i = 0; i < n && found.length < 2; i++) if (may[p] >> i & 1) { const next = may.slice(); next[p] = 1 << i; go(next) }
  };
  go(every.map(p => g.given.includes(p) ? 1 << g.sol[p] : (1 << n) - 1));
  return found.length === 1 && found[0].every((m, p) => m === 1 << g.sol[p]);
}
/* How many cells can be told at each moment, the easiest step always taken first. */
function openness(g) {
  const f = frame(g.N, g.boxes), st = begin(f, g.signs, f.cells.map(p => g.given.includes(p) ? g.sol[p] : -1)), at = [];
  let left = st.val.filter(i => i < 0).length, blind = 0, dark = false;
  while (left) {
    const s = singles(st, true);
    if (s.length) { at.push(new Set(s.map(x => x.cell)).size); put(st, s[0].cell, s[0].i); left-- } else { if (!dark) blind++; step(st, 3) }
    dark = !s.length;
  }
  return {mean: at.reduce((a, b) => a + b, 0) / at.length, blind};
}

console.log(`${EACH} grids of each kind, as the page makes them. Signs d: divides; p: the pair too; t: all of them.`);
let wrong = 0, made = 0;
for (const [N, boxes] of [...STEPS.map(N => [N, false]), [36, true]]) for (const rule of 'dpt') for (const level of levelsOf(N, rule)) {
  if (ONLY && N !== ONLY) continue;
  const grids = [], ms = [];
  for (let k = 1; k <= EACH; k++) {
    const t = performance.now();
    const g = makeGrid(`reticolo|${N}${boxes ? 'r' : ''}|${rule}|${level}|${k}`, N, rule, boxes, level, level === 'facile' ? SPARE : 0);
    ms.push(performance.now() - t);
    if (g) grids.push(g); else console.log(`  none made: ${N} ${rule} ${level} ${k}`);
  }
  made += grids.length;
  const bad = grids.filter(g => !solutions(g)).length; wrong += bad;
  const drawn = grids.map(g => g.signs.filter(s => '<>x'.includes(s)).length), pairs = grids.map(g => g.signs.filter(s => s === 'x').length);
  const given = grids.map(g => g.given.length), o = grids.map(openness);
  console.log(`${N}${boxes ? ' boxes' : ''} ${rule} ${level}: signs ${range(drawn)} of ${grids[0].signs.length} borders${rule === 'p' ? `, pairs ${median(pairs)}` : ''}; given ${range(given)}; steps 2 and 3 ${median(grids.map(g => g.used[2]))}, ${median(grids.map(g => g.used[3]))}; cells open ${median(o.map(x => x.mean)).toFixed(1)}, moments with none ${median(o.map(x => x.blind))}; slowest ${Math.round(Math.max(...ms))} ms${bad ? `; WRONG ${bad}` : ''}`);
}
console.log(`${made} grids solved again by the second solver, ${wrong} wrong.`);
