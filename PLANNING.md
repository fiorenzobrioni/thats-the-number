# That's The Number — Technical Planning

> Companion to [VISION.md](VISION.md). This document defines the architecture, the design of the game engines, the numbers and how they are made, the look of the game, and the delivery phases.
> It is written to be read by humans and by Claude Code.
>
> Keep the phase checklists up to date: tick the boxes as work is merged, and record every decision and deviation with its reason in §15's log. How the log is written and archived is in How it is made, below.

---

## How it is made (19 Dec 2026, as the family's)

- **This file** is the living plan: the architecture and the rules the code keeps (§1 to §10, §12 to §14: living, changed in place with the code, never archived), the phases still open (§11), what is open (§15, Open), and the log of the current period (§15, after Open). New decisions are written **at the end of the log**, one `###` section per intervention, with who asked and the date.
- **`docs/planning/NN-<period>.md`** are the closed periods of the log, with the phases and the parts of the plan they closed, **frozen**: never edited. A decision that changes an archived one is written here, naming the file and the entry it changes. To find a section cited by name or date, grep this file first, then `docs/planning/README.md`, the index of every archived heading and dated entry with its file and line, and read from that line; never load an archive whole. **Archive** when the log passes ~80 KB or at a release, whichever first, then run `python3 tools/planning_index.py` (`--check` tells if the index is behind). The first archive, `01-2026-12-18-to-19.md`, holds the first plan, the three scripts, and its log.
- **`docs/adr/`** keeps what was decided before this plan (the foundations, the design language). From here on a decision is written in §15's log.
- **`tools/measure/`** holds the scripts behind every figure this plan quotes. A figure that changes is measured again there, not corrected by hand. **`tools/reference/`** holds the plan's rules written a second time, in Python, where the engine's tests need values to be checked against. **`tools/prototype/`** holds the pages the owner played the rules on before they were planned: never shipped, never read by the build.
- **A phase is planned before it is built** (the owner, §15, 18 Dec 2026, «Phase 1 in detail», in the archive), and **a game is played on a prototype before its phase is planned** (Open 32). The phases are built in separate sessions, and a session knows only what the repository says. So a phase opens with a session that builds nothing: it reads this plan, the vision and the code as they are, brings the phase's part of §4 to §7 to the detail Phase 1 has (the rules with their names, the tables, the pages, the sentences in the three languages, the steps and their acceptance), measures what can be measured, and asks the owner what is open, each question with a proposal. Its PR changes the documents and `tools/` only. The building sessions follow, one step each.

## State

