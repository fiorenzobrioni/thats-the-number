package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.backup.BackupGame
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation.PLUS
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate

/**
 * The guided first game kept (PLANNING.md §4.17, §5, §4.12): a game of its own mode, taken up after
 * the process is gone and begun anew once over, counted nowhere, carried by a copy; and the first
 * run's gate, once, never on a phone that already plays; and the first Riddle's lines, until a
 * Riddle has ended.
 */
@RunWith(AndroidJUnit4::class)
class GuidedGameTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var clock: Clock = at("2026-12-20T21:30")
    private lateinit var database: ThatsTheNumberDatabase
    private val job = Job()
    private val settings by lazy {
        SettingsRepository(
            settingsStore(CoroutineScope(Dispatchers.IO + job)) { folder.root.resolve("settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = runTest {
        database.close()
        job.cancelAndJoin()
    }

    private fun games() = GameRepository(database) { DailyCalendar(clock) }

    private fun backups() = BackupRepository(database, settings) { DailyCalendar(clock) }

    private fun firstRun() = FirstRunRepository(settings, games())

    private suspend fun target(id: Long) = checkNotNull(games().load(id)).state as TargetState

    @Test
    fun `it is begun once on its puzzle, taken up after the process is gone, begun anew once over`() = runTest {
        val id = games().guidedGame()
        val begun = target(id)
        assertThat(begun.setup).isEqualTo(Guided.setup)
        assertThat(begun.setup.mode).isEqualTo(GameMode.GUIDED)
        games().save(id, begun.step(0, PLUS, 1))
        // Another repository: the app opened again.
        assertThat(games().guidedGame()).isEqualTo(id)
        assertThat(target(id).steps).hasSize(1)
        games().save(id, target(id).step(0, PLUS, 2)) // 5 + 8 = 13
        assertThat(target(id).status).isEqualTo(GameStatus.WON)
        val again = games().guidedGame()
        assertThat(again).isNotEqualTo(id)
        assertThat(target(again).moves).isEqualTo(0)
    }

    @Test
    fun `it counts nowhere - no record, no milestone, no day, no free game`() = runTest {
        val id = games().guidedGame()
        val first = target(id).step(0, PLUS, 1)
        assertThat(games().save(id, first)).isEmpty()
        assertThat(games().save(id, first.step(0, PLUS, 2))).isEmpty()
        val progress = ProgressRepository(database)
        assertThat(progress.games.first()).isEmpty()
        assertThat(progress.milestones.first()).isEmpty()
        assertThat(games().counted(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20)).first()).isEmpty()
        assertThat(games().freeUnderWay().first()).isEmpty()
        assertThat(games().latestFreeKind().first()).isNull()
        assertThat(backups().contents.first().games).isEqualTo(0)
    }

    @Test
    fun `the first run - once on a clean phone, never on one that already holds a game`() = runTest {
        assertThat(firstRun().due()).isTrue()
        assertThat(firstRun().due()).isTrue()
        firstRun().done()
        assertThat(firstRun().due()).isFalse()
    }

    @Test
    fun `a phone of 0_20_0 with games is past the first run, and the word is written`() = runTest {
        games().dailyGame(GameKind.TARGET, Level.BASE, LocalDate.of(2026, 12, 20))
        assertThat(settings.current().firstRunDone).isFalse()
        assertThat(firstRun().due()).isFalse()
        assertThat(settings.current().firstRunDone).isTrue()
    }

    @Test
    fun `the first Riddle's lines - due until a Riddle ends, not for one begun or a Target over`() = runTest {
        assertThat(firstRun().riddleLinesDue()).isTrue()
        val today = LocalDate.of(2026, 12, 20)
        // A Riddle under way, and a Target over, leave the lines to come.
        val riddle = games().dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, today)
        val begun = checkNotNull(games().load(riddle)).state
        games().save(riddle, begun.oneMove())
        val target = games().dailyGame(GameKind.TARGET, Level.BASE, today)
        games().save(target, checkNotNull(games().load(target)).state.won())
        assertThat(firstRun().riddleLinesDue()).isTrue()
        firstRun().riddleLinesDone()
        assertThat(firstRun().riddleLinesDue()).isFalse()
    }

    @Test
    fun `a phone of 0_20_0 with a Riddle over is past the lines, and the word is written`() = runTest {
        val riddle = games().dailyGame(GameKind.RIDDLE, Level.BASE, LocalDate.of(2026, 12, 20))
        games().save(riddle, checkNotNull(games().load(riddle)).state.won())
        assertThat(settings.current().riddleLessonsDone).isFalse()
        assertThat(firstRun().riddleLinesDue()).isFalse()
        assertThat(settings.current().riddleLessonsDone).isTrue()
    }

    @Test
    fun `a copy carries it, and refuses a guided game on another puzzle, level, day or practice`() = runTest {
        val id = games().guidedGame()
        games().save(id, target(id).step(0, PLUS, 1))
        val copy = backups().backup("0.30.0")
        val guided = copy.games.single { it.mode == "guided" }
        assertThat(backups().fits(copy)).isTrue()
        assertThat(backups().contentsOf(copy).games).isEqualTo(0)

        fun with(game: BackupGame) = copy.copy(games = copy.games.map { if (it == guided) game else it })
        val damaged = mapOf(
            "another puzzle" to with(guided.copy(numbers = listOf(1, 5, 6, 8), number = 49, steps = emptyList())),
            "another level" to with(guided.copy(level = 2)),
            "a riddle" to
                with(guided.copy(kind = "riddle", numbers = null, clues = listOf("even"), steps = emptyList())),
            "a day" to with(guided.copy(dailyDate = "2026-12-20")),
            "a practice" to with(guided.copy(practice = 1)),
            "two under way" to copy.copy(games = copy.games + guided.copy(steps = emptyList())),
        )
        for ((what, backup) in damaged) {
            assertWithMessage(what).that(backups().fits(backup)).isFalse()
        }

        // Brought back on a clean phone, it is taken up where it was.
        database.close()
        database = inMemory(context)
        backups().restore(copy)
        val back = games().guidedGame()
        assertThat(target(back).steps).hasSize(1)
        assertThat(target(back).setup).isEqualTo(Guided.setup)
    }
}
