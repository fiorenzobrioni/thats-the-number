package com.callbackdev.thatsthenumber.shell

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Script
import com.callbackdev.thatsthenumber.feature.game.GameUiState
import com.callbackdev.thatsthenumber.feature.game.GameViewModel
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
 * Phase 1's acceptance from the start page (PLANNING.md §11): today's number of each script opened
 * from its row, played, left in the middle and taken up again, the row saying each time how the
 * game stands. Through the two pages' view models, Room and the real engine, on the first daily's
 * date: 20 230 = 2 · 5 · 7 · 17 · 17, 3969 and 717 = DCCXVII (`tools/reference/daily.py`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class StartViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)
    private var clock: Clock = at("2026-12-18T21:30")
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
        // The models' flows run where they are fed, so each call's state is there when it returns.
        Dispatchers.setMain(Dispatchers.Unconfined)
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun close() {
        database.close()
        settingsScope.cancel()
        Dispatchers.resetMain()
    }

    private fun games() = GameRepository(database) { DailyCalendar(clock) }

    private fun startPage() = StartViewModel(DayTicker { DailyCalendar(clock) }, games())

    private fun gamePage(id: Long) = GameViewModel(id, false, SavedStateHandle(), games(), settings)

    private fun GameViewModel.awaitState(until: (GameUiState) -> Boolean = { true }): GameUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun GameViewModel.play(row: List<Int>) {
        row.forEach(::type)
        enter()
    }

    private fun StartUiState.of(script: Script) = dailies.single { it.script == script }.state

    @Test
    fun `the first daily's date has its three numbers to play`() = runBlocking {
        startPage().state.filterNotNull().test {
            val page = awaitItem()
            assertThat(page.date).isEqualTo(first)
            assertThat(page.dailies).containsExactly(
                DailyUi(Script.FACTORS, 1, DailyState.ToPlay),
                DailyUi(Script.DIGITS, 1, DailyState.ToPlay),
                DailyUi(Script.NUMERALS, 1, DailyState.ToPlay),
            ).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the day before the first daily has none`() = runBlocking {
        clock = at("2026-12-17T12:00")
        startPage().state.filterNotNull().test {
            assertThat(awaitItem()).isEqualTo(StartUiState(LocalDate.of(2026, 12, 17), emptyList()))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a later day has its own number`() = runBlocking {
        clock = at("2026-12-20T08:00")
        startPage().state.filterNotNull().test {
            assertThat(awaitItem().dailies.map { it.number }).containsExactly(3, 3, 3)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `each script's number played from its row, left in the middle and taken up again`() = runBlocking {
        val start = startPage()
        start.state.filterNotNull().test {
            assertThat(awaitItem().dailies.map { it.state }.distinct()).containsExactly(DailyState.ToPlay)

            // Factors: opened, a row played, left; the row says it is under way.
            val factors = start.open(Script.FACTORS, first)
            gamePage(factors).run {
                awaitState()
                play(listOf(2, 2, 3, 5, 7))
                awaitState { it.rows.size == 1 }
            }
            assertThat(awaitItem().of(Script.FACTORS)).isEqualTo(DailyState.UnderWay)

            // The same row opens the same game, with its row; it is found at the second.
            assertThat(start.open(Script.FACTORS, first)).isEqualTo(factors)
            gamePage(factors).run {
                assertThat(awaitState().rows.single().value).isEqualTo(420)
                play(listOf(2, 5, 7, 17, 17))
                assertThat(awaitState { it.finished }.status).isEqualTo(GameStatus.WON)
            }
            assertThat(awaitItem().of(Script.FACTORS)).isEqualTo(DailyState.Found(2))

            // Digits: 3025 = 55², then left; taken up, 3969 = 63².
            val digits = start.open(Script.DIGITS, first)
            gamePage(digits).run {
                awaitState()
                play(listOf(3, 0, 2, 5))
                awaitState { it.rows.size == 1 }
            }
            assertThat(awaitItem().of(Script.DIGITS)).isEqualTo(DailyState.UnderWay)
            gamePage(start.open(Script.DIGITS, first)).run {
                assertThat(awaitState().rows).hasSize(1)
                play(listOf(3, 9, 6, 9))
                awaitState { it.finished }
            }
            assertThat(awaitItem().of(Script.DIGITS)).isEqualTo(DailyState.Found(2))

            // Numerals: DCCLXXX and DCCXXII, then left; taken up, and its four attempts end.
            val numerals = start.open(Script.NUMERALS, first)
            val letters = "IVXLCDM"
            fun numeral(text: String) = text.map(letters::indexOf)
            gamePage(numerals).run {
                awaitState()
                play(numeral("DCCLXXX"))
                awaitState { it.rows.size == 1 }
            }
            assertThat(awaitItem().of(Script.NUMERALS)).isEqualTo(DailyState.UnderWay)
            gamePage(start.open(Script.NUMERALS, first)).run {
                assertThat(awaitState().rows.single().value).isEqualTo(780)
                play(numeral("DCCXXII"))
                awaitState { it.rows.size == 2 }
                play(numeral("DCCXIII"))
                awaitState { it.rows.size == 3 }
                play(numeral("DCCCXII"))
                assertThat(awaitState { it.finished }.status).isEqualTo(GameStatus.LOST)
            }
            // The rows between are under way still; the last is the one that ends it.
            assertThat(awaitItemWhere { it.of(Script.NUMERALS) == DailyState.Missed }.dailies)
                .containsExactly(
                    DailyUi(Script.FACTORS, 1, DailyState.Found(2)),
                    DailyUi(Script.DIGITS, 1, DailyState.Found(2)),
                    DailyUi(Script.NUMERALS, 1, DailyState.Missed),
                ).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a game opened and not played is still to play`() = runBlocking {
        val start = startPage()
        val id = start.open(Script.DIGITS, first)
        gamePage(id).awaitState()
        start.state.filterNotNull().test {
            assertThat(awaitItem().of(Script.DIGITS)).isEqualTo(DailyState.ToPlay)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a game begun before midnight is opened from its own day's page`() = runBlocking {
        clock = at("2026-12-18T23:59")
        val start = startPage()
        val shown = start.state.filterNotNull().first()
        // Midnight passes with the page still showing the 18th: the touch opens the 18th's game.
        clock = at("2026-12-19T00:00")
        val id = start.open(Script.FACTORS, shown.date)
        assertThat(gamePage(id).awaitState().dailyNumber).isEqualTo(1)
        // And the new day's page has its own.
        val next = startPage()
        assertThat(next.state.filterNotNull().first().dailies.map { it.number }).containsExactly(2, 2, 2)
        assertThat(
            gamePage(next.open(Script.FACTORS, LocalDate.of(2026, 12, 19))).awaitState().dailyNumber,
        ).isEqualTo(2)
    }

    /** The first item for which [until] holds, whatever came before it. */
    private suspend fun ReceiveTurbine<StartUiState>.awaitItemWhere(until: (StartUiState) -> Boolean): StartUiState {
        while (true) {
            val item = awaitItem()
            if (until(item)) return item
        }
    }
}
