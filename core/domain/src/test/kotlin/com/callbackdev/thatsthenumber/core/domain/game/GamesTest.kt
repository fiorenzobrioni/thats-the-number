package com.callbackdev.thatsthenumber.core.domain.game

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

class GamesTest {
    // Free play's first base Target: 1, 5, 6, 8 → 49. Its first base riddle hides 15.
    private val freeTarget = FreePlay.setup(GameKind.TARGET, Level.BASE, 0)
    private val freeRiddle = FreePlay.setup(GameKind.RIDDLE, Level.BASE, 0)

    @Test
    fun `a game begins with no move, under way, of its own kind`() {
        val target = Games.start(freeTarget)
        assertThat(target).isInstanceOf(TargetState::class.java)
        assertThat(target.status).isEqualTo(GameStatus.PLAYING)
        assertThat(target.moves).isEqualTo(0)
        val riddle = Games.start(freeRiddle)
        assertThat(riddle).isInstanceOf(RiddleState::class.java)
        assertThat(riddle.moves).isEqualTo(0)
    }

    @Test
    fun `a free game left is lost with its moves played, and is taken up as left`() {
        val played = Target.play(Target.start(freeTarget), TargetStep(2, Operation.TIMES, 3))
        val stepped = (played as TargetPlay.Accepted).state
        val left = Games.leave(stepped) as TargetState
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(left.givenUp).isFalse()
        assertThat(left.moves).isEqualTo(1)
        assertThat(Target.resume(freeTarget, left.steps, left.helps, givenUp = false, left = true)).isEqualTo(left)

        val tried = (Riddle.play(Riddle.start(freeRiddle), 50) as RiddlePlay.Accepted).state
        val gone = Games.leave(tried) as RiddleState
        assertThat(gone.status).isEqualTo(GameStatus.LOST)
        assertThat(gone.left).isTrue()
        assertThat(Riddle.resume(freeRiddle, gone.attempts, left = true)).isEqualTo(gone)
    }

    @Test
    fun `a daily is never left`() {
        val date = LocalDate.of(2026, 12, 18)
        val daily = Dailies.of(GameKind.RIDDLE, Level.BASE, date) ?: error("the first daily has its riddle")
        val tried = (Riddle.play(Riddle.start(daily), 50) as RiddlePlay.Accepted).state
        assertThrows(IllegalArgumentException::class.java) { Games.leave(tried) }
        val target = Dailies.of(GameKind.TARGET, Level.BASE, date) ?: error("and its Target")
        assertThrows(IllegalArgumentException::class.java) {
            Target.resume(target, emptyList(), 0, givenUp = false, left = true)
        }
    }

    @Test
    fun `a game with no move gives way - it is not left, and its puzzle comes again at the same n`() {
        assertThrows(IllegalArgumentException::class.java) { Games.leave(Games.start(freeTarget)) }
        assertThrows(IllegalArgumentException::class.java) { Games.leave(Games.start(freeRiddle)) }
        assertThat(FreePlay.setup(GameKind.TARGET, Level.BASE, 0)).isEqualTo(freeTarget)
    }

    @Test
    fun `a game over is not left`() {
        val won = (Riddle.play(Riddle.start(freeRiddle), 15) as RiddlePlay.Accepted).state
        assertThat(won.status).isEqualTo(GameStatus.WON)
        assertThrows(IllegalArgumentException::class.java) { Games.leave(won) }
        val givenUp = Target.giveUp(Target.start(freeTarget))
        assertThrows(IllegalArgumentException::class.java) { Games.leave(givenUp) }
    }
}
