// Makes the Problems of the Slide prototype once and writes them into slide.html, between
// `problems:start` and `problems:end`, as the app will keep a frozen file: the hardest level takes
// seconds to find, too long for a phone while it waits. Each problem is checked by playing its
// solution again to its goal. Run: node tools/prototype/slide_problems.mjs [count]
import fs from 'fs';
import path from 'path';
import {fileURLToPath} from 'url';

const page = path.join(path.dirname(fileURLToPath(import.meta.url)), 'slide.html');
const html = fs.readFileSync(page, 'utf8');
const engine = html.slice(html.indexOf('/* engine:start */'), html.indexOf('/* engine:end */'));
const {makeProblem, slideV, RULES, ENTRY, PLV} = new Function(engine + '; return {makeProblem, slideV, RULES, ENTRY, PLV};')();
const count = Number(process.argv[2] || 30);

const out = {};
for (const entry of ['A', 'B', 'C']) {
  out[entry] = {};
  for (const level of Object.keys(PLV)) {
    const list = [];
    for (let i = 0; list.length < count; i++) {
      const p = makeProblem(`frozen|${entry}|${level}|${i}`, level, entry);
      if (!p) continue;
      let b = p.start.slice();
      p.sol.forEach((d, k) => { b = slideV(b, d, RULES.classic).b; if (k < p.queue.length) { const j = ENTRY[entry](b, d); if (j >= 0) b[j] = p.queue[k] } });
      if (!b.includes(p.goal) || p.sol.length !== p.moves) throw new Error(`a problem that does not hold: ${entry} ${level} ${i}`);
      list.push({start: p.start, queue: p.queue, goal: p.goal, sol: p.sol.join('')});
    }
    out[entry][level] = list;
    const goals = {};
    for (const p of list) goals[p.goal] = (goals[p.goal] || 0) + 1;
    console.log(`${entry} ${level}: ${list.length} problems, goals ${JSON.stringify(goals)}`);
  }
}
const a = html.indexOf('/* problems:start */') + '/* problems:start */'.length;
const z = html.indexOf('/* problems:end */');
fs.writeFileSync(page, html.slice(0, a) + JSON.stringify(out) + html.slice(z));
