package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle

/**
 * The guided first game (PLANNING.md §4.17; Open 60): a Target at the base level on one fixed puzzle
 * of the base pool, 2, 3, 7, 8 → 13. Half of its eighteen first steps leave the target one step away
 * (`tools/measure/guided.py`: the pool's average is 14%), its nine ways use + − ×, and its four
 * different numbers hold no subtraction to zero and no step by 1 for a first hand.
 *
 * It is a Target in every rule; it belongs to no day and counts nowhere.
 */
object Guided {
    val PUZZLE: TargetPuzzle = TargetPuzzle(listOf(2, 3, 7, 8), 13)

    val setup: GameSetup = GameSetup(
        kind = GameKind.TARGET,
        mode = GameMode.GUIDED,
        level = Level.BASE,
        date = null,
        dailyNumber = null,
        puzzle = PUZZLE,
    )
}
