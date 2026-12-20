package com.callbackdev.thatsthenumber.widget

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.seconds

/**
 * The card is pushed, never polled (PLANNING.md §8): on a real database and settings file, a move that
 * changes what a row says asks for one redraw, once its write is committed; a move the card does not
 * show (a free game's, a daily's at another level than the player's) and a game begun with no move ask
 * for none. The player's level and the dress, which the card draws with, ask for one each.
 */
@RunWith(AndroidJUnit4::class)
class WidgetUpdaterTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-30T21:30").atZone(rome).toInstant(), rome)
    private val today = LocalDate.of(2026, 12, 30)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var database: ThatsTheNumberDatabase
    private lateinit var settings: SettingsRepository
    private lateinit var games: GameRepository
    private lateinit var updater: WidgetUpdater

    @Before
    fun open() {
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settings = SettingsRepository(
            PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("settings.preferences_pb") },
        )
        games = GameRepository(database) { DailyCalendar(clock) }
        updater = WidgetUpdater(context, games, settings, DayTicker { DailyCalendar(clock) })
    }

    @After
    fun close() {
        scope.cancel()
        database.close()
    }

    /** An attempt in riddle [id] that misses: a number still standing that is not the hidden one. */
    private suspend fun miss(id: Long) {
        val state = checkNotNull(games.load(id)).state as RiddleState
        val x = Riddle.bounds(state).first { it != state.puzzle.number && it !in state.attempts }
        games.save(id, (Riddle.play(state, x) as RiddlePlay.Accepted).state)
    }

    /** What has not changed the card has had time to say so: the writes go through Room's own threads. */
    private suspend fun settled() = delay(SETTLE_MILLIS)

    @Test
    fun `a move that changes a row asks for a redraw, and one the card does not show asks for none`() =
        runBlocking<Unit> {
            updater.redraws().test(timeout = 10.seconds) {
                // What the card drew first is read before anything changes: it is never a redraw.
                settled()
                // Today's Riddle at the player's level, begun with no move: still "Waiting".
                val counted = games.dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, today)
                settled()
                expectNoEvents()

                // Its first attempt: "Under way · 1 of 5".
                miss(counted)
                awaitItem()

                // A free game's attempt, and a daily's at a level the player does not play: not on the card.
                miss(games.freeGame(GameKind.RIDDLE, Level.INTERMEDIATE).id)
                miss(games.dailyGame(GameKind.RIDDLE, Level.BASE, today))
                settled()
                expectNoEvents()

                // The second attempt: "Under way · 2 of 5".
                miss(counted)
                awaitItem()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `the player's level and the dress, which the card draws with, each ask for a redraw`() = runBlocking<Unit> {
        updater.redraws().test(timeout = 10.seconds) {
            // What the card drew first is read before anything changes: it is never a redraw.
            settled()
            settings.setLevel(GameKind.TARGET, Level.ADVANCED)
            awaitItem()
            settings.setPalette(AppPalette.PAPER)
            awaitItem()
            // Something the card does not draw.
            settings.setSound(false)
            settled()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `what the card draws is today's card, at the player's level`() = runBlocking<Unit> {
        val id = games.dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, today)
        miss(id)
        val drawn = updater.drawn().first { it.today?.rows?.get(1)?.moves == 1 }
        val card = checkNotNull(drawn.today)
        assertThat(card.date).isEqualTo(today)
        assertThat(card.number).isEqualTo(13)
        assertThat(card.rows.map { it.kind }).containsExactly(GameKind.TARGET, GameKind.RIDDLE).inOrder()
        assertThat(card.rows.map { it.level }).containsExactly(Level.INTERMEDIATE, Level.INTERMEDIATE)
    }

    private companion object {
        const val SETTLE_MILLIS = 600L
    }
}
