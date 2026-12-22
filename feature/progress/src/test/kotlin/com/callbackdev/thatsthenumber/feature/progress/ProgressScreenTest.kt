package com.callbackdev.thatsthenumber.feature.progress

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The progress page drawn from its states (PLANNING.md §7.17): the streaks, Target's and the
 * Riddle's statistics, Slide's and the Lattice's, a level with nothing played, nothing played at all, the milestones reached and
 * not; what each touch asks for; in the three languages, both themes and the sizes every page is
 * held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class ProgressScreenTest {
    @get:Rule val compose = createComposeRule()

    private val games = mutableListOf<ProgressGame>()
    private val modes = mutableListOf<SlideMode>()
    private val levels = mutableListOf<Level>()
    private var backs = 0
    private var data = 0

    private fun draw(state: ProgressUiState = Scenes.page(), dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                ProgressScreen(
                    state = state,
                    onBack = { backs++ },
                    onGame = { games += it },
                    onMode = { modes += it },
                    onLevel = { levels += it },
                    onData = { data++ },
                )
            }
        }
    }

    private val page = hasTestTag(ProgressTags.PAGE)

    private fun said(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    @Test
    fun `the streaks say each game's running and longest, as one sentence a game`() {
        draw()
        compose.onNodeWithText("Your progress").assertExists()
        compose.onNodeWithContentDescription("Days in a row").assertExists()
        assertThat(
            said(ProgressTags.streak(GameKind.TARGET)),
        ).isEqualTo("Target: 9, current streak. 13, longest streak.")
        assertThat(
            said(ProgressTags.streak(GameKind.RIDDLE)),
        ).isEqualTo("Riddle: 5, current streak. 6, longest streak.")
        compose.onNodeWithText("longest 13", useUnmergedTree = true).assertExists()
        compose.assertAccessible()
        compose.walkPage(page, "progress")
        // Touched last, so the pictures show the button at rest.
        compose.onNodeWithTag(ProgressTags.BACK).performClick()
        assertThat(backs).isEqualTo(1)
    }

    @Test
    fun `Target's statistics at the player's level, its latest row lit and its games counted apart`() {
        draw()
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.TARGET)).assertIsSelected()
        compose.onNodeWithTag(ProgressTags.level(Level.INTERMEDIATE)).assertIsSelected()
        compose.onNodeWithText("Target, Intermediate: 28 numbers found out of 30.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("93%, of the numbers found")
        compose.onNodeWithText("Of them, 27 of the day and 3 free.").assertExists()
        compose.onNodeWithContentDescription("Built in").performScrollTo()
        assertThat(said(ProgressTags.row(3))).isEqualTo("In 3 steps: 24 games. Your latest game.")
        assertThat(said(ProgressTags.row(4))).isEqualTo("In 4 steps: 4 games.")
        assertThat(said(ProgressTags.row(null))).isEqualTo("Not found: 2 games.")
        compose.onNodeWithTag(ProgressTags.APART).performScrollTo()
        compose.onNodeWithText("With help: 2 · On a shortest way: 24").assertExists()
        compose.writeScreenshot("progress-target")
    }

    @Test
    fun `a game or a level touched asks for its statistics`() {
        draw()
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.RIDDLE)).performClick()
        compose.onNodeWithTag(ProgressTags.level(Level.ADVANCED)).performClick()
        assertThat(games).containsExactly(ProgressGame.RIDDLE)
        assertThat(levels).containsExactly(Level.ADVANCED)
    }

    @Test
    fun `the last card opens your data`() {
        draw()
        compose.onNodeWithText("Your games and your milestones, copied to a file to keep, or brought back from one.")
            .performScrollTo()
        compose.onNodeWithTag(ProgressTags.OPEN_DATA).performScrollTo().performClick()
        assertThat(data).isEqualTo(1)
    }

    @Test
    fun `the Riddle's rows are its attempts, and a single kind of game is not counted apart`() {
        draw(Scenes.page(game = ProgressGame.RIDDLE))
        compose.onNodeWithText("Riddle, Intermediate: 11 numbers found out of 12.").assertExists()
        compose.onNodeWithTag(ProgressTags.MODES).assertDoesNotExist()
        compose.onNodeWithContentDescription("Found in").performScrollTo()
        assertThat(said(ProgressTags.row(1))).isEqualTo("In one attempt: one game.")
        assertThat(said(ProgressTags.row(4))).isEqualTo("In 4 attempts: 2 games. Your latest game.")
        assertThat(said(ProgressTags.row(5))).isEqualTo("In 5 attempts: 0 games.")
        compose.onNodeWithTag(ProgressTags.APART).assertDoesNotExist()
        compose.walkPage(page, "progress-riddle")
    }

    @Test
    fun `a level with nothing played keeps its rows, empty, and says so`() {
        draw(Scenes.page(game = ProgressGame.RIDDLE, level = Level.ADVANCED))
        compose.onNodeWithText("Nothing played at this level yet.").assertExists()
        compose.onNodeWithTag(ProgressTags.SHARE).assertDoesNotExist()
        assertThat(said(ProgressTags.row(null))).isEqualTo("Not found: 0 games.")
        compose.writeScreenshot("progress-level-empty")
    }

    @Test
    fun `with nothing played the statistics say how they gather, and no milestone is reached`() {
        draw(ProgressUiState.of(emptyList(), emptyList(), emptyList(), emptyMap(), UserSettings(), Scenes.TODAY))
        compose.onNodeWithText("Nothing played yet. Your statistics gather here, one game after another.")
            .assertExists()
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.TARGET)).assertDoesNotExist()
        compose.onNodeWithText("None reached yet. Each one stays, once it is.").performScrollTo()
        compose.walkPage(page, "progress-nothing")
    }

    @Test
    fun `the milestones say the day each was reached, or how near it is`() {
        draw()
        compose.onNodeWithText("2 of 14 reached. They stay for good.").performScrollTo()
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.SEVEN_IN_A_ROW.name)).performScrollTo()
        compose.onNodeWithText("Reached on 24 December 2026", useUnmergedTree = true).assertExists()
        // No tile made yet: no figure to say.
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.TILE_256.name)).assert(hasText("Not yet"))
        compose.onNodeWithText("2 of 6", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("13 of 90", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.SHORTEST_WAY.name)).performScrollTo()
            .assert(hasText("Not yet"))
        // A milestone is one phrase for TalkBack: its name, its line and its day together.
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.SEVEN_IN_A_ROW.name))
            .assert(hasText("Seven in a row") and hasText("Reached on 24 December 2026"))
        compose.writeScreenshot("progress-milestones")
    }

    @Test
    fun `Slide's modes stand in a block, the levels under it only where they are played at one`() {
        draw(Scenes.slidePage())
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.SLIDE)).assertIsSelected()
        compose.onNodeWithTag(ProgressTags.mode(SlideMode.CLASSIC)).assertIsSelected()
        compose.onNodeWithTag(ProgressTags.level(Level.INTERMEDIATE)).assertDoesNotExist()
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.TARGET)).performClick()
        SlideMode.entries.forEach { compose.onNodeWithTag(ProgressTags.mode(it)).performClick() }
        assertThat(games).containsExactly(ProgressGame.TARGET)
        assertThat(modes).containsExactlyElementsIn(SlideMode.entries).inOrder()
    }

    @Test
    fun `the classic says its best score, its highest tile and its games by the tile reached`() {
        draw(Scenes.slidePage())
        compose.onNodeWithText("Classic: 8 games.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("7,156, points, the best score")
        // In the statistics: the tiles still to reach say it too, among the milestones.
        compose.onNode(hasText("Highest tile 512") and hasAnyAncestor(hasTestTag(ProgressTags.STATISTICS)))
            .assertExists()
        compose.onNodeWithContentDescription("Reached").assertExists()
        assertThat(said(slideRow(SlideRow.Reached(128)))).isEqualTo("128 or less: 2 games.")
        assertThat(said(slideRow(SlideRow.Reached(256)))).isEqualTo("256: 4 games. Your latest game.")
        assertThat(said(slideRow(SlideRow.Reached(2048)))).isEqualTo("2048 or more: 0 games.")
        compose.walkPage(page, "progress-slide-classic")
    }

    @Test
    fun `Make the 256 says its days, made and missed`() {
        draw(Scenes.slidePage(SlideMode.DAY))
        compose.onNodeWithText("Make the 256: made on 8 days out of 12.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("67%, of the days played")
        assertThat(said(slideRow(SlideRow.Day(made = true)))).isEqualTo("Made: 8 games.")
        assertThat(said(slideRow(SlideRow.Day(made = false)))).isEqualTo("Missed: 4 games. Your latest game.")
        compose.onNodeWithText("Fewest moves: 158").performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-day")
    }

    @Test
    fun `Problems and Quotients say theirs at a level, their rows in words`() {
        draw(Scenes.slidePage(SlideMode.PROBLEM))
        compose.onNodeWithTag(ProgressTags.level(Level.INTERMEDIATE)).assertIsSelected()
        compose.onNodeWithText("Problems, Intermediate: 10 solved out of 12.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("58%, in the fewest moves")
        assertThat(said(slideRow(SlideRow.Puzzle(PuzzleRow.IN_FEWEST)))).isEqualTo("In the fewest: 7 games.")
        assertThat(said(slideRow(SlideRow.Puzzle(PuzzleRow.ONE_MORE))))
            .isEqualTo("One more: 3 games. Your latest game.")
        assertThat(said(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN)))).isEqualTo("Way seen: one game.")
        compose.onNodeWithTag(slideRow(SlideRow.Puzzle(PuzzleRow.TWO_OR_MORE))).assertDoesNotExist()
        compose.onNodeWithTag(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN))).performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-problems")
    }

    @Test
    fun `Quotients in the dark`() {
        draw(Scenes.slidePage(SlideMode.QUOTIENTS), dark = true)
        compose.onNodeWithText("Quotients, Intermediate: 9 boards emptied out of 10.").assertExists()
        assertThat(said(slideRow(SlideRow.Puzzle(PuzzleRow.TWO_OR_MORE)))).isEqualTo("Two or more: one game.")
        compose.onNodeWithTag(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN))).performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-quotients-dark")
    }

    @Test
    fun `a mode with nothing played says so, and keeps its rows`() {
        val shown = mutableStateOf(Scenes.slidePage(slides = emptyList()))
        compose.setContent {
            ThatsTheNumberTheme { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        compose.onNodeWithText("No game yet.").assertExists()
        compose.onNodeWithTag(ProgressTags.SHARE).assertDoesNotExist()
        assertThat(said(slideRow(SlideRow.Reached(128)))).isEqualTo("128 or less: 0 games.")
        compose.writeScreenshot("progress-slide-empty")
        shown.value = Scenes.slidePage(SlideMode.DAY, slides = emptyList())
        compose.waitForIdle()
        compose.onNodeWithText("No game yet.").assertExists()
        compose.onNodeWithText("Fewest moves", substring = true).assertDoesNotExist()
        shown.value = Scenes.slidePage(SlideMode.QUOTIENTS, slides = emptyList())
        compose.waitForIdle()
        compose.onNodeWithText("Nothing played at this level yet.").assertExists()
    }

    @Test
    fun `one game is said in the singular`() {
        val first = Scenes.slides.filter { it.mode == SlideMode.QUOTIENTS && it.won }.take(1)
        draw(Scenes.slidePage(SlideMode.QUOTIENTS, slides = first))
        compose.onNodeWithText("Quotients, Intermediate: 1 board emptied out of 1.").assertExists()
    }

    @Test
    fun `Slide's milestones say how near a tile is`() {
        draw(Scenes.slidePage())
        compose.onNodeWithText("4 of 14 reached. They stay for good.").performScrollTo()
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.TILE_1024.name)).performScrollTo()
            .assert(hasText("Highest tile 512"))
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.CLEAN_SWEEP.name)).performScrollTo()
            .assert(hasText("Not yet"))
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-milestones")
    }

    @Test
    fun `the page in the dark`() {
        draw(dark = true)
        compose.walkPage(page, "progress-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw()
        compose.onNodeWithText("I tuoi progressi").assertExists()
        assertThat(said(ProgressTags.streak(GameKind.TARGET)))
            .isEqualTo("Bersaglio: 9, la serie in corso. 13, la più lunga.")
        compose.onNodeWithText("Bersaglio, Intermedio: 28 numeri trovati su 30.").assertExists()
        compose.onNodeWithText("Di cui 27 del giorno e 3 dal gioco libero.").assertExists()
        assertThat(said(ProgressTags.row(3))).isEqualTo("In 3 passi: 24 partite. La tua ultima partita.")
        compose.onNodeWithText("2 su 14 raggiunti. Restano per sempre.").performScrollTo()
        compose.onNodeWithText("Raggiunto il 24 dicembre 2026", useUnmergedTree = true).performScrollTo()
        compose.walkPage(page, "progress-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(Scenes.page(game = ProgressGame.RIDDLE))
        compose.onNodeWithText("Tu progreso").assertExists()
        compose.onNodeWithText("Adivinanza, Intermedio: 11 números encontrados de 12.").assertExists()
        assertThat(said(ProgressTags.row(1))).isEqualTo("En un intento: una partida.")
        compose.onNodeWithText("2 de 14 alcanzados. Se quedan para siempre.").performScrollTo()
        compose.onNodeWithText("Alcanzado el 20 de diciembre de 2026", useUnmergedTree = true).performScrollTo()
        compose.walkPage(page, "progress-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the words wrap and the rows keep their tiles`() {
        draw()
        compose.walkPage(page, "progress-large-text", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone the segments and the bars fit`() {
        draw(Scenes.page(game = ProgressGame.RIDDLE))
        compose.walkPage(page, "progress-320", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw()
        compose.walkPage(page, "progress-foldable")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `Slide in Italian`() {
        val shown = mutableStateOf(Scenes.slidePage())
        compose.setContent {
            ThatsTheNumberTheme { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        compose.onNodeWithText("Classica: 8 partite.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("7.156, punti, il record")
        assertThat(said(slideRow(SlideRow.Reached(128)))).isEqualTo("128 o meno: 2 partite.")
        compose.onNodeWithTag(slideRow(SlideRow.Reached(2048))).performScrollTo()
        compose.writeScreenshot("progress-slide-classic-it")
        shown.value = Scenes.slidePage(SlideMode.DAY)
        compose.waitForIdle()
        compose.onNodeWithText("Fai il 256: fatto in 8 giorni su 12.").assertExists()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-day-it")
        shown.value = Scenes.slidePage(SlideMode.PROBLEM)
        compose.waitForIdle()
        compose.onNodeWithText("Problemi, Intermedio: risolti 10 su 12.").assertExists()
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.TILE_2048.name))
            .assert(hasText("Tessera più alta 512"))
        assertThat(said(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN)))).isEqualTo("Soluzione vista: una partita.")
        shown.value = Scenes.slidePage(SlideMode.QUOTIENTS)
        compose.waitForIdle()
        compose.onNodeWithText("Quozienti, Intermedio: 9 tavole svuotate su 10.").assertExists()
        compose.onNodeWithTag(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN))).performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-quotients-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `Slide in Spanish`() {
        val shown = mutableStateOf(Scenes.slidePage(SlideMode.QUOTIENTS))
        compose.setContent {
            ThatsTheNumberTheme { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        compose.onNodeWithText("Cocientes, Intermedio: 9 tableros vaciados de 10.").assertExists()
        assertThat(said(ProgressTags.SHARE)).endsWith("en el mínimo de movimientos")
        compose.onNodeWithTag(slideRow(SlideRow.Puzzle(PuzzleRow.WAY_SEEN))).performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-quotients-es")
        shown.value = Scenes.slidePage(SlideMode.DAY)
        compose.waitForIdle()
        compose.onNodeWithText("Haz el 256: hecho en 8 días de 12.").assertExists()
        compose.onNodeWithText("Menos movimientos: 158").assertExists()
        shown.value = Scenes.slidePage()
        compose.waitForIdle()
        compose.onNodeWithText("Clásica: 8 partidas.").assertExists()
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `Slide at twice the text size, its rows' words over their bars`() {
        draw(Scenes.slidePage(SlideMode.QUOTIENTS))
        compose.walkPage(page, "progress-slide-large-text", maxScreens = 40)
    }

    @Test
    @Config(qualifiers = "it-rIT-w320dp-h568dp-xhdpi", fontScale = 2f)
    fun `the best score stands whole on a small phone at twice the text size`() {
        val high = Scenes.slides.map { if (it.mode == SlideMode.CLASSIC) it.copy(score = 1_132_816) else it }
        draw(Scenes.slidePage(slides = high))
        compose.onNodeWithTag(ProgressTags.SHARE).performScrollTo()
        compose.assertAccessible()
        compose.writeScreenshot("progress-slide-high-score")
    }

    @Test
    @Config(qualifiers = "it-rIT-w320dp-h568dp-xhdpi")
    fun `Slide on a narrow phone`() {
        draw(Scenes.slidePage(SlideMode.QUOTIENTS))
        compose.walkPage(page, "progress-slide-320", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `Slide on an open foldable`() {
        draw(Scenes.slidePage(SlideMode.PROBLEM))
        compose.walkPage(page, "progress-slide-foldable")
    }

    @Test
    fun `under reduced motion a mode chosen fades, and is there`() {
        val shown = mutableStateOf(Scenes.slidePage())
        compose.setContent {
            ThatsTheNumberTheme(reducedMotion = true) { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        shown.value = Scenes.slidePage(SlideMode.PROBLEM)
        compose.waitForIdle()
        compose.onNodeWithText("Classic: 8 games.").assertDoesNotExist()
        compose.onNodeWithText("Problems, Intermediate: 10 solved out of 12.").assertExists()
        shown.value = Scenes.page()
        compose.waitForIdle()
        compose.onNodeWithText("Target, Intermediate: 28 numbers found out of 30.").assertExists()
        compose.onNodeWithTag(ProgressTags.mode(SlideMode.PROBLEM)).assertDoesNotExist()
    }

    @Test
    fun `the four games stand in a block, and the Lattice has no level to choose`() {
        draw(Scenes.latticePage())
        compose.onNodeWithTag(ProgressTags.game(ProgressGame.LATTICE)).assertIsSelected()
        Level.entries.forEach { compose.onNodeWithTag(ProgressTags.level(it)).assertDoesNotExist() }
        SlideMode.entries.forEach { compose.onNodeWithTag(ProgressTags.mode(it)).assertDoesNotExist() }
        ProgressGame.entries.forEach { compose.onNodeWithTag(ProgressTags.game(it)).performClick() }
        assertThat(games).containsExactlyElementsIn(ProgressGame.entries).inOrder()
    }

    @Test
    fun `the Lattice says its grids solved, a row a number, and the ones without help apart`() {
        draw(Scenes.latticePage())
        compose.onNodeWithText("31 grids solved, of the ladder’s 780.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("31, grids solved")
        assertThat(said(ProgressTags.lattice(8))).isEqualTo("Number 8: 9 grids solved of 20.")
        assertThat(said(ProgressTags.lattice(12)))
            .isEqualTo("Number 12: 12 grids solved of 150. Your latest game.")
        assertThat(said(ProgressTags.lattice(24))).isEqualTo("Number 24: one grid solved of 150.")
        assertThat(said(ProgressTags.lattice(30))).isEqualTo("Number 30: 0 grids solved of 150.")
        compose.onNodeWithText("Without help: 24").performScrollTo()
        compose.walkPage(page, "progress-lattice")
    }

    @Test
    fun `the Lattice's milestones say how near each is`() {
        draw(Scenes.latticePage())
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.EVERY_SHAPE.name)).performScrollTo()
            .assert(hasText("Every shape") and hasText("6 of 7"))
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.GREAT_LATTICE.name)).performScrollTo()
            .assert(hasText("Not yet"))
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.HUNDRED_GRIDS.name)).performScrollTo()
            .assert(hasText("31 of 100"))
        compose.assertAccessible()
        compose.writeScreenshot("progress-lattice-milestones")
    }

    @Test
    fun `one grid is said in the singular, and none keeps the rows`() {
        val shown = mutableStateOf(Scenes.latticePage(lattices = Scenes.lattices.take(1)))
        compose.setContent {
            ThatsTheNumberTheme { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        compose.onNodeWithText("One grid solved, of the ladder’s 780.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("1, grid solved")
        compose.onNodeWithText("Without help: 0").assertExists()
        shown.value = Scenes.latticePage(lattices = emptyList())
        compose.waitForIdle()
        compose.onNodeWithText("No grid solved yet.").assertExists()
        compose.onNodeWithTag(ProgressTags.SHARE).assertDoesNotExist()
        compose.onNodeWithTag(ProgressTags.APART).assertDoesNotExist()
        assertThat(said(ProgressTags.lattice(8))).isEqualTo("Number 8: 0 grids solved of 20.")
        compose.assertAccessible()
        compose.writeScreenshot("progress-lattice-empty")
    }

    /** The ink blue's bar ends where its share of the room does, and every bar has the same room. */
    @Test
    fun `a number's bar is the share of its own grids`() {
        // Eight whole, then as many grids of 12: the longest count no longer makes the longest bar.
        val whole = Scenes.lattices.first().let { one ->
            List(20) { one.copy(id = it + 1L, number = 8, place = it % 10, finishedAt = it.toLong()) } +
                List(75) { one.copy(id = it + 21L, number = 12, place = it % 50, finishedAt = 100L + it) }
        }
        draw(Scenes.latticePage(lattices = whole))
        val eight = filled(ProgressTags.lattice(8))
        val twelve = filled(ProgressTags.lattice(12))
        assertThat(eight.first).isEqualTo(twelve.first)
        val room = (eight.last - eight.first).toFloat()
        assertThat((twelve.last - twelve.first) / room).isWithin(0.02f).of(0.5f)
    }

    /** Where a row's bar begins and ends, read off the drawing along its middle, after its label tile. */
    private fun filled(row: String): IntRange {
        val image = compose.onNodeWithTag(row).performScrollTo().captureToImage()
        val pixels = image.toPixelMap()
        val y = image.height / 2
        val density = compose.density.density
        val start = (48 * density).toInt() + 2
        val bar = pixels[start + 4, y]
        var end = start
        while (pixels[end + 1, y] == bar) end++
        return start..end
    }

    @Test
    fun `the Lattice in the dark`() {
        draw(Scenes.latticePage(), dark = true)
        compose.walkPage(page, "progress-lattice-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h752dp-xxhdpi")
    fun `the Lattice in Italian`() {
        draw(Scenes.latticePage())
        compose.onNodeWithText("31 griglie completate, delle 780 della scala.").assertExists()
        assertThat(said(ProgressTags.SHARE)).isEqualTo("31, griglie completate")
        assertThat(said(ProgressTags.lattice(12)))
            .isEqualTo("Numero 12: 12 griglie completate su 150. La tua ultima partita.")
        assertThat(said(ProgressTags.lattice(36))).isEqualTo("Numero 36: una griglia completata su 150.")
        compose.onNodeWithText("Senza aiuto: 24").performScrollTo()
        compose.onNodeWithTag(ProgressTags.milestone(Milestone.HUNDRED_GRIDS.name)).assert(hasText("31 su 100"))
        compose.walkPage(page, "progress-lattice-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `the Lattice in Spanish`() {
        draw(Scenes.latticePage())
        compose.onNodeWithText("31 cuadrículas completadas, de las 780 de la escalera.").assertExists()
        assertThat(said(ProgressTags.lattice(8))).isEqualTo("Número 8: 9 cuadrículas completadas de 20.")
        compose.onNodeWithText("Sin ayuda: 24").performScrollTo()
        compose.walkPage(page, "progress-lattice-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w320dp-h568dp-xhdpi", fontScale = 2f)
    fun `the Lattice at twice the text size on a small phone, its counts under their bars`() {
        draw(Scenes.latticePage())
        compose.walkPage(page, "progress-lattice-large-text", maxScreens = 50)
        // "Adivinanza" is whole over its streak, on one line as "Diana" is.
        val streaks = GameKind.entries.map { compose.onNodeWithTag(ProgressTags.streak(it)).fetchSemanticsNode().size }
        assertThat(streaks.map { it.height }.distinct()).hasSize(1)
    }

    @Test
    @Config(qualifiers = "it-rIT-w320dp-h568dp-xhdpi")
    fun `the Lattice on a narrow phone`() {
        draw(Scenes.latticePage())
        compose.walkPage(page, "progress-lattice-320", maxScreens = 25)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `the Lattice on an open foldable`() {
        draw(Scenes.latticePage())
        compose.walkPage(page, "progress-lattice-foldable")
    }

    @Test
    fun `under reduced motion the Lattice fades in and out`() {
        val shown = mutableStateOf(Scenes.slidePage())
        compose.setContent {
            ThatsTheNumberTheme(reducedMotion = true) { ProgressScreen(shown.value, {}, {}, {}, {}, {}) }
        }
        shown.value = Scenes.latticePage()
        compose.waitForIdle()
        compose.onNodeWithText("Classic: 8 games.").assertDoesNotExist()
        compose.onNodeWithText("31 grids solved, of the ladder’s 780.").assertExists()
        shown.value = Scenes.page()
        compose.waitForIdle()
        compose.onNodeWithText("31 grids solved, of the ladder’s 780.").assertDoesNotExist()
        compose.onNodeWithText("Target, Intermediate: 28 numbers found out of 30.").assertExists()
    }

    private fun slideRow(row: SlideRow) = ProgressTags.row(row)
}
