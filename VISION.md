# That's The Number — Vision

> Status: approved by the owner on 18 December 2026 («Approvo tutto quello che hai scritto»), from the proposal of the same day; the summit of Slide and the Lattice, Claude's answers to the two questions the owner asked next, confirmed by the owner the same day. **Rewritten on 19 December 2026 for the new daily, and approved by the owner the same day** («Approvo la vision e ok a tutte le proposte»): the owner tried the first daily, found it too hard and not engaging, chose on a prototype two games in its place, Target and Riddle, and let the three scripts leave the game (PLANNING.md §15, «The daily changes: Target and Riddle», «Open 24 to 31 closed», «The new daily planned», «The vision approved, Open 35 to 40 closed»). On 22 December 2026 the owner took Rule and Line off the road (§8; The owner's answers, 16). Written in English, as the family writes its documents. The owner's answers are at the end.

## 1. In one sentence

**That's The Number** is an Android game in which, every day, you build one number and find another: in **Target** a number is to be reached from a few others with the four operations, in **Riddle** a hidden number is to be found with a clue and a direction at every attempt, until the moment you can say "there, that's the one". It is the twin of That's The Word: the same daily habit, with numbers in the place of words, and around the daily a small set of number games. Premium quality, open source, entirely offline.

## 2. Name and voice

**That's The Number** is what you say when the number you were circling finally stands in front of you: the target reached, the riddle's number found. It is the line with which the app greets every win.

- The name stays in English in every language of the interface.
- The victory line is rendered in the other languages in the same spirit (*Ecco il numero.*, *Ese es el número.*).
- The repository's name: `thats-the-number`.

Subtitle: **A number to build, a number to find.** (*Un numero da costruire, uno da trovare.* / *Un número que construir, otro que encontrar.*; the owner, 19 Dec 2026)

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

## 5. The two games of the day, and the interface's languages

What made the first daily hard was that a number was treated as a row of symbols: its digits marked one by one, its arithmetic left to the player, its goal a constraint. The two games of the day treat a number as a number: it is built by arithmetic the player chooses, or found by being greater or smaller and by what is true of it.

| Game | What is asked | Example |
|---|---|---|
| **Target** | Reach a number from a few others with + − × ÷ | 24 from 3, 4, 6, 1: 6 × 4 = 24 |
| **Riddle** | Find a hidden number: every attempt missed says higher or lower and brings a new clue | "It is less than 40. It has two digits." … 33 |

- **Interface**: English, Italian, Spanish (the owner, 18 Dec 2026). It follows the device's language and can be changed from the settings.
- Numbers are written with each language's own separators.

The working names in this document are the English ones. The games' names in the three languages (the owner, 18 and 19 Dec 2026):

| English | Italian | Spanish |
|---|---|---|
| Today's numbers | I numeri di oggi | Los números de hoy |
| Target | Bersaglio | Diana |
| Riddle | Indovinello | Adivinanza |
| Slide | Scorri | Desliza |
| Lattice | Reticolo | Retículo |

## 6. Basic rules of the daily

Common to the two games:

- Each has a puzzle a day at each of three levels, the same for everyone, made from the date, so without a server; it changes at local midnight. The player plays at the level they choose, and the day's other levels are one touch away.
- The goal is always said in one sentence, and is always exact: a number to reach, a number to find.
- Nothing is said by colour alone.

### Target

- A target and a few numbers. Two numbers and an operation make a new number, which takes their place; each number is used once, and not all are needed. The game is won the moment a number equals the target.
- A result is always a whole number above zero: a subtraction and a division take the larger number first, and a division that is not exact, or a subtraction that makes zero, is said and costs nothing.
- Steps can be undone, and the game started again, at any time. **A help** shows the next step of a shortest way from where the player stands; a game won with help counts for the streak and is marked.
- Giving up shows a shortest way. Every puzzle is checked to need its level's steps and no fewer.

### Riddle

