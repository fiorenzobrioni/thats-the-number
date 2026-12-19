# That's The Number — Vision

> Status: approved by the owner on 18 December 2026 («Approvo tutto quello che hai scritto»), from the proposal of the same day; the summit of Slide and the Lattice, Claude's answers to the two questions the owner asked next, confirmed by the owner the same day, with everything in §8 planned as one road of versions, from 1.0 to 1.90. The owner's answers are at the end. Written in English, as the family writes its documents.
>
> **Under revision (19 December 2026).** The owner tried 1.0.0 and 1.10.0 and found the daily too hard and not engaging; on a prototype the owner chose two games in its place, **Target** (a number built from a few others with the four operations) and **Riddle** (a number found with a clue and a direction at every attempt), and let the three scripts leave the game (PLANNING.md §15, «The daily changes: Target and Riddle»). What §1, §2, §5, §6, §8 and §9 say of the three scripts is no longer the plan; PLANNING.md §15's Open 24 to 31 are answered, and they are rewritten for the owner's approval by the planning session of Open 31.

## 1. In one sentence

**That's The Number** is an Android game in which, every day, you look for a hidden number written in three different ways (its prime factors, its digits, its Roman numeral) until the moment you can say "there, that's the one". It is the twin of That's The Word: the same daily habit, with numbers in the place of words, and around the daily a small set of number games. Premium quality, open source, entirely offline.

## 2. Name and voice

**That's The Number** is what you say when the number you were circling finally stands in front of you. It is the line with which the app greets every win.

- The name stays in English in every language of the interface.
- The victory line is rendered in the other languages in the same spirit (*Ecco il numero.*, *Ese es el número.*).
- The repository's name: `thats-the-number`.

Subtitle: **One number a day. Three ways to write it.** (*Un numero al giorno. Tre modi di scriverlo.* / *Un número al día. Tres maneras de escribirlo.*)

Tone of the texts: the twin's. Short, calm, a little theatrical. No exclamation marks, no gamer slang, no school voice: the app never says "lesson", "exercise" or "well done". Every text is written in the three interface languages with the same rhythm, not translated word for word.

## 3. Principles

1. **Few things, done very well.** The daily comes first and alone. Every other game has its own phase and is built only when the one before it is finished.
2. **Every game leaves something.** What sets the app apart is that a game about numbers teaches something true about numbers, without ever looking like school: the game is the teacher, the card at the end says the rest.
3. **Numbers, not symbols.** A game belongs here only if its numbers are numbers: a puzzle that would play the same with letters or colours in their place is another app's.
4. **Offline and respectful.** No account, no ads, no tracking. The app does not ask for permission to access the Internet.
5. **Open.** Code under the GPL-3.0-or-later licence, the build produced by CI.
6. **An identity of its own.** Names, look and colours original, not taken from existing games (§13).

## 4. Who it is for

- Whoever plays the twin and wants the same five minutes with numbers.
- Whoever likes numbers and wants a carefully made pastime without ads.
- Whoever was told at school that they were "not good with numbers", and is.

An honest promise: it is a pastime that leaves you a little more at home among numbers, not a mathematics course.

## 5. The three scripts, and the interface's languages

People have written numbers in three truly different ways, and each is a game here:

| Script | How it writes a number | Example: 84 |
|---|---|---|
| **Factors** | Multiplying: the number's prime factors | 2 · 2 · 3 · 7 |
| **Digits** | By position: units, tens, hundreds | 84 |
| **Numerals** | Adding and subtracting: the Roman numeral | LXXXIV |

The scripts are to this app what the three game languages are to the twin: the daily has one number for each, and the player chooses which to play.

- **Interface**: English, Italian, Spanish (the owner, 18 Dec 2026). It follows the device's language and can be changed from the settings.
- Numbers are written with each language's own separators.

The working names in this document are the English ones. The games' names in the three languages (the owner, 18 Dec 2026):

| English | Italian | Spanish |
|---|---|---|
| Today's number | Il numero di oggi | El número de hoy |
| Factors | Fattori | Factores |
| Digits | Cifre | Cifras |
| Numerals | Romani | Romanos |
| Slide | Scorri | Desliza |
| Lattice | Reticolo | Retículo |
| Rule | Regola | Regla |
| Bridge | Ponte | Puente |
| Count | Conti | Cuentas |
| Line | Retta | Recta |

