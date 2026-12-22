package com.callbackdev.thatsthenumber.feature.home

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
import com.callbackdev.thatsthenumber.core.domain.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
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
import java.time.YearMonth
import java.time.ZoneId

/**
 * The start page's model through the real engines, Room and the settings' file (PLANNING.md §7.11,
 * §7.12, §11 Phase 1 step 6): today's two rows as their games are played, the streaks, the calendar
 * turned and a day opened, free play, and midnight passing with the page open.
 *
 * Phase 1's acceptance from the start page lives here too: today's Target and Riddle at each level
 * opened from the start page, played, left in the middle and taken up again; a missed day caught up
 * without mending the streak; a day won at one level and lost at another counting; a free game of
 * each kind at each level played to its end. The game pages' part is played through the engines and
 * the repository, as their models play it (`:feature:game` tests those models).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class HomeViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)

    @Volatile private var clock: Clock = at("2026-12-18T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    @get:Rule val folder = TemporaryFolder()
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    private fun at(text: String): Clock = Clock.fixed(LocalDateTime.parse(text).atZone(rome).toInstant(), rome)

    @Before
    fun open() {
        // The model's flows run where they are fed, and the database answers on the thread that
        // asks, so each call's state is there when it returns.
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

    private fun page(saved: SavedStateHandle = SavedStateHandle()) = HomeViewModel(
        DayTicker { DailyCalendar(clock) },
        games,
        slides,
        lattices,
        settings,
        ProgressRepository(database),
        saved,
    )

    private fun HomeViewModel.await(until: (HomeUiState) -> Boolean = { true }): HomeUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun HomeUiState.row(kind: GameKind): DayRowUi = checkNotNull(today).rows.single { it.kind == kind }

    /** What a touch opened, once the repository has answered: its kind and its id. */
    private fun opened(touch: ((GameKind, Long) -> Unit) -> Unit): Long = runBlocking {
        val id = CompletableDeferred<Long>()
        touch { _, it -> id.complete(it) }
        withTimeout(10_000) { id.await() }
    }

    private fun HomeViewModel.daily(kind: GameKind, level: Level, date: LocalDate = first): Long =
        opened { openDaily(kind, level, date, it) }

    private fun state(id: Long): GameState = checkNotNull(runBlocking { games.load(id) }).state

    /** Game [id] played on by [move] once, as its page plays and saves it. */
    private fun move(id: Long, move: (GameState) -> GameState) = runBlocking { games.save(id, move(state(id))) }

    /** Target's next step along a shortest way from the table as it stands. */
    private fun step(state: GameState): GameState {
        val target = state as TargetState
        val way = checkNotNull(
            Solver.shortest(
                target.table,
                target.puzzle.target,
                target.table.size - 1,
                Target.rules(target.setup).operations,
            ),
        )
        val next = way.first()
        val larger = target.table.indexOf(next.larger)
        val smaller = target.table.indices.first { it != larger && target.table[it] == next.smaller }
        return (Target.play(target, TargetStep(larger, next.operation, smaller)) as TargetPlay.Accepted).state
    }

    /** A Riddle's number missed: the first still standing that is not the one hidden. */
    private fun miss(state: GameState): GameState {
        val riddle = state as RiddleState
        val x = Riddle.bounds(riddle).first { it != riddle.puzzle.number && it !in riddle.attempts }
        return (Riddle.play(riddle, x) as RiddlePlay.Accepted).state
    }

    /** One move of [id] that does not end it: a step, or a number missed. */
    private fun oneMove(id: Long) = move(id) { if (it is TargetState) step(it) else miss(it) }

    /** Game [id] played on to its win. */
    private fun win(id: Long) {
        while (state(id).status == GameStatus.PLAYING) {
            move(id) {
                when (it) {
                    is TargetState -> step(it)
                    is RiddleState -> (Riddle.play(it, it.puzzle.number) as RiddlePlay.Accepted).state
                }
            }
        }
    }

    /** Game [id] played on to its loss: Target given up, the Riddle's attempts spent. */
    private fun lose(id: Long) {
        while (state(id).status == GameStatus.PLAYING) {
            move(id) { if (it is TargetState) Target.giveUp(it) else miss(it) }
        }
    }

    @Test
    fun `the first daily's date has its two games to play`() {
        val page = page().await()
        assertThat(page.date).isEqualTo(first)
        val today = checkNotNull(page.today)
        assertThat(today.number).isEqualTo(1)
        assertThat(today.rows.map { it.kind }).containsExactly(GameKind.TARGET, GameKind.RIDDLE).inOrder()
        assertThat(today.rows.map { it.level }.distinct()).containsExactly(Level.INTERMEDIATE)
        assertThat(today.rows.map { it.result }.distinct()).containsExactly(DayResult.NOT_PLAYED)
        assertThat(today.next?.kind).isEqualTo(GameKind.TARGET)
        assertThat(page.streaks).containsExactly(0, 0)
        assertThat(page.month.month).isEqualTo(YearMonth.of(2026, 12))
        assertThat(page.free.first).isEqualTo(GameKind.TARGET)
        assertThat(page.free.underWay).isEmpty()
    }

    @Test
    fun `the Notebook's card comes with the first number met, and shows the number met last`() {
        val start = page()
        assertThat(start.await().notebook).isNull()
        val riddle = start.daily(GameKind.RIDDLE, Level.INTERMEDIATE)
        oneMove(riddle)
        // A game under way leaves nothing in the notebook.
        assertThat(start.await { it.row(GameKind.RIDDLE).moves == 1 }.notebook).isNull()
        win(riddle)
        val hidden = (state(riddle) as RiddleState).puzzle.number
        val card = checkNotNull(start.await { it.notebook != null }.notebook)
        assertThat(card).isEqualTo(NotebookCardUi(1, hidden, NumberStanding.FOUND))
        val target = start.daily(GameKind.TARGET, Level.INTERMEDIATE)
        lose(target)
        val made = (state(target) as TargetState).puzzle.target
        val after = checkNotNull(start.await { it.notebook?.latest == made }.notebook)
        assertThat(after.standing).isEqualTo(NumberStanding.MISSED)
        assertThat(after.size).isEqualTo(if (made == hidden) 1 else 2)
    }

    @Test
    fun `the day before the first daily has no card, and a later day has its own number`() {
        clock = at("2026-12-17T12:00")
        val before = page().await()
        assertThat(before.today).isNull()
        assertThat(before.month.days.none { it.playable }).isTrue()
        clock = at("2026-12-20T08:00")
        assertThat(page().await().today?.number).isEqualTo(3)
    }

    @Test
    fun `each game at each level played from the start page, left in the middle and taken up again`() {
        // Phase 1's acceptance (PLANNING.md §11): six games through the model, Room and the engines.
        val start = page()
        start.await()
        for (level in Level.entries) {
            for (kind in GameKind.entries) start.setLevel(kind, level)
            start.await { s -> s.today?.rows?.all { it.level == level } == true }
            for (kind in GameKind.entries) {
                val id = start.daily(kind, level)
                assertThat(state(id).setup.level).isEqualTo(level)
                assertThat(state(id).setup.dailyNumber).isEqualTo(1)
                oneMove(id)
                // Left in the middle: the row says it is under way, and the button takes it up.
                val under = start.await { it.row(kind).result == DayResult.UNDER_WAY }
                assertThat(under.row(kind).moves).isEqualTo(1)
                assertThat(under.today?.next?.kind).isEqualTo(kind)
                // The same row opens the same game, with its move.
                assertThat(start.daily(kind, level)).isEqualTo(id)
                assertThat(state(id).moves).isEqualTo(1)
                win(id)
                assertThat(start.await { it.row(kind).result == DayResult.WON }.row(kind).level).isEqualTo(level)
            }
            assertThat(start.await().today?.next).isNull()
        }
        val over = start.await()
        assertThat(over.streaks).containsExactly(1, 1)
        // Six games won, the calendar's day one result a game.
        assertThat(over.month.won).isEqualTo(2)
        assertThat(over.month.days.single { it.date == first }.games.map { it.result })
            .containsExactly(DayResult.WON, DayResult.WON)
    }

    @Test
    fun `a Riddle under way says its attempts, and a Target won with help says so`() {
        val start = page()
        val riddle = start.daily(GameKind.RIDDLE, Level.INTERMEDIATE)
        oneMove(riddle)
        oneMove(riddle)
        val row = start.await { it.row(GameKind.RIDDLE).moves == 2 }.row(GameKind.RIDDLE)
        assertThat(row.result).isEqualTo(DayResult.UNDER_WAY)
        assertThat(row.attempts).isEqualTo(5)
        val target = start.daily(GameKind.TARGET, Level.INTERMEDIATE)
        move(target) { Target.help(it as TargetState).first }
        win(target)
        assertThat(start.await { it.row(GameKind.TARGET).result == DayResult.WON }.row(GameKind.TARGET).helped)
            .isTrue()
    }

    @Test
    fun `the Lattice's card follows its ladder`() {
        val start = page()
        assertThat(start.await().lattice).isEqualTo(LatticeCardUi(0, 780, null))
        val id = runBlocking { lattices.grid(12, Level.INTERMEDIATE, 6) }
        val state = runBlocking { checkNotNull(lattices.load(id)).state }
        fun put(state: LatticeState, cell: Int) =
            (Lattice.play(state, LatticeMove.Put(cell, state.grid.solution[cell])) as LatticePlay.Moved).state
        val open = state.numbers.indices.filter { state.numbers[it] == 0 }
        runBlocking { lattices.save(id, put(state, open.first())) }
        assertThat(start.await { it.lattice.underWay != null }.lattice.underWay)
            .isEqualTo(LatticeSpot(12, Level.INTERMEDIATE, 6))
        runBlocking { lattices.save(id, open.fold(state, ::put)) }
        assertThat(start.await { it.lattice.solved == 1 }.lattice).isEqualTo(LatticeCardUi(1, 780, null))
    }

    @Test
    fun `a game opened and not played is still to play`() {
        val start = page()
        val id = start.daily(GameKind.RIDDLE, Level.INTERMEDIATE)
        assertThat(state(id).moves).isEqualTo(0)
        assertThat(start.await().row(GameKind.RIDDLE).result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(start.await().today?.next?.kind).isEqualTo(GameKind.TARGET)
    }

    @Test
    fun `a game begun before midnight is opened from its own day's page`() {
        clock = at("2026-12-18T23:59")
        val start = page()
        val shown = start.await()
        // Midnight passes with the page still showing the 18th: the touch opens the 18th's game.
        clock = at("2026-12-19T00:00")
        val id = start.daily(GameKind.TARGET, Level.INTERMEDIATE, shown.date)
        assertThat(state(id).setup.dailyNumber).isEqualTo(1)
    }

    @Test
    fun `midnight passes with the page open, and the page is the new day's`() {
        clock = at("2026-12-18T23:59:59")
        val start = page()
        assertThat(start.await().today?.number).isEqualTo(1)
        win(start.daily(GameKind.TARGET, Level.INTERMEDIATE))
        assertThat(start.await { it.row(GameKind.TARGET).result == DayResult.WON }.streaks)
            .containsExactly(1, 0)
            .inOrder()

        // The ticker waits until midnight, reads the clock again, and the page follows.
        clock = at("2026-12-19T00:00:01")
        val after = start.await { it.date == first.plusDays(1) }
        assertThat(after.today?.number).isEqualTo(2)
        assertThat(checkNotNull(after.today).rows.map { it.result }.distinct()).containsExactly(DayResult.NOT_PLAYED)
        // Yesterday's win keeps its streak standing, to be kept going today.
        assertThat(after.streaks).containsExactly(1, 0).inOrder()
        assertThat(after.keepGoing).isTrue()
        val days = after.month.days.associateBy { it.date }
        assertThat(days.getValue(first.plusDays(1)).place).isEqualTo(DayPlace.TODAY)
        assertThat(days.getValue(first).games.first().result).isEqualTo(DayResult.WON)
    }

    @Test
    fun `a day won at one level and lost at another counts`() {
        // Phase 1's acceptance (PLANNING.md §11, Open 38).
        val start = page()
        lose(start.daily(GameKind.RIDDLE, Level.INTERMEDIATE))
        val lost = start.await { it.row(GameKind.RIDDLE).result == DayResult.LOST }
        // One level lost, two to play: no streak yet, none ended.
        assertThat(lost.streaks).containsExactly(0, 0)
        win(start.daily(GameKind.RIDDLE, Level.BASE))
        val won = start.await { it.streaks[1] == 1 }
        // The row stands at the player's level, lost; the day, and the calendar, are won.
        assertThat(won.row(GameKind.RIDDLE).result).isEqualTo(DayResult.LOST)
        assertThat(won.month.days.single { it.date == first }.games[1].result).isEqualTo(DayResult.WON)
        assertThat(won.keepGoing).isFalse()
    }

    @Test
    fun `a missed day caught up from the calendar does not mend the streak`() {
        // Phase 1's acceptance (PLANNING.md §11): the day before yesterday missed, yesterday caught
        // up and won, today won: a streak of one.
        val today = first.plusDays(2)
        val start = page()
        lose(start.daily(GameKind.TARGET, Level.INTERMEDIATE))
        assertThat(start.await { it.row(GameKind.TARGET).result == DayResult.LOST }.streaks[0]).isEqualTo(0)

        clock = at("2026-12-20T09:00")
        val later = page()
        later.await { it.date == today }
        later.toggleDay(first.plusDays(1))
        win(later.daily(GameKind.TARGET, Level.INTERMEDIATE, first.plusDays(1)))
        win(later.daily(GameKind.TARGET, Level.INTERMEDIATE, today))
        val page = later.await {
            it.row(GameKind.TARGET).result == DayResult.WON &&
                it.opened?.rows?.first()?.result == DayResult.WON
        }
        assertThat(page.streaks[0]).isEqualTo(1)
        val yesterday = checkNotNull(page.opened).rows.first()
        assertThat(yesterday.caughtUp).isTrue()
        assertThat(yesterday.action).isEqualTo(DayAction.SEE)
        val caught = page.month.days.single { it.date == first.plusDays(1) }.games.first()
        assertThat(caught.caughtUp).isTrue()
        assertThat(page.month.caughtUp).isEqualTo(1)
        assertThat(page.month.days.single { it.date == first }.games.first().result).isEqualTo(DayResult.LOST)
    }

    @Test
    fun `the calendar turns, a day opens and closes, and both are kept`() {
        clock = at("2027-01-03T10:00")
        val saved = SavedStateHandle()
        val start = page(saved)
        assertThat(start.await().month.month).isEqualTo(YearMonth.of(2027, 1))
        assertThat(start.await().month.next).isNull()

        start.showMonth(YearMonth.of(2026, 12))
        val december = start.await { it.month.month == YearMonth.of(2026, 12) }
        assertThat(december.month.previous).isNull()
        assertThat(december.month.next).isEqualTo(YearMonth.of(2027, 1))

        // A day opened shows its two rows, each to play from the archive.
        start.toggleDay(first)
        val opened = checkNotNull(start.await { it.opened != null }.opened)
        assertThat(opened.date).isEqualTo(first)
        assertThat(opened.number).isEqualTo(1)
        assertThat(opened.rows.map { it.action }.distinct()).containsExactly(DayAction.PLAY)
        assertThat(opened.rows.none { it.today }).isTrue()

        // A move played: the day's row says how it stands, and what a touch does now.
        oneMove(start.daily(GameKind.TARGET, Level.INTERMEDIATE, first))
        val playing = checkNotNull(start.await { it.opened?.rows?.first()?.result == DayResult.UNDER_WAY }.opened)
        assertThat(playing.rows.first().action).isEqualTo(DayAction.TAKE_UP)
        assertThat(playing.rows.first().caughtUp).isTrue()

        // A page taken away by the system comes back on the same month and day.
        assertThat(page(saved).await().opened?.date).isEqualTo(first)

        // Touched again, the day closes; another month closes it too.
        start.toggleDay(first)
        assertThat(start.await { it.opened == null }.opened).isNull()
        start.toggleDay(first.plusDays(1))
        start.await { it.opened != null }
        start.showMonth(YearMonth.of(2027, 1))
        assertThat(start.await { it.month.month == YearMonth.of(2027, 1) }.opened).isNull()

        // A day ahead is never opened.
        start.toggleDay(LocalDate.of(2027, 1, 20))
        assertThat(start.await().opened).isNull()
    }

    @Test
    fun `a free game is drawn, taken up, and asked over before a new one`() {
        val start = page()
        start.setLevel(GameKind.RIDDLE, Level.BASE)
        start.await { it.free.level(GameKind.RIDDLE) == Level.BASE }

        // Play: drawn at the level set; never played, it is not shown as under way.
        val drawn = opened { start.newFree(GameKind.RIDDLE, it, onAsk = { _, _ -> error("nothing to ask over") }) }
        val setup = state(drawn).setup
        assertThat(setup.mode).isEqualTo(GameMode.FREE)
        assertThat(setup.level).isEqualTo(Level.BASE)
        assertThat(start.await().free.underWay).isEmpty()

        // A number missed: under way, at Base, 1 of 5; free play shows the Riddle first.
        oneMove(drawn)
        val playing = start.await { GameKind.RIDDLE in it.free.underWay }
        assertThat(playing.free.underWay.getValue(GameKind.RIDDLE)).isEqualTo(FreeUnderWayUi(Level.BASE, 1, 5))
        assertThat(playing.free.first).isEqualTo(GameKind.RIDDLE)

        // Taken up, it is the same game, even at another level; a new one asks over it first.
        start.setLevel(GameKind.RIDDLE, Level.ADVANCED)
        start.await { it.free.level(GameKind.RIDDLE) == Level.ADVANCED }
        assertThat(opened { start.takeUpFree(GameKind.RIDDLE, it) }).isEqualTo(drawn)
        assertThat(opened { start.newFree(GameKind.RIDDLE, onOpened = { _, _ -> error("asked first") }, onAsk = it) })
            .isEqualTo(drawn)
        // A free game is no day's: the calendar and the streaks never see it.
        assertThat(start.await().month.underWay).isEqualTo(0)
    }

    @Test
    fun `free play shows first the kind played last`() {
        val start = page()
        val id = opened { start.newFree(GameKind.RIDDLE, it, onAsk = { _, _ -> error("nothing to ask over") }) }
        win(id)
        assertThat(state(id).status).isEqualTo(GameStatus.WON)
        assertThat(start.await { it.free.first == GameKind.RIDDLE }.free.underWay).isEmpty()
    }

    @Test
    fun `a free game of each kind at each level, played to its end from the start page`() {
        // Phase 1's acceptance (PLANNING.md §11): six games through the model and Room.
        val start = page()
        start.await()
        for (kind in GameKind.entries) {
            for (level in Level.entries) {
                start.setLevel(kind, level)
                start.await { it.free.level(kind) == level }
                val id = opened { start.newFree(kind, it, onAsk = { _, _ -> error("nothing to ask over") }) }
                val setup = state(id).setup
                assertThat(setup.kind).isEqualTo(kind)
                assertThat(setup.level).isEqualTo(level)
                assertThat(setup.mode).isEqualTo(GameMode.FREE)
                oneMove(id)
                win(id)
                assertThat(state(id).status).isEqualTo(GameStatus.WON)
                assertThat(
                    start.await {
                        it.free.first == kind && it.free.underWay.isEmpty()
                    }.free.first,
                ).isEqualTo(kind)
            }
        }
        val page = start.await()
        assertThat(page.streaks).containsExactly(0, 0)
        assertThat(page.month.won).isEqualTo(0)
    }
}
