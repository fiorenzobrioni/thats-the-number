// What the Slide prototype's second version was decided on (PLANNING.md §15, 21 Dec 2026,
// «Slide's prototype, second version»): the prototype's own engine, read from the page as
// `prototype.mjs` reads the first one's, played by the corner player of `slide_reach.py` (the same
// order of directions, always).
//   1. The day's game: on a thousand days' tiles, how often the 256 is made, and by which move.
//   2. Signs: how long a game lasts, and how high it goes, by the share of negative tiles.
//   3. Quotients: how often moves at random empty each level's boards, the levels' difficulty.
//   4. The Problems' move more: on the page's frozen problems, the ways that make the goal in exactly
//      the fewest moves and the ways that make it only at the move more (each a route of its own,
//      since a route through a shortest way has already won), and a player at random's chances.
// Run: node tools/measure/slide_prototype.mjs
import fs from 'fs';
import path from 'path';
import {fileURLToPath} from 'url';

const page = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'prototype', 'slide.html');
const html = fs.readFileSync(page, 'utf8');
const engine = html.slice(html.indexOf('/* engine:start */'), html.indexOf('/* engine:end */'));
const {slideV, RULES, ENTRY, makeQuot, PLV, QLV, rng, DIRS} = new Function(engine + '; return {slideV, RULES, ENTRY, makeQuot, PLV, QLV, rng, DIRS};')();
const FROZEN = JSON.parse(html.slice(html.indexOf('/* problems:start */') + 20, html.indexOf('/* problems:end */')));

const ORDER = ['L', 'D', 'R', 'U'];
function corner(b, rule, spawn, max) {
  let moves = 0, top = 0; const at = {};
  while (moves < max) {
    let r = null;
    for (const d of ORDER) { const x = slideV(b, d, rule); if (x.ch) { r = x; break } }
    if (!r) break;
    b = r.b; moves++; spawn(b);
    const t = Math.max(...b.map(Math.abs));
    if (t > top) { top = t; at[t] = moves }
  }
  return {moves, top, at};
}
function spawner(R, neg) {
  return b => {
    const e = []; b.forEach((v, i) => { if (!v) e.push(i) });
    if (!e.length) return;
    const i = e[Math.floor(R() * e.length)]; let v = R() < 0.9 ? 2 : 4;
    if (neg && R() < 1 / neg) v = -v;
    b[i] = v;
  };
}
const median = a => a.slice().sort((x, y) => x - y)[a.length >> 1];
const pct = (n, of) => `${Math.round(100 * n / of)}%`;

// 1. The day's game, its tiles keyed by the day and the count of tiles entered, as the page's.
const DAYS = 1000, reached = [];
for (let d = 0; d < DAYS; d++) {
  let k = 0;
  const spawn = b => spawner(rng(`day${d}|${k++}`))(b);
  const b = new Array(16).fill(0); spawn(b); spawn(b);
  const g = corner(b, RULES.classic, spawn, 5000);
  if (g.at[256]) reached.push(g.at[256]);
}
const by = m => pct(reached.filter(x => x <= m).length, DAYS);
console.log(`The day's game, ${DAYS} days: the 256 made ${pct(reached.length, DAYS)}, at move ${median(reached)} (median); by move 150 ${by(150)}, 200 ${by(200)}, 250 ${by(250)}`);

// 2. Signs, by the share of negatives (one in 2, 4, 8).
for (const neg of [2, 4, 8]) {
  const lens = [], tops = []; let cut = 0;
  for (let g = 0; g < 400; g++) {
    const spawn = spawner(rng(`signs${neg}|${g}`), neg);
    const b = new Array(16).fill(0); spawn(b); spawn(b);
    const r = corner(b, RULES.signs, spawn, 3000);
    if (r.moves >= 3000) cut++;
    lens.push(r.moves); tops.push(r.top);
  }
  console.log(`Signs, negative one in ${neg}: ${median(lens)} moves (median), ${cut} of 400 still going at 3000; highest tile ${median(tops)} (median)`);
}

// 3. Quotients: each level's par, and how often four hundred games at random empty the board.
for (const level of Object.keys(QLV)) {
  const pars = [], blind = [];
  for (let i = 0; i < 20; i++) {
    const q = makeQuot(`measure|${level}|${i}`, level);
    if (!q) continue;
    pars.push(q.par);
    const R = rng(`blind${level}|${i}`); let ok = 0;
    for (let g = 0; g < 400; g++) {
      let b = q.start.slice();
      for (let m = 0; m < 60; m++) {
        const opts = DIRS.map(d => slideV(b, d, RULES.quot)).filter(r => r.ch);
        if (!opts.length) break;
        b = opts[Math.floor(R() * opts.length)].b;
        if (b.every(v => !v)) { ok++; break }
      }
    }
    blind.push(ok / 400);
  }
  console.log(`Quotients, ${level} (${QLV[level].tiles} tiles): fewest moves ${median(pars)} (median); emptied at random ${pct(median(blind), 1)} (median of 20 boards)`);
}

// 4. The Problems' move more.
for (const entry of ['A', 'B', 'C']) for (const level of Object.keys(PLV)) {
  const list = FROZEN[entry][level].slice(0, level === 'difficile' ? 8 : 30);
  const exact = [], later = [], inN = [], inMore = [];
  for (const x of list) {
    const n = PLV[level].moves; let e = 0, l = 0;
    // the chance that moves at random make the goal by move `max`, counting the ways on the way
    const go = (b, d, max, count) => {
      if (b.includes(x.goal)) { if (count) d === n ? e++ : l++; return 1 }
      if (d === max) return 0;
      const opts = [];
      for (const dir of DIRS) {
        const r = slideV(b, dir, RULES.classic); if (!r.ch) continue;
        if (d < x.queue.length) { const i = ENTRY[entry](r.b, dir); if (i >= 0) r.b[i] = x.queue[d] }
        opts.push(r.b);
      }
      if (!opts.length) return 0;
      let sum = 0; for (const nb of opts) sum += go(nb, d + 1, max, count);
      return sum / opts.length;
    };
    inN.push(go(x.start.slice(), 0, n, false));
    inMore.push(go(x.start.slice(), 0, n + 1, true));
    exact.push(e); later.push(l);
  }
  console.log(`Problems, rule ${entry}, ${level} (${list.length}): ways in the fewest moves ${median(exact)}, ways only at the move more ${median(later)} (median; problems with none ${later.filter(v => !v).length}); at random ${(100 * median(inN)).toFixed(1)}% in the fewest, ${(100 * median(inMore)).toFixed(1)}% with the move more`);
}
