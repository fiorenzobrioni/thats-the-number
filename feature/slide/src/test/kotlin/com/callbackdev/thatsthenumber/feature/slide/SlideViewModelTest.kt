package com.callbackdev.thatsthenumber.feature.slide

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.Free
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.DAY
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineScheduler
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
import java.time.ZoneId

/**
 * Slide played through its page's view model, Room and the real engine (PLANNING.md §11, Phase 4,
 * step 4): every mode pushed, closed in the middle and taken up again; a push that moves nothing and
 * one refused; undo, start again and the way seen; a classic's milestones at their push and its new
 * game asked about; the day's levels, today's and a past day's. 14 January 2027's games, day #28.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class SlideViewModelTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private var today = DAY
    private val calendar get() = DailyCalendar(Clock.fixed(today.atTime(21, 30).atZone(rome).toInstant(), rome))

    /** The page's own time: how long a milestone's note stands. */
    private val time = TestCoroutineScheduler()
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
        Dispatchers.setMain(UnconfinedTestDispatcher(time))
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

    private fun slides() = SlideRepository(database) { calendar }

    private fun open(id: Long, saved: SavedStateHandle = SavedStateHandle(), askToLeave: Boolean = false) =
        SlideViewModel(id, askToLeave, saved, slides(), settings, DayTicker { calendar })

    private fun SlideViewModel.awaitState(until: (SlideUiState) -> Boolean = { true }): SlideUiState =
        runBlocking { withTimeout(10_000) { state.filterNotNull().first(until) } }

    private fun SlideViewModel.awaitNext(): Long =
        runBlocking { withTimeout(10_000) { next.filterNotNull().first() } }.id

    private fun kept(id: Long): SlideState = runBlocking { checkNotNull(slides().load(id)).state }

    private fun problem(level: Level = Level.INTERMEDIATE): Long =
        runBlocking { checkNotNull(slides().problem(level, DAY)) }

    private fun quotients(level: Level = Level.BASE): Long =
        runBlocking { checkNotNull(slides().quotients(level, DAY)) }

    /** The pushes saved so far are in the database once [done] holds of what is kept. */
    private fun settle(id: Long, done: (SlideState) -> Boolean) {
        repeat(1_000) {
            if (done(kept(id))) return
            Thread.sleep(5)
        }
        error("the game's pushes were not saved")
    }

    /** A push that moves something now, and one that moves nothing, if there is one. */
    private fun moving(state: SlideState) = Push.entries.first { Slide.push(state, it) is SlidePlay.Moved }

    @Test
    fun `the day's Problem played, closed in the middle and taken up again to its goal`() {
        val id = problem()
        val first = open(id)
        val way = checkNotNull(first.awaitState().game.setup.way)
        for (push in way.take(3)) first.push(push)
        val three = first.awaitState { it.game.moves == 3 }
        assertThat((three.moment?.what as SlideMoment.Moved).push).isEqualTo(way[2])
        settle(id) { it.moves == 3 }

        // Another view model, another repository, the same database: at rest, nothing just done.
        val second = open(id)
        val taken = second.awaitState()
        assertThat(taken.game).isEqualTo(three.game)
        assertThat(taken.moment).isNull()
        assertThat(taken.leaving).isEmpty()
        for (push in way.drop(3)) second.push(push)
        val won = second.awaitState { it.finished }
        assertThat(won.status).isEqualTo(SlideStatus.WON)
        settle(id) { it.status == SlideStatus.WON }
        // Over, it takes no push.
        second.push(Push.LEFT)
        assertThat(second.awaitState().game).isEqualTo(won.game)
    }

    @Test
    fun `a push that moves nothing is no move, and twice is two moments`() {
        // Pushed until it is against a wall, a board moves no further that way.
        val id = quotients()
        val model = open(id)
        var state = model.awaitState().game
        while (Slide.push(state, Push.LEFT) !is SlidePlay.Still) {
            model.push(Push.LEFT)
            state = model.awaitState().game
        }
        model.push(Push.LEFT)
        val once = checkNotNull(model.awaitState().moment)
        assertThat(once.what).isEqualTo(SlideMoment.Still(Push.LEFT))
        model.push(Push.LEFT)
        val twice = checkNotNull(model.awaitState().moment)
        assertThat(twice.what).isEqualTo(once.what)
        assertThat(twice.id).isNotEqualTo(once.id)
        assertThat(model.awaitState().game).isEqualTo(state)
        assertThat(kept(id)).isEqualTo(state)
    }

    @Test
    fun `a Problem's moves spent, a push is refused and the undo gives the last one back`() {
        val id = problem(Level.BASE)
        val model = open(id)
        val spent = SlideGame.spent(model.awaitState().game)
        spent.pushes.forEach(model::push)
        assertThat(model.awaitState().line).isInstanceOf(SlideLine.Spent::class.java)
        model.push(Push.LEFT)
        val refused = model.awaitState()
        assertThat(refused.moment?.what).isEqualTo(SlideMoment.Refused(Push.LEFT))
        assertThat(refused.line).isInstanceOf(SlideLine.Spent::class.java)
        assertThat(refused.game).isEqualTo(spent)

        val tiles = refused.tiles
        model.undo()
        val back = model.awaitState()
        assertThat(back.game).isEqualTo(Slide.undo(spent))
        assertThat(back.moment?.what).isEqualTo(SlideMoment.Undone(spent.pushes.last()))
        assertThat(back.line).isNull()
        // The tiles that were there before the push are the same ones, back in their places.
        assertThat(back.tiles.map { it.id } intersect tiles.map { it.id }.toSet()).isNotEmpty()
        settle(id) { it == back.game }

        model.push(spent.pushes.last())
        assertWithMessage("the same tile enters again").that(model.awaitState().game).isEqualTo(spent)
        model.startAgain()
        val again = model.awaitState()
        assertThat(again.game.moves).isEqualTo(0)
        assertThat(again.moment?.what).isEqualTo(SlideMoment.StartedAgain)
        settle(id) { it.moves == 0 }
        // Nothing to take back at the start: nothing happens.
        model.undo()
        assertThat(model.awaitState().moment).isEqualTo(again.moment)
    }

    @Test
    fun `the way seen ends a board as lost`() {
        val id = quotients()
        val model = open(id)
        model.push(moving(model.awaitState().game))
        model.seeTheWay()
        val seen = model.awaitState()
        assertThat(seen.status).isEqualTo(SlideStatus.LOST)
        assertThat(seen.moment).isNull()
        settle(id) { it.waySeen }
    }

    @Test
    fun `the classic and Make the 256 have no undo and no way`() {
        val ids = runBlocking { listOf(slides().classic(), checkNotNull(slides().dayGame(DAY))) }
        for (id in ids) {
            val model = open(id)
            model.push(moving(model.awaitState().game))
            val state = model.awaitState().game
            model.undo()
            model.startAgain()
            model.seeTheWay()
            assertThat(model.awaitState().game).isEqualTo(state)
        }
    }

    /** The classic of seed 37 under way, no push played: one just begun, with that seed for its own. */
    private fun classicOf37(): Long = runBlocking {
        val id = slides().classic()
        val row = checkNotNull(database.slides().game(id))
        database.slides().delete(id)
        database.slides().insert(row.copy(id = 0, seed = 37, top = SlideGame.classic().top))
    }

    /** What whoever keeps the highest tile in a corner pushes now. */
    private fun SlideViewModel.pushToCorner() {
        val game = awaitState().game
        push(CORNER.first { Slide.push(game, it) is SlidePlay.Moved })
    }

    @Test
    fun `a classic's milestones are said at their push, stand a while under the next ones, then go`() {
        val id = classicOf37()
        val model = open(id)
        repeat(172) { model.pushToCorner() }
        assertThat(model.awaitState().note).isNull()
        model.pushToCorner()
        val said = model.awaitState()
        assertThat(said.game.top).isEqualTo(256)
        assertThat(said.note).isEqualTo(Milestone.TILE_256)
        assertThat(said.milestones).containsExactly(Milestone.TILE_256)
        // A push that comes at once leaves it there to be read.
        model.pushToCorner()
        assertThat(model.awaitState().note).isEqualTo(Milestone.TILE_256)
        time.advanceTimeBy(SlideViewModel.NOTE_MILLIS + 1)
        // It waits for a push, not for the time alone.
        assertThat(model.awaitState().note).isEqualTo(Milestone.TILE_256)
        model.pushToCorner()
        assertThat(model.awaitState().note).isNull()
        assertWithMessage("kept for the end card").that(model.awaitState().milestones)
            .containsExactly(Milestone.TILE_256)

        repeat(270 - 175) { model.pushToCorner() }
        assertThat(model.awaitState().note).isEqualTo(Milestone.TILE_512)
        assertThat(model.awaitState().milestones).containsExactly(Milestone.TILE_256, Milestone.TILE_512).inOrder()
        while (!model.awaitState().finished) model.pushToCorner()
        val over = model.awaitState()
        assertThat(over.status).isEqualTo(SlideStatus.ENDED)
        assertThat(over.game.moves).isEqualTo(440)
        assertThat(over.game.score).isEqualTo(6212)
        assertThat(over.note).isNull()
        settle(id) { it == over.game }
    }

    @Test
    fun `a new classic gives way at once with no push, and is asked about over one`() {
        val id = runBlocking { slides().classic() }
        val untouched = open(id)
        untouched.awaitState()
        untouched.newGame()
        val second = untouched.awaitNext()
        assertThat(second).isNotEqualTo(id)
        assertThat(runBlocking { slides().load(id) }).isNull()

        val saved = SavedStateHandle()
        val model = open(second, saved)
        model.push(moving(model.awaitState().game))
        model.newGame()
        assertThat(model.awaitState().asking).isTrue()
        // Nothing is pushed under the question, which a page taken away and back still asks.
        val asked = model.awaitState().game
        model.push(moving(asked))
        assertThat(model.awaitState().game).isEqualTo(asked)
        assertThat(open(second, saved).awaitState().asking).isTrue()
        model.keep()
        assertThat(model.awaitState().asking).isFalse()
        model.newGame()
        model.leave()
        val third = model.awaitNext()
        assertThat(third).isNotEqualTo(second)
        assertThat(kept(second).status).isEqualTo(SlideStatus.ENDED)
        assertThat(kept(second).score).isEqualTo(asked.score)
        assertThat(kept(third).moves).isEqualTo(0)
    }

    @Test
    fun `a free Problem with a push is asked about and left, one with none is not asked`() {
        val id = runBlocking { slides().freeProblem(Level.BASE) }.let { (it as Free.Begun).id }
        assertThat(open(id, askToLeave = true).awaitState().asking).isFalse()
        val played = open(id)
        played.push(moving(played.awaitState().game))
        settle(id) { it.moves == 1 }
        val model = open(id, askToLeave = true)
        assertThat(model.awaitState().asking).isTrue()
        model.leave()
        val left = model.awaitState { it.finished }
        assertThat(left.status).isEqualTo(SlideStatus.LOST)
        assertThat(kept(id).left).isTrue()
    }

    @Test
    fun `a level of the day opens its game and is kept as the player's`() {
        val model = open(problem(Level.INTERMEDIATE))
        assertThat(model.awaitState().levels).isEqualTo(Level.entries)
        // The one on screen asks nothing.
        model.playLevel(Level.INTERMEDIATE)
        assertThat(model.next.value).isNull()
        model.playLevel(Level.ADVANCED)
        val next = model.awaitNext()
        assertThat(kept(next).setup.level).isEqualTo(Level.ADVANCED)
        assertThat(kept(next).setup.date).isEqualTo(DAY)
        assertThat(runBlocking { settings.current() }.level(SlideMode.PROBLEM)).isEqualTo(Level.ADVANCED)
        assertThat(runBlocking { settings.current() }.level(SlideMode.QUOTIENTS)).isEqualTo(Level.INTERMEDIATE)
    }

    @Test
    fun `a day that is past offers only the levels it began`() {
        val id = quotients(Level.INTERMEDIATE)
        quotients(Level.ADVANCED)
        today = DAY.plusDays(1)
        val model = open(id)
        assertThat(model.awaitState().levels).containsExactly(Level.INTERMEDIATE, Level.ADVANCED).inOrder()
        model.playLevel(Level.BASE)
        assertThat(model.next.value).isNull()
        model.playLevel(Level.ADVANCED)
        assertThat(kept(model.awaitNext()).setup.level).isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `a game that is not there is missing`() {
        val model = open(404)
        assertThat(model.missing.value).isTrue()
        assertThat(model.state.value).isNull()
    }

    /** The game played to its end along its fewest way. */
    private fun SlideViewModel.solve(): SlideUiState {
        checkNotNull(awaitState().game.setup.way).forEach(::push)
        return awaitState { it.finished }
    }

    @Test
    fun `a day's Problem over offers the nearest level to play, and its own as practice, once`() {
        val id = problem(Level.INTERMEDIATE)
        val advanced = open(problem(Level.ADVANCED))
        advanced.solve()
        val model = open(id)
        model.solve()
        // Advanced is over already: the nearest left is below.
        assertThat(model.awaitState { it.end?.next?.level == Level.BASE }.end?.next?.practice).isTrue()
        settle(id) { it.status == SlideStatus.WON }
        model.playPractice()
        val practice = model.awaitNext()
        assertThat(practice).isNotEqualTo(id)
        assertThat(kept(practice).setup).isEqualTo(kept(id).setup)
        val replay = open(practice)
        assertThat(replay.awaitState().practice).isTrue()
        assertThat(replay.solve().shareable).isFalse()
        // From a practice its own level is another game: the counted one, over.
        replay.playLevel(Level.INTERMEDIATE)
        assertThat(replay.awaitNext()).isEqualTo(id)
    }

    @Test
    fun `under way nothing comes next`() {
        val model = open(problem())
        model.awaitState()
        model.playPractice()
        model.playAnother()
        assertThat(model.next.value).isNull()
    }

    @Test
    fun `after a free board another is drawn at the player's level, or the one begun meanwhile is asked about`() {
        val id = runBlocking { slides().freeQuotients(Level.BASE) }.let { (it as Free.Begun).id }
        val model = open(id)
        model.solve()
        settle(id) { it.status == SlideStatus.WON }
        runBlocking { settings.setLevel(SlideMode.QUOTIENTS, Level.ADVANCED) }
        model.playAnother()
        val another = model.awaitNext()
        assertThat(kept(another).setup.level).isEqualTo(Level.ADVANCED)
        assertThat(kept(another).setup.free).isTrue()

        val other = open(another)
        other.push(moving(other.awaitState().game))
        settle(another) { it.moves == 1 }
        val again = open(id)
        again.awaitState { it.finished }
        again.playAnother()
        assertThat(again.awaitNext()).isEqualTo(another)
        assertThat(again.next.value?.askToLeave).isTrue()
    }

    @Test
    fun `after a classic over a new one begins, and never ends the one under way`() {
        val id = classicOf37()
        val model = open(id)
        while (!model.awaitState().finished) model.pushToCorner()
        settle(id) { it.status == SlideStatus.ENDED }
        model.playAnother()
        val second = model.awaitNext()
        assertThat(kept(second).moves).isEqualTo(0)
        val played = open(second)
        played.push(moving(played.awaitState().game))
        settle(second) { it.moves == 1 }
        val again = open(id)
        again.awaitState { it.finished }
        again.playAnother()
        assertThat(again.awaitNext()).isEqualTo(second)
        assertThat(kept(second).status).isEqualTo(SlideStatus.PLAYING)
    }

    // -- A first game's lines (PLANNING.md §4.17) ------------------------------------------------

    @Test
    fun `a first game says its lines to its end, taken up at its moment, and the next of its kind none`() {
        val id = quotients()
        val first = open(id)
        assertThat(first.awaitState().lesson).isEqualTo(SlideLesson.PAIR)
        val way = checkNotNull(first.awaitState().game.setup.way)
        first.push(way[0])
        assertThat(first.awaitState { it.game.moves == 1 }.lesson).isEqualTo(SlideLesson.APART)
        settle(id) { it.moves == 1 }

        val second = open(id)
        assertThat(second.awaitState().lesson).isEqualTo(SlideLesson.APART)
        second.undo()
        assertThat(second.awaitState { it.game.moves == 0 }.lesson).isEqualTo(SlideLesson.PAIR)
        second.seeTheWay()
        assertThat(second.awaitState { it.finished }.lesson).isNull()
        settle(id) { it.status.finished }

        // Over: the next board has none, nor has this one played again; another kind's are still due.
        assertThat(open(quotients(Level.ADVANCED)).awaitState().teaching).isFalse()
        second.playPractice()
        assertThat(open(second.awaitNext()).awaitState().teaching).isFalse()
        assertThat(open(problem()).awaitState().lesson).isEqualTo(SlideLesson.ENTERS)
    }

    private companion object {
        val CORNER = listOf(Push.LEFT, Push.DOWN, Push.RIGHT, Push.UP)
    }
}
