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
