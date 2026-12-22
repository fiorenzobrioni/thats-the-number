package com.callbackdev.thatsthenumber.feature.progress

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.StatisticsRow
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The progress page's model through the real engines and Room (PLANNING.md §4.8, §7.17, §11 Phase
 * 2 step 7): a game played to its end is in the statistics and the streaks at once, a milestone it
 * unlocks is kept with its day, a practice changes nothing, and the game and level looked at are
 * kept in the page's saved state.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class ProgressViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-19T21:30").atZone(rome).toInstant(), rome)
    private lateinit var database: ThatsTheNumberDatabase

    @get:Rule val folder = TemporaryFolder()
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        // The database answers on the thread that asks, so each call's state is there when it returns.
        Dispatchers.setMain(Dispatchers.Unconfined)
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
    }

    @After
    fun close() {
        database.close()
        settingsScope.cancel()
        Dispatchers.resetMain()
    }

    private val games by lazy { GameRepository(database) { DailyCalendar(clock) } }

    private val slides by lazy { SlideRepository(database) { DailyCalendar(clock) } }

    private val lattices by lazy { LatticeRepository(database) { DailyCalendar(clock) } }

    private fun page(saved: SavedStateHandle = SavedStateHandle()) = ProgressViewModel(
        DayTicker { DailyCalendar(clock) },
        ProgressRepository(database),
        slides,
        lattices,
        settings,
        { DailyCalendar(clock) },
        saved,
    )

    private fun ProgressViewModel.await(until: (ProgressUiState) -> Boolean = { true }): ProgressUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun state(id: Long): GameState = checkNotNull(runBlocking { games.load(id) }).state

    private fun move(id: Long, move: (GameState) -> GameState) = runBlocking { games.save(id, move(state(id))) }

    /** Target's next step along a shortest way from the table as it stands. */
    private fun step(target: TargetState): GameState {
        val rules = Target.rules(target.setup)
        val way =
            checkNotNull(Solver.shortest(target.table, target.puzzle.target, target.table.size - 1, rules.operations))
        val next = way.first()
        val larger = target.table.indexOf(next.larger)
        val smaller = target.table.indices.first { it != larger && target.table[it] == next.smaller }
        return (Target.play(target, TargetStep(larger, next.operation, smaller)) as TargetPlay.Accepted).state
    }

    /** [id] played to its end: won along a shortest way or at once, or missed. */
    private fun playOut(id: Long, won: Boolean) {
        while (state(id).status == GameStatus.PLAYING) {
            move(id) {
                when (it) {
                    is TargetState -> if (won) step(it) else Target.giveUp(it)

                    is RiddleState -> {
                        val x = if (won) it.puzzle.number else Riddle.bounds(it).first { n -> n != it.puzzle.number }
                        (Riddle.play(it, x) as RiddlePlay.Accepted).state
                    }
                }
            }
        }
    }

    private fun daily(kind: GameKind, date: LocalDate, won: Boolean, level: Level = Level.INTERMEDIATE) =
        playOut(runBlocking { games.dailyGame(kind, level, date) }, won)

    @Test
    fun `a game played to its end is counted at once, and a milestone it unlocks is kept with its day`() {
        val today = first.plusDays(1)
        val progress = page()
        val empty = progress.await()
        assertThat(empty.nothingPlayed).isTrue()
        assertThat(empty.reached).isEqualTo(0)
        daily(GameKind.TARGET, today, won = true)
        val one = progress.await { !it.nothingPlayed }
        assertThat(one.daily.statistics.played).isEqualTo(1)
        assertThat(one.daily.statistics.shortest).isEqualTo(1)
        assertThat(one.daily.rows.single { it.latest }.count).isEqualTo(1)
        assertThat(one.streaks.first()).isEqualTo(StreakUi(GameKind.TARGET, current = 1, longest = 1))
        // Today's Riddle won too: both in a day, reached today.
        daily(GameKind.RIDDLE, today, won = true)
        val both = progress.await { it.reached == 1 }
        val milestone = both.milestones.single { it.reached }
        assertThat(milestone.milestone).isEqualTo(Milestone.BOTH_IN_A_DAY)
        assertThat(milestone.reachedOn).isEqualTo(today)
        // Yesterday's Target caught up today is played and counted, but never in the streak.
        daily(GameKind.TARGET, first, won = true)
        val caughtUp = progress.await { it.daily.statistics.played == 2 }
        assertThat(caughtUp.streaks.first()).isEqualTo(StreakUi(GameKind.TARGET, current = 1, longest = 1))
        assertThat(caughtUp.daily.statistics.dailies).isEqualTo(2)
    }

    @Test
    fun `a Target given up is not found, and a practice changes nothing`() {
        daily(GameKind.TARGET, first, won = false)
        val progress = page()
        val lost = progress.await { !it.nothingPlayed }
        assertThat(lost.daily.statistics.played).isEqualTo(1)
        assertThat(lost.daily.statistics.won).isEqualTo(0)
        assertThat(lost.daily.rows.single { it.latest }.row).isEqualTo(StatisticsRow.NotFound)
        // The same day played again as a practice, and won: nothing on the page moves.
        playOut(runBlocking { games.practiceGame(GameKind.TARGET, Level.INTERMEDIATE, first) }, won = true)
        assertThat(progress.await().daily.statistics).isEqualTo(lost.daily.statistics)
    }

    @Test
    fun `the page opens at the player's level, and the game and level chosen come back with its saved state`() {
        runBlocking { settings.setLevel(GameKind.TARGET, Level.ADVANCED) }
        daily(GameKind.TARGET, first, won = true, level = Level.ADVANCED)
        val saved = SavedStateHandle()
        val progress = page(saved)
        val opened = progress.await { it.daily.statistics.played == 1 }
        assertThat(opened.game).isEqualTo(ProgressGame.TARGET)
        assertThat(opened.shown.level).isEqualTo(Level.ADVANCED)
        progress.showGame(ProgressGame.RIDDLE)
        // The Riddle at its own level, the player's, until a level is chosen.
        assertThat(progress.await { it.game == ProgressGame.RIDDLE }.shown.level).isEqualTo(Level.INTERMEDIATE)
        progress.showLevel(Level.BASE)
        assertThat(progress.await { it.shown.level == Level.BASE }.shown.empty).isTrue()
        // The page the system took away, made again on the same saved state.
        val again = page(saved).await()
        assertThat(again.game).isEqualTo(ProgressGame.RIDDLE)
        assertThat(again.shown.level).isEqualTo(Level.BASE)
    }

    @Test
    fun `a Slide game is counted as it ends, its mode and level kept with the page`() {
        val saved = SavedStateHandle()
        val progress = page(saved)
        assertThat(progress.await().nothingPlayed).isTrue()
        val id = checkNotNull(runBlocking { slides.problem(Level.ADVANCED, first.plusDays(1)) })
        val start = checkNotNull(runBlocking { slides.load(id) }).state
        val won = start.setup.way.orEmpty().fold(start) { game, push ->
            (Slide.push(game, push) as SlidePlay.Moved).state
        }
        runBlocking { slides.save(id, won) }
        // An advanced Problem in its fewest is Perfect shot too.
        val counted = progress.await { !it.nothingPlayed && it.reached == 1 }
        assertThat(counted.milestones.single { it.reached }.milestone).isEqualTo(Milestone.PERFECT_SHOT)
        // The page still opens on Target, which has nothing played.
        assertThat(counted.game).isEqualTo(ProgressGame.TARGET)
        progress.showGame(ProgressGame.SLIDE)
        assertThat(progress.await { it.game == ProgressGame.SLIDE }.slide.mode).isEqualTo(SlideMode.CLASSIC)
        progress.showMode(SlideMode.PROBLEM)
        assertThat(progress.await { it.slide.mode == SlideMode.PROBLEM }.shown.level).isEqualTo(Level.INTERMEDIATE)
        progress.showLevel(Level.ADVANCED)
        val problems = progress.await { it.shown.level == Level.ADVANCED }.slide
        assertThat(problems.rows.single { it.latest })
            .isEqualTo(SlideRowUi(SlideRow.Puzzle(PuzzleRow.IN_FEWEST), 1, latest = true))
        val again = page(saved).await()
        assertThat(again.shown).isEqualTo(problems)
    }

    /** The grid [id] filled with its solution, cell by cell. */
    private fun solve(id: Long) {
        val start = checkNotNull(runBlocking { lattices.load(id) }).state
        val whole = start.grid.solution.indices.filter { it !in start.grid.given }.fold(start) { game, cell ->
            (Lattice.play(game, LatticeMove.Put(cell, start.grid.solution[cell])) as LatticePlay.Moved).state
        }
        runBlocking { lattices.save(id, whole) }
    }

    @Test
    fun `a grid is counted once solved, never under way nor as a practice, and the Lattice kept with the page`() {
        val saved = SavedStateHandle()
        val progress = page(saved)
        assertThat(progress.await().nothingPlayed).isTrue()
        val under = checkNotNull(runBlocking { lattices.grid(6, Level.BASE, 3) })
        val begun = checkNotNull(runBlocking { lattices.load(under) }).state
        val open = begun.grid.solution.indices.first { it !in begun.grid.given }
        val put = Lattice.play(begun, LatticeMove.Put(open, begun.grid.solution[open])) as LatticePlay.Moved
        runBlocking { lattices.save(under, put.state) }
        assertThat(progress.await().nothingPlayed).isTrue()

        solve(checkNotNull(runBlocking { lattices.grid(8, Level.BASE, 0) }))
        assertThat(progress.await { !it.nothingPlayed }.game).isEqualTo(ProgressGame.TARGET)
        progress.showGame(ProgressGame.LATTICE)
        val shown = progress.await { it.game == ProgressGame.LATTICE }
        assertThat(shown.lattice.records.solved).isEqualTo(1)
        assertThat(shown.lattice.records.withoutHelp).isEqualTo(1)
        assertThat(shown.lattice.rows.single { it.latest }).isEqualTo(LatticeRowUi(8, 1, 20, latest = true))
        assertThat(shown.milestones.single { it.milestone == Milestone.EVERY_SHAPE }.nearness).isEqualTo(Nearness(1, 7))

        solve(checkNotNull(runBlocking { lattices.practice(8, Level.BASE, 0) }))
        assertThat(page(saved).await().shown).isEqualTo(shown.shown)
    }

    @Test
    fun `a grid of each number brings Every shape, reached on its day`() {
        LatticeLadder.NUMBERS.forEach { solve(checkNotNull(runBlocking { lattices.grid(it, Level.BASE, 0) })) }
        val reached = page().await { it.reached == 1 }.milestones.single { it.reached }
        assertThat(reached.milestone).isEqualTo(Milestone.EVERY_SHAPE)
        assertThat(reached.reachedOn).isEqualTo(first.plusDays(1))
    }
}
