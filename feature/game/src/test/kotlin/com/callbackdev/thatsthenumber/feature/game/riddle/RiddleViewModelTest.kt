package com.callbackdev.thatsthenumber.feature.game.riddle

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
import com.callbackdev.thatsthenumber.core.data.Free
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.feature.game.NextGame
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.DAY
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
 * The Riddle played through its page's view model, Room and the real engine (PLANNING.md §11,
 * Phase 1, step 5): the day's game played, closed in the middle and taken up again with what the
 * hand held; attempts refused; numbers crossed out and back; the keypad typed, deleted and tried;
 * the day's levels, a practice, a free game asked about, left and followed by another. The games
 * are 14 January 2027's, daily #28.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class RiddleViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(DAY.atTime(21, 30).atZone(rome).toInstant(), rome)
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
        // As TargetViewModelTest: the whole of a model runs on the test's thread.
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

    private fun games() = GameRepository(database) { DailyCalendar(clock) }

    private fun today(level: Level): Long = runBlocking { games().dailyGame(GameKind.RIDDLE, level, DAY) }

    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle(), askToLeave: Boolean = false) =
        RiddleViewModel(id, askToLeave, saved, games(), settings, FirstRunRepository(settings, games()))

    private fun RiddleViewModel.awaitState(until: (RiddleUiState) -> Boolean = { true }): RiddleUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun RiddleViewModel.awaitNext(): NextGame =
        runBlocking { withTimeout(10_000) { next.filterNotNull().first() } }

    private fun kept(id: Long): RiddleState = runBlocking { checkNotNull(games().load(id)).state as RiddleState }

    private fun settle(id: Long, done: (RiddleState) -> Boolean) {
        repeat(1_000) {
            if (done(kept(id))) return
            Thread.sleep(10)
        }
        error("the game's attempts were not saved")
    }

    private fun RiddleViewModel.typeNumber(number: Int) = number.toString().forEach { type(it.digitToInt()) }

    @Test
    fun `the day's Base played, closed in the middle and taken up again`() {
        val id = today(Level.BASE)
        val saved = SavedStateHandle()
        val first = open(id, saved)
        assertThat(first.awaitState().clues).hasSize(2)

        first.touchNumber(50)
        val one = first.awaitState { it.attempts.size == 1 }
        assertThat(one.attempts.single()).isEqualTo(AttemptUi(50, Direction.LOWER))
        assertThat(one.clues).hasSize(3)
        settle(id) { it.attempts == listOf(50) }

        // A number crossed out by hand is the page's: it comes back with the page's saved state.
        first.toggleCrossOut()
        first.touchNumber(24)
        assertThat(first.awaitState().crossOut).isTrue()

        val second = open(id, saved)
        val taken = second.awaitState()
        assertThat(taken.attempts).containsExactly(AttemptUi(50, Direction.LOWER))
        assertThat(taken.crossOut).isTrue()
        assertThat(taken.rows.flatMap { it.cells }.first { it.number == 24 }.look).isEqualTo(CellLook.CROSSED)

        // The hand is off again; the game goes on to its end.
        second.toggleCrossOut()
        second.touchNumber(20)
        second.touchNumber(31)
        val won = second.awaitState { it.finished }
        assertThat(won.status).isEqualTo(GameStatus.WON)
        settle(id) { it.status == GameStatus.WON }
        assertThat(kept(id).attempts).containsExactly(50, 20, 31).inOrder()
        // The crossed numbers are never stored: the game is its attempts.
        assertThat(checkNotNull(won.end).clues).isEqualTo(4)
    }

    @Test
    fun `an attempt refused costs nothing and says why`() {
        val id = today(Level.BASE)
        val model = open(id)
        model.touchNumber(50)
        model.awaitState { it.attempts.size == 1 }
        model.touchNumber(70)
        val below = model.awaitState { it.said != null }
        assertThat(below.said?.line).isEqualTo(RiddleLine.Below(50))
        assertThat(below.said?.places).containsExactly(70)
        model.touchNumber(50)
        val tried = model.awaitState { it.said?.line == RiddleLine.Tried(50) }
        assertThat(tried.attempts).hasSize(1)
        // The same refusal twice is two moments.
        val once = checkNotNull(tried.said).id
        model.touchNumber(50)
        assertThat(model.awaitState { it.said?.id != once }.said?.line).isEqualTo(RiddleLine.Tried(50))
        // An attempt played lets the line go.
        model.touchNumber(25)
        assertThat(model.awaitState { it.attempts.size == 2 }.said).isNull()
        settle(id) { it.attempts == listOf(50, 25) }
    }

    @Test
    fun `cross out crosses a number out and back, and plays nothing`() {
        val id = today(Level.BASE)
        val model = open(id)
        model.touchNumber(50)
        model.toggleCrossOut()
        model.touchNumber(12)
        model.touchNumber(13)
        model.touchNumber(12)
        // A number the directions rule out, or one tried, is not crossed.
        model.touchNumber(70)
        model.touchNumber(50)
        val page = model.awaitState()
        val looks = page.rows.flatMap { it.cells }.associate { it.number to it.look }
        assertThat(looks[12]).isEqualTo(CellLook.OPEN)
        assertThat(looks[13]).isEqualTo(CellLook.CROSSED)
        assertThat(looks[70]).isEqualTo(CellLook.RULED_OUT)
        assertThat(page.attempts).hasSize(1)
        assertThat(page.said).isNull()

        // Off, a crossed number is played, and is crossed no more.
        model.toggleCrossOut()
        model.touchNumber(13)
        val played = model.awaitState { it.attempts.size == 2 }
        assertThat(played.rows.flatMap { it.cells }.first { it.number == 13 }.look).isEqualTo(CellLook.TRIED)
    }

    @Test
    fun `the keypad types three digits, never a 0 first, and tries them`() {
        val id = today(Level.ADVANCED)
        val model = open(id)
        assertThat(model.awaitState().keypad).isTrue()
        model.type(0)
        assertThat(model.awaitState().typed).isEmpty()
        model.typeNumber(5501)
        assertThat(model.awaitState().typed).isEqualTo("550")
        model.delete()
        assertThat(model.awaitState().typed).isEqualTo("55")
        // Not yet three digits: Try does nothing.
        model.enter()
        assertThat(model.awaitState().attempts).isEmpty()
        model.type(0)
        model.enter()
        val one = model.awaitState { it.attempts.size == 1 }
        assertThat(one.attempts.single()).isEqualTo(AttemptUi(550, Direction.HIGHER))
        assertThat(one.typed).isEmpty()
        assertThat(one.bounds).isEqualTo(551..999)

        // A number ruled out is refused and stays typed, to be deleted.
        model.typeNumber(500)
        model.enter()
        val refused = model.awaitState { it.said != null }
        assertThat(refused.said?.line).isEqualTo(RiddleLine.Above(550))
        assertThat(refused.typed).isEqualTo("500")
        settle(id) { it.attempts == listOf(550) }

        // The board's toggle and a touch on a number are not the keypad's.
        model.toggleCrossOut()
        model.touchNumber(924)
        assertThat(model.awaitState().crossOut).isFalse()
    }

    @Test
    fun `the digits typed come back with the page`() {
        val id = today(Level.ADVANCED)
        val saved = SavedStateHandle()
        open(id, saved).typeNumber(92)
        assertThat(open(id, saved).awaitState().typed).isEqualTo("92")
    }

    @Test
    fun `a level of the day is opened, and kept as the player's`() {
        val model = open(today(Level.BASE))
        model.awaitState()
        model.playLevel(Level.ADVANCED)
        val next = model.awaitNext()
        assertThat(open(next.id).awaitState().level).isEqualTo(Level.ADVANCED)
        assertThat(runBlocking { settings.current().level(GameKind.RIDDLE) }).isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `a day's game over is played again as practice`() {
        val id = today(Level.INTERMEDIATE)
        val model = open(id)
        model.touchNumber(90)
        assertThat(model.awaitState { it.finished }.status).isEqualTo(GameStatus.WON)
        model.playPractice()
        val practice = model.awaitNext()
        assertThat(practice.id).isNotEqualTo(id)
        assertThat(open(practice.id).awaitState().practice).isTrue()
    }

    @Test
    fun `a free game asked about is left, and another follows`() {
        val id = runBlocking { games().freeGame(GameKind.RIDDLE, Level.BASE).id }
        val first = open(id)
        first.awaitState()
        // The first free Base hides 15: 99 is a miss.
        first.touchNumber(99)
        settle(id) { it.attempts.size == 1 }

        val asked = open(id, askToLeave = true)
        val question = asked.awaitState()
        assertThat(question.asking).isTrue()
        assertThat(question.setup.mode).isEqualTo(GameMode.FREE)
        // While it is asked nothing is played.
        asked.touchNumber(1)
        assertThat(asked.awaitState().attempts).hasSize(1)
        asked.leave()
        val left = asked.awaitState { it.finished }
        assertThat(checkNotNull(left.end).left).isTrue()
        assertThat(kept(id).left).isTrue()

        asked.playAnother()
        val next = asked.awaitNext()
        assertThat(next.id).isNotEqualTo(id)
        assertThat(open(next.id).awaitState().attempts).isEmpty()
    }

    @Test
    fun `a game that is not there goes back`() {
        val model = open(404)
        assertThat(runBlocking { withTimeout(10_000) { model.missing.first { it } } }).isTrue()
    }

    @Test
    fun `a Target's game is not the Riddle's`() {
        val target = runBlocking { games().dailyGame(GameKind.TARGET, Level.BASE, DAY) }
        val model = open(target)
        assertThat(runBlocking { withTimeout(10_000) { model.missing.first { it } } }).isTrue()
    }

    /** Whether the first Riddle's lines have been ended, once what the page wrote is written. */
    private fun linesDone(): Boolean {
        repeat(500) {
            if (runBlocking { settings.current().riddleLessonsDone }) return true
            Thread.sleep(10)
        }
        return false
    }

    @Test
    fun `the first Riddle says its lines, and its end ends them for the next`() {
        val first = open(today(Level.BASE))
        val opened = first.awaitState()
        assertThat(opened.teaching).isTrue()
        assertThat(opened.lessons).containsExactly(Lesson.RIDDLE_GOAL)
        first.touchNumber(50)
        assertThat(first.awaitState { it.attempts.size == 1 }.lessons).containsExactly(Lesson.DIRECTION)
        first.touchNumber(20)
        assertThat(first.awaitState { it.attempts.size == 2 }.lessons).containsExactly(Lesson.CLUE)
        first.toggleCrossOut()
        assertThat(first.awaitState { it.crossOut }.lessons).containsExactly(Lesson.CROSS)
        first.toggleCrossOut()
        assertThat(runBlocking { settings.current().riddleLessonsDone }).isFalse()
        first.touchNumber(31)
        assertThat(first.awaitState { it.finished }.lessons).isEmpty()
        assertThat(linesDone()).isTrue()

        val next = open(today(Level.INTERMEDIATE)).awaitState()
        assertThat(next.teaching).isFalse()
        assertThat(next.lessons).isEmpty()
    }

    @Test
    fun `a first Riddle won at its first attempt says its goal only, and the next says nothing`() {
        val first = open(today(Level.ADVANCED))
        assertThat(first.awaitState().lessons).containsExactly(Lesson.RIDDLE_GOAL)
        first.typeNumber(924)
        first.enter()
        assertThat(first.awaitState { it.finished }.status).isEqualTo(GameStatus.WON)
        assertThat(linesDone()).isTrue()
        assertThat(open(today(Level.BASE)).awaitState().lessons).isEmpty()
    }

    @Test
    fun `a first Riddle taken up shows its moment's line, on the keypad its own`() {
        val id = today(Level.ADVANCED)
        val first = open(id)
        first.typeNumber(500)
        first.enter()
        assertThat(first.awaitState { it.attempts.size == 1 }.lessons).containsExactly(Lesson.RANGE)
        settle(id) { it.attempts == listOf(500) }
        assertThat(open(id).awaitState().lessons).containsExactly(Lesson.RANGE)
    }

    @Test
    fun `a free first Riddle giving way untried leaves the lines to the next, one left with an attempt ends them`() {
        val untried = (runBlocking { games().freeGame(GameKind.RIDDLE, Level.INTERMEDIATE) } as Free.Begun).id
        assertThat(open(untried).awaitState().lessons).containsExactly(Lesson.RIDDLE_GOAL)
        val drawn = runBlocking { games().newFreeGame(GameKind.RIDDLE, Level.INTERMEDIATE) } as NewFree.Drawn
        val next = open(drawn.id)
        assertThat(next.awaitState().lessons).containsExactly(Lesson.RIDDLE_GOAL)
        val hidden = next.awaitState().game.puzzle.number
        next.touchNumber(next.awaitState().bounds.first { it != hidden })
        settle(drawn.id) { it.attempts.size == 1 }
        assertThat(runBlocking { settings.current().riddleLessonsDone }).isFalse()

        val asked = open(drawn.id, askToLeave = true)
        assertThat(asked.awaitState().asking).isTrue()
        asked.leave()
        assertThat(asked.awaitState { it.finished }.end?.left).isTrue()
        assertThat(linesDone()).isTrue()
    }
}
