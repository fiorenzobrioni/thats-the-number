package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.backup.Backup
import com.callbackdev.thatsthenumber.core.domain.backup.BackupCodec
import com.callbackdev.thatsthenumber.core.domain.backup.BackupGame
import com.callbackdev.thatsthenumber.core.domain.backup.BackupMilestone
import com.callbackdev.thatsthenumber.core.domain.backup.BackupRead
import com.callbackdev.thatsthenumber.core.domain.backup.BackupStep
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.ThemeMode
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
 * The backup file's data (PLANNING.md §4.15, §4.12): a phone with every kind of game copied, written
 * to a file, and brought back on a clean database as it was; and every copy whose games cannot be a
 * phone's refused, with nothing changed.
 */
@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val first = LocalDate.of(2026, 12, 18)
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

    private fun games(on: ThatsTheNumberDatabase = database) = GameRepository(on) { DailyCalendar(clock) }

    private fun backups(on: ThatsTheNumberDatabase = database, with: SettingsRepository = settings) =
        BackupRepository(on, with) { DailyCalendar(clock) }

    private suspend fun state(id: Long, on: ThatsTheNumberDatabase = database) = checkNotNull(games(on).load(id)).state

    /** A phone with every kind of game: won, lost, given up, left, with help, under way, caught up, practice. */
    private suspend fun aPhone() {
        val repository = games()
        // The 18th's base Target won with help, and its base Riddle won: both in a day.
        val target = repository.dailyGame(GameKind.TARGET, Level.BASE, first)
        val (helped, _) = Target.help(state(target) as TargetState)
        repository.save(target, helped)
        repository.save(target, helped.won())
        val riddle = repository.dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository.save(riddle, state(riddle).won())
        // Its practice, under way.
        val replay = repository.practiceGame(GameKind.RIDDLE, Level.BASE, first)
        repository.save(replay, (state(replay) as RiddleState).attempt(20))
        // The 19th's intermediate Target given up, begun on the 20th: caught up.
        val givenUp = repository.dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first.plusDays(1))
        repository.save(givenUp, Target.giveUp(state(givenUp).oneMove() as TargetState))
        // The 20th's advanced Riddle lost.
        val lost = repository.dailyGame(GameKind.RIDDLE, Level.ADVANCED, first.plusDays(2))
        var missed = state(lost) as RiddleState
        repeat(5) { missed = missed.oneMove() as RiddleState }
        repository.save(lost, missed)
        // A free Riddle left, and a free Target under way.
        val left = (repository.freeGame(GameKind.RIDDLE, Level.BASE) as Free.Begun).id
        repository.save(left, state(left).oneMove())
        repository.leave(left)
        val free = (repository.freeGame(GameKind.TARGET, Level.ADVANCED) as Free.Begun).id
        repository.save(free, state(free).oneMove())
        settings.setThemeMode(ThemeMode.DARK)
        settings.setPalette(AppPalette.PAPER)
        settings.setLevel(GameKind.RIDDLE, Level.ADVANCED)
    }

    @Test
    fun `a phone's every game, its milestones and its choices go through a file and come back on a clean phone`() =
        runTest {
            aPhone()
            val copy = backups().backup("0.20.0")
            assertThat(copy.games).hasSize(7)
            assertThat(copy.milestones.map { it.id }).containsExactly("both_in_a_day")
            assertThat(copy.zone).isEqualTo("Europe/Rome")
            assertThat(backups().contentsOf(copy)).isEqualTo(DataContents(games = 5, numbers = 5, milestones = 1))
            assertThat(backups().contents.first()).isEqualTo(backups().contentsOf(copy))

            val text = BackupCodec.encode(copy)
            val read = (BackupCodec.decode(text) as BackupRead.Ok).backup
            assertThat(backups().fits(read)).isTrue()

            // A clean phone: another database, another settings file.
            val clean = inMemory(context)
            val cleanJob = Job()
            val cleanSettings = SettingsRepository(
                settingsStore(CoroutineScope(Dispatchers.IO + cleanJob)) {
                    folder.root.resolve("clean.preferences_pb")
                },
            )
            try {
                assertThat(backups(clean, cleanSettings).restore(read)).isEqualTo(backups().contentsOf(copy))
                val back = backups(clean, cleanSettings).backup("0.20.0")
                // The same games, moves and milestones, but for the ids a clean phone gives them.
                assertThat(back.games).isEqualTo(copy.games)
                assertThat(back.milestones).isEqualTo(copy.milestones)
                assertThat(back.settings).isEqualTo(copy.settings)
                assertThat(cleanSettings.current()).isEqualTo(settings.current())
                // Every game is taken up where it was: the free Target under way plays on.
                val under = ProgressRepository(clean).games.first()
                assertThat(under).hasSize(5)
                val freeId = (games(clean).freeGame(GameKind.TARGET, Level.ADVANCED) as Free.UnderWay).id
                assertThat(state(freeId, clean).moves).isEqualTo(1)
            } finally {
                clean.close()
                cleanJob.cancelAndJoin()
            }
        }

    @Test
    fun `a restore replaces what the phone held, never merges`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val repository = games()
        clock = at("2026-12-21T09:00")
        val extra = repository.dailyGame(GameKind.TARGET, Level.ADVANCED, first.plusDays(3))
        repository.save(extra, state(extra).oneMove())
        backups().restore(copy)
        assertThat(backups().backup("0.20.0").games).isEqualTo(copy.games)
    }

    @Test
    fun `every copy whose games cannot be a phone's is refused, and nothing is changed`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val target = copy.games.first { it.kind == "target" && it.level == 1 }
        val riddle = copy.games.first { it.kind == "riddle" && it.level == 1 && it.practice == 0 }
        val freeUnder = copy.games.first { it.mode == "free" && it.status == "playing" }

        fun with(vararg change: Pair<BackupGame, BackupGame>): Backup =
            copy.copy(games = copy.games.map { game -> change.firstOrNull { it.first == game }?.second ?: game })

        val damaged = mapOf(
            "a move that cannot be its own" to with(target to target.copy(steps = listOf(BackupStep(2, "*", 9)))),
            "a move after the end" to with(target to target.copy(steps = target.steps + BackupStep(0, "+", 1))),
            "a status the moves do not lead to" to with(riddle to riddle.copy(status = "lost")),
            "a Target with seven numbers" to with(target to target.copy(numbers = listOf(1, 2, 3, 4, 5, 6, 7))),
            "a Riddle with a clue untrue" to with(riddle to riddle.copy(clues = riddle.clues.orEmpty() + "multiple:7")),
            "a clue unknown" to with(riddle to riddle.copy(clues = listOf("runes"))),
            "a kind unknown" to with(target to target.copy(kind = "factors")),
            "two counted games of one day" to copy.copy(games = copy.games + riddle),
            "a practice before its day's game is over" to with(
                riddle to riddle.copy(status = "playing", finishedAtMillis = null, attempts = emptyList()),
            ),
            "two free games under way of one kind" to copy.copy(
                games =
                copy.games +
                    freeUnder.copy(level = 2, numbers = listOf(1, 2, 3, 4, 10), number = 50, steps = emptyList()),
            ),
            "a daily of a date after the file's" to with(riddle to riddle.copy(dailyDate = "2026-12-22")),
            "a daily before the first" to with(riddle to riddle.copy(dailyDate = "2026-12-17")),
            "an end without its instant" to with(target to target.copy(finishedAtMillis = null)),
            "a milestone unknown" to copy.copy(milestones = copy.milestones + BackupMilestone("a_hundred_numbers", 0)),
            "a milestone twice" to copy.copy(milestones = copy.milestones + copy.milestones),
        )
        for ((what, backup) in damaged) {
            assertWithMessage(what).that(backups().fits(backup)).isFalse()
        }
        // The one that fits fits; and a restore asked of one that does not changes nothing.
        assertThat(backups().fits(copy)).isTrue()
        val before = backups().backup("0.20.0")
        val refused = runCatching { backups().restore(damaged.getValue("a move after the end")) }
        assertThat(refused.exceptionOrNull()).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(backups().backup("0.20.0").copy(exportedAtMillis = 0)).isEqualTo(before.copy(exportedAtMillis = 0))
        assertThat(ProgressRepository(database).milestones.first().keys).containsExactly(Milestone.BOTH_IN_A_DAY)
    }

    @Test
    fun `a copy's choices a later version wrote are read as their defaults`() = runTest {
        aPhone()
        val copy = backups().backup("0.20.0")
        val later = copy.copy(settings = copy.settings.copy(theme = "sepia", levels = mapOf("riddle" to "master")))
        backups().restore(later)
        val current = settings.current()
        assertThat(current.themeMode).isEqualTo(ThemeMode.SYSTEM)
        assertThat(current.palette).isEqualTo(AppPalette.PAPER)
        assertThat(current.level(GameKind.RIDDLE)).isEqualTo(Level.INTERMEDIATE)
    }
}
