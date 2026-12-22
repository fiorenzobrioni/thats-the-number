package com.callbackdev.thatsthenumber.feature.lattice

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLesson
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeNotesOf
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.put
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.quietlyWrong
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.withGiven
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import java.time.ZoneId

/**
 * The Lattice played through its page's view model, Room and the real engine (PLANNING.md §11, Phase 5,
 * step 4): a grid filled, closed in the middle and taken up again; every touch that is no move, said and
 * not stored; the notes of either writer; the help, "Set it" and the check, their count kept; undo and
 * start again; a practice; and from its end the next grid, and the milestones reached (step 5).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class LatticeViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val calendar =
        DailyCalendar(Clock.fixed(LocalDate.of(2027, 1, 14).atTime(21, 30).atZone(rome).toInstant(), rome))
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
        Dispatchers.setMain(UnconfinedTestDispatcher(TestCoroutineScheduler()))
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

    private fun lattices() = LatticeRepository(database) { calendar }

    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle()) =
        LatticeViewModel(id, saved, lattices(), settings)

    /** The counted game of the grid the fixtures draw, 12 Intermediate's seventh unless said. */
    private fun begun(number: Int = 12, level: Level = Level.INTERMEDIATE, place: Int = 6): Long =
        runBlocking { lattices().grid(number, level, place) }

    private fun LatticeViewModel.awaitState(until: (LatticeUiState) -> Boolean = { true }): LatticeUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun kept(id: Long): LatticeState = runBlocking { checkNotNull(lattices().load(id)).state }

    /** The moves saved so far are in the database once [done] holds of what is kept. */
    private fun settle(id: Long, done: (LatticeState) -> Boolean) {
        repeat(1_000) {
            if (done(kept(id))) return
            Thread.sleep(5)
        }
        error("the game's moves were not saved")
    }

    private fun LatticeUiState.said() = moment?.what

    @Test
    fun `a grid filled, closed in the middle and taken up again to its end`() {
        val id = begun()
        val start = kept(id)
        val first = open(id)
        assertThat(first.awaitState().fill).isEqualTo(LatticeFill.Open(36))
        for (cell in start.open().take(20)) {
            first.choose(cell)
            first.touch(start.grid.solution[cell])
        }
        assertThat(first.awaitState().fill).isEqualTo(LatticeFill.Open(16))
        settle(id) { it.moves.size == 20 }

        // Another view model, another repository, the same database: at rest, nothing just done.
        val second = open(id)
        val taken = second.awaitState()
        assertThat(taken.fill).isEqualTo(LatticeFill.Open(16))
        assertThat(taken.moment).isNull()
        assertThat(taken.chosen).isNull()
        for (cell in kept(id).open()) {
            second.choose(cell)
            second.touch(start.grid.solution[cell])
        }
        val solved = second.awaitState { it.solved }
        assertThat(solved.said()).isEqualTo(LatticeMoment.What.Set(35, start.grid.solution[35], null))
        settle(id) { it.status == LatticeStatus.SOLVED }

        // Over, it takes no touch.
        second.choose(0)
        second.touch(1)
        second.clear()
        second.undo()
        second.help()
        second.check()
        second.askToStartAgain()
        assertThat(second.awaitState()).isEqualTo(solved)
        assertThat(kept(id).moves).hasSize(36)
    }

    @Test
    fun `a touch with no cell chosen is answered, each time anew, and stored nowhere`() {
        val id = begun()
        val model = open(id)
        model.awaitState()
        model.touch(4)
        val once = model.awaitState()
        assertThat(once.line).isEqualTo(LatticeSaying.ChooseFirst)
        assertThat(once.said()).isEqualTo(LatticeMoment.What.Answered(refused = true))
        model.touch(4)
        assertThat(model.awaitState().moment?.id).isNotEqualTo(once.moment?.id)
        model.clear()
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.ChooseFirst)
        model.undo()
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.NothingToUndo)
        // The next touch puts it away.
        model.choose(3)
        assertThat(model.awaitState().line).isNull()
        assertThat(kept(id).moves).isEmpty()
    }

    @Test
    fun `a number given is not moved nor cleared, and an empty cell has nothing to clear`() {
        val given = withGiven()
        val id = begun(given.grid.number, given.grid.level, given.grid.place)
        val model = open(id)
        model.awaitState()
        model.choose(given.grid.given.first())
        model.touch(1)
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.Given)
        model.clear()
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.Given)
        model.choose(given.open().first())
        model.clear()
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.AlreadyEmpty)
        assertThat(kept(id).moves).isEmpty()
    }

    @Test
    fun `a number set again on itself goes, one on another takes its place, and a clash is told`() {
        val id = begun()
        val model = open(id)
        model.awaitState()
        model.choose(0)
        model.touch(6)
        model.touch(4)
        assertThat(model.awaitState().cells[0].number).isEqualTo(4)
        model.touch(4)
        val cleared = model.awaitState()
        assertThat(cleared.cells[0].number).isNull()
        assertThat(cleared.said()).isEqualTo(LatticeMoment.What.Cleared(0))
        model.touch(6)
        val (cell, number) = grid().put(0, 6).clashing<Clash.Twice>()
        model.choose(cell)
        model.touch(number)
        val clash = model.awaitState()
        assertThat((clash.said() as LatticeMoment.What.Set).clash).isEqualTo(clash.line)
        assertThat(clash.line).isInstanceOf(LatticeSaying.Twice::class.java)
    }

    @Test
    fun `the notes by hand, and none in a cell with a number`() {
        val id = begun()
        val model = open(id)
        model.awaitState()
        model.choose(8)
        model.toggleNotes()
        assertThat(model.awaitState().notesOn).isTrue()
        model.touch(3)
        model.touch(6)
        assertThat(model.awaitState().cells[8].notes).containsExactly(3, 6)
        assertThat(model.awaitState().said()).isEqualTo(LatticeMoment.What.Noted(8))
        model.touch(3)
        assertThat(model.awaitState().cells[8].notes).containsExactly(6)
        model.clear()
        assertThat(model.awaitState().cells[8].notes).isEmpty()
        model.toggleNotes()
        model.touch(2)
        model.toggleNotes()
        model.touch(3)
        val refused = model.awaitState()
        assertThat(refused.line).isEqualTo(LatticeSaying.ClearFirst)
        assertThat(refused.cells[8].number).isEqualTo(2)
        settle(id) { it.moves.size == 5 }
    }

    @Test
    fun `the app's notes, struck by the keys and brought back by a touch more`() {
        runBlocking { settings.setLatticeNotes(LatticeNotes.APP) }
        val id = begun()
        val model = open(id)
        val app = LatticeNotesOf.app(kept(id))
        val page = model.awaitState { it.cells[8].notes.isNotEmpty() }
        assertThat(page.cells.map { it.notes }).isEqualTo(app)
        val there = app[8].first()
        val away = listOf(1, 2, 3, 4, 6, 12).first { it !in app[8] }
        model.choose(8)
        model.toggleNotes()
        model.touch(there)
        assertThat(model.awaitState().cells[8].notes).doesNotContain(there)
        model.touch(there)
        assertThat(model.awaitState().cells[8].notes).contains(there)
        model.touch(away)
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.NoSuchNote(away))
        settle(id) { it.moves.size == 2 }
    }

    @Test
    fun `the help chooses its cell, says why, and set it sets it`() {
        val id = begun(12, Level.BASE, 1)
        val hint = Lattice.help(kept(id)).hint as LatticeHint.Next
        val model = open(id)
        model.awaitState()
        model.help()
        val told = model.awaitState()
        assertThat(told.chosen).isEqualTo(hint.cell)
        assertThat(told.helpSpoken).isTrue()
        assertThat(told.line).isEqualTo(LatticeSaying.Help(hint.divisor, hint.told, hint.after))
        settle(id) { it.helps == 1 }
        // Another cell chosen puts it away; asked again, it comes back, and counts once.
        model.choose(if (hint.cell == 0) 1 else 0)
        assertThat(model.awaitState().helpSpoken).isFalse()
        model.help()
        assertThat(model.awaitState().helpSpoken).isTrue()
        model.help()
        val set = model.awaitState()
        assertThat(set.cells[hint.cell].number).isEqualTo(hint.divisor)
        assertThat(set.helpSpoken).isFalse()
        settle(id) { it.moves.size == 1 }
        assertThat(kept(id).helps).isEqualTo(1)
        model.help()
        settle(id) { it.helps == 2 }
    }

    @Test
    fun `what the help said is found again after the process is gone, and counts nothing more`() {
        val id = begun(12, Level.BASE, 1)
        val hand = SavedStateHandle()
        val first = open(id, hand)
        first.awaitState()
        first.help()
        first.toggleNotes()
        val told = first.awaitState()
        settle(id) { it.helps == 1 }
        val back = open(id, SavedStateHandle(hand.keys().associateWith { hand.get<Any?>(it) })).awaitState()
        assertThat(back.line).isEqualTo(told.line)
        assertThat(back.chosen).isEqualTo(told.chosen)
        assertThat(back.notesOn).isTrue()
        assertThat(back.moment).isNull()
        assertThat(kept(id).helps).isEqualTo(1)
    }

    @Test
    fun `a check says all is right, and marks what is not, counted as a help`() {
        val id = begun(12, Level.BASE, 1)
        val start = kept(id)
        val model = open(id)
        model.awaitState()
        model.check()
        val right = model.awaitState()
        assertThat(right.line).isEqualTo(LatticeSaying.RightSoFar)
        assertThat(right.said()).isEqualTo(LatticeMoment.What.Answered(refused = false))
        assertThat(kept(id).helps).isEqualTo(0)
        val wrong = start.quietlyWrong().moves.single() as LatticeMove.Put
        model.choose(wrong.cell)
        model.touch(wrong.divisor)
        model.check()
        val marked = model.awaitState()
        assertThat(marked.line).isEqualTo(LatticeSaying.Wrong(1))
        assertThat(marked.cells.single { it.marked }.cell).isEqualTo(wrong.cell)
        settle(id) { it.helps == 1 }
        // The help says no more than that while a number is wrong.
        model.help()
        assertThat(model.awaitState().line).isEqualTo(LatticeSaying.Wrong(1))
        assertThat(kept(id).helps).isEqualTo(1)
    }

    @Test
    fun `undo takes back the last move, whichever it was`() {
        val id = begun()
        val model = open(id)
        model.awaitState()
        model.choose(5)
        model.touch(4)
        model.clear()
        model.undo()
        val back = model.awaitState()
        assertThat(back.cells[5].number).isEqualTo(4)
        assertThat(back.said()).isEqualTo(LatticeMoment.What.Undone(LatticeMove.Clear(5)))
        model.undo()
        assertThat(model.awaitState().cells[5].number).isNull()
        assertThat(model.awaitState().chosen).isEqualTo(5)
        settle(id) { it.moves.isEmpty() }
    }

    @Test
    fun `start again is asked about over a grid with a move, and keeps the helps`() {
        val id = begun(12, Level.BASE, 1)
        val model = open(id)
        model.awaitState()
        model.askToStartAgain()
        assertThat(model.awaitState().asking).isFalse()
        model.help()
        model.help()
        model.askToStartAgain()
        assertThat(model.awaitState().asking).isTrue()
        // Under its question the grid takes no touch.
        model.choose(9)
        model.undo()
        assertThat(model.awaitState().asking).isTrue()
        model.keep()
        assertThat(model.awaitState().asking).isFalse()
        settle(id) { it.moves.size == 1 }
        model.startAgain()
        assertThat(kept(id).moves).hasSize(1)
        model.askToStartAgain()
        model.startAgain()
        val again = model.awaitState()
        assertThat(again.said()).isEqualTo(LatticeMoment.What.StartedAgain)
        assertThat(again.cells.none { it.number != null && !it.given }).isTrue()
        settle(id) { it.moves.isEmpty() }
        assertThat(kept(id).helps).isEqualTo(1)
    }

    @Test
    fun `the arrows walk the grid and stop at its edges`() {
        val model = open(begun())
        model.awaitState()
        model.step(Step.LEFT)
        assertThat(model.awaitState().chosen).isEqualTo(0)
        model.step(Step.UP)
        model.step(Step.LEFT)
        assertThat(model.awaitState().chosen).isEqualTo(0)
        repeat(7) { model.step(Step.RIGHT) }
        assertThat(model.awaitState().chosen).isEqualTo(5)
        repeat(7) { model.step(Step.DOWN) }
        assertThat(model.awaitState().chosen).isEqualTo(35)
        model.step(Step.LEFT)
        model.step(Step.UP)
        assertThat(model.awaitState().chosen).isEqualTo(28)
    }

    @Test
    fun `a practice says so, and no such game goes back`() {
        val id = begun(12, Level.BASE, 1)
        val model = open(id)
        model.awaitState()
        for (cell in kept(id).open()) {
            model.choose(cell)
            model.touch(grid(12, Level.BASE, 1).grid.solution[cell])
        }
        settle(id) { it.status == LatticeStatus.SOLVED }
        val practice = runBlocking { lattices().practice(12, Level.BASE, 1) }
        assertThat(open(practice).awaitState().practice).isTrue()
        assertThat(open(id).awaitState().practice).isFalse()
        val none = open(9_999)
        assertThat(runBlocking { withTimeout(10_000) { none.missing.first { it } } }).isTrue()
        assertThat(none.state.value).isNull()
    }

    /** Every open cell of [model]'s grid filled with its own number, by its page's touches. */
    private fun fill(model: LatticeViewModel, id: Long) {
        model.awaitState()
        val game = kept(id)
        for (cell in game.open()) {
            model.choose(cell)
            model.touch(game.grid.solution[cell])
        }
        settle(id) { it.status == LatticeStatus.SOLVED }
    }

    private fun LatticeViewModel.opened(): Long = runBlocking { withTimeout(10_000) { next.filterNotNull().first() } }

    @Test
    fun `from its end the next grid not solved is opened, and this one again as practice`() {
        // The one after it is solved already: the next is the third.
        val second = begun(8, Level.BASE, 1)
        fill(open(second), second)
        val id = begun(8, Level.BASE, 0)
        val model = open(id)
        assertThat(model.awaitState().next).isNull()
        model.playNext()
        model.playPractice()
        assertThat(model.next.value).isNull()
        fill(model, id)
        assertThat(model.awaitState { it.solved && it.next != null }.next).isEqualTo(LatticeSpot(8, Level.BASE, 2))
        model.playNext()
        // One grid is opened, whatever is touched after.
        model.playPractice()
        val next = kept(model.opened())
        assertThat(next.grid.place).isEqualTo(2)
        assertThat(next.moves).isEmpty()

        val again = open(id)
        assertThat(again.awaitState().shareable).isTrue()
        again.playPractice()
        val practice = again.opened()
        assertThat(practice).isNotEqualTo(id)
        assertThat(kept(practice).grid).isEqualTo(kept(id).grid)
        val page = open(practice)
        assertThat(page.awaitState().practice).isTrue()
        fill(page, practice)
        assertThat(page.awaitState { it.solved }.shareable).isFalse()
    }

    @Test
    fun `a milestone reached is on the end card, and still there after the process is gone`() {
        for (number in LatticeLadder.NUMBERS.filter { it != 8 }) {
            val level = LatticeLadder.levels(number).first()
            runBlocking {
                val id = lattices().grid(number, level, 0)
                lattices().save(id, kept(id).solved())
            }
        }
        val id = begun(8, Level.BASE, 0)
        val saved = SavedStateHandle()
        val model = open(id, saved)
        fill(model, id)
        assertThat(model.awaitState { it.milestones.isNotEmpty() }.milestones)
            .containsExactly(Milestone.EVERY_SHAPE)
        assertThat(open(id, saved).awaitState { it.solved }.milestones).containsExactly(Milestone.EVERY_SHAPE)
        // Opened another day it is an end like any other.
        assertThat(open(id).awaitState { it.solved }.milestones).isEmpty()
    }

    // -- A first grid's lines (PLANNING.md §4.17) ------------------------------------------------

    @Test
    fun `a first grid says its lines to its end, taken up at its moment, and the next only what is left`() {
        val id = begun(8, Level.BASE, 0)
        val start = kept(id)
        val (cell, other) = start.open()
        val first = open(id)
        assertThat(first.awaitState().lesson).isEqualTo(LatticeLesson.CELL)
        first.touch(1)
        assertThat(first.awaitState { it.line != null }.lesson).isNull()
        first.choose(cell)
        assertThat(first.awaitState { it.chosen == cell }.lesson).isEqualTo(LatticeLesson.SIGN)
        first.toggleNotes()
        assertThat(first.awaitState { it.notesOn }.lesson).isEqualTo(LatticeLesson.NOTE)
        first.toggleNotes()
        first.touch(start.grid.solution[cell])
        assertThat(first.awaitState { it.game.moves.size == 1 }.lesson).isEqualTo(LatticeLesson.HELP)
        settle(id) { it.moves.size == 1 }

        val second = open(id)
        assertThat(second.awaitState().lesson).isEqualTo(LatticeLesson.HELP)
        for (open in start.open() - cell) {
            assertThat(second.awaitState().lesson).isEqualTo(LatticeLesson.HELP)
            second.choose(open)
            second.touch(start.grid.solution[open])
        }
        assertThat(second.awaitState { it.solved }.lesson).isNull()
        settle(id) { it.status.finished }
        assertThat(other).isNotEqualTo(cell)

        // Played again it has none; the first grid with a silent border has that one alone.
        second.playPractice()
        assertThat(open(second.opened()).awaitState().due).isEqualTo(LatticeLinesDue.NONE)
        assertThat(open(begun(6, Level.BASE, 0)).awaitState().lesson).isEqualTo(LatticeLesson.SILENT)
    }
}