- A hidden number in a range, a count of attempts, and one or two clues at the start ("It is even.", "It ends in 5.", "Its digits add up to 9.").
- Every attempt missed says whether the number is higher or lower, and brings the next clue. An attempt the directions already rule out, or one already made, is said and costs nothing.
- All the clues together leave one number only, so a game is never lost by chance: the last attempt can always be right.
- At the first two levels a number is touched on a board of the range, which folds away what the directions rule out; at the third it is typed.

## 7. The app's structure

| Screen | Content |
|---|---|
| **Start** | Today's two games in evidence, the calendar of the dailies, free play, access to the other games. |
| **Game** | Target's numbers and operations, or Riddle's clues and board; the help; the end-of-game card. |
| **Notebook** | The numbers met, each with its card, with search. |
| **Progress** | Statistics, streaks and milestones. |
| **Settings** | The level of each game, sounds, vibration, animations, backup, licences. |
| **Home screen** | One card, «Today's numbers», the twin's made for the two games: which of today's games are done and which are still to play, and the streaks (from 0.30). |

Slide and the Lattice are reached from the start page, below the daily: the daily stays the first thing seen. No game is drawn on the start page before it can be played.

## 8. The games

**The road** (the owner, 18 Dec 2026; redrawn on 19 and 22 Dec 2026) goes one game at a time, in the order below. Each step closes a version: the first is 0.10, then 0.20, 0.30 and so on to 0.60, the app whole; 1.0 is the first release published, after whichever phase the owner chooses (PLANNING.md §11; the owner's answers, 13). Every game is played by the owner on a prototype before its phase is planned (the owner, 19 Dec 2026). What is not on the road stands apart, at this section's end.

### The daily (0.10 to 0.30)

| Mode | Description |
|---|---|
| **Daily** | Target and Riddle, a puzzle each at each level, the same for everyone. Made from the date, so without a server. It changes at local midnight. |
| **Archive** | A calendar to catch up on missed dailies or replay a date, from the app's first daily to today. |
| **Free play** | Unlimited games of either, at the chosen level. |

Included from the start: the levels, Target's help, the number's card, the Notebook, statistics, streaks, milestones, backup.

### Slide (0.40)

The sliding game of merging tiles, with its own name and its own look (§13).

| Mode | Description |
|---|---|
| **Classic** | The original rules exactly: a four-by-four board, a new tile after every move (a 2 nine times in ten, otherwise a 4), equal tiles merge into their sum. |
| **Problems** | No chance: the tiles to come are known, and where each will enter is shown; the goal is a tile whose fewest moves a search has found, with one move more allowed. Three a day, by difficulty. |
| **Game of the day** | The tiles come from the date: the same for everyone, so that two results can be compared without a server. The goal is the 256, in as few moves as one can. |
| **Quotients** | The game backwards: nothing enters, two equal tiles vanish, a tile that divides the one it meets makes their quotient, and the goal is an empty board in as few moves as one can. |

**The summit** (the owner, 18 Dec 2026): the classic keeps 2048 as its summit, but not as its only win. Measured on four hundred games, a player who only keeps the tiles in a corner reaches 256 one game in two and 512 three in a hundred; 2048 asks for about a thousand moves played well. So every power reached for the first time (256, 512, 1024, 2048 and beyond) is a milestone, greeted with the victory line and kept in Progress. A game with 1024 as its goal would be the same game stopped halfway: it is a milestone, not a mode. The short sessions are the Problems and the Game of the day.

The Lenses, the same game written in another script, left with the three scripts (the owner, 19 Dec 2026). Two variants were tried on a prototype (21 Dec 2026): **Quotients** became a mode; **Signs** (positive and negative tiles: equal ones double, opposite ones cancel) left, the classic with an obstacle where Quotients is a game of its own.

### The Lattice (0.50; the owner, 18 Dec 2026)

The owner asked for a game of the family of the nine-by-nine number grid, with levels. A plain one would break principle 3 (it plays the same with letters) and would be worse than the apps that do nothing else. The Lattice is that pleasure, slow and certain, made of numbers:

- Every grid belongs to a number. Its symbols are **that number's divisors**, and its side is how many they are: the grid of 12 is six by six (1, 2, 3, 4, 6, 12), the grid of 36 is nine by nine.
- Every row and every column holds each divisor once.
- The clues are signs between neighbouring cells, "this one divides that one", and a few numbers given. Every sign is drawn, so two neighbours with none between them say something too: neither divides the other (the owner, on the prototype, 22 Dec 2026).
- "Divides" is an order with branches: 4 and 6 both divide 12, and neither divides the other. The number's shape is the level's character: the grid of 8 (1, 2, 4, 8) is a simple chain and is the first lesson; the grid of 6 brings the first pair that cannot be compared; then 12, 30, 36.
- Levels in a ladder, generated and frozen, each with one solution reached by reasoning alone. The card at the end is the number's.

What it teaches: the divisors of a number, and how they stand to one another.

### Everything, as one app (0.60)

The last step of the road brings no game and no way to play: the app looked at whole, now that four games stand in it. How each game is found from the start page and met for the first time; the Lattice's levels, set by the hand that played them; what is made by a rule or a script checked, ready to be fixed for good at 1.0.

**The four games are the app**, since each asks for a gesture of its own: Target builds, the Riddle deduces, Slide plans ahead, the Lattice reasons with certainty.

### Ideas still to weigh, not on the road

Two games left the road before they were begun (the owner, 22 Dec 2026; the owner's answers, 16). They are written here as ideas: no phase, no version, no prototype to make, no date. Neither is planned or built until the owner asks.

| Idea | What it is | Why it is not on the road |
|---|---|---|
| **Rule** (Regola, Regla) | A hidden rule on the board of the numbers from 1 to 100 (multiples of 3, squares, digits that add up to 10). Numbers are proposed and answered yes or no; then an exam: six numbers never seen, to be told in or out. It teaches how to test an idea: a "no" teaches more than a "yes". | Sound as a mechanism, and too near the Riddle: a board of numbers, multiples, squares, the sum of the digits, guesses to rule out. It may read as the Riddle in a less immediate form. |
| **Line** (Retta, Recta) | A line with its two ends only: touch where 640 stands between 0 and 1000, or 5/8 between 0 and 1. It trains estimation, in thirty seconds. | Little depth: it stays a tiny pastime beside rich games, or it needs scores and streaks that bring it near the school exercise §15 leaves out. |

If one is ever taken up, the first to try is Rule, after 1.0 and from a prototype.

Two others had left with the first daily: Bridge, the same number in its three scripts, went with them, and Count is Target, made the daily (the owner, 19 Dec 2026).

## 9. What a game leaves

### Levels

| Game | Base | Intermediate | Advanced |
|---|---|---|---|
| Target | Four numbers from 1 to 9, + − ×, a target from 11 to 60 in two steps | Five numbers, one of them 10, 15, 20 or 25, the four operations, a target from 40 to 200 in three steps | Six numbers, two of them 25, 50, 75 or 100, a target from 101 to 999 in three or four steps |
| Riddle | A number from 1 to 100, five attempts, two clues to begin, the simplest clues, and what it is not a multiple of and whether it is a prime | From 1 to 200, five attempts, one clue to begin, primes, squares and more multiples among the clues | From 100 to 999, five attempts, typed, divisors, cubes and triangular numbers among the clues |

The level is the player's, one for each game, the intermediate until changed; the daily has a puzzle at every level, so the player who changes level still plays the day's.

### The help

Target's help shows the next step of a shortest way from where the player stands, or says that the target cannot be reached from there. A game won with help counts for the streak, and is marked in the statistics and the Notebook. The Riddle has no help: its clues are its help, and they come by themselves.

### The number's card

Every game ends on a number, and every number has a card: its factors, its divisors, what it is (prime, square, triangular, perfect, a Fibonacci number, a palindrome), its Roman numeral and its binary form. For the numbers that have a story (1729, 6174, 142857) a short note, written by hand in the three languages.

### Notebook

- Gathers the numbers met, with their cards and the date.
- Marks which were found, missed or found with help.
- Can be browsed and searched like a small personal book of numbers.

## 10. The numbers

- **Nothing to download and no list from others.** Every puzzle is made from its rule by a seeded generator: a day's from its date, a free game's from its count; the facts on a card are computed too.
- **The daily's puzzles are fixed by the date.** Until 1.0, the first release published, they may still change with the rules; from then on the generator is never changed, and a puzzle already given to a date is never moved. A game already played keeps its puzzle, which is stored with it.
- **The notes are written by hand**, each with its source, in the three languages, and reviewed by the owner before they ship. A number without a note has its computed card, and nothing invented.
- **The grids and the problems are generated and frozen** by a reproducible script in the repository, each checked to have one solution.

## 11. Progression

- **Statistics** per game and level: games, the share won, the distribution of attempts and steps, the use of help.
- **Daily streak**, per game: a day counts when its daily was won at any level. Only the numbers found on their own day count: the dailies caught up from the Archive enter the statistics and the calendar but do not mend a broken streak.
- **Milestones**: "7 dailies in a row", "both games won on the same day", "90 numbers in the Notebook" (100 would leave the base level out, PLANNING.md Open 55), "the first 512 tile".
- **Nothing to unlock**: milestones are a recognition, not a key.
- **Backup**: export and import of statistics, milestones and the Notebook to a file, since there are no accounts.
- **Sharing** a result without revealing the number, in a graphic format of the app's own.

## 12. A premium experience

- **More care in the graphics and more animation** than in the sister apps, as befits a game, and the same hand as the twin: who plays both must feel at home in both.
- **Animations** for every key moment: two numbers joined into a third, a clue revealed, a direction given, a number refused, a win, a milestone reached, two tiles that merge.
- Discreet **vibration** and **sounds**, each with its own switch.
- **A guided first game**: the rules are understood by playing, without an instructions screen.
- **Accessibility**: shapes besides colours, TalkBack support, resizable text, an option to reduce the animations.
- Light and dark theme; the feedback's colours are fixed and the app's own.

## 13. Identity and legal aspects

Note: these are informed assessments, not legal advice.

- **Game rules**: mechanics are not protected by copyright; names, code, texts and specific graphics are, and a court has protected the look of a game copied closely (Tetris v. Xio, 2012).
- **The sliding game.** Its best-known form was published in 2014 by Gabriele Cirulli under the MIT licence, as a clone of 1024, itself a clone of Threes. **"2048" is listed as a registered word mark in the United States** for game software (registration 5075271, first Ketchapp, now Ubisoft Mobile Games; read on Justia, to be confirmed on the official register; nothing was found for the European Union). No mark was found for "1024", whose rights are otherwise in the same position. Consequences: the game has its own name here (Slide) and neither number is ever a name; the code is written anew in Kotlin; the look is the app's own, with nothing of the original's palette or of Threes' characters. A tile that reads 2048 is a number.
- **The daily.** Target is the arithmetic of the numbers round of a French television game, whose title is a registered mark: the arithmetic only, with the app's own name and look; making a number from a few others with the four operations is a pastime far older than the programme. The Riddle's "higher or lower" is as old as guessing games; its clues and their order are the app's own. The first daily (19 Dec 2026, left) was near two web games, *Primle* and *Primel*: neither name was used, and nothing of them remains.
- **The Lattice.** "Sudoku" is a registered mark of Nikoli in Japan, and Nikoli has warned apps that use the name; "KenKen" is a mark of Nextoy. Neither name is used, here or in the store. Puzzles with signs of divisibility between cells exist (*Divisidoku*, 2019); a grid whose symbols are the divisors of a number was not found, in one search.
- **Rule**, an idea and not on the road (§8), belongs to a family of games of induction played with cards and pieces (Eleusis, Zendo): their names are not used.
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
- A fifth game: the app is its four (§8). Another enters only if the owner decides it, after playing it on a prototype.
- Anything beyond the road, which ends at 0.60: §8's ideas are not planned.

## 16. Open questions

1. **The name's availability.** The stores and the trademark registers must be checked by hand before the first release, and the marks of §13 confirmed on the registers. Answered on 19 December 2026 (The owner's answers, 7): the name stays.
2. **The mark and the app's colour**, both placeholders. Answered on 19 December 2026 (The owner's answers, 8): the product, on the viola; the colour changed on 20 December 2026 to the pavone, a peacock blue (The owner's answers, 11).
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

9. **The new daily, 19 Dec 2026**: the first daily tried and found too hard and not engaging ("troppo difficile e non appassiona"); two games chosen on a prototype, Target and Riddle ("Tutti e due i giochi mi fanno venire voglia di giocare"), Target's levels right and the Riddle's made harder ("Quelli di Indovinello un po semplici"), the three scripts left out ("possono restare fuori dal gioco"); then every proposal of the change taken ("Ok a tutte le tue proposte"): the daily's shape, the rules, Bridge and Count off the road, no Hard, the names and the subtitle (PLANNING.md §15, Open 24 to 31).
10. **The later games kept, 19 Dec 2026** ("li vorrei tenere"): Slide, the Lattice, Rule and Line; each played on a prototype before its phase is planned, Slide without its Lenses, Rule kept only if its prototype plays as a game of its own ("Ok alle tre proposte"; PLANNING.md §15, Open 32 to 34).
11. **The app's colour, 20 Dec 2026**: the viola, seen on the phone beside the twin's berry, too near ("è troppo simile a That's the word e vicino non stanno bene"); chosen on a board in its place, on the icon and inside the app, a peacock blue, the pavone ("facciamo petrolio ovunque, icona e in app"; PLANNING.md §7.10, §7.13 and §15). The launcher's label stays the whole name.
12. **The home-screen card, 20 Dec 2026**: one card in Phase 3, as the twin's, which on the home screen are "omogenei e coerenti tra loro" and say which of today's games are done and which are still to play ("Magari basta un solo widget per questa app"; PLANNING.md §8 and §15).
13. **The versions, 20 Dec 2026**: nothing is published until the owner decides to ("La release 1.0 non la pubblico. Vorrei fare prima le altre fasi"), so every phase is a 0.x version, 0.10 to 0.80, and 1.0 is the first release published on GitHub, after whichever phase it comes ("preferisco fare versioni 0.x per ogni fase e lasciare la 1.0 solo nel momento che decido di pubblicare una release"). This changes answers 3 and 4's numbers, not their rhythm (PLANNING.md §11 and §15).
14. **Slide on its prototype, 21 Dec 2026**: played ("Ho fatto la partita classica… 330 mosse, tessera più alta 256"), and its open questions closed on two versions of it: the Problems' new tile entering on the side opposite the push, where it enters always shown ("aiuta"), one move allowed over the fewest and the levels moved up ("ora vanno bene"); the game of the day «Make the 256»; no undo in the classic ("No"); Quotients kept and Signs left ("Ok per Quozienti, è un gioco diverso"; PLANNING.md §4.10 and §15, Open 9).
15. **The Lattice on its prototype, 22 Dec 2026**: played, and every proposal taken ("Ho provato e accetto le tue proposte. Poi giocandoci di più al massimo calibriamo meglio"): every sign drawn, no boxes, three levels by the hardest step of reasoning, notes by hand or by the app, the keys in the number's shape, a clash seen at once and a help that says why. The levels were left to be calibrated by playing, and then found all right (PLANNING.md §4.11 and §15, Open 10, 87 to 90 and 109).
16. **Rule and Line off the road, 22 Dec 2026**: kept as ideas, neither planned nor built ("direi di tenerle come idee ancora da valutare ma non voglio che entrino in sviluppo o che siano pianificate"). The four games are enough and ask for different gestures; thirteen new games come every day (six of the daily, seven of Slide), beside free play and the Lattice's 780 grids; Rule is too near the Riddle, Line has little depth; each would cost almost what a large game costs (a page, its games kept, statistics, the copy, sharing, three languages, TalkBack); and principle 1, "Few things, done very well": the risk now is to scatter, not to lack games. The road ends at 0.60 with the app looked at whole. With it, three proposals taken ("Procedi con le proposte"): what is generated is fixed for good at 1.0, the first release published, not before; the app is its four games, and a fifth enters only if the owner decides it, after a prototype; the Lattice's levels are judged and set in the last phase. This changes answer 10, and answer 13's 0.80 (PLANNING.md §11 and §15).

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
