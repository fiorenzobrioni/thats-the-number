package com.callbackdev.thatsthenumber.feature.game.target

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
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
 * The guided first game played through Target's view model, Room and the real engine (PLANNING.md
 * §4.17): its lessons as the hand moves, a refusal's until the next touch, taken up after the
 * process is gone on its moment's lesson, played to its win, and found in no counted game.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class GuidedViewModelTest {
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

    private fun guided(): Long = runBlocking { games().guidedGame() }

    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle()) =
        TargetViewModel(id, false, saved, games(), settings)

    private fun TargetViewModel.awaitState(until: (TargetUiState) -> Boolean = { true }): TargetUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun kept(id: Long): TargetState = runBlocking { checkNotNull(games().load(id)).state as TargetState }

    private fun settle(id: Long, done: (TargetState) -> Boolean) {
        repeat(1_000) {
            if (done(kept(id))) return
            Thread.sleep(10)
        }
        error("the game's moves were not saved")
    }

    /** The place of [value] on the page's table, the [nth] of its kind. */
    private fun TargetViewModel.place(value: Int, nth: Int = 0): Int =
        awaitState().tiles.withIndex().filter { it.value.value == value }[nth].index

    @Test
    fun `its lessons follow the hand, a refusal's until the next touch`() {
        val id = guided()
        val page = open(id)
        assertThat(page.awaitState().lessons).containsExactly(Lesson.GOAL)
        assertThat(page.awaitState().setup).isEqualTo(Guided.setup)

        page.touchNumber(page.place(8))
        assertThat(page.awaitState().lessons).containsExactly(Lesson.OPERATION)
        page.touchOperation(Operation.MINUS)
        page.touchNumber(page.place(3))
        page.touchNumber(page.place(7))
        page.touchOperation(Operation.MINUS)
        page.touchNumber(page.place(2))
        // Two fives, the first chosen (7 − 2 made it): their difference is refused, and said to cost nothing.
        page.touchOperation(Operation.MINUS)
        page.touchNumber(page.place(5, nth = 1))
        val refused = page.awaitState { Lesson.REFUSED in it.lessons }
        assertThat(refused.lessons).containsExactly(Lesson.REFUSED)
        assertThat(refused.line).isEqualTo(TargetLine.MakesZero)
        // The next touch, even one that plays nothing (the five chosen let go), takes the lesson
        // away; the line keeps the refusal.
        page.touchNumber(page.place(5, nth = 0))
        val after = page.awaitState { Lesson.REFUSED !in it.lessons }
        assertThat(after.lessons).containsExactly(Lesson.FAR)
        assertThat(after.line).isEqualTo(TargetLine.MakesZero)
    }

    @Test
    fun `taken up after the process is gone, on its moment's lesson`() {
        val id = guided()
        val first = open(id)
        first.touchNumber(first.place(7))
        first.touchOperation(Operation.TIMES)
        first.touchNumber(first.place(8))
        assertThat(first.awaitState { it.equations.size == 1 }.lessons).containsExactly(Lesson.FAR)
        settle(id) { it.steps.size == 1 }

        // A new page, with nothing saved: the process gone, the game read from the database.
        val again = open(id)
        assertThat(again.awaitState().lessons).containsExactly(Lesson.FAR)
        assertThat(runBlocking { games().guidedGame() }).isEqualTo(id)
    }

    @Test
    fun `played to its win, it is in no counted game`() {
        val id = guided()
        val page = open(id)
        page.touchNumber(page.place(8))
        page.touchOperation(Operation.PLUS)
        page.touchNumber(page.place(3))
        page.touchOperation(Operation.PLUS)
        page.touchNumber(page.place(2))
        val won = page.awaitState { it.finished }
        assertThat(won.status).isEqualTo(GameStatus.WON)
        assertThat(won.lessons).containsExactly(Lesson.UNUSED, Lesson.DONE).inOrder()
        assertThat(won.end?.next?.startPlaying).isTrue()
        assertThat(won.shareable).isFalse()
        assertThat(won.milestones).isEmpty()
        settle(id) { it.status == GameStatus.WON }

        runBlocking {
            assertThat(ProgressRepository(database).games.first()).isEmpty()
            assertThat(ProgressRepository(database).milestones.first()).isEmpty()
            assertThat(games().counted(DAY.minusYears(1), DAY.plusYears(1)).first()).isEmpty()
            assertThat(games().dailies(DAY).first()).isEmpty()
            assertThat(games().freeUnderWay().first()).isEmpty()
            assertThat(games().latestFreeKind().first()).isNull()
            // Over, it is begun anew from its door.
            assertThat(games().guidedGame()).isNotEqualTo(id)
            assertThat(games().hasEnded(GameKind.RIDDLE)).isFalse()
        }
    }
}
