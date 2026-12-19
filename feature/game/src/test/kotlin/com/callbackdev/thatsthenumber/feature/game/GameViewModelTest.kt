package com.callbackdev.thatsthenumber.feature.game

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.script.members
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.callbackdev.thatsthenumber.feature.game.Games.FIRST
import com.callbackdev.thatsthenumber.feature.game.Games.digits
import com.callbackdev.thatsthenumber.feature.game.Games.numeral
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
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Phase 1's acceptance, in the JVM (PLANNING.md §11): today's number of each script played, closed
 * in the middle and taken up again, through the page's view model, Room and the real engine. The
 * numbers are the first dailies' (`tools/reference/daily.py`): 20 230 = 2 · 5 · 7 · 17 · 17,
 * 3969, a square, and 717 = DCCXVII.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class GameViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(LocalDateTime.parse("2026-12-18T21:30").atZone(rome).toInstant(), rome)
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
        // it returns. On Room's own threads a game just read was still on its way to the page when
        // the test typed its first keys, and once in some hundreds of runs the keys were not yet
        // in the state the test read.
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

    private fun today(script: Script): Long = runBlocking { games().dailyGame(script, FIRST) }

    /** The page opened on the game: a view model of its own, as a page that was closed gets. */
    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle(), askToLeave: Boolean = false) =
        GameViewModel(id, askToLeave, saved, games(), settings)

    /** The model's state once it is loaded and [until] holds. */
    private fun GameViewModel.awaitState(until: (GameUiState) -> Boolean = { true }): GameUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun GameViewModel.play(row: List<Int>) {
        row.forEach(::type)
        enter()
    }

    /** The rows the view model saved are in the database: the next model reads what they wrote. */
    private fun settle(id: Long, rows: Int) = runBlocking {
        repeat(1_000) {
            if ((games().load(id)?.state?.rows?.size ?: 0) >= rows) return@runBlocking
            Thread.sleep(10)
        }
        error("the game's rows were not saved")
    }

    @Test
    fun `Factors played, closed in the middle and taken up again`() {
        val id = today(Script.FACTORS)
        val first = open(id)
        assertThat(first.awaitState().rows).isEmpty()

        // Typed out of order: the row is one, however it was typed.
        first.play(listOf(7, 5, 3, 2, 2))
        val afterOne = first.awaitState { it.rows.size == 1 }
        assertThat(afterOne.rows.single().symbols).containsExactly("2", "2", "3", "5", "7").inOrder()
        assertThat(afterOne.rows.single().value).isEqualTo(420)
        assertThat(afterOne.typing.symbols).isEmpty()
        settle(id, rows = 1)

        // The page is closed: another view model, another repository, the same database.
        val second = open(id)
        val taken = second.awaitState()
        assertThat(taken.rows).isEqualTo(afterOne.rows)
        assertThat(taken.status).isEqualTo(GameStatus.PLAYING)
        assertThat(taken.keyboard.flatten().single { it.symbol == "2" }.mark).isEqualTo(Mark.RIGHT)

        second.play(listOf(2, 5, 7, 17, 17))
        val found = second.awaitState { it.finished }
        assertThat(found.status).isEqualTo(GameStatus.WON)
        assertThat(found.end?.number).isEqualTo(20_230)
        settle(id, rows = 2)

        // And once more: a game over is a game over, with its rows.
        val third = open(id).awaitState()
        assertThat(third.status).isEqualTo(GameStatus.WON)
        assertThat(third.rows).hasSize(2)
        assertThat(third.attemptsUsed).isEqualTo(2)
    }

    @Test
    fun `Digits played, a row refused, closed and taken up again`() {
        val id = today(Script.DIGITS)
        val first = open(id)
        first.awaitState()

        // 3000 is not a square: said, and it costs nothing.
        first.play(digits("3000"))
        val refused = first.awaitState { it.refusal != null }
        assertThat(refused.rows).isEmpty()
        assertThat(refused.typing.symbols).containsExactly("3", "0", "0", "0").inOrder()
        assertThat(refused.refusal).isInstanceOf(RefusalUi.NotInFamily::class.java)

        // Put right while the line still says the nearest: 3025 = 55².
        repeat(2) { first.delete() }
        assertThat(first.awaitState().refusal).isNotNull()
        first.play(digits("25"))
        val afterOne = first.awaitState { it.rows.size == 1 }
        assertThat(afterOne.refusal).isNull()
        assertThat(afterOne.rows.single().symbols).containsExactly("3", "0", "2", "5").inOrder()
        settle(id, rows = 1)

        val second = open(id)
        assertThat(second.awaitState().rows).isEqualTo(afterOne.rows)
        second.play(digits("3969"))
        assertThat(second.awaitState { it.finished }.status).isEqualTo(GameStatus.WON)
        settle(id, rows = 2)
        assertThat(open(id).awaitState().end?.number).isEqualTo(3969)
    }

    @Test
    fun `Numerals played to its last attempt, closed and taken up again`() {
        val id = today(Script.NUMERALS)
        val first = open(id)
        first.awaitState()
        first.play(numeral("DCCLXXX"))
        first.play(numeral("DCCXXII"))
        assertThat(first.awaitState { it.rows.size == 2 }.rows.map { it.value }).containsExactly(780L, 722L).inOrder()
        settle(id, rows = 2)

        val second = open(id)
        assertThat(second.awaitState().rows).hasSize(2)
        second.play(numeral("DCCXIII"))
        second.play(numeral("DCCCXII"))
        val missed = second.awaitState { it.finished }
        assertThat(missed.status).isEqualTo(GameStatus.LOST)
        assertThat(missed.end?.numeral).isEqualTo("DCCXVII")
        settle(id, rows = 4)
        assertThat(open(id).awaitState().status).isEqualTo(GameStatus.LOST)
    }

    @Test
    fun `the keys typed come back with the page, and Delete still takes the last`() {
        val id = today(Script.FACTORS)
        val saved = SavedStateHandle()
        val first = open(id, saved)
        first.awaitState()
        listOf(7, 2, 3).forEach(first::type)
        assertThat(first.awaitState().typing.symbols).containsExactly("2", "3", "7").inOrder()

        // The system took the page away and gives it back with what it kept.
        val second = open(id, SavedStateHandle(mapOf("typed" to saved.get<IntArray>("typed"))))
        assertThat(second.awaitState().typing.symbols).containsExactly("2", "3", "7").inOrder()
        // The last typed was the 3, not the row's last tile.
        second.delete()
        assertThat(second.awaitState().typing.symbols).containsExactly("2", "7").inOrder()
    }

    @Test
    fun `Enter does nothing until the row is full, and a full row takes no more keys`() {
        val id = today(Script.FACTORS)
        val model = open(id)
        model.awaitState()
        listOf(2, 3).forEach(model::type)
        model.enter()
        assertThat(model.awaitState().rows).isEmpty()
        assertThat(model.awaitState().refusal).isNull()
        listOf(5, 7, 11, 13, 17).forEach(model::type)
        assertThat(model.awaitState().typing.symbols).containsExactly("2", "3", "5", "7", "11").inOrder()
        // Delete on an empty row is nothing too.
        repeat(7) { model.delete() }
        assertThat(model.awaitState().typing.symbols).isEmpty()
    }

    @Test
    fun `a hardware keyboard types digits and a numeral's letters`() {
        val digitsModel = open(today(Script.DIGITS))
        digitsModel.awaitState()
        // A 0 that would start the number is quiet, here as on the page's keys.
        assertThat(digitsModel.typeChar('0')).isTrue()
        assertThat(digitsModel.awaitState().typing.symbols).isEmpty()
        "39x6".forEach { digitsModel.typeChar(it) }
        assertThat(digitsModel.awaitState().typing.symbols).containsExactly("3", "9", "6").inOrder()
        assertThat(digitsModel.typeChar('x')).isFalse()

        val numerals = open(today(Script.NUMERALS))
        numerals.awaitState()
        "dCc".forEach { numerals.typeChar(it) }
        assertThat(numerals.awaitState().typing.symbols).containsExactly("D", "C", "C").inOrder()
        assertThat(numerals.typeChar('7')).isFalse()

        val factors = open(today(Script.FACTORS))
        factors.awaitState()
        // The primes of one digit; 1, 4 and the letters are no key of Factors.
        "7214a".forEach { factors.typeChar(it) }
        assertThat(factors.awaitState().typing.symbols).containsExactly("2", "7").inOrder()
    }

    @Test
    fun `a game over takes no key`() {
        val id = today(Script.NUMERALS)
        val model = open(id)
        model.awaitState()
        model.play(numeral("DCCXVII"))
        val found = model.awaitState { it.finished }
        assertThat(found.attemptsUsed).isEqualTo(1)
        model.type(0)
        model.enter()
        model.delete()
        assertThat(model.awaitState()).isEqualTo(found)
    }

    @Test
    fun `a game that is not there is said to be missing`() {
        val model = open(404)
        runBlocking { withTimeout(10_000) { model.missing.first { it } } }
        assertThat(model.state.value).isNull()
    }

    private fun GameViewModel.awaitNext(): NextGame = runBlocking {
        withTimeout(10_000) { next.filterNotNull().first() }
    }

    /** A free number of [script] at [level], drawn as the start page draws one. */
    private fun free(script: Script, level: Level, hard: Boolean = false): Long = runBlocking {
        val drawn = games().newFreeGame(script, level, hard)
        check(drawn is NewFree.Drawn) { "a free game was under way" }
        drawn.id
    }

    @Test
    fun `a game not yet tried takes Hard as it is set, and its refusals are said`() {
        runBlocking { settings.setHard(true) }
        val id = today(Script.FACTORS)
        val model = open(id)
        val start = model.awaitState()
        assertThat(start.hard).isTrue()
        // In Hard, Factors has a refusal's line too.
        assertThat(start.refuses).isTrue()

        // 2 · 2 · 3 · 5 · 7 against 2 · 5 · 7 · 17 · 17: the 2 is right first, the 5 and the 7 elsewhere.
        model.play(listOf(2, 2, 3, 5, 7))
        model.awaitState { it.rows.size == 1 }
        // The places first: the first factor must be 2.
        model.play(listOf(3, 5, 7, 11, 13))
        val place = model.awaitState { it.refusal != null }
        assertThat(place.refusal).isEqualTo(RefusalUi.MustBeAt(Script.FACTORS, 0, "2"))
        assertThat(place.rows).hasSize(1)
        // Then the symbols, in their keys' order: the 5 is missing.
        repeat(5) { model.delete() }
        model.play(listOf(2, 3, 3, 7, 7))
        val symbol = model.awaitState { it.refusal is RefusalUi.MustHold }
        assertThat(symbol.refusal).isEqualTo(RefusalUi.MustHold(Script.FACTORS, "5", 1))
        assertThat(symbol.refusalId).isGreaterThan(place.refusalId)
        // A row that keeps every clue is played.
        repeat(5) { model.delete() }
        model.play(listOf(2, 5, 7, 11, 13))
        assertThat(model.awaitState { it.rows.size == 2 }.refusal).isNull()
    }

    @Test
    fun `a game begun keeps the rule it began with`() {
        val id = today(Script.DIGITS)
        val first = open(id)
        first.awaitState()
        first.play(digits("3025"))
        first.awaitState { it.rows.size == 1 }
        settle(id, rows = 1)

        runBlocking { settings.setHard(true) }
        val second = open(id)
        assertThat(second.awaitState().hard).isFalse()
    }

    @Test
    fun `a free number with a row is asked about, once, and left`() {
        val id = free(Script.FACTORS, Level.BASE)
        val first = open(id)
        val base = first.awaitState()
        assertThat(base.free).isTrue()
        assertThat(base.level).isEqualTo(Level.BASE)
        assertThat(base.tiles).isEqualTo(4)
        first.play(listOf(2, 3, 5, 7))
        first.awaitState { it.rows.size == 1 }
        settle(id, rows = 1)

        // "A new number" touched over it: the page opens asking, and no key types meanwhile.
        val saved = SavedStateHandle()
        val asked = open(id, saved, askToLeave = true)
        assertThat(asked.awaitState().asking).isTrue()
        asked.type(2)
        assertThat(asked.awaitState().typing.symbols).isEmpty()

        // The phone turns: the question is still there, asked once.
        val turned = open(id, SavedStateHandle(mapOf("asking" to saved.get<Boolean>("asking"))), askToLeave = true)
        assertThat(turned.awaitState().asking).isTrue()

        turned.leave()
        val left = turned.awaitState { it.finished }
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(left.asking).isFalse()
        assertThat(left.attemptsUsed).isEqualTo(1)
        assertThat(left.end).isNotNull()
        assertThat(left.next).isEqualTo(NextUi.ANOTHER)
        // Kept as left: opened again, it is the same end.
        val again = open(id).awaitState()
        assertThat(again.left).isTrue()
        assertThat(again.rows).hasSize(1)
    }

    @Test
    fun `a free number with no row is not asked about`() {
        val id = free(Script.NUMERALS, Level.ADVANCED)
        val saved = SavedStateHandle()
        val asked = open(id, saved, askToLeave = true)
        val advanced = asked.awaitState()
        assertThat(advanced.tiles).isAnyOf(8, 9)
        // No row yet: nothing to leave, so nothing is asked, now or later.
        assertThat(advanced.asking).isFalse()
        assertThat(saved.get<Boolean>("asking")).isFalse()
    }

    @Test
    fun `the question is never asked of a daily`() {
        val id = today(Script.FACTORS)
        val first = open(id)
        first.awaitState()
        first.play(listOf(2, 2, 3, 5, 7))
        first.awaitState { it.rows.size == 1 }
        settle(id, rows = 1)
        val asked = open(id, askToLeave = true)
        assertThat(asked.awaitState().asking).isFalse()
        asked.leave()
        assertThat(asked.awaitState().finished).isFalse()
    }

    @Test
    fun `keep playing answers the question for good`() {
        val id = free(Script.DIGITS, Level.BASE)
        val first = open(id)
        assertThat(first.awaitState().tiles).isEqualTo(3)
        val setup = runBlocking { checkNotNull(games().load(id)).state.setup }
        // A member of its family, not the hidden number: a row that is played and does not end the game.
        val other = checkNotNull(setup.family).members(3).first { it != setup.hidden }
        first.play(digits(other.toString()))
        first.awaitState { it.rows.size == 1 }
        settle(id, rows = 1)

        val saved = SavedStateHandle()
        val asked = open(id, saved, askToLeave = true)
        assertThat(asked.awaitState().asking).isTrue()
        asked.keep()
        assertThat(asked.awaitState().asking).isFalse()
        asked.type(1)
        assertThat(asked.awaitState().typing.symbols).containsExactly("1")
        // The page comes back from the system with its answer: the question is not asked again.
        val back = open(id, SavedStateHandle(mapOf("asking" to saved.get<Boolean>("asking"))), askToLeave = true)
        assertThat(back.awaitState().asking).isFalse()
    }

    @Test
    fun `a day's game over is played again as practice, and again`() {
        runBlocking { settings.setHard(true) }
        val id = today(Script.NUMERALS)
        val model = open(id)
        model.awaitState()
        model.play(numeral("DCCXVII"))
        val found = model.awaitState { it.finished }
        assertThat(found.next).isEqualTo(NextUi.PRACTICE)
        assertThat(found.practice).isFalse()
        model.playNext()
        val next = model.awaitNext()
        assertThat(next.askToLeave).isFalse()
        assertThat(next.id).isNotEqualTo(id)

        // The replay: the day's own number, in Hard as it is set now, said to be practice.
        val practice = open(next.id)
        val replay = practice.awaitState()
        assertThat(replay.practice).isTrue()
        assertThat(replay.hard).isTrue()
        assertThat(replay.dailyNumber).isEqualTo(1)
        assertThat(replay.rows).isEmpty()
        practice.play(numeral("DCCXVII"))
        val over = practice.awaitState { it.finished }
        assertThat(over.next).isEqualTo(NextUi.PRACTICE)
        practice.playNext()
        val third = practice.awaitNext()
        assertThat(runBlocking { games().load(third.id)?.practice }).isEqualTo(2)
        // The day keeps its first result.
        assertThat(runBlocking { games().load(id)?.state?.status }).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `a free game over gives way to another number, at the level set now`() {
        val id = free(Script.FACTORS, Level.BASE)
        val model = open(id)
        model.awaitState()
        val hidden = runBlocking { checkNotNull(games().load(id)).state.setup.hidden }
        model.play(Games.factorsOf(hidden))
        val found = model.awaitState { it.finished }
        assertThat(found.next).isEqualTo(NextUi.ANOTHER)

        runBlocking { settings.setLevel(Script.FACTORS, Level.ADVANCED) }
        model.playNext()
        val next = model.awaitNext()
        assertThat(next.askToLeave).isFalse()
        val another = open(next.id).awaitState()
        assertThat(another.level).isEqualTo(Level.ADVANCED)
        assertThat(another.tiles).isEqualTo(6)
        assertThat(another.attempts).isEqualTo(8)
        assertThat(another.widestValue).isEqualTo(99_999)
        assertThat(another.keyboard.map { it.size }).containsExactly(5, 5, 5).inOrder()
    }
}
