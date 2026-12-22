package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.model.JoinRule
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.util.zip.CRC32

/**
 * Slide's six frozen files (PLANNING.md §6.5, §4.12's «Slide's files»): every line read, every way
 * played by the engine to its goal (a board to empty), and no way shorter found by a search of its
 * own; each file's count, first line and checksum, and the orders, against the reference. From 1.0.0 they
 * are fixed for good (§6.3): see `ContractTest`.
 */
class SlideFilesTest {
    @Test
    fun `each file is the reference's, its lines counted, its first line and its checksum`() {
        for ((name, file) in listOf("problems" to Problems, "quotients" to Quotients)) {
            for (level in Level.entries) {
                val lines = file.lines(level)
                val expected = SlideFilesReference.FILES.getValue("$name-${level.ordinal + 1}")
                val crc = CRC32().apply { update(lines.joinToString("\n").toByteArray(Charsets.US_ASCII)) }
                assertWithMessage("$name, $level").that(Triple(lines.size, crc.value, lines.first()))
                    .isEqualTo(Triple(expected.lines, expected.checksum, expected.first))
                assertThat(file.count(level)).isEqualTo(lines.size)
            }
        }
    }

    @Test
    fun `the orders' first places and checksums are the reference's, a day and a free one round each`() {
        for (mode in listOf(SlideMode.PROBLEM, SlideMode.QUOTIENTS)) {
            for (daily in listOf(true, false)) {
                for (level in Level.entries) {
                    val order = SlideOrders.order(mode, daily, level)
                    val expected = SlideFilesReference.ORDERS.getValue(Triple(mode, daily, level))
                    assertThat(SlideOrders.base(mode, daily, level)).isEqualTo(expected.base)
                    assertThat(order.take(5)).isEqualTo(expected.first)
                    assertThat(order.withIndex().sumOf { (i, v) -> (i + 1L) * v }).isEqualTo(expected.checksum)
                    assertThat(order.sorted()).isEqualTo(order.indices.toList())
                    val size = order.size.toLong()
                    if (daily) {
                        val date = Dailies.FIRST.plusDays(3)
                        assertThat(SlideGames.daily(mode, level, date).place).isEqualTo(order[3])
                        assertThat(
                            SlideGames.daily(mode, level, Dailies.FIRST.plusDays(size + 3)).place,
                        ).isEqualTo(order[3])
                        assertThat(SlideGames.daily(mode, level, date).date).isEqualTo(date)
                    } else {
                        assertThat(SlideGames.free(mode, level, 2).place).isEqualTo(order[2])
                        assertThat(SlideGames.free(mode, level, size * 2 + 2).place).isEqualTo(order[2])
                        assertThat(SlideGames.free(mode, level, 2).free).isTrue()
                    }
                }
            }
        }
    }

    @Test
    fun `every Problem is made by its way at its last push, and never in fewer`() {
        for (level in Level.entries) {
            val problems = Problems.all(level)
            val rules = PROBLEM_LEVELS.getValue(level)
            val failures = problems.indices.toList().parallelStream().map { place ->
                val problem = problems[place]
                runCatching {
                    check(problem.fewest == rules.first) { "N is ${problem.fewest}" }
                    check(problem.board.tiles == rules.second) { "${problem.board.tiles} tiles" }
                    check(problem.board.cells.all { it == 0 || it in 2..rules.third }) { "a tile past ${rules.third}" }
                    playWay(SlideGames.of(SlideMode.PROBLEM, level, null, place).let(Slide::start))
                    check(!Search.makes(problem, problem.fewest - 1)) { "made in fewer than ${problem.fewest}" }
                    check(Search.makes(problem, problem.fewest)) { "the search does not make it in ${problem.fewest}" }
                }.exceptionOrNull()?.let { "line ${place + 1}: ${it.message}" }
            }.toList().filterNotNull()
            assertWithMessage("Problems, $level").that(failures).isEmpty()
        }
    }

    @Test
    fun `every board is emptied by its way at its last push, and never in fewer`() {
        for (level in Level.entries) {
            val boards = Quotients.all(level)
            val rules = QUOTIENTS_LEVELS.getValue(level)
            val failures = boards.indices.toList().parallelStream().map { place ->
                val board = boards[place]
                runCatching {
                    check(board.board.tiles == rules.first) { "${board.board.tiles} tiles" }
                    check(board.fewest >= rules.second) { "emptied in ${board.fewest}" }
                    check(board.board.cells.all { it <= 99 }) { "a tile past 99" }
                    playWay(SlideGames.of(SlideMode.QUOTIENTS, level, null, place).let(Slide::start))
                    check(!Search.empties(board.board, board.fewest - 1)) { "emptied in fewer than ${board.fewest}" }
                    check(Search.empties(board.board, board.fewest)) {
                        "the search does not empty it in ${board.fewest}"
                    }
                }.exceptionOrNull()?.let { "line ${place + 1}: ${it.message}" }
            }.toList().filterNotNull()
            assertWithMessage("Quotients, $level").that(failures).isEmpty()
        }
    }

