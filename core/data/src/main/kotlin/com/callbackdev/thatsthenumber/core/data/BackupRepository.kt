package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.AttemptEntity
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.GameWithMoves
import com.callbackdev.thatsthenumber.core.data.db.LatticeEntity
import com.callbackdev.thatsthenumber.core.data.db.MilestoneEntity
import com.callbackdev.thatsthenumber.core.data.db.SlideEntity
import com.callbackdev.thatsthenumber.core.data.db.StepEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.backup.Backup
import com.callbackdev.thatsthenumber.core.domain.backup.BackupGame
import com.callbackdev.thatsthenumber.core.domain.backup.BackupLattice
import com.callbackdev.thatsthenumber.core.domain.backup.BackupMilestone
import com.callbackdev.thatsthenumber.core.domain.backup.BackupSlide
import com.callbackdev.thatsthenumber.core.domain.backup.BackupStep
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.Reasoner
import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Provider

/**
 * What a copy holds, and what a phone does (PLANNING.md §7.18): the counted games, Slide's and the
 * Lattice's among them, the numbers in the Notebook, the milestones.
 *
 * @property underWay the games under way, of either kind and any mode, with a move made: a game
 *   opened and never played still waits, and nothing is lost with it. A restore takes them away, so
 *   its question says them (Open 77).
 */
data class DataContents(val games: Int, val numbers: Int, val milestones: Int, val underWay: Int = 0) {
    /** No game over, and so no number and no milestone: a copy of the choices alone, or a phone new. */
    val empty: Boolean get() = games == 0 && numbers == 0 && milestones == 0

    /** No game at all, over or under way: nothing here to lose. */
    val nothingToLose: Boolean get() = empty && underWay == 0
}

/**
 * The backup file's data (PLANNING.md §4.15): a phone's games, milestones and choices copied to a
 * [Backup], and a copy checked whole and brought back in their place. The file itself, its frame,
 * is the domain's `BackupCodec`; the Storage Access Framework, the page's.
 */
