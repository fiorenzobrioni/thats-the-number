package com.callbackdev.thatsthenumber.feature.game.target

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.game.NextGame
import com.callbackdev.thatsthenumber.feature.game.target.Targets.DAY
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
import java.time.ZoneId

/**
 * Target played through its page's view model, Room and the real engine (PLANNING.md §11, Phase 1,
 * step 4): the day's game played, closed in the middle and taken up again; a step refused; the
 * touches out of order; undo, start again, the help and giving up, each saved; the day's levels, a
 * practice, a free game asked about, left and followed by another. The games are 14 January 2027's,
 * daily #28.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class TargetViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(DAY.atTime(21, 30).atZone(rome).toInstant(), rome)
    private lateinit var database: ThatsTheNumberDatabase

    @get:Rule val folder = TemporaryFolder()
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /** The player's settings, in a file of their own: one store a test, as the app has one. */
    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        // The model's flows run where they are fed, and the database answers on the thread that
        // asks: the whole of a model runs on the test's thread, so each call's state is there when
        // it returns.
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

    /** A fresh repository on the same database: the app opened again. */
    private fun games() = GameRepository(database) { DailyCalendar(clock) }

    private fun today(level: Level): Long = runBlocking { games().dailyGame(GameKind.TARGET, level, DAY) }

    /** The page opened on the game: a view model of its own, as a page that was closed gets. */
    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle(), askToLeave: Boolean = false) =
        TargetViewModel(id, askToLeave, saved, games(), settings)

    /** The model's state once it is loaded and [until] holds. */
    private fun TargetViewModel.awaitState(until: (TargetUiState) -> Boolean = { true }): TargetUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun TargetViewModel.awaitNext(): NextGame =
        runBlocking { withTimeout(10_000) { next.filterNotNull().first() } }

    /** The game as it is kept: what the next page will read. */
    private fun kept(id: Long): TargetState = runBlocking { checkNotNull(games().load(id)).state as TargetState }

    /** The moves the view model saved are in the database once [done] holds of what is kept. */
    private fun settle(id: Long, done: (TargetState) -> Boolean) {
        repeat(1_000) {
            if (done(kept(id))) return
            Thread.sleep(10)
        }
        error("the game's moves were not saved")
    }

    /**
     * [a] [operation] [b] touched on the page, by the numbers on its table, as a player does: [a]
     * is not touched when it is chosen already (the result of the step before), which would let it go.
     */
    private fun TargetViewModel.touch(a: Int, operation: Operation, b: Int) {
        val page = awaitState()
        val table = page.tiles.map { it.value }
        val first = page.chosen?.takeIf { table[it] == a } ?: table.indexOf(a)
        val second = table.indices.first { it != first && table[it] == b }
        if (page.chosen != first) touchNumber(first)
        touchOperation(operation)
        touchNumber(second)
    }

    @Test
    fun `the day's Intermediate played, closed in the middle and taken up again`() {
        val id = today(Level.INTERMEDIATE)
        val saved = SavedStateHandle()
        val first = open(id, saved)
        assertThat(first.awaitState().target).isEqualTo(176)

        first.touch(25, Operation.PLUS, 6)
        val one = first.awaitState { it.equations.size == 1 }
        assertThat(one.tiles.map { it.value }).containsExactly(31, 6, 10, 10).inOrder()
        // The result is chosen: a chain goes on from it.
        assertThat(one.chosen).isEqualTo(0)
        assertThat(one.operation).isNull()
        settle(id) { it.steps.size == 1 }

        // The page is closed: another view model, another repository, the same database; the
        // number chosen comes back with the page's saved state.
        val second = open(id, saved)
        val taken = second.awaitState()
        assertThat(taken.equations).isEqualTo(one.equations)
        assertThat(taken.tiles).isEqualTo(one.tiles)
        assertThat(taken.chosen).isEqualTo(0)

        second.touchOperation(Operation.TIMES)
        second.touchNumber(1)
        second.touch(186, Operation.MINUS, 10)
        val found = second.awaitState { it.finished }
        assertThat(found.status).isEqualTo(GameStatus.WON)
        assertThat(found.chosen).isNull()
        val end = checkNotNull(found.end)
        assertThat(end.steps).isEqualTo(3)
        assertThat(end.way).isNull()
        // Nothing else of the day is over: the nearest level above is offered.
        assertThat(second.awaitState { it.end?.next?.level != null }.end?.next?.level).isEqualTo(Level.ADVANCED)
        settle(id) { it.status == GameStatus.WON }
    }

    @Test
    fun `a step refused costs nothing and keeps the choice`() {
        val id = today(Level.INTERMEDIATE)
        val model = open(id)
        model.touch(25, Operation.DIVIDED, 6)
        val refused = model.awaitState { it.said != null }
        assertThat(refused.line).isEqualTo(TargetLine.NotWhole(25, 6))
        assertThat(refused.said?.places).hasSize(2)
        assertThat(refused.equations).isEmpty()
        assertThat(refused.chosen).isEqualTo(4)
        assertThat(refused.operation).isEqualTo(Operation.DIVIDED)
        assertThat(kept(id).steps).isEmpty()

        // The same step refused again is a moment of its own.
        model.touchNumber(0)
        val again = model.awaitState { it.said?.id != refused.said?.id }
        assertThat(again.line).isEqualTo(TargetLine.NotWhole(25, 6))

        // 6 − 6 would make zero.
        val zero = open(id)
        zero.touch(6, Operation.MINUS, 6)
        assertThat(zero.awaitState { it.said != null }.line).isEqualTo(TargetLine.MakesZero)
    }

    @Test
    fun `touches out of order`() {
        val model = open(today(Level.BASE))
        model.awaitState()
        // An operation with no number chosen: the line says to choose one.
        model.touchOperation(Operation.PLUS)
        assertThat(model.awaitState().line).isEqualTo(TargetLine.ChooseFirst)
        // A number touched: chosen, and the line falls quiet.
        model.touchNumber(2)
        assertThat(model.awaitState().chosen).isEqualTo(2)
        assertThat(model.awaitState().line).isNull()
        // Another number with no operation: the choice moves.
        model.touchNumber(3)
        assertThat(model.awaitState().chosen).isEqualTo(3)
        // The operation held, touched again, is let go.
        model.touchOperation(Operation.TIMES)
        assertThat(model.awaitState().operation).isEqualTo(Operation.TIMES)
        model.touchOperation(Operation.TIMES)
        assertThat(model.awaitState().operation).isNull()
        // The number chosen, touched again, is let go.
        model.touchNumber(3)
        assertThat(model.awaitState().chosen).isNull()
        // Base has no division: it is never held.
        model.touchNumber(0)
        model.touchOperation(Operation.DIVIDED)
        assertThat(model.awaitState().operation).isNull()
    }

    @Test
    fun `undo, start again and the help are saved, and the helps stay counted`() {
        val id = today(Level.INTERMEDIATE)
        val model = open(id)
        model.touch(25, Operation.PLUS, 6)
        model.touch(31, Operation.TIMES, 6)
        model.awaitState { it.equations.size == 2 }
        model.undo()
        assertThat(model.awaitState().equations).hasSize(1)
        assertThat(model.awaitState().chosen).isNull()
        settle(id) { it.steps.size == 1 }
        val expected = (Target.help(kept(id)).second as TargetHelp.Next).equation

        model.help()
        val helped = model.awaitState { it.helps == 1 }
        val help = helped.line as TargetLine.Help
        // The help says a step and plays nothing.
        assertThat(helped.equations).hasSize(1)
        assertThat(help.equation).isEqualTo(expected)
        settle(id) { it.helps == 1 }

        model.startAgain()
        val again = model.awaitState { it.equations.isEmpty() }
        assertThat(again.helps).isEqualTo(1)
        assertThat(again.tiles.map { it.value }).containsExactly(6, 6, 10, 10, 25).inOrder()
        settle(id) { it.steps.isEmpty() && it.helps == 1 }
        // Nothing to undo at the start: nothing is saved.
        model.undo()
        assertThat(open(id).awaitState().helps).isEqualTo(1)
    }

    @Test
    fun `a game given up shows a way, and the next level of the day`() {
        val id = today(Level.ADVANCED)
        val model = open(id)
        model.touch(75, Operation.MINUS, 25)
        model.giveUp()
        val lost = model.awaitState { it.finished }
        assertThat(lost.status).isEqualTo(GameStatus.LOST)
        assertThat(checkNotNull(lost.end).way).isNotEmpty()
        settle(id) { it.status == GameStatus.LOST }
        // Advanced is the last level: the nearest below is offered.
        assertThat(model.awaitState { it.end?.next?.level != null }.end?.next?.level).isEqualTo(Level.INTERMEDIATE)
        // A game over takes nothing more.
        model.touchNumber(0)
        model.help()
        assertThat(model.awaitState().helps).isEqualTo(0)
    }

    @Test
    fun `a level of the day is opened, and kept as the player's`() {
        val model = open(today(Level.BASE))
        model.awaitState()
        model.playLevel(Level.ADVANCED)
        val next = model.awaitNext()
        assertThat(next).isEqualTo(NextGame(today(Level.ADVANCED)))
        assertThat(runBlocking { settings.current().level(GameKind.TARGET) }).isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `the level on screen opens nothing`() {
        val model = open(today(Level.BASE))
        model.awaitState()
        model.playLevel(Level.BASE)
        assertThat(model.next.value).isNull()
    }

    @Test
    fun `a day's game over is played again as practice`() {
        val id = today(Level.BASE)
        val model = open(id)
        model.awaitState()
        model.giveUp()
        model.awaitState { it.finished }
        model.playPractice()
        val practice = model.awaitNext()
        val replay = runBlocking { checkNotNull(games().load(practice.id)) }
        assertThat(replay.practice).isGreaterThan(0)
        assertThat(replay.state.setup).isEqualTo(kept(id).setup)
        assertThat(open(practice.id).awaitState().practice).isTrue()
    }

    @Test
    fun `a free game asked about is left, and another follows`() {
        val id = runBlocking { games().freeGame(GameKind.TARGET, Level.BASE).id }
        val first = open(id)
        val table = first.awaitState().tiles.map { it.value }
        first.touchNumber(0)
        first.touchOperation(Operation.PLUS)
        first.touchNumber(1)
        first.awaitState { it.equations.size == 1 }
        settle(id) { it.steps.size == 1 }
        assertThat(table).isNotEmpty()

        // "Another one" over it opens it with its question.
        val asked = open(id, askToLeave = true)
        val question = asked.awaitState()
        assertThat(question.asking).isTrue()
        assertThat(question.setup.mode).isEqualTo(GameMode.FREE)
        // While it is asked nothing is played.
        asked.touchNumber(0)
        assertThat(asked.awaitState().chosen).isNull()
        asked.leave()
        val left = asked.awaitState { it.finished }
        assertThat(left.left).isTrue()
        assertThat(checkNotNull(left.end).next.another).isTrue()
        assertThat(kept(id).left).isTrue()

        asked.playAnother()
        val next = asked.awaitNext()
        assertThat(next.askToLeave).isFalse()
        assertThat(next.id).isNotEqualTo(id)
        assertThat(open(next.id).awaitState().equations).isEmpty()
    }

    @Test
    fun `a game asked about with no step is not asked about`() {
        val id = runBlocking { games().freeGame(GameKind.TARGET, Level.BASE).id }
        val model = open(id, askToLeave = true)
        assertThat(model.awaitState { !it.asking }.asking).isFalse()
    }

    @Test
    fun `a game that is not there goes back`() {
        val model = open(404)
        assertThat(runBlocking { withTimeout(10_000) { model.missing.first { it } } }).isTrue()
    }
}
