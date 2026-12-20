package com.callbackdev.thatsthenumber.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Provider

/**
 * The card's rows as TalkBack reads them through a day (PLANNING.md §8; §11, Phase 3, step 7): on a
 * real database and settings file, today's two games played as their pages save them, the card read
 * by its loader as a launcher draws it, and every view it describes read in its order, in each of
 * its three forms (tall, a row, one cell), at each moment of the day: nothing played, a Target under
 * way, the Target found with help, the Riddle missed. Wednesday 30 December 2026 is the 13th day.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB")
class CardTalkBackTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-30T21:30").atZone(rome).toInstant(), rome)
    private val today = LocalDate.of(2026, 12, 30)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var database: ThatsTheNumberDatabase
    private lateinit var games: GameRepository
    private lateinit var loader: WidgetModelLoader

    @Before
    fun open() {
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val settings = SettingsRepository(
            PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("settings.preferences_pb") },
        )
        games = GameRepository(database) { DailyCalendar(clock) }
        loader = WidgetModelLoader(games, settings, WidgetLookStore(context), Provider { DailyCalendar(clock) })
    }

    @After
    fun close() {
        scope.cancel()
        database.close()
    }

    /** What TalkBack reads of the card on [size], view by view, as it stands now. */
    private fun read(size: DpSize): List<String> {
        val model = runBlocking { loader.load(CARD) }
        return describedViews(context, size) { TodayCardContent(model) }
    }

    /** Today's Target, played as its page saves it: each step the help's, to the number found. */
    private suspend fun playTarget(steps: Int) {
        val id = games.dailyGame(GameKind.TARGET, Level.INTERMEDIATE, today)
        var state = checkNotNull(games.load(id)).state as TargetState
        repeat(steps) { if (!state.status.finished) state = state.withHelp() }
        games.save(id, state)
    }

    /** Today's Riddle missed: every attempt a number still standing that is not the hidden one. */
    private suspend fun missRiddle() {
        val id = games.dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, today)
        var state = checkNotNull(games.load(id)).state as RiddleState
        while (!state.status.finished) {
            val x = Riddle.bounds(state).first { it != state.puzzle.number && it !in state.attempts }
            state = (Riddle.play(state, x) as RiddlePlay.Accepted).state
        }
        games.save(id, state)
    }

    private fun TargetState.withHelp(): TargetState {
        val (helped, help) = Target.help(this)
        val step = (help as TargetHelp.Next).step
        return (Target.play(helped, step) as TargetPlay.Accepted).state
    }

    @Test
    fun `nothing played yet, each row says its game is to play`() {
        val rows = listOf("Target, Intermediate: to play.", "Riddle, Intermediate: to play.")
        assertThat(read(Grants.FourByTwo)).containsExactly("Today’s numbers · #13", *rows.toTypedArray()).inOrder()
        assertThat(read(Grants.FourByOne)).containsExactlyElementsIn(rows).inOrder()
        assertThat(read(Grants.OneByOne)).containsExactly("Today’s numbers · #13", *rows.toTypedArray()).inOrder()
    }

    @Test
    fun `a Target under way, then found with help, then the Riddle missed`() = runBlocking<Unit> {
        playTarget(steps = 1)
        assertThat(read(Grants.FourByTwo)).containsExactly(
            "Today’s numbers · #13",
            "Target, Intermediate: under way, 1 step made.",
            "Riddle, Intermediate: to play.",
        ).inOrder()

        playTarget(steps = 10)
        val found = "Target, Intermediate: found with help."
        assertThat(read(Grants.FourByTwo)).containsExactly(
            "Today’s numbers · #13",
            found,
            "Riddle, Intermediate: to play.",
            "In a row: Target 1 · Riddle 0",
        ).inOrder()

        missRiddle()
        val rows = arrayOf(found, "Riddle, Intermediate: missed.")
        assertThat(read(Grants.FourByTwo))
            .containsExactly("Today’s numbers · #13", *rows, "In a row: Target 1 · Riddle 0").inOrder()
        // A row of one line keeps the streaks and leaves the day's number to its rows.
        assertThat(read(Grants.FourByOne)).containsExactly(*rows, "In a row: Target 1 · Riddle 0").inOrder()
        // One cell says the day and both rows, whatever it can show of them.
        assertThat(read(Grants.OneByOne)).containsExactly("Today’s numbers · #13", *rows).inOrder()
    }

    @Test
    @Config(qualifiers = "it-rIT")
    fun `in Italian`() = runBlocking<Unit> {
        playTarget(steps = 10)
        missRiddle()
        assertThat(read(Grants.FourByTwo)).containsExactly(
            "I numeri di oggi · #13",
            "Bersaglio, Intermedio: trovato con aiuto.",
            "Indovinello, Intermedio: mancato.",
            "Di fila: Bersaglio 1 · Indovinello 0",
        ).inOrder()
    }

    private companion object {
        const val CARD = 1
    }
}
