package com.callbackdev.thatsthenumber.feature.notebook

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The Notebook's model through the real engines and Room (PLANNING.md §4.14, §7.16, §11 Phase 2
 * step 6): a game played to its end is in the notebook at once, the page opens on the number met
 * last, a number touched, a hundred turned, a lens chosen and a number looked for, all kept in the
 * page's saved state.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class NotebookViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-24T21:30").atZone(rome).toInstant(), rome)
    private lateinit var database: ThatsTheNumberDatabase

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
        Dispatchers.resetMain()
    }

    private val games by lazy { GameRepository(database) { DailyCalendar(clock) } }

    private val lattices by lazy { LatticeRepository(database) { DailyCalendar(clock) } }

    private fun page(saved: SavedStateHandle = SavedStateHandle()) =
        NotebookViewModel(ProgressRepository(database), lattices, saved)

    private fun NotebookViewModel.await(until: (NotebookUiState) -> Boolean = { true }): NotebookUiState =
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

    /** [kind]'s daily of [date] at the intermediate level played to its end: won, or missed. */
    private fun played(kind: GameKind, date: LocalDate, won: Boolean): Int {
        val id = runBlocking { games.dailyGame(kind, Level.INTERMEDIATE, date) }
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
        return when (val end = state(id)) {
            is TargetState -> end.puzzle.target
            is RiddleState -> end.puzzle.number
        }
    }

    @Test
    fun `a game played to its end is in the notebook at once, and the page opens on it`() {
        val notebook = page()
        assertThat(notebook.await().empty).isTrue()
        val riddle = played(GameKind.RIDDLE, first, won = true)
        val after = notebook.await { it.size == 1 }
        assertThat(after.opened?.number).isEqualTo(riddle)
        assertThat(after.page.hundred).isEqualTo(Notebook.hundredOf(riddle))
        assertThat(after.page.cells.single { it.number == riddle }.standing).isEqualTo(NumberStanding.FOUND)
        // A Target given up: its number is missed, and it is the one met last.
        val target = played(GameKind.TARGET, first, won = false)
        val both = notebook.await { it.size == if (target == riddle) 1 else 2 }
        assertThat(both.opened?.number).isEqualTo(target)
        assertThat(both.opened?.entry?.missed).isEqualTo(1)
    }

    @Test
    fun `a number touched opens, touched again closes, and a hundred turned closes it`() {
        val n = played(GameKind.RIDDLE, first, won = true)
        val notebook = page()
        assertThat(notebook.await().opened?.number).isEqualTo(n)
        notebook.toggle(n)
        assertThat(notebook.await { it.opened == null }.page.hundred).isEqualTo(Notebook.hundredOf(n))
        notebook.toggle(n)
        assertThat(notebook.await { it.opened != null }.opened?.number).isEqualTo(n)
        val other = (Notebook.hundredOf(n) + 1) % Notebook.PAGES
        notebook.turn(other)
        val turned = notebook.await { it.page.hundred == other }
        assertThat(turned.opened).isNull()
    }

    @Test
    fun `a number looked for opens on its hundred, and one not met is said`() {
        val n = played(GameKind.RIDDLE, first, won = true)
        played(GameKind.RIDDLE, first.plusDays(1), won = false)
        val notebook = page()
        notebook.await()
        notebook.turn(9)
        notebook.await { it.page.hundred == 9 }
        notebook.type("0$n")
        assertThat(notebook.await { it.query == "$n" }.missing).isNull()
        assertThat(notebook.find()).isTrue()
        val found = notebook.await { it.page.hundred == Notebook.hundredOf(n) }
        assertThat(found.opened?.number).isEqualTo(n)
        assertThat(found.query).isEmpty()
        val absent = (1..999).first { it !in found.numbers }
        notebook.type("$absent")
        assertThat(notebook.find()).isFalse()
        assertThat(notebook.await { it.missing == absent }.page.hundred).isEqualTo(Notebook.hundredOf(n))
        // Typing again lets the line go.
        notebook.type("1")
        assertThat(notebook.await { it.query == "1" }.missing).isNull()
    }

    @Test
    fun `a lens is chosen, changed, and let go`() {
        played(GameKind.RIDDLE, first, won = true)
        val notebook = page()
        notebook.lens(NumberFact.PRIME)
        assertThat(notebook.await { it.lens != null }.lens?.fact).isEqualTo(NumberFact.PRIME)
        notebook.lens(NumberFact.SQUARE)
        assertThat(notebook.await { it.lens?.fact == NumberFact.SQUARE }.lens?.count).isAtLeast(1)
        notebook.lens(NumberFact.SQUARE)
        assertThat(notebook.await { it.lens == null }.lens).isNull()
    }

    @Test
    fun `what the page holds comes back with its saved state`() {
        val n = played(GameKind.RIDDLE, first, won = true)
        val saved = SavedStateHandle()
        val notebook = page(saved)
        notebook.await()
        notebook.toggle(n)
        notebook.lens(NumberFact.TRIANGULAR)
        notebook.type("98")
        notebook.await { it.query == "98" }
        // The page the system took away, made again on the same saved state.
        val again = page(saved).await()
        assertThat(again.opened).isNull()
        assertThat(again.page.hundred).isEqualTo(Notebook.hundredOf(n))
        assertThat(again.lens?.fact).isEqualTo(NumberFact.TRIANGULAR)
        assertThat(again.query).isEqualTo("98")
    }
}