class BackupRepository @Inject constructor(
    private val database: ThatsTheNumberDatabase,
    private val settings: SettingsRepository,
    private val calendar: Provider<DailyCalendar>,
) {
    private val dao = database.games()
    private val slides = database.slides()
    private val lattices = database.lattices()

    /** What this phone holds, as it changes. */
    val contents: Flow<DataContents> =
        combine(
            dao.observeRecords(),
            combine(slides.observeRecords(), lattices.observeRecords()) { slide, lattice ->
                slide.size + lattice.size
            },
            dao.observeMilestones(),
            combine(
                dao.observeUnderWayCount(Stored.of(GameStatus.PLAYING)),
                slides.observeUnderWayCount(Stored.of(SlideStatus.PLAYING)),
                lattices.observeUnderWayCount(Stored.of(LatticeStatus.PLAYING)),
            ) { counts -> counts.sum() },
        ) { records, others, milestones, underWay ->
            DataContents(
                games = records.size + others,
                numbers = records.map { it.number }.distinct().size,
                milestones = milestones.size,
                underWay = underWay,
            )
        }.distinctUntilChanged()

    /**
     * Everything this phone holds, read in one transaction: every game, practices and games under
     * way among them, with its moves in order; the milestones; the choices. [app] is the version
     * name the copy says it was saved by.
     */
    suspend fun backup(app: String): Backup {
        val now = calendar.get()
        val choices = settings.backup()
        return database.withTransaction {
            Backup(
                exportedAtMillis = now.now().toEpochMilli(),
                zone = now.zone().id,
                app = app,
                settings = choices,
                games = dao.everything().map(::backupOf),
                milestones = dao.milestones().map { BackupMilestone(it.id, it.unlockedAt) },
                slide = slides.everything().map(::backupOf),
                lattice = lattices.everything().map(::backupOf),
            )
        }
    }

    /** What [backup] holds, as the question before a restore says it. */
    fun contentsOf(backup: Backup): DataContents {
        val counted = backup.games.filter {
            it.practice == 0 && it.status != Stored.of(GameStatus.PLAYING) && it.mode != Stored.of(GameMode.GUIDED)
        }
        val slide = backup.slide.count { it.practice == 0 && it.status != Stored.of(SlideStatus.PLAYING) }
        val lattice = backup.lattice.count { it.practice == 0 && it.status != Stored.of(LatticeStatus.PLAYING) }
        val underWay = backup.games.count {
            it.status == Stored.of(GameStatus.PLAYING) && (it.steps.isNotEmpty() || it.attempts.isNotEmpty())
        }
        val slideUnderWay = backup.slide.count { it.status == Stored.of(SlideStatus.PLAYING) && it.pushes.isNotEmpty() }
        val latticeUnderWay =
            backup.lattice.count { it.status == Stored.of(LatticeStatus.PLAYING) && it.moves.isNotEmpty() }
        return DataContents(
            games = counted.size + slide + lattice,
            numbers = counted.map { it.number }.distinct().size,
            milestones = backup.milestones.size,
            underWay = underWay + slideUnderWay + latticeUnderWay,
        )
    }

    /**
     * Whether [backup]'s games can be a phone's (PLANNING.md §4.15): every game played again by the
     * engine into the status it says, with the puzzle it was given (never asked to be the one the
     * generators give today: a game keeps its puzzle); a day's counted game once a kind, a level and
     * a date, its practices only once it is over; one free game under way a kind; a daily's date
     * from the first daily to the copy's own day; every milestone a name this version knows, once.
     * Slide's games the same (§5): each played again into its status, its score and its highest tile,
     * its puzzle's own way making what it says in the fewest pushes. The Lattice's too: each on a grid of
     * the ladder that its level's steps finish, its moves played again into its status.
     *
     * Any fault is the copy's, whatever it is: a name unknown, a move the engine refuses, a number
     * past what a level gives. So any failure of the check reads as a copy damaged, never as an app
     * that stops.
     */
    fun fits(backup: Backup): Boolean = try {
        check(backup)
        true
    } catch (_: RuntimeException) {
        false
    }

    /**
     * Brings [backup] back in place of what this phone holds: every game and milestone deleted and
     * the copy's written, in one transaction; then the choices. It never merges: two phones' games
     * could hold two counted games of one day.
     *
     * @throws IllegalArgumentException when [backup] does not [fits]: the page asks before, and a
     *   copy that does not fit changes nothing.
     */
    suspend fun restore(backup: Backup): DataContents {
        require(fits(backup)) { "the copy does not fit: nothing is changed" }
        database.withTransaction {
            dao.deleteAll()
            slides.deleteAll()
            lattices.deleteAll()
            dao.deleteMilestones()
            for (game in backup.games) {
                val id = dao.insertGame(entityOf(game))
                dao.insertSteps(
                    game.steps.mapIndexed { position, step ->
                        StepEntity(id, position, step.first, step.operation, step.second)
                    },
                )
                dao.insertAttempts(game.attempts.mapIndexed { position, value -> AttemptEntity(id, position, value) })
            }
            for (game in backup.slide) slides.insert(entityOf(game))
            for (game in backup.lattice) lattices.insert(entityOf(game))
            dao.insertMilestones(backup.milestones.map { MilestoneEntity(it.id, it.unlockedAtMillis) })
        }
        settings.restore(backup.settings)
        return contentsOf(backup)
    }

    private fun check(backup: Backup) {
        val fileDay = Instant.ofEpochMilli(backup.exportedAtMillis).atZone(ZoneId.of(backup.zone)).toLocalDate()
        backup.games.forEach { checkGame(it, fileDay) }

        val dailies = backup.games.filter { it.mode == Stored.of(GameMode.DAILY) }
        val places = dailies.map { listOf(it.kind, it.level, it.dailyDate, it.practice) }
        require(places.distinct().size == places.size) { "a day's game twice" }
        for (practice in dailies.filter { it.practice > 0 }) {
            val counted = dailies.firstOrNull {
                it.kind == practice.kind && it.level == practice.level && it.dailyDate == practice.dailyDate &&
                    it.practice == 0
            }
            require(counted != null && counted.status != Stored.of(GameStatus.PLAYING)) {
                "a practice before its day's game is over"
            }
        }

        val freeUnderWay = backup.games.filter {
            it.mode == Stored.of(GameMode.FREE) && it.status == Stored.of(GameStatus.PLAYING)
        }
        require(freeUnderWay.map { it.kind }.distinct().size == freeUnderWay.size) { "two free games under way" }
        require(
            backup.games.count {
                it.mode == Stored.of(GameMode.GUIDED) && it.status == Stored.of(GameStatus.PLAYING)
            } <= 1,
        ) { "two guided games under way" }

        checkSlide(backup.slide, fileDay)
        checkLattice(backup.lattice)

        val milestones = backup.milestones.map { Stored.milestone(it.id) }
        require(milestones.distinct().size == milestones.size) { "a milestone twice" }
    }

    /** One game of a copy: its names, its dates, its puzzle, and its moves played again into its status. */
    private fun checkGame(game: BackupGame, fileDay: LocalDate) {
        val kind = Stored.kind(game.kind)
        val mode = Stored.mode(game.mode)
        val level = Stored.level(game.level)
        val status = Stored.status(game.status)
        LocalDate.parse(game.startedOn)
        val date = game.dailyDate?.let(LocalDate::parse)
        require((mode == GameMode.DAILY) == (date != null)) { "a daily has its date, a free game none" }
        if (date != null) require(Dailies.has(date) && !date.isAfter(fileDay)) { "a daily of $date" }
        require(game.practice >= 0 && (mode == GameMode.DAILY || game.practice == 0)) { "a free game's practice" }
        if (mode == GameMode.GUIDED) {
            require(kind == GameKind.TARGET && level == Level.BASE) { "a guided game is a base Target" }
            require(game.numbers == Guided.PUZZLE.numbers && game.number == Guided.PUZZLE.target) {
                "a guided game on another puzzle"
            }
        }
        require((game.finishedAtMillis != null) == status.finished) { "an end without its instant" }
        val puzzle = when (kind) {
            GameKind.TARGET -> {
                val numbers = requireNotNull(game.numbers) { "a Target without its numbers" }
                require(numbers.size in 2..6 && numbers.all { it in 1..100 } && game.number in 1..999)
                require(game.clues == null && game.attempts.isEmpty()) { "a Target with a riddle's" }
                TargetPuzzle(numbers, game.number)
            }

            GameKind.RIDDLE -> {
                require(game.numbers == null && game.steps.isEmpty() && game.helps == 0) { "a riddle with Target's" }
                require(game.number in RiddleLevel.of(level).range) { "a riddle past its level's range" }
                val clues = requireNotNull(game.clues) { "a riddle without its clues" }.map(Clues::parse)
                require(clues.isNotEmpty() && clues.all { Clues.holds(it, game.number) }) { "a clue untrue" }
                RiddlePuzzle(game.number, clues)
            }
        }
        val setup = GameSetup(kind, mode, level, date, date?.let(Dailies::number), puzzle)
        val state = when (kind) {
            GameKind.TARGET -> Target.resume(
                setup,
                game.steps.map { TargetStep(it.first, Stored.operation(it.operation), it.second) },
                game.helps,
                givenUp = status == GameStatus.LOST && !game.left,
                left = game.left,
            )

            GameKind.RIDDLE -> Riddle.resume(setup, game.attempts, game.left)
        }
        require(state.status == status) { "moves that lead to ${state.status}, kept as $status" }
    }

    /** Slide's games of a copy: each on its own, then a day's counted once, and one of no day under way a mode. */
    private fun checkSlide(games: List<BackupSlide>, fileDay: LocalDate) {
        games.forEach { checkSlideGame(it, fileDay) }

        val dailies = games.filter { it.dailyDate != null }.groupBy { Triple(it.mode, it.level, it.dailyDate) }
        for ((day, played) in dailies) {
            require(played.distinctBy { it.practice }.size == played.size) { "a day's Slide game twice: $day" }
            val counted = played.firstOrNull { it.practice == 0 }
            require(counted != null && (played.size == 1 || counted.status != Stored.of(SlideStatus.PLAYING))) {
                "a practice before its day's Slide game is over: $day"
            }
        }

        val underWay = games.filter { it.dailyDate == null && it.status == Stored.of(SlideStatus.PLAYING) }
        require(underWay.distinctBy { it.mode }.size == underWay.size) { "two Slide games of one mode under way" }
    }

    /** One Slide game of a copy: its dates, its puzzle, and its pushes played again ([slideStateOf]). */
    private fun checkSlideGame(game: BackupSlide, fileDay: LocalDate) {
        val state = slideStateOf(entityOf(game))
        val setup = state.setup
        setup.date?.let { require(Dailies.has(it) && !it.isAfter(fileDay)) { "a day of $it" } }
        require(game.practice >= 0 && (setup.date != null || game.practice == 0)) { "a practice of no day" }
        require((game.finishedAtMillis != null) == state.status.finished) { "an end without its instant" }
        val way = setup.way ?: return
        val tiles = Slide.start(setup).board.cells.filter { it != 0 }
        val known: Iterable<Int> = if (setup.mode == SlideMode.PROBLEM) PROBLEM_TILES else QUOTIENTS_TILES
        require(tiles.all { it in known }) { "a tile no level gives: $tiles" }
        // Its own way must win, and at its last push: a way that wins sooner has a push after the end.
        Slide.resume(setup, way, SlideStatus.WON, left = false)
    }

    /** The Lattice's games of a copy: each on its own, then a grid's counted once, its practices after it. */
    private fun checkLattice(games: List<BackupLattice>) {
        games.forEach(::checkLatticeGame)

        for ((grid, played) in games.groupBy { Triple(it.number, it.level, it.place) }) {
            require(played.distinctBy { it.practice }.size == played.size) { "a grid's game twice: $grid" }
            val counted = played.firstOrNull { it.practice == 0 }
            require(counted != null && (played.size == 1 || counted.status != Stored.of(LatticeStatus.PLAYING))) {
                "a practice of a grid not solved: $grid"
            }
        }
    }

    /** One game of the Lattice of a copy: its place on the ladder, its grid, and its moves played again. */
    private fun checkLatticeGame(game: BackupLattice) {
        // The place first: a number off the ladder is never asked for its divisors.
        require(LatticeLadder.has(game.number, Stored.level(game.level), game.place)) { "no such grid on the ladder" }
        val state = latticeStateOf(entityOf(game))
        val start = Lattice.start(state.grid)
        require(start.toFill > 0) { "a grid with nothing to fill" }
        // Never asked to be the file's today: but a grid its level's steps do not finish could have a second solution.
        require(Reasoner(start.grid, start.numbers).finishes(start.grid.level)) { "a grid its level does not finish" }
        require(game.practice >= 0) { "a practice before the first" }
        require((game.finishedAtMillis != null) == state.status.finished) { "an end without its instant" }
        require((game.playedAtMillis != null) == state.moves.isNotEmpty()) { "a move without its instant" }
    }

    private fun backupOf(game: LatticeEntity) = BackupLattice(
        number = game.number,
        level = game.level,
        place = game.place,
        grid = game.grid,
        given = Stored.given(game.given).toList(),
        moves = game.moves,
        helps = game.helps,
        status = game.status,
        startedAtMillis = game.startedAt,
        startedOn = LocalDate.ofEpochDay(game.startedOn).toString(),
        playedAtMillis = game.playedAt,
        finishedAtMillis = game.finishedAt,
        practice = game.practice,
    )

    private fun entityOf(game: BackupLattice) = LatticeEntity(
        number = game.number,
        level = game.level,
        place = game.place,
        grid = game.grid,
        given = Stored.given(game.given),
        moves = game.moves,
        helps = game.helps,
        status = game.status,
        startedAt = game.startedAtMillis,
        startedOn = LocalDate.parse(game.startedOn).toEpochDay(),
        playedAt = game.playedAtMillis,
        finishedAt = game.finishedAtMillis,
        practice = game.practice,
    )

    private fun backupOf(game: SlideEntity) = BackupSlide(
        mode = game.mode,
        level = game.level,
        dailyDate = game.dailyDate?.let { LocalDate.ofEpochDay(it).toString() },
        puzzle = game.puzzle,
        board = game.board?.let(Stored::numbers),
        queue = game.queue?.let(Stored::numbers),
        goal = game.goal,
        fewest = game.fewest,
        way = game.way,
        seed = game.seed,
        pushes = game.pushes,
        status = game.status,
        left = game.left,
        score = game.score,
        top = game.top,
        startedAtMillis = game.startedAt,
        startedOn = LocalDate.ofEpochDay(game.startedOn).toString(),
        finishedAtMillis = game.finishedAt,
        practice = game.practice,
    )

    private fun entityOf(game: BackupSlide) = SlideEntity(
        mode = game.mode,
        level = game.level,
        dailyDate = game.dailyDate?.let { LocalDate.parse(it).toEpochDay() },
        puzzle = game.puzzle,
        board = game.board?.let(Stored::numbers),
        queue = game.queue?.let(Stored::numbers),
        goal = game.goal,
        fewest = game.fewest,
        way = game.way,
        seed = game.seed,
        pushes = game.pushes,
        status = game.status,
        left = game.left,
        score = game.score,
        top = game.top,
        startedAt = game.startedAtMillis,
        startedOn = LocalDate.parse(game.startedOn).toEpochDay(),
        finishedAt = game.finishedAtMillis,
        practice = game.practice,
    )

    private fun backupOf(kept: GameWithMoves): BackupGame {
        val game = kept.game
        return BackupGame(
            kind = game.kind,
            mode = game.mode,
            level = game.level,
            dailyDate = game.dailyDate?.let { LocalDate.ofEpochDay(it).toString() },
            numbers = game.numbers?.let(Stored::numbers),
            number = game.number,
            clues = game.clues?.split(' '),
            helps = game.helps,
            status = game.status,
            startedAtMillis = game.startedAt,
            startedOn = LocalDate.ofEpochDay(game.startedOn).toString(),
            finishedAtMillis = game.finishedAt,
            left = game.left,
            practice = game.practice,
            steps = kept.steps.sortedBy { it.position }.map { BackupStep(it.first, it.operation, it.second) },
            attempts = kept.attempts.sortedBy { it.position }.map { it.value },
        )
    }

    private fun entityOf(game: BackupGame) = GameEntity(
        kind = game.kind,
        mode = game.mode,
        level = game.level,
        dailyDate = game.dailyDate?.let { LocalDate.parse(it).toEpochDay() },
        numbers = game.numbers?.let(Stored::numbers),
        number = game.number,
        clues = game.clues?.joinToString(" "),
        helps = game.helps,
        status = game.status,
        startedAt = game.startedAtMillis,
        startedOn = LocalDate.parse(game.startedOn).toEpochDay(),
        finishedAt = game.finishedAtMillis,
        left = game.left,
        practice = game.practice,
    )

    private companion object {
        /** The tiles a Problem starts with, at any level (PLANNING.md §4.10): 2 to 32. */
        val PROBLEM_TILES = setOf(2, 4, 8, 16, 32)

        /** The tiles a Quotients board starts with (PLANNING.md §4.10): none above 99. */
        val QUOTIENTS_TILES = 2..99
    }
}
