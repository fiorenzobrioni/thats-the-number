<div align="center">

# 🔢 That's The Number

**A number to build, a number to find. Played on your phone, sent nowhere.**

Every day a Target to reach with the four operations and a Riddle to find with a clue at every
attempt, each at three levels, and beside them Slide, tiles that slide and add up, and the Lattice,
a grid to fill with the divisors of a number: a calm daily pastime that leaves you a little more at
home among numbers. Free and open source, no account, no ads, no tracking, and no permission to use
the internet at all.

![Platform](https://img.shields.io/badge/platform-Android-004558?labelColor=FCFAF6)
![Release](https://img.shields.io/github/v/release/fiorenzobrioni/thats-the-number?label=release&labelColor=FCFAF6&color=004558)
![CI](https://img.shields.io/github/actions/workflow/status/fiorenzobrioni/thats-the-number/android-ci.yml?branch=main&label=CI&labelColor=FCFAF6&color=004558)
![License](https://img.shields.io/badge/license-GPL--3.0--or--later-007DB6?labelColor=FCFAF6)
![minSdk](https://img.shields.io/badge/minSdk-34-70569C?labelColor=FCFAF6)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-F1A000?labelColor=FCFAF6)
![Compose](https://img.shields.io/badge/UI-Compose%20Material%203-007DB6?labelColor=FCFAF6)
![Internet](https://img.shields.io/badge/INTERNET%20permission-none-004558?labelColor=FCFAF6)

</div>

> **Status: version 0.60.0 is built and not yet released.** It holds the two games of the day,
> Target and Riddle, each at three levels, with the start page, its streaks, the calendar of every
> day with its archive and practice, and free play; what a game leaves: the number's card, the
> Notebook, your progress with its milestones, a result to share, and a copy of your data to keep;
> the daily made whole: a first run with a guided first game, settings with how to play, sounds,
> and a card on the home screen; Slide, a game of the day, puzzles and an endless classic; and the
> Lattice, a ladder of 780 grids. Every move is saved on the phone. The roadmap's six phases
> are built, the last of them the app looked at again as a whole, and the first release, 1.0.0,
> comes when the owner chooses.
> There is nothing to install yet: see [Roadmap](#roadmap).

## What That's The Number is

You know the moment: you have been circling a number, and then it stands in front of you.
"That's the number." The name is that moment, the best one in the game, and the line the game
greets every win with: *Ecco il numero* in Italian, *Ese es el número* in Spanish.

Every day there are two games, the same for everyone, each at the level you choose:

| Game | What is asked | Example |
|---|---|---|
| **Target** | reach a number from a few others with the four operations | 24 from 3, 4, 6 and 1: 6 × 4 = 24 |
| **Riddle** | find a hidden number: every attempt missed says higher or lower and brings a new clue | "It is less than 40. It has two digits." Then 33 |

A game treats a number as a number: it is built by arithmetic you choose, or found by being
greater or smaller and by what is true of it. The goal is always one sentence, and always exact.
A Target can always be reached, and a Riddle's clues together always leave one number only, so
the last attempt can be right.

Beside the daily there is **Slide**: push the tiles, and two equal ones that meet become their sum.
It is played in four ways:

| Slide | What is asked |
|---|---|
| **Make the 256** | the game of the day, on the same tiles for everyone, in as few moves as you can |
| **Problems** | a tile to make in a count of moves, one more than the fewest, always seeing where the next tile will enter |
| **Quotients** | a board to empty: two equal tiles vanish, and a tile that divides the one it meets leaves the quotient |
| **Classic** | the endless one, as high as you can go |

And there is the **Lattice**, the slow one: a grid that belongs to a number and is filled with its
divisors, each once in every row and column. The sign between two cells looks at the one that
divides the other (2 < 12), and no sign is a clue too: neither divides the other. Its 780 grids climb
from 8, four by four, to 36, nine by nine, at up to three levels, and each is solved by reasoning
alone, with no clock.

What sets the game apart is that a game leaves something: the end of every game writes the
number with its prime factors and its card, what is true of it and why, and a Target shows a
shorter way when there was one. Every number met is kept in a notebook. It is a pastime, not a
mathematics course: the game is the teacher, and it never looks like school.

The app is these four games, each built in a version of its own: see [Roadmap](#roadmap).

## Screenshots

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/target.png" width="250" alt="Today's Target, number 28, at the intermediate level: the target 176 written large, the five numbers 6, 6, 10, 10 and 25 as ink blue tiles, the four operations as keys below them, and the help's line Try 25 + 6.; under it Undo, Start again, Help and Give up"><br><sub><b>Target</b>: five numbers, four operations, one target</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/riddle.png" width="250" alt="Today's Riddle, number 28, at the base level: four clues shown (It is odd. It is less than 40. It is not a multiple of 3. It is not a multiple of 5.) and the fifth to come at the next attempt missed; the attempts 50 lower and 20 higher, 3 of 5 left; a board of the numbers from 21 to 50, 24 crossed out by hand and 50 in ink with its arrow down; the switch Cross out"><br><sub><b>Riddle</b>: a clue at every attempt, a board that folds</sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/riddle-typed.png" width="250" alt="Today's Riddle at the advanced level: three clues (It is greater than 770. It is a multiple of 3. It is a multiple of 4.), the attempts 550 higher and 950 lower, 3 of 5 left; above the keypad the line Between 551 and 949 and the digits 9 and 3 typed"><br><sub><b>The advanced Riddle</b>: from 100 to 999, typed</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/target-found.png" width="250" alt="Target 176 reached: the tile 176 in amber beside the 10 left over, the steps 25 + 6 = 31, 31 × 6 = 186 and 186 - 10 = 176, the line That's the number. in the app's colour, and the card with 176 written large, its factors 2 × 2 × 2 × 2 × 11, Built in 3 steps., Play Advanced and Play it again, as practice"><br><sub><b>That's the number.</b> The way, and the number's factors</sub></td>
    <td align="center"><img src="docs/screenshots/dark.png" width="250" alt="A Riddle found in the dark theme: six clues, the attempts 50 lower, 20 higher and 31, the line That's the number., and the card with 31 written large, a prime, Found in 3 attempts, with 4 clues., Play Intermediate, Play it again, as practice and Share the result"><br><sub><b>Light and dark</b></sub></td>
    <td align="center"><img src="docs/screenshots/start.png" width="250" alt="The start page on Wednesday 23 December 2026: the settings button in the upper corner, the name in wide capitals, the subtitle A number to build, a number to find., the date, and the card of today's numbers, #6: Target at the intermediate level, found; Riddle at the intermediate level, under way, 2 of 5; the button Take up Riddle in the app's peacock blue; the streaks, 6 for Target and 1 for Riddle, with Win today's to keep them going. and a chevron to the progress page; under it the other games, Slide, tiles to push, today 3 of 7, and Lattice, divisors in a grid, 31 of 780, each with a small picture of its board"><br><sub><b>The start page</b>: today's two games, the streaks, the other games</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/slide.png" width="250" alt="Slide's page: Tiles that slide and add up: one game a day, puzzles, and the endless one.; Make the 256, number 28, under way after 87 moves, with the button Take it up; the Problems: Base, 5 moves, 6 allowed, perfect; Intermediate, 7 moves, 8 allowed, under way, 3 of 8; Advanced, 9 moves, 10 allowed, waiting; under them the free ones' level and the button Another one, at Intermediate"><br><sub><b>Slide</b>: a game of the day, puzzles, the endless one</sub></td>
    <td align="center"><img src="docs/screenshots/slide-problem.png" width="250" alt="The day's advanced Problem: make 64, moves 2 of 10, it can be done in 9, the tiles to come in a row with the next, a 2, ringed in amber; a board of four by four with tiles from 2 to 16 in paler and deeper blues, and on four cells an amber label with an arrow and a 2, where the next tile enters after each push; the four arrow keys, Undo, Start again and See the way"><br><sub><b>A Problem</b>: where the next tile will enter, always shown</sub></td>
    <td align="center"><img src="docs/screenshots/slide-quotients.png" width="250" alt="The day's advanced Quotients: 10 tiles, 0 moves, fewest 6; a board of four by four with the tiles 80, 7, 5, 4, 4, 28, 25, 2, 4 and 2; the line Empty the board. Two equal tiles vanish; a tile that divides the one it meets leaves their quotient.; the four arrow keys, Undo, Start again and See the way"><br><sub><b>Quotients</b>: a board to empty by dividing</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/lattices.png" width="250" alt="The Lattice's page: Every grid belongs to a number, and is filled with its divisors.; the seven numbers 8, 6, 12, 18, 24, 30 and 36 with their grids' sizes from 4 by 4 to 9 by 9, 8 with a check, 12 chosen; the divisors of 12, the levels with Intermediate chosen and The signs between empty cells are needed too.; its fifty grids in rows of ten, twelve solved in ink blue, two of them marked for help, 7 and 15 ringed in amber; 12 of 50 solved and the button Take up grid 7"><br><sub><b>The Lattice</b>: seven numbers, 780 grids</sub></td>
    <td align="center"><img src="docs/screenshots/lattice.png" width="250" alt="Grid 7 of 12 at the intermediate level, 19 to fill: a board of six by six with a sign between two cells where one divides the other, the first seventeen numbers filled, small notes in the cells after them and the cell chosen in amber; the rule Each divisor of 12 stands once in every row and column. The sign looks at the one that divides: 2 < 12. No sign: neither divides the other.; the keys 1, 2, 4 over 3, 6, 12, each with how many are left; Undo, Clear, Notes, Help, Check and Start again"><br><sub><b>A grid</b>: every border says something</sub></td>
    <td align="center"><img src="docs/screenshots/lattice-end.png" width="250" alt="A grid of 12 solved: the line The lattice is whole. in the app's colour, 12 written large with its factors 2 × 2 × 3, Solved without help., and the figure of its divisors: 1 joined to 2 and 3, 2 to 4 and 6, 3 to 6, 4 and 6 to 12, with the line Each line joins a number to its next multiples. 2 and 3 are not joined: neither divides the other.; the button Next: grid 8"><br><sub><b>The figure of the divisors</b>, whole at the end</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/card.png" width="250" alt="Target 176 reached: the line That's the number., the milestone Both in a day, Target and Riddle won on the same day., the end card with 176 and its factors 2 × 2 × 2 × 2 × 11, Built in 3 steps., Play Advanced, Play it again, as practice and Share the result; under it the card of 176: 10 divisors from 1 to 176, below 176 they add up to 196, so it is abundant; CLXXVI in Roman numerals and 10110000 in binary"><br><sub><b>The number's card</b>: what is true of it, and why</sub></td>
    <td align="center"><img src="docs/screenshots/notebook.png" width="250" alt="The Notebook, 14 numbers: a field to find a number, the lenses Primes, Squares, Cubes and Triangular, and the hundred from 1 to 100 with 10 met: 5, 36, 81, 89 and 97 found in ink blue, 28 and 45 found with help, 17 and 64 missed, 12 ringed in amber and opened under the key with its factors and its history"><br><sub><b>The Notebook</b>: every number met, a hundred at a time</sub></td>
    <td align="center"><img src="docs/screenshots/progress.png" width="250" alt="Your progress: the days in a row, Target 9 (longest 13) and Riddle 5 (longest 6); the statistics of Target, Riddle, Slide or the Lattice, Target chosen, at the intermediate level: 28 numbers found out of 30, 93%, of them 27 of the day and 3 free; built in 3 steps 24 games, the latest lit in ink blue, in 4 steps 4, not found 2; with help 2, on a shortest way 24"><br><sub><b>Your progress</b>: the streaks, each level's statistics, the milestones</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/first-run.png" width="250" alt="The first run's welcome: three small tiles at the top, the first in amber; the mark, an amber 6 set down over the tiles 2 and 3; the name in wide capitals and A number to build, a number to find.; three promises (Two numbers a day, with Slide and Lattice beside them, Something true about each, Nothing else: no account, no ads, That's The Number sends nothing) and the button Begin"><br><sub><b>The first run</b>: what it is, a level, a guided first game</sub></td>
    <td align="center"><img src="docs/screenshots/settings.png" width="250" alt="Settings: how to play, Target with its example 2 × 3 = 6 in the game's tiles and Riddle with 50 lower, 25 higher and 37 found, Slide with 2 and 2 pushed left to make 4 and, in Quotients, 12 and 3 to leave 4, and the Lattice below"><br><sub><b>Settings</b>: how to play, the levels, sound, the look</sub></td>
    <td align="center"><img src="docs/screenshots/home-card.png" width="250" alt="The card's settings page in the dark theme: the card Today's numbers, #13, Wednesday 30 December, on azure: Target at the intermediate level, found with help, a square mark; Riddle, under way, 2 of 5, an amber disc; In a row: Target 6, Riddle 2; under it its sizes from 2×1 to 4×3, and what it stands on: light, dark, as the phone or a colour, azure chosen among seven"><br><sub><b>A card on the home screen</b>: today's two games, at a glance</sub></td>
  </tr>
</table>

Drawn by the app's own screens in its tests, from sample games of the first days, in English (the
app also speaks Italian and Spanish). The phone's status bar is not in the pictures.
`./gradlew test` draws these again, with many more, into each module's `build/screenshots`.

## Features

What the game does, as it is built today ([VISION.md](./VISION.md) has the full scope):

- 📅 **Today's games**, a Target and a Riddle at each of three levels, the same for every player,
  worked out on the phone from the date alone: no server, nothing to download. They change at
  your midnight, and you play at the level you choose, with the day's other levels one touch away.
- 🎯 **Target**: choose a number, an operation and another number, and the two make a new one in
  their place, until the target is made. Each number is used once, and not all are needed. A
  result is always a whole number above zero: a division that is not exact is said, and costs
  nothing. From four numbers and a target up to 60 to six numbers and a target up to 999, and
  every puzzle needs its level's steps and no fewer.
- 🪜 **Undo, start again, a help**: a step is undone at any time; a help shows the next step of a
  shortest way from where you stand, and a game won with help counts and is marked; giving up
  shows a whole way.
- 🔎 **Riddle**: a hidden number in a range and a few attempts. Every attempt missed says higher
  or lower and brings the next clue ("It is even.", "Its digits add up to 9."). An attempt the
  directions already rule out is said and costs nothing. From 1 to 100 to 100 to 999, in five
  attempts.
- 🔢 **A board that folds**: at the first two levels the numbers are touched on a board of the
  range, which folds away what the directions rule out; cross numbers out by hand as you think.
  At the advanced level the number is typed, on the keypad or on a hardware keyboard.
- 🟦 **Slide**: push the tiles with a swipe, with four keys or with a keyboard's arrows. **Make the
  256** once a day, on the same tiles for everyone; three **Problems** and three **Quotients**
  boards a day, one a level, and as many free ones as you like; and the endless **Classic**, with
  your best score and your highest tile. In the puzzles a push can be undone and the way seen, and
  every one can be solved: its fewest moves are known, and shown when yours were more.
- 🔷 **The Lattice**: grids to fill with the divisors of a number, on a ladder of seven numbers and
  780 grids, every one open from the start and with one solution. Notes by hand or by the app; a
  help that says which cell comes next and why, and sets it at a second touch; a check when you ask
  for it. No grid is lost, and as many as you like wait half filled. At its end a grid draws the
  number's divisors, each joined to its next multiples.
- 🃏 **The end of a game**: the number written large with its prime factors, how the game went,
  and for a Target a shorter way when there was one.
- 🪪 **The number's card**, under the end card: what the number is and what shows it, its
  divisors and what those below it add up to (perfect, abundant or deficient), whether it is a
  square, a cube, triangular, a Fibonacci number, a power of 2 or a palindrome, its Roman numeral
  and its binary. Fifty numbers carry a note on what makes them worth meeting, each checked
  against its source.
- 📓 **The Notebook**: every number a game ended on, in pages of a hundred, each found, found with
  help or missed, with how often it was met and its card. A number is found by typing it, and the
  card's facts (primes, squares, cubes and the rest) light up where they fall on each hundred. The
  card of one of the Lattice's seven numbers opens its grids.
- 📈 **Your progress**: the daily games' streaks and the longest there have been; their statistics
  at each level, the share of numbers found and how many steps or attempts they took; Slide's, mode
  by mode; the Lattice's, number by number; and fourteen milestones, each said once, in the game that reached it, and kept with its
  day.
  Recognition, never a key: nothing is locked.
- 📤 **Share a result**, as a picture of the game's own pieces or as a line of text, showing how
  the game went and never the number.
- 🗂️ **Your data**: a copy of your games, milestones and choices saved to a file you keep where you
  like, and brought back on this phone or another, read whole and checked before it takes the
  place of anything, and only after you say yes. No permission is asked: the system's own file
  picker hands the file over.
- 💾 **A game is kept as it is played**: every move is saved the moment it is made, so a game
  closed in the middle is found where it was left. It is kept on the phone, and the app sends it
  nowhere.
- 👋 **A first run**: at the first launch, three pages (what the app is, the level to start the
  day's two games at, a first game), then a guided Target on 2, 3, 7 and 8 whose rules are said one at a
  time as you meet them, where the rule stands. It counts nowhere. Your first Riddle, your first
  games of Slide and your first grid of the Lattice say their rules too, each when it comes, once. A phone that already holds games goes straight to its start
  page.
- ⚙️ **Settings**, from the start page's upper corner: how to play the four games, with a small
  example of each and the guided game again; each game's levels; who writes the Lattice's notes; the app's language; sounds, vibration and
  motion; the theme, the colours and the typeface; your data; and the credits of every library and
  typeface with its licence.
- 🔊 **Sounds** made for the game, short and soft: a tick under each touch, two notes as numbers
  meet, higher or lower as an attempt misses, a bell for the clue it brings, a rising arpeggio for
  a number found. Silent whenever the phone is, and each with its own switch.
- 📱 **A card on the home screen**, «Today's numbers»: which of today's two games are done, still to
  play or under way, at your level, and your streaks; never a number of the day. A row opens its
  game. From one cell to as large as you like, on the light or dark ground, the phone's colours or
  one of seven, flat or with a finish. It changes when a move changes it and at midnight, with
  nothing running in between.
- 🏠 **A start page** with today's Target and Riddle at your level and how each stands, one button
  for the thing to do today, and the streaks: the days in a row each game was won on its own day.
  Right under it Slide and the Lattice, each with how it stands.
- 📆 **The calendar**: every day since the first, a small mark a game, said by shape as well as
  colour (a square found, a sunken tile missed, a disc under way). A day touched opens with its
  two games, to play from the archive, to take up or to see. A day caught up later is its day's
  result, and no streak's.
- 🔁 **Play it again, as practice**: a day's game over can be played again from its end card; the
  day keeps its first result.
- 🎲 **Free play, at three levels**: as many games as you like, of either game. A game under way
  is taken up; a new one asks before the one under way is left.
- ✨ **Made to feel good**: tiles and keys with a thickness, two numbers brought together into
  their result, a refused step that shakes, a board that folds and a number that turns, the
  number found lifted before its card rises; discreet haptics and sounds.
- 🤝 **For every player**: shapes as well as colours; TalkBack told every move as it is made, how
  the game ended and the milestone it reached, with every sign read as a word, a whole game of
  each kind, Slide's four and the Lattice's grids with them, walked by what TalkBack hears in the
  tests, and the whole app from its first run to every game's end; text at twice its size; a fade in the place
  of every movement when the phone's animations are off or Settings asks for less motion; a
  centred column on an open foldable; a hardware keyboard.
- 🌍 **English, Italian and Spanish**, each written in its own voice, with numbers in the
  language's own separators; light and dark.

## Principles

| | |
|---|---|
| 🔒 **Offline and private** | no `INTERNET` permission: That's The Number sends nothing. The build fails if a network, location, advertising id, camera, microphone, contacts, accounts, storage or installed-apps permission appears |
| 🎯 **Few things, done very well** | the daily comes first and alone; every other game has its own version, and is built only when the one before it is finished |
| 🧮 **Every game leaves something** | a game about numbers teaches something true about numbers, without ever looking like school |
| 🔢 **Numbers, not symbols** | a game belongs here only if its numbers are numbers: a puzzle that would play the same with letters or colours in their place is another app's |
| 📖 **Open** | the code under the GPL, every hidden number computed from its rule on the phone, every puzzle made by the project's own scripts, the APK built by CI |
| 🎨 **Its own identity** | its name, look and colours are its own, not taken from any existing game |
| 🔋 **Battery is a feature** | no service, no polling, nothing running while the game is not on screen |

## Install

Android 14 (API 34) or newer. There is no release yet: the first will be 1.0.0 (see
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

The road is six phases after the foundations, and each phase closed a version, from 0.10.0 to
0.60.0; the first release published will be 1.0.0. Every game was
played on a prototype before its phase was planned. The plan, with every decision and its reason, is
in [PLANNING.md](./PLANNING.md):

- **Phase 0**, foundations: the build, the design system, CI, the keys. *Done.*
- **Phase 1** (0.10.0), the new daily: Target and Riddle at three levels, the start page, the
  archive and its calendar, free play, the streaks. *Done.*
- **Phase 2** (0.20.0), what a game leaves: the number's card, the Notebook, your progress, your
  data, sharing. *Done.*
- **Phase 3** (0.30.0), the daily whole: a guided first game, settings, sound, and a home-screen
  card with today's games. *Done.*
- **Phase 4** (0.40.0), Slide: a sliding game of merging tiles, with a game of the day, its
  Problems, Quotients and the classic. *Done.*
- **Phase 5** (0.50.0), the Lattice: a grid whose symbols are a number's divisors, with a
  sign wherever one divides the other. *Done.*
- **Phase 6** (0.60.0), everything, looked at again as one app: how each game is found and first
  met, the Lattice's levels judged by playing, and every puzzle pinned by a test, so that a day's
  games never change once 1.0.0 is out. *Done.*

Each phase was planned in a session of its own before it was built.

## Build

Requires JDK 21 (the one bundled with Android Studio works) and the Android SDK.

```bash
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew test                      # unit tests, every module
./gradlew :app:lintDebug            # lint, every module
./gradlew spotlessApply             # format the code
./gradlew :app:checkForbiddenPermissions
./gradlew test -PupdateScreenshots  # draws this page's pictures again, too
```

A few Python scripts stand beside the build, run by hand, with nothing to install:

```bash
python tools/draw_launcher_icon.py     # the launcher mark: the script is the drawing
python tools/make_sounds.py            # the game's sounds: the script is the sound
python tools/make_slide.py --jobs 8    # Slide's six files, written once (53 minutes on eight cores)
python tools/make_lattice.py           # the Lattice's seven files (ten seconds, made again by CI)
python tools/reference/games.py        # the values the daily's tests are pinned against (a minute)
python tools/measure/daily_games.py    # the measures behind the plan's figures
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
- **Room** (the games, move by move), **DataStore** (settings), **Hilt**, **Coroutines** and
  **Flow**, **Navigation 3**, **kotlinx.serialization** (the copy of your data), the **Storage
  Access Framework** (where a copy goes, with no permission), **Glance** and **WorkManager** (the
  card on the home screen)
- The game engine in pure Kotlin, apart from the interface: its arithmetic is exact or throws,
  and its tests walk whole pools and whole ranges, not samples
- The daily's numbers come from their rule, a seed and a shuffle, pinned by tests against a second
  writing of the rules in Python; Slide's puzzles are six files of a thousand made by a script,
  each played along its way and searched for a shorter one by the tests; the Lattice's 780 grids
  are seven files made the same, each solved twice by the tests, by two solvers that share no code
- Compose UI tests with Robolectric, accessibility checks included; the pictures on this page are
  drawn by them
- A **Baseline Profile** for the start, the first run and the four games: what Android compiles
  first, before it has learnt how the app is used

```text
Compose UI → ViewModel → :core:data (Room, DataStore)
                      ↘ :core:domain (pure Kotlin: Target, Riddle, Slide, the Lattice, the daily)
```

## Project structure

```text
thats-the-number/
├── app/                    # Application, MainActivity, the shell, DI
├── core/
│   ├── model/              # pure Kotlin data classes
│   ├── domain/             # pure Kotlin: Target, Riddle, Slide and the Lattice, the daily, the number's card, the progress
│   ├── data/               # Room and DataStore: the games and milestones kept, the copy, the settings
│   ├── designsystem/       # theme, type, shapes, motion; the games' tiles and keys, the end card, sharing
│   └── testing/            # shared UI test helpers (accessibility, page walks)
├── feature/
│   ├── game/               # Target's page and the Riddle's at their levels
│   ├── home/               # the start page: today's games, the streaks, the calendar, free play
│   ├── lattice/            # the Lattice's page, its grid, its end
│   ├── notebook/           # the Notebook: every number met, a hundred at a time, with its card
│   ├── onboarding/         # the first run: what the app is, the level, a first game
│   ├── progress/           # your progress: the streaks, the statistics, the milestones
│   ├── settings/           # settings, how to play, the credits; your data, a copy saved and brought back
│   └── slide/              # Slide's page, the board in its four modes, its end
├── widget/                 # the card on the home screen, «Today's numbers», on Glance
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
| [VISION.md](./VISION.md) | the product: principles, the two games of the day, the games to come, what a game leaves, identity, scope |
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
comes from elsewhere: every number the game hides is computed from its rule, and every puzzle
of Slide's and every grid of the Lattice's is made by the project's own scripts. Full attributions in
[licenses/](./licenses/).
