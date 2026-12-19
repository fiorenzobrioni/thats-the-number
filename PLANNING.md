# That's The Number — Technical Planning

> Companion to [VISION.md](VISION.md). This document defines the architecture, the design of the game engines, the numbers and how they are made, the look of the game, and the delivery phases.
> It is written to be read by humans and by Claude Code.
>
> Keep the phase checklists up to date: tick the boxes as work is merged, and record every decision and deviation with its reason in §15's log. How the log is written and archived is in How it is made, below.

---

## How it is made (18 Dec 2026, as the family's)

- **This file** is the living plan: the architecture and the rules the code keeps (§1 to §10, §12 to §14: living, changed in place with the code, never archived), the phases still open (§11), what is open (§15, Open), and the log of the current period (§15, after Open). New decisions are written **at the end of the log**, one `###` section per intervention, with who asked and the date.
- **`docs/planning/NN-<period>.md`** will be the closed periods of the log, with the phases they closed, **frozen**. A decision that changes an old one is written here, naming the one it changes. The index script and the first archive come from the family when the log first passes ~80 KB, or at a release.
- **`docs/adr/`** keeps what was decided before this plan (the foundations, the design language). From here on a decision is written in §15's log.
- **`tools/measure/`** holds the scripts behind every figure this plan quotes. A figure that changes is measured again there, not corrected by hand. **`tools/reference/`** holds the plan's rules written a second time, in Python, where the engine's tests need values to be checked against.
- **A phase is planned before it is built** (the owner, §15, 18 Dec 2026, «Phase 1 in detail»). The phases are built in separate sessions, and a session knows only what the repository says. So a phase opens with a session that builds nothing: it reads this plan, the vision and the code as they are, brings the phase's part of §4 to §7 to the detail Phase 1 has (the rules with their names, the tables, the pages, the sentences in the three languages, the steps and their acceptance), measures what can be measured, and asks the owner what is open, each question with a proposal. Its PR changes this file only. The building sessions follow, one step each.

## State

- **Released**: nothing yet.
- **Done**: Phase 0, the foundations (17 Dec 2026, ADR 0001 and 0002): the build, the design system, CI, the debug key and the release key (pinned), a placeholder start page in three languages.
- **Planned**: the vision and this plan (18 Dec 2026), from the proposal the owner approved whole, with Slide's summit and the Lattice confirmed the same day. Everything in the vision is planned, a phase and a version at a time, from 1.0.0 to 1.90.0 (§11). The version is 0.1.0.
- **Built, to be tried on a phone**: Phase 1, a daily played, version 1.0.0 (18 Dec 2026). Its five steps are done: the engine, `:core:domain`; the tile with its marks, chosen by the owner on the board (§7.2); the data, `:core:data`, where a game is kept row by row and taken up (§5); the page, `:feature:game`, reached from a provisional start page in the shell (§7.3, §7.4, §7.9); the hand, the page's motion, haptics and what TalkBack is told (§7.5 to §7.7). The seven tests of the hand that were switched off are on and pass, with the fault of the page one of them had found put right (19 Dec 2026, §15). The owner tries it on CI's APK; no tag is pushed until the owner asks. The name and the marks were looked at by the owner, and the name stays (Open 4, closed 19 Dec 2026, §15). **Owed before the tag**: the owner's trial on a phone (§11's two acceptance lines).
- **Chosen and drawn, ahead of its phase**: the launcher mark and the app's colour (19 Dec 2026, §7.10, §15): the product, 2 and 3 with the 6 they make, on the viola. Not yet seen on a phone.
- **Next**: Phase 2's planning session (§11). Phases 2 to 9 open with their planning session.

---

## 1. Tech stack

The family's, as ADR 0001 records it, at its versions of 17 Dec 2026.

| Concern | Choice |
|---|---|
| Language and build | Kotlin 2.4 (AGP 9's built-in Kotlin), Gradle 9.9, AGP 9.5, the version catalog and the convention plugins (`thatsthenumber.*`); Java 21 |
| SDK levels | `minSdk 34`, `targetSdk 37`, `compileSdk 37` |
| UI | Jetpack Compose, stable Material 3 in the family's design language (ADR 0002), edge-to-edge; the game's own tiles, keyboards, motion and feedback (§7) |
| Architecture | MVVM with unidirectional data flow; coroutines and `Flow`; Hilt |
| Persistence | Room for the games, their attempts, the notebook and the milestones (schema exported, every migration tested); DataStore (Preferences) for the settings |
| The numbers | Computed in `:core:domain` from their rules, the daily's orders too (§4.6). The notes, the Lattice's grids and Slide's problems ship as small files written by scripts in `tools/` (Python, as the family's) |
| Serialization | kotlinx.serialization: the navigation routes and the backup file |
| Background | Nothing. A daily reminder, if the owner wants one, is one inexact alarm a day, as the twin's (Open 12) |
| Navigation | Navigation 3 |
| Time | `java.time`, local dates for the daily; an injected clock and zone |
| Randomness | One seeded generator of the game's own in `:core:domain` (never `kotlin.random.Random`'s default, whose sequence is not a contract): the Game of the day and free play must give the same numbers on every phone and in every version |
| Sound and haptics | `SoundPool` with sounds generated by a script in the repository; the view's haptic constants, no `VIBRATE` |
| Testing | JUnit 4, Truth, Turbine, coroutines-test; Robolectric (Room, Compose UI tests); Room's `MigrationTestHelper` |
| Quality | Android Lint, ktlint through Spotless, the forbidden-permission check |
| License | GPL-3.0-or-later. Every dependency needs a GPL-3.0-compatible licence and the owner's approval |

No new dependency is foreseen: everything above is in the catalog already.

## 2. Project structure

```
thats-the-number/
├── app/                    # Application, MainActivity, the shell (Navigation 3), DI entry points
├── build-logic/            # Convention plugins
├── core/
│   ├── model/              # Pure Kotlin data classes
│   ├── domain/             # Pure Kotlin: the scripts, the feedback, a game, the daily, the number's facts,
│   │                       #   streaks, statistics, milestones, the share text, the backup format;
│   │                       #   later the engines of Slide, the Lattice and Rule
│   ├── data/               # Room, DataStore, repositories exposing Flow; the readers of the shipped files
│   ├── designsystem/       # The theme, and the game's own tiles and keyboards
│   └── testing/            # Shared test helpers
├── feature/
│   ├── home/               # The start page: the three dailies, the calendar, the other games
│   ├── game/               # The daily's game in its three scripts, the end card
│   ├── notebook/           # The numbers met and their cards
│   ├── progress/           # Statistics, streaks, milestones
│   ├── settings/           # Settings, your data, licences
│   ├── onboarding/         # First run and the guided first game
│   ├── slide/              # Phase 5
│   └── lattice/            # Phase 6; then rule, bridge, count and line, each with its phase
├── tools/
│   ├── draw_launcher_icon.py   # The launcher mark's three layers (§7.10)
│   ├── measure/            # The scripts behind this plan's figures
│   └── reference/          # The plan's rules in Python, for the engine's tests to be pinned against
└── docs/
    ├── adr/                # What was decided before this plan
    └── screenshots/        # The README's pictures
```

A module joins the build with its first code (ADR 0001). Features depend on `core:*`, never on each other. `:core:domain` stays pure: every rule of every game is tested on the JVM without Android.

## 3. Architecture overview

- **One engine per game, one shape for all.** A game in `:core:domain` is an immutable state and a function from a state and a move to the next state. The view model holds the state, the page draws it, Room stores the moves and not the state: a game taken up again is its moves played anew.
- **A script is data.** Factors, Digits and Numerals are three implementations of one interface (§4.1) under one game engine and one game page. A fourth script would be a new implementation, not a new page.
- **The number's facts are a pure function** of the number (§4.7), shared by the end card, the Notebook and every later game.
- **The clock is injected.** Nothing reads the system's date but one class; the daily, the streak and the archive are tested at midnight, across a change of time zone and with the clock set back.

---

## 4. The game engines (core design)

Everything in this section is `:core:domain`, pure Kotlin, and every rule is named in a test.

### 4.1 A script

A script says how a number is written as a row of tiles. `Script` (`FACTORS`, `DIGITS`, `NUMERALS`, in `:core:model`) names it; `NumberScript` (`:core:domain`) is what it does: its `keys`, a number's spelling (`spell(number): List<Int>`), a row's value (`value(row): Long`), and whether a row is well written (`check(row, setup): Refusal?`). A tile is an `Int`: the prime itself, the digit, or the letter's place among I V X L C D M (0 to 6). A number is a `Long`. A row being typed is its keys in the order they were pressed: `type(typed, key, setup)` adds a key, or leaves them as they were when the key is quiet, and `arrange(typed)` is the row they make.

| | Factors | Digits | Numerals |
|---|---|---|---|
| Keys | The primes of the level (2, 3, 5, 7, 11, 13, 17, 19, 23 in the daily: nine keys) | 0 to 9 | I V X L C D M |
| Spelling | The prime factors with their repeats, ascending | The decimal digits | The standard numeral, with the six subtractive pairs (IV, IX, XL, XC, CD, CM) |
| Tiles in the daily | Five | Four | Five, six or seven: the hidden numeral's own length |
| Well written when | The row is full. Nothing else is asked | The row is full, does not start with 0 and belongs to the game's family | The row is full and is the standard numeral of a number from 1 to 3999 |
| A refusal says | Nothing is refused | The nearest members of the family below and above | The standard numeral of what was meant |

In every script Enter does nothing until the row is full, and Delete takes away the key typed last. The engine answers a row that is not full with `Refusal.Incomplete`, and a row played on a game that is over with `Refusal.Finished`: neither is ever written on the page.

