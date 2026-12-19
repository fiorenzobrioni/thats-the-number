package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.home.Scenes.TODAY
import com.callbackdev.thatsthenumber.feature.home.Scenes.found
import com.callbackdev.thatsthenumber.feature.home.Scenes.missed
import com.callbackdev.thatsthenumber.feature.home.Scenes.state
import com.callbackdev.thatsthenumber.feature.home.Scenes.underWay
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

/**
 * The start page drawn from its states (PLANNING.md §7.12, §7.13): today's three scripts in every
 * state, a month with every result and a day opened, free play under way, Hard on; what each touch
 * asks for; in the three languages, both themes and the sizes every page is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    private val dailies = mutableListOf<Pair<Script, LocalDate>>()
    private val months = mutableListOf<YearMonth>()
    private val days = mutableListOf<LocalDate>()
    private val levels = mutableListOf<Pair<Script, Level>>()
    private val takenUp = mutableListOf<Script>()
    private val newFree = mutableListOf<Script>()
    private val hard = mutableListOf<Boolean>()

    private fun draw(state: HomeUiState = state(), dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                HomeScreen(
                    state = state,
                    onDaily = { script, date -> dailies += script to date },
                    onMonth = { months += it },
                    onDay = { days += it },
                    onLevel = { script, level -> levels += script to level },
                    onTakeUpFree = { takenUp += it },
                    onNewFree = { newFree += it },
                    onHard = { hard += it },
                )
            }
        }
    }

    private val page = hasTestTag(HomeTags.PAGE)

    private fun said(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    /** The README's start page: a week of December played, today half done. */
    private val readme: HomeUiState by lazy {
        val d = { day: Int -> LocalDate.of(2026, 12, day) }
        state(
            date = d(23),
            counted = listOf(
                found(Script.FACTORS, d(18), 4), found(Script.DIGITS, d(18), 3), found(Script.NUMERALS, d(18), 2),
                found(Script.FACTORS, d(19), 3), missed(Script.DIGITS, d(19)), found(Script.NUMERALS, d(19), 4),
                found(Script.FACTORS, d(20), 5), found(Script.DIGITS, d(20), 4),
                found(Script.FACTORS, d(21), 2), found(Script.DIGITS, d(21), 3),
                found(Script.NUMERALS, d(21), 3, on = d(22)),
                found(Script.FACTORS, d(22), 4), found(Script.DIGITS, d(22), 5), missed(Script.NUMERALS, d(22), 4),
                found(Script.FACTORS, d(23), 3), underWay(Script.DIGITS, d(23), 2),
            ),
        )
    }

    @Test
    fun `today's card says each script's number, and how it stands, as one sentence a row`() {
        draw()
        compose.onNodeWithContentDescription("Today’s number · #33").assertExists()
        assertThat(
            said(HomeTags.today(Script.FACTORS)),
        ).isEqualTo("Factors. Five primes, below 100,000. Found in 3 attempts.")
        assertThat(said(HomeTags.today(Script.DIGITS))).startsWith("Digits. A ")
        assertThat(said(HomeTags.today(Script.DIGITS))).endsWith(". 2 attempts of 6 used.")
        assertThat(said(HomeTags.today(Script.NUMERALS))).matches("Numerals\\. [5-7] letters\\. To play\\.")
        compose.onNodeWithText("Found in 3", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("2 of 6", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("To play", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(HomeTags.today(Script.NUMERALS)).assertHasClickAction().performClick()
        assertThat(dailies).containsExactly(Script.NUMERALS to TODAY)
        compose.assertAccessible()
    }

    @Test
    fun `the one button takes up the first under way, and plays the first to play`() {
        draw()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Take up Digits")).performClick()
        assertThat(dailies).containsExactly(Script.DIGITS to TODAY)
    }

    @Test
    fun `a day not begun shows its three to play, and Hard on its line`() {
        draw(state(counted = emptyList(), settings = UserSettings(hard = true)))
        compose.onNodeWithContentDescription("Today’s number · #33 · Hard").assertExists()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Play Factors"))
        compose.onAllNodesWithText("To play", useUnmergedTree = true).assertCountEquals(3)
        compose.onNodeWithText("No streak running. Find a number on its own day, and one begins.").assertExists()
        compose.onNodeWithText("No number played this month yet.").performScrollTo()
        compose.onNodeWithContentDescription("Free play · Hard").performScrollTo()
        compose.onNodeWithTag(HomeTags.HARD).performScrollTo().assertIsOn()
        compose.walkPage(page, "home-none")
    }

    @Test
    fun `the three over, the card says tomorrow brings three more`() {
        draw(
            state(
                counted = Scenes.january.filter { it.date != TODAY } + listOf(
                    found(Script.FACTORS, TODAY, 3),
                    missed(Script.DIGITS, TODAY),
                    found(Script.NUMERALS, TODAY, 4),
                ),
            ),
        )
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assertDoesNotExist()
        compose.onNodeWithText("Today’s three are played. Tomorrow brings three more.").assertExists()
        compose.onNode(
            hasText("Missed") and hasAnyAncestor(hasTestTag(HomeTags.today(Script.DIGITS))),
            useUnmergedTree = true,
        )
            .assertExists()
        compose.writeScreenshot("home-over")
    }

    @Test
    fun `the streaks are three numbers over their scripts, and say what keeps them going`() {
        draw()
        compose.onNodeWithText("Days in a row, each found on its day").assertExists()
        compose.onNodeWithContentDescription("Factors: 8 days").assertExists()
        compose.onNodeWithContentDescription("Digits: 4 days").assertExists()
        compose.onNodeWithContentDescription("Numerals: 0 days").assertExists()
        compose.onNodeWithText("Find today’s numbers to keep them going.").assertExists()
        // The foot is not a button: nothing is behind it yet.
        compose.onNodeWithTag(HomeTags.STREAKS).assertHasNoClickAction()
    }

    @Test
    fun `the calendar says each day as one sentence, and opens a day touched`() {
        draw()
        compose.onNodeWithText("January 2027").performScrollTo()
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 7)))).isEqualTo(
            "Thursday 7 January: Factors found later, from the archive, Digits missed later, from the archive, " +
                "Numerals not played",
        )
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 20)))).isEqualTo("Wednesday 20 January: not yet")
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2027, 1, 20))).assertHasNoClickAction()
        compose.onNodeWithText("26 found, 4 missed. 2 caught up later.").assertExists()
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2027, 1, 5))).performScrollTo().performClick()
        assertThat(days).containsExactly(LocalDate.of(2027, 1, 5))
        // The month turns back only: today's is the last.
        compose.onNodeWithTag(HomeTags.MONTH_NEXT).assertDoesNotExist()
        compose.onNodeWithContentDescription("Previous month").performClick()
        assertThat(months).containsExactly(YearMonth.of(2026, 12))
        compose.assertAccessible()
    }

    @Test
    fun `a day opened shows its three rows, each with what a touch does`() {
        val day = LocalDate.of(2027, 1, 7)
        draw(state(opened = day))
        compose.onNodeWithText("Thursday 7 January · #21").performScrollTo()
        compose.onNodeWithTag(HomeTags.day(day)).assertIsSelected()
        assertThat(said(HomeTags.opened(Script.FACTORS))).isEqualTo(
            "Factors. Five primes, below 100,000. Found later, from the archive. See.",
        )
        compose.onNodeWithText("Missed, later", useUnmergedTree = true).assertExists()
        compose.onNode(
            hasText("Not played") and hasAnyAncestor(hasTestTag(HomeTags.opened(Script.NUMERALS))),
            useUnmergedTree = true,
        )
            .assertExists()
        compose.onNodeWithTag(HomeTags.opened(Script.NUMERALS)).performScrollTo().performClick()
        assertThat(dailies).containsExactly(Script.NUMERALS to day)
        compose.walkPage(page, "home-day-opened")
    }

    @Test
    fun `December, the first month, has its days before the first daily faint and untouchable`() {
        draw(state(month = YearMonth.of(2026, 12)))
        compose.onNodeWithText("December 2026").performScrollTo()
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2026, 12, 17))).assertHasNoClickAction()
        assertThat(
            said(HomeTags.day(LocalDate.of(2026, 12, 17))),
        ).isEqualTo("Thursday 17 December: before the first number")
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2026, 12, 18))).assertHasClickAction()
        compose.onNodeWithTag(HomeTags.MONTH_PREVIOUS).assertDoesNotExist()
        compose.onNodeWithContentDescription("Next month").performClick()
        assertThat(months).containsExactly(YearMonth.of(2027, 1))
    }

    @Test
    fun `free play chooses a script and its level, and plays a number`() {
        draw()
        compose.onNodeWithTag(HomeTags.freeScript(Script.FACTORS)).performScrollTo().assertIsSelected()
        compose.onNodeWithText("Five primes, from 2 to 23, as today’s number.").assertExists()
        compose.onNodeWithTag(HomeTags.level(Level.INTERMEDIATE)).assertIsSelected()
        compose.onNodeWithTag(HomeTags.freeScript(Script.NUMERALS)).performClick()
        compose.onNodeWithText("Eight and nine letters.").assertExists()
        compose.onNodeWithTag(HomeTags.level(Level.ADVANCED)).performScrollTo().performClick()
        assertThat(levels).containsExactly(Script.NUMERALS to Level.ADVANCED)
        compose.onNodeWithTag(HomeTags.FREE_PLAY).performScrollTo().assert(hasText("Play a number")).performClick()
        assertThat(newFree).containsExactly(Script.NUMERALS)
        compose.assertAccessible()
    }

    @Test
    fun `a free number under way is taken up, or a new one asked for`() {
        val numerals = Scenes.free(Script.NUMERALS, Level.BASE, "IVXL".map(Roman.LETTERS::indexOf))
        draw(
            state(
                free = mapOf(Script.NUMERALS to numerals),
                settings = UserSettings(levels = mapOf(Script.NUMERALS to Level.ADVANCED)),
            ),
        )
        compose.onNodeWithTag(HomeTags.freeScript(Script.NUMERALS)).performScrollTo().assertIsSelected()
        compose.onNodeWithText("A number is under way, at Base: 1 attempt of 5 used.").performScrollTo()
        compose.onNodeWithTag(
            HomeTags.FREE_TAKE_UP,
        ).performScrollTo().assert(hasText("Take up your number")).performClick()
        compose.onNodeWithTag(
            HomeTags.FREE_NEW,
        ).performScrollTo().assert(hasText("A new number, at Advanced")).performClick()
        assertThat(takenUp).containsExactly(Script.NUMERALS)
        assertThat(newFree).containsExactly(Script.NUMERALS)
        compose.onAllNodesWithTag(HomeTags.FREE_PLAY).assertCountEquals(0)
        compose.walkPage(page, "home-free-under-way")
    }

    @Test
    fun `Hard is a switch, the whole row its target`() {
        draw()
        compose.onNodeWithTag(HomeTags.HARD).performScrollTo().assertHasClickAction().performClick()
        assertThat(hard).containsExactly(true)
    }

    @Test
    fun `the start page, as the README shows it`() {
        draw(readme)
        compose.writeScreenshot("home-readme")
        compose.walkPage(page, "home")
    }

    @Test
    fun `the start page in the dark`() {
        draw(readme, dark = true)
        compose.walkPage(page, "home-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(state(opened = LocalDate.of(2027, 1, 7)))
        compose.onNodeWithContentDescription("Il numero di oggi · #33").assertExists()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Torna a Cifre"))
        assertThat(
            said(HomeTags.today(Script.FACTORS)),
        ).isEqualTo("Fattori. Cinque primi, sotto 100.000. Trovato in 3 tentativi.")
        compose.onNodeWithText("Gennaio 2027").performScrollTo()
        compose.onNodeWithText("26 trovati, 4 mancati. 2 recuperati dopo.").assertExists()
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 20)))).isEqualTo("Mercoledì 20 gennaio: non ancora")
        compose.walkPage(page, "home-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        val numerals = Scenes.free(Script.FACTORS, Level.ADVANCED, listOf(2, 2, 3, 5, 7, 11))
        draw(state(free = mapOf(Script.FACTORS to numerals), settings = UserSettings(hard = true)))
        compose.onNodeWithContentDescription("El número de hoy · #33 · difícil").assertExists()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Vuelve a Cifras"))
        compose.onNodeWithText("Hay un número en curso, nivel Avanzado: 1 intento de 8.").performScrollTo()
        compose.walkPage(page, "home-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the words wrap and the tiles keep their size`() {
        draw(state(opened = LocalDate.of(2027, 1, 9)))
        compose.walkPage(page, "home-large-text", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone the three marks fit a day`() {
        draw(state(opened = LocalDate.of(2027, 1, 7)))
        compose.walkPage(page, "home-320", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw(readme)
        val today = compose.onNodeWithTag(HomeTags.TODAY).fetchSemanticsNode().boundsInRoot
        val root = compose.onNodeWithTag(HomeTags.PAGE).fetchSemanticsNode().boundsInRoot
        assertThat(today.left - root.left).isWithin(1f).of(root.right - today.right)
        assertThat(today.width).isLessThan(root.width * 0.8f)
        compose.walkPage(page, "home-foldable")
    }
}
