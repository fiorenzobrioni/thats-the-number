package com.callbackdev.thatsthenumber.feature.home

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Script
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
 * The start page's model through the real engine, Room and the settings' file (PLANNING.md §7.12,
 * §7.13, §11 Phase 2 step 5): today's three rows as their games are played, the streaks, the
 * calendar turned and a day opened, free play, Hard, and midnight passing with the page open.
 *
 * Phase 1's acceptance from the start page lives here too: today's number of each script opened
 * from its row, played, left in the middle and taken up again, the row saying each time how the
 * game stands. The game page's part is played through the engine and the repository, as the page's
 * model plays it (`:feature:game` tests that model). On the first daily's date: 20 230 =
 * 2 · 5 · 7 · 17 · 17, 3969 and 717 = DCCXVII (`tools/reference/daily.py`).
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

    private fun page(saved: SavedStateHandle = SavedStateHandle()) =
        HomeViewModel(DayTicker { DailyCalendar(clock) }, games, settings, saved)

    private fun HomeViewModel.await(until: (HomeUiState) -> Boolean = { true }): HomeUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    /** What a touch opened, once the repository has answered. */
    private fun opened(touch: ((Long) -> Unit) -> Unit): Long = runBlocking {
        val id = CompletableDeferred<Long>()
        touch { id.complete(it) }
        withTimeout(10_000) { id.await() }
    }

    /** Game [id] played on by [rows], as the game page plays and saves it, row after row. */
    private fun play(id: Long, vararg rows: List<Int>) = runBlocking {
        for (row in rows) {
            val kept = checkNotNull(games.load(id)).state
            val played = Game.play(kept, row)
            check(played is Play.Accepted) { "$row was refused: $played" }
            games.save(id, played.state)
        }
    }

    private fun found(script: Script, date: LocalDate): List<Int> = Game.hidden(checkNotNull(Dailies.of(script, date)))

    private fun numeral(text: String) = text.map(Roman.LETTERS::indexOf)

    private fun HomeUiState.row(script: Script): DayRowUi = checkNotNull(today).rows.single { it.script == script }

    @Test
    fun `the first daily's date has its three numbers to play`() {
        val page = page().await()
        assertThat(page.date).isEqualTo(first)
        val today = checkNotNull(page.today)
        assertThat(today.number).isEqualTo(1)
        assertThat(
            today.rows.map {
                it.script
            },
        ).containsExactly(Script.FACTORS, Script.DIGITS, Script.NUMERALS).inOrder()
        assertThat(today.rows.map { it.result }.distinct()).containsExactly(DayResult.NOT_PLAYED)
        assertThat(today.next?.script).isEqualTo(Script.FACTORS)
        assertThat(today.hard).isFalse()
        assertThat(page.streaks).containsExactly(0, 0, 0)
        assertThat(page.month.month).isEqualTo(YearMonth.of(2026, 12))
        assertThat(page.free.first).isEqualTo(Script.FACTORS)
        assertThat(page.free.underWay).isEmpty()
    }

    @Test
    fun `the day before the first daily has no card`() {
        clock = at("2026-12-17T12:00")
        val page = page().await()
        assertThat(page.today).isNull()
        assertThat(page.month.month).isEqualTo(YearMonth.of(2026, 12))
        assertThat(page.month.days.none { it.playable }).isTrue()
    }

    @Test
    fun `a later day has its own number`() {
        clock = at("2026-12-20T08:00")
        assertThat(page().await().today?.number).isEqualTo(3)
    }

    @Test
    fun `each script's number played from its row, left in the middle and taken up again`() {
        val start = page()
        start.await()

        // Factors: opened, a row played, left; the row says it is under way, 1 of 6.
        val factors = opened { start.openDaily(Script.FACTORS, first, it) }
        play(factors, listOf(2, 2, 3, 5, 7))
        start.await { it.row(Script.FACTORS).result == DayResult.UNDER_WAY }.let {
            assertThat(it.row(Script.FACTORS).used).isEqualTo(1)
            // The thing to do today is to take it up.
            assertThat(it.today?.next?.script).isEqualTo(Script.FACTORS)
        }
        // The same row opens the same game, with its row; it is found at the second.
        assertThat(opened { start.openDaily(Script.FACTORS, first, it) }).isEqualTo(factors)
        assertThat(runBlocking { games.load(factors) }?.state?.rows).hasSize(1)
        play(factors, listOf(2, 5, 7, 17, 17))
        start.await { it.row(Script.FACTORS).result == DayResult.FOUND }.let {
            assertThat(it.row(Script.FACTORS).used).isEqualTo(2)
            assertThat(it.today?.next?.script).isEqualTo(Script.DIGITS)
            assertThat(it.streaks).containsExactly(1, 0, 0).inOrder()
        }

        // Digits: 3025 = 55², then left; taken up, 3969 = 63².
        val digits = opened { start.openDaily(Script.DIGITS, first, it) }
        play(digits, listOf(3, 0, 2, 5))
        start.await { it.row(Script.DIGITS).result == DayResult.UNDER_WAY }
        assertThat(opened { start.openDaily(Script.DIGITS, first, it) }).isEqualTo(digits)
        play(digits, listOf(3, 9, 6, 9))
        start.await { it.row(Script.DIGITS).result == DayResult.FOUND }

        // Numerals: DCCLXXX, then left; taken up, and its four attempts end.
        val numerals = opened { start.openDaily(Script.NUMERALS, first, it) }
        play(numerals, numeral("DCCLXXX"))
        start.await { it.row(Script.NUMERALS).result == DayResult.UNDER_WAY }.let {
            assertThat(it.row(Script.NUMERALS).used).isEqualTo(1)
            assertThat(it.row(Script.NUMERALS).setup.attempts).isEqualTo(4)
        }
        assertThat(opened { start.openDaily(Script.NUMERALS, first, it) }).isEqualTo(numerals)
        play(numerals, numeral("DCCXXII"), numeral("DCCXIII"), numeral("DCCCXII"))
        val over = start.await { it.row(Script.NUMERALS).result == DayResult.MISSED }
        assertThat(checkNotNull(over.today).rows.map { it.result })
            .containsExactly(DayResult.FOUND, DayResult.FOUND, DayResult.MISSED).inOrder()
        // The three over: no button, and the calendar's today says the same.
        assertThat(over.today?.next).isNull()
        assertThat(over.month.days.single { it.date == first }.scripts.map { it.result })
            .containsExactly(DayResult.FOUND, DayResult.FOUND, DayResult.MISSED).inOrder()
        assertThat(over.streaks).containsExactly(1, 1, 0).inOrder()
        assertThat(over.month.found).isEqualTo(2)
        assertThat(over.month.missed).isEqualTo(1)
    }

    @Test
    fun `a game opened and not played is still to play`() {
        val start = page()
        val id = opened { start.openDaily(Script.DIGITS, first, it) }
        assertThat(runBlocking { games.load(id) }?.state?.rows).isEmpty()
        assertThat(start.await().row(Script.DIGITS).result).isEqualTo(DayResult.NOT_PLAYED)
    }

    @Test
    fun `a game begun before midnight is opened from its own day's page`() {
        clock = at("2026-12-18T23:59")
        val start = page()
        val shown = start.await()
        // Midnight passes with the page still showing the 18th: the touch opens the 18th's game.
        clock = at("2026-12-19T00:00")
        val id = opened { start.openDaily(Script.FACTORS, shown.date, it) }
        assertThat(runBlocking { games.load(id) }?.state?.setup?.dailyNumber).isEqualTo(1)
    }

    @Test
    fun `midnight passes with the page open, and the page is the new day's`() {
        clock = at("2026-12-18T23:59:59")
        val start = page()
        val before = start.await()
        assertThat(before.today?.number).isEqualTo(1)
        play(opened { start.openDaily(Script.FACTORS, first, it) }, found(Script.FACTORS, first))
        assertThat(start.await { it.row(Script.FACTORS).result == DayResult.FOUND }.streaks)
            .containsExactly(1, 0, 0).inOrder()

        // The ticker waits until midnight, reads the clock again, and the page follows.
        clock = at("2026-12-19T00:00:01")
        val after = start.await { it.date == first.plusDays(1) }
        assertThat(after.today?.number).isEqualTo(2)
        assertThat(checkNotNull(after.today).rows.map { it.result }.distinct()).containsExactly(DayResult.NOT_PLAYED)
        // Yesterday's found keeps its streak standing, to be kept going today.
        assertThat(after.streaks).containsExactly(1, 0, 0).inOrder()
        assertThat(after.keepGoing).isTrue()
        // The calendar's today is the new day, and yesterday a day gone by with its result.
        val days = after.month.days.associateBy { it.date }
        assertThat(days.getValue(first.plusDays(1)).place).isEqualTo(DayPlace.TODAY)
        assertThat(days.getValue(first).scripts.first().result).isEqualTo(DayResult.FOUND)
    }

    @Test
    fun `a day caught up from the archive is its day's result, and no streak's`() {
        clock = at("2026-12-20T10:00")
        val start = page()
        start.await()
        val day = first.plusDays(1)
        play(opened { start.openDaily(Script.DIGITS, day, it) }, found(Script.DIGITS, day))
        play(opened { start.openDaily(Script.DIGITS, day.plusDays(1), it) }, found(Script.DIGITS, day.plusDays(1)))
        val page = start.await { it.row(Script.DIGITS).result == DayResult.FOUND }
        val caught = page.month.days.single { it.date == day }.scripts.single { it.script == Script.DIGITS }
        assertThat(caught.result).isEqualTo(DayResult.FOUND)
        assertThat(caught.caughtUp).isTrue()
        assertThat(page.month.caughtUp).isEqualTo(1)
        // Today's found counts; the day before, caught up, does not carry it further.
        assertThat(page.streaks).containsExactly(0, 1, 0).inOrder()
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

        // A day opened shows its three rows, each to play from the archive.
        start.toggleDay(first)
        val opened = checkNotNull(start.await { it.opened != null }.opened)
        assertThat(opened.date).isEqualTo(first)
        assertThat(opened.number).isEqualTo(1)
        assertThat(opened.rows.map { it.action }.distinct()).containsExactly(DayAction.PLAY)
        assertThat(opened.rows.none { it.today }).isTrue()

        // A row played: the day's row says how it stands, and what a touch does now.
        play(opened { start.openDaily(Script.FACTORS, first, it) }, listOf(2, 2, 3, 5, 7))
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

        // A day ahead or before the first is never opened.
        start.toggleDay(LocalDate.of(2027, 1, 20))
        assertThat(start.await().opened).isNull()
    }

    @Test
    fun `a free number is drawn, taken up, and asked over before a new one`() {
        val start = page()
        start.setLevel(Script.DIGITS, Level.BASE)
        start.await { it.free.level(Script.DIGITS) == Level.BASE }

        // Play a number: drawn at the level set; never tried, it is not shown as under way.
        val drawn = opened { start.newFree(Script.DIGITS, it, onAsk = { error("nothing to ask over") }) }
        val setup = checkNotNull(runBlocking { games.load(drawn) }).state.setup
        assertThat(setup.level).isEqualTo(Level.BASE)
        assertThat(setup.tiles).isEqualTo(3)
        assertThat(start.await().free.underWay).isEmpty()

        // A row played: under way, at Base, 1 of 6; free play shows Digits first.
        val wrong = (100..999).map { n -> n.toString().map { it - '0' } }
            .first { row -> Game.play(Game.start(setup), row) is Play.Accepted && row != Game.hidden(setup) }
        play(drawn, wrong)
        val playing = start.await { Script.DIGITS in it.free.underWay }
        assertThat(playing.free.underWay.getValue(Script.DIGITS)).isEqualTo(FreeUnderWayUi(Level.BASE, 1, 6))
        assertThat(playing.free.first).isEqualTo(Script.DIGITS)

        // Taken up, it is the same game; a new one asks over it first.
        assertThat(opened { start.takeUpFree(Script.DIGITS, it) }).isEqualTo(drawn)
        assertThat(opened { start.newFree(Script.DIGITS, onOpened = { error("asked first") }, onAsk = it) })
            .isEqualTo(drawn)
    }

    @Test
    fun `free play shows first the script played last`() {
        val start = page()
        val id = opened { start.newFree(Script.NUMERALS, it, onAsk = { error("nothing to ask over") }) }
        play(id, Game.hidden(checkNotNull(runBlocking { games.load(id) }).state.setup))
        assertThat(runBlocking { games.load(id) }?.state?.status).isEqualTo(GameStatus.WON)
        assertThat(start.await { it.free.first == Script.NUMERALS }.free.underWay).isEmpty()
    }

    @Test
    fun `Hard is kept, and said while a number of today is not yet begun`() {
        val start = page()
        start.setHard(true)
        val hard = start.await { it.hard }
        assertThat(hard.today?.hard).isTrue()
        assertThat(hard.free.hard).isTrue()
        for (script in Script.entries) play(opened { start.openDaily(script, first, it) }, found(script, first))
        val over = start.await { s -> s.today?.rows?.all { it.result == DayResult.FOUND } == true }
        assertThat(over.today?.hard).isFalse()
        assertThat(over.hard).isTrue()
        assertThat(over.streaks).containsExactly(1, 1, 1).inOrder()
        assertThat(over.keepGoing).isFalse()
        start.setHard(false)
        assertThat(start.await { !it.hard }.free.hard).isFalse()
    }

    @Test
    fun `a missed day caught up from the calendar does not mend the streak`() {
        // Phase 2's acceptance (PLANNING.md §11): the day before yesterday missed, yesterday caught
        // up and found, today found: a streak of one.
        val today = first.plusDays(2)
        clock = at("2026-12-18T20:00")
        val start = page()
        val missed = opened { start.openDaily(Script.FACTORS, first, it) }
        play(missed, *List(6) { listOf(2, 2, 2, 2, 2) }.toTypedArray())
        assertThat(start.await { it.row(Script.FACTORS).result == DayResult.MISSED }.streaks.first()).isEqualTo(0)

        clock = at("2026-12-20T09:00")
        val later = page()
        later.await { it.date == today }
        later.toggleDay(first.plusDays(1))
        play(
            opened {
                later.openDaily(Script.FACTORS, first.plusDays(1), it)
            },
            found(Script.FACTORS, first.plusDays(1)),
        )
        play(opened { later.openDaily(Script.FACTORS, today, it) }, found(Script.FACTORS, today))
        val page = later.await { it.row(Script.FACTORS).result == DayResult.FOUND }
        assertThat(page.streaks.first()).isEqualTo(1)
        val yesterday = checkNotNull(page.opened).rows.first()
        assertThat(yesterday.result).isEqualTo(DayResult.FOUND)
        assertThat(yesterday.caughtUp).isTrue()
        assertThat(page.month.days.single { it.date == first }.scripts.first().result).isEqualTo(DayResult.MISSED)
    }

    @Test
    fun `a free game at each level of each script, played to its end from the start page`() {
        // Phase 2's acceptance (PLANNING.md §11): nine games through the models and Room.
        val start = page()
        start.await()
        for (script in Script.entries) {
            for (level in Level.entries) {
                start.setLevel(script, level)
                start.await { it.free.level(script) == level }
                val id = opened { start.newFree(script, it, onAsk = { error("nothing to ask over") }) }
                val setup = checkNotNull(runBlocking { games.load(id) }).state.setup
                assertThat(setup.script).isEqualTo(script)
                assertThat(setup.level).isEqualTo(level)
                play(id, Game.hidden(setup))
                assertThat(runBlocking { games.load(id) }?.state?.status).isEqualTo(GameStatus.WON)
                val after = start.await { it.free.first == script }
                assertThat(after.free.underWay).isEmpty()
            }
        }
        // Free games are no day's: the calendar and the streaks never saw them.
        val page = start.await()
        assertThat(page.streaks).containsExactly(0, 0, 0)
        assertThat(page.month.found).isEqualTo(0)
    }
}
