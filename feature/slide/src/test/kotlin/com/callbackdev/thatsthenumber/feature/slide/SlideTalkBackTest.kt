package com.callbackdev.thatsthenumber.feature.slide

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.testing.TalkBack
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.DAY
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.along
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Clock
import java.time.ZoneId

/**
 * A game of each of Slide's four modes walked by what TalkBack hears (PLANNING.md §7.8, §7.25; §11,
 * Phase 4, step 7): the board drawn from its view model, on Room and the real engine, pushed with the
 * four keys as a TalkBack player pushes (a double tap on what is read), every push followed by the
 * sentences the phone would speak ([TalkBack]): what met and what entered, a push that moves nothing,
 * the moves spent, an undo, a start again, a board that can no longer be emptied, the way, a milestone
 * in the middle of the classic, its question; the cells where a Problem's next tile enters; then the
 * end card read through as a swipe reads it, and Slide's page. A first game of each rule is walked by its
 * lines (§4.17), said as they happen, after the push they come with, and once (Phase 6, step 3); the
 * others are walked on a phone past them.
 *
 * The games are 14 January 2027's, #28, a free Problem and the classic of seed 37.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class SlideTalkBackTest {
    @get:Rule val compose = createComposeRule()

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val calendar = DailyCalendar(Clock.fixed(DAY.atTime(21, 30).atZone(rome).toInstant(), rome))

    /** The view model's own time: how long a milestone's note stands. */
    private val time = TestCoroutineScheduler()
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var database: ThatsTheNumberDatabase
    private lateinit var model: SlideViewModel

    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        // As SlideViewModelTest: the whole of a model runs on the test's thread.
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

    private fun problem(level: Level): Long = runBlocking { checkNotNull(slides().problem(level, DAY)) }

    private fun quotients(level: Level): Long = runBlocking { checkNotNull(slides().quotients(level, DAY)) }

    /** The classic of seed 37, its first [pushes] played by whoever keeps the highest tile in a corner. */
    private fun classic(pushes: Int): Long = runBlocking {
        val id = slides().classic()
        val row = checkNotNull(database.slides().game(id))
        database.slides().delete(id)
        database.slides().insert(row.copy(id = 0, seed = 37, top = SlideGame.classic().top))
            .also { slides().save(it, SlideGame.corner(SlideGame.classic(), pushes)) }
    }

    /** The phone past Slide's first lines: yesterday's game of each kind is over, its way seen or blocked. */
    private fun pastFirstLines() = runBlocking {
        val yesterday = DAY.minusDays(1)
        val then = DailyCalendar(Clock.fixed(yesterday.atTime(12, 0).atZone(rome).toInstant(), rome))
        val slides = SlideRepository(database) { then }
        for (id in listOf(slides.problem(Level.BASE, yesterday), slides.quotients(Level.BASE, yesterday))) {
            val game = checkNotNull(slides.load(checkNotNull(id))).state
            slides.save(id, Slide.seeTheWay(game))
        }
        val day = checkNotNull(slides.dayGame(yesterday))
        database.slides().finish(day, "lost", then.now().toEpochMilli(), left = false)
        for (mode in SlideMode.entries) check(!slides().linesDue(mode)) { "$mode still has its first lines to say" }
    }

    /**
     * Game [id]'s page, from its view model, the clock the test's; and what TalkBack hears of it. On a
     * phone past the first lines, unless the game is a [first] one.
     */
    private fun page(id: Long, askToLeave: Boolean = false, first: Boolean = false): TalkBack {
        if (!first) pastFirstLines()
        model = SlideViewModel(id, askToLeave, SavedStateHandle(), slides(), settings, DayTicker { calendar })
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme {
                CompositionLocalProvider(LocalSoundPlayer provides SoundPlayer {}) {
                    val state by model.state.collectAsState()
                    state?.let {
                        SlideScreen(
                            it,
                            SlideActions(
                                onPush = model::push,
                                onUndo = model::undo,
                                onStartAgain = model::startAgain,
                                onSeeTheWay = model::seeTheWay,
                                onNewGame = model::newGame,
                                onLeave = model::leave,
                                onKeep = model::keep,
                            ),
                        )
                    }
                }
            }
        }
        // TalkBack listens from the page's first frame: what the page says as it opens is heard.
        compose.mainClock.advanceTimeByFrame()
        return TalkBack(compose)
    }

    private fun game(): SlideState = checkNotNull(model.state.value).game

    /** What is heard after a double tap on what TalkBack reads as [words]. */
    private fun TalkBack.touch(words: String): List<String> {
        compose.onNode(hasContentDescription(words)).performClick()
        return listen(MOVE_MILLIS)
    }

    private fun TalkBack.touchTag(tag: String): List<String> {
        compose.onNodeWithTag(tag).performClick()
        return listen(MOVE_MILLIS)
    }

    /** What whoever keeps the highest tile in a corner pushes now, and what is heard. */
    private fun TalkBack.pushToCorner(millis: Long = MOVE_MILLIS): List<String> {
        val push = CORNER.first { Slide.push(game(), it) is SlidePlay.Moved }
        compose.onNodeWithTag(SlideTags.key(push)).performClick()
        return listen(millis)
    }

    /** Nothing said by a node that came with its words, and no words under others. */
    private fun TalkBack.assertWhole() {
        assertThat(appeared).isEmpty()
        assertThat(covered()).isEmpty()
    }

    private fun TalkBack.readFrom(first: String): List<String> =
        read(SlideTags.PAGE).let { it.subList(it.indexOf(first), it.size) }

    @Test
    fun `a Problem, from its board read to its goal, heard push by push`() {
        val talk = page(problem(Level.BASE))
        assertThat(talk.listen()).isEmpty()
        val read = talk.read(SlideTags.PAGE)
        assertThat(read).containsAtLeast(
            "Make 32. Moves 0 of 6; it can be done in 5.",
            "Coming: 2, 2, 2, 2, 2, 2",
            "Row 1, column 1: empty. The next 2 enters here after a push right or down.",
            "Row 1, column 2: empty",
            "Row 1, column 3: 2",
            "Row 1, column 4: empty. The next 2 enters here after a push left.",
            "Row 3, column 4: 8",
            "Row 4, column 1: 4. The next 2 enters here after a push up.",
            "Push left",
            "Push up",
            "Push down",
            "Push right",
        ).inOrder()
        assertThat(read.filter { it.startsWith("Row ") }).hasSize(16)

        assertThat(talk.touch("Push left")).containsExactly("Left. A 2 enters row 1, column 4.")
        assertThat(talk.touch("Push left")).containsExactly("Left. 2 and 2 make 4. A 2 enters row 1, column 4.")
        repeat(3) { assertThat(talk.touch("Push left")).hasSize(1) }
        val spent = "The moves are spent, and no 32. Undo, start again, or see the way."
        assertThat(talk.touch("Push left"))
            .containsExactly("Left. 2 and 2 make 4. A 2 enters row 1, column 4.", spent).inOrder()
        // A push asked for once they are spent hears why again, every time.
        assertThat(talk.touch("Push left")).containsExactly(spent)
        assertThat(talk.touch("Push up")).containsExactly(spent)
        assertThat(talk.touchTag(SlideTags.UNDO)).containsExactly("Undone: left.")
        assertThat(talk.touchTag(SlideTags.START_AGAIN)).containsExactly("Back to the start.")

        assertThat(talk.touch("Push left")).containsExactly("Left. A 2 enters row 1, column 4.")
        assertThat(talk.touch("Push left")).hasSize(1)
        assertThat(talk.touch("Push up")).containsExactly(
            "Up. 4 and 4 make 8. 4 and 4 make 8. 8 and 8 make 16. A 2 enters row 4, column 1.",
        )
        assertThat(talk.touch("Push up")).containsExactly("Up. 8 and 8 make 16. A 2 enters row 4, column 1.")
        assertThat(talk.touch("Push left"))
            .containsExactly("Left. 16 and 16 make 32. A 2 enters row 1, column 4.", "Perfect shot.").inOrder()
        assertThat(talk.readFrom("Perfect shot.")).containsExactly(
            "Perfect shot.",
            "32",
            "Play Intermediate",
            "Play it again, as practice",
            "Share the result",
        ).inOrder()
        // Over, no cell says where a tile would enter, and none is to come.
        assertThat(talk.read(SlideTags.PAGE).filter { "enters" in it || "Coming" in it }).isEmpty()
        talk.assertWhole()
    }

    @Test
    fun `an advanced Problem in its fewest is told its end, then its milestone`() {
        val id = problem(Level.ADVANCED)
        val begun = runBlocking { checkNotNull(slides().load(id)).state }
        val way = checkNotNull(begun.setup.way)
        runBlocking { slides().save(id, begun.along(way.size - 1)) }
        val talk = page(id)
        compose.onNodeWithTag(SlideTags.key(way.last())).performClick()
        assertThat(talk.listen(MOVE_MILLIS).drop(1)).containsExactly(
            "Perfect shot.",
            "Milestone: Perfect shot. An advanced Problem solved in its fewest moves.",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `a Quotients board, its pairs and its quotients heard, to its last two tiles`() {
        val talk = page(quotients(Level.INTERMEDIATE))
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.read(SlideTags.PAGE).map { it.replace('\u00A0', ' ') }).containsAtLeast(
            "Tiles 8 · Moves 0 · Fewest 4",
            "Row 1, column 1: 2",
            "Row 1, column 3: empty",
            "Row 1, column 4: 21",
        ).inOrder()
        assertThat(talk.touch("Push left")).containsExactly("Left. 2 and 2 vanish.")
        assertThat(talk.touch("Push up")).containsExactly("Up. 21 and 3 make 7.")
        // The same push that moves nothing, twice: heard twice.
        assertThat(talk.touch("Push up")).containsExactly("Nothing moves up.")
        assertThat(talk.touch("Push up")).containsExactly("Nothing moves up.")
        assertThat(talk.touch("Push left")).containsExactly("Left. 7 and 7 vanish.")
        assertThat(talk.touch("Push up")).containsExactly("Up. 20 and 4 make 5.")
        val end = "Emptied in 5 moves; the fewest was 4."
        assertThat(talk.touch("Push up")).containsExactly("Up. 5 and 5 vanish.", end).inOrder()
        val read = talk.readFrom(end)
        assertThat(read.take(2)).containsExactly(end, "The way, in 4 moves:").inOrder()
        assertThat(read[2]).matches("((left|up|right|down)(, )?){4}")
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a board that can no longer be emptied, and its way`() {
        val talk = page(quotients(Level.ADVANCED))
        assertThat(talk.touch("Spingi a sinistra"))
            .containsExactly("A sinistra. 4 e 4 spariscono. 4 e 2 fanno 2.")
        assertThat(talk.touch("Spingi a sinistra")).containsExactly(
            "A sinistra. 2 e 2 spariscono.",
            "Questa tavola non si può più svuotare. Annulla, o ricomincia.",
        ).inOrder()
        assertThat(talk.touch("Spingi a sinistra")).containsExactly("Niente si muove a sinistra.")
        assertThat(talk.touchTag(SlideTags.UNDO)).containsExactly("Annullato: a sinistra.")
        assertThat(talk.touchTag(SlideTags.START_AGAIN)).containsExactly("Di nuovo dall’inizio.")
        assertThat(talk.touchTag(SlideTags.SEE_WAY)).containsExactly(
            "La soluzione, in 6 mosse: in su, a sinistra, in su, a sinistra, in su, a sinistra.",
        )
        assertThat(talk.readFrom("La soluzione, in 6 mosse:")).containsAtLeast(
            "La soluzione, in 6 mosse:",
            "in su, a sinistra, in su, a sinistra, in su, a sinistra",
            "Rigiocala, per esercizio",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `Make the 256 whole, every push heard, to its end and the card of its tile`() {
        val talk = page(runBlocking { checkNotNull(slides().dayGame(DAY)) })
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.pushToCorner()).containsExactly("Left. A 2 enters row 4, column 2.")
        while (game().moves < 110) {
            // A push after the other, as fast as a sentence comes: none is lost.
            val heard = talk.pushToCorner(millis = 300)
            assertWithMessage("push ${game().moves}").that(heard).hasSize(1)
            assertThat(heard.single()).matches("(Left|Up|Right|Down)\\. .*A [24] enters row \\d, column \\d\\.")
        }
        val end = "Blocked before the 256, after 111 moves."
        assertThat(talk.pushToCorner().last()).isEqualTo(end)
        assertThat(talk.readFrom(end)).containsExactly(
            end,
            "64",
            "Play it again, as practice",
            "Share the result",
            "The card of 64",
            "7 divisors",
            "1, 2, 4, 8, 16, 32, 64",
            "Below 64 they add up to 63: less than 64, so it is deficient.",
            "A square: 8 times 8.",
            "A cube: 4 times 4 times 4.",
            "A power of two: 6 twos multiplied together.",
            "In Roman numerals: L, X, I, V",
            "In binary: 1, 0, 0, 0, 0, 0, 0",
            "8 times 8, 4 times 4 times 4 and six twos multiplied together: a square, a cube and a power of 2 " +
                "at once. It is the number of squares on a chessboard.",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `the classic's milestone in the middle of the game, and its question`() {
        val talk = page(classic(172))
        assertThat(talk.listen()).isEmpty()
        val milestone = "Milestone: The first 256. A 256 made, in the classic or the day’s game."
        assertThat(talk.pushToCorner()).containsExactly(
            "Left. 2 and 2 make 4. 4 and 4 make 8. 128 and 128 make 256. A 2 enters row 2, column 4.",
            milestone,
        ).inOrder()
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(milestone)
        time.advanceTimeBy(SlideViewModel.NOTE_MILLIS + 1)
        // The rule back in its place says nothing: it was read as the page was.
        assertThat(talk.pushToCorner()).containsExactly("Left. A 2 enters row 1, column 4.")
        assertThat(talk.touchTag(SlideTags.NEW_GAME)).containsExactly("End this game?")
        assertThat(talk.readFrom("End this game?")).containsExactly(
            "End this game?",
            "Its score stays: 2,124, its highest tile 256.",
            "Keep playing",
            "End it",
        ).inOrder()
        assertThat(talk.touchTag(PageTags.LEAVE_NO)).isEmpty()
        assertThat(talk.pushToCorner()).containsExactly("Left. A 2 enters row 4, column 4.")
        talk.assertWhole()
    }

    @Test
    fun `the classic to its last push, and its end read through`() {
        val talk = page(classic(439))
        val end = "The game is over: no move changes the board."
        assertThat(talk.pushToCorner())
            .containsExactly("Left. 2 and 2 make 4. A 2 enters row 1, column 4.", end).inOrder()
        assertThat(talk.readFrom(end).take(5).map { it.replace('\u00A0', ' ') }).containsExactly(
            end,
            "512",
            "Score 6,212 · Highest tile 512 · 440 moves",
            "A new game",
            "The card of 512",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a free Problem opens on its question, heard, and is left with its way`() {
        val id = runBlocking { (slides().freeProblem(Level.BASE) as Free.Begun).id }
        val begun = runBlocking { checkNotNull(slides().load(id)).state }
        runBlocking { slides().save(id, begun.along(1)) }
        val talk = page(id, askToLeave = true)
        assertThat(talk.listen()).containsExactly("Lasciare questa partita?")
        assertThat(talk.touchTag(PageTags.LEAVE_YES)).containsExactly(
            "La soluzione, in 5 mosse: a sinistra, in giù, a sinistra, in su, in su.",
        )
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, every sentence in its words`() {
        val talk = page(problem(Level.BASE))
        assertThat(talk.read(SlideTags.PAGE)).containsAtLeast(
            "Haz 32. Movimientos 0 de 6; se puede en 5.",
            "Llegan: 2, 2, 2, 2, 2, 2",
            "Fila 1, columna 1: vacía. El próximo 2 entra aquí tras un empujón a la derecha o abajo.",
        ).inOrder()
        assertThat(talk.touch("Empuja a la izquierda"))
            .containsExactly("A la izquierda. Entra un 2 en la fila 1, columna 4.")
        assertThat(talk.touchTag(SlideTags.UNDO)).containsExactly("Deshecho: a la izquierda.")
        for (push in checkNotNull(
            game().setup.way,
        ).dropLast(1)) {
            assertThat(talk.touchTag(SlideTags.key(push))).hasSize(1)
        }
        assertThat(talk.touch("Empuja a la izquierda")).containsExactly(
            "A la izquierda. 16 y 16 hacen 32. Entra un 2 en la fila 1, columna 4.",
            "Tiro perfecto.",
        ).inOrder()
        talk.assertWhole()
    }

    // -- A first game, by its lines -------------------------------------------------------------

    @Test
    fun `a first Problem says its two lines, each once, and a line that answers a push before them`() {
        val talk = page(problem(Level.BASE), first = true)
        val enters = "The next tile is the first of those coming. A cell says when it would enter there."
        val moves = "You have one move more than the fewest. Undo as often as you like, and try again."
        // At rest as the page opens: read in its place, said by nothing.
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(enters)
        val push = "Left. A 2 enters row 1, column 4."
        assertThat(talk.touch("Push left")).containsExactly(push, moves).inOrder()
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(moves)
        // Taken back, the first stands there again, and neither is said twice.
        assertThat(talk.touchTag(SlideTags.UNDO)).containsExactly("Undone: left.")
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(enters)
        assertThat(talk.touch("Push left")).containsExactly(push)
        repeat(4) { assertThat(talk.touch("Push left")).hasSize(1) }
        val spent = "The moves are spent, and no 32. Undo, start again, or see the way."
        assertThat(talk.touch("Push left").last()).isEqualTo(spent)
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(spent)
        assertThat(talk.touchTag(SlideTags.UNDO)).containsExactly("Undone: left.")
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(moves)
        talk.assertWhole()
    }

    @Test
    fun `a first board says its two lines to its end, and the next board none`() {
        val talk = page(quotients(Level.INTERMEDIATE), first = true)
        val pair = "Two equal ones vanish; if one divides the other, the quotient is left: 15 and 3 make 5."
        val apart = "Two that do not divide stay side by side. Undo freely: the board is to be emptied."
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(pair)
        assertThat(talk.touch("Push left")).containsExactly("Left. 2 and 2 vanish.", apart).inOrder()
        assertThat(talk.touch("Push up")).containsExactly("Up. 21 and 3 make 7.")
        assertThat(talk.touch("Push up")).containsExactly("Nothing moves up.")
        assertThat(talk.touch("Push left")).containsExactly("Left. 7 and 7 vanish.")
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(apart)
        assertThat(talk.touch("Push up")).hasSize(1)
        assertThat(talk.touch("Push up"))
            .containsExactly("Up. 5 and 5 vanish.", "Emptied in 5 moves; the fewest was 4.").inOrder()
        assertThat(runBlocking { slides().linesDue(SlideMode.QUOTIENTS) }).isFalse()
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a first day's game says the push, then the join until two have met, then its rule`() {
        val talk = page(runBlocking { checkNotNull(slides().dayGame(DAY)) }, first = true)
        val join = "Due uguali che si incontrano diventano la loro somma. Poi ne entra una nuova."
        assertThat(talk.read(SlideTags.SAYING)).containsExactly(
            "Scorri il dito sulla tavola, o tocca una freccia: tutte le tessere vanno da quella parte.",
        )
        assertThat(talk.pushToCorner().last()).isEqualTo(join)
        while (game().score == 0) {
            assertThat(talk.read(SlideTags.SAYING)).containsExactly(join)
            assertThat(talk.pushToCorner()).hasSize(1)
        }
        assertThat(talk.read(SlideTags.SAYING).single()).startsWith("Fai un 256 nel minor numero di mosse.")
        // Its lines are said: the next push is heard alone.
        assertThat(talk.pushToCorner()).hasSize(1)
        talk.assertWhole()
    }

    @Test
    fun `Slide's page read through, each game with how it stands and what it asks`() {
        val state = SlidePages.page(day = SlidePages.half(), underWay = SlidePages.underWay())
        compose.setContent { ThatsTheNumberTheme { SlidePageScreen(state, SlidePageActions()) } }
        val talk = TalkBack(compose)
        val read = talk.read(SlidePageTags.PAGE).map { it.replace('\u00A0', ' ') }
        assertThat(read).containsAtLeast(
            "Make the 256 · #28",
            "Under way · 87 moves",
            "Take it up",
            "Problems",
            "Problem, Base: perfect. 5 moves, 6 allowed.",
            "Quotients",
            "Quotients, Intermediate: way seen. 8 tiles.",
            "One is under way, at Advanced: 2 moves.",
            "Classic",
        ).inOrder()
        assertThat(read.count { it.startsWith("Problem, ") }).isEqualTo(Level.entries.size)
        assertThat(talk.covered()).isEmpty()
    }

    private companion object {
        val CORNER = listOf(Push.LEFT, Push.DOWN, Push.RIGHT, Push.UP)

        /** A push's every moment: its tiles settled, its end risen, and what each says. */
        const val MOVE_MILLIS = 1_200L
    }
}
