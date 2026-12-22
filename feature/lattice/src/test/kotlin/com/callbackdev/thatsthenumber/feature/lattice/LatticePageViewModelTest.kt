package com.callbackdev.thatsthenumber.feature.lattice

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The Lattice's page through its view model, Room and the real engine (PLANNING.md §7.27): a grid begun,
 * taken up and seen again solved; the number and the level chosen, kept with the page and left when a
 * grid is played; who writes the notes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class LatticePageViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private lateinit var database: ThatsTheNumberDatabase

    /** A clock that goes on a minute at each look: which grid was played last is read from it. */
    private var now: Instant = LocalDate.of(2027, 1, 14).atTime(21, 30).atZone(rome).toInstant()

    @get:Rule val folder = TemporaryFolder()
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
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

    private val lattices by lazy {
        LatticeRepository(database) {
            now = now.plusSeconds(60)
            DailyCalendar(Clock.fixed(now, rome))
        }
    }

    private fun page(saved: SavedStateHandle = SavedStateHandle(), number: Int? = null) =
        LatticePageViewModel(number, saved, lattices, settings)

    private fun LatticePageViewModel.await(until: (LatticePageUiState) -> Boolean = { true }): LatticePageUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun LatticePageViewModel.opened(number: Int, level: Level, place: Int): Long = runBlocking {
        val id = CompletableDeferred<Long>()
        open(number, level, place) { id.complete(it) }
        withTimeout(10_000) { id.await() }
    }

    private fun kept(id: Long): LatticeState = runBlocking { checkNotNull(lattices.load(id)).state }

    private fun save(id: Long, played: (LatticeState) -> LatticeState) {
        runBlocking { lattices.save(id, played(kept(id))) }
    }

    @Test
    fun `a grid is begun, taken up, and once solved opened on its end`() {
        val page = page()
        assertThat(page.await().door).isEqualTo(GridDoor(0, takeUp = false))
        val id = page.opened(8, Level.BASE, 0)
        assertThat(page.await().door).isEqualTo(GridDoor(0, takeUp = false))
        save(id) { it.filled(2) }
        assertThat(page.await { it.door?.takeUp == true }.grids[0].standing).isEqualTo(GridStanding.UNDER_WAY)
        assertThat(page.opened(8, Level.BASE, 0)).isEqualTo(id)
        save(id) { it.solved() }
        assertThat(page.await { it.solved == 1 }.door).isEqualTo(GridDoor(1, takeUp = false))
        assertThat(page.opened(8, Level.BASE, 0)).isEqualTo(id)
    }

    @Test
    fun `another number keeps the level where it has it, and the choice outlives the process`() {
        val saved = SavedStateHandle()
        val page = page(saved)
        page.await()
        page.chooseNumber(36)
        assertThat(page.await { it.number == 36 }.level).isEqualTo(Level.BASE)
        page.chooseLevel(Level.ADVANCED)
        page.await { it.level == Level.ADVANCED }
        // 8's highest is the nearest it has.
        page.chooseNumber(8)
        val eight = page.await { it.number == 8 }
        assertThat(eight.level).isEqualTo(eight.levels.last())
        page.chooseNumber(24)
        page.await { it.number == 24 }
        assertThat(page(saved).await().number).isEqualTo(24)
    }

    @Test
    fun `a grid played moves the page to itself, whatever was chosen before`() {
        val page = page()
        page.await()
        page.chooseNumber(12)
        page.await { it.number == 12 }
        // From a solved grid's end the player went on to another number.
        val id = runBlocking { lattices.grid(18, Level.INTERMEDIATE, 4) }
        assertThat(page.await().number).isEqualTo(12)
        save(id) { it.filled(1) }
        val there = page.await { it.number == 18 }
        assertThat(there.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(there.door).isEqualTo(GridDoor(4, takeUp = true))
        // And a choice made after it holds again.
        page.chooseNumber(30)
        page.await { it.number == 30 }
    }

    @Test
    fun `opened on a number, it is as if that number had been touched here`() {
        // From 12's card in the Notebook, with 36 at the advanced level played last.
        save(runBlocking { lattices.grid(36, Level.ADVANCED, 4) }) { it.filled(1) }
        val saved = SavedStateHandle()
        val page = page(saved, number = 12)
        val first = page.await()
        assertThat(first.number).isEqualTo(12)
        assertThat(first.level).isEqualTo(Level.ADVANCED)
        // 8 has no advanced level: its highest.
        val eight = page(number = 8).await()
        assertThat(eight.number to eight.level).isEqualTo(8 to Level.INTERMEDIATE)
        // The door says where the page opens, no more: another number chosen there is kept with the page.
        page.chooseNumber(30)
        page.await { it.number == 30 }
        assertThat(page(saved, number = 12).await().number).isEqualTo(30)
        // And a grid played after moves it.
        save(page.opened(24, Level.BASE, 2)) { it.filled(1) }
        page.await { it.number == 24 }
    }

    @Test
    fun `opened on a number with no grid played, it is on the number at the ladder's first level`() {
        val page = page(number = 18).await()
        assertThat(page.number to page.level).isEqualTo(18 to Level.BASE)
    }

    @Test
    fun `who writes the notes is kept`() {
        val page = page()
        assertThat(page.await().notes).isEqualTo(LatticeNotes.HAND)
        page.setNotes(LatticeNotes.APP)
        page.await { it.notes == LatticeNotes.APP }
        assertThat(page().await().notes).isEqualTo(LatticeNotes.APP)
    }
}
