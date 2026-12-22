package com.callbackdev.thatsthenumber.core.domain.share

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/**
 * A result shared as text (PLANNING.md §4.16, §4.12), from games the engine plays: #1's base Target,
 * 3, 6, 7, 7 → 55; #1's base Riddle, hiding 50 in five attempts.
 */
class ShareTextTest {
    private val first = LocalDate.of(2026, 12, 18)
    private val words = ShareWords("That's The Number", "Target", "Base", "Free play", "Built in 2 steps, with 1 help")
    private val riddleWords = words.copy(game = "Riddle", built = "")

    private fun TargetState.then(first: Int, operation: Operation, second: Int): TargetState =
        (Target.play(this, TargetStep(first, operation, second)) as TargetPlay.Accepted).state

    private fun RiddleState.then(x: Int): RiddleState = (Riddle.play(this, x) as RiddlePlay.Accepted).state

    private fun target(level: Level = Level.BASE) =
        Target.start(checkNotNull(Dailies.of(GameKind.TARGET, level, first)))

    private fun riddle() = Riddle.start(checkNotNull(Dailies.of(GameKind.RIDDLE, Level.BASE, first)))

    @Test
    fun `a Target won with help - its line, how it was built, the operations in order`() {
        val (helped, _) = Target.help(target())
        val won = helped.then(2, Operation.TIMES, 3).then(1, Operation.PLUS, 2)
        assertThat(won.status).isEqualTo(GameStatus.WON)
        assertThat(ShareText.of(won, words)).isEqualTo(
            "That's The Number · Target #1 · Base\nBuilt in 2 steps, with 1 help\n✖️ ➕",
        )
    }

    @Test
    fun `a Target given up says X and nothing more`() {
        val givenUp = Target.giveUp(target().then(2, Operation.TIMES, 3))
        assertThat(ShareText.of(givenUp, words)).isEqualTo("That's The Number · Target #1 · Base · X")
    }

    @Test
    fun `a free Target says free play in place of its number`() {
        val free = Target.start(FreePlay.setup(GameKind.TARGET, Level.BASE, 0))
        val line = ShareText.of(Target.giveUp(free), words.copy(level = "Advanced"))
        assertThat(line).isEqualTo("That's The Number · Target · Free play · Advanced · X")
    }

    @Test
    fun `a Riddle found - its score of the level's attempts, an arrow a miss, the ink blue for the find`() {
        val found = riddle().then(20).then(70).then(50)
        assertThat(ShareText.of(found, riddleWords)).isEqualTo("That's The Number · Riddle #1 · Base · 3/5\n⬆️ ⬇️ 🟦")
        val atOnce = riddle().then(50)
        assertThat(ShareText.of(atOnce, riddleWords)).isEqualTo("That's The Number · Riddle #1 · Base · 1/5\n🟦")
    }

    @Test
    fun `a Riddle lost - X of the attempts, the arrows alone`() {
        val lost = riddle().then(1).then(2).then(3).then(90).then(80)
        assertThat(lost.status).isEqualTo(GameStatus.LOST)
        assertThat(ShareText.of(lost, riddleWords))
            .isEqualTo("That's The Number · Riddle #1 · Base · X/5\n⬆️ ⬆️ ⬆️ ⬇️ ⬇️")
    }

    @Test
    fun `never a numeral of the puzzle, and never a game under way`() {
        val found = riddle().then(20).then(70).then(50)
        val text = ShareText.of(found, riddleWords)
        assertThat(text).doesNotContain("50")
        assertThat(text).doesNotContain("20")
        val won = target().then(2, Operation.TIMES, 3).then(1, Operation.PLUS, 2)
        val targetText = ShareText.of(won, words)
        assertThat(listOf("55", "49", "3", "6", "7").none { it in targetText.substringAfter("\n✖") }).isTrue()
        assertThat(targetText).doesNotContain("55")
        assertThrows(IllegalArgumentException::class.java) { ShareText.of(riddle(), riddleWords) }
    }

    private val slideDay = LocalDate.of(2027, 1, 14)
    private val slideWords =
        SlideShareWords("That's The Number", "Slide", "Problem", "Advanced", "Free play", "187 moves")

    private fun solved(setup: SlideSetup): SlideState {
        val start = Slide.start(setup)
        return checkNotNull(setup.way).fold(start) { state, push -> (Slide.push(state, push) as SlidePlay.Moved).state }
    }

    @Test
    fun `a Problem of Slide's - its score of the moves allowed, a star in the fewest, X with its way seen`() {
        val setup = SlideGames.daily(SlideMode.PROBLEM, Level.ADVANCED, slideDay)
        assertThat(ShareText.of(solved(setup), slideWords))
            .isEqualTo("That's The Number · Slide #28 · Problem · Advanced · 9/10 ⭐")
        assertThat(ShareText.of(Slide.seeTheWay(Slide.start(setup)), slideWords))
            .isEqualTo("That's The Number · Slide #28 · Problem · Advanced · X/10")
        assertThat(ShareText.of(solved(SlideGames.free(SlideMode.PROBLEM, Level.ADVANCED, 0)), slideWords))
            .startsWith("That's The Number · Slide · Problem · Free play · Advanced · ")
    }

    @Test
    fun `a board emptied says what the page says of it, and Make the 256 its moves or how far it came`() {
        val board = solved(SlideGames.daily(SlideMode.QUOTIENTS, Level.BASE, slideDay))
        val quotients = slideWords.copy(mode = "Quotients", level = "Base", built = "7, fewest 6")
        assertThat(ShareText.of(board, quotients))
            .isEqualTo("That's The Number · Slide #28 · Quotients · Base · 7, fewest 6")
        val make = slideWords.copy(mode = "Make the 256", level = null)
        val start = Slide.start(SlideGames.day(slideDay))
        val won = start.copy(status = SlideStatus.WON)
        assertThat(ShareText.of(won, make)).isEqualTo("That's The Number · Slide #28 · Make the 256 · 187 moves")
        val lost = start.copy(status = SlideStatus.LOST)
        assertThat(ShareText.of(lost, make))
            .isEqualTo("That's The Number · Slide #28 · Make the 256 · X · ${start.top}")
    }

    @Test
    fun `a game of Slide's under way, and the classic, are not shared`() {
        val day = Slide.start(SlideGames.day(slideDay))
        assertThrows(IllegalArgumentException::class.java) { ShareText.of(day, slideWords) }
        val classic = Slide.start(SlideGames.classic(37)).copy(status = SlideStatus.ENDED)
        assertThrows(IllegalArgumentException::class.java) { ShareText.of(classic, slideWords) }
    }

    @Test
    fun `a grid of the Lattice's says which it is and how it went, never one under way`() {
        val words = LatticeShareWords("That's The Number", "Lattice", "Advanced", "Grid 7", "Solved without help")
        val start = Lattice.start(LatticeGrids.at(36, Level.ADVANCED, 6))
        assertThrows(IllegalArgumentException::class.java) { ShareText.of(start, words) }
        val solved = start.numbers.indices.filter { start.numbers[it] == 0 }.fold(start) { state, cell ->
            (Lattice.play(state, LatticeMove.Put(cell, state.grid.solution[cell])) as LatticePlay.Moved).state
        }
        assertThat(ShareText.of(solved, words))
            .isEqualTo("That's The Number · Lattice · 36 · Advanced · Grid 7\nSolved without help")
    }
}
