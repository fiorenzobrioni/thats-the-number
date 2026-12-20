package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.model.Level

/**
 * What a level of the Riddle is (PLANNING.md §4.3; Open 26, the prototype's second version).
 *
 * @property range where the hidden number is, and every attempt.
 * @property attempts how many attempts a game has.
 * @property atStart how many clues are shown before the first attempt; one more comes with each
 *   attempt missed.
 * @property clues how many clues a riddle is given in all.
 * @property tier the hardest clues given: a clue of a tier is given at its level and the ones above
 *   (and the base level gives a few more, `Clues.givenAt`).
 * @property typed whether a number is typed on a keypad (the advanced level's 900 numbers do not
 *   fit a board) rather than touched on the board.
 */
data class RiddleLevel(
    val level: Level,
    val range: IntRange,
    val attempts: Int,
    val atStart: Int,
    val clues: Int,
    val tier: Int,
    val typed: Boolean,
) {
    companion object {
        val BASE = RiddleLevel(Level.BASE, 1..100, attempts = 5, atStart = 2, clues = 6, tier = 0, typed = false)
        val INTERMEDIATE =
            RiddleLevel(Level.INTERMEDIATE, 1..200, attempts = 5, atStart = 1, clues = 5, tier = 1, typed = false)
        val ADVANCED =
            RiddleLevel(Level.ADVANCED, 100..999, attempts = 5, atStart = 1, clues = 5, tier = 2, typed = true)

        fun of(level: Level): RiddleLevel = when (level) {
            Level.BASE -> BASE
            Level.INTERMEDIATE -> INTERMEDIATE
            Level.ADVANCED -> ADVANCED
        }
    }
}