- **Released**: nothing yet.
- **Done**: Phase 0, the foundations (17 Dec 2026, ADR 0001 and 0002): the build, the design system, CI, the debug key and the release key (pinned).
- **Left**: the first daily, the three scripts (Factors, Digits, Numerals), planned on 18 Dec 2026 and built as 1.0.0 and 1.10.0 on 18 and 19 Dec 2026, never released. Trying them, the owner found them too hard and not engaging, and chose on a prototype two games in their place (§15, 19 Dec 2026, «The daily changes», in the archive). Their plan and log are archived (`docs/planning/01-2026-12-18-to-19.md`); their code was taken away by Phase 1's steps (§11), the last of it, the start page, by step 6, which set the version to 1.0.0.
- **Chosen and drawn, ahead of its phase**: the launcher mark (19 Dec 2026, §7.10): the product, 2 and 3 with the 6 they make, now Target's gesture; and the app's colour, the pavone, a peacock blue, on the icon and inside the app (20 Dec 2026, §7.10, §7.13): the viola first chosen, seen on the owner's phone beside the twin's berry, stood too near it (§15, 20 Dec 2026, «The app's colour: the pavone»).
- **Planned**: the new daily, **Target** and **Riddle**, each at three levels, six puzzles a day, as Phase 1, version 1.0.0, now 0.10.0 (§15, 19 Dec 2026, «The new daily planned»): the engines (§4.1 to §4.6), the streak and a day's result (§4.8, §4.13), the measures (§4.9), the data (§5), the seeds and the pool (§6), the pages (§7), six steps (§11). The vision is rewritten for it and approved by the owner. The later games are on the road to 1.70.0, each played on a prototype before it is planned (Open 32).
- **Approved**: the vision, rewritten for the new daily, and Open 35 to 40, every proposal taken (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»).
- **Built**: Phase 1's step 1, the domain (§15, 19 Dec 2026, «Phase 1, step 1: the domain»): Target and Riddle, their levels, generators and pool, the daily's six puzzles, free play, the streak and the calendar's month, every value of the reference and every figure of §4.9 pinned in a test. Step 2, the data (§15, 19 Dec 2026, «Phase 1, step 2: the data»): version 1 of the database written anew for the two games, `GameRepository`, `Stored`, the settings with the two levels. The scripts' domain and data are taken away; their two pages are out of the build, their sources waiting for steps 4 and 6, and the app opens on a page that says the new daily is being built (Open 41).
- **Built and seen**: step 3, the board, its four questions answered (§15, 19 Dec 2026, «Phase 1, step 3: the board»).
- **Built**: step 4, Target's page (§15, 19 Dec 2026, «Phase 1, step 4: Target's page»): `:feature:game` back in the build with Target's page, its view model and its end card; the provisional page opens today's Target at each level. The scripts' page, keyboards, grid and marks are taken away, and the last of the scripts' types with them.
- **Built**: step 5, the Riddle's page (§15, 19 Dec 2026, «Phase 1, step 5: the Riddle's page»): its state, view model, board, keypad and end card, on the pieces the two pages now share; the clues' sentences in the three languages; the provisional page opens today's Riddle at each level too.
- **Built**: step 6, the start page, and version 1.0.0, now 0.10.0 (§15, 19 Dec 2026, «Phase 1, step 6: the start page, and version 1.0.0»; §15, 20 Dec 2026, «The versions: 0.x until the first release»): `:feature:home` back in the build for the two games, today's card, the streaks, the calendar with two marks a day, free play; the provisional page taken away; `CHANGELOG.md`'s 1.0.0 written anew, its 1.10.0 taken away; the README's description, features, roadmap and pictures. **Phase 1 is built.**
- **Planned**: Phase 2, What a game leaves, version 0.20.0 (§15, 20 Dec 2026, «Phase 2 planned»): the number's card (§4.7), the statistics, the longest streak and the milestones (§4.8), the Notebook (§4.14), the backup file (§4.15), sharing (§4.16), version 2 of the database (§5), the notes (§6.4), the pages (§7.15 to §7.19), eight steps (§11). Its measure found the Riddle's base level hiding 18 numbers (§4.9, Open 53). **Answered**: Open 8 and 47 to 53, every proposal taken (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»).
- **Accepted**: Phase 1, on the owner's phone (§11; §15, 20 Dec 2026, «Phase 1 accepted»). **Nothing is published until the owner decides to**: every phase is a 0.x version, and the first release on GitHub is 1.0.0, whichever phase it comes after (§11; §15, 20 Dec 2026, «The versions: 0.x until the first release»); the log is archived at it (How it is made).
- **Mended**: the Riddle's base level, the owner's B (§15, 20 Dec 2026, «The Riddle's base level mended: B»): five attempts, and "not a multiple" and "a prime or not" among its clues; 98 numbers hidden where it hid 18.
- **Answered**: Open 55, the Notebook's milestone at ninety numbers, reached at every level (§15, 20 Dec 2026, «Open 55 closed: ninety numbers»).
- **Built**: Phase 2's step 1, the domain (§15, 20 Dec 2026, «Phase 2, step 1: the domain»): the number's card, the statistics, the longest streak, the milestones, the Notebook, the backup file's frame and the share text, every fact of the card from 1 to 9999 pinned against `tools/reference/facts.py`.
- **Built**: Phase 2's step 2, the data (§15, 20 Dec 2026, «Phase 2, step 2: the data»): version 2 of the database with the milestones and the first migration, the milestones unlocked as a game ends, the counted games read back, the backup's copy, check and restore.
- **Drawn**: Phase 2's step 3, the board (§15, 20 Dec 2026, «Phase 2, step 3: the board drawn»), a private page for the owner; Open 56 and 57 asked.
- **Seen**: the board, approved by the owner with Open 56 and 57's proposals (§15, 20 Dec 2026, «Phase 2, step 3: the board»).
- **Built**: Phase 2's step 4, the notes (§15, 20 Dec 2026, «Phase 2, step 4: the notes written», «Phase 2, step 4: the notes read»), fifty in the three languages, each with its source read, every one read and kept by the owner.
- **Built**: Phase 2's step 5, the end page (§15, 20 Dec 2026, «Phase 2, step 5: the end page»): the number's card under the end card with its note, the milestone said, "Share the result" with its sheet, the picture and the text.
- **Built**: Phase 2's step 6, the Notebook (§15, 20 Dec 2026, «Phase 2, step 6: the Notebook»): `:feature:notebook` with its hundreds, its lenses, a number found by typing it and the number opened with its card; the start page's card that opens it.
- **Built**: Phase 2's step 7, the progress page (§15, 20 Dec 2026, «Phase 2, step 7: the progress page»): `:feature:progress` with the streaks, a game's statistics at a level and the milestones; the start page's streaks made its door.
- **Built**: Phase 2's step 8, Your data, and version 0.20.0 (§15, 20 Dec 2026, «Phase 2, step 8: Your data, and version 0.20.0»): `:feature:settings` with its first page, the copy saved and brought back; `CHANGELOG.md`'s 0.20.0, the README's features, roadmap and pictures. **Phase 2 is built.**
- **Next**: Phase 2's acceptance on the owner's phone (§11), on CI's APK of 0.20.0; then Phase 3 is planned in a session of its own.

---

## 1. Tech stack

The family's, as ADR 0001 records it, at its versions of 17 Dec 2026.

| Concern | Choice |
|---|---|
| Language and build | Kotlin 2.4 (AGP 9's built-in Kotlin), Gradle 9.9, AGP 9.5, the version catalog and the convention plugins (`thatsthenumber.*`); Java 21 |
| SDK levels | `minSdk 34`, `targetSdk 37`, `compileSdk 37` |
| UI | Jetpack Compose, stable Material 3 in the family's design language (ADR 0002), edge-to-edge; the game's own tiles, keyboards, motion and feedback (§7) |
| Architecture | MVVM with unidirectional data flow; coroutines and `Flow`; Hilt |
| Persistence | Room for the games, their moves and the milestones, the Notebook and the statistics read from the games (schema exported, every migration tested); DataStore (Preferences) for the settings |
| The numbers | Computed in `:core:domain` from their rules: the daily's puzzles and free play's, from a seed or a frozen pool (§4.5, §6). The notes, the Lattice's grids and Slide's problems ship as small files written by scripts in `tools/` (Python, as the family's) |
| Serialization | kotlinx.serialization: the navigation routes and the backup file |
| Background | Nothing but the home-screen card's change of day (Phase 3, §8): one inexact, non-wakeup alarm at midnight while a card is placed, as the twin's. A daily reminder, if the owner wants one, is one inexact alarm a day, as the twin's (Open 12) |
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
│   ├── domain/             # Pure Kotlin: Target and Riddle, their generators, the daily, the levels and
│   │                       #   free play, the number's facts, streaks, statistics, milestones, the share
│   │                       #   text, the backup format; later the engines of Slide, the Lattice and Rule
│   ├── data/               # Room, DataStore, repositories exposing Flow; the readers of the shipped files
│   ├── designsystem/       # The theme, and the game's own tiles, keys and boards
│   └── testing/            # Shared test helpers
├── feature/
│   ├── home/               # The start page: today's two games, the calendar, free play, the other games
│   ├── game/               # Target's page and Riddle's page, the end card
│   ├── notebook/           # The numbers met and their cards
│   ├── progress/           # Statistics, streaks, milestones
│   ├── settings/           # Your data (Phase 2); settings and licences (Phase 3)
│   ├── onboarding/         # First run and the guided first game
│   ├── slide/              # Phase 4
│   └── lattice/            # Phase 5; then rule and line, each with its phase
├── widget/                 # Phase 3: the home-screen card «Today's numbers» (§8)
├── tools/
│   ├── draw_launcher_icon.py   # The launcher mark's three layers (§7.10)
│   ├── planning_index.py   # The index of this plan's archive (How it is made)
│   ├── measure/            # The scripts behind this plan's figures
│   ├── prototype/          # The pages the owner played the rules on before they were planned
│   └── reference/          # The plan's rules in Python, for the engine's tests to be pinned against
└── docs/
    ├── adr/                # What was decided before this plan
    ├── planning/           # The plan's archive, frozen, and its index
    └── screenshots/        # The README's pictures
```

A module joins the build with its first code (ADR 0001). Features depend on `core:*`, never on each other. `:core:domain` stays pure: every rule of every game is tested on the JVM without Android.

## 3. Architecture overview

- **One engine per game, one shape for all.** A game in `:core:domain` is an immutable state and a function from a state and a move to the next state or a refusal. The view model holds the state, the page draws it, Room stores the puzzle and the moves and never the state: a game taken up again is its moves played anew.
- **Two games of the day, one frame.** Target and Riddle (§4.2, §4.3) are two engines with their own moves and pages, under one frame: the kind of game, its level, its mode (a day's or free), its status, the daily's date and the archive, free play's count, the streak, the start page's rows and the calendar's marks. A game added to the day later would be one more kind in that frame, not a new frame.
- **A puzzle is made, then kept.** The generators (§4.2, §4.3, §6) make a puzzle from a seed: a day's from its date, a free game's from its count. The puzzle is stored with its game (§5), so a game already begun is never changed by a generator that changes before the app is whole (Phase 8; Open 13).
- **The number's facts are a pure function** of the number (§4.7), shared by the end card, the Notebook and every later game.
- **The clock is injected.** Nothing reads the system's date but one class; the daily, the streak and the archive are tested at midnight, across a change of time zone and with the clock set back.

---

## 4. The game engines (core design)

Everything in this section is `:core:domain`, pure Kotlin, and every rule is named in a test. The rules were played first on the prototype (`tools/prototype/index.html`, §15, 19 Dec 2026, «The daily changes») and are written here exactly; where the two differ, this section is the rule. `tools/reference/games.py` follows §4.2, §4.3, §4.5, §4.6 and §6 in Python and prints what the tests pin (`Reference.kt`): when the two disagree the plan is read again, and neither is corrected to agree with the other.

### 4.1 Two games, three levels

- `GameKind` (`TARGET`, `RIDDLE`, `:core:model`) names a game of the day; `Level` (`BASE`, `INTERMEDIATE`, `ADVANCED`) a level; `GameMode` (`DAILY`, `FREE`) where its puzzle comes from. A day has **six puzzles**, each game at each level, the same for everyone (Open 24).
- **The level is the player's, one for each game** (`UserSettings.levels`, §5), the intermediate until changed, and the same for the day's game and free play (Open 37). The day's other levels are one touch away on the game page (§7.3, §7.4); a level chosen there is kept.
- **A game** is a puzzle, the moves played on it, and a status: `PLAYING`, `WON` or `LOST` (Target given up; Riddle's attempts spent; a free game left, §4.4). In the engine a number is an `Int`: Target's largest, 100 × 75 × 10⁴, is 75 000 000; a product is checked, never trusted, and an arithmetic past `Int` throws.

### 4.2 Target

**The puzzle** (`TargetPuzzle`): the numbers, in the order they are shown, and the target.

**The table** is the numbers in play, in their order: at the start the puzzle's numbers; after each step the result stands in the place of the second number touched, and the first leaves.

**A step** (`TargetStep(first, operation, second)`): two places on the table and an `Operation` (`PLUS`, `MINUS`, `TIMES`, `DIVIDED`). The two numbers are taken **the larger first** for a subtraction and a division, whichever was touched first. `Target.play(state, step)` answers the next state, or a refusal that costs nothing:

| Refusal | When | What the page says (§7.9) |
|---|---|---|
| `SamePlace` | the two places are one | nothing: the page cannot send it; the engine refuses it all the same |
| `NotAtThisLevel` | the operation is not the level's (÷ at the base level) | nothing: the page has no such key |
| `MakesZero` | a subtraction of two equal numbers | "That would make zero." |
| `NotWhole` | a division that is not exact | "%1$s ÷ %2$s is not a whole number." |
| `Finished` | the game is over | nothing |

A step that multiplies or divides by 1 is played: it changes nothing but the count of numbers, and refusing it would teach nothing.

**Won** the moment a result equals the target. **A table of one number** that is not the target is a game still under way: the page says so (§7.9), and the player undoes a step, starts again or gives up. **Undo** takes the last step away; **start again** takes them all; neither is a move that is stored (§5: the steps stored are the table's line, and undo deletes the last). **Give up** ends the game `LOST`.

**The help** (`Target.help(state)`): the first step of a shortest way from the table as it stands, or `Unreachable` when none reaches the target. It does not play the step; it is counted (`helps`), and a game won with help is marked (the streak counts it, §4.8; the statistics and the Notebook mark it, Phase 2).

**The search** (`Solver.shortest(numbers, target, most, operations)`), which gives the help, checks a puzzle and shows a shortest way at the end. It is written so that two implementations find the same way: the numbers in ascending order; depth by depth from 1 to the fewer of `most` and the count less one (a target already on the table is a way of no steps); at each depth, depth first over the pairs of places `i < j` in order, the smaller number `numbers[i]` and the larger `numbers[j]`, and for each pair the level's operations in the order + − × ÷, a multiplication or division by 1 skipped, a subtraction of equals and an inexact division skipped; a result equal to the target is the way; otherwise, with depth left, the rest and the result in ascending order are searched one depth down, unless the same list was already searched at the same depth in this pass (a set of the lists searched, kept for one depth's pass). The first way found is the way. A step of a way is written with its larger number first ("7 × 8 = 56").

**The levels** (`TargetLevel`; Open 25, the prototype's, which the owner found right):

| Level | Numbers | Operations | Target | Its shortest way |
|---|---|---|---|---|
| Base | four, each from 1 to 9 | + − × | from 11 to 60, not one of the numbers | two steps, never one |
| Intermediate | four from 1 to 10, and one of 10, 15, 20, 25 | + − × ÷ | from 40 to 200, not one of the numbers | three steps, never fewer |
| Advanced | four from 1 to 10, and two of 25, 50, 75, 100 | + − × ÷ | from 101 to 999, not one of the numbers | three or four steps, never fewer |

**The base level is a pool**: every four numbers from 1 to 9 (repeats allowed, ascending) with every target from 11 to 60 that is not one of them, reached in two steps and not in one: **6334 puzzles** (`tools/reference/games.py`), ordered by the numbers and then the target, and taken in a frozen order (§6.2). Computed at the first ask and kept, as the first plan's pools were; it takes a search of depth two on 24 750 pairs.

**The intermediate and advanced levels are generated** from a seed (§6.1) by `TargetGenerator`, drawing until a draw passes, every draw from the same `SeededRandom` in this order:

1. the small numbers, each `low + nextInt(high − low + 1)`, then put in ascending order;
2. the big numbers: the level's list shuffled (§4.5's Fisher–Yates), the first ones taken, then put in ascending order; the puzzle's numbers are the small ones, then the big;
3. the order of a chain: the puzzle's numbers shuffled;
4. the chain's length: `fewest + nextInt(longest − fewest + 1)` (three; three or four);
5. the chain: the last number of the order is the first value; for each step, the next number taken from the end, an operation drawn among the level's (`nextInt(count)`), and the value and that number joined by it, the larger first; the draw fails at a multiplication or division by 1, a subtraction of equals, an inexact division or a result below 2.

The draw passes when the chain's value is in the level's targets, is not one of the numbers, and no way of fewer steps than the level's fewest reaches it (`shortest(numbers, value, fewest − 1)` finds none). The puzzle is the numbers, in their ascending order as drawn, and the value. Measured (§4.9): 14.8 draws on average at the intermediate level, 123 at the most in ten years of days; 10.4 and 89 at the advanced.

### 4.3 Riddle

**The puzzle** (`RiddlePuzzle`): the hidden number and its clues, in the order they are given.

**The levels** (`RiddleLevel`; Open 26, the prototype's second version):

| Level | The range | Attempts | Clues at the start | Clues in all | The clues' tier | How a number is given |
|---|---|---|---|---|---|---|
| Base | 1 to 100 | 5 | 2 | 6 | 0, and `not_multiple` and `prime`, `not_prime` | touched on the board |
| Intermediate | 1 to 200 | 5 | 1 | 5 | 1 | touched on the board |
| Advanced | 100 to 999 | 5 | 1 | 5 | 2 | typed |

**The clues** (`Clue`), in the catalog's order, which breaks every tie below. A clue is stored by its id (§5) and read back by it; its sentence is §7.9's. A clue of a tier is given at that level and the ones above it; **the base level also gives `not_multiple:k` and `prime` or `not_prime`** (`Clues.givenAt`; the owner, Open 53 and 54, 20 Dec 2026): with its tier's clues alone only 18 numbers, all multiples of 3, had six clues to give, and with these 98 of the 100 have. The intermediate level is as it was.

| Id | Tier | Group | True of x when | Given when n |
|---|---|---|---|---|
| `even`, `odd` | 0 | parity | x has n's parity | always |
| `multiple:k`, k = 3, 4, …, 12 | 0 for 3, 5, 10; 1 for the others | multiple | k divides x | k divides n |
| `not_multiple:k`, k = 3, 4, 5 | 2 | multiple | k does not divide x | k does not divide n |
| `digits:d` | 0 | digits | x has d digits | always |
| `last:d` | 0 | last | x ≥ 10 and its last digit is d | n ≥ 10 |
| `tens:d` | 0 | tens | x ≥ 10 and its tens digit is d | n ≥ 10 |
| `hundreds:d` | 1 | hundreds | x ≥ 100 and its hundreds digit is d | n ≥ 100 |
| `sum:s` | 0 | sum | x ≥ 10 and its digits add up to s | n ≥ 10 |
| `below:v`, `above:v`, v every multiple of 10 strictly between the range's ends | 0 | bound | x < v; x > v | n < v; n > v |
| `prime`, `not_prime` | 1 | prime | x is prime, or not, as n | always |
| `square` | 1 | square | x > 1 is a square | n is |
| `cube` | 2 | cube | x > 1 is a cube | n is |
| `divisors:d` | 2 | divisors | x has d divisors | always |
| `triangular` | 2 | triangular | x is 1 + 2 + … + k for some k | n is |
| `palindrome` | 1 | palindrome | x ≥ 10 reads the same both ways | n is |
| `distinct`, `repeated` | 1 | distinct | x ≥ 10 has its digits all different, or not, as n | n ≥ 10 |

A riddle is given at most two clues of the group multiple and one of every other group.

**The generator** (`RiddleGenerator`), from a seed (§6.1), drawing until a draw passes:

1. the hidden number `n = low + nextInt(high − low + 1)`; the candidates are the whole range;
2. for each clue to give, with `left` clues still to give counting this one: the options are the catalog's clues true of n, not given yet, within their group's limit, that keep fewer candidates than there are; the last clue must keep exactly one, every other at least two and at most 85% (`20 × kept ≤ 17 × candidates`); with no option the draw fails;
3. the options are sorted by how far each is from the ideal, which keeps `candidates^((left − 1)/left)`: the fraction `max(A, B) / min(A, B)` with `A = kept^left` and `B = candidates^(left − 1)`, compared exactly by cross-multiplying (`BigInteger`: the products pass a `Long`), the catalog's order kept among equals; the clue given is the option at `nextInt(min(3, count))`; the candidates become the ones it keeps.

So **all the clues together leave n alone**, and every clue before the last leaves two numbers at least: at every level the last attempt can always be right, whatever was played before. Measured (§4.9): 15.5 draws on average at the base level, 150 at the most in ten years; 1.2 and 1.0 above it.

**A game** (`Riddle.play(state, x)`): an attempt is a number of the range. Refused, costing nothing: a number outside the range (`OutOfRange`; the keypad cannot type one past three digits, and below 100 at the advanced level it is refused); a number already tried (`Tried`); a number the directions already rule out (`RuledOut(bound)`: at or below the highest number found too low, or at or above the lowest found too high). Otherwise the attempt is played: equal to n, the game is won; else its direction is given (`HIGHER`, the number is above it; `LOWER`), and with the attempts spent the game is lost. **The clues shown** are the start's and one more for each attempt missed, up to them all; an ended game shows them all.

**What the board does** is the page's (§7.4): it greys what the directions rule out and folds away a row of ten wholly ruled out, from the state's two bounds (`Riddle.bounds(state)`); a number crossed out by hand is the page's alone, kept in its saved state, never stored.

### 4.4 A game

- `GameSetup`: the kind, the mode, the level, the date and the daily's number for a daily, the puzzle. Whether a daily is the day's counted game or a practice replay is the data's (`practice`, §5), not the engine's.
- `TargetState` and `RiddleState`: the setup, the moves in order (Target's steps on the line, the helps counted; Riddle's attempts), the status. `Target.start(setup)` and `Riddle.start(setup)` are the games not yet played; `resume(setup, moves, helps, left)` plays the moves again and does not ask a saved move again whether it may be played: it could when it was. A move that cannot be played again is an error, never a game made up.
- **A free game left** (§4.6): `leave(state)` ends a free game under way with a move played at least as `LOST`. A daily is never left (`require`); a game with no move gives way instead and leaves no trace. A Target given up is lost too, by the player's own touch, and is no game left.

### 4.5 The daily

- **The first daily is 18 December 2026** (`Dailies.FIRST`, the first plan's, kept: Open 36). A date's `day` is the count of days from it, and the daily's number, shown as #n, is `day + 1`. No date before it can be played.
- **`SeededRandom`** (`daily/`, the first plan's, kept as it is): SplitMix64, its state a `Long` that grows by `0x9E3779B97F4A7C15` at every draw and is mixed into the output; `nextInt(bound)` is the output's high 32 bits times the bound, shifted down by 32; a list is shuffled by Fisher–Yates from the last place down, the place `i` exchanged with the place `nextInt(i + 1)`. Its first values are pinned against the reference.
- **A day's six puzzles**: Target at the base level, the base pool's daily order at `day` modulo its size (§6.2); Target above it and Riddle at every level, the generator's puzzle with the seed `(base << 32) + day`, the base being the level's own (§6.1).
- `Dailies.of(kind, level, date)` gives one setup, `Dailies.on(date)` the six; a date before the first daily has none. The day changes at local midnight; a game begun before midnight stays its own day's and can be finished.
- `DailyCalendar` is the one class that reads the time, from an injected clock and its zone: today's date, today's setups, how long until the next local midnight. The phone's clock is taken at its word: set back, it gives an earlier day's puzzles again, the same as they were.
- **The reference**, `tools/reference/games.py`, prints the six puzzles of seven dates (#1, #2, #3, #14, #15, #366, #1001), each Target with its shortest way and each Riddle with its clues; the tests pin them. The first day:

| #1, Fri 18 Dec 2026 | Target | Riddle |
|---|---|---|
| Base | 3, 6, 7, 7 → 55 (7 × 7 = 49; 49 + 6 = 55) | 33: below 40 · two digits · tens 3 · odd · a multiple of 3 · digits adding up to 6 |
| Intermediate | 5, 5, 5, 7, 15 → 93 (15 + 5 = 20; 20 × 5 = 100; 100 − 7 = 93) | 72: a multiple of 3 · a multiple of 9 · below 90 · even · ends in 2 |
| Advanced | 1, 5, 6, 10, 50, 100 → 271 (50 − 5 = 45; 45 × 6 = 270; 270 + 1 = 271) | 967: above 770 · two divisors · hundreds 9 · ends in 7 · digits adding up to 22 |

### 4.6 Free play

- **The n-th free game of a kind at a level** (`FreePlay.setup(kind, level, n)`), `n` counted from 0: how many free games of the kind at the level the database holds, begun or ended, left ones included. Target's base level takes its free order (§6.2) at `n` modulo its size; the rest take the generator's puzzle with the seed `(base << 32) + n`, the free base being the level's own (§6.1). The same puzzles on every phone and in every version until the app is whole (Phase 8), checked against the reference's first three of every level.
- **One free game under way for each kind**, whatever its level: the start page takes it up. **A new one** at the level chosen: a game with no move gives way at once and leaves no trace (deleted, so its `n` and its puzzle come again); a game with a move opens on its own page with the question "Leave this one?" (§7.5), and on the player's yes is left (§4.4), counted as missed.
- **The end card of a free game** offers "Another one", at the kind's level as it is set now; the new game takes the finished one's place on the back stack, so Back lands on the start page.
- A free game is never a day's: it is in no calendar and no streak. Phase 2 counts it in the statistics, by level.

### 4.7 The number's card (Phase 2; §15, 20 Dec 2026, «Phase 2 planned»)

Every game ends on a number, Target's target or the Riddle's hidden one, and every number has a card (VISION §9). **`NumberCard.of(n)`** (`:core:domain`, `facts/`) is a pure function from a number of 1 or more to what is true of it, **each fact with what shows it true**, so the page says why and never asks to be believed. Exact for any `Int`, a product checked as the engine's are; its tests walk every number from 1 to 9999 (§12), ten times the games' range, so the later games (Slide's tiles, the Lattice's numbers) find it tested.

| Fact (`NumberCard`) | True of n when | What shows it, on the card |
|---|---|---|
| `factors` | always | the primes with their repeats, ascending (`primeFactors`, Phase 1's) |
| `divisors` | always | every divisor, ascending, and their count |
| `aliquot`, `abundance` | always | the sum of the divisors below n; `PERFECT` when it is n, `ABUNDANT` when more, `DEFICIENT` when less |
| `kind` | always | `UNIT` (1), `PRIME` (two divisors), `COMPOSITE` |
| `square` | n = k × k | k |
| `cube` | n = k × k × k | k |
| `triangular` | n = 1 + 2 + … + k | k |
| `fibonacci` | n is in 1, 1, 2, 3, 5, 8…, each the sum of the two before | the two before it (144: 55 and 89) |
| `powerOfTwo` | n = 2^k, k ≥ 1 | k |
| `palindrome` | two digits at least, the same both ways | — |
| `roman` | 1 to 3999 | the standard subtractive numeral (999 is CMXCIX); null past it |
| `binary` | always | its digits |

- **1 is the unit**: one divisor, neither prime nor composite. Every class holds of it trivially (1 × 1, 2⁰, the first triangular number), so its card says it in its own sentence and lists none: saying nothing is never wrong, saying "a cube" of 1 teaches nothing. Phase 1's `Classes.kt` stays the clues' reading (`isSquare(1)` is false there, as §4.3 wants); the card has its own, with no exception but the unit.
- **A prime's abundance is not said**: its divisors below add up to 1, always. Every other card says it (§7.15), 75% of them "deficient": it is the sentence that teaches what the divisors are for.
- **The order on the card**: the kind, then the classes in the table's order (square, cube, triangular, Fibonacci, power of two, palindrome), then the numeral and the binary form, then the note (§6.4), joined by the number.
- **The reference**, `tools/reference/facts.py`, computes every fact a second way (the divisors by trial over every number below, the classes from their sequences) and prints, to 999 and to 9999, how many numbers each fact holds for, the first, and a checksum; and twenty whole cards (1, 2, 6, 12, 28, 36, 60, 64, 144, 360, 496, 729, 945, 997, 999, 1729, 3999, 4096, 6174, 8128). To 999, the unit apart: 168 primes, 30 squares, 8 cubes, 43 triangular numbers, 14 Fibonacci numbers, 9 powers of two, 3 perfect numbers (6, 28, 496), 245 abundant, 99 palindromes; 840 has the most divisors, 32; 888 the longest numeral, DCCCLXXXVIII, twelve letters.
- **What the cards say on the games' numbers** (`tools/measure/notebook.py`, ten years of dailies, §4.9's way): see §4.9's third table.

### 4.8 Streaks, statistics and milestones

- **A day counts for a game's streak** when one of its counted dailies (`practice` 0), **at any level**, was won and begun on its own date (`started_on == daily_date`, §5), help or none (Open 24, 38). A game begun at 23:58 and won at 00:03 counts for its day; a day caught up from the archive never does.
- **The streak** of a game is the run of consecutive days that count, ending today or yesterday. Today still to win (to play, opened, under way, or one level lost with another still to play) leaves the run ending yesterday standing; **today ends it at once only when every level of the day is lost**, not at midnight, and not before: a level lost is a level, and the day has three (Open 38).
- `Streaks.current(kind, days, today)`, from the counted games alone, computed every time and never stored as a counter that could drift. The days are the local dates the games were stored with; a phone carried across a zone or set back is taken at its word.
- **The longest streak** (Phase 2), `Streaks.longest(kind, days)`: the longest run of consecutive days that count, by the same rule, wherever it lies. Computed, never stored.

**The games that count, in Phase 2** (Open 47): a game is **counted** when it is over and is not a practice (`practice` 0): a day's counted game, caught up or not, and a free game, a free game left among them (it is lost, and its number was shown). A game under way is in nothing yet; a practice is in nothing ever (§4.13). The streak reads the dailies alone, as above; the statistics, the Notebook (§4.14) and the milestones read every counted game.

**The statistics** (`Statistics.of(games, kind, level)`, `:core:domain`, `progress/`), for a game at a level, dailies and free games together (Open 47), computed every time from the counted games, never kept as counters:

| Figure | Target | Riddle |
|---|---|---|
| `played`, `won`, the share won | the counted games, the ones won | the same |
| `dailies`, `free` | how many of the played were a day's, how many free | the same |
| The distribution | the games won by the steps on the line when the target came, from the level's fewest to its most (base 2 and 3; intermediate 3 and 4; advanced 3 to 5), and the games not found | the games won by the attempt that found the number, from 1 to the level's attempts (6; 5; 5), and the games not found |
| Counted apart | `withHelp`, the games won with a help; `shortest`, the games won in as few steps as a shortest way of the puzzle (`Solver.shortest`, §4.2), help or none | — |
| The latest | the latest counted game's row of the distribution, lit on the page (§7.17) | the same |

A Target given up and a free game left are "not found"; a Riddle's attempts spent are too.

**The milestones** (VISION §11; Open 49): a closed list in the domain (`Milestone`, `:core:model`; `Milestones`, `:core:domain`, `progress/`), each a predicate over the counted games and **how near it is** (`Nearness(count, target)`), checked in the transaction that ends a game (§5), unlocked once with its instant, **never taken back** (a restore replaces them with the file's, §4.15). Recognition, never a key: nothing is unlocked by one.

| Milestone (stored name) | Reached when | How near |
|---|---|---|
| Seven in a row (`seven_in_a_row`) | a game's streak (§4.8) reaches seven, Target's or the Riddle's | the longer of the two longest streaks, of 7 |
| Both in a day (`both_in_a_day`) | one date's dailies won in both games, at any level, caught up or not | the most games of one date won, of 2 |
| The whole day (`whole_day`) | one date's six dailies won, every level of both games, help or none, caught up or not | the most dailies of one date won, of 6 |
| Ninety numbers (`ninety_numbers`; Open 55) | the Notebook holds 90 numbers (§4.14) | its numbers, of 90 |
| The shortest way (`shortest_way`) | an advanced Target won without help in as few steps as its shortest way | 0 or 1, of 1 |

Measured (`tools/measure/notebook.py`, the base Riddle mended, a player of both games every day): ninety numbers come on the 166th day at the base level alone (the 61st with two free games of each a day), the 59th at the intermediate, the 49th at the advanced, the 18th to one of all six. A hundred would never come at the base level alone, whose two games end on 98 numbers in ten years, 4 and 8 never among them: so ninety (Open 55). "Every number from 1 to 100", which the vision's Notebook invited, is not a milestone: a player of all six days meets the last of them on the 1375th day, nearly four years.

A milestone reached is said on the end card of the game that reached it, in the pavone (§7.13, §7.5), and kept on the progress page with its date (§7.17). The vision's fourth example, "the first 512 tile", is Slide's (Phase 4), added to the list there.

### 4.9 Measures (19 Dec 2026, `tools/measure/daily_games.py`, ten years of days at every level, nothing sampled)

| Game, level | What a puzzle asks | Draws to make one: on average, the most | Days of ten years repeating a puzzle |
|---|---|---|---|
| Target, base | a shortest way of two steps, every day | 1 (a frozen order of 6334) | none |
| Target, intermediate | three steps, every day | 14.8, 123 | 74 |
| Target, advanced | three steps 84% of the days, four 16% | 10.4, 89 | 14 |

Generated as the other two, the base level would repeat a puzzle on 1095 days of ten years: two steps among four numbers from 1 to 9 are few, and so it is a frozen pool, seventeen years long (Open 39).

| Game, level | The reasoner: attempts on average, the most, lost | The directions alone win | Draws: on average, the most | The clues given most |
|---|---|---|---|---|
| Riddle, base | 3.22, 5, none | 29% | 1.4, 8 | not a multiple, the tens, below, the last digit, the sum |
| Riddle, intermediate | 3.63, 5, none | 16% | 1.2, 6 | a multiple, the tens, the last digit, above, the sum |
| Riddle, advanced | 3.94, 5, none | 4% | 1.0, 3 | a multiple, the hundreds, the divisors, the tens, the last digit |

The reasoner keeps every clue shown and every direction given and plays the middle number still standing; a person needs more attempts. "The directions alone" never reads a clue: at 29% the base level's clues are needed seven games in ten, at 4% the advanced level's always. Five attempts at the base level and its two clue kinds more are the owner's choice on the prototype (Open 54): its six attempts, the numbers spread over 1 to 100, let the directions alone win 63%, too simple in the owner's hand, and its 47% before had come from 18 numbers alone (Open 53). The first version of the prototype's base level, 1 to 50 in six attempts, was won by the directions alone every time (six directions find any of 63 numbers): why the owner found it easy (§15, 19 Dec 2026). Target's figures are a search's, not a person's: a person finds a way of more steps more often, and the end card shows the shortest. **These are the owner's to feel on a phone**; a level's numbers may still change until the app is whole (Phase 8; Open 13).

**The numbers the games end on** (20 Dec 2026, `tools/measure/notebook.py`, the same ten years, Phase 2's planning): what the Notebook will hold and what the cards will say. "Nothing past its divisors" is a number of no class of §4.7 (its card says its factors, its divisors and their sum, its numeral and binary form).

| Game, level | Different numbers in ten years | Prime | Square | Triangular | Fibonacci | Palindrome | Abundant | Nothing past its divisors |
|---|---|---|---|---|---|---|---|---|
| Target, base | 50, from 11 to 60 | 23% | 9% | 15% | 9% | 10% | 32% | 44% |
| Target, intermediate | 161, from 40 to 200 | 18% | 5% | 8% | 2% | 10% | 28% | 63% |
| Target, advanced | 808, from 101 to 999 | 13% | 3% | 5% | 1% | 10% | 30% | 71% |
| Riddle, base | 98, from 1 to 100 (never 4 or 8; as Phase 1 built it, 18, Open 53) | 20% | 7% | 13% | 8% | 10% | 19% | 52% |
| Riddle, intermediate | 198, from 3 to 200 | 23% | 7% | 9% | 4% | 10% | 26% | 54% |
| Riddle, advanced | 885, from 100 to 999 | 16% | 2% | 4% | 1% | 11% | 24% | 69% |

**The Riddle's base level hid 18 numbers** and no other, every one a multiple of 3, as Phase 1 built it (§15, Open 53, found by this measure): its six clues had each to keep fewer numbers than the one before, at most 85% of them, the last exactly one, and with the base level's clues only a multiple of 3 between 12 and 60, or 90, had six such clues to give. The reference and the engine agreed, so every test passed. **Mended** by the owner's B (Open 54, §4.3): the figures here are the level mended.

| A player who plays every day | Numbers in the Notebook after 30 days, a year, ten years | A hundred numbers on the day | The first year's games ending on a number already met |
|---|---|---|---|
| Both games, base | 43, 97, 98 | never: 4 and 8 are hidden at no base level (Open 55) | 87% |
| Both games, intermediate (the level until changed) | 48, 183, 198 | 69th | 75% |
| Both games, advanced | 58, 471, 898 | 55th | 35% |
| All six | 138, 589, 997 | 20th | 73% |
| Both at the base level, and two free games of each | 75, 98, 98 | never | 96% |
| Both at the intermediate level, and two free games of each | 111, 197, 198 | 26th | 91% |

Free play draws from the same generators, so it meets the same numbers sooner and no others. A number already met is the rule from the second month: the card is read again, and the Notebook's history line grows (§7.16).

### 4.10 Slide (Phase 4)

- **Classic.** A board of four by four; two tiles to begin; a move slides every tile as far as it goes; two equal tiles that meet merge into their sum, and a tile made by a merge does not merge again in the same move (2 2 2 2 becomes 4 4); after a move that changed the board a new tile enters an empty cell, a 2 nine times in ten, otherwise a 4; the game ends when no move changes the board. The score is the sum of the tiles made.
- **The summit and the milestones** (the owner, §15, 18 Dec 2026, Open 1, in the archive). `tools/measure/slide_reach.py`, four hundred games: at random, 128 is reached in 52% of the games, 256 in 8%, 512 never; keeping the tiles in a corner, 256 in 51% (after about 180 moves), 512 in 3% (about 300 moves), 1024 never. Each tile costs about twice the moves of the one before: 1024 about six hundred, 2048 over a thousand. So the classic greets every power the first time it is reached, and 2048 is its summit, not its win. On three by three 128 is already rare (1%); on five by five a random player reaches 1024 in 23% of the games: four by four is the board, and the other two are not planned.
- **Game of the day.** The new tiles come from the seeded generator, keyed by the date and the move's count: the same moves give the same game on every phone. Its length in moves is to be chosen by playing (Open 9).
- **Problems.** A position, the tiles to come, a goal tile and a count of moves. Where a new tile enters must be known before the move, or it is not a puzzle: the rule that says so is the first thing the prototype settles (Open 9). A problem is kept only when a search finds a solution in exactly its count of moves and none shorter.
- **Lenses leave** (Open 33): a tile is a number. **Signs and Quotients** are prototypes first (VISION §8): nothing is promised.
- Slide is played by the owner on a prototype before its phase is planned (Open 32).

### 4.11 The Lattice (Phase 5; the owner, §15, 18 Dec 2026, Open 2, in the archive)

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
- To be tried on the prototype (Open 10, Open 32): a second sign for two neighbours whose product is N; boxes on the nine-by-nine grid.

### 4.12 Edge cases (all need unit tests)

- **Target's steps**: a subtraction and a division touched smaller first are played larger first; a subtraction of equals refused (`MakesZero`) and an inexact division (`NotWhole`), each costing nothing; ÷ at the base level refused (`NotAtThisLevel`); the same place twice refused; a multiplication and a division by 1 played; a result equal to the target ends the game at once, with numbers left on the table; a table of one number that is not the target stays under way; undo at the start does nothing, and undo after a win is not offered; start again keeps the helps counted; a give up with no step played is lost.
- **Target's search**: a target already on the table is a way of no steps (the generator never makes one); the help from a table that cannot reach the target is `Unreachable`; the help after an undo is the help of the table as it stands; the way found is the same as the reference's for every puzzle the tests pin; the largest product of the advanced level (100 × 75 × 10 × 10 × 10 × 10 = 75 000 000) within `Int`, and an arithmetic that would pass it throws.
- **Target's base pool**: its size (6334), its first puzzle (1, 1, 1, 6 → 12) and its last (9, 9, 9, 9 → 27); every puzzle's shortest way of exactly two steps; the daily order's last day and the first of its second round (day 6334 is day 0's puzzle).
- **Target's generator**: a draw that fails at a ×1, a ÷1, an inexact division, a zero or a result below 2 draws again, and the next draw continues the same sequence; a value that is one of the numbers fails; a value with a shorter way fails; the reference's puzzles of seven dates and the first free games.
- **Riddle's attempts**: a number outside the range (0, 1000, and 99 at the advanced level) refused; a number tried again refused; a number at or past a bound the directions set refused, at the bound and one beyond; the right number on the last attempt won; the attempts spent lost; the clues shown after each miss, never more than the riddle's; an ended game shows them all.
- **Riddle's clues**: every clue of the catalog tested over every number of every range, both ways (true and false), at the ends (1, 9, 10, 99, 100, 999; 1 is neither prime nor a square nor a cube for the catalog, and is triangular); `last`, `tens`, `sum`, `palindrome` and `distinct` never given to a number of one digit; `hundreds` never to one below 100; `below` and `above` strictly inside the range; at most two multiples and one of every other group; every riddle of ten years of every level leaves its number alone and every clue before the last keeps two at least (§12).
- **Riddle's generator**: the exact comparison where two options are equally far from the ideal (the catalog's order kept); a draw with no option draws again; the reference's riddles of seven dates and the first free games.
- **The keypad** (Riddle's advanced level): a 0 first is not typed; a fourth digit is not typed; a number below 100 refused when sent, with what it says; delete at nothing typed does nothing.
- **The daily**: the day's change at midnight with a game open; a time zone crossed; the clock set back; the first daily's date, and the day before it, which has none; the six setups of a date the same at every call and in every order of asking.
- **Free play**: the n-th game of each kind at each level the reference's; a free game left is lost with moves played and is taken up as left; a daily is never left; a game with no move gives way and its puzzle comes again; one free game under way a kind, whatever its level.
- **The streak** (§4.8): a day won at any level counts; a day with one level lost and another won counts; a day with every level lost ends the streak at once; one level lost and two to play keeps yesterday's run; a day caught up from the archive never counts, won or not; a daily begun at 23:58 and won at 00:03 counts for its day; a practice replay won changes nothing; a game won with help counts; the first daily's date, and a run that reaches it.
- **The archive** (§4.13): the first daily's month and today's, and a month asked for outside them brought back; the days before the first daily and after today, not playable; a day with Target won, Riddle lost and a level caught up later; a month across the change of the clocks.
- **Slide**: 2 2 2 2 and 4 2 2 in each direction; a move that changes nothing brings no tile; the same seed and the same moves give the same board.
- **The Lattice**: every shipped grid has one solution (a test solves them all).
- **The number's card** (Phase 2): every fact of every number from 1 to 9999 against the reference's counts and checksums, and twenty cards whole; 1 the unit with no class; 2 a prime, a Fibonacci number (1 + 1) and a power of two; 64 a square, a cube and a power of two; 144 a square and a Fibonacci number (55 + 89); 36 a square and triangular; 6, 28 and 496 perfect, 945 the first odd abundant number; 3999 the last numeral and 4000 none; a number below 1 refused.
- **The statistics**: a practice in nothing; a game under way in nothing; a free game left and a Target given up not found; a daily caught up counted; a Target won after undoing steps counted by the steps on its line; the shortest way at the advanced level of three and of four steps; a level with no game played.
- **The streak's longest**: a run that ends before today and a longer one running; a run broken by a day caught up later; the first daily's date.
- **The milestones**: seven in a row reached at the seventh day and not before, by either game, never by days caught up; both in a day and the whole day reached by a day caught up later, and the whole day with help; the ninetieth number met, at the base level alone too; the shortest way not reached with a help, nor at the intermediate level; a milestone reached once, never again and never taken back by a game that changes nothing.
- **The Notebook**: a number met by a Target and by a Riddle, at two levels, found then missed, once with help (its standing found; its counts each); a practice that changes nothing; a free game left that enters as missed; the latest number when two games end the same day; a page of 901–999 with ninety-nine cells; a number typed that is not met, 0 and 1000 not typed; each lens on the first hundred (25 primes, 9 squares, 3 cubes, 12 triangular, 9 Fibonacci, 6 powers of two, 2 perfect, 22 abundant, 9 palindromes, the unit counted in none: the reference's).
- **The backup**: the round trip of a phone with every kind of game (won, lost, given up, left, with help, under way, caught up, practice) and its milestones; a file that is not JSON, JSON of another app, a newer version, a version 0, a file cut in the middle; a game whose moves cannot be its own, a move after the end, a Target with seven numbers, a Riddle with a clue untrue of its number, two counted games of one day, a practice before its day's game is over, two free games under way of one kind, a daily of a date after the file's, an unknown milestone: each `Damaged`, nothing changed.
- **Sharing**: the text of a Target won with help, given up, free; of a Riddle found at the first attempt and lost; never a numeral of the puzzle in it, nor in the picture.

### 4.13 The archive, the calendar and practice

- **The archive** is every date from the first daily to today: a day's counted game of a kind at a level is begun by `dailyGame(kind, level, date)` (§5) the first time it is opened, with the puzzle `Dailies` gives that date. A game begun on a later date than its own is **caught up** (`started_on > daily_date`): it is the day's result in the calendar, and it never counts for the streak (§4.8), won or not. A date to come is never played: the phone's clock is taken at its word (§4.5).
- **A day's result for a game** (`DayResult`, Open 38) is the best of its three levels' counted games (`practice` 0): **won** if any level was won, then **under way** if any level is, then **lost** if every level opened was lost, else **not played** (never opened, or opened with no move); each with whether it was caught up (won on a later date than its own, or, not won, with every level begun later). The calendar and the start page draw it; the streak reads the games themselves (§4.8).
- **Practice** (VISION §8, "replay a date"): a level of a day whose counted game is over can be played again from its end card, "Play it again, as practice". `practiceGame(kind, level, date)` begins a replay numbered after that level's others (`practice` 1, 2…), with the counted game's own puzzle; a replay not finished is taken up instead. A replay counts nowhere: not in the calendar, the streak, the statistics, the Notebook; its page's line says "practice", and its end card "Practice: the day keeps its first result." and offers another replay.
- **`ArchiveMonth.of(month, results, today)`** (`:core:domain`): a month of the dailies, each day with its two games' results, Target then Riddle, and whether the day is playable (from the first daily to today), today, or ahead; the counts its sentence says (§7.12); the months from the first daily's (December 2026) to today's, a month asked for outside them brought back to the nearest. The week starts on the locale's first day, the page's to say.
- **The day changes live**: the start page collects `DayTicker` (§5) while it is on screen; at midnight today's rows, the calendar's today and the streaks are the new day's, drawn at rest. A game page open at midnight keeps its own day (§4.5).

### 4.14 The Notebook (Phase 2)

The numbers met (VISION §9), **computed from the counted games** (§4.8), never kept apart: a game is its puzzle and its moves, and the Notebook is what they ended on. So nothing can drift, a restore brings it back with the games, and no table is added for it (§5).

- **`Notebook.of(games)`** (`:core:domain`, `notebook/`): one `NotebookEntry` a number, from every counted game: `number`, `firstMet` and `lastMet` (a game's day: a daily's date, a free game's `started_on`), `timesMet`, `found` (won without help), `foundWithHelp` (a Target won with a help), `missed` (lost, given up or left).
- **Its standing** (`NumberStanding`), the best it ever had: `FOUND` when found once without help, else `FOUND_WITH_HELP`, else `MISSED`. The counts are on the number's history line (§7.16).
- **The hundreds**: the Notebook is drawn as the numbers from 1 to 999 in pages of a hundred (1–100, 101–200, … 901–999, ninety-nine cells), each number a cell (Open 48). `Notebook.page(hundred)` gives a page's cells with their standings; `Notebook.latest` the number met last (the latest counted game's, the later id among equals), which the page opens on.
- **Finding a number**: a number typed (one to three digits, no 0 first) is the page of its hundred and that number opened; a number not met says so (§7.16).
- **The facts as a lens** (Open 48): one of the card's facts chosen (`NumberFact`: prime, square, cube, triangular, Fibonacci, power of two, perfect, abundant, palindrome) rings on a page every number it holds for, met or not, and says how many of them are met (`Notebook.lens(fact, hundred)`): the primes from 1 to 100 are 25, standing where the sieve leaves them. Read from `NumberCard`, never written twice.
- A number past 999 (a later game's) gets its hundred's page when one is met; until then the pages stop at 999.

### 4.15 The backup file (Phase 2)

One file of the app's own (VISION §11), JSON through kotlinx.serialization (`BackupCodec`, `:core:domain`, `backup/`), written and read through the Storage Access Framework (§7.18), as the twin's:

- **Its frame**: `format` `thatsthenumber-backup`, `version` 1, `exportedAtMillis`, `zone`, `app` (the version name); a version is raised only for a change an older reader would misread, never for a field added. The file's name: `thatsthenumber-backup-2027-01-14.json`.
- **What it holds**: `settings` (`theme`, `palette`, `font`, `levels` by kind); `games`, each as the database keeps it (§5: `kind`, `mode`, `level`, `dailyDate`, `numbers`, `number`, `clues`, `helps`, `status`, `startedAtMillis`, `startedOn`, `finishedAtMillis`, `left`, `practice`) with its moves in order (`steps` of `first`, `operation`, `second`; `attempts`); `milestones` (`id`, `unlockedAtMillis`). Names are `Stored`'s (§5), dates ISO. The Notebook and the statistics are not in it: they follow from the games.
- **Read whole and checked before anything is written** (`BackupCodec.decode`: `Ok`, `NotABackup`, `TooNew`, `Damaged`; then `BackupRepository.fits`): every game played again by `Target.resume` or `Riddle.resume` into the status it says, a Target given up and a free game left told apart by `left` as the database does, no move after the end; a Target's numbers two to six of 1 to 100 and its target 1 to 999, a Riddle's number in its level's range and its clues ids this version knows, each true of the number; a day's counted game once a kind, level and date, its practices numbered after it and only once it is over; one free game under way a kind; a daily's date from the first daily to the file's own date; a milestone a name this version knows, once. Anything else is `Damaged`, and nothing is changed. The check does not ask a daily's puzzle to be the one `Dailies` gives today: a game keeps the puzzle it was given (§6.3).
- **A restore replaces** what the phone holds, games and milestones in one transaction, then the settings, only after the player's yes (§7.18). It never merges: two phones' games could hold two counted games of one day.

### 4.16 Sharing a result (Phase 2)

Without the number (VISION §11): a picture of the app's own and a line of text, offered on the end card of a counted game, a day's or a free one, never a practice's (Open 50). `ShareText.of(game, words)` (`:core:domain`, `share/`), the words the page's, in the player's language:

- **Target**: "That's The Number · Target #12 · Intermediate", then "Built in 3 steps, with 1 help" (§7.9's words), then a row of the operations played, one a step, in the order of the line: ➕ ✖️ ➖ (➗ for a division). Given up: the first line ends "· X", and no row. A free game: "Target · Free play · Advanced".
- **Riddle**: "That's The Number · Riddle #12 · Base · 3/6", then a row of the attempts: an arrow for each missed one, ⬆️ the number was higher, ⬇️ lower, and 🟦 for the one that found it (the ink blue of the tile, as the twin's right place). Lost: "X/6", and the arrows alone.
- **The picture** (`ResultPicture`, 1080 × 1350, §7.19) draws the same with the game's own pieces, never a numeral of the puzzle: Target's steps as blank tiles joined by their operations' keys, the last result the amber tile; the Riddle's attempts as cells with their arrows, the number found the amber cell.

---

## 5. Data model

### `:core:model` (pure)

`GameKind`, `Level`, `GameMode`, `GameStatus`, `Operation`, `Direction`, the puzzles (`TargetPuzzle`, `RiddlePuzzle`), `GameSetup`, the states, the refusals, `UserSettings` (the appearance and the two levels); from Phase 2 `NumberCard` and its enums (`NumberKind`, `Abundance`, `NumberFact`), `NotebookEntry` and `NumberStanding`, `Milestone`, `Statistics`. The appearance's enums are there already. The three scripts' types are gone: `Script`, `Family` and `Mark` left with step 4, their last user (Open 41).

### Room (`ThatsTheNumberDatabase`, file `thatsthenumber.db`, the name the backup's allowlist already carries; version 1, **rewritten in place** by Phase 1's step 2)

No version was released, so no phone holds a game to keep (Open 28): version 1 is written anew, its schema exported again, and `SchemaTest`'s `COMMITTED` holds the new hash alone. A phone with the trial's APK is uninstalled first (its version code is higher, and its file another schema). **From the first release the database is a contract** (Open 13): every change a migration with its test.

| Table | Columns | Notes |
|---|---|---|
| `games` | `id`, `kind`, `mode`, `level`, `daily_date` (epoch day, for a daily), `numbers` (Target: the puzzle's numbers in the order shown, with a space between; NULL for Riddle), `number` (Target's target, Riddle's hidden number), `clues` (Riddle: the clue ids in the order given, with a space between; NULL for Target), `helps` (Target: how many; 0 for Riddle), `status`, `started_at`, `started_on` (the local date it was started on, an epoch day), `finished_at`, `left` (1 for a free game left, §4.4), `practice` (0 for the counted game; 1, 2… for a finished day's replays) | The puzzle is stored with its game, so a game already begun keeps its puzzle if a generator changes before the app is whole (Phase 8; Open 13). A day's counted game is one per kind, level and date: a unique index on `(kind, level, daily_date, practice)` |
| `steps` | `game_id`, `position`, `first`, `operation`, `second` (Target: the places on the table as it stood, and the operation) | Cascade on the game's delete. The line as it stands: undo deletes the last, start again all of them |
| `attempts` | `game_id`, `position`, `value` (Riddle) | Cascade on the game's delete |

**A free game left** is `status` `lost` with `left` 1: a column of its own (0 or 1), since a Target given up is lost too and the moves cannot tell the two apart. A free game that gives way untried is deleted (it has no move).

`GameRepository`: `dailyGame(kind, level, date)` begins a day's counted game once, whoever asks, for a date from the first daily to today and never for one to come, with the puzzle `Dailies` gives; one already begun is given back whatever the clock says now. `freeGame(kind, level)` answers the kind's free game under way, whatever its level (`Free.UnderWay`), or begins the level's next (`Free.Begun`); `newFreeGame(kind, level)` answers `Drawn` (the one under way, untried, gave way, and a new one is begun) or `Tried` (the one under way has a move: the page asks); `leave(id)`; `practiceGame(kind, level, date)` begins or takes up a day's replay, refused for a day with no result; `month(month)` gives a month's counted games as a `Flow`, for the calendar and the streaks. A move is saved as it is played, in one transaction with the status when it ends the game; undo and start again delete in one transaction; a help is a count written with the help's answer. A free game's `n` is a count in the same transaction that begins the game, so two touches never draw one puzzle twice.

**The names on disk** are written out one by one (`Stored`, pinned by `StoredTest`), never an enum's own name: a kind `target` or `riddle`; a mode `daily` or `free`; a level `1`, `2` or `3`; a status `playing`, `won` or `lost`; an operation `+`, `-`, `*` or `/`; a clue its id (§4.3). `started_at` and `finished_at` are milliseconds from the epoch. A game written with a name this version does not know, or with moves that cannot be its own, is an error and never a game made up.

**Version 2 (Phase 2; §15, 20 Dec 2026, «Phase 2 planned»)**: one table more, the first migration, since the database is a contract from Phase 1's version, 0.10.0, and the owner's phone holds its games (Open 13):

| Table | Columns | Notes |
|---|---|---|
| `milestones` | `id` (the milestone's stored name, §4.8), `unlocked_at` (milliseconds from the epoch) | One row a milestone reached, written in the transaction that ends the game that reached it; never deleted but by a restore, which writes the file's |

`Migration1To2` creates it and changes nothing else; `SchemaTest`'s `COMMITTED` adds version 2's hash, and a version 1 file with a game of each kind in it is taken through the migration and played on. **No table for the Notebook or the statistics**: they are read from `games` with their moves' counts (`GameDao.observeCounted()`: every counted game, §4.8, with its steps' or attempts' count), so a restore, an undo or a game left can never leave them behind.

**Where a milestone is checked**: `GameRepository.save(id, state)`, when the state it writes ends a game, reads the counted games and the milestones in the same transaction, unlocks what `Milestones.newlyReached` gives, and answers it, so the page that made the move says it (§7.5). `ProgressRepository` gives the page what it reads: the counted games as `Flow`s for the statistics, the streaks and the Notebook (`Notebook.of`, computed off the main thread), and the milestones with their instants. `BackupRepository` writes and reads the file (§4.15).

### DataStore (Preferences), file `settings` (already in the allowlist)

The appearance (`theme`, `palette`, `font`), as now. **The levels**: `level_target`, `level_riddle` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate), read into `UserSettings.levels` and written by `SettingsRepository`'s setters. The first plan's keys (`level_factors`, `level_digits`, `level_numerals`, `hard`) are no longer read; Phase 1's step 2 removes them from a file that has them. A setting is never a reason to stop: a name this version does not know reads as its default. Sound, touch and motion come with their phase. The backup file carries them (Phase 2).

### Backup

- **Android's backup** (`data_extraction_rules.xml`, the allowlist): the database and the settings file, as since Phase 0. Version 2 adds a table to the same file, so the allowlist and `BackupRulesTest` are unchanged.
- **The backup file** (Phase 2): §4.15. The settings it carries are the look and the two levels; Phase 3's settings add theirs to it, a field added and not a version raised.

## 6. The numbers

### 6.1 The seeds

A puzzle's seed is its level's base times 2³² plus the day (a daily) or plus `n` (the n-th free game, §4.6). The bases are arbitrary and frozen with the generators; no base is another's.

| Game | Daily: base / intermediate / advanced | Free: base / intermediate / advanced |
|---|---|---|
| Target | 401 / 402 / 403 | 411 / 412 / 413 |
| Riddle | 501 / 502 / 503 | 511 / 512 / 513 |

Target's base level uses its two bases (401, 411) as its orders' seeds (§6.2), not as a puzzle's.

### 6.2 Target's base pool and its orders

The pool of §4.2, 6334 puzzles in ascending order of the numbers and then the target, from 1 1 1 6 → 12 to 9 9 9 9 → 27; its daily order is the places 0 to 6333 shuffled with §4.5's Fisher–Yates and `SeededRandom(401)`, its free order the same with 411. A day takes the daily order at `day` modulo 6334: seventeen years before a puzzle comes back. The count, the first and last puzzles, the orders' first places and checksums are pinned against the reference.

### 6.3 The generators as a contract

A generator is not a file: it is its rule (§4.2, §4.3), its seed and `SeededRandom`, pinned by the tests against `tools/reference/games.py`. Until the app is whole (Phase 8's version) a rule or a seed may still change, a version that changes one saying so in its `CHANGELOG.md` section; from then on they never change (Open 13). A game already begun keeps its puzzle, which is stored with it.

### 6.4 The notes

A note is two or three sentences on a number that has a story, in the three languages, each written in its language, with its source in the file and not on the card. Drafted by Claude, read by the owner before it ships (Open 8). A wrong fact about a number is the worst fault this app can have: no note ships without its source checked.

**How they ship** (Phase 2, its step 4): as string resources, the card's words, in `:core:designsystem` (`res/values*/notes.xml`, `note_<n>`), every user-facing string being one (CLAUDE.md); above each English note an XML comment with its source (a reference that can be checked: an OEIS sequence, a book and its page, a paper), and the Italian and Spanish notes with the same names, so lint's missing translation fails a note written in one language. `Notes.kt` (`noteOf(n)`) maps a number to its note, and `NotesTest` holds the map, the three files and the sources' comments to one another. A note says what is true of its number and how we know, never a legend as a fact: a story told as told ("by tradition…") says so.

**Which numbers** (Open 8): the numbers the games end on are 1 to 999 (§4.7), so the vision's examples, 1729, 6174 and 142857, are never met by Target or the Riddle: they wait for a game that reaches them. Proposed, fifty numbers up to 999, each for a story that can be sourced, listed in Open 8; measured (`tools/measure/notebook.py`), they end §4.9's share of the games.

### 6.5 The grids and the problems

Generated by scripts in `tools/`, frozen as files, each solved again by a test.

## 7. The look and feel of the game

### 7.1 The family's language, and where a game departs

The family's design system, copied (ADR 0002): the generated dresses, the typefaces, the shapes, the springs, the page gutter, the accessibility checks; no dead control. This game's own: the tiles, the operations' keys, Riddle's board and keypad, the motion and the sounds. Who plays the twin must feel at home: what the two games share (a tile's shape and thickness, a key's press, the end card) is the same in both, and is different only where a number asks for it. The first plan's marks (right place, elsewhere, absent) leave with the three scripts; their colours stay, as the colours of the pieces.

### 7.2 The pieces and their colours

The colours are the game's own, never the dress's, and **nothing is said by colour alone** (VISION §6):

| Piece | Ground | Its ink | Said also by |
|---|---|---|---|
| A number to play with (Target's tiles) | the ink blue `#233A7A`, its edge `#16264F` | white, 10.7:1 | — |
| A number chosen | the amber `#FDB528`, its edge `#C98500`; the tile lifts | the dark ink `#2B1B00`, 9.4:1 | its lift, and TalkBack's "chosen" |
| An operation chosen | the amber, as a number chosen | the dark ink | its pressed state, and TalkBack's "chosen" |
| A number on Riddle's board | the dress's quiet ground (`surfaceContainerHigh`), no edge | the page's ink | — |
| A number tried on the board | the ink blue | white | an arrow in its corner, ↑ the number is higher, ↓ lower, and its label |
| A number ruled out by the directions | the page's ground | the quiet ink at 38%, the disabled content's | its place outside the bounds; a row of ten wholly out folds away |
| A number crossed out by hand | the quiet ground | the quiet ink, struck through | its stroke, and its label |
| The number found, or shown at the end | the amber | the dark ink | the end card |

**A tile has a thickness**, as the first plan's and the twin's: it stands on an edge at its foot, 7% of its side, of its ground's deeper colour, the edge never under its numeral; a number chosen lifts by its edge's height. On a dark page the ink blue carries its rim (`#9DB0EA`, 1.5 dp, 3:1 at the least from every dark ground), as the first plan's right place did. **A shape is a share of the tile's side** (a corner of 22%), never pixels; a numeral is half its tile's side high, whatever its digits (`tileSymbol`), 100 as tall as 7. `GameTile`, `PieceColors` (the first plan's `FeedbackColors`, renamed by step 4) and `ContrastTest` keep their colours and pairs; the marks' round and sunk shapes left with the marks (step 4).

### 7.3 Target's page (Phase 1)

Top to bottom, in the page's column (`pageGutter()` on each side):

- **The top bar**: back, and the game's line in the `eyebrow` role: a daily "Target · #12", a practice "Target · #12 · practice", a free game "Target · Advanced".
- **For a daily, the day's three levels**, three segments (`ChoiceSegments`), the one played chosen: a touch opens the day's game at that level (begun if it was not) and keeps the level as the player's (Open 37). A free game has none: its level is chosen on the start page. A level's name stands whole in its segment, drawn smaller where it must ("Intermediate" on a 320 dp phone, or at twice the text size), never broken in the middle of the word.
- **The rule**, one sentence: "Reach the target. Each number once; not all are needed."
- **The target**: the word "Target" and the number, large (`heroNumber`), on a panel of the card's ground.
- **The numbers**: the table's tiles in their order, in rows of at most four and as even as they go (five are three and two, six three and three; as step 3's board drew them), centred, 64 dp each way and 56 dp on a phone narrower than 360 dp, 12 dp apart; a new number arrives in the place of the second touched. Six numbers are two rows; nothing scrolls on a 640 dp phone.
- **The operations**: four keys across, + − × ÷, 56 dp high, the level's alone drawn (the base level's three); a key held chosen until the next number is touched.
- **The line**, two lines' room whether it speaks or not: a refusal, the help's step, "One number left. Undo a step, or start again.", or nothing. A refusal shakes the two numbers touched. The page is one column that scrolls when it must (twice the text size, a small phone), and what the line says is brought into sight as it is said (step 4).
- **The steps**, as they were played, one a line, in tabular figures: "7 × 8 = 56".
- **The actions**, one row of four quiet buttons, a quarter of the column each (the owner, Open 42, on step 3's board): Undo, Start again (quiet with no step), Help, Give up, on the keys' neutral ground (`surfaceContainerHighest`) and the page's ink, the words in `labelMedium`, two lines at the most, 48 dp high at the least; never ink, so they weigh less than the numbers. So the advanced level's page, six numbers in two rows, is 643 dp on a 360 dp phone (the four ink buttons that wrapped made it 695).
- **A game that is over** shows its table at rest and the end card (§7.5) in the operations' and actions' place.

**How a step is made**: touch a number (it is chosen), an operation, another number: the two leave, the result arrives in the second's place and is chosen, so a chain goes on with an operation and a number. A number touched with no operation chosen takes the choice; the chosen number touched again lets it go. A touch on an operation with no number chosen says "Choose a number first.". A hardware keyboard: + - * / and Enter play nothing; the page is touched.

### 7.4 Riddle's page (Phase 1)

- **The top bar** and, for a daily, **the day's three levels**, as Target's (§7.3).
- **The rule**: "A number from %1$s to %2$s, in %3$d attempts. Each attempt missed says higher or lower, and brings a new clue."
- **The clues**, numbered, one a line on the card's ground: the ones shown; under them the next one's place, dashed, "At the next attempt missed."; a clue arriving rises into its place.
- **Where the player stands**, one line: the attempts made with their arrows, "50 ↓ · 25 ↑", at its start ("No attempt yet" before the first); "4 of 6 left" at its end while the game is played (step 5).
- **The line**, as Target's: a refusal ("You know it is above 37.", "You tried 40 already."), or nothing.
- **The board** (base and intermediate): the range in rows of ten, each number a cell, §7.2's pieces. A row of ten wholly ruled out folds away; so a game of 1 to 200 starts on twenty rows and narrows as it is played. The cells are dense targets, as the calendar's days, where they are under 48 dp (about 31 dp on a 360 dp phone; Open 40), a number's figures 42% of the cell high, a number of three digits 34% so that it stands beside its arrow (as step 3's board drew it); the page scrolls while the board is longer than it. A touch on a number plays it; on a number ruled out it says why and costs nothing. **"Cross out"**, a toggle under the board: while it is on, a touch crosses a number out or back, and plays nothing.
- **The keypad** (advanced), **fixed at the page's foot** as a keyboard, under a hairline (the owner, Open 43, on step 3's board: after the clues it left the screen at 760 dp): "Between 551 and 999", the range the directions leave, large; the number typed, three places; the keys 1 to 9, Delete, 0, Try (Try quiet until three digits are typed, 0 quiet as the first, the digits once three are typed; step 5), 56 dp high, three across. What is above it (the levels, the rule, the clues, where the player stands, the line) scrolls, opened scrolled to its end so that the newest clue is seen. A hardware keyboard types the digits, Backspace and Enter.
- **A game that is over** shows its clues, all of them, and the end card in the board's or keypad's place.