## 6. Basic rules of the daily

Common to the three scripts:

- A hidden number to find in a limited number of attempts.
- Every attempt is a number written in the script, and must be well written in it.
- After every attempt each tile gets a feedback: right place, present elsewhere, absent.
- The feedback is given by **colour and shape together**, never by colour alone.
- Beside every attempt the app writes its value in plain digits, so that a row is always read as a number and not as a row of tiles.

### Factors

- The keyboard has **prime numbers**, not digits. A number is composed by multiplying them, and its product is shown while it is typed.
- The hidden number has a known count of prime factors (five in the daily); its tiles are its factors **in ascending order**. The daily's number has five digits at the most (the owner, 18 Dec 2026).
- Six attempts.
- Any choice of primes is a number, so nothing is refused: there is no wrong word.
- The order is a clue of its own. Hidden 1386 = 2 · 3 · 3 · 7 · 11, attempt 420 = 2 · 2 · 3 · 5 · 7: right, absent, right, absent, elsewhere. "There is a 7, but not at the end" also says that the last prime is greater than 7.

### Digits

- The hidden number belongs to a **family** that is said before the game: a multiple of 11, a square, a prime.
- Every attempt must belong to the family. This is the script's spelling: in a multiple of 9, three digits known all but decide the fourth.
- A refusal teaches: "3000 is not a square. The nearest are 2916 = 54² and 3025 = 55²."
- The family changes with the day of the week, the easy ones first and the hard ones at the weekend: the multiples of 9, of 11, of 7, the triangular numbers, the squares, the multiples of 13, and on Sunday the primes.
- Four digits, six attempts.

### Numerals

- The keyboard has the seven letters I V X L C D M. Every attempt must be a well-formed numeral of the hidden one's length (MCDXV = 1415).
- It is the gentle script, the one to start from, and the one that looks most like the twin: five to seven letters in the daily, and four attempts.

## 7. The app's structure

| Screen | Content |
|---|---|
| **Start** | The number of the day in evidence for each script, the calendar of the dailies, access to the other games. |
| **Game** | The grid, the script's keyboard with its marks, the hints, the end-of-game card. |
| **Notebook** | The numbers met, each with its card, with search. |
| **Progress** | Statistics, streaks and milestones. |
| **Settings** | The level of each script, the Hard option, sounds, vibration, animations, backup, licences. |

The other games arrive with their phases and are reached from the start page, below the daily: the daily stays the first thing seen. No game is drawn on the start page before it can be played.

## 8. The games

**Everything in this section is planned** (the owner, 18 Dec 2026), one game at a time, in the order below. Each step closes a version: the first is 1.0, then 1.10, 1.20 and so on to 1.90, the app whole (PLANNING.md §11).

### The daily (1.0 to 1.30)

| Mode | Description |
|---|---|
| **Daily** | One number a day for each script, the same for everyone. Computed from the date on a frozen order, so without a server. It changes at local midnight. |
| **Archive** | A calendar to catch up on missed dailies or replay a date, from the app's first daily to today. |
| **Free play** | Unlimited games in a script, at a chosen level. |
| **Hard option** | The clues obtained must be reused in the following attempts. |

Included from the start: the levels, the hints, the number's card, the Notebook, statistics, streaks, milestones, backup.

### Slide (1.40)

The sliding game of merging tiles, with its own name and its own look (§13).

| Mode | Description |
|---|---|
| **Classic** | The original rules exactly: a four-by-four board, a new tile after every move (a 2 nine times in ten, otherwise a 4), equal tiles merge into their sum. |
| **Lenses** | The same game written in another script: exponents, binary, Roman numerals. In binary, doubling is seen to be the adding of a zero. |
| **Problems** | No chance: the tiles to come are known and the goal is a tile in a given number of moves, with a solution guaranteed by a search. Three a day, by difficulty. |
| **Game of the day** | The tiles come from the date: the same for everyone, so that two results can be compared without a server. |

