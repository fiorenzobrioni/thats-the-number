# Changelog

All notable changes to That's The Number are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

Every phase is a 0.x version, never published; 1.0.0 will be the first release on GitHub, after
whichever phase the owner chooses, its section saying what the app is by then.

`release.yml` reads the section whose heading matches the tag being pushed (`## [1.0.0]` for
`v1.0.0`) and uses it as the body of the GitHub Release, so a version's entry is written
**before** its tag, and kept to what somebody arriving at that page wants to read.

## [Unreleased]

## [0.60.0] - 2026-12-22

Everything, looked at again as one app: how each game is found, and how it is first met. No new game,
and the last version of the road before the first release.

### Added

- **From a number to its grids.** In the Notebook, the card of 6, 8, 12, 18, 24, 30 or 36 has a row
  under it that opens that number's grids in the Lattice, and says how many are solved.
- **A first game says its rules as they happen**, in Slide and in the Lattice as in the Riddle: a line
  or two under the board, one at a time, each when its moment comes and once. Slide has them for its
  sum, for the Problems and for Quotients. The game counts as any other, and a phone that has played
  one already does not hear them.

### Changed

- **Slide and the Lattice stand right under today's numbers** on the start page, in one card with a
  row each: a small picture of the game, and how it stands. They were its last two cards.
- **How to play says Quotients' rule**, with a picture of its own beside the sum's.
- **The welcome** names Slide and the Lattice, and the level asked there says it is for the day's
  two games.
- **The start and the four games are the first thing the phone compiles**: the APK carries the list
  of what to compile, so the phone does not have to learn it from use.

### Fixed

- **Settings** says when a copy of your games leaves the phone: when you save one, or when Android's
  own backup takes it. It said that they stay on the phone, which the backup makes untrue.
- **Your data** no longer says "No game played yet." for a moment as it opens on a phone that holds
  games.
- **In Italian, a date on the 8th or the 11th** takes its article as it is said: "l'8 gennaio",
  "dall'11 gennaio".
- **TalkBack** says what became of a copy saved or opened, what a lens finds in the Notebook's hundred
  as it is chosen, and that a number looked for is not met yet.

## [0.50.0] - 2026-12-22

The Lattice, the slow game: a grid to fill with the divisors of a number, where every border between
two cells is a clue.

### Added

- **The Lattice**, a new game, from its card at the foot of the start page. Each divisor of a number
  stands once in every row and column, as 1, 2, 3, 4, 6 and 12 on a grid of 12. The sign between two
  cells looks at the one that divides the other, and no sign says that neither does.
- **A ladder of 780 grids** on seven numbers, 8, 6, 12, 18, 24, 30 and 36, from four by four to nine
  by nine, at up to three levels. Every grid is open from the start, has one solution, and is
  reached by reasoning alone. No grid is lost and none has a clock: leave as many as you like half
  filled, and each is found as it was.
- **Notes** in a cell, by hand or written by the app, as you choose.
- **A help that says why**: which cell comes next, and what tells it; a second touch sets the
  number. Two numbers that cannot stand together are shown at once, and "Check" finds one that is
  wrong and does not show it yet.
- A grid solved ends on **the figure of its number's divisors**, each joined to its next multiples,
  and on the number's card; it can be shared as a picture of how it begins, never its solution, and
  played again as practice. Three new milestones.
- **The Lattice on the progress page**, a row a number: how many of its grids are solved, and how
  many without help. In Settings, who writes its notes, and its part of how to play.
- **The Lattice with TalkBack**: a cell is read with what each of its borders says; a number set, a
  clash, the help with the cells it speaks of, an undo and the end are said as they come. It is
  played from a hardware keyboard too.

### Fixed

- **TalkBack said "not selected" before every day of the calendar and every number met in the
  Notebook.** Only the one opened says that it is selected now.
- The card of a small triangular number wrote its sum wrong: "1 + 2 + … + 2" for 3, "1 + 2 + … + 3"
  for 6. A short sum is written whole.
- At twice the text size, the words of a choice are as large as they should be, and a game's name is
  no longer broken over its streak.

