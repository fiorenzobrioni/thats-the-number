package com.callbackdev.thatsthenumber.feature.onboarding

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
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
 * The first run's model through Room and the settings file (PLANNING.md §4.17, §4.12): the level
 * kept as both games', the guided game begun and the run done, "I know how to play" done with no
 * game; and the gate it closes, which shows the run once.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class OnboardingViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(LocalDateTime.of(2026, 12, 20, 21, 30).atZone(rome).toInstant(), rome)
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

    private fun firstRun() = FirstRunRepository(settings, games())

    private fun model() = OnboardingViewModel(settings, games(), firstRun())

    /** What [finish] answers, once it has. */
    private fun OnboardingViewModel.finished(guided: Boolean): Long? {
        val heard = mutableListOf<Long?>()
        finish(guided) { heard += it }
        repeat(500) {
            if (heard.isNotEmpty()) return heard.single()
            Thread.sleep(10)
        }
        error("the run did not end")
    }

    private fun <T> eventually(read: suspend () -> T, until: (T) -> Boolean): T {
        repeat(500) {
            val value = runBlocking { read() }
            if (until(value)) return value
            Thread.sleep(10)
        }
        error("never")
    }

    @Test
    fun `the level chosen becomes both games' level`() {
        assertThat(runBlocking { settings.current().levels.values.toSet() }).containsExactly(Level.INTERMEDIATE)
        model().keepLevel(Level.ADVANCED)
        val levels = eventually({ settings.current().levels }) { it.values.all { level -> level == Level.ADVANCED } }
        assertThat(levels).hasSize(2)
    }

    @Test
    fun `the first game played - the guided game begun, the run done once`() {
        assertThat(runBlocking { firstRun().due() }).isTrue()
        val run = model()
        val id = checkNotNull(run.finished(guided = true))
        assertThat(run.isFinishing.value).isTrue()
        val guided = runBlocking { checkNotNull(games().load(id)) }
        assertThat(guided.state.setup).isEqualTo(Guided.setup)
        assertThat(runBlocking { firstRun().due() }).isFalse()
        // A second touch on the way out begins nothing more.
        val again = mutableListOf<Long?>()
        run.finish(guided = true) { again += it }
        assertThat(again).isEmpty()
    }

    @Test
    fun `I know how to play - the run done, no game begun`() {
        assertThat(model().finished(guided = false)).isNull()
        assertThat(runBlocking { firstRun().due() }).isFalse()
        assertThat(runBlocking { games().hasGames() }).isFalse()
    }
}
