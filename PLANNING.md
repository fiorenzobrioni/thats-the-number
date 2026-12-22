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
- **Planned**: the new daily, **Target** and **Riddle**, each at three levels, six puzzles a day, as Phase 1, version 1.0.0, now 0.10.0 (§15, 19 Dec 2026, «The new daily planned»): the engines (§4.1 to §4.6), the streak and a day's result (§4.8, §4.13), the measures (§4.9), the data (§5), the seeds and the pool (§6), the pages (§7), six steps (§11). The vision is rewritten for it and approved by the owner. The later games came after it, each played on a prototype before it was planned (Open 32).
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
- **Built**: Phase 4's step 4, the board page (§15, 21 Dec 2026, «Phase 4, step 4: the board page»): `:feature:slide` with the board for the four modes, pushed by a swipe, four keys and a keyboard, its tiles followed as they slide, meet, vanish and enter; the tiles' tones and Slide's two sounds in the design system, with the parts every game's page shares. No page opens it yet: step 5 does. **Answered**: Open 82 (how long a milestone stands in the middle of a game), the proposal taken (§15, 21 Dec 2026, «Open 82 closed»).
- **Built**: Phase 4's step 5, Slide's page and its end (§15, 21 Dec 2026, «Phase 4, step 5: Slide's page and its end»): Slide's page with its four cards, the end card for the four modes with the card of the tile, the way and what comes next, "Share the result" with the board as its picture, the start page's card and the shell's two places. Slide is played from the app. **Answered**: Open 83 (what the start page's count of puzzles counts), the proposal taken (§15, 21 Dec 2026, «Open 83 closed»).
- **Built**: Phase 4's step 6, the progress page, Settings and Your data (§15, 21 Dec 2026, «Phase 4, step 6: the progress page, Settings and Your data»): Slide the third game of the statistics, its four modes in a block, and its six milestones; Slide's two levels and its part of how to play in Settings; the question before a restore saying the games under way.
- **Answered**: Open 84 (a copy with games under way alone), 85 (how near a tile's milestone is) and 86 (a short choice beside one on two lines), the proposals taken and built (§15, 22 Dec 2026, «Open 84 to 86 closed»).
- **Built**: Phase 4's step 7, TalkBack, and version 0.40.0 (§15, 22 Dec 2026, «Phase 4, step 7: TalkBack, and version 0.40.0»): a game of each of Slide's modes walked by what TalkBack hears; the page's voice mended, of which the phone had heard one sentence in three since 0.30.0, in every game; the number's card read in words; Slide's rows saying what they ask; `CHANGELOG.md`'s 0.40.0, the README's features, roadmap and pictures. **Phase 4 is built.**
- **Accepted**: Phase 4, on the owner's word (§11; §15, 22 Dec 2026, «Phase 4 accepted»).
- **Drawn**: the Lattice's prototype (§15, 22 Dec 2026, «The Lattice's prototype»), `tools/prototype/lattice.html`, for the owner to play: eight numbers from 8 to 36, three levels, three rules for the signs and the boxes side by side (Open 10).
- **Answered**: Open 10 and 87 to 90, on the prototype, every proposal taken, the levels to be calibrated by playing more (§15, 22 Dec 2026, «The Lattice's prototype played»).
- **Planned**: Phase 5, the Lattice, version 0.50.0 (§15, 22 Dec 2026, «Phase 5 planned»): the grid, its borders, the ladder of 780 grids and the reasoning that sets their levels (§4.11), three milestones (§4.8), version 4 of the database (§5), the seven frozen files (§6.5), the cells (§7.2), the Lattice's page, the grid and its end with their words (§7.27 to §7.29), seven steps (§11). Measured: `tools/measure/lattice_pool.py`.
- **Answered**: Open 91 to 99, every proposal taken (§15, 22 Dec 2026, «Open 91 to 99 closed»).
- **Built**: Phase 5's step 1, the engine and its files (§15, 22 Dec 2026, «Phase 5, step 1: the engine and its files»): the Lattice's types and its three milestones, the reasoning with its reasons, the moves, the notes, the clashes, the help and the check, the keys' shape, the records; the seven files of 780 grids, made by `tools/make_lattice.py`, which CI runs again, and pinned against `tools/reference/lattice.py`.
- **Built**: Phase 5's step 2, the data (§15, 22 Dec 2026, «Phase 5, step 2: the data»): version 4 of the database (`lattice_games`, the third migration), `LatticeRepository`, who writes the Lattice's notes in the settings, the Lattice's games in the backup file with their check, and in Your data's counts.
- **Seen**: Phase 5's step 3, the board (§15, 22 Dec 2026, «Phase 5, step 3: the board drawn», «Phase 5, step 3: the board seen»), approved by the owner with Open 100 to 104's proposals.
- **Built**: Phase 5's step 4, the grid's page (§15, 22 Dec 2026, «Phase 5, step 4: the grid's page»): `:feature:lattice` with the grid at every number of the ladder, its signs, its notes of either writer, the keys in the number's shape, the line, the help and the check, the question, a keyboard, the motion, the sounds and the voice. No page opens it yet: its doors are step 5's.
- **Built**: Phase 5's step 5, the Lattice's page and its end (§15, 22 Dec 2026, «Phase 5, step 5: the Lattice's page and its end»): the ladder's page with its grids and its one button, who writes the notes, the end card with the figure of the divisors, the next grid, "Share the result" with the grid as it begins; the start page's card and the shell's two places. The Lattice is played from the app.
- **Built**: Phase 5's step 6, progress and settings (§15, 22 Dec 2026, «Phase 5, step 6: progress and settings»): the Lattice the fourth game of the statistics, a row a number of the ladder, and its three milestones; who writes its notes in Settings, and its part of how to play; its games, solved and under way, in what Your data says.
- **Built**: Phase 5's step 7, TalkBack, and version 0.50.0 (§15, 22 Dec 2026, «Phase 5, step 7: TalkBack, and version 0.50.0»): grids of the Lattice walked by what TalkBack hears; the help saying which cells it rings, an undo saying what it brings back, "not selected" no longer read before every cell of a board, day of the calendar and number of the Notebook; a small triangular number's sum written right on its card; `CHANGELOG.md`'s 0.50.0, the README's features, roadmap and pictures. **Phase 5 is built.**
- **Accepted**: Phase 5, on the owner's word, its levels to be judged by playing and calibrated in Phase 6 (§11; §15, 22 Dec 2026, «Phase 5 accepted»).
- **Decided**: Rule and Line leave the road (§15, 22 Dec 2026, «Rule and Line leave the road»): ideas of the vision's (§8), in no phase. The last phase, everything as one app, is Phase 6, version 0.60.0; what is generated is fixed for good at 1.0.0.
- **Planned**: Phase 6, everything as one app, version 0.60.0 (§15, 22 Dec 2026, «Phase 6 planned»): the other games under today's card, Slide's and the Lattice's first lines, the words left behind, the Notebook's door, how the Lattice's levels are calibrated, the Baseline Profile, the README's pictures drawn by tests, the contract's list, six steps (§11). Its board is drawn.
- **Answered**: Open 105 to 109, every proposal taken (§15, 22 Dec 2026, «Open 105 to 109 closed»).
- **Built**: Phase 6's step 1, the domain and the data (§15, 22 Dec 2026, «Phase 6, step 1: the domain and the data»): which first line of Slide's and of the Lattice's a moment asks for, and when a phone still has them to say, read from the games it keeps. No page says them yet: step 3 does.
- **Built**: Phase 6's step 2, the start page and the words (§15, 22 Dec 2026, «Phase 6, step 2: the start page and the words»): Slide and the Lattice in one card right under today's, a row each with its picture; the door from a number's card in the Notebook to its grids; the welcome and the level's line for an app of four games; how to play saying Quotients' rule, with its picture.
- **Built**: Phase 6's step 3, the first lines (§15, 22 Dec 2026, «Phase 6, step 3: the first lines»): a first game of each kind of Slide's and a first grid of the Lattice's say their rules as they happen, in the rule's place under the board, once each, drawn and told; the lesson's box shared by the three features. Open 110, asked with it, is closed and built (§15, 22 Dec 2026, «Open 110 closed»).
- **Built**: Phase 6's step 4, the start-up and the README's pictures (§15, 22 Dec 2026, «Phase 6, step 4: the start-up and the README's pictures»): the Baseline Profile by hand, by package, with the test that holds it to the code; the README's 18 pictures drawn by `ReadmeScreenshots` in nine modules, on request alone.
- **Closed**: Phase 6's step 5, the Lattice's levels (§15, 22 Dec 2026, «Phase 6, step 5: the Lattice's levels»): the owner finds every rung right, so no file is made again.
- **Built**: Phase 6's step 6, the contract, and version 0.60.0 (§15, 22 Dec 2026, «Phase 6, step 6: the contract, and version 0.60.0»): everything §6.3 fixes from 1.0.0 with a test that pins it whole, the generators over ten years of days among them; the whole app read in the three languages and walked by what TalkBack hears, from the first run to each game's end, and what that found mended; `CHANGELOG.md`'s 0.60.0, the README. **Phase 6 is built, and with it the road.**
- **Answered**: Open 111 (what Settings says of the games' keeping), the proposal taken and built (§15, 22 Dec 2026, «Open 111 closed»).
- **Next**: the owner's acceptance of Phase 6 on CI's APK of 0.60.0 (§11), and then the first release, 1.0.0, when the owner chooses.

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
| Quality | Android Lint, ktlint through Spotless, the forbidden-permission check; a Baseline Profile for the start, the first run, the start page and the four games (Phase 6: `app/src/main/baseline-prof.txt`, written by hand, `ProfileRulesTest`) |
| License | GPL-3.0-or-later. Every dependency needs a GPL-3.0-compatible licence and the owner's approval |

Phase 4 brings none: a swipe is Compose's own gesture, and Slide's files are read by the JVM's own resources. Phase 5 brings none either: its grids are read the same way, and its board is drawn in Compose. One new dependency was foreseen, Phase 3's, and asked of the owner before it is built (Open 58): **Glance** (`androidx.glance:glance-appwidget`, Apache-2.0) for the home-screen card, the twin's at its version (1.2.0), with **WorkManager** (`androidx.work:work-runtime`, Apache-2.0), which Glance brings, pinned at the version the family's cards proved (2.10.5) as the twin's catalog pins it. Everything else above is in the catalog already.

## 2. Project structure

```
thats-the-number/
├── app/                    # Application, MainActivity, the shell (Navigation 3), DI entry points
├── build-logic/            # Convention plugins
├── core/
│   ├── model/              # Pure Kotlin data classes
│   ├── domain/             # Pure Kotlin: Target and Riddle, their generators, the daily, the levels and
│   │                       #   free play, the number's facts, streaks, statistics, milestones, the share
│   │                       #   text, the backup format; the engines of Slide and the Lattice
│   ├── data/               # Room, DataStore, repositories exposing Flow; the readers of the shipped files
│   ├── designsystem/       # The theme, the game's own tiles, keys and boards, and what every game's page shares
│   └── testing/            # Shared test helpers
├── feature/
│   ├── home/               # The start page: today's two games, the calendar, free play, the other games
│   ├── game/               # Target's page and Riddle's page, the end card
│   ├── notebook/           # The numbers met and their cards
│   ├── progress/           # Statistics, streaks, milestones
│   ├── settings/           # Your data (Phase 2); settings, how to play and the licences (Phase 3)
│   ├── onboarding/         # The first run's pages (the guided first game is :feature:game's)
│   ├── slide/              # Phase 4: Slide's page, the board, its end
│   └── lattice/            # Phase 5: the Lattice's page, the grid, its end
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
    └── screenshots/        # The README's pictures, drawn by the tests on request (Phase 6)
```

A module joins the build with its first code (ADR 0001). Features depend on `core:*`, never on each other. `:core:domain` stays pure: every rule of every game is tested on the JVM without Android.

## 3. Architecture overview

- **One engine per game, one shape for all.** A game in `:core:domain` is an immutable state and a function from a state and a move to the next state or a refusal. The view model holds the state, the page draws it, Room stores the puzzle and the moves and never the state: a game taken up again is its moves played anew.
- **Two games of the day, one frame.** Target and Riddle (§4.2, §4.3) are two engines with their own moves and pages, under one frame: the kind of game, its level, its mode (a day's or free), its status, the daily's date and the archive, free play's count, the streak, the start page's rows and the calendar's marks. A game added to the day later would be one more kind in that frame, not a new frame.
- **A puzzle is made, then kept.** The generators (§4.2, §4.3, §6) make a puzzle from a seed: a day's from its date, a free game's from its count. The puzzle is stored with its game (§5), so a game already begun is never changed by a generator that changes before 1.0.0 (§6.3).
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

- **The n-th free game of a kind at a level** (`FreePlay.setup(kind, level, n)`), `n` counted from 0: how many free games of the kind at the level the database holds, begun or ended, left ones included. Target's base level takes its free order (§6.2) at `n` modulo its size; the rest take the generator's puzzle with the seed `(base << 32) + n`, the free base being the level's own (§6.1). The same puzzles on every phone and in every version from 1.0.0 (§6.3), checked against the reference's first three of every level.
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

**The Lattice's three** (Phase 5, Open 95), read from its counted grids:

| Milestone (stored name) | Reached when | How near |
|---|---|---|
| Every shape (`every_shape`) | a grid of each of the ladder's seven numbers solved, at any level, help or none | the numbers with one solved, of 7 |
| The great lattice (`great_lattice`) | an Advanced grid of 36 solved without help | 0 or 1, of 1 |
| A hundred grids (`hundred_grids`) | a hundred grids solved, help or none | the grids solved, of 100 |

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

The reasoner keeps every clue shown and every direction given and plays the middle number still standing; a person needs more attempts. "The directions alone" never reads a clue: at 29% the base level's clues are needed seven games in ten, at 4% the advanced level's always. Five attempts at the base level and its two clue kinds more are the owner's choice on the prototype (Open 54): its six attempts, the numbers spread over 1 to 100, let the directions alone win 63%, too simple in the owner's hand, and its 47% before had come from 18 numbers alone (Open 53). The first version of the prototype's base level, 1 to 50 in six attempts, was won by the directions alone every time (six directions find any of 63 numbers): why the owner found it easy (§15, 19 Dec 2026). Target's figures are a search's, not a person's: a person finds a way of more steps more often, and the end card shows the shortest. **These are the owner's to feel on a phone**; a level's numbers may still change until 1.0.0 (§6.3).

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

**Slide is a game of its own beside Today's numbers, never inside it** (Open 67): its own page reached from the start page, its own day, its own records. The daily, the calendar, the streaks, the Notebook and the home-screen card stay Target's and the Riddle's. Its engine is `:core:domain`'s `slide/`, pure Kotlin, every rule named in a test. The rules were played by the owner on the prototype (`tools/prototype/slide.html`, Open 9 and 32); where the two differ, this section is the rule.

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

**Slide's records** (`SlideRecords.of(games)`, `:core:domain`, `slide/`; Open 71): computed every time from the counted Slide games (over, not a practice), never kept as counters. The classic's games, its best score, its highest tile and how many games reached each tile (128 or less, 256, 512, 1024, 2048 or more); Make the 256's days played, made and missed, the fewest pushes and the latest; at each level of the Problems and of Quotients the games played, won, won in their fewest, and the ways seen. Of each, the row the latest game is in, which the progress page lights: a free one left is among the games played and in no row, and lights none (Open 75). They stand on the progress page (§7.17), Slide beside Target and the Riddle.

**What a game ends on**: the classic and Make the 256 end on their highest tile, and its card (§4.7) stands under the end card, "The card of 256", as a Target's does (§7.15). **Slide's tiles do not enter the Notebook**, whose numbers are the ones Target and the Riddle end on (§4.14): every one would be a power of two.

**Lenses leave** (Open 33): a tile is a number. **Signs leaves** (the owner, 21 Dec 2026): the classic with an obstacle, where Quotients is a game of its own.

### 4.11 The Lattice (Phase 5; Open 10 and 87 to 90, closed on the prototype)

**A grid** (`LatticeGrid`) belongs to a number N with n divisors: n rows by n columns, **every row and every column holding each divisor of N once**. Between two neighbours, one beside or one below the other, there is a **border**, and **every border speaks** (`Relation`): a sign where one of the two divides the other (`DIVIDES`, the first divides the second; `DIVIDED`, the second divides the first), no sign where neither does (`NEITHER`). The sign is a tip that looks at the divisor, 2 < 12, as "smaller than" does on a chain. A few numbers may be given. There are no boxes and no other sign. So a grid is its solution and its given cells: its signs follow from the solution and are never stored.

**The ladder** (`LatticeLadder`; Open 91): seven numbers, in this order, each at the levels it can have:

| N | Its divisors | Side, borders | Levels | Grids at each level |
|---|---|---|---|---|
| 8 | 1, 2, 4, 8: a chain, where "divides" is "is smaller than" | 4, 24 | Base, Intermediate | 10 |
| 6 | 1, 2, 3, 6: the first two that cannot be compared | 4, 24 | Base | 10 |
| 12 | 1, 2, 3, 4, 6, 12 | 6, 60 | all three | 50 |
| 18 | 1, 2, 3, 6, 9, 18 | 6, 60 | all three | 50 |
| 24 | 1, 2, 3, 4, 6, 8, 12, 24 | 8, 112 | all three | 50 |
| 30 | 1, 2, 3, 5, 6, 10, 15, 30: three primes | 8, 112 | all three | 50 |
| 36 | 1, 2, 3, 4, 6, 9, 12, 18, 36 | 9, 144 | all three | 50 |

780 grids, each with its place in its number and level, shown as "Grid 7". **Every grid is open from the start** (VISION §11, nothing to unlock): the ladder is an order proposed, not a gate. 16 is left out: it is a chain as 8 is, and on it every border has a sign, so "neither divides the other" is never said.

**The steps of reasoning** (`Reasoner`, `:core:domain`, `lattice/`). None guesses, so a grid it finishes has one solution. It keeps for each open cell the divisors it may still be, and takes the easiest step there is, over and over:

1. **A number told by itself**: a cell with one divisor left (`ONLY_HERE_FITS`), or a divisor with one cell left in a row or a column (`ONLY_PLACE`), looking only at the numbers on the grid, the borders beside them, and what a border alone forbids (a cell that divides another is not N; one that is divided is not 1).
2. **A border between two open cells** (`BORDERS`): what one may be narrows the other.
3. **A group in a line** (`GROUP`): two or three cells that share as many divisors, or two divisors that share two cells.

**The order it reads them in** (Phase 5's step 1), written so that two implementations agree. Step 1: the cells with one divisor left, in reading order; then line by line, the rows from the top and then the columns from the left, the divisors with one cell left, the smallest first. Step 2: the borders by their first cell in reading order, the one on its right before the one below, each read from its first cell to its second and then back; the first that narrows the other side. Step 3: line by line in the same order, two cells, then three, then two divisors; the first group that takes something away. After each narrowing it looks for step 1 again.

**The levels** (the app's `Level`; the prototype's Facile, Medio, Difficile) are the hardest step a grid asks: Base step 1 alone, Intermediate step 2, Advanced step 3. A grid of a level is finished by its level's steps and by no fewer. **The owner accepted them as drawn, to be calibrated by playing more** (§15, 22 Dec 2026, «The Lattice's prototype played»): until 1.0.0 (§6.3) a level may ask for more of its hardest step, or for fewer numbers given, and its file be made again (§6.5). **Then the owner found them all right** (§15, 22 Dec 2026, «Phase 6, step 5: the Lattice's levels»): they stand as measured below.

**How they are calibrated** (Phase 6; Open 109). There are 18 rungs, a number at a level (8 has two, 6 one, the others three). Within a rung the grids climb, so its first and its last say what it is: the owner plays those two of each and says easy, right or hard. **A rung found right, or not judged, is not touched**: every grid is drawn from its own rung's seed, so one is made again without the others. One found easy or hard is drawn three times over, and the third with the fewest cells to tell at a time (or the most) is kept, with fewer or more numbers given if that is not enough; its new figures are measured before the owner plays it again. **What cannot move**: what a level means (its hardest step) and how many grids a rung has, since a copy saved before is checked against both and would be refused. A grid solved stays solved, and one begun keeps its own grid.

**The generator** (`tools/make_lattice.py`, §6.5): a whole grid drawn at random, cell by cell, the cell with the fewest choices first; its borders; numbers given one at a time, each at random among the cells the level's steps leave open, until they finish it; then each given number taken away, in random order, while they still do. A grid of Intermediate or Advanced that never asked its level's step is drawn again. No two grids of a number and level are the same one turned, mirrored or with its primes exchanged. **Within a level the grids stand from the one with the most cells to tell at a time to the one with the fewest** (step 1's, the mean over the grid): the only figure there is of how much a grid leaves to look for, so the ladder climbs within a level too.

**Measured** (`tools/measure/lattice_pool.py`, fifty grids of each kind, 900 in all, 45 s of one core; each one's reasoning ends on the grid it was made from):

| N, level | Given | Steps 2 and 3, medians | Cells to tell at a time: median, range | Draws to make one: mean, the most | Different, of 50 |
|---|---|---|---|---|---|
| 8 Base | 1 to 4 | 0, 0 | 6.1, 5.3 to 7.4 | 1, 1 | 35 |
| 8 Intermediate | 0 to 4 | 1, 0 | 3.8, 2.9 to 4.9 | 1.5, 3 | 35 |
| 6 Base | 1 or 2 | 0, 0 | 6.5, 5.4 to 7.4 | 1, 1 | 28 |
| 12 Base | 1 to 3 | 0, 0 | 7.9, 5.4 to 11.7 | 1, 1 | 50 |
| 12 Intermediate | 0 or 1 | 13, 0 | 5.1, 3.7 to 7.2 | 1, 2 | 50 |
| 12 Advanced | 0 or 1 | 23, 2 | 5.9, 4.7 to 7.3 | 25.1, 75 | 50 |
| 18 Base | 1 to 3 | 0, 0 | 7.2, 4.9 to 9.9 | 1, 1 | 50 |
| 18 Intermediate | 0 or 1 | 12, 0 | 5.1, 3.8 to 7.9 | 1, 1 | 50 |
| 18 Advanced | none | 24, 1 | 6.2, 4.6 to 7.6 | 20.1, 108 | 50 |
| 24 Base | 2 to 7 | 0, 0 | 8.8, 5.9 to 11.9 | 1, 1 | 50 |
| 24 Intermediate | 0 to 2 | 44, 0 | 5.5, 3.6 to 10.0 | 1, 1 | 50 |
| 24 Advanced | 0 to 2 | 73, 2 | 8.0, 4.8 to 11.1 | 79.5, 313 | 50 |
| 30 Base | 2 to 7 | 0, 0 | 9.4, 6.4 to 11.7 | 1, 1 | 50 |
| 30 Intermediate | 2 to 4 | 27, 0 | 7.1, 4.9 to 12.3 | 1, 1 | 50 |
| 30 Advanced | 2 to 4 | 40, 4 | 8.7, 6.6 to 11.1 | 4.1, 14 | 50 |
| 36 Base | 3 to 9 | 0, 0 | 9.8, 6.8 to 13.0 | 1, 1 | 50 |
| 36 Intermediate | 1 to 3 | 63, 0 | 7.3, 4.7 to 12.1 | 1, 1 | 50 |
| 36 Advanced | 1 or 2 | 84, 5 | 10.5, 6.7 to 13.3 | 6.0, 35 | 50 |

- The small grids have few different ones, so 8 and 6 have ten grids a level where the others have fifty. A number whose primes can be exchanged (6, 30, 36) always needs a number given: the signs alone cannot tell 2 from 3.
- 6 has Base alone and 8 no Advanced: with every border speaking their harder steps are never asked, or were never found in four hundred draws (`tools/measure/lattice_prototype.mjs`; `tools/measure/lattice_unique.py` is the first measure, 18 Dec 2026).

**A game** (`LatticeState`: the grid, the moves in order, the helps, the status). `Lattice.start(grid)`, and `resume(grid, moves, helps)`, which plays the moves again (§3). The moves (`LatticeMove`):

- **`Put(cell, divisor)`**: a number set in a cell not given, in the place of the one there. The notes of the cell go, and so does that divisor from the notes of the open cells of its row and column; the cell's strikes stay under the number, and are there again if it goes. The number the cell holds already, put again, clears it.
- **`Clear(cell)`**: the number goes; with no number, the cell's notes and strikes.
- **`Note(cell, divisor)`**: a note by hand set or taken away, in an open cell.
- **`Strike(cell, divisor)`**: one of the app's notes crossed out or brought back, in an open cell. A divisor the numbers and the borders do not leave the cell is no note of the app's, so there is nothing to strike: no move.
- **`undo`** takes the last move back, whichever it is; **`startAgain`** takes them all. Neither gives a help back. A move on a given cell, a note on a cell with a number, and `Clear` on an empty cell with nothing in it are no moves.

**The notes** (Open 88) are written by hand until the player asks the app for its own (`lattice_notes`, §5). The app's are what the numbers on the grid and the borders leave a cell (step 1's reading), less the ones the player struck. The two are kept apart, so changing the setting in the middle of a grid loses neither, and it is no help: it writes down what anyone would.

**A clash** (`Clash`; Open 90) is seen at once, since it is there to be seen: the same divisor twice in a row or a column, or two neighbours that do not stand as their border says, **a border with no sign included**. Two neighbours that hold the same number clash in their row or column alone, never on their border: a number divides itself, so a line saying "2 does not divide 2" would be false. It costs nothing. A grid that is full with no clash is the solution, since there is only one: the game is `SOLVED` at that move. A full grid with a clash stays under way.

**The help** (`Lattice.help(state)`; Open 90) reasons aloud. It looks for the next number the `Reasoner` can tell, says where it is and why in one sentence, the cell chosen, and sets it only at a second touch. The reason is the hardest step that led there; of several groups the last, the one that was needed (the ones before it told no number). With a wrong number on the grid it shows that first. **"Check"** (`Lattice.check(state)`) shows the numbers that are not the solution's though nothing clashes yet, or says that all is right so far. **What counts as a help** (Open 94): the help each time it names a new cell or shows a wrong number, and a Check that finds one; a Check that finds none does not, nor does the second touch. **What was shown already costs nothing**: the same cell or the same wrong numbers, asked again by either with nothing played since, count once; after any move, they count again.

**No grid is ever lost**: a grid is under way until it is solved, as many at once as the player likes, and leaving one asks nothing. There is no clock (VISION §15). A grid solved can be played again as practice, which counts nowhere; its first result stays (§4.13's rule).

**What a grid leaves**: N's card (§4.7) under its end card, and the figure of its divisors (§7.29). The Lattice's numbers do not enter the Notebook, as Slide's do not (Open 93). **Its records** (`LatticeRecords.of(games)`; Open 96), computed every time from the counted grids (solved, not a practice): of each number the grids solved and how many without help, their total against the ladder's 780, and the number of the latest. **Its milestones** (Open 95): §4.8's list gains three.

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
- **The Lattice's grids** (Phase 5): every grid of the seven files holds each divisor once a row and a column, is finished by its level's steps and by no fewer, and has one solution by a second solver that only counts; no two of a number and level the same, turned, mirrored or with the primes exchanged; each level's order; the counts, the first lines and the checksums against the reference.
- **The Lattice's borders**: on 12, 2 and 12 (`DIVIDES`), 12 and 2 (`DIVIDED`), 4 and 6 (`NEITHER`); on 8 never `NEITHER`; a clash on a border with no sign (2 beside 4), on a sign turned the wrong way, twice in a row, twice in a column, and all at once; the clash gone when either number goes.
- **The Lattice's moves**: a number put over another; the same number put again clears it; a put that takes its divisor from the notes of its row and column, and an undo that brings them back; a move on a given cell, a note on a cell with a number, a clear on nothing: no move, nothing stored; start again keeps the helps; the notes by hand and the strikes kept apart through a change of the setting; the last number wrong (full, with a clash, under way) and then put right (solved); a grid taken up from its moves equal to the one played, at every move of a whole game.
- **The Lattice's help**: every reason met on real grids; a grid of each number and level finished by helps alone; the help with a wrong number shows it and names no cell; Check with nothing wrong costs nothing, with a wrong number one help; the same cell named twice with nothing played counts once; a help on a full grid with a clash.
- **The Lattice's records and milestones**: a practice and a grid under way in nothing; Every shape at the seventh number and not at six; the great lattice not with a help, nor at the Intermediate level; the hundredth grid.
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

- **Slide's and the Lattice's first lines** (Phase 6): each lesson of §4.17's table at its moment and at no other; none with the kind's first game over, won, lost, left or its way seen, nor in a practice; the classic taken up after two tiles met says none; a Problem undone to its start says its first again, and the voice does not; a first grid that is not of 8 says the silent border's from its first number to its third; the grid of 6 after one of 8 says it alone; a clash, the help and a milestone before any.
- **The start page's other games** (Phase 6): Slide with none of its seven over, some, all; before the first daily, no standing; the Lattice never played, one under way, some solved, all 780.
- **The Notebook's door** (Phase 6): under a card of the seven numbers alone, 12 and not 13; from it the ladder on that number, whatever grid was played last.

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

**Slide's and the Lattice's first lines** (Phase 6; Open 106). The same thing again: no guided game, but the player's first game of a kind says its rules as they happen, in the rule's place, one at a time, and the game counts as any. They are two lists of their own beside `Lesson`, `SlideLesson` and `LatticeLesson`, so that each feature says its own words and the compiler asks for every one; `Lessons.slide(game)` and `Lessons.lattice(game, chosen, notesOn, due)` say which a moment asks for, or none: pure functions, nothing stored. **A line that answers a move** (a clash, the help, a Check, the moves spent, a board hopeless, a milestone) always goes before a lesson.

| Where | The moment | Lesson |
|---|---|---|
| The classic, Make the 256 | before the first push | `SlideLesson.PUSH` |
| | after it, until two tiles have met; then the rule | `SlideLesson.JOIN` |
| A Problem | before the first push · after it | `SlideLesson.ENTERS` · `SlideLesson.MOVES` |
| Quotients | before the first push · after it | `SlideLesson.PAIR` · `SlideLesson.APART` |
| The Lattice, no grid solved yet | nothing set, no cell chosen · a cell chosen | `LatticeLesson.CELL` · `LatticeLesson.SIGN` |
| | a number set or more | `LatticeLesson.HELP` |
| | while Notes is on, whatever stands on the grid | `LatticeLesson.NOTE` |
| The Lattice, no grid with a silent border solved yet (8 has none) | on such a grid: nothing set, when a grid of 8 is solved already; else from the first number set to the third | `LatticeLesson.SILENT` |

**When they are due** is read from the games kept, so there is no key in the settings: Slide's by three kinds (the classic with Make the 256, the Problems, Quotients), each until one of its games is over, a way seen or a game left among them; the Lattice's first until a grid is solved, its silent border's until one of a number other than 8 is (`SlideRepository.linesDue(mode)`, `LatticeRepository.linesDue()`, whose answer is a `LatticeLinesDue` made from the numbers with a grid solved; asked as a game opens). So the owner's phone, which holds such games, does not say them, and a copy brought back is past them with its games. They stay due through the game that ends them.

### 4.18 Today's card on the home screen (Phase 3)

**What it reads** (`TodayCards.of(date, settings, todays, counted)`, giving a `TodayCard`, `:core:domain`, `card/`): the date and its daily's number (`Dailies.number`); a row a game, Target then Riddle, at the player's level, standing as today's card says it (§7.11: to play, under way with its steps or attempts, found, found with help, missed), with that standing's mark as the calendar draws it (§7.12); the two streaks (§4.8, `Streaks`). The row is the start page's `DayRowUi.of`, moved into `:core:domain` (`daily/DayRow`, from a `DayGame`, the state and the date it was begun on) so that the page and the card read one rule (step 1; `DayRowUi` is its name on the start page, which keeps its words and its action). The day's other levels are not on the card: a day won at another level counts for the streak, which says so, and the row says the player's level as the start page does. **No number of the day is ever on the card**, neither the target nor a number found: the card stands on a home screen anyone can see, and the puzzles are the same for everyone (Open 63).

**Its forms** (`CardFit`, `:core:domain`, `card/`, pinned by `CardFitTest` at the family's reference grants, one cell 85 dp, rows 85, 189 and 293 dp high, two, three and four cells 159, 250 and 340 dp wide): **tall** (two rows and up): the eyebrow (whole, or "#13" where it is narrow), the date, the two rows (the name over its level's line, the mark, the standing in words), the streaks' line (or its short form, "In a row: 6 · 2"); each part given up where it does not fit, in the order the card can best spare it (the date, the level's line, the standing in words beside the mark, which then takes the level's place under the name on a card too narrow for it beside, "Target / Found with help", the mark saying it alone, the streaks' line), then the names for their initials; **a row** (one row high): a column a game (its name, or its initial, over its mark over its standing), and the streaks' column where it fits; **one cell**: a row a game, Target first, its initial beside its mark, no eyebrow, the initials stepping down a size and then giving way at a large text size. A mark is 8 to 24 dp (`CardFit`). Every choice is measured on this card's own room, its two games and their marks: no rule ties it to another app's card (§15, 21 Dec 2026, «The card on its own»). Nothing is cut: `WidgetFitTest` lays every form out 5% wider than measured, in the three languages, at the phone's text sizes up to twice, reading the size off Android's own non-linear scaling.

## 5. Data model

### `:core:model` (pure)

`GameKind`, `Level`, `GameMode`, `GameStatus`, `Operation`, `Direction`, the puzzles (`TargetPuzzle`, `RiddlePuzzle`), `GameSetup`, the states, the refusals, `UserSettings` (the appearance and the two levels); from Phase 2 `NumberCard` and its enums (`NumberKind`, `Abundance`, `NumberFact`), `NotebookEntry` and `NumberStanding`, `Milestone`, `Statistics`; from Phase 3 `GameMode.GUIDED`, `UserSettings`' feel (`sound`, `haptics`, `motion` as `Motion` `SYSTEM`, `LESS`, `FULL`) and the phone's two flags (`firstRunDone`, `riddleLessonsDone`), and the card's look (`WidgetLook`: `WidgetGround`, `WidgetCardColor`, `WidgetFinish`, the opacity, the two switches, as the twin's); from Phase 5 the Lattice's (`LatticeGrid`, `Relation`, `LatticeMove`, `LatticeStatus`, `LatticeState`, `Clash`, `LatticeHint` with its `LatticeReason`, `LatticeRecord`, `LatticeRecords`), `LatticeNotes` (`HAND`, `APP`) and `Milestone`'s three. The appearance's enums are there already. The three scripts' types are gone: `Script`, `Family` and `Mark` left with step 4, their last user (Open 41).

### Room (`ThatsTheNumberDatabase`, file `thatsthenumber.db`, the name the backup's allowlist already carries; version 1, **rewritten in place** by Phase 1's step 2)

No version was released, so no phone holds a game to keep (Open 28): version 1 is written anew, its schema exported again, and `SchemaTest`'s `COMMITTED` holds the new hash alone. A phone with the trial's APK is uninstalled first (its version code is higher, and its file another schema). **From the first release the database is a contract** (Open 13): every change a migration with its test.

| Table | Columns | Notes |
|---|---|---|
| `games` | `id`, `kind`, `mode`, `level`, `daily_date` (epoch day, for a daily), `numbers` (Target: the puzzle's numbers in the order shown, with a space between; NULL for Riddle), `number` (Target's target, Riddle's hidden number), `clues` (Riddle: the clue ids in the order given, with a space between; NULL for Target), `helps` (Target: how many; 0 for Riddle), `status`, `started_at`, `started_on` (the local date it was started on, an epoch day), `finished_at`, `left` (1 for a free game left, §4.4), `practice` (0 for the counted game; 1, 2… for a finished day's replays) | The puzzle is stored with its game, so a game already begun keeps its puzzle if a generator changes before 1.0.0 (§6.3). A day's counted game is one per kind, level and date: a unique index on `(kind, level, daily_date, practice)` |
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
| `slide_games` | `id`, `mode` (`classic`, `day`, `problem`, `quotients`), `level` (`1`, `2`, `3` for a Problem and a Quotients board; `0` for the classic and Make the 256, so that the unique index holds), `daily_date` (epoch day: Make the 256 and a day's Problem or board; NULL for the classic and a free one), `puzzle` (a Problem's or a board's place in its file, a day's or a free one's, as it was given; NULL else), `board` (a Problem's or a board's sixteen cells at the start, with a space between, 0 for empty; NULL else), `queue` (a Problem's tiles to come; NULL else), `goal` (a Problem's; NULL else), `fewest` (a Problem's N, a board's fewest; NULL else), `way` (the file's way, a letter a push, `l` `u` `r` `d`; NULL else), `seed` (the classic's, drawn when it begins; Make the 256's, from its date; NULL else), `pushes` (the pushes as the line stands, a letter each: an undo shortens it), `status` (`playing`, `won`, `lost`, `ended`), `left` (1 for a free Problem or board left for a new one, lost; 0 else, a way seen among them: Open 75, as `games`' `left`), `score` and `top` (the sum of the tiles made and the highest tile, written with every push), `started_at`, `started_on`, `finished_at`, `practice` (0 for the counted game; 1, 2… for a day's replays) | The puzzle is stored with its game, as `games`' are: a game begun keeps it if a file changes before 1.0.0 (§6.3). A day's counted game is one a mode, level and date: a unique index on `(mode, level, daily_date, practice)`. A free Problem's or board's `n` is the count of the free games of its mode at its level, counted in the transaction that begins it (§4.6). `score` and `top` are written so that the records need not play a classic of a thousand pushes again; the backup's check does, and refuses a game whose figures are not its pushes' |

`Migration2To3` creates it and changes nothing else; `SchemaTest`'s `COMMITTED` adds version 3's hash, and a version 2 file with a game of each kind and a milestone in it is taken through it and played on. The milestones' table takes Slide's six names (§4.8) as it takes any. **`SlideRepository`** (`:core:data`): `classic()` (the one under way, or a new one with its seed), `newClassic()` (ends the one under way, §4.10; one with no push gives way and leaves no trace, as §4.6's free games), `dayGame(date)` (today's Make the 256, begun once), `problem(level, date)` and `quotients(level, date)` (a day's, begun once), each null for a date that is not today and has none begun (Open 68: today's only; a page still on yesterday past midnight asks and is told, never stopped), `freeProblem(level)` and `freeQuotients(level)` (the one under way whatever its level, or the level's next; `newFree…` answering `Drawn` or `Tried` as §5's free games), `leave(id)`, `practice(mode, level, date)`, `load(id)` (a game played again from its pushes), `save(id, state)` (a push, an undo or a start again in one write of `pushes`, `score` and `top`, with the status when it ends the game and the milestones it reaches, answered as `GameRepository.save` answers them; a classic's tiles at the push that makes them; the kept pushes compared, never played again, so the thousandth push costs what the first does), `observeCounted()` (every counted Slide game, for the records and the milestones). A push is saved as it is made. For the pages, as they change (step 5): `dayGames(date)`, the counted games of a day that were begun, and `underWay()`, the games of no day under way by their mode.

**Version 4** (Phase 5; Open 93): the Lattice's games have a table of their own, since a grid and its notes are none of the others' columns, and it has no day.

| Table | Columns | Notes |
|---|---|---|
| `lattice_games` | `id`, `number` (N), `level` (`1`, `2`, `3`), `place` (the grid's in its number and level, from 0), `grid` (the solution, a digit a cell: the divisor's place among N's, from 0 to 8), `given` (the given cells, with a space between; empty with none), `moves` (four characters a move: `p` put, `c` clear, `n` note, `s` strike, then the row, the column and the divisor's place, a digit each, `0` where a clear has none), `helps`, `status` (`playing`, `solved`), `started_at`, `started_on`, `played_at` (the last move's instant, an undo's and a help's among them; NULL while no move stands on the grid, opened and not played or taken back whole), `finished_at`, `practice` (0 for the counted game; 1, 2… for a solved grid's replays) | One counted game a grid: a unique index on `(number, level, place, practice)`. The grid is stored with its game, as `games`' puzzles are: a game begun keeps it if the file changes before the app is whole (§6.5) |

`Migration3To4` creates it and changes nothing else; `SchemaTest`'s `COMMITTED` adds version 4's hash, and a version 3 file with a game of each kind, one of each of Slide's modes and a milestone in it is taken through it and played on. The milestones' table takes the Lattice's three names (§4.8). **`LatticeRepository`** (`:core:data`): `grid(number, level, place)` (its counted game, begun once: the one under way, or the one solved), `practice(number, level, place)` (a solved grid's replay under way, or a new one), `load(id)`, `save(id, state)` (a move, an undo, a start again or a help in one write of `moves`, `helps` and `played_at`; the one that solves the grid writes the status too and answers the milestones it reaches, as `GameRepository.save` does), `observeLadder()` (every counted game's number, level, place, helps, status and `played_at`, as `LatticeStanding`s, for the Lattice's page and the start page's card; under way is a grid not solved with a move on it: one only opened still waits, as every other game does) and `observeCounted()` (the grids solved, for the records and the milestones). A move is saved as it is made.

### DataStore (Preferences), file `settings` (already in the allowlist)

The appearance (`theme`, `palette`, `font`), as now. **The levels**: `level_target`, `level_riddle` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate), read into `UserSettings.levels` and written by `SettingsRepository`'s setters. The first plan's keys (`level_factors`, `level_digits`, `level_numerals`, `hard`) are no longer read; Phase 1's step 2 removes them from a file that has them. A setting is never a reason to stop: a name this version does not know reads as its default. The backup file carries them (Phase 2).

**Phase 4's keys**: `level_slide_problems`, `level_slide_quotients` (`base`, `intermediate`, `advanced`; absent or unknown, intermediate), the player's level for each (§4.10). The backup file carries them.

**Phase 5's key**: `lattice_notes` (`hand`, `app`; absent or unknown, `hand`), who writes the Lattice's notes (§4.11; Open 88). The backup file carries it. The Lattice has no level of the player's: its page opens where the ladder was left (§7.27).

**Phase 3's keys**: `sound` and `haptics` (`true`, `false`; absent, on: the twin's, whose owner chose sounds on, Open 64), `motion` (`system`, `less`, `full`; absent or unknown, `system`); and the phone's two flags, `first_run_done` and `riddle_lessons_done` (absent, false; §4.17), which neither the backup file nor a restore carries. The interface's language is not here: it is the system's per-app language (`locales_config.xml`), opened from Settings (§7.22).

### DataStore (Preferences), file `widgets` (Phase 3)

Each home-screen card's look by its `appWidgetId` (its ground, its colour, its opacity, its finish, its two switches: the streaks and the date, §8), and the version the picker's preview was published for. **Not backed up**, by Android or by the file, as the twin's (its ADR 0004, decision 7): a restore renews the cards' ids, and a look kept under an old id would dress nothing, or the wrong card. A card removed takes its look with it. The allowlist (`data_extraction_rules.xml`) does not name it, and `BackupRulesTest` says so.

### Backup

- **Android's backup** (`data_extraction_rules.xml`, the allowlist): the database and the settings file, as since Phase 0. Version 2 adds a table to the same file, so the allowlist and `BackupRulesTest` are unchanged.
- **Phase 4**: Android's backup carries version 3 in the same file, so the allowlist and `BackupRulesTest` are unchanged. The backup file gains `slide` (each Slide game as `slide_games` keeps it, names `Stored`'s, its pushes a string) and the two levels: fields added, not a version raised (an older reader skips them, `ignoreUnknownKeys`). The check (§4.15) plays every Slide game again, a classic from its seed, a Problem or a board from its own puzzle, into the status, score and highest tile it says, and refuses anything else as `Damaged`: a push after the end, a day's counted game twice, two free ones under way of a mode, two classics under way, a Problem whose way does not make its goal in N, a tile no level gives (2 to 32 in a Problem, 2 to 99 on a board). A day's puzzle is not asked to be the files' today, nor a seed the date's: a game keeps what it was given (§4.15). The two levels go in the settings' `levels` beside the games', as `slide_problems` and `slide_quotients`.
- **Phase 5**: Android's backup carries version 4 in the same file. The backup file gains `lattice` (each Lattice game as `lattice_games` keeps it) and the setting `latticeNotes`: fields added, not a version raised. The check (§4.15) plays every grid again into the status it says and refuses as `Damaged` a number not on the ladder or a level it has not, a place past its level's grids, a grid that does not hold each divisor once a row and a column, or that its level's steps do not finish from its given cells (it could have a second solution), a move that cannot be played or that comes after the end, two counted games of one grid, a practice of a grid not solved; and, as every game's, a status its moves do not lead to, an end or a last move without its instant, or an instant without them. A grid is not asked to be the file's today.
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

A generator is not a file: it is its rule (§4.2, §4.3), its seed and `SeededRandom`, pinned by the tests against `tools/reference/games.py`. **Until 1.0.0, the first release published, a rule or a seed may still change**, a version that changes one saying so in its `CHANGELOG.md` section; from 1.0.0 they never change, and with them the orders and the frozen files (§6.5). Before it no phone but the owner's holds a day to keep, and there a game begun keeps its puzzle (the owner, §15, 22 Dec 2026, «Rule and Line leave the road»; Open 13, in the archive, had it at the last phase). A game already begun keeps its puzzle, which is stored with it.

**What the contract holds**, each with the test that pins it (Phase 6, step 6). From 1.0.0 a test of these that fails is a fault in the change, never a value to write again; `ContractTest` says so for all of them, and each test and reference below points to it.

| What | Its test (`:core:domain`) | Against |
|---|---|---|
| `SeededRandom`'s sequence, its draw, its shuffle, a draw skipped to | `SeededRandomTest` | `games.py` |
| The first day, #1; the seeds' bases, no base another's (`Seeds`, `SlideOrders`) | `DailiesTest`, `SlideFilesTest`, `ContractTest` | `games.py`, `slide.py` |
| Target's base pool, whole; its daily and free orders, whole | `TargetPoolTest` | `games.py` |
| Target's generator, intermediate and advanced; the Riddle's, at three levels: ten years of days (3650) and the first thousand free games of each, a checksum each | `ContractTest`; seven dates and three free games written out in `DailiesTest`, `FreePlayTest` | `games.py` |
| The Riddle's catalog, its clues and their order, for every number of every range, a checksum a level | `ContractTest`; what each clue is true of in `CluesTest` | `games.py` |
| The guided puzzle | `GuidedTest` | `tools/measure/guided.py` |
| Make the 256's tiles, seven days played to their end | `SlideTest` | `slide.py` |
| Slide's six files and their twelve orders, whole | `SlideFilesTest` | `slide.py` |
| The Lattice's seven files, whole | `LatticeFilesTest`, and CI's `make_lattice.py --check` | `lattice.py` |

### 6.4 The notes

A note is two or three sentences on a number that has a story, in the three languages, each written in its language, with its source in the file and not on the card. Drafted by Claude, read by the owner before it ships (Open 8). A wrong fact about a number is the worst fault this app can have: no note ships without its source checked.

**How they ship** (Phase 2, its step 4): as string resources, the card's words, in `:core:designsystem` (`res/values*/notes.xml`, `note_<n>`), every user-facing string being one (CLAUDE.md); above each English note an XML comment with its source (a reference that can be checked: an OEIS sequence, a book and its page, a paper), and the Italian and Spanish notes with the same names, so lint's missing translation fails a note written in one language. `Notes.kt` (`noteOf(n)`) maps a number to its note, and `NotesTest` holds the map, the three files and the sources' comments to one another. A note says what is true of its number and how we know, never a legend as a fact: a story told as told ("by tradition…") says so.

**Which numbers** (Open 8): the numbers the games end on are 1 to 999 (§4.7), so the vision's examples, 1729, 6174 and 142857, are never met by Target or the Riddle: they wait for a game that reaches them. Proposed, fifty numbers up to 999, each for a story that can be sourced, listed in Open 8; measured (`tools/measure/notebook.py`), they end §4.9's share of the games.

### 6.5 The grids and the problems

Generated by scripts in `tools/`, frozen as files, each solved again by a test.

**Slide's six files** (Phase 4): `tools/make_slide.py` (Python's standard library, §4.10's rules on `tools/measure/slide_pool.py`'s board of sixteen 4-bit exponents) writes them into `:core:domain`'s resources, `slide/problems-1.txt` to `-3.txt` and `slide/quotients-1.txt` to `-3.txt`, **a thousand lines each** (two years and nine months of days before a day's comes back; free ones meet them in their own order). A line a problem: the start's sixteen cells, the tiles to come, the goal, N and its way (`2 0 0 4 … 0 | 2 2 4 2 2 2 | 64 | 5 | lurdl`); a line a board: its sixteen cells, its fewest and its way. From fixed seeds, the same lines at every run. A thousand advanced Problems take about three hours on one core (`slide_pool.py`), so `--jobs` spreads them over the machine's cores; it is run by hand, once, never by the build, and CI runs no `--check` of it: a test checks what it wrote. **`SlideFilesTest`** reads every line, plays every way to its goal (a board to empty), searches each for a way shorter (none), and pins each file's count, first line and checksum against `tools/reference/slide.py`. `Problems` and `Quotients` (`:core:domain`, `slide/`) read a file once, at the first ask, off the main thread, as the base pool is computed.

**The Lattice's seven files** (Phase 5): `tools/make_lattice.py` (Python's standard library, §4.11's rules as `tools/measure/lattice_pool.py` wrote them) writes `lattice/8.txt`, `6.txt`, `12.txt`, `18.txt`, `24.txt`, `30.txt` and `36.txt` into `:core:domain`'s resources, **780 lines in all**, some 50 KB. A line a grid, in the ladder's order: the level, the solution (a digit a cell, the divisor's place), the given cells or `-` (`2 0312… 7 22`). Every grid is drawn from its own fixed seed (`lattice-12-2-17`), so the same lines come at every run and whatever the processes. It takes half a minute of one core, so unlike Slide's it is checked by CI, `--check`, beside the sounds'. **`LatticeFilesTest`** solves every line twice, by the app's `Reasoner` at its level and by a second solver that only counts, and pins each file's count, first line and checksum against `tools/reference/lattice.py`, and with them the help followed through every grid, number for number and reason for reason. `LatticeGrids` (`:core:domain`, `lattice/`) reads a file once, at the first ask, off the main thread. **Until 1.0.0 a file may be made again**, for the levels to be calibrated (§4.11), its version saying so in `CHANGELOG.md`: a game begun keeps its own grid, and a place solved stays solved.

### 6.6 The sounds (Phase 3)

Made from code by `tools/make_sounds.py`, the twin's rule (§1): Python's standard library only, the same bytes at every run (`--check` fails if a rebuild would write others), no third-party audio and no licence to carry; 22,050 Hz, 16-bit mono WAV in `:core:designsystem`'s `res/raw` (`sound_<name>.wav`), a few kilobytes each, never edited by hand. Soft and short, a wooden instrument and a bell rather than a buzzer, on the twin's pentatonic scale around C5, so that the two apps sound like one family's. **Ten**, eight of Phase 3 (Open 64) and Slide's two (Open 73):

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

A game lost has none: its end card says it. `join` is one file, played at the rate of its note (`SlideNote`): ten notes up the pentatonic scale, from a 4's to a 2048's, a tile past it one higher still; it is heard as the two meet, 110 ms after the brush. In Slide a goal made (the 256, a Problem, an empty board) is the `win`, a milestone the `milestone`, a push that changes nothing is silent (a nudge and the touch's rejection say it). Played by `GameSounds` (`:core:designsystem`, `sound/`, beside its files: `SoundPool` with the game's audio usage) while a game page is started, released when it stops (§9); silent when the phone is on silent or vibrate, read at each sound; Settings' switch turns them all off (§7.22).

**The Lattice brings no sound of its own** (Phase 5, Open 98): `key` for a cell chosen, a number set, a note; `refusal` for a number that clashes; `clue` as the help or a Check speaks; `win` for a grid solved; `milestone`. It is the slow game: what is heard is the hand, and the end.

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

**The Lattice's cells** (Phase 5; Open 97) are pieces too: a number given, the ink blue tile standing on its edge, as a number to play with; an open cell, the board's quiet ground (`surfaceContainerLowest`, on a board of `surfaceContainerHighest` as Slide's), its number in the page's ink, no edge; the cell chosen, the amber, lifted by its edge; the chosen cell's row and column 55% of the way from the cell's ground to the board's, in either dress; every cell with the chosen number, a ring of 2 dp in the page's ink, white on a given tile; a clash, the error's ink on the number, a stroke under it and a dashed ring, so that it is never colour alone, and its border's sign drawn heavier, or where there is no sign a short dashed line in its place. **The error's ink follows its ground**: the dress's `error` on an open cell, `#FFB4AB` on the ink blue (6.3:1), `#8C1D18` on the amber (5.1:1). **The cells a help names** (Open 103), two or three that share their numbers: a dotted ring in the page's ink, until the next move. **The signs** are in the page's ink, a tip 22% of the cell high standing in the space between the two cells; one whose two numbers respect it fades to 35%. The pavone is on none of them. `ContrastTest` pins the numerals at 4.5:1 and the signs at 3:1.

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
- TalkBack is told, by the page's voice: a step ("7 times 8 makes 56"), a step undone ("Undone: 7 times 8 makes 56.") and a start again ("Back to the start."), a refusal, the help, the table's one number left, an attempt and its direction with the clue it brought ("50: the number is lower. New clue: It is even."), a lesson of the first games after the move it follows and once a page, the question before a free game is left, how the game ended ("That's the number.", "The target was 176.", "It was 924."), then the milestone it reached; and, on the other pages, what a lens says of the hundred and a number looked for and not met (§7.16), what a copy came to (§7.18). **The voice** (Phase 3, step 7; §15, «Phase 3, step 7: TalkBack, and version 0.30.0»): polite live regions on three 1 dp nodes that stay, **side by side** (Phase 4, step 7: one on the other, the phone gave TalkBack the last alone, since Compose leaves out a node lying whole under others), a sentence at a time, each to the next node in turn while the others fall silent, a look of the phone's (200 ms) given to each, and the first after one look of silence; the phone sends a node's words as they are when it looks, every 100 ms, and TalkBack does not speak a node that appears with its words, so every sentence is a change of a node it has seen, and the same sentence twice is heard twice. Nothing that appears with the end (its line, a milestone's note, the question) is a live region. The keypad's number typed is its own live region, read back as a text field's, silent when an attempt empties it.
- What is written with a sign is read with a word: the help ("Try 25 plus 6."), a division refused ("25 divided by 6 is not a whole number."), a product of factors ("2 times 2 times 11", `card_times`: "per", "por"), the card's facts and its note ("A square: 12 times 12.", "55 plus 89, the two before it", `signsRead()`; Phase 4, step 7), the divisors as a list ("1, 2, 4, 8"); a choice of a number or a crossing out is said by the label of the node touched, which TalkBack has in its focus.
- The steps and the clues are lists TalkBack reads one line at a time; the target and the range are read with the page's heading.
- **What is chosen says so, what is not says nothing** (Phase 5, step 7): a button that tells the phone it is not selected has "not selected" read before its words, at every cell of a board, every day of the calendar, every number met in the Notebook. Only the one chosen carries the state; one of a choice (a level, a number of the ladder) says both. `assertAccessible()` fails on a button that says it is not.
- **Nothing with words lies whole under others**: such a node is on the page for the eye and not for TalkBack. `assertAccessible()` asks the page's view for every node with words, as TalkBack does, and fails on one it does not give (Phase 4, step 7).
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

**A date inside a sentence** comes with its article, as one piece (`onDate()`, `sinceDate()` in `:core:designsystem`'s `words/`; Phase 6, step 6): "on 9 January", "il 9 gennaio", "el 9 de enero"; "since", "dal", "desde el". Italian elides it before the 8th and the 11th, "l'8 gennaio", "dall'11 gennaio", so those two days have strings of their own.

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
3. **The other games** (Phase 6; Open 105; on its board): **Slide and the Lattice right under today's card**, in one card; until 0.50.0 each had its own, the last two of six (Open 67 and 93). Its line, "Other games", in the `eyebrow` role, then two rows as today's (64 dp at least, the whole row the target, a chevron): a picture of 44 dp drawn with the game's own colours (Slide's board of four with three tiles; four of the Lattice's cells with their signs, as 1, 2 over 3, 4 stand), passed over by TalkBack; the game's name (`titleMedium`) over a quiet line; at its end how it stands, quiet too until something is played. **Slide's** is one count of its day's seven, "Today 3 of 7", a puzzle counted once it is over, its way seen too (Open 83), Make the 256 once it is over; its parts are on its own page; before the first daily there is no count. **The Lattice's**: "Under way" with a grid under way (one opened with no move is not), else "31 of 780", and "780 grids" before the first is solved. The two rows are always drawn: there is always a classic to play, and the ladder has no day. At a large text size the standing goes under the name, and so does Spanish's "780 cuadrículas" on a 360 dp phone. Measured on the board, 360 dp wide: Slide's card began at 1 872 dp and the Lattice's at 2 096 of a page of 2 336; the new card begins at 678, and the page is 230 dp shorter. The daily stays the first thing seen, and the one button in the pavone. TalkBack hears a row as one sentence, its count in words: "Slide, Tiles to push. Today, 3 games of 7 played.", "Lattice, Divisors in a grid. 31 grids solved of 780."
4. **The calendar** (§7.12), its own card.
5. **Free play**, its own card: its line in the `eyebrow` role, one sentence ("As many as you like, at the level you choose."); the two games as two segments; the chosen game's three levels as three choice rows, each its name and its line, the level kept in the settings at a touch (it is the daily's level too, Open 37); then the button: "Play", or, with a free game of the kind under way, its sentence ("One is under way, at Base: 2 of 5 attempts used." / "…: 3 steps made."), "Take it up" first and "A new one, at Advanced" under it. The game shown first is the one with a free game under way, else the kind of the latest free game, else Target; the one chosen is kept across a game.
6. **The Notebook** (Phase 2), its own card, drawn only once a number is in it (no dead door): its line, "Notebook", in the `eyebrow` role; "14 numbers met, each with its card."; the number met last as a tile with its standing ("144 · Found"), and the ink button "Open the notebook", which opens it on that number (§7.16).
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
| The other games (Phase 6) | Other games · Tiles to push · Today %1$d of %2$d · Divisors in a grid · Under way · %1$s of %2$s · %s grids | Altri giochi · Tessere da spingere · Oggi %1$d su %2$d · Divisori in griglia · In corso · %1$s su %2$s · %s griglie | Otros juegos · Fichas que empujar · Hoy %1$d de %2$d · Divisores en cuadrícula · En curso · %1$s de %2$s · %s cuadrículas |
| The other games, read (Phase 6) | Today, %1$d game / games of %2$d played · %1$d grid / grids solved of %2$d | Oggi, %1$d partita giocata / partite giocate su %2$d · %1$d griglia completata / griglie completate su %2$d | Hoy, %1$d partida jugada / partidas jugadas de %2$d · %1$d cuadrícula completada / cuadrículas completadas de %2$d |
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
| Triangular (the sum whole up to 4: 1 + 2 + 3; Phase 5, step 7) | Triangular: 1 + 2 + … + %s. | Triangolare: 1 + 2 + … + %s. | Triangular: 1 + 2 + … + %s. |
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
| The history | Met once, %2$s. / Met %1$d times %2$s. · Found: %d · With help: %d · Missed: %d | Incontrato una volta, %2$s. / Incontrato %1$d volte %2$s. · Trovato: %d · Con aiuto: %d · Mancato: %d | Visto una vez, %2$s. / Visto %1$d veces %2$s. · Encontrado: %d · Con ayuda: %d · Fallado: %d (the date with its article, §7.9) |
| The start page's card | Notebook · %d number met, with its card. / %d numbers met, each with its card. · Open the notebook | Quaderno · %d numero incontrato, con la sua scheda. / %d numeri incontrati, ognuno con la sua scheda. · Apri il quaderno | Cuaderno · %d número visto, con su ficha. / %d números vistos, cada uno con su ficha. · Abrir el cuaderno |

**The Lattice's numbers stay out of the Notebook** (Phase 6; Open 108; Open 93, read again with the app whole: a Lattice's number is given, not found; they are always the same seven; and Slide's stay out too), and **a door joins the two**: under the card of an opened number that is one of the ladder's seven, a row on the card's ground (64 dp at least, the whole row the target, 8 dp under the card), its title and how many of its grids are solved, with a chevron, that opens the Lattice's page on that number, as if it had been touched there (§7.27). It comes and goes with the card. Back from the grids is the Notebook, on that card. The other way there is a bridge already: every grid ends on its number's card.

| What | English | Italian | Spanish |
|---|---|---|---|
| The door | The grids of %1$d, in Lattice · %1$d of %2$d solved | Le griglie del %1$d, in Reticolo (dell'8) · %1$d completata / completate su %2$d | Las cuadrículas del %1$d, en Retículo · %1$d completada / completadas de %2$d |

### 7.17 The progress page (Phase 2)

`:feature:progress`, reached from the streaks at today's card's foot (§7.11). One column that scrolls, the twin's order:

- **The top bar**: back, "Your progress".
- **The streaks**, a card: "Days in a row", then Target and Riddle side by side, each its name, its current streak large (`heroNumber`'s smaller step, a 0 quiet) and under it "longest 12" (§4.8).
- **The statistics**, a card: the two games as two segments and the three levels as three, the player's level of the game chosen first (both kept in the page's saved state). Then, for that game at that level (§4.8): the sentence ("Target, Intermediate: 31 numbers found out of 40."); the share large, "78%", over "of the numbers found"; "Of them, 25 of the day and 15 free.", only when the level has games of both kinds (step 3's board); the distribution, "Built in" (Target) or "Found in" (Riddle), a row each from the level's fewest to its most and "Not found", each its label tile, a bar drawn against the longest, its count of games, the latest game's row lit (the ink blue: on this page, as on the board, the blue says found); Target's "Counted apart": "With help: 4 · On a shortest way: 18". Nothing played at that level: the rows empty and "Nothing played at this level yet."; nothing played at all: "Nothing played yet. Your statistics gather here, one game after another.".
- **The milestones**, a card, the twin's: its sentence ("2 of 5 reached. They stay for good."), then a row each, in §4.8's order: a 40 dp badge (the ink blue tile with a check when reached, an empty outline else), the name, the line, then "Reached on 14 January", or how near: a few tiles filled up to the count when the target is 7 or less (the ink blue filled, an outline to come), past it a thin line, the ink blue on the keys' ground, and "3 of 7"; "Not yet" for a target of 1.
- **Slide** (Phase 4; Open 71): the statistics' segments are the three games; with Slide chosen, its four modes in one block of two rows of two (Classic and Make the 256, Problems and Quotients; Open 80), each name whole and of one size, and, for the last two, the three levels; then its records (§4.10) in the same frame, a sentence, a share large where there is one, and the rows: the classic's "Reached" (128 or less, 256, 512, 1024, 2048 or more) with its games, its best score and highest tile; Make the 256's days played, made and missed and its fewest moves; a Problem's level "In the fewest", "One more", "Way seen"; a Quotients level "In the fewest", "One more", "Two or more", "Way seen". A row carries its name in words, not a label tile. The streaks' card stays the two daily games' (Open 69); the milestones' card lists Slide's six after the five.
  - **As built** (Phase 4's step 6): the classic's record is what it says large ("7,156", "points, the best score"), a longer score stepping down to stay whole; Make the 256 its days made; the Problems and Quotients the share **in the fewest moves**. The page opens on Target, and Slide on the classic; a level chosen stays as the game or the mode changes, and until one is, each mode shows the player's (§4.10). The rows' words have a column of 96 sp, and stand over their bars past 1.3 times the text size. The classic and Make the 256 with nothing played say "No game yet.", a level "Nothing played at this level yet.". Another mode's rows fade in, since they count something else; a level's change in place. A tile's milestone is as near as the highest tile made, by a classic still under way too, once it unlocked one; its line is filled in doublings, and its words say that tile, "Highest tile 512", or "Not yet" before any (Open 85).
- **The Lattice** (Phase 5; Open 96), the fourth game, so the games' segments are a block of two rows of two (`SegmentsBlock`, as Slide's modes): no level to choose; the sentence ("31 grids solved, of the ladder's 780."); the number large, "31", over "grids solved"; a row a number, in the ladder's order, its label tile the number, its bar the share of its own grids, "12 of 150", the latest's lit; "Counted apart": "Without help: 24". Its three milestones after Slide's six.
  - **As built** (Phase 5's step 6): the page still opens on Target. A number's bar is drawn against its own grids, never the longest row's, so every bar has the same room, the widest count's words left to it; a bar shorter than the sliver a row with none keeps is that sliver, and its words tell the two apart. With no grid solved the rows stand empty under "No grid solved yet.", with no number large and nothing counted apart. Past 1.3 times the text size the words stand under their bar. TalkBack reads "Number 12: 12 grids solved of 150. Your latest game.". The four games' block is on the page whatever game is shown. The milestones are fourteen.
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
| Milestones | Milestones · None reached yet. Each one stays, once it is. · %1$d of %2$d reached. It stays for good. / They stay for good. · Reached %1$s (the date with its article, §7.9) · %1$d of %2$d · Not yet | Traguardi · Nessuno ancora. Ognuno resta, una volta raggiunto. · %1$d su %2$d raggiunto. Resta per sempre. / raggiunti. Restano per sempre. · Raggiunto %1$s · %1$d su %2$d · Non ancora | Hitos · Aún ninguno. Cada uno se queda, una vez alcanzado. · %1$d de %2$d alcanzado. Se queda para siempre. / alcanzados. Se quedan para siempre. · Alcanzado %1$s · %1$d de %2$d · Todavía no |
| Seven in a row | Seven in a row · A game won on its own day, seven days running. | Sette di fila · Una partita vinta nel suo giorno, sette giorni di fila. | Siete seguidos · Una partida ganada en su día, siete días seguidos. |
| Both in a day | Both in a day · Target and Riddle won on the same day. | Tutti e due in un giorno · Bersaglio e Indovinello vinti nello stesso giorno. | Los dos en un día · Diana y Adivinanza ganadas el mismo día. |
| The whole day | The whole day · All six of a day won: both games, every level. | Il giorno intero · Tutte e sei le partite di un giorno vinte: i due giochi, ogni livello. | El día entero · Las seis partidas de un día ganadas: los dos juegos, cada nivel. |
| Ninety numbers | Ninety numbers · Ninety numbers met, kept in your notebook. | Novanta numeri · Novanta numeri incontrati, tenuti nel tuo quaderno. | Noventa números · Noventa números vistos, guardados en tu cuaderno. |
| The shortest way | The shortest way · An advanced Target built on a shortest way, without help. | La via più corta · Un Bersaglio avanzato costruito sulla via più corta, senza aiuto. | El camino más corto · Una Diana avanzada construida por el camino más corto, sin ayuda. |
| On the end card | Milestone (the eyebrow; its line the milestone's) | Traguardo | Hito |
| Slide's statistics (Phase 4) | Slide · Classic · Make the 256 · Problems · Quotients · one game / %d games · Best score %s · Highest tile %s · Reached · 128 or less · 2048 or more · Days played %d · Made %d · Missed %d · Fewest moves %d · Solved %1$d of %2$d · In the fewest · One more · Two or more · Way seen | Scorri · Classica · Fai il 256 · Problemi · Quozienti · una partita / %d partite · Record %s · Tessera più alta %s · Raggiunta · 128 o meno · 2048 o più · Giorni giocati %d · Fatti %d · Mancati %d · Meno mosse %d · Risolti %1$d su %2$d · Nel minimo · Una in più · Due o più · Soluzione vista | Desliza · Clásica · Haz el 256 · Problemas · Cocientes · una partida / %d partidas · Récord %s · Ficha más alta %s · Alcanzada · 128 o menos · 2048 o más · Días jugados %d · Hechos %d · Fallados %d · Menos movimientos %d · Resueltos %1$d de %2$d · En el mínimo · Uno más · Dos o más · Solución vista |
| Slide's milestones (Phase 4) | The first 256 · A 256 made, in the classic or the day's game. · The first 512 · A 512 made. · The first 1024 · A 1024 made. · The first 2048 · The summit: a 2048 made. · Perfect shot · An advanced Problem solved in its fewest moves. · Clean sweep · An advanced Quotients board emptied in its fewest moves. | Il primo 256 · Un 256 fatto, nella classica o nella partita del giorno. · Il primo 512 · Un 512 fatto. · Il primo 1024 · Un 1024 fatto. · Il primo 2048 · La vetta: un 2048 fatto. · Colpo perfetto · Un Problema avanzato risolto nel minimo di mosse. · Tavola pulita · Una tavola avanzata di Quozienti svuotata nel minimo di mosse. | El primer 256 · Un 256 hecho, en la clásica o en la partida del día. · El primer 512 · Un 512 hecho. · El primer 1024 · Un 1024 hecho. · El primer 2048 · La cima: un 2048 hecho. · Tiro perfecto · Un Problema avanzado resuelto en el mínimo de movimientos. · Tablero limpio · Un tablero avanzado de Cocientes vaciado en el mínimo de movimientos. |
| Your data's card | Your data · Your games and your milestones, copied to a file to keep, or brought back from one. · Open your data | I tuoi dati · Le tue partite e i tuoi traguardi, copiati in un file da tenere, o ripresi da uno. · Apri i tuoi dati | Tus datos · Tus partidas y tus hitos, copiados en un archivo para guardar, o recuperados de uno. · Abrir tus datos |

**The Lattice's words** (Phase 5):

| What | English | Italian | Spanish |
|---|---|---|---|
| The sentence, the figure | One grid solved, of the ladder's %2$d. / %1$d grids solved, of the ladder's %2$d. · grid solved / grids solved | Una griglia completata, delle %2$d della scala. / %1$d griglie completate, delle %2$d della scala. · griglia completata / griglie completate | Una cuadrícula completada, de las %2$d de la escalera. / %1$d cuadrículas completadas, de las %2$d de la escalera. · cuadrícula completada / cuadrículas completadas |
| The rows | %1$d of %2$d · Without help: %d · No grid solved yet. | %1$d su %2$d · Senza aiuto: %d · Ancora nessuna griglia completata. | %1$d de %2$d · Sin ayuda: %d · Aún ninguna cuadrícula completada. |
| A row, read | Number %1$d: one grid solved of %3$d. / %2$d grids solved of %3$d. | Numero %1$d: una griglia completata su %3$d. / %2$d griglie completate su %3$d. | Número %1$d: una cuadrícula completada de %3$d. / %2$d cuadrículas completadas de %3$d. |
| Every shape | Every shape · A grid solved for each of the seven numbers. | Ogni forma · Una griglia completata per ognuno dei sette numeri. | Todas las formas · Una cuadrícula completada de cada uno de los siete números. |
| The great lattice | The great lattice · An advanced grid of 36 solved without help. | Il grande reticolo · Una griglia avanzata del 36 completata senza aiuto. | El gran retículo · Una cuadrícula avanzada del 36 completada sin ayuda. |
| A hundred grids | A hundred grids · A hundred grids solved. | Cento griglie · Cento griglie completate. | Cien cuadrículas · Cien cuadrículas completadas. |

**Slide's words** (Phase 4's step 6):

| What | English | Italian | Spanish |
|---|---|---|---|
| The classic | Classic: one game. / Classic: %d games. · points, the best score · Highest tile %s · Reached · 128 or less · 2048 or more | Classica: una partita. / Classica: %d partite. · punti, il record · Tessera più alta %s · Raggiunta · 128 o meno · 2048 o più | Clásica: una partida. / Clásica: %d partidas. · puntos, el récord · Ficha más alta %s · Alcanzada · 128 o menos · 2048 o más |
| Make the 256 | Make the 256: made on %d days out of %d. · of the days played · Made · Missed · Fewest moves: %d | Fai il 256: fatto in %d giorni su %d. · dei giorni giocati · Fatti · Mancati · Meno mosse: %d | Haz el 256: hecho en %d días de %d. · de los días jugados · Hechos · Fallados · Menos movimientos: %d |
| Problems, Quotients | Problems, Intermediate: %d solved out of %d. · Quotients, Intermediate: %d boards emptied out of %d. · in the fewest moves · In the fewest · One more · Two or more · Way seen | Problemi, Intermedio: risolti %d su %d. · Quozienti, Intermedio: %d tavole svuotate su %d. · nel minimo di mosse · Nel minimo · Una in più · Due o più · Soluzione vista | Problemas, Intermedio: %d resueltos de %d. · Cocientes, Intermedio: %d tableros vaciados de %d. · en el mínimo de movimientos · En el mínimo · Uno más · Dos o más · Solución vista |
| Nothing yet | No game yet. | Ancora nessuna partita. | Aún ninguna partida. |

### 7.18 Your data (Phase 2; Open 51)

**`:feature:settings` comes with its first page** (`data/`), the twin's Your data, reached from the progress page; Phase 3's settings page gives it a second door. Its sentence, then "On this phone" with what it holds ("31 games played, 24 numbers in the notebook, 2 milestones", a locale's list); the games played count Slide's counted ones too (Phase 4), and the Lattice's solved grids (Phase 5), so a phone whose games over are all Slide's is never told that nothing is lost (nor one with games under way alone: Open 77); **"Keep a copy"**, its line and "Save a copy" (the Storage Access Framework's create, `application/json`, the name of §4.15); **"Bring one back"**, its line and "Open a copy" (its open). A copy read is checked whole (§4.15); a good one is asked about in a dialog that says what it holds, from when, and what it takes the place of ("This phone holds nothing yet: nothing is lost." only when it holds no game at all, over or under way; with games under way alone, "It will take the place of the game under way on this phone.": Open 77, built by Phase 4's step 6); "Bring it back" restores, "Not now" leaves everything. While it works, a line says so; at its end, what happened, or why not, with nothing changed. No permission: the system's picker hands the file over.

**Nothing is said before it is counted** (Phase 6, step 6): the page is drawn once what the phone holds has been read, as every other page waits for its own; until then it said "No game played yet." for a moment, to a phone full of games.

**The games under way, as built** (Phase 4's step 6): any game with a move made, the guided one and a practice among them, since a restore takes them all; one opened and never played still waits, and is not counted. With games over, the question is as it was: what the phone holds. With none over, the games under way are said wherever the page says what is held, on this phone, in a copy and once it is back ("one game under way", Open 84); a classic still under way may have unlocked its 256 already, and then the question lists both ("one game under way, one milestone").

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Your data · That's The Number sends nothing: no account, no server. Your games stay on this phone, in Android's own backup when it is on, and in any copy you save. | I tuoi dati · That's The Number non invia nulla: nessun account, nessun server. Le tue partite restano su questo telefono, nel backup di Android quando è attivo, e in ogni copia che salvi. | Tus datos · That's The Number no envía nada: ni cuenta ni servidor. Tus partidas se quedan en este teléfono, en la copia de seguridad de Android cuando está activa, y en cada copia que guardes. |
| What it holds | On this phone · one game played / %d games played · one number in the notebook / %d numbers in the notebook · one milestone / %d milestones | Su questo telefono · una partita giocata / %d partite giocate · un numero nel quaderno / %d numeri nel quaderno · un traguardo / %d traguardi | En este teléfono · una partida jugada / %d partidas jugadas · un número en el cuaderno / %d números en el cuaderno · un hito / %d hitos |
| With no game over (Open 84) | one game under way / %d games under way | una partita in corso / %d partite in corso | una partida en curso / %d partidas en curso |
| Keep a copy | Keep a copy · Your games, your milestones and your choices, in one file you keep where you like. · Save a copy | Tieni una copia · Le tue partite, i traguardi e le tue scelte, in un file che tieni dove vuoi. · Salva una copia | Guarda una copia · Tus partidas, tus hitos y tus preferencias, en un archivo que guardas donde quieras. · Guardar una copia |
| Bring one back | Bring one back · Open a copy saved before. It takes the place of what this phone holds, once you say yes. · Open a copy | Riprendine una · Apri una copia salvata prima. Prende il posto di ciò che c'è su questo telefono, dopo il tuo sì. · Apri una copia | Recupera una · Abre una copia guardada antes. Ocupa el lugar de lo que hay en este teléfono, cuando digas que sí. · Abrir una copia |
| Working | Saving the copy… · Reading the copy… · Bringing it back… | Salvo la copia… · Leggo la copia… · La riprendo… | Guardando la copia… · Leyendo la copia… · Recuperándola… |
| The question | Bring back this copy? · Saved %1$s (the date with its article, §7.9), it holds %2$s. · It will take the place of what this phone holds: %1$s. · This phone holds nothing yet: nothing is lost. · It will take the place of the game under way on this phone. / It will take the place of the %d games under way on this phone. · Bring it back · Not now | Riprendere questa copia? · Salvata %1$s, contiene %2$s. · Prenderà il posto di ciò che c'è su questo telefono: %1$s. · Su questo telefono non c'è ancora nulla: non si perde niente. · Prenderà il posto della partita in corso su questo telefono. / Prenderà il posto delle %d partite in corso su questo telefono. · Riprendila · Non ora | ¿Recuperar esta copia? · Guardada %1$s, contiene %2$s. · Ocupará el lugar de lo que hay en este teléfono: %1$s. · En este teléfono aún no hay nada: no se pierde nada. · Ocupará el lugar de la partida en curso en este teléfono. / Ocupará el lugar de las %d partidas en curso en este teléfono. · Recuperarla · Ahora no |
| Why not | That file is not a copy of That's The Number. · That copy comes from a newer That's The Number. Update the app, then open it again. · That copy is damaged, and cannot be brought back. Nothing was changed. · The copy could not be written there. Try another place. · That file could not be opened. · The copy could not be brought back. Nothing was changed. | Quel file non è una copia di That's The Number. · Quella copia viene da un That's The Number più recente. Aggiorna l'app, poi riaprila. · Quella copia è danneggiata, e non si può riprendere. Non è cambiato nulla. · Non si è potuto scrivere la copia lì. Prova un altro posto. · Quel file non si è potuto aprire. · Non si è potuto riprendere la copia. Non è cambiato nulla. | Ese archivo no es una copia de That's The Number. · Esa copia viene de un That's The Number más reciente. Actualiza la aplicación y vuelve a abrirla. · Esa copia está dañada y no se puede recuperar. No ha cambiado nada. · No se pudo escribir la copia ahí. Prueba otro sitio. · No se pudo abrir ese archivo. · No se pudo recuperar la copia. No ha cambiado nada. |
| Done | Copy saved as %1$s. · The copy is back: %1$s. · Close | Copia salvata come %1$s. · La copia è tornata: %1$s. · Chiudi | Copia guardada como %1$s. · La copia ha vuelto: %1$s. · Cerrar |

### 7.19 Sharing a result (Phase 2; Open 50)

The end card's "Share the result" opens a sheet (the twin's): its title, its line, **the picture as it will be sent**, then "Share the picture" (a PNG in the cache's `shared/`, handed over by a `FileProvider`, `${applicationId}.share`, declared in `:core:designsystem`'s manifest with the sheet and the picture, which every game shares since Phase 4's step 5; it needs no permission) and "Share as text" (§4.16's text, through the system's chooser).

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
| The promises | Two numbers a day · The same for everyone, at three levels. And beside them, unhurried, Slide and Lattice. · Something true about each · Every number found has its card: its factors, what it is, sometimes a story. · Nothing else · No account, no ads. That's The Number sends nothing. | Due numeri al giorno · Uguali per tutti, su tre livelli. E accanto, senza fretta, Scorri e Reticolo. · Qualcosa di vero su ciascuno · Ogni numero trovato ha la sua scheda: i fattori, che cos'è, a volte una storia. · Nient'altro · Nessun account, nessuna pubblicità. That's The Number non invia nulla. | Dos números al día · Los mismos para todos, en tres niveles. Y al lado, sin prisa, Desliza y Retículo. · Algo cierto de cada uno · Cada número encontrado tiene su ficha: sus factores, qué es, a veces una historia. · Nada más · Sin cuenta, sin anuncios. That's The Number no envía nada. |
| The level | Where shall we start? · For the day's two games. Each can be changed later, on its own. | Da dove cominciamo? · Per i due giochi del giorno. Ognuno si potrà cambiare poi, da solo. | ¿Por dónde empezamos? · Para los dos juegos del día. Cada uno se podrá cambiar luego, por separado. |
| The levels' lines | Small numbers and short games: a first step. · The everyday game. · Larger numbers, for a practised hand. | Numeri piccoli e partite brevi: un primo passo. · Il gioco di tutti i giorni. · Numeri più grandi, per una mano esperta. | Números pequeños y partidas cortas: un primer paso. · El juego de todos los días. · Números más grandes, para una mano experta. |
| The first game | Your first game · A Target at the base level. Each rule is said when you meet it. | La tua prima partita · Un Bersaglio al livello base. Ogni regola te la dice quando la incontri. | Tu primera partida · Una Diana en el nivel básico. Cada regla se dice cuando la encuentras. |
| The buttons | Begin · Continue · Play the first game · I know how to play | Cominciamo · Continua · Gioca la prima partita · So già come si gioca | Empezar · Continuar · Jugar la primera partida · Ya sé cómo se juega |

**Reworded in Phase 6** (Open 107): the welcome was written for two games, and said "Nothing else" with two more beside them. The first promise's line names them (a fourth promise does not fit a 360 dp phone; a test holds the welcome whole on one, in the three languages); the level's line says which two games it is for. The guided game stays as it is.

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

**Slide's and the Lattice's** (Phase 6; Open 106; which moment asks for each, §4.17), in the same box, in the rule's place under the board, 10 dp above and below its words where the Riddle's has 12. **Each holds two lines** on a 360 dp phone at the usual text size, in the three languages: so the box is as tall as a rule of three lines, and no page grows past the screen (on the board, a lesson of three lines pushed a Problem's actions below it). The place keeps the room of the tallest lesson due, so the keys do not move. The box moves from `:feature:game` to `:core:designsystem`'s `page/`, since three features share it. The voice tells a lesson as it does the Riddle's, after the move's own sentence, and once.

**As built** (step 3): `LessonBox` and `TellLesson` in `:core:designsystem`'s `page/`. A lesson fades in as it rises a quarter of its height, in its own layer; under reduced motion it only fades. A page too low for its place is not scrolled to a lesson, as it is to a line: a lesson answers no touch. The question hides it, and it is back unsaid; one a line covers comes back unsaid too. Six sentences of the draft took three lines on a 360 dp phone, `MOVES` and `APART` in English and in Spanish, `HELP` in English and `SIGN` in Spanish, and were shortened: the table has them as they are.

| Lesson | English | Italian | Spanish |
|---|---|---|---|
| `SlideLesson.PUSH` | Swipe across the board, or touch an arrow: every tile goes that way. | Scorri il dito sulla tavola, o tocca una freccia: tutte le tessere vanno da quella parte. | Desliza el dedo por el tablero, o toca una flecha: todas las fichas van hacia ese lado. |
| `SlideLesson.JOIN` | Two equal ones that meet become their sum. Then a new one enters. | Due uguali che si incontrano diventano la loro somma. Poi ne entra una nuova. | Dos iguales que se encuentran se vuelven su suma. Luego entra una nueva. |
| `SlideLesson.ENTERS` | The next tile is the ringed one. The amber arrows say where it enters. | La prossima tessera è quella cerchiata. Le frecce in ambra dicono dove entra. | La próxima ficha es la rodeada. Las flechas ámbar dicen dónde entra. |
| `SlideLesson.MOVES` | You have one move more than the fewest. Undo as often as you like, and try again. | Hai una mossa in più del minimo. Annulla quanto vuoi: prova, torna indietro, riprova. | Tienes un movimiento más que el mínimo. Deshaz cuanto quieras y vuelve a probar. |
| `SlideLesson.PAIR` | Two equal ones vanish; if one divides the other, the quotient is left: 15 and 3 make 5. | Due uguali spariscono; se una divide l'altra resta il quoziente: 15 e 3 fanno 5. | Dos iguales desaparecen; si una divide a la otra queda el cociente: 15 y 3 dan 5. |
| `SlideLesson.APART` | Two that do not divide stay side by side. Undo freely: the board is to be emptied. | Due che non si dividono restano accanto. Annulla quanto vuoi: conta svuotare la tavola. | Dos que no se dividen se quedan al lado. Deshaz cuanto quieras hasta vaciar el tablero. |
| `LatticeLesson.CELL` | Touch a cell, then a number. Each stands once in every row and column. | Tocca una casella, poi un numero. In ogni riga e in ogni colonna ciascuno sta una volta sola. | Toca una casilla, luego un número. Cada uno está una sola vez en cada fila y columna. |
| `LatticeLesson.SIGN` | The tip looks at the one that divides. 1 divides them all, and all divide %d: start with those. | La punta guarda chi divide. L'1 divide tutti, e tutti dividono %d: comincia da loro. | La punta mira al que divide. El 1 divide a todos, y todos dividen a %d: empieza por ahí. |
| `LatticeLesson.SILENT` | Where there is no sign, neither divides the other: 2 and 3, for example. | Dove non c'è segno, nessuno dei due divide l'altro: 2 e 3, per esempio. | Donde no hay signo, ninguno divide al otro: 2 y 3, por ejemplo. |
| `LatticeLesson.HELP` | Stuck? Help says where the next number goes, and why. A mistake costs nothing. | Se ti fermi, Aiuto dice dove va il prossimo numero, e perché. Un errore non costa nulla. | Si te atascas, Ayuda dice dónde va el próximo número, y por qué. Un error no cuesta nada. |
| `LatticeLesson.NOTE` | A note is a reminder for you: the numbers still possible in a cell. | Una nota è un promemoria per te: i numeri ancora possibili in una casella. | Una nota es un recordatorio para ti: los números aún posibles en una casilla. |
| `LatticeLesson.SIGN`, read | Each cell says which neighbour divides which. 1 divides them all, and all divide %d: start with those. | Ogni casella dice chi divide chi, tra lei e le vicine. L'1 divide tutti, e tutti dividono %d: comincia da loro. | Cada casilla dice quién divide a quién, entre ella y las vecinas. El 1 divide a todos, y todos dividen a %d: empieza por ellos. |
| `SlideLesson.ENTERS`, read | The next tile is the first of those coming. A cell says when it would enter there. | La prossima tessera è la prima di quelle in arrivo. Una casella dice quando entrerebbe lì. | La próxima ficha es la primera de las que llegan. Una casilla dice cuándo entraría allí. |

### 7.22 Settings (Phase 3)

`:feature:settings`' page (Phase 2 brought its first page, Your data, Open 51), the twin's in its order and its parts (`SettingsSection`, a row's title and its line under it, `TextRow`, `LinkRow` with the arrow that leaves the app). **Its door**: the settings icon in the start page's upper corner, above the name, so the name keeps the page's middle (`GameIcons.Settings`, 48 dp, "Settings" to TalkBack), as the twin's (seen on step 3's board); Your data keeps its door from the progress page and gains this one. The sections arrive one step after another as the page opens (the twin's `arrive`), at rest under reduced motion. Top to bottom:

1. **How to play** (§7.23), the first card.
2. **The games**: each game's name with its three levels as `ChoiceSegments`, the player's chosen; the line under them. The same setting the game page and free play keep (Open 37). **Phase 4** adds two rows, Slide's Problems and Quotients, each with its three levels, the same setting Slide's page keeps (§4.10); the first is titled "Slide's Problems" («Problemi di Scorri», «Problemas de Desliza»), since "Problems" alone, among the games, would not say whose; Quotients says itself. **Phase 5** adds "The Lattice's notes", two segments, "By hand" and "By the app", its line under it (§4.11), the same setting the Lattice's page keeps (§7.27). It is the last, after the levels' line, which now closes the four rows it speaks of and not the group.
3. **Home screen** (§8; from step 6): "Add the card", which asks the launcher to place it; once one is placed, "The card is on your home screen"; where the launcher takes no request, how to add it by hand.
4. **Language of the app**: the section's name; in it one row, titled with the language the app speaks now ("Italiano"), as the twin's, that opens the system's per-app language page (`ACTION_APP_LOCALE_SETTINGS`), its line saying the phone keeps the choice.
5. **Sound and touch**: "Sounds" and "Vibration", switches; "Motion", three segments, as the phone, less, full, its line saying what the phone asks for now. "As the phone" stands on two lines in its segment on a 360 dp phone, here and in the theme's, as on the twin's: kept so, the name whole (Open 66), the names on one line beside it in the middle of the track (Open 86).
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
| The Lattice's notes (Phase 5) | The Lattice's notes · By hand · By the app · The app writes in each cell what the numbers placed and the signs leave it. | Le note di Reticolo · A mano · Dall'app · L'app scrive in ogni casella ciò che i numeri messi e i segni le lasciano. | Las notas de Retículo · A mano · Por la app · La app escribe en cada casilla lo que le dejan los números puestos y los signos. |
| The games | The games · The level today's game opens at, and free play's. | I giochi · Il livello a cui si apre la partita di oggi, e quello del gioco libero. | Los juegos · El nivel en que se abre la partida de hoy, y el del juego libre. |
| Home screen | Home screen · Add the card · Today's numbers, done and still to play, and your streaks, on your home screen. · The card is on your home screen · Hold it there to choose what it stands on. · Today's numbers, on the home screen · Add it from the home screen's widgets: hold an empty spot, then Widgets. | Schermata Home · Aggiungi la scheda · I numeri di oggi, fatti e da giocare, e le tue serie, nella schermata Home. · La scheda è nella tua schermata Home · Tienila premuta per scegliere su che cosa sta. · I numeri di oggi, nella schermata Home · Aggiungila dai widget della schermata Home: tieni premuto uno spazio vuoto, poi Widget. | Pantalla de inicio · Añadir la tarjeta · Los números de hoy, hechos y por jugar, y tus rachas, en tu pantalla de inicio. · La tarjeta está en tu pantalla de inicio · Mantenla pulsada para elegir sobre qué está. · Los números de hoy, en la pantalla de inicio · Añádela desde los widgets de la pantalla de inicio: mantén pulsado un espacio vacío y luego Widgets. |
| Language | Language of the app · Every page speaks it. Your phone's language settings keep the choice. | Lingua dell'app · La parlano tutte le pagine. La scelta resta nelle impostazioni di lingua del telefono. | Idioma de la app · Lo hablan todas las páginas. La elección queda en los ajustes de idioma del teléfono. |
| Sound and touch | Sound and touch · Sounds · Short and soft, while you play. Silent whenever your phone is. · Vibration · A light touch under each number and key. It follows your phone's touch feedback. | Suono e tatto · Suoni · Brevi e morbidi, mentre giochi. Tacciono quando tace il telefono. · Vibrazione · Un tocco leggero sotto ogni numero e tasto. Segue il feedback tattile del telefono. | Sonido y tacto · Sonidos · Breves y suaves, mientras juegas. Callan cuando calla el teléfono. · Vibración · Un toque ligero bajo cada número y tecla. Sigue la respuesta táctil del teléfono. |
| Motion | Motion · As the phone · Less · Full · Less motion turns every movement into a fade. %1$s · Your phone asks for full motion now. · Your phone asks for less motion now. | Movimento · Come il telefono · Meno · Pieno · Con meno movimento ogni animazione diventa una dissolvenza. %1$s · Ora il telefono chiede il movimento pieno. · Ora il telefono chiede meno movimento. | Movimiento · Como el teléfono · Menos · Completo · Con menos movimiento, cada animación se vuelve un fundido. %1$s · Ahora el teléfono pide movimiento completo. · Ahora el teléfono pide menos movimiento. |
| Appearance | Appearance · Theme · As the phone · Light · Dark · Dress · The pages' colours. The numbers' are always the game's. · Paper · Warm paper, amber · Vivid · Daylight white, azure · Typeface · Round and open, the family's own. · Crisp and even, made for screens. · Your phone's · Whatever face your phone uses. | Aspetto · Tema · Come il telefono · Chiaro · Scuro · Veste · I colori delle pagine. Quelli dei numeri sono sempre del gioco. · Carta · Carta calda, ambra · Vivida · Bianco luce, azzurro · Carattere · Tondo e aperto, quello della famiglia. · Nitido e regolare, fatto per gli schermi. · Del telefono · Quello che usa il tuo telefono. | Apariencia · Tema · Como el teléfono · Claro · Oscuro · Vestido · Los colores de las páginas. Los de los números son siempre del juego. · Papel · Papel cálido, ámbar · Vivo · Blanco luz, azul · Tipografía · Redonda y abierta, la de la familia. · Nítida y regular, hecha para pantallas. · La del teléfono · La que usa tu teléfono. |
| Copies | Copies · Your data · Save a copy of your games, or bring one back. | Copie · I tuoi dati · Salva una copia delle tue partite, o riprendine una. | Copias · Tus datos · Guarda una copia de tus partidas, o recupera una. |
| About | About · That's The Number sends nothing. A copy of your games leaves this phone only when you save one, or when Android's own backup takes it. · Version · Developer · Copyright · Licence · GPL-3.0 or later: free to use, study, change and share, with no warranty. · Source code · Free software, on GitHub. | Informazioni · That's The Number non invia nulla. Una copia delle tue partite lascia il telefono solo se la salvi tu, o se la prende il backup di Android. · Versione · Sviluppo · Copyright · Licenza · GPL-3.0 o successiva: libera di usare, studiare, modificare e condividere, senza garanzia. · Codice sorgente · Software libero, su GitHub. | Información · That's The Number no envía nada. Una copia de tus partidas sale del teléfono solo si la guardas tú, o si la toma la copia de seguridad de Android. · Versión · Desarrollo · Copyright · Licencia · GPL-3.0 o posterior: libre de usar, estudiar, modificar y compartir, sin garantía. · Código fuente · Software libre, en GitHub. |
| Credits | Credits · Typefaces · Google Sans and Inter, under the SIL Open Font License. · The notes · Each written from a source, named beside it in the source code. · Licences and sources · Every library and typeface with its version and its licence, as each one asks. | Riconoscimenti · Caratteri · Google Sans e Inter, con la SIL Open Font License. · Le note · Ognuna scritta da una fonte, citata accanto a lei nel codice sorgente. · Licenze e fonti · Ogni libreria e carattere con la sua versione e la sua licenza, come ciascuno chiede. | Reconocimientos · Tipografías · Google Sans e Inter, con la SIL Open Font License. · Las notas · Cada una escrita a partir de una fuente, citada junto a ella en el código fuente. · Licencias y fuentes · Cada biblioteca y tipografía con su versión y su licencia, como pide cada una. |

`Callback Dev`, `© 2026 Fiorenzo Brioni` and the typefaces' names are `translatable="false"`, as the twin's.

### 7.23 How to play (Phase 3; Open 62)

Settings' first card, for whoever comes back after a while and wants the rules again (the twin's first answer to its own question, a short card and no guide). Its title, then a part a game: the game's name (`titleMedium`), two lines, and a small picture drawn with the game's own pieces, at rest and said to TalkBack as an example; then "Play the first game again", a quiet button, which begins the guided game anew or takes up the one under way (§4.17).

- **Target's picture**: the mark's gesture, two tiles, 2 and 3, the × key between them, neutral, an `=` in the quiet ink, and the 6 they make, chosen in amber (§7.2), the one amber of the picture.
- **The Riddle's picture**: three cells of the board, 50 with its arrow down, 25 with its arrow up, 37 the number found (§7.2).
- **Slide's picture** (Phase 4): two tiles of 2 side by side, the ← key, and the 4 they make, Slide's own tiles (§7.2). The key is its page's own, with no touch. Under it, Quotients' (Phase 6): 12 and 3, the same key, and the 4 they leave, in the tones a board gives those three.
- **The Lattice's picture** (Phase 5): two cells side by side, 3 given and 12, with the sign between them, its tip on the 3, and beside them 4 and 6 with none. Each pair stands on the board's ground, its cells 48 dp with their margin, in the board's shares (`LatticeShares`, one place for the page, the shared picture and this one).

**As built** (step 5): the card's title in the `eyebrow` role at its top, then each game's part centred, its name, its rule and its picture; the pictures' pieces 44 dp, the real `GameTile` and `GameKey` (a key drawn with no touch, `onClick = null`), the 6 a number chosen, lifted by its edge; the Riddle's cells drawn in `:feature:settings` with the board's shares (§7.4), since a feature never depends on another. "Play the first game again" opens the guided game over Settings: Back from it is Settings, "Start playing" the start page.

| What | English | Italian | Spanish |
|---|---|---|---|
| The card | How to play · Play the first game again | Come si gioca · Rigioca la prima partita | Cómo se juega · Volver a jugar la primera partida |
| Target | Reach the target from a few numbers. Two of them and an operation make a new one in their place; each number once, and not all are needed. | Raggiungi il bersaglio con pochi numeri. Due di loro e un'operazione ne fanno uno nuovo al loro posto; ogni numero una volta, e non servono tutti. | Llega a la diana con unos pocos números. Dos de ellos y una operación hacen uno nuevo en su lugar; cada número una vez, y no hacen falta todos. |
| Riddle | Find the hidden number. Each attempt missed says higher or lower and brings a clue; all the clues together leave one number only. | Trova il numero nascosto. Ogni tentativo sbagliato dice se è più alto o più basso e porta un indizio; tutti gli indizi insieme lasciano un numero solo. | Encuentra el número escondido. Cada intento fallado dice si es mayor o menor y trae una pista; todas las pistas juntas dejan un solo número. |
| Slide (Phase 4; Phase 6) | Push the tiles: two equal ones that meet become their sum. In Quotients you empty the board: two equal ones vanish, and one that divides the other leaves the quotient. · An example: 2 and 2 make 4. In Quotients, 12 and 3 leave 4. | Spingi le tessere: due uguali che si toccano diventano la loro somma. Nei Quozienti si svuota la tavola: due uguali spariscono, e una che divide l'altra lascia il quoziente. · Un esempio: 2 e 2 fanno 4. Nei Quozienti, 12 e 3 lasciano 4. | Empuja las fichas: dos iguales que se tocan se vuelven su suma. En Cocientes se vacía el tablero: dos iguales desaparecen, y una que divide a la otra deja el cociente. · Un ejemplo: 2 y 2 hacen 4. En Cocientes, 12 y 3 dejan 4. |
| The Lattice (Phase 5) | Fill the grid with a number's divisors, each once in every row and column. A sign between two cells looks at the one that divides the other; where there is no sign, neither does. · An example: 3 divides 12; between 4 and 6, neither divides the other. | Riempi la griglia con i divisori di un numero, ognuno una volta in ogni riga e colonna. Un segno tra due caselle guarda quella che divide l'altra; dove non c'è segno, nessuna delle due. · Un esempio: 3 divide 12; tra 4 e 6, nessuno dei due divide l'altro. | Llena la cuadrícula con los divisores de un número, cada uno una vez en cada fila y columna. Un signo entre dos casillas mira a la que divide a la otra; donde no hay signo, ninguna de las dos. · Un ejemplo: 3 divide a 12; entre 4 y 6, ninguno divide al otro. |
| The pictures, said | An example: 2 times 3 makes 6. · An example: 50, the number is lower; 25, it is higher; 37, found. | Un esempio: 2 per 3 fa 6. · Un esempio: 50, il numero è più basso; 25, è più alto; 37, trovato. | Un ejemplo: 2 por 3 da 6. · Un ejemplo: 50, el número es menor; 25, es mayor; 37, encontrado. |

**Slide's part, reworded in Phase 6** (Open 107): it named Quotients and never said its rule, which is the one that needs saying: the only game whose tiles vanish. The two pictures stand one under the other, 12 dp apart, and are one sentence.

### 7.24 Slide's page (Phase 4)

`:feature:slide`, reached from Slide's row on the start page (§7.11; Open 67, 105). One column that scrolls, `pageGutter()` on each side, at rest when drawn (§7.11's rule). Top to bottom:

- **The top bar**: back, "Slide".
- **One sentence**, the page's own.
- **Make the 256**, a card: its eyebrow with the day's number, "Make the 256 · #4"; its line; how it stands today ("Waiting", "Under way · 87 moves", "Made in 187 moves", "Missed: blocked at 128"); one ink button, "Play" or "Take it up" (the pavone's button is the start page's alone, §7.13), and once it is over the quiet "Play it again, as practice".
- **Problems**, a card: its line; **today's three as rows**, one a level, each the level's name over its line ("5 moves, 6 allowed"), its standing at its end ("Waiting", "Under way · 3 of 6", "Perfect", "Solved in 6", "Way seen") and a chevron, the whole row the target, 64 dp at least (today's card's rows, §7.11); under a hairline, **free ones**: the three levels as segments, the player's chosen (kept in the settings, §4.10), and "Another one, at Advanced", or with a free one under way its sentence, "Take it up" and "A new one". One free Problem under way at a time, whatever its level; a new one over one with a move asks "Leave this one?" as §4.6's free games do, and the one left is lost.
- **Quotients**, a card, the same: its line, today's three ("Emptied in 4, the fewest", "Emptied in 6 · fewest 4"), free boards.
- **Classic**, a card: its line; "Best score 3 984 · Highest tile 256", or "No game yet."; "Play", or with one under way its score and "Take it up", and "A new game" quiet under it.
- TalkBack: each card's eyebrow a heading; a row one sentence, as a button, how it stands and then what it asks, as the row shows both ("Problem, Advanced: solved in 10. 9 moves, 10 allowed.", "Quotients, Base: waiting. 6 tiles.").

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

**As built** (step 5; `SlidePageScreen` from `SlidePageUiState`, in `:feature:slide`): a game or a free one opened and never pushed still waits, as a daily with no move does; a free one under way says its own level, and "A new one" the level it would be drawn at ("Uno nuovo, livello Avanzato"); a row opens its game and keeps no level; the classic under way for the first time says "Under way · Score 864" and not "No game yet."; a new game over one under way opens that game with its question (§7.25); at a large text size a row's standing goes under its name. Before the first daily the day's card and rows are not there.

### 7.25 The board (Phase 4)

One page for every mode (`SlideScreen`, drawn from one `SlideUiState`, as Target's from `TargetUiState`; its view model keeps the hand in `SavedStateHandle` and saves each push as it is made). Top to bottom:

- **The top bar**: back, the game's line in the `eyebrow` role: "Slide · Make the 256 · #4", "Slide · Problem · Advanced · #4", "Slide · Problem · Advanced · Free", "Slide · Classic", a practice "… · practice"; on two lines it breaks after a "·".
- **For a day's Problem or board, the day's three levels**, three segments (`ChoiceSegments`), as Target's (§7.3).
- **What counts**: the classic, "Score 1 204 · Highest 128"; Make the 256, "Moves 87 · Highest 64"; a Problem, a panel (Open 79) with "Make" and the goal large at its start, "Moves 2 of 6" over "it can be done in 5" at its end, and under them **the tiles to come**, a row of small tiles, the next one outlined in amber (none once the game is over), the ones played faint, "Coming" said by TalkBack alone; Quotients, "Tiles 6 · Moves 2 · Fewest 4".
- **The board**: a square as wide as the column up to 440 dp (centred on an open foldable), on the keys' ground (`surfaceContainerHighest`) with its cells sunk in it, 9% darker (on a dark page `surfaceContainerHigh`, the cells `surfaceContainerLowest`), 2.6% of its side between them; the tiles §7.2's, standing on their edge, a corner 15% of the side, the numeral sized by the tile (two digits half its side, fewer as they grow), never by the text size. **Where a Problem's next tile would enter** (§4.10), every cell one of the four pushes would bring it to, empty or with a tile on it (Open 78), carries at its top a small amber label, the arrows of those pushes and the tile's value ("←↓ 2"), its ink the amber tile's; an empty one a dashed outline in the page's ink too. The label never covers the numeral under it. Pushed **by a swipe** on it (a drag of 24 dp at least; its longer axis is the push) and **by four keys** under it.
- **The four keys**: arrows on `GameKey`s, 56 dp, in one row under the line (left, up, down, right; Open 79), always drawn: for one hand, for a swipe that is not felt, and for TalkBack, which keeps swipes for itself (§7.8). A hardware keyboard's arrows push.
- **The rule and the line**, one place between the board and the keys (Open 79): the rule, the mode's one sentence, quiet, until there is something to say, then the line in the page's ink; the place keeps the room of the tallest it may say in its mode, a milestone's note in the classic, so the keys do not move when it speaks. In a first game of its kind the moment's lesson stands there in its box (§7.21), after whatever the line has to say. The line says ("The moves are spent, and no 64. Undo, start again, or see the way.", "No move changes the board. Undo, or start again.", a Quotients board hopeless "This board can no longer be emptied. Undo, or start again." (Open 76), a power past 2048 greeted). **A milestone reached in the middle of a game** (a first 512 in the classic) is said at once in the line's place as the end card says one (§7.5: "Milestone" in the pavone, its sentence), and again on the end card; it stands three seconds at the least, and the first push after them puts it away (Open 82).
- **The actions**, one row of quiet buttons as Target's (§7.3): a Problem and Quotients, Undo, Start again, See the way, one under the other at a large text size, so no word is broken; the classic, A new game, which asks first ("End this game?") over a game with a move; Make the 256 has none.
- **A game that is over** shows its board at rest and the end card (§7.26) in the line's, keys' and actions' place.
- **Its height**: a Problem's page, the tallest, is 777 dp on a 360 dp phone, 24 of them the foot's margin; a lower window scrolls, outside the board, which keeps its swipes.

**Motion** (§7.6's table gains Slide's moments): a push slides every tile to its place, fast (the prototype's 110 ms felt right to the owner) on the game's spring; a join pops the tile made as the two meet; a pair that vanishes fades where it meets; the entering tile grows in after the slide; a push that changes nothing nudges the board 2% toward its wall and back. The tile made pops from 80% of its size, the entering one grows from nothing, and the labels of the next one fade in after the slide; a push quicker than the one before takes every tile on from where it is, the ones still arriving there at once; an undo slides the tiles back and the ones a join had taken fade in again. Under reduced motion the tiles stand in their new places at once, the made and the entering ones fading in, and nothing is nudged. A page replays nothing, and a tile is followed by what it is, never by its cell: each takes its `key` from its identity, kept across pushes, so a tile slides and is not drawn anew. **Haptics**: a push that changes the board, the keyboard's tap; one that changes nothing, a rejection; a goal made, a confirmation. **Sounds**: §6.6's `slide` and `join`, the win and the milestone.

**TalkBack** (§7.8): the board is a grid of sixteen cells, each read "Row 2, column 3: 16" or "empty"; in a Problem a cell where the next tile would enter, a tile on it or not, adds "The next 2 enters here after a push left."; the voice says each push: "Left. 8 and 8 make 16. A 2 enters row 1, column 4." ("Left." alone when nothing joins and nothing enters), in Quotients "6 and 6 vanish.", "12 and 3 make 4."; a push that changes nothing "Nothing moves left."; the keys are "Push left", "Push up", "Push right", "Push down". A way is read as words, "left, up, left".

| What | English | Italian | Spanish |
|---|---|---|---|
| The game's line | Slide · Make the 256 · #%d · Slide · Problem · %1$s · #%2$d · Slide · Quotients · %1$s · #%2$d · … · Free · Slide · Classic · … · practice | Scorri · Fai il 256 · #%d · Scorri · Problema · %1$s · #%2$d · Scorri · Quozienti · %1$s · #%2$d · … · Libero · Scorri · Classica · … · esercizio | Desliza · Haz el 256 · #%d · Desliza · Problema · %1$s · #%2$d · Desliza · Cocientes · %1$s · #%2$d · … · Libre · Desliza · Clásica · … · práctica |
| The rules | Push the tiles: two equal ones that meet become their sum. A tile enters after every move; the game ends when no move changes the board. · Make a 256 in as few moves as you can. A tile enters after every move, the same for everyone today. · Make the tile in the moves allowed. Each new tile enters on the side the tiles leave; its arrows show where. · Empty the board. Two equal tiles vanish; a tile that divides the one it meets leaves their quotient. | Spingi le tessere: due uguali che si toccano diventano la loro somma. Dopo ogni mossa entra una tessera; la partita finisce quando nessuna mossa cambia la tavola. · Fai un 256 nel minor numero di mosse. Dopo ogni mossa entra una tessera, uguale per tutti oggi. · Fai la tessera nelle mosse concesse. Ogni tessera nuova entra dal lato che le tessere lasciano; le sue frecce mostrano dove. · Svuota la tavola. Due tessere uguali spariscono; una tessera che divide quella che incontra lascia il quoziente. | Empuja las fichas: dos iguales que se tocan se vuelven su suma. Tras cada movimiento entra una ficha; la partida acaba cuando ningún movimiento cambia el tablero. · Haz un 256 en los menos movimientos posibles. Tras cada movimiento entra una ficha, la misma para todos hoy. · Haz la ficha en los movimientos permitidos. Cada ficha nueva entra por el lado que dejan las fichas; sus flechas muestran dónde. · Vacía el tablero. Dos fichas iguales desaparecen; una ficha que divide a la que encuentra deja su cociente. |
| What counts | Score %s · Highest %s · Moves %d · Make · Moves %1$d of %2$d · it can be done in %d · Coming · Tiles %d · Fewest %d | Punti %s · Più alta %s · Mosse %d · Fai · Mosse %1$d di %2$d · si può in %d · In arrivo · Tessere %d · Minimo %d | Puntos %s · Más alta %s · Movimientos %d · Haz · Movimientos %1$d de %2$d · se puede en %d · Llegan · Fichas %d · Mínimo %d |
| The lines | The moves are spent, and no %s. Undo, start again, or see the way. · No move changes the board. Undo, or start again. · This board can no longer be emptied. Undo, or start again. · %s: past the summit. | Le mosse sono finite, e niente %s. Annulla, ricomincia o guarda la soluzione. · Nessuna mossa cambia la tavola. Annulla, o ricomincia. · Questa tavola non si può più svuotare. Annulla, o ricomincia. · %s: oltre la vetta. | Se acabaron los movimientos, y ningún %s. Deshaz, empieza de nuevo o mira la solución. · Ningún movimiento cambia el tablero. Deshaz, o empieza de nuevo. · Este tablero ya no se puede vaciar. Deshaz, o empieza de nuevo. · %s: más allá de la cima. |
| The actions | Undo · Start again · See the way · A new game | Annulla · Ricomincia · Guarda la soluzione · Nuova partita | Deshacer · Empezar de nuevo · Ver la solución · Nueva partida |
| A new game asked | End this game? · Its score stays: %1$s, its highest tile %2$s. · End it · Keep playing | Chiudere questa partita? · I punti restano: %1$s, tessera più alta %2$s. · Chiudila · Continua a giocare | ¿Terminar esta partida? · Los puntos se quedan: %1$s, ficha más alta %2$s. · Terminarla · Sigue jugando |
| A push taken back, the pushes joined | Undone: %s. · %1$s or %2$s | Annullato: %s. · %1$s o %2$s | Deshecho: %s. · %1$s o %2$s |
| The keys, and the pushes read | Push left · Push up · Push right · Push down · left · up · right · down | Spingi a sinistra · Spingi in su · Spingi a destra · Spingi in giù · a sinistra · in su · a destra · in giù | Empuja a la izquierda · Empuja arriba · Empuja a la derecha · Empuja abajo · a la izquierda · arriba · a la derecha · abajo |
| Read by TalkBack | Row %1$d, column %2$d: %3$s · empty · The next %1$s enters here after a push %2$s. · %1$s and %2$s make %3$s. · %1$s and %2$s vanish. · A %1$s enters row %2$d, column %3$d. · Nothing moves %s. | Riga %1$d, colonna %2$d: %3$s · vuota · Il prossimo %1$s entra qui dopo una spinta %2$s. · %1$s e %2$s fanno %3$s. · %1$s e %2$s spariscono. · Entra un %1$s in riga %2$d, colonna %3$d. · Niente si muove %s. | Fila %1$d, columna %2$d: %3$s · vacía · El próximo %1$s entra aquí tras un empujón %2$s. · %1$s y %2$s hacen %3$s. · %1$s y %2$s desaparecen. · Entra un %1$s en la fila %2$d, columna %3$d. · Nada se mueve %s. |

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

**As built** (step 5): the end card, the sheet and the picture are the ones every game shares, moved to `:core:designsystem` (`page/EndCard`, `share/`); Slide gives them its words.

- **The end comes after the last push is seen**: 350 ms, the tiles settled, the keys in their place until then; at once under reduced motion. It rises in the keys' place, and only its head is brought into sight, so the board it ended on stays on the page.
- **The way**: under a win longer than the fewest, "The way, in 5 moves:" over its arrows; seen, or a free one left, that sentence is the end's own line and the card shows the arrows. TalkBack is told it right after the line.
- **A milestone greeted in the middle of the game** stands on the end card and its bells are not heard twice.
- **The day's other level** is the nearest still to play: the ones above first, then below; of a day that is past, only those it began.
- **After a classic**, "A new game" takes up the one under way if another was begun meanwhile, never ending it; after a free one, one begun meanwhile is asked about.
- **Shared with its way seen**: a Problem "X/10", a board "X". The sheet's line is Slide's own: "Your board, without its numbers." · «La tua tavola, senza i numeri.» · «Tu tablero, sin los números.» The picture's star is drawn, as the pieces are.

### 7.27 The Lattice's page (Phase 5)

`:feature:lattice`, reached from the Lattice's row on the start page (§7.11), and from the card of one of its numbers in the Notebook (§7.16). One column that scrolls, `pageGutter()` on each side, at rest when drawn. Top to bottom:

- **The top bar**: back, "Lattice".
- **One sentence**, the page's own.
- **The ladder**: the seven numbers as tiles in two rows, four and three, each its number large over "6 by 6" in a quiet line, 56 dp high at least; the one chosen in the dress's ink, as a segment is. A number with every grid solved carries a check.
- **The number chosen**, a card: its line, "The divisors of 12: 1, 2, 3, 4, 6, 12", the numbers held together so that it breaks after the colon alone; its levels as segments (`ChoiceSegments`; one level, no segments), and the level's line, what its grids ask; **its grids**, rows of ten small cells numbered from 1 (dense targets as the calendar's days, some 30 dp on a 360 dp phone), each in its standing: solved and solved with help as the Notebook draws a number found (`StandingCell`); **to play, an open cell as the board's** (`surfaceContainerLowest`), its numeral in the page's ink, since it is a button (Open 102; the Notebook's numbers not met stay as they are); one under way with an amber outline, one opened with no move on it still to play (§5). Then the count, "12 of 50 solved", and **one ink button**: "Take up grid 7", the last played under way at that number and level; else "Play grid 8", the first not solved; with all of them solved, no button and "All 50 are solved." in its place. A touch on a cell opens its grid: to play, under way, or solved, on its end.
- **The notes**, a row: "The notes", "By hand" and "By the app" (§4.11), the setting's (§5).
- **Where it opens**: on the number and level of the grid last played, else on 8 at Base; from a number's card in the Notebook, on that number, whatever was played last, as if it had been touched here. Another number keeps the level where it has it, else its highest. Both are the page's (its saved state), never a setting.
- TalkBack: the ladder's tiles as a choice of one, "12, six by six"; a cell "Grid 7, solved with help", as a button.

| What | English | Italian | Spanish |
|---|---|---|---|
| The page | Lattice · Every grid belongs to a number, and is filled with its divisors. | Reticolo · Ogni griglia appartiene a un numero, e si riempie con i suoi divisori. | Retículo · Cada cuadrícula pertenece a un número, y se llena con sus divisores. |
| The number | %1$d by %1$d · The divisors of %1$d: %2$s | %1$d per %1$d · I divisori di %1$d: %2$s | %1$d por %1$d · Los divisores de %1$d: %2$s |
| The levels' lines | Told by the numbers and the signs beside them. · The signs between empty cells are needed too. · Two or three cells that share the same numbers are needed too. | Bastano i numeri e i segni accanto. · Servono anche i segni tra le caselle vuote. · Servono anche due o tre caselle che si dividono gli stessi numeri. | Bastan los números y los signos de al lado. · Hacen falta también los signos entre casillas vacías. · Hacen falta también dos o tres casillas que se reparten los mismos números. |
| The count | One solved of %2$d / %1$d of %2$d solved · All %d are solved. | Una completata su %2$d / %1$d completate su %2$d · Completate tutte e %d. | Una completada de %2$d / %1$d completadas de %2$d · Las %d están completadas. |
| The button | Play grid %d · Take up grid %d | Gioca la griglia %d · Riprendi la griglia %d | Juega la cuadrícula %d · Retoma la cuadrícula %d |
| A cell, read | Grid %d, to play · under way · solved · solved with help | Griglia %d, da giocare · in corso · completata · completata con aiuto | Cuadrícula %d, por jugar · en curso · completada · completada con ayuda |
| The notes | The notes · By hand · By the app | Le note · A mano · Dall'app | Las notas · A mano · Por la app |

**As built** (step 5; `LatticePageScreen` from `LatticePageUiState`, in `:feature:lattice`):

- **A number and a level chosen hold until a grid is played**: a grid played since, from here or from another's end, moves the page to itself, so Back from "Next: 36, grid 1" lands on 36. One opened and not played moves nothing.
- **The button takes up** the grid last played among those under way at that number and level; with none, it plays the first not solved, a hole left behind before the ones after.
- **The check** says "all solved" to TalkBack: "8, 4 by 4, all solved" · «8, 4 per 4, completate tutte» · «8, 4 por 4, todas completadas».
- **The divisors' numbers** hold together up to a text 1.15 times the usual; larger, the line breaks where it must.
- **A grid's cell** is 48 dp at its widest, on an open foldable.

### 7.28 The grid (Phase 5)

`LatticeScreen`, drawn from one `LatticeUiState` as every game's page; its view model keeps the hand (the cell chosen, whether notes are on, the help spoken) in `SavedStateHandle` and saves each move as it is made. Top to bottom:

- **The top bar**: back, the game's line in the `eyebrow` role: "Lattice · 12 · Advanced · Grid 7", a practice "… · practice".
- **The cells still to fill**, one quiet line, "14 to fill"; with none and a clash standing, "Full, but something clashes" (Open 104).
- **The board**: a square as wide as the column up to 440 dp, §7.2's cells with the signs between them. On a 360 dp phone a cell with its margin is 82 dp on a grid of four, 54 on six, 41 on eight and 36 on nine: under 48 dp they are dense targets, as the Riddle's board. A touch chooses a cell, a given one too: its row, its column and every cell with its number are seen. A numeral is 44% of its cell.
- **The notes in a cell** (Open 88): on the grids of four and six small numerals, 21.5% of the cell on six (about 12 dp), on eight and nine dots, each in its divisor's place on the keys, **the places with no note as faint dots** (the ink at 16%) in a cell that has a note, so that a place is read without counting (Open 101).
- **The rule and the line**, one place under the board, as Slide's (§7.25): the rule, quiet, until there is something to say; then the line. The place keeps the room of the tallest it may say, so the keys do not move. Of several clashes the line says one, a row's or a column's before a border's; all of them are marked. A Check marks a wrong number as a clash is marked, and its line tells the two apart.
- **The keys** (Open 89), `GameKey`s in **the number's shape**: with two primes a rectangle, a step to the right multiplying by one prime and a step down by the other (12 as 1 2 4 over 3 6 12; 36 three by three), so that a key divides those to its right and below; a chain in one row; 30 as 1 2 3 6 over 5 10 15 30, a key dividing the one below it. On each, small under its number, how many are still to place, a check when none is, the key then faded to 62% though it still answers. **A touch sets the number in the chosen cell**; with notes on, the keys turn neutral and a touch writes a note, or strikes one of the app's.
- **The actions** (Open 100), six quiet buttons in **two rows of three**, 48 dp high at least, 6 dp apart: Undo, Clear, Notes (a toggle, held in the page's ink while on); Help ("Set it" once it has spoken), Check, Start again, which asks first over a grid with a move. Undo and Start again are quieter while there is no move. At large text sizes they stand two to a row, so that no word is broken.
- **A hardware keyboard**: the arrows move the chosen cell, 1 to 9 the divisors by size, N the notes, Backspace clears.
- **Its height** on a 360 dp phone, measured on step 3's board: 752 dp for 36, all that an 800 dp phone leaves between its bars; 728 for 12, 24 and 30, 646 for 8 (666 in English, where its rule takes a third line). A number with three rows of keys (36) has them 48 dp high instead of 56, the gaps between the parts 8 dp instead of 10, and the line of the cells to fill in a smaller role.

**Motion**: a number set pops from 80% of its size; the cell chosen lifts by its edge; a clash shakes the number set and draws its rings; a sign respected fades to its quiet; the help's cell is chosen, and its number pops at the second touch. A grid solved lifts its numbers one after another from the last one set, half a second in all, then the end arrives. Under reduced motion each is its fade, and nothing is shaken. **Haptics**: a number set, the keyboard's tap; a clash, a rejection; a grid solved, a confirmation. **Sounds**: §6.6's.

**TalkBack**: the board is a grid of cells, each read with its number and **all its borders**, since they are the clues: "Row 2, column 3: empty, notes 2 and 4. It divides the one on the right; the one below divides it; with the one on the left, neither divides the other." The voice says a number set ("4 in row 2, column 3."), a clash, what the help and Check say, an undo, the grid solved. A key: "6, 3 to place", "6, all placed".

| What | English | Italian | Spanish |
|---|---|---|---|
| The line | Lattice · %1$s · %2$s · Grid %3$d · … · practice | Reticolo · %1$s · %2$s · Griglia %3$d · … · esercizio | Retículo · %1$s · %2$s · Cuadrícula %3$d · … · práctica |
| To fill | One to fill / %d to fill · Full, but something clashes | Una da riempire / %d da riempire · Piena, ma qualcosa si scontra | Una por llenar / %d por llenar · Llena, pero algo choca |
| The rule | Each divisor of %1$d stands once in every row and column. The sign looks at the one that divides: %2$d < %1$d. No sign: neither divides the other. (the last sentence not on 8; the sign and its numbers never broken) | Ogni divisore di %1$d sta una volta in ogni riga e colonna. Il segno guarda chi divide: %2$d < %1$d. Nessun segno: nessuno dei due divide l'altro. | Cada divisor de %1$d está una vez en cada fila y columna. El signo mira al que divide: %2$d < %1$d. Sin signo: ninguno divide al otro. |
| Not a move | Choose a cell first. · This number is given. · Clear the cell to write a note. · Nothing to undo. · The cell is already empty. · The app has no note of %d here. | Scegli prima una casella. · Questo numero è dato. · Svuota la casella per scrivere una nota. · Niente da annullare. · La casella è già vuota. · Qui l'app non ha una nota per %d. | Elige primero una casilla. · Este número está dado. · Vacía la casilla para escribir una nota. · Nada que deshacer. · La casilla ya está vacía. · Aquí la app no tiene una nota para %d. |
| A clash | %s is already in this row. · %s is already in this column. · The sign says that %1$s divides %2$s, and it does not. · There is no sign here, and %1$s divides %2$s. | %s è già in questa riga. · %s è già in questa colonna. · Il segno dice che %1$s divide %2$s, e non è così. · Qui non c'è segno, e %1$s divide %2$s. | %s ya está en esta fila. · %s ya está en esta columna. · El signo dice que %1$s divide a %2$s, y no es así. · Aquí no hay signo, y %1$s divide a %2$s. |
| The help | Only %s fits here. · In this row, %s can only go here. · In this column, %s can only go here. | Qui può stare solo %s. · In questa riga, %s può stare solo qui. · In questa colonna, %s può stare solo qui. | Aquí solo cabe %s. · En esta fila, %s solo puede ir aquí. · En esta columna, %s solo puede ir aquí. |
| The cells it rings, read | Those cells: row %1$d, column %2$d; … | Quelle caselle: riga %1$d, colonna %2$d; … | Esas casillas: fila %1$d, columna %2$d; … |
| What led there | Follow the signs from cell to cell. · Two cells of a row share two numbers. · Three cells of a row share three numbers. (and of a column) | Segui i segni da una casella all'altra. · Due caselle di una riga si dividono due numeri. · Tre caselle di una riga si dividono tre numeri. (e di una colonna) | Sigue los signos de una casilla a otra. · Dos casillas de una fila se reparten dos números. · Tres casillas de una fila se reparten tres números. (y de una columna) |
| Check, and the help over a wrong number | All right so far. · One number to look at again: it is marked. / %d numbers to look at again: they are marked. | Fin qui è tutto giusto. · Un numero da rivedere: è segnato. / %d numeri da rivedere: sono segnati. | Hasta aquí todo está bien. · Un número que revisar: está marcado. / %d números que revisar: están marcados. |
| The actions | Undo · Clear · Notes · Help · Set it · Check · Start again | Annulla · Svuota · Note · Aiuto · Mettilo · Controlla · Ricomincia | Deshacer · Vaciar · Notas · Ayuda · Ponlo · Comprobar · Empezar de nuevo |
| Starting again | Start this grid again? · Its numbers and its notes go. The helps stay counted. · Start again · Keep playing | Ricominciare questa griglia? · Numeri e note se ne vanno. Gli aiuti restano contati. · Ricomincia · Continua a giocare | ¿Empezar de nuevo esta cuadrícula? · Se van los números y las notas. Las ayudas siguen contadas. · Empezar de nuevo · Sigue jugando |
| Read: a cell | Row %1$d, column %2$d: %3$s · empty · %s, given · notes %s · %s, named by the help | Riga %1$d, colonna %2$d: %3$s · vuota · %s, dato · note %s · %s, indicata dall'aiuto | Fila %1$d, columna %2$d: %3$s · vacía · %s, dado · notas %s · %s, señalada por la ayuda |
| Read: a move undone | Undone: … · %1$s in row %2$d, column %3$d · cell cleared in row %1$d, column %2$d · note %1$s in row … · note %1$s taken from row … | Annullato: … · %1$s in riga %2$d, colonna %3$d · casella svuotata in riga %1$d, colonna %2$d · nota %1$s in riga … · nota %1$s tolta da riga … | Deshecho: … · %1$s en la fila %2$d, columna %3$d · casilla vaciada en la fila %1$d, columna %2$d · nota %1$s en la fila … · nota %1$s quitada de la fila … |
| Read: its borders (right, below, left, above) | It divides the one on the right. · The one on the right divides it. · With the one on the right, neither divides the other. | Divide quella a destra. · Quella a destra la divide. · Con quella a destra, nessuna divide l'altra. | Divide a la de la derecha. · La de la derecha la divide. · Con la de la derecha, ninguna divide a la otra. |
| Read: a key, a move | %1$s, %2$d to place · %s, all placed · %1$s in row %2$d, column %3$d. | %1$s, da mettere %2$d · %s, messi tutti · %1$s in riga %2$d, colonna %3$d. | %1$s, por poner %2$d · %s, todos puestos · %1$s en la fila %2$d, columna %3$d. |

**As built** (step 4; `LatticeScreen` from `LatticeUiState`, in `:feature:lattice`):

- **What the line says first**: the answer to a touch that is no move, then the help or the check, then a clash, then in a first grid its lesson (§7.21; Phase 6), then the rule. Of several clashes the one the last number set makes is said, and among those a row's or a column's before a border's.
- **The help speaks while its cell is the one chosen**: another cell chosen puts its line away and "Set it" is "Help" again, which brings it back and counts nothing more until a move is made. The dotted rings stay until the next move. What it said is found again after the process is gone, not counted twice.
- **The place under the board** keeps room only for what the grid's own level may bring: the signs followed from Intermediate, the cells that share their numbers on Advanced (§4.11).
- **Undo with no move** looks quiet and still answers "Nothing to undo."; Start again with no move takes no touch.
- **A keyboard's arrow** with no cell chosen takes the first, and stops at the grid's edge; a digit, N and Backspace held down act once.
- **What is felt and heard**: a cell chosen, a number set, a note, a clearing and an undo, the keyboard's tap and `key`; a clash, a rejection and `refusal`; a touch that is no move, a rejection in silence; the help and the check, the tap and `clue`; the grid solved, a confirmation and `win`.
- **Read**: while the notes are on a key is "Note 6"; a cell marked ends "to look at again"; the rule reads its sign, "2 divides 12". The voice says the help's cell before its sentence, and after a check each cell it marked.
- **Read, as mended by step 7**: after the help's sentence the voice names the cells it rings, and each says "named by the help" while its ring stands; an undo says what the move had done, a number or a note taken away by its own key among them; a cell a keyboard's arrow comes to is read by the voice, borders too, since no finger is on it; only the cell chosen says that it is selected.

### 7.29 The Lattice's end card, and sharing (Phase 5)

§7.5's, for the Lattice, in the keys' and actions' place, the grid whole above it, its signs at the 35% of a sign respected:

- **The line**, in the pavone (Open 97: §7.13's second use, as Slide's wins): "The lattice is whole.".
- **The number**, N, large, and its factors.
- **How it went**, under a hairline: "Solved without help." or "Solved with 2 helps.". No time.
- **The figure of its divisors** (`DivisorFigure`, `:core:designsystem`): each divisor a small tile, in columns by how many primes multiply to make it, a line to each one that a single prime more makes: 8 a chain, 12 a ladder, 30 a cube, 36 a square net. It shows whole what the grid asked by pieces; its line under it. To TalkBack one sentence, "The divisors of 12, each joined to its multiples.".
- **What comes next**: "Next: grid 8", the first not solved after this one at its number and level, then from the start; with none left, the number's next level, then the ladder's next number; "Play it again, as practice", in Italian with the Lattice's own words, a grid being feminine ("Rigiocala, per esercizio"); "Share the result". The new grid takes the finished one's place on the back stack.
- **N's card** under it, "The card of 12" (§7.15).

**Shared** (Open 99), a counted grid, never a practice: the text "That's The Number · Lattice · 36 · Advanced · Grid 7", then "Solved without help"; the picture (§7.19's frame), the grid with its signs and its cells blank, the given ones blue: what the puzzle shows before it is begun, and its result under it at 56 px where a score is 96, since it is a sentence. Never a number of its solution. The grids are the same for everyone, so whoever receives it can open the same one.

| What | English | Italian | Spanish |
|---|---|---|---|
| Solved | The lattice is whole. · Solved without help. · Solved with one help. / Solved with %d helps. | Il reticolo è completo. · Completato senza aiuto. · Completato con un aiuto. / con %d aiuti. | El retículo está completo. · Completado sin ayuda. · Completado con una ayuda. / con %d ayudas. |
| The figure | Each line joins a number to its next multiples. · %1$s and %2$s are not joined: neither divides the other. · Here they all stand in line: each divides the ones after it. | Ogni linea unisce un numero ai suoi multipli più vicini. · %1$s e %2$s non sono uniti: nessuno dei due divide l'altro. · Qui stanno tutti in fila: ognuno divide quelli che vengono dopo. | Cada línea une un número con sus múltiplos más cercanos. · %1$s y %2$s no están unidos: ninguno divide al otro. · Aquí están todos en fila: cada uno divide a los que siguen. |
| What comes next | Next: grid %d · Next: %1$s, grid %2$d (another level or number) · Play it again, as practice · Practice: the grid keeps its first result. | Avanti: griglia %d · Avanti: %1$s, griglia %2$d · Rigiocala, per esercizio · Esercizio: la griglia tiene il suo primo risultato. | Sigue: cuadrícula %d · Sigue: %1$s, cuadrícula %2$d · Juégala otra vez, de práctica · Práctica: la cuadrícula conserva su primer resultado. |
| The picture, said | The picture to share: the grid as it begins, without its solution. | L'immagine da condividere: la griglia com'è all'inizio, senza la soluzione. | La imagen para compartir: la cuadrícula como empieza, sin la solución. |

**As built** (step 5):

- **When it comes**: once the numbers have lifted, half a second, the keys gone and the grid still in its place; at once under reduced motion, or when a grid is opened solved. It rises in the keys' place, and only its head is brought into sight. The voice says "The lattice is whole." with it, once, then the milestones.
- **What comes next, past a number's last level**: the ladder's next number **at the level just played, or the nearest it has**, and past 36 the ladder goes round from 8; the levels below come last. No button only with all 780 solved.
- **Two numbers named**: the smallest two of which neither divides the other, 2 and 3 on six of the seven; on 8 the other sentence.
- **After a practice** the next grid is offered as after a counted one.
- **The sheet's line**: "The grid as it begins, without its solution." · «La griglia com'è all'inizio, senza la soluzione.» · «La cuadrícula como empieza, sin la solución.»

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

**Slide is not on the card** (Phase 4, Open 67): the card says Today's numbers, as its name does. **Nor is the Lattice** (Phase 5, Open 92, 93), which has no day.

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

**VISION §8's road is six phases after the foundations, and each phase closes a version** (the owner, §15, 18 Dec 2026, «The versions from 1.0»; the road redrawn on 19 Dec 2026, Open 27 and 35, and on 22 Dec 2026, «Rule and Line leave the road»; **the numbers moved under 1.0 on 20 Dec 2026**, «The versions: 0.x until the first release»): Phase 1 is 0.10.0, then 0.20.0, 0.30.0, and so on to 0.60.0, the app whole. The steps of ten leave room: a phase added between two takes a number between them (0.45.0), and a mend after a phase is a patch (0.10.1). **1.0.0 is the first release published on GitHub**, after whichever phase the owner chooses, and the phases after it go on from there (1.1.0, 1.2.0…, settled then); its `CHANGELOG.md` section says what the app is, the 0.x sections staying as the road that led to it. The version is `thatsthenumber.versionName`, bumped in the phase's last PR with its `CHANGELOG.md` section; the version code follows from it (0.20.0 is 2000, 1.0.0 is 10000), so every version installs over the one before. Every version is an ordinary one for `release.yml`, which stays as it is; a tag is pushed only when the owner asks.

Each phase ends with a merged PR, green CI, its acceptance met and something the player can see: a new game or a new way to play up to Phase 5; the last phase, which brings neither, in how the games are found and first met. The phases need **a look on a physical device**.

**A phase opens with its planning session** (How it is made), and **a game is played on a prototype before its phase is planned** (Open 32): the owner plays it, the levels come from what the owner felt, the measures beside it.

**How to run a step** (the family's): one step is one session. Read CLAUDE.md, the step and the files it names; build it with its tests (the domain's first); run `spotlessApply`, `test`, `:app:lintDebug` and `:app:checkForbiddenPermissions`; look at the screenshots the step changes; tick the step, record its decisions in §15, and add its line to `CHANGELOG.md`'s Unreleased section in the player's words. A step that changes a decision already recorded says so, and the owner confirms it before anything is built.

| Phase | Version | What can be played when it ends |
|---|---|---|
| 0 | 0.1.0 | Nothing: the foundations and the plan |
| 1 | 0.10.0 | Target and Riddle: today's at three levels, the archive and its calendar, free play, the streak |
| 2 | 0.20.0 | What a game leaves: the number's card, the Notebook, Progress, your data, sharing |
| 3 | 0.30.0 | The daily whole: first run, settings, sound, the home-screen card |
| 4 | 0.40.0 | Slide |
| 5 | 0.50.0 | The Lattice |
| 6 | 0.60.0 | Nothing new to play: everything, looked at again as one app. The last of the road |

Rule and Line, Phases 6 and 7 until 22 Dec 2026, are ideas of the vision's (§8), in no phase; this last phase was Phase 8, 0.80.0, and the archive calls it so.

The first plan's Phases 1 and 2 (the three scripts, 1.0.0 and 1.10.0, built 18 and 19 Dec 2026 and never released) are archived with their log in `docs/planning/01-2026-12-18-to-19.md`; their code is taken away by the new Phase 1's steps 1 and 2.

### Phase 0 — Foundations (0.1.0)

- [x] The build, the design system, CI, the keys, a placeholder page (17 Dec 2026, ADR 0001 and 0002)
- [x] The vision and this plan (18 Dec 2026); rewritten for the new daily (19 Dec 2026, §15)

Phases 1 and 2 (the new daily, 0.10.0, and What a game leaves, 0.20.0; built and accepted on the owner's phone) are archived with their steps, their acceptance and their log in `docs/planning/02-2026-12-19-to-20.md`.

Phases 3 and 4 (The daily, whole, 0.30.0, and Slide, 0.40.0; built and accepted on the owner's phone) are archived the same way in `docs/planning/03-2026-12-20-to-22.md`.

### Phase 5 — The Lattice (0.50.0)

Planned to the detail a session builds from (§15, 22 Dec 2026, «Phase 5 planned»): §4.11 (the grid and its borders, the ladder, the steps of reasoning, the levels, the generator, the measures, the moves, the notes, a clash, the help), §4.8's three milestones, §4.12's Lattice cases, §5's version 4 (`lattice_games`, `Migration3To4`, the notes' setting, the backup file's `lattice`), §6.5's seven files, §6.6, §7.2's cells, §7.11's card, §7.17's statistics, §7.22 and §7.23's rows, §7.27 to §7.29 (the Lattice's page, the grid, the end card and sharing, each with its words in the three languages). Open 91 to 99 were answered by the owner, who took every proposal (§15, 22 Dec 2026, «Open 91 to 99 closed»): nothing waits for an answer. No new dependency. Seven steps, each a session and a PR, in this order; step 3 stops for the owner's look.

- [x] A prototype played by the owner (Open 32), Open 10 and 87 to 90 closed on it (22 Dec 2026; §15, «The Lattice's prototype played»)
- [x] Planned in its own entry of the log before it is built (22 Dec 2026; §15, «Phase 5 planned»)
- [x] **Step 1, the engine and its files** (22 Dec 2026; §15, «Phase 5, step 1: the engine and its files»). `:core:model`'s Lattice types and `Milestone`'s three. `:core:domain`'s `lattice/`: `LatticeLadder`, `Lattices` (a number's divisors, lines, neighbours and borders), `Reasoner` with its reasons, `Lattice` (start, the four moves, undo, start again, help, check, resume), `Clashes`, `LatticeNotesOf` (the app's notes), `KeyShape` (the number's shape, for the keys and the dots), `LatticeGrids` reading the files, `LatticeRecords.of`, the three in `Milestones`. `tools/make_lattice.py` with its `--check` in CI, its seven files, `tools/reference/lattice.py`. Tested: every Lattice line of §4.12 but the pages'; `LatticeFilesTest`.
- [x] **Step 2, the data** (22 Dec 2026; §15, «Phase 5, step 2: the data»). Version 4: `lattice_games`, `Migration3To4` and its test, `SchemaTest`'s hash; `Stored`'s Lattice names (`StoredTest`); `LatticeRepository` (§5); `lattice_notes`; the backup file's `lattice` and its setting, with their check and a damaged copy for each thing it refuses. Tested through Room and the real engine: a grid begun once and taken up after the process is gone, several under way, an undo, a help kept through a start again, a practice, a milestone answered at its last number.
- [x] **Step 3, the board** (22 Dec 2026; §15, «Phase 5, step 3: the board seen»). The Lattice's page (nothing played; a ladder half climbed); the grid of 8, 12, 24 and 36 at its moments (a cell chosen, notes by hand and by the app, a clash of each kind, the help, a Check, full with a clash); the end card with each number's figure and its share; the start page's card; the progress page's Lattice; Settings' row and how to play's picture; drawn with the real components on a 360 dp phone, light and dark, in English and Italian, as a private page of pictures. **The owner looks**, says yes or asks for a change; what changes is recorded in §15 and written into §7.
- [x] **Step 4, the grid** (22 Dec 2026; §15, «Phase 5, step 4: the grid's page»). `:feature:lattice`'s `LatticeUiState`, `LatticeViewModel` and `LatticeScreen` (§7.28): the board and its signs, the cells and their notes, the keys in the number's shape, the line, the actions and their question, the hardware keyboard, the motion, the sounds and the touch, the voice. Tests from states at every moment, the view model through Room and the real engine, `LatticeHandTest` with the clock stopped, `assertAccessible()`, `walkPage()`, the three languages.
- [x] **Step 5, the Lattice's page and its end** (22 Dec 2026). The page (§7.27); the end card (§7.29) with `DivisorFigure`, N's card, what comes next and "Share the result" (`ShareText`'s and `ResultPicture`'s Lattice); the start page's card (§7.11); the shell's `LatticeKey` and `LatticeGridKey`. Tested from states, through the view models, in the three languages, at twice the text size, on an open foldable.
- [x] **Step 6, progress and settings** (22 Dec 2026; §15, «Phase 5, step 6: progress and settings»). The progress page's Lattice and its three milestones (§7.17); Settings' notes and how to play's Lattice (§7.22, §7.23); Your data's counts with the Lattice's games, over and under way (§7.18).
- [x] **Step 7, TalkBack, and version 0.50.0** (22 Dec 2026; §15, «Phase 5, step 7: TalkBack, and version 0.50.0»). A whole grid walked by what TalkBack hears (`LatticeTalkBackTest`: a cell with its borders, a number set, a clash, the help and its second touch, Check, the end read through), what it finds mended; `thatsthenumber.versionName` to 0.50.0; `CHANGELOG.md`'s 0.50.0; the README's features, roadmap and pictures.

**Acceptance** (on the owner's word, 22 Dec 2026; §15, «Phase 5 accepted»):
- [x] On a phone: a grid of each of the seven numbers solved, one at least with the app's notes and one Advanced; a clash of each kind seen; the help followed to the end of a grid; two grids under way at once, each taken up as it was left.
- The levels judged by the hand on the real page, and calibrated if they ask it (§4.11): moved to Phase 6 by the owner (§15, 22 Dec 2026, «Phase 5 accepted»).
- [x] An update over 0.40.0 keeps every game and milestone; a copy saved and brought back keeps the Lattice's grids, which play on.
- [x] At twice the text size and on an open foldable nothing is cut on the Lattice's page, the grid and its end; the nine by nine grid read and touched on the owner's phone.
- [x] TalkBack through a whole grid. The owner's, on CI's APK of 0.50.0.

### Phase 6 — Everything, as one app (0.60.0)

The last of the road (§15, 22 Dec 2026, «Rule and Line leave the road»), planned to the detail a session builds from (§15, 22 Dec 2026, «Phase 6 planned»): §4.11 (how the Lattice is calibrated), §4.12's cases, §4.17 (Slide's and the Lattice's first lines), §6.3 (the contract), §7.11 (the other games under today's card), §7.16 (the Notebook's door), §7.20, §7.21 and §7.23 (the words). No new game, no new way to play, no version of the database, no key in the settings, no new dependency. Its board is drawn and seen, with the planning, and Open 105 to 109 were answered by the owner, who took every proposal (§15, 22 Dec 2026, «Open 105 to 109 closed»): nothing waits for an answer. Six steps, each a session and a PR, in this order.

- [x] Planned in its own entry of the log before it is built (22 Dec 2026; §15, «Phase 6 planned»), with its board drawn
- [x] **Step 1, the domain and the data** (22 Dec 2026; §15, «Phase 6, step 1: the domain and the data»). `SlideLesson` and `LatticeLesson`, `Lessons.slide` and `Lessons.lattice`; `SlideRepository.linesDue(mode)` and `LatticeRepository.linesDue()`, read from the games kept. Tested: every line of §4.12's Phase 6 that is the engine's, and through Room the lines due before, during and after a kind's first game, with a copy brought back.
- [x] **Step 2, the start page and the words** (22 Dec 2026; §15, «Phase 6, step 2: the start page and the words»). The other games' card (§7.11) in the place of the two at the foot; the Notebook's door (§7.16) and the Lattice's page opened on a number; the welcome's and the level's lines (§7.20); how to play's Slide with its second picture (§7.23). Tested from states, in the three languages, at twice the text size, at 320 and 360 dp, on an open foldable; TalkBack's sentence for each row.
- [x] **Step 3, the first lines** (22 Dec 2026; §15, «Phase 6, step 3: the first lines»). The box moved to the design system; Slide's board and the Lattice's grid saying their lessons (§7.21). `SlideTalkBackTest` and `LatticeTalkBackTest` walk a first game of each kind; a test holds each lesson to two lines at 360 dp in the three languages, and the pages of a Problem and of the 36 to the height they have; `SlideHandTest` and `LatticeHandTest` find the keys still while a lesson changes.
- [x] **Step 4, the start-up and the README's pictures** (22 Dec 2026; §15, «Phase 6, step 4: the start-up and the README's pictures»). The Baseline Profile by hand, by package, as the twin's (`app/src/main/baseline-prof.txt`: the start, the first run, the start page, the four games and what they stand on), with a test that refuses a rule naming code no longer there. `ReadmeScreenshots` in each module that has a picture, run on request alone (`./gradlew test -PupdateScreenshots`, whose property the build has already), writing `docs/screenshots` at 786 by 1704; CLAUDE.md's last section says it.
- [x] **Step 5, the Lattice's levels** (22 Dec 2026; §15, «Phase 6, step 5: the Lattice's levels»; §4.11; Open 109), once the owner has said what each rung is. `tools/make_lattice.py` with what a rung found easy or hard asks, its files made again, `tools/reference/lattice.py` and `LatticeReference` with them, §4.11's table measured anew; the owner plays the rungs that changed. With none to change the step is this line ticked: **so it was**, the owner finding every rung right.
- [x] **Step 6, the contract, and version 0.60.0** (22 Dec 2026; §15, «Phase 6, step 6: the contract, and version 0.60.0»). §6.3's list, each with its test, and the tests saying what they are from 1.0.0; the whole app read once more in the three languages and by TalkBack from the first run to each game's end; `thatsthenumber.versionName` to 0.60.0; `CHANGELOG.md`'s 0.60.0; the README's features, roadmap and pictures.

**Acceptance:**
- [ ] On a phone where the app is new: the first run, the guided game, then Slide and the Lattice found from the start page without scrolling far, and a first game of Quotients and of the Lattice begun from their lines alone.
- [x] The Lattice's levels judged by the owner's hand on the real page, and calibrated if they ask it (moved from Phase 5): all right, none calibrated (22 Dec 2026).
- [ ] An update over 0.50.0 keeps every game, milestone and solved grid, and says no first line of a game played already; a copy saved on 0.50.0 is brought back.
- [ ] At twice the text size and on an open foldable nothing is cut on the start page and under the boards.
- [ ] TalkBack through the start page and a first grid. The owner's, on CI's APK of 0.60.0.

### 1.0.0 — The first release, when the owner chooses

Not a phase: nothing is built in it. When the owner asks: §6.3's contract begins, and the plan, the code's comments and `tools/` say so in the present; `CHANGELOG.md`'s 1.0.0 says what the app is; `thatsthenumber.versionName` to 1.0.0; the log is archived (How it is made); `release.yml` rehearsed by hand; the tag pushed.

### Google Play and F-Droid (optional, later)

Not scheduled.

---

## 12. Testing strategy

- **The domain first**: every rule that decides a step, a clue, a direction, a puzzle, a date or a streak has its test before its page.
- **Whole ranges, not samples**: Target's base pool walked whole (every puzzle's shortest way of two steps, none of one); every clue tested over every number of every range; a year of each level's dailies generated and checked (Target's fewest steps, Riddle's clues leaving one number); every shipped grid solved.
- **What is true of a number is walked whole**: every fact of the card for every number from 1 to 9999, against `tools/reference/facts.py`, which computes each a second way (Phase 2).
- **What is generated is pinned**: the seeded generator by its first values, the base pool by its count, ends and checksum, the orders by their first places and checksums, the puzzles of seven dates and the first free games against `tools/reference/games.py`.
- **Pages from states**, with `assertAccessible()`, `walkPage()` and their screenshots. The README's pictures are drawn from the same states, on request (Phase 6).
- **What is made by a script is made again** (Phase 3): `tools/make_sounds.py --check` fails if the sounds in the build are not its output; the card's forms are pinned at the family's reference grants (`CardFitTest`) and laid out wider than measured (`WidgetFitTest`), and its gallery writes its screenshots as a page's tests do.
- **What TalkBack hears, walked** (Phase 3, step 7): a whole game of each kind, the guided game and a free game left are played through their view models on Room and the real engine, touched as a TalkBack player touches (a double tap on what is read), and after every move the test writes down what the phone would speak (`TalkBack` in `:core:testing`: the page looked at every 100 ms as Compose looks, a change of a live region's words heard if the page's view gives that region to a service that asks for it, a live region that appears with words, and words covered by others, counted against the page); the end card is read through as a swipe reads it; the card's rows are read in its three forms through a day (`CardTalkBackTest`); a game of each of Slide's modes is walked the same (`SlideTalkBackTest`, Phase 4, step 7), and the Lattice's grids (`LatticeTalkBackTest`, Phase 5, step 7), where the test also reads the state the phone puts before a node's words (`TalkBack.state`). A sentence is pinned in the three languages.
- **The whole app, walked** (Phase 6, step 6): `WholeAppTalkBackTest` (`:app`) opens the real activity on the real graph, a phone where the app is new, and goes by double taps from the first run through the guided game to the end of today's Target and Riddle, a Problem, a Quotients board, Make the 256, a classic and the first grid, then the Notebook, the progress page, Settings, the licences and Your data, in the three languages. It opens the doors between the pages, which the tests of one page do not; on every page it asks for a heading, `assertAccessible()` and no word covered. It plays the day it runs on, whose number it reads on the page, and writes all that is read to `app/build/talkback`, a file a language: read them after a change of words.
- **A page's motion, with the clock stopped**: the test tells the page of every state it writes and counts each moment from the frame that draws it; a view model's test has the database answer on the thread that asks. A test that is red once and green once on the same files is a fault to find, not a run to repeat (§15, 19 Dec 2026, in the archive).
- **What is frozen is played again whole** (Phase 4): every line of Slide's six files is played along its way and searched for a shorter one, every time the tests run (`SlideFilesTest`).
- **The Lattice's 780 grids are solved every time the tests run** (Phase 5): by the app's reasoning at their level, and by a second solver that shares no code with it (`LatticeFilesTest`); `tools/make_lattice.py --check` makes them again in CI.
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
| Target too easy or too hard for a person | The levels' steps are a search's (§4.9); the owner found the prototype's right; the help shows a step without playing it; the levels may change until 1.0.0 |
| A Riddle that cannot be won | It cannot happen: every clue set leaves its number alone, and a year of every level is checked in a test (§4.3, §12) |
| The whole app far away, and nothing in the owner's hands meanwhile | Every phase ends on a version that can be installed |
| A wrong fact on a card or in a clue | Facts and clues computed and tested over whole ranges; notes with a checked source, read by the owner |
| A generator that must change after the first release | It cannot: from 1.0.0 the rules, the seeds and the files are fixed (§6.3), and a game begun keeps its puzzle |
| Problems that are not puzzles | The entry rule was settled on a prototype (Open 9); every problem shipped is searched again by a test, its fewest checked and its way played |
| A frozen file too long to make again | The advanced Problems take hours: made once by hand, from fixed seeds, the same lines every run, and checked by a test, never by the build (§6.5) |
| A grid with two solutions | It cannot ship: a grid is kept only if reasoning without a guess finishes it, and a second solver counts its solutions in a test (§6.5) |
| The Lattice's levels wrong for the hand | Accepted on the prototype, then all found right by the owner (§4.11; §15, 22 Dec 2026): should playing on say otherwise, the files can be made again until 1.0.0, and a game begun keeps its grid |
| A name or a look too near another's | Own names and own look throughout; the registers checked by hand before the release (Open 4, done 19 Dec 2026) |
| A new session builds on what it guesses | A phase is planned before it is built, in the repository; `tools/reference/` gives the engine's tests values that do not come from the engine |

---

## 15. Decisions log and open questions

### Open

What is still to decide, in one place, each with a proposal. A new question is written here and asked before it is built. The questions the first period closed are in `docs/planning/01-2026-12-18-to-19.md` (Open 1 to 7, 11, 14 to 23), the second's in `docs/planning/02-2026-12-19-to-20.md` (Open 8, 12, 13, 24 to 64), the third's in `docs/planning/03-2026-12-20-to-22.md` (Open 9, 65 to 86).

- [x] **10. The Lattice's signs and the boxes** (§4.11; on the prototype, §15, 22 Dec 2026). Three rules for the signs, side by side: some signs, "divides" alone; some signs, and a second one, ×, for two neighbours whose product is N; every sign drawn, a border without one saying that neither divides the other. On the 36, boxes of nine or none. **Proposal, before the owner plays**: every sign drawn, since it is the only rule in which "neither divides the other", what this grid has and a plain one has not, is a clue, and since it opens about twice the cells at a time; what it costs is a fuller drawing on the large grids, which the hand judges. No boxes: they are the nine-by-nine genre's rule, not the number's. **Closed by the owner** (§15, 22 Dec 2026, «The Lattice's prototype played»): the proposal taken, every sign drawn and no boxes.

- [x] **87. The Lattice's levels and its ladder** (§4.11; on the prototype). Eight numbers, 8, 6, 16, 12, 18, 24, 30, 36, and in each up to three levels, by the hardest step a grid asks. **Proposal**: the levels as drawn, and the ladder begun at 8 and 6 with few grids each, 16 left out if it adds nothing to 8; settled on the times the owner reads at the end of each grid. **Closed by the owner** (§15, 22 Dec 2026, «The Lattice's prototype played»): the proposal taken, the levels as drawn, to be calibrated by playing more; 16 is asked again with the ladder (Open 91).
- [x] **88. The notes in a cell** (on the prototype). By hand, or written by the app from the numbers and signs placed; on the grids of eight and nine as dots, each in its divisor's place on the keys, or as small numerals (about 6 dp on a 360 dp phone). **Proposal**: by hand, the app's own as a switch; dots on the large grids. **Closed by the owner** (§15, 22 Dec 2026, «The Lattice's prototype played»): the proposal taken.
- [x] **89. The keys** (on the prototype). In the number's shape (12 as 1 2 4 over 3 6 12, so that a key divides those to its right and below it), or in a row by size. **Proposal**: the shape: it teaches what the grid asks without a word. **Closed by the owner** (§15, 22 Dec 2026, «The Lattice's prototype played»): the proposal taken.
- [x] **90. A mistake and the help** (on the prototype). Two numbers that cannot stand together shown at once, or only when "Check" is touched; the help says where the next number is and why, and a second touch sets it. **Proposal**: a clash shown at once, since it is there to be seen; a number wrong but not yet in a clash only on asking; the help as drawn, its use marked as Target's is. **Closed by the owner** (§15, 22 Dec 2026, «The Lattice's prototype played»): the proposal taken.
- [x] **91. The ladder's length** (§4.11). The prototype made grids without end; the vision has them frozen. **Proposal**: 780, fifty at each level of 12, 18, 24, 30 and 36, ten at each of 8 and 6, whose small grids are few; 16 left out, a chain as 8 is, on which every border has a sign; every grid open from the start, the order only proposed. The alternatives: 16 kept, ten a level; a hundred grids a level instead of fifty. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **92. A grid of the day** (§4.11). **Proposal**: none. The Lattice is the slow game, a ladder climbed at one's own pace; the day has Target, the Riddle and Slide's seven already. The alternative: one grid a day, the same for everyone, today's only as Slide's. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **93. The Lattice's place** (§4.11, §7.11, §7.27). **Proposal**: a page of its own from a card at the start page's foot, under Slide's; not in the calendar, the streaks, the Notebook or the home-screen card. Its seven numbers would tell the Notebook little: they are always the same. The alternative: a number whose grid is solved enters the Notebook as found. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **94. What counts as a help** (§4.11). The help sets a number only at a second touch, but its first touch already says where and why; and "Check" says what is wrong. **Proposal**: both count, the help each time it names a new cell or shows a wrong number, a Check only when it finds one; so "without help" means what it says. The alternative: only a number set by the help counts. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **95. The Lattice's milestones** (§4.8). **Proposal**: three, Every shape (a grid solved for each of the seven numbers), The great lattice (an Advanced 36 without help), A hundred grids. The alternative: the first two. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **96. The Lattice's statistics** (§7.17). **Proposal**: the fourth game of the progress page, the four in two rows of two; the grids solved, a row a number, how many without help. No time and no share won, since no grid is lost. The alternative: only on the Lattice's own page. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **97. The Lattice's colours** (§7.2, §7.29). **Proposal**: the given numbers the ink blue tiles, the player's in the page's ink on a quiet cell, the chosen cell amber, the signs in ink; the pavone on none of them, and on the end's line as for Slide's wins. The alternative: the player's numbers as blue tiles too, the given ones told by a mark. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **98. The Lattice's sounds** (§6.6). **Proposal**: none new, the ones the app has: a key's tick for a number set, the refusal for a clash, the clue's bell for the help, the win. The alternative: a sound of its own for a row or a column completed. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **99. Sharing a grid** (§7.29). **Proposal**: as text and as a picture of the grid as it begins, blank with its signs, never a number of its solution. The alternative: not shared. **Closed by the owner** (§15, 22 Dec 2026, «Open 91 to 99 closed»): the proposal taken.
- [x] **100. The actions, and the 36's height** (§7.28; on step 3's board). Five actions in one row are too narrow for their words: on a 360 dp phone "Controlla" breaks in the middle at the normal text size, and the Spanish words are longer; and an advanced 36 takes 794 dp where an 800 dp phone leaves 752 between its bars, "Start again" below the screen. **Proposal**: the six actions in two rows of three (Undo, Clear, Notes; Help, Check, Start again), two to a row at large text sizes; on a number with three rows of keys, the keys 48 dp high instead of 56 and the gaps 8 dp, so that the 36 takes 752 dp (12, 24 and 30: 728; 8: 646); and the rule reworded to hold its three lines with the sign whole: "Each divisor of 36 stands once in every row and column. The sign looks at the one that divides: 2 < 36. No sign: neither divides the other."; "Ogni divisore di 36 sta una volta in ogni riga e colonna. Il segno guarda chi divide: 2 < 36. Nessun segno: nessuno dei due divide l'altro."; the Spanish in §7.28. The alternative: as planned. **Closed by the owner** (§15, 22 Dec 2026, «Phase 5, step 3: the board seen»): the proposal taken.
- [x] **101. The dots of the notes on 8 and 9** (§7.28; on step 3's board). A dot says its divisor by its place alone, and with some missing the places are hard to tell. **Proposal**: the places with no note drawn as faint dots. The alternative: only the notes' dots, as planned. **Closed by the owner** (§15, 22 Dec 2026, «Phase 5, step 3: the board seen»): the proposal taken.
- [x] **102. The grids still to play on the Lattice's page** (§7.27; on step 3's board). Planned as the Notebook's numbers not met, a faint numeral, though each is a button that opens a grid. **Proposal**: an open cell as the board's, its numeral in the page's ink; the Notebook stays as it is. The alternative: as planned. **Closed by the owner** (§15, 22 Dec 2026, «Phase 5, step 3: the board seen»): the proposal taken.
- [x] **103. The cells a help names** (§7.28; on step 3's board). When two or three cells that share their numbers lead the help, the sentence says that they are there and not which. **Proposal**: those cells with a dotted ring until the next move; the engine hands them already (`LatticeReason.Group`). The alternative: the sentence alone, as planned. **Closed by the owner** (§15, 22 Dec 2026, «Phase 5, step 3: the board seen»): the proposal taken.
- [x] **104. A grid full with a clash** (§7.28; on step 3's board). The plan does not say what the line over the grid reads. **Proposal**: "Full, but something clashes", "Piena, ma qualcosa si scontra", "Llena, pero algo choca". The alternative: "0 to fill". **Closed by the owner** (§15, 22 Dec 2026, «Phase 5, step 3: the board seen»): the proposal taken.

- [x] **105. Where the other games stand on the start page** (§7.11; on Phase 6's board). They are the last two cards of six: at 360 by 800 dp Slide begins 2.3 screens down, the Lattice 2.6. In both ways below they stand right under today's card, which stays the first thing seen. **Proposal**: one card with two rows as today's, a small picture at each one's start: it speaks as the rest of the page, holds at every text size, and is the twin's shape (a way to play is a row, never one more card). The alternative: two tiles side by side with a larger picture, seen sooner on a small phone, one under the other at large text sizes. **Closed by the owner** (§15, 22 Dec 2026, «Open 105 to 109 closed»): the proposal taken.
- [x] **106. The first game of Slide and of the Lattice** (§4.17, §7.21; on the board). The rule stands under the board, and nothing says what to do first. **Proposal**: first lines, as the Riddle's (Open 61), said at their moment in a first game that counts: five for the Lattice, whose first grid, of 8, is a lesson already; two for each of Slide's rules, Quotients the one that needs them most. The alternative: a guided grid as Target's guided game, counted nowhere, one more thing to build and to play before playing. **Closed by the owner** (§15, 22 Dec 2026, «Open 105 to 109 closed»): the proposal taken.
- [x] **107. The words the first run and how to play were left with** (§7.20, §7.23; on the board). **Proposal**: the welcome's first promise names Slide and the Lattice; "For both games" becomes "For the day's two games"; how to play says Quotients' rule, with a second picture; the guided game stays. The alternative: as they are. **Closed by the owner** (§15, 22 Dec 2026, «Open 105 to 109 closed»): the proposal taken.
- [x] **108. The Lattice and the Notebook** (Open 93 read again; §7.16; on the board). **Proposal**: Open 93 stands. The Notebook gathers numbers found, and a Lattice's number is written on its door; they would be the same seven of 999; the milestone of ninety numbers would say something else; Slide's stay out by the same rule. What the app lacks is a bridge, so the card of one of the seven, opened in the Notebook, has a row that leads to its grids. The alternatives: no door; or the seven entering as "found", as Open 93's own alternative said. **Closed by the owner** (§15, 22 Dec 2026, «Open 105 to 109 closed»): the proposal taken.
- [x] **109. How the Lattice's levels are judged** (§4.11). **Proposal**: the owner plays the first and the last grid of each of the 18 rungs (1 and 10 on 8 and 6, 1 and 50 on the others), and says easy, right or hard; only the rungs found wrong are made again; one not judged stays. It can begin now, on 0.50.0, and nothing but steps 5 and 6 waits for it. The alternative: the levels fixed as they are. **Closed by the owner** (§15, 22 Dec 2026, «Open 105 to 109 closed»): the proposal taken.
- [x] **110. What TalkBack hears of a first Problem's first line** (§7.21; asked by Phase 6's step 3). `SlideLesson.ENTERS` says "the ringed one" and "the amber arrows", which are for the eye, and is told as it is written: the Lattice's sign has a sentence of its own to be read, and this one has none. Nothing is lost, since the panel reads the tiles to come and each cell says what would enter it, but the line does not say so. **Proposal**: a read form, the drawn one staying: "The next tile is the first of those coming. A cell says when it would enter there." · "La prossima tessera è la prima di quelle in arrivo. Una casella dice quando entrerebbe lì." · "La próxima ficha es la primera de las que llegan. Una casilla dice cuándo entraría allí." The alternative: as it is. **Closed by the owner** (§15, 22 Dec 2026, «Open 110 closed»): the proposal taken, and built.
- [x] **111. What Settings says of the games' keeping** (§7.22; asked by Phase 6's step 6). About says "That's The Number sends nothing: your games stay on this phone." The first half is always true; the second is not when Android's own backup is on, which copies the database to the player's account, as Your data says two pages away ("…in Android's own backup when it is on, and in any copy you save"). **Proposal**, the twin's own words: "That's The Number sends nothing. A copy of your games leaves this phone only when you save one, or when Android's own backup takes it." · "That's The Number non invia nulla. Una copia delle tue partite lascia il telefono solo se la salvi tu, o se la prende il backup di Android." · "That's The Number no envía nada. Una copia de tus partidas sale del teléfono solo si la guardas tú, o si la toma la copia de seguridad de Android." The alternative: as it is. **Closed by the owner** (§15, 22 Dec 2026, «Open 111 closed»): the proposal taken, and built.

### Log since 22 Dec 2026, the Lattice's prototype played

The log until «Open 24 to 31 closed, and the later games kept» (18 and 19 Dec 2026), with the first plan's §4 to §7 and its Phases 0 to 2, is in `docs/planning/01-2026-12-18-to-19.md`; the log from «The new daily planned» to «Phase 3, step 3: the board drawn» (19 and 20 Dec 2026), with Phases 1 and 2, in `docs/planning/02-2026-12-19-to-20.md`; the log from «Phase 3, step 3: the board seen» to «The Lattice's prototype» (20 to 22 Dec 2026), with Phases 3 and 4, in `docs/planning/03-2026-12-20-to-22.md`; all frozen, `docs/planning/README.md` indexes their headings.

### 22 Dec 2026 — The Lattice's prototype played: Open 10 and 87 to 90 closed (owner: "Ho provato e accetto le tue proposte. Poi giocandoci di più al massimo calibriamo meglio.")

- **Every proposal taken**: every sign drawn, so that a border without one says that neither divides the other, and no boxes (10); the levels as drawn, by the hardest step a grid asks, the ladder begun at 8 and 6 with few grids (87); the notes by hand, the app's own as a switch, dots on the large grids (88); the keys in the number's shape (89); a clash shown at once, a wrong number only on asking, the help as drawn and its use marked (90).
- **The levels may move**: the owner calibrates them by playing more. So the files can be made again until the app is whole (§6.5), and Phase 5's acceptance asks for the levels to be judged on the real page.
- **16** was to be left out "if it adds nothing to 8", on the times the owner read; none were given, so it is asked again, with the ladder's length (Open 91).
- **Next**: Phase 5 planned, the next entry.

### 22 Dec 2026 — Phase 5 planned (owner: "Continua con il piano e pianifica la fase 5", asked with Phase 4's acceptance and carried out once the prototype was played)

- **The planning session** (How it is made): it builds nothing, and changes the documents and `tools/` only.
- **Read**: the vision, this plan, the prototype's engine and page, whose rules §4.11 now writes, and Slide's part of the plan as built, whose shape the Lattice follows.
- **Written**, to Phase 1's detail: §4.11 whole, §4.8's three milestones, §4.12's Lattice cases, §5 (version 4, `lattice_games`, `LatticeRepository`, `lattice_notes`, the backup file's `lattice`), §6.5 (the seven files), §6.6, §7.2 (the cells and the signs), §7.11, §7.17, §7.22, §7.23, §7.27 to §7.29 with their words, §8, §1, §2, §11 (seven steps and the acceptance), §12, §14; the vision's Lattice and its answer 15. The State and CLAUDE.md follow.
- **Measured**: `tools/measure/lattice_pool.py`, §4.11's rules in Python: fifty grids of each kind, 900 in 45 s of one core, so the files are cheap enough for CI to make again. Written first, the script gave a grid of 8 nine numbers where the prototype gives it one to four: it laid what a border forbids on the wrong cell. Mended, it agrees with the prototype, and it now stops if a grid's reasoning ends on another grid.
- **Found**: 8 and 6 have few different grids, 35 and 28 of fifty once turned, mirrored or with their primes exchanged, so ten a level; from 12 up, all fifty are different.
- **Decided where the plan asked no question**, each for the owner to see:
  - **No grid is ever lost**, and any number of them can be under way: no "Leave this one?", no "missed". A game of patience is put down and taken up.
  - **No level of the player's in Settings**: the page opens where the ladder was left.
  - **Within a level the grids stand in order**, from the one that shows the most cells to tell at a time to the one that shows the fewest.
  - **A border with no sign can clash too**, and the line says why ("There is no sign here, and 2 divides 4."): without it a full grid could look right and not be.
  - **The app's notes are no help**, and the two kinds of notes are kept apart, so the switch loses nothing.
  - **A game is its grid and its moves**, notes among them, as every other game's (§3); the signs are never stored, since the solution says them.
  - **The figure of the divisors**, from the prototype's end, stays on the Lattice's end card.
  - **TalkBack reads all of a cell's borders**, the silent ones too: they are the clues.
- **The log archived** (How it is made: this entry would have taken it past ~80 KB): 20 to 22 December 2026, with Phases 3 and 4 (built and accepted) and the questions it closed, moved to `docs/planning/03-2026-12-20-to-22.md` without changing a line, and the index written again by `tools/planning_index.py`.
- **Asked of the owner**: Open 91 to 99, each with its proposal: the ladder's length (91), a grid of the day (92), its place (93), what counts as a help (94), its milestones (95), its statistics (96), its colours (97), its sounds (98), sharing (99). Nothing of Phase 5 is built before they are answered.
- **Next**: the owner's answers; then step 1, the engine and its files.

### 22 Dec 2026 — Open 91 to 99 closed (owner: "Accetto le proposte. Fai commit e push e prepara la PR.")

- **Every proposal taken**: a ladder of 780 grids, fifty a level from 12 up and ten a level on 8 and 6, 16 left out, every grid open from the start (91); no grid of the day (92); a page of its own from a card under Slide's, outside the calendar, the streaks, the Notebook and the home-screen card (93); the help counted when it names a new cell or shows a wrong number, Check only when it finds one (94); three milestones, Every shape, The great lattice, A hundred grids (95); the fourth game of the progress page, a row a number (96); the given numbers in ink blue, the player's in the page's ink, the chosen cell amber, the pavone on the end's line alone (97); no new sound (98); a grid shared as text and as a picture of how it begins, never its solution (99).
- **Written**: nothing changes in the rules, which were written on these proposals; Open 91 to 99 closed, §11, the State, CLAUDE.md.
- **Next**: Phase 5's step 1, the engine and its files.

### 22 Dec 2026 — Phase 5, step 1: the engine and its files (owner: "Parti con il passo 1 della fase 5")

- **Built**. In `:core:model` (`Lattice.kt`): `Relation`, `LatticeGrid`, `LatticeNotes`, `LatticeMove` (`Put`, `Clear`, `Note`, `Strike`), `LatticeRefusal`, `LatticeStatus`, `Clash` (`Twice`, `Sign`, `NoSign`), `LatticeReason`, `LatticeHint` (`Next`, `Wrong`), `LatticeState`, `LatticeRecord`, `LatticeRecords`; `Milestone`'s three (`EVERY_SHAPE`, `GREAT_LATTICE`, `HUNDRED_GRIDS`). In `:core:domain`, `lattice/`: `LatticeLadder`, `Lattices` with a number's `LatticeFrame`, `Reasoner`, `Lattice` (`start`, `play` answering `Moved` or `Refused`, `undo`, `startAgain`, `help`, `check`, `wrong`, `resume`), `Clashes`, `LatticeNotesOf`, `KeyShape`, `LatticeGrids`, `LatticeRecords.of`; `Milestones` reading the Lattice's counted grids beside the daily's and Slide's, `Milestones.LATTICE`. In `:core:data`, the three names `Stored` keeps; in `:core:designsystem`, their words in the three languages (§7.17's).
- **Made**: `python tools/make_lattice.py`, 12 seconds on four cores, half a minute of one; 780 lines, 49 KB. The same lines at every run, whatever the jobs and on Python 3.11, 3.12 and 3.13: of `random` it uses `random()` alone, the one method Python promises not to change. CI runs its `--check` beside the sounds'.
- **Tested**: `LatticesTest` (the ladder, the lines and borders, the keys' shape, every clash); `LatticeTest` (§4.12's moves and help, a grid of each number taken up equal at every move of a whole game, the help from any half of a grid's right numbers); `LatticeFilesTest` (every grid finished by its level's steps and by no fewer; one solution, by a solver that only tries and counts; no two the same; each level's order; the counts, first lines and checksums; the help followed through all 780 grids, equal to the reference's number for number and reason for reason); `LatticeRecordsTest`.
- **Found by the reference**: the engine first read a border's bare meaning on cells already narrowed by other borders, so that step 1 did a part of step 2's work and grids of Intermediate looked finished by Base's step alone. The files were right; the engine was mended.
- **Decided where the plan said nothing**, each for the owner to see (written into §4.11):
  - **The steps have an order**, so the help names the same cell on every phone; of several groups it says the last, the one that was needed, where the prototype said the first.
  - **What was shown already is no new help**: the same cell, or the same wrong numbers, asked again by the help or by Check with nothing played since, count once.
  - **Two equal neighbours clash in their line alone**: said of their border, "2 does not divide 2" would be false.
  - **A strike needs a note of the app's to strike**; and a cell's strikes stay under a number set on it, as on the prototype, while its notes by hand go, as §4.11 says.
  - **The three milestones stay off the progress page until the Lattice's statistics join it** (step 6), as Slide's six did.
- **For step 4**: the help standing (`LatticeState.hint`) is not saved with the game; the page keeps it in its saved state, or a help asked again after the process is gone would count twice.
- **Not yet**: the data (step 2), every page (steps 3 to 7). Nothing changes for the player yet, so `CHANGELOG.md` has no line.
- **Next**: Phase 5's step 2, the data.

### 22 Dec 2026 — Phase 5, step 2: the data (owner: "Parti con il passo 2 della fase 5")

- **Built**. In `:core:data`: version 4 of the database, `LatticeEntity` (`lattice_games`), `LatticeDao`, `Migration3To4`, the schema exported (`4.json`, its hash in `SchemaTest`'s `COMMITTED`); `Stored`'s Lattice statuses, notes, solutions, given cells and moves; `LatticeRepository` (`grid`, `practice`, `load`, `save`, `observeLadder`, `observeCounted`) with `SavedLattice`, and `LatticeRows.kt`, where a row is read into a game for the repository and the backup's check alike; `lattice_notes` in the settings; `BackupRepository` copying, checking and bringing back the Lattice's games. In `:core:domain`: the backup file's `BackupLattice`, `Backup.lattice` and `BackupSettings.latticeNotes`. In `:core:model`: `LatticeStanding`, how a grid opened stands, and `UserSettings.latticeNotes`.
- **Tested**, through Room and the real engine, the repository made anew at every ask: `LatticeRepositoryTest` (a grid begun once whoever asks, and the same one once solved; one of each number and level read back as its file has it; a grid the ladder has not; every kind of move taken up as it was, and undone one by one; a help kept through an undo and a start again; several under way at once; the last number wrong and then right; a practice counting nowhere; Every shape at the seventh number, The great lattice not with a help, the hundredth grid and not the ninety-ninth); `SchemaTest` (a version 3 file with a game of each kind, one of each of Slide's modes and two milestones taken to version 4 and played on, the table's columns and index); `BackupRepositoryTest` (the Lattice's games of every kind through a file and back, one with its notes played on; thirty damaged copies refused); `StoredTest`, `SettingsRepositoryTest`, `BackupCodecTest`.
- **Decided where the plan said nothing**, each for the owner to see (written into §5 and §7.27):
  - **A grid opened and not played still waits**: it is "to play" on the ladder and not under way, as an untried game is everywhere else, and so is one started again and left. `played_at` is empty while no move stands on the grid. Its helps stay counted.
  - **The same state saved twice does not move the grid to the top**: when it was last played changes only with a move, an undo or a help.
  - **The check looks at the place on the ladder first**, before any arithmetic, so a copy changed by hand with an enormous number is refused at once.
  - **"Games played" and "games under way" in Your data count the Lattice's from now** (§7.18 says so): a restore replaces them, so its question must not say that nothing is lost. Step 6 has the page's own look at it.
- **Measured** (on the build machine, no phone): the check of a copy with the whole ladder in it: its 780 grids finished by their level's steps in 0.8 s at the first run and 0.5 after, their moves played again in 0.2 and 0.1; the longest of lines, the 560 notes the app gives an advanced grid of 36 all struck, taken up in 0.06 s. The check runs off the main thread, as it did.
- **Not yet**: every page (steps 3 to 7). Nothing changes for the player yet, so `CHANGELOG.md` has no line. **An APK built from here takes the phone's database to version 4**, and an older APK does not open it again: from now on version 4 is a contract too.
- **Next**: Phase 5's step 3, the board, which stops for the owner's look.

### 22 Dec 2026 — Phase 5, step 3: the board drawn (owner: "Parti con il passo 3 della fase 5")

- **Drawn** with the real components and the ladder's own grids, on a 360 dp phone, light and dark, in English and Italian, as a private page of pictures (https://claude.ai/artifact/EJwyquxmva1Ykq87mq6GQi): the Lattice's page with nothing played, half climbed and with a number whole; the grid of 8, 12, 24, 30 and 36 at its moments (a cell chosen, a given number touched, notes by hand and by the app, a clash of each kind, the help, a Check, full with a clash, Start again asked); the end with the figures of 8, 12, 24, 30 and 36, and the picture shared; the start page's card in its three lines; the progress page's Lattice and its three milestones; Settings' row and how to play's picture; the text at twice its size.
- **Found**, asked as Open 100 to 104, each drawn both ways; the rest of the page wears the proposals.
- **Drawn where the plan said nothing**, each for the owner to see:
  - **A clash's ink follows its ground**: the dress's error on an open cell, `#FFB4AB` on the ink blue (6.3:1), `#8C1D18` on the amber (5.1:1). When there are several, all are marked and the line says one, a line's before a border's. A Check marks a wrong number the same way, and its line tells the two apart.
  - **The ring of the numbers equal to the chosen one** is white on a given tile, the page's ink elsewhere.
  - **The chosen cell's row and column** go 55% of the way to the board's ground, in both dresses.
  - **The notes' numerals** are 21.5% of the cell, about 12 dp on a grid of six (17% made 9).
  - **A key** has the count still to place under its number; with none left, a check, and it fades to 62% but still answers. With Notes on the keys turn neutral and "Notes" is held in the page's ink.
  - **Undo and Start again** are quiet while there is no move.
  - **At the end** the grid stays whole, its signs at the 35% of a sign respected.
  - **The words**: "One solved of 50" needs a singular (§7.27), in Italian "Una completata su 50"; a grid is feminine in Italian, "Rigiocala, per esercizio", not Slide's shared masculine; the line of the divisors never breaks after its colon alone.
  - **The shared picture's** "Solved without help" is 56 px where a score is 96: it is a sentence.
- **Seen in the files**: 294 of the 780 grids begin with no given number, the signs alone enough: 8 Intermediate (8), 12 Intermediate and Advanced (46, 50), 18 (48, 50), 24 (45, 47); none of 6, 30 and 36. It follows from §4.11's generator, which takes away every given number the level's steps can do without. On the board such a grid begins with no blue tile, only its signs.
- **Not kept in the code**: the drawing's tests, its pieces and the lines it changed in the pages are taken away. Motion cannot be judged on stills: it waits for a phone, in step 4.
- **Asked**: the owner's look, and Open 100 to 104. Step 3 is ticked and §7 written when they answer.

### 22 Dec 2026 — Phase 5, step 3: the board seen (owner: "Accetto le proposte")

- **Answered**: Open 100 to 104, every proposal taken: the six actions in two rows of three, the 36's keys 48 dp high and the rule reworded (100); the places with no note as faint dots on 8 and 9 (101); a grid to play an open cell on the Lattice's page (102); the cells a help names in a dotted ring (103); "Full, but something clashes" (104). The board stands as drawn, with what it drew where the plan said nothing.
- **Written**: §7.2 (a clash's ink by its ground, the rings, the row and column), §7.27 (the grids to play, the divisors' line, the count's singular), §7.28 (the line over the grid, the dots, the clashes said, the keys used up, the actions, the heights, the words with the Spanish), §7.29 (the signs at the end, the feminine, the picture's sentence); Open 100 to 104 closed, step 3 ticked, the State; CLAUDE.md.
- **The drawing's measures**, for steps 4 and 5, in shares of a cell with its margin: the margin 8% a side on four and six, 10% on eight and nine; a sign's stroke 5.5%, 9% in a clash, its half height 11% and its half depth 6%; a note's dot 6% in radius, an empty place 4.5%; the clash's dashed ring 4.5% of the cell's side thick, 1.6 dp at the least; the stroke under a clashing number 4.5%, 1.5 dp at the least. `DivisorFigure`: tiles of 40 dp, 56 dp from row to row, up to 84 dp from column to column, lines of 2 dp.
- **For step 4**: the Spanish was not drawn: "Empezar de nuevo" is the longest of the actions, and in a third of the column it may take two lines, which a 48 dp button should hold; to be looked at in the page's pictures. 294 grids begin with no given number, so the page's tests take one of them too. The motion waits for a phone.
- **Next**: Phase 5's step 4, the grid's page.

### 22 Dec 2026 — Phase 5, step 4: the grid's page (owner: "Parti con il passo 4 della fase 5.")

- **Built**. `:feature:lattice`, in the build and in the app: `LatticeUiState` (the whole page from one game: the cells with their notes and their borders as TalkBack reads them, the borders, the keys in the number's shape with what is left to place, the line over the grid, the line under it, the moment), `LatticeViewModel` (each touch made into a move, asked of the engine and saved as it is made, one after the other; the hand in the saved state), `LatticeScreen` with `Board` (the cells and the signs drawn, the pop, the shake, the wave), `LatticeParts` and `Texts`. In `:core:designsystem`: `NumberKey` (a number's key, blue, neutral while it writes notes), `QuietAction` quiet though it answers and held as a switch, `LatticeColors` (the board, a clash's ink by its ground), pinned by `ContrastTest`.
- **Tested**: `LatticeUiStateTest` (every number of the ladder at every fifth cell filled; a border said the same from its two cells; each clash and which is said; the help, its rings, the check; the room for whatever the help may say, on ten grids of every number and level played by the help alone); `LatticeScreenTest` (every number as it opens, each moment step 3 drew, the three languages, dark, 320 dp, twice the text size, an open foldable, a keyboard); `LatticeViewModelTest` (through Room and the real engine: a grid closed in the middle and taken up to its end, what is no move stored nowhere, both writers' notes, the help found again after the process is gone and counted once, undo, start again, a practice); `LatticeHandTest`, the clock stopped, the ink read off the drawing: the pop, the shake, the lift, the wave from the last number set, all still under reduced motion; what is felt, heard and told. In the design system `GameKeyTest` and `QuietActionTest`. Its pictures looked at beside the ones the owner approved.
- **Decided where the plan said nothing**, each for the owner to see (written into §7.28, «As built»):
  - **Two answers more**, for touches the plan had no words for: Clear on an empty cell ("The cell is already empty."), and, with the app's notes, a key whose note is not there ("The app has no note of 4 here.").
  - **Of several clashes** the last number's is said, since it is the one the player has just made.
  - **The help is put away by choosing another cell**, and asked again brings the same sentence back at no cost, until a move is made.
  - **Undo with no move still answers**, though it looks quiet; Start again does not.
  - **A touch that is no move is felt and not heard**: `refusal` is kept for a number that clashes.
  - **An undo brings a number back by its fade**, with no pop: only a number set pops.
  - **A grid solved** shows itself at rest and nothing under it until step 5 brings the end card, as Slide's board did; its win is already felt, heard and told.
- **Found**: the rule on 8 takes three lines in English and two in Italian, so its page is 666 dp in English and not 646, well inside the phone. "Empezar de nuevo" takes two lines in its button, which holds them.
- **Not yet**: nothing in the app opens the grid, since its doors are step 5's (the Lattice's page, the shell's places, the start page's card). **So the motion, left by step 3 to be felt on a phone, is felt after step 5.** The milestones a solving move answers are said by step 5's end. TalkBack's whole walk is step 7's. Nothing changes for the player yet, so `CHANGELOG.md` has no line.
- **Next**: Phase 5's step 5, the Lattice's page and its end.

### 22 Dec 2026 — Phase 5, step 5: the Lattice's page and its end (owner: "parti con il passo 5 della fase 5")

- **Built**. In `:core:domain`: `LatticeLadder.next` and `nearest`, `LatticeSpot`; `DivisorNet`, a number's divisors in their columns with the lines between them and two that no line joins; `ShareText`'s Lattice. In `:core:designsystem`: `DivisorFigure`; the end card's `Onward`, a next game named by the game itself, and what a practice keeps in each game's words; `ResultPicture`'s grid, its signs and its cells blank. In `:feature:lattice`: the Lattice's page (`LatticePageUiState`, `LatticePageViewModel`, `LatticePageScreen`), the end card (`LatticeEndCard`), what is shared (`Shared`), the milestones a solving move reaches kept for the end. In `:feature:home`: the Lattice's card, on the one Slide's card now shares. In the shell: `LatticeKey` and `LatticeGridKey`, a next grid taking the solved one's place.
- **Tested**: `LatticeLadderTest` (what comes next, all the way to none left), `DivisorNetTest`, `ShareTextTest`; `DivisorFigureTest`, every number's figure read off the drawing, its tiles and the middle of every line; `LatticePageUiStateTest`, `LatticePageScreenTest` (nothing played, half climbed, a number whole, the three languages, dark, 320 dp, twice the text size, an open foldable), `LatticePageViewModelTest` through Room and the real engine; the end in `LatticeScreenTest`, `LatticeHandTest` (it waits for the numbers to lift, it is told once) and `LatticeViewModelTest` (the next grid, the practice, a milestone found again after the process is gone); every sign of a shared picture checked against its solution, and no sign missing. The start page's card in its three lines. Its pictures looked at beside the ones the owner approved.
- **Decided where the plan said nothing**, each for the owner to see (written into §7.11, §7.27 and §7.29, «As built»):
  - **Past a number's last level, the next number is offered at the level just played**, or the nearest it has, not back at Base; and past 36 the ladder goes round.
  - **A choice of number or level holds until a grid is played.**
  - **A number whole says "all solved" to TalkBack**, since the check alone is not read.
  - **The sheet's own line**, "The grid as it begins, without its solution."
- **Found and mended**, in the design system, in every page that has segments:
  - **At twice the text size the segments' words were drawn at their smallest**, some 12 dp, under what they are at the usual size: the track gave them a line's height, a pixel short of it once rounded, and every size was refused. They are sized by their width alone now: they grow with the text and wrap between words. "Intermediate" stands whole on a 320 dp phone. Each name is as large as its own segment lets it be, so on a narrow phone at that size a short one stands larger than a long one beside it. `SegmentsBlockTest` measures it.
  - **A card's standing held together** was broken inside a word at twice the text size ("Int-ermediate"): past 1.15 times the usual text its parts no longer hold together.
- **Not yet**: the progress page's Lattice and its milestones, Settings' row for the notes and how to play are step 6's; TalkBack's whole walk and version 0.50.0 are step 7's, and `CHANGELOG.md` with it. **The motion can now be felt on a phone**, the grid being reached from the app: the number's pop, the clash's shake, the wave and the end's rise.
- **Next**: Phase 5's step 6, progress and settings.

### 22 Dec 2026 — Phase 5, step 6: progress and settings (owner: "parti con il passo 6 della fase 5")

- **Built**. **The progress page** (§7.17): `ProgressGame.LATTICE`, the four games in a `SegmentsBlock` of two rows of two; `LatticeStatisticsUi`, with a `LatticeRowUi` a number of the ladder, from `LatticeRecords.of`; the Lattice's three milestones after Slide's six, fourteen in all. **Settings** (§7.22, §7.23): "The Lattice's notes", the setting the Lattice's page keeps, and the Lattice's part of how to play with its picture. In `:core:designsystem`: the two writers' names and their line (`latticeNotesName`), said by two pages now; `LatticeShares`, how a grid is drawn, one place for the grid's page, the shared picture and how to play's. **No version of the database, no permission, no library.**
- **Your data** (§7.18): the Lattice's counts were step 2's; looked at here through the page itself, on a phone that holds the Lattice's games alone, and nothing had to change.
- **Tested**: `ProgressUiStateTest`, `ProgressScreenTest` (the four games, played and with none solved, one grid in the singular, a bar's length read off the drawing against another's, the milestones, the three languages, dark, 320 dp, twice the text size, an open foldable, reduced motion), `ProgressViewModelTest` through Room and the real engine (a grid under way and a practice counted nowhere, a grid solved counted at once, Every shape on its day); `SettingsScreenTest`, `SettingsViewModelTest`; `DataViewModelTest` (grids only opened, under way, solved, copied and brought back over another's). Its pictures looked at beside the ones the owner approved.
- **Decided where the plan said nothing**, each for the owner to see (written into §7.17 and §7.22):
  - **The levels' line in Settings** ("The level today's game opens at, and free play's.") stands under the four levels and before the Lattice's notes: at the group's foot it would have spoken of the notes too.
  - **At a large text size a row's "12 of 150" stands under its bar**, which would have had some 40 dp left beside it.
  - **A row read by TalkBack** says its number and its grids in words, since "12: 12 of 150" says neither.
- **Found and mended**: at twice the text size on a 320 dp phone the Riddle's name in Spanish was broken inside the word over its streak ("Adivi-nanza"): a game's name stays on one line there now, stepping down to fit.
- **Not yet**: TalkBack's whole walk, version 0.50.0, `CHANGELOG.md` and the README with its pictures, the progress page's and Settings' among them, are step 7's.
- **Next**: Phase 5's step 7, TalkBack and version 0.50.0.

### 22 Dec 2026 — Phase 5, step 7: TalkBack, and version 0.50.0 (owner: "parti con il passo 7 della fase 5")

- **The walk**. `LatticeTalkBackTest`: grids on their view model, Room and the real engine, played by double taps on what is read, each touch followed by what the phone would speak: a grid read as it opens, every cell with its borders; the touches that are no move; a number set, taken away by its own key and by Clear, and brought back; a clash of each kind with its two cells; the notes of both hands; the help with its second touch, and a grid of 6 by the help alone to its end; the check; the question; a keyboard's arrows; a grid full with a clash and then right; the last twenty numbers of an advanced 36, 300 ms apart, to its milestone; the end card and the Lattice's page read as a swipe reads them; in the three languages.
- **Found, and mended**:
  - **"Not selected" was read before every cell of the grid**, 81 times on a 36, and the same before every day of the calendar and every number met in the Notebook, since there is one. Only the one chosen carries the state now (§7.8). The earlier walks read a node's words alone; `TalkBack.state` reads what the phone puts before them.
  - **The cells the help rings (Open 103) were told by the ring alone.** The voice names them after its sentence, "Those cells: row 4, column 3; row 4, column 6.", and each says "named by the help" while the ring stands.
  - **An undo said the opposite of what it did** when the move had taken something away by its own key: a 4 brought back was "Undone: 4 in row 2, column 3.", and a note struck and brought back the same. It says "cell cleared in" and "note 4 taken from" now.
  - **"Row 2, column 3 cleared"** could be heard, in Italian above all («svuotata riga 2, colonna 3»), as the whole row emptied: "cell cleared in row 2, column 3".
  - **A keyboard's arrow told nothing**: the cell it comes to is read, borders too.
  - **The card of 3 and of 6 wrote their sums wrong**, "1 + 2 + … + 2" and "1 + 2 + … + 3", since Phase 2: 6 is a number of the ladder, so the Lattice showed it. A sum up to 4 is written whole.
- **Kept from coming back**: `assertAccessible()` fails on a button that says it is not selected, so every page is swept by its own tests; none other was found.
- **Mended by the way**: `DataViewModelTest` failed once in this step's whole run: two of its tests read the page's state the instant after a touch, when the thread that puts it together might not have yet. They wait for it, as the others do.
- **Tested**: `LatticeTalkBackTest`, fourteen walks; `AccessibilityChecksTest` with a button's state as the phone has it; `NumberCardViewTest` with the small sums. Every gate passes.
- **Version 0.50.0**: `thatsthenumber.versionName`; `CHANGELOG.md`'s 0.50.0 section; the README's status, the Lattice, features, roadmap (Phase 5 done), structure and pictures: three of the Lattice, drawn by tests of their own at the README's size, and the progress page and Settings drawn again.
- **Decided where the plan said nothing**, each for the owner to see: the words of the cells the help names and of what an undo brings back (§7.28); an arrow at the grid's edge says nothing, since nothing moves.
- **What a test cannot hear**: the voice of the phone itself. The calendar and the Notebook are worth hearing again on 0.50.0 with the Lattice.
- **Phase 5 is built.** Its acceptance (§11) is the owner's, on a phone with CI's APK of 0.50.0, the levels judged by the hand among it. Nothing is tagged: 0.50.0 is not published.
- **Next**: the owner's acceptance of Phase 5; then Phase 6, Rule, after its prototype (Open 32), planned in a session of its own.

### 22 Dec 2026 — Phase 5 accepted (owner: "Approvo tutta la fase 5 fatta.")

- **Ticked**, on the owner's word, as Phase 4's was: Phase 5's acceptance (§11), but for one line. CI is green on 0.50.0, on its PR and on `main`.
- **Moved to Phase 6**: the Lattice's levels judged by the hand on the real page, and calibrated if they ask it. The owner does it by playing, and it comes before anything is fixed for good.
- **Not yet**: a tag of 0.50.0, pushed only when the owner asks (§11).

### 22 Dec 2026 — Rule and Line leave the road (owner: "direi di tenerle come idee ancora da valutare ma non voglio che entrino in sviluppo o che siano pianificate"; then, on three points raised before anything was written, "Procedi con le proposte")

- **Decided**: Rule and Line are ideas to weigh, written in the vision apart from the road (VISION §8), with no phase, version, prototype to make or date. Neither is planned or built until the owner asks. If one is ever taken up, the first is Rule, after 1.0 and from a prototype.
- **Why** (the owner's reasons):
  - **The four games are enough**, and each asks for a gesture of its own: Target builds, the Riddle deduces, Slide plans ahead, the Lattice reasons with certainty. There is no gap to fill.
  - **There is enough to play**: thirteen new games a day (six of the daily, seven of Slide), free play, and the Lattice's 780 grids.
  - **Rule is sound, and too near the Riddle**: a board of numbers, multiples, squares, the sum of the digits, guesses to rule out. It may read as a variant of it, less immediate.
  - **Line has little depth**: a tiny pastime beside rich games, or scores and streaks that bring it near the school exercise the vision leaves out (VISION §15).
  - **Each would cost almost what a large game costs**: its page, its games kept, statistics, the backup file, sharing, three languages, TalkBack.
  - **Principle 1**, "Few things, done very well": the risk now is to scatter, not to lack games.
- **What it changes in the archive** (`docs/planning/02-2026-12-19-to-20.md`, not touched):
  - **Open 34** (Rule stays on the road, its prototype deciding): Rule leaves now, before a prototype.
  - **Open 35** and what followed it (the road's phases and versions; under 1.0 since «The versions: 0.x until the first release»): the road ends at Phase 6, 0.60.0, not at Phase 8, 0.80.0. What the archive, the changelog and this log's older entries call Phase 8 is Phase 6 now.
  - **Open 27**, in the part that kept Rule and Line.
  - **Open 32** stands: a game is played on a prototype before it is planned, as the owner says again of Rule. Only its naming of Rule and Line falls.
- **Three points raised by Claude on reading the decision, the proposals taken**:
  - **What is generated is fixed for good at 1.0.0, not at the last phase** (this changes Open 13, in the same archive file). The reason to fix it is that other people's phones hold the same days; until the first release only the owner's does, and there a game begun keeps its puzzle. A level found wrong after 0.60.0 can still be mended. Phase 6 leaves everything checked and ready (§6.3).
  - **The app is its four games.** The vision said six at the most, a new one in the place of one that is there, so Rule taken up again would have had to push a game out. Now a fifth enters only if the owner decides it, after a prototype (VISION §15).
  - **The Lattice's levels** are judged in Phase 6 (the entry above).
- **Written**: the vision's §5, §7, §8, §10, §13, §15 and answer 16; this plan's §2, §4.6, §4.9, §4.11, §5, §6.3, §6.5, §7.9, §11, §14 and the State; CLAUDE.md; the README's status and roadmap, where Rule and Line are named no more; the live mentions of "Phase 8" in the code's comments and in `tools/make_lattice.py`, and two left from older roads ("Phase 10" in CLAUDE.md, "1.70.0" in the State). That a phase always ends with something new to play is said no more (§11, the README): the last one brings no game.
- **Next**: Phase 6 planned. The next entry.

### 22 Dec 2026 — Phase 6 planned (owner: "Poi parti con la fase di rifinitura finale", asked with Phase 5's acceptance)

- **The planning session** (How it is made): it builds nothing, and leaves in the repository the documents alone.
- **Read**: the vision, this plan, the code of the start page, the first run, Settings, Slide and the Lattice, and their pages as the tests draw them; the twin's Baseline Profile and README pictures.
- **The owner's four points, looked at**:
  - **The start page**: right, and measured (§7.11). On a 360 by 800 dp phone Slide's card begins at 1 872 dp and the Lattice's at 2 096.
  - **The first game of each**: right in part. The rule stands under every board, how to play says the Lattice's, its first grid is a chain of four numbers with a sign at every border, and its help says why. What lacks is what to do first. Quotients lacks more than the Lattice does: it is the only game where tiles vanish, and how to play never says its rule.
  - **The Lattice's levels**: agreed, before anything is fixed; how, in §4.11.
  - **The Lattice and the Notebook**: Open 93 confirmed, with a door between the two (Open 108).
- **Drawn**, with the real components, on a 360 dp phone, in Italian, as a private page of pictures (https://claude.ai/artifact/Cr3QAwzELMms2awNfekzmn): the start page as it is and in two ways, whole and as it opens; every first line; the welcome and how to play, as they are and as proposed; the Notebook's door. Nothing of the drawing is kept in the code.
- **Found while drawing**: a lesson of three lines pushes a Problem's actions below the screen, so each holds two; a fourth promise does not fit the welcome at 360 dp, so the first one names the two games.
- **Decided where the plan asked no question**, each for the owner to see:
  - **When a first line is due is read from the games**, not kept in the settings: nothing to carry, and a copy brought back is past them.
  - **The home-screen card stays the daily's** (§8), and the calendar, free play and the Notebook keep their order and their cards.
  - **The Baseline Profile by hand and the pictures on request**, as the twin's: a generated profile would ask for a phone and one more library.
  - **1.0.0 has its list** (§11): what is done the day the owner asks for it, so that no phase is needed for it.
- **Written**: §4.11, §4.12, §4.17, §6.3, §7.11, §7.16, §7.20, §7.21, §7.23, §11, the State; CLAUDE.md.
- **Asked of the owner**: Open 105 to 109, each with its proposal. Nothing of Phase 6 is built before they are answered.
- **Next**: the owner's answers; then step 1, the domain and the data.

### 22 Dec 2026 — Open 105 to 109 closed (owner: "Accetto le proposte")

- **Every proposal taken**, on Phase 6's board: Slide and the Lattice right under today's card, in one card with two rows (105); first lines in a first game of Slide and of the Lattice, no second guided game (106); the welcome, the level's line and how to play's Slide reworded, Quotients' rule said with a picture (107); the Lattice's numbers out of the Notebook, Open 93 standing, with a door from a number's card to its grids (108); the Lattice's levels judged on the first and the last grid of each of the 18 rungs, and only the ones found wrong made again (109). The board stands as drawn, with what the planning decided where the plan asked no question.
- **Written**: nothing changes in the rules, which were written on these proposals; Open 105 to 109 closed, §11, the State, CLAUDE.md.
- **Next**: Phase 6's step 1, the domain and the data. The owner can judge the rungs from now, on 0.50.0; step 5 takes the answers.

### 22 Dec 2026 — Phase 6, step 1: the domain and the data (owner: "Parti con il passo 1")

- **Built** (§4.17): `SlideLesson` and `LatticeLesson`; `Lessons.slide(game)` and `Lessons.lattice(game, chosen, notesOn, due)`, one line a moment or none; `LatticeLinesDue`, from the numbers with a grid solved; `SlideRepository.linesDue(mode)` and `LatticeRepository.linesDue()`, each a query on the games kept. No version of the database, no key in the settings.
- **Changed from the plan**: the eleven are two lists of their own, not eleven more of `Lesson`. In one list, `:feature:game` would have had to answer for lines it never says, and a line without its words would have shown only while playing; apart, each feature's words are complete or it does not build.
- **Seen in the files**: every one of the 760 grids that are not of 8 has a border with no sign, so the silent border's line always has something to point at; pinned in a test.
- **Tested**: `FirstLinesTest` (each lesson at its moment and at no other, on real games and grids: the classic and Make the 256 through forty pushes, a Problem and a board at every level with their undo, a game over in each way it can be, a first grid of each number, a grid of each after one of 8); through Room, the lines due before, during and after a kind's first game, a way seen, a free one left, one that gave way untried, a practice; a copy brought back past them on a clean phone.
- **For step 3**: a line that answers a move goes before a lesson, and that is the page's to hold (§4.17); `linesDue` is read once, as a game opens, so that a first game says its lines to its end.
- **Not in the changelog**: nothing a player can see yet.
- **Next**: Phase 6's step 2, the start page and the words.

### 22 Dec 2026 — Phase 6, step 2: the start page and the words (owner: "parti con il passo 2 della fase 6")

- **Built** (§7.11, §7.16, §7.20, §7.23), as the board has it: the other games' card right under today's, in the place of the two at the foot, on the row today's games stand on (`GameRow`); the Notebook's door, and the Lattice's page opened on a number (`LatticeKey(number)`), once, as a touch there would; the welcome's and the level's lines; how to play's Slide with Quotients' rule and its picture. Every "planned for Phase 6" of those sections is now the rule.
- **Decided where the plan said nothing**, each for the owner to see:
  - **What TalkBack hears of a count is a sentence of its own**: "Today, 3 games of 7 played", "31 grids solved of 780". "31 of 780" alone says nothing to who does not see the row; the daily's rows do the same.
  - **A standing is quiet until something is played**, "Today 0 of 7" and "780 grids" with it, as the daily's "Waiting".
  - **On a dark page the pictures' deep pieces wear their rim**, as on their boards.
  - **"Le griglie dell'8"**: 8 is the one number of the seven before which Italian elides the article, so it has a string of its own.
- **Seen in the pictures**: at 360 dp every standing keeps its row in the three languages, but Spanish's "780 cuadrículas", which goes under the name until the first grid is solved: whole, and the words are the ones approved.
- **Tested**: `HomeUiStateTest` (Slide's seven, none, some and all; no count before the first daily; the ladder never played, one under way, some solved, all 780), `HomeScreenTest` (the card's place, each row's sentence and door, the three languages at 360 dp, twice the text size, 320 dp, the foldable, the dark page), `NotebookUiStateTest` (the door under the seven numbers and no other of 40), `NotebookScreenTest`, `LatticePageViewModelTest` (opened on 12 with 36 played last; on 8 from the advanced level; another number chosen there, kept; a grid played after), `OnboardingScreenTest` (the welcome whole at 360 by 800 dp in the three languages), `SettingsScreenTest`.
- **Changelog and README**: written under "Unreleased", with the README's words and the pictures of the start page, the first run and Settings.
- **Next**: Phase 6's step 3, the first lines on Slide's board and on the Lattice's grid.

### 22 Dec 2026 — Phase 6, step 3: the first lines (owner: "parti con il passo 3 della fase 6")

- **Built** (§4.17, §7.21, §7.25, §7.28): the lesson's box and its telling moved from `:feature:game` to `:core:designsystem`'s `page/` (`LessonBox`, `TellLesson`), used by Target's and the Riddle's as before; `SlideUiState.lesson` and `LatticeUiState.lesson`, none while a line, a milestone or a question stands there; the lines due read once by each view model as its game opens, never for a practice; the place under the board keeping the room of the lessons its game may say, on a first game alone, so every other page is as it was.
- **Changed from the plan: six sentences shortened** (§7.21's table). The plan asks two lines at 360 dp in the three languages, and six of the draft's took three. Italian stands as it was read. For the owner to see: English `MOVES` "…Undo as often as you like, and try again.", `APART` "…Undo freely: the board is to be emptied.", `HELP` "Stuck? Help says…"; Spanish `MOVES` "…Deshaz cuanto quieras y vuelve a probar.", `APART` "…Deshaz cuanto quieras hasta vaciar el tablero.", `SIGN` "…empieza por ahí."
- **Decided where the plan said nothing**: a page too low for its place is scrolled to a line that answers a touch, as before, and not to a lesson, which would move the board under the finger.
- **Found in the pictures**: a lesson rising inside a fade was cut at its foot, the fade's layer ending where its place does; it fades and rises in one layer of its own.
- **Tested**: `FirstSlideScreenTest` and `FirstLatticeScreenTest` (every lesson in two lines at 360 dp in the three languages, the Lattice's on each of the seven numbers; a Problem's page within 777 dp and the 36 within 752; a line, a clash, the help, a milestone before a lesson; dark, twice the text size, 320 dp, an open foldable); `SlideHandTest` and `LatticeHandTest` (the keys still at every frame while a lesson changes, its rise, reduced motion, a page opened anew at rest); `SlideTalkBackTest` and `LatticeTalkBackTest` (a first Problem, a first board, a first day's game, a first grid of 8, the grid of 6 after it, a first grid of 6: each lesson after its move and once), their other walks on a phone past the first lines; the two view models' tests (taken up at its moment, the next game none, a practice none).
- **Mended on the way**: a test of Slide's page that read the classic between two flows of the database, and failed now and then.
- **Asked of the owner**: Open 110, what TalkBack hears of a first Problem's first line. Nothing waits for it.
- **Changelog and README**: written under "Unreleased", with the README's words; no picture of the README's changes, since none is of a first game.
- **Next**: Phase 6's step 4, the start-up and the README's pictures.

### 22 Dec 2026 — Open 110 closed (owner: "Accetto la proposta 110")

- **The proposal taken**: a first Problem's first line has a sentence of its own for TalkBack, read in its place and told by the voice, that speaks of the tiles to come and of the cells, both read on the page; the drawn one, with the ring and the amber arrows, stays (§7.21's table).
- **Tested**: `FirstSlideScreenTest`, the read sentence in the three languages; `SlideTalkBackTest`'s first Problem, which hears it.
- **Next**: Phase 6's step 4, as before.

### 22 Dec 2026 — Phase 6, step 4: the start-up and the README's pictures (owner: "parti con il passo 4 della fase 6")

- **Built, the start-up**: `app/src/main/baseline-prof.txt`, by hand and by package, as the twin's: the application, Hilt's graph and the shell; the card's listener; the model, the domain, the data and the design system; the first run, the start page and the four games. The Notebook, the progress page, Settings and the card are left out: ART learns them by itself. `ProfileRulesTest` refuses a rule that is not in the format's form or names code no longer there (seen red on a rule for a package that does not exist).
- **Read in the build**: the minified APK carries `assets/dexopt/baseline.prof`, 8.5 kB, and every one of the twelve packages matches methods in the profile AGP expands: some 10 900 lines of the app's own, beside the libraries'.
- **What the profile does depends on how the app is installed**, and the plan had not said it. A store that hands the profile over has it compiled at the install; from an APK opened on the phone, the way of the GitHub release, `androidx.profileinstaller` hands it to ART at the first launch and ART compiles at its next pass in the background (Android's own pages on Baseline Profiles). So the very first launch of a downloaded APK is not made quicker; the ones after that pass are, without waiting for ART to learn the app. No start-up was measured: it asks for a phone.
- **Built, the pictures**: `ReadmeScreenshots` in nine modules, for the README's 18 pictures, from the scenes their other tests draw; skipped unless `-PupdateScreenshots` is given. The tests "as the README shows it", whose pictures were copied and scaled by hand, are gone into them. `ReadmePicture`, in `:core:testing`, holds the phone and the size, and a picture of another size is refused.
- **Decided where the plan said nothing**: the phone of the pictures stays the one they had, 411 by 891 dp, and not the twin's 393 by 852: there the welcome's name goes on two lines and four pages lose their last row. It is drawn at twice the pixels and halved: drawn at once at 306 dpi, lines break elsewhere and the card's last letters are cut by a pixel.
- **Seen on the way**: that pixel is there on any screen under 320 dpi, where text is set to whole pixels (looked at from 280 to 450 dpi: whole from 320 up). Nothing is changed for it.
- **Seen in the pictures**: the 18 say what their `alt` says, which stands as it was; two sentences break elsewhere than in the old ones, on pages that did not change (Slide's Problems, on two lines and not three; 176's sum): they fill their width almost to the pixel, and the density decides.
- **Changelog and README**: the profile under "Unreleased"; the README's command for its pictures and the profile in its stack.
- **Next**: Phase 6's step 5, the Lattice's levels, once the owner has said what each of the 18 rungs is (§4.11); step 6 after it.

### 22 Dec 2026 — Phase 6, step 5: the Lattice's levels (owner: "parti con il passo 5 della fase 6"; then, asked how the 18 rungs were, "Vanno bene tutti")

- **Asked first**: nothing in the repository said how the owner had found the rungs, and the step stands on that alone (§4.11). The question offered three answers: all right, some to change, not played yet. It said too that a rung not played stays as it is.
- **The owner's answer**: they are all right. So no rung is drawn again: `tools/make_lattice.py`, the seven files, `tools/reference/lattice.py`, `LatticeReference` and §4.11's table stand as they are, and there is nothing to play again.
- **Checked**: `tools/make_lattice.py --check` writes the same seven files, and the Lattice's tests of `:core:domain` pass, every grid solved by its level's steps.
- **Not fixed yet**: the files are fixed for good at 1.0.0 (§6.3), so a rung that playing on shows wrong can still be made again before it.
- **Changelog**: nothing, since nothing changes for who plays.
- **Next**: Phase 6's step 6, the contract and version 0.60.0.

### 22 Dec 2026 — Phase 6, step 6: the contract, and version 0.60.0 (owner: "parti con il passo 6 della fase 6")

- **The contract, checked** (§6.3, now a table: each thing fixed from 1.0.0, its test and what it is pinned against). Most of it was pinned whole already. Two things were not, and are now:
  - **The generators** were pinned on seven dates and three free games, and measured over ten years by averages alone, which a change in a rare draw could pass. `tools/reference/games.py` prints a checksum of 3650 days and of the first thousand free games of each generated level, and `ContractTest` makes them all again: they agree at the first try, on the 23 250 puzzles.
  - **The Riddle's catalog**, whose order breaks every tie, was pinned on one number, 36: now on every number of every range.
  - And that no seed's base is another's, Slide's among them. Each test and reference that holds a value of the contract says that from 1.0.0 it is never written again.
- **The whole app, walked**: `WholeAppTalkBackTest` (§12), the first test to open the real activity. It asked for no new library: the app's own graph runs under Robolectric as it is.
- **Read**: every string of the app in the three languages, side by side, the fifty notes among them, and the three transcripts of the walk.
- **Found, and mended**:
  - **Italian dates on the 8th and the 11th** read "Raggiunto il 8 gennaio", "dal 11 gennaio", in the Notebook, on the progress page and in the question before a restore. The article now comes with its date (§7.9), "l'8 gennaio", "dall'11 gennaio".
  - **Your data said "No game played yet."** for a moment as it opened, to a phone full of games, and TalkBack could read it: it was the one page drawn before it had read anything. It waits now, as the others do (§7.18).
  - **"o riportane una"** in Settings, where Your data's card says "Riprendine una": the same words in both.
  - The README said that more number games were planned, and that games are kept "on the phone and nowhere else", which Android's backup makes untrue.
- **Asked of the owner**: Open 111, the same matter in a sentence of Settings the owner had read. Nothing waits for it but 1.0.0.
- **Tested**: `ContractTest`, `WholeAppTalkBackTest`, `DatesTest` (every day of a month in the three languages), `DataViewModelTest` (nothing said before it is counted). Every gate passes: formatting, permissions, 1334 tests, lint, the sounds' and the Lattice's `--check`, and the minified APK builds (0.60.0, version code 6000).
- **Version 0.60.0**: `thatsthenumber.versionName`; `CHANGELOG.md`'s 0.60.0; the README's status, roadmap (Phase 6 done) and features. Its 18 pictures were drawn again and came out the same, byte for byte: no page they show has changed.
- **What a test cannot hear or feel**: the voice of the phone itself, and the update over 0.50.0 with the owner's own games. They are the acceptance's (§11).
- **Phase 6 is built**, the last of the road. Nothing is tagged: 0.60.0 is not published.
- **Next**: the owner's acceptance on CI's APK of 0.60.0, and Open 111; then 1.0.0, when the owner chooses (§11).

### 22 Dec 2026 — Open 111 closed (owner: "Open 111: chiudila con il tuo suggerimento")

- **The proposal taken**: Settings' About says that the app sends nothing, and when a copy of the games leaves the phone: when the player saves one, or when Android's own backup takes it (§7.22). It says now what Your data says, in the three languages.
- **Tested**: `SettingsScreenTest`, the sentence whole; the page's walks at twice the text size, at 320 dp and on an open foldable.
- **Next**: the owner's acceptance of Phase 6 on CI's APK of 0.60.0; nothing is open.

### 22 Dec 2026 — Three lines TalkBack never spoke (owner: "correggi i tre silenzi di Number")

- **Found** while the twin was read against this app: three lines outside the games were live regions that appear with their words, which the phone does not speak (§7.8): what a copy came to, in Your data; what a lens says of the hundred, as the first is chosen; and "212 is not in your notebook yet.", under the find field. The walk of the whole app (step 6) had read those pages and touched nothing on them.
- **Mended**: the page's voice tells them, as in the games. A number not met is told as often as it is looked for; a lens as it is chosen, as another takes its place and as the hundred turns; a line there when the page is drawn is read with the page, never told. Nothing moves on either page.
- **Tested**: the voice in `NotebookScreenTest` and `DataScreenTest`; `WholeAppTalkBackTest` now chooses a lens and looks for a number not met, in the three languages. What a copy came to is not in that walk: the file is chosen in the system's own page.
- **Version 0.60.0 still**: not published, nor accepted yet; its `CHANGELOG.md` section says it.
- **Next**: the owner's acceptance of Phase 6 on CI's APK of 0.60.0; nothing is open.
