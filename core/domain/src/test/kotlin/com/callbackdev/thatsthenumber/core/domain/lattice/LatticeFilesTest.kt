package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.zip.CRC32

/**
 * The Lattice's seven frozen files (PLANNING.md §6.5, §4.12's «The Lattice's grids»): every one of the
 * 780 grids read, finished by the reasoning of its level and by no less, solved again by a solver that
 * shares nothing with it and only counts, and followed by the help from its start to its end; each file
 * against the reference. From 1.0.0 they are fixed for good (§6.3): see `ContractTest`.
 */
class LatticeFilesTest {
    private fun each(): List<LatticeGrid> = LatticeLadder.NUMBERS.flatMap { number ->
        Level.entries.flatMap { LatticeGrids.all(number, it) }
    }

    private fun failures(look: (LatticeGrid) -> Unit): List<String> = each().parallelStream().map { grid ->
        runCatching { look(grid) }.exceptionOrNull()
            ?.let { "${grid.number}, ${grid.level}, grid ${grid.place + 1}: ${it.message}" }
    }.toList().filterNotNull()

    private fun checksum(lines: List<String>): Long =
        CRC32().apply { update(lines.joinToString("\n").toByteArray(Charsets.US_ASCII)) }.value

    @Test
    fun `each file is the reference's, its lines counted, its first line and its checksum`() {
        assertThat(LatticeReference.FILES.keys).containsExactlyElementsIn(LatticeLadder.NUMBERS)
        for ((number, file) in LatticeReference.FILES) {
            val lines = LatticeGrids.lines(number)
            assertWithMessage("$number").that(Triple(lines.size, checksum(lines), lines.first()))
                .isEqualTo(Triple(file.lines, file.checksum, file.first))
            for (level in Level.entries) {
                val grids = LatticeGrids.all(number, level)
                assertThat(grids).hasSize(LatticeLadder.grids(number, level))
                assertThat(grids.map { it.place }).isEqualTo(grids.indices.toList())
            }
        }
        assertThat(each()).hasSize(LatticeLadder.GRIDS)
        assertThrows(IllegalArgumentException::class.java) { LatticeGrids.at(6, Level.BASE, 10) }
        assertThrows(IllegalArgumentException::class.java) { LatticeGrids.at(6, Level.ADVANCED, 0) }
        assertThrows(IllegalArgumentException::class.java) { LatticeGrids.all(16, Level.BASE) }
    }

    @Test
    fun `every grid is finished by its level's steps and by no fewer, on its own solution`() {
        assertThat(
            failures { grid ->
                check(Lattices.of(grid).holds(grid)) { "a divisor twice in a line" }
                val start = Lattice.start(grid).numbers
                check(Reasoner(grid, start).finishes(grid.level)) { "not finished by its level's steps" }
                Level.entries.filter { it < grid.level }.forEach {
                    check(!Reasoner(grid, start).finishes(it)) { "finished by the steps of $it" }
                }
            },
        ).isEmpty()
    }

    @Test
    fun `every grid has one solution, counted by a solver that does not reason`() {
        assertThat(
            failures { grid ->
                val found = Counter(grid).solutions()
                check(found == listOf(grid.solution)) { "${found.size} solutions, or another" }
            },
        ).isEmpty()
    }

    @Test
    fun `the help followed from the start fills every grid, its walk the reference's word for word`() {
        for ((number, file) in LatticeReference.FILES) {
            val grids = Level.entries.flatMap { LatticeGrids.all(number, it) }
            val walks = grids.parallelStream().map(::walk).toList()
            val firsts = LatticeLadder.levels(number).map { level -> walks[grids.indexOfFirst { it.level == level }] }
            assertWithMessage("$number").that(firsts).isEqualTo(file.firstWalks)
            assertWithMessage("$number").that(checksum(walks)).isEqualTo(file.walks)
            // The app's notes on the last grid as it begins.
            val start = Lattice.start(grids.last())
            val notes = LatticeNotesOf.app(start).mapIndexed { cell, notes ->
                if (start.numbers[cell] != 0) "-" else notes.joinToString(".")
            }
            assertWithMessage("$number").that(notes.joinToString(" ")).isEqualTo(file.lastNotes)
        }
    }

