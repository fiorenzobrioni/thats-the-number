<div align="center">

# 🔢 That's The Number

**One number a day. Three ways to write it. Played on your phone, sent nowhere.**

Find the hidden number in its prime factors, in its digits or in its Roman numeral: a calm daily
pastime that leaves you a little more at home among numbers. Free and open source, no account,
no ads, no tracking, and no permission to use the internet at all.

![Platform](https://img.shields.io/badge/platform-Android-5E218F?labelColor=FCFAF6)
![Release](https://img.shields.io/github/v/release/fiorenzobrioni/thats-the-number?label=release&labelColor=FCFAF6&color=5E218F)
![CI](https://img.shields.io/github/actions/workflow/status/fiorenzobrioni/thats-the-number/android-ci.yml?branch=main&label=CI&labelColor=FCFAF6&color=5E218F)
![License](https://img.shields.io/badge/license-GPL--3.0--or--later-007DB6?labelColor=FCFAF6)
![minSdk](https://img.shields.io/badge/minSdk-34-70569C?labelColor=FCFAF6)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-F1A000?labelColor=FCFAF6)
![Compose](https://img.shields.io/badge/UI-Compose%20Material%203-007DB6?labelColor=FCFAF6)
![Internet](https://img.shields.io/badge/INTERNET%20permission-none-5E218F?labelColor=FCFAF6)

</div>

> **Status: versions 1.0.0 and 1.10.0 are built and not yet released.** The first is today's
> number, a hidden number a day in each of three scripts (Factors, Digits and Numerals), with its
> page, its keyboards, its motion and the card a game ends on, saved row by row on the phone. The
> second brings the start page with its streaks, the calendar of every day with its archive and
> practice, free play at three levels, and Hard. The app's mark and its colour are chosen. What
> they still wait for is to be tried on a phone, before their tags. The eight versions after them
> are planned, one game at a time. There is nothing to install yet: see [Roadmap](#roadmap).

## What That's The Number is

You know the moment: you have been circling a number, and then it stands in front of you.
"That's the number." The name is that moment, the best one in the game, and the line the game
greets every number found with: *Ecco il numero* in Italian, *Ese es el número* in Spanish.

People have written numbers in three truly different ways, and each is a game here:

| Script | How it writes a number | 84 |
|---|---|---|
| **Factors** | by multiplying: the number's prime factors | 2 · 2 · 3 · 7 |
| **Digits** | by position: units, tens, hundreds | 84 |
| **Numerals** | by adding and subtracting: the Roman numeral | LXXXIV |

Every day there is a number to find in each script, the same for everyone. Each attempt is a
number written in that script; each tile then says whether it is in the right place, somewhere
else in the number, or not in it at all, by its colour and by its shape, never by colour alone.
Beside every row the game writes its value in plain digits, so a row is always read as a number
and not as a row of tiles.

What sets the game apart is that a game leaves something. The keyboard of Factors has primes on
it, not digits. A row that does not belong is refused with its reason: "3,000 is not a square.
The nearest: 2,916 = 54² and 3,025 = 55²." It is a pastime, not a mathematics course: the game is
the teacher, and it never looks like school.

Around the daily a small set of number games is planned, each in its own version: see
[Roadmap](#roadmap).

## Screenshots

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/factors.png" width="250" alt="Today's Factors game, number 1, two rows in, under the line Five primes. A number below 100,000: the row 2 2 3 5 7 with its value 420 beside it, the first 2 in its place as an ink square, 5 and 7 elsewhere as amber discs, the other 2 and the 3 sunk; the row 2 3 5 7 17, worth 3,570, with 2 and 17 in their places; 2 and 7 being typed in the third row, their product 14 beside them; under the grid the key of the three marks; the keyboard of the primes from 2 to 23, with 2 and 17 in ink and 5 and 7 in amber"><br><sub><b>Factors</b>: a keyboard of primes, and their product as you type</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/digits.png" width="250" alt="Today's Digits game, number 1, whose family is A square: 3025 played, its 3 in its place as an ink square, 0, 2 and 5 not in the number; 3000 typed in the second row and refused, with the line 3,000 is not a square. The nearest: 2,916 = 54 squared and 3,025 = 55 squared; the keyboard of the ten digits below, the 3 in ink"><br><sub><b>Digits</b>: a refusal that says why</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/numerals.png" width="250" alt="Today's Numerals game, number 1, A numeral of 7 letters: DCCLXXX with its value 780 beside it, D, C and C in their places as ink squares, the first X elsewhere as an amber disc, L and the other two X sunk; D C C I being typed in the second row, read as 701; the keyboard of the seven letters I V X L C D M, with C and D in ink and X in amber"><br><sub><b>Numerals</b>: a Roman numeral, read as you write it</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/number-found.png" width="250" alt="A number found in two attempts: the rows 2 2 3 5 7, worth 420, and 2 5 7 17 17, worth 20,230, every tile of the second an ink square; under them the line That's the number.; the card with 20,230 written large, its factors 2 · 5 · 7 · 17 · 17, its digits, and Found in 2 attempts"><br><sub><b>That's the number.</b> Written large, and in its scripts</sub></td>
    <td align="center"><img src="docs/screenshots/dark.png" width="250" alt="The same number found, in the dark theme: the ink squares of the right place rimmed in light blue so that they stand off the dark page, the amber discs as they were, the card with 20,230 and its factors on a dark ground"><br><sub><b>Light and dark</b>: the marks keep their colours</sub></td>
    <td align="center"><img src="docs/screenshots/start.png" width="250" alt="The start page on Wednesday 23 December 2026: the name in wide capitals, the subtitle One number a day. Three ways to write it., the date, and the card of today's number, #6: Factors, five primes below 100,000, found in 3, its five small tiles ink squares; Digits, a multiple of 7, 2 of 6, its four small tiles empty; Numerals, 7 letters, to play; the viola button Take up Digits; and the streaks, 6 for Factors, 3 for Digits, 0 for Numerals, with Find today's numbers to keep them going."><br><sub><b>The start page</b>: today's three numbers, and the streaks</sub></td>
  </tr>
</table>

Drawn by the app's own screens in its tests, from sample games of the first days, in English (the
app also speaks Italian and Spanish). The phone's status bar is not in the pictures.
`./gradlew test` draws these again, with many more, into each module's `build/screenshots`.

## Features

What the game does, as it is built today ([VISION.md](./VISION.md) has the full scope):

- 📅 **Today's number**, one for each script and the same for every player, worked out on the
  phone from the date alone: no server, nothing to download. It changes at your midnight.
- ✖️ **Factors**: the number is five primes, and it is below 100,000. Type five of them, from 2
  to 23, and their product is written beside the row as you type. The tiles stand in ascending
  order, so the order is a clue of its own. Any five primes are a number: nothing is refused. Six
  attempts.
- 🔟 **Digits**: four digits, and a family that changes with the day of the week: a multiple of
  9, of 11, of 7, a triangular number, a square, a multiple of 13, a prime. A row outside the
  family is refused with the nearest numbers that belong (2,916 = 54²), and costs no attempt.
  Six attempts.
- 🏛️ **Numerals**: a Roman numeral of five, six or seven letters, in four attempts. The row reads
  as a number beside it, and a numeral not written as it should be is told how it is written.
- 🎯 **The marks**, said by colour and by shape together: a square in ink blue for a symbol in
  its place, a circle in amber for one that is elsewhere in the number, a tile sunk into the page
  for one the number does not have. Each key carries its symbol's best mark the same way.
- 🃏 **The end of a game**: the number written large, and in its three scripts (its prime
  factors, its digits, its numeral when it has one), with how the game went.
- 💾 **A game is kept as it is played**: every row is saved the moment it is entered, so a game
  closed in the middle is found where it was left. It is kept on the phone and nowhere else.
- 🏠 **A start page** with today's three numbers, each with what it hides in short, its tiles in
  small and how it stands; one button for the thing to do today; and the streaks, the days in a row
  each script's number was found on its own day.
- 📆 **The calendar**: every day since the first number, three small marks a day, one a script, as
  the game draws its marks. A day touched opens with its three games, to play from the archive, to
  take up or to see. A day caught up later is its day's result, and no streak's.
- 🔁 **Play it again, as practice**: a day's number over can be played again from its end card; the
  day keeps its first result.
- 🎲 **Free play, at three levels**: as many numbers as you like, in the script you choose. Factors
  from four primes to six, Digits from three digits to the primes of four, Numerals from four
  letters to nine. A number with rows asks before it is left for a new one.
- 🧗 **Hard**: every clue found must be used in the rows that follow, in every script.
- ✨ **Made to feel good**: tiles and keys with a thickness, a symbol set down on its tile, the
  primes sliding aside for a smaller one, a row revealed tile by tile, a refused row that shakes,
  a wave through the row of a number found before its card rises; discreet haptics.
- 🤝 **For every player**: shapes as well as colours, TalkBack told each row, each refusal and
  how the game ended, text at twice its size, a fade in the place of every movement when the
  phone's animations are off, a centred column on an open foldable, a hardware keyboard.
- 🌍 **English, Italian and Spanish**, each written in its own voice, with numbers in the
  language's own separators; light and dark.

## Principles

| | |
|---|---|
| 🔒 **Offline and private** | no `INTERNET` permission: That's The Number sends nothing. The build fails if a network, location, advertising id, camera, microphone, contacts, accounts, storage or installed-apps permission appears |
| 🎯 **Few things, done very well** | the daily comes first and alone; every other game has its own version, and is built only when the one before it is finished |
| 🧮 **Every game leaves something** | a game about numbers teaches something true about numbers, without ever looking like school |
| 🔢 **Numbers, not symbols** | a game belongs here only if its numbers are numbers: a puzzle that would play the same with letters or colours in their place is another app's |
| 📖 **Open** | the code under the GPL, every hidden number computed from its rule on the phone, nothing taken from a list, the APK built by CI |
| 🎨 **Its own identity** | its name, look and colours are its own, not taken from any existing game |
| 🔋 **Battery is a feature** | no service, no polling, nothing running while the game is not on screen |

## Install

Android 14 (API 34) or newer. There is no release yet: the first comes with 1.0.0 (see
[Roadmap](#roadmap)).

When it comes:

1. Download `thats-the-number-vX.Y.Z.apk` from the
   [latest release](https://github.com/fiorenzobrioni/thats-the-number/releases/latest).
2. Open it on the phone and allow installs from that source when Android asks.

**Verify the download.** Put the APK and its `.sha256` file in one folder and run
`sha256sum -c thats-the-number-vX.Y.Z.apk.sha256`. To check that the APK is genuine, compare its
signing certificate (`apksigner verify --print-certs`, or AppVerifier on the phone) with this
SHA-256 fingerprint:

```
F4:6A:02:61:87:E0:51:58:B6:D9:E1:5F:CE:EC:9A:D7:31:A4:93:36:E4:83:08:10:30:E6:7A:A7:3A:60:4D:69
```

**Updates.** That's The Number has no network access, so it cannot check for updates. Use
GitHub's "Watch, Custom, Releases" notifications, or
[Obtainium](https://github.com/ImranR98/Obtainium). Every release will install over the previous
one and keep your games.

## Roadmap

Everything in the vision is planned, in ten phases, and each phase closes a version. The plan,
with every decision and its reason, is in [PLANNING.md](./PLANNING.md):

- **Phase 0**, foundations: the build, the design system, CI, the keys. *Done.*
- **Phase 1** (1.0.0), today's number in the three scripts: the engine, the tile and its marks,
  the data, the page, its motion. *Built; to be tried on a phone before its tag.*
- **Phase 2** (1.10.0), the start page, the archive of the dailies and free play with its
  levels. *Built; to be tried on a phone before its tag.*
- **Phase 3** (1.20.0), what a game leaves: the hints, the number's card, the Notebook, your
  progress, your data. *To come.*
- **Phase 4** (1.30.0), the daily whole: a guided first game, settings, sound. *To come; its
  mark and its colour are chosen already.*
- **Phase 5** (1.40.0), Slide: a sliding game of merging tiles, with its lenses, its problems
  and a game of the day. *To come.*
- **Phase 6** (1.50.0), the Lattice: a grid whose symbols are a number's divisors. *To come.*
- **Phase 7** (1.60.0), Rule: a hidden rule on the numbers from 1 to 100, found by asking.
  *To come.*
- **Phase 8** (1.70.0), Bridge: the same number in the three scripts at once. *To come.*
- **Phase 9** (1.80.0), Count and Line, the two smallest games. *To come.*
- **Phase 10** (1.90.0), everything, looked at again as one app. *To come.*

A phase is planned in a session of its own before it is built, and no version is a phase of
plumbing alone: each ends with something new to play.

## Build

Requires JDK 21 (the one bundled with Android Studio works) and the Android SDK.

```bash
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew test                      # unit tests, every module
./gradlew :app:lintDebug            # lint, every module
./gradlew spotlessApply             # format the code
./gradlew :app:checkForbiddenPermissions
```

A few Python scripts stand beside the build, run by hand, with nothing to install:

```bash
python tools/draw_launcher_icon.py     # the launcher mark: the script is the drawing
python tools/reference/daily.py        # the values the daily's tests are pinned against
python tools/measure/daily_attempts.py # one of the measures behind the plan's figures
```

For an installable minified build to test with:
`./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`. It is signed with the debug key
committed in `keystore/`, on purpose, so builds from CI and any machine share one signature.
Debug builds carry `applicationIdSuffix ".debug"` and install side by side with the release.

CI runs formatting, the permission check, the tests and lint **before** building the APKs,
so a red suite never produces an installable artifact. A `vX.Y.Z` tag runs the same gates,
then publishes the signed APK, its checksum and the R8 mapping, with the matching
[CHANGELOG.md](./CHANGELOG.md) section as the release notes.

## Tech stack

- **Kotlin** 2.4, **Jetpack Compose** with Material 3, Gradle 9.9 and AGP 9.5, minSdk **34**
  (Android 14), target and compile SDK **37**
- **Room** (the games, row by row), **DataStore** (settings), **Hilt**, **Coroutines** and
  **Flow**, **Navigation 3**
- The game engine in pure Kotlin, apart from the interface: its arithmetic is exact or throws,
  and its tests walk whole pools and whole ranges, not samples
- No data shipped: a day's numbers come from their rule, a seed and a shuffle, pinned by tests
  against a second writing of the rules in Python
- Compose UI tests with Robolectric, accessibility checks included

```text
Compose UI → ViewModel → :core:data (Room, DataStore)
                      ↘ :core:domain (pure Kotlin: the scripts, the marks, a game, the daily)
```

## Project structure

```text
thats-the-number/
├── app/                    # Application, MainActivity, the shell, DI
├── core/
│   ├── model/              # pure Kotlin data classes
│   ├── domain/             # pure Kotlin: the three scripts, the marks, a game, the daily
│   ├── data/               # Room and DataStore: the games kept, the settings, the clock
│   ├── designsystem/       # theme, type, shapes, motion; the game's tiles and keys
│   └── testing/            # shared UI test helpers (accessibility, page walks)
├── feature/
│   ├── game/               # a game's page in its three scripts at their levels, the end card
│   └── home/               # the start page: today's numbers, the streaks, the calendar, free play
├── build-logic/            # convention plugins, the forbidden-permission check
├── tools/                  # the launcher icon, the plan's measures, the daily's reference
├── docs/                   # the architecture decision records, this page's pictures
└── keystore/               # the shared debug key (deliberately committed)
```

Each module joins the build with its first code. `:core:model` and `:core:domain` are pure Kotlin: a
class in them that needs a `Context` is in the wrong module.

## Project documentation

| File | Contents |
|---|---|
| [VISION.md](./VISION.md) | the product: principles, the three scripts, the games, what a game leaves, identity, scope |
| [PLANNING.md](./PLANNING.md) | architecture, the game engines, the numbers, the look of the game, the phased plan and its decisions |
| [docs/adr/](./docs/adr/) | the architecture decision records |
| [CHANGELOG.md](./CHANGELOG.md) | what shipped, per version; a section is written before its tag |
| [CLAUDE.md](./CLAUDE.md) | the operating rules for AI-assisted development in this repo |

## The family

That's The Number is one of seven focused apps with the same look and the same rules:
[Chiaro](https://github.com/fiorenzobrioni/chiaro) (weather),
[Passo](https://github.com/fiorenzobrioni/passo) (step counter),
[Tempo](https://github.com/fiorenzobrioni/tempo) (clock and agenda),
[Tetto](https://github.com/fiorenzobrioni/tetto) (budget),
[Saldo](https://github.com/fiorenzobrioni/saldo) (personal finance) and
[That's The Word](https://github.com/fiorenzobrioni/thats-the-word), the word game it is the
twin of. The two are the family's games. Each stands alone.

## License

[GPL-3.0-or-later](./LICENSE) © 2026 Fiorenzo Brioni. The name *That's The Number* and its mark are
not covered by the licence.

[Google Sans](https://fonts.google.com/specimen/Google+Sans) and
[Inter](https://github.com/rsms/inter) under the SIL Open Font License 1.1. No list of numbers
comes from elsewhere: every number the game hides is computed from its rule. Full attributions in
[licenses/](./licenses/).
