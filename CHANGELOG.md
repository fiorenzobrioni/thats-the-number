# Changelog

All notable changes to That's The Number are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

`release.yml` reads the section whose heading matches the tag being pushed (`## [1.0.0]` for
`v1.0.0`) and uses it as the body of the GitHub Release, so a version's entry is written
**before** its tag, and kept to what somebody arriving at that page wants to read.

## [Unreleased]

### Added

- **Play it again, as practice.** A day's number over can be played again from its end card, as
  many times as you like; the day keeps its first result.
- **A number found is greeted in the app's viola.**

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
