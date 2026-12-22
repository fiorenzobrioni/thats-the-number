# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in
this repository.

## What this repository is

**That's The Number** is a private, offline Android app (Kotlin / Jetpack Compose Material 3): a set
of number games, the counterpart of **That's The Word**. No account, no ads, no tracking, no internet
permission at all. It belongs to a small family of single-purpose apps by callbackdev, with
**Chiaro** (weather), **Passo** (step counter), **Tempo** (clock and agenda), **Tetto** (budget),
**Saldo** (finance) and That's The Word: same developer identity, same build and release setup, same
visual language.

**The new daily (19 Dec 2026)**: trying the first daily (three scripts, Factors, Digits and Numerals,
built as 1.0.0 and 1.10.0, never released), the owner found it too hard and not engaging, and chose
on a prototype (`tools/prototype/index.html`) two games in its place: **Target** (a number built from
a few others with the four operations) and **Riddle** (a number found with a clue and a direction at
every attempt), each at three levels, six puzzles a day. **VISION and PLANNING are rewritten for
them** (PLANNING §15, «The new daily planned»), and the owner approved the vision and took every
proposal of Open 35 to 40 (PLANNING §15, «The vision approved, Open 35 to 40 closed»). Step 1 asked
Open 41 (what the app is between step 2 and step 6); the owner took its proposal before step 2, and step 6
took the provisional page away.