    /**
     * The game's own way played by the engine: won at its last push and not before; and on every
     * board it passes through, every push that changes it leaves a free cell on the edge it left.
     */
    private fun playWay(start: SlideState) {
        val way = checkNotNull(start.setup.way)
        var state = start
        for ((k, push) in way.withIndex()) {
            check(state.status == SlideStatus.PLAYING) { "over before push ${k + 1}" }
            if (state.setup.mode == SlideMode.PROBLEM) Slide.entering(state)
            state = (Slide.push(state, push) as? SlidePlay.Moved)?.state ?: error("push ${k + 1} does not move")
        }
        check(state.status == SlideStatus.WON) { "its way ends ${state.status}" }
        check(state.moves == state.setup.fewest)
    }

    /**
     * A search of its own, apart from the engine and from `tools/make_slide.py`'s, as fast as a
     * test of three thousand lines needs: every board a count of pushes reaches, level by level.
     */
    private object Search {
        /**
         * Whether [problem]'s goal is on a board within [depth] pushes, its tiles entering. A board
         * is sixteen 4-bit exponents in a `Long`, cell `i` in bits `4i` to `4i + 3`.
         */
        fun makes(problem: SlideProblem, depth: Int): Boolean {
            val goal = Integer.numberOfTrailingZeros(problem.goal)
            var level = hashSetOf(pack(problem.board))
            for (d in 0 until depth) {
                val next = HashSet<Long>()
                val tile = Integer.numberOfTrailingZeros(problem.queue[d]).toLong()
                for (board in level) {
                    for (push in Push.entries) {
                        val moved = push(board, push)
                        if (moved == board) continue
                        val cell = Entry.edge(push).first { (moved ushr (4 * it)) and 15L == 0L }
                        val after = moved or (tile shl (4 * cell))
                        if (top(after) >= goal) return true
                        next += after
                    }
                }
                level = next
            }
            return false
        }

        /** Whether [board] is emptied within [depth] pushes under the quotient's rule. */
        fun empties(board: SlideBoard, depth: Int): Boolean {
            var level = hashSetOf(board.cells)
            for (d in 0 until depth) {
                val next = HashSet<List<Int>>()
                for (cells in level) {
                    for (push in Push.entries) {
                        val pushed = Slides.push(SlideBoard(cells), push, JoinRule.QUOTIENT)
                        if (!pushed.changed) continue
                        if (pushed.board.isEmpty) return true
                        next += pushed.board.cells
                    }
                }
                level = next
            }
            return false
        }

        private fun pack(board: SlideBoard): Long = board.cells.foldIndexed(0L) { i, packed, v ->
            packed or (if (v == 0) 0L else Integer.numberOfTrailingZeros(v).toLong() shl (4 * i))
        }

        private fun top(board: Long): Int = (0 until 16).maxOf { ((board ushr (4 * it)) and 15L).toInt() }

        /** A row of four exponents pushed toward its low nibble, a tile made by a join not joining again. */
        private val left = IntArray(1 shl 16) { row ->
            val tiles = (0 until 4).map { (row ushr (4 * it)) and 15 }.filter { it != 0 }
            val out = ArrayList<Int>()
            var i = 0
            while (i < tiles.size) {
                if (i + 1 < tiles.size && tiles[i] == tiles[i + 1]) {
                    out += tiles[i] + 1
                    i += 2
                } else {
                    out += tiles[i]
                    i += 1
                }
            }
            out.withIndex().sumOf { (k, e) -> e shl (4 * k) }
        }

        private fun reverse(row: Int): Int = (0 until 4).sumOf { ((row ushr (4 * it)) and 15) shl (4 * (3 - it)) }

        private val right = IntArray(1 shl 16) { reverse(left[reverse(it)]) }

        private fun transpose(board: Long): Long {
            var out = 0L
            for (r in 0 until 4) {
                for (c in 0 until 4) out = out or (((board ushr (4 * (4 * r + c))) and 15L) shl (4 * (4 * c + r)))
            }
            return out
        }

        private fun rows(board: Long, table: IntArray): Long = (0 until 4).fold(0L) { out, r ->
            out or
                (table[((board ushr (16 * r)) and 0xFFFF).toInt()].toLong() shl (16 * r))
        }

        private fun push(board: Long, push: Push): Long = when (push) {
            Push.LEFT -> rows(board, left)
            Push.RIGHT -> rows(board, right)
            Push.UP -> transpose(rows(transpose(board), left))
            Push.DOWN -> transpose(rows(transpose(board), right))
        }
    }

    private companion object {
        /** N, the tiles at the start, the highest of them (PLANNING.md §4.10's table). */
        val PROBLEM_LEVELS = mapOf(
            Level.BASE to Triple(5, 7, 16),
            Level.INTERMEDIATE to Triple(7, 9, 32),
            Level.ADVANCED to Triple(9, 11, 32),
        )

        /** The tiles, the fewest pushes at the least. */
        val QUOTIENTS_LEVELS = mapOf(
            Level.BASE to (6 to 3),
            Level.INTERMEDIATE to (8 to 4),
            Level.ADVANCED to (10 to 6),
        )
    }
}
