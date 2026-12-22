package com.callbackdev.thatsthenumber.core.domain

import com.callbackdev.thatsthenumber.core.domain.daily.Puzzles
import com.callbackdev.thatsthenumber.core.domain.daily.Seeds
import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.slide.SlideOrders
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Puzzle
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.util.zip.CRC32

/**
 * What is fixed for good from 1.0.0, the first release (PLANNING.md §6.3): a puzzle of a day, or the
 * n-th free one, is the same on every phone and in every version. **From then a test here that fails
 * is a fault in the change that made it fail, never a value to write again.** Until then a rule or a
 * seed may still change, in the plan first, then in `tools/reference/games.py`, then here.
 *
 * This class pins what the engine's other tests take only in part: the Riddle's catalog for every
 * number, and the generators over ten years of days and a thousand free games. The rest is pinned
 * where it is tested, and what is said above holds there too: `SeededRandomTest` (the sequence, the
 * draw, the shuffle), `DailiesTest` (the first day, the seeds), `TargetPoolTest` (the base pool and its
 * two orders), `GuidedTest` (the guided puzzle), `SlideTest` (Make the 256's tiles), `SlideFilesTest`
 * (Slide's six files and their orders), `LatticeFilesTest` (the Lattice's seven).
 */
class ContractTest {
    private fun checksum(lines: List<String>): Long =
        CRC32().apply { update(lines.joinToString("\n").toByteArray(Charsets.US_ASCII)) }.value

    /** A puzzle on a line, as the reference writes it: "5 5 5 7 15 = 93", "50: even above:40 …". */
    private fun line(puzzle: Puzzle): String = when (puzzle) {
        is TargetPuzzle -> "${puzzle.numbers.joinToString(" ")} = ${puzzle.target}"
        is RiddlePuzzle -> "${puzzle.number}: ${writeClues(puzzle.clues)}"
    }

    @Test
    fun `the Riddle's catalog is the reference's, for every number of every level's range`() {
        for (level in Level.entries) {
            val rules = RiddleLevel.of(level)
            val lines = rules.range.map { "$it: ${writeClues(Clues.catalog(it, rules))}" }
            assertWithMessage("$level").that(checksum(lines)).isEqualTo(Reference.CATALOGS.getValue(level))
        }
    }

    @Test
    fun `ten years of days and a thousand free games of every generator are the reference's`() {
        for ((asked, expected) in Reference.GENERATED) {
            val (kind, level) = asked
            fun lines(mode: GameMode, count: Int) = (0L until count).map { line(Puzzles.of(kind, level, mode, it)) }
            assertWithMessage("$kind, $level, days").that(checksum(lines(GameMode.DAILY, Reference.GENERATED_DAYS)))
                .isEqualTo(expected.days)
            assertWithMessage("$kind, $level, free").that(checksum(lines(GameMode.FREE, Reference.GENERATED_FREE)))
                .isEqualTo(expected.free)
        }
        // Target's base level is not generated: its pool and its orders have their own checksums.
        assertThat(Reference.GENERATED.keys).containsExactlyElementsIn(
            GameKind.entries.flatMap { kind -> Level.entries.map { kind to it } } - (GameKind.TARGET to Level.BASE),
        )
    }

    @Test
    fun `no seed's base is another's, Slide's among them`() {
        val dailies = GameKind.entries.flatMap { kind ->
            listOf(GameMode.DAILY, GameMode.FREE).flatMap { mode -> Level.entries.map { Seeds.base(kind, mode, it) } }
        }
        val slides = listOf(SlideMode.PROBLEM, SlideMode.QUOTIENTS).flatMap { mode ->
            listOf(true, false).flatMap { daily -> Level.entries.map { SlideOrders.base(mode, daily, it) } }
        }
        assertThat(dailies + slides + SlideOrders.DAY_BASE).containsNoDuplicates()
    }
}
