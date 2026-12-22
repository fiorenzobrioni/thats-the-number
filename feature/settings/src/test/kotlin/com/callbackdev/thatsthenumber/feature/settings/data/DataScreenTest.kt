package com.callbackdev.thatsthenumber.feature.settings.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.DataContents
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.backup.Backup
import com.callbackdev.thatsthenumber.core.testing.TalkBack
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * Your data drawn from its states (PLANNING.md §7.18): what the phone holds, a copy being saved, a
 * copy saved, a refusal, the question before a restore with what it replaces or with nothing lost,
 * a copy back; what each touch asks for; in the three languages, both themes and the sizes every
 * page is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class DataScreenTest {
    @get:Rule val compose = createComposeRule()

    private var backs = 0
    private var confirms = 0
    private var cancels = 0
    private var dismissals = 0

    private val held = DataContents(games = 70, numbers = 57, milestones = 3)
    private val copy = RestorePreview(
        backup = Backup(exportedAtMillis = 0, zone = "Europe/Rome", app = "0.20.0"),
        contents = DataContents(games = 31, numbers = 26, milestones = 1),
        savedOn = LocalDate.of(2027, 1, 2),
    )

    private fun draw(state: DataUiState = DataUiState(held), dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                DataScreen(
                    state = state,
                    onBack = { backs++ },
                    actions = DataActions(
                        confirmRestore = { confirms++ },
                        cancelRestore = { cancels++ },
                        dismissOutcome = { dismissals++ },
                    ),
                )
            }
        }
    }

    private val page = hasTestTag(DataTags.PAGE)

    @Test
    fun `the page says what the phone holds, as one list, and how to keep a copy or bring one back`() {
        draw()
        compose.onNodeWithText("Your data").assertExists()
        compose.onNodeWithText("70 games played, 57 numbers in the notebook, 3 milestones").assertExists()
        compose.onNodeWithText("Save a copy").assertExists()
        compose.onNodeWithText("Open a copy").performScrollTo()
        compose.onNodeWithTag(DataTags.BACK).performClick()
        assertThat(backs).isEqualTo(1)
        compose.assertAccessible()
        compose.walkPage(page, "data")
    }

    @Test
    fun `a phone with nothing says so`() {
        draw(DataUiState(DataContents(0, 0, 0)))
        compose.onNodeWithText("No game played yet.").assertExists()
    }

    @Test
    fun `one of each is said in the singular`() {
        draw(DataUiState(DataContents(games = 1, numbers = 1, milestones = 1)))
        compose.onNodeWithText("one game played, one number in the notebook, one milestone").assertExists()
    }

    @Test
    fun `while a copy is saved its button says so and both hold`() {
        draw(DataUiState(held, task = DataTask.SAVING))
        compose.onNodeWithText("Saving the copy…").assertExists()
        compose.onNodeWithTag(DataTags.button(DataTags.KEEP)).assertIsNotEnabled()
        compose.onNodeWithTag(DataTags.button(DataTags.BRING)).assertIsNotEnabled()
        compose.writeScreenshot("data-saving")
    }

    @Test
    fun `a copy saved is said under its card, and closed`() {
        draw(DataUiState(held, outcome = DataOutcome.Saved("thatsthenumber-backup-2027-01-14.json")))
        compose.onNodeWithText("Copy saved as thatsthenumber-backup-2027-01-14.json.").assertExists()
        compose.onNodeWithTag(DataTags.CLOSE).performClick()
        assertThat(dismissals).isEqualTo(1)
    }

    @Test
    fun `a refusal is said under the card that read it`() {
        draw(DataUiState(held, outcome = DataOutcome.Failed(DataFailure.DAMAGED)))
        compose.onNodeWithText("That copy is damaged, and cannot be brought back. Nothing was changed.")
            .performScrollTo()
        compose.writeScreenshot("data-refused")
    }

    @Test
    fun `what a copy came to is told as it comes, and the same refusal again`() {
        var state by mutableStateOf(DataUiState(held))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme { DataScreen(state = state, onBack = {}, actions = DataActions()) }
        }
        compose.mainClock.advanceTimeByFrame()
        val talk = TalkBack(compose)
        state = DataUiState(held, outcome = DataOutcome.Saved("copy.json"))
        assertThat(talk.listen()).containsExactly("Copy saved as copy.json.")
        repeat(2) {
            state = DataUiState(held, task = DataTask.READING)
            talk.listen()
            state = DataUiState(held, outcome = DataOutcome.Failed(DataFailure.DAMAGED))
            assertThat(talk.listen())
                .contains("That copy is damaged, and cannot be brought back. Nothing was changed.")
        }
        state = DataUiState(held)
        assertThat(talk.listen().filter { "damaged" in it }).isEmpty()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `the question says what the copy holds and what it takes the place of`() {
        draw(DataUiState(held, preview = copy))
        compose.onNodeWithText("Bring back this copy?").assertExists()
        compose.onNodeWithText(
            "Saved on 2 January 2027, it holds 31 games played, 26 numbers in the notebook, one milestone.",
        ).assertExists()
        compose.onNodeWithText(
            "It will take the place of what this phone holds: 70 games played, 57 numbers in the notebook, " +
                "3 milestones.",
        ).assertExists()
        compose.writeScreenshot("data-question")
        compose.onNodeWithTag(DataTags.CANCEL).performClick()
        compose.onNodeWithTag(DataTags.CONFIRM).performClick()
        assertThat(cancels).isEqualTo(1)
        assertThat(confirms).isEqualTo(1)
    }

    @Test
    fun `on a phone with nothing, the question says nothing is lost`() {
        draw(DataUiState(DataContents(0, 0, 0), preview = copy))
        compose.onNodeWithText("This phone holds nothing yet: nothing is lost.").assertExists()
    }

    @Test
    fun `on a phone with games under way and none over, the question says them`() {
        val state = mutableStateOf(DataUiState(DataContents(0, 0, 0, underWay = 1), preview = copy))
        compose.setContent {
            ThatsTheNumberTheme { DataScreen(state = state.value, onBack = {}, actions = DataActions()) }
        }
        compose.onNodeWithText("It will take the place of the game under way on this phone.").assertExists()
        compose.onNodeWithText("This phone holds nothing yet", substring = true).assertDoesNotExist()
        compose.writeScreenshot("data-question-under-way")
        state.value = DataUiState(DataContents(0, 0, 0, underWay = 3), preview = copy)
        compose.waitForIdle()
        compose.onNodeWithText("It will take the place of the 3 games under way on this phone.").assertExists()
        // A classic still under way has its 256's milestone already: both are said, in one list.
        state.value = DataUiState(DataContents(0, 0, milestones = 1, underWay = 1), preview = copy)
        compose.waitForIdle()
        compose.onNodeWithText("It will take the place of what this phone holds: one game under way, one milestone.")
            .assertExists()
        // With games over, what the phone holds is said as it was.
        state.value = DataUiState(held.copy(underWay = 2), preview = copy)
        compose.waitForIdle()
        compose.onNodeWithText("under way", substring = true).assertDoesNotExist()
    }

    @Test
    fun `games under way alone are said on the phone, in a copy and once it is back`() {
        val alone = DataContents(0, 0, 0, underWay = 2)
        val state = mutableStateOf(DataUiState(alone))
        compose.setContent {
            ThatsTheNumberTheme { DataScreen(state = state.value, onBack = {}, actions = DataActions()) }
        }
        compose.onNodeWithText("2 games under way").assertExists()
        compose.onNodeWithText("No game played yet.").assertDoesNotExist()
        compose.writeScreenshot("data-under-way")
        state.value = DataUiState(DataContents(0, 0, 0), preview = copy.copy(contents = alone.copy(underWay = 1)))
        compose.waitForIdle()
        compose.onNodeWithText("Saved on 2 January 2027, it holds one game under way.").assertExists()
        state.value = DataUiState(alone, outcome = DataOutcome.Restored(alone))
        compose.waitForIdle()
        compose.onNodeWithText("The copy is back: 2 games under way.").assertExists()
        // A copy of the choices alone still says so.
        state.value = DataUiState(alone, preview = copy.copy(contents = DataContents(0, 0, 0)))
        compose.waitForIdle()
        compose.onNodeWithText("Saved on 2 January 2027, it holds your choices, and no game.").assertExists()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `the games under way in Italian`() {
        draw(DataUiState(DataContents(0, 0, 0, underWay = 2), preview = copy))
        compose.onNodeWithText("Prenderà il posto delle 2 partite in corso su questo telefono.").assertExists()
        compose.onNodeWithText("2 partite in corso").assertExists()
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `the game under way in Spanish`() {
        draw(DataUiState(DataContents(0, 0, 0, underWay = 1), preview = copy))
        compose.onNodeWithText("Ocupará el lugar de la partida en curso en este teléfono.").assertExists()
        compose.onNodeWithText("una partida en curso").assertExists()
    }

    @Test
    fun `a copy back says what it brought`() {
        draw(DataUiState(copy.contents, outcome = DataOutcome.Restored(copy.contents)))
        compose.onNodeWithText(
            "The copy is back: 31 games played, 26 numbers in the notebook, one milestone.",
        ).performScrollTo()
    }

    @Test
    fun `the page in the dark`() {
        draw(DataUiState(held, outcome = DataOutcome.Failed(DataFailure.TOO_NEW)), dark = true)
        compose.walkPage(page, "data-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(DataUiState(held, preview = copy))
        compose.onNodeWithText("Riprendere questa copia?").assertExists()
        compose.onNodeWithText(
            "Prenderà il posto di ciò che c’è su questo telefono: 70 partite giocate, 57 numeri nel quaderno " +
                "e 3 traguardi.",
        ).assertExists()
        compose.writeScreenshot("data-question-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `the page in Italian`() {
        draw(DataUiState(held, outcome = DataOutcome.Failed(DataFailure.NOT_A_BACKUP)))
        compose.onNodeWithText("I tuoi dati").assertExists()
        compose.onNodeWithText("Quel file non è una copia di That’s The Number.").performScrollTo()
        compose.walkPage(page, "data-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(DataUiState(held, outcome = DataOutcome.Saved(null)))
        compose.onNodeWithText("Tus datos").assertExists()
        compose.onNodeWithText("Copia guardada.").performScrollTo()
        compose.walkPage(page, "data-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the words wrap`() {
        draw(DataUiState(held, outcome = DataOutcome.Failed(DataFailure.TOO_NEW)))
        compose.walkPage(page, "data-large-text", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the question still fits`() {
        draw(DataUiState(held, preview = copy))
        compose.assertAccessible()
        compose.writeScreenshot("data-question-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone`() {
        draw()
        compose.walkPage(page, "data-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw()
        compose.walkPage(page, "data-foldable")
    }
}
