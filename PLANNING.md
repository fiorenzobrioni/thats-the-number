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
- **Planned, its questions answered**: Phase 2, the start page, the archive and free play, version 1.10.0 (19 Dec 2026, §15, «Phase 2 planned»): the levels and their pools (§4.13, §6.6), free play (§4.14), the archive, the calendar and practice (§4.15), Hard (§4.4), the streak (§4.8), the pages (§7.12 to §7.16), five steps (§11). Measured: the attempts of every level, with Hard and without (§4.9), and the viola's tones (§7.16). Open 11 and 16 to 21 were answered by the owner, who took every proposal (§15, 19 Dec 2026, «Phase 2's open questions answered»); the calendar was chosen on step 3's board: A.
- **Built, to be tried on a phone**: Phase 2, the start page, the archive and free play, version 1.10.0 (19 Dec 2026, §15, «Phase 2, step 1: the domain» to «Phase 2, step 5: the start page»). Its five steps are done: the levels, free play, Hard, a free number left, the streak and the archive's month, in `:core:domain`; free games, practice replays, a month's results and Hard taken up, in `:core:data` on the same schema; the board, seen by the owner (calendar A, the accent kept, the small tiles under the name); the game page of the new modes (§7.14); the start page, `:feature:home` (§7.12, §7.13), in the provisional page's place. **Owed before the tag**: the owner's trial on a phone (§11's Phase 2 acceptance, the parts that ask for one), with Phase 1's; no tag is pushed until the owner asks.
- **Changing course** (19 Dec 2026, §15, «The daily changes: Target and Riddle»): trying 1.0.0 and 1.10.0, the owner found the daily too hard and not engaging. On a prototype (`tools/prototype/index.html`) the owner chose two games in its place, **Target** (a number built from a few others) and **Riddle** (a number found with a clue and a direction at every attempt), and let the three scripts leave the game. Open 24 to 31 are answered (the owner took every proposal); the code still holds the three scripts, and the trial of 1.0.0 and 1.10.0 is no longer owed.
- **Next**: Open 24 to 31 were answered by the owner, who took every proposal (§15, 19 Dec 2026, «Open 24 to 31 closed»); next, the planning session that rewrites the vision and this plan for the new daily (Open 31), then the building sessions. Open 32 to 34 are the later games'.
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

- `GameSetup`: the script, the mode (`DAILY`; from Phase 2 `FREE`, §4.14: the archive's games and the practice replays are dailies, §4.15), the date and the daily's number for a daily, the level (§4.13: a daily's is always `INTERMEDIATE`), whether it is played in Hard (§4.4), the hidden number, the count of tiles, the count of attempts, the family in Digits. Whether a daily is the day's counted game or a practice replay is the data's (`practice`, §5), not the engine's: the two are played by the same rules.
- `GameState`: the setup, the rows played in order, the status (`PLAYING`, `WON`, `LOST`).
- `Game.play(state, row)` is pure: it answers a `Refusal`, or the next state with the row's marks (`Play.Refused`, `Play.Accepted`). A game is won when a row's marks are all `RIGHT`, lost when the attempts end. A refused row costs nothing. `Game.start(setup)` is the game not yet played.
- **Six attempts in Factors and Digits, four in Numerals** (the owner, §15, 18 Dec 2026, Open 7, from §4.9's measure).
- The marks are never stored: they follow from the hidden number and the rows. A game taken up again is its rows played anew (`Game.resume(setup, rows)`). A saved row is not asked again whether it is well written: it was when it was played, and it stays played if a family or a pool changes before 1.90.0.
- **A free number left** (Phase 2, §4.14): `Game.leave(state)` ends a free game under way with a row played at least as `LOST`, whatever attempts are left. A daily is never left (`require`), nor a game with no row (it gives way instead, and leaves no trace). Being left is the one fact the rows cannot say, so it is stored as the status (`lost` with attempts left, §5) and given back to `Game.resume(setup, rows, left = true)`, which refuses it for a daily, for a game with no row and for rows that already ended the game.

### 4.4 The Hard option (Phase 2)

**The rule** (VISION §8: the clues obtained must be reused), as the twin's: after a row is played, **a tile marked right stays in its place** in every later row, and **a symbol marked right or elsewhere is held again**, as many times as one row had it so marked (two 3 marked in one row, two 3 needed). An absent tile may be played again: Hard asks to use what was found, not to avoid what was not. A symbol's need is the most any one row gave it, never a sum over rows. In Factors the rule is asked of the row as it stands, in ascending order: "the third factor must be 7" is met by choosing primes whose third in order is 7.

- `Hard.check(row, rows, hidden): Refusal?`, in `:core:domain`, asked by `Game.play` after the script's own check and only when `setup.hard`: a row well written but against the rule is refused, costs nothing, and says the **first requirement missed**, the places left to right first (`Refusal.MustBeAt(position, tile)`), then the symbols in their keys' order (`Refusal.MustHold(tile, times)`). The script's own refusals come first: a row of Digits outside its family says so, whatever Hard would add.
- **No position is ever without a legal row** (Open 11): the hidden number keeps every requirement Hard can make (a mark right is its own tile in its place, and the marks of a row never count a symbol more often than the hidden number holds it, §4.2), and it is well written in its script. So Hard is a choice in all three scripts. A test walks every pool of every level and, for every number of it hidden and every row of the pool played first, checks that the hidden number passes; `tools/measure/levels.py` says the fewest rows Hard ever left its solver: two, everywhere.
- **What Hard costs** (§4.9's table): played well, Hard takes a tenth of an attempt more or less, and in two pools a number can be out of reach: three numerals of five letters of 389 take five rows for the solver, and in Factors at the advanced level 156 numbers of 1855 take more than the eight attempts. A Hard game can be lost by playing well: that is the option, and its line says what it asks, nothing more (§7.15).
- **When it is chosen** (as the twin's, §15, 13 Nov 2026 in the twin's log): Hard is one setting for every script and mode (`hard`, §5), chosen before a game's first row and holding for that game. A game begun keeps the rule it began with; a game opened and not yet tried takes the setting as it is when it is taken up (`GameRepository` writes it, §5). Until the settings page exists the switch is at the foot of the start page (§7.12; Open 21, §15, 19 Dec 2026, «Phase 2's open questions answered»); Phase 4's planning says whether it then moves to Settings alone.
- **What it is said with**: the page's line ends "· Hard" (§7.14); the streak counts a daily won in Hard as any other; the statistics count Hard apart (Phase 3).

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

- **The archive** plays any date from the first daily to today (§4.15), and **free play** draws from a level's pool with the seeded generator, never repeating until the pool ends (§4.14): both are Phase 2's.

### 4.7 The number's facts

A pure function from a number to its card: the factorisation, the divisors with their count and sum, the classes it belongs to (prime, square, cube, triangular, Fibonacci, perfect, abundant or deficient, palindrome, power of two), its numeral when it has one, its binary form. A class is added with its test and its three strings. The notes (§6.4) are joined by the number.

### 4.8 Streaks, statistics and milestones

As the twin's: a streak per script counts the dailies won on their own day; the archive's games enter the statistics and the calendar and mend nothing; a game with hints counts and is marked. Milestones are checked after every game and are never taken back.

**The streak, in Phase 2** (`Streaks.current(script, days, today)`, `:core:domain`, from the counted games alone; the longest streak, the statistics and the milestones are Phase 3's):

- **A day counts** when its counted daily (`practice` 0) was won **and begun on its own date** (`started_on == daily_date`, §5): a game begun at 23:58 and found at 00:03 counts for its day; a day caught up from the archive never does, won or not.
- **The streak** of a script is the run of consecutive days that count, ending today or yesterday. Today's number still to play, opened or under way leaves the run ending yesterday standing; **today's number missed ends it at once**, not at midnight (the twin's, Open 22 in the twin's log). A practice replay, a free game and a game in Hard change nothing of this: Hard counts as any other.
- Computed every time from the games, never stored as a counter that could drift. The days are the local dates the games were stored with; a phone carried across a zone or set back is taken at its word (§4.6).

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

**The levels, with Hard and without** (19 Dec 2026, Phase 2's planning, `tools/measure/levels.py`): `MeasuresTest`'s solver, the same to the last rule (its figures for the daily's pools are the table above's, to the hundredth), on every pool of Open 17's levels; then the same solver held to Hard's rule (§4.4), playing the best row Hard allows. Nothing sampled. "Beyond" is how many numbers the solver needs more attempts for than Open 18 gives.

| Level | Pool | Numbers | On average | The most | Given | In Hard: on average, the most, beyond |
|---|---|---|---|---|---|---|
| Factors, base | four primes to 11 | 70 | 2.43 | 3 | 6 | 2.43, 3, none |
| Factors, intermediate | the daily's | 803 | 3.01 | 4 | 6 | 3.10, 5, none |
| Factors, advanced | six primes to 47, below 100 000 | 1855 | 4.16 | **7** | 8 | 4.81, 11, 156 (8.4%) |
| Digits, base | three-digit multiples of 9 / 11 / 7 / 13 | 100 / 81 / 128 / 69 | 3.30 / 3.07 / 3.27 / 2.96 | 5 / 4 / 5 / 4 | 6 | 3.38 / 3.16 / 3.30 / 2.97, 5, none |
| Digits, intermediate | the daily's seven | as above | as above | 5 | 6 | 2.50 to 3.58, 6, none |
| Digits, advanced | four-digit multiples of 7 / 13, primes | 1286 / 693 / 1061 | 3.44 / 3.21 / 3.43 | 4 / 4 / 5 | 6 | 3.51 / 3.26 / 3.58, 6, none |
| Numerals, base | four letters | 215 | 2.81 | **4** | 5 | 2.82, 4, none |
| Numerals, intermediate | five / six / seven letters | 389 / 573 / 691 | 2.67 / 2.51 / 2.34 | 3 | 4 | five letters: 2.69, 5, 3 (0.8%); six and seven: as they come |
| Numerals, advanced | eight / nine letters | 691 / 573 | 2.22 / 2.07 | 3 | 4 | as they come |

What follows from it (Open 17 and 18):

- **Every level keeps a spare attempt beyond the solver's most**, as the daily does (Factors two, Digits one, Numerals one). Two levels would not with the daily's count: Factors at the advanced level needs seven for 23 numbers of 1855, so it is given eight; Numerals at four letters needs four for two numbers of 215, so it is given five.
- **A numeral is easier the longer it is**, at every length: ten letters take 2.02 attempts. Numerals' advanced level is harder to read, not to find; its length is bounded by the page, not by the game (Open 17).
- **Factors' advanced level is the one truly harder pool**: six primes among fifteen, 4.16 attempts played well, a person's five or six. It is the level a practised player chooses, and the one Hard can make unwinnable (§4.4).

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
- Hard (Phase 2): the first requirement missed is said, a place before a symbol, the places left to right, the symbols in their keys' order; two 3 marked in one row need two 3, and a 3 marked once in two rows needs one; an absent tile played again is allowed; in Factors a place is asked of the ascending row; a script's own refusal comes before Hard's; the hidden number passes after any first row, over every pool of every level; a game opened in Hard and taken up untried with Hard off is played without it, and one with a row keeps it.
- The levels (Phase 2): every number of every level's pool found by its own row; the three-digit families at their ends (104 has no multiple of 13 below it with three digits, 999 none of 9 above it); a numeral of four and of nine letters; the keys of Factors at each level, and 47⁶ at the advanced level (`Long`); the key that would carry a row past 100 000 quiet, at the first tile and at the fifth.
- Free play (Phase 2): the n-th game of every script at every level the reference's (`tools/reference/free.py`); Digits' families in turn; a level's last number and the first of its second round; a game left is lost with attempts left and is taken up as left; a daily is never left; a game with no row gives way and its number comes again.
- The streak (Phase 2): a day caught up from the archive never counts, won or not; a daily begun at 23:58 and found at 00:03 counts for its day; today missed ends the streak at once; today to play, opened or under way keeps yesterday's run; a practice replay won changes nothing; the first daily's date, and a run that reaches it.
- The archive (Phase 2): the first daily's month and today's, and a month asked for outside them brought back; the days before the first daily and after today, not playable; a day with one script found, one missed and one caught up later; a month across the change of the clocks.

### 4.13 The levels (Phase 2; VISION §9, made exact by Open 17 and 18, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»)

`Level` (`BASE`, `INTERMEDIATE`, `ADVANCED`, `:core:model`) names a level; `Levels.of(script, level)` (`:core:domain`) says what it is: the keys, the pools, the attempts, the cap. **The daily is the intermediate level of each script, always** (VISION §9: the same for everyone), and every rule of Phase 1 is that level's.

| | Base | Intermediate (the daily) | Advanced |
|---|---|---|---|
| **Factors** | four primes from 2 to 11 (five keys), every product: 70 numbers, the largest 14 641; six attempts | five primes from 2 to 23 (nine keys), below 100 000: 803 numbers; six attempts | six primes from 2 to 47 (fifteen keys), below 100 000: 1855 numbers; **eight attempts**; the rows below 100 000 too (Open 19) |
| **Digits** | three digits, the multiples: of 9, 11, 7 and 13 (100, 81, 128, 69 numbers), one family a game in turn; six attempts | four digits, the seven families of the week (§6.2), one a game in turn in free play, the day's in the daily; six attempts | four digits, the families that cannot be told by a glance at the digits: multiples of 7 and of 13, primes (1286, 693, 1061), one a game in turn; six attempts |
| **Numerals** | four letters: 215 numerals; **five attempts** | five to seven letters: 1653; four attempts | eight and nine letters: 1264 numerals; four attempts |

- **The scripts by level.** Factors is `FactorsScript(keys)` with the level's primes (its arithmetic is the same at every level; 47⁶ = 10 779 215 329 is a `Long`). Digits and Numerals are the same objects at every level: a row's length is the setup's (`tiles`), and `Family.nearest(number, digits)` already takes the digits, so a three-digit row outside its family is refused with its three-digit neighbours ("300 is not a multiple of 7. The nearest: 294 and 301."). `NumberScript.of(setup)` gives the level's script; `NumberScript.daily(script)` stays the intermediate one.
- **Why these families.** The base level keeps the multiples, whose members are many and whose refusals teach a division (VISION §9, "the multiples"); squares and triangular numbers of three digits are 22 and 31, too few to play for long. The advanced level keeps the three families whose members cannot be told from their digits: a multiple of 9 has its digits' sum, a multiple of 11 their alternating sum, a square and a triangular number are few enough to know (Open 17).
- **Numerals' advanced length** is the page's: a row is always whole (§7.3), and at nine letters with their value a tile is about 25 dp on a 360 dp phone and about 21 dp on a 320 dp one (estimated by §7.3's sums with the value's column at 4 digits; measured by Phase 2's step 4, `GameScreenTest`: 25 and 22.25). Ten letters would leave 22 and 18 (Open 17).
- **What is hidden** is said in the page's sentence (§7.14) and on the start page's level (§7.12).
- The level a script is played at in free play is a setting, one a script (`level_factors`, `level_digits`, `level_numerals`, §5), the intermediate level until the player chooses; the daily ignores it.

### 4.14 Free play (Phase 2; Open 20, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»)

- **A free game's number is the n-th of its level's free order** (`FreePlay.setup(script, level, n, hard)`), `n` counted from 0: how many free games of the script at the level the database holds, begun or ended, left ones included. Factors and Numerals take their level's free order at `n` modulo its size. Digits takes the level's families in turn, in the week's order (§6.2): the family at `n` modulo their count, and that family's free order at `n` divided by their count, modulo its size. So a level gives each of its numbers once before any comes back, every family in Digits as often as another, and **the same numbers on every phone and in every version** (§1, Randomness), checked against `tools/reference/free.py` as the daily is against `daily.py`.
- **The free orders are their own** (§6.6): a pool shuffled with a seed no daily uses, so free play at the intermediate level never walks the daily's order. It can still hide a number a daily hid or will hide: the pools are the same, and nothing is secret in a number played for pleasure.
- **One free game under way a script**, whatever its level (the twin's, §15, 13 Nov 2026 in the twin's log): the start page takes it up. **A new number** at the level chosen: a game with no row gives way at once and leaves no trace (it is deleted, so its `n` and its number come again); a game with a row opens on its own page with the question "Leave this number?" over its rows (§7.14), and on the player's yes is left (`Game.leave`, §4.3): counted as missed, its end card saying so, with "Another number" there. A daily is never left.
- **The end card of a free game** offers "Another number", at the script's level as it is set now; the new game takes the finished one's place on the back stack, so Back lands on the start page.
- A free game is never a day's: it is in no calendar and no streak. Phase 3 counts it in the statistics, by level.

### 4.15 The archive, the calendar and practice (Phase 2)

- **The archive** is every date from the first daily to today: its counted game of each script is begun by `dailyGame(script, date)` (§5, as it is today) the first time it is opened, with the number the order gives that date. A game begun on a later date than its own is **caught up** (`started_on > daily_date`): it is the day's result in the calendar, and it never counts for the streak (§4.8), won or not. A date to come is never played: the phone's clock is taken at its word (§4.6).
- **A day's result is its counted game** (`practice` 0): found, missed, under way, or not played (never opened, or opened with no row: Phase 1's "to play").
- **Practice** (VISION §8, "replay a date"; the twin's): a day whose counted game is over can be played again from its end card, "Play it again, as practice". `practiceGame(script, date)` begins a replay numbered after the day's others (`practice` 1, 2…), with the counted game's own number, tiles, attempts and family, and Hard as it is set now; a replay not finished is taken up instead. A replay counts nowhere: not in the calendar, the streak, the statistics, the Notebook (Phase 3); its page's line says "practice", and its end card "Practice: the day keeps its first result.", and offers another replay.
- **`ArchiveMonth.of(month, results, today)`** (`:core:domain`): a month of the dailies, each day with its three scripts' results, Factors, Digits and Numerals in this order (`DayResult`: `FOUND`, `MISSED`, `UNDER_WAY`, `NOT_PLAYED`, each with whether it was caught up), and whether the day is playable (from the first daily to today), today, or ahead; the counts its sentence says (§7.15); the months from the first daily's (December 2026) to today's, a month asked for outside them brought back to the nearest. The week starts on the locale's first day, the page's to say.
- **The day changes live**: the start page collects `DayTicker` (§5, Phase 1's) while it is on screen; at midnight today's three rows, the calendar's today and the streaks are the new day's, drawn at rest. A game page open at midnight keeps its own day (§4.6).

---

## 5. Data model

### `:core:model` (pure)

`Script`, `Mark` (`RIGHT`, `ELSEWHERE`, `ABSENT`), `Family`, `GameMode`, `GameSetup`, `GameState`, `GameStatus`, `Refusal`, `UserSettings`; from Phase 2 `Level`, `GameMode.FREE`, Hard's refusals (`MustBeAt`, `MustHold`) and the settings' levels and Hard; later `HintKind`, a number's facts, the notebook's entry, `Milestone`. The appearance's enums are there already.

### Room (`ThatsTheNumberDatabase`, file `thatsthenumber.db`, the name the backup's allowlist already carries; version 1 with Phase 1)

| Table | Columns | Notes |
|---|---|---|
| `games` | `id`, `script`, `mode`, `daily_date` (epoch day, for a daily), `level` (for free play, from Phase 2), `family` (Digits), `hidden` (the number), `tiles`, `attempts`, `hard`, `status`, `started_at`, `started_on` (the local date it was started on, an epoch day), `finished_at`, `practice` (0 for the counted game; 1, 2… for a finished day's replays, from Phase 2) | The hidden number is stored with its game, so a game already played keeps its number if an order changes before 1.90.0 (Open 13). A daily's counted game is one per script and date: a unique index on `(script, daily_date, practice)`. The marks are never stored |
| `rows` | `game_id`, `position`, `kind` (`attempt`; a hint's kinds from Phase 3), `tiles` (the row's tiles, as numbers with a space between) | Cascade on the game's delete |

The columns that Phase 1 does not yet write (`level`, `hard`, `practice`) are in version 1 all the same: they are the daily's own, and a migration for each would buy nothing. **Phase 2 writes them, and the schema stays version 1**: no column is added, so there is no migration; `SchemaTest` keeps its one hash, and a file of 1.0.0 with a daily in it is opened by 1.10.0 as it was.

**What Phase 2 writes** (§4.4, §4.13 to §4.15): a free game, `mode` `free`, no `daily_date`, its `level` (1 base, 2 intermediate, 3 advanced: numbers written out in `Stored`, never an enum's place), its own number, tiles, attempts and family, `practice` 0; a daily keeps `level` NULL, read as the intermediate level, so the games of 1.0.0 need nothing; `hard` 1 for a game played in Hard; a practice replay, `practice` 1, 2…, with its day's date and its counted game's number. **A free game left** is `status` `lost` with fewer rows than attempts: the one state its rows cannot say (§4.3), read back as left; the same status with fewer rows on any other game is an error, never a game made up. A free game that gives way untried is deleted, with its rows (it has none). The notebook and the milestones are Phase 3's tables, Slide's and the Lattice's their own phases': each with its migration and its test.

`GameRepository` saves a game after every row in one transaction (the row, and the status when it ends) and gives a script's game of a date as a `Flow`; a game is taken up by replaying its rows through `Game.resume` (§4.3), which does not ask a saved row again whether it is well written. A script's counted game of a date is begun once, whoever asks (`dailyGame`), for a date from the first daily to today and never for one to come; one already begun is given back whatever the clock says now.

From Phase 2 (§4.14, §4.15): `freeGame(script, level)` answers the script's free game under way, whatever its level (`Free.UnderWay`), or begins the level's next (`Free.Begun`); `newFreeGame(script, level)` answers `Drawn` (the one under way, untried, gave way, and a new one is begun) or `Tried` (the one under way has a row: the page asks); `leave(id)` saves a free game as left, as any row that ends a game is saved; `practiceGame(script, date)` begins or takes up a day's replay, refused for a day with no result; `month(month)` gives a month's counted games as a `Flow`, for the calendar and the streaks; `takeUp(id)` writes the Hard setting into a game with no row as it is opened (§4.4). A free game's `n` (§4.14) is a count in the same transaction that begins the game, so two touches never draw one number twice.

**The names on disk** are written out one by one (`Stored`, pinned by `StoredTest`) and are never an enum's own name, so that a name changed in the code changes nothing a phone has saved: a script is `factors`, `digits` or `numerals`; a mode `daily` (and from Phase 2 `free`); a level `1`, `2` or `3` (Phase 2); a status `playing`, `won` or `lost`; a family `multiples_of_9`, `multiples_of_11`, `multiples_of_7`, `triangular`, `squares`, `multiples_of_13` or `primes`; a row's kind `attempt`. A row's tiles are the engine's own (a prime, a digit, a numeral's letter by its place in `IVXLCDM`), in Factors in the ascending order they were played in. `started_at` and `finished_at` are milliseconds from the epoch. A game written with a name this version does not know, or with rows that cannot be its own, is an error and never a game made up.

### DataStore (Preferences), file `settings` (already in the allowlist)

Phase 1: the appearance (theme, dress, typeface), which the theme reads today from its defaults: the keys `theme` (`system`, `light`, `dark`), `palette` (`paper`, `vivid`) and `font` (`google_sans`, `inter`, `system`), read by `SettingsRepository` into `UserSettings`, whose defaults are the phone's light or dark, the vivid dress and Google Sans. A setting is never a reason to stop: a name this version does not know reads as its default, and a file that is no settings file any more is replaced by an empty one. Phase 2: `level_factors`, `level_digits`, `level_numerals` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate) and `hard` (a boolean; absent, off), read into `UserSettings` (`levels`, `hard`) and written by `SettingsRepository`'s setters, which return nothing. Sound, touch, motion and the lens come with their phases. The backup file carries them (Phase 3).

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

### 6.6 The levels' pools and free orders (Phase 2, Open 17)

Computed as the daily's are (§6.1, §6.3), each with a seed of its own, written out beside its pool and never derived from a place in a list; no seed is a daily's. Their counts, ends, first numbers and checksums are pinned in `:core:domain`'s tests against `tools/reference/free.py`, which follows §4.13 and §4.14 in Python and prints the first free games of every level too. An order may still change until 1.90.0 (Open 13); a game played keeps its number, which is stored with it.

| Level | Pool | Numbers | Seed | The free order starts |
|---|---|---|---|---|
| Factors, base | four primes from 2 to 11, every product | 70 | 111 | 875, 5929, 88, 350, 375 |
| Factors, intermediate | the daily's (§6.1) | 803 | 112 | 3990, 594, 82225, 1650, 10625 |
| Factors, advanced | six primes from 2 to 47, below 100 000 | 1855 | 113 | 1224, 96348, 35420, 56420, 11100 |
| Digits, base | three-digit multiples of 9 / 11 / 7 / 13 | 100 / 81 / 128 / 69 | 211 / 212 / 213 / 214 | 729…, 209…, 833…, 754… |
| Digits, intermediate | the daily's seven families (§6.1), in the week's order | 1000 / 819 / 1286 / 96 / 68 / 693 / 1061 | 221 to 227 | 1422…, 1397…, 1064…, 2016…, 1936…, 9412…, 1579… |
| Digits, advanced | four-digit multiples of 7 / 13, primes | 1286 / 693 / 1061 | 231 / 232 / 233 | 7714…, 1027…, 6581… |
| Numerals, base | the numerals of four letters, from 8 (VIII) to 3500 (MMMD) | 215 | 311 | 220, 1700, 1045, 13, 615 |
| Numerals, intermediate | the daily's (§6.1) | 1653 | 312 | 642, 1023, 654, 546, 1999 |
| Numerals, advanced | the numerals of eight and nine letters, from 88 (LXXXVIII) to 3999 | 1264 | 313 | 1891, 1674, 1693, 1846, 1137 |

In Digits the free games take the families in turn, so a level's first games are each family's first number: at the base level 729, 209, 833, 754, then 972, 792, 896, 962; at the intermediate level 1422 (a multiple of 9), 1397 (of 11), 1064 (of 7), 2016 (triangular), 1936 (a square), 9412 (of 13), 1579 (a prime), then 1611.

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

### 7.9 The provisional start page (Phase 1; taken away by Phase 2's step 5, §7.12)

Phase 1's, in `:app`'s shell until Phase 2's `:feature:home` took its place (19 Dec 2026, §15, «Phase 2, step 5: the start page»): the name, today's date, and one row per script with its name, the daily's number and its state (to play, under way, found in n, missed). A touch opens the script's game of today. A game opened with no row played is still to play; a date before the first daily has no rows. It is a page to reach the game from, with its heading and its tests, and nothing more is drawn on it.

### 7.10 The mark and the app's colour (the owner's choice, §15, 19 Dec 2026)

**The mark is the product**: two white tiles, 2 and 3, and on them the tile they make, 6, amber and still turned by 10 degrees, as if it had just been set down. It is Factors in its smallest case, a number is the primes that compose it; and it is the twin's gesture, the last tile landing, in a figure of its own. The tiles are the game's (§7.2: a corner 22% of the side, a symbol half the side high, Google Sans Bold's digits cut out of them so that the ground shows through), 20.5 units of the icon's 108 where the twin's are 18.4, 11% larger. The three stand inside the family's keyline, reaching 27.9 of its 28.

**The app's colour is the viola**, a violet, `#853DC2`: the mark's ground runs from `#A064DB` at the upper left to `#5E218F` at the lower right. It is the amber's complement, 44.7 from it and the furthest of the board's four, and it stands between the family's indigo and its berry: 10.7 from the first and 11.5 from the second with normal sight (`tools/measure/app_colour.py`; OKLab's distance times 100, where about 2 is a difference just seen). No vivid hue was left free, and the family's own colours already stand as near: its green and its laguna at 10.3, its sky and its indigo at 12.8. Under protanopia the viola and the indigo are one colour (1.1): there the symbol tells the two apps apart, since nothing is said by colour alone. White on it is 6.1:1. It is not §7.2's violet, the board of the marks' proposal C, which was a mark's colour and was not taken.

**It is drawn in the family's series**: the ground in the app's colour, lit from the upper left; a white symbol with one amber accent, every shape lit the same way; no shadow; the themed icon the same tiles in one ink. `tools/draw_launcher_icon.py` writes the adaptive icon's three layers (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`): the script is the drawing, and the files are never edited by hand.

**Inside the app the viola is nowhere yet.** On the game page a colour is a mark's (§7.2); where a page wears the app's colour, and in which tones, is §7.16's (Open 16, from Phase 2).

### 7.11 Later phases

- **Sharing** (Phase 3): a picture of the app's own and a line of text, without the number.
- **The start page** (Phase 2, §7.12): the three dailies first; a game appears below them only when it can be played.

### 7.12 The start page (Phase 2)

`:feature:home` takes the place of §7.9's provisional page and of its tests. One column in a list, `pageGutter()` in the list's padding, so an open foldable shows it centred. **Nothing on it moves when it is drawn** (§7.5): a number found in the game is found on the page when the player comes back, at rest. What moves is what is touched: a month turned (a slide of the days, a fade under reduced motion), the day opened under the calendar (§7.13), a choice of free play, the switch. Top to bottom:

1. **The name**, in the `wordmark` role, the page's heading; under it the subtitle (VISION §2), and today's date in the locale's long pattern.
2. **Today's number**, the page's one card, its line "Today's number · #3" in the `eyebrow` role ("· Hard" at its end while Hard holds for a number of today not yet begun). **Three rows**, Factors, Digits and Numerals, each a button of 64 dp at least, the whole row the target:
   - the script's name (`titleMedium`), and under it, quiet, what is hidden today in short: "Five primes, below 100,000", "A square", "6 letters";
   - under them, at the row's start edge, the number's tiles in small (18 dp, the twin's start card, three times; Open 22, the owner's choice on step 3's board, §15, 19 Dec 2026): as many as the number has (five, four, five to seven), without symbols; empty for a number to play or under way, each the right place's ink square for one found, sunk for one missed. The shape of the day's number is seen before it is opened, and nothing of it is told. At the row's start they did not fit a 360 dp phone: seven tiles took half the row, and the script's name broke in the middle of the word;
   - at its end how it stands, in Phase 1's words ("To play", "Found in 3", "Missed") and, under way, the attempts used of the attempts given ("2 of 6"), and a chevron. TalkBack hears one sentence a row: "Factors. Five primes, below 100,000. Found in 3 attempts.", as a button.
   - Under the rows, **one button**, the thing to do today (Open 16): the first script in the rows' order with a game under way, "Take up Digits"; else the first still to play, "Play Numerals". With the three over there is no button, and a line in its place: "Today's three are played. Tomorrow brings three more."
   - At the card's foot, under a hairline, **the streaks** (§4.8): one sentence, "Days in a row, each found on its day", then three numbers side by side, each over its script's name, a 0 drawn quiet. Under them, while a streak runs and today's number of its script is not found yet: "Find today's numbers to keep them going."; with no streak running: "No streak running. Find a number on its own day, and one begins." The foot is not a button: the progress page is Phase 3's, and no button is drawn before it does something.
3. **The calendar** (§7.13), its own card.
4. **Free play**, its own card: its line in the `eyebrow` role ("· Hard" while Hard holds for its next number), one sentence ("As many numbers as you like, in the script and at the level you choose."); the three scripts as three segments; the chosen script's three levels as three choice rows, each its name and its line (§7.15), the level kept in the settings at a touch (§4.13); then the button: "Play a number", or, with a free game of the script under way, its sentence ("A number is under way, at Base: 2 attempts of 6 used."), "Take up your number" first and "A new number, at Advanced" under it (§4.14). The script shown first is the one with a free game under way, else the script of the latest free game, else Factors; the one chosen is kept across a game (`rememberSaveable`).
5. **Hard**, the page's last row (Open 21), until Phase 4's planning says where it goes: its name, a switch, and its line ("Every clue found must be used in the rows that follow. It holds for every number not yet begun."). The whole row is the switch's target.

Every button but the one of item 2 wears the dress's ink (`inverseSurface`, the twin's `inkButtonColors`), not its primary: the Vivid dress's azure would stand beside the marks' ink blue, as on the game page (§7.2). The segments and choice rows are the twin's (`ChoiceSegments`, its choice rows), taken into `:core:designsystem`. At twice the text size the rows' tiles keep their size and the words wrap; `walkPage()` finds the heading on the first screen.

### 7.13 The calendar (Phase 2; A, three marks a day, the owner's choice on step 3's board, §15, 19 Dec 2026)

A month of the dailies, the first daily's month to today's, turned with two buttons beside the month's name (the locale's "December 2026"), the month kept in the page's saved state; the days in weeks starting on the locale's first day, each a seventh of the column (the calendar's card keeps a narrow inner margin, 6 dp, so that three marks fit: about 45 dp on a 360 dp phone, 39 on a 320 dp one; a cell 54 dp high), marked as dense targets, as the keyboard's keys are, where they are under 48 dp; under the days the month's sentence (§7.15: how many found, missed, caught up later) and the key of what a day shows. Days before the first daily and after today are drawn faint and take no touch; today is ringed. **A, three marks a day**, chosen by the owner on step 3's board over B, a script at a time (§15, 19 Dec 2026, «Phase 2, step 3: the board»):

- One calendar for the three scripts: each day its date, and under it three small marks, Factors, Digits and Numerals in the rows' order, each drawn as the game draws a mark, colour and shape together, at 9 dp with 3 dp between them: found, the right place's ink square; missed, sunk; under way, elsewhere's amber circle; not played, an empty outline. A day with a game caught up later has a small dot beside its date, at its upper end. A day opened takes the card's higher ground under its date and marks (`surfaceContainerHigh`, the ground of the day opened under the month: one step above the card and one under a missed mark's, which on the highest ground vanished; §15, 19 Dec 2026, «Phase 2, step 5: the start page»). **A day touched opens under the month**: its date and number, and its three rows as today's card draws them, each "Play", "Take up" or "See"; touched again it closes, another day takes its place. TalkBack hears a day as one sentence: "Saturday 19 December: Factors found, Digits missed later, from the archive, Numerals not played". *Why*: the app's day is three numbers, and a calendar that shows them together shows the day as it is played, with "the three scripts found on the same day" (VISION §11) to be seen at a glance.
- *Not taken*: **B, a script at a time** (the twin's): three segments above the month choosing the script, each day one mark of the twin's size, a day touched opening its game at once. One touch less to a game and marks three times larger, but the day of three numbers never seen whole, and a third choice of script on the page.
- *To be seen on a phone*: at 9 dp, on a dark page, the found mark keeps its rim (§7.2) and stays a filled square, the not played one an outline: told apart on the board, the smallest mark of the game.

### 7.14 The game page's new modes (Phase 2)

Phase 1's page, unchanged where this does not say otherwise.

- **The page's line**: a daily, "Factors · #12" (Phase 1's); a practice replay, "Factors · #12 · practice"; a free game, the script and its level, "Factors · Advanced"; each with "· Hard" at its end when played in Hard.
- **What is hidden**, by level: Factors, "Four primes." at the base level, Phase 1's sentence at the intermediate, "Six primes. A number below 100,000." at the advanced; Digits, the family's sentence at every level (the tiles say three or four); Numerals, "A numeral of %d letters" at every level.
- **The keyboards by level.** Factors at the base level has one row of five primes, 2 3 5 7 11, then Enter and Delete; at the advanced level three rows of five, 2 3 5 7 11 / 13 17 19 23 29 / 31 37 41 43 47, then Enter and Delete. Every key keeps 48 dp each way (five keys across a 320 dp phone are 51 dp wide). The keyboard's height is counted in the grid's sums, as Phase 1's is, so the tiles never change size during a game. Digits and Numerals keep their keyboards. A hardware keyboard types, as before, the primes of one digit.
- **Factors at the advanced level**: eight rows of six tiles; the row's value in a column as wide as the largest value a row can have: 99,999, since its rows stay below 100 000 (Open 19), so a tile is about 39 dp on a 360 dp phone and 33 dp on a 320 dp one (estimated by §7.3's sums; measured by step 4's `GameScreenTest`, 39 and 32.5; rows free would have left 28 and 22). Its eight rows and four rows of keys are about 745 dp of page with a 360 dp phone's tiles: on a shorter page it scrolls, as §7.3's rule says, the row being typed kept in sight (Open 23: the rule kept by the owner, §15, 19 Dec 2026). A prime that would carry the row past 100 000, with the tiles left at their smallest, is quiet, as a full row's keys are (§7.3): drawn as it is, taking no touch, saying so to TalkBack.
- **Hard's refusal** is a refusal as Phase 1 has them: its line above the keyboard (§7.15's sentences), the row's shake, the rejection's haptic. In Hard, Factors has the refusal's line too, which Phase 1 left out because nothing was refused there.
- **A free number left** (§4.14): the page opened by "A new number" over a game with a row asks over its rows, in the keyboard's place, "Leave this number?", its sentence, "Leave it" and "Keep playing"; asked once, kept through a turn of the phone (the page's saved state). Its end card says under the hairline "Left after 2 attempts of 6".
- **What comes next**, on the end card under its hairline: a day's game over, counted or practice, "Play it again, as practice"; a free game over, "Another number". The new game takes the finished one's place on the back stack. A practice's card says "Practice: the day keeps its first result."
- **A number found** is greeted in the viola (§7.16, Open 16); a number missed is said in the page's ink.
- **The shell**: `GameKey(gameId, askToLeave)`; the start page opens a game by its id, as now, and the end card's next replaces the entry.

### 7.15 Phase 2's words

Drafts, written in each language, the twin's own words taken wherever the two games say the same thing (its start page, its free play, its Hard, its practice); the step that writes them reads them again in each language and uses plurals wherever a count appears. Numbers enter a sentence already written with the language's separators. **Where the words live**: what two features say (the scripts' names, the levels' names, the families' sentences, what is hidden, a daily's state) moves to `:core:designsystem`'s resources (`words/`: `scriptName()`, `levelName()`, the hidden sentence), the one module both features already read; `:app`'s daily states leave with the provisional page; the rest is each feature's.

| What | English | Italian | Spanish |
|---|---|---|---|
| The levels | Base · Intermediate · Advanced | Base · Intermedio · Avanzato | Básico · Intermedio · Avanzado |
| Factors' levels | Four primes, from 2 to 11. · Five primes, from 2 to 23, as today's number. · Six primes, from 2 to 47. | Quattro primi, da 2 a 11. · Cinque primi, da 2 a 23, come il numero di oggi. · Sei primi, da 2 a 47. | Cuatro primos, del 2 al 11. · Cinco primos, del 2 al 23, como el número de hoy. · Seis primos, del 2 al 47. |
| Digits' levels | Three digits: multiples of 9, 11, 7 and 13. · Four digits: the seven families of the week. · Four digits: multiples of 7 and of 13, and primes. | Tre cifre: multipli di 9, 11, 7 e 13. · Quattro cifre: le sette famiglie della settimana. · Quattro cifre: multipli di 7 e di 13, e primi. | Tres cifras: múltiplos de 9, 11, 7 y 13. · Cuatro cifras: las siete familias de la semana. · Cuatro cifras: múltiplos de 7 y de 13, y primos. |
| Numerals' levels | Four letters, in five attempts. · Five to seven letters, as today's number. · Eight and nine letters. | Quattro lettere, in cinque tentativi. · Da cinque a sette lettere, come il numero di oggi. · Otto e nove lettere. | Cuatro letras, en cinco intentos. · De cinco a siete letras, como el número de hoy. · Ocho y nueve letras. |
| Today's card | Today's number · #%1$d (· Hard) | Il numero di oggi · #%1$d (· difficile) | El número de hoy · #%1$d (· difícil) |
| Hidden, in short | Five primes, below %1$s · %1$d letters (Digits: the family's sentence) | Cinque primi, sotto %1$s · %1$d lettere | Cinco primos, por debajo de %1$s · %1$d letras |
| Under way, in short | %1$d of %2$d | %1$d di %2$d | %1$d de %2$d |
| The button, a sentence a script | Play Factors · Take up Factors | Gioca a Fattori · Torna a Fattori | Juega a Factores · Vuelve a Factores |
| The day over | Today's three are played. Tomorrow brings three more. | I tre di oggi sono giocati. Domani ne arrivano altri tre. | Los tres de hoy están jugados. Mañana llegan otros tres. |
| The streaks | Days in a row, each found on its day · Find today's numbers to keep them going. · No streak running. Find a number on its own day, and one begins. | Giorni di fila, ciascuno trovato nel suo giorno · Trova i numeri di oggi per tenerle vive. · Nessuna serie in corso. Trova un numero nel suo giorno, e comincia. | Días seguidos, cada uno encontrado en su día · Encuentra los números de hoy para no cortarlas. · Ninguna racha en curso. Encuentra un número en su día, y empieza. |
| The calendar | The calendar · Previous month · Next month | Il calendario · Mese precedente · Mese successivo | El calendario · Mes anterior · Mes siguiente |
| The month | %d found, %d missed. · %d caught up later. · No number played this month yet. | %d trovati, %d mancati. · %d recuperati dopo. · Nessun numero giocato, questo mese. | %d encontrados, %d fallados. · %d recuperados después. · Ningún número jugado este mes, por ahora. |
| A day's results | found · found later, from the archive · missed · missed later, from the archive · under way · not played · not yet · before the first number | trovato · trovato dopo, dall’archivio · mancato · mancato dopo, dall’archivio · in corso · non giocato · non ancora · prima del primo numero | encontrado · encontrado después, desde el archivo · fallado · fallado después, desde el archivo · en curso · sin jugar · todavía no · antes del primer número |
| The key | Found · Missed · Under way · Not played · Caught up later | Trovato · Mancato · In corso · Non giocato · Recuperato dopo | Encontrado · Fallado · En curso · Sin jugar · Recuperado después |
| A day's actions | Play · Take up · See | Gioca · Riprendi · Guarda | Jugar · Seguir · Mirar |
| Free play | Free play (· Hard) · As many numbers as you like, in the script and at the level you choose. | Gioco libero (· difficile) · Tutti i numeri che vuoi, nella scrittura e al livello che scegli. | Juego libre (· difícil) · Todos los números que quieras, en la escritura y al nivel que elijas. |
| A free number under way | A number is under way, at %1$s: %2$d attempts of %3$d used. | Un numero è in corso, livello %1$s: %2$d tentativi su %3$d. | Hay un número en curso, nivel %1$s: %2$d intentos de %3$d. |
| Free play's buttons | Play a number · Take up your number · A new number, at %1$s | Gioca un numero · Riprendi il tuo numero · Un nuovo numero, livello %1$s | Juega un número · Sigue con tu número · Un número nuevo, nivel %1$s |
| Hard | Hard · Every clue found must be used in the rows that follow. It holds for every number not yet begun. | Difficile · Ogni indizio trovato va usato nelle righe seguenti. Vale per ogni numero non ancora iniziato. | Difícil · Cada pista encontrada debe usarse en las filas siguientes. Vale para cada número aún no empezado. |
| The page's line | %1$s · %2$s (a free game) · %1$s · #%2$d · practice · %1$s · Hard | %1$s · %2$s · %1$s · #%2$d · esercizio · %1$s · difficile | %1$s · %2$s · %1$s · #%2$d · práctica · %1$s · difícil |
| Hidden, Factors | Four primes. · Six primes. A number below %1$s. | Quattro primi. · Sei primi. Un numero sotto %1$s. | Cuatro primos. · Seis primos. Un número por debajo de %1$s. |
| Hard: a place | The %1$s factor must be %2$s. · The %1$s digit must be %2$s. · The %1$s letter must be %2$s. | Il %1$s fattore dev’essere %2$s. · La %1$s cifra dev’essere %2$s. · La %1$s lettera dev’essere %2$s. | El %1$s factor debe ser %2$s. · La %1$s cifra debe ser %2$s. · La %1$s letra debe ser %2$s. |
| Hard: a symbol | The factor %2$s is missing. / The factor %2$s is needed %1$d times. (the digit, the letter) | Manca il fattore %2$s. / Il fattore %2$s serve %1$d volte. (la cifra, la lettera) | Falta el factor %2$s. / El factor %2$s va %1$d veces. (la cifra, la letra) |
| Leaving | Leave this number? · It counts as missed. You will see what it was, and a new number is one touch away. · Leave it · Keep playing | Lasciare questo numero? · Conta come mancato. Vedrai qual era, e un nuovo numero sarà a un tocco. · Lascialo · Continua a giocare | ¿Dejar este número? · Cuenta como fallado. Verás cuál era, y uno nuevo estará a un toque. · Déjalo · Sigue jugando |
| A number left | Left after %1$d attempts of %2$d | Lasciato dopo %1$d tentativi su %2$d | Dejado tras %1$d intentos de %2$d |
| What comes next | Play it again, as practice · Another number · Practice: the day keeps its first result. | Rigiocalo, per esercizio · Un altro numero · Esercizio: il giorno tiene il suo primo risultato. | Juégalo otra vez, de práctica · Otro número · Práctica: el día conserva su primer resultado. |

Hard's places are said with ordinal words, one list a grammatical gender where the language has them (Italian "terzo fattore", "terza cifra"; Spanish "tercer factor", "tercera cifra"), up to the ninth: a string array a list, never a number with a suffix. "Factor" is the word for Factors' tile in Hard's sentences in every language (the script's name, Fattori, Factores), so that "the first prime" never reads "il primo primo". A row of Factors in Hard read by TalkBack, and every other new sentence, is a resource.

### 7.16 The accent: the viola inside the app (Open 16, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»; tones measured 19 Dec 2026, `tools/measure/accent.py`; seen and kept by the owner on step 3's board, §15, 19 Dec 2026)

The app's colour, the mark's viola, is nowhere inside the app until Phase 2 (§7.10). As the twin wears its own: **one step deeper where it stands on a page**, the viola's hue kept, in three tones measured on every ground of the two dresses (`AccentColors` with `Viola`, `ViolaBright` and `ViolaLight`, `accentOn(surface)`, `accent()`, `accentButtonColors()` in `:core:designsystem`'s `theme/Accent.kt`, built with step 3; each pair pinned by `ContrastTest`):

| Where the page is | A button's ground | Its words | The ink of a line |
|---|---|---|---|
| light | `#7833B1`, the viola one step deeper | white, 7.2:1 | the same, 5.6:1 at the least on every light ground |
| dark | `#914ACF`, the viola a step lighter, 3.2:1 from the card under it | white, 5.1:1 | `#C198F0`, the viola lit, 5.3:1 at the least on every dark ground |

They are the twin's mora's measures within a tenth (7.2 and 5.6; 5.3 and 3.1; 5.4). The light tone stands 46.9 from the amber and 16.8 from the right place's ink blue (10.2 under protanopia), so a mark is never taken for the accent. **It is spent on three things, and on no other without the owner's word**: the start page's one button while a number of today is to play or to take up (§7.12; a page never has two); the line a number found is greeted with, "That's the number.", on the end card of every mode; a milestone the moment it is reached (Phase 3). The mark keeps its own ground; if its light corner reads as lilac on a phone, the twin's step is taken (§15, 19 Dec 2026, «The mark and the app's colour»).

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

Planned to the detail a session builds from (§15, 19 Dec 2026, «Phase 2 planned»): §4.3, §4.4, §4.8, §4.9's levels, §4.12's Phase 2 cases, §4.13 to §4.15, §5, §6.6, §7.12 to §7.16. **Open 11 and 16 to 21 are answered**: the owner took every proposal (§15, 19 Dec 2026, «Phase 2's open questions answered»). Five steps, each a session and a PR, in this order; step 3 stops for the owner's choice.

- [x] **Step 1, the domain.** `Level` and `GameMode.FREE` in `:core:model`, `GameSetup`'s level and Hard (§4.3); `Levels` and the scripts by level (§4.13), with Open 19's rule; the free orders and `FreePlay` (§4.14, §6.6); `Hard` and its two refusals (§4.4); `Game.leave` and `resume` of a game left (§4.3); `Streaks` (§4.8); `ArchiveMonth` (§4.15). Every value `tools/reference/free.py` prints pinned in a test (`Reference.kt`); `MeasuresTest` extended to every level's pool, its counts, averages and reach pinned against §4.9's levels table, and the hidden number passing Hard after any first row over every pool; every Phase 2 case of §4.12 named in a test. The daily's values do not move: `DailiesTest` and `MeasuresTest`'s daily lines stay as they are.
- [x] **Step 2, the data.** `GameRepository`'s free games, practice, month and Hard taken up (§5), `Stored`'s new names with `StoredTest`, the settings' levels and Hard with `SettingsRepository`; the schema stays version 1, and `SchemaTest` opens a file of 1.0.0 with a daily in it and plays it on. Tested on Robolectric: a free game at each level of each script begun, played to its end and its `n` advanced; the same `n` drawn once by two touches at once; an untried free game giving way and its number coming again; a tried one left, read back as left; a practice replay numbered and taken up, refused for a day with no result; a past date's counted game begun from the archive and stored as caught up; the month's flow; Hard written into an untried game and not into a tried one.
- [x] **Step 3, the board** (19 Dec 2026, §15: calendar A, the accent kept, the small tiles under the name). The start page drawn with the real components, as a private page of pictures (as Phase 1's step 2), on a 360 dp phone in both dresses, light and dark, in English and Italian: §7.12 with the calendar's two proposals (§7.13) side by side, a day with three results and a day opened, free play under way, the streaks running and none; the accent's three tones on its three places (§7.16) beside the page without them. **The owner chooses** the calendar and says yes or no to the accent; the choice is written in §15, and §7.13 and §7.16 become what was chosen.
- [x] **Step 4, the game page** (19 Dec 2026, §15). `:feature:game` for the new modes (§7.14): the page's line, what is hidden by level, the keyboards of the base and advanced levels of Factors, the advanced level's tiles and value, Hard's refusals with their sentences, the question of a number left, the end card's next, the accent on the line of a number found (§7.16); the shared words moved to `:core:designsystem` (§7.15). Tests from states in the three scripts at the three levels, with `assertAccessible()` and `walkPage()`, a nine-letter numeral and a row of Factors' advanced level whole on a 320 dp phone; `GameViewModelTest` through Hard, leaving and what comes next; the screenshots looked at.
- [x] **Step 5, the start page, and version 1.10.0** (19 Dec 2026, §15). `:feature:home` (§7.12, §7.13 as chosen): today's card with its streaks and its button, the calendar and its days, free play, Hard; the change of day seen live; the provisional page and its tests gone. Tests from states (the three scripts in every state, a month with every result, free play under way, Hard on), the view model through the real engine and Room, midnight passing with the page open; `assertAccessible()`, `walkPage()`, the three languages; the screenshots looked at, and the README's start page picture copied again (§15, 19 Dec 2026, «The README»). `thatsthenumber.versionName` to 1.10.0, the version's `CHANGELOG.md` section, and the README's features and roadmap.

**Acceptance:**
- [ ] A missed day caught up from the calendar without mending the streak: a test through the start page's view model, Room and the real engine (the day before yesterday missed, yesterday caught up and found, today found: a streak of one); then on a phone.
- [ ] A free game at each level of each script, played to its end from the start page: nine games through the view models and Room; then on a phone.
- [ ] Hard in each script: a row refused with its sentence, the same row played without Hard; a number never left without a row to play (step 1's test over every pool).
- [ ] Midnight with the start page open: today's card, the calendar and the streaks turn to the new day without a touch (a test with the ticker); then on a phone.
- [ ] At twice the text size and on an open foldable nothing is cut, on the start page and on the game page at every level; a nine-letter numeral's row and a row of Factors' advanced level are whole on a 320 dp phone.
- [ ] On a phone: the start page through a day and across midnight, a game of every level, TalkBack across the calendar. The owner's, on CI's APK of 1.10.0.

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
- [x] **11. Hard in Digits and Numerals** (§4.4): offered only if the test finds no dead end. **Answered by reasoning and measured, to be confirmed** (Phase 2's planning, §15, 19 Dec 2026): there is no dead end in any script, because the hidden number always keeps every requirement Hard makes and is always well written; `tools/measure/levels.py` finds two legal rows at the least, in every pool. What Hard costs a good player: a tenth of an attempt, and two pools where a number can slip out of reach (three five-letter numerals of 389 in four attempts; 156 of Factors' advanced 1855 in eight). Proposal: Hard in all three scripts and at every level, its line saying what it asks and nothing about its cost; the test over every pool written in step 1. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken, Hard in all three scripts and at every level.
- [ ] **12. A daily reminder**, as the twin's. Proposal: none.
- [x] **13. What is a contract, and from when.** Closed by the owner (§15, 18 Dec 2026, «The versions from 1.0»), who took the proposals and then moved the versions: the version is bumped at every phase, and a tag is pushed only when the owner asks, as an ordinary release (`release.yml` unchanged); the database is a contract from 1.0.0, every change with its migration and its test, so that a phone that follows the versions never loses a game; the daily's orders, the grids and the problems may still change until 1.90.0, where they are pinned for good, a version that changes one saying so in its `CHANGELOG.md` section, and a game already played keeps its number because the number is stored with it.
- [x] **14. Factors' daily below 100 000** (§4.9, §6.1). Closed by the owner (§15, 18 Dec 2026, «The cap confirmed»): the hidden number below 100 000, 803 numbers, the attempts still free to be any five primes. It takes the place of "without the cap", which the owner had taken with Open 7's other proposals before the real order showed what it hides (3 637 933 on the first day, up to 6 436 343).
- [x] **15. The twin's grid tile, beside this one.** Closed by the owner (§15, 18 Dec 2026, «Phase 1, step 2: the board»): this game stays as §7.2 says, and the twin is corrected in its own repository at a pause in its development. Found while this game's tile was built from the twin's (§15, «Phase 1, step 2: the board»): the twin's grid tile gives its layer's corner in pixels where its plan says a share of the side, so on a phone its "round" large tile is a square with a wide corner and its marked square a sharper one than its typed tile, more so the larger the tile and the denser the screen; on a small tile the two nearly agree, and its shared picture is as its plan says. Here the tile follows the plan's words (22% and 50%), and the board's pictures, drawn before this was found, showed the twin's slip on the large tiles. Proposal: this game stays as §7.2 says, and the twin is corrected in its own repository when the owner asks; the alternative is to give this tile the twin's drawing as it is on a phone, which no plan describes.
- [x] **16. Where the app wears the viola** (§7.10). The mark has it and no page does. Proposal, for the planning session of the phase that draws the start page (Phase 2): as the twin wears its own colour, on three things and on no other without the owner's word: the start page's button while today's number is to play or to take up, the line a number found is greeted with, and a milestone the moment it is reached. Its tones, one for a light page and one for a dark one, are to be drawn and measured, each pinned by `ContrastTest`, not guessed from the mark's. **Measured** (Phase 2's planning, 19 Dec 2026, §7.16, `tools/measure/accent.py`): `#7833B1` on a light page, a button's ground and a line's ink (white 7.2:1, 5.6:1 on every light ground); on a dark page `#914ACF` for a button (white 5.1:1, 3.2:1 from its card) and `#C198F0` for a line (5.3:1). On today's card of three scripts the button is the one button under the rows, naming the script to play next (§7.12). Proposal: as written; the owner sees it on step 3's board before it is built. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken, the viola on those three things and its tones as measured (§7.16); the owner sees them on step 3's board before they are built.
- [x] **17. The levels' pools** (§4.13, §6.6; VISION §9 made exact). Proposal: Factors, four primes to 11 (70 numbers) / the daily's / six primes to 47 below 100 000 (1855), the daily's cap kept at the advanced level so its numbers stay readable; Digits, the three-digit multiples of 9, 11, 7 and 13 / the seven families of the week / the four-digit multiples of 7 and 13 and the primes, the families that cannot be told by the digits; Numerals, four letters / the daily's / **eight and nine letters**, where the vision says "eight and more": at nine a tile is already about 21 dp on a 320 dp phone, ten letters leave 18. The alternatives: the advanced level of Digits as the weekend's two families alone (13 and the primes); Numerals' advanced level eight letters alone (a tile about 24 dp on a 320 dp phone). **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken (§4.13, §6.6).
- [x] **18. The attempts by level** (§4.9's levels table). Proposal: every level keeps one attempt at least beyond the most a good player needs, as the daily does: six everywhere in Factors and Digits but **eight at Factors' advanced level** (the solver needs seven for 23 numbers of 1855), four everywhere in Numerals but **five at four letters** (the solver needs four for two numbers of 215). To be felt on a phone, and free to change until 1.90.0. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken, eight attempts at Factors' advanced level and five at four letters, the rest as the daily's.
- [x] **19. The advanced level of Factors: rows below 100 000 too** (§4.13, §7.14). Its rows are any six primes to 47, up to 10 779 215 329, and the value's column would take the room of the tiles (about 22 dp on a 320 dp phone). Proposal: a prime that would carry the row past 100 000, with the tiles still to come at their smallest, is quiet, as a full row's keys are: the row can only be a number the game can hide, its value never longer than five digits, and a tile about 33 dp on a 320 dp phone. It changes nothing of the base and intermediate levels, nor the daily, whose rows stay any five primes (Open 14). The alternative: rows free at every level, the tiles small. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken, the quiet keys at the advanced level alone.
- [x] **20. How free play draws** (§4.14). Proposal: the n-th free game of a script at a level hides the n-th number of the level's own frozen order (Digits' families in turn), the same on every phone, none again before the level's pool is spent; one free game under way a script, taken up whatever its level; a new number leaves the one under way, at once when no row was played, after the question on its own page when one was, counted then as missed (the twin's, which its owner chose on 13 Nov 2026). The alternative: the player chooses the family in Digits' free play. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken (§4.14).
- [x] **21. Where Hard is switched until the settings page exists** (§4.4, §7.12). Settings are Phase 4's, and §11 gives Hard to Phase 2. Proposal: one switch for every script and mode at the foot of the start page, with its line, as the twin had it in its Phase 4; Phase 4's planning says whether it then moves to Settings alone, as the twin's owner chose for the twin on 14 Dec 2026. The alternative: Hard waits for the settings page, and Phase 2 builds only its rule. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2's open questions answered»): the proposal taken, the switch at the foot of the start page; Phase 4's planning says where it goes then.
- [x] **22. The small tiles of today's rows** (§7.12, found on step 3's board). §7.12 puts each row's tiles in small, 18 dp, at the row's start. On a 360 dp phone today's card leaves a row 288 dp: seven tiles take 144, and the script's name breaks in the middle of the word ("Fact / ors", "Num / erals" in a day opened), its line one word a line. Proposal: the tiles under the script's name and its line, at the row's start edge; the row stays one button of 64 dp at least, and TalkBack hears the same sentence. The alternative: the tiles at the row's start, smaller than the twin's 18 dp, the name and its line in the room left. **Closed by the owner** (§15, 19 Dec 2026, «Phase 2, step 3: the board»): the proposal taken (§7.12).
- [x] **23. Factors' advanced grid on a short page** (§7.14, found by step 4's tests). Eight rows of tiles 39 dp wide, with four rows of keys, ask about 745 dp of page on a 360 dp phone: on a 360 × 640 phone, and on a 360 × 800 one once its bars take their room, the page scrolls to its last rows, the row being typed kept in sight (§7.3: down, a tile is never shrunk under 44 dp; these tiles are under it already, set by the row's width). On a 411 × 891 phone it fits. Proposal: keep §7.3's rule, so the tiles are the same size on every page of the game, and look at it on the owner's phone in the trial; the other way is to let the rows shrink down to the room they have (about 26 dp on a 360 × 640 phone, smaller than the 320 dp phone's 32.5 across). **Closed by the owner** (§15, 19 Dec 2026, «Open 23 closed»): the rule kept; the page scrolls on a short phone, and the tiles are the same size on every page of the game.

- [x] **24. What the daily is, from now** (§15, 19 Dec 2026, «The daily changes»). The owner chose Target and Riddle on the prototype. Proposal, as the prototype plays them: **two games a day, each at the three levels**, the same for everyone at each level and changing at local midnight (six numbers a day); the start page shows today's two games, each opening at the player's level (a setting, Medium until changed) with the day's other levels one touch away; the archive and its calendar as now, a day marked per game; free play as now, without end at a chosen level; **the streak per game**, a day counting when its daily was won at any level on its own date. The alternative: one daily per game, at one level for everyone, and the levels in free play only. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **25. Target's rules** (the prototype's «Bersaglio», whose levels the owner found right). Proposal, as the prototype: a target and a few numbers; two numbers and one of the four operations make a new number in their place; each number is used once, not all are needed; a result is always whole and above zero (a subtraction and a division are taken the larger first; a division that is not exact, or a subtraction that makes zero, is said and costs nothing); undo and start again at any time; **a help** that shows the next step of a shortest way from where the player stands, a game won with help counting for the streak and marked; giving up shows a shortest way. Base: four numbers from 1 to 9, + − ×, a target from 11 to 60 reached in two steps and never in one; Intermediate: four numbers from 1 to 10 and one of 10, 15, 20, 25, the four operations, a target from 40 to 200 reached in three steps and never in fewer; Advanced: four numbers from 1 to 10 and two of 25, 50, 75, 100, a target from 101 to 999 reached in three or four steps and never in fewer (`tools/measure/prototype.mjs`: 84% in three, 16% in four). No score beyond the steps taken; the end card shows a shortest way and the target's card. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **26. The Riddle's levels, harder** (the owner: «Quelli di Indovinello un po semplici»). The first version was easy for a reason that can be counted: at its base level the number was between 1 and 50 with six attempts, and six directions alone find any of 63 numbers, so the clues were never needed. Proposal, the prototype's second version (`tools/measure/prototype.mjs`, 300 games a level, a reasoner who keeps every clue and direction and plays the middle number still standing): **Base**, 1 to 100, six attempts, two clues at the start and four more, simple clues (even or odd, a multiple of 3, 5 or 10, the last digit, the tens, the sum of the digits, above or below a round number): 3.04 attempts on average, 4 at the most, the directions alone winning 46% of the games; **Intermediate**, 1 to 200, five attempts, one clue at the start, adding primes, squares, the multiples to 12, a palindrome, digits all different: 3.64, 5 at the most, the directions alone 15%; **Advanced**, 100 to 999, five attempts, one clue, adding the count of divisors, cubes, triangular numbers and what a number is not a multiple of, typed on a keypad with the range left in view, since a board of 900 numbers does not fit a page: 3.99, 5 at the most, 4%. At every level all the clues together leave one number only, so a game is never lost by chance; a person needs more attempts than the reasoner. On the board a number the directions have ruled out is greyed and a row of ten wholly ruled out is folded away; a number can be crossed out by hand. To be felt on the prototype before it is taken. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **27. The three scripts leave the game** (the owner: «Delle tre scritture non mi manca niente, possono restare fuori dal gioco»). What follows, proposed: **Bridge leaves the road** (it is the three scripts at once); **Count leaves the road**, since Target is Count made the daily; Line moves up to 1.70.0, and the last phase, everything as one app, becomes 1.80.0. Rule stays, its planning saying how it differs from the Riddle (a hidden rule answered yes or no, then an exam, against a hidden number). Slide's Lenses keep the Roman numerals and binary as a way to write a tile, and the number's card keeps a number's numeral and binary form as facts about it. The launcher mark, 2 and 3 with the 6 they make, stays: it is Target's gesture now. The game's line, *That's The Number*, stays the line every number found or built is greeted with. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **28. What is built, and the versions.** No version was released and no tag pushed, so no phone holds a game to keep. Proposal: the building sessions take away what was the scripts' (the scripts, families, numerals, pools and orders of the daily, the marks and the keys' marks, the keyboards, the grid, Hard's rules, `MeasuresTest`'s pools, `tools/reference/`'s daily and free orders and `tools/measure/`'s scripts that measure them, kept in the history) and keep the rest: the build, CI and the keys; the design system (the tile and the key as pieces to play with, the accent, the words' shape); the shell; the data's shape (a game and its moves, saved one by one and played again to take it up), the settings, the ticker, the injected clock; the start page, the calendar, the archive, the streak, free play's draw. **The database's version 1 is rewritten in place**, since Open 13 makes it a contract from the first release and none was made; a phone with the trial's APK is uninstalled first. **The version starts again from 1.0.0**: 1.0.0 and 1.10.0 were never released, their `CHANGELOG.md` sections are rewritten for what the new phases bring, and until then `thatsthenumber.versionName` stays 1.10.0 (a version code that went down would not install over the trial's APK). **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **29. Hard.** Proposal: Hard leaves both games; the three levels carry the difficulty. The alternatives: Target's Hard asks for every number to be used; the Riddle's Hard greys nothing on the board. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **30. The names and the subtitle.** Proposal: **Target / Bersaglio / Diana**, **Riddle / Indovinello / Adivinanza**; the subtitle, «One number a day. Three ways to write it.», no longer true, becomes **«A number to build, a number to find.» / «Un numero da costruire, uno da trovare.» / «Un número que construir, otro que encontrar.»** **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **31. How the change is made.** Proposal: once Open 24 to 30 are answered, a planning session that builds nothing rewrites VISION §1, §2, §5, §6, §8 and §9 for the new daily, for the owner's approval, and this plan's §2, §4 to §7 and §11 to the detail Phase 1 had, with the measures in `tools/measure/` and the reference values in `tools/reference/`; its PR changes the documents only. Then the building sessions, one step each, starting from the domain. The prototype stays in `tools/prototype/` as the rules' first form, never shipped and never read by the build. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.

- [ ] **32. A prototype before each game is planned** (§15, 19 Dec 2026, «Open 24 to 31 closed»). The daily's first rules looked right on paper and a solver's figures, and only the hand found them hard and dry; the prototype settled in a day what the plan had not. Proposal: Slide, the Lattice, Rule and Line are each played by the owner on a prototype page (as `tools/prototype/`) before their phase's planning session, and their levels are taken from what the owner felt, with the measures beside it.
- [ ] **33. Slide's Lenses** (VISION §8). They were the same game written in another script (exponents, binary, Roman numerals), a mode that belonged with the three scripts. Proposal: Lenses leave; Slide keeps the classic with its milestones, the Problems and the Game of the day, which have the precise goals the owner asks for.
- [ ] **34. Rule beside the Riddle** (VISION §8). Both hide something on a board of numbers to be found by asking: the Riddle a number, Rule a property (a yes or a no for each number tried, then an exam). Proposal: Rule stays on the road, and its prototype (Open 32) says whether it plays as a game of its own; if it plays as the Riddle again, it leaves, and the road ends a phase sooner.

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

### 19 Dec 2026 — Phase 2 planned (owner: "Pianifica la Fase 2")

- **Asked**: Phase 2's planning session (How it is made), which builds nothing: the start page, the archive and free play, brought to Phase 1's detail.
- **Read first**: VISION §6 to §11, this plan, the code as Phase 1 left it (the engine, `GameRepository`, the schema's columns that Phase 1 left for Phase 2, the shell and its provisional page), and the twin's plan and strings where the two games do the same thing: its start page, its archive and calendar, its free play with a word left, its Hard, its practice, its accent (the twin's log of 12 and 13 Nov and of 14 and 17 Dec 2026). Where the twin's owner already chose, the same choice is proposed here, so that who plays both is at home in both (§7.1); each such proposal says it is the twin's.
- **Measured** (§4.9's levels table, `tools/measure/levels.py`): every pool of the proposed levels, with `MeasuresTest`'s solver (its daily figures are found again to the hundredth) and the same solver held to Hard's rule. Two levels would have no spare attempt with the daily's count (Factors' advanced, Numerals' four letters): Open 18. Hard is never a dead end, by reasoning (the hidden number keeps every requirement) and by the measure (two legal rows at the least): Open 11. Numerals at ten letters takes 2.02 attempts, so its advanced level is bounded by the page and not by the game: Open 17. The value of a row of six primes to 47 can have eleven digits: Open 19.
- **Measured** (§7.16, `tools/measure/accent.py`): the viola's three tones for Open 16, within a tenth of the twin's mora's measures.
- **Written**: §4.3 (the mode `FREE`, the level, Hard, a free number left), §4.4 (Hard's rule, its refusals, when it is chosen), §4.8 (the streak), §4.12 (Phase 2's cases), §4.13 (the levels), §4.14 (free play), §4.15 (the archive, the calendar and practice), §5 (what Phase 2 writes: no migration, the schema stays version 1; the repository's new calls; the settings' keys), §6.6 (the levels' pools and free orders, with `tools/reference/free.py`), §7.12 to §7.16 (the start page, the calendar's two proposals for a board, the game page's new modes, the words in three languages, the accent), §11 (five steps and the acceptance), Open 17 to 21 and what Open 11 and 16 now say.
- **Decided here, as the plan's to decide** (no game, rule or fact in them): the free orders' seeds (§6.6); the level stored as 1, 2, 3 and a daily's as NULL; a free game left stored as `lost` with attempts left (the twin's); the words two features share in `:core:designsystem` (§7.15), which step 4 of Phase 1 left to this phase; nothing moving on the start page when it is drawn (§7.5's rule, which the twin's start page did not keep).
- **Not decided here**: the calendar, A or B (§7.13), which the owner chooses on step 3's board, as the marks were chosen.
- **Asked before step 1**: Open 11 and 16 to 21, each with its proposal.

### 19 Dec 2026 — Phase 2's open questions answered (owner: "Accetto le tue proposte")

- **Asked**: Open 11 and 16 to 21, each with its proposal and its alternative, at the end of Phase 2's planning (the entry above).
- **Answered**: every proposal taken as written. Open 11, Hard in all three scripts and at every level; Open 16, the viola on the start page's one button, the line a number found is greeted with and a milestone reached, in §7.16's tones; Open 17, the levels' pools of §4.13 and §6.6; Open 18, eight attempts at Factors' advanced level and five in Numerals at four letters; Open 19, the rows of Factors' advanced level below 100 000, a key that would carry a row past it quiet; Open 20, free play's frozen order by level, one game under way a script, a number left after a row counted as missed; Open 21, Hard's switch at the foot of the start page until Phase 4's planning says otherwise.
- **Written**: the seven questions closed; the plan's sentences that said "if it is taken" now say what is (§4.4, §4.12, §4.13, §4.14, §6.6, §7.10, §7.12, §7.14, §7.16, §11). No pool, seed, count or tone changed, so `tools/reference/free.py`, `tools/measure/levels.py` and `tools/measure/accent.py` print what they printed.
- **Still the owner's**: the calendar, A or B (§7.13), on step 3's board, where the viola's tones are seen too before they are built.
- **Next**: Phase 2's step 1, the domain (§11).

### 19 Dec 2026 — Phase 2, step 1: the domain (owner: "Costruisci il passo 1 della Fase 2")

- **Built**: in `:core:model`, `Level`, `GameMode.FREE`, `GameSetup`'s `level` and `hard` (a daily is refused any level but the intermediate, a free game any date), `GameState.left`, Hard's two refusals `MustBeAt(position, tile)` and `MustHold(tile, times)`. In `:core:domain`: `level/` (`Levels`, `ScriptLevel`, `FreePool`, `FreePlay`), `game/Hard`, `Game.leave` and `Game.resume(setup, rows, left)`, `daily/` (`CountedGame`, `DayResult`, `Streaks`, `ArchiveMonth` with `ArchiveDay`, `DayPlace`, `ScriptDay`). Nothing of it is on a page: the app is as it was.
- **Tested**: 222 tests in `:core:domain` (69 more than Phase 1 left) and 10 in `:core:model`, all on the JVM. Every value `tools/reference/free.py` prints is pinned (`Reference.kt`: each level's pools with their family, seed, count, ends, first five numbers and checksum; the first eight free games of every script at every level); every number of every level's pool found by its own row; `MeasuresTest` on every pool of every level, as it comes and held to Hard's rule, its counts, averages, the most a number took, the numbers beyond the attempts given and the fewest rows Hard left (two) pinned against §4.9's levels table, **every figure found again to the hundredth**; the hidden number passing Hard after any first row of its pool, over every pool of every level (about ten million rows, six seconds); every Phase 2 case of §4.12 named in a test (`HardTest`, `LevelsTest`, `FreePlayTest`, `GameTest`, `StreaksTest`, `ArchiveMonthTest`). The daily's values did not move: `DailiesTest`, `PoolsTest` and `MeasuresTest`'s daily lines are as they were.
- **Nothing recorded was changed.** What the plan left to the step that builds, written here so that the next steps find it:
  - **`Levels.of(script, level)` answers a `ScriptLevel`**: the keys, the tiles (a range: Numerals' lengths), the attempts, the pools (`FreePool`, in Digits one a family in the week's order) and `rowsBelow`, the bound of Factors' advanced level. Its pools are computed when first asked for. `NumberScript.of(setup)` is the level's script; `NumberScript.daily(script)` is the intermediate one, and Factors' is still `FactorsScript.DAILY`.
  - **Open 19's quiet key is the script's**: `FactorsScript(keys, rowsBelow)` lets a row be typed only while its product, times the smallest key for each place left, is below the bound (`allows`), and its `type` leaves the row as it was otherwise, as a full row's keys are. A row past the bound given to `Game.play` could not have been typed, and is an error, as a tile that is not a key is; `Game.start` refuses a hidden number that is not a row of its level.
  - **Hard's places are counted from 0**, left to right in the row as it is arranged; its symbols are said in ascending order, which is every script's keys' order (the primes, 0 to 9, the letters by their place in IVXLCDM). `Game.resume` does not ask a saved row again whether it kept Hard's rule, as it does not ask whether it is well written.
  - **A day's counted game is `CountedGame`** (its script, date, the date it was begun on, its status and its rows' count), from which `result` (`DayResult`), `caughtUp` (begun after its date, with a row played) and `counts` (won and begun on its date) follow. `Streaks.current` and `ArchiveMonth.of` take a list of them; step 2's `month(month)` gives them from Room. A day opened late with no row played is not caught up: nothing was played.
  - **`ArchiveMonth`** gives every day of the month with its place (`BEFORE_FIRST`, `PAST`, `TODAY`, `AHEAD`), its number and, on a playable day, the three scripts' results; the month before and after, null at the archive's ends; and the counts of §7.15's sentence (`found`, `missed`, `caughtUp` among the finished, and `underWay`). With the clock set before the first daily the archive is the first daily's month, nothing in it playable.
  - **Outside the domain, only what the build asks**: `Stored` writes `GameMode.FREE` as `free`, the name §5 gives it (`StoredTest` pins it); `GameRepository` refuses to read a free game until step 2 keeps its level; the game page writes nothing for Hard's refusals until step 4 gives them their sentences, and nothing begins a game in Hard before then.
- **Next**: step 2, the data (§11).

### 19 Dec 2026 — Phase 2, step 2: the data (owner: "Procedi con il passo 2")

- **Built**, in `:core:data`: `GameRepository`'s `freeGame` (`Free.UnderWay`, `Free.Begun`), `newFreeGame` (`NewFree.Drawn`, `NewFree.Tried`), `leave`, `practiceGame`, `takeUp`, `month`, and beside them `counted(from, to)`, `freeUnderWay()` and `latestFreeScript()`; a game read back with its level, Hard and, for a free game lost with attempts left, as left; `SavedGame.practice`. `Stored`'s level, 1, 2 or 3 in the database and `base`, `intermediate`, `advanced` in the settings under `level_factors`, `level_digits`, `level_numerals`. `UserSettings.levels` (with `level(script)`) and `hard`, read and written by `SettingsRepository` (`setLevel`, `setHard`). **The schema is still version 1**: no entity changed, `SchemaTest`'s hash is the one committed, and a file of 1.0.0 with a daily in it is opened, read as the intermediate level without Hard, played on to its end and found in its month.
- **Tested**, on Robolectric (55 tests in `:core:data`, 19 more): a free game at each level of each script begun, played to its end and the next drawn as the n-th after it; one free game under way a script, whatever the level asked; the same n drawn once by eight touches at once, for `freeGame` and for `newFreeGame`; an untried free game giving way and its number coming again; a tried one asked about (`Tried`), left, read back as left, and counted for the next n; a daily never left, nor a free game with no row; a daily kept as lost with attempts left, and a free game kept without its level, read as errors; a practice replay numbered 1 then 2, with the counted game's number, taken up while under way, refused for a day with no result (none, opened, under way) and allowed for a day missed; a past date's counted game begun from the archive and stored as caught up, and not counted once found; the month's flow as a day is opened, played and found; Hard written into an untried game and not into a tried one; the acceptance's case through Room (the day before yesterday missed, yesterday caught up and found, today found: a streak of one); the settings' levels and Hard kept, and a name not known or a value of another kind read as nothing chosen.
- **Nothing recorded was changed.** What the plan left to the step that builds:
  - **Hard is given to the calls, not read by the repository**: `freeGame`, `newFreeGame`, `practiceGame` and `takeUp` take `hard`, the setting as the page has it; `GameRepository` keeps what was chosen for each game and never reads the settings file. `dailyGame` begins a game without Hard, and the page that opens it calls `takeUp` (§4.4), as for any game.
  - **The streaks read `counted(from, to)`**, not `month`: a run can reach back past the first of the month. A counted game is read with its rows' count alone, by one query, without being played again.
  - **The start page's two other needs are here already** (§7.12): every script's free game under way (`freeUnderWay`) and the script of the free game begun last (`latestFreeScript`).
  - **A replay is a daily** (`mode` `daily`, its date, `level` NULL, `practice` 1, 2…), so it is read as one; its Hard is its own; the counted game's `startedOn` and result are untouched by it.
  - **A setting of the wrong kind is nothing chosen**: every key is read by its value's type, so a string under `hard`, or a boolean under `theme`, reads as the default instead of stopping the app (§5, "a setting is never a reason to stop").
- **Next**: step 3, the board (§11), where the owner chooses the calendar and sees the accent.

### 19 Dec 2026 — Phase 2, step 3: the board drawn (owner: "Costruisci il passo 3 della Fase 2")

- **The board** (a private page shown to the owner, not committed, as Phase 1's): the start page of §7.12 drawn in Compose on a 360 dp phone by the game's own parts (`GameTile`, the two dresses, the type), in Vivid and Paper, light and dark, in English and Italian, from one day computed by the engine: Thursday 14 January 2027, daily #28, its three numbers from `Dailies`, a month of every kind of day through `ArchiveMonth`, the streaks through `Streaks.current` (Factors 9, Digits 1, Numerals 0). Drawn: the whole page with the calendar's two proposals side by side (§7.13: A with a day opened, B on Factors); the morning (three to play, no streak, Hard on), the evening (the three over, no button); A with no day opened and B on Digits; free play under way and with none; Hard on; the accent on today's button and on the line a number found is greeted with (the real end card, its line coloured for the board alone), beside the same without it (§7.16). The milestone, the accent's third place, is Phase 3's and has no page yet.
- **Found by the board**: §7.12's small tiles at a row's start do not fit a 360 dp phone (Open 22, with its proposal); the board's other pictures draw them under the name.
- **Noted for the phone**: at 9 dp, on a dark page, calendar A's found mark keeps its rim (§7.2) and stays a filled square, the not played one an outline: told apart, the smallest mark of the game. A day's cell is about 45 dp in A (the card's inner margin narrow so that three marks fit), 54 dp high; in B a square.
- **Not kept in the code**: the board's generator (as Phase 1's) and the line's colour on the end card, which step 4 builds.
- **Asked**: the calendar, A or B (Claude's recommendation: A); the accent, yes or no (recommended: yes, as §7.16 measured it); Open 22. Step 3 is ticked, and §7.12, §7.13 and §7.16 written as chosen, when the owner answers.

### 19 Dec 2026 — Phase 2, step 3: the board (owner, the board seen: "A, si, si")

- **Asked**, at the foot of the board (the entry above): the calendar, A or B; the accent, yes or no; Open 22.
- **Answered**: **calendar A**, three marks a day, a day touched opening under the month (Claude's recommendation), over B, a script at a time; **the accent kept**, the viola on today's button and on the line a number found is greeted with, in §7.16's tones, and on a milestone when Phase 3 draws one; **Open 22's proposal taken**, the small tiles of today's rows under the script's name and its line.
- **Written**: §7.12 (the row: name, line, then the tiles), §7.13 (A as chosen, the cell's measure as the board drew it, B as not taken, the smallest mark left for the phone), §7.16 (where its tones live in the code), Open 22 closed, step 3 ticked.
- **Built**: the accent's tones in `:core:designsystem` (`theme/Accent.kt`: `AccentColors`, `Accent`, `accentOn`, `accent()`, `accentButtonColors()`, the twin's shape), as Phase 1's step 2 put the chosen marks there; `ContrastTest` pins each pair on every ground of both dresses, light and dark, and the dark button 3:1 from its card. Nothing draws them yet: the end card's line is step 4's, today's button step 5's.
- **Next**: step 4, the game page (§11).

### 19 Dec 2026 — Phase 2, step 4: the game page (owner: "Procedi con il passo 4")

- **Built**, in `:feature:game` (§7.14): the page's line (a free game's script and level, a practice's "· practice", "· Hard"); what is hidden by level (`HiddenUi.Factors(level, below)`: "Four primes." at the base level, Phase 1's sentence at the intermediate, "Six primes. A number below 100,000." at the advanced); the keyboards by level (`keyboardOf`: as few rows as five keys a row allow, so Factors has one row at the base level and three at the advanced, and the others keep theirs), and the keyboard's room counted from its rows (`keyboardHeight`); the values' column as wide as 99,999 at the advanced level (`widestValue`, the bound less one); Hard's refusals with their sentences (`RefusalUi.MustBeAt`, `MustHold`: an ordinal word from a list a tile's word, "factor" in Factors; plurals for a symbol held too few times), and Factors' refusal line in Hard; the question of a free number left, in the keyboard's place and with its room (`LeaveQuestion`; "Keep playing" in outline, "Leave it" in ink), asked once and kept in the page's saved state; the end card's "Left after %1$d attempts of %2$d", the practice's line, and what comes next in ink (`inkButtonColors()`, new in `:core:designsystem`: on the game page the dress's primary is worn nowhere); the line of a number found in the viola (`accent().ink`). The view model writes Hard into a game not yet tried as it is opened (`takeUp`), leaves a free number on the player's yes, and begins what comes next with the settings as they are then (`practiceGame`, `newFreeGame` at the script's level; a free number under way elsewhere opens with its question). The shell's `GameKey(gameId, askToLeave)`, and the next game takes the finished one's place on the back stack.
- **Moved** (§7.15): the games' names, the levels' names, the families' sentences and what is hidden, with `numberFormat()`, to `:core:designsystem` (`words/Words.kt`, `res/values*/words.xml`), read by the game page and the provisional start page. A day's states stay in `:app` until step 5 takes the provisional page away.
- **Written** in the three languages, each read again in its own: §7.15's sentences of the page's line, Hard, leaving, a number left and what comes next. Italian and Spanish have the ordinals by gender ("il primo fattore", "la prima cifra"; "el primer factor", "la primera letra").
- **Measured** by `GameScreenTest`, from the grid as it is laid out: Factors' advanced level, a tile of 39 dp on a 360 dp phone and 32.5 on a 320 dp one (estimated 39 and 33); a nine-letter numeral, 25 and 22.25 (estimated 25 and 21). Every key keeps 48 dp, fifteen of them on the 320 dp phone, and the rows are whole there. **Found**: the advanced level's eight rows do not fit a short page with their keys, and the page scrolls (Open 23, asked).
- **Tested**: `GameUiStateTest` (the levels' keyboards, what is hidden, the values' column, the quiet primes past the bound, Hard's refusals in the three scripts, what comes next, the question only for a free number under way with a row, a number left); `GameViewModelTest` (Hard taken up and its refusals through the engine and Room, a game begun keeping its rule, the question asked, kept through a turn of the phone and answered, a number left, a day played again as practice twice, another free number at the level set now); `GameScreenTest` (the base and advanced levels, a nine-letter numeral and a row of the advanced level on a 320 dp phone, Hard's sentences, the question, a number left, a practice, in the three languages, dark, at twice the text size and on an open foldable), with `assertAccessible()` and `walkPage()`. 445 tests, none failing; lint as before; the screenshots looked at.
- **Next**: step 5, the start page (§11).

### 19 Dec 2026 — Open 23 closed (owner: "Tengo la regola")

- **Asked**: Open 23, found by step 4's tests: Factors' advanced level, eight rows of tiles 39 dp wide with four rows of keys, scrolls on a short page; keep §7.3's rule, or let the rows shrink to the room they have.
- **Answered**: **the rule kept**, the proposal. Down, a tile is never shrunk under 44 dp, and these tiles, set by the row's width, are not shrunk at all: on a short phone the page scrolls to its last rows, the row being typed kept in sight. Nothing in the code changes.
- **Written**: Open 23 closed, §7.14's line on it, the State. Nothing of Phase 2 waits for an answer.
- **Next**: step 5, the start page (§11).

### 19 Dec 2026 — Phase 2, step 5: the start page, and version 1.10.0 (owner: "Procedi con il passo 5")

- **Built**, `:feature:home` (§7.12, §7.13 A): the page from one state, `HomeUiState.of(date, counted, settings, freeUnderWay, latestFree, month, opened)`, so a test draws any moment of it without a database. The name, the subtitle and today's long date; today's card with its line ("· Hard" while a number of today is not yet begun), its three rows (`DayRow`: the script's name, what is hidden in short, the number's tiles in small under them at 18 dp, how it stands and a chevron; one sentence for TalkBack, the whole row a button), its one button in the viola (the first under way, else the first to play) or the day's last line, and the streaks under a hairline (three numbers over their scripts, each read "Factors: 8 days"; not a button). The calendar: the month and its two arrows (none at the archive's ends), the weekdays from the locale's first, the days a seventh of the column marked as dense targets, three 9 dp marks a day drawn with the game's own `MarkSample` and an outline for a day not played, the dot of a day caught up, today ringed, the days before the first and ahead faint and without a touch, a day touched opening under the month with its three rows and "Play", "Take up" or "See", the month's sentence and the key. A month turned slides; the day opened opens in place; a fade under reduced motion; nothing moves when the page is drawn. Free play: the scripts as segments, the chosen one's levels as choice rows (the level kept at a touch), "Play a number", or with a number under way its sentence, "Take up your number" and "A new number, at …"; the script shown first is the one with a number under way, else the latest played, else Factors, kept across a game. Hard, the last row, the whole row the switch's target. Every button but today's in ink.
- **Taken into `:core:designsystem`**: the twin's `ChoiceSegments`, and `ChoiceRow` (a radio in the page's ink, a choice's name and its line).
- **The view model**: one flow from the ticker's date, every counted game from the first daily to today (the streaks reach back past a month, and any month of the archive is drawn without asking again), the settings, the free games under way and the latest free script; the month and the day opened kept in the saved state. A daily opened for the date the page showed when it was touched; "Play a number" draws through `newFreeGame` (a number never tried gives way, and comes again as the same number), "A new number" over a number with rows opens it with the question (`GameKey(id, askToLeave = true)`), "Take up" through `freeGame`. One game opened at a time.
- **A free number begun and never tried** is not shown as under way: "Play a number" draws it again at the level chosen, the same number when the level is the same. Its sentence ("2 attempts of 6 used") is a number with a row's, as §4.14 has a number "tried".
- **Changed on seeing the pictures**: a day opened took the card's highest ground, the very ground of a missed mark, and on it the 7th's missed Digits vanished; it takes the ground one step down, the panel's under the month (§7.13 written so).
- **Taken away**: the provisional page, its view model and their tests, and `:app`'s daily states in the three languages (`:app` keeps the launcher's name). Phase 1's acceptance from the start page moved to `HomeViewModelTest`, played through the engine and the repository as the game page plays it: a feature never reads another.
- **Written** in the three languages, each in its own: §7.15's words of the start page, with plurals wherever a count appears (the month's found and missed each their own, so Italian and Spanish agree "1 trovato, 2 mancati"), and what TalkBack hears of a row, a day and a streak.
- **Tested**: `HomeUiStateTest` (8: the three scripts in every state, the button, Hard's line, the streaks and their foot, a month with every result, a day opened and the days that never open, a date before the first daily, free play under way and the script shown first); `HomeViewModelTest` (14, through the real engine, Room and the settings' file: Phase 1's acceptance from the start page; a game opened and not tried still to play; midnight passing with the page open, the card, the calendar and the streaks the new day's; a day caught up, its day's result and no streak's; **Phase 2's acceptance**: a missed day caught up without mending the streak, a streak of one, and nine free games, one each level of each script, played to their end; the calendar turned, a day opened and closed and both kept through the saved state; a free number drawn, taken up and asked over; Hard kept and said); `HomeScreenTest` (18: every touch, each row's and each day's sentence, December's days before the first, in Italian and Spanish, dark, at twice the text size, on a 320 dp phone and on an open foldable, with `assertAccessible()` and `walkPage()`). 468 tests, none failing; lint as before (six notices of newer versions); no forbidden permission; the screenshots looked at.
- **Acceptance** (§11): the tests' halves of the first, second and fourth lines are met (above), and the third's and the fifth's by steps 1 and 4; every line that asks for a phone stays open for the owner, on CI's APK of 1.10.0.
- **Version 1.10.0**: `thatsthenumber.versionName`, `CHANGELOG.md`'s section (the lines kept under Unreleased since step 4 folded in), the README's status, features, roadmap and project structure, and its start page picture copied again from `HomeScreenTest`'s, scaled to 786 by 1704. No tag is pushed: the owner asks.
- **Next**: the owner's trial on a phone of 1.0.0 and 1.10.0; then Phase 3's planning session, when the owner asks for it.

### 19 Dec 2026 — The daily changes: Target and Riddle (owner: "So provando il gioco ma vedo che è troppo difficile e non appassiona. Indovinare un numero non è entusiasmante. Inoltre sono numeri difficili e complessi da calcolare. Non sempre c'è un obiettivo, e quando c'è è complesso: es. Un multiplo di 13 in 4 numeri. Penso dobbiamo rivedere le regole del gioco. Gli obiettivi devono essere precisi ei livelli più semplici, altrimenti ci si annoia subito ed è anche un po' frustrante."; then, the prototype tried: "Ho provato un po' le tue proposte e sono ottime. 1. Tutti e due i giochi mi fanno venire voglia di giocare. 2. I livelli di Bersagli mi sembrano giusti. Quelli di Indovinello un po semplici. 3. Delle tre scrittura non mi manca niente, possono restare fuori dal gioco.")

- **What the trial found**, read by Claude in three causes. A number has no meaning a word has, so marks given tile by tile treat its digits as letters and leave out the one thing that makes it a number, being greater or smaller, which the plan made a hint that costs an attempt (§4.5). The arithmetic is the player's: five primes multiplied in the head in Factors, a four-digit multiple of 13 found unaided in Digits, and a row outside the family refused. And the goal is vague (Factors and Numerals ask for "a number") or a constraint more than an aim (Digits). §4.9's figures did not show it: they are a solver's, for whom each attempt costs nothing.
- **Three ways were proposed**: A, the game kept and made kind (the direction free at every row, an arrow on every digit, the family a clue and never a refusal, smaller numbers); B, a target to build from a few numbers with the four operations (VISION §8's Count, brought to the centre); C, a riddle, a number found with a new clue at every attempt missed. Claude advised B, and a prototype before any decision on paper.
- **The prototype** (`tools/prototype/index.html`, one page in Italian, played in a browser; the private page the owner played it on is not the repository's): B as «Bersaglio» and C as «Indovinello», three levels each, a game of the day the same for everyone and free games, the number's card at the end. Target's puzzles are drawn from the numbers, checked to need the level's steps and no fewer by a search that also gives the help and the shortest way; the Riddle's clues are chosen from what is true of the number, from the broad to the sharp, so that all of them together leave it alone.
- **The owner's verdict**: both games make one want to play; Target's levels are right; the Riddle's are a little easy; the three scripts are not missed and can leave the game. So **the daily becomes Target and Riddle, and the three scripts leave it**: the vision's §5, §6, §8 and §9 no longer describe the plan, and VISION.md says so at its head until it is rewritten (Open 31).
- **The Riddle made harder**, on the same day, as a second version of the prototype (Open 26): its first base level, 1 to 50 in six attempts, could be won on the directions alone every time (six of them find any of 63 numbers); the second widens the ranges, takes an attempt away at the upper levels and types the advanced level's three digits on a keypad, so that the directions alone win 46%, 15% and 4% of the games (`tools/measure/prototype.mjs`).
- **Open**: 24 to 31, each with its proposal: the daily's shape, Target's rules, the Riddle's levels, what follows from the scripts leaving (Bridge and Count off the road), what is built and the versions, Hard, the names and the subtitle, how the change is made.
- **Not changed**: the code, the README and `CHANGELOG.md`, which still describe the three scripts; they change with the building sessions.
- **Next**: the owner's answers to Open 24 to 31, with the Riddle's second version felt on the prototype; then the planning session of Open 31.

### 19 Dec 2026 — Open 24 to 31 closed, and the later games kept (owner: "Ok a tutte le tue proposte. In planning attuale sono previsti anche giochi tipo 1024, sudoku o altro? Se si quelli li vorrei tenere ma dammi la tua opinione.")

- **Open 24 to 31 closed**: every proposal taken. The daily is Target and Riddle, each at the three levels (24); Target's rules and levels as the prototype's (25); the Riddle's second version (26); Bridge and Count leave the road, Line becomes 1.70.0 and everything as one app 1.80.0, the mark stays (27); what was the scripts' is taken away, the database's version 1 rewritten in place and the version started again from 1.0.0 (28); no Hard (29); the names Target / Bersaglio / Diana and Riddle / Indovinello / Adivinanza, the subtitle «A number to build, a number to find.» (30); a planning session rewrites the vision and this plan before anything is built (31). §11's table and the vision are rewritten by that session, not here.
- **The later games stay**, as the owner wishes: Slide (the sliding game of merging tiles, VISION §8, 1.40.0), the Lattice (the grid of a number's divisors, 1.50.0), Rule (1.60.0) and Line (1.70.0). Claude's opinion, asked with it: Slide is the strongest of them, a proven pleasure with precise goals in its Problems and its milestones; the Lattice is the app's own and its ladder starts gently (the grid of 8, four by four, a simple chain), but its sign of "divides" asks for care at the upper levels; Rule is the nearest to the Riddle and must show it is a game of its own; Line is light and quick. What the trial taught is that a game is judged by the hand: so Open 32 (a prototype before each game is planned), 33 (Slide's Lenses leave with the scripts) and 34 (Rule beside the Riddle), each with its proposal.
- **Next**: the owner's answers to Open 32 to 34; the planning session of Open 31, when the owner asks for it.
