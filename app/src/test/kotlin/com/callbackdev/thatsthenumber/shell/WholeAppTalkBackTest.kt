package com.callbackdev.thatsthenumber.shell

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.MainActivity
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.testing.TalkBack
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.home.HomeTags
import com.callbackdev.thatsthenumber.feature.lattice.LatticePageTags
import com.callbackdev.thatsthenumber.feature.lattice.LatticeTags
import com.callbackdev.thatsthenumber.feature.notebook.NotebookTags
import com.callbackdev.thatsthenumber.feature.onboarding.OnboardingTags
import com.callbackdev.thatsthenumber.feature.progress.ProgressTags
import com.callbackdev.thatsthenumber.feature.settings.SettingsTags
import com.callbackdev.thatsthenumber.feature.settings.data.DataTags
import com.callbackdev.thatsthenumber.feature.slide.SlidePageTags
import com.callbackdev.thatsthenumber.feature.slide.SlideTags
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/**
 * The app itself, from a phone where it is new to the end of every game, by what TalkBack reads and
 * hears (PLANNING.md §11, Phase 6, step 6): the real activity on the real graph, its database and its
 * settings the phone's. The first run, the guided game, today's Target and Riddle, a Problem, a
 * Quotients board, Make the 256, a classic left for a new one played until it is blocked, the Lattice's first grid; then the Notebook,
 * the progress page, Settings with its licences, and Your data. Each game's own walk
 * (`TargetTalkBackTest` and the others) hears every move of it; this one goes through the doors
 * between them, which no other test opens.
 *
 * It plays today, whatever day it runs on: the day's number is read on the page, and the engine says
 * how its games are won. Everything read is written to `build/talkback`, a file a language, to be read
 * through after a change of words.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class WholeAppTalkBackTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val talk by lazy { TalkBack(compose) }
    private val written = StringBuilder()

    @Test
    fun `from the first run to each game's end`() = walk(
        "en",
        found = "That’s the number.",
        lattice = "The lattice is whole.",
    )

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `the same in Italian`() = walk("it", found = "Ecco il numero.", lattice = "Il reticolo è completo.")

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `the same in Spanish`() = walk("es", found = "Ese es el número.", lattice = "El retículo está completo.")

    private fun walk(language: String, found: String, lattice: String) = try {
        firstRun()
        assertThat(guidedGame()).contains(found)
        val date = today()
        assertThat(target(date)).contains(found)
        assertThat(riddle(date)).contains(found)
        slide(date)
        assertThat(lattice()).contains(lattice)
        otherPages()
        assertWithMessage("said by a node that came with its words").that(talk.appeared).isEmpty()
    } finally {
        File("build/talkback").apply { mkdirs() }.resolve("$language.txt").writeText(written.toString())
    }

    private fun firstRun() {
        arrive(OnboardingTags.MARK, "The first run, the welcome")
        touch(OnboardingTags.PRIMARY)
        arrive(OnboardingTags.level(Level.BASE), "The first run, the level")
        touch(OnboardingTags.level(Level.BASE))
        touch(OnboardingTags.PRIMARY)
        arrive(OnboardingTags.GUIDED, "The first run, the first game")
        touch(OnboardingTags.PRIMARY)
    }

    private fun guidedGame(): List<String> {
        arrive(GameTags.TABLE, "The guided game")
        val heard = build(listOf(Equation(3, Operation.PLUS, 2, 5), Equation(8, Operation.PLUS, 5, 13)))
        ended("The guided game, its end")
        touch(PageTags.NEXT_START)
        return heard
    }

    /** The start page read, and the day it stands on. */
    private fun today(): LocalDate {
        arrive(HomeTags.TODAY, "The start page")
        val number = talk.readPage().firstNotNullOf { Regex("#(\\d+)").find(it) }.groupValues[1].toLong()
        return Dailies.FIRST.plusDays(number - 1)
    }

    private fun target(date: LocalDate): List<String> {
        touch(HomeTags.TODAY_BUTTON)
        arrive(GameTags.TABLE, "Today's Target")
        val setup = checkNotNull(Dailies.of(GameKind.TARGET, Level.BASE, date))
        val heard = build(checkNotNull(Target.shortestWay(setup)))
        ended("Today's Target, its end")
        back(HomeTags.PAGE)
        return heard
    }

    private fun riddle(date: LocalDate): List<String> {
        touch(HomeTags.today(GameKind.RIDDLE))
        arrive(GameTags.BOARD, "Today's Riddle")
        val puzzle = checkNotNull(Dailies.of(GameKind.RIDDLE, Level.BASE, date)).puzzle as RiddlePuzzle
        hear(GameTags.cell(if (puzzle.number > 1) puzzle.number - 1 else 2))
        val heard = hear(GameTags.cell(puzzle.number))
        ended("Today's Riddle, its end")
        back(HomeTags.PAGE)
        read("The start page, today's two played")
        return heard
    }

    private fun slide(date: LocalDate) {
        touch(HomeTags.SLIDE)
        arrive(SlidePageTags.PAGE, "Slide")
        for (mode in listOf(SlideMode.PROBLEM, SlideMode.QUOTIENTS)) {
            touch(SlidePageTags.row(mode, Level.BASE))
            arrive(SlideTags.BOARD, "$mode")
            val way = checkNotNull(SlideGames.daily(mode, Level.BASE, date).way)
            way.dropLast(1).forEach { touch(SlideTags.key(it)) }
            hear(SlideTags.key(way.last()))
            ended("$mode, its end")
            back(SlidePageTags.PAGE)
        }
        touch(SlidePageTags.MAKE_PLAY)
        arrive(SlideTags.BOARD, "Make the 256")
        var state = Slide.start(SlideGames.day(date))
        quickly {
            while (!state.status.finished) {
                val (push, moved) = CORNER.firstNotNullOf { push ->
                    (Slide.push(state, push) as? SlidePlay.Moved)?.let { push to it.state }
                }
                compose.onNodeWithTag(SlideTags.key(push)).doubleTap()
                state = moved
            }
        }
        ended("Make the 256, its end")
        back(SlidePageTags.PAGE)
        touch(SlidePageTags.CLASSIC_PLAY)
        arrive(SlideTags.BOARD, "The classic")
        while (tiles() < 4) CORNER.forEach { touch(SlideTags.key(it)) }
        hear(SlideTags.NEW_GAME)
        read("The classic, asked about")
        touch(PageTags.LEAVE_YES)
        // The one left keeps its score and a new one begins in its place. Its tiles are drawn as it
        // begins, so it is pushed round and round, a push that moves nothing among them.
        compose.waitUntil("a new classic, its first two tiles alone", WAIT_MILLIS) { tiles() == 2 }
        compose.waitForIdle()
        talk.listen(LOOK_MILLIS)
        while (compose.onAllNodesWithTag(PageTags.END_CARD).fetchSemanticsNodes().isEmpty()) {
            quickly {
                repeat(ROUNDS) {
                    CORNER.forEach { push ->
                        val key = compose.onAllNodesWithTag(SlideTags.key(push))
                        // The keys go as the game ends, in the middle of a round.
                        if (key.fetchSemanticsNodes().isNotEmpty()) key.onFirst().doubleTap()
                    }
                }
            }
            compose.waitForIdle()
        }
        ended("The classic, its end")
        back(SlidePageTags.PAGE)
        read("Slide, played")
        back(HomeTags.PAGE)
    }

    /** How many cells of Slide's board are read with a tile in them: "Row 1, column 3: 2". */
    private fun tiles(): Int = talk.readPage().count { Regex(".+ \\d, .+ \\d: \\d+").matches(it) }

    private fun lattice(): List<String> {
        touch(HomeTags.LATTICE)
        arrive(LatticePageTags.PAGE, "The Lattice")
        touch(LatticePageTags.OPEN)
        arrive(LatticeTags.BOARD, "The Lattice's first grid")
        val empty = Lattice.start(LatticeGrids.at(8, Level.BASE, 0)).numbers.count { it == 0 }
        // The help's first touch says where and why, its second sets the number.
        repeat(empty * 2 - 1) { touch(LatticeTags.HELP) }
        val heard = hear(LatticeTags.HELP)
        ended("The Lattice's first grid, its end")
        back(LatticePageTags.PAGE)
        read("The Lattice, played")
        back(HomeTags.PAGE)
        read("The start page, everything played")
        return heard
    }

    private fun otherPages() {
        touch(HomeTags.NOTEBOOK_OPEN)
        arrive(NotebookTags.PAGE, "The Notebook")
        assertWithMessage("a lens chosen").that(hear(NotebookTags.lens(NumberFact.PRIME))).hasSize(1)
        // No game of this walk ends on 999: Target's numbers and the Riddle's stop at 100.
        compose.onNodeWithTag(NotebookTags.FIND).performTextInput("999")
        val missing = listen("[999 looked for]") { compose.onNodeWithTag(NotebookTags.FIND).performImeAction() }
        assertWithMessage("a number not met").that(missing.single()).contains("999")
        back(HomeTags.PAGE, NotebookTags.BACK)
        touch(HomeTags.STREAKS)
        arrive(ProgressTags.PAGE, "The progress page")
        back(HomeTags.PAGE, ProgressTags.BACK)
        touch(HomeTags.SETTINGS)
        arrive(SettingsTags.PAGE, "Settings")
        touch(SettingsTags.LICENCES)
        arrive(SettingsTags.LICENCES_PAGE, "Licences")
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        await(SettingsTags.PAGE)
        touch(SettingsTags.DATA)
        arrive(DataTags.PAGE, "Your data")
    }

    // -- The hand and the ear --------------------------------------------------------------------

    /** The [way] built, a number, an operation, a number, from what TalkBack reads of the table. */
    private fun build(way: List<Equation>): List<String> {
        var made: Int? = null
        var heard = emptyList<String>()
        for (step in way) {
            // The number a step makes stays chosen: the next step begins from it.
            val (first, second) = if (made == step.smaller) step.smaller to step.larger else step.larger to step.smaller
            if (made != first) compose.onAllNodes(hasContentDescription("$first")).onFirst().doubleTap()
            touch(GameTags.operation(step.operation.name))
            heard = hearWords("$second")
            made = step.result
        }
        return heard
    }

    /** What TalkBack does at a double tap: the node's own action, wherever it stands on the page. */
    private fun SemanticsNodeInteraction.doubleTap() = performSemanticsAction(SemanticsActions.OnClick)

    /** A double tap on the part tagged [tag]. */
    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).doubleTap()
        compose.waitForIdle()
    }

    /** [touch], and what is heard after it. */
    private fun hear(tag: String): List<String> = listen("[$tag]") { compose.onNodeWithTag(tag).doubleTap() }

    /** Touches made with the page's clock stopped: the game takes them all, and nothing is drawn between. */
    private fun quickly(touches: () -> Unit) {
        compose.mainClock.autoAdvance = false
        touches()
        compose.mainClock.autoAdvance = true
    }

    private fun hearWords(words: String): List<String> =
        listen("[$words]") { compose.onAllNodes(hasContentDescription(words)).onFirst().doubleTap() }

    private fun listen(touched: String, touch: () -> Unit): List<String> {
        compose.waitForIdle()
        // What was said before is not heard now: a look at the page as it stands.
        talk.listen(LOOK_MILLIS)
        compose.mainClock.autoAdvance = false
        touch()
        val heard = mutableListOf<String>()
        repeat(LOOKS) {
            // The move is saved off the test's thread: it is given the time a phone would take.
            Thread.sleep(LOOK_WAIT_MILLIS)
            compose.waitForIdle()
            heard += talk.listen(LOOK_MILLIS)
        }
        compose.mainClock.autoAdvance = true
        written.appendLine("  $touched ${heard.joinToString(" | ")}")
        return heard
    }

    private fun await(tag: String) = compose.waitUntil("a page with $tag", WAIT_MILLIS) {
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size == 1
    }

    /** The page with [tag] come, and read. */
    private fun arrive(tag: String, name: String) {
        await(tag)
        read(name)
    }

    private fun ended(name: String) = arrive(PageTags.END_CARD, name)

    private fun back(to: String, tag: String = PageTags.BACK) {
        compose.onNodeWithTag(tag).doubleTap()
        await(to)
        compose.waitUntil("one page", WAIT_MILLIS) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size <= 1 }
        compose.waitForIdle()
    }

    /** The page as a swipe reads it: written down, with a heading, every control said, nothing covered. */
    private fun read(name: String) {
        compose.waitForIdle()
        // The voice's nodes of a page just come are known before anything is touched on it.
        talk.listen(LOOK_MILLIS)
        written.appendLine("\n== $name")
        talk.readPage().forEach { written.appendLine(it) }
        assertWithMessage("$name has a heading")
            .that(
                compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).fetchSemanticsNodes(),
            ).isNotEmpty()
        assertWithMessage(name).that(talk.covered()).isEmpty()
        compose.assertAccessible()
    }

    private companion object {
        /** Who keeps the highest tile in a corner: the first of these that changes the board. */
        val CORNER = listOf(Push.LEFT, Push.DOWN, Push.RIGHT, Push.UP)

        /** How many times round the four keys between two looks at whether the classic is over. */
        const val ROUNDS = 5

        const val WAIT_MILLIS = 20_000L
        const val LOOKS = 12
        const val LOOK_MILLIS = 200L
        const val LOOK_WAIT_MILLIS = 10L
    }
}