    /** The help followed to the end, through the game itself, as the reference writes it. */
    private fun walk(grid: LatticeGrid): String {
        var state = Lattice.start(grid)
        val said = mutableListOf<String>()
        while (state.status == LatticeStatus.PLAYING) {
            val asked = Lattice.help(state)
            val next = asked.hint as LatticeHint.Next
            val told = when (val reason = next.told) {
                LatticeReason.OnlyHereFits -> "h"
                is LatticeReason.OnlyPlace -> letter(reason.line)
            }
            val after = when (val led = next.after) {
                null -> ""
                LatticeReason.Borders -> "<b"
                is LatticeReason.Group -> "<${letter(led.line)}${led.cells.joinToString(".")}"
            }
            said += "${next.cell}=${next.divisor}$told$after"
            state = (Lattice.play(asked, LatticeMove.Put(next.cell, next.divisor)) as LatticePlay.Moved).state
        }
        check(state.numbers == grid.solution && state.helps == said.size)
        return said.joinToString(" ")
    }

    private fun letter(line: LatticeLine): String = if (line == LatticeLine.ROW) "r" else "c"

    @Test
    fun `a base grid's help asks for no harder step, and every reason is met on the others`() {
        val met = each().flatMap { grid -> walk(grid).split(' ').map { grid.level to it } }
        assertThat(met.filter { (level, word) -> level == Level.BASE && '<' in word }).isEmpty()
        assertThat(met.filter { (level, word) -> level == Level.INTERMEDIATE && ("<r" in word || "<c" in word) })
            .isEmpty()
        val words = met.map { it.second }
        for (reason in listOf("h", "r", "c")) {
            assertThat(words.any { it.substringBefore('<').endsWith(reason) }).isTrue()
        }
        assertThat(words.any { it.endsWith("<b") }).isTrue()
        // A group of a row and of a column, of two cells and of three.
        for (line in listOf('r', 'c')) {
            for (cells in 2..3) {
                assertWithMessage("$line, $cells cells").that(
                    words.any { word ->
                        val group = word.substringAfter('<', "")
                        group.startsWith(line) && group.count { it == '.' } == cells - 1
                    },
                ).isTrue()
            }
        }
    }

    @Test
    fun `no two grids of a number and level are the same, turned, mirrored or with the primes exchanged`() {
        for (number in LatticeLadder.NUMBERS) {
            for (level in LatticeLadder.levels(number)) {
                val grids = LatticeGrids.all(number, level)
                assertWithMessage("$number, $level").that(grids.map(::oneName).distinct()).hasSize(grids.size)
            }
        }
    }

    /** The least of every way of seeing [grid]: its eight turns, and its primes exchanged where they can be. */
    private fun oneName(grid: LatticeGrid): String {
        val side = Lattices.of(grid).side
        val turns = listOf<(Int, Int) -> Pair<Int, Int>>(
            { r, c -> r to c },
            { r, c -> c to side - 1 - r },
            { r, c -> side - 1 - r to side - 1 - c },
            { r, c -> side - 1 - c to r },
        ).flatMap { turn -> listOf(turn, { r, c -> turn(c, r) }) }
        val names = turns.flatMap { turn ->
            val seen = List(side * side) { cell ->
                val (r, c) = turn(cell / side, cell % side)
                grid.solution[r * side + c]
            }
            exchanges(grid.number).map { exchange -> seen.joinToString(",") { "%02d".format(exchange(it)) } }
        }
        return names.min()
    }