### 7.5 The end card (Phase 1)

- **The line**: "That's the number." in the pavone (§7.13) when won; when lost, Target's "The target was %s." or Riddle's "It was %s.", in the page's ink.
- **The number large**, in the `heroNumber` role, and under it its factors ("2 × 3 × 7"), the card's first form (§4.7; the card whole in Phase 2).
- **How it went**, under a hairline: Target, "Built in 3 steps" (", with 1 help"); then, when the player's way was longer or the game was lost, a shortest way, its steps one a line. Riddle, "Found in 3 attempts, with 3 clues", or "All the clues together led only there.".
- **What comes next**: a day's game over, counted or practice, "Play it again, as practice", and the day's other levels still to play as one button, "Play Advanced"; a free game over, "Another one". The new game takes the finished one's place on the back stack. A practice's card says "Practice: the day keeps its first result.".
- **A free game left** (§4.6): opened by "A new one" over a free game with a move, the page asks over its state, in the operations' or board's place, "Leave this one?", "It counts as missed. You will see the answer, and a new one is one touch away.", "Leave it" and "Keep playing"; asked once, kept through a turn of the phone. Its end card says "Left".
- **Phase 2 adds three things, and changes nothing above** (§15, 20 Dec 2026, «Phase 2 planned»):
  - **A milestone reached** by this game (§4.8) is said between the line and the card: the eyebrow "Milestone" in the pavone (§7.13), its sentence in `titleMedium`, on the keys' neutral ground; it arrives after the line, a light crossing it once (as the twin's), told to TalkBack in a polite live region. Two reached at once are two, one under the other. Said once: a page opened on the game later shows none.
  - **"Share the result"**, a quiet button among what comes next, for a counted game (a day's or a free one, never a practice): it opens the sheet of §7.19.
  - **The number's card** (§7.15) under the end card, its own card, "The card of 144": the page scrolls to it. The end card keeps its line, its number, its factors, how it went and what comes next where they are, so the next touch is where it was.

### 7.6 Motion

Every moment has its movement, every movement collapses to a fade under reduced motion, and no animation gates information: what happened can be read, and by TalkBack too, at once.

| Moment | Movement |
|---|---|
| A key or a tile pressed | as the twin's key: it goes down on its edge under the finger |
| A number chosen | it lifts by its edge's height, on the game's spring (`playful`) |
| A step | the two numbers move together to the second's place and merge; the result pops there, the steps' list gains a line |
| A step refused | the two numbers shake sideways on a spring, and the line says why |
| An attempt | the cell turns, its arrow arrives; the rows ruled out fold away after it; the clue that comes rises into its place |
| An attempt refused | the cell shakes, and the line says why |
| A number found | Target: the target's panel and the tile that made it lift together; Riddle: the cell lifts; then the line arrives and the end card rises with the number |

A page replays nothing: what it sees when it is drawn is at rest (a game taken up, a page the phone turned, a game opened when it is over), and only what happens on it moves. A tile is followed by what it is, not by where it stands: every tile of the table takes its `key` from one call, its place in the puzzle's numbers or the step that made it.

### 7.7 Haptics and sound

The view's haptic constants on a touch, a refusal and a win, no `VIBRATE`: the keyboard's tap, a rejection, a confirmation once the number found has arrived. The phone's own setting is followed; the app's switch and the sounds come with Phase 3.

### 7.8 Accessibility

- A tile is a target at 48 dp at the least, labelled with its number and its state ("7, chosen"); an operation with its name ("times", "times, chosen"); a cell with its number and what is known of it ("50, the number is lower", "37, ruled out", "12, crossed out").
- TalkBack is told, in polite live regions on nodes that stay: a step ("7 times 8 makes 56"), a refusal, the help, an attempt and its direction with the clue it brought ("50: the number is lower. New clue: It is even."), how the game ended.
- The steps and the clues are lists TalkBack reads one line at a time; the target and the range are read with the page's heading.
- Every page's tests call `assertAccessible()` and `walkPage()` at twice the text size and on an open foldable; a tile's numeral and a cell's are sized by the piece, not the text size.

### 7.9 The words

**The games' names** (the owner, 18 and 19 Dec 2026), each written in its language:

| Working name | English | Italian | Spanish |
|---|---|---|---|
| The daily | Today's numbers | I numeri di oggi | Los números de hoy |
| Target | Target | Bersaglio | Diana |
| Riddle | Riddle | Indovinello | Adivinanza |
| Slide | Slide | Scorri | Desliza |
| The Lattice | Lattice | Reticolo | Retículo |
| Rule | Rule | Regola | Regla |
| Line | Line | Retta | Recta |

**Phase 1's sentences**, as drafts: the step that writes them reads them again in each language, takes the twin's own words wherever the two games say the same thing, and uses plurals wherever a count appears. Numbers enter a sentence already written with the language's separators. **Where they live**: what two features say (the games' and levels' names, the levels' lines, a daily's state, the clues) in `:core:designsystem`'s `words/`; the rest in each feature's resources. A clue is a string a kind, never a sentence put together from pieces.

| What | English | Italian | Spanish |
|---|---|---|---|
| Found | That's the number. | Ecco il numero. | Ese es el número. |
| Target lost | The target was %s. | Il bersaglio era %s. | La diana era %s. |
| Riddle lost | It was %s. | Era %s. | Era %s. |
| The levels | Base · Intermediate · Advanced | Base · Intermedio · Avanzato | Básico · Intermedio · Avanzado |
| Target's levels | Four numbers, + − ×, a target up to 60. · Five numbers, the four operations, a target up to 200. · Six numbers, a target up to 999. | Quattro numeri, + − ×, un bersaglio fino a 60. · Cinque numeri, le quattro operazioni, un bersaglio fino a 200. · Sei numeri, un bersaglio fino a 999. | Cuatro números, + − ×, una diana hasta 60. · Cinco números, las cuatro operaciones, una diana hasta 200. · Seis números, una diana hasta 999. |
| Riddle's levels | A number from 1 to 100, in 5 attempts. · From 1 to 200, in 5 attempts. · From 100 to 999, in 5 attempts, typed. | Un numero da 1 a 100, in 5 tentativi. · Da 1 a 200, in 5 tentativi. · Da 100 a 999, in 5 tentativi, da scrivere. | Un número del 1 al 100, en 5 intentos. · Del 1 al 200, en 5 intentos. · Del 100 al 999, en 5 intentos, escrito. |
| Target's rule | Reach the target. Each number once; not all are needed. | Raggiungi il bersaglio. Ogni numero una volta; non serve usarli tutti. | Llega a la diana. Cada número una vez; no hace falta usarlos todos. |
| The target | Target | Bersaglio | Diana |
| The operations, read | plus · minus · times · divided by | più · meno · per · diviso | más · menos · por · entre |
| A step, read | %1$s %2$s %3$s makes %4$s | %1$s %2$s %3$s fa %4$s | %1$s %2$s %3$s da %4$s |
| Target's refusals | That would make zero. · %1$s ÷ %2$s is not a whole number. · Choose a number first. | Farebbe zero. · %1$s ÷ %2$s non dà un numero intero. · Scegli prima un numero. | Daría cero. · %1$s ÷ %2$s no da un número entero. · Elige primero un número. |
| One number left | One number left. Undo a step, or start again. | Resta un numero solo. Annulla un passo, o ricomincia. | Queda un solo número. Deshaz un paso, o empieza de nuevo. |
| The help | Try %s. · From here the target cannot be reached. Undo a step. | Prova %s. · Da qui il bersaglio non si raggiunge. Annulla un passo. | Prueba %s. · Desde aquí no se llega a la diana. Deshaz un paso. |
| Target's actions | Undo · Start again · Help · Give up | Annulla · Ricomincia · Aiuto · Mi arrendo | Deshacer · Empezar de nuevo · Ayuda · Me rindo |
| Built | Built in one step / in %d steps · , with one help / , with %d helps | Costruito in un passo / in %d passi · , con un aiuto / , con %d aiuti | Construido en un paso / en %d pasos · , con una ayuda / , con %d ayudas |
| The shortest way | The shortest way takes %d steps: · One way to reach it: | La via più corta ne fa %d: · Ci si arriva così: | El camino más corto tiene %d pasos: · Se llega así: |
| Riddle's rule | A number from %1$s to %2$s, in %3$d attempts. Each attempt missed says higher or lower, and brings a new clue. | Un numero da %1$s a %2$s, in %3$d tentativi. Ogni tentativo sbagliato dice se è più alto o più basso, e porta un indizio nuovo. | Un número del %1$s al %2$s, en %3$d intentos. Cada intento fallado dice si es mayor o menor, y trae una pista nueva. |
| The next clue | At the next attempt missed. | Al prossimo tentativo sbagliato. | Con el próximo intento fallado. |
| A direction | The number is higher. · The number is lower. | Il numero è più alto. · Il numero è più basso. | El número es mayor. · El número es menor. |
| Attempts left | %1$d of %2$d left | %1$d su %2$d rimasti | Quedan %1$d de %2$d |
| Riddle's refusals | You know it is above %s. · You know it is below %s. · You tried %s already. | Sai già che è più alto di %s. · Sai già che è più basso di %s. · %s l'hai già provato. | Ya sabes que es mayor que %s. · Ya sabes que es menor que %s. · El %s ya lo probaste. |
| Cross out | Cross out | Escludi | Tachar |
| The keypad | Between %1$s and %2$s · Try · Delete | Tra %1$s e %2$s · Prova · Cancella | Entre %1$s y %2$s · Probar · Borrar |
| Found, Riddle | Found in one attempt / in %d attempts, with one clue / with %d clues | Trovato in un tentativo / in %d tentativi, con un indizio / con %d indizi | Encontrado en un intento / en %d intentos, con una pista / con %d pistas |
| Riddle lost, how | All the clues together led only there. | Tutti gli indizi insieme portavano solo lì. | Todas las pistas juntas llevaban solo allí. |
| The clues: parity | It is even. · It is odd. | È pari. · È dispari. | Es par. · Es impar. |
| The clues: multiples | It is a multiple of %d. · It is not a multiple of %d. | È un multiplo di %d. · Non è un multiplo di %d. | Es múltiplo de %d. · No es múltiplo de %d. |
| The clues: digits | It has one digit. / It has %d digits. · It ends in %d. · Its tens digit is %d. · Its hundreds digit is %d. · Its digits add up to %d. | Ha una cifra sola. / Ha %d cifre. · Finisce con %d. · La cifra delle decine è %d. · La cifra delle centinaia è %d. · La somma delle sue cifre fa %d. | Tiene una sola cifra. / Tiene %d cifras. · Termina en %d. · Su cifra de las decenas es %d. · Su cifra de las centenas es %d. · Sus cifras suman %d. |
| The clues: bounds | It is less than %s. · It is greater than %s. | È minore di %s. · È maggiore di %s. | Es menor que %s. · Es mayor que %s. |
| The clues: kinds | It is a prime: only 1 and itself divide it. · It is not a prime. · It is a square: a number times itself. · It is a cube: a number times itself, three times. · It has %d divisors. · It is triangular: 1 + 2 + 3 + … up to some number. · It reads the same both ways. · Its digits are all different. · At least two of its digits are the same. | È un numero primo: si divide solo per 1 e per sé stesso. · Non è un numero primo. · È un quadrato: un numero per sé stesso. · È un cubo: un numero per sé stesso, tre volte. · Ha %d divisori. · È triangolare: 1 + 2 + 3 + … fino a un certo numero. · Si legge uguale nei due versi. · Ha le cifre tutte diverse. · Ha almeno due cifre uguali. | Es primo: solo lo dividen el 1 y él mismo. · No es primo. · Es un cuadrado: un número por sí mismo. · Es un cubo: un número por sí mismo, tres veces. · Tiene %d divisores. · Es triangular: 1 + 2 + 3 + … hasta cierto número. · Se lee igual en los dos sentidos. · Sus cifras son todas distintas. · Al menos dos de sus cifras son iguales. |
| A new clue, read | New clue: %s | Nuovo indizio: %s | Nueva pista: %s |
| Factors on the end card | %s (the factors, "2 × 3 × 7", the same in every language) | | |
| The page's line | %1$s · #%2$d · %1$s · #%2$d · practice · %1$s · %2$s (a free game) | %1$s · #%2$d · %1$s · #%2$d · esercizio · %1$s · %2$s | %1$s · #%2$d · %1$s · #%2$d · práctica · %1$s · %2$s |
| What comes next | Play it again, as practice · Play %s · Another one · Practice: the day keeps its first result. | Rigiocalo, per esercizio · Gioca %s · Un'altra · Esercizio: il giorno tiene il suo primo risultato. | Juégalo otra vez, de práctica · Juega %s · Otra · Práctica: el día conserva su primer resultado. |
| Leaving | Leave this one? · It counts as missed. You will see the answer, and a new one is one touch away. · Leave it · Keep playing · Left | Lasciare questa partita? · Conta come mancata. Vedrai la risposta, e una nuova sarà a un tocco. · Lasciala · Continua a giocare · Lasciata | ¿Dejar esta partida? · Cuenta como fallada. Verás la respuesta, y una nueva estará a un toque. · Déjala · Sigue jugando · Dejada |
| A daily's state | To play · Under way · Found · Found with help · Missed | Da giocare · In corso · Trovato · Trovato con aiuto · Mancato | Por jugar · En curso · Encontrado · Encontrado con ayuda · Fallado |
| Under way, in short | %1$d steps (Target) · %1$d of %2$d (Riddle) | %1$d passi · %1$d su %2$d | %1$d pasos · %1$d de %2$d |

The start page's sentences are §7.11's. In Italian and Spanish "the target" is a word of its own (bersaglio, diana) and the game's name is that word with a capital, drawn as the names are.

### 7.10 The mark and the app's colour (the owner's choice, §15, 19 Dec 2026)

**The mark is the product**: two white tiles, 2 and 3, and on them the tile they make, 6, amber and still turned by 10 degrees, as if it had just been set down. It was Factors in its smallest case when it was chosen; it is Target's gesture now, two numbers and the one they make (Open 27), and the twin's gesture, the last tile landing, in a figure of its own. The tiles are the game's (§7.2: a corner 22% of the side, a symbol half the side high, Google Sans Bold's digits cut out of them so that the ground shows through), 20.5 units of the icon's 108 where the twin's are 18.4, 11% larger. The three stand inside the family's keyline, reaching 27.9 of its 28.

**The app's colour is the pavone**, a peacock blue, `#0A6880` (the owner, §15, 20 Dec 2026): the mark's ground runs from `#40859B` at the upper left to `#004558` at the lower right, the base moved along OKLab's lightness as the family's tones are. The first choice, the viola (`#853DC2`, 19 Dec 2026), stood 11.5 from the twin's berry, at the same lightness and a few degrees of hue away: on the owner's phone, beside it, the two read as one colour. The pavone was chosen on a second board, five grounds drawn on the owner's own home screen: it is the vivid ground farthest from the berry, 24.2, so the twins stand warm and cool side by side; 41.4 from the amber, so the 6 stands off it; its nearest in the family the laguna, 13.0, and the indigo, 13.5 (`tools/measure/app_colour.py`; OKLab's distance times 100, where about 2 is a difference just seen), as near as the family's own green and laguna stand, 10.3, and its sky and indigo, 12.8. Under tritanopia it and the indigo come near (3.3): there the symbol tells the two apps apart, since nothing is said by colour alone. White on it is 6.4:1. The slate (`#445163`), the board's most distinct icon, was set aside because inside the app it could not be the accent: its button read as a disabled one, its line as plain text.

**It is drawn in the family's series**: the ground in the app's colour, lit from the upper left; a white symbol with one amber accent, every shape lit the same way; no shadow; the themed icon the same tiles in one ink. `tools/draw_launcher_icon.py` writes the adaptive icon's three layers (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`): the script is the drawing, and the files are never edited by hand. Inside the app the pavone is §7.13's.

### 7.11 The start page (Phase 1)

`:feature:home`, as built for the three scripts, rebuilt for the two games. One column in a list, `pageGutter()` in the list's padding, so an open foldable shows it centred. **Nothing on it moves when it is drawn**: a number found in the game is found on the page when the player comes back, at rest. What moves is what is touched: a month turned, the day opened under the calendar, a choice of free play. Top to bottom:

