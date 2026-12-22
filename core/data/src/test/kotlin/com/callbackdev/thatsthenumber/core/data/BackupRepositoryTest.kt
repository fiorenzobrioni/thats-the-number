package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.backup.Backup
import com.callbackdev.thatsthenumber.core.domain.backup.BackupCodec
import com.callbackdev.thatsthenumber.core.domain.backup.BackupGame
import com.callbackdev.thatsthenumber.core.domain.backup.BackupLattice
import com.callbackdev.thatsthenumber.core.domain.backup.BackupMilestone
import com.callbackdev.thatsthenumber.core.domain.backup.BackupRead
import com.callbackdev.thatsthenumber.core.domain.backup.BackupSlide
import com.callbackdev.thatsthenumber.core.domain.backup.BackupStep
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate

/**
 * The backup file's data (PLANNING.md §4.15, §4.12): a phone with every kind of game copied, written
 * to a file, and brought back on a clean database as it was; and every copy whose games cannot be a
 * phone's refused, with nothing changed.
 */
@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val first = LocalDate.of(2026, 12, 18)
    private var clock: Clock = at("2026-12-20T21:30")
    private lateinit var database: ThatsTheNumberDatabase
    private val job = Job()
    private val settings by lazy {
        SettingsRepository(
            settingsStore(CoroutineScope(Dispatchers.IO + job)) { folder.root.resolve("settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = runTest {
        database.close()
        job.cancelAndJoin()
    }

    private fun games(on: ThatsTheNumberDatabase = database) = GameRepository(on) { DailyCalendar(clock) }

    private fun slideGames(on: ThatsTheNumberDatabase = database) = SlideRepository(on) { DailyCalendar(clock) }

    private fun latticeGames(on: ThatsTheNumberDatabase = database) = LatticeRepository(on) { DailyCalendar(clock) }

    private fun backups(on: ThatsTheNumberDatabase = database, with: SettingsRepository = settings) =
        BackupRepository(on, with) { DailyCalendar(clock) }

    private suspend fun state(id: Long, on: ThatsTheNumberDatabase = database) = checkNotNull(games(on).load(id)).state

    /** A phone with every kind of game: won, lost, given up, left, with help, under way, caught up, practice. */
    private suspend fun aPhone() {
        val repository = games()
        // The 18th's base Target won with help, and its base Riddle won: both in a day.
        val target = repository.dailyGame(GameKind.TARGET, Level.BASE, first)
        val (helped, _) = Target.help(state(target) as TargetState)
        repository.save(target, helped)
        repository.save(target, helped.won())
        val riddle = repository.dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository.save(riddle, state(riddle).won())
        // Its practice, under way.
        val replay = repository.practiceGame(GameKind.RIDDLE, Level.BASE, first)
        repository.save(replay, (state(replay) as RiddleState).attempt(20))
        // The 19th's intermediate Target given up, begun on the 20th: caught up.
        val givenUp = repository.dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first.plusDays(1))
        repository.save(givenUp, Target.giveUp(state(givenUp).oneMove() as TargetState))
        // The 20th's advanced Riddle lost.
        val lost = repository.dailyGame(GameKind.RIDDLE, Level.ADVANCED, first.plusDays(2))
        var missed = state(lost) as RiddleState
        repeat(5) { missed = missed.oneMove() as RiddleState }
        repository.save(lost, missed)
        // A free Riddle left, and a free Target under way.
        val left = (repository.freeGame(GameKind.RIDDLE, Level.BASE) as Free.Begun).id
        repository.save(left, state(left).oneMove())
        repository.leave(left)
        val free = (repository.freeGame(GameKind.TARGET, Level.ADVANCED) as Free.Begun).id
        repository.save(free, state(free).oneMove())
        slides()
        lattices()
        settings.setThemeMode(ThemeMode.DARK)
        settings.setPalette(AppPalette.PAPER)
        settings.setLevel(GameKind.RIDDLE, Level.ADVANCED)
        settings.setLevel(SlideMode.PROBLEM, Level.BASE)
        settings.setLatticeNotes(LatticeNotes.APP)
    }

    /** The Lattice's of every kind: solved, solved with help, a practice, under way with notes, only opened. */
    private suspend fun lattices() {
        val repository = latticeGames()
        suspend fun played(id: Long, play: (LatticeState) -> LatticeState) =
            repository.save(id, play(checkNotNull(repository.load(id)).state))
        played(repository.grid(8, Level.BASE, 0)) { it.filled() }
        played(repository.practice(8, Level.BASE, 0)) { it.filled() }
        played(repository.practice(8, Level.BASE, 0)) { it.oneRight() }
        played(repository.grid(36, Level.ADVANCED, 0)) { Lattice.help(it).filled() }
        played(repository.grid(12, Level.BASE, 0)) {
            Lattice.help(it).played(
                LatticeMove.Note(0, 4),
                LatticeMove.Strike(20, 6),
                LatticeMove.Put(35, 1),
                LatticeMove.Clear(0),
            )
        }
        repository.grid(18, Level.ADVANCED, 9)
    }

    /** Slide's of every kind, on the 20th: won, a way seen, a free one left, a classic ended, under way, a practice. */
    private suspend fun slides() {
        val repository = slideGames()
        val day = first.plusDays(2)
        suspend fun played(id: Long, play: (SlideState) -> SlideState) =
            repository.save(id, play(checkNotNull(repository.load(id)).state))
        // Make the 256 made by the reference's player, and its practice under way.
        val make = checkNotNull(repository.dayGame(day))
        played(make) { start -> generateSequence(start) { if (it.status.finished) null else it.corner() }.last() }
        played(repository.practice(SlideMode.DAY, null, day)) { it.corner() }
        // A Problem in the fewest, a board's way seen after a push, another under way.
        played(checkNotNull(repository.problem(Level.ADVANCED, day))) { it.alongTheWay() }
        played(checkNotNull(repository.quotients(Level.BASE, day))) { Slide.seeTheWay(it.corner()) }
        played(checkNotNull(repository.quotients(Level.ADVANCED, day))) { it.corner() }
        // A free Problem left, and the one after it under way.
        val left = repository.freeProblem(Level.INTERMEDIATE).id
        played(left) { it.corner() }
        repository.leave(left)
        played(repository.freeProblem(Level.INTERMEDIATE).id) { it.corner().corner() }
        // A classic ended for a new one, which is under way.
        played(repository.classic()) { it.corner().corner().corner() }
        played(repository.newClassic()) { it.corner() }
    }

    @Test
    fun `a phone's every game, its milestones and its choices go through a file and come back on a clean phone`() =
        runTest {
            aPhone()
            val copy = backups().backup("0.20.0")
            assertThat(copy.games).hasSize(7)
            assertThat(copy.slide).hasSize(9)
            assertThat(copy.lattice).hasSize(6)
            assertThat(copy.milestones.map { it.id }).containsExactly("both_in_a_day", "tile_256", "perfect_shot")
            assertThat(copy.zone).isEqualTo("Europe/Rome")
            // Under way: a practice and a free Target; Slide's practice, a board, a free Problem, the classic;
            // the Lattice's practice and its grid of 12.
            assertThat(backups().contentsOf(copy))
                .isEqualTo(DataContents(games = 12, numbers = 5, milestones = 3, underWay = 8))
            assertThat(backups().contents.first()).isEqualTo(backups().contentsOf(copy))

            val text = BackupCodec.encode(copy)
            val read = (BackupCodec.decode(text) as BackupRead.Ok).backup
            assertThat(backups().fits(read)).isTrue()

            // A clean phone: another database, another settings file.
            val clean = inMemory(context)
            val cleanJob = Job()
            val cleanSettings = SettingsRepository(
                settingsStore(CoroutineScope(Dispatchers.IO + cleanJob)) {
                    folder.root.resolve("clean.preferences_pb")
                },
            )
            try {
                assertThat(backups(clean, cleanSettings).restore(read)).isEqualTo(backups().contentsOf(copy))
                val back = backups(clean, cleanSettings).backup("0.20.0")
                // The same games, moves and milestones, but for the ids a clean phone gives them.
                assertThat(back.games).isEqualTo(copy.games)
                assertThat(back.slide).isEqualTo(copy.slide)
                assertThat(back.lattice).isEqualTo(copy.lattice)
                assertThat(back.milestones).isEqualTo(copy.milestones)
                assertThat(back.settings).isEqualTo(copy.settings)
                assertThat(cleanSettings.current()).isEqualTo(settings.current())
                // Every game is taken up where it was: the free Target under way plays on.
                val under = ProgressRepository(clean).games.first()
                assertThat(under).hasSize(5)
                val freeId = (games(clean).freeGame(GameKind.TARGET, Level.ADVANCED) as Free.UnderWay).id
                assertThat(state(freeId, clean).moves).isEqualTo(1)
                // Slide's too, the classic from its seed: the same board, and the same tile next.
                val here = checkNotNull(slideGames().load(slideGames().classic())).state
                val there = checkNotNull(slideGames(clean).load(slideGames(clean).classic())).state
                assertThat(there).isEqualTo(here)
                assertThat(there.moves).isEqualTo(1)
                assertThat(there.corner()).isEqualTo(here.corner())
                assertThat(slideGames(clean).observeCounted().first()).hasSize(5)
                // The Lattice's grid too, its notes and its help with it, and it plays on.
                val grids = latticeGames(clean)
                val twelve = grids.grid(12, Level.BASE, 0)
                val kept = checkNotNull(latticeGames().load(latticeGames().grid(12, Level.BASE, 0))).state
                assertThat(checkNotNull(grids.load(twelve)).state).isEqualTo(kept)
                assertThat(kept.moves).hasSize(4)
                assertThat(kept.helps).isEqualTo(1)
                // It is past the first lines the phone it came from was past.
                for (mode in SlideMode.entries) {
                    assertThat(slideGames(clean).linesDue(mode)).isEqualTo(slideGames().linesDue(mode))
                    assertThat(slideGames(clean).linesDue(mode)).isFalse()
                }
                assertThat(grids.linesDue()).isEqualTo(LatticeLinesDue(first = false, silent = false))
                grids.save(twelve, Lattice.startAgain(kept).filled())
                assertThat(grids.observeCounted().first()).hasSize(3)
            } finally {
                clean.close()
                cleanJob.cancelAndJoin()
            }
        }

    @Test
    fun `a restore replaces what the phone held, never merges`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val repository = games()
        clock = at("2026-12-21T09:00")
        val extra = repository.dailyGame(GameKind.TARGET, Level.ADVANCED, first.plusDays(3))
        repository.save(extra, state(extra).oneMove())
        slideGames().newClassic()
        latticeGames().grid(6, Level.BASE, 0)
        backups().restore(copy)
        assertThat(backups().backup("0.20.0").games).isEqualTo(copy.games)
        assertThat(backups().backup("0.20.0").slide).isEqualTo(copy.slide)
        assertThat(backups().backup("0.20.0").lattice).isEqualTo(copy.lattice)
        // A copy saved before Slide and the Lattice leaves none of what the phone held.
        backups().restore(copy.copy(slide = emptyList(), lattice = emptyList()))
        assertThat(backups().backup("0.20.0").slide).isEmpty()
        assertThat(backups().backup("0.20.0").lattice).isEmpty()
    }

    @Test
    fun `a phone that holds only Slide's games holds something`() = runTest {
        val repository = slideGames()
        val id = checkNotNull(repository.problem(Level.BASE, first.plusDays(2)))
        assertThat(backups().contents.first().empty).isTrue()
        repository.save(id, checkNotNull(repository.load(id)).state.alongTheWay())
        val held = DataContents(games = 1, numbers = 0, milestones = 0)
        assertThat(backups().contents.first()).isEqualTo(held)
        assertThat(held.empty).isFalse()
        assertThat(backups().contentsOf(backups().backup("0.40.0"))).isEqualTo(held)
    }

    @Test
    fun `a phone that holds only the Lattice's grids holds something`() = runTest {
        val repository = latticeGames()
        val id = repository.grid(8, Level.BASE, 0)
        // Opened, it still waits; with a note alone it is under way; solved, it is a game over.
        assertThat(backups().contents.first().nothingToLose).isTrue()
        repository.save(id, checkNotNull(repository.load(id)).state.played(LatticeMove.Note(0, 2)))
        assertThat(backups().contents.first()).isEqualTo(DataContents(0, 0, 0, underWay = 1))
        assertThat(backups().contentsOf(backups().backup("0.50.0"))).isEqualTo(backups().contents.first())
        repository.save(id, checkNotNull(repository.load(id)).state.filled())
        assertThat(backups().contents.first()).isEqualTo(DataContents(games = 1, numbers = 0, milestones = 0))
        assertThat(backups().contentsOf(backups().backup("0.50.0"))).isEqualTo(backups().contents.first())
    }

    @Test
    fun `every game of the Lattice that cannot be a phone's is refused`() = runTest {
        aPhone()
        val copy = backups().backup("0.50.0")
        val solved = copy.lattice.first { it.number == 8 && it.practice == 0 }
        val practice = copy.lattice.first { it.practice == 2 }
        val under = copy.lattice.first { it.number == 12 }
        val opened = copy.lattice.first { it.number == 18 }

        fun with(game: BackupLattice, change: BackupLattice.() -> BackupLattice): Backup =
            copy.copy(lattice = copy.lattice.map { if (it == game) it.change() else it })

        // Two of its cells exchanged: each divisor no longer once a row and a column.
        val broken = under.grid.toCharArray().also { cells -> cells[0] = cells[1].also { cells[1] = cells[0] } }
        val damaged = mapOf(
            "a number not on the ladder" to with(opened) { copy(number = 16) },
            "a number no phone could divide" to with(opened) { copy(number = Int.MAX_VALUE) },
            "a level its number has not" to with(solved) { copy(level = 3) },
            "a level there is not" to with(opened) { copy(level = 4) },
            "a place past its level's grids" to with(opened) { copy(place = 50) },
            "a place before the first" to with(opened) { copy(place = -1) },
            "a grid that does not hold each divisor once" to with(opened) { copy(grid = String(broken)) },
            "a grid of another size" to with(opened) { copy(grid = grid.dropLast(1)) },
            "a divisor there is not" to with(opened) { copy(grid = grid.replaceFirst('5', '6')) },
            "a grid its level's steps do not finish" to with(opened) { copy(level = 1) },
            "a given cell off the grid" to with(opened) { copy(given = listOf(36)) },
            "a grid given whole" to with(opened) { copy(given = grid.indices.toList()) },
            "a move that is none" to with(under) { copy(moves = moves + "x000") },
            "a move cut short" to with(under) { copy(moves = moves.dropLast(1)) },
            "a move on a given cell" to with(under) { copy(moves = moves + "p220") },
            "a clear on nothing" to with(under) { copy(moves = moves + "c000") },
            "a move after the end" to with(solved) { copy(moves = moves + moves.takeLast(4)) },
            "a status its moves do not lead to" to with(solved) { copy(moves = moves.dropLast(4)) },
            "a grid solved kept as under way" to with(solved) { copy(status = "playing", finishedAtMillis = null) },
            "a status unknown" to with(under) { copy(status = "lost") },
            "helps below none" to with(under) { copy(helps = -1) },
            "two counted games of one grid" to copy.copy(lattice = copy.lattice + solved),
            "two replays with one number" to copy.copy(lattice = copy.lattice + practice),
            "a practice of a grid not solved" to copy.copy(lattice = copy.lattice + opened.copy(practice = 1)),
            "a practice of a grid never played" to copy.copy(lattice = copy.lattice - solved),
            "a practice before the first" to copy.copy(lattice = copy.lattice + solved.copy(practice = -1)),
            "an end without its instant" to with(solved) { copy(finishedAtMillis = null) },
            "an instant without an end" to with(under) { copy(finishedAtMillis = 1) },
            "a move without its instant" to with(under) { copy(playedAtMillis = null) },
            "an instant without a move" to with(opened) { copy(playedAtMillis = 1) },
        )
        for ((what, backup) in damaged) {
            assertWithMessage("$what changes the copy").that(backup).isNotEqualTo(copy)
            assertWithMessage(what).that(backups().fits(backup)).isFalse()
        }
        assertThat(backups().fits(copy)).isTrue()
        // A grid is its game's own whatever the files give now: another place's still fits.
        assertThat(backups().fits(with(opened) { copy(place = 0) })).isTrue()
        assertThat(runCatching { backups().restore(damaged.getValue("a move after the end")) }.isFailure).isTrue()
        assertThat(backups().backup("0.50.0").lattice).isEqualTo(copy.lattice)
    }

    @Test
    fun `a phone with games under way alone has something to lose, one only opened has not`() = runTest {
        val target = games().dailyGame(GameKind.TARGET, Level.BASE, first)
        val classic = slideGames().classic()
        // Opened and never played, a game still waits: it comes again.
        assertThat(backups().contents.first()).isEqualTo(DataContents(0, 0, 0))
        assertThat(backups().contents.first().nothingToLose).isTrue()
        games().save(target, state(target).oneMove())
        slideGames().save(classic, checkNotNull(slideGames().load(classic)).state.corner())
        val guided = games().guidedGame()
        games().save(guided, state(guided).oneMove())
        val held = backups().contents.first()
        assertThat(held).isEqualTo(DataContents(0, 0, 0, underWay = 3))
        assertThat(held.empty).isTrue()
        assertThat(held.nothingToLose).isFalse()
        assertThat(backups().contentsOf(backups().backup("0.40.0"))).isEqualTo(held)
    }

    @Test
    fun `every Slide game that cannot be a phone's is refused`() = runTest {
        aPhone()
        val copy = backups().backup("0.40.0")
        val make = copy.slide.first { it.mode == "day" && it.practice == 0 }
        val problem = copy.slide.first { it.mode == "problem" && it.status == "won" }
        val board = copy.slide.first { it.mode == "quotients" && it.status == "lost" }
        val left = copy.slide.first { it.left }
        val ended = copy.slide.first { it.mode == "classic" && it.status == "ended" }
        val classic = copy.slide.first { it.mode == "classic" && it.status == "playing" }

        fun with(game: BackupSlide, change: BackupSlide.() -> BackupSlide): Backup =
            copy.copy(slide = copy.slide.map { if (it == game) it.change() else it })

        val way = checkNotNull(problem.way)
        val damaged = mapOf(
            "a push after the end" to with(problem) { copy(pushes = pushes + "l") },
            "a push that is none" to with(classic) { copy(pushes = "x") },
            "pushes that do not lead to the status" to with(make) { copy(pushes = pushes.dropLast(1)) },
            "a score its pushes do not make" to with(ended) { copy(score = score + 4) },
            "a highest tile its pushes do not make" to with(ended) { copy(top = 512) },
            "another seed's pushes" to with(make) { copy(seed = checkNotNull(seed) + 1) },
            "a Problem whose way does not make its goal in the fewest" to
                with(left) { copy(way = "l".repeat(checkNotNull(fewest))) },
            "a Problem whose goal is another" to with(problem) { copy(goal = checkNotNull(goal) * 2) },
            "a Problem won past its pushes" to with(problem) { copy(fewest = way.length - 1, way = way.dropLast(1)) },
            "a tile no level gives" to
                with(left) { copy(board = checkNotNull(this.board).map { if (it == 2) 3 else it }) },
            "a board of fifteen cells" to with(board) { copy(board = checkNotNull(this.board).drop(1)) },
            "a Problem without its tiles to come" to with(problem) { copy(queue = null) },
            "a board with a seed" to with(board) { copy(seed = 1) },
            "a classic without its seed" to with(classic) { copy(seed = null) },
            "a classic at a level" to with(classic) { copy(level = 1) },
            "a Problem at no level" to with(problem) { copy(level = 0) },
            "a classic of a day" to with(classic) { copy(dailyDate = "2026-12-20") },
            "Make the 256 of no day" to with(make) { copy(dailyDate = null) },
            "a classic won" to with(ended) { copy(status = "won") },
            "a day's left" to with(board) { copy(left = true) },
            "a mode unknown" to with(classic) { copy(mode = "signs") },
            "a day's counted game twice" to copy.copy(slide = copy.slide + problem),
            "a practice of a day not over" to
                with(make) {
                    copy(status = "playing", pushes = "", score = 0, top = startTop(this), finishedAtMillis = null)
                },
            "a practice of a day never played" to copy.copy(slide = copy.slide - make),
            "a practice of no day" to with(left) { copy(practice = 1) },
            "two free Problems under way" to copy.copy(slide = copy.slide + copy.slide.first { free(it) }),
            "two classics under way" to copy.copy(slide = copy.slide + classic),
            "a day after the file's" to with(problem) { copy(dailyDate = "2026-12-22") },
            "a day before the first" to with(problem) { copy(dailyDate = "2026-12-17") },
            "an end without its instant" to with(ended) { copy(finishedAtMillis = null) },
            "an instant without an end" to with(classic) { copy(finishedAtMillis = 1) },
        )
        for ((what, backup) in damaged) {
            assertWithMessage("$what changes the copy").that(backup).isNotEqualTo(copy)
            assertWithMessage(what).that(backups().fits(backup)).isFalse()
        }
        assertThat(backups().fits(copy)).isTrue()
        // The pushes of a day's Problem are its own whatever the files give now: another place still fits.
        assertThat(backups().fits(with(problem) { copy(puzzle = 0) })).isTrue()
        assertThat(runCatching { backups().restore(damaged.getValue("two classics under way")) }.isFailure).isTrue()
        assertThat(backups().backup("0.40.0").slide).isEqualTo(copy.slide)
    }

    private fun free(game: BackupSlide) = game.mode == "problem" && game.dailyDate == null && game.status == "playing"

    /** The highest tile Make the 256 starts on. */
    private fun startTop(game: BackupSlide): Int =
        Slide.start(SlideGames.day(LocalDate.parse(checkNotNull(game.dailyDate)))).top

    @Test
    fun `every copy whose games cannot be a phone's is refused, and nothing is changed`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val target = copy.games.first { it.kind == "target" && it.level == 1 }
        val riddle = copy.games.first { it.kind == "riddle" && it.level == 1 && it.practice == 0 }
        val freeUnder = copy.games.first { it.mode == "free" && it.status == "playing" }

        fun with(vararg change: Pair<BackupGame, BackupGame>): Backup =
            copy.copy(games = copy.games.map { game -> change.firstOrNull { it.first == game }?.second ?: game })

        val damaged = mapOf(
            "a move that cannot be its own" to with(target to target.copy(steps = listOf(BackupStep(2, "*", 9)))),
            "a move after the end" to with(target to target.copy(steps = target.steps + BackupStep(0, "+", 1))),
            "a status the moves do not lead to" to with(riddle to riddle.copy(status = "lost")),
            "a Target with seven numbers" to with(target to target.copy(numbers = listOf(1, 2, 3, 4, 5, 6, 7))),
            "a Riddle with a clue untrue" to with(riddle to riddle.copy(clues = riddle.clues.orEmpty() + "multiple:7")),
            "a clue unknown" to with(riddle to riddle.copy(clues = listOf("runes"))),
            "a kind unknown" to with(target to target.copy(kind = "factors")),
            "two counted games of one day" to copy.copy(games = copy.games + riddle),
            "a practice before its day's game is over" to with(
                riddle to riddle.copy(status = "playing", finishedAtMillis = null, attempts = emptyList()),
            ),
            "two free games under way of one kind" to copy.copy(
                games =
                copy.games +
                    freeUnder.copy(level = 2, numbers = listOf(1, 2, 3, 4, 10), number = 50, steps = emptyList()),
            ),
            "a daily of a date after the file's" to with(riddle to riddle.copy(dailyDate = "2026-12-22")),
            "a daily before the first" to with(riddle to riddle.copy(dailyDate = "2026-12-17")),
            "an end without its instant" to with(target to target.copy(finishedAtMillis = null)),
            "a milestone unknown" to copy.copy(milestones = copy.milestones + BackupMilestone("a_hundred_numbers", 0)),
            "a milestone twice" to copy.copy(milestones = copy.milestones + copy.milestones),
        )
        for ((what, backup) in damaged) {
            assertWithMessage(what).that(backups().fits(backup)).isFalse()
        }
        // The one that fits fits; and a restore asked of one that does not changes nothing.
        assertThat(backups().fits(copy)).isTrue()
        val before = backups().backup("0.20.0")
        val refused = runCatching { backups().restore(damaged.getValue("a move after the end")) }
        assertThat(refused.exceptionOrNull()).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(backups().backup("0.20.0").copy(exportedAtMillis = 0)).isEqualTo(before.copy(exportedAtMillis = 0))
        assertThat(ProgressRepository(database).milestones.first().keys)
            .containsExactly(Milestone.BOTH_IN_A_DAY, Milestone.TILE_256, Milestone.PERFECT_SHOT)
    }

    @Test
    fun `a copy's choices a later version wrote are read as their defaults`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val later = copy.copy(settings = copy.settings.copy(theme = "sepia", levels = mapOf("riddle" to "master")))
        backups().restore(later)
        val current = settings.current()
        assertThat(current.themeMode).isEqualTo(ThemeMode.SYSTEM)
        assertThat(current.palette).isEqualTo(AppPalette.PAPER)
        assertThat(current.level(GameKind.RIDDLE)).isEqualTo(Level.INTERMEDIATE)
    }
}