    /** The ways of renaming the divisors that keep who divides whom: written out, a number at a time. */
    private fun exchanges(number: Int): List<(Int) -> Int> {
        fun by(vararg primes: Int): (Int) -> Int = { divisor ->
            var left = divisor
            var out = 1
            listOf(2, 3, 5).zip(primes.toList()).forEach { (prime, other) ->
                while (left % prime == 0) {
                    left /= prime
                    out *= other
                }
            }
            out
        }
        return when (number) {
            6, 36 -> listOf(by(2, 3, 5), by(3, 2, 5))

            30 -> listOf(
                by(2, 3, 5),
                by(2, 5, 3),
                by(3, 2, 5),
                by(3, 5, 2),
                by(5, 2, 3),
                by(5, 3, 2),
            )

            else -> listOf(by(2, 3, 5))
        }
    }

    @Test
    fun `within a level the grids go from the most cells to tell at a time to the fewest`() {
        for (number in LatticeLadder.NUMBERS) {
            for (level in LatticeLadder.levels(number)) {
                val means = LatticeGrids.all(number, level).map(::toldAtATime)
                means.zipWithNext().forEachIndexed { k, (one, next) ->
                    // cells / moments, compared without a division.
                    assertWithMessage("$number, $level, grids ${k + 1} and ${k + 2}")
                        .that(one.first * next.second).isAtLeast(next.first * one.second)
                }
            }
        }
    }

    /** The cells that could be told, summed over the moments one could be, and those moments. */
    private fun toldAtATime(grid: LatticeGrid): Pair<Int, Int> {
        val reasoner = Reasoner(grid, Lattice.start(grid).numbers)
        var cells = 0
        var moments = 0
        while (reasoner.left > 0) {
            val next = checkNotNull(reasoner.next(grid.level))
            cells += reasoner.told().size
            moments++
            reasoner.put(next.cell, next.divisor)
        }
        return cells to moments
    }

    /**
     * The second solver: it tries every number a cell can hold beside the ones already there, the cell
     * with the fewest first, and lists the grids it reaches, two at most. Written on the divisors
     * themselves, from the grid's own words, with nothing of the engine's.
     */
    private class Counter(private val grid: LatticeGrid) {
        private val divisors = grid.solution.distinct().sorted()
        private val side = divisors.size
        private val cells = IntArray(side * side) { if (it in grid.given) grid.solution[it] else 0 }
        private val near = cells.indices.map { cell ->
            listOfNotNull(
                (cell - 1).takeIf { cell % side > 0 },
                (cell + 1).takeIf { cell % side < side - 1 },
                (cell - side).takeIf { cell >= side },
                (cell + side).takeIf { cell < side * (side - 1) },
            )
        }
        private val found = mutableListOf<List<Int>>()

        fun solutions(): List<List<Int>> {
            search()
            return found
        }

        private fun search() {
            var fewest: List<Int>? = null
            var at = -1
            for (cell in cells.indices) {
                if (cells[cell] != 0) continue
                val fit = divisors.filter { fits(cell, it) }
                if (fit.isEmpty()) return
                if (fewest == null || fit.size < fewest.size) {
                    fewest = fit
                    at = cell
                }
            }
            if (fewest == null) {
                found += cells.toList()
                return
            }
            for (number in fewest) {
                cells[at] = number
                search()
                cells[at] = 0
                if (found.size > 1) return
            }
        }

        private fun fits(cell: Int, number: Int): Boolean {
            val row = cell / side
            val column = cell % side
            for (k in 0 until side) {
                if (cells[row * side + k] == number || cells[k * side + column] == number) return false
            }
            return near[cell].all { other ->
                cells[other] == 0 || says(number, cells[other]) == says(grid.solution[cell], grid.solution[other])
            }
        }

        /** Whether the first divides the second, and the second the first: the two together are the border. */
        private fun says(a: Int, b: Int): Pair<Boolean, Boolean> = (b % a == 0) to (a % b == 0)
    }
}
