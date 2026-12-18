package com.callbackdev.thatsthenumber.shell

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Script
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
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * The provisional start page drawn from its states (PLANNING.md §7.9): the name, the date and the
 * three dailies with how each stands, in the three languages, both themes and the sizes every page
 * is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class StartPageTest {
    @get:Rule val compose = createComposeRule()

    private val opened = mutableListOf<Script>()

    /** The first daily's date, with a game in each of its states. */
    private val first = StartUiState(
        LocalDate.of(2026, 12, 18),
        listOf(
            DailyUi(Script.FACTORS, 1, DailyState.ToPlay),
            DailyUi(Script.DIGITS, 1, DailyState.UnderWay),
            DailyUi(Script.NUMERALS, 1, DailyState.Found(3)),
        ),
    )

    /** A later day: a number of three figures, a game missed and one found at the first attempt. */
    private val later = StartUiState(
        LocalDate.of(2027, 5, 9),
        listOf(
            DailyUi(Script.FACTORS, 143, DailyState.Missed),
            DailyUi(Script.DIGITS, 143, DailyState.Found(1)),
            DailyUi(Script.NUMERALS, 143, DailyState.ToPlay),
        ),
    )

    private fun draw(state: StartUiState = first, dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { StartPage(state, onOpen = { opened += it }) }
        }
    }

    private fun row(script: Script) = compose.onNodeWithTag(ShellTags.daily(script))

    /**
     * The date in full as [tag]'s language writes it. Asked of the platform, as the page asks: where
     * the comma goes is the language's own business, and changes with the data a system carries.
     */
    private fun fullDate(date: LocalDate, tag: String): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.forLanguageTag(tag)).format(date)

    private fun assertDate(date: LocalDate, tag: String, vararg words: String) {
        val written = fullDate(date, tag)
        for (word in words) assertThat(written).contains(word)
        compose.onNodeWithContentDescription(written).assertIsDisplayed()
        // The capitals are drawn: TalkBack gets the words.
        compose.onAllNodesWithText(written.uppercase(Locale.forLanguageTag(tag))).assertCountEquals(0)
    }

    @Test
    fun `says the name, the date and how each daily stands`() {
        draw()
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        assertDate(first.date, "en-GB", "Friday", "18", "December", "2026")
        // The capitals are drawn: TalkBack gets the words.
        compose.onAllNodesWithText("THAT’S THE NUMBER").assertCountEquals(0)
        row(Script.FACTORS).assertTextEquals("Factors", "#1 · To play").assertHasClickAction()
        row(Script.DIGITS).assertTextEquals("Digits", "#1 · Under way")
        row(Script.NUMERALS).assertTextEquals("Numerals", "#1 · Found in 3")
        compose.assertAccessible()
        compose.writeScreenshot("start")
    }

    @Test
    fun `a touch opens the script's game`() {
        draw()
        row(Script.DIGITS).performClick()
        row(Script.FACTORS).performClick()
        assertThat(opened).containsExactly(Script.DIGITS, Script.FACTORS).inOrder()
    }

    @Test
    fun `a game missed, and one found at the first attempt`() {
        draw(later)
        assertDate(later.date, "en-GB", "Sunday", "9", "May", "2027")
        row(Script.FACTORS).assertTextEquals("Factors", "#143 · Missed")
        row(Script.DIGITS).assertTextEquals("Digits", "#143 · Found in 1")
        compose.assertAccessible()
    }

    @Test
    fun `a date before the first daily has the name and the date alone`() {
        draw(StartUiState(LocalDate.of(2026, 12, 17), emptyList()))
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        assertDate(LocalDate.of(2026, 12, 17), "en-GB", "Thursday", "17")
        for (script in Script.entries) row(script).assertDoesNotExist()
        compose.assertAccessible()
    }

    @Test
    fun `dark`() {
        draw(dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("start-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw()
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        assertDate(first.date, "it-IT", "venerdì", "18", "dicembre", "2026")
        row(Script.FACTORS).assertTextEquals("Fattori", "#1 · Da giocare")
        row(Script.DIGITS).assertTextEquals("Cifre", "#1 · In corso")
        row(Script.NUMERALS).assertTextEquals("Romani", "#1 · Trovato in 3")
        compose.writeScreenshot("start-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a game missed`() {
        draw(later)
        row(Script.FACTORS).assertTextEquals("Fattori", "#143 · Mancato")
        row(Script.DIGITS).assertTextEquals("Cifre", "#143 · Trovato in 1")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw()
        assertDate(first.date, "es-ES", "viernes", "18", "diciembre", "2026")
        row(Script.FACTORS).assertTextEquals("Factores", "#1 · Por jugar")
        row(Script.DIGITS).assertTextEquals("Cifras", "#1 · En curso")
        row(Script.NUMERALS).assertTextEquals("Romanos", "#1 · Encontrado en 3")
        compose.writeScreenshot("start-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a game missed`() {
        draw(later)
        row(Script.FACTORS).assertTextEquals("Factores", "#143 · Fallado")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `on a small phone at twice the text size`() {
        draw(later)
        compose.walkPage(hasTestTag(ShellTags.PAGE), "start-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw()
        compose.walkPage(hasTestTag(ShellTags.PAGE), "start-foldable")
    }
}
