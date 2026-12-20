// What the prototype's two games ask (PLANNING.md §15, 19 Dec 2026, «The daily changes»).
//
// Reads the generators out of tools/prototype/index.html, so the figures are the page's own, and
// plays 300 games of each level of each game from fixed seeds:
// - Target: how many steps the shortest way to the target takes.
// - Riddle: a reasoner who keeps every clue shown and every direction given, and plays the middle
//   number still standing; and a player who uses the directions alone, never a clue. The second's
//   share of games won says how much the clues are needed: at 100% they are not needed at all.
// A person needs more than the reasoner. Run: node tools/measure/prototype.mjs (about ten seconds).
import {readFileSync} from 'node:fs';

const html = readFileSync(new URL('../prototype/index.html', import.meta.url), 'utf8');
let src = html.slice(html.lastIndexOf('<script>') + 8, html.lastIndexOf('</script>'));
src = src.replace('window.claude?.hot?.snapshot?.(() => S);', 'globalThis.T = {genB, genC, catalog, BC, CC};')
  .replace(/window\.claude\?\.hot\?\.ready \?[^\n]*\n/, ''); // [^\n], not '.': a CRLF copy ends its line in \r
globalThis.document = {getElementById: () => ({}), addEventListener: () => {}};
(0, eval)(src);
const {genB, genC, catalog, BC, CC} = globalThis.T;
const N = 300;

console.log('Target: the shortest way, in steps');
for (const level of Object.keys(BC)) {
  const steps = {};
  for (let s = 0; s < N; s++) { const g = genB(level, s * 977 + 5); steps[g.sol.length] = (steps[g.sol.length] || 0) + 1 }
  const c = BC[level];
  console.log(`  ${level.padEnd(9)} ${c.n} numbers, ${c.ops.join(' ')}, targets ${c.range[0]}-${c.range[1]}: ` +
    Object.entries(steps).map(([k, v]) => `${k} steps ${Math.round(100 * v / N)}%`).join(', '));
}

function play(c, g, useClues) {
  const cat = catalog(g.n, c);
  let lo = c.lo, hi = c.hi, wrong = 0;
  for (let a = 1; a <= c.att; a++) {
    const shown = useClues ? Math.min(g.clues.length, c.start + wrong) : 0;
    let cand = [];
    for (let x = lo; x <= hi; x++) cand.push(x);
    for (const t of g.clues.slice(0, shown)) cand = cand.filter(cat.find(k => k.t === t).f);
    const guess = cand[Math.floor((cand.length - 1) / 2)];
    if (guess === g.n) return a;
    wrong++;
    if (g.n > guess) lo = guess + 1; else hi = guess - 1;
  }
  return 0;
}
console.log('Riddle: the reasoner\'s attempts, and the directions alone');
for (const level of Object.keys(CC)) {
  const c = CC[level];
  let sum = 0, most = 0, lost = 0, alone = 0;
  for (let s = 0; s < N; s++) {
    const g = genC(level, s * 977 + 5);
    const a = play(c, g, true);
    if (a) { sum += a; most = Math.max(most, a) } else lost++;
    if (play(c, g, false)) alone++;
  }
  console.log(`  ${level.padEnd(9)} ${c.lo}-${c.hi}, ${c.att} attempts, ${c.start} clue(s) at the start: ` +
    `on average ${(sum / (N - lost)).toFixed(2)}, the most ${most}, lost ${lost}; directions alone win ${Math.round(100 * alone / N)}%`);
}