**State (22 Dec 2026): Phase 5, the Lattice, version 0.50.0, is built and accepted (PLANNING §15, «Phase 5 accepted»). **Phase 6, everything as one app, version 0.60.0, the last, is built** (PLANNING §15, «Phase 6 planned»; §11, six steps) and waits for the owner's acceptance: the other games under today's card, Slide's and the Lattice's first lines, the words left behind, the Notebook's door to the Lattice, the Lattice's levels calibrated, the Baseline Profile, the README's pictures drawn by tests. The owner took every proposal of Open 105 to 109 (PLANNING §15, «Open 105 to 109 closed»); **step 1, the domain and the data, is built** (PLANNING §15, «Phase 6, step 1: the domain and the data»): which first line of Slide's and the Lattice's a moment asks for, and when it is due, read from the games kept; **step 2, the start page and the words, is built** (PLANNING §15, «Phase 6, step 2: the start page and the words»): Slide and the Lattice in one card right under today's, the Notebook's door to a number's grids, the welcome and how to play reworded. **step 3, the first lines, is built** (PLANNING §15, «Phase 6, step 3: the first lines»): a first game of each kind of Slide's and a first grid say their rules under the board, in the lesson's box the design system now holds, each two lines at the most on a 360 dp phone. **Step 4, the start-up and the README's pictures, is built** (PLANNING §15, «Phase 6, step 4: the start-up and the README's pictures»): the Baseline Profile, written by hand, and the README's 18 pictures drawn by tests on request. **Step 5, the Lattice's levels, is closed** (PLANNING §15, «Phase 6, step 5: the Lattice's levels»): the owner finds the 18 rungs all right, so no file was made again. **Step 6, the contract and version 0.60.0, is built** (PLANNING §15, «Phase 6, step 6: the contract, and version 0.60.0»): every thing §6.3 fixes from 1.0.0 pinned whole by a test (`ContractTest` lists them), the whole app walked by what TalkBack hears (`WholeAppTalkBackTest`), its words read in the three languages. Phase 4, Slide, version 0.40.0, is built and accepted (PLANNING §15, «Phase 4 accepted»). Phase 5 was planned (PLANNING §15, «Phase 5 planned»), after its prototype (`tools/prototype/lattice.html`; Open 10 and 87 to 90 closed on it, every proposal taken): the grid of a number's divisors whose every border speaks, the reasoning that sets the levels and a ladder of 780 frozen grids (§4.11), version 4 of the database (`lattice_games`), the seven files, the Lattice's page, the grid and its end (§7.27 to §7.29), seven steps (§11); `tools/measure/lattice_pool.py` gives its figures. The owner took every proposal of Open 91 to 99 (PLANNING §15, «Open 91 to 99 closed»); **step 1, the engine and its files, is built** (PLANNING §15, «Phase 5, step 1: the engine and its files»): `:core:model`'s Lattice types and its three milestones, `:core:domain`'s `lattice/`, the seven files written by `tools/make_lattice.py` (made again by CI, `--check`) and pinned against `tools/reference/lattice.py`; no page and no table yet. **Step 2, the data, is built** (PLANNING §15, «Phase 5, step 2: the data»): version 4 of the database (`lattice_games`, `Migration3To4`), `LatticeRepository`, `lattice_notes` in the settings, the Lattice's games in the backup file with their check and in Your data's counts. **Step 3's board was seen and approved**, with Open 100 to 104 (PLANNING §15, «Phase 5, step 3: the board seen»), nothing of its drawing kept in the code; §7.2 and §7.27 to §7.29 say it. **Step 4, the grid's page, is built** (PLANNING §15, «Phase 5, step 4: the grid's page»): `:feature:lattice`'s grid at every number of the ladder, its notes, its help and check, its keyboard, motion, sounds and voice; its doors are step 5's. **Step 5, the Lattice's page and its end, is built** (PLANNING §15, «Phase 5, step 5: the Lattice's page and its end»): the ladder's page, the end card with the figure of the divisors, the next grid and its sharing, the start page's Lattice card, the shell's `LatticeKey` and `LatticeGridKey`; the segments' words mended at twice the text size; the motion can now be felt on a phone. **Step 6, progress and settings, is built** (PLANNING §15, «Phase 5, step 6: progress and settings»): the Lattice the fourth game of the progress page, its three milestones, who writes its notes in Settings, its part of how to play, its games in Your data's counts seen through the page. **Step 7, TalkBack and version 0.50.0, is built** (PLANNING §15, «Phase 5, step 7: TalkBack, and version 0.50.0»): the Lattice's grids walked by what TalkBack hears; the help naming the cells it rings, an undo saying what it brings back, "not selected" no longer read at every cell, day and number; the sum of a small triangular number written whole; `CHANGELOG.md`'s 0.50.0, the README. The log of 20 to 22 Dec 2026, with Phases 3 and 4, is archived in `docs/planning/03-2026-12-20-to-22.md`: a PLANNING §15 entry of those days cited here is there. Phase 3, the daily whole, version 0.30.0, is built and accepted on the owner's phone (PLANNING §15, «Phase 3 accepted»). Phase 4 was planned (PLANNING §15, «Phase 4 planned»), after its prototype (`tools/prototype/slide.html`, Open 9 closed on it): the engine with its two rules (the classic's sum, Quotients' quotient) and four modes (the classic, Make the 256, the Problems, Quotients), version 3 of the database (`slide_games`), six frozen files of a thousand lines made by `tools/make_slide.py`, Slide's page, the board and its end, seven steps. The owner took every proposal of Open 67 to 74 (PLANNING §15, «Open 67 to 74 closed»). Step 1, the engine and its files, is built (PLANNING §15, «Phase 4, step 1: the engine and its files»): `:core:model`'s Slide types and its six milestones, `:core:domain`'s `slide/` (the push under both rules, the tiles entering, the four modes, the orders, the files read, the records), the six files written by `tools/make_slide.py` and pinned against `tools/reference/slide.py`; the owner took the proposals of Open 75 and 76 it asked (a `left` column for `slide_games`; a Quotients board that can no longer be emptied said so). Step 2, the data, is built (PLANNING §15, «Phase 4, step 2: the data»): `Slide.hopeless`, version 3 of the database (`slide_games`, `Migration2To3`), `SlideRepository`, Slide's two levels, its games in the backup file with their check; the owner took the proposal of Open 77 it asked ("This phone holds nothing yet" said only with no game at all, over or under way; built by step 6). Step 3's board was seen and approved, with Open 78 to 81 (PLANNING §15, «Phase 4, step 3: the board seen»), nothing of its drawing kept in the code. Step 4, the board page, is built (PLANNING §15, «Phase 4, step 4: the board page»): `:feature:slide`'s board for the four modes, Slide's tiles and two sounds, the parts every game's page shares moved to `:core:designsystem`'s `page/`; no page opens it yet (step 5's doors); the owner took the proposal of Open 82 it asked (a milestone in mid-game stands three seconds at the least, then goes with the next push). Step 5, Slide's page and its end, is built (PLANNING §15, «Phase 4, step 5: Slide's page and its end»): Slide's page with its four cards, the end card, its way and its sharing, the start page's Slide card, the shell's `SlideKey` and `SlideGameKey`; the end card, the sharing sheet and the picture moved to `:core:designsystem`; the owner took the proposal of Open 83 it asked (the start page counts the puzzles over, a way seen too). Step 6, the progress page, Settings and Your data, is built (PLANNING §15, «Phase 4, step 6: the progress page, Settings and Your data»): Slide the third game of the statistics, its four modes in a block, its six milestones on the page, its two levels and its part of how to play in Settings, the games under way said before a restore; the owner took the proposals of Open 84 to 86 it asked, built too (PLANNING §15, «Open 84 to 86 closed»: the games under way said wherever Your data says what is held, a tile's milestone saying the highest tile made, a one-line choice in the middle beside a two-line one). Step 7, TalkBack and version 0.40.0, is built (PLANNING §15, «Phase 4, step 7: TalkBack, and version 0.40.0»): a game of each of Slide's modes walked by what TalkBack hears, the page's voice mended (its three nodes side by side: one on the other, the phone gave TalkBack one sentence in three), the number's card read in words; `CHANGELOG.md`'s 0.40.0, the README. Phase 2, what a game leaves, version 0.20.0, is built and accepted. Phase 1, the new daily, version 0.10.0 (built as 1.0.0), is built and accepted**, in six steps (PLANNING §11):
the domain, the data, a board the owner looked at, Target's page, the Riddle's page, the start page
(`:core:model`'s and `:core:domain`'s Target and Riddle, every value of the reference and every figure
of PLANNING §4.9 pinned in a test; version 1 of the database written anew for the two games,
`GameRepository`, the settings with a level a game; `:feature:game` with Target's page and the
Riddle's, on the parts they share; `:feature:home`, the start page, with today's card, the streaks,
the calendar with two marks a day and free play). The first plan's code is all taken away: the three
scripts are in the history and in the archive (`docs/planning/01-2026-12-18-to-19.md`, frozen;
`docs/planning/README.md` indexes it, written by `tools/planning_index.py`). `CHANGELOG.md`'s 0.10.0 is
written; the README describes the two games, with the tests' pictures. **Phase 2 is planned**
(20 Dec 2026, PLANNING §15, «Phase 2 planned»): the number's card, the statistics and milestones, the
Notebook (from the games, in pages of a hundred), the backup file, sharing, version 2 of the database
(the milestones' table, the first migration), the notes, eight steps; `tools/reference/facts.py` gives
the card's tests their values and `tools/measure/notebook.py` the Notebook's figures. Its measure found
the Riddle's base level hiding 18 numbers, all multiples of 3 (PLANNING §4.9, Open 53). The owner took
every proposal (Open 8 and 47 to 53) and accepted Phase 1 on a phone (20 Dec 2026). The base level is
mended as the owner chose on the prototype (Open 54, B): five attempts, and "not a multiple" and "a
prime or not" among its clues, 98 numbers hidden. Phase 2's steps 1 and 2, the domain and the data, are built (PLANNING §15, «Phase 2, step 1: the
domain», «Phase 2, step 2: the data»). Step 3's board was seen and approved, with Open 56 and 57 (PLANNING §15, «Phase 2, step 3: the board»).
Step 4's fifty notes are written with their sources and read by the owner (PLANNING §15, «Phase 2,
step 4: the notes read»). Step 5, the end page, is built: the number's card under the end card with its
note, the milestone said, "Share the result" with its picture and its text (PLANNING §15, «Phase 2,
step 5: the end page»). Step 6, the Notebook, is built: `:feature:notebook`'s hundreds, lenses and
number found, and the start page's card that opens it (PLANNING §15, «Phase 2, step 6: the
Notebook»). Step 7, the progress page, is built: `:feature:progress`'s streaks, statistics and
milestones, and the start page's streaks made its door (PLANNING §15, «Phase 2, step 7: the progress
page»). Step 8, Your data, and version 0.20.0 are built: `:feature:settings`' `data/`, the copy saved
and brought back, the changelog's 0.20.0 and the README (PLANNING §15, «Phase 2, step 8: Your data,
and version 0.20.0»). **Phase 2 is built and accepted** on the owner's phone (PLANNING §15, «Phase 2 accepted»). **Phase 3 is
planned** (PLANNING §15, «Phase 3 planned»): the first run and the guided first game (2, 3, 7, 8 → 13,
a `guided` game counted nowhere), the Riddle's first lines, Settings with how to play, the sounds
(`tools/make_sounds.py`, eight), the home-screen card on Glance (`:widget`), seven steps; no version
of the database. `tools/measure/guided.py` chose the guided puzzle and `tools/measure/card_colour.py`
the card's colour. Step 1, the domain and the data, is built (PLANNING §15, «Phase 3, step 1: the
domain and the data»): the guided game and its lessons, the first run's gate, the card's day and
forms (`CardFit`), the feel's settings. Step 2, the sounds and the feel, is built: eight sounds from
`tools/make_sounds.py`, the two switches and the motion's three answers obeyed by the game pages.
Step 3's board was seen and approved, with Open 65 and 66 (PLANNING §15, «Phase 3, step 3: the board seen»); the log of 19 and 20 Dec 2026, with Phases 1 and 2, is archived in `docs/planning/02-2026-12-19-to-20.md` (frozen, indexed in `docs/planning/README.md`). Step 4, the first run and the guided game, is built (PLANNING §15, «Phase 3, step 4: the first run and the guided game»): `:feature:onboarding` and the shell's gate, the guided game's lines and end in Target's page, the first Riddle's lines. Step 5, Settings, is built (PLANNING §15, «Phase 3, step 5: Settings»): `:feature:settings`' page with how to play, the licences page, the start page's door. Step 6, the card, is built (PLANNING §15, «Phase 3, step 6: the card»): `:widget` on Glance, its settings page, the pin request in Settings, a row opening its game of today. Step 7, TalkBack and version 0.30.0, is built (PLANNING §15, «Phase 3, step 7: TalkBack, and version 0.30.0»): a whole game of each kind walked by what TalkBack hears, the page's voice (`Voice`, `Announcer`) saying the end, the milestone, the question, an undo and a start again, signs read as words, the number's card read with its labels; `CHANGELOG.md`'s 0.30.0, the README. **Phase 3 is built and accepted.** Nothing is tagged until the owner chooses
the first release, 1.0.0; the log is archived at it.
What the first plan built and the new one keeps is changed in place, never written anew: the build, CI, the signing, the design
system (the tile and the key as pieces, the accent, `ChoiceSegments`), the shell, `SeededRandom`,
`DailyCalendar`, `DayTicker`, the settings, the start page's and the calendar's frame. The database's
version 1 was rewritten in place by step 2 (never released; Open 28): from 0.10.0 it is a contract. No
tag is pushed until the owner asks. Step 3's board was seen and its four questions answered (PLANNING
§15, Open 42 to 45).