**Factors.** The row is kept ascending while it is typed: a key enters at its place among the tiles already there, so 7, 2, 3 reads 2 · 3 · 7. The page remembers the order of typing for Delete; the engine sees only the sorted row, and two orders of typing are one row. The value is the product, a `Long` (23⁵ is 6 436 343; the largest level's 47⁶ fits too). The hidden number of the daily is below 100 000 (the owner, §15, 18 Dec 2026, Open 14), and the page says so; an attempt may be any five primes.

**Digits.** `Family` (`MULTIPLES_OF_9`, `MULTIPLES_OF_11`, `MULTIPLES_OF_7`, `TRIANGULAR`, `SQUARES`, `MULTIPLES_OF_13`, `PRIMES`) has `contains(number)` and `nearest(number, digits)`, the members with that count of digits just below and just above (either may be missing at an end: below 1024 there is no four-digit square). The 0 key is quiet while the row is empty, so the page never has a row that starts with 0; the engine, given one, answers `Refusal.LeadingZero`. A row outside the family is refused with `Refusal.NotInFamily(below, above)`, and the page writes each neighbour so that it shows why it belongs (`Family.membership(number)`): a multiple as its product (3003 = 11 × 273), a square as its root (3025 = 55²), a triangular number as its sum (3003 = 1 + 2 + … + 77), a prime alone. The families' arithmetic is in whole numbers and exact: where a `Long` could not hold it, it throws and never answers.

**Numerals.** `Roman.write(number)` gives the standard numeral of 1 to 3999 and `Roman.read(letters)` reads any row leniently: left to right, a letter smaller than the one after it is taken away, every other is added (IIII is 4, IC is 99, VX is 5). A row is well written when `write(read(row))` is the row itself. Otherwise it is refused with `Refusal.NotStandard(written)`, the standard numeral of what was read ("IIII is written IV"), or with `Refusal.OutOfRange` when what was read is above 3999 (MMMM). A well-written full row always has the hidden numeral's length, because the row has that many places.

### 4.2 The feedback

One algorithm for the three scripts (`marks(row, hidden): List<Mark>`), in two passes: first every tile equal to the hidden one in its place is `RIGHT`; then, left to right, a tile is `ELSEWHERE` if the hidden row still holds an unmatched tile of its kind, otherwise `ABSENT`. Repeats are counted, never guessed: against 2 · 3 · 3 · 7 · 11 the row 2 · 2 · 3 · 5 · 7 is right, absent, right, absent, elsewhere.

A key takes its symbol's best mark over the rows played (`RIGHT` over `ELSEWHERE` over `ABSENT`); a key never played has none.

### 4.3 A game

- `GameSetup`: the script, the mode (`DAILY` in Phase 1; the archive's and free play's come with Phase 2), the date and the daily's number for a daily, the hidden number, the count of tiles, the count of attempts, the family in Digits.
- `GameState`: the setup, the rows played in order, the status (`PLAYING`, `WON`, `LOST`).
- `Game.play(state, row)` is pure: it answers a `Refusal`, or the next state with the row's marks (`Play.Refused`, `Play.Accepted`). A game is won when a row's marks are all `RIGHT`, lost when the attempts end. A refused row costs nothing. `Game.start(setup)` is the game not yet played.
- **Six attempts in Factors and Digits, four in Numerals** (the owner, §15, 18 Dec 2026, Open 7, from §4.9's measure).
- The marks are never stored: they follow from the hidden number and the rows. A game taken up again is its rows played anew (`Game.resume(setup, rows)`). A saved row is not asked again whether it is well written: it was when it was played, and it stays played if a family or a pool changes before 1.90.0.

### 4.4 The Hard option (Phase 2)

A right tile stays in its place and an elsewhere tile must be used again. In Digits and Numerals the row must also still be well written, which can leave very few rows: the option is offered there only if a test over the whole pool finds no position without a legal row (Open 11).

### 4.5 Hints (Phase 3)

Each takes one attempt, drawn in the row it spends (VISION §9): greater or smaller than the last row; one tile in its place. The family's rule in Digits is free and always at hand.

### 4.6 The daily

- **The first daily is 18 December 2026** (`Dailies.FIRST`), the day the game was decided. A date's `day` is the count of days from it, and the daily's number, shown as #n, is `day + 1`. No date before it can be played.
- **A pool** is every number a script can hide, computed from its rule (§6.1) and taken in ascending order.
- **The seeded generator** (`SeededRandom`) is SplitMix64: the state grows by `0x9E3779B97F4A7C15`, then `z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9`, `z = (z xor (z ushr 27)) * 0x94D049BB133111EB`, and the output is `z xor (z ushr 31)`. `nextInt(bound)` is the output's high 32 bits times the bound, shifted down by 32. From seed 0 its first outputs are `0xE220A8397B1DCDAF`, `0x6E789E6AA1B965F4`, `0x06C45D188009454F`.
- **A pool's order** is its Fisher–Yates shuffle with the pool's own seed (§6.1): for `i` from the last place down to 1, `j = nextInt(i + 1)`, and the two places are exchanged. It is computed when first asked for and kept; nothing is shipped.
- **Factors and Numerals** hide the order's entry at `day` modulo the pool's size. **Digits** takes its family from the day of the week (§6.2) and hides that family's entry at `day / 7` modulo its size, so that each family moves on once a week.
- `Dailies.on(date)` gives the three setups of a date, and `Dailies.of(script, date)` one of them; a date before the first daily has none. The day changes at local midnight; a game begun before midnight stays its own day's and can be finished.
- `DailyCalendar` is the one class that reads the time, from an injected clock and its zone: today's date, today's three setups, how long until the next local midnight. The phone's clock is taken at its word: set back, it gives an earlier day's numbers again, the same as they were.
- **The reference** is `tools/reference/daily.py`, which follows this section in Python and prints what the Kotlin tests pin: the generator's first outputs, each pool's count, the first five numbers and the checksum of each order (`h = h * 31 + value` from 17, as a wrapping `Long`), and the three numbers of twelve dates. The first three days:

| Date | # | Factors | Digits | Numerals |
|---|---|---|---|---|
| Fri 18 Dec 2026 | 1 | 20 230 = 2 · 5 · 7 · 17 · 17 | 3969, a square | 717 = DCCXVII |
| Sat 19 Dec 2026 | 2 | 16 731 = 3 · 3 · 11 · 13 · 13 | 8021, a multiple of 13 | 3519 = MMMDXIX |
| Sun 20 Dec 2026 | 3 | 24 794 = 2 · 7 · 7 · 11 · 23 | 2179, a prime | 169 = CLXIX |

- **The archive** plays any date from the first daily to today, and **free play** draws from a level's pool with the seeded generator, never repeating until the pool ends: both are Phase 2's.

### 4.7 The number's facts

A pure function from a number to its card: the factorisation, the divisors with their count and sum, the classes it belongs to (prime, square, cube, triangular, Fibonacci, perfect, abundant or deficient, palindrome, power of two), its numeral when it has one, its binary form. A class is added with its test and its three strings. The notes (§6.4) are joined by the number.

### 4.8 Streaks, statistics and milestones

As the twin's: a streak per script counts the dailies won on their own day; the archive's games enter the statistics and the calendar and mend nothing; a game with hints counts and is marked. Milestones are checked after every game and are never taken back.

### 4.9 First measures (18 Dec 2026, `tools/measure/daily_attempts.py`)

A greedy solver, near the best possible play; a person needs about one attempt more.

| Pool | Numbers | Attempts, on average | Lost in six |
|---|---|---|---|
| Factors: four tiles, primes to 11 | 70 | 2.4 | none |
| Factors: five tiles, primes to 23 | 1287 | 3.1 | none |
| Factors: five tiles, primes to 23, under 10 000 | 315 | 3.2 | none |
| Factors: five tiles, primes to 23, under 100 000 (the daily, Open 14) | 803 | 3.0 | none |
| Factors: six tiles, primes to 47, under 100 000 | 1855 | 4.1 | 5% |
| Factors: six tiles, primes to 97, under 100 000 | 2926 | 6.4 | 43% |
| Digits: four-digit multiples of 9 / 11 / 7 / 13 | 1000 / 819 / 1286 / 693 | 3.5 / 3.3 / 3.4 / 3.3 | none |
| Digits: four-digit primes | 1061 | 3.5 | none |
| Digits: four-digit squares / triangular numbers | 68 / 96 | 2.5 / 2.7 | none |
| Digits: four-digit palindromes | 90 | 4.7 | none |
| Numerals: five / six / seven / eight letters | 389 / 573 / 691 / 691 | 2.7 / 2.6 / 2.5 / 2.2 | none |

What follows from it:

- Factors and Digits sit where a six-attempt game should; the 25 primes below 100 are too many keys for six attempts, so the keyboard stops at 47.
- Numerals is easier the longer it is: its grammar says a great deal. Four attempts, and it is the script a new player starts from.
- Palindromes are left out (the feedback says too little), and so are the cubes (twelve numbers).
- Five tiles under 10 000 are 315 numbers, less than a year of dailies; without a cap they are 1287, up to 6 436 343, and with the real order in hand the first daily would have been 3 637 933 = 13 · 23 · 23 · 23 · 23: no longer a number anyone reads. Below 100 000 they are 803, more than two years, none longer than five digits, and no harder (Open 14).

**Taken again on the engine** (18 Dec 2026, step 5, `MeasuresTest` in `:core:domain`): every number of every pool of the daily hidden in turn and found by a greedy solver that plays through the engine's own marks, nothing sampled. The solver plays rows of the pool only, which no game refuses.

| Pool | Numbers | Attempts, on average | The most a number took | Given |
|---|---|---|---|---|
| Factors | 803 | 3.01 | 4 | 6 |
| Digits: multiples of 9 / 11 / 7 / 13 | 1000 / 819 / 1286 / 693 | 3.48 / 3.34 / 3.44 / 3.21 | 5 / 4 / 4 / 4 | 6 |
| Digits: primes | 1061 | 3.43 | 5 | 6 |
| Digits: squares / triangular numbers | 68 / 96 | 2.50 / 2.66 | 3 / 4 | 6 |
| Numerals: five / six / seven letters | 389 / 573 / 691 | 2.67 / 2.51 / 2.34 | 3 / 3 / 3 | 4 |

The first measures stand: no pool moved by more than a tenth, and no number of any pool is out of reach of the attempts given. The test pins the counts, the averages and the reach, so a rule that changed one would say so.

### 4.10 Slide (Phase 5)

- **Classic.** A board of four by four; two tiles to begin; a move slides every tile as far as it goes; two equal tiles that meet merge into their sum, and a tile made by a merge does not merge again in the same move (2 2 2 2 becomes 4 4); after a move that changed the board a new tile enters an empty cell, a 2 nine times in ten, otherwise a 4; the game ends when no move changes the board. The score is the sum of the tiles made.
- **The summit and the milestones** (the owner, §15, 18 Dec 2026, Open 1). `tools/measure/slide_reach.py`, four hundred games: at random, 128 is reached in 52% of the games, 256 in 8%, 512 never; keeping the tiles in a corner, 256 in 51% (after about 180 moves), 512 in 3% (about 300 moves), 1024 never. Each tile costs about twice the moves of the one before: 1024 about six hundred, 2048 over a thousand. So the classic greets every power the first time it is reached, and 2048 is its summit, not its win. On three by three 128 is already rare (1%); on five by five a random player reaches 1024 in 23% of the games: four by four is the board, and the other two are not planned.
- **Lenses.** A setting of the page, not of the engine: the tile's value is drawn as a number, an exponent, a binary number or a numeral.
- **Game of the day.** The new tiles come from the seeded generator, keyed by the date and the move's count: the same moves give the same game on every phone. Its length in moves is to be chosen by playing (Open 9).
- **Problems.** A position, the tiles to come, a goal tile and a count of moves. Where a new tile enters must be known before the move, or it is not a puzzle: the rule that says so is the first thing the prototype settles (Open 9). A problem is kept only when a search finds a solution in exactly its count of moves and none shorter.
- **Signs and Quotients** are prototypes first (VISION §8): nothing is promised.

### 4.11 The Lattice (Phase 6; the owner, §15, 18 Dec 2026, Open 2)

- **A grid** belongs to a number N with n divisors: n by n cells, every row and every column holding each divisor once.
- **Clues**: a sign on a border between two neighbours, "this divides that"; given numbers. A border without a sign says nothing.
- **The generator** (a script in `tools/`, its grids frozen in a file): a filled grid, a sign on every border that can carry one, givens until the solution is the only one, then signs and givens taken away while it stays so. A grid is kept only if the solver reaches its end by reasoning alone, and its level is the hardest step the solver needed.
- **First measure** (`tools/measure/lattice_unique.py`): a grid with one solution was found at every size tried, from four to nine.

| Grid of | Side | Signs kept | Numbers given | Out of borders |
|---|---|---|---|---|
| 8 (a chain) | 4 | 3 to 7 | 0 or 1 | 24 |
| 6 (two primes) | 4 | 2 to 4 | 1 to 3 | 24 |
| 12, 18 | 6 | 10 to 16 | 0 to 5 | 60 |
| 24, 30 | 8 | 18 to 43 | 0 to 13 | 112 |
| 36 | 9 | 42 to 59 | 2 to 10 | 144 |

- A number whose primes can be swapped (6, 30, 36) always needs a number given: the signs alone cannot tell 2 from 3. A number that is a prime's power (8, 16, 64) is a chain, where "divides" is "is smaller than": the first lesson.
- **The ladder**: the chains, then the first branch (6, 10, 15), then six divisors (12, 18, 20, 28, 45, 50), eight (24, 30, 40, 42), nine (36, 100, 196, 225); within a size, fewer clues.
- To be tried on the prototype (Open 10): a second sign for two neighbours whose product is N; boxes on the nine-by-nine grid.

### 4.12 Edge cases (all need unit tests)

- The feedback with repeats: a prime three times in the row and twice in the hidden number; a numeral's repeated letters; the digits of 1001.
- Factors: keys typed out of order; the same number typed in two orders is one row; the product's overflow at the largest level (`Long`, with the test at 47⁶).
- Digits: a leading zero; a number of the wrong length; a refusal at the two ends of a family (below the smallest member there is no "nearest below").
- Numerals: every number from 1 to 3999 written and read back; IIII, VV, IC, MMMM refused, each with what it says.
- The daily: the day's change at midnight with a game open; a time zone crossed; the clock set back; a pool's last day and the first of its second round (day 803 of Factors is day 0's number); the first daily's date, and the day before it, which has none.
- Slide: 2 2 2 2 and 4 2 2 in each direction; a move that changes nothing brings no tile; the same seed and the same moves give the same board.
- The Lattice: every shipped grid has one solution (a test solves them all).

---

## 5. Data model

### `:core:model` (pure)

`Script`, `Mark` (`RIGHT`, `ELSEWHERE`, `ABSENT`), `Family`, `GameMode`, `GameSetup`, `GameState`, `GameStatus`, `Refusal`, `UserSettings`; later `Level`, `HintKind`, a number's facts, the notebook's entry, `Milestone`. The appearance's enums are there already.

### Room (`ThatsTheNumberDatabase`, file `thatsthenumber.db`, the name the backup's allowlist already carries; version 1 with Phase 1)

| Table | Columns | Notes |
|---|---|---|
| `games` | `id`, `script`, `mode`, `daily_date` (epoch day, for a daily), `level` (for free play, from Phase 2), `family` (Digits), `hidden` (the number), `tiles`, `attempts`, `hard`, `status`, `started_at`, `started_on` (the local date it was started on, an epoch day), `finished_at`, `practice` (0 for the counted game; 1, 2… for a finished day's replays, from Phase 2) | The hidden number is stored with its game, so a game already played keeps its number if an order changes before 1.90.0 (Open 13). A daily's counted game is one per script and date: a unique index on `(script, daily_date, practice)`. The marks are never stored |
| `rows` | `game_id`, `position`, `kind` (`attempt`; a hint's kinds from Phase 3), `tiles` (the row's tiles, as numbers with a space between) | Cascade on the game's delete |

The columns that Phase 1 does not yet write (`level`, `hard`, `practice`) are in version 1 all the same: they are the daily's own, and a migration for each would buy nothing. The notebook and the milestones are Phase 3's tables, Slide's and the Lattice's their own phases': each with its migration and its test.

`GameRepository` saves a game after every row in one transaction (the row, and the status when it ends) and gives a script's game of a date as a `Flow`; a game is taken up by replaying its rows through `Game.resume` (§4.3), which does not ask a saved row again whether it is well written. A script's counted game of a date is begun once, whoever asks (`dailyGame`), for a date from the first daily to today and never for one to come; one already begun is given back whatever the clock says now.

**The names on disk** are written out one by one (`Stored`, pinned by `StoredTest`) and are never an enum's own name, so that a name changed in the code changes nothing a phone has saved: a script is `factors`, `digits` or `numerals`; a mode `daily`; a status `playing`, `won` or `lost`; a family `multiples_of_9`, `multiples_of_11`, `multiples_of_7`, `triangular`, `squares`, `multiples_of_13` or `primes`; a row's kind `attempt`. A row's tiles are the engine's own (a prime, a digit, a numeral's letter by its place in `IVXLCDM`), in Factors in the ascending order they were played in. `started_at` and `finished_at` are milliseconds from the epoch. A game written with a name this version does not know, or with rows that cannot be its own, is an error and never a game made up.

### DataStore (Preferences), file `settings` (already in the allowlist)

Phase 1: the appearance (theme, dress, typeface), which the theme reads today from its defaults: the keys `theme` (`system`, `light`, `dark`), `palette` (`paper`, `vivid`) and `font` (`google_sans`, `inter`, `system`), read by `SettingsRepository` into `UserSettings`, whose defaults are the phone's light or dark, the vivid dress and Google Sans. A setting is never a reason to stop: a name this version does not know reads as its default, and a file that is no settings file any more is replaced by an empty one. The levels, Hard, sound, touch, motion and the lens come with their phases.

### Backup

One file of the app's own, written and read through the Storage Access Framework, checked before anything is replaced (Phase 3).

## 6. The numbers

### 6.1 The daily's pools

Computed, never listed by hand. Their counts, the first numbers of their orders and their checksums are pinned in `:core:domain`'s tests against `tools/reference/daily.py`.

| Pool | Rule | Numbers | Seed | The order starts |
|---|---|---|---|---|
| Factors | The products of five primes from 2 to 23, repeats allowed, below 100 000 (Open 14) | 803 | 101 | 20230, 16731, 24794, 5775, 10948 |
| Digits, multiples of 9 | From 1008 to 9999 | 1000 | 201 | 9567, 4194, 7011, 1647, 4518 |
| Digits, multiples of 11 | From 1001 to 9999 | 819 | 202 | 5434, 8162, 5610, 8030, 2409 |
| Digits, multiples of 7 | From 1001 to 9996 | 1286 | 203 | 1575, 2436, 1792, 5264, 4809 |
| Digits, triangular numbers | n(n + 1)/2 with four digits, from 1035 to 9870 | 96 | 204 | 5460, 3486, 1770, 5151, 1891 |
| Digits, squares | From 32² to 99² | 68 | 205 | 3969, 8464, 4900, 1089, 2916 |
| Digits, multiples of 13 | From 1001 to 9997 | 693 | 206 | 8021, 2821, 9555, 5291, 5252 |
| Digits, primes | From 1009 to 9973 | 1061 | 207 | 2179, 1373, 3083, 1823, 5927 |
| Numerals | The numbers from 1 to 3999 whose numeral has five, six or seven letters, from 18 to 3990 | 1653 | 301 | 717, 3519, 169, 1053, 2511 |

The pools of the other levels (VISION §9) are fixed with free play, in Phase 2.

### 6.2 The families of Digits

The week (the owner, §15, 18 Dec 2026, Open 7), easy to hard: Monday the multiples of 9, Tuesday of 11, Wednesday of 7, Thursday the triangular numbers, Friday the squares, Saturday the multiples of 13, Sunday the primes. The page says the family before the first row. Each has its rule in a sentence, at hand during the game from Phase 3.

### 6.3 The orders

An order is not a file: it is its pool, its seed and §4.6's shuffle, pinned by the tests. Until 1.90.0 a pool or a seed may still change (Open 13); from then on a pool that grows adds at the end of its order and never moves a number already given to a date.

### 6.4 The notes

A note is two or three sentences on a number that has a story, in the three languages, each written in its language, with its source in the file and not on the card. Drafted by Claude, read by the owner before it ships (Open 8). A wrong fact about a number is the worst fault this app can have: no note ships without its source checked.

### 6.5 The grids and the problems

Generated by scripts in `tools/`, frozen as files, each solved again by a test.

## 7. The look and feel of the game

### 7.1 The family's language, and where a game departs

The family's design system, copied (ADR 0002): the generated dresses, the typefaces, the shapes, the springs, the page gutter, the accessibility checks; no dead control. This game's own: the tile, the three keyboards, the feedback, the motion and the sounds. Who plays the twin must feel at home: what the two games share (a tile's shapes, a key's press, the words for the marks) is the same in both, and is different only where a number asks for it.

### 7.2 The feedback: colour and shape together (the owner's choice, §15, 18 Dec 2026)

The marks are said by colour **and** shape (VISION §6), never colour alone, and the colours are the game's own, never the dress's:

| Mark | Colour | Shape | Symbol |
|---|---|---|---|
| Right place | a deep ink blue (`#233A7A`) | the tile stays square (corner 22% of its side) | white, 10.7:1 |
| Elsewhere | the family's amber (`#FDB528`) | the tile becomes round (corner 50%, a circle): "somewhere else in the number" | a dark ink (`#2B1B00`), 9.4:1 |
| Absent | the dress's quietest ground (`surfaceContainerHighest`), no border | the tile sinks (smaller by 4%, no edge under it) | the quiet ink (`onSurfaceVariant`) |

**Chosen by the owner on a board of three** (§15, «Phase 1, step 2: the board»), the board's proposal A, «Ink and amber». The three kept the shapes, the amber and the absent tile, and changed the right place alone: the ink blue, a petrol (`#0B4F63`) and a violet (`#55308C`). The ink is the furthest from the amber under every sight measured (`tools/measure/mark_colours.py`; OKLab's distance times 100, where about 2 is a difference just seen): 52.9 with normal sight, 47.8 under protanopia, 55.0 under deuteranopia, 46.5 under tritanopia, 45.2 in grey. It is the twin's pair, so who plays one is at home in the other (§7.1), and it leaves the app's own colour free (Open 6). The Vivid dress's primary is an azure near the ink: on the game page nothing beside the marks wears it (step 4).

**On a dark page** (the dark dresses, a dark wallpaper's colours) the right place carries a rim of its own hue, `#9DB0EA`, 1.5 dp: there the ink blue is nearly as dark as the page and as an absent tile's ground, both square, and the rim keeps it 3:1 from every dark ground (5.8:1 at the least). On a light page there is none.

**A tile has a thickness.** A tile set down stands on an edge at its foot, 7% of its side (4 dp on the grid's 56 dp tile, the same drawing on a smaller one). A symbol typed: the tile's 2 dp outline, thicker by the edge below, the ground as a face inside it. The right place and elsewhere: the mark's own colour, deeper (`#16264F` under the ink blue, `#C98500` under the amber), growing with the colour as the row is revealed. An absent tile loses its edge as it sinks, and an empty tile, a place still to fill, has none: so "sunk" is drawn against two marks that stand. The symbol stands in the middle of the face, above the edge, and the edge is never under a symbol, so every ink keeps its contrast.

**A symbol is half its tile's side high, whatever its digits** (the owner's choice on the same board, over a smaller size for a prime of two digits and over a smaller size for all): 23 is as tall as 2, a row is written by one hand, and two digits stand at their ease on a round tile down to 34 dp. Its size is the tile's, not the text size's (the `tileSymbol` role).

**A shape is a share of the tile's side, never pixels**: the same square and the same circle at every size and on every screen. `GameTileTest` reads the shapes and the colours off the drawing itself.

**A row's value stands at the row's end, with no sign before it** (the owner's choice on the same board, over an equals sign and over a line under the row): the values of the rows stand in a column and are compared at a glance, and six rows of Factors are 292 dp high on a 360 dp phone. The column is as wide as the largest value a row can have (6 436 343 in Factors, 3 888 in Numerals), so the tiles never move as a row is typed. On a 360 dp phone that leaves tiles of 44 dp in Factors and 34 dp in Numerals; on a 411 dp one, 54 and 41.

In the code: `FeedbackColors`, `markStyle` and `GameTile` in `:core:designsystem`; `ContrastTest` pins every ink at 4.5:1 on its ground and the rim at 3:1 on the dark ones.

### 7.3 The game page (Phase 1)

Top to bottom, in the page's column (`pageGutter()` on each side):

- **The top bar**: back, and the game's line in the `eyebrow` role, "Factors · #12".
- **What is hidden**, one sentence under it: in Factors "Five primes. A number below 100 000."; in Digits the family, "A multiple of 11"; in Numerals "A numeral of six letters".
- **The grid**: the tiles across, the attempts down, the tiles as large as their room allows and 56 dp at the most. Across, a row is always whole: seven letters with their value are about 34 dp a tile on a 360 dp phone. Down, never under 44 dp: where the rows have too little room (a large text, a short window) the page scrolls.
- **A row's value**, in digits with the language's own separators: at the row's end, in tabular figures, quiet until the row is revealed. In Factors it is the product and changes with every key; in Numerals it is the number the letters read as; in Digits the row is the value and nothing is repeated. Its place is §7.2's, confirmed on the board. It is written at the grid's size (16 dp), not the text's, in a column as wide as the largest value a row of the game can have, so the tiles never move; a row's room is counted in whole pixels.
- **The key of the marks** under the grid while a game is played: each mark's tile in small with its words, quiet, wrapping at a large text size.
- **The refusal's line** above the keyboard, never a toast: the sentence of §4.1's refusal, and the row shakes. It stays while the row is put right and goes when a row is played or refused anew. It is outside what scrolls, and keeps the room of two lines whether it speaks or not; Factors, where nothing is refused, has none.
- **The keyboard**: two rows of symbols and a third with Enter at its start and Delete at its end, every key at least 48 dp each way, each key in its symbol's best mark by colour and by a small mark of its shape. Factors: 2 3 5 7 11, then 13 17 19 23. Digits: 1 2 3 4 5, then 6 7 8 9 0. Numerals: I V X L, then C D M. A key that would do nothing is quiet, takes no touch and says so to TalkBack: Enter until the row is full and Delete on an empty row, both dimmed; a symbol when the row is full and the 0 on an empty row, drawn as they are. A hardware keyboard types digits and letters (in Factors, the primes of one digit); the phone's own keyboard is never used.
- **A game that is over** shows its rows, the rows not played closed, and the end card in the keyboard's place.

### 7.4 The end card, in its first form (Phase 1)

The line the name stands for when the number is found (§7.8), or what it was when it is not; **the number large**, in the `heroNumber` role, on one line; under it its three scripts, each with its name (the factors, the digits, the numeral when the number is below 4000); under a hairline how the game went ("Found in 3 attempts", or "All 6 attempts used"). The factors are the number's own, whatever the script it was hidden in (`primeFactors`, §4.7). The facts, the note, the share and the notebook's mark join it in Phase 3.

### 7.5 Motion

Every moment has its movement, every movement collapses to a fade under reduced motion, and no animation gates information: a mark can be read, and by TalkBack too, as soon as the row is played.

| Moment | Movement |
|---|---|
| A key pressed | as the twin's key: it goes down on its edge under the finger |
| A tile typed | the tile pops with the game's spring (`playful`); in Factors the tiles already there make room for it at its place, and the product turns to its new value |
| A row revealed | tile by tile, 70 ms apart, the mark's colour fills while the tile takes its shape; then the row's value settles, from quiet to ink |
| A row refused | the row shakes sideways on a spring, and the line above the keyboard says why |
| A number found | the row's tiles lift one by one in a wave, the victory line arrives, the rows not played close, the end card rises with the number |

A page replays nothing: what it sees when it is drawn is at rest (a game taken up, a page the phone turned, a game opened when it is over), and only what happens on it moves. The tiles keep their size when the keyboard leaves.

### 7.6 Haptics and sound

Phase 1: the view's haptic constants on a key, a refusal and a win, no `VIBRATE`: the keyboard's tap, a rejection, a confirmation once the row found is revealed. The phone's own setting is followed; the app's switch and the sounds come with Phase 4.

### 7.7 Accessibility

- A tile is not a target; a key is, at 48 dp, with its symbol and its mark as its label ("7, elsewhere").
- TalkBack reads a revealed row as one sentence, the value last: "2, right place. 2, not in the number. 3, right place. 5, not in the number. 7, elsewhere. 420." A numeral's row reads its letters one by one, then its value.
- The row being typed is read back as it changes, with its value, from where the player stands: "Row 3 of 6", then "Row 3 of 6, typing: 2. 7. 14."
- TalkBack is told, in polite live regions: the row played once it is revealed, every refusal, and how the game ended. The row is there to be read from the moment it is played.
- Every page's tests call `assertAccessible()` and `walkPage()` at twice the text size and on an open foldable.

### 7.8 The words

**The games' names** (the owner, §15, 18 Dec 2026, Open 3), each written in its language:

| Working name | English | Italian | Spanish |
|---|---|---|---|
| The daily | Today's number | Il numero di oggi | El número de hoy |
| Factors | Factors | Fattori | Factores |
| Digits | Digits | Cifre | Cifras |
| Numerals | Numerals | Romani | Romanos |
| Slide | Slide | Scorri | Desliza |
| The Lattice | Lattice | Reticolo | Retículo |
| Rule | Rule | Regola | Regla |
| Bridge | Bridge | Ponte | Puente |
| Count | Count | Conti | Cuentas |
| Line | Line | Retta | Recta |

**Phase 1's sentences**, as drafts: the step that writes them reads them again in each language, takes the twin's own words wherever the two games say the same thing, and uses plurals wherever a count appears. Numbers enter a sentence already written with the language's separators.

| What | English | Italian | Spanish |
|---|---|---|---|
| Found | That's the number. | Ecco il numero. | Ese es el número. |
| Missed | It was %s. | Era %s. | Era %s. |
| How it went | Found in one attempt / in %d attempts | Trovato in un tentativo / in %d tentativi | Encontrado en un intento / en %d intentos |
| The marks | right place, elsewhere, not in the number | al posto giusto, altrove, non nel numero | en su sitio, en otro sitio, no está en el número |
| Hidden, Factors | Five primes. A number below %s. | Cinque primi. Un numero sotto %s. | Cinco primos. Un número por debajo de %s. |
| How it went, missed | All %d attempts used | Finiti i %d tentativi | Se acabaron los %d intentos |
| Hidden, Numerals | A numeral of %d letters | Un numero romano di %d lettere | Un número romano de %d letras |
| The families | A multiple of %d · A triangular number · A square · A prime | Un multiplo di %d · Un numero triangolare · Un quadrato · Un numero primo | Un múltiplo de %d · Un número triangular · Un cuadrado · Un número primo |
| Not in the family | %1$s is not a square. The nearest: %2$s and %3$s. | %1$s non è un quadrato. I più vicini: %2$s e %3$s. | %1$s no es un cuadrado. Los más cercanos: %2$s y %3$s. |
| Not standard | %1$s is written %2$s. | %1$s si scrive %2$s. | %1$s se escribe %2$s. |
| Out of range | Numerals stop here at %1$s, %2$s. (MMMCMXCIX, 3,999) | Qui i numeri romani si fermano a %1$s, %2$s. | Aquí los números romanos llegan hasta %1$s, %2$s. |
| The keys | Enter · Delete · Back | Invio · Cancella · Indietro | Enviar · Borrar · Atrás |
| The row being typed | Row %1$d of %2$d · Row %1$d of %2$d, typing: %3$s | Riga %1$d di %2$d · Riga %1$d di %2$d, in scrittura: %3$s | Fila %1$d de %2$d · Fila %1$d de %2$d, escribiendo: %3$s |
| A daily's state | To play · Under way · Found in %d · Missed | Da giocare · In corso · Trovato in %d · Mancato | Por jugar · En curso · Encontrado en %d · Fallado |

A refusal with one neighbour only has its own sentence ("The nearest: %2$s.", "Il più vicino: %2$s.", "El más cercano: %2$s."), and each family has its own "is not" sentence: a string per family, never a sentence assembled from pieces (the multiples share one, with the divisor in it). A neighbour's formula ("3,025 = 55²") is the same in every language and never breaks at a line's end. As written in step 4 (§15): the sentences are in `:feature:game`'s resources, a daily's state in `:app`'s.

### 7.9 The provisional start page (Phase 1)

In `:app`'s shell until Phase 2's `:feature:home` takes its place: the name, today's date, and one row per script with its name, the daily's number and its state (to play, under way, found in n, missed). A touch opens the script's game of today. A game opened with no row played is still to play; a date before the first daily has no rows. It is a page to reach the game from, with its heading and its tests, and nothing more is drawn on it.

### 7.10 The mark and the app's colour (the owner's choice, §15, 19 Dec 2026)

**The mark is the product**: two white tiles, 2 and 3, and on them the tile they make, 6, amber and still turned by 10 degrees, as if it had just been set down. It is Factors in its smallest case, a number is the primes that compose it; and it is the twin's gesture, the last tile landing, in a figure of its own. The tiles are the game's (§7.2: a corner 22% of the side, a symbol half the side high, Google Sans Bold's digits cut out of them so that the ground shows through), 20.5 units of the icon's 108 where the twin's are 18.4, 11% larger. The three stand inside the family's keyline, reaching 27.9 of its 28.

**The app's colour is the viola**, a violet, `#853DC2`: the mark's ground runs from `#A064DB` at the upper left to `#5E218F` at the lower right. It is the amber's complement, 44.7 from it and the furthest of the board's four, and it stands between the family's indigo and its berry: 10.7 from the first and 11.5 from the second with normal sight (`tools/measure/app_colour.py`; OKLab's distance times 100, where about 2 is a difference just seen). No vivid hue was left free, and the family's own colours already stand as near: its green and its laguna at 10.3, its sky and its indigo at 12.8. Under protanopia the viola and the indigo are one colour (1.1): there the symbol tells the two apps apart, since nothing is said by colour alone. White on it is 6.1:1. It is not §7.2's violet, the board of the marks' proposal C, which was a mark's colour and was not taken.

**It is drawn in the family's series**: the ground in the app's colour, lit from the upper left; a white symbol with one amber accent, every shape lit the same way; no shadow; the themed icon the same tiles in one ink. `tools/draw_launcher_icon.py` writes the adaptive icon's three layers (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`): the script is the drawing, and the files are never edited by hand.

**Inside the app the viola is nowhere yet.** On the game page a colour is a mark's (§7.2); where a page wears the app's colour, and in which tones on a light page and on a dark one, is Open 16.

### 7.11 Later phases

- **Sharing** (Phase 3): a picture of the app's own and a line of text, without the number.
- **The start page** (Phase 2): the three dailies first; a game appears below them only when it can be played.

## 8. Notifications and system surfaces

None, unless the owner wants the twin's daily reminder (Open 12). No home-screen card is planned.

## 9. Battery rules (non-negotiable)

No service, no polling, no wakelock, no exact alarm, no periodic worker. A game is idle when it is not touched: no animation runs on a page at rest.

## 10. Permissions and manifest

None. `ForbiddenPermissions.kt` is the gate, and the build fails on the merged manifest.

---

## 11. Delivery phases

**Everything in VISION §8 is planned, in ten phases, and each phase closes a version** (the owner, §15, 18 Dec 2026, «The versions from 1.0»): the first is 1.0.0, then 1.10.0, 1.20.0, and so on to 1.90.0, the app whole. The steps of ten leave room: a phase added between two takes a number between them (1.35.0), and a mend after a phase is a patch (1.10.1). The version is `thatsthenumber.versionName`, bumped in the phase's last PR with its `CHANGELOG.md` section; the version code follows from it (1.10.0 is 11000). Every version is an ordinary one for `release.yml`, which stays as it is and as the twin's; a tag is pushed only when the owner asks (Open 13), and **the first tag, whichever version it is, waited for Open 4**: the name and the marks checked by hand on the stores and the registers, done by the owner on 19 Dec 2026 (§15).

Each phase ends with a merged PR, green CI, its acceptance met and something new to play: no version is a phase of plumbing alone. The phases need **a look on a physical device**.

**A phase opens with its planning session** (How it is made). Phase 1 has had its own; the steps written below for Phases 2 to 6 are what each must hold, not yet what a session builds from, and Phases 7 to 9 are a line each.

**How to run a step** (the family's): one step is one session. Read CLAUDE.md, the step and the files it names; build it with its tests (the domain's first); run `spotlessApply`, `test`, `:app:lintDebug` and `:app:checkForbiddenPermissions`; look at the screenshots the step changes; tick the step, record its decisions in §15, and add its line to `CHANGELOG.md`'s Unreleased section in the player's words. A step that changes a decision already recorded says so, and the owner confirms it before anything is built.

| Phase | Version | What can be played when it ends |
|---|---|---|
| 0 | 0.1.0 | Nothing: the foundations and the plan |
| 1 | 1.0.0 | Today's number in the three scripts |
| 2 | 1.10.0 | The start page, the archive, free play with its levels |
| 3 | 1.20.0 | The hints, the number's card, the Notebook, Progress, your data |
| 4 | 1.30.0 | The daily whole: first run, settings, sound, the mark |
| 5 | 1.40.0 | Slide |
| 6 | 1.50.0 | The Lattice |
| 7 | 1.60.0 | Rule |
| 8 | 1.70.0 | Bridge |
| 9 | 1.80.0 | Count and Line |
| 10 | 1.90.0 | Everything, looked at again as one app |

### Phase 0 — Foundations (0.1.0)

- [x] The build, the design system, CI, the keys, a placeholder page (17 Dec 2026, ADR 0001 and 0002)
- [x] The vision and this plan (18 Dec 2026)

### Phase 1 — A daily played (1.0.0)

Planned to the detail a session builds from (§15, 18 Dec 2026, «Phase 1 in detail»): §4.1 to §4.3 and §4.6, §5, §6.1 to §6.3, §7.2 to §7.9. Five steps, each a session and a PR, in this order; step 2 stops for the owner's choice.

- [x] **Step 1, the engine** (18 Dec 2026, §15). `:core:model` and `:core:domain` join the build. The three scripts with `Roman` and `Family` (§4.1), the feedback (§4.2), `Game` (§4.3), `SeededRandom`, the pools, the orders and `Dailies` (§4.6, §6.1). Every value `tools/reference/daily.py` prints is pinned in a test; every case of §4.12 that is the daily's is named in one; every numeral from 1 to 3999 is written and read back; every member of every family is accepted and its two neighbours refused. No Android in either module.
- [x] **Step 2, the board** (18 Dec 2026, §15). The feedback, the tile and the row's value drawn (§7.2), as a page of pictures made from Compose previews of the real tiles, with the three proposals side by side. **The owner chooses**; the choice is recorded in §15, the colours enter `:core:designsystem` with `ContrastTest`'s pairs, and §7.2 is rewritten as what was chosen.
- [x] **Step 3, the data** (18 Dec 2026, §15). `:core:data` joins the build: `ThatsTheNumberDatabase` version 1 with its schema exported (§5), `GameRepository`, `SettingsRepository`, the injected clock and zone, the ticker that says when the day changes. Tested on Robolectric: a game saved row by row and read back, the unique index, a game taken up after the process is gone.
- [x] **Step 4, the page** (18 Dec 2026, §15). The shell on Navigation 3 with the provisional start page (§7.9); `:feature:game` (§7.3): the grid, the three keyboards with their marks, the hidden sentence, the row's value, the refusals' line, the first end card (§7.4); the strings of §7.8 in the three languages, read again in each. UI tests from states with `assertAccessible()` and `walkPage()`; the screenshots looked at.
- [x] **Step 5, the hand** (built 18 Dec 2026; its seven tests owed, and a tile's slide, 19 Dec 2026, §15). The motion of §7.5 with the reduced motion's fades, the haptics of §7.6, TalkBack's sentences of §7.7 with their tests. The measures of §4.9 taken again on the engine's own pools. `thatsthenumber.versionName` to 1.0.0 and the version's `CHANGELOG.md` section.

**Acceptance:**
- [ ] Today's number of each script played from the start page, closed in the middle and taken up again (a test through the page's view model, Room and the real engine; then on a phone). The test is step 4's (`StartViewModelTest`, `GameViewModelTest`); the phone remains.
- [x] The same date gives the same three numbers in every test run, and they are the reference's (`DailiesTest`, step 1).
- [x] At twice the text size and on an open foldable nothing is cut; a seven-letter numeral's row is whole on a 320 dp phone (`GameScreenTest`, `StartPageTest`, and their pictures, step 4).
- [ ] On a phone: the reveal at the screen's refresh rate; TalkBack through a whole game. The owner's, on CI's APK of 1.0.0.

### Phase 2 — Start, the archive and free play (1.10.0)

- [ ] `:core:domain`: the archive, free play's draw, the levels, the Hard option (§4.4), streaks (§4.8)
- [ ] `:feature:home`: today's number for each script (waiting, in progress, found in n, missed), the streak, the calendar with the archive's games, free play with its level, Hard
- [ ] The change of day seen live

**Acceptance:** a missed day caught up from the calendar without mending the streak; a free game at each level of each script.

### Phase 3 — What a game leaves (1.20.0)

- [ ] The number's facts (§4.7) and the card on the end page
- [ ] The hints, drawn in the rows they spend; the family's rule at hand (§4.5)
- [ ] The first notes, with their sources, read by the owner (Open 8)
- [ ] `:feature:notebook`: the numbers met, their cards, search
- [ ] Statistics and milestones (§4.8); `:feature:progress`
- [ ] The backup file and Your data's page; the shared picture and the share text

**Acceptance:** a copy saved, the app's data cleared, the copy brought back with every game, number and milestone; every fact on a card tested over its whole range.

### Phase 4 — The daily, whole (1.30.0)

- [ ] `:feature:onboarding` and the guided first game, in Numerals
- [ ] `:feature:settings`; the sounds, from a script
- [x] The mark and the app's colour, chosen by the owner on a board (Open 6), ahead of its phase (19 Dec 2026, §7.10)
- [ ] TalkBack through a whole game on a phone

**Acceptance:** somebody who has never seen the app finds the first number without reading a rule; the daily lacks nothing the vision promises for it.

### Phase 5 — Slide (1.40.0)

- [ ] The engine with §4.12's cases; the measure of §4.10 taken again on it
- [ ] A prototype of Problems that settles where a tile enters (Open 9), then the generator and its frozen file
- [ ] `:feature:slide`: Classic with its milestones, Lenses, the Game of the day, Problems; its tables in the database, with the migration and its test
- [ ] Signs and Quotients as prototypes, shown to the owner, built only on the owner's word

### Phase 6 — The Lattice (1.50.0)

- [ ] The solver by reasoning and the generator; the ladder's first hundred grids, frozen and tested
- [ ] `:feature:lattice`: the grid, notes in a cell, the sign, the end card
- [ ] Open 10 tried on the prototype and asked

### Phase 7 — Rule (1.60.0)

- [ ] Planned in its own entry of the log before it is built: the rules' list by level, how many tests a game allows, the exam, the board of the hundred numbers

### Phase 8 — Bridge (1.70.0)

- [ ] Planned in its own entry of the log: the numbers that read well in the three scripts at once, the attempts, what solving one script gives to the others

### Phase 9 — Count and Line (1.80.0)

- [ ] Planned in their own entries of the log. They are the two smallest games and the last to come: if the road has grown long when they are reached, they are the first the owner can leave out

### Phase 10 — Everything, as one app (1.90.0)

- [ ] The start page with every game on it, looked at again as a whole; the guided first game and the settings reread for the games that came after them
- [ ] The Baseline Profile; the README's pictures
- [ ] Every frozen order, grid and problem pinned for good (Open 13); `CHANGELOG.md`'s section

### Google Play and F-Droid (optional, later)

Not scheduled.

---

## 12. Testing strategy

- **The domain first**: every rule that decides a mark, a number, a date or a streak has its test before its page.
- **Whole pools, not samples**: a pool is small enough to be walked whole in a test (every numeral read back, every shipped grid solved, every family member accepted and its neighbours refused).
- **Frozen things are pinned**: the orders, the grids and the problems by checksum; the seeded generator by its first values; the daily against `tools/reference/daily.py`.
- **Pages from states**, with `assertAccessible()`, `walkPage()` and their screenshots.
- **A page's motion, with the clock stopped**: the test tells the page of every state it writes and counts each moment from the frame that draws it; a view model's test has the database answer on the thread that asks. A test that is red once and green once on the same files is a fault to find, not a run to repeat (§15, 19 Dec 2026).
- **Migrations**, each with its test, from the first. `SchemaTest` pins every version's identity hash as it was committed, asks the code for its own, and opens the first release's file, with a game in it, through the builder the app uses: Room's helper holds a file to the exported schemas and never to the code, and Room writes the current version's schema anew at every build.

## 13. Working with Claude Code

- Read CLAUDE.md, VISION.md and the step before touching anything. A session starts from the repository alone: what it needs and does not find here is asked, not guessed.
- A phase whose part of this plan is not yet at Phase 1's detail is planned first, in a session of its own (How it is made).
- Never invent a game, a rule, a number's fact or an answer the owner has not given: a doubt is a question in §15's Open, with a proposal.
- A figure in this plan comes from a script in `tools/measure/`; a design is felt on a prototype before it is promised.
- The names of §13 of the vision never enter the code, the strings or the README.

## 14. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Too many games, each half done | One phase, one game, one version: a game is whole before the next begins, and the daily is whole (1.30.0) before any other (§11) |
| The whole app far away, and nothing in the owner's hands meanwhile | Every phase ends on something to play and on a version that can be installed |
| A version called 1.0.0 that is only the first phase | It is tagged only when the owner asks; its `CHANGELOG.md` section says what is there and what comes with the next versions |
| Factors feels like coloured tiles, not numbers | The value beside every row, the product while typing, the card at the end; if it still does, the prototype says so before Phase 2 ends |
| A wrong fact on a card | Facts computed and tested over whole ranges; notes with a checked source, read by the owner |
| A frozen order that must change | It cannot: an error is mended by adding at the end, and a date already played keeps its number |
| Problems that are not puzzles | Nothing is shipped until the entry rule is settled on a prototype (Open 9) |
| A name or a look too near another's | Own names and own look throughout; the registers checked by hand before the release (Open 4, done 19 Dec 2026) |
| The measures flatter the game | They are a solver's: the counts of attempts are felt by playing, and can still change until 1.90.0 (Open 13) |
| A new session builds on what it guesses | A phase is planned before it is built, in the repository; `tools/reference/` gives the engine's tests values that do not come from the engine |

---

## 15. Decisions log and open questions

### Open

What is still to decide, in one place, each with a proposal. A new question is written here and asked before it is built.

- [x] **1. Slide's summit.** Closed by the owner (§15, 18 Dec 2026, «Everything in 1.0»): the classic rules with 2048 as the summit and every power a milestone; no game at 1024 (§4.10).
- [x] **2. The Lattice.** Closed by the owner (the same entry): yes, alone of its kind, ahead of Rule (§4.11).
- [x] **3. The games' names** in the three languages. Closed by the owner (§15, 18 Dec 2026, «Phase 1 in detail»): §7.8's table.
- [x] **4. The name and the marks**, checked by hand on the stores and the registers before the first tag is pushed (§11). Closed by the owner (§15, 19 Dec 2026, «Open 4 closed»): no app, no game and no registered mark of this name was found, only names like it; the marks of VISION §13 are as the vision writes them. The name stays *That's The Number*.
- [x] **5. Spanish** among the interface's languages (ADR 0001). Closed by the owner (the same entry): yes, as the twin.
- [x] **6. The mark and the app's colour.** Closed by the owner's choice on a board (§15, 19 Dec 2026, «The mark and the app's colour»): the product, 2 and 3 with the 6 they make, amber and just set down, on the viola (§7.10).
- [x] **7. The attempts, the pools and the week** (§4.3, §4.9, §6.2). Closed by the owner (the same entry), who took the proposals: six attempts, and four in Numerals; the daily numerals of five to seven letters; the week of §6.2. One of the four, Factors' daily without a cap, was taken back by Claude the same day on what the real numbers showed, and became Open 14.
- [ ] **8. The notes** (§6.4): how many for Phase 3, and which numbers. Proposal: every number that a daily of the first year hides and that has a story, and no fewer than fifty.
- [ ] **9. Slide's Problems and Game of the day**: where a tile enters in a problem; the day's game's length; whether the classic has an undo. Proposals after the prototype; no undo.
- [ ] **10. The Lattice's second sign and the boxes** (§4.11).
- [ ] **11. Hard in Digits and Numerals** (§4.4): offered only if the test finds no dead end.
- [ ] **12. A daily reminder**, as the twin's. Proposal: none.
- [x] **13. What is a contract, and from when.** Closed by the owner (§15, 18 Dec 2026, «The versions from 1.0»), who took the proposals and then moved the versions: the version is bumped at every phase, and a tag is pushed only when the owner asks, as an ordinary release (`release.yml` unchanged); the database is a contract from 1.0.0, every change with its migration and its test, so that a phone that follows the versions never loses a game; the daily's orders, the grids and the problems may still change until 1.90.0, where they are pinned for good, a version that changes one saying so in its `CHANGELOG.md` section, and a game already played keeps its number because the number is stored with it.
- [x] **14. Factors' daily below 100 000** (§4.9, §6.1). Closed by the owner (§15, 18 Dec 2026, «The cap confirmed»): the hidden number below 100 000, 803 numbers, the attempts still free to be any five primes. It takes the place of "without the cap", which the owner had taken with Open 7's other proposals before the real order showed what it hides (3 637 933 on the first day, up to 6 436 343).
- [x] **15. The twin's grid tile, beside this one.** Closed by the owner (§15, 18 Dec 2026, «Phase 1, step 2: the board»): this game stays as §7.2 says, and the twin is corrected in its own repository at a pause in its development. Found while this game's tile was built from the twin's (§15, «Phase 1, step 2: the board»): the twin's grid tile gives its layer's corner in pixels where its plan says a share of the side, so on a phone its "round" large tile is a square with a wide corner and its marked square a sharper one than its typed tile, more so the larger the tile and the denser the screen; on a small tile the two nearly agree, and its shared picture is as its plan says. Here the tile follows the plan's words (22% and 50%), and the board's pictures, drawn before this was found, showed the twin's slip on the large tiles. Proposal: this game stays as §7.2 says, and the twin is corrected in its own repository when the owner asks; the alternative is to give this tile the twin's drawing as it is on a phone, which no plan describes.
- [ ] **16. Where the app wears the viola** (§7.10). The mark has it and no page does. Proposal, for the planning session of the phase that draws the start page (Phase 2): as the twin wears its own colour, on three things and on no other without the owner's word: the start page's button while today's number is to play or to take up, the line a number found is greeted with, and a milestone the moment it is reached. Its tones, one for a light page and one for a dark one, are to be drawn and measured, each pinned by `ContrastTest`, not guessed from the mark's.

### Log since 18 Dec 2026

### 18 Dec 2026 — The proposal, the owner's approval and this plan (owner: "Approvo tutto quello che hai scritto. Ho solo queste due domande da farti prima che tu scriva il piano")

- **Asked**: original number games with levels that teach something, the sliding game with new variants, a daily in three variants as the app's heart, and the rights of everything checked.
- **Proposed and approved whole**: the daily as one hidden number in three scripts (Factors, Digits, Numerals); the number's card and the Notebook; Slide under its own name with Classic, Lenses, Problems and the Game of the day, and Signs and Quotients as prototypes; Rule, Count, Line, Bridge; the order of the versions.
- **Measured before proposing**: the attempts each pool asks (§4.9). The measure changed the proposal: Numerals at four attempts, the keyboard of primes stopped at 47, palindromes and cubes left out.
- **Rights**: "2048" is listed as a registered mark in the United States, so the game has its own name; the rest is in VISION §13, with what was not verified.
- **The owner's two questions**, answered the same day:
  - *1024 or 2048.* The rights are in the same position and neither number is a name here. Measured (§4.10): 2048 is far for a casual player, and 1024 is the same game stopped halfway. Answer: keep the classic and its summit, and greet every power as a milestone (Open 1, closed in the next entry).
  - *A game of the nine-by-nine grid's family.* A plain one would be noise: it plays the same with letters, and every phone has a better one. One grid game of the app's own is a good choice, because the app had no slow game of pure reasoning. Answer: the Lattice, whose symbols are a number's divisors (§4.11, Open 2). Measured: a grid with one solution exists at every size from four to nine. Found while searching: a puzzle with signs of divisibility exists already, so the sign is not the new part; the divisors as symbols are, as far as one search can say.
- **Written**: VISION.md, this plan, `tools/measure/`, and the state in CLAUDE.md and the README.

### 18 Dec 2026 — Everything in 1.0 (owner: "Ti do la conferma per i due punti aperti. Vorrei però che il piano preveda tutto nella versione 1.0. Aumentiamo la versione di fase in fase fino ad arrivare ad 1.0 (0.10, 0.20, ecc.). Sei d'accordo?")

- **Open 1 and 2 closed**: Slide's summit and the Lattice, as proposed.
- **Changes the entry before this one**, which gave the daily alone to 1.0 and a later version to every other game (1.1 Slide, 1.2 the Lattice, the rest after): every game of VISION §8 is 1.0 now, and the versions before it are the phases' (§11).
- **Agreed, and why**: the order does not change, one game at a time and the daily first, so nothing is lost of what the first plan protected; 1.0 means the app the owner described and not its first third; and every phase ends on something to play.
- **What it costs, said to the owner**: 1.0 is ten phases away, and the two rules that hold "from the first release" need a date. Proposed in Open 13: the database a contract from 0.10.0, the frozen orders pinned at 1.0.0.
- **The phases redrawn** to ten, each with something to play: the first plan's engine and game screen are one phase (0.10.0), the card, the Notebook and Progress one (0.30.0), the first run and the settings one (0.40.0); the polish and the release close the road (1.0.0).
- **Count and Line** are in 1.0, in the last phase before it. The first plan made them depend on the app still feeling light: the owner's "everything" answers that, and the plan keeps only the remark that they are the first to leave for later if the owner chooses so when they are reached.
- **The version itself stays 0.1.0** until Phase 1 closes.

### 18 Dec 2026 — The versions from 1.0 (owner: "Le tue proposte mi vanno bene ma ho cambiato idea sulle versioni. Dalla tabella che mi hai dato partirei con 1.0 al posto di 0.10 e poi lasciamo gli incrementi 1.10, 1.20, ecc. Così release.yml rimane così com'è senza nessuna modifica e rimane uguale all'app gemella.")

- **Open 13 closed**: the proposals taken as they were, on the new versions.
- **Changes the entry before this one** («Everything in 1.0»), in its numbers only: the ten phases, their order and their content stay; Phase 1 closes 1.0.0 instead of 0.10.0, each phase after it adds ten to the minor, and the app is whole at 1.90.0 instead of 1.0.0. "Everything in 1.0" is read from here on as "everything in this plan's road".
- **Agreed, and why**: `release.yml` is not touched and stays the twin's, since no version is a pre-release; the numbers read as the twin's own (a first version, then what was added to it).
- **What it costs, said to the owner**: the name 1.0.0 now belongs to the first phase, a daily played from a provisional start page, without the archive, the first run and the mark. Nothing obliges a tag there: a version is published when the owner asks, and its notes say what is in it.
- **What was a rule "before 1.0" has a new date**: the database is a contract from 1.0.0; the frozen orders, grids and problems are pinned at 1.90.0.
- **The version itself stays 0.1.0** until Phase 1 closes.

### 18 Dec 2026 — Phase 1 in detail, and a phase planned before it is built (owner, asked whether the plan was enough for a phase to start in a new session, and told it was not: "Ok a tutto con le tue proposte.")

- **Asked**: whether this plan holds what a new session needs to build a phase. **Answered**: not evenly. The daily's rules were near it; the database was a sentence, the generator had no algorithm, the pages no layout, the sentences were not written; Phases 7 to 9 were a line each.
- **Taken by the owner**: the rule that a phase opens with its planning session (How it is made, §13), and Phase 1 brought to that detail in the plan's own PR.
- **Open 3, 5 and 7 closed** on their proposals: the names (§7.8), Spanish, the attempts, the numerals' lengths and the week.
- **Written for Phase 1**: the scripts with their types and refusals (§4.1); the game as a pure function (§4.3); the first daily's date, the generator, the shuffle and the rule that gives a date its three numbers (§4.6); the database's version 1 (§5); the nine pools with their counts, seeds and first numbers (§6.1); the page, the end card, the motion, TalkBack's sentences and the words in the three languages (§7.3 to §7.9); five steps and their acceptance (§11).
- **The orders are computed, not shipped**: a pool, a seed and a shuffle, pinned by the tests. This changes the first plan's §6.3, which had a script write each order to a file.
- **`tools/reference/daily.py`** follows §4.6 in Python and prints the values the Kotlin tests pin. The generator's first outputs from seed 0 are the published ones for SplitMix64.
- **Changed against a proposal the owner had taken**: Factors' daily without a cap. The real order put 3 637 933 on the first day. Measured again (§4.9): below 100 000 there are 803 numbers at 3.0 attempts on average. Written on the new proposal and left open for the owner's word (Open 14).
- **The multiples of 13**, Saturday's family, were not in the first measure: 693 numbers, 3.3 attempts.

### 18 Dec 2026 — The cap confirmed (owner: "Confermo il tetto")

- **Open 14 closed**: Factors' daily hides a number below 100 000. The plan and `tools/reference/daily.py` were written on it already, so no value changes.
- **Nothing of the first phase waits for an answer now.** What is open (4, 6, 8 to 12) belongs to later phases or to the first tag, and is asked by the planning session of the phase that needs it.

### 18 Dec 2026 — Phase 1, step 1: the engine (owner: "Costruisci il passo 1 della Fase 1. Implementazioni da app premium da playstore.")

- **Built**: `:core:domain` joins the build, and `:core:model` has the game's types. `script/`: `NumberScript` and its three (`FactorsScript`, `DigitsScript`, `NumeralsScript`), `Roman`, the families' arithmetic. `game/`: `Feedback`, `Game`. `daily/`: `SeededRandom`, `Pool` and `Pools`, `Dailies`, `DailyCalendar`. No Android in either module. Nothing of it is on a page: the app is as it was.
- **Tested**: 152 tests, all on the JVM. Every value `tools/reference/daily.py` prints is pinned (`Reference.kt`, in the test sources): the generator's first outputs and draws, the nine pools' counts, ends, first five numbers and checksums, the three numbers of the twelve dates. Whole ranges and not samples: every numeral from 1 to 3999 written and read back; every row of five, six and seven letters (957 999 of them) asked whether it is well written, and the ones that are found to be the pool's numerals and no other; every family checked against members made without the engine, from 1 to 99 999; every four-digit number either accepted or refused with the two neighbours it should have; every number of every pool found by its own row; every daily of the first five years started and found. Each case of §4.12 that is the daily's is a test, named as the plan names it.
- **Nothing recorded was changed.** What follows the plan left to the step that builds, and is written here so that the next steps find it:
  - **A number is a `Long`**, in a setup, a script and a pool: §4.1 gives a row's value as one (47⁶ is past an `Int`), and one type for "a number" needs no conversion where a hidden number meets a row's value. A tile, a count and a daily's number are an `Int`.
  - **Three refusals the plan had no name for**, none of them ever written on the page: `Incomplete` (Enter before the row is full), `LeadingZero` (a row the quiet 0 key never lets the page make), `Finished` (a row on a game that is over). A row that could not have been typed at all (a tile that is not a key, more tiles than places) is an error, not a refusal.
  - **Typing is the engine's** (§4.1's rules, each with its test): `type` and `arrange` on a script. The page keeps the keys in the order they were pressed, for Delete, and draws `arrange` of them; `Game.play` arranges the row it is given, so two orders of typing are one row whoever plays them.
  - **`Family` is an enum in `:core:model`** and its arithmetic is in `:core:domain` (`membership`, `contains`, `nearest`, `members`), in whole numbers and exact; where a `Long` could not hold it (a triangular number beyond 10¹⁸) it throws. `Family.membership` says why a number belongs, for the refusal's sentence.
  - **`Game.resume` does not ask a saved row again whether it is well written**: what was played stays played. It refuses only rows that cannot be a game at all (another length, a tile that is not a key, a row after the game was over).
  - **`DailyCalendar` is in `:core:domain`**, with the clock injected: the daily's cases of §4.12 (midnight with a game open, a time zone crossed, the clock set back) are tested here. Step 3 gives it the phone's clock and zone and builds its ticker on `untilNextDay()`. The phone's clock is taken at its word and checked against nothing.
  - **The marks are declared in order of strength** (`ABSENT`, `ELSEWHERE`, `RIGHT`), so a key's best mark is the greatest. Each pool's seed is written out beside its family, not derived from the family's place in a list.
  - **`:app` depends on `:core:domain` already**: `:app:lintDebug` reads a module only through the app's dependencies, and the engine is linted from today.
- **Still to come in Phase 1, as planned**: the measures of §4.9 taken again on these pools (step 5). The first three days' numbers in §4.6's table are the engine's too.

### 18 Dec 2026 — Phase 1, step 2: the board (owner: "Procedi con il passo successivo."; and, the board seen: "Accetto le tue raccomandazioni")

- **Before the board**, the owner on step 1: "ho letto gli Acceptance e mi vanno bene le tue raccomandazioni". Step 1's entry stands as it was written.
- **The board** (a private page shown to the owner, not committed, as the twin's was): every picture drawn by the game's own tile in Compose on a 360 dp phone, every row played and marked by step 1's engine (Factors hiding 4 290, Digits hiding 1 089 among the squares, Numerals hiding MCDXLIV), the numbers in Italian's figures. Three proposals for the marks on both dresses, light and dark, then under protanopia, deuteranopia and tritanopia (Machado, Oliveira and Fernandes, 2009) and in grey; a row revealed, played from 72 frames taken from the tile 16 ms apart; three places for a row's value; three sizes for a prime of two digits.
- **The owner chose the three recommendations.** The marks: **A, «Ink and amber»** (`#233A7A` and `#FDB528`), over B, a petrol (`#0B4F63`), and C, a violet (`#55308C`); the measures are §7.2's, from `tools/measure/mark_colours.py`, written for the board. **A row's value at the row's end, with no sign**, over an equals sign before it (tiles of 40 and 32 dp) and over a line under the row (tiles of 56 and 42 dp, and six rows 498 dp high). **A prime of two digits at the size of one**, over 42% of the side for two digits and over 42% for every symbol. §7.2 now says what was chosen, and §7.3's line on the value points to it.
- **Built**: in `:core:designsystem`, `FeedbackColors`, `MarkStyle` and `markStyle` (`theme/Feedback.kt`), `GameTile` (`components/`), the `tileSymbol` type role and `TILE_CORNER_PERCENT`. The tile is the twin's, with a symbol where that has a letter: the thickness, the rim on a dark page, the reveal from the centre at 70 ms a tile, the pop of a symbol typed, the lift of a number found, each a fade under reduced motion. No page draws it yet: the row, the grid and the keyboard are step 4's, the motion's last word step 5's.
- **Tested**: `ContrastTest` pins the two marks' inks, an absent and a typed tile's on every dress, and the rim at 3:1 on the four dark grounds of both dark dresses. `GameTileTest` reads the drawing: each mark's colour, the square's corner kept and the circle's cut away, the edge at the foot and its absence, the rim on a dark page and none on a light one, a mark arriving after its delay and not before, with motion and under reduced motion. Its pictures go to `build/screenshots`.
- **One thing found, and decided by the plan's words**: the twin's tile gives its corner to the layer in pixels, so its shape changes with the screen's density. `GameTileTest` found it (a "round" 56 dp tile was not a circle). Here the corner is a share of the side, as §7.2 says, and the board's pictures of the large tiles showed the twin's slip; the owner was told with a picture of both, and answered (Open 15): "La correzione delle tessere da fare anche sull'app gemella la tengo presente e appena ho una pausa sugli sviluppi dell'app gemella la facciamo." This game stays as §7.2 says.
- **Not kept in the code**: the board's generator and the two proposals not chosen. The measure stays in `tools/measure/`, since §7.2 quotes it.
- **Left to step 4**, noted here so that it is found: the value's column was drawn at the text's own size, and at twice the text size it would be twice as wide; whether the value is sized by the tile, as a symbol is, is the page's to settle with `walkPage()`.

### 18 Dec 2026 — Phase 1, step 3: the data (owner: "Ho mergiato le due PR, procedi con il passo 3")

- **Built**: `:core:data` joins the build, and `:app` depends on it. `db/`: `ThatsTheNumberDatabase` version 1, file `thatsthenumber.db`, with `GameEntity`, `RowEntity` and `GameDao`; its schema is exported and committed (`core/data/schemas/`). `GameRepository`: a script's counted game of a date begun once (`dailyGame`), a game as a `Flow` by its id or by its script and date, a day's games by their script for the start page, `save` after every row. `SettingsRepository` on the `settings` file, with `UserSettings` in `:core:model`. `DayTicker`, today's date and the next when it begins, on `DailyCalendar.untilNextDay()`: one wait until midnight, only while collected. `DataModule` (Hilt): the database, the settings' store, the phone's clock and a `DailyCalendar`, the last two made anew at every read so that a zone crossed is seen. Nothing of it is on a page: the app is as it was.
- **Tested**, 36 tests in `:core:data` on Robolectric, two in `:app` and one more of the calendar's (217 in all): a daily saved row by row and read back to its end, in the three scripts, with the rows as the phone holds them; a game that ends missed; one counted game a script a date, asked twelve times at once, and the unique index itself (a second counted game refused, a replay and another date let be); a game taken up from the file alone, the database closed and opened anew; a game begun before midnight finished after it, and the new day's own; the date a game is started on in the zone the phone is in; no game begun for a day to come or before the first daily; the clock set back; a game keeping the number it was begun with when the order gives another; saving twice; a state that is not the game's own; the rows going with their game; the two flows; a game that cannot be one. The settings: the defaults, what is chosen found again by an app opened anew, the file's keys and names, an unknown name, a broken file. The ticker at midnight, on the 23-hour day the clocks go forward, and collected again after two days. `BackupRulesTest` in `:app` reads `data_extraction_rules.xml` and holds its lines to the names the code gives its two files.
- **Nothing recorded was changed.** What the plan left to the step that builds, written here so that the next steps find it:
  - **The names on disk** (§5, now written there): lower case, written out in `Stored`, never an enum's name; the settings' keys `theme`, `palette`, `font`. They are a contract from 1.0.0 with the schema, and `StoredTest` pins each: a test that fails there is not corrected to pass.
  - **`started_at` and `finished_at` are milliseconds from the epoch**; Phase 1 writes `level` as NULL, `hard` as 0 and `practice` as 0.
  - **`dailyGame` begins a game for any date from the first daily to today**, not for today alone: a page still showing yesterday at 00:00:01 must not fail, and `started_on` beside `daily_date` says a game was begun late. What a game begun late counts for is the streak's and the archive's rule, Phase 2's to plan (§4.8); nothing in Phase 1 reaches a past date except a game already begun.
  - **`save` takes the game played on, and refuses anything else**: another setup, other first rows than the ones kept, a state from before the last row kept. It writes only the rows not kept yet, so saving twice changes nothing, and `finished_at` is written once.
  - **`DailyCalendar.now()`** joins the calendar in `:core:domain`: the repository reads the instant a game begins and ends through the one class that reads the time.
  - **The schema's test is not Room's helper alone.** The helper compares a file with the exported schemas, never with the code, and Room rewrites the current version's schema at every build: an entity changed with no new version passed in silence. `SchemaTest` pins each version's hash, asks the code for its own and opens version 1's file with the app's builder; both slips were tried and are caught. The Room convention now puts the schemas' copy before the tests' assets (they raced, and a test read the schemas of the build before).
  - **Room's helper asked for a database by name fails on Windows** (it takes the name from the path by its `/`): it is given the file and a driver instead, the same framework SQLite. The twin's schema test, written by name, fails the same way on the owner's machine and passes in CI; told to the owner, the twin's to correct in its own repository.
- **Left to step 4**, noted here so that it is found: the shell gives `SettingsRepository`'s settings to the theme (nothing in Phase 1 writes them, so the app looks as it does); the start page collects `DayTicker` and `GameRepository.dailies(date)` in its lifecycle; Hilt has checked `DataModule`'s own bindings, and the repositories' are checked the day a view model asks for one.
- **Left for a phone**: the backup's allowlist tried with `bmgr`, now that the two files exist.

### 18 Dec 2026 — Phase 1, step 4: the page (owner: "Ho mergiato la PR, procedi con il passo 4")

- **Built**: `:feature:game` joins the build, and `:app` depends on it. The game page (§7.3) drawn from one state, `GameUiState`, made from a game by the real engine: the top bar, what is hidden, the grid with a row's value at its end, the key of the marks, the refusal's line, the three keyboards, and the first end card (§7.4). `GameViewModel` plays the rows through `Game.play` and saves each one accepted through `GameRepository`; the keys typed and not yet played are in the page's saved state, in the order they were pressed. In `:core:designsystem`: `GameKey` and `GameActionKey` (a key in its symbol's best mark, by colour and by a small square or dot in its corner; raised on its edge, down under the finger), `MarkSample` for the key of the marks, `GameIcons` (Enter, Delete, Back, and a row's chevron, drawn here and not taken from a library). In `:core:domain`: `primeFactors`, the first of §4.7's facts, for the end card's line of a number that is not Factors' own. In `:app`: the shell on Navigation 3 (`StartKey`, `GameKey`), the provisional start page (§7.9) with `StartViewModel` on `DayTicker` and `GameRepository.dailies`, and `MainActivity` gives the settings to the theme. The words of §7.8 in the three languages, read again in each.
- **Tested**, 294 tests in all, none failing: 56 in `:feature:game` (the state from a game, the view model on Room with the real engine, the page drawn from its states in the three scripts and the three languages, dark, on a 320 dp and a 360 dp phone, at twice the text size and on an open foldable, each with `assertAccessible()`), 19 in `:app` (the start page from its states, and each script's number opened from its row, played, left in the middle and taken up again, the row saying each time how the game stands), 5 more in `:core:designsystem` (`GameKeyTest` reads a key's colour, its edge and the mark in its corner off the drawing), 5 more in `:core:domain` (every number below 100 000 factorised and checked against a sieve, every number of Factors' pool against its own spelling). Lint has no error; the forbidden-permission check passes; the debug build and the minified release build.
- **Nothing recorded was changed.** What the plan left to the step that builds, written here so that step 5 and Phase 2 find it:
  - **This step draws the page at rest; step 5 moves it.** A row's marks are on its tiles the moment it is played, and in its sentence for TalkBack. The reveal one tile after the other, the shake of a refused row, the value settling, the end card rising, the haptics, and what TalkBack is *told* as things happen (a refusal, a row revealed, the row typed read back as it changes) are step 5's, with their tests. A key already goes down under the finger: the key came whole, as the tile did.
  - **A row's value is written at the grid's size, not the text's** (step 2's note, settled): 16 dp, as a tile's symbol is a share of its tile. Its column is as wide as the largest value a row of the game can have (23 five times in Factors, seven M in Numerals), measured in the language's figures, so the tiles never move as a row is typed. At twice the text size the tiles keep their room; TalkBack reads the value with its row, and the end card writes the number large.
  - **A row's room is counted in whole pixels**, as the row is laid out: seven tiles each a fraction of a pixel too wide would push the value off the row's end. Seven letters with their value are 28 dp a tile on a 320 dp phone and 34 dp on a 360 dp one.
  - **The refusal's line stays while the row is put right**, and goes when a row is played or refused anew: the nearest squares are read while the next is typed. It stands above the keys and **outside what scrolls**, so that where the page is longer than its room (a large text, a short window) it is still in sight; it keeps the room of two lines whether it speaks or not. **Factors has no line**: nothing is refused there (§4.1), and its six rows take the room.
  - **A formula in a refusal never breaks**: "3,025 = 55²" has no-break spaces, so a line never ends in the middle of one. The formulas are the same in every language and are not translated.
  - **The keyboard's third row has Enter at the start and Delete at the end**, as the family's other game has them. A key that would do nothing is quiet: Enter until the row is full, Delete on an empty row (both drawn dimmed), a symbol's key when the row is full, the 0 while the row is empty (drawn as they are, their marks still to be read). A quiet key takes no touch and says so to TalkBack.
  - **A hardware keyboard** types digits and a numeral's letters in either case, Enter and Backspace. In Factors it types the primes of one digit; the others have no key of their own on it.
  - **The words** (§7.8, updated): what is hidden in Numerals is a plural; the three families of multiples share one sentence with the divisor in it, and the other families have their own, each in two forms (two neighbours, one); where numerals stop is said with the numeral and the number given by the engine, the number written with the language's separators as every other number on the page is ("3,999"). A game missed says under its hairline "All 6 attempts used", the family's words, which §7.8 did not have. TalkBack's sentences are resources too: a key and its mark, a row's tile, a line of the end card ("Factors: 2, 5, 7, 17, 17", a numeral letter by letter).
  - **The games' names live in `:feature:game`'s words**, with `scriptName()` for the provisional start page in `:app`. Where the words shared by several pages live is Phase 2's to say, with `:feature:home`.
  - **The provisional start page** (§7.9): a game opened and with no row played is still "to play"; a date before the first daily has the name and the date alone, and no words were invented for it; a touch opens the game of the date the page shows, so a touch a moment after midnight opens what was touched. `DailyState` is the shell's own, until Phase 2 plans the start page proper.
  - **Dates and numbers are asked of the platform** (`DateTimeFormatter.ofLocalizedDate(FULL)`, `NumberFormat`), and the tests ask it too where the answer is the system's own business: the JDK the tests run on writes "Friday, 18 December 2026" and "3.000" in Spanish, a phone may write "Friday 18 December 2026" and "3000".
- **Left to step 5**: §7.5's motion, §7.6's haptics, §7.7's sentences as TalkBack is told them; the measures of §4.9 on the engine's own pools; the version.
- **Left for a phone** (none was at hand): a whole game by hand in each script, the keyboard under a thumb, predictive back from the game, the minified build's first run (the shell's places are serialised, and R8's breakage shows nowhere else), TalkBack through a game.

### 18 Dec 2026 — Phase 1, step 5: the hand, and version 1.0.0 (owner: "Chiudi la fase su questo ramo con il punto 5 e poi pusha e apri la PR")

- **The owner confirmed step 4's choices** ("Confermo le tue scelte"): the refusal's line that stays while the row is put right, a row's value at the grid's size, Enter at the start and Delete at the end, the quiet keys, "3,999" written with the language's separators, "All 6 attempts used", the start page's "to play" and its page before the first daily.
- **Built**: the page's motion (§7.5), its haptics (§7.6) and what TalkBack is told as things happen (§7.7), in `:feature:game`'s `GameScreen`; `GameTile` takes `setDown`, and the motion has `TILE_STAGGER_MILLIS`; a refusal is numbered (`GameUiState.refusalId`), so the same row refused twice is a new refusal; `MeasuresTest` in `:core:domain` (§4.9). `thatsthenumber.versionName` is 1.0.0, and `CHANGELOG.md` has its section.
- **Tested**: the last whole run of the gates is step 4's (294 tests, none failing). Since then, on this machine: `MeasuresTest`, 3 tests, pass; `:feature:game`, 72 tests, 65 pass and 7 fail, the seven below. `:core:designsystem`, `:app`, lint, the forbidden-permission check and the builds were not run again after the hand was built: they are CI's, on the pull request.
- **Nothing recorded was changed.** What the plan left to the step, written here:
  - **A page replays nothing.** What the page sees when it is drawn is at rest: a game taken up, a page the phone turned, a game opened when it is over. Only what happens on the page moves: the rows played after it was drawn are revealed, the keys typed on it are set down, a refusal said on it shakes the row.
  - **A row revealed**: a tile every 70 ms, each mark's colour filling its tile from its centre while the tile takes its shape; the row's value goes from quiet to ink, with a small swell from its own end, as the last tile's colour arrives. Seven tiles are revealed in 840 ms.
  - **In Factors a tile is followed by what it is**, not by where it stands (its symbol, and which of the row's tiles with that symbol it is): when a smaller prime is typed the tiles after it slide to their new places and the new one is set down in its own. The page follows the row its state gives it and never arranges one. The value of the row being typed turns as a counter does, upwards as it grows, downwards when a key is taken back.
  - **A number found**: its row's tiles lift one after the other when the row is revealed, 650 ms of wave; then the rows not played close, the key of the marks and the keyboard leave, the grid goes up under the page's line, the end's line arrives and the card rises behind it. A number missed has no wave: its card comes when its last row is revealed. Under reduced motion the wave's wait is not kept.
  - **The tiles keep their size when the game ends, and when it is opened again**: the keyboard's room is counted in the grid's sums whether the keyboard is there or not. Before, a game opened when it was over could have larger tiles than it was played with.
  - **Haptics are the three of §7.6 and no more**: the keyboard's tap on a key of the page (a hardware keyboard's keys are felt already, a quiet key is not felt), a rejection on a refusal, a confirmation when a number found is revealed. The family's other game also ticks each tile as it is revealed: not taken here, the plan lists three. The phone's own setting for touch feedback is followed; the app's own switch is Phase 4's, with the settings.
  - **What TalkBack is told**: the row played, as §7.7 writes it, once it is revealed (the page's own voice, a polite live region; the row itself is there to be read from the moment it is played); every refusal, by its line; how the game ended, by the end's line; and the row being typed as it changes. That row also says where the player stands, which nothing else on the page told a player who cannot see the empty rows: "Row 3 of 6", then "Row 3 of 6, typing: 2. 7. 14." (the family's words; §7.8).
  - **Reduced motion**: every movement is a fade or nothing, at the same moment: the tiles' colours fade in at their turns, a refused row keeps its place (the line and the haptic say it), tiles are in their new places at once, the keyboard and the card fade.
- **Seven tests are owed.** `GameHandTest` has sixteen; on their one run seven failed and nine passed, and the seven are switched off with `@Ignore` so that CI builds the APK the owner tries: the reveal tile by tile, the row told when it is revealed (two), the shake, the row read back as it is typed, the tiles making room, the wave and the end. What failed reads as the tests' own fault and not the page's (a state written with the clock stopped is not on the page a frame later, so a moment is looked at before it has come; the tests that step the clock twice pass, the end of a game missed and the reduced motion's among them), but that is a reading, not a finding: nothing was run again. The next session reads each, makes it step the clock as the page needs, and takes the `@Ignore` away, before any tag. Step 5 is not ticked until then.
- **The owner asked for the PR without the last run of the gates on this machine** ("Non compilare qui alla fine dell'implementazione, devo spegnere il PC"): the gates are CI's on the pull request. The pictures of the moments in between (`hand-*.png` in `feature/game/build/screenshots`) were not looked at here.
- **Left for a phone**, on CI's APK (the owner): a whole game by hand in each script, the reveal at the screen's refresh rate, the keyboard under a thumb, the haptics, predictive back from the game, the minified build's first run, TalkBack through a whole game. Phase 1's two acceptance lines that ask for a phone stay open until then.
- **Before the first tag**: the name's check on the registers (Open, §15). The launcher mark and the app's colour are still placeholders (Phase 4).

### 19 Dec 2026 — Phase 1 closed in the code: the hand's seven tests, and a tile that did not slide (owner: "A parte i test a carico mio sul telefono, sistema tutti gli altri punti per chiudere la fase 1.")

- **The seven tests are on, and step 5 is ticked.** `GameHandTest` has its sixteen, none switched off. Step 5 read all seven as the tests' own fault: six were, and the seventh had found a fault of the page.
- **The tests' fault, found and not guessed**: with the clock stopped nothing tells the page that its state was written. A state the test wrote reached the page only when the test next asked the page a question, so a frame, or four seconds of them, could pass with the page as it was, and how many frames it took changed from one test to another. Now the test tells the page (`give`: the state, the snapshot's notifications, one frame, and a check that the page was drawn with that state), and every moment is counted from there. Measured after it: a row of four is told 640 ms after it is played (630, and the frame that draws it), a row refused has left its place two frames later, and both are the same at every run.
- **Two nodes read a revealed row's sentence**: the row, and the page's own voice once the row is revealed (§7.7, as the family's). A test that asks for the row by its sentence alone finds two from that moment; the tests now ask for the one that is not the voice (`row()`).
- **The page's fault: in Factors a tile already there did not slide to its new place** (§7.5, "the tiles already there make room for it"). It was made anew where the row now put it, and stood there at once. The tile's `key` and the empty tile's were two calls, one in each branch of an `if`; a tile is followed from one place to another only among the keys of one call. Now every tile of the row being typed takes its key from one call, the empty ones too, and the tile slides while the new one is set down. The seventh test fails on the page as it was and passes on the page as it is, run both ways. Nothing recorded was changed: this is §7.5 as it was written.
- **The test that failed once on the pull request** (`GameViewModelTest`, a hardware keyboard's letters; red on #5, green on `main` two minutes later with the same files). The view model's game was read on one of Room's threads and was still on its way to the page when the test, on its own thread, typed its first keys: the state the test then read could be the one before them. Repeated here, 2 times in 400. The test's database now answers on the thread that asks, so the whole of a view model runs on the test's thread: 0 in 3 000, and every state made on that thread. The view model is as it was: on a phone a state late by a moment is drawn a moment later, and no key is lost, since a key is typed on what the model holds and not on what the page shows. `StartViewModelTest` was read for the same fault and left alone: it waits for each state it reads.
- **The pictures of the moments in between were looked at** (`hand-*.png`): the colour filling a tile from its centre while the next waits, the refused row aside with its line arriving, the 7 half way over the 2 being set down with the value turning from 7 to 14, the wave, the card rising as the keyboard leaves, the two ends.
- **Tested**, on this machine, every gate from the top after the last change: `spotlessCheck`; `test`, 313 tests, none failing and none switched off (`:feature:game` 72, `:core:domain` 153, `:core:data` 36, `:core:designsystem` 20, `:app` 19, `:core:model` 8, `:core:testing` 5); `:app:lintDebug`, with its warnings of newer versions and no other; `:app:checkForbiddenPermissions`; the debug APK and the minified release signed with the debug key. Nothing was committed or pushed in this session: CI has not seen it yet.
- **Still the owner's, and not this session's**: Phase 1's two acceptance lines on a phone (§11), with step 5's list for a phone; and Open 4, the name and the marks on the stores and the registers, before the first tag. Open 4 was not attempted here: §13 of the vision already has a web search and says why it is not enough, and the registers are looked at by hand.

### 19 Dec 2026 — Open 4 closed: the name and the marks, looked at by the owner (owner: "Riguardo il nome dell'app ho verificato che in store android non esiste e neanche in generale come nome di un gioco (ho trovato simili ma non uguali in quest'ultimo caso). Non ho trovato marchi registrati con questo nome. Sui marchi confermo le tue verifiche.")

- **The name stays *That's The Number*.** The owner looked by hand: no app of this name in the Android store; no game of this name anywhere, only names that are like it and not the same; no registered mark with this name.
- **The marks of VISION §13 stand as the vision writes them**: the owner confirms what the web search of 18 December had read ("Sui marchi confermo le tue verifiche"). Asked which names Open 4 meant, Claude had listed them from §13: the sliding game's summit as a word mark in the United States and nothing found for the European Union, no mark found for 1024, the nine-by-nine puzzle's name in Japan, the cage puzzle's name, the French television game's title. The owner's words are kept as they were said: which registers were opened, and which like names were found, is not written here because it was not said.
- **Nothing changes in the app or in the plan**: the names of §13 stay where they are and nowhere else, each game keeps its own name (§7.8), and the look is the app's own.
- **The first tag no longer waits for Open 4.** It waits for the owner's trial on a phone (§11's two acceptance lines) and for the owner to ask.
### 19 Dec 2026 — The mark and the app's colour: the product, on the viola (owner: "B su viola va benissimo.")

- **Asked**: the app's icon, drawn from the twin's but free to leave it, with a clear word if the twin's own should change ("disegna l'icona dell'app prendendo spunto dall'app gemella That's the word. Mettici sempre la tua creatività e se vedi che devi prendere una strada completamente diversa dall'app gemella e consigli di cambiare l'icona anche di quella dimmelo chiaramente. Dammi alcune proposte tra cui scegliere"); and the app's colour, looked at beside the family's and the twin's.
- **The board** (Open 6), seven sheets drawn from the family's real icons and kept outside the repository: the six marks with this app's placeholder; four grounds measured against the six; four marks, each on the launchers' three masks, at 60, 48, 36 and 24 px, as a themed icon, on the other grounds and beside the twin; and the seven icons in an app drawer, on the two grounds that suited best.
  - **The four marks**: A, the primes, 2 3 / 5 7 in the twin's own four tiles; B, the product; C, the number sign with an amber tile at its heart, the placeholder grown up; D, the numero sign made of the game's two shapes, a square tile and a round one. Two variants were shown, 1 2 / 3 4 for A and IV with 4 for B.
  - **The four grounds**: the viola (`#853DC2`), a petrol (`#0A6880`), a garnet (`#B61537`) and a slate (`#445163`).
- **Chosen by the owner: B on the viola**, which was Claude's proposal. §7.10 is what was chosen, and Open 6 is closed.
  - *Why B*: it keeps the twin's tiles and its gesture, the amber tile just set down, in a figure that is not the twin's, with larger tiles; and it says a true thing about numbers. A has the twin's own figure, so that only the colour would tell the two apart.
  - *Why the viola*: the amber sings on its complement, and beside the berry the two games read as a pair. B's own figure is what lets it stand so near the twin's colour; for A the petrol was proposed.
- **Measured** (`tools/measure/app_colour.py`): no vivid hue is free. The viola is 10.7 from the indigo and 11.5 from the berry; the petrol 13.0 from the laguna and 13.5 from the indigo; the garnet 13.0 from the berry; the slate 14.7 from the indigo, the furthest, and outside the series of vivid grounds. The family's own nearest pairs are at 10.3 and 12.8. Under protanopia the viola is the indigo (1.1), and this was said on the board. The placeholder's azure stood 7.8 from the sky, nearer than any two of the family.
- **The twin's mark stays**, by Claude's answer to the owner's question: it stands well beside all four proposals, and nothing found on the board asks it to change. Its tiles fill the badge less than the sisters' symbols do, which is a square's lot in a circle and not a reason to redraw a mark already in use.
- **Built**: `tools/draw_launcher_icon.py`, and the three layers it writes in the placeholders' place. The tile is 20.5 units, a tenth less than the board's 20.6, so that the symbol stands inside the keyline (27.9 of 28; the board's reached 28.1). The README's badges of the app's colour take the viola's deep tone. `.gitignore` leaves out Python's cache, which the new measure makes when it reads `mark_colours.py`.
- **Tested**: on this machine, `:app:assembleDebug` and `:app:lintDebug` with the new layers: the APK is built, and lint has its warnings of newer versions and no other. The unit tests were not run again: no code of theirs changed. The script's output was drawn beside the board's mark and the twin's and looked at, in colour, in one ink and down to 32 px. **It was not seen on a phone.**
- **Not kept in the code**: the board's generator and the three marks not chosen. The measure stays in `tools/measure/`, since §7.10 quotes it.
- **Left open**: where the app wears the viola inside its pages (Open 16). And a word from the twin's own story: its ground's light tone was lowered after the corner read as pink on the owner's phone. If this corner reads as lilac on a phone, the same step is this mark's to take.

### 19 Dec 2026 — The README and the repository's card, as the twin's (owner: "imposta la descrizione e i topics del repo"; "nello stesso stile di That's the word aggiorna il readme.md allo stato attuale dell'app")

- **Asked**: before the branch of the mark is opened, the repository's description and topics on GitHub, with the twin's as the example of style; and the root README, a placeholder since the repository's first day, brought to what the app is today, in the twin's style.
- **The description**: "🔢 One hidden number a day in three scripts, prime factors, digits and Roman numerals: a product that grows as you type, refusals that teach, and no network permission." The twin's shape: what it is, what sets it apart, the permission it does not ask.
- **The topics**: `android`, `daily-puzzle`, `jetpack-compose`, `kotlin`, `number-game`, `offline`, `prime-numbers`, `roman-numerals`. The first five are the twin's own with `number-game` for its `word-game`; the last two stand where the twin has `language-learning`. Both were set on GitHub in this session: they are the one thing here that is already public.
- **The README**, with the twin's sections in the twin's order: the subtitle of VISION §2, the status, what the app is (the name's moment, the three scripts on 84, the refusal that teaches), the pictures, the features, the principles, install, the roadmap, build, the stack, the structure, the documents, the family, the licence. The Release badge joins the others, as the twin has it before its first release.
  - *Only what is built is a feature.* The list says what 1.0.0 does (§4.1 to §4.3, §6.1, §6.2, §7.3 to §7.7) and nothing of Phases 2 to 10, which the roadmap has with their versions, each "to come". No name of another's game is in it (VISION §13): Slide is "a sliding game of merging tiles", the Lattice "a grid whose symbols are a number's divisors".
  - *The principles* are VISION §3's six and the family's battery rule.
- **The pictures, ahead of their phase** (Phase 10 has "the README's pictures", and keeps it): six of the pictures the tests already draw, copied to `docs/screenshots` at the twin's size, 786 by 1704: Factors under way, a square refused in Digits, Numerals under way, a number found in light and in dark, the provisional start page. They are copies made by hand: the test that writes the README's pictures on request (`-PupdateScreenshots`, which `build-logic` already answers) is not written yet, and is Phase 10's, when every game has its page. Until then a page that changes has its picture copied again.
- **Checked**: every sentence of the README against VISION §2 to §6, this plan's §4.1, §4.3, §6.1, §6.2, §7.3 to §7.7 and the strings; no dash in the file, as CLAUDE.md asks of it; the six pictures looked at. Two sentences were put right on that reading: a refusal's neighbours are written with a formula where the family has one (a prime has none), and the app does not itself say that it is not a course.
- **One pull request** for the day's two entries, the mark with its colour and the README, opened on the owner's word ("Sì, apri il ramo e la pull request"). No tag. Before it, every gate was run on this machine, from the top: `spotlessCheck`, `:app:checkForbiddenPermissions`, `test` and `:app:lintDebug`, none failing.
