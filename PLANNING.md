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
- **Accepted**: Phase 2, on the owner's phone with CI's APK of 0.20.0 (§11; §15, 20 Dec 2026, «Phase 2 accepted»).
- **Planned**: Phase 3, The daily, whole, version 0.30.0 (§15, 20 Dec 2026, «Phase 3 planned»): the first run and the guided first game, the Riddle's first lines (§4.17), the card's day and forms (§4.18), the feel's settings and the `widgets` file (§5), the sounds (§6.6), the pages with their words (§7.20 to §7.23), the home-screen card (§8), seven steps (§11). Measured: the guided puzzle (`tools/measure/guided.py`) and the card's colour (`tools/measure/card_colour.py`).
- **Answered**: Open 12 and 58 to 64, every proposal taken (§15, 20 Dec 2026, «Open 12 and 58 to 64 closed»).
- **Built**: Phase 3's step 1, the domain and the data (§15, 20 Dec 2026, «Phase 3, step 1: the domain and the data»): the guided game and its lessons, the first run's gate, the card's day and forms, the feel's settings, the guided game kept, counted nowhere and carried by a copy.
- **Built**: Phase 3's step 2, the sounds and the feel (§15, 20 Dec 2026, «Phase 3, step 2: the sounds and the feel»): eight sounds from `tools/make_sounds.py`, heard at their moments in both games; the vibration's and the sounds' switches and the motion's three answers obeyed by the pages.
- **Seen**: Phase 3's step 3, the board (§15, 20 Dec 2026, «Phase 3, step 3: the board drawn», «Phase 3, step 3: the board seen»), approved by the owner with Open 65 and 66's proposals.
- **Built**: Phase 3's step 4, the first run and the guided game (§15, 20 Dec 2026, «Phase 3, step 4: the first run and the guided game»): `:feature:onboarding` with its three pages and the shell's gate; the guided game's lines, top bar and end in Target's page; the first Riddle's lines.
- **Built**: Phase 3's step 5, Settings (§15, 20 Dec 2026, «Phase 3, step 5: Settings»): `:feature:settings`' page with how to play and its two pictures, the licences page, the start page's door; "Play the first game again".
- **Built**: Phase 3's step 6, the card (§15, 20 Dec 2026, «Phase 3, step 6: the card»): `:widget` on Glance, «Today's numbers» in its three forms on the family's grounds and finishes, its settings page with the real card, the pin request in Settings, a row opening its game of today, redrawn by a move that changes it, at midnight and by the exempt broadcasts.
- **Built**: Phase 3's step 7, TalkBack, and version 0.30.0 (§15, 20 Dec 2026, «Phase 3, step 7: TalkBack, and version 0.30.0»): a whole game of each kind walked by what TalkBack hears, and what the walk found mended (the end, the milestone and the question said where they were silent, an undo and a start again said, a sentence twice heard twice, signs read as words, the number's card read with its labels); `CHANGELOG.md`'s 0.30.0, the README's features, roadmap and pictures. **Phase 3 is built.**
- **Accepted**: Phase 3, on the owner's phone with CI's APK of 0.30.0 (§11; §15, 20 Dec 2026, «Phase 3 accepted»).
- **Drawn**: Slide's prototype (§15, 21 Dec 2026, «Slide's prototype»), `tools/prototype/slide.html`, for the owner to play: the classic, the game of the day, the Problems at three entry rules, Signs and Quotients; its second version from the owner's first answers (§15, 21 Dec 2026, «Slide's prototype, second version»).
- **Answered**: Open 9, on the prototype (§15, 21 Dec 2026, «Slide's prototype played: Open 9 closed»): the Problems' new tile enters on the side opposite the push, where it will enter always shown; one move allowed over the minimum; the levels moved up; «Make the 256» as the game of the day; no undo in the classic; Quotients a mode, Signs left out.
- **Planned**: Phase 4, Slide, version 0.40.0 (§15, 21 Dec 2026, «Phase 4 planned»): the engine with its two rules and four modes (§4.10), the six milestones (§4.8), version 3 of the database (§5), the seeds and the six frozen files (§6.1, §6.5), two sounds (§6.6), the tiles (§7.2), Slide's page, the board and its end with their words (§7.24 to §7.26), the start page's card, the progress page's Slide, Settings' rows, seven steps (§11). Measured: the cost of the frozen Problems (`tools/measure/slide_pool.py`). **Answered**: Open 67 to 74, every proposal taken (§15, 21 Dec 2026, «Open 67 to 74 closed»).
- **Built**: Phase 4's step 1, the engine and its files (§15, 21 Dec 2026, «Phase 4, step 1: the engine and its files»): Slide's types and its six milestones; the push under both rules, the tiles entering, the four modes, the orders, the records; the six frozen files from `tools/make_slide.py`, checked line by line and pinned against `tools/reference/slide.py`. **Answered**: Open 75 (a `left` column, a free one left kept apart from a way seen) and 76 (a Quotients board that can no longer be emptied said so), the proposals taken (§15, 21 Dec 2026, «Open 75 and 76 closed»).
- **Built**: Phase 4's step 2, the data (§15, 21 Dec 2026, «Phase 4, step 2: the data»): `Slide.hopeless`, version 3 of the database (`slide_games`, the second migration), `SlideRepository`, the two levels, Slide's games in the backup file with their check. **Answered**: Open 77 (what "This phone holds nothing yet" counts), the proposal taken (§15, 21 Dec 2026, «Open 77 closed»).
- **Seen**: Phase 4's step 3, the board (§15, 21 Dec 2026, «Phase 4, step 3: the board drawn», «Phase 4, step 3: the board seen»), approved by the owner with Open 78 to 81's proposals.
- **Next**: Phase 4's step 4, the board page.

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
| Home-screen card | Glance on its WorkManager (Phase 3, §8; Open 58) |
| Testing | JUnit 4, Truth, Turbine, coroutines-test; Robolectric (Room, Compose UI tests); Room's `MigrationTestHelper` |
| Quality | Android Lint, ktlint through Spotless, the forbidden-permission check |
| License | GPL-3.0-or-later. Every dependency needs a GPL-3.0-compatible licence and the owner's approval |

Phase 4 brings none: a swipe is Compose's own gesture, and Slide's files are read by the JVM's own resources. One new dependency was foreseen, Phase 3's, and asked of the owner before it is built (Open 58): **Glance** (`androidx.glance:glance-appwidget`, Apache-2.0) for the home-screen card, the twin's at its version (1.2.0), with **WorkManager** (`androidx.work:work-runtime`, Apache-2.0), which Glance brings, pinned at the version the family's cards proved (2.10.5) as the twin's catalog pins it. Everything else above is in the catalog already.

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
│   ├── settings/           # Your data (Phase 2); settings, how to play and the licences (Phase 3)
│   ├── onboarding/         # The first run's pages (the guided first game is :feature:game's)
│   ├── slide/              # Phase 4: Slide's page, the board, its end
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

**The milestones** (VISION §11; Open 49): a closed list in the domain (`Milestone`, `:core:model`; `Milestones`, `:core:domain`, `progress/`), each a predicate over the counted games and **how near it is** (`Nearness(count, target)`), checked in the transaction that ends a game (§5), and for a classic's tiles in the one that makes them (its end can be hundreds of pushes away, §7.25), unlocked once with its instant, **never taken back** (a restore replaces them with the file's, §4.15). Recognition, never a key: nothing is unlocked by one.

| Milestone (stored name) | Reached when | How near |
|---|---|---|
| Seven in a row (`seven_in_a_row`) | a game's streak (§4.8) reaches seven, Target's or the Riddle's | the longer of the two longest streaks, of 7 |
| Both in a day (`both_in_a_day`) | one date's dailies won in both games, at any level, caught up or not | the most games of one date won, of 2 |
| The whole day (`whole_day`) | one date's six dailies won, every level of both games, help or none, caught up or not | the most dailies of one date won, of 6 |
| Ninety numbers (`ninety_numbers`; Open 55) | the Notebook holds 90 numbers (§4.14) | its numbers, of 90 |
| The shortest way (`shortest_way`) | an advanced Target won without help in as few steps as its shortest way | 0 or 1, of 1 |
| The first 256 (`tile_256`; Phase 4, Open 70) | a 256 made in Slide's classic or Make the 256 (§4.10), never in a practice | the highest tile made, in doublings: 128 is 7 of 8 |
| The first 512 (`tile_512`) | a 512, the same way | the same, of 9 |
| The first 1024 (`tile_1024`) | a 1024, the same way | the same, of 10 |
| The first 2048 (`tile_2048`) | a 2048, the summit | the same, of 11 |
| Perfect shot (`perfect_shot`) | an advanced Problem won in its fewest moves (§4.10) | 0 or 1, of 1 |
| Clean sweep (`clean_sweep`) | an advanced Quotients board emptied in its fewest moves | 0 or 1, of 1 |

Measured (`tools/measure/notebook.py`, the base Riddle mended, a player of both games every day): ninety numbers come on the 166th day at the base level alone (the 61st with two free games of each a day), the 59th at the intermediate, the 49th at the advanced, the 18th to one of all six. A hundred would never come at the base level alone, whose two games end on 98 numbers in ten years, 4 and 8 never among them: so ninety (Open 55). "Every number from 1 to 100", which the vision's Notebook invited, is not a milestone: a player of all six days meets the last of them on the 1375th day, nearly four years.

A milestone reached is said on the end card of the game that reached it, in the pavone (§7.13, §7.5), and kept on the progress page with its date (§7.17). The vision's fourth example, "the first 512 tile", is Slide's: Phase 4 adds its six (§4.10, Open 70), read from Slide's counted games as these are read from Target's and the Riddle's.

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

### 4.10 Slide (Phase 4; planned 21 Dec 2026, §15, «Phase 4 planned»)

**Slide is a game of its own beside Today's numbers, never inside it** (Open 67): its own page reached from a card on the start page, its own day, its own records. The daily, the calendar, the streaks, the Notebook and the home-screen card stay Target's and the Riddle's. Its engine is `:core:domain`'s `slide/`, pure Kotlin, every rule named in a test. The rules were played by the owner on the prototype (`tools/prototype/slide.html`, Open 9 and 32); where the two differ, this section is the rule.