**The summit** (the owner, 18 Dec 2026): the classic keeps 2048 as its summit, but not as its only win. Measured on four hundred games, a player who only keeps the tiles in a corner reaches 256 one game in two and 512 three in a hundred; 2048 asks for about a thousand moves played well. So every power reached for the first time (256, 512, 1024, 2048 and beyond) is a milestone, greeted with the victory line and kept in Progress. A game with 1024 as its goal would be the same game stopped halfway: it is a milestone, not a mode. The short sessions are the Problems and the Game of the day.

Two variants wait in the laboratory until a prototype has been played: **Signs** (positive and negative tiles: equal ones double, opposite ones cancel) and **Quotients** (the game backwards: a tile merges with one it divides and the quotient stays, equal tiles vanish, the goal is an empty board).

### The Lattice (1.50; the owner, 18 Dec 2026)

The owner asked for a game of the family of the nine-by-nine number grid, with levels. A plain one would break principle 3 (it plays the same with letters) and would be worse than the apps that do nothing else. The Lattice is that pleasure, slow and certain, made of numbers:

- Every grid belongs to a number. Its symbols are **that number's divisors**, and its side is how many they are: the grid of 12 is six by six (1, 2, 3, 4, 6, 12), the grid of 36 is nine by nine.
- Every row and every column holds each divisor once.
- The clues are signs between neighbouring cells, "this one divides that one", and a few numbers given.
- "Divides" is an order with branches: 4 and 6 both divide 12, and neither divides the other. The number's shape is the level's character: the grid of 8 (1, 2, 4, 8) is a simple chain and is the first lesson; the grid of 6 brings the first pair that cannot be compared; then 12, 30, 36.
- Levels in a ladder, generated and frozen, each with one solution reached by reasoning alone. The card at the end is the number's.

What it teaches: the divisors of a number, and how they stand to one another.

### The smaller games (1.60 to 1.80)

| Game | Description |
|---|---|
| **Rule** | A hidden rule on the board of the numbers from 1 to 100 (multiples of 3, squares, digits that add up to 10). Numbers are proposed and answered yes or no; then an exam: six numbers never seen, to be told in or out. It teaches how to test an idea: a "no" teaches more than a "yes". |
| **Bridge** | The twin's signature mode: the same number in the three scripts. Solving one helps the others, for whoever can convert. |
| **Count** | Six numbers, a target, the four operations. At the end, the shortest solution and the trick of mental arithmetic behind it. |
| **Line** | A line with its two ends only: touch where 640 stands between 0 and 1000, or 5/8 between 0 and 1. It trains estimation, in thirty seconds. |

With the Lattice the app has four large games and three small ones. That is the most it can hold (§15). Count and Line come last: they are the first the owner can leave out, if the road has grown long when they are reached.

## 9. What a game leaves

### Levels

| Script | Base | Intermediate (the daily) | Advanced |
|---|---|---|---|
| Factors | Four tiles, the primes up to 11 | Five tiles, the primes up to 23 | Six tiles, the primes up to 47 |
| Digits | Three digits, the multiples | Four digits, the family of the day | Four digits, the hard families |
| Numerals | Four letters | Five to seven letters | Eight letters and more |

The daily is the same for everyone, so it is always at its own level.

### Hints

Each costs one attempt, and a game played with hints counts for the streak but is marked in the statistics:

- **Greater or smaller**: says whether the hidden number is above or below the last attempt.
- **A tile**: reveals one tile in its place.
- **The family's rule** (Digits) costs nothing: how a multiple of 11 or a square is recognised is always one touch away.

### The number's card

Every game ends on a number, and every number has a card: its factors, its divisors, what it is (prime, square, triangular, perfect, a Fibonacci number, a palindrome), its three scripts and its binary form. For the numbers that have a story (1729, 6174, 142857) a short note, written by hand in the three languages.

### Notebook

- Gathers the numbers met, with their cards and the date.
- Marks which were found, missed or found with hints.
- Can be browsed and searched like a small personal book of numbers.

## 10. The numbers

- **Nothing to download and no list from others.** Every pool of solutions is computed from its rule (the products of five primes up to 23, the four-digit squares, the numerals of five letters); the facts on a card are computed too.
- **The daily orders are frozen.** The order of each pool is fixed once and never changed: an update may add at the end, never move a number already given to a date.
- **The notes are written by hand**, each with its source, in the three languages, and reviewed by the owner before they ship. A number without a note has its computed card, and nothing invented.
- **The grids and the problems are generated and frozen** by a reproducible script in the repository, each checked to have one solution.