## [0.40.0] - 2026-12-22

Slide, the first game beside the daily: tiles that slide and add up, once a day, as puzzles, or
without end.

### Added

- **Slide**, a new game, from its card at the foot of the start page. Push the tiles with a swipe,
  with four keys or with a keyboard's arrows, in four ways:
  - **Make the 256**: once a day, on the same tiles for everyone, in as few moves as you can.
  - **Problems**: a tile to make in a count of moves, one more than the fewest, always seeing where
    the next tile will enter. Three a day, one a level, and as many free ones as you like.
  - **Quotients**: a board to empty, where two equal tiles vanish and a divisor leaves the
    quotient. Three a day too, and free ones.
  - **Classic**: the endless one, with your best score and your highest tile.
- Slide's games end on the card of the tile you reached, or on the fewest way when yours was
  longer. A game of the day can be played again as practice, and a result shared as a picture of
  the board, without its numbers, or as text. Six new milestones.
- **Slide on the progress page**, beside Target and the Riddle: the classic's best score and the
  tiles you reached, the days you made the 256, and how many Problems and Quotients boards you
  solved in the fewest moves, level by level. Its six milestones stand with the other five.
- **Slide with TalkBack**: every push says what met, what vanished and where the new tile entered; a
  Problem's cell says that the next tile would enter there, and after which push; the end, a
  milestone and a board that can no longer be emptied are said as they come.
- **Slide in Settings**: the levels of its Problems and of Quotients, and its part of how to play.

### Fixed