**`VISION.md` and `PLANNING.md` are the source of truth**, kept as the family's: the vision says what
the product is (Target and Riddle a day; beside them Slide and the Lattice), the plan has the
engines' rules (§4), the phases (§11), what is open and the log of decisions (§15). Never invent a
game, a rule, a number's fact or an answer the owner has not given: a doubt is a question in
PLANNING §15's Open, with a proposal. The log is written at its end, one `###` a decision; the
archive is never edited, and is made again when the log passes ~80 KB or at a release (PLANNING, How
it is made).

**The road is six phases after the foundations, and each phase closes a version**: 0.10.0 the first,
then 0.20.0, 0.30.0, to 0.60.0, the app whole (PLANNING §11). **The app is its four games.** Rule and
Line left the road on 22 Dec 2026 (PLANNING §15, «Rule and Line leave the road»): they are ideas in
VISION §8, never to be planned, prototyped or built until the owner asks. **1.0.0 is the first release published on
GitHub**, after whichever phase the owner chooses; until then nothing is tagged. The phase's last PR
bumps `thatsthenumber.versionName` and writes the version's `CHANGELOG.md` section; a tag is pushed
only when the owner asks, and `release.yml` stays as it is. The database is a contract from 0.10.0,
whose games the owner's phone holds; the generators, their seeds and Target's base pool, the grids
and the problems may change until 1.0.0, the first release, and are fixed for good from it (PLANNING §6.3).

