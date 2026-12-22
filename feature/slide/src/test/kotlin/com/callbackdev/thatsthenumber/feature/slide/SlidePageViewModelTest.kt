package com.callbackdev.thatsthenumber.feature.slide

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.slide.SlideStanding
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.DAY
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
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
import java.time.ZoneId

/**
 * Slide's page through its view model, Room and the real engine (PLANNING.md §7.24): every door
 * opened, what it opened standing on the page once it is played, and each question asked where it is.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class SlidePageViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private var today = DAY
    private val calendar get() = DailyCalendar(Clock.fixed(today.atTime(21, 30).atZone(rome).toInstant(), rome))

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

    private val slides by lazy { SlideRepository(database) { calendar } }

    private fun page() = SlidePageViewModel(DayTicker { calendar }, slides, settings)

    private fun SlidePageViewModel.await(until: (SlidePageUiState) -> Boolean = { true }): SlidePageUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    /** What a touch opened. */
    private fun opened(touch: ((NextSlide) -> Unit) -> Unit): NextSlide = runBlocking {
        val game = CompletableDeferred<NextSlide>()
        touch { game.complete(it) }
        withTimeout(10_000) { game.await() }
    }

    private fun kept(id: Long): SlideState = runBlocking { checkNotNull(slides.load(id)).state }

    /** One push on game [id], as its page plays and saves it. */
    private fun push(id: Long) = runBlocking {
        val state = kept(id)
        val moved = Push.entries.firstNotNullOf { Slide.push(state, it) as? SlidePlay.Moved }
        slides.save(id, moved.state)
    }

    private fun solve(id: Long) = runBlocking { slides.save(id, SlideGame.solved(kept(id))) }

    @Test
    fun `Make the 256 is begun, taken up, and once over played again as practice`() {
        val page = page()
        assertThat(page.await().make?.standing).isEqualTo(SlideStanding.WAITING)
        val id = opened { page.openMake(DAY, it) }.id
        assertWithMessage("opened and not pushed it still waits")
            .that(page.await().make?.standing).isEqualTo(SlideStanding.WAITING)
        push(id)
        assertThat(page.await { it.make?.standing == SlideStanding.UNDER_WAY }.make?.moves).isEqualTo(1)
        assertThat(opened { page.openMake(DAY, it) }).isEqualTo(NextSlide(id))
        runBlocking { slides.save(id, SlideGame.corner(kept(id), 1_000)) }
        page.await { it.make?.standing == SlideStanding.WON || it.make?.standing == SlideStanding.LOST }
        val practice = opened { page.practiceMake(DAY, it) }.id
        assertThat(practice).isNotEqualTo(id)
        assertThat(kept(practice).setup).isEqualTo(kept(id).setup)
    }

    @Test
    fun `each of the day's three opens its own, over at its end, and keeps no level`() {
        val page = page()
        val id = opened { page.openPuzzle(SlideMode.PROBLEM, Level.ADVANCED, DAY, it) }.id
        assertThat(kept(id).setup.level).isEqualTo(Level.ADVANCED)
        solve(id)
        val row = page.await { it.problems.rows.last().standing == SlideStanding.WON }.problems.rows.last()
        assertThat(row.moves).isEqualTo(row.fewest)
        assertThat(opened { page.openPuzzle(SlideMode.PROBLEM, Level.ADVANCED, DAY, it) }.id).isEqualTo(id)
        val board = opened { page.openPuzzle(SlideMode.QUOTIENTS, Level.BASE, DAY, it) }.id
        assertThat(kept(board).setup.mode).isEqualTo(SlideMode.QUOTIENTS)
        assertThat(page.await().problems.level).isEqualTo(Level.INTERMEDIATE)
    }

    @Test
    fun `a free one is drawn at the level chosen, taken up, and over one with a push asked about`() {
        val page = page()
        page.setLevel(SlideMode.PROBLEM, Level.ADVANCED)
        page.await { it.problems.level == Level.ADVANCED }
        assertThat(page.await().quotients.level).isEqualTo(Level.INTERMEDIATE)
        val first = opened { page.newFree(SlideMode.PROBLEM, it) }
        assertThat(first.askToLeave).isFalse()
        assertThat(kept(first.id).setup.level).isEqualTo(Level.ADVANCED)
        // With no push it is not under way: another takes its place.
        assertThat(page.await().problems.underWay).isNull()
        val second = opened { page.newFree(SlideMode.PROBLEM, it) }.id
        push(second)
        assertThat(page.await { it.problems.underWay != null }.problems.underWay)
            .isEqualTo(FreePuzzleUi(Level.ADVANCED, 1))
        assertThat(opened { page.takeUpFree(SlideMode.PROBLEM, it) }).isEqualTo(NextSlide(second))
        assertThat(opened { page.newFree(SlideMode.PROBLEM, it) }).isEqualTo(NextSlide(second, askToLeave = true))
        // Quotients has its own.
        val board = opened { page.newFree(SlideMode.QUOTIENTS, it) }
        assertThat(kept(board.id).setup.mode).isEqualTo(SlideMode.QUOTIENTS)
    }

    @Test
    fun `the classic is begun, taken up, and a new one over it is asked about on its page`() {
        val page = page()
        assertThat(page.await().classic).isEqualTo(ClassicUi(null, null, null))
        val id = opened(page::openClassic).id
        push(id)
        page.await { it.classic.underWay != null }
        assertThat(opened(page::openClassic)).isEqualTo(NextSlide(id))
        assertThat(opened(page::newClassic)).isEqualTo(NextSlide(id, askToLeave = true))
        assertThat(kept(id).status).isEqualTo(SlideStatus.PLAYING)
        runBlocking { slides.save(id, SlideGame.corner(kept(id), 10_000)) }
        val over = kept(id)
        assertThat(over.status).isEqualTo(SlideStatus.ENDED)
        // The records and the game under way are two flows: the page is whole once both have come.
        val classic = page.await { it.classic.bestScore != null && it.classic.underWay == null }.classic
        assertThat(classic).isEqualTo(ClassicUi(over.score, over.top, null))
    }

    @Test
    fun `a game of a day just past, never begun, opens nothing, and one begun does`() {
        val page = page()
        val id = opened { page.openPuzzle(SlideMode.PROBLEM, Level.BASE, DAY, it) }.id
        today = DAY.plusDays(1)
        var touched: NextSlide? = null
        page.openMake(DAY) { touched = it }
        assertThat(touched).isNull()
        assertThat(opened { page.openPuzzle(SlideMode.PROBLEM, Level.BASE, DAY, it) }.id).isEqualTo(id)
    }
}
