package com.callbackdev.thatsthenumber.feature.notebook

import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.NotebookEntry
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.NumberStanding

/**
 * A number of the hundred shown (PLANNING.md §7.16): its [standing] (null, not met yet), whether the
 * lens chosen rings it, and whether it is the number opened.
 */
data class NotebookCellUi(
    val number: Int,
    val standing: NumberStanding?,
    val lensed: Boolean = false,
    val opened: Boolean = false,
) {
    /** Only a number met is touched: one not met yet has nothing to open. */
    val met: Boolean get() = standing != null
}

/**
 * The hundred shown (PLANNING.md §4.14, §7.16): its place among the pages, its numbers, how many of
 * them are met.
 *
 * @property hundred the page, counted from 0: 1–100 the first, 901–999 the tenth.
 */
data class HundredUi(val hundred: Int, val range: IntRange, val cells: List<NotebookCellUi>) {
    val met: Int get() = cells.count { it.met }
}

/**
 * The lens chosen on the hundred shown (PLANNING.md §4.14): how many of its numbers the fact holds
 * for, and how many of those are met.
 */
data class LensUi(val fact: NumberFact, val count: Int, val met: Int)

/**
 * The door to a number's grids in the Lattice (PLANNING.md §7.16; Open 108): how many of its [grids] are
 * [solved].
 */
data class GridsUi(val solved: Int, val grids: Int)

/**
 * The number opened under the key (PLANNING.md §7.16): its history, its card and, for one of the
 * Lattice's seven, the door to its [grids]; null for any other.
 */
data class OpenedNumberUi(val entry: NotebookEntry, val card: NumberCard, val grids: GridsUi? = null) {
    val number: Int get() = entry.number
}

/**
 * The Notebook, from the counted games and what the page holds (PLANNING.md §4.14, §7.16): drawn
 * from this one state, so a test draws any moment of it without a database.
 *
 * @property size how many numbers are in it, the top bar's count.
 * @property page the hundred shown.
 * @property previous the hundred before, none before the first.
 * @property next the hundred after, none after the last.
 * @property lens the lens chosen, with what it says of the hundred.
 * @property opened the number opened, met and on the hundred shown.
 * @property query what the find field holds: one to three digits, never a 0 first.
 * @property missing the number last looked for and not met, which the line under the field says.
 * @property numbers every number met, for a number looked for.
 */
data class NotebookUiState(
    val size: Int,
    val page: HundredUi,
    val previous: Int?,
    val next: Int?,
    val lens: LensUi?,
    val opened: OpenedNumberUi?,
    val query: String,
    val missing: Int?,
    val numbers: Set<Int>,
) {
    /** Whether the notebook is still empty: its sentence says how it fills. */
    val empty: Boolean get() = size == 0

    /**
     * Where [number] is looked for: the hundred it is on when it is met, with it opened; null when
     * it is not in the notebook, which the line under the field then says.
     */
    fun find(number: Int): Int? = if (number in numbers) Notebook.hundredOf(number) else null

    companion object {
        /**
         * The page of [notebook].
         *
         * @param hundred the hundred turned to; null when the page opens, which shows the hundred of
         *   the number met last with that number opened (PLANNING.md §7.16), or the first hundred of
         *   an empty notebook. A hundred past the last is brought back to it.
         * @param opened the number opened, once the page has opened; kept only when it is met and on
         *   the hundred shown.
         * @param solved how many of the Lattice's grids are solved, a number of its ladder each; a
         *   number not in it has none.
         */
        fun of(
            notebook: Notebook,
            hundred: Int? = null,
            opened: Int? = null,
            lens: NumberFact? = null,
            query: String = "",
            missing: Int? = null,
            solved: Map<Int, Int> = emptyMap(),
        ): NotebookUiState {
            val latest = notebook.latest
            val shown = (hundred ?: latest?.let(Notebook::hundredOf) ?: 0).coerceIn(0, notebook.hundreds - 1)
            val range = Notebook.range(shown)
            val open = (if (hundred == null) latest else opened)
                ?.takeIf { it in range && it in notebook.entries }
            val lensed = lens?.let { notebook.lens(it, shown) }
            val cells = notebook.page(shown).map {
                NotebookCellUi(
                    number = it.number,
                    standing = it.standing,
                    lensed = lensed != null && it.number in lensed.numbers,
                    opened = it.number == open,
                )
            }
            return NotebookUiState(
                size = notebook.size,
                page = HundredUi(shown, range, cells),
                previous = (shown - 1).takeIf { it >= 0 },
                next = (shown + 1).takeIf { it < notebook.hundreds },
                lens = lensed?.let { LensUi(it.fact, it.numbers.size, it.met) },
                opened = open?.let { number ->
                    OpenedNumberUi(
                        entry = notebook.entries.getValue(number),
                        card = NumberCard.of(number),
                        grids = if (number in LatticeLadder.NUMBERS) {
                            GridsUi(solved[number] ?: 0, LatticeLadder.grids(number))
                        } else {
                            null
                        },
                    )
                },
                query = query,
                missing = missing,
                numbers = notebook.entries.keys,
            )
        }

        /**
         * What the find field keeps of [text] (PLANNING.md §4.14): its digits, a 0 first dropped, three
         * at the most; so it never holds a number the notebook cannot have.
         */
        fun typed(text: String): String = text.filter { it in '0'..'9' }.trimStart('0').take(QUERY_DIGITS)

        private const val QUERY_DIGITS = 3
    }
}
