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

**Changing course (19 Dec 2026)**: trying 1.0.0 and 1.10.0, the owner found the daily too hard and
not engaging, and chose on a prototype (`tools/prototype/index.html`, measured by
`tools/measure/prototype.mjs`) two games in its place, **Target** (a number built from a few others
with the four operations) and **Riddle** (a number found with a clue and a direction at every
attempt); the three scripts leave the game (PLANNING §15, «The daily changes: Target and Riddle»).
PLANNING §15's Open 24 to 31 are answered (the owner took every proposal), and nothing is built on
it until a planning session rewrites VISION and PLANNING (Open 31); until then the code, the README and what follows here still describe
the three scripts, and the owner's trial of 1.0.0 and 1.10.0 is no longer owed.

**State (19 Dec 2026): Phases 1 and 2 are built, versions 1.0.0 (today's number played in its three
scripts) and 1.10.0 (the start page, the archive and its calendar, free play at three levels, Hard, the
streak). They wait for the owner's trial on a phone, and no tag is pushed until the owner asks.** The build, the
design system, CI, the signing, and Phase 1's five steps: `:core:domain`, with the three scripts, the marks, a game, the seeded generator,
the daily's pools and orders, tested on the JVM; the tile with its marks (`GameTile`,
`FeedbackColors`), chosen by the owner on a board (PLANNING §7.2); `:core:data`, where a game is kept
row by row and taken up, with the settings and the day's ticker (PLANNING §5); and `:feature:game`,
the page with its keyboards and its first end card, reached from a provisional start page in the
shell (PLANNING §7.3, §7.4, §7.9; that page is gone since Phase 2's step 5), with its motion, its haptics and what TalkBack is told as things
happen (PLANNING §7.5 to §7.7). Its five steps are ticked and nothing of it is owed in the code; what
remains is the owner's trial on a phone (PLANNING §11). **Phase 2 is built** (planned 19 Dec 2026: the
levels, free play, the archive and its calendar, Hard, the streak, the start page; five steps, PLANNING
§11), and its questions are answered: the owner took every proposal of Open 11 and 16 to 21 (PLANNING
§15, 19 Dec 2026). Its step 1, the domain, is built (the levels, free play, Hard, a free number
left, the streak, the archive's month), and its step 2, the data (free games, practice replays, a
month's results, Hard taken up, the settings' levels and Hard, on the same schema); PLANNING §15,
19 Dec 2026. Step 3's board was seen by the owner: calendar A (three marks a day), the accent kept (its tones in `theme/Accent.kt`), today's small tiles under the script's name (PLANNING §7.12, §7.13, §7.16, §15, 19 Dec 2026). Step 4, the game page of the new modes, is built (the levels' keyboards and grids, Hard's refusals, a free number left, what comes next, the shared words in `:core:designsystem`'s `words/`; PLANNING §7.14, §7.15, §15, 19 Dec 2026). Step 5, the start page, is built: `:feature:home` in the provisional page's place, today's card with its rows and its one viola button, the streaks, calendar A with a day opened under the month, free play's scripts and levels, Hard; and the version is 1.10.0 (PLANNING §7.12, §7.13, §15, 19 Dec 2026). Its acceptance's tests pass; the lines that ask for a phone wait for the owner. Next: the owner's trial, then Phase 3's planning session when the owner asks.
**`VISION.md` and `PLANNING.md` are the
source of truth**, kept as the family's: the vision says what the product is (a hidden number a day
in three scripts, Factors, Digits and Numerals; then Slide, the Lattice and the smaller games), the
plan has the engines' rules (§4), the phases (§11), what is open and the log of
decisions (§15). Never invent a game, a rule, a number's fact or an answer the owner has not given: a
doubt is a question in PLANNING §15's Open, with a proposal.

**Everything in the vision is planned, in ten phases, one game at a time, and each phase closes a
version**: 1.0.0 the first, then 1.10.0, 1.20.0, to 1.90.0, the app whole (PLANNING §11). The phase's
last PR bumps `thatsthenumber.versionName` and writes the version's `CHANGELOG.md` section; a tag is
pushed only when the owner asks, and `release.yml` stays as it is. The database is a contract from
1.0.0; the daily's orders, the grids and the problems are pinned for good at 1.90.0.

