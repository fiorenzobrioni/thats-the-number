package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.room.Room
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId

/*
 * What the data's tests play with: the engine's own moves, so a game kept is a game the engine
 * would have made. The puzzles are the reference's (`tools/reference/games.py`): on 18 December
 * 2026, #1, the base Target is 3, 6, 7, 7 → 55 (7 × 7 = 49; 49 + 6 = 55) and the base riddle hides
 * 50; the intermediate Target is 5, 5, 5, 7, 15 → 93, the intermediate riddle hides 72.
 */

val ROME: ZoneId = ZoneId.of("Europe/Rome")

fun at(text: String, zone: ZoneId = ROME): Clock = Clock.fixed(LocalDateTime.parse(text).atZone(zone).toInstant(), zone)

/** A database in memory, as the tests use it: the queries answered on the thread that asks. */
fun inMemory(context: Context): ThatsTheNumberDatabase =
    Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java).allowMainThreadQueries().build()

/** A Target's step played; it must be accepted. */
fun TargetState.step(first: Int, operation: Operation, second: Int) =
    (Target.play(this, TargetStep(first, operation, second)) as TargetPlay.Accepted).state

/** A riddle's attempt played; it must be accepted. */
fun RiddleState.attempt(x: Int) = (Riddle.play(this, x) as RiddlePlay.Accepted).state

/** A move a game under way can always make: the help's step, or a number still standing that is not the hidden one. */
fun GameState.oneMove(): GameState = when (this) {
    is TargetState -> {
        val (_, help) = Target.help(this)
        val next = (help as TargetHelp.Next).step
        (Target.play(this, next) as TargetPlay.Accepted).state
    }

    is RiddleState -> {
        val standing = Riddle.bounds(this).first { it != puzzle.number && it !in attempts }
        attempt(standing)
    }
}

/** The game played to its win by the engine's own way: the helps' steps, or the hidden number. */
fun GameState.won(): GameState = when (this) {
    is TargetState -> generateSequence<GameState>(this) { state ->
        if (state.status == GameStatus.WON) null else state.oneMove()
    }.last()

    is RiddleState -> attempt(puzzle.number)
}

/** A Slide push played; it must change the board. */
fun SlideState.pushed(push: Push): SlideState = (Slide.push(this, push) as SlidePlay.Moved).state

/** The reference's player's push (`tools/reference/slide.py`): left, down, right or up, the first that changes the board. */
fun SlideState.corner(): SlideState = listOf(Push.LEFT, Push.DOWN, Push.RIGHT, Push.UP)
    .firstNotNullOf { (Slide.push(this, it) as? SlidePlay.Moved)?.state }

/** A Problem or a board played along its file's way, to its win in the fewest pushes. */
fun SlideState.alongTheWay(): SlideState = checkNotNull(setup.way).fold(this) { state, push -> state.pushed(push) }

/** The Lattice's moves played in their order; each must be one. */
fun LatticeState.played(vararg moves: LatticeMove): LatticeState = moves.fold(this) { state, move ->
    (Lattice.play(state, move) as LatticePlay.Moved).state
}

/** The solution's number put in the first cell still open. */
fun LatticeState.oneRight(): LatticeState = numbers.indexOf(0).let { played(LatticeMove.Put(it, grid.solution[it])) }

/** Every open cell filled with the solution's number, in reading order, to the grid solved. */
fun LatticeState.filled(): LatticeState = generateSequence(this) { if (it.toFill == 0) null else it.oneRight() }.last()
