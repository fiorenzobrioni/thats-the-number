package com.callbackdev.thatsthenumber.core.domain.notebook

import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.NotebookEntry
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.NumberStanding

/** A number on a page of the Notebook: met, with its standing, or not met yet (null). */
data class NotebookCell(val number: Int, val standing: NumberStanding?)

/**
 * A fact as a lens on a hundred (PLANNING.md §4.14): the numbers of the hundred it holds for, met
 * or not, and how many of them are met.
 */
data class NotebookLens(val fact: NumberFact, val numbers: Set<Int>, val met: Int)

/**
 * The numbers met (PLANNING.md §4.14; Open 48), computed from the counted games, never kept apart:
 * a game is its puzzle and its moves, and the Notebook is what they ended on.
 *
 * It is drawn as pages of a hundred, from 1–100 to 901–999 (ninety-nine numbers), a page past 999
 * coming only with a number met there.
 */
class Notebook private constructor(
    /** Every number met, by number. */
    val entries: Map<Int, NotebookEntry>,
    /** The number met last: the latest counted game's, the later id among two ended at once. */
    val latest: Int?,
) {
    /** How many numbers are in it. */
    val size: Int get() = entries.size

    /** How many pages of a hundred it has: ten, and past 999 as far as the highest number met. */
    val hundreds: Int get() = maxOf(PAGES, (entries.keys.maxOrNull() ?: 1).let(::hundredOf) + 1)

    /**
     * The cells of the [hundred]-th page, counted from 0: 1–100, 101–200…, 901–999, then 1000–1099
     * and on, a hundred each, past the games' range.
     */
    fun page(hundred: Int): List<NotebookCell> {
        require(hundred in 0 until hundreds) { "no page $hundred" }
        return range(hundred).map { NotebookCell(it, entries[it]?.standing) }
    }

    /** The [fact] as a lens on the [hundred]-th page. */
    fun lens(fact: NumberFact, hundred: Int): NotebookLens {
        val numbers = range(hundred).filter { NumberCard.of(it).holds(fact) }.toSet()
        return NotebookLens(fact, numbers, numbers.count { it in entries })
    }

    companion object {
        /** The pages up to 999, the numbers the games end on. */
        const val PAGES: Int = 10

        /** The page a number is on: 1–100 the first, 901–999 the tenth, 1000–1099 the eleventh. */
        fun hundredOf(number: Int): Int {
            require(number >= 1) { "$number is on no page" }
            return if (number <= 999) (number - 1) / 100 else number / 100
        }

        /** The numbers of the [hundred]-th page. */
        fun range(hundred: Int): IntRange {
            require(hundred >= 0) { "no page $hundred" }
            return when {
                hundred < PAGES - 1 -> hundred * 100 + 1..hundred * 100 + 100
                hundred == PAGES - 1 -> 901..999
                else -> hundred * 100..hundred * 100 + 99
            }
        }

        /** The Notebook of the counted [games] (PLANNING.md §4.8): every one over and not a practice. */
        fun of(games: Collection<GameRecord>): Notebook {
            val entries = games.groupBy { it.number }.mapValues { (number, met) ->
                NotebookEntry(
                    number = number,
                    firstMet = met.minOf { it.day },
                    lastMet = met.maxOf { it.day },
                    found = met.count { it.won && it.helps == 0 },
                    foundWithHelp = met.count { it.withHelp },
                    missed = met.count { !it.won },
                )
            }
            val latest = games.maxWithOrNull(compareBy<GameRecord> { it.finishedAt }.thenBy { it.id })?.number
            return Notebook(entries, latest)
        }
    }
}
