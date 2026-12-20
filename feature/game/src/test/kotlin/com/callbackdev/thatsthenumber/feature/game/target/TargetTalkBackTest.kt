package com.callbackdev.thatsthenumber.feature.game.target

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.TalkBack
import com.callbackdev.thatsthenumber.feature.game.target.Targets.DAY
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Clock
import java.time.ZoneId

/**
 * A whole game of Target walked by what TalkBack hears (PLANNING.md §7.8; §11, Phase 3, step 7):
 * the page drawn from its view model, on Room and the real engine, touched as a TalkBack player
 * touches it (a double tap on what is read), every move followed by the sentences the phone would
 * speak ([TalkBack]): a touch out of order, a refusal made twice, the help, a step, its undoing, the
 * same step again, a start again, the way to the number found; then the end card read through as a
 * swipe reads it, and a free game left from its question. Nothing the page says may come from a
 * node that appears with it, which the phone does not speak.
 *
 * The games are 14 January 2027's, daily #28: the Intermediate's 6, 6, 10, 10, 25 to 176.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class TargetTalkBackTest {
    @get:Rule val compose = createComposeRule()

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val clock = Clock.fixed(DAY.atTime(21, 30).atZone(rome).toInstant(), rome)
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var database: ThatsTheNumberDatabase

    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        // As TargetViewModelTest: the whole of a model runs on the test's thread.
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

    private fun today(level: Level): Long = runBlocking { games().dailyGame(GameKind.TARGET, level, DAY) }

    /** Game [id]'s page, from its view model, the clock the test's; and what TalkBack hears of it. */
    private fun page(id: Long, askToLeave: Boolean = false): TalkBack {
        val model = TargetViewModel(id, askToLeave, SavedStateHandle(), games(), settings)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme {
                CompositionLocalProvider(LocalSoundPlayer provides SoundPlayer {}) {
                    val state by model.state.collectAsState()
                    state?.let {
                        TargetScreen(
                            it,
                            TargetActions(
                                onNumber = model::touchNumber,
                                onOperation = model::touchOperation,
                                onUndo = model::undo,
                                onStartAgain = model::startAgain,
                                onHelp = model::help,
                                onGiveUp = model::giveUp,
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

    /** A double tap on what TalkBack reads as each of [words], one after the other. */
    private fun touch(vararg words: String) = words.forEach {
        compose.onAllNodes(hasContentDescription(it)).onFirst().performClick()
    }

    private fun touchTag(tag: String) = compose.onNodeWithTag(tag).performClick()

    @Test
    fun `a whole game, heard move by move`() {
        val talk = page(today(Level.INTERMEDIATE))
        assertThat(talk.listen()).isEmpty()

        touch("times")
        assertThat(talk.listen()).containsExactly("Choose a number first.")
        touch("25", "divided by", "6")
        assertThat(talk.listen()).containsExactly("25 divided by 6 is not a whole number.")
        // The same refusal again (25 and ÷ still held) is heard again: a moment of its own.
        touch("6")
        assertThat(talk.listen()).containsExactly("25 divided by 6 is not a whole number.")

        touchTag(GameTags.HELP)
        assertThat(talk.listen()).containsExactly("Try 25 plus 6.")
        touch("plus", "6")
        assertThat(talk.listen()).containsExactly("25 plus 6 makes 31")
        touchTag(GameTags.UNDO)
        assertThat(talk.listen()).containsExactly("Undone: 25 plus 6 makes 31.")
        // The step undone, made again: the same sentence, heard again.
        touch("25", "plus", "6")
        assertThat(talk.listen()).containsExactly("25 plus 6 makes 31")
        touch("times", "6")
        assertThat(talk.listen()).containsExactly("31 times 6 makes 186")
        touchTag(GameTags.START_AGAIN)
        assertThat(talk.listen()).containsExactly("Back to the start.")

        touch("25", "plus", "6")
        assertThat(talk.listen()).containsExactly("25 plus 6 makes 31")
        touch("times", "6")
        assertThat(talk.listen()).containsExactly("31 times 6 makes 186")
        touch("minus", "10")
        assertThat(talk.listen()).containsExactly("186 minus 10 makes 176", "That’s the number.").inOrder()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `the guided game, its lessons heard after the moves they follow, each once`() {
        val talk = page(runBlocking { games().guidedGame() })
        // The goal is on the page as it opens, at rest: TalkBack reads it with the page.
        assertThat(talk.listen()).isEmpty()

        touch("7")
        assertThat(talk.listen()).containsExactly("Now an operation, then a second number.")
        touch("times", "8")
        assertThat(talk.listen()).containsExactly(
            "8 times 7 makes 56",
            "From here 13 is more than a step away. Undo takes a step back; Help shows one.",
        ).inOrder()
        // Back where it began: the goal and the operation's line stand again, said once already.
        touchTag(GameTags.UNDO)
        assertThat(talk.listen()).containsExactly("Undone: 8 times 7 makes 56.")
        touch("3")
        assertThat(talk.listen()).isEmpty()
        touch("plus", "2")
        assertThat(talk.listen()).containsExactly(
            "3 plus 2 makes 5",
            "The two became one, in their place. Each number is used once.",
        ).inOrder()
        touch("plus", "8")
        assertThat(talk.listen()).containsExactly(
            "8 plus 5 makes 13",
            "That’s the number.",
            "Not every number was needed. That is all there is to it. Two numbers a day: one to build, one to find.",
        ).inOrder()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `the end card, read through`() {
        val talk = page(today(Level.INTERMEDIATE))
        touch("25", "plus", "6", "times", "6", "minus", "10")
        talk.listen()
        val read = talk.read(GameTags.PAGE)
        assertThat(read.subList(read.indexOf("That’s the number."), read.size)).containsExactly(
            "That’s the number.",
            "176",
            "2 times 2 times 2 times 2 times 11",
            "Built in 3 steps.",
            "Play Advanced",
            "Play it again, as practice",
            "Share the result",
            "The card of 176",
            "10 divisors",
            "1, 2, 4, 8, 11, 16, 22, 44, 88, 176",
            "Below 176 they add up to 196: more than 176, so it is abundant.",
            "In Roman numerals: C, L, X, X, V, I",
            "In binary: 1, 0, 1, 1, 0, 0, 0, 0",
        ).inOrder()
    }

    @Test
    fun `a game given up is told how it ended`() {
        val talk = page(today(Level.BASE))
        touchTag(GameTags.GIVE_UP)
        assertThat(talk.listen()).containsExactly("The target was 13.")
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `a free game with a move opens on its question, heard, and is left`() {
        val id = runBlocking { games().freeGame(GameKind.TARGET, Level.BASE).id }
        val begun = runBlocking { checkNotNull(games().load(id)).state as TargetState }
        val played = (Target.play(begun, TargetStep(0, Operation.PLUS, 1)) as TargetPlay.Accepted).state
        runBlocking { games().save(id, played) }

        val talk = page(id, askToLeave = true)
        // The page opens on the question, the reason it was opened: it is told as it is shown.
        assertThat(talk.listen()).containsExactly("Leave this one?")
        touchTag(GameTags.LEAVE_YES)
        assertThat(talk.listen()).containsExactly("The target was ${begun.puzzle.target}.")
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, every sentence in its words`() {
        val talk = page(today(Level.INTERMEDIATE))
        touch("25", "diviso", "6")
        assertThat(talk.listen()).containsExactly("25 diviso 6 non dà un numero intero.")
        touchTag(GameTags.HELP)
        assertThat(talk.listen()).containsExactly("Prova 25 più 6.")
        touch("più", "6")
        assertThat(talk.listen()).containsExactly("25 più 6 fa 31")
        touchTag(GameTags.UNDO)
        assertThat(talk.listen()).containsExactly("Annullato: 25 più 6 fa 31.")
        touch("25", "più", "6", "per", "6")
        talk.listen()
        touchTag(GameTags.START_AGAIN)
        assertThat(talk.listen()).containsExactly("Di nuovo dall’inizio.")
        touch("25", "più", "6", "per", "6", "meno", "10")
        assertThat(talk.listen()).containsAtLeast("186 meno 10 fa 176", "Ecco il numero.").inOrder()
        val read = talk.read(GameTags.PAGE)
        assertThat(read).containsAtLeast("2 per 2 per 2 per 2 per 11", "In numeri romani: C, L, X, X, V, I").inOrder()
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, every sentence in its words`() {
        val talk = page(today(Level.INTERMEDIATE))
        touch("25", "entre", "6")
        assertThat(talk.listen()).containsExactly("25 entre 6 no da un número entero.")
        touchTag(GameTags.HELP)
        assertThat(talk.listen()).containsExactly("Prueba 25 más 6.")
        touch("más", "6")
        assertThat(talk.listen()).containsExactly("25 más 6 da 31")
        touchTag(GameTags.UNDO)
        assertThat(talk.listen()).containsExactly("Deshecho: 25 más 6 da 31.")
        touch("25", "más", "6", "por", "6")
        talk.listen()
        touchTag(GameTags.START_AGAIN)
        assertThat(talk.listen()).containsExactly("De nuevo desde el principio.")
        touch("25", "más", "6", "por", "6", "menos", "10")
        assertThat(talk.listen()).containsAtLeast("186 menos 10 da 176", "Ese es el número.").inOrder()
        val read = talk.read(GameTags.PAGE)
        assertThat(read).containsAtLeast("2 por 2 por 2 por 2 por 11", "En números romanos: C, L, X, X, V, I").inOrder()
    }
}