## 11. Progression

- **Statistics** per script and game: games, the share won, the distribution of attempts, the use of hints.
- **Daily streak**, per script. Only the numbers found on their own day count: the dailies caught up from the Archive enter the statistics and the calendar but do not mend a broken streak.
- **Milestones**: "7 dailies in a row", "the three scripts found on the same day", "100 numbers in the Notebook", "the first 512 tile".
- **Nothing to unlock**: milestones are a recognition, not a key.
- **Backup**: export and import of statistics, milestones and the Notebook to a file, since there are no accounts.
- **Sharing** a result without revealing the number, in a graphic format of the app's own.

## 12. A premium experience

- **More care in the graphics and more animation** than in the sister apps, as befits a game, and the same hand as the twin: who plays both must feel at home in both.
- **Animations** for every key moment: a tile entered, the product that changes, the feedback revealed, a number refused, a win, a milestone reached, two tiles that merge.
- Discreet **vibration** and **sounds**, each with its own switch.
- **A guided first game**: the rules are understood by playing, without an instructions screen.
- **Accessibility**: shapes besides colours, TalkBack support, resizable text, an option to reduce the animations.
- Light and dark theme; the feedback's colours are fixed and the app's own.

## 13. Identity and legal aspects

Note: these are informed assessments, not legal advice.

- **Game rules**: mechanics are not protected by copyright; names, code, texts and specific graphics are, and a court has protected the look of a game copied closely (Tetris v. Xio, 2012).
- **The sliding game.** Its best-known form was published in 2014 by Gabriele Cirulli under the MIT licence, as a clone of 1024, itself a clone of Threes. **"2048" is listed as a registered word mark in the United States** for game software (registration 5075271, first Ketchapp, now Ubisoft Mobile Games; read on Justia, to be confirmed on the official register; nothing was found for the European Union). No mark was found for "1024", whose rights are otherwise in the same position. Consequences: the game has its own name here (Slide) and neither number is ever a name; the code is written anew in Kotlin; the look is the app's own, with nothing of the original's palette or of Threes' characters. A tile that reads 2048 is a number.
- **The daily.** Two web games are near: *Primle* (a product of five distinct primes, with feedback on the factors shared) and *Primel* (a five-digit prime, with feedback on the digits). Factors differs in the keyboard of primes, the places and the repeated factors; Digits in the families. Neither name is used. No game like Numerals was found.
- **The Lattice.** "Sudoku" is a registered mark of Nikoli in Japan, and Nikoli has warned apps that use the name; "KenKen" is a mark of Nextoy. Neither name is used, here or in the store. Puzzles with signs of divisibility between cells exist (*Divisidoku*, 2019); a grid whose symbols are the divisors of a number was not found, in one search.
- **Count** is the arithmetic of the numbers round of a French television game, whose title is a registered mark: the arithmetic only, with the app's own name. **Rule** belongs to a family of games of induction played with cards and pieces (Eleusis, Zendo): their names are not used.
- **What was searched and what was not**: every claim above comes from a web search of 18 December 2026, not from the registers. "Nothing was found" is not "there is nothing". On 19 December 2026 the owner looked by hand and confirmed them (The owner's answers, 7).
- **Consequences for this project**: the names above never present or describe the app (not in the interface, not in the README, not in the release notes, not in the code); this note is the only place where they appear.
- **The code's licence**: GPL-3.0-or-later. The app's name and logo are not covered by the licence.
- **Dependencies**: no proprietary library (no advertising, analytics or Google Play services).

## 14. Technology and distribution

- **Stack**: Kotlin, Jetpack Compose, stable Material 3, the family's build (ADR 0001).
- **The game engines** in pure Kotlin, apart from the interface and covered by tests.
- **No data to ship** beyond the frozen orders, the notes, the grids and the problems.
- **CI on GitHub**: build and signing with the app's own key through secrets.
- **Distribution**: releases on GitHub (compatible with Obtainium). The Play Store and F-Droid are options, not scheduled.
- **Development** assisted by Claude Code, starting from this document and from PLANNING.md.

## 15. Out of scope

- Multiplayer, online leaderboards, accounts, cloud sync.
- Advertising, in-app purchases, themes or unlockable content.
- Timed arithmetic drills, school exercises, marks.
- Puzzles in which the numbers are only symbols (principle 3).
- More games than §8 lists: a new one takes the place of one that is there.
- Anything beyond the road: what §8 lists is planned, to 1.90, and what is not listed is not.

## 16. Open questions

1. **The name's availability.** The stores and the trademark registers must be checked by hand before the first release, and the marks of §13 confirmed on the registers. Answered on 19 December 2026 (The owner's answers, 7): the name stays.
2. **The mark and the app's colour**, both placeholders. Answered on 19 December 2026 (The owner's answers, 8): the product, on the viola.
3. **The notes on the cards**: how many, and which numbers.