- **TalkBack missed most of what a game said.** Of the sentences said as a game is played (a step, a
  refusal, an attempt's direction, the end) only about one in three reached it, in Target and the
  Riddle too, since 0.30.0. All of them are heard now.
- The number's card and its notes are read in words: "A square: 12 times 12.", where the sign was
  read.
- Before a copy is brought back, a phone with only games under way is told that they will be
  replaced, no more that nothing is lost; Your data says them on this phone and in a copy too.
- In Settings, a choice on one line stands in the middle beside one on two.

## [0.30.0] - 2026-12-20

The daily, whole: a first run and a guided first game, settings, sounds, and a card on the home
screen.

### Added

- **Sounds.** Short and soft, made for the game: a tick under each touch, two notes as numbers
  meet, higher or lower as an attempt misses, a bell for the clue it brings, a rising arpeggio
  for a number found and bells for a milestone. Silent whenever the phone is.
- **A first run.** At the first launch, three pages: what the app is, the level to start both
  games at, and a first game. A phone that already holds games goes straight to its start page.
- **A guided first game.** A Target on 2, 3, 7 and 8, its rules said one at a time as you meet
  them, where the rule stands. It counts nowhere: no streak, no statistic, no number in the
  Notebook.
- **Your first Riddle says its rules too**, each when it comes: the hidden number, what an attempt
  missed rules out, the clues, crossing out. Once, and never again after it ends.
- **Settings**, from the start page's upper corner: how to play both games, with a small example
  of each and the guided first game again; each game's level; the app's language; sounds,
  vibration and motion; the theme, the colours and the typeface; your data; what the app is, whose
  it is and its licence; and a page that credits every library and typeface with its version and
  its licence.
- **A card on the home screen**, «Today's numbers»: which of today's two games are done, still to
  play or under way, at your level, and your streaks; never a number of the day. A game's row
  opens it. From one cell to as large as you like, on the light or dark ground, the phone's, or
  one of seven colours, flat or with a finish; added from Settings or from the launcher's widgets,
  and dressed from its own settings. It changes when a move changes it, and at midnight.

### Fixed

- **TalkBack hears the whole game.** How a game ended, the milestone it reached and the question
  before a free game is left are said as they come, where they were silent; a step undone and a
  start again are said too, and a sentence that comes twice (the same refusal, a step made again
  after an undo) is heard twice. The help and a refused division are read in words ("Try 25 plus
  6."), a lesson of the first games once, and the keypad no longer says that nothing is typed
  after every attempt.
- **The number's card, read aloud**: its factors in words ("2 times 2 times 11"), its divisors as
  a list, and its Roman numeral and binary form after their names.

## [0.20.0] - 2026-12-20

What a game leaves: every number met, with what is true of it, your progress, and your data.

### Added

- **The number's card.** Under the end card, the number found as a card: what it is, its
  divisors and their sum, whether it is a square, a cube, triangular, a Fibonacci number or a
  power of 2, a palindrome, its Roman numeral and its binary; fifty numbers carry a note on what
  makes them worth meeting.
- **Milestones.** Seven days in a row, both games in a day, the whole day, ninety numbers met and
  the shortest way: each said once, on the end card of the game that reaches it.
- **Share the result.** A counted game is shared as a picture or as text, showing the game's shape
  and never the number.
- **The Notebook.** Every number a game ended on, in pages of a hundred from 1 to 999, each found,
  found with help or missed; a number opened shows how often it was met and its card. A number
  can be looked for by typing it, and the card's facts (primes, squares, cubes and the rest) light
  up where they fall on each hundred. The start page opens it on the number met last.
- **Your progress.** The streaks at the foot of today's card open a page of their own: each game's
  streak with the longest there has been; a game's statistics at each level, the share of the
  numbers found and how many steps or attempts they took, the latest game lit; and the milestones,
  each with the day it was reached or how near it is.
- **Your data.** A copy of your games, milestones and choices saved to a file you keep where you
  like, and brought back on this phone or another: read whole and checked first, it takes the
  place of what the phone holds only after you say yes, and every game under way is found where
  it was left. A file that is no copy, a newer one or a damaged one is refused, and nothing is
  changed. No permission is asked: the system's file picker hands the file over. Open it from the
  last card of your progress.

### Changed

- **The base Riddle** hides its number in five attempts, where it had six, and may also say that
  the number is not a multiple of 3, 4 or 5, or whether it is a prime: it hides almost every
  number from 1 to 100, where it kept coming back to a few. The days already played keep their
  puzzles.

## [0.10.0] - 2026-12-19

The first version: a number to build, a number to find, every day.

### Added

- **Target.** A target and a few numbers: choose a number, an operation and another number, and
  the two make a new one in their place, until the target is made. Each number is used once, and
  not all are needed. A step can be undone and the game started again at any time; a help shows
  the next step of a shortest way, and giving up shows a whole one. The end shows the target's
  factors and, when there is one, a shorter way.
- **Riddle.** A hidden number in a range, found in a few attempts: every attempt missed says
  whether the number is higher or lower and brings a new clue, and the clues together always
  leave one number only, so the last attempt can be right. The numbers are touched on a board of
  the range that folds away what the directions rule out, or typed at the advanced level; cross
  numbers out by hand as you think. The end shows the number's factors and how many clues it took.
- **Three levels for each game.** Target from four numbers and a target up to 60 to six numbers
  and a target up to 999; Riddle from a number between 1 and 100 to one between 100 and 999, in
  five attempts. Each day has a Target and a Riddle at every level, the same on every phone,
  worked out from the date alone, with nothing downloaded: the app has no internet permission.
- **The start page.** Today's Target and Riddle at your level, how each stands and one button for
  the thing to do today; the streaks, the days in a row each game was won on its own day.
- **The calendar.** Every day since the first, with a mark for each game. A day touched opens under
  the month with its two games, to play, to take up or to see. A game played from the archive is
  the day's result, and no streak's.
- **Free play.** As many games as you like, of either game, at the level you choose. A game under
  way is taken up; a new one asks before the one under way is left.
- **Play it again, as practice.** A day's game over can be played again from its end card; the day
  keeps its first result.
- **Your games kept.** Every move is saved the moment it is made, so a game closed in the middle is
  found where it was left. It is kept on the phone and nowhere else.
- The change of day is seen with the page open: at midnight it is the new day's.
- **TalkBack** reads every tile, key, row and clue, and is told each step, each attempt and how the
  game ended. A hardware keyboard types the Riddle's numbers.
- English, Italian and Spanish; light and dark; phones and open foldables, up to twice the text
  size.
