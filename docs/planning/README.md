# PLANNING's archive

The closed periods of That's The Number's plan, one per file, **frozen**: they are not edited. The living
plan (the architecture, the phases still open, what is open, the log of the current period) is
[`PLANNING.md`](../../PLANNING.md), which also says how to archive. A decision that changes one of
these is written there, naming the one it changes.

This index is written by `tools/planning_index.py`: it is not edited by hand. Every section
(`##`) and subsection (`###`) heading of the archive with its line, and every dated entry of a log
kept as a list, to look up a reference by name or by date and read from the right place. The log
of the current period is not here: it is in `PLANNING.md`, short, and searched there.


## [01-2026-12-18-to-19.md](01-2026-12-18-to-19.md): PLANNING's log, 18 to 19 December 2026: the three scripts, Phases 0 to 2

- L5: 4. The game engines, as they stood (the three scripts)
  - L9: 4.1 A script
  - L29: 4.2 The feedback
  - L35: 4.3 A game
  - L44: 4.4 The Hard option (Phase 2)
  - L54: 4.5 Hints (Phase 3)
  - L58: 4.6 The daily
  - L77: 4.7 The number's facts
  - L81: 4.8 Streaks, statistics and milestones
  - L91: 4.9 First measures (18 Dec 2026, `tools/measure/daily_attempts.py`)
  - L148: 4.10 Slide (Phase 5)
  - L157: 4.11 The Lattice (Phase 6; the owner, §15, 18 Dec 2026, Open 2)
  - L176: 4.12 Edge cases (all need unit tests)
  - L191: 4.13 The levels (Phase 2; VISION §9, made exact by Open 17 and 18, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»)
  - L207: 4.14 Free play (Phase 2; Open 20, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»)
  - L215: 4.15 The archive, the calendar and practice (Phase 2)