## The owner's answers (18 and 19 Dec 2026)

1. **The proposal**: approved whole ("Approvo tutto quello che hai scritto"): the three scripts as the daily, the number's card and the Notebook, Slide with its own name, Rule, Count, Line, Bridge, and the order of the versions.
2. **Two questions asked with the approval**: whether 1024 would suit the app better than 2048, with its rights and its difficulty, the choice left to Claude; and whether a game of the nine-by-nine grid's family, with levels, is a good choice or noise, with an original variant if it is. The answers: 2048 as Slide's summit with every power a milestone, and the Lattice.
3. **Both answers confirmed** ("Ti do la conferma per i due punti aperti"), and **everything in version 1.0**, the version rising phase by phase on the way ("Aumentiamo la versione di fase in fase fino ad arrivare ad 1.0 (0.10, 0.20, ecc.)"). This changes answer 1's order of the versions, which gave the daily alone to 1.0.
4. **The versions, changed the same day** ("partirei con 1.0 al posto di 0.10 e poi lasciamo gli incrementi 1.10, 1.20, ecc."): the first phase closes 1.0 and the last 1.90, so that the release workflow stays as it is and as the twin's. A tag is pushed only when the owner asks; the database is a contract from 1.0, the frozen orders are pinned at 1.90 (PLANNING.md §15, Open 13).
5. **The proposals still open, taken** ("Ok a tutto con le tue proposte"): the games' names (§5), Spanish, the attempts of each script, the daily numerals' lengths and the week of Digits (§6); and the rule that every phase is planned in a session of its own before it is built (PLANNING.md, How it is made).
6. **Factors' daily below 100 000** ("Confermo il tetto"), proposed when the real numbers showed that without a limit the daily could hide 3 637 933.
7. **The name and the marks, 19 Dec 2026** (§16, question 1): no app of this name in the Android store, no game of this name, only names like it, and no registered mark with it ("in store android non esiste e neanche in generale come nome di un gioco (ho trovato simili ma non uguali in quest'ultimo caso). Non ho trovato marchi registrati con questo nome"); the marks of §13 confirmed as written ("Sui marchi confermo le tue verifiche"). The name stays *That's The Number* (PLANNING.md §15, Open 4).
8. **The mark and the app's colour, 19 Dec 2026** (§16, question 2): chosen on a board of four marks and four grounds ("B su viola va benissimo"): the product, two tiles, 2 and 3, with the 6 they make set down on them in amber, on a violet ground, the viola (PLANNING.md §7.10 and §15).

## References

- The "2048" word mark (Justia): https://trademarks.justia.com/865/87/2048-86587551.html
- The sliding game's history and licence: https://en.wikipedia.org/wiki/2048_(video_game)
- Why a game's rules are not protected expression (American Bar Association): https://www.americanbar.org/groups/intellectual_property_law/resources/landslide/archive/why-videogame-rules-are-not-expression-protected-copyright-law/
- Tetris Holding v. Xio Interactive: https://en.wikipedia.org/wiki/Tetris_Holding,_LLC_v._Xio_Interactive,_Inc.
- Primle: https://percysnoodle.github.io/primle/about.html
- Primel: https://progameguides.com/wordle/what-is-primel-a-wordle-number-game
- Nikoli and the name of its puzzle: https://automaton-media.com/en/news/20230830-21220/
- The "KenKen" mark (Justia): https://trademarks.justia.com/771/95/kenken-77195266.html
- Divisidoku: https://quadratablog.blogspot.com/2019/09/divisidoku.html
- The French television game: https://en.wikipedia.org/wiki/Des_chiffres_et_des_lettres