1. **The name**, in the `wordmark` role, the page's heading; under it the subtitle (VISION §2), and today's date in the locale's long pattern.
2. **Today's numbers**, the page's one card, its line "Today's numbers · #3" in the `eyebrow` role. **Two rows**, Target and Riddle, each a button of 64 dp at least, the whole row the target:
   - the game's name (`titleMedium`), and under it, quiet, the level alone: "Intermediate" (the owner, Open 44, on step 3's board: with its line it wrapped to four lines beside the standing; the line stays where a level is chosen, free play's rows);
   - at its end how it stands at the player's level, in §7.9's words ("To play", "Under way · 3 steps", "Under way · 2 of 5", "Found", "Found with help", "Missed"), and a chevron. TalkBack hears one sentence a row: "Target, Intermediate. Found with help.", as a button.
   - Under the rows, **one button**, the thing to do today: the first game in the rows' order under way at the player's level, "Take up Riddle"; else the first still to play there, "Play Target". With both over at the player's level, no button, and a line in its place: "Today's two are played. Tomorrow brings two more." The day's other levels are on the game page (§7.3).
   - At the card's foot, under a hairline, **the streaks** (§4.8): one sentence, "Days in a row, each won on its day", then two numbers side by side, each over its game's name, a 0 drawn quiet. Under them, while a streak runs and today is not won yet: "Win today's to keep them going."; with no streak running: "No streak running. Win a game on its own day, and one begins." From Phase 2 **the foot is a button**, the whole of it, to the progress page (§7.17): TalkBack hears its sentence and "See your progress" as the action, and a chevron at its end says it can be touched (the twin's streak row).
3. **The calendar** (§7.12), its own card.
4. **Free play**, its own card: its line in the `eyebrow` role, one sentence ("As many as you like, at the level you choose."); the two games as two segments; the chosen game's three levels as three choice rows, each its name and its line, the level kept in the settings at a touch (it is the daily's level too, Open 37); then the button: "Play", or, with a free game of the kind under way, its sentence ("One is under way, at Base: 2 of 5 attempts used." / "…: 3 steps made."), "Take it up" first and "A new one, at Advanced" under it. The game shown first is the one with a free game under way, else the kind of the latest free game, else Target; the one chosen is kept across a game.
5. **The Notebook** (Phase 2), its own card, drawn only once a number is in it (no dead door): its line, "Notebook", in the `eyebrow` role; "14 numbers met, each with its card."; the number met last as a tile with its standing ("144 · Found"), and the ink button "Open the notebook", which opens it on that number (§7.16).

Hard's row leaves (Open 29). Every button but the one of item 2 wears the dress's ink (`inkButtonColors`), not its primary. The segments and choice rows are `ChoiceSegments` and `ChoiceRow`. At twice the text size the words wrap, and a row's standing goes under its name rather than squeezing it (step 6); `walkPage()` finds the heading on the first screen.

| What | English | Italian | Spanish |
|---|---|---|---|
| Today's card | Today's numbers · #%1$d | I numeri di oggi · #%1$d | Los números de hoy · #%1$d |
| The button | Play %s · Take up %s | Gioca a %s · Torna a %s | Juega a %s · Vuelve a %s |
| The day over | Today's two are played. Tomorrow brings two more. | I due di oggi sono giocati. Domani ne arrivano altri due. | Los dos de hoy están jugados. Mañana llegan otros dos. |
| The streaks | Days in a row, each won on its day · Win today's to keep them going. · No streak running. Win a game on its own day, and one begins. | Giorni di fila, ciascuno vinto nel suo giorno · Vinci quelli di oggi per tenerle vive. · Nessuna serie in corso. Vinci una partita nel suo giorno, e comincia. | Días seguidos, cada uno ganado en su día · Gana los de hoy para no cortarlas. · Ninguna racha en curso. Gana una partida en su día, y empieza. |
| Free play | Free play · As many as you like, at the level you choose. | Gioco libero · Quante ne vuoi, al livello che scegli. | Juego libre · Todas las que quieras, al nivel que elijas. |
| Free under way | One is under way, at %1$s: %2$d of %3$d attempts used. · One is under way, at %1$s: %2$d steps made. | Una partita è in corso, livello %1$s: %2$d tentativi su %3$d. · Una partita è in corso, livello %1$s: %2$d passi fatti. | Hay una partida en curso, nivel %1$s: %2$d intentos de %3$d. · Hay una partida en curso, nivel %1$s: %2$d pasos hechos. |
| Free play's buttons | Play · Take it up · A new one, at %1$s | Gioca · Riprendila · Una nuova, livello %1$s | Jugar · Retómala · Una nueva, nivel %1$s |

### 7.12 The calendar (Phase 1; the first plan's A, two marks a day)

The first plan's calendar (the owner's choice A, §15, 19 Dec 2026, in `docs/planning/01-2026-12-18-to-19.md`), with **two marks a day**, Target and Riddle in the rows' order, where it had three: a month of the dailies from the first daily's month to today's, turned with two buttons beside the month's name, the month kept in the page's saved state; the days in weeks starting on the locale's first day; under the days the month's sentence and the key. Days before the first daily and after today are faint and take no touch; today is ringed. A day touched opens under the month: its date and number, and its two rows as today's card draws them at the player's level, each "Play", "Take up" or "See"; touched again it closes.

- **A game's mark for a day** is its best result over the three levels (Open 38): found, the ink blue square (with a small dot in its corner when caught up later); under way; missed, every level that was played lost; not played. Drawn as before, **at 11 dp, 4 dp apart** (the owner, Open 45, on step 3's board: at 9 dp, on a dark page, found and not played were near), in the same 54 dp cell: found the ink blue square, missed sunk, under way the amber circle, not played an empty outline; these are the calendar's own marks now, the game page having none. The key's samples are 12 dp.
- A game caught up later carries its small dot when it was missed too, in the missed mark's ink (step 6): "later" is said by the dot whatever the result. On a day opened, its row's standing says it in words, "Found, later".
- TalkBack hears a day as one sentence: "Saturday 19 December: Target found, Riddle missed later, from the archive". In Spanish the game and its result are set apart by a comma and the games by a semicolon ("Diana, encontrado; Adivinanza, fallado después, desde el archivo"), so the result never agrees in gender with the game's name. A day before the first is "before the first numbers".
- The month's sentence counts the games found and missed over the month, the two kinds together, and those caught up later, as the first plan's did with three.

### 7.13 The accent: the pavone inside the app

As the first plan's (§7.16 of `docs/planning/01-2026-12-18-to-19.md`), for the pavone (20 Dec 2026, measured with `tools/measure/accent.py`): one step deeper where it stands on a page, in three tones (`AccentColors` with `Pavone`, `PavoneBright` and `PavoneLight`, `accentOn(surface)`, `accent()`, `accentButtonColors()`, each pair pinned by `ContrastTest`): a button's ground `#026279` on a light page (white words 6.9:1), `#1F748C` on a dark one (5.3:1, and 3.1:1 from its card); a line's ink `#026279` on a light page (5.4:1 at the least), `#59B9D8` on a dark one (5.5:1). **It is spent on three things, and on no other without the owner's word**: the start page's one button while a game of today is to play or to take up; the line a number found is greeted with, "That's the number.", in both games and every mode; a milestone the moment it is reached (Phase 2). The light tone stands 42.9 from the amber and 12.1 from the ink blue, a blue of another hue and lightness, so a piece is never taken for the accent.

### 7.14 Later phases

- **The start page**: today's two games first; a game appears below them only when it can be played.

Phase 2's pages follow (§15, 20 Dec 2026, «Phase 2 planned»), each with its words, drafts as §7.9's are: the step that writes them reads them again in each language, takes the twin's own words wherever the two apps say the same thing (its Notebook, progress, data and sharing pages, which these follow), and uses plurals wherever a count appears. What two features say (the card, the milestones, the standings) lives in `:core:designsystem`'s `words/`; the rest in each feature's resources. **Every one is drawn on step 3's board before it is built**, and the board may change it, as Phase 1's did.

### 7.15 The number's card (Phase 2)

One card (`NumberCardView`, `:core:designsystem`, `components/`), drawn by the end page and the Notebook from `NumberCard` (§4.7) and the note, on the card's ground (`surfaceContainer`, `GroupShape`), in the page's ink: **nothing on it is a piece**, so nothing on it wears the ink blue or the amber.

- **Its head**, in the Notebook only (the end card above it already shows both): the number in `displaySmall`, its factors under it as the end card writes them ("2 × 2 × 2 × 2 × 3 × 3"). On the end page the card begins with its eyebrow, "The card of 144".
- **What it is**: the kind, a line, for a prime ("A prime: only 1 and itself divide it.") and the unit (its sentence); a composite has none, its factors say it.
- **The divisors**: "15 divisors" in `titleSmall`, then every divisor ascending, in tabular figures joined by " · ", wrapping (840's 32 take four lines on a 360 dp phone); then the sentence of the divisors below it (§4.7), not for a prime nor the unit.
- **The classes that hold**, one sentence each with its witness, in §4.7's order.
- **Two rows**, its label and its value: "In Roman numerals CXLIV", "In binary 10010000", the value in tabular figures; TalkBack reads a numeral and a binary form letter by letter and digit by digit ("C, X, L, I, V"), never as a word.
- **The note**, when the number has one (§6.4), last, on the keys' neutral ground inside the card, in `bodyMedium` italics (as step 3's board drew it); its source is in the file, not on the card.
- **At rest**: the card arrives with the end card on the end page, and fades in where a number is opened in the Notebook; nothing on it moves after. TalkBack reads it one line at a time, the eyebrow as a heading.

| What | English | Italian | Spanish |
|---|---|---|---|
| The card | The card of %s | La scheda di %s | La ficha del %s |
| The unit | 1 divides every number, and is neither prime nor composite. | 1 divide ogni numero, e non è né primo né composto. | El 1 divide a todos los números, y no es ni primo ni compuesto. |
| Prime | A prime: only 1 and itself divide it. | Un numero primo: si divide solo per 1 e per sé stesso. | Un número primo: solo lo dividen el 1 y él mismo. |
| The divisors | One divisor / %d divisors | Un divisore / %d divisori | Un divisor / %d divisores |
| Below it | Below %1$s they add up to %2$s: more than %1$s, so it is abundant. · Below %1$s they add up to %1$s itself: it is perfect. · Below %1$s they add up to %2$s: less than %1$s, so it is deficient. | Quelli sotto %1$s fanno %2$s: più di %1$s, quindi è abbondante. · Quelli sotto %1$s fanno proprio %1$s: è perfetto. · Quelli sotto %1$s fanno %2$s: meno di %1$s, quindi è difettivo. | Los menores que %1$s suman %2$s: más que %1$s, así que es abundante. · Los menores que %1$s suman justo %1$s: es perfecto. · Los menores que %1$s suman %2$s: menos que %1$s, así que es deficiente. |
| Square, cube | A square: %1$s × %1$s. · A cube: %1$s × %1$s × %1$s. | Un quadrato: %1$s × %1$s. · Un cubo: %1$s × %1$s × %1$s. | Un cuadrado: %1$s × %1$s. · Un cubo: %1$s × %1$s × %1$s. |
| Triangular | Triangular: 1 + 2 + … + %s. | Triangolare: 1 + 2 + … + %s. | Triangular: 1 + 2 + … + %s. |
| Fibonacci | A Fibonacci number: %1$s + %2$s, the two before it. | Un numero di Fibonacci: %1$s + %2$s, i due che lo precedono. | Un número de Fibonacci: %1$s + %2$s, los dos anteriores. |
| Power of two | A power of two: 2 itself. / A power of two: %d twos multiplied together. | Una potenza di 2: 2 stesso. / Una potenza di 2: %d due moltiplicati tra loro. | Una potencia de 2: el propio 2. / Una potencia de 2: %d doses multiplicados entre sí. |
| Palindrome | A palindrome: it reads the same both ways. | Palindromo: si legge uguale nei due versi. | Capicúa: se lee igual en los dos sentidos. |
| The two rows | In Roman numerals · In binary | In numeri romani · In binario | En números romanos · En binario |

### 7.16 The Notebook (Phase 2; Open 48)

`:feature:notebook`, one column that scrolls, `pageGutter()` on each side. Top to bottom:

