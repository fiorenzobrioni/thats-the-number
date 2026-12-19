# Changelog

All notable changes to That's The Number are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

`release.yml` reads the section whose heading matches the tag being pushed (`## [1.0.0]` for
`v1.0.0`) and uses it as the body of the GitHub Release, so a version's entry is written
**before** its tag, and kept to what somebody arriving at that page wants to read.

## [Unreleased]

### Added

- **Target and Riddle, their rules.** The two new games of the day, each at three levels, with
  six puzzles a day the same on every phone: not yet on a page you can play.
- **Your games kept, for the two new games.** A game of the day at each level, a free game and a
  replay are saved at every move and taken up where you left them.
- **Target, to play.** Today's Target at each level opens from the first page: choose a number,
  an operation and another number until the target is made, with undo, start again, a help and
  give up. Every step is kept; the end shows the number's factors and, when there is one, a
  shorter way.
- **Riddle, to play.** Today's Riddle at each level opens from the first page: a hidden number
  found with a clue and a direction at every attempt missed, touched on a board that narrows as
  you play, or typed at the advanced level; cross numbers out by hand as you think. The end shows
  the number's factors and how many clues it took.

### Changed

- **The three scripts are gone.** Until the new games have their pages, the app opens on a page
  that says the new daily is being built.

## [1.10.0] - 2026-12-19

The start page, the archive of the dailies, and free play at three levels.

### Added

- **A start page of its own.** Today's number in its three scripts, each row with what is hidden
  in short, the number's tiles in small and how it stands; one button for the thing to do today;
  and under them the streaks, the days in a row each script's number was found on its own day.
- **The calendar.** Every day since the first number, each with three small marks, one a script,
  drawn as the game draws its marks. A day touched opens under the month with its three games, to
  play, to take up or to see. A game played from the archive is the day's result, and no streak's.
- **Play it again, as practice.** A day's number over can be played again from its end card, as
  many times as you like; the day keeps its first result.
- **Free play, at three levels.** As many numbers as you like, in the script you choose: Factors
  from four primes to six, Digits from three digits to the primes of four, Numerals from four
  letters to nine. A number under way is taken up; a new one asks before the one with rows is left.
- **Hard.** Every clue found must be used in the rows that follow, in every script; it holds for
  every number not yet begun, and is said on the game's line.
- **A number found is greeted in the app's viola.**
- The change of day is seen with the page open: at midnight it is the new day's.

## [1.0.0] - 2026-12-18

The first version: today's number.

### Added

- **Today's number, in three scripts.** One hidden number a day in each: Factors, Digits and
  Numerals. It is worked out on the phone from the date alone, the same for everyone, with nothing
  downloaded: the app has no internet permission at all.
- **Factors**: the number is five primes. Type five of them, from 2 to 23, and their product is
  written beside the row as you type; six attempts.
- **Digits**: four digits, and each day of the week has its family (a multiple of 9, of 11, of 7,
  a triangular number, a square, a multiple of 13, a prime). A row outside the family is refused
  with the nearest numbers that belong, each written to show why (3,025 = 55²), and costs no attempt.
- **Numerals**: a Roman numeral of five, six or seven letters, in four attempts. The row reads as a
  number beside it, and a numeral not written as it should be is told how it is written.
- **The marks**, said by colour and by shape together: a square in ink blue for a symbol in its
  place, a circle in amber for one that is elsewhere in the number, a tile sunk into the page for
  one the number does not have. The keys carry each symbol's best mark the same way.
- **The page moves with the game**: a symbol is set down on its tile, and in Factors the primes
  already there slide aside for a smaller one; a row is revealed tile by tile, a row refused
  shakes, a number found lifts its row in a wave before its card rises. With the phone's
  animations off, each of these is a fade at the same moment.
- **The end of a game**: the number written large, and in its three scripts (its prime factors, its
  digits, its numeral when it has one), with how the game went.
- **A game is kept as it is played**: every row is saved the moment it is entered, so a game closed
  in the middle is found where it was left. It is kept on the phone and nowhere else.
- **A start page** with the day's three games and how each stands.
- **TalkBack** reads a row as one sentence with its marks and its value, and is told each row as it
  is revealed, each refusal, and how the game ended. A hardware keyboard types too.
- English, Italian and Spanish; light and dark; phones and open foldables, up to twice the text size.
