# The prototype of the new daily

`index.html` is the page the owner played on 19 December 2026 to choose the daily's new games
(PLANNING.md §15, «The daily changes: Target and Riddle»): **Bersaglio** (Target) and **Indovinello**
(Riddle), three levels each, a game of the day and free games, in Italian. It is the rules' first
form: never shipped, never read by the build. Open it in a browser; `tools/measure/prototype.mjs`
reads its generators and measures what each level asks (`node tools/measure/prototype.mjs`).

`slide.html` is Slide's, «Scorri», drawn on 21 December 2026 for the owner to play before Phase 4 is
planned (PLANNING.md §15, «Slide's prototype»; Open 9 and 32): the classic, the game of the day, the
Problems with three rules for where a new tile enters, and Signs and Quotients in a laboratory, in
Italian. Its engine sits between `engine:start` and `engine:end`; its Problems are found once by
`slide_problems.mjs` (`node tools/prototype/slide_problems.mjs`), which writes them into the page
between `problems:start` and `problems:end`, and `tools/measure/slide_prototype.mjs` measures the
day's game, Signs and Quotients on the same engine.

`lattice.html` is the Lattice's, «Reticolo», drawn on 22 December 2026 for the owner to play before
Phase 5 is planned (PLANNING.md §15, «The Lattice's prototype»; Open 10, 32 and 87 to 90): grids of
eight numbers from 8 to 36 at three levels, three rules for the signs, the boxes on the 36, the notes
and the keys in two ways each, in Italian. It makes its grids itself, with the engine between
`engine:start` and `engine:end`; `tools/measure/lattice_prototype.mjs` measures them and solves each
again with a second solver. The owner played it the same day and took every proposal (PLANNING.md §15,
«The Lattice's prototype played»); `tools/measure/lattice_pool.py` measures the rules that were kept.
