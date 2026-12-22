package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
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
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.home.Scenes.TODAY
import com.callbackdev.thatsthenumber.feature.home.Scenes.at
import com.callbackdev.thatsthenumber.feature.home.Scenes.game
import com.callbackdev.thatsthenumber.feature.home.Scenes.january
import com.callbackdev.thatsthenumber.feature.home.Scenes.state
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

/**
 * The start page drawn from its states (PLANNING.md §7.11, §7.12): today's two games in every
 * state, a month with every result and a day opened, free play under way; what each touch asks
 * for; in the three languages, both themes and the sizes every page is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    private val dailies = mutableListOf<Triple<GameKind, Level, LocalDate>>()
    private val months = mutableListOf<YearMonth>()
    private val days = mutableListOf<LocalDate>()
    private val levels = mutableListOf<Pair<GameKind, Level>>()
    private val takenUp = mutableListOf<GameKind>()
    private val newFree = mutableListOf<GameKind>()
    private var notebooks = 0
    private var progress = 0
    private var settings = 0
    private var slide = 0
    private var lattice = 0

    private fun draw(state: HomeUiState = state(), dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                HomeScreen(
                    state = state,
                    onDaily = { kind, level, date -> dailies += Triple(kind, level, date) },
                    onMonth = { months += it },
                    onDay = { days += it },
                    onLevel = { kind, level -> levels += kind to level },
                    onTakeUpFree = { takenUp += it },
                    onNewFree = { newFree += it },
                    onNotebook = { notebooks++ },
                    onProgress = { progress++ },
                    onSettings = { settings++ },
                    onSlide = { slide++ },
                    onLattice = { lattice++ },
                )
            }
        }
    }

    private val page = hasTestTag(HomeTags.PAGE)

    private fun said(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    private val notToday = january.filter { it.state.setup.date != TODAY }

    /** The README's start page: the first week of the dailies played, today half done. */
    private val readme: HomeUiState by lazy {
        val d = { day: Int -> LocalDate.of(2026, 12, day) }
        state(
            date = d(23),
            games = listOf(
                game(GameKind.TARGET, d(18), Outcome.WON),
                game(GameKind.RIDDLE, d(18), Outcome.WON, misses = 2),
                game(GameKind.TARGET, d(19), Outcome.WON),
                game(GameKind.RIDDLE, d(19), Outcome.LOST),
                game(GameKind.TARGET, d(20), Outcome.WON, help = true),
                game(GameKind.RIDDLE, d(20), Outcome.WON, misses = 3),
                game(GameKind.TARGET, d(21), Outcome.WON),
                game(GameKind.RIDDLE, d(21), Outcome.WON, misses = 1, on = d(22)),
                game(GameKind.TARGET, d(22), Outcome.WON),
                game(GameKind.RIDDLE, d(22), Outcome.WON, misses = 2),
                game(GameKind.TARGET, d(23), Outcome.WON),
                game(GameKind.RIDDLE, d(23), Outcome.UNDER_WAY, misses = 2),
            ),
            slides = Scenes.slides(d(23)),
            ladder = Scenes.ladder(31),
        )
    }

    @Test
    fun `today's card says each game at the player's level, and how it stands, as one sentence a row`() {
        draw()
        compose.onNodeWithContentDescription("Today’s numbers · #33").assertExists()
        assertThat(said(HomeTags.today(GameKind.TARGET))).isEqualTo("Target, Intermediate. Found with help.")
        assertThat(said(HomeTags.today(GameKind.RIDDLE)))
            .isEqualTo("Riddle, Intermediate. Under way, 2 attempts of 5 used.")
        compose.onNodeWithText("Found with help", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Under way · 2 of 5", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(HomeTags.today(GameKind.TARGET)).assertHasClickAction().performClick()
        assertThat(dailies).containsExactly(Triple(GameKind.TARGET, Level.INTERMEDIATE, TODAY))
        compose.assertAccessible()
    }

    @Test
    fun `the settings door stands in the upper corner, above the name, and opens Settings`() {
        draw()
        val door = compose.onNodeWithContentDescription("Settings").assertHasClickAction()
        val doorBounds = door.fetchSemanticsNode().boundsInRoot
        val name = compose.onNodeWithContentDescription("That’s The Number").fetchSemanticsNode().boundsInRoot
        assertThat(doorBounds.bottom).isAtMost(name.top)
        assertThat(doorBounds.left).isGreaterThan(name.center.x)
        door.performClick()
        assertThat(settings).isEqualTo(1)
        compose.assertAccessible()
    }

    @Test
    fun `the one button takes up the first under way, and plays the first to play`() {
        draw()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Take up Riddle")).performClick()
        assertThat(dailies).containsExactly(Triple(GameKind.RIDDLE, Level.INTERMEDIATE, TODAY))
    }

    @Test
    fun `a Target under way says its steps`() {
        draw(state(games = notToday + game(GameKind.TARGET, TODAY, Outcome.UNDER_WAY, steps = 2)))
        compose.onNodeWithText("Under way · 2 steps", useUnmergedTree = true).assertExists()
        assertThat(said(HomeTags.today(GameKind.TARGET))).isEqualTo("Target, Intermediate. Under way, 2 steps made.")
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Take up Target"))
    }

    @Test
    fun `a day not begun shows its two to play, and how a streak begins`() {
        draw(state(games = emptyList(), settings = at(GameKind.RIDDLE, Level.ADVANCED)))
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Play Target"))
        compose.onAllNodesWithText("Waiting", useUnmergedTree = true).assertCountEquals(2)
        assertThat(said(HomeTags.today(GameKind.RIDDLE))).isEqualTo("Riddle, Advanced. Waiting.")
        assertThat(said(HomeTags.STREAKS)).isEqualTo(
            "Days in a row, each won on its day. Target: 0 days, Riddle: 0 days. " +
                "No streak running. Win a game on its own day, and one begins.",
        )
        compose.onNodeWithText("No game played this month yet.").performScrollTo()
        compose.walkPage(page, "home-none")
    }

    @Test
    fun `the two over, the card says tomorrow brings two more`() {
        draw(
            state(
                games = notToday + listOf(
                    game(GameKind.TARGET, TODAY, Outcome.WON),
                    game(GameKind.RIDDLE, TODAY, Outcome.LOST),
                ),
            ),
        )
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assertDoesNotExist()
        compose.onNodeWithText("Today’s two are played. Tomorrow brings two more.").assertExists()
        compose.onNode(
            hasText("Missed") and hasAnyAncestor(hasTestTag(HomeTags.today(GameKind.RIDDLE))),
            useUnmergedTree = true,
        ).assertExists()
        compose.onNode(
            hasText("Found") and hasAnyAncestor(hasTestTag(HomeTags.today(GameKind.TARGET))),
            useUnmergedTree = true,
        ).assertExists()
        compose.writeScreenshot("home-over")
    }

    @Test
    fun `the streaks are two numbers over their games, say what keeps them going, and open the progress page`() {
        draw()
        compose.onNodeWithText("Days in a row, each won on its day", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Win today’s to keep them going.", useUnmergedTree = true).assertExists()
        // The whole foot is one button, heard as one sentence, its action said.
        assertThat(said(HomeTags.STREAKS)).isEqualTo(
            "Days in a row, each won on its day. Target: 8 days, Riddle: 5 days. Win today’s to keep them going.",
        )
        val foot = compose.onNodeWithTag(HomeTags.STREAKS).assertHasClickAction()
        assertThat(foot.fetchSemanticsNode().config[SemanticsActions.OnClick].label).isEqualTo("See your progress")
        foot.performClick()
        assertThat(progress).isEqualTo(1)
    }

    @Test
    fun `the calendar says each day as one sentence, and opens a day touched`() {
        draw()
        compose.onNodeWithText("January 2027").performScrollTo()
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 7)))).isEqualTo(
            "Thursday 7 January: Target found later, from the archive, Riddle missed later, from the archive",
        )
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 9))))
            .isEqualTo("Saturday 9 January: Target not played, Riddle under way")
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 20)))).isEqualTo("Wednesday 20 January: not yet")
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2027, 1, 20))).assertHasNoClickAction()
        compose.onNodeWithText("23 found, 2 missed. 2 caught up later.").assertExists()
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2027, 1, 5))).performScrollTo().performClick()
        assertThat(days).containsExactly(LocalDate.of(2027, 1, 5))
        // The month turns back only: today's is the last.
        compose.onNodeWithTag(HomeTags.MONTH_NEXT).assertDoesNotExist()
        compose.onNodeWithContentDescription("Previous month").performClick()
        assertThat(months).containsExactly(YearMonth.of(2026, 12))
        compose.assertAccessible()
    }

    @Test
    fun `a day opened shows its two rows, each with what a touch does`() {
        val day = LocalDate.of(2027, 1, 7)
        draw(state(opened = day))
        compose.onNodeWithText("Thursday 7 January · #21").performScrollTo()
        compose.onNodeWithTag(HomeTags.day(day)).assertIsSelected()
        assertThat(said(HomeTags.opened(GameKind.TARGET)))
            .isEqualTo("Target, Intermediate. Found later, from the archive. See.")
        compose.onNodeWithText("Missed, later", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(HomeTags.opened(GameKind.RIDDLE)).performScrollTo().performClick()
        assertThat(dailies).containsExactly(Triple(GameKind.RIDDLE, Level.INTERMEDIATE, day))
        compose.walkPage(page, "home-day-opened")
    }

    @Test
    fun `a day opened not played is to play from the archive`() {
        val day = LocalDate.of(2027, 1, 9)
        draw(state(opened = day))
        assertThat(said(HomeTags.opened(GameKind.TARGET))).isEqualTo("Target, Intermediate. Not played. Play.")
        assertThat(said(HomeTags.opened(GameKind.RIDDLE)))
            .isEqualTo("Riddle, Intermediate. Under way, 2 attempts of 5 used. Take up.")
    }

    @Test
    fun `December, the first month, has its days before the first daily faint and untouchable`() {
        draw(state(month = YearMonth.of(2026, 12)))
        compose.onNodeWithText("December 2026").performScrollTo()
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2026, 12, 17))).assertHasNoClickAction()
        assertThat(said(HomeTags.day(LocalDate.of(2026, 12, 17))))
            .isEqualTo("Thursday 17 December: before the first numbers")
        compose.onNodeWithTag(HomeTags.day(LocalDate.of(2026, 12, 18))).assertHasClickAction()
        compose.onNodeWithTag(HomeTags.MONTH_PREVIOUS).assertDoesNotExist()
        compose.onNodeWithContentDescription("Next month").performClick()
        assertThat(months).containsExactly(YearMonth.of(2027, 1))
    }

    @Test
    fun `free play chooses a game and its level, and plays one`() {
        draw()
        compose.onNodeWithTag(HomeTags.freeGame(GameKind.TARGET)).performScrollTo().assertIsSelected()
        compose.onNodeWithText("Five numbers, the four operations, a target up to 200.").assertExists()
        compose.onNodeWithTag(HomeTags.level(Level.INTERMEDIATE)).assertIsSelected()
        compose.onNodeWithTag(HomeTags.freeGame(GameKind.RIDDLE)).performClick()
        compose.onNodeWithText("From 100 to 999, in 5 attempts, typed.").assertExists()
        compose.onNodeWithTag(HomeTags.level(Level.ADVANCED)).performScrollTo().performClick()
        assertThat(levels).containsExactly(GameKind.RIDDLE to Level.ADVANCED)
        compose.onNodeWithTag(HomeTags.FREE_PLAY).performScrollTo().assert(hasText("Play")).performClick()
        assertThat(newFree).containsExactly(GameKind.RIDDLE)
        compose.assertAccessible()
    }

    @Test
    fun `a free game under way is taken up, or a new one asked for`() {
        val riddle = Scenes.free(GameKind.RIDDLE, Level.BASE, moves = 2)
        draw(state(free = mapOf(GameKind.RIDDLE to riddle), settings = at(GameKind.RIDDLE, Level.ADVANCED)))
        compose.onNodeWithTag(HomeTags.freeGame(GameKind.RIDDLE)).performScrollTo().assertIsSelected()
        compose.onNodeWithText("One is under way, at Base: 2 of 5 attempts used.").performScrollTo()
        compose.onNodeWithTag(HomeTags.FREE_TAKE_UP).performScrollTo().assert(hasText("Take it up")).performClick()
        compose.onNodeWithTag(
            HomeTags.FREE_NEW,
        ).performScrollTo().assert(hasText("A new one, at Advanced")).performClick()
        assertThat(takenUp).containsExactly(GameKind.RIDDLE)
        assertThat(newFree).containsExactly(GameKind.RIDDLE)
        compose.onAllNodesWithTag(HomeTags.FREE_PLAY).assertCountEquals(0)
        compose.walkPage(page, "home-free-under-way")
    }

    @Test
    fun `a free Target under way says its steps`() {
        val target = Scenes.free(GameKind.TARGET, Level.ADVANCED, moves = 1)
        draw(state(free = mapOf(GameKind.TARGET to target)))
        compose.onNodeWithText("One is under way, at Advanced: 1 step made.").performScrollTo()
    }

    @Test
    fun `the Notebook's card shows the number met last, and opens the notebook`() {
        draw(state(notebook = Scenes.notebook(), opened = LocalDate.of(2027, 1, 7)))
        val card = checkNotNull(state(notebook = Scenes.notebook()).notebook)
        compose.onNodeWithTag(HomeTags.NOTEBOOK).performScrollTo()
        compose.onNodeWithText("${card.size} numbers met, each with its card.").assertExists()
        val standing = when (card.standing) {
            NumberStanding.FOUND -> "found"
            NumberStanding.FOUND_WITH_HELP -> "found with help"
            NumberStanding.MISSED -> "missed"
        }
        assertThat(said(HomeTags.NOTEBOOK_LATEST)).isEqualTo("${card.latest}, $standing")
        compose.onNodeWithTag(HomeTags.NOTEBOOK_OPEN).performScrollTo().performClick()
        assertThat(notebooks).isEqualTo(1)
        compose.walkPage(page, "home-notebook")
    }

    @Test
    fun `with no number met there is no Notebook's card`() {
        draw(state(notebook = Notebook.of(emptyList())))
        compose.onNodeWithTag(HomeTags.NOTEBOOK).assertDoesNotExist()
    }

    @Test
    fun `the other games stand right under today's card, a row each, heard as one sentence`() {
        draw(state(notebook = Scenes.notebook(), slides = Scenes.slides(), ladder = Scenes.ladder(31)))
        compose.onNodeWithContentDescription("Other games").assertExists()
        assertThat(said(HomeTags.SLIDE)).isEqualTo("Slide, Tiles to push. Today, 3 games of 7 played.")
        assertThat(said(HomeTags.LATTICE)).isEqualTo("Lattice, Divisors in a grid. 31 grids solved of 780.")
        compose.onNodeWithText("Today 3 of 7", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("31 of 780", useUnmergedTree = true).assertExists()
        fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        assertThat(bounds(HomeTags.OTHERS).top).isAtLeast(bounds(HomeTags.TODAY).bottom)
        assertThat(bounds(HomeTags.CALENDAR).top).isAtLeast(bounds(HomeTags.OTHERS).bottom)
        assertThat(bounds(HomeTags.LATTICE).top).isAtLeast(bounds(HomeTags.SLIDE).bottom)
        // The daily keeps the page's one button in the app's colour.
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assertExists()
        compose.onNodeWithTag(HomeTags.SLIDE).performScrollTo().assertHasClickAction().performClick()
        assertThat(slide to lattice).isEqualTo(1 to 0)
        compose.onNodeWithTag(HomeTags.LATTICE).performScrollTo().assertHasClickAction().performClick()
        assertThat(slide to lattice).isEqualTo(1 to 1)
        compose.writeScreenshot("home-others")
        compose.assertAccessible()
    }

    @Test
    fun `the other games not begun yet - Slide's day whole to play, the Lattice's grids counted`() {
        draw(state(ladder = Scenes.ladder(0)))
        assertThat(said(HomeTags.SLIDE)).isEqualTo("Slide, Tiles to push. Today, 0 games of 7 played.")
        assertThat(said(HomeTags.LATTICE)).isEqualTo("Lattice, Divisors in a grid. 780 grids.")
        compose.onNodeWithText("Today 0 of 7", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("780 grids", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `before the first daily Slide's row is a door alone`() {
        draw(state(date = LocalDate.of(2026, 12, 10), games = emptyList()))
        assertThat(said(HomeTags.SLIDE)).isEqualTo("Slide, Tiles to push.")
        compose.onNodeWithTag(HomeTags.SLIDE).performScrollTo().performClick()
        assertThat(slide).isEqualTo(1)
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `on a small phone each standing keeps its row, in Italian, on a dark page`() = smallPhone(
        dark = true,
        underWay = true,
        slide = "Scorri, Tessere da spingere. Oggi, 3 partite giocate su 7.",
        lattice = "Reticolo, Divisori in griglia. In corso.",
        standings = listOf("Oggi 3 su 7", "In corso"),
    )

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `on a small phone each standing keeps its row, in Spanish`() = smallPhone(
        slide = "Desliza, Fichas que empujar. Hoy, 3 partidas jugadas de 7.",
        lattice = "Retículo, Divisores en cuadrícula. 31 cuadrículas completadas de 780.",
        standings = listOf("Hoy 3 de 7", "31 de 780"),
    )

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
    fun `on a small phone each standing keeps its row, in English`() = smallPhone(
        slide = "Slide, Tiles to push. Today, 3 games of 7 played.",
        lattice = "Lattice, Divisors in a grid. 31 grids solved of 780.",
        standings = listOf("Today 3 of 7", "31 of 780"),
    )

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `on a small phone the longest standing goes whole under its name, in Spanish`() {
        draw(state(ladder = Scenes.ladder(0)))
        compose.onNodeWithTag(HomeTags.LATTICE).performScrollTo()
        compose.onNodeWithText("780 cuadrículas", useUnmergedTree = true).assertExists()
        compose.writeScreenshot("home-others-360-780-cuadriculas")
        compose.assertAccessible()
    }

    /** Each row heard so, and at 360 dp its standing beside its name, not under it. */
    private fun smallPhone(
        slide: String,
        lattice: String,
        standings: List<String>,
        dark: Boolean = false,
        underWay: Boolean = false,
    ) {
        draw(state(slides = Scenes.slides(), ladder = Scenes.ladder(31, underWay)), dark)
        assertThat(said(HomeTags.SLIDE)).isEqualTo(slide)
        assertThat(said(HomeTags.LATTICE)).isEqualTo(lattice)
        // Both rows on the screen, so that none of what is measured is cut by its edge.
        compose.onNodeWithTag(HomeTags.LATTICE).performScrollTo()
        listOf(HomeTags.SLIDE, HomeTags.LATTICE).zip(standings).forEach { (tag, standing) ->
            val row = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            val text = compose.onNode(
                hasText(standing) and hasAnyAncestor(hasTestTag(tag)),
                useUnmergedTree = true,
            ).fetchSemanticsNode().boundsInRoot
            assertThat(text.center.y).isWithin(2f).of(row.center.y)
        }
        compose.writeScreenshot("home-others-360-${standings.last().lowercase().replace(' ', '-')}")
        compose.assertAccessible()
    }

    @Test
    fun `the start page, as the README shows it`() {
        draw(readme)
        assertThat(said(HomeTags.STREAKS)).contains("Target: 6 days, Riddle: 1 day.")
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
        draw(state(opened = LocalDate.of(2027, 1, 7), slides = Scenes.slides()))
        compose.onNodeWithContentDescription("I numeri di oggi · #33").assertExists()
        compose.onNodeWithContentDescription("Altri giochi").assertExists()
        compose.onNodeWithText("780 griglie", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Torna a Indovinello"))
        assertThat(said(HomeTags.today(GameKind.TARGET))).isEqualTo("Bersaglio, Intermedio. Trovato con aiuto.")
        assertThat(said(HomeTags.today(GameKind.RIDDLE)))
            .isEqualTo("Indovinello, Intermedio. In corso, 2 tentativi su 5.")
        compose.onNodeWithText("Gennaio 2027").performScrollTo()
        compose.onNodeWithText("23 trovati, 2 mancati. 2 recuperati dopo.").assertExists()
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 7)))).isEqualTo(
            "Giovedì 7 gennaio: Bersaglio trovato dopo, dall’archivio, Indovinello mancato dopo, dall’archivio",
        )
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 20)))).isEqualTo("Mercoledì 20 gennaio: non ancora")
        compose.onNodeWithText("Mancato, dopo", useUnmergedTree = true).assertExists()
        compose.walkPage(page, "home-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        val target = Scenes.free(GameKind.TARGET, Level.ADVANCED, moves = 1)
        draw(state(free = mapOf(GameKind.TARGET to target), ladder = Scenes.ladder(1)))
        assertThat(said(HomeTags.LATTICE)).endsWith(" 1 cuadrícula completada de 780.")
        compose.onNodeWithContentDescription("Los números de hoy · #33").assertExists()
        compose.onNodeWithContentDescription("Otros juegos").assertExists()
        compose.onNodeWithTag(HomeTags.TODAY_BUTTON).assert(hasText("Vuelve a Adivinanza"))
        assertThat(said(HomeTags.today(GameKind.TARGET))).isEqualTo("Diana, Intermedio. Encontrado con ayuda.")
        compose.onNodeWithText("Enero de 2027").performScrollTo()
        assertThat(said(HomeTags.day(LocalDate.of(2027, 1, 7)))).isEqualTo(
            "Jueves, 7 de enero: Diana, encontrado después, desde el archivo; " +
                "Adivinanza, fallado después, desde el archivo",
        )
        compose.onNodeWithText("Hay una partida en curso, nivel Avanzado: 1 paso hecho.").performScrollTo()
        compose.walkPage(page, "home-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the words wrap and the marks keep their size`() {
        draw(state(opened = LocalDate.of(2027, 1, 9), slides = Scenes.slides(), ladder = Scenes.ladder(1, true)))
        compose.walkPage(page, "home-large-text", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone the two marks fit a day`() {
        draw(state(opened = LocalDate.of(2027, 1, 7), slides = Scenes.slides(), ladder = Scenes.ladder(31)))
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
