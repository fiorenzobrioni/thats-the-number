package com.callbackdev.thatsthenumber.core.domain.share

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.RiddleState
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
}
