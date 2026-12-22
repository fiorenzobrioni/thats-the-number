package com.callbackdev.thatsthenumber.feature.settings.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.BackupRepository
import com.callbackdev.thatsthenumber.core.data.DataContents
import com.callbackdev.thatsthenumber.core.data.Free
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.backup.BackupCodec
import com.callbackdev.thatsthenumber.core.domain.backup.BackupRead
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
 * Your data on real files (PLANNING.md §4.15, §7.18, §11 Phase 2 step 8): a copy saved, read on
 * another phone, asked about before anything is written, brought back on the yes with every game
 * taken up where it was; a copy let go with "Not now"; a file that is no copy, a newer one, a
 * damaged one, one that cannot be read and a place that cannot be written, each refused with
 * nothing changed.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class DataViewModelTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-18T21:30").atZone(rome).toInstant(), rome)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val databases = mutableListOf<ThatsTheNumberDatabase>()

    /** A phone of its own: its database, its settings file, its page. */
    private inner class Phone(name: String) {
        val database: ThatsTheNumberDatabase = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
            .also { databases += it }
        val settings = SettingsRepository(
            PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("$name.preferences_pb") },
        )
        val games = GameRepository(database) { DailyCalendar(clock) }
        val lattices = LatticeRepository(database) { DailyCalendar(clock) }
        val backups = BackupRepository(database, settings) { DailyCalendar(clock) }
        val page = DataViewModel(context, backups) { DailyCalendar(clock) }

        init {
            // The page collects its state; so does the test.
            scope.launch(Dispatchers.Main) { page.state.collect {} }
        }

        suspend fun state(id: Long): GameState = checkNotNull(games.load(id)).state

        /** Today's Target and Riddle won at the intermediate level, and a free Riddle with one attempt. */
        suspend fun play() {
            val target = games.dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first)
            while (state(target).status == GameStatus.PLAYING) games.save(target, step(state(target) as TargetState))
            val riddle = games.dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, first)
            val hidden = (state(riddle) as RiddleState).puzzle.number
            games.save(riddle, (Riddle.play(state(riddle) as RiddleState, hidden) as RiddlePlay.Accepted).state)
            val free = (games.freeGame(GameKind.RIDDLE, Level.BASE) as Free.Begun).id
            val game = state(free) as RiddleState
            val wrong = Riddle.bounds(game).first { it != game.puzzle.number }
            games.save(free, (Riddle.play(game, wrong) as RiddlePlay.Accepted).state)
            settings.setThemeMode(ThemeMode.DARK)
        }

        /** The Lattice's grid at [place] of 8, its cells filled one after another, all of them or only [cells]. */
        suspend fun fill(place: Int, cells: Int = Int.MAX_VALUE) {
            val id = checkNotNull(lattices.grid(8, Level.BASE, place))
            val start = checkNotNull(lattices.load(id)).state
            val open = start.grid.solution.indices.filter { it !in start.grid.given }.take(cells)
            val filled = open.fold(start) { game, cell ->
                (Lattice.play(game, LatticeMove.Put(cell, start.grid.solution[cell])) as LatticePlay.Moved).state
            }
            lattices.save(id, filled)
        }

        /**
         * Waits for the page's task to be done, and returns what it came to. The page answers once the
         * database has: until then it has no state at all, or one with no task and nothing asked. The state
         * is put together from several, on whichever thread answered last, so what a touch leaves is waited
         * for too, never read at once.
         */
        suspend fun settled(
            answered: (DataUiState) -> Boolean = { it.outcome != null || it.preview != null },
        ): DataUiState = withTimeout(10_000) {
            delay(50)
            page.state.filterNotNull().first { it.task == null && answered(it) }
        }
    }

    /** Target's next step along a shortest way from the table as it stands. */
    private fun step(target: TargetState): GameState {
        val rules = Target.rules(target.setup)
        val way =
            checkNotNull(Solver.shortest(target.table, target.puzzle.target, target.table.size - 1, rules.operations))
        val next = way.first()
        val larger = target.table.indexOf(next.larger)
        val smaller = target.table.indices.first { it != larger && target.table[it] == next.smaller }
        return (Target.play(target, TargetStep(larger, next.operation, smaller)) as TargetPlay.Accepted).state
    }

    @Before
    fun main() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun close() {
        scope.cancel()
        databases.forEach { it.close() }
        Dispatchers.resetMain()
    }

    private fun file(name: String, text: String): Uri = Uri.fromFile(folder.newFile(name).apply { writeText(text) })

    @Test
    fun `a copy saved, read on another phone, asked about, then brought back on the yes`() = runBlocking {
        val old = Phone("old").apply { play() }
        assertThat(old.page.fileName()).isEqualTo("thatsthenumber-backup-2026-12-18.json")
        val file = folder.newFile("copy.json")
        old.page.save(Uri.fromFile(file))
        // A file's name as a file app gives it: its path's last segment (the whole path on Windows).
        assertThat((old.settled().outcome as DataOutcome.Saved).file).endsWith("copy.json")
        assertThat(BackupCodec.decode(file.readText())).isInstanceOf(BackupRead.Ok::class.java)
        // Two dailies won and both in a day; the free Riddle under way is in the copy, counted apart.
        val numbers = old.backups.contents.first().numbers
        val held = DataContents(games = 2, numbers = numbers, milestones = 1, underWay = 1)
        assertThat(old.backups.contents.first()).isEqualTo(held)

        val new = Phone("new")
        new.page.read(Uri.fromFile(file))
        val preview = checkNotNull(new.settled().preview)
        assertThat(preview.contents).isEqualTo(held)
        assertThat(preview.savedOn).isEqualTo(first)
        // Nothing is written before the yes.
        assertThat(new.backups.contents.first().empty).isTrue()

        new.page.confirmRestore()
        val back = new.settled { it.outcome != null }
        assertThat(back.preview).isNull()
        assertThat(back.outcome).isEqualTo(DataOutcome.Restored(held))
        assertThat(new.backups.contents.first()).isEqualTo(held)
        assertThat(new.settings.current().themeMode).isEqualTo(ThemeMode.DARK)
        // The free Riddle is taken up where it was: one attempt made.
        val free = (new.games.freeGame(GameKind.RIDDLE, Level.BASE) as Free.UnderWay).id
        assertThat(new.state(free).moves).isEqualTo(1)
    }

    @Test
    fun `the Lattice's grids are what a phone holds too, under way and then solved`() = runBlocking {
        val phone = Phone("phone")
        phone.lattices.grid(8, Level.BASE, 9)
        // A grid only opened still waits: nothing to lose.
        assertThat(phone.backups.contents.first()).isEqualTo(DataContents(0, 0, 0))
        phone.fill(place = 0, cells = 1)
        phone.fill(place = 1, cells = 2)
        val under = phone.settled { it.contents.underWay == 2 }.contents
        assertThat(under).isEqualTo(DataContents(games = 0, numbers = 0, milestones = 0, underWay = 2))
        assertThat(under.nothingToLose).isFalse()
        phone.fill(place = 2)
        val held = DataContents(games = 1, numbers = 0, milestones = 0, underWay = 2)
        assertThat(phone.settled { it.contents.games == 1 }.contents).isEqualTo(held)

        // The same counts are the copy's, asked about on a phone whose only games are the Lattice's.
        val file = folder.newFile("lattice.json")
        phone.page.save(Uri.fromFile(file))
        phone.settled()
        val other = Phone("other").apply { fill(place = 5, cells = 1) }
        other.page.read(Uri.fromFile(file))
        val asked = other.settled { it.preview != null && it.contents.underWay == 1 }
        assertThat(asked.preview?.contents).isEqualTo(held)
        other.page.confirmRestore()
        assertThat(other.settled { it.outcome != null }.outcome).isEqualTo(DataOutcome.Restored(held))
        assertThat(other.settled { it.contents.games == 1 }.contents).isEqualTo(held)
    }

    @Test
    fun `a copy let go with Not now changes nothing`() = runBlocking {
        val old = Phone("old").apply { play() }
        val file = folder.newFile("copy.json")
        old.page.save(Uri.fromFile(file))
        old.settled()
        val other = Phone("other")
        other.page.read(Uri.fromFile(file))
        assertThat(other.settled().preview).isNotNull()
        other.page.cancelRestore()
        assertThat(other.settled { it.preview == null }.outcome).isNull()
        assertThat(other.backups.contents.first().empty).isTrue()
    }

    @Test
    fun `a file that is no copy, a newer copy and a damaged one are refused, and nothing is changed`() = runBlocking {
        val phone = Phone("phone").apply { play() }
        val before = phone.backups.contents.first()
        val backup = phone.backups.backup("0.20.0")
        val copy = BackupCodec.encode(backup)

        suspend fun refused(uri: Uri): DataOutcome? {
            phone.page.read(uri)
            return phone.settled().also { assertThat(it.preview).isNull() }.outcome
        }
        assertThat(refused(file("notes.txt", "A list of numbers: 1, 2, 3.")))
            .isEqualTo(DataOutcome.Failed(DataFailure.NOT_A_BACKUP))
        assertThat(refused(file("other.json", """{"format":"another-app","version":1}""")))
            .isEqualTo(DataOutcome.Failed(DataFailure.NOT_A_BACKUP))
        assertThat(refused(file("newer.json", BackupCodec.encode(backup.copy(version = 2)))))
            .isEqualTo(DataOutcome.Failed(DataFailure.TOO_NEW))
        assertThat(refused(file("cut.json", copy.take(copy.length / 2))))
            .isEqualTo(DataOutcome.Failed(DataFailure.DAMAGED))
        // A copy that reads, its Target's numbers changed by hand: its steps are no longer its own.
        val changed = BackupCodec.encode(
            backup.copy(
                games = backup.games.map { if (it.kind == "target") it.copy(numbers = listOf(1, 1, 1, 1, 1)) else it },
            ),
        )
        assertThat(refused(file("changed.json", changed))).isEqualTo(DataOutcome.Failed(DataFailure.DAMAGED))
        assertThat(refused(Uri.fromFile(File(folder.root, "missing.json"))))
            .isEqualTo(DataOutcome.Failed(DataFailure.READ))
        assertThat(phone.backups.contents.first()).isEqualTo(before)
    }

    @Test
    fun `a place that cannot be written is said, and the outcome is closed`() = runBlocking {
        val phone = Phone("phone")
        // A folder is no file to write a copy into.
        phone.page.save(Uri.fromFile(folder.newFolder("place")))
        val failed = phone.settled().outcome
        assertThat(failed).isEqualTo(DataOutcome.Failed(DataFailure.WRITE))
        assertThat(failed?.saving).isTrue()
        phone.page.dismissOutcome()
        assertThat(phone.settled { it.outcome == null }.outcome).isNull()
    }

    @Test
    fun `the page says nothing of a phone before it has counted it, never that it holds nothing`() = runBlocking {
        val phone = Phone("counted")
        phone.play()
        val opened = DataViewModel(context, phone.backups) { DailyCalendar(clock) }
        assertThat(opened.state.value).isNull()
        val first = withTimeout(10_000) { opened.state.filterNotNull().first() }
        assertThat(first.contents).isEqualTo(phone.backups.contents.first())
        assertThat(first.contents.games).isEqualTo(2)
    }
}