**A phase is planned before it is built.** Each phase is built in its own sessions, and a session
knows only what this repository says. A phase opens with a session that builds nothing and brings its
part of PLANNING §4 to §7 to the detail Phase 1 has; the building sessions follow, one step each.
Phase 1 is planned and built (five steps, PLANNING §11); Phase 2 is planned; Phases 3 to 9 are not planned yet. What a session needs and
does not find here is asked, not guessed.

Nothing of Phase 1 or Phase 2 waits for an answer (Open 23, Factors' advanced grid on a short page, closed by the owner: §7.3's rule kept, the page scrolls; PLANNING §15, 19 Dec 2026). Still open (PLANNING §15), each for the phase that needs it: the notes, Slide's
problems, the Lattice's second sign, a daily reminder. The launcher mark
and the app's colour were chosen by the owner on a board (PLANNING §7.10, 19 Dec 2026): the product,
2 and 3 with the 6 they make, on the viola; they are not yet seen on a phone. The name and the
marks were looked at by the owner on the stores and the registers, and the name stays (PLANNING §15,
Open 4, 19 Dec 2026). What was decided before the plan is in `docs/adr/`.

The names of other people's games (VISION §13) appear only in that section: never in a string, in
the code, in the README or in a release note. A figure quoted in the plan comes from a script in
`tools/measure/`, and `tools/reference/daily.py` prints the values the daily's tests pin, `tools/reference/free.py`
free play's (Python, run by hand; not part of the build).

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
- Installable minified build: `./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`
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
| `:core:model` | pure Kotlin/JVM | data classes shared by everything: the appearance's enums and `UserSettings` (with the levels and Hard); `Script`, `Family`, `Mark`, `Level`, `GameMode`, `GameSetup` (with its level and Hard), `GameState`, `Refusal` (Hard's `MustBeAt`, `MustHold` too) |
| `:core:domain` | pure Kotlin/JVM | the engine (PLANNING §4): `script/` (`NumberScript` and its three, `Roman`, the families' arithmetic), `game/` (`Feedback`, `Game` with `leave`, `Hard`), `daily/` (`SeededRandom`, `Pools`, `Dailies`, `DailyCalendar`, the one class that reads the clock; `CountedGame`, `Streaks`, `ArchiveMonth`), `level/` (`Levels`, a script at a level, its keys, pools and attempts; `FreePlay`, the n-th free game) |
| `:core:data` | Android library | what is kept (PLANNING §5): Room in `db/` (`ThatsTheNumberDatabase`, the entities, `GameDao`), `GameRepository` (dailies, free games, practice replays, a month's counted games, Hard taken up), `SettingsRepository` on DataStore (the look, free play's levels, Hard), `DayTicker`, `Stored` (the names things have on disk), the Hilt module with the phone's clock (`di/`) |
| `:core:designsystem` | Android library | M3 theme (two generated dresses), typography with a game's roles (`wordmark`, `eyebrow`, `tileSymbol`, `heroNumber`), the accent and the ink button (`theme/Accent.kt`), the words two pages say (`words/`: `scriptName()`, `levelName()`, what is hidden, `numberFormat()`), shapes, motion, page gutter (`PageWidth.kt`); a choice among a few (`components/ChoiceSegments.kt`: `ChoiceSegments`, `ChoiceRow`); the game's tile (`components/GameTile.kt`), its keys (`GameKey.kt`), a mark's sample, the marks' colours and shapes (`theme/Feedback.kt`), and the few icons the game draws (`icons/GameIcons.kt`) |
| `:core:testing` | Android library, test-only | `assertAccessible()` (labels, 48dp touch targets, no text cut), `walkPage()` and `writeScreenshot()`, shared as `testImplementation` |
| `:feature:game` | Android feature | the game page (PLANNING §7.3, §7.4, §7.14): `GameUiState` (the whole page from one game, at its level, in Hard or not, asked about or left), `GameViewModel` (Hard taken up, leaving, what comes next), `GameScreen` with the grid and the question of a number left, `Keyboard`, `EndCard`, `Texts` (the page's sentences) |
| `:feature:home` | Android feature | the start page (PLANNING §7.12, §7.13): `HomeUiState.of(date, counted, settings, freeUnderWay, latestFree, month, opened)` (the whole page from what is kept), `HomeViewModel` (the ticker's date, a daily opened, a free number drawn, taken up or asked over, the month and the day opened in the saved state), `HomeScreen` (today's card with its `DayRow`s and the streaks, free play, Hard), `Calendar` (the month, its days' three marks, a day opened), `Texts` (the page's sentences) |
| `:app` | application | `Application`, `MainActivity` (the settings to the theme), the shell on Navigation 3 (`shell/`: `GameKey(gameId, askToLeave)`, the next game in the finished one's place; `ThatsTheNumberRoot`, the start page's `HomeRoute` at its root), DI entry points |

To come with their first code, as in the family: the other `:feature:*` (progress, settings, and the rest of PLANNING §2). Pure modules stay pure: a class there that needs a `Context` is in the wrong module.
Features depend on `core:*`, never on each other.

A page is drawn from one immutable state (`GameUiState.of(game, typed, refusal)`), so a test draws
any moment of a game without a database; its view model keeps the keys typed in `SavedStateHandle`, in
the order they were pressed, and saves each row as it is played, one after the other. A script decides what a
key types, how a row is arranged and what it reads as: a page never does a script's arithmetic.

The page's hand (PLANNING §7.5 to §7.7): a page replays nothing, so what it sees when it is drawn is
at rest and only what happens on it moves; a tile of the row being typed is followed by what it is,
not by where it stands, which holds only while every tile of the row, the empty ones too, takes its
`key` from one call (a `key` in each branch of an `if` makes the tile anew in its new place); a
refusal has a number (`refusalId`), so the same row refused twice shakes
twice. Haptics are the view's constants, and TalkBack is told through polite live regions on nodes
that stay. `GameHandTest` stops the clock and reads each moment off the drawing: with the clock
stopped nothing tells the page that its state was written, so the test does (`give`), the frame
after draws it, and a moment is counted from there. `GameViewModelTest` has the database answer on
the thread that asks, so a state is read on the thread that made it. `MeasuresTest`
(`:core:domain`) plays every number of every pool of every level, as it comes and in Hard, and pins
PLANNING §4.9's tables.

In the engine a tile is an `Int`, a row a `List<Int>`, a number a `Long`. A value its tests pin against
`tools/reference/daily.py` or `free.py` is in `Reference.kt` (test sources): when the two disagree the plan is read
again, and neither is corrected to agree with the other. A wrong fact about a number is the worst
fault this app can have, so the engine's arithmetic is exact or throws, and its tests walk whole
pools and whole ranges, not samples.

What is on disk is a contract with the schema: a script, a mode, a status, a family and a setting are
stored under names written out in `Stored`, never an enum's own, and `StoredTest` pins each (a test
that fails there is not corrected to pass). The marks and a game's state are never stored: a game is
its rows, played again by `Game.resume`. `SchemaTest` holds every version's identity hash in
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

**The marks** (PLANNING §7.2) are the game's own and follow no dress: `FeedbackColors`, drawn through
`markStyle()` and `GameTile`, square for the right place, round for elsewhere, sunk for absent. A
tile's shape is a share of its side, never pixels, and `GameTileTest` reads the shapes and the
colours off the drawing: a change to the tile is looked at in its pictures and in that test. A key is drawn the same way (`GameKey`, read by `GameKeyTest`): its symbol's best mark by colour and by a small square or dot in its corner.
On the game page a colour is a mark's: nothing there wears the dress's primary. A row's value and a tile's symbol are sized by the grid, never by the text size, and a row's room is counted in whole pixels.

**The launcher mark** (PLANNING §7.10: two white tiles, 2 and 3, and on them the 6 they make, amber and
turned as if just set down, on the app's viola, `#853DC2`: the owner's choice, 19 Dec 2026) is written by
`tools/draw_launcher_icon.py`, in the family's series (the app's colour as the ground, a white symbol
with one amber accent, within the 28-unit keyline): change the script and re-run it, never the XML.
Its digits are Google Sans Bold's outlines, written into the script. Inside the app the viola is spent
on three things only, in the tones of PLANNING §7.16 (`AccentColors`, `accent()`, `accentButtonColors()`, pinned by `ContrastTest`): the start page's one button, the line a number found is greeted with, a milestone.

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
pictures (`docs/screenshots`) are copies of the pictures the tests draw, scaled to 786 by 1704: a
page that changes has its picture copied again, until Phase 10 writes the test that draws them
(PLANNING §15, 19 Dec 2026).