**The board** (`SlideBoard`, `:core:model`): sixteen cells read row by row from the top left, each empty (0) or a tile, a whole number of 1 or more. A **push** (`Push`: `LEFT`, `UP`, `RIGHT`, `DOWN`; `Direction` is the Riddle's) moves every tile as far as it goes toward its wall, line by line, the cell nearest the wall first. Two tiles that meet are joined by the mode's rule; a tile joins once a push, and a tile made by a join never joins again in the same push. `Slides.push(board, push, rule)` answers the board after, what each tile did (from where to where, joined with which), the sum of the tiles made, and whether the board changed. **A push that changes nothing is no move**: nothing enters, nothing is counted or stored, and the board nudges toward the wall and back (§7.25).

| Rule (`JoinRule`) | When two tiles a and b meet | Used by |
|---|---|---|
| `SUM` | a = b: one tile, a + b | the classic, Make the 256, the Problems |
| `QUOTIENT` | a = b: both vanish; one divides the other: one tile, the larger over the smaller; else they stay apart | Quotients |

Under `SUM` the rule is the classic's: 2 2 2 2 pushed left becomes 4 4, 4 2 2 becomes 4 4, 2 _ 2 4 becomes 4 4. Under `QUOTIENT` **a pair that vanishes leaves room**: the tile behind it meets the tile before the pair in the same push (3, 2, 2, 6 pushed left leaves 2: the 2s vanish, then 3 and 6 make 2). In the engine a tile is an `Int` and a sum is checked (`Math.addExact`); the largest tile a board of sixteen can hold is 2¹⁷ = 131 072.

**A tile entering**, after a push that changed the board:

- **The classic and Make the 256**: drawn from the game's `SeededRandom` (§4.5), two draws a tile: the cell, `empties[nextInt(count)]` among the empty cells in reading order; then the value, a 4 when `nextInt(10) == 0`, else a 2. The n-th tile to enter is drawn n-th whatever came before, so the same pushes give the same game on every phone. Two tiles enter an empty board at the start, the same way.
- **A Problem**: the next tile of its queue, in the first free cell of **the edge the tiles left** (`Entry.opposite`): pushed left, the right column read from the top; right, the left column; up, the bottom row read from the left; down, the top row. A push that changed the board always leaves that edge a free cell (a line that changed lost a tile or closed a gap). **Where it would enter after each of the four pushes is always shown** (§7.25), on a cell that holds a tile too: it does for some eight pushes in ten (`tools/measure/slide_entries.py`; Open 78).
- **Quotients**: nothing enters.

**The modes** (`SlideMode`; stored `classic`, `day`, `problem`, `quotients`, §5):

1. **Classic.** No level, **no undo**: the record and the milestones count only if every push is final (Open 9). It begins from the game's own seed, a `Long` drawn when it begins and stored with it, so a game taken up is its seed and its pushes played again. It is never won or lost: it **ends** (`ENDED`) when no push changes the board, its result its score (the sum of the tiles made) and its highest tile. One classic under way at a time; "A new game" over one under way asks first (§7.25) and ends it as it stands, its score and its highest tile kept: a classic is never missed.
2. **Make the 256** (the day's; Open 9). The same for everyone: its tiles from `SeededRandom((601 << 32) + day)` (§6.1), the day counted as Today's numbers count it (§4.5). No level, no undo. **Won** the moment a 256 is made, its result the pushes it took; **lost** when no push changes the board before. **Today's only** (Open 68): a game begun before midnight stays its own day's and can be finished, and no past day is caught up. Once it is over, "Play it again, as practice": the same tiles, a practice counting nowhere (§4.13).
3. **Problems.** **Three a day, one at each level**, the same for everyone, and free ones without end (Open 68), from a frozen file (§6.5). A problem (`SlideProblem`): the board, the tiles to come (N + 1, each a 2 or a 4), the goal, N (the fewest pushes that make it, found by a search: never fewer) and one way of N pushes. The player has **N + 1 pushes**; the game is **won** the moment the goal is on the board, **perfect** when it took N. With the pushes spent and no goal it stays under way: undo, start again, or **see the way**, which ends it `LOST` and shows the file's way. Undo takes the last push back, and the tile that entered with it leaves (it comes again with the next push); start again takes them all; neither is stored.
4. **Quotients.** Three a day, one at each level, and free ones, from a frozen file (§6.5). A board (`QuotientsBoard`): its tiles, the fewest pushes that empty it, and one way. **Won** when the board is empty, its result the pushes taken against the fewest. Since nothing enters, a board that is not empty always has a push that moves a tile; **a board whose tiles can no longer be emptied is hopeless** (Open 76): its values, whatever their places, can no longer all go (two equal ones vanish, a divisor and its multiple leave the quotient: a search over the values alone, ten at most), and the line says so once, at the push that made it so. It stays under way: undo, start again, see the way (`LOST`). A board whose values could still empty but whose places never let them meet is not called hopeless: the line never says what is not sure. No limit on the pushes (the owner: harder boards rather than fewer pushes).

**The levels** (the app's `Level`, its names Base, Intermediate, Advanced), the owner's on the prototype's second version (§15, 21 Dec 2026):

| Level | A Problem: N, of N + 1 pushes; tiles at the start; their values | Quotients: tiles; fewest pushes; a hundred games of random pushes empty it |
|---|---|---|
| Base | 5 of 6; 7 tiles; 2 to 16 | 6 tiles; 3 or more; any share |
| Intermediate | 7 of 8; 9 tiles; 2 to 32 | 8 tiles; 4 or more; any share |
| Advanced | 9 of 10; 11 tiles; 2 to 32 | 10 tiles; 6 or more; 30 or fewer |

**The player's level** is one for the Problems and one for Quotients (`level_slide_problems`, `level_slide_quotients`, §5), the intermediate until changed, kept as Target's is: chosen on Slide's page and in Settings. The day's other two are always one touch away.

**The goal of a Problem** is the highest tile a search makes in exactly N pushes and never in fewer, above every tile of the start. A Quotients board is made of pairs that vanish (x and x), some split into a multiple and its divisor (x becomes x·y and y, y from 2 to 5, no tile above 99), placed at random; it is kept when a search empties it within twelve pushes in its level's fewest or more, and at the advanced level only when a hundred games of random pushes empty it thirty times or fewer.

**Measured**:

- **The summit** (the owner, §15, 18 Dec 2026, Open 1, in the archive). `tools/measure/slide_reach.py`, four hundred games: at random, 128 is reached in 52% of the games, 256 in 8%, 512 never; keeping the tiles in a corner, 256 in 51% (after about 180 pushes), 512 in 3% (about 300), 1024 never. Each tile costs about twice the pushes of the one before: 1024 about six hundred, 2048 over a thousand. So every power is greeted the first time it is reached, and 2048 is the summit, not a win. On three by three 128 is already rare (1%); on five by five a random player reaches 1024 in 23% of the games: four by four is the board.
- **Make the 256** (`tools/measure/slide_prototype.mjs`, the prototype's engine): on a thousand days' tiles the corner player makes it 46% of the days, at push 185 (median); the owner played better than it. A fixed count of pushes (100, on the prototype) ended mid-game and too easy.
- **The Problems** (the same script, on the prototype's problems): a way that makes the goal only at the push more never passes through a shortest way, and every problem has some, about ten times the shortest ones (Intermediate: 12 shortest ways, 142 at the push more, medians); random pushes win 1.3%, 0.1% and none in the fewest, 4.7%, 0.5% and 0.1% with the push more. **Making them** (`tools/measure/slide_pool.py`, Python's standard library, the rule above): 5.5 draws and a few hundredths of a second a Base problem, 4.2 draws and 0.2 s an Intermediate, 18 draws and 11.6 s an Advanced, whose goal is a 64 or a 128: a thousand Advanced problems take about three hours on one core, once.
- **Quotients** (`slide_prototype.mjs`): random pushes empty 67% of the Base boards (3 pushes at the fewest, the median), 48% of the Intermediate (4), 14% of the Advanced (6).

**The milestones** (Open 70; §4.8's list, closed, gains six): the first 256, 512, 1024 and 2048 made, in the classic or Make the 256 (never in a practice, nor in a Problem, whose goal is given): every power from 256 greeted the first time (VISION §8), the vision's "first 512 tile" among them; **Perfect shot**, an Advanced Problem won in its fewest; **Clean sweep**, an Advanced Quotients board emptied in its fewest. A power past 2048 is greeted on the board's line, not kept as a milestone.

**Slide's records** (`SlideRecords.of(games)`, `:core:domain`, `slide/`; Open 71): computed every time from the counted Slide games (over, not a practice), never kept as counters. The classic's games, its best score, its highest tile and how many games reached each tile (128 or less, 256, 512, 1024, 2048 or more); Make the 256's days played, made and missed, the fewest pushes and the latest; at each level of the Problems and of Quotients the games played, won, won in their fewest, and the ways seen. They stand on the progress page (§7.17), Slide beside Target and the Riddle.

**What a game ends on**: the classic and Make the 256 end on their highest tile, and its card (§4.7) stands under the end card, "The card of 256", as a Target's does (§7.15). **Slide's tiles do not enter the Notebook**, whose numbers are the ones Target and the Riddle end on (§4.14): every one would be a power of two.

**Lenses leave** (Open 33): a tile is a number. **Signs leaves** (the owner, 21 Dec 2026): the classic with an obstacle, where Quotients is a game of its own.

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
- **Slide's pushes** (Phase 4): under `SUM`, 2 2 2 2 (4 4), 4 2 2 (4 4), 2 _ 2 4 (4 4), 8 4 4 (8 8, never 16) and 2 2 4 4 (4 8), each pushed in the four directions; under `QUOTIENT`, 12 3 (4), 6 6 (empty), 3 2 2 6 (2: a pair vanishing leaves room), 5 7 (apart), 2 4 8 (2 8: the 2 made never joins again in the push); a push that changes nothing is no move, brings no tile, is not counted and is not stored; a sum past `Int` throws (a board made for it).
- **Slide's entering tiles**: the n-th tile the same after different pushes; Make the 256's first tiles of seven dates against the reference; a classic taken up from its seed and its pushes equal to the one played; the edge opposite each push and its first free cell, read from the top or the left; a push that changed the board always leaves one (walked over every board the files' ways pass through).
- **Slide's modes**: Make the 256 won at the push that makes it, tiles left on the board; lost when no push changes the board; its practice the day's tiles again, counting nowhere; a game begun at 23:58 its own day's; a Problem won at N (perfect) and at N + 1, under way with its moves spent, an undo taking the entered tile back and the next push bringing it again, see the way ending it lost; a Quotients board emptied, stuck and undone; the classic's new game over one under way ending it with its score; one free Problem and one free board under way, a new one over one with a move leaving it lost.
- **Slide's files**: every problem and board of the six files played along its way to its goal, and none reachable in fewer (a search of N − 1); every goal above its start's tiles; the counts, the first lines and the checksums against the reference; the daily and free orders' first places; the n-th day and the n-th free one of each level.
- **Slide's records and milestones**: a practice and a game under way in nothing; the first 256 reached by Make the 256 and by the classic, never by a practice nor a Problem whose goal is 256; the first 2048 with the three before it already reached, and all four by one game; Perfect shot not at the intermediate level nor at N + 1; Clean sweep only in the fewest.
- **The Lattice**: every shipped grid has one solution (a test solves them all).
- **The number's card** (Phase 2): every fact of every number from 1 to 9999 against the reference's counts and checksums, and twenty cards whole; 1 the unit with no class; 2 a prime, a Fibonacci number (1 + 1) and a power of two; 64 a square, a cube and a power of two; 144 a square and a Fibonacci number (55 + 89); 36 a square and triangular; 6, 28 and 496 perfect, 945 the first odd abundant number; 3999 the last numeral and 4000 none; a number below 1 refused.
- **The statistics**: a practice in nothing; a game under way in nothing; a free game left and a Target given up not found; a daily caught up counted; a Target won after undoing steps counted by the steps on its line; the shortest way at the advanced level of three and of four steps; a level with no game played.
- **The streak's longest**: a run that ends before today and a longer one running; a run broken by a day caught up later; the first daily's date.
- **The milestones**: seven in a row reached at the seventh day and not before, by either game, never by days caught up; both in a day and the whole day reached by a day caught up later, and the whole day with help; the ninetieth number met, at the base level alone too; the shortest way not reached with a help, nor at the intermediate level; a milestone reached once, never again and never taken back by a game that changes nothing.
- **The Notebook**: a number met by a Target and by a Riddle, at two levels, found then missed, once with help (its standing found; its counts each); a practice that changes nothing; a free game left that enters as missed; the latest number when two games end the same day; a page of 901–999 with ninety-nine cells; a number typed that is not met, 0 and 1000 not typed; each lens on the first hundred (25 primes, 9 squares, 3 cubes, 12 triangular, 9 Fibonacci, 6 powers of two, 2 perfect, 22 abundant, 9 palindromes, the unit counted in none: the reference's).
- **The backup**: the round trip of a phone with every kind of game (won, lost, given up, left, with help, under way, caught up, practice) and its milestones; a file that is not JSON, JSON of another app, a newer version, a version 0, a file cut in the middle; a game whose moves cannot be its own, a move after the end, a Target with seven numbers, a Riddle with a clue untrue of its number, two counted games of one day, a practice before its day's game is over, two free games under way of one kind, a daily of a date after the file's, an unknown milestone: each `Damaged`, nothing changed.
- **Sharing**: the text of a Target won with help, given up, free; of a Riddle found at the first attempt and lost; never a numeral of the puzzle in it, nor in the picture.
- **The first run** (Phase 3): a clean phone shows it; a phone with a game and no key does not, and the key is written; the guided game begun writes it, and so does "I know how to play"; the process gone on its second page starts it again there; a restore leaves the key as the phone had it.
- **The guided game**: its puzzle in the base pool, two steps and never one; it is in no counted game (the streak, the statistics, the Notebook, the milestones, the calendar, free play's game under way, the share); one under way at most, taken up after the process is gone, begun anew once over; carried by the backup and accepted by the check, refused (`Damaged`) with another puzzle, another level, a date or a practice number; the lesson of every moment; `FAR` after each of the nine first steps that leave 13 out of one step's reach and after none of the nine that do, never with the winning step; `UNUSED` at a win with a number left, not at one with none; a game taken up at each moment showing that moment's lesson.
- **The Riddle's first lines**: said in the first Riddle only, a daily or a free one, at each level; `DIRECTION` never at the advanced level and `RANGE` never at the others; a first Riddle won at its first attempt says no more than its goal, and the next Riddle says nothing; a first Riddle taken up shows its moment's line; a first Riddle left with no attempt (a free game giving way) leaves them to the next.
- **The card's day** (`TodayCard`): nothing played; a game under way at the player's level and another level of the same game won (the row says under way, the streak counts the day); the player's level changed with a card placed; midnight with a game under way (the new day's row to play, yesterday's game on its own date); a day caught up from the calendar changing no row of today; never a numeral of a puzzle in the card's words.
- **The card's forms** (`CardFit`): every reference grant, at the text sizes from 1 to 2, in the three languages; the parts given up in their order and none cut.
- **The settings** (Phase 3): a value of a new key this version does not know reads as its default; the motion's three answers against the phone's two; a copy with the new keys and one without them (read as the defaults).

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

### 4.17 The first run and the guided first game (Phase 3)

**The first run** (`:feature:onboarding`, §7.20): three pages, then the guided game. It is shown once, at the first launch, and it is done (`first_run_done`, §5) the moment the guided game is begun or skipped. **A phone that already holds a game is past it**: with the key absent and a game in the database (the owner's phone, from 0.10.0), the first run counts as done and the key is written then (`FirstRun.done(settings, hasGames)`), so no update ever shows it. It is the phone's, as the card's looks are: neither the backup file nor a restore carries it.

**The level page** sets the two games' levels together, one choice, the intermediate until changed (Open 59); from then each game's level is its own, in Settings, on a daily's page and in free play, as now (Open 37).

**The guided first game** (`Guided`, `:core:domain`, `game/`): a Target at the base level on one fixed puzzle of the base pool, **2, 3, 7, 8 → 13** (Open 60). Measured over the whole pool (`tools/measure/guided.py`): a base puzzle leaves its target one step away after 14.2% of the first steps it allows (the median 11.8%; 38.5% of the pool after a single one); among the 1305 with four different numbers and a target up to 30, none leaves more than half, and two leave half, 1, 4, 7, 9 → 12 and 2, 3, 7, 8 → 13 (9 first steps of 18: 3 + 2, 3 × 2, 7 − 2, 8 + 2, 8 − 2, 8 × 2, 7 × 3, 8 + 3, 8 + 7), its nine ways using all three operations; four different numbers mean that no subtraction to zero waits for a first hand, and no step by 1. It is a Target in every rule (the steps, the refusals, undo, start again, the help, give up), and apart in these:

- **Its mode is `guided`** (`GameMode.GUIDED`, stored `guided`, §5): begun by the first run's last page and by Settings' "Play the first game again" (§7.22); one under way at the most, taken up by either door while it is under way, begun anew once it is over.
- **It never counts** (§4.8): not a daily and not a free game, so no streak, statistic, Notebook entry, milestone or shared result; the start page, the calendar and free play never see it. The backup file carries it as any game, and the check accepts it when its puzzle is the guided one at the base level, with no date and no practice (§4.15).
- **Its lines** (`Lesson`, `Lessons.of(game, chosen, refused)`): the rule the moment asks for, in the rule's place on the page (§7.21), one at a time. A pure function of the game, the hand (a number chosen) and whether the last touch was refused (the page's `Said`), so a game taken up shows the line of its moment, at rest, and nothing is stored: `GOAL` before the first step with nothing chosen; `OPERATION` before the first step with a number chosen; `REFUSED` after a refusal, until the next touch; after a step, `STEP` while the target is one step away and `FAR` when no single step reaches it; at the win `DONE`, with `UNUSED` before it when a number is left on the table.
- **Its end card** (§7.5) says "That's the number." and the lesson `DONE`; how it went as any Target's; in what comes next one ink button, "Start playing", which opens the start page in the game's place; no share; the card of 13 under it (§7.15).

**The Riddle's first lines** (Open 61): no second guided game. The player's first Riddle, at whatever level and in whatever mode, says its rules the same way, the moment's in its rule's place: `RIDDLE_GOAL` before the first attempt; after one attempt missed `DIRECTION` on the board (what is greyed, a row folding) or `RANGE` on the keypad (the numbers left above it); after two or more `CLUE` (a clue comes with each, and all of them leave one number); `CROSS` while "Cross out" is on. One a moment, so none hides another. They end with that game, won or lost (`riddle_lessons_done`, the phone's, §5), and change nothing in it: a daily said its lines counts as any daily. **A phone that holds a Riddle over is past them**, as a phone with a game is past the first run: with the key absent and a Riddle ended in the database (the owner's phone, from 0.10.0), the lines are not said and the key is written then (`FirstRunRepository.riddleLinesDue()`; step 4). Every Riddle opened before the first one ends says them, each at its own moment.

### 4.18 Today's card on the home screen (Phase 3)

**What it reads** (`TodayCards.of(date, settings, todays, counted)`, giving a `TodayCard`, `:core:domain`, `card/`): the date and its daily's number (`Dailies.number`); a row a game, Target then Riddle, at the player's level, standing as today's card says it (§7.11: to play, under way with its steps or attempts, found, found with help, missed), with that standing's mark as the calendar draws it (§7.12); the two streaks (§4.8, `Streaks`). The row is the start page's `DayRowUi.of`, moved into `:core:domain` (`daily/DayRow`, from a `DayGame`, the state and the date it was begun on) so that the page and the card read one rule (step 1; `DayRowUi` is its name on the start page, which keeps its words and its action). The day's other levels are not on the card: a day won at another level counts for the streak, which says so, and the row says the player's level as the start page does. **No number of the day is ever on the card**, neither the target nor a number found: the card stands on a home screen anyone can see, and the puzzles are the same for everyone (Open 63).

**Its forms** (`CardFit`, `:core:domain`, `card/`, pinned by `CardFitTest` at the family's reference grants, one cell 85 dp, rows 85, 189 and 293 dp high, two, three and four cells 159, 250 and 340 dp wide): **tall** (two rows and up): the eyebrow (whole, or "#13" where it is narrow), the date, the two rows (the name over its level's line, the mark, the standing in words), the streaks' line (or its short form, "In a row: 6 · 2"); each part given up where it does not fit, in the order the card can best spare it (the date, the level's line, the standing in words beside the mark, which then takes the level's place under the name on a card too narrow for it beside, "Target / Found with help", the mark saying it alone, the streaks' line), then the names for their initials; **a row** (one row high): a column a game (its name, or its initial, over its mark over its standing), and the streaks' column where it fits; **one cell**: a row a game, Target first, its initial beside its mark, no eyebrow, the initials stepping down a size and then giving way at a large text size. A mark is 8 to 24 dp (`CardFit`). Every choice is measured on this card's own room, its two games and their marks: no rule ties it to another app's card (§15, 21 Dec 2026, «The card on its own»). Nothing is cut: `WidgetFitTest` lays every form out 5% wider than measured, in the three languages, at the phone's text sizes up to twice, reading the size off Android's own non-linear scaling.

## 5. Data model

### `:core:model` (pure)

`GameKind`, `Level`, `GameMode`, `GameStatus`, `Operation`, `Direction`, the puzzles (`TargetPuzzle`, `RiddlePuzzle`), `GameSetup`, the states, the refusals, `UserSettings` (the appearance and the two levels); from Phase 2 `NumberCard` and its enums (`NumberKind`, `Abundance`, `NumberFact`), `NotebookEntry` and `NumberStanding`, `Milestone`, `Statistics`; from Phase 3 `GameMode.GUIDED`, `UserSettings`' feel (`sound`, `haptics`, `motion` as `Motion` `SYSTEM`, `LESS`, `FULL`) and the phone's two flags (`firstRunDone`, `riddleLessonsDone`), and the card's look (`WidgetLook`: `WidgetGround`, `WidgetCardColor`, `WidgetFinish`, the opacity, the two switches, as the twin's). The appearance's enums are there already. The three scripts' types are gone: `Script`, `Family` and `Mark` left with step 4, their last user (Open 41).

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

**Phase 3 adds no version**: the guided game is a `games` row whose `mode` is `guided` (§4.17), a name `Stored` writes out and `StoredTest` pins, in a column that is text already, so the schema and its identity hash stay version 2's. `GameDao.observeCounted()` leaves it out as it leaves the practices out, and `GameRepository.guidedGame()` begins it or answers the one under way.

**Version 3 (Phase 4; §15, 21 Dec 2026, «Phase 4 planned»)**: Slide's games, in a table of their own, since a push, a seed and a board of sixteen are none of `games`' columns; the second migration.

| Table | Columns | Notes |
|---|---|---|
| `slide_games` | `id`, `mode` (`classic`, `day`, `problem`, `quotients`), `level` (`1`, `2`, `3` for a Problem and a Quotients board; `0` for the classic and Make the 256, so that the unique index holds), `daily_date` (epoch day: Make the 256 and a day's Problem or board; NULL for the classic and a free one), `puzzle` (a Problem's or a board's place in its file, a day's or a free one's, as it was given; NULL else), `board` (a Problem's or a board's sixteen cells at the start, with a space between, 0 for empty; NULL else), `queue` (a Problem's tiles to come; NULL else), `goal` (a Problem's; NULL else), `fewest` (a Problem's N, a board's fewest; NULL else), `way` (the file's way, a letter a push, `l` `u` `r` `d`; NULL else), `seed` (the classic's, drawn when it begins; Make the 256's, from its date; NULL else), `pushes` (the pushes as the line stands, a letter each: an undo shortens it), `status` (`playing`, `won`, `lost`, `ended`), `left` (1 for a free Problem or board left for a new one, lost; 0 else, a way seen among them: Open 75, as `games`' `left`), `score` and `top` (the sum of the tiles made and the highest tile, written with every push), `started_at`, `started_on`, `finished_at`, `practice` (0 for the counted game; 1, 2… for a day's replays) | The puzzle is stored with its game, as `games`' are: a game begun keeps it if a file changes before the app is whole (Phase 8). A day's counted game is one a mode, level and date: a unique index on `(mode, level, daily_date, practice)`. A free Problem's or board's `n` is the count of the free games of its mode at its level, counted in the transaction that begins it (§4.6). `score` and `top` are written so that the records need not play a classic of a thousand pushes again; the backup's check does, and refuses a game whose figures are not its pushes' |

`Migration2To3` creates it and changes nothing else; `SchemaTest`'s `COMMITTED` adds version 3's hash, and a version 2 file with a game of each kind and a milestone in it is taken through it and played on. The milestones' table takes Slide's six names (§4.8) as it takes any. **`SlideRepository`** (`:core:data`): `classic()` (the one under way, or a new one with its seed), `newClassic()` (ends the one under way, §4.10; one with no push gives way and leaves no trace, as §4.6's free games), `dayGame(date)` (today's Make the 256, begun once), `problem(level, date)` and `quotients(level, date)` (a day's, begun once), each null for a date that is not today and has none begun (Open 68: today's only; a page still on yesterday past midnight asks and is told, never stopped), `freeProblem(level)` and `freeQuotients(level)` (the one under way whatever its level, or the level's next; `newFree…` answering `Drawn` or `Tried` as §5's free games), `leave(id)`, `practice(mode, level, date)`, `load(id)` (a game played again from its pushes), `save(id, state)` (a push, an undo or a start again in one write of `pushes`, `score` and `top`, with the status when it ends the game and the milestones it reaches, answered as `GameRepository.save` answers them; a classic's tiles at the push that makes them; the kept pushes compared, never played again, so the thousandth push costs what the first does), `observeCounted()` (every counted Slide game, for the records and the milestones). A push is saved as it is made.

### DataStore (Preferences), file `settings` (already in the allowlist)

The appearance (`theme`, `palette`, `font`), as now. **The levels**: `level_target`, `level_riddle` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate), read into `UserSettings.levels` and written by `SettingsRepository`'s setters. The first plan's keys (`level_factors`, `level_digits`, `level_numerals`, `hard`) are no longer read; Phase 1's step 2 removes them from a file that has them. A setting is never a reason to stop: a name this version does not know reads as its default. The backup file carries them (Phase 2).

**Phase 4's keys**: `level_slide_problems`, `level_slide_quotients` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate), the player's level for each (§4.10). The backup file carries them.

**Phase 3's keys**: `sound` and `haptics` (`true`, `false`; absent, on: the twin's, whose owner chose sounds on, Open 64), `motion` (`system`, `less`, `full`; absent or unknown, `system`); and the phone's two flags, `first_run_done` and `riddle_lessons_done` (absent, false; §4.17), which neither the backup file nor a restore carries. The interface's language is not here: it is the system's per-app language (`locales_config.xml`), opened from Settings (§7.22).

### DataStore (Preferences), file `widgets` (Phase 3)

Each home-screen card's look by its `appWidgetId` (its ground, its colour, its opacity, its finish, its two switches: the streaks and the date, §8), and the version the picker's preview was published for. **Not backed up**, by Android or by the file, as the twin's (its ADR 0004, decision 7): a restore renews the cards' ids, and a look kept under an old id would dress nothing, or the wrong card. A card removed takes its look with it. The allowlist (`data_extraction_rules.xml`) does not name it, and `BackupRulesTest` says so.

### Backup

- **Android's backup** (`data_extraction_rules.xml`, the allowlist): the database and the settings file, as since Phase 0. Version 2 adds a table to the same file, so the allowlist and `BackupRulesTest` are unchanged.
- **Phase 4**: Android's backup carries version 3 in the same file, so the allowlist and `BackupRulesTest` are unchanged. The backup file gains `slide` (each Slide game as `slide_games` keeps it, names `Stored`'s, its pushes a string) and the two levels: fields added, not a version raised (an older reader skips them, `ignoreUnknownKeys`). The check (§4.15) plays every Slide game again, a classic from its seed, a Problem or a board from its own puzzle, into the status, score and highest tile it says, and refuses anything else as `Damaged`: a push after the end, a day's counted game twice, two free ones under way of a mode, two classics under way, a Problem whose way does not make its goal in N, a tile no level gives (2 to 32 in a Problem, 2 to 99 on a board). A day's puzzle is not asked to be the files' today, nor a seed the date's: a game keeps what it was given (§4.15). The two levels go in the settings' `levels` beside the games', as `slide_problems` and `slide_quotients`.
- **The backup file** (Phase 2): §4.15. The settings it carries are the look and the two levels; Phase 3's settings add theirs to it, a field added and not a version raised: `sound`, `haptics`, `motion` (a file without them reads as their defaults); the guided game is in `games` with its mode, `guided` (§4.17). The phone's two flags and the cards' looks stay the phone's.

## 6. The numbers

### 6.1 The seeds

A puzzle's seed is its level's base times 2³² plus the day (a daily) or plus `n` (the n-th free game, §4.6). The bases are arbitrary and frozen with the generators; no base is another's.

| Game | Daily: base / intermediate / advanced | Free: base / intermediate / advanced |
|---|---|---|
| Target | 401 / 402 / 403 | 411 / 412 / 413 |
| Riddle | 501 / 502 / 503 | 511 / 512 / 513 |

Target's base level uses its two bases (401, 411) as its orders' seeds (§6.2), not as a puzzle's.

**Slide** (Phase 4): Make the 256's tiles take `(601 << 32) + day`. The Problems' and Quotients' files (§6.5) are taken in orders, as Target's base pool is (§6.2): the places 0 to 999 shuffled by Fisher–Yates with `SeededRandom(base)`; a day takes its order at `day` modulo the file's size, a free one at `n` modulo it.

| Slide | Daily: base / intermediate / advanced | Free: base / intermediate / advanced |
|---|---|---|
| Make the 256 | 601 (no level) | — |
| Problems' orders | 611 / 612 / 613 | 621 / 622 / 623 |
| Quotients' orders | 631 / 632 / 633 | 641 / 642 / 643 |

The classic's seed is drawn when a game begins (`SecureRandom`'s `nextLong`, no contract asked of it) and stored with the game.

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

**Slide's six files** (Phase 4): `tools/make_slide.py` (Python's standard library, §4.10's rules on `tools/measure/slide_pool.py`'s board of sixteen 4-bit exponents) writes them into `:core:domain`'s resources, `slide/problems-1.txt` to `-3.txt` and `slide/quotients-1.txt` to `-3.txt`, **a thousand lines each** (two years and nine months of days before a day's comes back; free ones meet them in their own order). A line a problem: the start's sixteen cells, the tiles to come, the goal, N and its way (`2 0 0 4 … 0 | 2 2 4 2 2 2 | 64 | 5 | lurdl`); a line a board: its sixteen cells, its fewest and its way. From fixed seeds, the same lines at every run. A thousand advanced Problems take about three hours on one core (`slide_pool.py`), so `--jobs` spreads them over the machine's cores; it is run by hand, once, never by the build, and CI runs no `--check` of it: a test checks what it wrote. **`SlideFilesTest`** reads every line, plays every way to its goal (a board to empty), searches each for a way shorter (none), and pins each file's count, first line and checksum against `tools/reference/slide.py`. `Problems` and `Quotients` (`:core:domain`, `slide/`) read a file once, at the first ask, off the main thread, as the base pool is computed.

### 6.6 The sounds (Phase 3)

Made from code by `tools/make_sounds.py`, the twin's rule (§1): Python's standard library only, the same bytes at every run (`--check` fails if a rebuild would write others), no third-party audio and no licence to carry; 22,050 Hz, 16-bit mono WAV in `:core:designsystem`'s `res/raw` (`sound_<name>.wav`), a few kilobytes each, never edited by hand. Soft and short, a wooden instrument and a bell rather than a buzzer, on the twin's pentatonic scale around C5, so that the two apps sound like one family's. **Eight** (Open 64):

| Sound | When | What it is |
|---|---|---|
| `key` | a number or an operation chosen, a cell touched, a digit typed | a muted wooden tick, barely there |
| `step` | a step made, as the two numbers meet | two marimba notes struck together, then the result's a fifth above |
| `refusal` | a step or an attempt refused | two low muted notes falling a tone (the twin's) |
| `higher` | an attempt missed, the number higher | two marimba notes rising a fourth |
| `lower` | an attempt missed, the number lower | two marimba notes falling a fourth |
| `clue` | a clue arriving, after its direction | one soft bell note |
| `win` | a number found, as the line arrives | the rising arpeggio, on a bell over the marimba (the twin's) |
| `milestone` | a milestone said | a slow shimmer of bells, softer than the win (the twin's) |
| `slide` (Phase 4, Open 73) | a Slide push that changed the board | a soft wooden brush, short, under the tiles' slide |
| `join` (Phase 4) | a push that joined tiles | one marimba note, higher with the tile made, up the scale from 4 to 2048 (a pair that vanishes, the 4's note, softer); one note a push, the highest join's |

A game lost has none: its end card says it. **Phase 4 makes them ten** (Open 73): `slide` and `join`, by the same script; a goal made (the 256, a Problem, an empty board) is the `win`, a milestone the `milestone`, a push that changes nothing is silent (a nudge and the touch's rejection say it). Played by `GameSounds` (`:core:designsystem`, `sound/`, beside its files: `SoundPool` with the game's audio usage) while a game page is started, released when it stops (§9); silent when the phone is on silent or vibrate, read at each sound; Settings' switch turns them all off (§7.22).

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

**Slide's tiles** (Phase 4; Open 72) are pieces too, each saying its number in its numeral, the colour only helping the eye: from 2 to 128 **the ink blue's tones**, the lightest at 2 and the ink blue itself at 128 (the page's ink blue numeral on the light ones, white from 32 up); 256, 512 and 1024 **three deeper blues**, toward the night, white numerals, the ink blue's rim on a dark page; **2048 and beyond the amber**, the summit, as the number found (the dark ink). Quotients' tiles take the same tones by how many primes multiply to make them (a prime the lightest), so the eye reads a divisor at a glance. **The pavone is not on a tile**: it stays §7.13's. The tones, seen on step 3's board (`tools/measure/slide_tones.py`, which prints their edges too): 2 `#DCE6FE`, 4 `#C4D5FA`, 8 `#ABC2F5`, 16 `#91ADEE`, 32 `#5170BE`, 64 `#38549D`, 128 `#233A7A`, 256 `#172A5F`, 512 `#101E47`, 1024 `#08132F`; on a dark page the rim stands on those from 64 to 1024. A tile's numeral has no thousands separator. `ContrastTest` pins each numeral at 4.5:1 on its tile.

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

The view's haptic constants on a touch, a refusal and a win, no `VIBRATE`: the keyboard's tap, a rejection, a confirmation once the number found has arrived. The phone's own setting is followed. **From Phase 3**: Settings' "Vibration" turns them all off (on until changed); the sounds are §6.6's, with their own switch; "Motion" answers as the phone (the default), less or full, and `reducedMotion()` reads it before the phone's animator scale, so "less" turns every movement of §7.6 into its fade whatever the phone says, and "full" plays them even where the phone asks for less (the twin's three answers).

### 7.8 Accessibility

- A tile is a target at 48 dp at the least, labelled with its number and its state ("7, chosen"); an operation with its name ("times", "times, chosen"); a cell with its number and what is known of it ("50, the number is lower", "37, ruled out", "12, crossed out").
- TalkBack is told, by the page's voice: a step ("7 times 8 makes 56"), a step undone ("Undone: 7 times 8 makes 56.") and a start again ("Back to the start."), a refusal, the help, the table's one number left, an attempt and its direction with the clue it brought ("50: the number is lower. New clue: It is even."), a lesson of the first games after the move it follows and once a page, the question before a free game is left, how the game ended ("That's the number.", "The target was 176.", "It was 924."), then the milestone it reached. **The voice** (Phase 3, step 7; §15, «Phase 3, step 7: TalkBack, and version 0.30.0»): polite live regions on three 1 dp nodes that stay, a sentence at a time, each to the next node in turn while the others fall silent, a look of the phone's (200 ms) given to each, and the first after one look of silence; the phone sends a node's words as they are when it looks, every 100 ms, and TalkBack does not speak a node that appears with its words, so every sentence is a change of a node it has seen, and the same sentence twice is heard twice. Nothing that appears with the end (its line, a milestone's note, the question) is a live region. The keypad's number typed is its own live region, read back as a text field's, silent when an attempt empties it.
- What is written with a sign is read with a word: the help ("Try 25 plus 6."), a division refused ("25 divided by 6 is not a whole number."), a product of factors ("2 times 2 times 11", `card_times`: "per", "por"), the divisors as a list ("1, 2, 4, 8"); a choice of a number or a crossing out is said by the label of the node touched, which TalkBack has in its focus.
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
| A daily's state | Waiting · Under way · Found · Found with help · Missed | Ti aspetta · In corso · Trovato · Trovato con aiuto · Mancato | Te espera · En curso · Encontrado · Encontrado con ayuda · Fallado |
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
   - at its end how it stands at the player's level, in §7.9's words ("Waiting", "Under way · 3 steps", "Under way · 2 of 5", "Found", "Found with help", "Missed"), and a chevron. TalkBack hears one sentence a row: "Target, Intermediate. Found with help.", as a button.
   - Under the rows, **one button**, the thing to do today: the first game in the rows' order under way at the player's level, "Take up Riddle"; else the first still to play there, "Play Target". With both over at the player's level, no button, and a line in its place: "Today's two are played. Tomorrow brings two more." The day's other levels are on the game page (§7.3).
   - At the card's foot, under a hairline, **the streaks** (§4.8): one sentence, "Days in a row, each won on its day", then two numbers side by side, each over its game's name, a 0 drawn quiet. Under them, while a streak runs and today is not won yet: "Win today's to keep them going."; with no streak running: "No streak running. Win a game on its own day, and one begins." From Phase 2 **the foot is a button**, the whole of it, to the progress page (§7.17): TalkBack hears its sentence and "See your progress" as the action, and a chevron at its end says it can be touched (the twin's streak row).
3. **The calendar** (§7.12), its own card.
4. **Free play**, its own card: its line in the `eyebrow` role, one sentence ("As many as you like, at the level you choose."); the two games as two segments; the chosen game's three levels as three choice rows, each its name and its line, the level kept in the settings at a touch (it is the daily's level too, Open 37); then the button: "Play", or, with a free game of the kind under way, its sentence ("One is under way, at Base: 2 of 5 attempts used." / "…: 3 steps made."), "Take it up" first and "A new one, at Advanced" under it. The game shown first is the one with a free game under way, else the kind of the latest free game, else Target; the one chosen is kept across a game.
5. **The Notebook** (Phase 2), its own card, drawn only once a number is in it (no dead door): its line, "Notebook", in the `eyebrow` role; "14 numbers met, each with its card."; the number met last as a tile with its standing ("144 · Found"), and the ink button "Open the notebook", which opens it on that number (§7.16).
6. **Slide** (Phase 4; Open 67), its own card, the last, below the daily's (VISION §7: the daily stays the first thing seen): its line, "Slide", in the `eyebrow` role; its sentence; how its day stands, one line ("Make the 256: waiting · Problems: 1 of 3 · Quotients: 0 of 3"), broken only after a "·", each part whole; the ink button "Open Slide" (§7.24). TalkBack hears the card's line and the day's as one sentence.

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
| Slide's card (Phase 4) | Slide · Tiles that slide and add up. · Make the 256: %s · Problems: %1$d of 3 · Quotients: %1$d of 3 · Open Slide | Scorri · Tessere che scorrono e si sommano. · Fai il 256: %s · Problemi: %1$d su 3 · Quozienti: %1$d su 3 · Apri Scorri | Desliza · Fichas que se deslizan y se suman. · Haz el 256: %s · Problemas: %1$d de 3 · Cocientes: %1$d de 3 · Abrir Desliza |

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

Phase 3's pages follow (§15, 20 Dec 2026, «Phase 3 planned»): the first run (§7.20), the guided game's and the Riddle's first lines (§7.21), Settings with how to play (§7.22, §7.23) and the home-screen card (§8). Their words are drafts in the same sense, and the twin's own wherever the two apps say the same thing (its first run, its settings, its card), which these follow; **every one is drawn on Phase 3's board (step 3) before it is built**.

### 7.15 The number's card (Phase 2)

One card (`NumberCardView`, `:core:designsystem`, `components/`), drawn by the end page and the Notebook from `NumberCard` (§4.7) and the note, on the card's ground (`surfaceContainer`, `GroupShape`), in the page's ink: **nothing on it is a piece**, so nothing on it wears the ink blue or the amber.

- **Its head**, in the Notebook only (the end card above it already shows both): the number in `displaySmall`, its factors under it as the end card writes them ("2 × 2 × 2 × 2 × 3 × 3"). On the end page the card begins with its eyebrow, "The card of 144".
- **What it is**: the kind, a line, for a prime ("A prime: only 1 and itself divide it.") and the unit (its sentence); a composite has none, its factors say it.
- **The divisors**: "15 divisors" in `titleSmall`, then every divisor ascending, in tabular figures joined by " · ", wrapping (840's 32 take four lines on a 360 dp phone); then the sentence of the divisors below it (§4.7), not for a prime nor the unit.
- **The classes that hold**, one sentence each with its witness, in §4.7's order.
- **Two rows**, its label and its value: "In Roman numerals CXLIV", "In binary 10010000", the value in tabular figures; TalkBack reads a row as one line, its label then its letters or digits one by one ("In Roman numerals: C, X, L, I, V"), never as a word (Phase 3, step 7: the label was lost under the letters' description). The factors are read with the word for the sign ("2 times 2 times 3"), the divisors as a list.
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
- **Slide** (Phase 4; Open 71): the statistics' segments are the three games; with Slide chosen, its four modes in one block of two rows of two (Classic and Make the 256, Problems and Quotients; Open 80), each name whole and of one size, and, for the last two, the three levels; then its records (§4.10) in the same frame, a sentence, a share large where there is one, and the rows: the classic's "Reached" (128 or less, 256, 512, 1024, 2048 or more) with its games, its best score and highest tile; Make the 256's days played, made and missed and its fewest moves; a Problem's level "In the fewest", "One more", "Way seen"; a Quotients level "In the fewest", "One more", "Two or more", "Way seen". A row carries its name in words, not a label tile. The streaks' card stays the two daily games' (Open 69); the milestones' card lists Slide's six after the five.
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
| Slide's statistics (Phase 4) | Slide · Classic · Make the 256 · Problems · Quotients · one game / %d games · Best score %s · Highest tile %s · Reached · 128 or less · 2048 or more · Days played %d · Made %d · Missed %d · Fewest moves %d · Solved %1$d of %2$d · In the fewest · One more · Two or more · Way seen | Scorri · Classica · Fai il 256 · Problemi · Quozienti · una partita / %d partite · Record %s · Tessera più alta %s · Raggiunta · 128 o meno · 2048 o più · Giorni giocati %d · Fatti %d · Mancati %d · Meno mosse %d · Risolti %1$d su %2$d · Nel minimo · Una in più · Due o più · Soluzione vista | Desliza · Clásica · Haz el 256 · Problemas · Cocientes · una partida / %d partidas · Récord %s · Ficha más alta %s · Alcanzada · 128 o menos · 2048 o más · Días jugados %d · Hechos %d · Fallados %d · Menos movimientos %d · Resueltos %1$d de %2$d · En el mínimo · Uno más · Dos o más · Solución vista |
| Slide's milestones (Phase 4) | The first 256 · A 256 made, in the classic or the day's game. · The first 512 · A 512 made. · The first 1024 · A 1024 made. · The first 2048 · The summit: a 2048 made. · Perfect shot · An advanced Problem solved in its fewest moves. · Clean sweep · An advanced Quotients board emptied in its fewest moves. | Il primo 256 · Un 256 fatto, nella classica o nella partita del giorno. · Il primo 512 · Un 512 fatto. · Il primo 1024 · Un 1024 fatto. · Il primo 2048 · La vetta: un 2048 fatto. · Colpo perfetto · Un Problema avanzato risolto nel minimo di mosse. · Tavola pulita · Una tavola avanzata di Quozienti svuotata nel minimo di mosse. | El primer 256 · Un 256 hecho, en la clásica o en la partida del día. · El primer 512 · Un 512 hecho. · El primer 1024 · Un 1024 hecho. · El primer 2048 · La cima: un 2048 hecho. · Tiro perfecto · Un Problema avanzado resuelto en el mínimo de movimientos. · Tablero limpio · Un tablero avanzado de Cocientes vaciado en el mínimo de movimientos. |
| Your data's card | Your data · Your games and your milestones, copied to a file to keep, or brought back from one. · Open your data | I tuoi dati · Le tue partite e i tuoi traguardi, copiati in un file da tenere, o ripresi da uno. · Apri i tuoi dati | Tus datos · Tus partidas y tus hitos, copiados en un archivo para guardar, o recuperados de uno. · Abrir tus datos |

### 7.18 Your data (Phase 2; Open 51)

**`:feature:settings` comes with its first page** (`data/`), the twin's Your data, reached from the progress page; Phase 3's settings page gives it a second door. Its sentence, then "On this phone" with what it holds ("31 games played, 24 numbers in the notebook, 2 milestones", a locale's list); the games played count Slide's counted ones too (Phase 4), so a phone whose games over are all Slide's is never told that nothing is lost (nor one with games under way alone: Open 77); **"Keep a copy"**, its line and "Save a copy" (the Storage Access Framework's create, `application/json`, the name of §4.15); **"Bring one back"**, its line and "Open a copy" (its open). A copy read is checked whole (§4.15); a good one is asked about in a dialog that says what it holds, from when, and what it takes the place of ("This phone holds nothing yet: nothing is lost." only when it holds no game at all, over or under way; with games under way alone, "It will take the place of the game under way on this phone.": Open 77, built by Phase 4's step 6); "Bring it back" restores, "Not now" leaves everything. While it works, a line says so; at its end, what happened, or why not, with nothing changed. No permission: the system's picker hands the file over.

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Your data · That's The Number sends nothing: no account, no server. Your games stay on this phone, in Android's own backup when it is on, and in any copy you save. | I tuoi dati · That's The Number non invia nulla: nessun account, nessun server. Le tue partite restano su questo telefono, nel backup di Android quando è attivo, e in ogni copia che salvi. | Tus datos · That's The Number no envía nada: ni cuenta ni servidor. Tus partidas se quedan en este teléfono, en la copia de seguridad de Android cuando está activa, y en cada copia que guardes. |
| What it holds | On this phone · one game played / %d games played · one number in the notebook / %d numbers in the notebook · one milestone / %d milestones | Su questo telefono · una partita giocata / %d partite giocate · un numero nel quaderno / %d numeri nel quaderno · un traguardo / %d traguardi | En este teléfono · una partida jugada / %d partidas jugadas · un número en el cuaderno / %d números en el cuaderno · un hito / %d hitos |
| Keep a copy | Keep a copy · Your games, your milestones and your choices, in one file you keep where you like. · Save a copy | Tieni una copia · Le tue partite, i traguardi e le tue scelte, in un file che tieni dove vuoi. · Salva una copia | Guarda una copia · Tus partidas, tus hitos y tus preferencias, en un archivo que guardas donde quieras. · Guardar una copia |
| Bring one back | Bring one back · Open a copy saved before. It takes the place of what this phone holds, once you say yes. · Open a copy | Riprendine una · Apri una copia salvata prima. Prende il posto di ciò che c'è su questo telefono, dopo il tuo sì. · Apri una copia | Recupera una · Abre una copia guardada antes. Ocupa el lugar de lo que hay en este teléfono, cuando digas que sí. · Abrir una copia |
| Working | Saving the copy… · Reading the copy… · Bringing it back… | Salvo la copia… · Leggo la copia… · La riprendo… | Guardando la copia… · Leyendo la copia… · Recuperándola… |
| The question | Bring back this copy? · Saved on %1$s, it holds %2$s. · It will take the place of what this phone holds: %1$s. · This phone holds nothing yet: nothing is lost. · It will take the place of the game under way on this phone. / It will take the place of the %d games under way on this phone. · Bring it back · Not now | Riprendere questa copia? · Salvata il %1$s, contiene %2$s. · Prenderà il posto di ciò che c'è su questo telefono: %1$s. · Su questo telefono non c'è ancora nulla: non si perde niente. · Prenderà il posto della partita in corso su questo telefono. / Prenderà il posto delle %d partite in corso su questo telefono. · Riprendila · Non ora | ¿Recuperar esta copia? · Guardada el %1$s, contiene %2$s. · Ocupará el lugar de lo que hay en este teléfono: %1$s. · En este teléfono aún no hay nada: no se pierde nada. · Ocupará el lugar de la partida en curso en este teléfono. / Ocupará el lugar de las %d partidas en curso en este teléfono. · Recuperarla · Ahora no |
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

### 7.20 The first run (Phase 3)

`:feature:onboarding`, in the family's frame, as the twin's (its PLANNING's archive, 16 Dec 2026, «The first run beside the family's»): one page at a time, its words centred above one wide ink button that stands in the same place on every page, the quiet way past under it; a page arrives sliding a sixth of the width with a fade (a fade alone under reduced motion); the system's back goes a page back; "Step 2 of 3" heard with each heading, and at the page's top a row of three small tiles that says where the run stands, the page's own chosen in amber as a number chosen in the game, those passed in the ink blue, those to come an outline (the twin's departure, kept by its owner; seen on step 3's board); on an open foldable a centred column. No notification is asked for, and the run asks nothing it does not use.

1. **Welcome.** The mark drawn with the game's own tiles (§7.2): 2 and 3, and on them the 6 they make, in amber, turned as if just set down (§7.10); drawn at rest, as a page is (§7.6). The name in the `wordmark` role, the page's heading; the subtitle (VISION §2); three promises, each a title and its line. "Begin".
2. **The level** (Open 59). "Where shall we start?" and its line; three `ChoiceRow`s, a level each, its name and a line said for both games, Intermediate chosen. "Continue" keeps the choice as both games' level.
3. **The first game.** "Your first game" and its line, and under them the guided game at rest, drawn with the game's pieces as the welcome draws the mark: the target 13 over its four tiles, 2, 3, 7, 8 (Open 65), so the page shows what its button opens. "Play the first game" opens the guided game (§4.17) in the run's place, the run done; "I know how to play", quiet, opens the start page.

| What | English | Italian | Spanish |
|---|---|---|---|
| Where it stands | Step %1$d of %2$d | Passo %1$d di %2$d | Paso %1$d de %2$d |
| The promises | Two numbers a day · One to build, one to find, the same for everyone at three levels. · Something true about each · Every number found has its card: its factors, what it is, sometimes a story. · Nothing else · No account, no ads. That's The Number sends nothing. | Due numeri al giorno · Uno da costruire, uno da trovare, uguali per tutti su tre livelli. · Qualcosa di vero su ciascuno · Ogni numero trovato ha la sua scheda: i fattori, che cos'è, a volte una storia. · Nient'altro · Nessun account, nessuna pubblicità. That's The Number non invia nulla. | Dos números al día · Uno que construir, otro que encontrar, los mismos para todos en tres niveles. · Algo cierto de cada uno · Cada número encontrado tiene su ficha: sus factores, qué es, a veces una historia. · Nada más · Sin cuenta, sin anuncios. That's The Number no envía nada. |
| The level | Where shall we start? · For both games. Each can be changed later, on its own. | Da dove cominciamo? · Per tutti e due i giochi. Ognuno si potrà cambiare poi, da solo. | ¿Por dónde empezamos? · Para los dos juegos. Cada uno se podrá cambiar luego, por separado. |
| The levels' lines | Small numbers and short games: a first step. · The everyday game. · Larger numbers, for a practised hand. | Numeri piccoli e partite brevi: un primo passo. · Il gioco di tutti i giorni. · Numeri più grandi, per una mano esperta. | Números pequeños y partidas cortas: un primer paso. · El juego de todos los días. · Números más grandes, para una mano experta. |
| The first game | Your first game · A Target at the base level. Each rule is said when you meet it. | La tua prima partita · Un Bersaglio al livello base. Ogni regola te la dice quando la incontri. | Tu primera partida · Una Diana en el nivel básico. Cada regla se dice cuando la encuentras. |
| The buttons | Begin · Continue · Play the first game · I know how to play | Cominciamo · Continua · Gioca la prima partita · So già come si gioca | Empezar · Continuar · Jugar la primera partida · Ya sé cómo se juega |

### 7.21 The guided game's lines, and the Riddle's first (Phase 3)

**Where they stand**: in the rule's place (§7.3, §7.4), on the keys' neutral ground in a box of rounded corners (16 dp), a line or two in `bodyMedium`, in the page's full ink where the rule is quiet (step 3's board); a new one arrives on the game's spring as the last leaves (a fade under reduced motion), told to TalkBack in a polite live region after the move's own sentence (the twin's `Coach`). The line (§7.3) keeps its refusals and its help, so `REFUSED` stands above the refusal it explains. The guided game's top bar says "Target · First game"; its end card's one button is "Start playing" (§4.17). At the guided win `DONE` stays in the rule's place, at the page's top above the end card, and is not said again inside it (the board).

| Lesson | English | Italian | Spanish |
|---|---|---|---|
| `GOAL` | Build %s from these numbers. Two of them and an operation make a new one. | Costruisci %s con questi numeri. Due di loro e un'operazione ne fanno uno nuovo. | Construye %s con estos números. Dos de ellos y una operación hacen uno nuevo. |
| `OPERATION` | Now an operation, then a second number. | Ora un'operazione, poi un secondo numero. | Ahora una operación, luego un segundo número. |
| `STEP` | The two became one, in their place. Each number is used once. | I due sono diventati uno, al loro posto. Ogni numero si usa una volta. | Los dos se volvieron uno, en su lugar. Cada número se usa una vez. |
| `REFUSED` | A step refused costs nothing. | Un passo rifiutato non costa nulla. | Un paso rechazado no cuesta nada. |
| `FAR` | From here %s is more than a step away. Undo takes a step back; Help shows one. | Da qui %s è a più di un passo. Annulla torna indietro di un passo; Aiuto te ne mostra uno. | Desde aquí %s está a más de un paso. Deshacer vuelve un paso atrás; Ayuda te muestra uno. |
| `UNUSED` | Not every number was needed. | Non servivano tutti i numeri. | No hacían falta todos los números. |
| `DONE` | That is all there is to it. Two numbers a day: one to build, one to find. | È tutto qui. Due numeri al giorno: uno da costruire, uno da trovare. | Eso es todo. Dos números al día: uno que construir, otro que encontrar. |
| `RIDDLE_GOAL` | A number is hidden from %1$s to %2$s, and the clues speak of it. Try one: each attempt missed says higher or lower. | C'è un numero nascosto da %1$s a %2$s, e gli indizi parlano di lui. Provane uno: ogni tentativo sbagliato dice se è più alto o più basso. | Hay un número escondido del %1$s al %2$s, y las pistas hablan de él. Prueba uno: cada intento fallado dice si es mayor o menor. |
| `DIRECTION` | The numbers it rules out are greyed, and a row all ruled out folds away. | I numeri che esclude diventano grigi, e una riga tutta esclusa si ripiega. | Los números que descarta se vuelven grises, y una fila descartada entera se pliega. |
| `RANGE` | The numbers still possible stand above the keys, between two bounds. | Sopra i tasti restano i numeri ancora possibili, tra due limiti. | Sobre las teclas quedan los números aún posibles, entre dos límites. |
| `CLUE` | Each attempt missed brings a clue too. All together they leave one number only. | Ogni tentativo sbagliato porta anche un indizio. Tutti insieme lasciano un numero solo. | Cada intento fallado trae también una pista. Todas juntas dejan un solo número. |
| `CROSS` | A number crossed out is a note for you, never an attempt. | Un numero escluso a mano è un promemoria per te, mai un tentativo. | Un número tachado es una nota para ti, nunca un intento. |
| The top bar · the end | Target · First game · Start playing | Bersaglio · Prima partita · Inizia a giocare | Diana · Primera partida · Empezar a jugar |

### 7.22 Settings (Phase 3)

`:feature:settings`' page (Phase 2 brought its first page, Your data, Open 51), the twin's in its order and its parts (`SettingsSection`, a row's title and its line under it, `TextRow`, `LinkRow` with the arrow that leaves the app). **Its door**: the settings icon in the start page's upper corner, above the name, so the name keeps the page's middle (`GameIcons.Settings`, 48 dp, "Settings" to TalkBack), as the twin's (seen on step 3's board); Your data keeps its door from the progress page and gains this one. The sections arrive one step after another as the page opens (the twin's `arrive`), at rest under reduced motion. Top to bottom:

1. **How to play** (§7.23), the first card.
2. **The games**: each game's name with its three levels as `ChoiceSegments`, the player's chosen; the line under them. The same setting the game page and free play keep (Open 37). **Phase 4** adds two rows, Slide's Problems and Quotients, each with its three levels, the same setting Slide's page keeps (§4.10).
3. **Home screen** (§8; from step 6): "Add the card", which asks the launcher to place it; once one is placed, "The card is on your home screen"; where the launcher takes no request, how to add it by hand.
4. **Language of the app**: the section's name; in it one row, titled with the language the app speaks now ("Italiano"), as the twin's, that opens the system's per-app language page (`ACTION_APP_LOCALE_SETTINGS`), its line saying the phone keeps the choice.
5. **Sound and touch**: "Sounds" and "Vibration", switches; "Motion", three segments, as the phone, less, full, its line saying what the phone asks for now. "As the phone" stands on two lines in its segment on a 360 dp phone, here and in the theme's, as on the twin's: kept so, the name whole (Open 66).
6. **Appearance**: the theme (as the phone, light, dark); the dress (Paper, Vivid, each a `ChoiceRow` with its line); the typeface (Google Sans, Inter, the phone's), each drawn in its own face.
7. **Copies**: "Your data", the row to Phase 2's page.
8. **About**: its first line, what the app sends; Version, Developer, Copyright, Licence (a touch opens its text), Source code (the repository), the twin's five rows in its order, the two pages outside the app opened by the phone's browser through an intent, nothing asked (§10).
9. **Credits**: the typefaces; the notes and where their sources are; "Licences and sources", the page that lists every library with its version and licence and the typefaces' licences (`licenses/`), as the twin's.

**As built** (step 5; §15, «Phase 3, step 5: Settings»): the language's row is titled by a string each language folder writes in itself («English», «Italiano», «Español»), so it names the language the pages really speak, English on a phone set to a language the app has not; the games' line stands once, at the foot of their group, under both games' segments; About's first line is one paragraph with no title. **The licences page**: the app (GPL-3.0-or-later; the name and the mark not covered), the typefaces (Google Sans, Inter, the OFL), the libraries the app ships, each with the version `gradle/libs.versions.toml` gives it (handed to `:feature:settings` through `BuildConfig`, so the page never falls behind the catalog) and the Apache License 2.0, the notes (their sources beside them in the code) and the sounds (the app's own code); a library added to the app is added to `LIBRARIES`. Its words:

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | That's The Number is free software, and stands on free work. Each is credited here, as its licence asks. | That's The Number è software libero, e poggia su lavoro libero. Ognuno è citato qui, come chiede la sua licenza. | That's The Number es software libre, y se apoya en trabajo libre. Cada uno se cita aquí, como pide su licencia. |
| The app | The app · Its code. The name and the mark are not covered by the licence. | L'app · Il suo codice. Il nome e il marchio non sono coperti dalla licenza. | La app · Su código. El nombre y la marca no están cubiertos por la licencia. |
| Typefaces | The default typeface, bundled. · The second typeface, bundled. | Il carattere predefinito, incluso nell'app. · Il secondo carattere, incluso nell'app. | La tipografía predeterminada, incluida en la app. · La segunda tipografía, incluida en la app. |
| Libraries, sounds | Libraries · Sounds · Made by the app's own code, from a few lines of arithmetic. No recording, nothing borrowed. | Librerie · Suoni · Fatti dal codice dell'app stessa, con poche righe di aritmetica. Nessuna registrazione, niente di preso in prestito. | Bibliotecas · Sonidos · Hechos por el propio código de la app, con unas pocas líneas de aritmética. Ninguna grabación, nada prestado. |

| What | English | Italian | Spanish |
|---|---|---|---|
| The page, its door | Settings | Impostazioni | Ajustes |
| Slide's levels (Phase 4) | Slide's Problems · Quotients | Problemi di Scorri · Quozienti | Problemas de Desliza · Cocientes |
| The games | The games · The level today's game opens at, and free play's. | I giochi · Il livello a cui si apre la partita di oggi, e quello del gioco libero. | Los juegos · El nivel en que se abre la partida de hoy, y el del juego libre. |
| Home screen | Home screen · Add the card · Today's numbers, done and still to play, and your streaks, on your home screen. · The card is on your home screen · Hold it there to choose what it stands on. · Today's numbers, on the home screen · Add it from the home screen's widgets: hold an empty spot, then Widgets. | Schermata Home · Aggiungi la scheda · I numeri di oggi, fatti e da giocare, e le tue serie, nella schermata Home. · La scheda è nella tua schermata Home · Tienila premuta per scegliere su che cosa sta. · I numeri di oggi, nella schermata Home · Aggiungila dai widget della schermata Home: tieni premuto uno spazio vuoto, poi Widget. | Pantalla de inicio · Añadir la tarjeta · Los números de hoy, hechos y por jugar, y tus rachas, en tu pantalla de inicio. · La tarjeta está en tu pantalla de inicio · Mantenla pulsada para elegir sobre qué está. · Los números de hoy, en la pantalla de inicio · Añádela desde los widgets de la pantalla de inicio: mantén pulsado un espacio vacío y luego Widgets. |
| Language | Language of the app · Every page speaks it. Your phone's language settings keep the choice. | Lingua dell'app · La parlano tutte le pagine. La scelta resta nelle impostazioni di lingua del telefono. | Idioma de la app · Lo hablan todas las páginas. La elección queda en los ajustes de idioma del teléfono. |
| Sound and touch | Sound and touch · Sounds · Short and soft, while you play. Silent whenever your phone is. · Vibration · A light touch under each number and key. It follows your phone's touch feedback. | Suono e tatto · Suoni · Brevi e morbidi, mentre giochi. Tacciono quando tace il telefono. · Vibrazione · Un tocco leggero sotto ogni numero e tasto. Segue il feedback tattile del telefono. | Sonido y tacto · Sonidos · Breves y suaves, mientras juegas. Callan cuando calla el teléfono. · Vibración · Un toque ligero bajo cada número y tecla. Sigue la respuesta táctil del teléfono. |
| Motion | Motion · As the phone · Less · Full · Less motion turns every movement into a fade. %1$s · Your phone asks for full motion now. · Your phone asks for less motion now. | Movimento · Come il telefono · Meno · Pieno · Con meno movimento ogni animazione diventa una dissolvenza. %1$s · Ora il telefono chiede il movimento pieno. · Ora il telefono chiede meno movimento. | Movimiento · Como el teléfono · Menos · Completo · Con menos movimiento, cada animación se vuelve un fundido. %1$s · Ahora el teléfono pide movimiento completo. · Ahora el teléfono pide menos movimiento. |
| Appearance | Appearance · Theme · As the phone · Light · Dark · Dress · The pages' colours. The numbers' are always the game's. · Paper · Warm paper, amber · Vivid · Daylight white, azure · Typeface · Round and open, the family's own. · Crisp and even, made for screens. · Your phone's · Whatever face your phone uses. | Aspetto · Tema · Come il telefono · Chiaro · Scuro · Veste · I colori delle pagine. Quelli dei numeri sono sempre del gioco. · Carta · Carta calda, ambra · Vivida · Bianco luce, azzurro · Carattere · Tondo e aperto, quello della famiglia. · Nitido e regolare, fatto per gli schermi. · Del telefono · Quello che usa il tuo telefono. | Apariencia · Tema · Como el teléfono · Claro · Oscuro · Vestido · Los colores de las páginas. Los de los números son siempre del juego. · Papel · Papel cálido, ámbar · Vivo · Blanco luz, azul · Tipografía · Redonda y abierta, la de la familia. · Nítida y regular, hecha para pantallas. · La del teléfono · La que usa tu teléfono. |
| Copies | Copies · Your data · Save a copy of your games, or bring one back. | Copie · I tuoi dati · Salva una copia delle tue partite, o riportane una. | Copias · Tus datos · Guarda una copia de tus partidas, o recupera una. |
| About | About · That's The Number sends nothing: your games stay on this phone. · Version · Developer · Copyright · Licence · GPL-3.0 or later: free to use, study, change and share, with no warranty. · Source code · Free software, on GitHub. | Informazioni · That's The Number non invia nulla: le tue partite restano su questo telefono. · Versione · Sviluppo · Copyright · Licenza · GPL-3.0 o successiva: libera di usare, studiare, modificare e condividere, senza garanzia. · Codice sorgente · Software libero, su GitHub. | Información · That's The Number no envía nada: tus partidas se quedan en este teléfono. · Versión · Desarrollo · Copyright · Licencia · GPL-3.0 o posterior: libre de usar, estudiar, modificar y compartir, sin garantía. · Código fuente · Software libre, en GitHub. |
| Credits | Credits · Typefaces · Google Sans and Inter, under the SIL Open Font License. · The notes · Each written from a source, named beside it in the source code. · Licences and sources · Every library and typeface with its version and its licence, as each one asks. | Riconoscimenti · Caratteri · Google Sans e Inter, con la SIL Open Font License. · Le note · Ognuna scritta da una fonte, citata accanto a lei nel codice sorgente. · Licenze e fonti · Ogni libreria e carattere con la sua versione e la sua licenza, come ciascuno chiede. | Reconocimientos · Tipografías · Google Sans e Inter, con la SIL Open Font License. · Las notas · Cada una escrita a partir de una fuente, citada junto a ella en el código fuente. · Licencias y fuentes · Cada biblioteca y tipografía con su versión y su licencia, como pide cada una. |

`Callback Dev`, `© 2026 Fiorenzo Brioni` and the typefaces' names are `translatable="false"`, as the twin's.

### 7.23 How to play (Phase 3; Open 62)

Settings' first card, for whoever comes back after a while and wants the rules again (the twin's first answer to its own question, a short card and no guide). Its title, then a part a game: the game's name (`titleMedium`), two lines, and a small picture drawn with the game's own pieces, at rest and said to TalkBack as an example; then "Play the first game again", a quiet button, which begins the guided game anew or takes up the one under way (§4.17).

- **Target's picture**: the mark's gesture, two tiles, 2 and 3, the × key between them, neutral, an `=` in the quiet ink, and the 6 they make, chosen in amber (§7.2), the one amber of the picture.
- **The Riddle's picture**: three cells of the board, 50 with its arrow down, 25 with its arrow up, 37 the number found (§7.2).
- **Slide's picture** (Phase 4): two tiles of 2 side by side, the ← key, and the 4 they make, Slide's own tiles (§7.2).

**As built** (step 5): the card's title in the `eyebrow` role at its top, then each game's part centred, its name, its rule and its picture; the pictures' pieces 44 dp, the real `GameTile` and `GameKey` (a key drawn with no touch, `onClick = null`), the 6 a number chosen, lifted by its edge; the Riddle's cells drawn in `:feature:settings` with the board's shares (§7.4), since a feature never depends on another. "Play the first game again" opens the guided game over Settings: Back from it is Settings, "Start playing" the start page.

| What | English | Italian | Spanish |
|---|---|---|---|
| The card | How to play · Play the first game again | Come si gioca · Rigioca la prima partita | Cómo se juega · Volver a jugar la primera partida |
| Target | Reach the target from a few numbers. Two of them and an operation make a new one in their place; each number once, and not all are needed. | Raggiungi il bersaglio con pochi numeri. Due di loro e un'operazione ne fanno uno nuovo al loro posto; ogni numero una volta, e non servono tutti. | Llega a la diana con unos pocos números. Dos de ellos y una operación hacen uno nuevo en su lugar; cada número una vez, y no hacen falta todos. |
| Riddle | Find the hidden number. Each attempt missed says higher or lower and brings a clue; all the clues together leave one number only. | Trova il numero nascosto. Ogni tentativo sbagliato dice se è più alto o più basso e porta un indizio; tutti gli indizi insieme lasciano un numero solo. | Encuentra el número escondido. Cada intento fallado dice si es mayor o menor y trae una pista; todas las pistas juntas dejan un solo número. |
| Slide (Phase 4) | Push the tiles: two equal ones that meet become their sum. Each day make a 256, solve three Problems and empty three Quotients boards; the classic has no end. · An example: 2 and 2 make 4. | Spingi le tessere: due uguali che si toccano diventano la loro somma. Ogni giorno fai un 256, risolvi tre Problemi e svuota tre tavole di Quozienti; la classica non ha fine. · Un esempio: 2 e 2 fanno 4. | Empuja las fichas: dos iguales que se tocan se vuelven su suma. Cada día haz un 256, resuelve tres Problemas y vacía tres tableros de Cocientes; la clásica no tiene fin. · Un ejemplo: 2 y 2 hacen 4. |
| The pictures, said | An example: 2 times 3 makes 6. · An example: 50, the number is lower; 25, it is higher; 37, found. | Un esempio: 2 per 3 fa 6. · Un esempio: 50, il numero è più basso; 25, è più alto; 37, trovato. | Un ejemplo: 2 por 3 da 6. · Un ejemplo: 50, el número es menor; 25, es mayor; 37, encontrado. |

### 7.24 Slide's page (Phase 4)

`:feature:slide`, reached from the start page's Slide card (§7.11; Open 67). One column that scrolls, `pageGutter()` on each side, at rest when drawn (§7.11's rule). Top to bottom:

- **The top bar**: back, "Slide".
- **One sentence**, the page's own.
- **Make the 256**, a card: its eyebrow with the day's number, "Make the 256 · #4"; its line; how it stands today ("Waiting", "Under way · 87 moves", "Made in 187 moves", "Missed: blocked at 128"); one ink button, "Play" or "Take it up" (the pavone's button is the start page's alone, §7.13), and once it is over the quiet "Play it again, as practice".
- **Problems**, a card: its line; **today's three as rows**, one a level, each the level's name over its line ("5 moves, 6 allowed"), its standing at its end ("Waiting", "Under way · 3 of 6", "Perfect", "Solved in 6", "Way seen") and a chevron, the whole row the target, 64 dp at least (today's card's rows, §7.11); under a hairline, **free ones**: the three levels as segments, the player's chosen (kept in the settings, §4.10), and "Another one, at Advanced", or with a free one under way its sentence, "Take it up" and "A new one". One free Problem under way at a time, whatever its level; a new one over one with a move asks "Leave this one?" as §4.6's free games do, and the one left is lost.
- **Quotients**, a card, the same: its line, today's three ("Emptied in 4, the fewest", "Emptied in 6 · fewest 4"), free boards.
- **Classic**, a card: its line; "Best score 3 984 · Highest tile 256", or "No game yet."; "Play", or with one under way its score and "Take it up", and "A new game" quiet under it.
- TalkBack: each card's eyebrow a heading; a row one sentence, as a button ("Problem, Advanced: solved in 10.").

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Slide · Tiles that slide and add up: one game a day, puzzles, and the endless one. | Scorri · Tessere che scorrono e si sommano: una partita al giorno, rompicapi e quella senza fine. | Desliza · Fichas que se deslizan y se suman: una partida al día, rompecabezas y la que no acaba. |
| Make the 256 | Make the 256 · #%d · Today's tiles, the same for everyone. Make a 256 in as few moves as you can. | Fai il 256 · #%d · Le tessere di oggi, uguali per tutti. Fai un 256 nel minor numero di mosse. | Haz el 256 · #%d · Las fichas de hoy, las mismas para todos. Haz un 256 en los menos movimientos posibles. |
| Its standing | Waiting · Under way · %d moves · Made in %d moves · Missed: blocked at %s | Ti aspetta · In corso · %d mosse · Fatto in %d mosse · Mancato: bloccato a %s | Te espera · En curso · %d movimientos · Hecho en %d movimientos · Fallado: bloqueado en %s |
| Problems | Problems · A tile to make in a count of moves, one more than the fewest. Today's three are the same for everyone. · %1$d moves, %2$d allowed | Problemi · Una tessera da fare in un numero di mosse, una in più del minimo. I tre di oggi sono uguali per tutti. · %1$d mosse, %2$d concesse | Problemas · Una ficha que hacer en unos movimientos, uno más que el mínimo. Los tres de hoy son los mismos para todos. · %1$d movimientos, %2$d permitidos |
| A Problem's standing | Waiting · Under way · %1$d of %2$d · Perfect · Solved in %d · Way seen | Ti aspetta · In corso · %1$d su %2$d · Perfetto · Risolto in %d · Soluzione vista | Te espera · En curso · %1$d de %2$d · Perfecto · Resuelto en %d · Solución vista |
| Quotients | Quotients · Empty the board: two equal tiles vanish, a divisor leaves the quotient. · %d tiles | Quozienti · Svuota la tavola: due tessere uguali spariscono, un divisore lascia il quoziente. · %d tessere | Cocientes · Vacía el tablero: dos fichas iguales desaparecen, un divisor deja el cociente. · %d fichas |
| A board's standing | Emptied in %d, the fewest · Emptied in %1$d · fewest %2$d | Svuotata in %d, il minimo · Svuotata in %1$d · minimo %2$d | Vaciado en %d, el mínimo · Vaciado en %1$d · mínimo %2$d |
| Free ones | Another one, at %s · One is under way, at %1$s: %2$d moves. · Take it up · A new one | Un altro, livello %s · Uno è in corso, livello %1$s: %2$d mosse. · Riprendilo · Uno nuovo; a Quotients board feminine: Un'altra, livello %s · Una è in corso, livello %1$s: %2$d mosse. · Riprendila · Una nuova | Otro, nivel %s · Hay uno en curso, nivel %1$s: %2$d movimientos. · Retómalo · Uno nuevo |
| Classic | Classic · The endless one: as high as you can go. · Best score %s · Highest tile %s · No game yet. · Play · Take it up · Score %s · A new game | Classica · Quella senza fine: più in alto che puoi. · Record %s · Tessera più alta %s · Ancora nessuna partita. · Gioca · Riprendila · Punti %s · Nuova partita | Clásica · La que no acaba: tan alto como puedas. · Récord %s · Ficha más alta %s · Aún ninguna partida. · Jugar · Retómala · Puntos %s · Nueva partida |

### 7.25 The board (Phase 4)

One page for every mode (`SlideScreen`, drawn from one `SlideUiState`, as Target's from `TargetUiState`; its view model keeps the hand in `SavedStateHandle` and saves each push as it is made). Top to bottom:

- **The top bar**: back, the game's line in the `eyebrow` role: "Slide · Make the 256 · #4", "Slide · Problem · Advanced · #4", "Slide · Problem · Advanced · Free", "Slide · Classic", a practice "… · practice"; on two lines it breaks after a "·".
- **For a day's Problem or board, the day's three levels**, three segments (`ChoiceSegments`), as Target's (§7.3).
- **What counts**: the classic, "Score 1 204 · Highest 128"; Make the 256, "Moves 87 · Highest 64"; a Problem, a panel (Open 79) with "Make" and the goal large at its start, "Moves 2 of 6" over "it can be done in 5" at its end, and under them **the tiles to come**, a row of small tiles, the next one outlined in amber (none once the game is over), the ones played faint, "Coming" said by TalkBack alone; Quotients, "Tiles 6 · Moves 2 · Fewest 4".
- **The board**: a square as wide as the column up to 440 dp (centred on an open foldable), on the keys' ground (`surfaceContainerHighest`) with its cells sunk in it, 9% darker (on a dark page `surfaceContainerHigh`, the cells `surfaceContainerLowest`), 2.6% of its side between them; the tiles §7.2's, standing on their edge, a corner 15% of the side, the numeral sized by the tile (two digits half its side, fewer as they grow), never by the text size. **Where a Problem's next tile would enter** (§4.10), every cell one of the four pushes would bring it to, empty or with a tile on it (Open 78), carries at its top a small amber label, the arrows of those pushes and the tile's value ("←↓ 2"), its ink the amber tile's; an empty one a dashed outline in the page's ink too. The label never covers the numeral under it. Pushed **by a swipe** on it (a drag of 24 dp at least; its longer axis is the push) and **by four keys** under it.
- **The four keys**: arrows on `GameKey`s, 56 dp, in one row under the line (left, up, down, right; Open 79), always drawn: for one hand, for a swipe that is not felt, and for TalkBack, which keeps swipes for itself (§7.8). A hardware keyboard's arrows push.
- **The rule and the line**, one place between the board and the keys (Open 79): the rule, the mode's one sentence, quiet, until there is something to say, then the line in the page's ink; the place keeps the taller one's room, so the keys do not move when it speaks. The line says ("The moves are spent, and no 64. Undo, start again, or see the way.", "No move changes the board. Undo, or start again.", a Quotients board hopeless "This board can no longer be emptied. Undo, or start again." (Open 76), a power past 2048 greeted). **A milestone reached in the middle of a game** (a first 512 in the classic) is said at once in the line's place as the end card says one (§7.5: "Milestone" in the pavone, its sentence), and again on the end card.
- **The actions**, one row of quiet buttons as Target's (§7.3): a Problem and Quotients, Undo, Start again, See the way, one under the other at a large text size, so no word is broken; the classic, A new game, which asks first ("End this game?") over a game with a move; Make the 256 has none.
- **A game that is over** shows its board at rest and the end card (§7.26) in the line's, keys' and actions' place.
- **Its height**: a Problem's page, the tallest, is 777 dp on a 360 dp phone, 24 of them the foot's margin; a lower window scrolls, outside the board, which keeps its swipes.

**Motion** (§7.6's table gains Slide's moments): a push slides every tile to its place, fast (the prototype's 110 ms felt right to the owner) on the game's spring; a join pops the tile made as the two meet; a pair that vanishes fades where it meets; the entering tile grows in after the slide; a push that changes nothing nudges the board 2% toward its wall and back. Under reduced motion the tiles stand in their new places at once, the made and the entering ones fading in. A page replays nothing, and a tile is followed by what it is, never by its cell: each takes its `key` from its identity, kept across pushes, so a tile slides and is not drawn anew. **Haptics**: a push that changes the board, the keyboard's tap; one that changes nothing, a rejection; a goal made, a confirmation. **Sounds**: §6.6's `slide` and `join`, the win and the milestone.

**TalkBack** (§7.8): the board is a grid of sixteen cells, each read "Row 2, column 3: 16" or "empty"; in a Problem a cell where the next tile would enter, a tile on it or not, adds "The next 2 enters here after a push left."; the voice says each push: "Left. 8 and 8 make 16. A 2 enters row 1, column 4." ("Left." alone when nothing joins and nothing enters), in Quotients "6 and 6 vanish.", "12 and 3 make 4."; a push that changes nothing "Nothing moves to the left."; the keys are "Push left", "Push up", "Push right", "Push down". A way is read as words, "left, up, left".

| What | English | Italian | Spanish |
|---|---|---|---|
| The game's line | Slide · Make the 256 · #%d · Slide · Problem · %1$s · #%2$d · Slide · Quotients · %1$s · #%2$d · … · Free · Slide · Classic · … · practice | Scorri · Fai il 256 · #%d · Scorri · Problema · %1$s · #%2$d · Scorri · Quozienti · %1$s · #%2$d · … · Libero · Scorri · Classica · … · esercizio | Desliza · Haz el 256 · #%d · Desliza · Problema · %1$s · #%2$d · Desliza · Cocientes · %1$s · #%2$d · … · Libre · Desliza · Clásica · … · práctica |
| The rules | Push the tiles: two equal ones that meet become their sum. A tile enters after every move; the game ends when no move changes the board. · Make a 256 in as few moves as you can. A tile enters after every move, the same for everyone today. · Make the tile in the moves allowed. Each new tile enters on the side the tiles leave; its arrows show where. · Empty the board. Two equal tiles vanish; a tile that divides the one it meets leaves their quotient. | Spingi le tessere: due uguali che si toccano diventano la loro somma. Dopo ogni mossa entra una tessera; la partita finisce quando nessuna mossa cambia la tavola. · Fai un 256 nel minor numero di mosse. Dopo ogni mossa entra una tessera, uguale per tutti oggi. · Fai la tessera nelle mosse concesse. Ogni tessera nuova entra dal lato che le tessere lasciano; le sue frecce mostrano dove. · Svuota la tavola. Due tessere uguali spariscono; una tessera che divide quella che incontra lascia il quoziente. | Empuja las fichas: dos iguales que se tocan se vuelven su suma. Tras cada movimiento entra una ficha; la partida acaba cuando ningún movimiento cambia el tablero. · Haz un 256 en los menos movimientos posibles. Tras cada movimiento entra una ficha, la misma para todos hoy. · Haz la ficha en los movimientos permitidos. Cada ficha nueva entra por el lado que dejan las fichas; sus flechas muestran dónde. · Vacía el tablero. Dos fichas iguales desaparecen; una ficha que divide a la que encuentra deja su cociente. |
| What counts | Score %s · Highest %s · Moves %d · Make · Moves %1$d of %2$d · it can be done in %d · Coming · Tiles %d · Fewest %d | Punti %s · Più alta %s · Mosse %d · Fai · Mosse %1$d di %2$d · si può in %d · In arrivo · Tessere %d · Minimo %d | Puntos %s · Más alta %s · Movimientos %d · Haz · Movimientos %1$d de %2$d · se puede en %d · Llegan · Fichas %d · Mínimo %d |
| The lines | The moves are spent, and no %s. Undo, start again, or see the way. · No move changes the board. Undo, or start again. · This board can no longer be emptied. Undo, or start again. · %s: past the summit. | Le mosse sono finite, e niente %s. Annulla, ricomincia o guarda la soluzione. · Nessuna mossa cambia la tavola. Annulla, o ricomincia. · Questa tavola non si può più svuotare. Annulla, o ricomincia. · %s: oltre la vetta. | Se acabaron los movimientos, y ningún %s. Deshaz, empieza de nuevo o mira la solución. · Ningún movimiento cambia el tablero. Deshaz, o empieza de nuevo. · Este tablero ya no se puede vaciar. Deshaz, o empieza de nuevo. · %s: más allá de la cima. |
| The actions | Undo · Start again · See the way · A new game | Annulla · Ricomincia · Guarda la soluzione · Nuova partita | Deshacer · Empezar de nuevo · Ver la solución · Nueva partida |
| A new game asked | End this game? · Its score stays: %1$s, its highest tile %2$s. · End it · Keep playing | Chiudere questa partita? · I punti restano: %1$s, tessera più alta %2$s. · Chiudila · Continua a giocare | ¿Terminar esta partida? · Los puntos se quedan: %1$s, ficha más alta %2$s. · Terminarla · Sigue jugando |
| The keys, and the pushes read | Push left · Push up · Push right · Push down · left · up · right · down | Spingi a sinistra · Spingi in su · Spingi a destra · Spingi in giù · a sinistra · in su · a destra · in giù | Empuja a la izquierda · Empuja arriba · Empuja a la derecha · Empuja abajo · a la izquierda · arriba · a la derecha · abajo |
| Read by TalkBack | Row %1$d, column %2$d: %3$s · empty · The next %1$s enters here after a push %2$s. · %1$s and %2$s make %3$s. · %1$s and %2$s vanish. · A %1$s enters row %2$d, column %3$d. · Nothing moves %s. | Riga %1$d, colonna %2$d: %3$s · vuota · Il prossimo %1$s entra qui dopo una spinta %2$s. · %1$s e %2$s fanno %3$s. · %1$s e %2$s spariscono. · Entra un %1$s in riga %2$d, colonna %3$d. · Niente si muove %s. | Fila %1$d, columna %2$d: %3$s · vacía · La próxima %1$s entra aquí tras un empujón %2$s. · %1$s y %2$s hacen %3$s. · %1$s y %2$s desaparecen. · Entra un %1$s en la fila %2$d, columna %3$d. · Nada se mueve %s. |

### 7.26 Slide's end card, and sharing (Phase 4)

§7.5's, for Slide:

- **The line**: a win in the pavone (Open 72: §7.13's second use, the line a number found is greeted with, reaching Slide's wins), "Made in 187 moves." (the 256), "Perfect shot." or "Made in 6 moves; the fewest was 5." (a Problem), "Empty." (Quotients); not won, in the page's ink: "Blocked before the 256, after 214 moves.", "The game is over: no move changes the board." (the classic).
- **The number**: the classic's and the 256's highest tile, large, and its card under the end card (§7.15: "The card of 256"); a Problem's goal; Quotients none.
- **How it went**, under a hairline: the classic, "Score 3 984 · Highest tile 256 · 330 moves"; a Problem and a board won in more than the fewest, or a way seen, **the fewest way**, its pushes as arrows ("← ↑ ← → ↓"), read as words.
- **What comes next**: a day's game over, "Play it again, as practice" and the day's other levels still to play as one button ("Play Advanced"); a free one, "Another one" (in Italian a Quotients board is feminine: "Un'altra", "Rigiocala, per esercizio"); the classic, "A new game". The new game takes the finished one's place on the back stack.
- **Share the result** (Open 74), for a counted game, never a practice nor the classic: the 256, a Problem, a board. **The text** (`ShareText`, §4.16): "That's The Number · Slide #4 · Make the 256 · 187 moves" (missed: "· X · 128"); "That's The Number · Slide #4 · Problem · Advanced · 9/10 ⭐" (⭐ in the fewest), "… · Quotients · Advanced · 7, fewest 6"; a free one "Slide · Problem · Free play · Advanced". **The picture** (§7.19's frame): the board at its end as blank tiles in their colours, no numeral, and the count large; a Quotients board as it stood at its start (Open 81), since one won is always empty. Never the way.

| What | English | Italian | Spanish |
|---|---|---|---|
| Won | Made in one move. / Made in %d moves. · Perfect shot. · Made in %1$d moves; the fewest was %2$d. · Empty. · Emptied in %1$d moves; the fewest was %2$d. | Fatto in una mossa. / Fatto in %d mosse. · Colpo perfetto. · Fatto in %1$d mosse; il minimo era %2$d. · Vuota. · Svuotata in %1$d mosse; il minimo era %2$d. | Hecho en un movimiento. / Hecho en %d movimientos. · Tiro perfecto. · Hecho en %1$d movimientos; el mínimo era %2$d. · Vacío. · Vaciado en %1$d movimientos; el mínimo era %2$d. |
| Not won | Blocked before the 256, after %d moves. · The game is over: no move changes the board. · The way, in %d moves: | Bloccata prima del 256, dopo %d mosse. · La partita è finita: nessuna mossa cambia la tavola. · La soluzione, in %d mosse: | Bloqueado antes del 256, tras %d movimientos. · La partida ha terminado: ningún movimiento cambia el tablero. · La solución, en %d movimientos: |
| How it went | Score · Highest tile · Moves | Punti · Tessera più alta · Mosse | Puntos · Ficha más alta · Movimientos |
| The share | That's The Number · Slide #%1$d · Make the 256 · %2$d moves · X · %1$d/%2$d · %1$d, fewest %2$d · Slide · %1$s · Free play · %2$s | That's The Number · Scorri #%1$d · Fai il 256 · %2$d mosse · X · %1$d/%2$d · %1$d, minimo %2$d · Scorri · %1$s · Gioco libero · %2$s | That's The Number · Desliza #%1$d · Haz el 256 · %2$d movimientos · X · %1$d/%2$d · %1$d, mínimo %2$d · Desliza · %1$s · Juego libre · %2$s |

---

## 8. Notifications and system surfaces

**The home-screen card «Today's numbers»** (Phase 3; the owner, §15, 20 Dec 2026, Open 46; brought to this detail by Phase 3's planning, §15, «Phase 3 planned»): **one card**, in the family's card (written down here whole: this card follows no other app's plan), saying which of today's games are done and which are still to play. `:widget`, on Glance once the owner approves it (Open 58).

- **The family's card**, carried over whole: the launcher's corner (`system_app_widget_background_radius`), the insets (14 dp; 6 dp top and bottom on a row; 8 dp on one cell), the grounds (light, dark, as the phone, one of the family's seven colours, hex for hex, in `:core:designsystem`'s `WidgetPalette.kt`), the finishes (flat, Glow, Glass, Aurora, computed from the ground, never a table, every ink kept at 4.6:1), the opacity and its ink rule (`widgetInk`: the card is its own ground from half opacity, the wallpaper's hint below it), the family's type steps (`WidgetType`), the measuring in the launcher's face with a 6% margin, the guarded load that never leaves Glance's spinner on screen, the receiver's cleanup. **A new card** is solid, flat, on a colour: **azure** (Open 63), the nearest of the seven to the pavone (`tools/measure/card_colour.py`: 6.0 from the pavone's base tone, teal 6.5).
- **What it says** (`TodayCard`, §4.18): the eyebrow, "Today's numbers · #13" (§7.11's words), drawn in capitals; the date in the locale's pattern; **a row a game**, Target then Riddle: its name, its level in a quiet line, its standing's mark as the calendar draws it (§7.12: found, the ink blue square, on a dark card its light tone (`CardPalette.found`); found with help the same square, its words saying the help; under way, the amber circle; missed, sunk; to play, an empty outline), and the standing in words (§7.9: "Waiting", "Under way · 3 steps", "Under way · 2 of 5", "Found", "Found with help", "Missed"); then **the streaks' line**, "In a row: Target 6 · Riddle 2". **No number of the day**: neither a target nor a number found (§4.18). The shapes say it with the colours, and every row says it again in words; TalkBack reads a row as one sentence, "Target, Intermediate: found with help.", and the streaks' line as written.
- **Its forms** (`CardFit`, §4.18): tall, a row, one cell, each part given up where it does not fit, in the order the card can best spare it, never cut. From one cell; placed at four by two.
- **Touches**: a game's row opens that game of today at the player's level (`TodayDoor`, `:core:data`, the one door into a game of today, the shell's `TargetKey` or `RiddleKey` over the start page); the rest of the card, the start page. Before the first run is done (§4.17), the request waits for its end.
- **Pushed, never polled** (§9): redrawn after a move that changes what it shows (`WidgetUpdater`, from the games' and the settings' flows, once the write is committed; a step that leaves the row's standing as it stood redraws nothing), at midnight (one `AlarmManager.set(RTC)`, inexact and non-wakeup, a second past the next local midnight, armed after every render while a card is placed, disarmed with the last card), on the exempt broadcasts (the clock, the zone, the language, the app updated), and when the player's level changes. Whatever asked stays until the card is drawn (`WidgetRefresh`). A card that cannot read the games says so, never Glance's spinner; a card that cannot be drawn says so in the app's words (`WidgetFailure`).
- **Its settings page** (the launcher's long press, and on placing it; optional): the real card, composed by Glance and inflated as a launcher does, at the size it has and at the reference sizes; what it stands on, the colour (the seven discs, four over three on a 360 dp phone, the chosen one's name under them), the opacity; the finish, four tiles of the card's own ground so finished; what it says, two switches, both on for a new card: **the streaks** (their line on a tall card, their column on a row) and **the date** (a tall card's second line), each with its line under it ("Their line under the games, or their column at the end of a one-row card. Shown where the card has room for it." / "La loro riga sotto i giochi, o la loro colonna in fondo alla scheda di una riga. Dove la scheda ha spazio." / "Su línea bajo los juegos, o su columna al final de la tarjeta de una fila. Donde la tarjeta tiene sitio."), each taking its part away where off and never forcing it in where the grant has no room; every choice saved and redrawn as made, by the process and not the page (`SettingsWork`); «Reset this card», outlined in the error colour, over «Done». In the player's appearance. No choice of games: the card says both, at the player's level.
- **The pin request**: Settings' «Home screen» rows (§7.22) add it where the launcher takes the request, say so once it is there, and say how to add it from the launcher's widgets where it does not.
- **The picker's preview**: from Android 15 the real card drawn from a sample day (`WidgetSamples`: Target found with help, the Riddle under way, streaks of 6 and 2), published once a version; below it, a static layout of the default card.

| What | English | Italian | Spanish |
|---|---|---|---|
| The card's name, in the picker | Today's numbers · Which of today's games are done, and your streaks. | I numeri di oggi · Quali partite di oggi hai fatto, e le tue serie. | Los números de hoy · Qué partidas de hoy has hecho, y tus rachas. |
| The streaks' line | In a row: %1$s %2$d · %3$s %4$d | Di fila: %1$s %2$d · %3$s %4$d | Seguidos: %1$s %2$d · %3$s %4$d |
| A row, read | %1$s, %2$s: %3$s. | %1$s, %2$s: %3$s. | %1$s, %2$s: %3$s. |
| What fails | Today's games cannot be read now. Open the app. · The card cannot be drawn. | Le partite di oggi ora non si leggono. Apri l'app. · La scheda non si può disegnare. | Ahora no se pueden leer las partidas de hoy. Abre la app. · La tarjeta no se puede dibujar. |
| Its settings | The card · What it stands on · Light · Dark · As the phone · Colour · Opacity · Finish · Flat · Glow · Glass · Aurora · What it says · The streaks · The date · Reset this card · Done | La scheda · Su che cosa sta · Chiaro · Scuro · Come il telefono · Colore · Opacità · Finitura · Piatta · Luce · Vetro · Aurora · Che cosa dice · Le serie · La data · Ripristina questa scheda · Fatto | La tarjeta · Sobre qué está · Claro · Oscuro · Como el teléfono · Color · Opacidad · Acabado · Plano · Luz · Cristal · Aurora · Qué dice · Las rachas · La fecha · Restablecer esta tarjeta · Hecho |

The settings page's words are this card's own resources, in the three languages. The colours' names are the family's.

**Slide is not on the card** (Phase 4, Open 67): the card says Today's numbers, as its name does.

**No other surface** (§15, «Phase 3 planned»): no second card until the owner asks; no launcher shortcut; **no daily reminder** unless the owner wants one (Open 12): the card says which games are still to play without a notification, a permission or an alarm of its own. Predictive back everywhere (`enableOnBackInvokedCallback`), edge to edge, as now.

## 9. Battery rules (non-negotiable)

No service, no polling, no wakelock, no exact alarm, no periodic worker. A game is idle when it is not touched: no animation runs on a page at rest. The home-screen card (§8) is redrawn when something tells it to, never on a timer: the one alarm it arms, at midnight, is inexact and does not wake the phone. Glance draws it on the WorkManager it brings (its jobs and their wake lock are the library's, held while a card is drawn, as on the twin's and the family's cards); the app's own code starts no service and holds no wake lock. The sounds are loaded while a game page is started and released when it stops (§6.6).

## 10. Permissions and manifest

None of the game's own. `ForbiddenPermissions.kt` is the gate, and the build fails on the merged manifest.

| Permission or element | Kind | Why |
|---|---|---|
| `WAKE_LOCK`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED` | Normal, WorkManager's (Phase 3) | Brought by Glance's WorkManager with the home-screen card (§8), as in the twin's and the family's cards: held by its jobs while a card is drawn; `ACCESS_NETWORK_STATE` lets nothing leave the phone (there is no `INTERNET`). None is in the forbidden list. **Read from the merged manifest by step 6** (20 Dec 2026, the release variant): these four and nothing else of WorkManager's; beside them only `com.callbackdev.thatsthenumber.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, AndroidX Core's own signature permission for receivers registered unexported, which every app on AndroidX Core declares; `checkForbiddenPermissions` passes |
| The card's receiver and its settings activity | Manifest (Phase 3) | `:widget`'s, exported as a launcher needs them |
| `android:allowBackup="true"` + `dataExtractionRules` | Manifest | The database and the settings file only (§5) |
| `android:appCategory="game"` | Manifest | The system's game features |

No notification permission: there is no reminder (§8, Open 12). The per-app language page needs none; the About rows open the browser through an intent, which needs none.

---

## 11. Delivery phases

**Everything in VISION §8 is planned, in eight phases after the foundations, and each phase closes a version** (the owner, §15, 18 Dec 2026, «The versions from 1.0»; the road redrawn on 19 Dec 2026, Open 27 and 35; **the numbers moved under 1.0 on 20 Dec 2026**, «The versions: 0.x until the first release»): Phase 1 is 0.10.0, then 0.20.0, 0.30.0, and so on to 0.80.0, the app whole. The steps of ten leave room: a phase added between two takes a number between them (0.45.0), and a mend after a phase is a patch (0.10.1). **1.0.0 is the first release published on GitHub**, after whichever phase the owner chooses, and the phases after it go on from there (1.1.0, 1.2.0…, settled then); its `CHANGELOG.md` section says what the app is, the 0.x sections staying as the road that led to it. The version is `thatsthenumber.versionName`, bumped in the phase's last PR with its `CHANGELOG.md` section; the version code follows from it (0.20.0 is 2000, 1.0.0 is 10000), so every version installs over the one before. Every version is an ordinary one for `release.yml`, which stays as it is; a tag is pushed only when the owner asks.

Each phase ends with a merged PR, green CI, its acceptance met and something new to play: no version is a phase of plumbing alone. The phases need **a look on a physical device**.

**A phase opens with its planning session** (How it is made), and **a game is played on a prototype before its phase is planned** (Open 32): the owner plays it, the levels come from what the owner felt, the measures beside it. The steps written below for Phases 4 to 8 are what each must hold, not yet what a session builds from.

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

Phases 1 and 2 (the new daily, 0.10.0, and What a game leaves, 0.20.0; built and accepted on the owner's phone) are archived with their steps, their acceptance and their log in `docs/planning/02-2026-12-19-to-20.md`.

### Phase 3 — The daily, whole (0.30.0)

Planned to the detail a session builds from (§15, 20 Dec 2026, «Phase 3 planned»): §4.12's Phase 3 cases, §4.17 (the first run, the guided game, the Riddle's first lines), §4.18 (the card's day and its forms), §5's Phase 3 keys and the `widgets` file, §6.6 (the sounds), §7.7, §7.20 to §7.23 (the first run, the lines, Settings, how to play, each with its words in the three languages), §8 (the card), §9, §10. Phase 3 has no new game, so no prototype comes before it (Open 32 is about games). Open 12 and 58 to 64 were answered by the owner, who took every proposal (§15, 20 Dec 2026, «Open 12 and 58 to 64 closed»): Glance and WorkManager approved, no reminder; nothing waits for an answer. No version of the database: the guided game is a `mode` more (§5). Seven steps, each a session and a PR, in this order; step 3 stops for the owner's look.

- [x] The mark and the app's colour, chosen by the owner on a board (Open 6), ahead of its phase (19 Dec 2026, §7.10)
- [x] **Step 1, the domain and the data** (20 Dec 2026; §15, «Phase 3, step 1: the domain and the data»). `:core:model`'s `GameMode.GUIDED`, `UserSettings`' feel and the phone's two flags, `WidgetLook` (§5); `:core:domain`'s `game/Guided` and `Lessons` (§4.17), `daily/DayRow` (the start page's row moved in, `HomeUiState` reading it), `card/TodayCard` and `CardFit` (§4.18), `FirstRun`; `:core:data`'s `Stored` (`guided`, the new keys), `SettingsRepository` (the feel, the flags, the first run counted done on a phone with games), `GameRepository.guidedGame()`, `observeCounted()` leaving the guided game out, `BackupCodec` and `BackupRepository.fits` with the new settings and the guided game. Tested: every case of §4.12's Phase 3 lines but the pages'; the guided puzzle in the reference's pool (`tools/measure/guided.py`'s nine good first steps pinned); a copy with and without the new keys; `StoredTest` and `SchemaTest` (the hash unchanged).
- [x] **Step 2, the sounds and the feel** (20 Dec 2026; §15, «Phase 3, step 2: the sounds and the feel»). `tools/make_sounds.py` and its eight WAVs (§6.6, `--check` in CI beside the formatting); `GameSounds` in `:core:designsystem`, the two pages playing them at their moments; the switches read by both pages (sound, vibration) and `reducedMotion()` reading the motion setting before the phone's (§7.7). Tests: each moment asks for its sound once (a fake `GameSounds`), none with the switch off, the hand's tests (`TargetHandTest`, `RiddleHandTest`) under "less" and "full".
- [x] **Step 3, the board** (20 Dec 2026; §15, «Phase 3, step 3: the board drawn», «Phase 3, step 3: the board seen»). The first run's three pages, the guided game at its moments (its start, a number chosen, the first step, `FAR`, the win with its card), the Riddle's first lines at both kinds of level, Settings whole with how to play, the start page with its settings door, and the card (its three forms at the reference sizes on the seven colours, light and dark, its settings page), drawn with the real components on a 360 dp phone, light and dark, in English and Italian (the card's forms drawn in Compose from `CardFit`'s measures where Glance is not yet in the build), as a private page of pictures. **The owner looks**, says yes or asks for a change; what changes is recorded in §15 and written into §7 and §8.
- [x] **Step 4, the first run and the guided game** (20 Dec 2026; §15, «Phase 3, step 4: the first run and the guided game»). `:feature:onboarding` (§7.20) and the shell's first-run gate (the run before the start page, once; Back from the guided game to the start page); `:feature:game`'s guided mode (the lines in the rule's place, its top bar, its end card with "Start playing" and the card of 13) and the Riddle's first lines (§7.21). Tests from states at every lesson, the view models through Room and the real engine (the guided game played to its end, taken up after the process is gone, in no counted game), the lines' arrival with the clock stopped, `assertAccessible()`, `walkPage()`, the three languages; the screenshots looked at.
- [x] **Step 5, Settings** (20 Dec 2026; §15, «Phase 3, step 5: Settings»). `:feature:settings`' page (§7.22) and how to play (§7.23), the licences page, the start page's settings door and the shell's `SettingsKey`; "Play the first game again". Tests: every setting written and read back, the motion line under the phone's two answers, the links' intents, the page in its states, the three languages, twice the text size, an open foldable.
- [x] **Step 6, the card** (20 Dec 2026; §15, «Phase 3, step 6: the card»). `:widget` on Glance (§8): the card and its forms, `TodayDoor`, `WidgetUpdater`, the midnight alarm, `WidgetRefresh`, `WidgetFailure`, its settings page and `SettingsWork`, the `widgets` file, the pin request in Settings, the picker's preview; `:app:checkForbiddenPermissions` with WorkManager in, and §10 written from the merged manifest. Tests: `CardFitTest` and `WidgetFitTest` (§4.18), the card's gallery at its forms and grounds with its screenshots, a move that changes a row asking for a redraw and one that does not asking for none, the alarm armed with a card and disarmed with the last, the settings page in its states.
- [x] **Step 7, TalkBack and version 0.30.0** (20 Dec 2026; §15, «Phase 3, step 7: TalkBack, and version 0.30.0»). A whole game of each kind walked by its spoken sentences in a test (every move's live region, the end card, the card's rows read), what it finds mended; `thatsthenumber.versionName` to 0.30.0; `CHANGELOG.md`'s 0.30.0 section; the README's features, roadmap and pictures (the first run, Settings, the card).

**Acceptance:**
- [x] Somebody who has never seen the app, on a clean install, goes through the first run and wins the guided Target without reading a rule; then plays a first Riddle and hears its lines once.
- [x] An update over 0.20.0 with games on the phone shows no first run; a copy saved and brought back keeps the feel and leaves the first run and the cards' looks as the phone had them.
- [x] The sounds at the phone's volume, silent in silent mode, each switch turning its own off; "less" and "full" against the phone's own setting; the per-app language page opened and back.
- [x] At twice the text size and on an open foldable nothing is cut, on the first run, the guided game, Settings, how to play and the card's settings page; every form of the card at the reference sizes in the three languages.
- [x] On a phone: the card placed from the picker and from Settings, at its sizes, beside the twin's, the two reading as one family's; a game found redraws it at once; midnight turns it to the new day with the screen off (`dumpsys alarm`); a row opens its game; TalkBack reads its rows. TalkBack through a whole game of each kind. The owner's, on CI's APK of 0.30.0.

### Phase 4 — Slide (0.40.0)

Planned to the detail a session builds from (§15, 21 Dec 2026, «Phase 4 planned»): §4.10 (the pushes and their two rules, the tiles entering, the four modes, the levels, the records, the milestones), §4.8's six milestones, §4.12's Slide cases, §5's version 3 (`slide_games`, `Migration2To3`, the two levels, the backup file's `slide`), §6.1's seeds, §6.5's six files, §6.6's two sounds, §7.2's tiles, §7.11's card, §7.17's statistics, §7.22 and §7.23's rows, §7.24 to §7.26 (Slide's page, the board, the end card and sharing, each with its words in the three languages). Open 67 to 74 were answered by the owner, who took every proposal (§15, 21 Dec 2026, «Open 67 to 74 closed»): nothing waits for an answer. No new dependency: a swipe is Compose's own gesture. Seven steps, each a session and a PR, in this order; step 3 stops for the owner's look.

- [x] A prototype played by the owner (Open 32), Problems' entry rule settled on it (Open 9; §15, 21 Dec 2026, «Slide's prototype played: Open 9 closed»)
- [x] Signs and Quotients as prototypes, shown to the owner, built only on the owner's word: Quotients kept, Signs left out (§15, 21 Dec 2026)
- [x] **Step 1, the engine and its files** (21 Dec 2026; §15, «Phase 4, step 1: the engine and its files»). `:core:model`'s `SlideBoard`, `Push`, `JoinRule`, `SlideMode`, `SlideStatus`, `SlideProblem`, `QuotientsBoard`, the states; `Milestone`'s six. `:core:domain`'s `slide/`: `Slides.push` under both rules, `Entry` (drawn, opposite, none), the four modes' games (`start`, `push`, `undo`, `startAgain`, `seeTheWay`, `resume` from a seed or a puzzle and the pushes), `SlideOrders` (§6.1), `Problems` and `Quotients` reading their files, `SlideRecords`, the milestones' six in `Milestones`. `tools/make_slide.py` and its six files, run once (§6.5); `tools/reference/slide.py`. Tested: every case of §4.12's Slide lines; `SlideFilesTest`; the seven dates' first tiles and the orders against the reference.
- [x] **Step 2, the data** (21 Dec 2026; §15, «Phase 4, step 2: the data»). The engine's `Slide.hopeless` (Open 76) with its tests. Version 3: `slide_games` with its `left` (Open 75), `Migration2To3` and its test, `SchemaTest`'s hash; `Stored`'s Slide names (`StoredTest`); `SlideRepository` (§5); the settings' two levels; the backup file's `slide` and the two levels, with their check (§4.15, §5) and six damaged copies. Tested through Room and the real engine: a day's games begun once, a free one's `n`, a push saved and taken up after the process is gone, an undo, a milestone answered at its push.
- [x] **Step 3, the board** (21 Dec 2026; §15, «Phase 4, step 3: the board drawn», «Phase 4, step 3: the board seen»). Slide's page with its three cards and the classic's; the board at its moments in each mode (a push, a join, a tile entering, where a Problem's next tile enters, a push that changes nothing, the moves spent, a milestone in mid-game, each end card with its card of the tile and its share); the tiles' tones from 2 to 2048 and Quotients', light and dark; the start page's Slide card; the progress page's Slide; Settings' two rows and how to play's picture; drawn with the real components on a 360 dp phone, light and dark, in English and Italian, as a private page of pictures. **The owner looks**, says yes or asks for a change; what changes is recorded in §15 and written into §7.
- [ ] **Step 4, the board page.** `:feature:slide`'s `SlideUiState`, `SlideViewModel` and `SlideScreen` for the four modes (§7.25): the swipe and the four keys, the hardware keyboard, the tiles' motion keyed by identity, the line, the actions and the classic's question, the sounds (`slide`, `join`, by `tools/make_sounds.py`, §6.6) and the touch, the voice. Tests from states at every moment, the view model through Room and the real engine, `SlideHandTest` with the clock stopped (a tile sliding, joining, entering, the nudge; at rest under reduced motion), `assertAccessible()`, `walkPage()`, the three languages.
- [ ] **Step 5, Slide's page and its end.** The page (§7.24) with its cards and the free ones' question; the end card (§7.26) with the card of the tile, what comes next and "Share the result" (`ShareText`'s and `ResultPicture`'s Slide); the start page's card (§7.11); the shell's `SlideKey` and `SlideGameKey`. Tested from states, through the view models, in the three languages, at twice the text size, on an open foldable.
- [ ] **Step 6, progress and settings.** The progress page's Slide (§7.17) and its six milestones; Settings' two rows and how to play's Slide (§7.22, §7.23); Your data's question before a restore, which counts the games under way (§7.18, Open 77). Tested as Phase 2's and 3's pages are.
- [ ] **Step 7, TalkBack, and version 0.40.0.** A game of each mode walked by what TalkBack hears (`SlideTalkBackTest`: the keys pushing, every push's sentence, a cell where a tile will enter, the end card read through), what it finds mended; `thatsthenumber.versionName` to 0.40.0; `CHANGELOG.md`'s 0.40.0; the README's features, roadmap and pictures.

**Acceptance:**
- [ ] On a phone: Make the 256 played to its end and its practice; today's three Problems, an undo and a way seen; today's three Quotients boards; a classic of a few hundred moves, smooth, with its first 256 greeted at once and kept as a milestone; the same day's 256 played with the same moves on a second phone (or after a reinstall) gives the same board.
- [ ] An update over 0.30.0 keeps every game and milestone; a copy saved and brought back keeps Slide's games, which play on.
- [ ] At twice the text size and on an open foldable nothing is cut on Slide's page, the board and its end; the board's numerals stay sized by their tiles.
- [ ] TalkBack through a game of each mode, with the four keys. The owner's, on CI's APK of 0.40.0.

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
- **What is made by a script is made again** (Phase 3): `tools/make_sounds.py --check` fails if the sounds in the build are not its output; the card's forms are pinned at the family's reference grants (`CardFitTest`) and laid out wider than measured (`WidgetFitTest`), and its gallery writes its screenshots as a page's tests do.
- **What TalkBack hears, walked** (Phase 3, step 7): a whole game of each kind, the guided game and a free game left are played through their view models on Room and the real engine, touched as a TalkBack player touches (a double tap on what is read), and after every move the test writes down what the phone would speak (`TalkBack` in `:feature:game`'s tests: the page looked at every 100 ms as Compose looks, a change of a live region's words heard, a live region that appears with words counted against the page); the end card is read through as a swipe reads it; the card's rows are read in its three forms through a day (`CardTalkBackTest`). A sentence is pinned in the three languages.
- **A page's motion, with the clock stopped**: the test tells the page of every state it writes and counts each moment from the frame that draws it; a view model's test has the database answer on the thread that asks. A test that is red once and green once on the same files is a fault to find, not a run to repeat (§15, 19 Dec 2026, in the archive).
- **What is frozen is played again whole** (Phase 4): every line of Slide's six files is played along its way and searched for a shorter one, every time the tests run (`SlideFilesTest`).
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
| Problems that are not puzzles | The entry rule was settled on a prototype (Open 9); every problem shipped is searched again by a test, its fewest checked and its way played |
| A frozen file too long to make again | The advanced Problems take hours: made once by hand, from fixed seeds, the same lines every run, and checked by a test, never by the build (§6.5) |
| A name or a look too near another's | Own names and own look throughout; the registers checked by hand before the release (Open 4, done 19 Dec 2026) |
| A new session builds on what it guesses | A phase is planned before it is built, in the repository; `tools/reference/` gives the engine's tests values that do not come from the engine |

---

## 15. Decisions log and open questions

### Open

What is still to decide, in one place, each with a proposal. A new question is written here and asked before it is built. The questions the first period closed are in `docs/planning/01-2026-12-18-to-19.md` (Open 1 to 7, 11, 14 to 23), the second's in `docs/planning/02-2026-12-19-to-20.md` (Open 8, 12, 13, 24 to 64).

- [x] **9. Slide's Problems and Game of the day**: where a tile enters in a problem; the day's game's length; whether the classic has an undo. Proposals after the prototype; no undo. **Closed by the owner on the prototype** (§15, 21 Dec 2026, «Slide's prototype played: Open 9 closed»): the side opposite the push, where it enters always shown, one move allowed over the minimum; «Make the 256»; no undo.
- [ ] **10. The Lattice's second sign and the boxes** (§4.11).
- [x] **65. The first run's last page** (§7.20; found by step 3's board). Drawn as §7.20 says, «Your first game» is a title and one line in the middle of a whole screen, the emptiest page of the run. **Proposal**: the guided game shown on it at rest, the target 13 over the four tiles 2, 3, 7, 8, drawn with the game's pieces as the welcome draws the mark, so the page shows what its button opens. The alternative: words only, as drawn (the twin's last page is words only). **Closed by the owner** (§15, 20 Dec 2026, «Phase 3, step 3: the board seen»): the proposal taken.
- [x] **66. «As the phone» in three segments** (§7.22; found by the board). In Settings' Theme and Motion, three `ChoiceSegments` on a 360 dp phone, «As the phone» and «Come il telefono» stand on two lines, in both languages, as on the twin's settings, which use the same words. **Proposal**: keep them so, as the twin's: the name stays whole and reads. The alternative: one word, «Phone» / «Telefono» / «Teléfono», on one line. **Closed by the owner** (§15, 20 Dec 2026, «Phase 3, step 3: the board seen»): the proposal taken.

- [x] **67. Slide's place in the app** (§4.10, §7.11, §7.24). **Proposal**: a game of its own, on its own page, reached from a card at the start page's foot, below the daily's; not in Today's numbers, the calendar, the streaks, the Notebook or the home-screen card, which stay Target's and the Riddle's. The alternative: Make the 256 as a third row of Today's numbers, in the calendar and on the card, with its own streak. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **68. Slide's day** (§4.10). **Proposal**: each day Make the 256, three Problems and three Quotients boards (one at each level, as VISION's «three a day, by difficulty»), the same for everyone, **today's only** (no archive: a day missed is not caught up), each playable again as practice once over; and free Problems and boards without end, one under way at a time. The alternatives: Quotients free only; an archive for Slide as the daily's calendar. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **69. A streak for Slide** (§4.8, §7.17). **Proposal**: none in Phase 4; "the streak" stays Today's numbers', and Slide's records say its days (made, missed, the fewest moves). The alternative: a streak of Make the 256, beside the two. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **70. Slide's milestones** (§4.8). **Proposal**: six, the first 256, 512, 1024 and 2048 made (the classic or Make the 256, never a practice nor a Problem), Perfect shot (an advanced Problem in its fewest) and Clean sweep (an advanced Quotients board in its fewest); a power past 2048 greeted on the line, not kept. The alternatives: the powers alone; the powers to 4096. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **71. Slide's statistics** (§4.10, §7.17). **Proposal**: on the progress page, Slide a third game beside Target and the Riddle, its four modes as segments and its records in the same frame. The alternative: a card of records on Slide's own page, the progress page keeping the two games. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **72. Slide's colours** (§7.2, §7.26). **Proposal**: the tiles in the ink blue's tones from 2 to 128, three deeper blues for 256 to 1024, the amber for 2048 and beyond; **the pavone on no tile**, and a win's line in the pavone as "That's the number." is (§7.13's second use reaching Slide's wins). The alternative: the prototype's, the pavone on 256 to 1024, which spends the accent on pieces (§7.13 asks the owner's word for it). **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **73. Slide's sounds** (§6.6). **Proposal**: two more, `slide` (a soft brush under every push that moves the tiles) and `join` (a marimba note rising with the tile made), the win and the milestone as the other games'; on and off with the same switch. The alternative: a push silent, only the join heard (a classic has hundreds of pushes). **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **74. Sharing Slide** (§7.26). **Proposal**: Make the 256, a Problem and a Quotients board, counted ones, as text and as a picture of the end board's tiles without numerals, never the way; the classic not shared. The alternative: the classic's score shared too. **Closed by the owner** (§15, 21 Dec 2026, «Open 67 to 74 closed»): the proposal taken.
- [x] **75. A free Slide game left, and a way seen** (§4.10, §5, §7.17, §7.24; found by step 1). A free Problem or board left for a new one is lost, and so is one whose way was seen; their pushes cannot tell the two apart, and `slide_games` (§5) has no column that does, so the records' "Way seen" (§7.17) and a row's "Way seen" (§7.24) would count the ones left as ways seen. **Proposal**: `slide_games` takes a `left` column (0 or 1), as `games` has (§5), written by `leave`; the records count the ones left apart (`PuzzleRecords.left`, built by step 1), and the progress page shows them in no row of their own, as Target's free games left stand in its "Not found". The alternative: no column, and "Way seen" read as "Not solved", the ones left among them. **Closed by the owner** (§15, 21 Dec 2026, «Open 75 and 76 closed»): the proposal taken.
- [x] **76. A Quotients board that can no longer be emptied** (§4.10, §7.25; found by step 1). The plan says a board "that no push changes before it is empty says so and stays under way", with the line "No move changes the board. Undo, or start again." But in Quotients nothing enters, so a board with an empty cell always has a push that moves a tile: the line can never be said, and a board left with a lone tile, or with tiles that can never meet, is pushed on and on in silence. **Proposal**: the engine says a board is **hopeless** when its tiles' values can no longer be emptied whatever their places (two equal ones vanish, a divisor and its multiple make the quotient: a search over the values alone, a few at most ten, so instant), and the line becomes "This board can no longer be emptied. Undo, or start again." in its place («Questa tavola non si può più svuotare. Annulla, o ricomincia.», «Este tablero ya no se puede vaciar. Deshaz, o empieza de nuevo.»), said once at the push that makes it so. Values that could still empty but whose places never let them meet are not caught: the line never says what is not sure. The alternative: nothing said, the undo and the way always there. **Closed by the owner** (§15, 21 Dec 2026, «Open 75 and 76 closed»): the proposal taken.
- [x] **77. "This phone holds nothing yet: nothing is lost."** (§7.18; found by Phase 4's step 2). Before a copy is brought back, the question says so when no counted game, number or milestone is held; a game under way is none of these, and a restore takes it away. So a phone whose only games are under way is told that nothing is lost while one is: so it has been since Phase 2, and a classic of hundreds of pushes makes it matter. **Proposal**: the sentence is said only when the phone holds no game at all, under way or over; with only games under way, it says "It will take the place of the game under way on this phone." («Prenderà il posto della partita in corso su questo telefono.», «Ocupará el lugar de la partida en curso en este teléfono.», with their plurals). The alternative: as it is. **Closed by the owner** (§15, 21 Dec 2026, «Open 77 closed»): the proposal taken.
- [x] **78. Where a Problem's next tile enters, when a tile stands there** (§4.10, §7.25; found by step 3's board). §4.10 has the place always shown; §7.25 marks it only on an empty cell. But a push empties the very edge it leaves, so the cell usually holds a tile still: along the fewest way of all 3000 Problems (`tools/measure/slide_entries.py`) it does for 80%, 84% and 85% of the pushes, by level, and at 52% of the moments no mark is seen at all, while the rule says "its arrows show where". **Proposal**: a small amber label, the amber that outlines the next tile in the row to come, with the pushes' arrows and the tile's value, at the top of the cell whether it is empty or holds a tile; the dashed outline stays on the empty ones. The alternative: as planned, on empty cells alone. **Closed by the owner** (§15, 21 Dec 2026, «Phase 4, step 3: the board seen»): the proposal taken.
- [x] **79. The board's page on a phone** (§7.25; found by the board). Drawn as planned, a Problem's page is 969 dp high on a 360 dp phone: with 760 dp for the page, one key of the four is seen and the actions are off it. **Proposal**, in every mode: the four keys in one row (left, up, down, right); the goal beside its count ("Make 64", "Moves 4 of 10", "it can be done in 9") with the tiles to come in the same panel, without their label; the rule under the board, in the line's place, until the line has something to say. It is 777 dp, 24 of them the foot's margin; a lower window scrolls, the board still pushed by a swipe. The alternative: as planned, scrolled to the keys. **Closed by the owner** (§15, 21 Dec 2026, «Phase 4, step 3: the board seen»): the proposal taken.
- [x] **80. Slide's four modes on the progress page** (§7.17; found by the board). Four segments in a row have some 72 dp each: "Make the 256" stands on two lines and "Quotients" shrinks. **Proposal**: one block of two rows of two, each name whole and of one size, 36 dp more. The alternative: four in a row, as planned. **Closed by the owner** (§15, 21 Dec 2026, «Phase 4, step 3: the board seen»): the proposal taken.
- [x] **81. A Quotients board's shared picture** (§7.26; found by the board). The picture is the board at its end, and a Quotients board won is always empty: every picture is the same. **Proposal**: a Quotients board is shared as it stood at its start, its tiles blank; a tone says only how many prime factors a tile has. The alternative: the empty board, as planned. **Closed by the owner** (§15, 21 Dec 2026, «Phase 4, step 3: the board seen»): the proposal taken.

### Log since 20 Dec 2026, Phase 3's step 3

The log until «Open 24 to 31 closed, and the later games kept» (18 and 19 Dec 2026), with the first plan's §4 to §7 and its Phases 0 to 2, is in `docs/planning/01-2026-12-18-to-19.md`; the log from «The new daily planned» to «Phase 3, step 3: the board drawn» (19 and 20 Dec 2026), with Phases 1 and 2, in `docs/planning/02-2026-12-19-to-20.md`; both frozen, `docs/planning/README.md` indexes their headings.

### 20 Dec 2026 — Phase 3, step 3: the board seen (owner: "La tavola va bene e accetto le tue proposte per 65 e 66")

- **Answered**: the board approved as drawn, with what it drew where the plan said nothing; Open 65 and 66's proposals taken: the first run's last page shows the guided game at rest, 13 over 2, 3, 7, 8 (65); «As the phone» kept on two lines in its segment, as the twin's (66).
- **Written**: §7.20 (the run's tiles at the page's top, the last page's picture), §7.21 (the lesson's box and ink; `DONE` in the rule's place at the guided win), §7.22 (the door in the upper corner, the language's row titled with the language, «As the phone»), §7.23 (Target's picture), §8 (the colours four over three, the switches' lines in the three languages); Open 65 and 66 closed, step 3 ticked.
- **The log archived** (How it is made: it had passed ~80 KB): this period, 19 and 20 December 2026, with Phases 1 and 2 (built and accepted) and the questions it closed, moved to `docs/planning/02-2026-12-19-to-20.md` without changing a line, and the index written again by `tools/planning_index.py`.
- **Next**: step 4, the first run and the guided game.

### 20 Dec 2026 — Phase 3, step 4: the first run and the guided game (owner: "Parti con il passo 4 della fase 3")

- **Built**. `:feature:onboarding` (§7.20): `OnboardingScreen` with its three pages (the welcome with the mark drawn in the game's tiles, 6 turned by 10° over 2 and 3, the name, the subtitle and the three promises; the level, three `ChoiceRow`s, Intermediate chosen; the first game, 13 over 2, 3, 7, 8 at rest), the row of three tiles (passed in the ink blue with its rim on a dark page, the page's own amber, those to come an outline), the wide ink button in one place on every page, the quiet "I know how to play" on the last, the system's back a page back, "Step 2 of 3" on each heading; `OnboardingRun` keeps the page and the level through the process gone; `OnboardingViewModel` writes the level as both games' on "Continue", begins or takes up the guided game, and marks the run done. The shell: `MainActivity` asks `FirstRunRepository.due()` before drawing, `ThatsTheNumberRoot(firstRunDue)` opens on `OnboardingKey`, and the run's end puts the start page first with the guided game over it, so Back from it is the start page; "Start playing" goes back to the start page. `:feature:game`: `Coach.kt`'s `RuleOrLesson`, the lesson in the rule's place on the keys' neutral ground (16 dp corners, the page's full ink), arriving on the game's spring a quarter of its height from below, a fade under reduced motion and its height then at once, told through a polite live region on a node that stays; `TargetUiState.lessons` (`Lessons.target`, with `refused` the view model's, true from a step refused until the next touch), `guided`, never `shareable`; `WhatNext.startPlaying` and its ink button; the top bar's "Target · First game"; `RiddleUiState.teaching` and `lessons` (`Lessons.riddle`, crossing out never on the keypad); `RiddleViewModel` asks `FirstRunRepository.riddleLinesDue()` as the page opens, draws nothing until it knows, and ends the lines when the game ends, by an attempt or left. `:core:data`: `GameDao.hasEnded`, `GameRepository.hasEnded(kind)`, `FirstRunRepository.riddleLinesDue()` and `riddleLinesDone()`. The words of §7.20 and §7.21 in the three languages.
- **Tested**: `GuidedUiStateTest` (every moment's lesson, a refusal's until the next touch, the win's two, none given up or in another game, the end with "Start playing" alone); `GuidedScreenTest` (the top bar, every lesson drawn and told, the rule not said beside it, the win with no share, practice or other level, the card of 13; Italian, Spanish, dark, twice the text size, an open foldable); `GuidedViewModelTest` (through Room and the engine: the lessons following the hand, taken up after the process is gone on its moment's lesson, played to its win and found in no counted game, no record, milestone, day or free game); `GuidedHandTest` (with the clock stopped: a lesson rising into its place and told at once, at rest at once under reduced motion, at rest on a page opened anew); `FirstRiddleUiStateTest`, `FirstRiddleScreenTest` and `RiddleViewModelTest`'s four new cases (the first Riddle's lines at Base and Advanced, `DIRECTION` never on the keypad and `RANGE` never on the board, ended by a win, by a win at the first attempt and by a free game left, kept by one giving way untried, taken up on its moment); `OnboardingScreenTest` (the three pages, the button in one place, the run with the system's back, the process gone on the second page, the three languages, twice the text size, an open foldable) and `OnboardingViewModelTest` (the level as both games', the guided game begun and the run done once, "I know how to play" with no game); `GuidedGameTest`'s two cases for the lines' gate. The screenshots looked at.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A phone with a Riddle over is past the first Riddle's lines** (§4.17 written so), as a phone with a game is past the first run: without it the owner's phone, which has played Riddles since 0.10.0, would hear them after the update. Every Riddle opened before the first one ends says them (a daily at two levels, say), each at its moment.
  - **`REFUSED` goes with the next touch of any kind**, even one that plays nothing (a number let go), while the line keeps the refusal it explains; "Choose a number first." is not a refusal of a step and says no lesson.
  - **A guided game given up** shows the rule again, its target and a way, and "Start playing" all the same.
  - **The first game's picture and the mark are pictures TalkBack passes**: the page's words and its button say what they show, and the plan gave them no sentence of their own.
  - **"Start playing" goes back to the start page** from wherever the guided game was opened, so from Settings' "Play the first game again" too (step 5).
- **Not yet**: Settings and its "Play the first game again" (step 5), the card (step 6), TalkBack's walk and 0.30.0 (step 7). `CHANGELOG.md`'s Unreleased says the first run, the guided game and the Riddle's first lines.
- Nothing is asked of the owner. Next: step 5, Settings.

### 20 Dec 2026 — Phase 3, step 5: Settings (owner: "Parti con il passo 5 della fase 3")

- **Built**. `:feature:settings`: `SettingsScreen` (§7.22, the twin's order: how to play, the games' levels as `ChoiceSegments`, the language of the app, sound and touch with the motion's three answers and its line saying what the phone asks for now, the appearance with the theme, the dress and the typeface each drawn in its own face, Copies, About, Credits; the sections arriving one after another, at rest under reduced motion), `HowToPlay` (§7.23, Target's 2 × 3 = 6 and the Riddle's 50 ↓, 25 ↑, 37, each said to TalkBack as an example, and "Play the first game again"), `SettingsParts` (the twin's section, rows and top bar), `SettingsViewModel` (every choice written to the settings file; the guided game taken up or begun anew), `SettingsRoute` (the app's version; `SettingsIntents`, the system's per-app language page and the browser, nothing asked), `LicencesScreen`. `:feature:home`: the settings door, `GameIcons.Settings`, in the page's upper corner above the name. `:app`: `SettingsKey` and `LicencesKey`, Your data's second door, the guided game over Settings. `:core:designsystem`: `GameIcons.Settings` and `External`, `GameKey` with no touch for a picture, `ChoiceRow`'s `fontFamily`. The words in the three languages; the README's picture of the start page copied again, with its door.
- **Tested**: `SettingsScreenTest` (how to play first, its pictures said and touched by nothing, the guided game asked for; each game's level, the switches, the motion's line under the phone's two answers, the theme, the dress and the typeface, each said and asked for; the language's row and its page; Your data, the version, the licence, the source code and the licences; the intents, the system's language page for this package and the browser's two pages; the page whole, in another state and dark, in Italian, in Spanish, at twice the text size in Italian on a 360 dp phone, on a 320 dp phone, on an open foldable; the licences page with the catalog's versions, and at twice the text size in Spanish), `SettingsViewModelTest` (on a real settings file and database: every answer of every setting written and read back by the page and the file, each leaving the others; the guided game begun, taken up while under way, begun anew once over), `HomeScreenTest`'s door (above the name, in the upper corner, opening Settings). The screenshots looked at.
- **Decided where the plan said nothing**, each for the owner to see: the language row's title is the language the pages speak, written by each language folder in itself (a phone set to French reads «English»); the games' line at the foot of their group; the licences page's sections and words (§7.22, as built), the libraries' versions read from the catalog through `BuildConfig`; How to play's layout (§7.23, as built); the start page's top margin made smaller, so the name moves down only by part of the door's height.
- **Found**: `coreKtx` is in the catalog and used by no module (AndroidX Core comes with Activity and Compose), so the licences page does not name it. Nothing changed for it: the catalog's cleanup is for the owner to say.
- **Not yet**: the home-screen card and its Settings rows (step 6), TalkBack's walk and 0.30.0 (step 7). `CHANGELOG.md`'s Unreleased says Settings and how to play.
- Nothing is asked of the owner. Next: step 6, the card.

### 20 Dec 2026 — Phase 3, step 6: the card (owner: "Parti con il passo 6 della fase 3")

- **Built**. `:widget`, the twin's card made for the two games (§8), on Glance 1.2.0 and WorkManager 2.10.5 (in the catalog, approved with Open 58): `TodayCardWidget` and `TodayCardReceiver`, the three forms drawn from `CardFit`'s plan (`TodayCardContent`: tall, a row, one cell), each row's mark painted as the calendar's (`MarkPainter`: found the ink blue square, its rim's light tone on a dark ground; missed sunk; under way the amber circle; to play an outline), its words (`CardTexts`: the eyebrow drawn in capitals, the date, the name or its initial over the level, the standing as §7.9 says it, the streaks' line, its short form and a row's column; TalkBack's sentence a row, "Target, Intermediate: found with help."), the family's card carried over whole (`WidgetCard`: the launcher's corner, the insets, the grounds and `widgetInk`, `GroundPainter`'s finishes, the type steps measured in the launcher's face with its margin, `guardedLoad`, `WidgetFailure` and its layout); `WidgetModelLoader` (the day by `TodayCards`, from `GameRepository.dailies` and `counted`), `WidgetUpdater` (a redraw when what the card draws changes: today's rows and streaks at the player's level, and the dress), `HomeCards`, `WidgetRefresh`, `MidnightAlarm` with its two receivers, `WidgetLookStore` (the `widgets` file), `SettingsWork`, `PinnedCards` (`HomeScreenCards`), `WidgetPreviews` and the static `widget_today_preview` below Android 15; the settings page (`WidgetConfigActivity`, `WidgetConfigScreen`, `CardPreview` with the real card inflated as a launcher does). `:core:designsystem`: `WidgetPalette.kt` (the seven colours, `widgetDress`) and `WidgetFinish.kt`, the twin's. `:core:data`: `TodayDoor` and `HomeScreenCards`. `:app`: the Application starts the updater and publishes the picker's preview once a version; `MainActivity` reads `TodayDoor` at a cold start and on a new intent, and the shell opens the game of today at the player's level over the start page (`ShellViewModel.openToday`), waiting for the first run's end. `:feature:settings`: «Home screen» after the games (add the card, on the home screen, by hand), read again when the page comes back; Glance and WorkManager on the licences page. The words of §8 and §7.22 in the three languages.
- **Tested**: `WidgetFitTest` (four days, from the sample's to the longest words, at the eleven reference grants, in the three languages, at the default size, 1.3, 1.5 and twice it: nothing cut, every line 5% wider than measured); `WidgetGalleryTest` (every size, every standing, every ground solid and see-through on a dark and a light wallpaper, the paper dress, every finish, the switches off, the card that cannot read the games, Italian, Spanish, twice the text size); `CardTextsTest` (the words and TalkBack's in the three languages, every standing, no figure on the card but the day's number, the date, the streaks and the attempts); `WidgetUpdaterTest` (on a real database and settings file: a game of today begun with no move asks for no redraw, its attempts ask for one each, a free game's and another level's ask for none; the level and the dress ask for one, the sounds for none); `MidnightAlarmTest` (none without a card, one inexact non-wakeup alarm a second past the next local midnight with one, none once disarmed); `WidgetConfigScreenTest` (a ground, a colour, a finish, the switches, reset and done; the seven colours on one row at 384 dp and four over three at 360; dark, Italian, Spanish on a narrow phone, twice the text size, an open foldable); `WidgetLookStoreTest`, `WidgetProviderTest`, `WidgetInkTest`, `GroundPainterTest`, `GuardedLoadTest`, `SettingsWorkTest`, the twin's; `WidgetFinishTest` and `ContrastTest`'s card inks (white and the quiet ink on the seven, the found mark and the amber 3:1); `TodayDoorTest`; `SettingsScreenTest` and `SettingsViewModelTest`'s card states; `BackupRulesTest` (the `widgets` file never named). The screenshots looked at.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A missed game's mark** is the ink at 16%, sunk to 0.86 of its square (the calendar's sinks to 0.96 on a page): on a card's ground the shape says it too, not only the faintness.
  - **The names are set in Medium**, both alike: the twin's card sets the game language's name bold, and here no game is the player's more than the other.
  - **The initials are a string a language**: T and R, B and I, D and A.
  - **A row's streaks column** says "6 · 2" over "In a row" ("Di fila", "Seguidos"); TalkBack hears the whole line.
  - **A date before the first daily** (a clock set back) draws the card that cannot read the games; the settings page shows the sample day whenever the games cannot be read.
  - **A row touched** opens its game over the start page whatever page was open, as the twin's daily request does, and waits for the first run's end; no game is begun before it.
  - **The updater reads the date through `DayTicker`**: one wait until midnight while the process lives, no alarm, so a process alive at midnight redraws the card with the new day as the alarm does.
- **Not yet**: the card on a phone (§11's acceptance: placed from the picker and from Settings, beside the twin's, midnight with the screen off, a row opening its game, TalkBack); TalkBack's walk and 0.30.0 (step 7). `CHANGELOG.md`'s Unreleased says the card.
- Nothing is asked of the owner. Next: step 7, TalkBack and version 0.30.0.

### 20 Dec 2026 — Phase 3, step 7: TalkBack, and version 0.30.0 (owner: "Parti con il passo 7 della fase 3")

- **The walk**. A test of what TalkBack hears (`TalkBack` in `:feature:game`'s tests), on the phone's rules as far as a test can hold them: Compose looks at a page's words every 100 ms and sends a change of a node's words from that node; TalkBack speaks the change of a polite live region, with the words the node has then; a node that appears tells its parent only that something below changed, which TalkBack does not speak. The test moves the clock a look at a time and writes down every change of a live region's words, and counts apart every live region that appears with words. Then the pages were played through their view models, on Room and the real engine, touched as a TalkBack player touches (a double tap on what is read): today's Target and a Riddle of each kind whole, the guided game, a free game left; the end card read as a swipe reads it; the card's rows in its three forms through a day.
- **Found, and mended**:
  - **How a game ended was not heard**: «That's the number.», «The target was 176.», «It was 924.», a milestone's note and «Leave this one?» were live regions on nodes that appear with them, against §7.8's own rule. They are said now by **the page's voice** (`Voice` and `Announcer` in `GamePage.kt`, §7.8), and are live regions no more.
  - **A sentence that came twice was heard once**: a step made again after its undo («25 plus 6 makes 31» over the same words), the same refusal twice, two steps of the same sentence. The voice speaks from three nodes in turn, each sentence a change of a node the phone has seen, a look of its own given to each; everything the page says goes through it, the line's moments and the lessons included, in the order they come (the attempt first, then the line it teaches). A step on a page opened with steps, undone below them and made again, is told too (it was counted from the page's first steps).
  - **An undo and a start again said nothing**: «Undone: 25 plus 6 makes 31.» / «Annullato: 25 più 6 fa 31.» / «Deshecho: 25 más 6 da 31.»; «Back to the start.» / «Di nuovo dall'inizio.» / «De nuevo desde el principio.».
  - **Signs read as signs**: the help («Try 25 + 6.») and a division refused («25 ÷ 6 …») are read in words, as the steps are («Try 25 plus 6.», «25 divided by 6 is not a whole number.»); the end card's and the Notebook's factors («2 times 2 times 11», «2 per 2 per 11», «2 por 2 por 11»), the divisors as a list.
  - **The number's card lost its labels**: a Roman numeral and a binary form were read as their letters and digits alone, the description hiding the label beside it; each row is read whole now, «In Roman numerals: C, L, X, X, V, I».
  - **A lesson said again** when its moment came back (the direction's, once crossing out is off): each is said once a page, and the guided win's after «That's the number.».
  - **«Nothing typed» after every attempt** on the keypad: the number typed is silent when an attempt empties it, and still says so when the last digit is deleted.
- **Tested**: `TargetTalkBackTest` (a whole game move by move, the guided game, the end card read through, a game given up, a free game's question and its leaving, in Italian and Spanish), `RiddleTalkBackTest` (the first Riddle to its milestone, the end card, the advanced level typed and lost, in Italian), `CardTalkBackTest` (nothing played, under way, found with help, missed, at the three forms, in Italian); the hand tests and the first games' screen tests read the voice; `NumberCardViewTest` the card's rows. Every gate passes.
- **Version 0.30.0**: `thatsthenumber.versionName`; `CHANGELOG.md`'s 0.30.0 section, its Added from the steps and a Fixed for what the walk found; the README's status, features, roadmap (Phase 3 done), structure, stack and pictures (the first run, Settings, the card's settings page).
- **Decided where the plan said nothing**, each for the owner to see:
  - **The question before a free game is left is said as the page opens on it**: the page opens because a new one was asked for, and the question is what it asks.
  - **Choosing a number and crossing one out are said by the node touched** («25, chosen», «24, crossed out»), which TalkBack holds in its focus; the voice does not say them again. The walk cannot hear what TalkBack does with its focus: the phone's acceptance does.
  - **The middle dot** of the top bar («Target · #28»), the card's eyebrow and its streaks is read as written, as the twin's; the phone's acceptance hears whether the voice reads it.
- **Phase 3 is built.** Its acceptance (§11) is the owner's, on a phone with CI's APK of 0.30.0: the first run on a clean install, an update over 0.20.0, the sounds and the switches, the pages at twice the text size and on a foldable, the card on the home screen beside the twin's, TalkBack through a whole game of each kind and the card's rows. Nothing is tagged: 0.30.0 is not published (§11).
- **Next**: the owner's acceptance of Phase 3; then Phase 4, Slide, after its prototype (Open 9, 32), planned in a session of its own.

### 20 Dec 2026 — Phase 3 accepted (owner: "Fatto merge, provata la fase 3 sul telefono: accettazione ok")

- **Ticked**, on the owner's word: Phase 3's acceptance whole (§11), on a phone with CI's APK of 0.30.0: the first run and the guided game, an update over 0.20.0 with no first run, the sounds and the switches, the pages at twice the text size and on a foldable, the card on the home screen, TalkBack through a whole game of each kind and the card's rows. With it the three things step 7 left to the phone (a number chosen and one crossed out said by the node touched, the middle dot read as written, the question said as its page opens) stand as built.
- **Not yet**: a tag of 0.30.0, pushed only when the owner asks (§11); the first release, 1.0.0, after whichever phase the owner chooses.
- **Next**: Phase 4, Slide. A game is played on a prototype before its phase is planned (Open 32): Slide's prototype first, for the owner to play; then the planning session, which brings §4.10 and its pages to Phase 1's detail and answers Open 9 (the problems' entry rule, the day's game's length, the undo).

### 20 Dec 2026 — The card said as the twin's (owner: "Uniforma i layout in tutte le dimensioni (grafica e testi) del widget di That's the number con quello analogo di That's the word")

- **What the owner saw**: on the phone, the two cards side by side at one size said different things: at two by one and two by two this card wrote "Trovato" under or beside its marks (and its level under its names), the twin's wrote no status. The owner understood why (two games leave more room than three languages' five tiles) and wanted the two alike all the same.
- **Every size compared** (the two galleries, `WidgetGalleryTest`, at the eleven reference grants): the rows and the tall cards four cells wide already said the same parts; three things differed. One cell drew the day's number over the two marks side by side, the twin's a row a language, its code beside its tile, no eyebrow. Two and three cells wide (a row, a tall card) said the standing in words, the level's line and on three by two the date, where the twin's says no status: its five tiles leave it no room.
- **Built** (`CardFit`, §4.18): the standing in words asks for the room the twin's five tiles would take, at a good size on a tall card (90 dp) and at their least in a column three games wide on a row (53 dp); the level's line and the date come only with it, as before. One cell is the twin's: a row a game, the initial beside the mark, no eyebrow; TalkBack reads its two rows (`CardTalkBackTest`). The type steps are the family's already, the same sizes on both cards: the names at 16 sp on a tall card, 13 sp over a row's marks. `CardFitTest` pins the phone's sizes (two by one 159 to 188 dp wide, two by two, three by two: no standing; four by one, four by two: the standing), `WidgetFitTest` finds nothing cut in the three languages up to twice the text size.
- **Decided where the owner said nothing**: the games keep their names where they fit (the twin shows its languages' codes on a narrow card, "IT"; an initial, "B", would say less than "Bersaglio"), and their initials where they do not, as before. A standing longer than the twin's status ("En curso · 12 pasos", "Encontrado con ayuda") can still be given up on a four by one or a four by two the twin's fills, as it was before: nothing is cut, and the mark still says the day.
- **Next**: the owner's look at the card on the phone beside the twin's.

### 20 Dec 2026 — A game still to play waits, as the twin's says it (owner: "Verifica anche il testo della partita da giocare: in un widget è \"Ti aspetta\" e nell'altro è \"Da giocare\"")

- **What differed**: a game of today not yet played was "To play" / "Da giocare" / "Por jugar" on this card and on the start page (§7.9), "Waiting" / "Ti aspetta" / "Te espera" on the twin's card and its start page.
- **Built**: §7.9's word is the twin's, in the three languages, on the card (its row and what TalkBack reads, "Target, Intermediate: waiting.") and on the start page's rows, so that the card and the start page still say a day in one set of words (§4.18). The strings keep their names (`widget_row_to_play`, `widget_said_to_play`, `home_row_to_play`); their tests read the new words.

### 21 Dec 2026 — The card on its own (owner: "Lasciamoli scollegati senza niente che li collega qui nel repo"; "Accetto le tue proposte")

- **Supersedes** «The card said as the twin's» (20 Dec 2026): the rule that measured this card on the twin's room (its five tiles, its three columns: `TWIN_TILES_AT_EASE`, `TWIN_TILES_LEAST`, `TWIN_COLUMNS`) is gone, with its tests. Asked whether that was for the best, the session answered that it tied this card to another app's layout, which would have had to be followed by hand whenever that one changed, and that it had taken away the help ("Found with help" and "Found" share one mark) and a game's progress on the small cards, and left the two by two half empty. The owner chose a card on its own, made for its two games, with nothing in this repository tying it to the other app's.
- **Built** (`CardFit`, §4.18): every choice measured on this card's own room again, as before 20 Dec: the standing in words is said wherever it fits (two by one, two by two, three by two included). **New**: on a tall card too narrow for the standing beside the mark, it takes the level's place under the name ("Bersaglio / Trovato con aiuto"), in the level's quiet caption (`CardPlan.standingUnder`), before the mark is left to say it alone; the level is the player's, the least the card can spare. A standing too long even there (Spanish "Encontrado con ayuda" on a two by two) leaves the mark alone. `CardFitTest` pins the phone's sizes (two by one 159 to 188 dp: the standing under the marks; two by two 167 × 194: under the names; three and four by two: the level under the names, the standing beside).
- **Kept, on their own merits** (the owner's choice): one cell as a row a game, its initial beside its mark, no eyebrow (it reads better, and the day's number says little on a cell); "Waiting" / "Ti aspetta" / "Te espera" for a game of today not yet played, on the card and the start page (§15, 20 Dec 2026, «A game still to play waits»).
- **Nothing ties the card to the other app's** in the plan (§4.18, §8: the card is written down here whole, its settings' words this card's own resources), `CLAUDE.md` and the code's comments (which cite §8, no longer the other app's decision record). The family's look stays (the corner, the insets, the seven colours, the finishes, the type steps), held in this repository's `:core:designsystem`. History stays as it was: the earlier log entries, the archive, and `tools/measure/card_colour.py`, the measure that chose the azure.

### 21 Dec 2026 — Slide's prototype (owner: "Sì, prepara il prototipo di Slide")

- **Drawn**: `tools/prototype/slide.html`, one page in Italian as the first prototype was, «Scorri», with four tabs; also on the owner's claude.ai as a private page, «Prototipo di Scorri». Never shipped, never read by the build. Its engine sits between `engine:start` and `engine:end`, so a script can read it as `tools/measure/prototype.mjs` reads the first.
  - **Classica**: §4.10's rules exactly (four by four, a 2 nine times in ten, otherwise a 4, a tile made by a merge not merging again in the move, the score the sum of the tiles made, the end when no move changes the board). Every new highest tile from 64 is greeted, and a power from 256 reached for the first time in the browser as a milestone. The undo is a choice to feel: none, one a game, or always.
  - **Del giorno**: the new tiles from the seeded generator, keyed by the date and the count of tiles entered (so the same moves give the same game, whatever the length chosen); no undo; the length to feel: 50, 100 or 200 moves, or until the end; the first result of the day kept, then replays to practise; the result as a line to copy.
  - **Problemi**: a position, the tiles to come (a 2 three times in four, otherwise a 4, one a move), and a goal: the highest tile that a search makes in exactly the level's count of moves and never in fewer. A move that changes nothing is no move. Facile 3 moves from 5 tiles, Medio 5 from 7, Difficile 7 from 9: goals of 16 or 32, then 32, then 64 (twenty days' problems at each). A problem of the day the same for everyone, free ones, undo, start again, one solution shown on asking. **Three entry rules side by side (Open 9)**: A, the first free cell read from the top left; B, the side opposite the push, the first free cell of that edge from the top or the left (after a move that changes the board there always is one); C, no tile enters. «Mostra dove entra» marks, for A and B, the cell the next tile would take after each of the four moves.
  - **Laboratorio**: Signs (VISION §8: equal tiles add, opposite ones vanish; a 2 or a −2 enters, the sign at even odds; a negative tile carries its minus and is striped, so the sign is not said by colour alone) and Quotients (equal tiles vanish, a tile that divides another makes their quotient, nothing enters, the goal an empty board; boards made of vanishing pairs, some split into a multiple and its divisor, kept when a search empties them, with the fewest moves shown; 4, 6 or 8 tiles).
- **Decided where the plan said nothing**, each only for the prototype: a pair that vanishes leaves room, so the tile behind it may meet the one before in the same move (in the classic, where nothing vanishes, the rule is the usual one); the Problems' goal is chosen by the search, not asked for; the tiles' colours are the app's own: the ink blue's light tones to the ink blue (2 to 128), the pavone's (256 to 1024), the amber for 2048 and beyond, nothing of the original's palette (VISION §13); in Quotients a tile's colour says how many prime factors it has.
- **Checked** (a script in the session, not committed): every merge rule on its cases; the tiles the page slides against the numbers the search moves, 240 000 moves at random on the three rules; every problem's and board's solution played again to its goal; the slowest Difficile problem found in about half a second on a PC.
- **Asked of the owner**, after playing it (Open 9, with the levels): which entry rule plays best in the Problems, and whether «Mostra dove entra» helps or takes the game away; the levels' 3, 5 and 7 moves; the day's game's length; the classic's undo (the plan's proposal: none); whether Signs or Quotients deserves to become a mode.
- **Next**: the owner plays the prototype; the answers close Open 9 and open Phase 4's planning session.

### 21 Dec 2026 — Slide's prototype, second version (owner: the classic "330 mosse, tessera più alta 256, punti 3984", several games alike; the day's game at 100 moves "più che corta mi sembra facile. Ero ancora nel pieno delle mosse."; the Problems "facile con 3 va bene al pelo", "medio a 5 sembra quasi impossibile. Direi almeno 6", "difficile a 7 … porterei a 8", and "mettere il livello medio come livello facile, quello difficile come medio e fare un nuovo livello difficile", the easy one "troppo banale"; the laboratory "Entrambe le idee sono belle … segni a me piace più dell'altra"; Signs "si va avanti parecchio senza vedere la fine" (127 moves, highest tile 8, the board nearly empty); Quotients "facile estremamente facile", "il medio lo considero quello facile e il difficile il medio", "meglio renderlo un po' più difficile")

- **Measured** (`tools/measure/slide_prototype.mjs`, the page's own engine played by `slide_reach.py`'s corner player): the owner plays better than it (its games last 210 moves and reach 256 one in two, §4.10). On a thousand days' tiles it makes the 256 46% of the days, at move 185 (median). Signs with half the new tiles negative lasts 2418 moves (median), 154 games of 400 still going at 3000: it does not end, because opposite tiles cancel as often as equal ones add; one in four negative, 411 moves to 256; one in eight, 281, the classic's length. Quotients at the new levels: random moves empty 67% of the easy boards (6 tiles, 3 moves at least), 48% of the middle (8 tiles, 4), 14% of the hard (10 tiles, 6).
- **The second version** (`tools/prototype/slide.html`, the private page updated):
  - **The Problems' levels moved up, one move allowed over the minimum** (the owner's): Facile is a problem of 5 moves played in 6, Medio 7 in 8, Difficile, new, 9 in 10, from 7, 9 and 11 tiles; the minimum is shown ("si può in 5") and made in it the end says «Colpo perfetto!». The tiles to come are one a move allowed. A Difficile problem takes seconds to find, so the page's problems are found once by `tools/prototype/slide_problems.mjs` and written into the page, thirty a level and rule, each played again to its goal, as Phase 4's frozen file will be (§11); today's is the day's place in the list.
  - **The day's game has «Fai il 256»** beside 100 and 200 moves and until the end, and opens on it: the game ends when the 256 is made, the result is how many moves it took, and a board blocked before it is a game missed, as a Target or a Riddle is found or missed.
  - **Signs: the share of negatives a choice to feel**, one in 2, 4 or 8, opening on one in 4.
  - **Quotients' levels moved up** (the owner's): Facile 6 tiles, Medio 8, Difficile, new, 10 tiles with 6 moves at least, kept only when a hundred games at random empty it three times in ten or fewer. The levels' segments no longer show the tile count, read as a count of moves.
- **Claude's opinion, asked on the laboratory**: if one, Quotients. It is a different game, not a variant of the classic: a puzzle with a goal and a fewest-moves, short, and its thinking is divisibility, which is the app's own (the card, the Notebook, the Lattice); its levels now measure apart. Signs is the classic with an obstacle, and its first version could not end: worth judging again at one in four. Both is a fair choice too, at the cost of one step more in Phase 4. The owner chooses.
- **Still asked** (Open 9): the Problems' entry rule (the first free cell, the side opposite the push, none) and whether «Mostra dove entra» helps; the classic's undo; then the new levels, «Fai il 256», and the laboratory.
- **Next**: the owner plays the second version and answers; Open 9 closes, and Phase 4's planning session opens.

### 21 Dec 2026 — Slide's prototype played: Open 9 closed (owner: "Ok per Quozienti, è un gioco diverso e come dici tu è una aggiunta migliore all'app"; «Mostra dove entra» "aiuta"; the classic's undo "No. Ma dimmi tu cosa ne pensi."; the levels "ora vanno bene. Li tengo controllati nell'app con più partite"; the move more asked about: "dimmi se potrebbe essere matematicamente fattibile aggiungendo un colpo e seguendo una strada diversa da quella ottimale"; then "Confermo", and «Fai il 256» chosen among the day's games)

- **Measured, on the move more** (`tools/measure/slide_prototype.mjs`, every way through the prototype's frozen problems): a route that makes the goal only at the move more cannot pass through a shortest way, which has already won, so every such route is another road. Every problem at every level and rule has some: at the side opposite the push, Easy 12 shortest ways and 96 at the move more, Intermediate 12 and 142, Advanced 26 and 376 (medians); moves at random win 1.3%, 0.1% and none in the fewest, 4.7%, 0.5% and 0.1% with the move more. So the move more lets a player who thinks well reach the goal by a road of their own, and keeps it a puzzle; the fewest stays shown, and made in it is the perfect shot. Claude's opinion: keep it. The owner confirmed.
- **Decided** (written into §4.10; VISION's Slide and its answers, 14):
  - **The Problems' new tile enters on the side opposite the push** (Claude's proposal, B on the prototype: the most natural, the tile coming in where the tiles left, and the rule the owner played the levels on), and **where it would enter is always shown**, with no switch, since it helps.
  - **One move allowed over the minimum**, the minimum shown; **the levels** of the second version: N = 5, 7 and 9 (6, 8 and 10 allowed), from 7, 9 and 11 tiles. The owner will watch them in the app over more games.
  - **The game of the day is «Make the 256»**: found in a count of moves, missed when the board blocks first.
  - **No undo in the classic**: the owner's, and Claude's opinion with it (the record and the milestones count only if every move is final; the game of the day has none). The Problems and Quotients keep theirs: trying and going back is the puzzle.
  - **Quotients becomes a mode of Slide**, at the second version's levels (6, 8 and 10 tiles); **Signs leaves**: the owner preferred it at first, and took Claude's view that Quotients is a game of its own, short, with a goal and a fewest-moves, its thinking divisibility, the app's own, where Signs is the classic with an obstacle.
- **Not decided here**, for Phase 4's planning session: how many Problems and Quotients a day and how they are counted (VISION's «three a day, by difficulty»), the day's game's place in the streaks, the pages, the words in the three languages, the frozen file's size and its pinning (Open 13), the database's tables.
- **Next**: Phase 4's planning session (How it is made): it builds nothing, and brings §4.10 and Slide's pages to Phase 1's detail.

### 21 Dec 2026 — Phase 4 planned (owner: "Fatto merge, parti con la pianificazione della fase 4")

- **The planning session** (How it is made): it builds nothing, and its PR changes the documents and `tools/` only. Slide's prototype was played first (Open 32), and Open 9 closed on it.
- **Read**: the vision, this plan and the code as they are (the model's kinds, levels and milestones, `Stored`, the database's two versions, `GameRepository`, the backup file's frame, the settings), and the prototype's engine, whose rules §4.10 now writes.
- **Written**, to Phase 1's detail: §4.10 whole (the board and the push, `SUM` and `QUOTIENT`, a pair that vanishes leaving room, the tiles entering by draw, by the opposite edge and not at all, the four modes with their ends, the levels, how a Problem's goal and a Quotients board are made, the measures, the records, the milestones, what a game ends on), §4.8's six milestones, §4.12's Slide cases, §5 (version 3, `slide_games`, `SlideRepository`, the two levels' keys, the backup file's `slide`), §6.1 (601; the orders' bases 611 to 643), §6.5 (the six files, a thousand lines each, `tools/make_slide.py`, `SlideFilesTest`), §6.6 (`slide`, `join`), §7.2 (the tiles), §7.11 (Slide's card), §7.17 (Slide's statistics), §7.22 and §7.23 (the levels' rows, how to play's picture), §7.24 to §7.26 (Slide's page, the board, the end card and sharing), §8 (Slide not on the card), §1, §2, §11 (Phase 4 in seven steps, its acceptance), §12, §14. The State and CLAUDE.md follow.
- **Measured**: `tools/measure/slide_pool.py`, the Problems' rule in Python on a board of sixteen 4-bit exponents: 5.5 draws a Base problem (hundredths of a second), 4.2 an Intermediate (0.2 s), 18 an Advanced (11.6 s, its goal a 64 or a 128): a thousand Advanced problems take about three hours on one core, so the file is made once, by hand, over the machine's cores, and checked by a test rather than by the build.
- **Decided where the plan asked no question**, each for the owner to see:
  - **Slide's games have their own table** (`slide_games`, version 3), since a push, a seed and a board of sixteen are none of `games`' columns, and Target's and the Riddle's frame (the kind, the level of the day, the calendar's marks) stays theirs. The puzzle is stored with its game, as theirs is; the pushes are a string, a letter each, which an undo shortens.
  - **The classic is a seed and its pushes**: the seed drawn when it begins and stored, the tiles drawn from it two draws a tile, so a game taken up is played again exactly; the same rule, keyed by the date, makes Make the 256 the same for everyone. **The score and the highest tile are written with each push**, so the records never play a thousand pushes again; the backup's check plays them, and refuses figures that are not the pushes'.
  - **The frozen files are `:core:domain`'s resources**, read by the JVM, so the engine stays pure and its tests read them as the app does; a thousand lines each, nearly three years of days.
  - **A Problem with its moves spent stays under way**: undo, start again or see the way; only seeing the way loses it. A Quotients board stuck does the same. A free one under way is left as §4.6's free games are.
  - **The levels take the app's names**, Base, Intermediate, Advanced (the prototype's Facile, Medio, Difficile); the player's level is one for the Problems and one for Quotients, kept as Target's is.
  - **The board is pushed by a swipe and by four keys always drawn**, for one hand, for a swipe that is not felt, and for TalkBack, which keeps the swipes for itself; a hardware keyboard's arrows push.
  - **A milestone reached in mid-game is said at once** on the board's line, as the end card says one, and again at the end: a classic's first 512 can come two hundred moves before its end.
  - **The end of a classic and of Make the 256 shows the card of the highest tile**, as a Target shows its target's; Slide's tiles stay out of the Notebook.
  - **"Moves" in the words** (mosse, movimientos), as the owner says it; the engine's `Push` is the code's name.
- **Asked of the owner**: Open 67 to 74, each with its proposal: Slide's place (67), its day (68), a streak (69), its milestones (70), its statistics (71), its colours (72), its sounds (73), sharing (74). Nothing of Phase 4 is built before they are answered.

### 21 Dec 2026 — Open 67 to 74 closed (owner: "Accetto tutte le proposte, fai commit e apri la PR")

- **Every proposal taken**: Slide a game of its own, on its own page reached from a card at the start page's foot, outside Today's numbers, the calendar, the streaks, the Notebook and the home-screen card (67); each day Make the 256, three Problems and three Quotients boards, one a level, today's only, with practice and free ones (68); no streak for Slide (69); six milestones, the first 256, 512, 1024 and 2048, Perfect shot and Clean sweep (70); Slide's statistics on the progress page, a third game (71); the tiles in the ink blue's tones, three deeper blues and the amber, the pavone on no tile and on a win's line (72); two sounds more, `slide` and `join` (73); Make the 256, a Problem and a board shared as text and picture, the classic not (74).
- **Written**: Open 67 to 74 closed; §11's Phase 4 with nothing waiting; the State; CLAUDE.md.
- **Next**: Phase 4's step 1, the engine and its files.

### 21 Dec 2026 — Phase 4, step 1: the engine and its files (owner: "Parti con il passo 1 della fase 4")

- **Built**. In `:core:model` (`Slide.kt`): `Push`, `JoinRule`, `SlideMode` (each with its rule), `SlideStatus`, `SlideBoard`, the puzzles `SlideTiles` (a seed), `SlideProblem` and `QuotientsBoard`, `SlideSetup`, `SlideState`, `SlideRecord` (a counted Slide game), `SlideRecords` with `ClassicRecords`, `DayRecords` and `PuzzleRecords`; `Milestone`'s six (`TILE_256` to `TILE_2048`, `PERFECT_SHOT`, `CLEAN_SWEEP`). In `:core:domain`: `SeededRandom.skipping` (the state only grows by its gamma, so the n-th tile is drawn without the ones before); `slide/`: `Slides.push` (both rules, a pair that vanishes leaving room, where every tile went, the joins, the sum made, whether the board changed), `Entry` (`drawn`, `edge`, `opposite`), `Slide` (`start`, `push` answering `Moved`, `Still` or `Refused`, `blocked`, `spent`, `entering`, `undo`, `startAgain`, `seeTheWay`, `leave`, `end`, `resume`), `SlideOrders` (601, the orders' bases 611 to 643) and `SlideGames` (a game's setup), `Problems` and `Quotients` (the files read once, `WayLetters`), `SlideRecords.of`; `Milestones` taking Slide's counted games beside the daily's (`nearness`, `reached`, `newlyReached`), `Milestones.SLIDE`. In `:core:data`, `Stored`'s six milestone names (`StoredTest`), and `GameRepository.save` asking with no Slide game, since a Target or a Riddle reaches none of Slide's; in `:core:designsystem`, the six milestones' names and lines in the three languages (§7.17's). `tools/make_slide.py` and its six files in `:core:domain`'s `resources/slide/`, a thousand lines each (LF on every machine, `.gitattributes`); `tools/reference/slide.py`.
- **Made**: `python tools/make_slide.py --jobs 8`, once, on the owner's PC: 53 minutes on eight cores (the advanced Problems 49 of them; the base ones 7 seconds, the intermediate 3 minutes, the Quotients boards 16 seconds in all), 360 KB for the six files. Each line from its own seed (`slide-problems-3-417`), the same at every run whatever the jobs; each way played again by the script before it is written.
- **Tested**: `SlidesTest` (§4.12's pushes in the four directions under both rules, where every tile went, the joins, the reference's Quotients board pushed every way, a push that changes nothing, a sum past `Int`); `SlideTest` (Make the 256 on seven dates and four classics played whole by the reference's player, push for push, tile for tile, score and end the reference's; won at the push that makes the 256 with tiles left; the n-th tile the same after different pushes, a game taken up equal to the one played; the edge left and its first free cell; a Problem won at N and at N + 1, spent and under way, the undo taking back the tile that comes again, the way seen; a free one left; every resume refused that cannot be its pushes'; a board emptied, a lone tile pushed on, a board no push changes); `SlideRecordsTest` (the records of each mode, the six milestones, §4.12's cases); `SlideFilesTest` (every line of the six files played by the engine to its goal at its last push, a search of its own finding none shorter, on every board a way passes through every push that changes it leaving a free cell on its edge; the counts, first lines, checksums and the twelve orders against the reference); `SeededRandomTest` (skipping); `MilestonesTest` (the eleven in their order).
- **Decided where the plan said nothing**, each for the owner to see:
  - **A tile enters after every push that changes the board, the winning one too**, so the end board holds it; a goal is looked for on the board with its tile in, as `tools/make_slide.py`'s search does (a 2 or a 4 entering never makes a goal).
  - **A file's checksum is the CRC-32 of its lines joined by a newline**, so a copy whose line ends a machine changed checks the same.
  - **The Quotients boards are made as the prototype the owner played made them**: two pairs at the base level and three above, each value from 2 to 9, split until the level's count of tiles; the search bounded at forty thousand boards a push, as the prototype's.
  - **Slide's six milestones stay off the progress page until Slide's statistics join it** (step 6, §7.17), so the page does not show six that cannot yet be reached; they are named and worded already.
  - **The classic's rows of tiles reached** count a game by its highest tile: "128 or less" every tile below 256, "2048 or more" every tile from it.
  - **Quotients' score** is the sum of the quotients made: kept, as every mode's, and shown nowhere.
- **Found**, asked as Open 75 (a free one left cannot be told from a way seen: a `left` column proposed for `slide_games`) and Open 76 (in Quotients no push is ever without a move, so a board that can no longer be emptied says nothing: a line proposed for it). Neither changes step 1's code: `SlideState` and `SlideRecord` already carry `left`, and the engine's `blocked` stands as §4.10 writes it.
- **Not yet**: the data (step 2), every page (steps 3 to 7). Nothing changes for the player yet, so `CHANGELOG.md` has no line.
- **Next**: the owner answers Open 75 and 76; then step 2, the data.

### 21 Dec 2026 — Open 75 and 76 closed (owner: "Accetto le tue proposte per le tue due nuove domande. Registrale e poi fai commit, push e crea la PR")

- **Both proposals taken**: `slide_games` takes a `left` column (0 or 1), as `games` has, so a free Problem or board left for a new one is kept apart from a way seen, and the records count it apart (75); a Quotients board whose values can no longer be emptied, whatever their places, is hopeless, and the line says "This board can no longer be emptied. Undo, or start again." once, at the push that made it so, in the three languages (76).
- **Written**: §4.10's Quotients, §5's `slide_games`, §7.25's line and its words, step 2 (the engine's `Slide.hopeless`, the `left` column), Open 75 and 76 closed, the State; CLAUDE.md.
- **Next**: Phase 4's step 2, the data.

### 21 Dec 2026 — Phase 4, step 2: the data (owner: "Parti con il passo successivo")

- **Built**. In `:core:domain`: `Slide.hopeless` (Open 76) on `Emptying`, a search over a board's values alone, each set of values tried once; `Milestones.tilesMade(top)`, the tiles a classic under way has made; the backup file's `BackupSlide` and `Backup.slide`. In `:core:model`: `SlideMode.leveled`, `UserSettings.slideLevels` with `level(mode)`. In `:core:data`: version 3 of the database, `SlideEntity` (`slide_games`, with its `left`), `SlideDao`, `Migration2To3`, the schema exported (`3.json`, its hash in `SchemaTest`'s `COMMITTED`); `Stored`'s Slide modes, statuses, levels, pushes and the two levels' keys; `SlideRepository` with `SavedSlide`, and `SlideRows.kt`, where a row is read into a game for the repository and the backup's check alike; the settings' two levels; `BackupRepository` copying, checking and bringing back Slide's games.
- **Tested**: `HopelessTest` (values that go and that do not; hopeless from its push and undone; a full board whose places alone keep its tiles apart not called so; no board of the three files hopeless anywhere along its way; boards called hopeless from random pushes walked whole, none emptied); `SlideRepositoryTest` through Room and the real engine (a day's seven games begun once, only today's, one begun at 23:58 and won at 00:03; a push, an undo and a start again taken up by a repository made anew; the classic's new game; no undo on disk for the classic and Make the 256; the n-th free one, `Drawn` and `Tried`; a way seen and a free one left apart; a practice counting nowhere; the 256 of 20 December at the reference's 182nd push, a classic's 256 and 512 at their 173rd and 270th of 440; Perfect shot and Clean sweep); `SchemaTest` (a version 2 file with both kinds of game and a milestone taken to version 3 and played on, the table's columns and index); `BackupRepositoryTest` (Slide's games of every kind through a file and back, a classic drawing the same next tile; thirty-one damaged copies refused, the plan asked six); `StoredTest`, `SettingsRepositoryTest`, `BackupCodecTest`.
- **Decided where the plan said nothing**, each for the owner to see:
  - **A classic with no push gives way** to a new one and leaves no trace, as a free game untried does (§4.6): ended, it would stand in the records as a game of no moves.
  - **A classic's tiles are milestones at their push**, in the same transaction: §4.8 checked a milestone only as a game ends, §7.25 says one at once. A practice reaches none, and a Slide game none of the daily's.
  - **A day that is not today answers null**, not an error: a page open across midnight can ask for yesterday's.
  - **A save compares the pushes kept and does not play them again**; `load` does, once, and refuses a row whose score or highest tile its pushes do not make.
  - **"Games played" in Your data counts Slide's**, in the phone's line and in a copy's.
- **Measured**: `Slide.hopeless` on 18 090 boards from random pushes, 2 millionths of a second on average and 0.2 thousandths at worst; a classic of 267 pushes played again in 2.6 thousandths (on the build machine, no phone).
- **Found**, asked as Open 77: what "This phone holds nothing yet: nothing is lost." counts. And, nothing to decide: a copy with one of Slide's milestones opened by an app of 0.30.0 reads as damaged there, its name unknown, and nothing is changed; no version is released, so no phone but the owner's can meet it.
- **Not yet**: the reads Slide's page needs (a day's games and the ones under way, as they change) come with it, step 5; every page (steps 3 to 7). Nothing changes for the player yet, so `CHANGELOG.md` has no line. **An APK built from here takes the phone's database to version 3**, and an older APK does not open it again: from now on version 3 is a contract too.
- **Next**: Phase 4's step 3, the board.

### 21 Dec 2026 — Open 77 closed (owner: "Accetto la proposta per la 77, registrala e apri la PR")

- **The proposal taken**: before a copy is brought back, "This phone holds nothing yet: nothing is lost." is said only when the phone holds no game at all, over or under way; with games under way alone, "It will take the place of the game under way on this phone.", with its plural, in the three languages. A phone with games over keeps its sentence as it is.
- **Written**: §7.18 (the rule and its words), step 6, which builds it with Settings' other rows, Open 77 closed, the State; CLAUDE.md.
- **Next**: Phase 4's step 3, the board.

### 21 Dec 2026 — Phase 4, step 3: the board drawn (owner: "Parti con il passo 3 della fase 4")

- **Drawn** with the real components and the engine's own games, on a 360 dp phone, light and dark, in English and Italian, as a private page of pictures (https://claude.ai/artifact/NpmkJvMfDzBgJ9hqvviXdm): Slide's page on a first day, with games under way and with the day over; the board in its four modes at their moments (a start, the middle, the moves spent, a hopeless board, a milestone in mid-game, the new game asked about, a 2048 and a 4096), every end card with its card of the tile, a practice; the stages of a push, a join, a pair that vanishes, a tile entering and a push that changes nothing, as stills; the tiles' tones in both dresses; the start page's Slide card; the progress page's four modes and eleven milestones; Settings' two rows and how to play's picture; the pictures shared; the text at twice its size and a phone 320 dp wide.
- **Found**, asked as Open 78 to 81, each drawn both ways; the rest of the page wears the proposals.
- **The tones** (`tools/measure/slide_tones.py`): 2 `#DCE6FE`, 4 `#C4D5FA`, 8 `#ABC2F5`, 16 `#91ADEE`, their numeral the ink blue; 32 `#5170BE`, 64 `#38549D`, 128 the ink blue `#233A7A`, 256 `#172A5F`, 512 `#101E47`, 1024 `#08132F`, their numeral white; from 2048 the amber. A numeral is at 4.8:1 at the least, and each tone at 5.6 or more from the one before (OKLab, times 100; some 2 is a difference just seen). The three deepest are alike to the eye: the numeral tells them apart.
- **Drawn where the plan said nothing**, each for the owner to see:
  - **A tile's numeral has no thousands separator** (2048); a score has the locale's.
  - **The rim on a dark page** stands on the tones from 64 to 1024, as on Target's tile.
  - **The board's ground** is the keys' (`surfaceContainerHighest`), its cells 9% darker; on a dark page `surfaceContainerHigh`, its cells `surfaceContainerLowest`.
  - **Once a game is over** no tile to come is outlined as the next.
  - **A Quotients board is feminine in Italian**: "Un'altra", "Riprendila", "Una nuova", "Rigiocala, per esercizio"; a Problem keeps §7.24's masculine.
  - **The progress page's rows** for Slide carry their names in words ("One more"), not Target's label tiles.
  - **At twice the text size** the actions stand one under the other, so no word is broken.
- **Not kept in the code**: the drawing's tests, its tiles and the lines it changed in the pages are taken away; the two measuring scripts stay. The motion cannot be judged on stills: it waits for a phone, in step 4.
- **Asked**: the owner's look, and Open 78 to 81. Step 3 is ticked and §7 written when they answer.

### 21 Dec 2026 — Phase 4, step 3: the board seen (owner: "Va bene e accetto tutte le proposte")

- **Answered**: the board approved as drawn, with what it drew where the plan said nothing; Open 78 to 81's proposals taken: where a Problem's next tile enters is labelled in amber on a cell with a tile too (78); the four keys in one row, the goal beside its count, the rule in the line's place (79); Slide's four modes two by two on the progress page (80); a Quotients board shared as it stood at its start (81).
- **Written**: §4.10 (where the next tile enters), §7.2 (the tones, the rim, no separator), §7.11 and §7.17 (the card's line, the modes' block, the rows in words), §7.24 (the Italian of a free board), §7.25 (the page's new order, the panel, the label, the row of keys, the shared place of rule and line, the height, the words), §7.26 (the feminine, the shared picture); Open 78 to 81 closed, step 3 ticked, the State; CLAUDE.md.
- **For step 4**: a milestone's note in mid-game is taller than the rule on the board, and the keys must not move under the finger when it comes: the place keeps its room.
- **Next**: Phase 4's step 4, the board page.
