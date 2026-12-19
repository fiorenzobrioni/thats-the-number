package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.RiddleRefusal
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class RiddleTest {
    private val first = LocalDate.of(2026, 12, 18)

    /** #1 at the base level: 33, six attempts, two clues at the start. */
    private val base = checkNotNull(Dailies.of(GameKind.RIDDLE, Level.BASE, first))

    /** #1 at the advanced level: 967, from 100 to 999. */
    private val advanced = checkNotNull(Dailies.of(GameKind.RIDDLE, Level.ADVANCED, first))

    private fun RiddleState.then(x: Int): RiddleState {
        val play = Riddle.play(this, x)
        return (play as? RiddlePlay.Accepted ?: throw AssertionError("refused: $play")).state
    }

    private fun refusal(state: RiddleState, x: Int) = (Riddle.play(state, x) as RiddlePlay.Refused).refusal

    @Test
    fun `a miss says higher or lower and brings a clue, the number wins`() {
        val start = Riddle.start(base)
        assertThat(Riddle.cluesShown(start)).isEqualTo(2)
        val low = Riddle.play(start, 20) as RiddlePlay.Accepted
        assertThat(low.direction).isEqualTo(Direction.HIGHER)
        assertThat(Riddle.cluesShown(low.state)).isEqualTo(3)
        val high = Riddle.play(low.state, 50) as RiddlePlay.Accepted
        assertThat(high.direction).isEqualTo(Direction.LOWER)
        assertThat(Riddle.bounds(high.state)).isEqualTo(21..49)
        val found = Riddle.play(high.state, 33) as RiddlePlay.Accepted
        assertThat(found.direction).isNull()
        assertThat(found.state.status).isEqualTo(GameStatus.WON)
        assertThat(Riddle.cluesShown(found.state)).isEqualTo(6)
        assertThat(found.state.moves).isEqualTo(3)
    }

    @Test
    fun `the right number on the last attempt wins, and the attempts spent lose`() {
        var state = Riddle.start(base)
        for (x in listOf(1, 2, 3, 4, 5)) state = state.then(x)
        assertThat(Riddle.attemptsLeft(state)).isEqualTo(1)
        assertThat(Riddle.cluesShown(state)).isEqualTo(6)
        assertThat(state.then(33).status).isEqualTo(GameStatus.WON)
        val lost = state.then(6)
        assertThat(lost.status).isEqualTo(GameStatus.LOST)
        assertThat(lost.left).isFalse()
        assertThat(refusal(lost, 33)).isEqualTo(RiddleRefusal.Finished)
    }

    @Test
    fun `the clues shown never pass the riddle's`() {
        // 72, five clues, one at the start.
        val five = checkNotNull(Dailies.of(GameKind.RIDDLE, Level.INTERMEDIATE, first))
        var state = Riddle.start(five)
        val shown = mutableListOf(Riddle.cluesShown(state))
        for (x in listOf(1, 2, 3, 4)) {
            state = state.then(x)
            shown += Riddle.cluesShown(state)
        }
        assertThat(shown).containsExactly(1, 2, 3, 4, 5).inOrder()
    }

    @Test
    fun `outside the range, tried already and ruled out are refused and cost nothing`() {
        val start = Riddle.start(base)
        assertThat(refusal(start, 0)).isEqualTo(RiddleRefusal.OutOfRange)
        assertThat(refusal(start, 101)).isEqualTo(RiddleRefusal.OutOfRange)
        assertThat(refusal(start, 1000)).isEqualTo(RiddleRefusal.OutOfRange)
        assertThat(refusal(Riddle.start(advanced), 99)).isEqualTo(RiddleRefusal.OutOfRange)
        val played = start.then(37) // 33 is lower
        assertThat(refusal(played, 37)).isEqualTo(RiddleRefusal.Tried)
        assertThat(refusal(played, 38)).isEqualTo(RiddleRefusal.RuledOut(37, Direction.LOWER))
        assertThat(refusal(played, 90)).isEqualTo(RiddleRefusal.RuledOut(37, Direction.LOWER))
        val both = played.then(20) // 33 is higher
        assertThat(refusal(both, 20)).isEqualTo(RiddleRefusal.Tried)
        assertThat(refusal(both, 19)).isEqualTo(RiddleRefusal.RuledOut(20, Direction.HIGHER))
        assertThat(refusal(both, 1)).isEqualTo(RiddleRefusal.RuledOut(20, Direction.HIGHER))
        assertThat(Riddle.bounds(both)).isEqualTo(21..36)
        assertThat(Riddle.play(both, 21)).isInstanceOf(RiddlePlay.Accepted::class.java)
        assertThat(Riddle.play(both, 36)).isInstanceOf(RiddlePlay.Accepted::class.java)
        assertThat(both.attempts).hasSize(2)
    }

    @Test
    fun `the bounds start as the range, and narrow with the directions alone`() {
        assertThat(Riddle.bounds(Riddle.start(advanced))).isEqualTo(100..999)
        assertThat(Riddle.bounds(Riddle.start(advanced).then(550))).isEqualTo(551..999)
    }

    @Test
    fun `a free game under way is left as lost, a daily never, a game with no attempt gives way instead`() {
        val free = Riddle.start(FreePlay.setup(GameKind.RIDDLE, Level.BASE, 0))
        val left = Riddle.leave(free.then(50))
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(Riddle.cluesShown(left)).isEqualTo(6)
        assertThrows(IllegalArgumentException::class.java) { Riddle.leave(free) }
        assertThrows(IllegalArgumentException::class.java) { Riddle.leave(Riddle.start(base).then(50)) }
        assertThrows(IllegalArgumentException::class.java) { Riddle.leave(left) }
    }

    @Test
    fun `a game taken up is its attempts played anew, and left again when it was left`() {
        val played = Riddle.start(base).then(20).then(50)
        assertThat(Riddle.resume(base, played.attempts, left = false)).isEqualTo(played)
        val free = FreePlay.setup(GameKind.RIDDLE, Level.BASE, 0)
        assertThat(Riddle.resume(free, listOf(50), left = true).left).isTrue()
        assertThrows(IllegalArgumentException::class.java) { Riddle.resume(base, listOf(20, 20), left = false) }
        assertThrows(IllegalArgumentException::class.java) { Riddle.resume(base, listOf(33, 40), left = false) }
        assertThrows(IllegalArgumentException::class.java) { Riddle.resume(base, emptyList(), left = true) }
    }

    @Test
    fun `a riddle whose number is outside its range, or whose clue is not true of it, is refused at the start`() {
        fun setup(number: Int, clues: List<Clue>) = GameSetup(
            GameKind.RIDDLE,
            GameMode.FREE,
            Level.ADVANCED,
            null,
            null,
            RiddlePuzzle(number, clues),
        )
        assertThrows(IllegalArgumentException::class.java) { Riddle.start(setup(99, listOf(Clue.Odd))) }
        assertThrows(IllegalArgumentException::class.java) { Riddle.start(setup(500, listOf(Clue.Odd))) }
        assertThat(Riddle.start(setup(500, listOf(Clue.Even))).status).isEqualTo(GameStatus.PLAYING)
    }
}