- **The top bar**: back, the count in the `eyebrow` role ("14 numbers", drawn in capitals), the title "Notebook".
- **One sentence**: "The numbers your games ended on, each with its card."
- **Find a number**: a field for one to three digits, the phone's number keyboard; Enter, or the field's search key, turns to the number's hundred and opens it, or the line under the field says "212 is not in your notebook yet.". A hardware keyboard types into it.
- **The lenses** (§4.14): the card's facts as filter chips, one at a time, **in one row that scrolls sideways** (the owner, Open 56, on step 3's board: wrapped, they took four rows and pushed the hundred off the first screen): Primes, Squares, Cubes, Triangular, Fibonacci, Powers of two, Perfect, Abundant, Palindromes. The chosen one wears the inverse ground (`inverseSurface`), as the twin's chips do, never a standing's colour; touched again, it lets go.
- **The hundred**: its name ("101–200") between two buttons that turn it, as the calendar's month, and how many of it are met ("23 met"); then the numbers in rows of ten, each a cell as the Riddle's board draws them, dense targets under 48 dp (about 31 dp on a 360 dp phone, as the board and the calendar, Open 40): **found**, the ink blue with its white numeral, the number piece (§7.2); **found with help**, the same with a small white dot in its corner (the calendar's dot says "later" there, on its own marks; here it says "help", and the cell's label says it too); **missed**, sunk, as the calendar's missed mark, the numeral in the page's ink; **not met yet**, the numeral alone in the quiet ink at 38%, and no touch. A lens rings its numbers with a 2 dp outline in the page's ink, met or not, never a standing's colour, and says under the hundred: "Primes from 1 to 100: 25, 11 of them met.".
- **The key**, under it: Found, Found with help, Missed, Not met yet, each a 12 dp sample.
- **The number opened**: its cell wears a 2 dp amber ring (the owner, Open 57: amber says "chosen" across the app), and it opens under the key, as a day under the calendar: its history line ("Met 3 times since 4 January. Found: 2 · Missed: 1", a count of 0 left out), then its card (§7.15) with its head. Another touched takes its place; the one opened touched again closes.
- **It opens** on the hundred of the number met last with that number opened (the start page's door); the hundred shown, the number opened, the lens and the field are the page's saved state, never stored.
- TalkBack: a cell is "144, found" (or "found with help", "missed", "not met yet"); the hundred's name is a heading; a lens chosen is said with its sentence. Motion: a hundred turned slides as the calendar's month; the number opened fades in; nothing moves when the page is drawn. At twice the text size the cells keep their numerals sized by the cell, as the board's.

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Notebook · %d number / %d numbers | Quaderno · %d numero / %d numeri | Cuaderno · %d número / %d números |
| Its sentence | The numbers your games ended on, each with its card. | I numeri su cui sono finite le tue partite, ognuno con la sua scheda. | Los números en los que acabaron tus partidas, cada uno con su ficha. |
| Empty | No number yet. The numbers of your games gather here. | Ancora nessun numero. Qui si raccolgono quelli delle tue partite. | Aún no hay números. Aquí se reúnen los de tus partidas. |
| Find | Find a number · %s is not in your notebook yet. | Trova un numero · %s non è ancora nel tuo quaderno. | Busca un número · El %s aún no está en tu cuaderno. |
| The hundred | %1$s–%2$s · Previous hundred · Next hundred · %d met | %1$s–%2$s · Centinaio precedente · Centinaio successivo · %d incontrati | %1$s–%2$s · Centena anterior · Centena siguiente · %d vistos |
| The lenses | Primes · Squares · Cubes · Triangular · Fibonacci · Powers of two · Perfect · Abundant · Palindromes | Primi · Quadrati · Cubi · Triangolari · Fibonacci · Potenze di 2 · Perfetti · Abbondanti · Palindromi | Primos · Cuadrados · Cubos · Triangulares · Fibonacci · Potencias de 2 · Perfectos · Abundantes · Capicúas |
| A lens's sentence | %1$s from %2$s to %3$s: %4$d, %5$d of them met. | %1$s da %2$s a %3$s: %4$d, di cui %5$d incontrati. | %1$s del %2$s al %3$s: %4$d, %5$d de ellos vistos. |
| The standings, the key | Found · Found with help · Missed · Not met yet | Trovato · Trovato con aiuto · Mancato · Non ancora incontrato | Encontrado · Encontrado con ayuda · Fallado · Aún no visto |
| The history | Met once, on %2$s. / Met %1$d times since %2$s. · Found: %d · With help: %d · Missed: %d | Incontrato una volta, il %2$s. / Incontrato %1$d volte dal %2$s. · Trovato: %d · Con aiuto: %d · Mancato: %d | Visto una vez, el %2$s. / Visto %1$d veces desde el %2$s. · Encontrado: %d · Con ayuda: %d · Fallado: %d |
| The start page's card | Notebook · %d number met, with its card. / %d numbers met, each with its card. · Open the notebook | Quaderno · %d numero incontrato, con la sua scheda. / %d numeri incontrati, ognuno con la sua scheda. · Apri il quaderno | Cuaderno · %d número visto, con su ficha. / %d números vistos, cada uno con su ficha. · Abrir el cuaderno |

### 7.17 The progress page (Phase 2)

`:feature:progress`, reached from the streaks at today's card's foot (§7.11). One column that scrolls, the twin's order:

- **The top bar**: back, "Your progress".
- **The streaks**, a card: "Days in a row", then Target and Riddle side by side, each its name, its current streak large (`heroNumber`'s smaller step, a 0 quiet) and under it "longest 12" (§4.8).
- **The statistics**, a card: the two games as two segments and the three levels as three, the player's level of the game chosen first (both kept in the page's saved state). Then, for that game at that level (§4.8): the sentence ("Target, Intermediate: 31 numbers found out of 40."); the share large, "78%", over "of the numbers found"; "Of them, 25 of the day and 15 free.", only when the level has games of both kinds (step 3's board); the distribution, "Built in" (Target) or "Found in" (Riddle), a row each from the level's fewest to its most and "Not found", each its label tile, a bar drawn against the longest, its count of games, the latest game's row lit (the ink blue: on this page, as on the board, the blue says found); Target's "Counted apart": "With help: 4 · On a shortest way: 18". Nothing played at that level: the rows empty and "Nothing played at this level yet."; nothing played at all: "Nothing played yet. Your statistics gather here, one game after another.".
- **The milestones**, a card, the twin's: its sentence ("2 of 5 reached. They stay for good."), then a row each, in §4.8's order: a 40 dp badge (the ink blue tile with a check when reached, an empty outline else), the name, the line, then "Reached on 14 January", or how near: a few tiles filled up to the count when the target is 7 or less (the ink blue filled, an outline to come), past it a thin line, the ink blue on the keys' ground, and "3 of 7"; "Not yet" for a target of 1.
- **Your data**, a card: its line and the ink button "Open your data" (§7.18), drawn by step 8 with the page it opens (no button before it does something).
- **At rest when drawn** (§7.11's rule, not the twin's growing bars): a game or a level chosen changes the distribution in place, the bars growing or shrinking into the new ones; a fade under reduced motion. TalkBack reads a row as one sentence ("In 3 steps: 12 games. Your latest game.") and the streaks as "4, current streak. 12, longest streak.".

| What | English | Italian | Spanish |
|---|---|---|---|
| The page, its door | Your progress · See your progress | I tuoi progressi · Vedi i tuoi progressi | Tu progreso · Ver tu progreso |
| The streaks | Days in a row · current streak · longest %d | Giorni di fila · la serie in corso · la più lunga %d | Días seguidos · la racha actual · la más larga %d |
| Nothing | Nothing played yet. Your statistics gather here, one game after another. · Nothing played at this level yet. | Ancora nessuna partita. Le tue statistiche si raccolgono qui, una partita dopo l'altra. · Ancora nessuna partita a questo livello. | Aún no has jugado. Tus estadísticas se reúnen aquí, partida tras partida. · Aún no hay partidas en este nivel. |
| The sentence | %1$s, %2$s: %3$d number found out of %4$d. / %3$d numbers found out of %4$d. | %1$s, %2$s: %3$d numero trovato su %4$d. / %3$d numeri trovati su %4$d. | %1$s, %2$s: %3$d número encontrado de %4$d. / %3$d números encontrados de %4$d. |
| The share | of the numbers found | dei numeri trovati | de los números encontrados |
| Day and free | Of them, %1$d of the day and %2$d free. | Di cui %1$d del giorno e %2$d liberi. | De ellos, %1$d del día y %2$d libres. |
| Target's rows | Built in · In %d steps · Not found | Costruiti in · In %d passi · Non trovati | Construidos en · En %d pasos · No encontrados |
| Riddle's rows | Found in · In one attempt / In %d attempts · Not found | Trovati in · In un tentativo / In %d tentativi · Non trovati | Encontrados en · En un intento / En %d intentos · No encontrados |
| A row | one game / %d games · %1$s Your latest game. | una partita / %d partite · %1$s La tua ultima partita. | una partida / %d partidas · %1$s Tu última partida. |
| Counted apart | Counted apart · With help: %d · On a shortest way: %d | Contati a parte · Con aiuto: %d · Sulla via più corta: %d | Contados aparte · Con ayuda: %d · Por el camino más corto: %d |
| Milestones | Milestones · None reached yet. Each one stays, once it is. · %1$d of %2$d reached. It stays for good. / They stay for good. · Reached on %1$s · %1$d of %2$d · Not yet | Traguardi · Nessuno ancora. Ognuno resta, una volta raggiunto. · %1$d su %2$d raggiunto. Resta per sempre. / raggiunti. Restano per sempre. · Raggiunto il %1$s · %1$d su %2$d · Non ancora | Hitos · Aún ninguno. Cada uno se queda, una vez alcanzado. · %1$d de %2$d alcanzado. Se queda para siempre. / alcanzados. Se quedan para siempre. · Alcanzado el %1$s · %1$d de %2$d · Todavía no |
| Seven in a row | Seven in a row · A game won on its own day, seven days running. | Sette di fila · Una partita vinta nel suo giorno, sette giorni di fila. | Siete seguidos · Una partida ganada en su día, siete días seguidos. |
| Both in a day | Both in a day · Target and Riddle won on the same day. | Tutti e due in un giorno · Bersaglio e Indovinello vinti nello stesso giorno. | Los dos en un día · Diana y Adivinanza ganadas el mismo día. |
| The whole day | The whole day · All six of a day won: both games, every level. | Il giorno intero · Tutte e sei le partite di un giorno vinte: i due giochi, ogni livello. | El día entero · Las seis partidas de un día ganadas: los dos juegos, cada nivel. |
| Ninety numbers | Ninety numbers · Ninety numbers met, kept in your notebook. | Novanta numeri · Novanta numeri incontrati, tenuti nel tuo quaderno. | Noventa números · Noventa números vistos, guardados en tu cuaderno. |
| The shortest way | The shortest way · An advanced Target built on a shortest way, without help. | La via più corta · Un Bersaglio avanzato costruito sulla via più corta, senza aiuto. | El camino más corto · Una Diana avanzada construida por el camino más corto, sin ayuda. |
| On the end card | Milestone (the eyebrow; its line the milestone's) | Traguardo | Hito |
| Your data's card | Your data · Your games and your milestones, copied to a file to keep, or brought back from one. · Open your data | I tuoi dati · Le tue partite e i tuoi traguardi, copiati in un file da tenere, o ripresi da uno. · Apri i tuoi dati | Tus datos · Tus partidas y tus hitos, copiados en un archivo para guardar, o recuperados de uno. · Abrir tus datos |

### 7.18 Your data (Phase 2; Open 51)

**`:feature:settings` comes with its first page** (`data/`), the twin's Your data, reached from the progress page; Phase 3's settings page gives it a second door. Its sentence, then "On this phone" with what it holds ("31 games played, 24 numbers in the notebook, 2 milestones", a locale's list); **"Keep a copy"**, its line and "Save a copy" (the Storage Access Framework's create, `application/json`, the name of §4.15); **"Bring one back"**, its line and "Open a copy" (its open). A copy read is checked whole (§4.15); a good one is asked about in a dialog that says what it holds, from when, and what it takes the place of ("This phone holds nothing yet: nothing is lost." when so); "Bring it back" restores, "Not now" leaves everything. While it works, a line says so; at its end, what happened, or why not, with nothing changed. No permission: the system's picker hands the file over.

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Your data · That's The Number sends nothing: no account, no server. Your games stay on this phone, in Android's own backup when it is on, and in any copy you save. | I tuoi dati · That's The Number non invia nulla: nessun account, nessun server. Le tue partite restano su questo telefono, nel backup di Android quando è attivo, e in ogni copia che salvi. | Tus datos · That's The Number no envía nada: ni cuenta ni servidor. Tus partidas se quedan en este teléfono, en la copia de seguridad de Android cuando está activa, y en cada copia que guardes. |
| What it holds | On this phone · one game played / %d games played · one number in the notebook / %d numbers in the notebook · one milestone / %d milestones | Su questo telefono · una partita giocata / %d partite giocate · un numero nel quaderno / %d numeri nel quaderno · un traguardo / %d traguardi | En este teléfono · una partida jugada / %d partidas jugadas · un número en el cuaderno / %d números en el cuaderno · un hito / %d hitos |
| Keep a copy | Keep a copy · Your games, your milestones and your choices, in one file you keep where you like. · Save a copy | Tieni una copia · Le tue partite, i traguardi e le tue scelte, in un file che tieni dove vuoi. · Salva una copia | Guarda una copia · Tus partidas, tus hitos y tus preferencias, en un archivo que guardas donde quieras. · Guardar una copia |
| Bring one back | Bring one back · Open a copy saved before. It takes the place of what this phone holds, once you say yes. · Open a copy | Riprendine una · Apri una copia salvata prima. Prende il posto di ciò che c'è su questo telefono, dopo il tuo sì. · Apri una copia | Recupera una · Abre una copia guardada antes. Ocupa el lugar de lo que hay en este teléfono, cuando digas que sí. · Abrir una copia |
| Working | Saving the copy… · Reading the copy… · Bringing it back… | Salvo la copia… · Leggo la copia… · La riprendo… | Guardando la copia… · Leyendo la copia… · Recuperándola… |
| The question | Bring back this copy? · Saved on %1$s, it holds %2$s. · It will take the place of what this phone holds: %1$s. · This phone holds nothing yet: nothing is lost. · Bring it back · Not now | Riprendere questa copia? · Salvata il %1$s, contiene %2$s. · Prenderà il posto di ciò che c'è su questo telefono: %1$s. · Su questo telefono non c'è ancora nulla: non si perde niente. · Riprendila · Non ora | ¿Recuperar esta copia? · Guardada el %1$s, contiene %2$s. · Ocupará el lugar de lo que hay en este teléfono: %1$s. · En este teléfono aún no hay nada: no se pierde nada. · Recuperarla · Ahora no |
| Why not | That file is not a copy of That's The Number. · That copy comes from a newer That's The Number. Update the app, then open it again. · That copy is damaged, and cannot be brought back. Nothing was changed. · The copy could not be written there. Try another place. · That file could not be opened. · The copy could not be brought back. Nothing was changed. | Quel file non è una copia di That's The Number. · Quella copia viene da un That's The Number più recente. Aggiorna l'app, poi riaprila. · Quella copia è danneggiata, e non si può riprendere. Non è cambiato nulla. · Non si è potuto scrivere la copia lì. Prova un altro posto. · Quel file non si è potuto aprire. · Non si è potuto riprendere la copia. Non è cambiato nulla. | Ese archivo no es una copia de That's The Number. · Esa copia viene de un That's The Number más reciente. Actualiza la aplicación y vuelve a abrirla. · Esa copia está dañada y no se puede recuperar. No ha cambiado nada. · No se pudo escribir la copia ahí. Prueba otro sitio. · No se pudo abrir ese archivo. · No se pudo recuperar la copia. No ha cambiado nada. |
| Done | Copy saved as %1$s. · The copy is back: %1$s. · Close | Copia salvata come %1$s. · La copia è tornata: %1$s. · Chiudi | Copia guardada como %1$s. · La copia ha vuelto: %1$s. · Cerrar |

### 7.19 Sharing a result (Phase 2; Open 50)

The end card's "Share the result" opens a sheet (the twin's): its title, its line, **the picture as it will be sent**, then "Share the picture" (a PNG in the cache's `shared/`, handed over by a `FileProvider`, `${applicationId}.share`, declared in `:feature:game`'s manifest, which needs no permission) and "Share as text" (§4.16's text, through the system's chooser).

**The picture** (`ResultPicture`, 1080 × 1350): drawn on the Paper dress's light ground whatever the player wears (`PictureColors`), as the twin's; the name in its tracked capitals over a short rule in the pavone (§7.13: the app's own moment); the game's line ("Target · #12 · Intermediate", "Riddle · Free play · Base"); the date in the locale's long pattern. **Target**: a row a step, the line's steps in order, each a blank number tile (§7.2's ink blue, its edge, no numeral), the operation's key with its sign, a second blank tile, "=", and the result's blank tile, the last row's result the amber tile; under them "3 steps" large and ", with 1 help" when helped; given up, no rows and "X". **Riddle**: the level's attempts as a row of cells (a second row past five), each played one the ink blue with its arrow, the one that found the number amber, the ones left as empty frames; "3/6" large, or "X/6". Never a numeral of the puzzle. A tile is as large as the picture's width and height both allow, 112 px at the most, 48 px from every edge at the least (the twin's rule).

| What | English | Italian | Spanish |
|---|---|---|---|
| The button and the sheet | Share the result · Your game, without the number. · Share the picture · Share as text | Condividi il risultato · La tua partita, senza il numero. · Condividi l'immagine · Condividi come testo | Compartir el resultado · Tu partida, sin el número. · Compartir la imagen · Compartir como texto |
| The picture, said | The picture to share: your game, without the number. | L'immagine da condividere: la tua partita, senza il numero. | La imagen para compartir: tu partida, sin el número. |
| The game's line | %1$s · #%2$d · %3$s · %1$s · Free play · %2$s | %1$s · #%2$d · %3$s · %1$s · Gioco libero · %2$s | %1$s · #%2$d · %3$s · %1$s · Juego libre · %2$s |
| Its score | one step / %d steps · , with one help / , with %d helps (§7.9's) · %1$d/%2$d · X | un passo / %d passi · … · %1$d/%2$d · X | un paso / %d pasos · … · %1$d/%2$d · X |

---

## 8. Notifications and system surfaces

**The home-screen card «Today's numbers»** (Phase 3; the owner, §15, 20 Dec 2026, Open 46): **one card**, the twin's «Today's word» made for the two games, so that the two apps' cards stand on a home screen as one family's and say the same thing: which of today's games are done and which are still to play. As the twin's (its PLANNING §7.8 and ADR 0004, which Phase 3's planning session reads and brings here to this plan's detail):

- **The family's card**: the launcher's corner, the family's insets, its grounds (light, dark, as the phone, one of the family's colours), its finishes, its opacity and its ink rule, so that it reads beside the twin's; the pieces drawn as the app draws them (§7.2), the pavone spent on nothing the card does not earn (§7.13).
- **What it shows**: today's date and number; a row a game, Target and Riddle, at the player's level (Open 37), with its standing as today's card says it (§7.11: to play, under way, found, found with help, missed); the two streaks. Its forms as the twin's, measured on the family's reference sizes: tall, then a row, each part given up in the order the card can best spare it. What a row shows beside its standing (Target's target, the Riddle's attempts left, the other levels' marks) is the planning session's, on a board.
- **Touches**: a game's row opens that game of today at the player's level; the rest of the card, the start page.
- **Pushed, never polled** (§9): redrawn after a move that changes what it shows, once the write is committed; at midnight, by one inexact, non-wakeup alarm armed while a card is placed and taken away with the last card; on the clock's, the zone's and the language's broadcasts and when the app is updated.
- **Its settings page and the pin request**, as the twin's: the real card at its sizes, its ground, opacity and finish; Settings' row that asks the launcher to place it; the picker's preview drawn from a sample day.
- **The library**: Glance (`androidx.glance:glance-appwidget`, Apache-2.0, the twin's), a new dependency: the owner's approval is asked by Phase 3's planning session before it is built.

No other surface: no second card (the twin's notebook card has no counterpart until the owner asks), no notification but the reminder of Open 12, if the owner wants one.

## 9. Battery rules (non-negotiable)

No service, no polling, no wakelock, no exact alarm, no periodic worker. A game is idle when it is not touched: no animation runs on a page at rest. The home-screen card (§8) is redrawn when something tells it to, never on a timer: the one alarm it arms, at midnight, is inexact and does not wake the phone.

## 10. Permissions and manifest

None. `ForbiddenPermissions.kt` is the gate, and the build fails on the merged manifest.

---

## 11. Delivery phases

**Everything in VISION §8 is planned, in eight phases after the foundations, and each phase closes a version** (the owner, §15, 18 Dec 2026, «The versions from 1.0»; the road redrawn on 19 Dec 2026, Open 27 and 35; **the numbers moved under 1.0 on 20 Dec 2026**, «The versions: 0.x until the first release»): Phase 1 is 0.10.0, then 0.20.0, 0.30.0, and so on to 0.80.0, the app whole. The steps of ten leave room: a phase added between two takes a number between them (0.45.0), and a mend after a phase is a patch (0.10.1). **1.0.0 is the first release published on GitHub**, after whichever phase the owner chooses, and the phases after it go on from there (1.1.0, 1.2.0…, settled then); its `CHANGELOG.md` section says what the app is, the 0.x sections staying as the road that led to it. The version is `thatsthenumber.versionName`, bumped in the phase's last PR with its `CHANGELOG.md` section; the version code follows from it (0.20.0 is 2000, 1.0.0 is 10000), so every version installs over the one before. Every version is an ordinary one for `release.yml`, which stays as it is; a tag is pushed only when the owner asks.

Each phase ends with a merged PR, green CI, its acceptance met and something new to play: no version is a phase of plumbing alone. The phases need **a look on a physical device**.

**A phase opens with its planning session** (How it is made), and **a game is played on a prototype before its phase is planned** (Open 32): the owner plays it, the levels come from what the owner felt, the measures beside it. The steps written below for Phases 2 to 8 are what each must hold, not yet what a session builds from.

**How to run a step** (the family's): one step is one session. Read CLAUDE.md, the step and the files it names; build it with its tests (the domain's first); run `spotlessApply`, `test`, `:app:lintDebug` and `:app:checkForbiddenPermissions`; look at the screenshots the step changes; tick the step, record its decisions in §15, and add its line to `CHANGELOG.md`'s Unreleased section in the player's words. A step that changes a decision already recorded says so, and the owner confirms it before anything is built.

| Phase | Version | What can be played when it ends |
|---|---|---|
| 0 | 0.1.0 | Nothing: the foundations and the plan |
| 1 | 0.10.0 | Target and Riddle: today's at three levels, the archive and its calendar, free play, the streak |
| 2 | 0.20.0 | What a game leaves: the number's card, the Notebook, Progress, your data, sharing |
| 3 | 0.30.0 | The daily whole: first run, settings, sound, the home-screen card |
| 4 | 0.40.0 | Slide |
| 5 | 0.50.0 | The Lattice |
| 6 | 0.60.0 | Rule, if its prototype plays as a game of its own (Open 34) |
| 7 | 0.70.0 | Line |
| 8 | 0.80.0 | Everything, looked at again as one app |

The first plan's Phases 1 and 2 (the three scripts, 1.0.0 and 1.10.0, built 18 and 19 Dec 2026 and never released) are archived with their log in `docs/planning/01-2026-12-18-to-19.md`; their code is taken away by the new Phase 1's steps 1 and 2.

### Phase 0 — Foundations (0.1.0)

- [x] The build, the design system, CI, the keys, a placeholder page (17 Dec 2026, ADR 0001 and 0002)
- [x] The vision and this plan (18 Dec 2026); rewritten for the new daily (19 Dec 2026, §15)

### Phase 1 — The new daily (0.10.0; built as 1.0.0)

Planned to the detail a session builds from (§15, 19 Dec 2026, «The new daily planned»): §4.1 to §4.6, §4.8, §4.9, §4.12, §4.13, §5, §6.1 to §6.3, §7.1 to §7.13. Open 35 to 40 were answered by the owner, who took every proposal (§15, 19 Dec 2026): nothing waits for an answer. Six steps, each a session and a PR, in this order; step 3 stops for the owner's look. What the first plan built and this one keeps (the build, the shell, the start page's frame, the calendar's frame, `DayTicker`, the settings, `SeededRandom`, `DailyCalendar`, the tile's thickness, the accent, `ChoiceSegments`) is changed in place, never written anew.

- [x] **Step 1, the domain** (19 Dec 2026; the scripts' code moved aside rather than taken away, Open 41). `:core:model`'s new types (§5) and `:core:domain`'s `target/` (`Operation`, `TargetPuzzle`, `Target` with its refusals, undo, start again, give up and help, `Solver`, `TargetLevel`, the base pool and `TargetGenerator`), `riddle/` (`Clue` and its catalog, `RiddlePuzzle`, `Riddle` with its refusals and bounds, `RiddleLevel`, `RiddleGenerator`), `daily/` (`Dailies` for the two games, `Streaks` by §4.8, `ArchiveMonth` with two games), `level/` (`FreePlay`), `game/` (`leave`, `resume`). Every value `tools/reference/games.py` prints pinned in a test (`Reference.kt`, written anew); every case of §4.12 named in one; `MeasuresTest` rewritten to pin §4.9's tables on the engine's own puzzles (Target: the steps of every base puzzle and of a year of each level's dailies; Riddle: the reasoner and the directions alone over a year of each level). **Taken away**: the scripts, the families, the numerals, the feedback and Hard, their pools and orders, the old `Reference.kt` and `MeasuresTest`; `tools/reference/daily.py` and `free.py`, and `tools/measure/daily_attempts.py` and `levels.py` (kept in the history). No Android in either module.
- [x] **Step 2, the data** (19 Dec 2026; Open 41's proposal: `:feature:game` and `:feature:home` out of the build, their sources kept for steps 4 and 6 to change in place, which bring them back; the app on a provisional page). `ThatsTheNumberDatabase` version 1 rewritten (§5): the entities, `GameDao`, the schema exported anew and `SchemaTest`'s `COMMITTED` holding its hash alone; `GameRepository` for the two games (dailies at three levels, free games, practice, a month, help, undo and start again); `Stored` and `StoredTest` for the new names; `SettingsRepository` with the two levels and the first plan's keys removed. Tested on Robolectric: a game of each kind at each level begun, played, undone (Target), taken up after the process is gone and finished; the unique index; a free game drawn once by two touches; an untried free game giving way and its puzzle coming again; a left one read back as left; a practice numbered and taken up.
- [x] **Step 3, the board** (19 Dec 2026; the owner took Open 42 to 45's proposals, §15, «Phase 1, step 3: the board»). Target's page, Riddle's page (the board at both of its levels and the keypad) and the start page, drawn with the real components on a 360 dp phone in both dresses, light and dark, in English and Italian, at the moments that matter (a number chosen, a step made, the help, a refusal, the end won and lost; a Riddle with two attempts made, a row folded, a number crossed out; today's card with one game found and one to play; the calendar with two marks a day), as a private page of pictures (as the first plan's boards). **The owner looks**, says yes or asks for a change; what is changed is recorded in §15 and written into §7.
- [x] **Step 4, Target's page.** `:feature:game`'s Target (§7.3, §7.5 to §7.8): `TargetUiState.of(game, chosen, operation, line)`, its view model (the help, undo, start again, give up, the day's levels, leaving), the page, the end card; its words in the three languages (§7.9). Tests from states at the three levels, with `assertAccessible()` and `walkPage()`, six numbers on a 320 dp phone, the hand's moments with the clock stopped (as `GameHandTest`); the screenshots looked at. **Taken away**: the scripts' page, keyboards, grid and their tests.
- [x] **Step 5, Riddle's page.** (19 Dec 2026; §15, «Phase 1, step 5: the Riddle's page».) `:feature:game`'s Riddle (§7.4 to §7.8): its state, view model and page, the board with its folds and the cross out, the keypad, the end card; its words and the clues' in the three languages. Tests as step 4's, with a board of 200 at twice the text size and the keypad with a hardware keyboard.
- [x] **Step 6, the start page, and version 1.0.0.** (19 Dec 2026; §15, «Phase 1, step 6: the start page, and version 1.0.0».) `:feature:home` for the two games (§7.11, §7.12): today's card, its button and the streaks, the calendar with two marks a day and a day opened, free play with the two games and their levels, Hard's row taken away; the shell's routes for the two pages. Tests from states, the view model through the real engine and Room, midnight passing with the page open; `assertAccessible()`, `walkPage()`, the three languages; the screenshots looked at. `thatsthenumber.versionName` to 1.0.0; `CHANGELOG.md`'s 1.0.0 section written anew for the two games and its 1.10.0 section taken away (never released, Open 28); the README's description, features, roadmap and pictures.

**Acceptance:**
- [x] Today's Target and Riddle at each level played from the start page, closed in the middle and taken up again (a test through the view models, Room and the real engine: `HomeViewModelTest`, 19 Dec 2026; then on a phone, the owner's word, 20 Dec 2026).
- [x] The same date gives the same six puzzles in every test run, and they are the reference's; every base puzzle has a shortest way of two steps and none of one; every Riddle of a year of every level has its clues leaving its number alone.
- [x] A missed day caught up from the calendar without mending the streak; a day won at one level and lost at another counts; a free game of each kind at each level played to its end from the start page.
- [x] At twice the text size and on an open foldable nothing is cut, on the start page and on both games' pages at every level; six numbers whole on a 320 dp phone.
- [x] On a phone: the start page across midnight, a game of each kind at each level, TalkBack through a Target and a Riddle. The owner's, on CI's APK of 1.0.0, after the trial's APK is uninstalled (the owner's word, 20 Dec 2026).

### Phase 2 — What a game leaves (0.20.0)

Planned to the detail a session builds from (§15, 20 Dec 2026, «Phase 2 planned»): §4.7, §4.8, §4.9's third and fourth tables, §4.12's Phase 2 cases, §4.14 to §4.16, §5's version 2 and backup, §6.4, §7.5's additions, §7.11's two doors, §7.15 to §7.19. Open 8 and 47 to 53 were answered by the owner, who took every proposal (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): nothing waits for an answer. Step 1 begins after the mend of Open 53, below. No new dependency: kotlinx.serialization is in the catalog (the shell's), and `:core:domain` takes it for the backup file; the `FileProvider` is AndroidX core's (`androidx-core-ktx`, in the catalog and the build already). Eight steps, each a session and a PR, in this order; step 3 stops for the owner's look, step 4 for the owner's reading.

- [x] **Before step 1, the Riddle's base level mended** (20 Dec 2026, B; Open 53 and 54; a Phase 1 rule, in a session of its own). Measured and on the prototype (20 Dec 2026): `tools/measure/riddle_base.py` measures ten variants over ten years, and the prototype's base Riddle plays the two best, A and B, beside the level as it was (Open 54). **The owner plays them and chooses** (Open 54). The rule chosen is written into §4.3 and §4.9, `tools/reference/games.py` and its printed values, `Reference.kt` and `MeasuresTest`, and `tools/measure/notebook.py`'s figures in §4.9 and §4.8 measured again; the base dailies already stored keep their puzzles. Its line in `CHANGELOG.md` says the base Riddle changed (§6.3).
- [x] **Step 1, the domain** (20 Dec 2026; §15, «Phase 2, step 1: the domain»). `:core:model`'s `NumberCard`, `NumberKind`, `Abundance`, `NumberFact`, `NotebookEntry`, `NumberStanding`, `Milestone`, `Statistics`; `:core:domain`'s `facts/NumberCard` (§4.7), `notebook/Notebook` (§4.14), `progress/Statistics`, `Milestones` and `Streaks.longest` (§4.8), `backup/Backup` and `BackupCodec` (§4.15, kotlinx.serialization, the plugin and the library from the catalog), `share/ShareText` (§4.16). Tested: every fact from 1 to 9999 against `tools/reference/facts.py` (`FactsReference.kt`: the counts, the checksums, the twenty cards whole), every case of §4.12's Phase 2 lines but the backup's checks against the database (step 2's) and the picture (step 5's). No Android in either module.
- [x] **Step 2, the data** (20 Dec 2026; §15, «Phase 2, step 2: the data»). `ThatsTheNumberDatabase` version 2: `milestones`, `Migration1To2` and its test, `SchemaTest`'s `COMMITTED` with version 2's hash and a version 1 file with games taken through it (§5); `GameDao.observeCounted()`; `GameRepository.save` checking the milestones in the transaction that ends a game and answering the ones reached; `ProgressRepository` (the counted games, the milestones); `BackupRepository` (the copy, `fits`, the restore in one transaction, then the settings); `Stored` for the milestones' names, pinned by `StoredTest`. Tested on Robolectric: a game that ends unlocking a milestone once and never again; a practice and a game under way unlocking nothing; the round trip of a phone with every kind of game through a file and a clean database; every `Damaged` case of §4.12 leaving the database as it was.
- [x] **Step 3, the board** (20 Dec 2026; the owner approved it and took Open 56 and 57's proposals, §15, «Phase 2, step 3: the board»). The end card with its card and a milestone, the share sheet and both pictures, the Notebook (the first hundred with every standing, a lens, a number opened, a number not met), the progress page (Target and the Riddle, a level with nothing played, the milestones some reached), Your data with its question and a refusal, and the start page with its two doors, drawn with the real components on a 360 dp phone, light and dark, in English and Italian, from a month of games played by the engine (as Phase 1's step 3). **The owner looks**, says yes or asks for a change; what changes is recorded in §15 and written into §7.
- [x] **Step 4, the notes** (20 Dec 2026; read by the owner, every one kept, §15, «Phase 2, step 4: the notes read»; §6.4, Open 8): every note drafted in the three languages, each with its source checked (the session reads the source, never writes from memory), `notes.xml` in `:core:designsystem`, `Notes.kt`, `NotesTest`. **The owner reads them** before the PR is merged; a note the owner doubts leaves.
- [x] **Step 5, the end page** (20 Dec 2026; §15, «Phase 2, step 5: the end page»). `:feature:game`: the card under the end card (`NumberCardView`, §7.15, in `:core:designsystem`), the milestone said (§7.5), "Share the result", its sheet, `ResultPicture` and the `FileProvider` (§7.19); their words. Tests from states at the three levels of both games (a prime, a square and a Fibonacci number, a note, 840's divisors on a 320 dp phone, twice the text size, an open foldable, `assertAccessible()` and `walkPage()`), the milestone's arrival with the clock stopped (as `TargetHandTest`), the picture drawn and read (no numeral of the puzzle), the share text through the view model; `:app:checkForbiddenPermissions` with the provider in.
- [x] **Step 6, the Notebook** (20 Dec 2026; §15, «Phase 2, step 6: the Notebook»). `:feature:notebook` (§7.16): `NotebookUiState.of(entries, hundred, opened, lens, query)`, its view model (the counted games read, the hundred, the number opened, the lens and the field in the saved state), the page, the hundred's cells; the start page's card (§7.11) and the shell's `NotebookKey`. Tests from states, the view model through Room and the real engine (a game played to its end, its number in the Notebook at once), `assertAccessible()`, `walkPage()`, the three languages.
- [x] **Step 7, the progress page** (20 Dec 2026; §15, «Phase 2, step 7: the progress page»). `:feature:progress` (§7.17): `ProgressUiState.of(games, milestones, settings, today, kind, level)`, its view model, the page, the distribution's rows, the milestones; the start page's foot made its door; the shell's `ProgressKey`. Tests as step 6's, with a level of nothing played and every milestone reached and not.
- [x] **Step 8, Your data, and version 0.20.0** (20 Dec 2026; §15, «Phase 2, step 8: Your data, and version 0.20.0»). `:feature:settings`' `data/` (§7.18): its view model on the Storage Access Framework, the question, the outcomes; the shell's `DataKey`, from the progress page. Tests: `DataViewModelTest` on real files (saved, read, refused for each reason, restored), the page in its states and the three languages. `thatsthenumber.versionName` to 0.20.0; `CHANGELOG.md`'s 0.20.0 section; the README's features, roadmap and pictures (the Notebook, the progress page, the end card with its card).

**Acceptance:**
- [ ] Every fact on a card tested over its whole range (1 to 9999 against the reference), and every note's source read by the owner.
- [ ] A game won that reaches a milestone says it once, on its end card, and the progress page keeps it with its date; a practice and a free game left change no statistic they should not (§4.8).
- [ ] A copy saved, the app's data cleared, the copy brought back with every game, number and milestone, every game under way taken up where it was (on the JVM, then on a phone); a damaged copy, a newer one and another app's file refused with nothing changed.
- [ ] A result shared as a picture and as text, from a daily and a free game, and neither says the number.
- [ ] At twice the text size and on an open foldable nothing is cut, on the Notebook, the progress page, Your data and the end page with its card; the share sheet and the question too.
- [ ] On a phone: the Notebook after a week of play, the progress page, a copy saved and brought back across an uninstall, TalkBack through a card and a hundred. The owner's, on CI's APK of 0.20.0.

### Phase 3 — The daily, whole (0.30.0)

- [ ] `:feature:onboarding` and the guided first game, in Target at the base level
- [ ] `:feature:settings`; the sounds, from a script
- [x] The mark and the app's colour, chosen by the owner on a board (Open 6), ahead of its phase (19 Dec 2026, §7.10)
- [ ] TalkBack through a whole game of each kind on a phone
- [ ] `:widget`: the home-screen card «Today's numbers» (§8), as the twin's, with its settings page, the pin request and the picker's preview; Glance approved by the owner first

**Acceptance:** somebody who has never seen the app wins their first Target without reading a rule; the daily lacks nothing the vision promises for it; on a phone, the card beside the twin's reads as the same family's, says after a game which of today's games are done, and turns to the new day at midnight without the app opened.

### Phase 4 — Slide (0.40.0)

- [ ] A prototype played by the owner (Open 32), Problems' entry rule settled on it (Open 9)
- [ ] The engine with §4.12's cases; the measure of §4.10 taken again on it
- [ ] The generator of the Problems and its frozen file
- [ ] `:feature:slide`: Classic with its milestones, the Game of the day, Problems; its tables in the database, with the migration and its test
- [ ] Signs and Quotients as prototypes, shown to the owner, built only on the owner's word

### Phase 5 — The Lattice (0.50.0)

- [ ] A prototype played by the owner (Open 32), with Open 10 tried on it
- [ ] The solver by reasoning and the generator; the ladder's first hundred grids, frozen and tested
- [ ] `:feature:lattice`: the grid, notes in a cell, the sign, the end card

### Phase 6 — Rule (0.60.0)

- [ ] A prototype played by the owner (Open 32, 34): if it plays as the Riddle again, Rule leaves and the road ends a phase sooner
- [ ] Planned in its own entry of the log before it is built: the rules' list by level, how many tests a game allows, the exam, the board of the hundred numbers

### Phase 7 — Line (0.70.0)

- [ ] A prototype played by the owner (Open 32); planned in its own entry of the log. The smallest game and the last to come: if the road has grown long when it is reached, it is the first the owner can leave out

### Phase 8 — Everything, as one app (0.80.0)

- [ ] The start page with every game on it, looked at again as a whole; the guided first game and the settings reread for the games that came after them
- [ ] The Baseline Profile; the README's pictures, drawn by a test
- [ ] Every generator, order, grid and problem pinned for good (Open 13); `CHANGELOG.md`'s section

### Google Play and F-Droid (optional, later)

Not scheduled.

---

## 12. Testing strategy

- **The domain first**: every rule that decides a step, a clue, a direction, a puzzle, a date or a streak has its test before its page.
- **Whole ranges, not samples**: Target's base pool walked whole (every puzzle's shortest way of two steps, none of one); every clue tested over every number of every range; a year of each level's dailies generated and checked (Target's fewest steps, Riddle's clues leaving one number); every shipped grid solved.
- **What is true of a number is walked whole**: every fact of the card for every number from 1 to 9999, against `tools/reference/facts.py`, which computes each a second way (Phase 2).
- **What is generated is pinned**: the seeded generator by its first values, the base pool by its count, ends and checksum, the orders by their first places and checksums, the puzzles of seven dates and the first free games against `tools/reference/games.py`.
- **Pages from states**, with `assertAccessible()`, `walkPage()` and their screenshots.
- **A page's motion, with the clock stopped**: the test tells the page of every state it writes and counts each moment from the frame that draws it; a view model's test has the database answer on the thread that asks. A test that is red once and green once on the same files is a fault to find, not a run to repeat (§15, 19 Dec 2026, in the archive).
- **Migrations**, each with its test, from the first release. `SchemaTest` pins every version's identity hash as it was committed, asks the code for its own, and opens the first release's file, with a game in it, through the builder the app uses.

## 13. Working with Claude Code

- Read CLAUDE.md, VISION.md and the step before touching anything. A session starts from the repository alone: what it needs and does not find here is asked, not guessed.
- A phase whose part of this plan is not yet at Phase 1's detail is planned first, in a session of its own (How it is made); a game is played on a prototype before it is planned (Open 32).
- Never invent a game, a rule, a number's fact or an answer the owner has not given: a doubt is a question in §15's Open, with a proposal.
- A figure in this plan comes from a script in `tools/measure/`; a design is felt on a prototype before it is promised.
- The names of §13 of the vision never enter the code, the strings or the README.

## 14. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Too many games, each half done | One phase, one game, one version: a game is whole before the next begins, and the daily is whole (0.30.0) before any other (§11) |
| A game right on paper and dry in the hand | The first daily was: so every game is played on a prototype before it is planned (Open 32), and its levels are the owner's to feel on a phone |
| Target too easy or too hard for a person | The levels' steps are a search's (§4.9); the owner found the prototype's right; the help shows a step without playing it; the levels may change until the app is whole |
| A Riddle that cannot be won | It cannot happen: every clue set leaves its number alone, and a year of every level is checked in a test (§4.3, §12) |
| The whole app far away, and nothing in the owner's hands meanwhile | Every phase ends on something to play and on a version that can be installed |
| A wrong fact on a card or in a clue | Facts and clues computed and tested over whole ranges; notes with a checked source, read by the owner |
| A generator that must change after the app is whole | It cannot: from Phase 8 the rules and seeds are pinned (Open 13), and a game begun keeps its puzzle |
| Problems that are not puzzles | Nothing is shipped until the entry rule is settled on a prototype (Open 9) |
| A name or a look too near another's | Own names and own look throughout; the registers checked by hand before the release (Open 4, done 19 Dec 2026) |
| A new session builds on what it guesses | A phase is planned before it is built, in the repository; `tools/reference/` gives the engine's tests values that do not come from the engine |

---

## 15. Decisions log and open questions

### Open

What is still to decide, in one place, each with a proposal. A new question is written here and asked before it is built. The questions the first period closed are in `docs/planning/01-2026-12-18-to-19.md` (Open 1 to 7, 11, 14 to 23).

- [x] **8. The notes** (§6.4): how many for Phase 2, and which numbers. The first proposal, "every number that a daily of the first year hides and that has a story", no longer chooses: a year of the six dailies meets 585 numbers (§4.9). **Proposal** (Phase 2's planning, 20 Dec 2026): **fifty numbers up to 999**, each for a story that a source can show, written by step 4 with the source read, and read by the owner: 6 (the first perfect number, 1 + 2 + 3), 8 (with 1, the only cube among the Fibonacci numbers), 9 (a multiple of 9 has digits that add up to one), 10 (why we count in tens), 11 (the test of its multiples, the digits' alternating sum), 12 (the first abundant number; the dozen), 15 (every line of the 3 × 3 magic square), 17 (the polygon Gauss drew with ruler and compass), 25 (3² + 4² = 5²), 26 (the one number between a square and a cube), 28 (the second perfect number), 30 (the largest number whose smaller numbers with no factor in common with it, 1 apart, are all prime), 36 (square and triangular, the first after 1), 37 (111 = 3 × 37, and so 222, … 999), 55 (the largest number both triangular and a Fibonacci number), 60 (the Babylonians' base, still in our minutes), 64 (a square, a cube and a power of two; the chessboard), 70 (the smallest weird number), 81 (1/81 = 0.012345679…), 89 (1/89 and the Fibonacci numbers), 100 (the first ten odd numbers added; the first four cubes added), 113 (355/113, π to six decimals), 120 (1 × 2 × 3 × 4 × 5), 127 (a Mersenne prime, 2⁷ − 1), 144 (the only square among the Fibonacci numbers past 1), 153 (the cubes of its digits added), 163 (e^(π√163), nearly a whole number), 196 (reversed and added, never known to reach a palindrome), 210 (2 × 3 × 5 × 7), 216 (3³ + 4³ + 5³ = 6³), 220 and 284 (the first amicable pair), 233 (a Fibonacci prime), 256 (2⁸, a byte's values), 360 (the circle's degrees, 24 divisors), 365 (10² + 11² + 12² = 13² + 14²), 370, 371 and 407 (the cubes of their digits added, as 153), 495 (where Kaprekar's routine leads every three digits), 496 (the third perfect number), 541 (the hundredth prime), 561 (the smallest Carmichael number), 641 (Euler's divisor of 2³² + 1), 666 (1 to 36 added; the squares of the first seven primes added), 720 (1 × 2 × … × 6), 729 (3⁶ = 9³ = 27²), 945 (the smallest odd abundant number), 987 (the largest Fibonacci number of three digits), 997 (the largest prime of three digits). Each line here is a candidate, not yet a fact checked: step 4 reads its source, and a story that its source does not bear out leaves. Measured (`tools/measure/notebook.py`, ten years of dailies, the base Riddle mended): one game in eight (13.0% of the six dailies) ends on one of them, 28% of the base Targets and 19% of the base Riddles, 4% to 5% at the advanced level; every one of the fifty is met. The vision's examples, 1729, 6174 and 142857, are past 999: no game of the day meets them. The alternative: fewer notes (twenty), all on numbers of the base and intermediate levels, where they are met most. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [ ] **9. Slide's Problems and Game of the day**: where a tile enters in a problem; the day's game's length; whether the classic has an undo. Proposals after the prototype; no undo.
- [ ] **10. The Lattice's second sign and the boxes** (§4.11).
- [ ] **12. A daily reminder**, as the twin's. Proposal: none.
- [x] **46. A home-screen card** (§8). The plan had none. **Closed by the owner** (§15, 20 Dec 2026, «The home-screen card in Phase 3»): one card, «Today's numbers», as the twin's, in Phase 3.
- [x] **13. What is a contract, and from when.** Closed by the owner (§15, 18 Dec 2026, «The versions from 1.0»), who took the proposals and then moved the versions: the version is bumped at every phase, and a tag is pushed only when the owner asks, as an ordinary release (`release.yml` unchanged); the database is a contract from 1.0.0, every change with its migration and its test, so that a phone that follows the versions never loses a game; the daily's orders, the grids and the problems may still change until 1.90.0, where they are pinned for good, a version that changes one saying so in its `CHANGELOG.md` section, and a game already played keeps its number because the number is stored with it. The road redrawn for the new daily ends at 1.70.0 (Open 35), where the same holds.
- [x] **24. What the daily is, from now** (§15, 19 Dec 2026, «The daily changes»). The owner chose Target and Riddle on the prototype. Proposal, as the prototype plays them: **two games a day, each at the three levels**, the same for everyone at each level and changing at local midnight (six numbers a day); the start page shows today's two games, each opening at the player's level (a setting, Medium until changed) with the day's other levels one touch away; the archive and its calendar as now, a day marked per game; free play as now, without end at a chosen level; **the streak per game**, a day counting when its daily was won at any level on its own date. The alternative: one daily per game, at one level for everyone, and the levels in free play only. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **25. Target's rules** (the prototype's «Bersaglio», whose levels the owner found right). Proposal, as the prototype: a target and a few numbers; two numbers and one of the four operations make a new number in their place; each number is used once, not all are needed; a result is always whole and above zero (a subtraction and a division are taken the larger first; a division that is not exact, or a subtraction that makes zero, is said and costs nothing); undo and start again at any time; **a help** that shows the next step of a shortest way from where the player stands, a game won with help counting for the streak and marked; giving up shows a shortest way. Base: four numbers from 1 to 9, + − ×, a target from 11 to 60 reached in two steps and never in one; Intermediate: four numbers from 1 to 10 and one of 10, 15, 20, 25, the four operations, a target from 40 to 200 reached in three steps and never in fewer; Advanced: four numbers from 1 to 10 and two of 25, 50, 75, 100, a target from 101 to 999 reached in three or four steps and never in fewer (`tools/measure/prototype.mjs`: 84% in three, 16% in four). No score beyond the steps taken; the end card shows a shortest way and the target's card. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **26. The Riddle's levels, harder** (the owner: «Quelli di Indovinello un po semplici»). The first version was easy for a reason that can be counted: at its base level the number was between 1 and 50 with six attempts, and six directions alone find any of 63 numbers, so the clues were never needed. Proposal, the prototype's second version (`tools/measure/prototype.mjs`, 300 games a level, a reasoner who keeps every clue and direction and plays the middle number still standing): **Base**, 1 to 100, six attempts, two clues at the start and four more, simple clues (even or odd, a multiple of 3, 5 or 10, the last digit, the tens, the sum of the digits, above or below a round number): 3.04 attempts on average, 4 at the most, the directions alone winning 46% of the games; **Intermediate**, 1 to 200, five attempts, one clue at the start, adding primes, squares, the multiples to 12, a palindrome, digits all different: 3.64, 5 at the most, the directions alone 15%; **Advanced**, 100 to 999, five attempts, one clue, adding the count of divisors, cubes, triangular numbers and what a number is not a multiple of, typed on a keypad with the range left in view, since a board of 900 numbers does not fit a page: 3.99, 5 at the most, 4%. At every level all the clues together leave one number only, so a game is never lost by chance; a person needs more attempts than the reasoner. On the board a number the directions have ruled out is greyed and a row of ten wholly ruled out is folded away; a number can be crossed out by hand. To be felt on the prototype before it is taken. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **27. The three scripts leave the game** (the owner: «Delle tre scritture non mi manca niente, possono restare fuori dal gioco»). What follows, proposed: **Bridge leaves the road** (it is the three scripts at once); **Count leaves the road**, since Target is Count made the daily; Line moves up to 1.70.0, and the last phase, everything as one app, becomes 1.80.0. Rule stays, its planning saying how it differs from the Riddle (a hidden rule answered yes or no, then an exam, against a hidden number). Slide's Lenses keep the Roman numerals and binary as a way to write a tile, and the number's card keeps a number's numeral and binary form as facts about it. The launcher mark, 2 and 3 with the 6 they make, stays: it is Target's gesture now. The game's line, *That's The Number*, stays the line every number found or built is greeted with. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **28. What is built, and the versions.** No version was released and no tag pushed, so no phone holds a game to keep. Proposal: the building sessions take away what was the scripts' (the scripts, families, numerals, pools and orders of the daily, the marks and the keys' marks, the keyboards, the grid, Hard's rules, `MeasuresTest`'s pools, `tools/reference/`'s daily and free orders and `tools/measure/`'s scripts that measure them, kept in the history) and keep the rest: the build, CI and the keys; the design system (the tile and the key as pieces to play with, the accent, the words' shape); the shell; the data's shape (a game and its moves, saved one by one and played again to take it up), the settings, the ticker, the injected clock; the start page, the calendar, the archive, the streak, free play's draw. **The database's version 1 is rewritten in place**, since Open 13 makes it a contract from the first release and none was made; a phone with the trial's APK is uninstalled first. **The version starts again from 1.0.0**: 1.0.0 and 1.10.0 were never released, their `CHANGELOG.md` sections are rewritten for what the new phases bring, and until then `thatsthenumber.versionName` stays 1.10.0 (a version code that went down would not install over the trial's APK). **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **29. Hard.** Proposal: Hard leaves both games; the three levels carry the difficulty. The alternatives: Target's Hard asks for every number to be used; the Riddle's Hard greys nothing on the board. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **30. The names and the subtitle.** Proposal: **Target / Bersaglio / Diana**, **Riddle / Indovinello / Adivinanza**; the subtitle, «One number a day. Three ways to write it.», no longer true, becomes **«A number to build, a number to find.» / «Un numero da costruire, uno da trovare.» / «Un número que construir, otro que encontrar.»** **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **31. How the change is made.** Proposal: once Open 24 to 30 are answered, a planning session that builds nothing rewrites VISION §1, §2, §5, §6, §8 and §9 for the new daily, for the owner's approval, and this plan's §2, §4 to §7 and §11 to the detail Phase 1 had, with the measures in `tools/measure/` and the reference values in `tools/reference/`; its PR changes the documents only. Then the building sessions, one step each, starting from the domain. The prototype stays in `tools/prototype/` as the rules' first form, never shipped and never read by the build. **Closed by the owner** (§15, 19 Dec 2026, «Open 24 to 31 closed»): the proposal taken.
- [x] **32. A prototype before each game is planned** (§15, 19 Dec 2026, «Open 24 to 31 closed»). The daily's first rules looked right on paper and a solver's figures, and only the hand found them hard and dry; the prototype settled in a day what the plan had not. Proposal: Slide, the Lattice, Rule and Line are each played by the owner on a prototype page (as `tools/prototype/`) before their phase's planning session, and their levels are taken from what the owner felt, with the measures beside it. **Closed by the owner** (§15, 19 Dec 2026, «The new daily planned»): the proposal taken.
- [x] **33. Slide's Lenses** (VISION §8). They were the same game written in another script (exponents, binary, Roman numerals), a mode that belonged with the three scripts. Proposal: Lenses leave; Slide keeps the classic with its milestones, the Problems and the Game of the day, which have the precise goals the owner asks for. **Closed by the owner** (§15, 19 Dec 2026, «The new daily planned»): the proposal taken.
- [x] **34. Rule beside the Riddle** (VISION §8). Both hide something on a board of numbers to be found by asking: the Riddle a number, Rule a property (a yes or a no for each number tried, then an exam). Proposal: Rule stays on the road, and its prototype (Open 32) says whether it plays as a game of its own; if it plays as the Riddle again, it leaves, and the road ends a phase sooner. **Closed by the owner** (§15, 19 Dec 2026, «The new daily planned»): the proposal taken.
- [x] **35. One phase for the new daily, and the road to 1.70.0** (§11). The first plan built its daily in two phases, 1.0.0 (today's number) and 1.10.0 (the start page, the archive, free play, the streak). Their frame is built and is changed in place, so the new daily needs one phase less to reach the same place. Proposal: **one Phase 1, 1.0.0, in six steps**, two games at three levels with the archive and its calendar, free play and the streak; then What a game leaves (1.10.0), the daily whole (1.20.0), Slide (1.30.0), the Lattice (1.40.0), Rule (1.50.0), Line (1.60.0), everything as one app (1.70.0). The alternative: two phases as before, 1.0.0 the two games of today alone and 1.10.0 the rest, and the road to 1.80.0. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **36. The first daily** (§4.5). `Dailies.FIRST` is 18 December 2026, the first plan's: the new daily keeps it, so #1 is the same day as before and the archive begins there. Proposal: keep it. The alternative: the day 1.0.0 is released, which is not known yet and would leave the reference's dates unpinned until then. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **37. One level a game, for the day and for free play** (§4.1, §7.3, §7.11). Proposal: the player's level is a setting, one for Target and one for Riddle (`level_target`, `level_riddle`), the intermediate until changed; the start page's today's card and free play open at it; the game page's three segments open the day's game at another level and keep it as the player's, and so does free play's choice. The alternatives: one level for both games; or the daily's level apart from free play's. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **38. A day's result and the streak, with three levels** (§4.8, §4.13, §7.12). Proposal: a game's day is **won** if any of its three levels was won on its own date, help or none; the calendar draws the best of the three (won, then under way, then lost, then not played); **the streak ends at once only when every level of today is lost**, and stands while one is still to play. The alternative: only the player's level counts, and the other two are practice. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **39. Target's base level from a frozen pool, the others generated** (§4.2, §6.2, §4.9). A generator at the base level repeated a puzzle on 1095 days of ten years: two steps among four numbers from 1 to 9 are few. Proposal: the base level takes the 6334 puzzles in a frozen order (seventeen years before one comes back); the intermediate and advanced levels are generated, and repeat a puzzle on 74 and 14 days of ten years, a puzzle met again and never a wrong one. The alternative: a generated level that skips a puzzle already given, which needs every earlier day made again to know it. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **40. Riddle's board up to 200** (§7.4). At the intermediate level the board is twenty rows of ten, each cell about 31 dp on a 360 dp phone: under the 48 dp target, as the calendar's days, and longer than the page until rows fold away. Proposal: the board, its cells dense targets, the page scrolling while it is longer, as the prototype played it; step 3's board shows it. The alternative: the keypad at the intermediate level too, which loses the board's picture of what is ruled out. **Closed by the owner** (§15, 19 Dec 2026, «The vision approved, Open 35 to 40 closed»): the proposal taken.
- [x] **41. The three scripts' code, and the app between step 2 and step 6** (§11). Step 1 was to take away the scripts' domain; but `:core:data`, the game page and the start page are built on it, and taking it away breaks the build until steps 2, 4 and 6 have replaced them. Step 1 moved it aside instead, as it stands, under `scripts` packages (`core.domain.scripts`, `core.model.scripts`), with its tests and its reference (`tools/reference/daily.py`, `free.py`, `tools/measure/daily_attempts.py`, `levels.py`), so the app still builds and plays the scripts. The same knot comes back at step 2: the database rewritten for the two games leaves the scripts' pages without their repository, and the new pages come only with steps 4 to 6. Proposal: **step 2 takes the scripts' pages out of the shell** and, with them, every piece of the scripts' code that then has no user (the domain's, the model's, the data's, the pages' scripts code, and their tools); **the app opens on a placeholder page** ("The new daily is being built", in the three languages) until step 4, which puts on it a provisional way into today's Target at each level, then step 5 the Riddle's, and step 6 the start page in its place; the design system's marks and the scripts' words leave with step 4, their last user. The alternative: step 2 keeps the scripts' tables beside the new ones in version 1, and the old pages working, until step 6: version 1 would hold for a while tables that leave before 1.0.0, and step 2's work would be done twice. **Closed by the owner** (§15, 19 Dec 2026, «Phase 1, step 2: the data»): the proposal taken.
- [x] **42. Target's actions** (§7.3; found by step 3's board). Drawn as §7.3 says, four ink buttons that wrap, the advanced level's page is 695 dp high at its start (six numbers in two rows) and 667 dp after two steps: on a 640 dp phone "Give up" is off the screen, where §7.3 wants nothing to scroll. Proposal: **one row of four quiet buttons**, a quarter of the column each, on the keys' neutral ground (`surfaceContainerHighest`), the words in `labelMedium`, two lines at the most: the same page is 643 dp, and the actions weigh less than the numbers. "Ricomincia" and "Mi arrendo" fit; twice the text size is step 4's `walkPage()` to settle. **Closed by the owner** (§15, 19 Dec 2026, «Phase 1, step 3: the board»): the proposal taken.
- [x] **43. Where the Riddle's keypad stands** (§7.4; found by the board). After the clues, as §7.4 lists it, the keypad's last row is off the screen already at 760 dp. Proposal: **the keypad fixed at the page's foot**, as a keyboard, under a hairline, with "Between 901 and 999" and the three places typed above it; what is above (levels, rule, clues, where the player stands) scrolls, and opens scrolled to its end, so the newest clue is seen. **Closed by the owner** (§15, 19 Dec 2026, «Phase 1, step 3: the board»): the proposal taken.
- [x] **44. Today's rows on the start page** (§7.11; found by the board). With the level and its line under the game's name, the line wraps to four lines beside "Found" on a 360 dp phone, and today's card is the page's densest part. Proposal: **the level alone** under the name ("Intermediate"); the level's line stays where a level is chosen (free play's rows), and the game page says the rules. **Closed by the owner** (§15, 19 Dec 2026, «Phase 1, step 3: the board»): the proposal taken.
- [x] **45. The calendar's marks** (§7.12 left it to the board). At 9 dp, on a dark page, a game found (the ink blue with its rim) and one not played (an outline alone) are near; at 11 dp they are told apart better, in the same cell. Proposal: **11 dp**, 4 dp apart. **Closed by the owner** (§15, 19 Dec 2026, «Phase 1, step 3: the board»): the proposal taken.

- [x] **47. What counts, past the streak** (§4.8, §4.14; Phase 2's planning). Proposal: **a counted game is one over and not a practice**: a day's counted game, caught up or not, and a free game, a free game left among them, as missed (its number was shown); the statistics, the Notebook and the milestones read them all, the streak the dailies alone as now. **The statistics put a game's dailies and its free games together**, at each level, and say how many of each ("Of them, 25 of the day and 15 free."): at one level the two are the same game, its puzzles from the same generator. The alternatives: free games apart from the dailies, as the twin's modes are; or free games in the Notebook and not in the statistics. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **48. The Notebook's shape** (§4.14, §7.16). The twin's is a list of words, latest first, with a search. A number has a place a word has not: proposal, **the numbers from 1 to 999 in pages of a hundred**, each a cell in its standing (found, found with help, missed, not met yet), turned as the calendar's months, opening on the number met last; a number touched opens its card and its history under the page; **a number typed** finds its page; **the card's facts as lenses**, one at a time, ringing every number of the hundred they hold for, met or not ("Primes from 1 to 100: 25, 11 of them met"), so the Notebook shows where the primes, the squares and the triangular numbers stand, and which of them the player has met. A collection that fills, page by page, and teaches by its shape. The alternative: the twin's list, latest first, with the same card opened in place and a search by digits. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **49. The milestones** (§4.8). The vision's examples, measured: "7 dailies in a row" (a streak of seven), "both games won on the same day", "100 numbers in the Notebook" (the 69th day at the intermediate level; never at the base level as it stands, Open 53), "the first 512 tile" (Slide's, Phase 4). Proposal: **five**, Seven in a row, Both in a day, **The whole day** (a date's six won, help or none, caught up or not), A hundred numbers, **The shortest way** (an advanced Target won without help on a shortest way); each with how near it is, said once on the end card in the pavone and kept on the progress page with its date. "Every number from 1 to 100" is not proposed: no daily of ten years hides 1 or 2. The alternative: the vision's three alone. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **50. What a shared result shows** (§4.16, §7.19). Without the number (VISION §11). Proposal: **Target's operations, in order** (➕ ✖️ ➖, and in the picture blank tiles joined by their keys), with the steps and the helps; **the Riddle's directions**, an arrow an attempt missed and the ink blue square for the one that found it, with "3/6"; offered for a day's counted game and a free game, never a practice. The operations say a little of the way, as the twin's marks say a little of the word, never a number. The alternative: Target's steps counted alone ("Built in 3 steps"), no row. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **51. Where Your data stands before the settings** (§7.18). The settings page is Phase 3's. Proposal, the twin's own path: **`:feature:settings` comes in Phase 2 with its first page, Your data**, reached from the progress page's last card; Phase 3's settings page gives it a second door. The alternative: Your data waits for Phase 3, and Phase 2's acceptance loses its copy brought back. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **52. The card on the end page** (§7.5, §7.15). The end card holds the line, the number, its factors, how it went and what comes next. Proposal: **the number's card under the end card**, its own card, read by scrolling, so the next touch stays where it was; the board (step 3) shows it on a 640 dp phone. The alternative: the card inside the end card, between the number and how it went, pushing what comes next down. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.
- [x] **53. The Riddle's base level hides 18 numbers** (§4.9's third table, found by Phase 2's measure; a Phase 1 rule, not Phase 2's). Every base Riddle of ten years, daily or free, hides a multiple of 3 from 12 to 60, or 90: with six clues that must each keep fewer numbers, at most 85% of them, and the last exactly one, only those numbers have six such clues among the base level's (§4.3). A player who plays the base level meets 51 numbers in all, and soon learns that the number is a multiple of 3. Measured on a year of base dailies (the reference, varied by hand): as it stands, 18 numbers, the reasoner's 3.12 attempts, the directions alone win 43%; **five clues in all**, 63 numbers from 10 to 99, 2.72 attempts, 55%; **six clues with "not a multiple of 3, 4, 5" at the base level**, 88 numbers from 10 to 99, 3.24 attempts, 64%; six clues with "a prime" and "not a prime" at the base level, 63 numbers, 3.20 attempts, 57%. Each changes how the level feels, and the owner found the prototype's base level a little simple (Open 26). Proposal: **a mend of Phase 1 in a session of its own, before Phase 2's step 1**: `tools/measure/riddle_base.py` measures these and a few more over ten years (the numbers hidden, how often each, the reasoner, the directions alone), the prototype's base Riddle plays the two best for the owner, and the one the owner chooses is written into §4.3, the reference and its pinned values (the generator may change until 1.70.0, §6.3; no game kept changes, its puzzle being stored). The version that carries it says so in its `CHANGELOG.md` section. The alternative: the level as it is, a known narrowness. **Closed by the owner** (§15, 20 Dec 2026, «Open 8 and 47 to 53 closed»): the proposal taken.

- [x] **54. The Riddle's base level: A or B** (Open 53's mend, measured; §15, 20 Dec 2026, «The Riddle's base level measured, and on the prototype»). `tools/measure/riddle_base.py` plays the reference's generator, as it is, over ten years of base dailies with the level changed one way at a time. With the hidden numbers spread over 1 to 100, the directions alone win about 63% in six attempts whatever the clues (six halvings find 63 numbers of 100) and about 30% in five: today's 47% was low only because the same 18 numbers came back. The best two, on the prototype's base Riddle beside the level as it was ("Com'era · A · B"): **A**, the base level may also give "It is not a multiple of 3", "…of 4", "…of 5" and "It is a prime" or "It is not a prime" (clues the other levels give already, their sentences written, §7.9): 98 numbers hidden, from 1 to 100 (never 4 or 8), the most frequent 66 times in ten years where today's comes 313, a multiple of 3 one day in three; the reasoner 3.22 attempts, 5 at the most, never lost; the directions alone win 63%; 1.4 draws. **B**, A in five attempts: the same riddles; the directions alone win 29%, between the base level as the owner first found it on the prototype (46%) and the intermediate (16%). Others measured and set aside: five clues in all (65 numbers, never 1 to 9; 2.73 attempts), "not a multiple" alone (90 numbers, never 1 to 9 nor 100), "a prime or not" alone (66 numbers), digits all different or not (49), the multiples to 12 (33), a prime or not with digits different or not (88, never 1 to 9 nor 100). **Proposal: A**, the smaller change (the level's line, "A number from 1 to 100, in 6 attempts.", stays true) and the gentler first step; B if A plays too easy in the owner's hand. The owner plays the two on the prototype (`tools/prototype/index.html`, its own generator: the same rules, not the same puzzles) and chooses. **Closed by the owner** (§15, 20 Dec 2026, «The Riddle's base level mended: B»): **B**, A in five attempts ("Con 6 sembra troppo semplice").

- [x] **55. A hundred numbers, at the base level** (§4.8; found by the measure of the base Riddle mended). A player who plays the base level alone meets 98 numbers in all, daily or free: the base Target's targets are 11 to 60, and the base Riddle hides every number from 1 to 100 but 4 and 8 (§4.9). So "A hundred numbers" cannot be reached at the base level alone; one game at another level, a free one too, is enough. Proposal: **keep a hundred**: a milestone is a recognition, not a key (VISION §11), and this one says the player has gone past the first hundred numbers; its line says how it is reached ("A hundred numbers met, kept in your notebook.") and how near is on the progress page ("98 of 100"). The alternative: fifty numbers, which every level reaches. **Measured** (`tools/measure/notebook.py`, the day a Notebook holds so many numbers, a player of both games every day): at the base level 50 on the 37th day, 80 on the 111th, 90 on the 166th, 95 on the 217th, 100 never (with two free games of each a day: 11th, 36th, 61st, 99th, never); at the intermediate 32nd, 51st, 59th, 61st, 69th; at the advanced 26th, 42nd, 49th, 52nd, 55th; all six 9th, 16th, 18th, 19th, 20th. **The owner asked (20 Dec 2026) whether 80 or 90 would keep it high and reachable**: 90 is reached at every level, about five months and a half at the base level alone, two months with free games; 80 in under four months. **Closed by the owner** (§15, 20 Dec 2026, «Open 55 closed: ninety numbers»): **ninety numbers** ("Ok a 90"), high and reached at every level.

- [x] **56. The Notebook's lenses** (§7.16; found by step 3's board). Drawn as a row that wraps, the nine lenses take four rows on a 360 dp phone and push the hundred past the first screen. Proposal: **one row that scrolls sideways**, so the hundred begins on the first screen. The alternative: the row that wraps, as drawn. **Closed by the owner** (§15, 20 Dec 2026, «Phase 2, step 3: the board»): the proposal taken.
- [x] **57. The number opened in the Notebook** (§7.16; found by the board). Drawn with an amber ring, the colour of a tile chosen in the game. Proposal: **keep the amber**: across the app amber says "chosen". The alternative: a ring in the page's ink, as a lens's, which a lens on would make hard to tell apart. **Closed by the owner** (§15, 20 Dec 2026, «Phase 2, step 3: the board»): the proposal taken.

### Log since 19 Dec 2026

The log until «Open 24 to 31 closed, and the later games kept» (18 and 19 Dec 2026), with the first plan's §4 to §7 and its Phases 0 to 2, is in `docs/planning/01-2026-12-18-to-19.md`, frozen; `docs/planning/README.md` indexes its headings.

### 19 Dec 2026 — The new daily planned (owner: "Ok alle tre proposte, pianifica il nuovo daily")

- **Open 32 to 34 closed**: the owner took the three proposals. Each later game is played on a prototype before its phase is planned; Slide's Lenses leave; Rule stays on the road until its prototype says whether it is a game of its own.
- **The planning session of Open 31**, which builds nothing. VISION §1, §2, §5 to §13 and §15 rewritten for the two games, **for the owner's approval**: the subtitle (Open 30), Target's and Riddle's rules and levels, the road to 1.70.0, the streak per game, the help, the Hard that leaves. This plan's §2 to §7 and §11 to §14 written anew to the detail Phase 1 had: the two engines with their refusals, Target's search and its generator, Riddle's catalog of clues and its generator, written so that two implementations make the same puzzles (§4.2, §4.3); the daily's six puzzles and their seeds (§4.5, §6.1); free play (§4.6); the streak and a day's result with three levels (§4.8, §4.13); the database's version 1 rewritten in place (§5, Open 28); the two pages, the end card, the words in the three languages, the start page and the calendar with two marks a day (§7); Phase 1 in six steps (§11).
- **The reference and the measures**: `tools/reference/games.py` writes §4.2, §4.3, §4.5, §4.6 and §6 in Python and prints the puzzles of seven dates, the first free games of every level and the base pool's ends, the values Phase 1's tests pin; `tools/measure/daily_games.py` makes ten years of days at every level and measures what §4.9 quotes. It found the base level of Target repeating a puzzle on 1095 days of ten years when generated, so the base level is a frozen pool of 6334 (Open 39).
- **The archive**: the log until today and the first plan's §4 to §7 and Phases 0 to 2 moved, as they stood, to `docs/planning/01-2026-12-18-to-19.md`, frozen; `tools/planning_index.py`, the family's, writes its index (`docs/planning/README.md`). The code and the README still describe the three scripts until Phase 1's steps take them away.
- **Asked of the owner**: Open 35 to 40, each with its proposal, and the vision's approval. Nothing is built before they are answered.

### 19 Dec 2026 — The vision approved, Open 35 to 40 closed (owner: "Approvo la vision e ok a tutte le proposte")

- **The vision**, rewritten for Target and Riddle (§15, «The new daily planned»), is approved as it stands.
- **Open 35 to 40 closed**, every proposal taken: one Phase 1 for the new daily, 1.0.0, and the road to 1.70.0 (35); the first daily kept on 18 December 2026 (36); one level a game, for the day and for free play, the intermediate until changed (37); a game's day won at any level, the calendar drawing the best of the three, the streak ended at once only when every level of today is lost (38); Target's base level from its frozen pool of 6334, the others generated (39); Riddle's board up to 200 at the intermediate level, its cells dense and the page scrolling, the keypad at the advanced level alone (40).
- Nothing of Phase 1 waits for an answer. Next: its step 1, the domain (§11), in a session of its own.

### 19 Dec 2026 — Phase 1, step 1: the domain (owner: "Costruisci il passo 1 della Fase 1")

- **Built**, in `:core:model` and `:core:domain`, pure Kotlin: `GameKind`, `GameMode`, `Level`, `GameStatus`, `GameSetup` for the two games and their puzzles, states and refusals; `target/` (`TargetLevel`, `Solver`, the base pool of 6334 and its two orders, `TargetGenerator`, `Target` with its steps, refusals, undo, start again, give up, help, shortest way, leave and resume); `riddle/` (`RiddleLevel`, `Clues` with its catalog, ids and groups, `RiddleGenerator`, `Riddle` with its refusals, directions, bounds, clues shown, leave and resume); `facts/Classes.kt` (prime, square, cube, triangular, divisors, digits, palindrome, distinct digits, the clues' and the card's); `daily/` (`Seeds`, `Puzzles`, `Dailies` with six puzzles a date, `Streaks` by §4.8, `GameDay` and `DayResult` by §4.13, `ArchiveMonth` with two games); `level/FreePlay`; `game/Games` (start, leave). `SeededRandom`, `DailyCalendar` and `Factorisation` kept and changed in place.
- **Tested**: every value `tools/reference/games.py` prints is pinned (`Reference.kt`, written anew: the pool's size, ends and checksum, its two orders' first places and checksums, the six puzzles of seven dates with Target's shortest ways, the first three free games of every level, the helps); every case of §4.12 but the keypad's (a page's, step 5) and free play's one game under way a kind (the data's, step 2) is named in a test; `MeasuresTest` measures ten years of days at every level on the engine's own puzzles and pins §4.9's tables, every figure as `tools/measure/daily_games.py` gives it (it runs in about ten seconds). The Riddle's generator keeps each clue's truth over a range once, so ten years of riddles take a second. `games.py` prints the pool's and the orders' checksums too.
- **Deviations**: the scripts' code is **moved aside, not taken away** (Open 41: it is what the data and the pages still run on); `Target.resume` takes whether the game was given up as well as whether it was left, the two facts its steps cannot say (§4.4 named only the second); `RuledOut` carries the direction that set its bound, for §7.9's sentence; `UserSettings`' two levels come with step 2, which writes the settings.
- **Asked of the owner**: Open 41, with its proposal, before step 2.

### 19 Dec 2026 — Phase 1, step 2: the data (owner: "Ok alla proposta di Open 41, costruisci il passo 2")

- **Open 41 closed**, its proposal taken: step 2 takes the scripts' pages out of the build, and every piece of the scripts' code with no user left; the app opens on a provisional page until steps 4 to 6.
- **Built**, in `:core:data`: version 1 of `ThatsTheNumberDatabase` written anew by §5 (`games`, `steps`, `attempts`; the unique index on `(kind, level, daily_date, practice)`; the schema exported again, `SchemaTest`'s `COMMITTED` holding its hash alone); `GameDao`; `GameRepository` for the two games (`dailyGame`, `freeGame`, `newFreeGame`, `leave`, `practiceGame`, `month`, `counted`, `game`, `load`, `save`); `Stored` for the new names (a kind, a mode, a level, a status, an operation, the numbers and the clues, the levels' settings), every unknown name an error; `SettingsRepository` with a level a game (`level_target`, `level_riddle`), and a `DataMigration` that removes the first plan's keys from a file that has them. In `:core:model`, `UserSettings` with the two levels and without Hard. In `:app`, the shell with one route, a provisional start page (Phase 0's, its line now «The new daily is being built», in the three languages).
- **Tested** on Robolectric (59 tests in `:core:data` and `:app`): a game of each kind at each level begun, played, undone and started again (Target), helped, taken up through a new repository on the same file and finished; a daily begun once by two calls, never for a day to come, kept whatever the clock says later; the unique index refusing a second counted game; a free game drawn once by two touches, an untried one giving way and its puzzle coming again, a tried one asked about, a left one read back as left and a given-up Target read back as given up; a practice refused before the day's result, numbered and taken up; the month's counted games and their moves; a file of version 1 with a Target and a Riddle in it opened by the app's builder and played on; every name of `Stored`; the retired settings removed. All 220 tests of the build pass, lint has no error.
- **Details the plan did not fix**: a move, an undo, a start again and a help are saved by one call, `save(id, state)`: it keeps the steps the stored game and the new state share, deletes the rest and writes the new ones, in one transaction with the helps and the end; it refuses a state of another setup, a Riddle whose attempts are not the stored ones and more, and any change to a finished game. `dailies(date)` (today's counted games, by kind and level) and `freeUnderWay()`, `latestFreeKind()` are added for step 6's start page. A Target read back is given up when it is lost and not left (the two facts its steps cannot say, step 1).
- **Taken away**: the domain's and the model's scripts code (`core.domain.scripts`, `ScriptGame.kt`) with their tests, the old data tests, `tools/reference/daily.py`, `free.py`, `tools/measure/daily_attempts.py`, `levels.py` (kept in the history), and `FactorisationTest`'s walk over what Factors hid. **Kept** for their last users: `Script`, `Family` and `Mark` in `core.model.scripts`, which the design system's marks and words draw (step 4); `:feature:game`'s and `:feature:home`'s sources, out of `settings.gradle.kts`, for steps 4 and 6 to change in place and bring back.
- Nothing is asked of the owner. Next: step 3, the board.

### 19 Dec 2026 — Phase 1, step 3: the board drawn (owner: "Parti con il passo 3")

- **The board** (a private page shown to the owner, not committed, as the first plan's): Target's page, the Riddle's and the start page drawn in Compose on a 360 dp phone with the game's own parts (the theme and its two dresses, the type roles, `ChoiceSegments`, `ChoiceRow`, `GameTile` for the keypad's places, `MarkSample` for the calendar's marks, the accent and the ink buttons; Target's tiles, the keys and the board's cells drawn as `GameTile` and `GameKey` draw theirs, in §7.2's colours), in Vivid and Paper, light and dark, in English and Italian, from one day played by the engine: Thursday 14 January 2027, daily #28 (Target's intermediate 6, 6, 10, 10, 25 to 176; the Riddle's intermediate hiding 90, the base 30, the advanced 924), a month of counted games through `ArchiveMonth`, the streaks through `Streaks.current` (Target 9, Riddle 1). Drawn: Target at the start, a number chosen, a step made, the help, a step refused, won and lost, the base level, the advanced on a 640 dp phone; the Riddle's base and intermediate boards at the start, two attempts made with rows folded and numbers crossed out, an attempt refused, the keypad, won and lost; the start page in the morning (one game found, one to play, a day opened) and in the evening.
- **Found by the board**, each written in Open with its proposal: Target's actions do not fit a 640 dp phone (Open 42); the Riddle's keypad leaves the screen at 760 dp (43); today's rows are dense with the level's line (44); the calendar's marks at 9 or 11 dp (45, which §7.12 left to the board).
- **Drawn where the plan said nothing, and shown**: Target's numbers in rows as even as they go (five are three and two, six three and three); a number of three digits on the Riddle's board a little smaller (34% of the cell where two digits are 42%), so that it stands beside its arrow; the factors on the end card written out, as §7.5's example ("2 × 2 × 2 × 2 × 11").
- **Not kept in the code**: the board's generator, as before.
- **Asked**: Open 42 to 45, with Claude's recommendation for each proposal. Step 3 is ticked, and §7.3, §7.4, §7.11 and §7.12 written as chosen, when the owner answers.

### 19 Dec 2026 — Phase 1, step 3: the board (owner, the board seen: "Sono d'accordo")

- **Asked**, on the board (the entry above): Open 42 to 45, each with Claude's recommendation.
- **Answered**: every proposal taken. **Target's actions** one row of four quiet buttons (42); **the Riddle's keypad** fixed at the page's foot, what is above it scrolling (43); **today's rows** the level alone under the game's name (44); **the calendar's marks** at 11 dp (45).
- **Written**: §7.3 (the actions; the numbers' rows as even as they go), §7.4 (the keypad's place; a cell's figures), §7.11 (today's rows), §7.12 (the marks' size); Open 42 to 45 closed, step 3 ticked. The factors written out on the end card are §7.5's example as it stands.
- **Next**: step 4, Target's page (§11).

### 19 Dec 2026 — Phase 1, step 4: Target's page (owner: "Costruisci il passo 4")

- **Built**: `:feature:game` back in the build, Target's alone (§7.3, §7.5 to §7.8): `TargetUiState.of(game, chosen, operation, said, practice, asking, dayToPlay)`, the whole page from one game; `TargetViewModel` (a touch made into a step through the engine, every step, undo, start again, help and give up saved as it is made, one after the other; the number chosen, the operation held and the question of a free game left in the saved state; the day's levels, a practice, another free game; leaving); `TargetScreen`, its `Table` (each tile followed by its key, the puzzle's place "n2" or the step that made it "s1"; the two numbers of a step brought together into the second's place, where the result pops; a step refused shakes the two touched), `TargetEndCard`; the shared parts in `GamePage.kt` (the top bar, the day's levels, the question, the quiet actions, the announcer, the tags), for the Riddle's page to take up. Its words in the three languages (§7.9's drafts). The shell has Target's place (`TargetKey`), and the provisional page opens today's Target at each level (Open 41: three ink buttons under "Today's Target", through `StartViewModel`), until step 6.
- **The design system**: `FeedbackColors` renamed `PieceColors` (§7.2), with the number's blue, the chosen amber and their edges; `GameTile` draws a number, a number chosen (amber, lifted by its edge) and the number found, a button with its label when it can be touched; `GameKey` an operation, neutral, or chosen (amber, held down); the words name the games and the levels (`gameName`, `levelName`). **Taken away**: the scripts' page, keyboards, grid and their tests; `MarkSample`, `markStyle`, the marks' shapes; `Script`, `Family` and `Mark` (`core.model.scripts`), whose last user this was; the scripts' words. The calendar's marks are step 6's to draw anew.
- **Decided where the plan said nothing**, each for the owner to see:
  - The page is **one column** in §7.3's order that scrolls when it must; the line keeps its two lines' room and is brought into sight when it speaks, rather than standing outside what scrolls (§7.3, written so).
  - **"Play <level>"** on the end card offers the day's nearest level still to play: the levels above the one played first, the nearest first, then the ones below; none when the three are over.
  - **A prime target** has no line of factors under it on the end card: it is its own.
  - **The touches**: the operation held, touched again, is let go; a step refused keeps the number and the operation chosen, so the player changes one of them; "Choose a number first." falls quiet when a number is touched.
  - **Under reduced motion** a number chosen still stands lifted, at once: the lift says it is chosen, as the amber does.
  - **Sizes**: the operations' keys 56 dp high (§7.3); the tiles 64 dp, 56 dp where four do not fit across.
  - **The day's levels**, `ChoiceSegments`: a level's name stands whole, drawn smaller where it must, never broken inside the word (the tests found "Interm / ediate" on a 320 dp phone and at twice the text size); the chosen one's ink stands under it from the first frame, so a page opened replays nothing (§7.6).
- **Tested**: `TargetUiStateTest` (the three levels of #28, the keys through the steps, the lines, the end, the day's nearest level), `TargetScreenTest` (every state of the page at the three levels, the three languages, dark, six numbers whole on a 320 dp phone, twice the text size, an open foldable, each with `assertAccessible()` and `walkPage()`), `TargetHandTest` (the clock stopped: a step's slide, a refusal's shake felt and shaken each time, nothing replayed when a page is drawn, the number found lifting before the end card rises and the win felt, TalkBack told a step, each again under reduced motion), `TargetViewModelTest` (Room and DataStore: the day's game played, closed in the middle and taken up, a refusal costing nothing, the touches out of order, undo, help and start again saved, giving up, a level of the day, a practice, a free game asked about, left and followed by another, a game that is not there). The screenshots looked at, in the three languages.
- **Not yet**: the page on a phone; the sounds and the app's switch for touch feedback (Phase 3, §7.7).
- Nothing is asked of the owner. Next: step 5, the Riddle's page.

### 19 Dec 2026 — Phase 1, step 5: the Riddle's page (owner: "Ok alle decisioni, costruisci il passo 5")

- **Answered**: step 4's decisions, every one as it was built ("Ok alle decisioni").
- **Built**: the Riddle's page in `:feature:game` (§7.4 to §7.8): `RiddleUiState.of(game, typed, crossOut, crossed, said, practice, asking, dayToPlay)`, the whole page from one game (the board's rows of ten and their cells from the bounds and the hand, the clues shown, the digits typed, the end); `RiddleViewModel` (a number touched or typed made into an attempt through the engine and saved as it is made; the toggle, the numbers crossed out and the digits typed in the saved state, never stored); `RiddleScreen` with its `Board` (a cell turns when it is tried here and takes its arrow, a row wholly ruled out folds away after the turn, a refused number shakes, the number found lifts), its `Keypad` (fixed at the foot under a hairline, "Between 551 and 949", three places, the keys; a hardware keyboard's digits, number pad, Backspace and Enter), the clues numbered with the next one's place dashed and a new one rising, where the player stands, and `RiddleEndCard`. The shell has the Riddle's place (`RiddleKey`), and the provisional page opens today's Riddle at each level under today's Target (Open 41). The clues' sentences, one string a kind with plurals where a count is, in `:core:designsystem`'s `words/` (`clueText`, `clueSentence`, §7.9); the page's words in the three languages (§7.9's drafts).
- **Shared by the two pages now** (Target's behaviour unchanged, its tests as they were): `GameModel`, the view model's common half (the game read, the moves saved one after the other, the question of a free game left, the day's levels, a practice, another one); `Said`, the moment the line speaks for, and `WhatNext`; `EndCard` and `EndHow`, the end card with each game's own how; `RisingEnd`, the end arriving; `SaidLine`, the line.
- **`assertAccessible()`** (`:core:testing`): a control's widened touch area stops at the edge of the list that scrolls it, as Compose's hit test does. Walking the board, a row just under the top bar was counted as taking half of Back's area, which a finger cannot reach there.
- **Decided where the plan said nothing**, each for the owner to see:
  - **Where the player stands** says "No attempt yet" before the first, and drops "2 of 6 left" once the game is over; TalkBack reads each attempt as a sentence, "50: the number is lower.", and the attempts left apart.
  - **The direction's sentence** of §7.9 ("The number is lower.") is TalkBack's alone, with the number before it; the page writes the arrow, "50 ↓".
  - **The keypad**: the digits fall quiet once three are typed (Delete makes room), as 0 is as the first; a number refused stays typed, shaking in its three places, to be deleted or tried after another; at the level that types, the number found turns amber in its places and lifts, as a cell does on the board.
  - **"Cross out"**: a number the directions rule out, or one tried, is not crossed (the board says it already); a crossed number then tried is crossed no more; the toggle is let go when the game ends.
  - **A row with a tried number** folds with the others when nothing in it is still possible; its attempt stays on the line where the player stands.
  - **A cell's arrow** is bold, in its top corner, 26% of the cell; a tried number's figures step 5% away from it, toward the free corner.
  - **The words**: a number ruled out is read "37, impossibile" in Italian and "37, imposible" in Spanish, a number crossed out "12, escluso da te" and "12, tachado", beside the toggle's "Escludi" and "Tachar"; the rule's attempts and the attempts left are plurals.
  - **The last attempt missed** tells TalkBack its direction alone: the clues are all shown at the end, and the end line says the number.
  - **The provisional page** draws today's Riddle as today's Target: its name and three ink buttons, until step 6.
- **Tested**: `ClueWordsTest` (every kind of clue a whole sentence in the three languages, a bound with the language's separators, the plurals), `RiddleUiStateTest` (#28's three levels: the rows and their folds, the cells, the crossed numbers, the keypad, the refusals' lines, the end won, at once with a prime, lost and left, the day's nearest Riddle counting the Riddle's games alone), `RiddleScreenTest` (every state of the page at the three levels, the three languages, dark, ten cells whole on a 320 dp phone, a board of 200 at twice the text size, the keypad on a small phone, at twice the text size and on an open foldable, a hardware keyboard, each with `assertAccessible()` and `walkPage()`), `RiddleHandTest` (the clock stopped: the cell's turn, TalkBack told the direction and the new clue, the fold after it, the clue rising, a refusal shaken and felt each time, the typed number shaken, the number found lifting before the end card and the win felt, nothing replayed, reduced motion), `RiddleViewModelTest` (Room and DataStore: the day's game played, closed and taken up with what the hand held, refusals costing nothing, cross out, the keypad, a level of the day, a practice, a free game asked about, left and followed by another, a game that is not there or not a Riddle). The screenshots looked at, in the three languages.
- **Not yet**: the page on a phone; the sounds and the app's switch for touch feedback (Phase 3, §7.7).
- Nothing is asked of the owner. Next: step 6, the start page, and version 1.0.0.

### 19 Dec 2026 — Phase 1, step 6: the start page, and version 1.0.0 (owner: "Confermo le tue decisioni. Procedi con il passo 6.")

- **Answered**: step 5's decisions, every one as it was built ("Confermo le tue decisioni").
- **Built**: `:feature:home` back in the build (`settings.gradle.kts`, `:app`), changed in place for the two games (§7.11, §7.12): `HomeUiState.of(date, counted, todays, settings, freeUnderWay, latestFree, month, opened, openedGames)`, the whole page from what is kept (today's rows at the player's level, the button, the streaks and whether today keeps them going, the month, the day opened, free play); `HomeViewModel` (the ticker's date, the month and the day opened in the saved state and the day's games read for it, a daily opened, a free game taken up or drawn anew, a level chosen; one game opened at a time); `HomeScreen` (the name, today's card with its rows, its button and the streaks, the calendar, free play with its two segments and its levels' rows; Hard's row taken away, Open 29); `Calendar` (two marks a day, each the best of the three levels, its key; a day opened with its two rows); `Texts` (the page's sentences and TalkBack's). The shell opens the start page (`StartKey` to `HomeRoute`) and a game's place from it, a free game left asked about on its own page; **taken away**: the provisional page (`StartPage`, `StartViewModel`, its test and the app's strings but the name). The levels' lines (§7.9) moved to `:core:designsystem`'s words (`levelLine`), beside the levels' names.
- **Version 1.0.0**: `thatsthenumber.versionName` set to 1.0.0; `CHANGELOG.md`'s 1.0.0 written anew for the two games, its Unreleased folded into it and its 1.10.0 taken away (never released, Open 28). The README's description, status, features, roadmap (Phases 0 to 8, §11's table) and pictures: six, copied from the tests' (Target with the help, the Riddle's board, the advanced keypad, a Target found, a Riddle found in the dark, the start page), scaled to 786 by 1704; the scripts' pictures taken away.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A day opened** draws its rows at the player's level, as today's card; a game caught up later says it in its standing, "Found, later", and to TalkBack "Found later, from the archive".
  - **The small dot of a game caught up later** is drawn on a missed mark too (§7.12 said it of found), in the missed mark's ink: the dot says "later", whatever the result.
  - **The Spanish day sentence** sets the game apart from its result with a comma and the games with a semicolon, so "encontrado" never has to agree with "Diana" or "Adivinanza" (§7.12).
  - **A row at twice the text size**: the standing goes under the game's name when the two do not fit side by side; the tests found the name broken inside the word ("Ri / dd / le").
  - **A day before the first daily** is said "before the first numbers"; a month with nothing played says "No game played this month yet."
  - **The free game under way** of the kind shown is taken up at the level it was begun at, which the sentence names; "A new one" draws at the level chosen in the rows.
  - **The game free play shows** is remembered across a game in the page's saved state, never stored (§7.11: "kept across a game").
- **Tested**: `HomeUiStateTest` (a month of January 2027 played: the rows at each level, the button's game, the streaks 8 and 5, the keep and none lines, the month's 23 found, 2 missed and 2 caught up, a day opened, the day before the first, free play's first game), `HomeScreenTest` (every state of the page, the three languages, dark, a day opened, free play under way, on a 320 dp phone, at twice the text size and on an open foldable, each with `assertAccessible()` and `walkPage()`; TalkBack's sentences for a row, a day and the streaks), `HomeViewModelTest` (Room, DataStore and the real engine: each game at each level opened from the page, left in the middle and taken up; the button's game; midnight passing with the page open; a day won at one level and lost at another; a missed day caught up without mending the streak; the calendar turned and kept in the saved state; a free game of each kind at each level played to its end, taken up and asked over). The screenshots looked at, in the three languages.
- **Not yet**: Phase 1's acceptance on a phone (§11), the owner's: the start page across midnight, a game of each kind at each level, TalkBack through a Target and a Riddle, on CI's APK of 1.0.0. The tag waits for the owner's word; the log is archived at the release.
- Nothing is asked of the owner but the look on a phone. Phase 1 is built.

### 20 Dec 2026 — The app's colour: the pavone (owner: "A questo punto facciamo petrolio ovunque, icona e in app")

- **Asked**: the owner, the PR of step 6 merged and the game tried ("La giocabilità ora è ottima"), saw the mark on the phone beside the twin's: "è troppo simile a That's the word e vicino non stanno bene". And whether the launcher's label, cut by the owner's launcher ("That's The Numb…"), should read "That's The Num".
- **The colour**: a board of five grounds (petrol, moss, rust, slate, cocoa), each drawn by `tools/draw_launcher_icon.py`'s figure in the place of the mark on the owner's own home screen, with its distances (`tools/measure/app_colour.py`, the second board added) and its tones inside the app; then a board of two, petrol and slate, with the app's own pages drawn by its tests in each. The owner liked the slate; Claude advised against it inside the app (its button read as a disabled one, its line "That's the number." as plain text, 10.1 from the tiles' ink blue) and proposed the slate on the icon and the petrol inside, a departure from the family's rule. **The owner chose the petrol everywhere**, "così rimaniamo standard con l'utilizzo del colore dell'app come nelle altre app", and asked for another name than "petrolio", if one honestly fits: **the pavone**, peacock blue, the colour's own name (the other, "ottanio", is the fashion trade's).
- **Changed**: §7.10 (the mark's ground `#40859B` to `#004558`, base `#0A6880`) and §7.13 (the accent's three tones, `#026279`, `#1F748C`, `#59B9D8`, from `tools/measure/accent.py`, the viola's rule kept); `tools/draw_launcher_icon.py` and the background it writes; `AccentColors` (`Pavone`, `PavoneBright`, `PavoneLight`) and `ContrastTest`; the README's badges and its three pictures that show the accent; VISION's answers (11). The viola's entry in the archive (`docs/planning/01-2026-12-18-to-19.md`, «The mark and the app's colour») is changed by this one for the colour; the mark stays.
- **The label stays the name**: Claude advised against "That's The Num" ("Num" is a word in none of the three languages, it reads as a name cut without the dots that say so, and it breaks the twin's pair; the cut is the launcher's, its grid's and its text size's), and the owner agreed ("Sono d'accordo con te"). Nothing changes.
- **Not yet**: the pavone on a phone, with Phase 1's acceptance (§11).

### 20 Dec 2026 — The home-screen card in Phase 3 (owner: "Vorrei che pianifichi in fase 3 il widget")

- **Asked**: the owner, looking at the twin's cards on the home screen ("messi sulla home sono omogenei e coerenti tra loro e da lì vedo quali partite di oggi ho fatto e devo ancora fare"), wants a card in Phase 3, perhaps one alone ("Magari basta un solo widget per questa app").
- **Decided**: **one card, «Today's numbers»**, the twin's «Today's word» made for the two games (§8): a row a game at the player's level with its standing, the streaks, a touch on a row opening that game; on the family's card, so the two apps' cards read as one family's. One is enough: the twin's second card shows a word from its notebook, and this app's notebook (Phase 2) has no card to offer yet; a second is asked of the owner, never added. Open 46, written and closed.
- **Changed**: §1 (the card's one alarm), §2 (`widget/`), §8 (the card), §9, §11 (Phase 3's table, its step and its acceptance); VISION §7 (the home screen); the README's roadmap.
- **For Phase 3's planning session**: the card brought to this plan's detail from the twin's §7.8 and ADR 0004 (its forms on the reference sizes, what a row shows beside its standing, drawn on a board for the owner); Glance's approval, asked of the owner before it is built (CLAUDE.md: no new dependency without approval).

### 20 Dec 2026 — Phase 2 planned (owner: "Pianifica la fase 2")

- **The planning session** (How it is made): it builds nothing, and its PR changes the documents and `tools/` only. Phase 2 has no new game, so no prototype comes before it (Open 32 is about games). Phase 1's acceptance on a phone is still open; the owner has played the game ("La giocabilità ora è ottima", 20 Dec 2026), and the planning does not wait for the tick.
- **Read**: the vision, this plan and the code as they are; the twin's Notebook, progress page, Your data and sharing (its PLANNING §4.8, §5, §7.6, §7.9, §7.15 and Phases 5 and 6, and their code), which Phase 2 follows wherever the two apps say the same thing, its words among them.
- **Written**, to Phase 1's detail: §4.7 (the number's card, every fact with its witness), §4.8 (the games that count, the statistics, the longest streak, the milestones), §4.9's third and fourth tables, §4.12's Phase 2 cases, §4.14 (the Notebook, computed from the games), §4.15 (the backup file), §4.16 (sharing), §5 (version 2: `milestones` and the first migration; no table for the Notebook or the statistics; where a milestone is checked), §6.4 (how the notes ship), §7.5's additions, §7.11's two doors, §7.15 to §7.19 (the card, the Notebook, the progress page, Your data, sharing, each with its words in the three languages), §11 (Phase 2 in eight steps and its acceptance), §12. The State, §2 and CLAUDE.md follow.
- **Measured**: `tools/reference/facts.py`, the card's facts computed a second way, the counts and checksums the tests will pin; `tools/measure/notebook.py`, ten years of dailies: the numbers each level ends on, what the cards say of them, how a player's Notebook grows, how often a candidate of Open 8 ends a game.
- **Found by the measure**: the Riddle's base level hides 18 numbers, every one a multiple of 3 (Open 53); no daily of ten years hides 1 or 2, so "every number from 1 to 100" is no milestone (Open 49); a player who plays the base level meets 51 numbers in all.
- **Decided where the plan asks no question**, each for the owner to see: the unit's card says what 1 is and lists no class; every card but a prime's and the unit's says what its divisors below it add up to, "deficient" included; the Notebook and the statistics are read from the games, never kept (so a restore, an undo or a game left cannot leave them behind), and version 2 adds the milestones alone, by a migration, since the owner's phone holds 1.0.0's games; the backup's check does not ask a daily's puzzle to be today's generator's (a game keeps its puzzle, §6.3); the shared picture is drawn on the Paper dress's light ground, the twin's; the progress page is at rest when drawn, as the start page (§7.11), where the twin's bars grow; the notes ship as string resources with their sources in comments.
- **Asked of the owner**: Open 8 (the notes) and 47 to 53, each with its proposal. Nothing of Phase 2 is built before they are answered.

### 20 Dec 2026 — Open 8 and 47 to 53 closed (owner: "Accetto tutte le tue proposte.")

- **Every proposal taken**: fifty notes up to 999, each with its source read by step 4 and read by the owner (8); a counted game is one over and not a practice, free games left among them as missed, dailies and free games together in the statistics (47); the Notebook in pages of a hundred, a number typed, the card's facts as lenses (48); five milestones, Seven in a row, Both in a day, The whole day, A hundred numbers, The shortest way (49); Target's operations and the Riddle's arrows shared, never a number (50); `:feature:settings` in Phase 2 with Your data, from the progress page (51); the number's card under the end card (52); **the Riddle's base level mended before Phase 2's step 1**, in a session of its own, the owner choosing on the prototype among the variants measured (53).
- **Written**: Open 8 and 47 to 53 closed; §11's Phase 2 with the mend before its step 1; the State.

### 20 Dec 2026 — Phase 1 accepted (owner: "Poi spunta l'accettazione della fase 1.")

- **Ticked**, on the owner's word: today's Target and Riddle at each level played, closed and taken up on a phone; the start page across midnight, a game of each kind at each level, TalkBack through a Target and a Riddle, on CI's APK of 1.0.0. Phase 1's acceptance is whole.
- **Not yet**: the tag of 1.0.0, pushed only when the owner asks; at that release the log is archived (How it is made).

### 20 Dec 2026 — The versions: 0.x until the first release (owner: "La release 1.0 non la pubblico. Vorrei fare prima le altre fasi. [...] preferisco fare versioni 0.x per ogni fase e lasciare la 1.0 solo nel momento che decido di pubblicare una release su github.")

- **Asked**: whether to keep the phases' numbers (1.0.0 to 1.70.0) and decide at the first release between "1.0" and the phase's own number, or to number the phases 0.x and keep 1.0.0 for the first release published.
- **Claude's advice, taken**: 0.x. A version code is derived from the name (§11) and must only grow, so a phone installs each version over the one before: had a phase shipped as 1.40.0 and the first release then been called 1.0.0, its code would go down (14000 to 10000), the owner's own phone could not update without being cleared, and five `CHANGELOG.md` sections would be rewritten. Under 1.0 every phase's number is below the release's, whichever phase it follows; and SemVer reads 0.x as what it is, the road before the first release. The one cost is now: the owner's phone holds 1.0.0 (10000), and 0.10.0 (1000) installs only after it is uninstalled, once.
- **Changed**: Phase 1 is 0.10.0 (built as 1.0.0: `thatsthenumber.versionName` and `CHANGELOG.md`'s section renamed, nothing else in it changed), then 0.20.0 to 0.80.0, the app whole; 1.0.0 is the first release published, after whichever phase the owner chooses, the phases after it numbered then. What was tied to 1.0.0 is tied to Phase 1's 0.10.0 (the database a contract, `Stored`'s names), what was tied to 1.70.0 to the app whole, Phase 8 (the generators and the rest pinned). §11 and its table, the State, §4, §5, §6.3, §14; VISION §7, §8 and §15 and the owner's answers (13); CLAUDE.md, the README, `CHANGELOG.md`, the code's comments. This changes the archive's «The versions from 1.0» (`docs/planning/01-2026-12-18-to-19.md`) and Open 13 and 35 for the numbers, not for the rhythm of a version a phase.
- **For the owner**: CI's APK of this branch is 0.10.0; to install it, the 1.0.0 on the phone is uninstalled first, and its games go with it.

### 20 Dec 2026 — The Riddle's base level measured, and on the prototype (owner: "Poi parti con la correzione dell'indovinello base. Se non ci sono problemi facciamole su questo ramo.")

- **Measured**: `tools/measure/riddle_base.py` plays the reference's generator unchanged over ten years of base dailies, the level given other clue kinds or other counts one way at a time (a variant is a list of the catalog's kinds and a count; the reference is not changed). The finding beside the variants: with the numbers spread over 1 to 100, the directions alone win about 63% in six attempts, whatever the clues.
- **On the prototype**: the base Riddle (`tools/prototype/index.html`) chooses among "Com'era", A and B (Open 54); its own generator confirms the finding (18 numbers as it was; 98 with A and B). Also on the owner's claude.ai as a private page, «Prototipi del numero». `tools/measure/prototype.mjs` reads the page again on a CRLF copy (its pattern stopped at the `\r`).
- **Asked of the owner**: Open 54, A or B, played on the prototype. When it is answered, the same branch writes the rule into §4.3 and §4.9, the reference and its printed values, `Clues`, `RiddleGenerator`, `RiddleLevel`, `Reference.kt`, `MeasuresTest`, and measures `tools/measure/notebook.py` again for §4.8 and §4.9.

### 20 Dec 2026 — The Riddle's base level mended: B (owner: "Indovinello base: ho provato e direi di fare B (A con 5 tentativi). Con 6 sembra troppo semplice.")

- **Open 54 closed**: B. The base level has **five attempts**, and gives besides its tier's clues "It is not a multiple of 3", "…of 4", "…of 5" and "It is a prime" or "It is not a prime" (`Clues.givenAt`); its range, its two clues at the start and its six in all stay. The intermediate level is unchanged: lowering the two kinds' tiers would have given it "not a multiple" too, which no one measured or chose. Measured over ten years: 98 numbers hidden of the 100 (never 4 or 8), the reasoner 3.22 attempts and never lost, the directions alone 29%, 1.4 draws.
- **Changed**: §4.3 (the levels' table, the clues given), §4.9 (the base Riddle's row and its sentence), §7.9 and §7.11 (the level's line, five attempts), VISION §9; `tools/reference/games.py` (the base level and its clues, the values it prints: the base riddles of the seven dates and the first free ones), `tools/measure/riddle_base.py` (B is now the reference); `RiddleLevel.BASE`, `Clues.givenAt`, the base level's line in the three languages. Tests: `Reference.kt` pinned anew, `MeasuresTest` (the base row, and the 98 numbers, never 4 or 8, in a test of their own), `CluesTest` (the base level's two kinds, and the intermediate without "not a multiple"), every test that played #1's or #28's base riddle (33 and 30 then, 50 and 31 now) or counted six attempts; the README's two pictures of the base Riddle copied again from the tests' (`riddle.png`, `dark.png`) and their descriptions. `CHANGELOG.md`'s 0.10.0, never released, says five attempts.
- **Measured again**: `tools/measure/notebook.py` for §4.8, §4.9's Notebook tables and Open 8: the base Riddle hides 98 numbers, a base player's Notebook holds 97 after a year where it held 51, a player of all six days meets every number from 1 to 100 by the 1375th day. A base player alone never reaches a hundred numbers (4 and 8 are hidden at no base level): **Open 55**, asked.
- **For the owner**: the 1.0 on the phone is uninstalled; CI's APK of `main`, once this is merged, is 0.10.0 with the base Riddle mended.

### 20 Dec 2026 — Open 55 closed: ninety numbers (owner: "Se lo tengo a 100 però chi usa solo il livello base però non lo raggiunge nessuno, corretto? Invece di 50 è realistico portarlo tipo a 80 o 90? [...]"; then "Ok a 90, fissalo e pusha sulla PR")

- **Asked**: whether a hundred leaves the base player without it (it does: 98 numbers at most), and whether 80 or 90 would keep the milestone high and reachable; fifty had no technical reason, only that every level reaches it.
- **Measured** (`tools/measure/notebook.py`, the day a Notebook holds 50 to 100 numbers): at the base level alone 50 on the 37th day, 80 on the 111th, 90 on the 166th, 95 on the 217th, 100 never; past ninety a new number takes weeks, the games ending mostly on numbers met.
- **Decided, on Claude's advice**: **ninety numbers** (`ninety_numbers`), "Ninety numbers" / "Novanta numeri" / "Noventa números", its line "Ninety numbers met, kept in your notebook." in the three languages; how near is "of 90". §4.8, §4.12, §7.17 and VISION §11's example changed; the rest of the milestones as Open 49 took them.

### 20 Dec 2026 — Phase 2, step 1: the domain (owner: "Mergiato, parti con il passo 1 della Fase 2")

- **Built**, pure Kotlin. In `:core:model`: `NumberCard` with `NumberKind`, `Abundance`, `NumberFact`, `FibonacciPair` (`Number.kt`); `GameRecord`, `NotebookEntry`, `NumberStanding`, `Milestone`, `Nearness`, `Statistics` and `StatisticsRow` (`Progress.kt`). In `:core:domain`: `facts/NumberCards.kt` (`NumberCard.of(n)`, §4.7: the divisors to the square root and their partners, the witnesses, the numeral, binary; exact for every `Int`, the largest a prime and its card said so); `progress/Statistics.kt` (`Statistics.of(games, kind, level)` and `onShortestWay`), `progress/Milestones.kt` (`nearness`, `reached`, `newlyReached`; seven, ninety); `daily/Streaks.longest`; `notebook/Notebook.kt` (entries, the latest, the pages, a number's page, the lenses); `backup/Backup.kt` and `BackupCodec.kt` (§4.15; kotlinx.serialization from the catalog, the plugin and the library now `:core:domain`'s too); `share/ShareText.kt` (§4.16).
- **Tested**: `NumberCardTest` (every fact of every number from 1 to 9999 against `FactsReference`, written from `tools/reference/facts.py`'s own output: the counts and checksums of each fact to 999 and to 9999, the deficient numbers, the divisors' counts and the sums below; twenty cards whole; each card checked against itself, its divisors dividing it, its factors making it, its witnesses holding; §4.12's edges; the largest `Int`), `StatisticsTest`, `StreaksTest` (the longest run), `MilestonesTest`, `NotebookTest`, `BackupCodecTest`, `ShareTextTest`, on hand-made counted games and on the engine's own games (#1's base Target and Riddle, #1's and #10's advanced Targets of three and four steps). Every test of the build passes, lint has no error.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A counted game is a `GameRecord`** (§4.8's "counted": over and not a practice, dailies and free games), beside Phase 1's `CountedGame`, which stays a day's counted game for the streak and the calendar; the milestones read the dailies among the records as `CountedGame`s for the streak's rule.
  - **"On a shortest way"** is a won Target that no way of one step fewer reaches (`Solver.reaches`, help or none): the same search as the help, so the two never disagree.
  - **The backup's games keep their stored names as text** (`target`, `1`, `+`, a clue's id): the names live in `Stored` (`:core:data`) alone, and whether a copy's games can be a phone's is step 2's `BackupRepository.fits`. The codec reads the frame, the version and every date and zone; a number written in quotes reads as the number (kotlinx's reading of a JSON tree), never as damage.
  - **The Notebook's pages past 999** start at 1000 (1000–1099, then 1100–1199), and are as many as the highest number met asks; the tenth page is 901–999.
  - **How near**: seven in a row is the longer of the two games' longest runs, at most seven; ninety numbers counts them, at most ninety; both in a day and the whole day are the most of one date's dailies won.
  - **The share's words are the page's** (`ShareWords`: the app, the game, the level, free play's name, how a Target was built), the domain putting them together with " · " and the symbols; a free game reads "Target · Free play · Advanced".
- **Not yet**: the database's version 2, the milestones checked in a game's transaction, the backup's checks against the engine and the restore (step 2); every page (steps 3 to 8). Nothing changes for the player yet, so `CHANGELOG.md` has no line.
- Nothing is asked of the owner. Next: step 2, the data.

### 20 Dec 2026 — Phase 2, step 2: the data (owner: "Parti con il passo 2 della Fase 2")

- **Built**, in `:core:data`: `ThatsTheNumberDatabase` version 2 (§5): `MilestoneEntity`, the table `milestones`, and `Migration1To2`, the first migration, which creates it and changes nothing else (written for both ways Room hands a migration its database: the app's, and the driver the schema's tests open a file with); version 2's schema exported (`2.json`). `GameDao`: the counted games with their moves' count (`records`, `observeRecords`), every game with its moves (`everything`), the milestones. `GameRepository.save` answers the milestones the end of a counted game unlocks, written in the same transaction with the end's instant. `ProgressRepository` (the counted games as `GameRecord`s, the milestones with their instants), `BackupRepository` (`contents`, `backup`, `contentsOf`, `fits`, `restore`), `SettingsRepository.backup` and `restore`, `Stored`'s milestone names. In `:core:domain`, `Milestones.newlyReached` no longer asks a milestone already unlocked (so the check at a game's end stays light: the shortest way's search runs only until it is reached), and `DailyCalendar.zone`, the zone a copy says its dates were read in.
- **Tested** on Robolectric: `SchemaTest` (version 2's hash beside version 1's; a version 1 file with a game of each kind taken to version 2 by the app's builder and played on; the migration validated against version 2's schema, keeping every game and move), `StoredTest` (the milestones' names), `ProgressRepositoryTest` (the counted games read back, a practice and a game under way left out; a game that ends unlocking both in a day once, its instant kept, never again; a practice and a game under way unlocking nothing), `BackupRepositoryTest` (a phone with every kind of game, won with help, lost, given up and caught up, left, under way, practice, through a file to a clean phone and back as it was, its choices too; a restore that replaces and never merges; fifteen copies that cannot be a phone's refused, nothing changed; a later version's choices read as their defaults). Every test of the build passes, lint has no error.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A phone of version 1** keeps its games and reaches no milestone by the migration: the first counted game it ends after the update unlocks what its games already reach, all at once.
  - **A copy holds every game**, practices and games under way among them, so a phone brought back is the phone it was, a game under way taken up where it was. What Your data says a copy holds is its counted games, the numbers they ended on and its milestones (`DataContents`).
  - **Whatever fault a copy has is the copy's**: a name unknown, a move the engine refuses, a date that is none; `fits` reads any failure of its check as a copy that does not fit, never as an app that stops. A restore asked of such a copy changes nothing.
  - **A choice a later version wrote** is not written into the settings: it reads as its default, as it would from the file itself.
- **The build**: once, `:app:kspDebugKotlin` stopped on KSP's incremental snapshots after `:core:data` changed (the machine's known fault); run alone without the incremental mode it passed, and every gate after it.
- **Not yet**: every page (steps 3 to 8). Nothing changes for the player yet, the milestones unlocked unseen until step 5 says them, so `CHANGELOG.md` has no line.
- Nothing is asked of the owner. Next: step 3, the board, which stops for the owner's look.

### 20 Dec 2026 — Phase 2, step 3: the board drawn (owner: "Ho mergiato e cancellato il branch. Passa al passo 3.")

- **The board** (a private page shown to the owner, «Fase 2, la tavola», not committed, as Phase 1's): the end page of a Target found on 144 with its milestone, its share button and the number's card with a note; the card at its shortest and longest (97, a prime; 1, the unit; 840, 32 divisors); the share sheet with both pictures and the text; the Notebook's first hundred with every standing, a number opened with its history and card, a lens (primes) and a number looked for and not met; the progress page (the streaks, Target's intermediate statistics, the milestones some reached, the door to Your data) and the Riddle's statistics at a level played and one not; Your data with a refusal and the question before a restore; the start page's two doors. Drawn in Compose with the real theme and pieces (`GameTile`, `ChoiceSegments`, `PieceColors`, the accent, the ink buttons, the type roles) on a 360 dp phone, light and dark, in English and Italian, from a month of games (18 December to 14 January) made of the dailies' own puzzles and read through the real domain: `NumberCard.of`, `Notebook.of`, `Statistics.of`, `Streaks`, `Milestones.nearness`.
- **Found by the board**, each written in Open with its proposal: the lenses wrap to four rows and push the hundred off the first screen (Open 56); the number opened wears the amber (Open 57).
- **Drawn where the plan said nothing, and shown**: "Of them, 25 of the day and 15 free." only when a level has games of both kinds; the milestones' nearness past seven as a thin line in the ink blue on the keys' ground; the note on a card in italics on the keys' ground; the picture's operations as small keys between blank tiles.
- **Not kept in the code**: the board's drawing (a test in `:feature:game`, left out of the commit) and its pictures.
- **Asked**: the owner's look, and Open 56 and 57. Step 3 is ticked, and §7.15 to §7.19 written as chosen, when the owner answers.

### 20 Dec 2026 — Phase 2, step 3: the board (owner, the board seen: "Approvo la tavola e le proposte")

- **Answered**: the board approved as drawn; Open 56 and 57's proposals taken: the Notebook's lenses in one row that scrolls sideways (56), the number opened with the amber ring (57).
- **Written**: §7.16 (the lenses' row, the chosen chip's ground, the number opened's ring), §7.17 (the day-and-free sentence only with games of both kinds; nearness past seven as a thin line), §7.15 (the note in italics); Open 56 and 57 closed, step 3 ticked.
- **Next**: step 4, the notes: fifty notes drafted with their sources read, for the owner's reading before the PR is merged.

### 20 Dec 2026 — Phase 2, step 4: the notes written (owner: "Ho fatto merge e cancellato il branch. Passa al passo 4.")

- **Written**: the fifty notes of Open 8 in English, Italian and Spanish, each written in its language (`notes.xml` in `:core:designsystem`'s `values`, `values-it`, `values-es`), each English note under a comment with its source; `Notes.kt` (`Notes.ALL`, `noteOf(n)`); `NotesTest` (the fifty numbers, the map and the three files in step, every English note under a source that names where to check it).
- **How each was checked, never from memory**: every arithmetic claim computed (the perfect, abundant and weird numbers, the square triangular and triangular Fibonacci numbers, 1/81 and 1/89 exactly, 355/113 against π, the Armstrong numbers of three digits, 495 reached from every three digits within six steps, the Carmichael numbers to 561, 2³² + 1 = 641 × 6 700 417, the Fibonacci primes below 1000, the 100th and 1000th primes, the 3 × 3 magic square's eight forms); every history and name read on its source (Wikipedia: Perfect number, Fibonacci sequence, Lo Shu Square, Heptadecagon, 26 (number), Milü, Heegner number, Lychrel number, Amicable numbers, Degree (angle), Sexagesimal, Kaprekar's routine, Carmichael number, Fermat number, Tetractys, Byte, Chessboard, Divisibility rule; OEIS A048597, A006037, A000668, A005188, A005231, A001110, A039595, A002182).
- **What the sources changed** (the drafts in Open 8 said more than they bear out): 17's Gauss is not "nineteen" there, and no "first since the Greeks"; 26 is linked to Fermat's name, and its proof is not his; 360's origin is not known, and the note says so, a guess told as a guess; 163 was noticed by Charles Hermite in 1859 (Ramanujan's part is Martin Gardner's hoax, left out); 561 is named after Carmichael, who published it in 1910; 8 and 144 are the only non-trivial perfect powers among the Fibonacci numbers; Euclid's rule makes even perfect numbers, and Euler showed it makes them all; 1/89 and 495's six steps are no page's, so their source is the computation itself.
- **Numbers inside a note** follow each language's grouping (English 918,082; Italian 918.082; Spanish 918.082, and 1225 with no separator under five digits); years are never grouped.
- **For the owner's reading**: a private page, «Le cinquanta note», each note in Italian with the English, the Spanish and the source under it. A note the owner doubts leaves (§11).
- Tested: `NotesTest`; every gate of the build passes. Nothing changes for the player until step 5 draws the card.

### 20 Dec 2026 — Phase 2, step 4: the notes read (owner: "Ho letto le note e vanno bene tutte. Chiudi il passo e prepara commit e PR")

- **Read by the owner**, on the page «Le cinquanta note»: every one kept, none doubted. Step 4 is ticked.
- **Next**: step 5, the end page: the number's card under the end card, the milestone said, the share sheet and its picture.

### 20 Dec 2026 — Phase 2, step 5: the end page (owner: "Fatto merge e cancellato branch. Passa al passo 5.")

- **Built**: `NumberCardView` in `:core:designsystem` (§7.15: the eyebrow, what the number is, its divisors, the abundance, its forms, the Roman numeral and the binary read letter by letter, the note), its words and the milestones' in the three languages (`words.xml`, `milestoneName`, `milestoneLine`); in `:feature:game` the card under the end card, the milestone's note between the line and the card (§7.5, the twin's: it rises, a light crosses it once, TalkBack is told politely), "Share the result" under the end card's buttons, `share/ShareSheet`, `share/ResultPicture` and the `FileProvider` (`${applicationId}.share`, the cache's `shared/`), §7.19 as written.
- **How the milestones reach the page**: `GameRepository.save` answers the ones a game's end unlocks; `GameModel` keeps them in the saved state (their stored names), so a page turned or brought back from the background says them again, at rest. A note arrives moving only when the game ended on the page (`endedHere`); a page opened anew draws it where it rests (§7.5: a page replays nothing).
- **What is shared**: only a counted game (over and not a practice), daily or free (`TargetUiState.shareable`, `RiddleUiState.shareable`). **A free game's picture has no date**: its date is the day it was drawn, which only `DailyCalendar` may read, and a free game is not a day's; the line says "Free play" instead. A daily's date is the locale's long pattern with its weekday (`EEEEdMMMMy`).
- **Found by the tests**: the sheet's content is composed in the sheet's own window, where a state read only inside it was not drawn again when the picture came; the sheet reads the picture outside and hands it in. The divisors keep their dot with the number before them (a line never starts on "·").
- **The Spanish notes' numbers**: grouped as the card groups them (`numberFormat()`, the locale's own pattern: 2.040, so 1.225, 1.597, 5.040, 7.919, 8.128), not with step 4's RAE rule (no separator under five digits): the card and its note side by side must not write a number two ways. Five notes, the numbers only; the words read by the owner are unchanged.
- **Tested**: `NumberCardViewTest` (the unit, a prime with the card's head, 144 square and Fibonacci with its note, 840's 32 divisors on a 320 dp phone, twice the text size, Italian dark, Spanish); `EndPageTest` (a milestone said between the line and the card with the card under it, a practice offering no share, the note, the sheet handing the chooser the text and showing the picture, both pictures' words and the text with no numeral of the puzzle, the Riddle's end with two milestones, twice the text size, an open foldable, Italian dark, Spanish); `TargetHandTest`'s milestone rising into its place, at rest on a page opened anew and still under reduced motion. Every gate passes, `:app:checkForbiddenPermissions` with the provider in.
- **Next**: step 6, the Notebook.

### 20 Dec 2026 — Phase 2, step 6: the Notebook (owner: "Procedi con il passo 6 della fase 2")

- **Built**: `:feature:notebook` (§7.16): `NotebookUiState.of(notebook, hundred, opened, lens, query, missing)`, the whole page from `Notebook.of` and what the page holds; `NotebookViewModel` (the counted games read from `ProgressRepository` every time, the hundred, the number opened, the lens, the field and the number not met in the saved state, never stored); `NotebookScreen` (the top bar with the count, the sentence, the find field, the lenses in one row that scrolls sideways, the hundred between its two buttons with how many are met, its cells in rows of ten, the lens's sentence, the key, the number opened with its history over its card); `Hundred` (the cells, a hundred turned sliding as the calendar's month); `Texts`; `NotebookRoute`. In `:core:designsystem`, `StandingCell` (a number in its standing, drawn by the notebook and the start page's card) and the standings' words in the three languages (`standingName`, `standingSaid`: "144, found"). The start page's card (§7.11, item 5), drawn once a number is in it: the count, the number met last as a cell with its standing, "Open the notebook" (`HomeUiState.notebook`, `NotebookCardUi`); the shell's `NotebookKey`.
- **Tested**: `NotebookUiStateTest` (the page opening on the number met last, the cells' standings, 901–999's ninety-nine cells and nothing past them, a page past 999, the number opened kept only where it is met and shown, the primes' lens on the first hundred, 25 and the met among them, a lens that holds for none, a number typed found or not, the field's digits); `NotebookScreenTest` (each cell heard as one sentence, a number not met taking no touch, the number opened with its history, its card and its note, a number met once, the touches, a lens and its sentence, the search key and a hardware keyboard's Enter, a number not met said under the field, the tenth hundred, an empty notebook; dark, Italian, Spanish, twice the text size, a 320 dp phone, an open foldable, `assertAccessible()` and `walkPage()`); `NotebookViewModelTest` through Room and the real engines (a game played to its end in the notebook at once and the page opening on it, a Target given up met as missed, a number opened and closed, a hundred turned, a number looked for found and not, a lens chosen and let go, the page brought back from its saved state); the start page's card in `HomeUiStateTest`, `HomeScreenTest` and `HomeViewModelTest` (none until a game ends, then the number met last). Every gate passes.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A number looked for and not met** leaves the page where it is: only the line under the field says so, and it goes when the field is typed into again. A number found empties the field and puts the keyboard away.
  - **A hundred turned closes the number opened**, as a month turned closes the day opened under the calendar; the lens stays chosen across the hundreds.
  - **A number opened by a touch or found by typing is brought into view by its head** (its number, factors and history), so the card is seen without losing the whole hundred; the number opened when the page is drawn stays where it is (nothing moves when a page is drawn).
  - **The history's date** is the day and the month ("since 18 December"), with the year only when the number was first met in another year than it was last.
  - **A lens that holds for no number of the hundred** says so in its own sentence ("Perfect from 101 to 200: none in this hundred.", "…: in questo centinaio non ce ne sono.", "…: no hay en esta centena."), where "0, 0 of them met" would have been read. The palindromes are counted from two digits, as the card says them (§4.7): nine from 1 to 100.
  - **The ring** (a lens's, a number opened's) stands in a 2 dp margin of the cell's slot, on the page's ground, so it is seen against the ink blue as well as against a missed cell; the slots are a tenth of the column each, about 33 dp on a 360 dp phone, the cells 4 dp apart. **The key's sample for a number not met** is an outline in the quiet ink, since a numeral is all such a number has.
  - **The start page's card** draws the number met last as a 48 dp cell beside its standing's word ("Found with help"), heard as "161, found with help".
  - **An empty notebook** (reached only by a page brought back after a restore) says its empty sentence over the first hundred, nothing opened.
- **Next**: step 7, the progress page.

### 20 Dec 2026 — Phase 2, step 7: the progress page (owner: "Procedi con il passo 7 della fase 2")

- **Built**: `:feature:progress` (§7.17), as step 3's board drew it: `ProgressUiState.of(games, milestones, settings, today, kind, level)`, the whole page from the counted games (each game's streak running and longest, `Statistics.of` for the game and level shown with its rows, every milestone with its day or `Milestones.nearness`); `ProgressViewModel` (the ticker's date, the counted games and the milestones read every time off the main thread, a milestone's day read in the phone's zone through `DailyCalendar`; the game and the level in the saved state, never stored); `ProgressScreen` (the top bar, the streaks, the statistics with the two games and the three levels as `ChoiceSegments`, the share large, the day-and-free sentence, the distribution, Target's games counted apart, the milestones); `ProgressParts` (a row's label tile and bar, a milestone's badge and nearness); `Texts`; `ProgressRoute`. The start page's streaks are its door (§7.11): the whole foot a button with a chevron, heard as its sentences in one and "See your progress" as the action. The shell's `ProgressKey`. In `:core:domain`, `GameRecord.counted()` is public, so the page's streaks and the milestones' are read from the same games the same way; in `:core:designsystem`, the check on a milestone's badge (`GameIcons.Check`).
- **Tested**: `ProgressUiStateTest` (the streaks running and longest, standing on yesterday and ending the day after; Target at the player's level, dailies and free games together, the rows, the latest, the share, the games counted apart; the Riddle's attempts; the level held across the games; a level with nothing played; the milestones on their days and how near; nothing played at all); `ProgressScreenTest` (each streak and row heard as one sentence, the touches, the Riddle's rows, a level with nothing played, nothing at all, the milestones' days and nearness; dark, Italian, Spanish, twice the text size, a 320 dp phone, an open foldable, `assertAccessible()` and `walkPage()`); `ProgressViewModelTest` through Room and the real engines (a game played to its end counted at once, both in a day unlocked and kept with its day, a day caught up counted and never in the streak, a Target given up not found, a practice changing nothing, the player's level first and the choices brought back from the saved state); the start page's door in `HomeScreenTest`. Every gate passes.
- **Decided where the plan said nothing**, each for the owner to see:
  - **Your data's card waits for step 8**, which builds the page it opens: a button drawn before it does something is a dead door (the design's rule). Written into §7.17.
  - **The page opens on Target, at the player's level** (the one the settings keep, Open 37). **A level chosen stays as the game changes**, so the same level is seen in both; until one is chosen, each game shows its own player's level.
  - **With nothing played at all** the statistics card holds its sentence alone, without segments to choose among nothing. **With nothing played at a level** the rows stay, empty, under "Nothing played at this level yet.", and Target's games counted apart are left out; with games at the level they are said even at 0 ("With help: 0").
  - **A row's label** is a small tile of the keys' ground with its figure sized by the tile; the games not found are "X", as the board drew them. A bar is drawn against the longest row; the latest game's in the ink blue with its rim on a dark page, the others on the keys' ground; a row with no game keeps a 4 dp sliver.
  - **Under reduced motion** a game or a level chosen fades its figures in; otherwise the bars grow or shrink in place (§7.17). The figures are at rest when the page is drawn.
  - **TalkBack hears a streak with its game's name**: "Target: 9, current streak. 13, longest streak."; a milestone as one phrase, its name, its line and its day or nearness.
  - **A milestone's day** is said without its year when it is this year's ("Reached on 9 January"), with it otherwise.
  - **The day-and-free sentence in Italian and Spanish**: "Di cui 27 del giorno e 3 dal gioco libero.", "De ellos, 27 del día y 3 del juego libre.", where the draft's "liberi", "libres" would not agree with a count of one.
- **Next**: step 8, Your data, and version 0.20.0.

### 20 Dec 2026 — Phase 2, step 8: Your data, and version 0.20.0 (owner: "Fatto merge e cancellato la PR. Procedi con il passo 8.")

- **Built**: `:feature:settings` with its first page, `data/` (§7.18), as step 3's board drew it: `DataViewModel` (the copy written through the Storage Access Framework's create, `BackupCodec.encode` of `BackupRepository.backup`, the file's name as its file app gives it; a file read whole, 32 MiB at the most, decoded and checked by `fits` before the question; the restore after the yes; one task at a time, off the main thread and to its end even if the page is left; the outcome, the task and the copy asked about as its state, the contents from `BackupRepository.contents`), `DataScreen` (the sentence, "On this phone" as the language's list of measures, "Keep a copy" with the ink button, "Bring one back" with the outlined one, the working line in the button, what came of it under its own card with "Close", a refusal in the dress's error ink; the question as a dialog), `DataRoute`. The progress page's last card, "Your data", opens it; the shell's `DataKey`. `DataContents.empty` in `:core:data`. No new dependency: `activity-compose` is the catalog's, for the pickers; no permission.
- **Version 0.20.0**: `thatsthenumber.versionName`; `CHANGELOG.md`'s 0.20.0 section, its Added from the steps and Your data, and a Changed line for the base Riddle's mend (§11, «Before step 1»), which 0.10.0's section had been rewritten for while the owner's phone holds the six attempts; the README's status, features, roadmap (Phase 2 done), structure and pictures (the number's card under a milestone, the Notebook, the progress page; the start page again, its streaks now a door).
- **Tested**: `DataViewModelTest` on real files and two phones' databases (a copy saved and named, read on a clean phone, asked about with nothing written, brought back on the yes with the choices and a free game under way taken up at its attempt; "Not now" changing nothing; a text file, another app's JSON, a newer copy, a copy cut in the middle, a copy whose Target was changed by hand, a missing file, each refused with the phone as it was; a folder that cannot be written, and the outcome closed); `DataScreenTest` (the list, nothing yet, one of each, the buttons held while saving, a copy saved, a refusal, the question with what it replaces and with nothing lost, a copy back; dark, Italian, Spanish, twice the text size with the question, a 320 dp phone, an open foldable, `assertAccessible()` and `walkPage()`); the progress page's card in `ProgressScreenTest`, whose first walk now touches Back after its pictures. Every gate passes, and the minified release builds.
- **Decided where the plan said nothing**, each for the owner to see:
  - **What a copy came to is said under the card it belongs to**, a copy saved under "Keep a copy", the rest under "Bring one back", with "Close" beside it; a refusal in the dress's error ink, as the board drew it.
  - **"On this phone" with nothing in it** says "No game played yet." ("Ancora nessuna partita giocata.", "Aún no hay partidas jugadas."); a copy of the choices alone is said in the question as "it holds your choices, and no game" and, brought back, "The copy is back: your choices, and no game."; a copy saved whose file app gives no name, "Copy saved.".
  - **The list of what is held is the language's list of measures** (ICU's units list): "70 games played, 57 numbers in the notebook, 3 milestones" in English, "… 57 numeri nel quaderno e 3 traguardi" in Italian; a count of none is left out.
  - **"Open a copy" offers JSON, plain text and any file**, since some file apps call a `.json` file text or nothing; what is not a copy is refused by what it holds, never by its name.
- **Phase 2 is built.** Its acceptance (§11) is the owner's, on a phone, with CI's APK of 0.20.0: the Notebook after a week of play, the progress page, a copy saved and brought back across an uninstall, TalkBack through a card and a hundred. Nothing is tagged: 0.20.0 is not published (§15, «The versions: 0.x until the first release»).
- **Next**: the owner's acceptance of Phase 2; then Phase 3, planned in a session of its own (§11).
