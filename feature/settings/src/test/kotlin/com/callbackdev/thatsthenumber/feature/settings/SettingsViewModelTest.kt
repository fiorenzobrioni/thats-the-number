package com.callbackdev.thatsthenumber.feature.settings

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.HomeScreenCards
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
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
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Settings on a real settings file and a real database (PLANNING.md §7.22, §11 Phase 3 step 5):
 * every answer of every setting written and read back, by the page and by the file the whole app
 * reads; "Play the first game again" begins the guided game, takes it up while it is under way, and
 * begins it anew once it is over (whether it counts nowhere is `GuidedViewModelTest`'s).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class SettingsViewModelTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-20T21:30").atZone(rome).toInstant(), rome)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var database: ThatsTheNumberDatabase
    private lateinit var settings: SettingsRepository
    private lateinit var games: GameRepository
    private lateinit var model: SettingsViewModel

    /** The launcher, as Settings sees it: whether it takes a pin request, and whether a card is placed. */
    private class Launcher(var takesPins: Boolean = true, var cards: Int = 0) : HomeScreenCards {
        var asked = 0

        override fun canPin(): Boolean = takesPins

        override fun pin(): Boolean {
            asked++
            return takesPins
        }

        override fun placed(): Boolean = cards > 0
    }

    private val launcher = Launcher()

    @Before
    fun open() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settings = SettingsRepository(
            PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("settings.preferences_pb") },
        )
        games = GameRepository(database) { DailyCalendar(clock) }
        model = SettingsViewModel(settings, games, launcher)
        // The page collects its state; so does the test.
        scope.launch(Dispatchers.Main) { model.state.collect {} }
    }

    @After
    fun close() {
        scope.cancel()
        database.close()
        Dispatchers.resetMain()
    }

    /** Waits until the page and the file both hold what [wanted] says. */
    private fun settle(wanted: (UserSettings) -> Boolean): UserSettings = runBlocking {
        withTimeout(10_000) {
            var file = settings.current()
            while (model.state.value?.let(wanted) != true || !wanted(file)) {
                delay(10)
                file = settings.current()
            }
            file
        }
    }

    @Test
    fun `a new player's page shows what a new player finds`() {
        assertThat(settle { true }).isEqualTo(UserSettings())
    }

    @Test
    fun `each game's level is written, and read back, apart from the other's`() {
        for (kind in GameKind.entries) {
            for (level in Level.entries) {
                model.setLevel(kind, level)
                settle { it.level(kind) == level }
            }
        }
        model.setLevel(GameKind.TARGET, Level.BASE)
        model.setLevel(GameKind.RIDDLE, Level.ADVANCED)
        val both = settle { it.level(GameKind.TARGET) == Level.BASE && it.level(GameKind.RIDDLE) == Level.ADVANCED }
        assertThat(both.levels).containsExactly(GameKind.TARGET, Level.BASE, GameKind.RIDDLE, Level.ADVANCED)
    }

    @Test
    fun `Slide's two levels are written, and read back, apart from the games'`() {
        val leveled = SlideMode.entries.filter { it.leveled }
        for (mode in leveled) {
            for (level in Level.entries) {
                model.setLevel(mode, level)
                settle { it.level(mode) == level }
            }
        }
        model.setLevel(SlideMode.PROBLEM, Level.BASE)
        val both = settle { it.level(SlideMode.PROBLEM) == Level.BASE }
        assertThat(both.level(SlideMode.QUOTIENTS)).isEqualTo(Level.ADVANCED)
        assertThat(GameKind.entries.map(both::level).distinct()).containsExactly(Level.INTERMEDIATE)
    }

    @Test
    fun `who writes the Lattice's notes is written, and read back`() {
        model.setLatticeNotes(LatticeNotes.APP)
        settle { it.latticeNotes == LatticeNotes.APP }
        model.setLatticeNotes(LatticeNotes.HAND)
        settle { it.latticeNotes == LatticeNotes.HAND }
    }

    @Test
    fun `the sounds and the vibration are switched off and on again`() {
        model.setSound(false)
        settle { !it.sound }
        model.setHaptics(false)
        assertThat(settle { !it.haptics }.sound).isFalse()
        model.setSound(true)
        model.setHaptics(true)
        settle { it.sound && it.haptics }
    }

    @Test
    fun `every answer of the motion, the theme, the dress and the typeface is written and read back`() {
        Motion.entries.reversed().forEach { motion ->
            model.setMotion(motion)
            settle { it.motion == motion }
        }
        ThemeMode.entries.reversed().forEach { mode ->
            model.setTheme(mode)
            settle { it.themeMode == mode }
        }
        AppPalette.entries.forEach { palette ->
            model.setPalette(palette)
            settle { it.palette == palette }
        }
        AppFont.entries.reversed().forEach { font ->
            model.setFont(font)
            settle { it.font == font }
        }
        // Each one written left the others as they were.
        val last = settle { true }
        assertThat(last).isEqualTo(
            UserSettings(
                motion = Motion.entries.first(),
                themeMode = ThemeMode.entries.first(),
                palette = AppPalette.entries.last(),
                font = AppFont.entries.first(),
            ),
        )
    }

    @Test
    fun `play the first game again begins the guided game, and takes it up while it is under way`() {
        val first = opened()
        val game = runBlocking { checkNotNull(games.load(first)) }
        assertThat(game.state.setup.mode).isEqualTo(GameMode.GUIDED)
        assertThat(game.state.setup.kind).isEqualTo(GameKind.TARGET)
        assertThat(opened()).isEqualTo(first)
    }

    @Test
    fun `once the guided game is over, playing it again begins it anew`() {
        val first = opened()
        runBlocking {
            val state = checkNotNull(games.load(first)).state as TargetState
            games.save(first, Target.giveUp(state))
        }
        val again = opened()
        assertThat(again).isNotEqualTo(first)
        val game = runBlocking { checkNotNull(games.load(again)) }
        assertThat(game.state.setup.mode).isEqualTo(GameMode.GUIDED)
        assertThat(game.state.status).isEqualTo(GameStatus.PLAYING)
    }

    @Test
    fun `the home screen's card - added where the launcher takes the request, said once placed, by hand elsewhere`() {
        assertThat(model.homeCard()).isEqualTo(HomeCard.ADD)
        model.addCard()
        assertThat(launcher.asked).isEqualTo(1)
        launcher.cards = 1
        assertThat(model.homeCard()).isEqualTo(HomeCard.PLACED)
        launcher.cards = 0
        launcher.takesPins = false
        assertThat(model.homeCard()).isEqualTo(HomeCard.BY_HAND)
    }

    /** "Play the first game again" touched: the id the page is asked to open. */
    private fun opened(): Long = runBlocking {
        var id: Long? = null
        model.playGuided { id = it }
        withTimeout(10_000) {
            while (id == null) delay(10)
        }
        checkNotNull(id)
    }
}