**A phase is planned before it is built, and a game is played on a prototype before it is planned**
(PLANNING §15, Open 32). Each phase is built in its own sessions, and a session knows only what this
repository says. A phase opens with a session that builds nothing and brings its part of PLANNING §4
to §7 to the detail Phase 1 has; the building sessions follow, one step each. Phases 1 to 6 are
planned; Phase 6 is the last. What a session needs and does not find here is asked, not
guessed. Open 111 alone is open (PLANNING §15: a sentence
of Settings on Android's backup; a daily reminder was answered: none, Open 12). Phase 3 brings one home-screen
card, «Today's numbers», for the two games, on its own (PLANNING §8; the owner, 20 Dec 2026), on
Glance, approved by the owner (Open 58). The launcher mark and the app's colour were chosen by
the owner on boards (PLANNING §7.10): the product, 2 and 3 with the 6 they make, now Target's gesture
(19 Dec 2026), on the pavone, a peacock blue (20 Dec 2026: the viola first chosen stood too near the
twin's berry on the phone); the launcher's label stays the whole name. The name stays (Open 4, in the archive).
What was decided before the plan is in `docs/adr/`.

The names of other people's games (VISION §13) appear only in that section: never in a string, in
the code, in the README or in a release note. A figure quoted in the plan comes from a script in
`tools/measure/` (the new daily's: `daily_games.py`), and `tools/reference/games.py` prints the
values the new daily's tests pin (ten years of the generators among them, a minute), `tools/reference/slide.py` Slide's, `tools/reference/lattice.py` the
Lattice's (Python, run by hand; not part of the build).

## Build and commands

Stack: Kotlin 2.4 (compiled by AGP 9's built-in Kotlin), Compose Material 3, Hilt; Gradle 9.9 /
AGP 9.5, version catalog in `gradle/libs.versions.toml`, convention plugins in `build-logic/`. Room
(KSP) and DataStore are `:core:data`'s; Navigation 3 is the shell's, and kotlinx.serialization saves its
places.
Package/applicationId: `com.callbackdev.thatsthenumber`. minSdk 34, compile/targetSdk 37. Java 21.

- Build debug APK: `./gradlew :app:assembleDebug` (output: `app/build/outputs/apk/debug/app-debug.apk`)
- All unit tests: `./gradlew test`
- One module: `./gradlew :core:designsystem:test`; one class: `--tests "com.callbackdev.thatsthenumber.core.designsystem.ContrastTest"`
- Lint (every module, via `checkDependencies`): `./gradlew :app:lintDebug`
- Format: `./gradlew spotlessApply` (CI runs `spotlessCheck`; rules in `.editorconfig`)
- Forbidden-permission check on the merged manifests: `./gradlew :app:checkForbiddenPermissions`
- Launcher icon: `python tools/draw_launcher_icon.py` (Python's standard library alone)
- Sounds: `python tools/make_sounds.py` (`--check` in CI; the files are its output, never edited by hand)
- Slide's frozen files: `python tools/make_slide.py --jobs 8` (by hand, once: 53 minutes on eight
  cores; never by the build, never edited by hand; `SlideFilesTest` checks what it wrote)
- The Lattice's frozen files: `python tools/make_lattice.py` (some ten seconds on four cores; `--check` in CI;
  the files are its output, never edited by hand)
- Installable minified build: `./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`
- The README's pictures: `./gradlew testDebugUnitTest --tests '*ReadmeScreenshots' -PupdateScreenshots`
  (last section); without the property those tests are skipped
- The Baseline Profile is `app/src/main/baseline-prof.txt`, written by hand by package (no device to
  generate one); `ProfileRulesTest` refuses a rule that names code no longer there. A package moved,
  or a new one on the way to a game, is a line there.
- **KSP runs one at a time** (`kspOneAtATime` in `build-logic`): two KSP2 runs side by side can write
  nothing for a class, with no error. After each run `KspOutputCheck` fails the build if a Hilt or
  Room class has no generated code: a new kind of generated class adds its annotation there.
- On a machine with no system JDK, prepend `JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`;
  the SDK's path goes in `local.properties` (not committed) or `ANDROID_HOME`.
- **Maven Central answers HTTP 429** (it happens in the Claude Code cloud sandbox): add
  `--init-script gradle/google-maven-mirror.init.gradle.kts` to any command. The workflows do it
  already.

**Convention plugins** (`build-logic/convention`): `thatsthenumber.android.application`,
`.android.library`, `.android.compose`, `.android.feature`, `.android.hilt`, `.android.room`,
`.jvm.library`. SDK levels and the Java version live in `ThatsTheNumber.kt`; a module's own build file
only says what is specific to it. The feature plugin expects `:core:domain` and `:core:data`. The Room
plugin exports the schemas to `<module>/schemas`, hands them to the unit tests as assets, and puts
their copy before the tests' assets are put together.

**Version**: `thatsthenumber.versionName` in `gradle.properties` is the only place it is written;
`versionCode` is derived (major * 10000 + minor * 100 + patch). `release.yml` refuses a tag that does
not match it.

## Modules

| Module | Kind | Holds |
|---|---|---|
| `:core:model` | pure Kotlin/JVM | data classes shared by everything: the appearance's enums and `UserSettings` (the look, and a level a game); `GameKind`, `GameMode`, `Level`, `GameStatus`, `Puzzle`, `GameSetup`, `GameState` (`Game.kt`); Target's `Operation`, `TargetPuzzle`, `TargetStep`, `Equation`, `TargetState`, `TargetRefusal` (`Target.kt`); the Riddle's `Direction`, `Clue`, `RiddlePuzzle`, `RiddleState`, `RiddleRefusal` (`Riddle.kt`); the number's card, `NumberCard` and its facts (`Number.kt`); `GameRecord` (a counted game: over, not a practice, never the guided game), `NotebookEntry`, `Milestone`, `Nearness`, `Statistics` (`Progress.kt`); Phase 3's `GameMode.GUIDED`, `Motion` and `UserSettings`' feel and the phone's two flags, `WidgetLook` (`WidgetLook.kt`: a card's ground, colour, finish, opacity, switches); Phase 4's Slide (`Slide.kt`: `Push`, `JoinRule`, `SlideMode`, `SlideStatus`, `SlideBoard`, the puzzles `SlideTiles`, `SlideProblem`, `QuotientsBoard`, `SlideSetup`, `SlideState`, `SlideRecord`, the records `SlideRecords`) and `Milestone`'s six; Phase 5's Lattice (`Lattice.kt`: `Relation`, `LatticeGrid`, `LatticeNotes`, the moves `LatticeMove`, `LatticeRefusal`, `LatticeStatus`, `Clash`, `LatticeReason`, `LatticeHint`, `LatticeState`, `LatticeStanding`, a grid opened as the ladder shows it, `LatticeRecord`, the records `LatticeRecords`) and `Milestone`'s three |
| `:core:domain` | pure Kotlin/JVM | the engines (PLANNING §4): `target/` (`TargetLevel`, `Solver`, the shortest way written so two implementations agree; `TargetPool`, the base level's 6334 and their orders; `TargetGenerator`; `Target`, a game's steps, refusals, undo, help, leave and resume), `riddle/` (`RiddleLevel`, `Clues`, the catalog with its ids and groups; `RiddleGenerator`; `Riddle`, attempts, directions, bounds, clues shown), `facts/` (`Factorisation`, `Classes.kt`: what a number is), `daily/` (`SeededRandom`, `Seeds`, `Puzzles`, `Dailies`, six puzzles a date; `DailyCalendar`, the one class that reads the clock; `CountedGame`, `GameDay`, `Streaks`, `ArchiveMonth`), `level/FreePlay` (the n-th free game), `game/Games` (start, leave); Phase 2's: `facts/NumberCards` (`NumberCard.of(n)`, pinned from 1 to 9999 against `tools/reference/facts.py`), `progress/` (`Statistics.of`, `onShortestWay`, `Milestones`), `Streaks.longest`, `notebook/Notebook` (from the counted games, pages of a hundred, the lenses), `backup/` (`Backup`, `BackupCodec`: the file's frame, kotlinx.serialization), `share/ShareText`; Phase 3's: `game/Guided` (2, 3, 7, 8 → 13), `game/Lessons` (`Lesson`, the line a moment asks for; Phase 6's `SlideLesson` and `LatticeLesson`, a first game's, and `LatticeLinesDue`), `game/FirstRun`, `daily/DayRow` (a day's row, the start page's and the card's), `card/` (`TodayCards`, `CardFit`: the home-screen card's day and forms); Phase 4's `slide/` (`Slides.push`, the push under both rules with where every tile went; `Entry`, a tile drawn, on the edge left, or none; `Slide`, the four modes' start, push, undo, start again, see the way, leave, end and resume, and `hopeless`, a Quotients board whose values can no longer all go, searched by `Emptying`; `SlideOrders` and `SlideGames`, the seeds, the orders and a game's setup; `Problems` and `Quotients`, the frozen files in `resources/slide/` read once; `SlideRecords.of`), `SeededRandom.skipping` (the n-th tile drawn without the ones before), `SlideDay` and `SlideStanding`, how a day of Slide's stands, `ShareText`'s Slide and Lattice, and `Milestones`' six read from Slide's counted games; Phase 5's `lattice/` (`LatticeLadder`, the seven numbers and their levels, and the grid that comes `next`, a `LatticeSpot`; `DivisorNet`, a number's divisors in their columns and the lines between them; `Lattices`, a number's divisors, lines and borders; `Reasoner`, the three steps with their reasons, in an order PLANNING §4.11 writes; `Lattice`, start, the four moves, undo, start again, the help and the check as the state's `hint`, resume; `Clashes`; `LatticeNotesOf`, the app's notes; `KeyShape`; `LatticeGrids`, the frozen files in `resources/lattice/` read once; `LatticeRecords.of`), and `Milestones`' three read from its counted grids |
| `:core:data` | Android library | what is kept (PLANNING §5): Room in `db/` (`ThatsTheNumberDatabase` version 4: `games`, `steps`, `attempts`, `milestones`, `slide_games`, `lattice_games`, `Migration1To2`, `Migration2To3`, `Migration3To4`; `GameDao`, `SlideDao`, `LatticeDao`), `GameRepository` (a day's counted games at three levels, free games, practice replays, a month's counted games, `save(id, state)` for a move, an undo, a start again and a help, answering the milestones a game's end unlocks), `SlideRepository` (Slide's games: a day's begun on its own date alone, the classic, free ones, practices, `save(id, state)` for a push or an undo, answering the milestones reached, a classic's tiles at their push; `dayGames(date)` and `underWay()` as they change, for the pages; `linesDue(mode)`, whether a first game's lines are still to say; its rows read in `SlideRows.kt`), `LatticeRepository` (the Lattice's games: `grid(number, level, place)`, a grid's counted game begun once, `practice`, `save(id, state)` for a move, an undo, a start again or a help, answering the milestones the solving move reaches; `observeLadder()`, how each grid opened stands, `observeCounted()`, `linesDue()`; its rows read in `LatticeRows.kt`), `ProgressRepository` (the counted games as `GameRecord`s, the milestones with their instants), `FirstRunRepository` (the first run due once, never on a phone that holds a game; the first Riddle's lines due until a Riddle has ended, never on a phone that holds one over), `GameRepository.guidedGame()`, `BackupRepository` (a copy, `fits`, the restore in one transaction), `SettingsRepository` on DataStore (the look, a level a game and Slide's two, who writes the Lattice's notes, the first plan's keys removed by `RetiredSettings`), `DayTicker`, `Stored` (the names things have on disk), `TodayDoor` (the intent a card's row opens its game of today by, read back by the app) and `HomeScreenCards` (the pin request as Settings sees it, bound by `:widget`), the Hilt module with the phone's clock (`di/`) |
| `:core:designsystem` | Android library | M3 theme (two generated dresses), typography with a game's roles (`wordmark`, `eyebrow`, `tileSymbol`, `heroNumber`), the accent and the ink button (`theme/Accent.kt`), the words two pages say (`words/`: `gameName()`, `levelName()`, `levelLine()`, `numberFormat()`, `latticeNotesName()`, `clueText()`, a clue's sentence, one string a kind; `factorsRead()`, `numbersRead()` and `signsRead()`, a product, a list and a sentence with signs as TalkBack reads them; `onDate()` and `sinceDate()`, a date with its article, which Italian elides before the 8th and the 11th: a sentence never writes an article before a date), shapes, motion, page gutter (`PageWidth.kt`); the home-screen card's seven colours and its dress (`theme/WidgetPalette.kt`) and its finishes (`theme/WidgetFinish.kt`, the family's, computed from the ground, every ink kept at 4.6:1); the number's card (`components/NumberCardView.kt`, `CardTags`; the milestones' names and lines in `words/`); a number in its notebook standing (`components/StandingCell.kt`, drawn by the notebook and the start page's card; its words `standingName()`, `standingSaid()`); a choice among a few (`components/ChoiceSegments.kt`: `ChoiceSegments`, a level's name whole in its segment; `SegmentsBlock`, rows of two for more than a row holds; `ChoiceRow`); the game's tile (`components/GameTile.kt`: a number, a number chosen, the number found), its keys (`GameKey.kt`: an operation, neutral or held chosen; `NumberKey`, a number to set on a grid with how many are left), the pieces' colours and their edges (`theme/Pieces.kt`, `PieceColors`), and the few icons the game draws (`icons/GameIcons.kt`); the sounds (`sound/`: `GameSound`, `GameSounds` on `SoundPool`, `Feel` and `LocalFeel`, the two switches the app provides, `LocalSoundPlayer` where a test listens, `rememberSounds()`, `rememberHaptics()`; `SlideNote`, a join's note by the tile made); Slide's tile (`components/SlideTile.kt`), its eleven tones and the board's colours (`theme/SlideTones.kt`); the Lattice's board and a clash's ink by its ground, and the shares a grid is drawn by, `LatticeShares` (`theme/LatticeColors.kt`); the figure of a number's divisors (`components/DivisorFigure.kt`); what every game's page shares (`page/`: `GameTopBar`, `DayLevels`, `PageQuestion`, `LeaveQuestion`, `QuietAction` (one that looks quiet and still answers, one held as a switch), `Voice` with its `Announcer` and `TellQuestion`, `LessonBox` and `TellLesson` (a first game's lesson in the rule's place, and its telling), `MilestoneNote`, `PageTags`, and their words; `EndCard`, the end card with each game's how and what comes next in it (`WhatNext`, `NextWords`, `Onward`: a next game the game itself names), a milestone's note, "Share the result", the number's card under it, `RisingEnd`, and `TellEnd`, the end and its milestones told by the voice); sharing (`share/`: `ShareSheet`, the picture shown and sent through the `FileProvider` of this module's manifest, or the text; `ResultPicture`, the picture drawn from a `PictureSpec`, Target's steps, the Riddle's attempts, Slide's board or the Lattice's grid as it begins, never a numeral of the puzzle) |
| `:core:testing` | Android library, test-only | `assertAccessible()` (labels, 48dp touch targets, no text cut, no words covered, no button read as not selected), `walkPage()`, `writeScreenshot()`, `ReadmePicture` with `writeReadmePicture()` (the README's pictures, on request) and `TalkBack` (what the phone would speak of a page as it is played, and the state it puts before a node's words, `spoken()`), shared as `testImplementation` |
| `:feature:game` | Android feature | the games' pages (PLANNING §7.3 to §7.8): what they share in `GamePage.kt` (the game's line, the line `SaidLine`, `GameTags`; the parts Slide's page shares too are `:core:designsystem`'s `page/`), `Coach.kt` (`RuleOrLesson`: the guided game's and the first Riddle's lesson in the rule's place, the box the design system's; `lessonText()`), `GameModel` (the view models' common half: the game read, the moves saved in order, the question, the day's levels, practice, another), `Said`, `NextGame`; `share/Shared.kt` (each game's text and picture for the design system's sheet); Target's in `target/`: `TargetUiState` (the whole page from one game: its tiles by key, the line, the end), `TargetViewModel` (the touches made into steps, undo, start again, help, give up), `TargetScreen`, `Table` (the tiles followed by their keys, a step brought together, a refusal shaken), `TargetEndCard`, `TargetRoute`, `Texts`; the Riddle's in `riddle/`: `RiddleUiState` (the board's rows and cells from the bounds and the hand, the clues shown, the digits typed, the end), `RiddleViewModel` (a number touched or typed made into an attempt, cross out, the keypad), `RiddleScreen` (the clues, where the player stands, a hardware keyboard), `Board` (rows of ten folding, a cell turning, dense targets), `Keypad`, `RiddleEndCard`, `RiddleRoute`, `Texts` |
| `:feature:slide` | Android feature | Slide (PLANNING §7.24 to §7.26): its page, `SlidePageUiState.of(date, day, underWay, counted, settings)`, `SlidePageViewModel` (each door: today's games, the free ones, the classic, a new one asked about on its own page), `SlidePageScreen`, `SlidePageRoute`; the end, `SlideEnd` and `EndLine` in the board's state, `SlideEndCard`, `Shared` (the text and the picture's words); the board: `SlideUiState.of(game, pieces, ...)` (the whole board page from one game: the cells as TalkBack reads them, the tiles, the next tile's labels, `SlideCounts`, `SlideLine`, the note, the `SlideMoment`), `Pieces` (a tile's identity across the pushes, checked against the board), `SlideViewModel` (a push, an undo, a start again, the way; a new classic or a free one left asked about; the day's levels; a milestone's note), `SlideScreen` (the page, the keyboard, what is felt, heard and told), `Board` (the cells, the tiles followed by their `key`, the labels, the nudge, the swipe), `SlideParts` (the counts, a Problem's panel, the rule, the line and a first game's lesson in one place that keeps its room, the keys, the actions), `Texts`, `SlideTags`, `SlideRoute` |
| `:feature:lattice` | Android feature | the Lattice (PLANNING §7.27 to §7.29): its page, `LatticePageUiState.of(standings, choice, notes)` (the ladder's `RungUi`s, the number chosen with its `GridUi`s, the one `GridDoor`; a `LadderChoice` holds until a grid is played after it), `LatticePageViewModel` (opened on a number from the Notebook, as if it had been touched there), `LatticePageScreen`, `LatticePageRoute`; the end, `LatticeEndCard` (the figure and its line, the next grid, the practice), `Shared` (the text and the picture's words and signs); the grid, `LatticeUiState.of(game, practice, chosen, notesOn, writer, answer, moment, asking)` (the whole page from one game: the `LatticeCellUi`s with their notes and their `SideUi`s, the `BorderUi`s, the `LatticeKeyUi`s in the number's shape, `LatticeFill`, the line as a `LatticeSaying`, the `LatticeMoment`), `LatticeViewModel` (a key made into a number, a note or a strike; the help and "Set it", the check, undo, start again asked about; one `Table` for the game and the hand, so a move and its moment are drawn at once; what the help said found again and not counted twice), `LatticeScreen` (the page, a keyboard, what is felt, heard and told), `Board` (the cells and the signs drawn, not nodes of their own; the pop, the shake, the wave), `LatticeParts` (the line's place that keeps its room, a first grid's lesson in it, the keys, the actions), `Texts` (the page's sentences and TalkBack's), `LatticeTags`, `LatticeGridRoute` |
| `:feature:onboarding` | Android feature | the first run (PLANNING §4.17, §7.20): `OnboardingScreen` (three pages, `OnboardingStep`: the welcome with the mark in the game's tiles, the level for both games, the first game with the guided puzzle at rest; the row of three step tiles, the wide ink button in one place, the quiet way past, the system's back a page back), `OnboardingRun` (the page and the level in saved state), `OnboardingViewModel` (the level kept as both games', the guided game begun, the run done), `OnboardingRoute` |
| `:feature:home` | Android feature | the start page (PLANNING §7.11, §7.12): `HomeUiState.of(date, counted, todays, settings, freeUnderWay, latestFree, month, opened, openedGames, notebook, slides, ladder)` (the whole page from what is kept: today's `DayRowUi`s at the player's level, the button's game, the streaks, the month, the day opened, free play), `HomeViewModel` (the ticker's date, a daily opened, a free game taken up or drawn anew or asked over, a level chosen, the month and the day opened in the saved state), `HomeScreen` (the name, today's card with its rows, its button and the streaks, the door to the progress page, free play with its levels, the Notebook's card once a number is in it; `GameRow`, the row every game of the page is opened by), `OtherGames` (Slide and the Lattice, a row each right under today's card, with their pictures: `SlideRowUi`, `LatticeRowUi`), `Calendar` (the month, two marks a day, the key, a day opened), `Texts` (the page's sentences and TalkBack's), `HomeRoute` |
| `:feature:notebook` | Android feature | the Notebook (PLANNING §4.14, §7.16): `NotebookUiState.of(notebook, hundred, opened, lens, query, missing, solved)` (the whole page from `Notebook.of` and what the page holds: the hundred's cells with their standings, the lens's ring and count, the number opened with its entry, its card and, for one of the Lattice's seven, `GridsUi`, the door to its grids, the field), `NotebookViewModel` (the counted games and the ladder read every time; the hundred, the number opened, the lens, the field in the saved state; it opens on the number met last), `NotebookScreen` (the top bar with the count, the find field and a hardware keyboard's Enter, the lenses in a row that scrolls sideways, the number opened with its history over `NumberCardView`), `Hundred` (rows of ten, dense targets, the rings in the slot's margin, the key), `Texts`, `NotebookRoute` |
| `:feature:progress` | Android feature | the progress page (PLANNING §4.8, §7.17): `ProgressUiState.of(games, slides, lattices, milestones, settings, today, choice)` (the whole page from the counted games: each daily game's `StreakUi`; the `StatisticsUi` shown, `DailyStatisticsUi` with its `DistributionRowUi`s or `SlideStatisticsUi`, a mode of Slide's with its `SlideRowUi`s, or `LatticeStatisticsUi`, a `LatticeRowUi` a number of the ladder; each `MilestoneUi` reached on its day or how near), `ProgressViewModel` (the ticker's date, the counted games, Slide's and the Lattice's too, and the milestones read every time, off the main thread; the `ProgressChoice`, the game, the mode and the level, in the saved state, the level the player's until one is chosen), `ProgressScreen` (the top bar, the streaks, the statistics with the games and levels as segments, the milestones, the card that opens Your data), `ProgressParts` (the distribution's rows with their label tiles and bars, Slide's with their words, the Lattice's against their own grids, the latest lit in the ink blue; a milestone's badge and nearness), `Texts`, `ProgressRoute` |
| `:feature:settings` | Android feature | Settings (PLANNING §7.22, §7.23): `SettingsScreen` from `UserSettings` alone (`SettingsActions`; how to play, the games' levels and Slide's two, who writes the Lattice's notes, the language's row, sound and touch, the appearance, Copies, About, Credits, each section arriving once), `HowToPlay` (the four pictures from `GameTile`, `GameKey` with no touch, the board's cells, Slide's tiles and key and the Lattice's neighbours, said as examples; "Play the first game again"), `SettingsParts` (the section, the rows, the top bar, `arrive`), `SettingsViewModel` (each choice written at once, `playGuided`), `SettingsRoute` (the version; `SettingsIntents`: the system's per-app language page, the browser), `LicencesScreen` (the app, the typefaces, `LIBRARIES` with the catalog's versions through `BuildConfig`, the notes, the sounds); Your data, its first page (PLANNING §4.15, §7.18; Open 51), in `data/` (`DataContents.underWay`, the games under way, said when no game is over): `DataViewModel` (the Storage Access Framework's files written and read through the `ContentResolver`, `BackupCodec` and `BackupRepository`'s copy, check and restore; one `DataTask` at a time, a `DataOutcome` or a `DataFailure`, a `RestorePreview` asked about before anything is written), `DataScreen` (what the phone holds as the language's list, "Keep a copy", "Bring one back", what came of it under its card, the question), `DataRoute` |
| `:widget` | Android library | the home-screen card «Today's numbers» on Glance (PLANNING §4.18, §8), on its own, tied to no other app's card: `TodayCardWidget` and `TodayCardReceiver`, `TodayCardContent` (the three forms from `CardFit`'s plan), `CardTexts` (its words and TalkBack's, measured in the launcher's face), `MarkPainter` (a row's mark as the calendar's), `WidgetCard` (the family's card: corner, insets, grounds, `widgetInk`, `GroundPainter`'s finishes, `fontScale`), `WidgetModel`/`WidgetModelLoader` (`guardedLoad`), `WidgetUpdater` (a redraw when today's rows, the streaks or the dress change), `HomeCards`, `WidgetRefresh`, `WidgetFailure`, `refresh/MidnightAlarm` and the exempt broadcasts, `WidgetLookStore` (the `widgets` file, never backed up), `SettingsWork`, `PinnedCards`, `WidgetPreviews`, `WidgetSamples`; the settings page in `config/` (`WidgetConfigActivity`, `WidgetConfigScreen`, `CardPreview` with the real card). Its tests draw the card as a launcher does (`renderCard`, `cutTexts`) to `build/screenshots` |
| `:app` | application | `Application` (starts `WidgetUpdater`, publishes the picker's preview), `MainActivity` (the settings to the theme; a card's row read through `TodayDoor`), the shell on Navigation 3 (`shell/`: `ThatsTheNumberRoot`, `OnboardingKey` to the first run while `FirstRunRepository.due()` says so, the guided game then over the start page, `StartKey` to the start page, `HomeRoute`; `TargetKey` and `RiddleKey` to the games' pages, a free game left asked about there; `NotebookKey` to the Notebook; `ProgressKey` to the progress page; `SlideKey` to Slide's page and `SlideGameKey` to a game of Slide's; `LatticeKey` to the Lattice's page, on a number when the Notebook asks for one, and `LatticeGridKey` to a grid, the next one taking a solved one's place; `DataKey` to Your data, from the progress page and Settings; `SettingsKey` from the start page's upper corner, the guided game over it; `LicencesKey` from Settings; a game of today a card's row asked for, opened over the start page by `ShellViewModel.openToday`, after the first run), DI entry points |

To come with their first code, as in the family: the other `:feature:*` (the rest of PLANNING §2). Pure modules stay pure: a class there that needs a `Context` is in the wrong module.
Features depend on `core:*`, never on each other.

A page is drawn from one immutable state (`TargetUiState.of(game, chosen, operation, said, ...)`), so a
test draws any moment of a game without a database; its view model keeps what the hand holds (Target's
number chosen and operation held, the Riddle's digits typed and numbers crossed out) in
`SavedStateHandle`, never stored, and saves each move as it is made, one after the other. The engine decides what a step makes and whether it is refused: a page never does
the game's arithmetic.

The page's hand (PLANNING §7.5 to §7.7): a page replays nothing, so what it sees when it is drawn is
at rest and only what happens on it moves; a tile of the table is followed by what it is (its place
in the puzzle, "n2", or the step that made it, "s1"), not by where it stands, which holds only while
every tile takes its `key` from one call (a `key` in each branch of an `if` makes the tile anew in its
new place); a moment the line speaks for has a number (`Said.id`), so the same step refused twice
shakes twice. Haptics are the view's constants, and TalkBack is told by the page's voice (`Voice`,
`Announcer` in `:core:designsystem`'s `page/`: polite live regions on three nodes that stay, a sentence at a time and
in turn, so the same sentence twice is heard twice); nothing that appears with its words is a live
region, since the phone does not speak it, and nothing with words lies whole under others, since Compose does not give
such a node to TalkBack (`assertAccessible()` fails on one); a button sets `selected` only when it is, never `selected = false`, which the phone
reads out as "not selected". `TargetTalkBackTest`, `RiddleTalkBackTest`, `SlideTalkBackTest` and `LatticeTalkBackTest` walk whole
games by what TalkBack hears (`TalkBack` in `:core:testing`: the page looked at every 100 ms, as Compose
looks, a node heard only if the page's view gives it), and `CardTalkBackTest` the card's rows. `WholeAppTalkBackTest` (`:app`) walks the real activity
on the real graph, from the first run to every game's end and through the other pages, in the three
languages, on the day it runs on, and writes what is read to `app/build/talkback`: read it after a
change of words. `TargetHandTest`, `RiddleHandTest`, `SlideHandTest` and `LatticeHandTest` stop the clock and read each moment off the drawing: with the clock
stopped nothing tells the page that its state was written, so the test does (`give`), the frame
after draws it, and a moment is counted from there (a moved piece's bounds are read only when its
`testTag` is inside its `graphicsLayer`). A Slide tile is followed by the number `Pieces` gave it, one
number a tile for the whole game, never by its cell. The view model tests have the database answer on
the thread that asks, so a state is read on the thread that made it. `MeasuresTest`
(`:core:domain`, `daily/`) makes ten years of days at every level of both games and pins PLANNING
§4.9's tables.

In the engine a number is an `Int`, a product checked (`Math.multiplyExact`), never trusted. A value its tests pin against
`tools/reference/games.py` is in `Reference.kt` (test sources): when the two disagree the plan is read
again, and neither is corrected to agree with the other. **What is fixed for good from 1.0.0** is
PLANNING §6.3's table, each thing with its test, and `ContractTest` says it in the code: from then a
value there is never written again. A wrong fact about a number is the worst
fault this app can have, so the engine's arithmetic is exact or throws, and its tests walk whole
pools and whole ranges, not samples.

What is on disk is a contract with the schema: a kind, a mode, a level, a status, an operation, a clue and a setting are
stored under names written out in `Stored`, never an enum's own, and `StoredTest` pins each (a test
that fails there is not corrected to pass). A game's state is never stored: a game is its puzzle
and its moves (Target's steps and helps, the Riddle's attempts, Slide's pushes, the Lattice's moves and helps), played again by
`Target.resume`, `Riddle.resume`, `Slide.resume` and `Lattice.resume`; `GameRepository.save` keeps what the stored game and the new state share. `SchemaTest` holds every version's identity hash in
`COMMITTED`, asks the code for its own and opens the first release's file with the app's builder: a
new version adds its hash, its migration and a test that takes a file with something in it through
it. `BackupRulesTest` (`:app`) holds the backup's allowlist to the names the code gives its files.
The time is read through `Provider<DailyCalendar>`, anew at every call, never from a clock kept.

## Invariants (non-negotiable)

- **Never add a forbidden permission**: the list is `ForbiddenPermissionPatterns` in
  `ForbiddenPermissions.kt` (network, location, exact alarms, battery exemptions, advertising id,
  camera, microphone, SMS, contacts, accounts, calendar, phone state, storage, installed apps,
  sensors). The build fails on the merged manifest; a library that adds one is removed or patched with
  `tools:node="remove"`. Files go through the Storage Access Framework, sharing through the share sheet.
- **No ads, no analytics, no accounts, no Play Services, no proprietary library**, and nothing that
  phones home.
- **Battery first**: no service, no polling, no wakelocks, no exact alarms, no periodic workers.
- **Backup is an allowlist** (`app/src/main/res/xml/data_extraction_rules.xml`): the database and the
  settings file, nothing else. A database or settings file with another name must be named there.
- **Every user-facing string is a resource, in English, Italian and Spanish** (`values/`,
  `values-it/`, `values-es/`), with plurals where counts appear, each written in its language, never
  translated word for word. The name stays *That's The Number* in every language
  (`translatable="false"`). Capitals are drawn (`uppercase(locale)`), never written in a string.
  Numbers and dates are formatted with the locale's own patterns.
- **The database is a contract**, from the day there is one: the Room schema is exported and
  committed, every migration has a test, never `fallbackToDestructiveMigration`.
- **No new third-party dependency without approval**, and its license must be GPL-3.0-compatible
  (Apache-2.0, MIT, BSD).

## Code style

Kotlin official style (ktlint `intellij_idea` via Spotless), no `!!`, `Flow` over `LiveData`,
immutable UI state, MVVM with unidirectional data flow. Code and documentation in English. Comments
explain *why*, not what.

## Design

The family's visual language (`docs/adr/0002-design-language.md`), held as roles (color, type, shape)
in `:core:designsystem`, never as hexes inside a composable; `theme/Scheme.kt` is generated, never
hand-edited. Every animation collapses to a fade under reduced motion and never gates information.
Nothing is said by colour alone. No dead tab, and no button drawn before it does something.

**The pieces** (PLANNING §7.2) are the game's own and follow no dress: `PieceColors`, drawn through
`GameTile` (a number in ink blue, a number chosen in amber and lifted by its edge, the number found)
and `GameKey` (an operation, neutral, or chosen in amber and held down), each standing on an edge of
its ground's deeper colour. A tile's shape is a share of its side, never pixels, and `GameTileTest`
and `GameKeyTest` read the shapes and the colours off the drawing: a change to a piece is looked at in
its pictures and in its test. On the game page a colour is a piece's: nothing there wears the dress's
primary. A tile's numeral is sized by the tile, never by the text size.

**The launcher mark** (PLANNING §7.10: two white tiles, 2 and 3, and on them the 6 they make, amber and
turned as if just set down, on the app's pavone, a peacock blue, `#0A6880`: the owner's choice, 20 Dec 2026) is written by
`tools/draw_launcher_icon.py`, in the family's series (the app's colour as the ground, a white symbol
with one amber accent, within the 28-unit keyline): change the script and re-run it, never the XML.
Its digits are Google Sans Bold's outlines, written into the script. Inside the app the pavone is spent
on three things only, in the tones of PLANNING §7.13 (`AccentColors`, `accent()`, `accentButtonColors()`, pinned by `ContrastTest`): the start page's one button, the line a number found is greeted with, a milestone.

**Accessibility and foldables**, from the start: a screen's tests call `assertAccessible()` on what
they draw, and walk the page at twice the text size and on an open foldable (`walkPage()`, which also
wants a heading on the first screen); text inks are pinned at 4.5:1 by `ContrastTest`. A page leaves
`pageGutter()` on each side. The UI tests write screenshots to each module's `build/screenshots`: look
at them after changing a screen, before committing.

## The family in the code

The sister apps are named **only** in the root `README.md` and in the project's documents (the ADRs,
this file): never in a string the app shows, and never in the code, comments and tests included.

## Signing and CI

- **Debug signing**: `keystore/debug.keystore` is intentionally committed (alias
  `thatsthenumber-debug`, passwords `android`) so debug APKs from CI and any machine share one
  signature. Do not regenerate it. Debug builds and the debug-signed release carry a crash page
  (`app/src/crashpage`), never a release signed with the release key.
- **Release signing**: the real keystore lives OUTSIDE the repo; the `release` signingConfig is created
  only when the four `THATSTHENUMBER_KEYSTORE*` / `THATSTHENUMBER_KEY_*` properties are all set (from
  `~/.gradle/gradle.properties` locally, from `ORG_GRADLE_PROJECT_*` env vars in CI). In CI they come
  from the repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
  (the family's names). Never commit the real key, never regenerate it.
- **The release key's SHA-256 fingerprint** is
  `F4:6A:02:61:87:E0:51:58:B6:D9:E1:5F:CE:EC:9A:D7:31:A4:93:36:E4:83:08:10:30:E6:7A:A7:3A:60:4D:69`:
  published in `keystore/README.md` and the root README, pinned in `release.yml`, which refuses an
  APK signed by any other key.
- **CI** (`android-ci.yml`, pull requests and pushes to `main`): formatting, forbidden permissions,
  unit tests and lint run *before* the APKs. **Release** (`release.yml`, on `v*` tags; by hand it is a
  rehearsal that publishes nothing): the same gates, then the signed APK, its SHA-256 and the R8
  mapping on a GitHub Release, with the body taken from the tag's `CHANGELOG.md` section (write it
  before tagging).

## Writing `README.md` (root file only)

**No em dashes (`—`) or en dashes (`–`) in the root `README.md`.** Rewrite the sentence rather
than swapping in a hyphen: use a colon when the clause explains, a full stop when the thoughts
are separate, parentheses for an aside. Same house style as the family, deliberately scoped to
that one file: every other file keeps normal punctuation.

Its features are what is built, never what is planned: a game to come is a line of its roadmap. Its
pictures (`docs/screenshots`) are drawn by each module's `ReadmeScreenshots`, from the scenes its
other tests use, in English on a phone of 411 by 891 dp, written at 786 by 1704 pixels (`ReadmePicture` in
`:core:testing`), and only on request (`-PupdateScreenshots`). **A page that changes has its picture
drawn again**, looked at before it is committed, and its `alt` in the README read against it: the
`alt` says what the picture shows.
