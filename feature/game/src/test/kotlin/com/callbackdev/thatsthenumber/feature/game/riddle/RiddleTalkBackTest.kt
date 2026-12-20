package com.callbackdev.thatsthenumber.feature.game.riddle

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
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.TalkBack
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.DAY
import com.callbackdev.thatsthenumber.feature.game.target.Targets
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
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
 * A whole game of the Riddle walked by what TalkBack hears (PLANNING.md §7.8; §11, Phase 3, step 7),
 * as [com.callbackdev.thatsthenumber.feature.game.target.TargetTalkBackTest] walks Target's: the
 * player's first Riddle, on the board, with its lines, an attempt refused, crossing out, the number
 * found and the milestone it reached; the end card read through; the advanced level on the keypad,
 * every digit read back, an attempt refused, and the game lost.
 *
 * The games are 14 January 2027's, daily #28: Base hides 31, Advanced 924.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class RiddleTalkBackTest {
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

    private fun today(level: Level): Long = runBlocking { games().dailyGame(GameKind.RIDDLE, level, DAY) }

    /** Today's Target won at Base, 4 × 4 − 3: a Riddle found today is then both in a day. */
    private fun targetWonToday() = runBlocking {
        val id = games().dailyGame(GameKind.TARGET, Level.BASE, DAY)
        games().save(id, Targets.start(Level.BASE).step(4, Operation.TIMES, 4).step(16, Operation.MINUS, 3))
    }

    /** Game [id]'s page, from its view model, the clock the test's; and what TalkBack hears of it. */
    private fun page(id: Long): TalkBack {
        val model =
            RiddleViewModel(id, false, SavedStateHandle(), games(), settings, FirstRunRepository(settings, games()))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme {
                CompositionLocalProvider(LocalSoundPlayer provides SoundPlayer {}) {
                    val state by model.state.collectAsState()
                    state?.let {
                        RiddleScreen(
                            it,
                            RiddleActions(
                                onNumber = model::touchNumber,
                                onCrossOut = model::toggleCrossOut,
                                onDigit = model::type,
                                onDelete = model::delete,
                                onTry = model::enter,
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

    /** A double tap on what TalkBack reads as [words]. */
    private fun touch(words: String) = compose.onAllNodes(hasContentDescription(words)).onFirst().performClick()

    private fun touchTag(tag: String) = compose.onNodeWithTag(tag).performClick()

    /** [number] typed on the keypad, a digit at a time, each heard as it is read back. */
    private fun TalkBack.type(number: Int): List<String> = number.toString().flatMap { digit ->
        touchTag(GameTags.digit(digit.digitToInt()))
        listen()
    }

    @Test
    fun `the first Riddle, heard move by move, to the number found and its milestone`() {
        targetWonToday()
        val talk = page(today(Level.BASE))
        // The page opens on its first line, at rest: TalkBack reads it with the page.
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.readPage()).contains(
            "A number is hidden from 1 to 100, and the clues speak of it. " +
                "Try one: each attempt missed says higher or lower.",
        )

        touch("50")
        // What the attempt brought, then the line it teaches.
        assertThat(talk.listen()).containsExactly(
            "50: the number is lower. New clue: It is not a multiple of 3.",
            "The numbers it rules out are greyed, and a row all ruled out folds away.",
        ).inOrder()
        touch("50, the number is lower")
        assertThat(talk.listen()).containsExactly("You tried 50 already.")
        touch("50, the number is lower")
        assertThat(talk.listen()).containsExactly("You tried 50 already.")

        touchTag(GameTags.CROSS_OUT)
        assertThat(talk.listen()).containsExactly("A number crossed out is a note for you, never an attempt.")
        touch("24")
        assertThat(talk.listen()).isEmpty()
        // Crossing out off, the direction's line stands again in its place, and is not said twice.
        touchTag(GameTags.CROSS_OUT)
        assertThat(talk.listen()).isEmpty()

        touch("20")
        assertThat(talk.listen()).containsExactly(
            "20: the number is higher. New clue: It is not a multiple of 5.",
            "Each attempt missed brings a clue too. All together they leave one number only.",
        ).inOrder()
        touch("31")
        assertThat(talk.listen()).containsExactly(
            "That’s the number.",
            "Milestone: Both in a day. Target and Riddle won on the same day.",
        ).inOrder()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `the end card, read through`() {
        val talk = page(today(Level.BASE))
        for (number in listOf("50", "20", "31")) {
            touch(number)
            talk.listen()
        }
        val read = talk.read(GameTags.PAGE)
        assertThat(read).containsAtLeast(
            "50: the number is lower. 20: the number is higher. 31",
            "That’s the number.",
            "31",
            "Found in 3 attempts, with 4 clues.",
            "Play Intermediate",
            "Play it again, as practice",
            "Share the result",
            "The card of 31",
            "A prime: only 1 and itself divide it.",
            "2 divisors",
            "1, 31",
            "In Roman numerals: X, X, X, I",
            "In binary: 1, 1, 1, 1, 1",
        ).inOrder()
    }

    @Test
    fun `the advanced level, typed and read back, to the game lost`() {
        val talk = page(today(Level.ADVANCED))
        assertThat(talk.listen()).isEmpty()

        assertThat(talk.type(550)).containsExactly("Typed: 5", "Typed: 55", "Typed: 550").inOrder()
        touchTag(GameTags.DELETE)
        assertThat(talk.listen()).containsExactly("Typed: 55")
        touchTag(GameTags.DELETE)
        touchTag(GameTags.DELETE)
        // The last digit deleted is said too, as a text field says it.
        assertThat(talk.listen()).containsExactly("Nothing typed")
        talk.type(550)
        touchTag(GameTags.TRY)
        // The attempt empties what was typed and says only its own sentence, and the line it teaches.
        assertThat(talk.listen()).containsExactly(
            "550: the number is higher. New clue: It is a multiple of 3.",
            "The numbers still possible stand above the keys, between two bounds.",
        ).inOrder()

        talk.type(950)
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly(
            "950: the number is lower. New clue: It is a multiple of 4.",
            "Each attempt missed brings a clue too. All together they leave one number only.",
        ).inOrder()
        talk.type(990)
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly("You know it is below 950.")
        repeat(3) { touchTag(GameTags.DELETE) }
        talk.listen()

        for (number in listOf(800, 900)) {
            talk.type(number)
            touchTag(GameTags.TRY)
            talk.listen()
        }
        talk.type(930)
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly("930: the number is lower.", "It was 924.").inOrder()
        assertThat(talk.appeared).isEmpty()
        assertThat(talk.read(GameTags.PAGE)).containsAtLeast(
            "It was 924.",
            "924",
            "2 times 2 times 3 times 7 times 11",
            "All the clues together led only there.",
        ).inOrder()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, every sentence in its words`() {
        targetWonToday()
        val talk = page(today(Level.ADVANCED))
        assertThat(talk.type(550)).containsExactly("Scritto: 5", "Scritto: 55", "Scritto: 550").inOrder()
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly(
            "550: il numero è più alto. Nuovo indizio: È un multiplo di 3.",
            "Sopra i tasti restano i numeri ancora possibili, tra due limiti.",
        ).inOrder()
        talk.type(950)
        touchTag(GameTags.TRY)
        talk.listen()
        talk.type(990)
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly("Sai già che è più basso di 950.")
        repeat(3) { touchTag(GameTags.DELETE) }
        talk.listen()
        talk.type(924)
        touchTag(GameTags.TRY)
        assertThat(talk.listen()).containsExactly(
            "Ecco il numero.",
            "Traguardo: Tutti e due in un giorno. Bersaglio e Indovinello vinti nello stesso giorno.",
        ).inOrder()
    }
}