- L225: 5. Data model, as it stood
  - L227: `:core:model` (pure)
  - L231: Room (`ThatsTheNumberDatabase`, file `thatsthenumber.db`, the name the backup's allowlist already carries; version 1 with Phase 1)
  - L248: DataStore (Preferences), file `settings` (already in the allowlist)
  - L252: Backup
- L256: 6. The numbers, as they stood
  - L258: 6.1 The daily's pools
  - L276: 6.2 The families of Digits
  - L280: 6.3 The orders
  - L284: 6.4 The notes
  - L288: 6.5 The grids and the problems
  - L292: 6.6 The levels' pools and free orders (Phase 2, Open 17)
- L310: 7. The look and feel of the game, as it stood
  - L312: 7.1 The family's language, and where a game departs
  - L316: 7.2 The feedback: colour and shape together (the owner's choice, §15, 18 Dec 2026)
  - L340: 7.3 The game page (Phase 1)
  - L353: 7.4 The end card, in its first form (Phase 1)
  - L357: 7.5 Motion
  - L371: 7.6 Haptics and sound
  - L375: 7.7 Accessibility
  - L383: 7.8 The words
  - L421: 7.9 The provisional start page (Phase 1; taken away by Phase 2's step 5, §7.12)
  - L425: 7.10 The mark and the app's colour (the owner's choice, §15, 19 Dec 2026)
  - L435: 7.11 Later phases
  - L440: 7.12 The start page (Phase 2)
  - L457: 7.13 The calendar (Phase 2; A, three marks a day, the owner's choice on step 3's board, §15, 19 Dec 2026)
  - L465: 7.14 The game page's new modes (Phase 2)
  - L479: 7.15 Phase 2's words
  - L514: 7.16 The accent: the viola inside the app (Open 16, taken by the owner, §15, 19 Dec 2026, «Phase 2's open questions answered»; tones measured 19 Dec 2026, `tools/measure/accent.py`; seen and kept by the owner on step 3's board, §15, 19 Dec 2026)
- L525: 11. Delivery phases: the phases this period closed
  - L549: Phase 0 — Foundations (0.1.0)
  - L554: Phase 1 — A daily played (1.0.0)
  - L570: Phase 2 — Start, the archive and free play (1.10.0)
- L588: 15. Decisions log
  - L590: Open: the questions this period closed
  - L611: Log since 18 Dec 2026
  - L613: 18 Dec 2026 — The proposal, the owner's approval and this plan (owner: "Approvo tutto quello che hai scritto. Ho solo queste due domande da farti prima che tu scriva il piano")
  - L624: 18 Dec 2026 — Everything in 1.0 (owner: "Ti do la conferma per i due punti aperti. Vorrei però che il piano preveda tutto nella versione 1.0. Aumentiamo la versione di fase in fase fino ad arrivare ad 1.0 (0.10, 0.20, ecc.). Sei d'accordo?")
  - L634: 18 Dec 2026 — The versions from 1.0 (owner: "Le tue proposte mi vanno bene ma ho cambiato idea sulle versioni. Dalla tabella che mi hai dato partirei con 1.0 al posto di 0.10 e poi lasciamo gli incrementi 1.10, 1.20, ecc. Così release.yml rimane così com'è senza nessuna modifica e rimane uguale all'app gemella.")
  - L643: 18 Dec 2026 — Phase 1 in detail, and a phase planned before it is built (owner, asked whether the plan was enough for a phase to start in a new session, and told it was not: "Ok a tutto con le tue proposte.")
  - L654: 18 Dec 2026 — The cap confirmed (owner: "Confermo il tetto")
  - L659: 18 Dec 2026 — Phase 1, step 1: the engine (owner: "Costruisci il passo 1 della Fase 1. Implementazioni da app premium da playstore.")
  - L674: 18 Dec 2026 — Phase 1, step 2: the board (owner: "Procedi con il passo successivo."; and, the board seen: "Accetto le tue raccomandazioni")
  - L685: 18 Dec 2026 — Phase 1, step 3: the data (owner: "Ho mergiato le due PR, procedi con il passo 3")
  - L700: 18 Dec 2026 — Phase 1, step 4: the page (owner: "Ho mergiato la PR, procedi con il passo 4")
  - L719: 18 Dec 2026 — Phase 1, step 5: the hand, and version 1.0.0 (owner: "Chiudi la fase su questo ramo con il punto 5 e poi pusha e apri la PR")
  - L738: 19 Dec 2026 — Phase 1 closed in the code: the hand's seven tests, and a tile that did not slide (owner: "A parte i test a carico mio sul telefono, sistema tutti gli altri punti per chiudere la fase 1.")
  - L749: 19 Dec 2026 — Open 4 closed: the name and the marks, looked at by the owner (owner: "Riguardo il nome dell'app ho verificato che in store android non esiste e neanche in generale come nome di un gioco (ho trovato simili ma non uguali in quest'ultimo caso). Non ho trovato marchi registrati con questo nome. Sui marchi confermo le tue verifiche.")
  - L755: 19 Dec 2026 — The mark and the app's colour: the product, on the viola (owner: "B su viola va benissimo.")
  - L771: 19 Dec 2026 — The README and the repository's card, as the twin's (owner: "imposta la descrizione e i topics del repo"; "nello stesso stile di That's the word aggiorna il readme.md allo stato attuale dell'app")
  - L783: 19 Dec 2026 — Phase 2 planned (owner: "Pianifica la Fase 2")
  - L794: 19 Dec 2026 — Phase 2's open questions answered (owner: "Accetto le tue proposte")
  - L802: 19 Dec 2026 — Phase 2, step 1: the domain (owner: "Costruisci il passo 1 della Fase 2")
  - L815: 19 Dec 2026 — Phase 2, step 2: the data (owner: "Procedi con il passo 2")
  - L827: 19 Dec 2026 — Phase 2, step 3: the board drawn (owner: "Costruisci il passo 3 della Fase 2")
  - L835: 19 Dec 2026 — Phase 2, step 3: the board (owner, the board seen: "A, si, si")
  - L843: 19 Dec 2026 — Phase 2, step 4: the game page (owner: "Procedi con il passo 4")
  - L852: 19 Dec 2026 — Open 23 closed (owner: "Tengo la regola")
  - L859: 19 Dec 2026 — Phase 2, step 5: the start page, and version 1.10.0 (owner: "Procedi con il passo 5")
  - L873: 19 Dec 2026 — The daily changes: Target and Riddle (owner: "So provando il gioco ma vedo che è troppo difficile e non appassiona. Indovinare un numero non è entusiasmante. Inoltre sono numeri difficili e complessi da calcolare. Non sempre c'è un obiettivo, e quando c'è è complesso: es. Un multiplo di 13 in 4 numeri. Penso dobbiamo rivedere le regole del gioco. Gli obiettivi devono essere precisi ei livelli più semplici, altrimenti ci si annoia subito ed è anche un po' frustrante."; then, the prototype tried: "Ho provato un po' le tue proposte e sono ottime. 1. Tutti e due i giochi mi fanno venire voglia di giocare. 2. I livelli di Bersagli mi sembrano giusti. Quelli di Indovinello un po semplici. 3. Delle tre scrittura non mi manca niente, possono restare fuori dal gioco.")
  - L884: 19 Dec 2026 — Open 24 to 31 closed, and the later games kept (owner: "Ok a tutte le tue proposte. In planning attuale sono previsti anche giochi tipo 1024, sudoku o altro? Se si quelli li vorrei tenere ma dammi la tua opinione.")

## [02-2026-12-19-to-20.md](02-2026-12-19-to-20.md): PLANNING's log, 19 to 20 December 2026: the new daily, Phases 1 and 2, Phase 3's first steps

- L5: 11. The phases this period closed
  - L7: Phase 1 — The new daily (0.10.0; built as 1.0.0)
  - L25: Phase 2 — What a game leaves (0.20.0)
- L47: 15. Open: the questions this period closed
- L94: 15. The log, 19 and 20 December 2026
  - L96: 19 Dec 2026 — The new daily planned (owner: "Ok alle tre proposte, pianifica il nuovo daily")
  - L104: 19 Dec 2026 — The vision approved, Open 35 to 40 closed (owner: "Approvo la vision e ok a tutte le proposte")
  - L110: 19 Dec 2026 — Phase 1, step 1: the domain (owner: "Costruisci il passo 1 della Fase 1")
  - L117: 19 Dec 2026 — Phase 1, step 2: the data (owner: "Ok alla proposta di Open 41, costruisci il passo 2")
  - L126: 19 Dec 2026 — Phase 1, step 3: the board drawn (owner: "Parti con il passo 3")
  - L134: 19 Dec 2026 — Phase 1, step 3: the board (owner, the board seen: "Sono d'accordo")
  - L141: 19 Dec 2026 — Phase 1, step 4: Target's page (owner: "Costruisci il passo 4")
  - L157: 19 Dec 2026 — Phase 1, step 5: the Riddle's page (owner: "Ok alle decisioni, costruisci il passo 5")
  - L177: 19 Dec 2026 — Phase 1, step 6: the start page, and version 1.0.0 (owner: "Confermo le tue decisioni. Procedi con il passo 6.")
  - L194: 20 Dec 2026 — The app's colour: the pavone (owner: "A questo punto facciamo petrolio ovunque, icona e in app")
  - L202: 20 Dec 2026 — The home-screen card in Phase 3 (owner: "Vorrei che pianifichi in fase 3 il widget")
  - L209: 20 Dec 2026 — Phase 2 planned (owner: "Pianifica la fase 2")
  - L219: 20 Dec 2026 — Open 8 and 47 to 53 closed (owner: "Accetto tutte le tue proposte.")
  - L224: 20 Dec 2026 — Phase 1 accepted (owner: "Poi spunta l'accettazione della fase 1.")
  - L229: 20 Dec 2026 — The versions: 0.x until the first release (owner: "La release 1.0 non la pubblico. Vorrei fare prima le altre fasi. [...] preferisco fare versioni 0.x per ogni fase e lasciare la 1.0 solo nel momento che decido di pubblicare una release su github.")
  - L236: 20 Dec 2026 — The Riddle's base level measured, and on the prototype (owner: "Poi parti con la correzione dell'indovinello base. Se non ci sono problemi facciamole su questo ramo.")
  - L242: 20 Dec 2026 — The Riddle's base level mended: B (owner: "Indovinello base: ho provato e direi di fare B (A con 5 tentativi). Con 6 sembra troppo semplice.")
  - L249: 20 Dec 2026 — Open 55 closed: ninety numbers (owner: "Se lo tengo a 100 però chi usa solo il livello base però non lo raggiunge nessuno, corretto? Invece di 50 è realistico portarlo tipo a 80 o 90? [...]"; then "Ok a 90, fissalo e pusha sulla PR")
  - L255: 20 Dec 2026 — Phase 2, step 1: the domain (owner: "Mergiato, parti con il passo 1 della Fase 2")
  - L269: 20 Dec 2026 — Phase 2, step 2: the data (owner: "Parti con il passo 2 della Fase 2")
  - L282: 20 Dec 2026 — Phase 2, step 3: the board drawn (owner: "Ho mergiato e cancellato il branch. Passa al passo 3.")
  - L290: 20 Dec 2026 — Phase 2, step 3: the board (owner, the board seen: "Approvo la tavola e le proposte")
  - L296: 20 Dec 2026 — Phase 2, step 4: the notes written (owner: "Ho fatto merge e cancellato il branch. Passa al passo 4.")
  - L305: 20 Dec 2026 — Phase 2, step 4: the notes read (owner: "Ho letto le note e vanno bene tutte. Chiudi il passo e prepara commit e PR")
  - L310: 20 Dec 2026 — Phase 2, step 5: the end page (owner: "Fatto merge e cancellato branch. Passa al passo 5.")
  - L320: 20 Dec 2026 — Phase 2, step 6: the Notebook (owner: "Procedi con il passo 6 della fase 2")
  - L335: 20 Dec 2026 — Phase 2, step 7: the progress page (owner: "Procedi con il passo 7 della fase 2")
  - L350: 20 Dec 2026 — Phase 2, step 8: Your data, and version 0.20.0 (owner: "Fatto merge e cancellato la PR. Procedi con il passo 8.")
  - L363: 20 Dec 2026 — Phase 2 accepted (owner: "Fase 2 provata e accettata. Pianifica la fase 3.")
  - L368: 20 Dec 2026 — Phase 3 planned (owner: "Pianifica la fase 3")
  - L378: 20 Dec 2026 — Open 12 and 58 to 64 closed (owner: "Accetto tutte le proposte. Parti con il passo 1.")
  - L383: 20 Dec 2026 — Phase 3, step 1: the domain and the data (owner: "Accetto tutte le proposte. Parti con il passo 1.")
  - L395: 20 Dec 2026 — Phase 3, step 2: the sounds and the feel (owner: "Ho mergiato le pr e cancellato i branch. Parti con il passo 2.")
  - L407: 20 Dec 2026 — Phase 3, step 3: the board drawn (owner: "Parti con il passo 3 della fase 3.")

## [03-2026-12-20-to-22.md](03-2026-12-20-to-22.md): PLANNING's log, 20 to 22 December 2026: Phases 3 and 4, and the Lattice's prototype

- L5: 11. The phases this period closed
  - L7: Phase 3 — The daily, whole (0.30.0)
  - L27: Phase 4 — Slide (0.40.0)
- L47: 15. Open: the questions this period closed
- L73: 15. The log, 20 to 22 December 2026
  - L75: 20 Dec 2026 — Phase 3, step 3: the board seen (owner: "La tavola va bene e accetto le tue proposte per 65 e 66")
  - L82: 20 Dec 2026 — Phase 3, step 4: the first run and the guided game (owner: "Parti con il passo 4 della fase 3")
  - L95: 20 Dec 2026 — Phase 3, step 5: Settings (owner: "Parti con il passo 5 della fase 3")
  - L104: 20 Dec 2026 — Phase 3, step 6: the card (owner: "Parti con il passo 6 della fase 3")
  - L119: 20 Dec 2026 — Phase 3, step 7: TalkBack, and version 0.30.0 (owner: "Parti con il passo 7 della fase 3")
  - L139: 20 Dec 2026 — Phase 3 accepted (owner: "Fatto merge, provata la fase 3 sul telefono: accettazione ok")
  - L145: 20 Dec 2026 — The card said as the twin's (owner: "Uniforma i layout in tutte le dimensioni (grafica e testi) del widget di That's the number con quello analogo di That's the word")
  - L153: 20 Dec 2026 — A game still to play waits, as the twin's says it (owner: "Verifica anche il testo della partita da giocare: in un widget è \"Ti aspetta\" e nell'altro è \"Da giocare\"")
  - L158: 21 Dec 2026 — The card on its own (owner: "Lasciamoli scollegati senza niente che li collega qui nel repo"; "Accetto le tue proposte")
  - L165: 21 Dec 2026 — Slide's prototype (owner: "Sì, prepara il prototipo di Slide")
  - L177: 21 Dec 2026 — Slide's prototype, second version (owner: the classic "330 mosse, tessera più alta 256, punti 3984", several games alike; the day's game at 100 moves "più che corta mi sembra facile. Ero ancora nel pieno delle mosse."; the Problems "facile con 3 va bene al pelo", "medio a 5 sembra quasi impossibile. Direi almeno 6", "difficile a 7 … porterei a 8", and "mettere il livello medio come livello facile, quello difficile come medio e fare un nuovo livello difficile", the easy one "troppo banale"; the laboratory "Entrambe le idee sono belle … segni a me piace più dell'altra"; Signs "si va avanti parecchio senza vedere la fine" (127 moves, highest tile 8, the board nearly empty); Quotients "facile estremamente facile", "il medio lo considero quello facile e il difficile il medio", "meglio renderlo un po' più difficile")
  - L189: 21 Dec 2026 — Slide's prototype played: Open 9 closed (owner: "Ok per Quozienti, è un gioco diverso e come dici tu è una aggiunta migliore all'app"; «Mostra dove entra» "aiuta"; the classic's undo "No. Ma dimmi tu cosa ne pensi."; the levels "ora vanno bene. Li tengo controllati nell'app con più partite"; the move more asked about: "dimmi se potrebbe essere matematicamente fattibile aggiungendo un colpo e seguendo una strada diversa da quella ottimale"; then "Confermo", and «Fai il 256» chosen among the day's games)
  - L201: 21 Dec 2026 — Phase 4 planned (owner: "Fatto merge, parti con la pianificazione della fase 4")
  - L219: 21 Dec 2026 — Open 67 to 74 closed (owner: "Accetto tutte le proposte, fai commit e apri la PR")
  - L225: 21 Dec 2026 — Phase 4, step 1: the engine and its files (owner: "Parti con il passo 1 della fase 4")
  - L241: 21 Dec 2026 — Open 75 and 76 closed (owner: "Accetto le tue proposte per le tue due nuove domande. Registrale e poi fai commit, push e crea la PR")
  - L247: 21 Dec 2026 — Phase 4, step 2: the data (owner: "Parti con il passo successivo")
  - L262: 21 Dec 2026 — Open 77 closed (owner: "Accetto la proposta per la 77, registrala e apri la PR")
  - L268: 21 Dec 2026 — Phase 4, step 3: the board drawn (owner: "Parti con il passo 3 della fase 4")
  - L284: 21 Dec 2026 — Phase 4, step 3: the board seen (owner: "Va bene e accetto tutte le proposte")
  - L291: 21 Dec 2026 — Phase 4, step 4: the board page (owner: "Parti con il passo 4 della fase 4")
  - L307: 21 Dec 2026 — Open 82 closed (owner: "Open 82: va bene la tua proposta.")
  - L313: 21 Dec 2026 — Phase 4, step 5: Slide's page and its end (owner: "Parti con il passo 5 della fase 4")
  - L324: 21 Dec 2026 — Open 83 closed (owner: "Accetto la proposta per la 83, registrala e apri la PR")
  - L330: 21 Dec 2026 — Phase 4, step 6: the progress page, Settings and Your data (owner: "Parti con il passo 6 della fase 4")
  - L340: 22 Dec 2026 — Open 84 to 86 closed (owner: "Accetto le proposte.")
  - L347: 22 Dec 2026 — Phase 4, step 7: TalkBack, and version 0.40.0 (owner: "Parti con il passo 7 della fase 4")
  - L363: 22 Dec 2026 — Phase 4 accepted (owner: "Confermo l'accettazione della fase 4. Continua con il piano e pianifica la fase 5.")
  - L369: 22 Dec 2026 — The Lattice's prototype (owner: the same words)
