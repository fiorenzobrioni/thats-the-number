package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.model.ClassicRecords
import com.callbackdev.thatsthenumber.core.model.DayRecords
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.PuzzleRecords
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideMode.CLASSIC
import com.callbackdev.thatsthenumber.core.model.SlideMode.DAY
import com.callbackdev.thatsthenumber.core.model.SlideMode.PROBLEM
import com.callbackdev.thatsthenumber.core.model.SlideMode.QUOTIENTS
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideRecords
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.SlideStatus.ENDED
import com.callbackdev.thatsthenumber.core.model.SlideStatus.LOST
import com.callbackdev.thatsthenumber.core.model.SlideStatus.WON
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/** Slide's records and milestones (PLANNING.md §4.8, §4.10, §4.12's «Slide's records and milestones»). */
class SlideRecordsTest {
    private val first: LocalDate = LocalDate.of(2026, 12, 18)
    private var ids = 0L

    private fun record(
        mode: SlideMode,
        status: SlideStatus,
        level: Level? = if (mode == PROBLEM || mode == QUOTIENTS) ADVANCED else null,
        moves: Int = 5,
        fewest: Int? = if (level != null) 5 else null,
        top: Int = 64,
        score: Int = 500,
        date: LocalDate? = if (mode == CLASSIC) null else first,
        left: Boolean = false,
    ) = SlideRecord(
        id = ++ids,
        mode = mode,
        level = level,
        date = date,
        startedOn = date ?: first,
        status = status,
        left = left,
        moves = moves,
        fewest = fewest,
        score = score,
        top = top,
        finishedAt = ids * 1000,
    )

    private fun near(slides: List<SlideRecord>, milestone: Milestone) =
        Milestones.nearness(emptyList(), slides, emptyList(), milestone)

    @Test
    fun `a counted game is over, and its mode says its level, its date and its end`() {
        assertThrows(IllegalArgumentException::class.java) { record(CLASSIC, SlideStatus.PLAYING) }
        assertThrows(IllegalArgumentException::class.java) { record(CLASSIC, WON) }
        assertThrows(IllegalArgumentException::class.java) { record(DAY, ENDED) }
        assertThrows(IllegalArgumentException::class.java) { record(DAY, WON, date = null) }
        assertThrows(IllegalArgumentException::class.java) { record(PROBLEM, WON, level = null, fewest = null) }
        assertThrows(IllegalArgumentException::class.java) { record(PROBLEM, LOST, left = true) }
        assertThat(record(PROBLEM, LOST, left = true, date = null).waySeen).isFalse()
        assertThat(record(PROBLEM, LOST).waySeen).isTrue()
    }

    @Test
    fun `nothing played makes empty records, every row and level there`() {
        val records = SlideRecords.of(emptyList())
        assertThat(records.classic).isEqualTo(
            ClassicRecords(0, null, null, ClassicRecords.REACHED.map { it to 0 }, latest = null),
        )
        assertThat(records.day).isEqualTo(DayRecords(0, 0, 0, null, null))
        assertThat(records.problems.keys).containsExactlyElementsIn(Level.entries)
        assertThat(records.quotients.getValue(INTERMEDIATE)).isEqualTo(
            PuzzleRecords(0, 0, 0, 0, 0, 0, 0, latest = null),
        )
    }

    @Test
    fun `the classic's best, highest and games by the tile they reached`() {
        val games = listOf(64, 128, 256, 256, 512, 4096).mapIndexed { k, top ->
            record(CLASSIC, ENDED, top = top, score = 1000 * (k + 1))
        }
        val classic = SlideRecords.of(games).classic
        assertThat(classic.games).isEqualTo(6)
        assertThat(classic.bestScore).isEqualTo(6000)
        assertThat(classic.highest).isEqualTo(4096)
        assertThat(classic.reached).containsExactly(128 to 2, 256 to 2, 512 to 1, 1024 to 0, 2048 to 1).inOrder()
        assertThat(classic.latest).isEqualTo(2048)
        // The latest is the one ended last, wherever it stands in the list.
        assertThat(SlideRecords.of(games.dropLast(1).reversed()).classic.latest).isEqualTo(512)
        assertThat(SlideRecords.of(games.take(1)).classic.latest).isEqualTo(128)
    }

    @Test
    fun `Make the 256's days made and missed, its fewest moves and its latest`() {
        val made = record(DAY, WON, moves = 190, top = 256)
        val fewer = record(DAY, WON, moves = 170, top = 256, date = first.plusDays(1))
        val missed = record(DAY, LOST, moves = 120, top = 128, date = first.plusDays(2))
        val day = SlideRecords.of(listOf(made, missed, fewer)).day
        assertThat(day).isEqualTo(DayRecords(played = 3, made = 2, missed = 1, fewest = 170, latest = missed))
    }

    @Test
    fun `a level's games won in the fewest, one more, two or more, the ways seen and the ones left`() {
        val games = listOf(
            record(PROBLEM, WON, moves = 9, fewest = 9),
            record(PROBLEM, WON, moves = 10, fewest = 9),
            record(PROBLEM, LOST, moves = 10, fewest = 9),
            record(PROBLEM, LOST, moves = 2, fewest = 9, date = null, left = true),
            record(PROBLEM, WON, level = INTERMEDIATE, moves = 7, fewest = 7),
            record(QUOTIENTS, WON, moves = 6, fewest = 6),
            record(QUOTIENTS, WON, moves = 9, fewest = 6),
            record(QUOTIENTS, WON, moves = 7, fewest = 6),
        )
        val records = SlideRecords.of(games)
        assertThat(records.problems.getValue(ADVANCED))
            .isEqualTo(PuzzleRecords(4, 2, 1, 1, 0, 1, 1, latest = null))
        assertThat(records.problems.getValue(INTERMEDIATE))
            .isEqualTo(PuzzleRecords(1, 1, 1, 0, 0, 0, 0, latest = PuzzleRow.IN_FEWEST))
        assertThat(records.quotients.getValue(ADVANCED))
            .isEqualTo(PuzzleRecords(3, 3, 1, 1, 1, 0, 0, latest = PuzzleRow.ONE_MORE))
        // A free one left is played, in no row, and lights none when it is the latest.
        val seen = SlideRecords.of(games.take(3)).problems.getValue(ADVANCED)
        assertThat(seen.latest).isEqualTo(PuzzleRow.WAY_SEEN)
        assertThat(PuzzleRow.entries.map(seen::count)).containsExactly(1, 1, 0, 1).inOrder()
    }

    @Test
    fun `Slide's six read Slide's games alone, after the daily's five`() {
        assertThat(Milestones.SLIDE).containsExactly(
            Milestone.TILE_256,
            Milestone.TILE_512,
            Milestone.TILE_1024,
            Milestone.TILE_2048,
            Milestone.PERFECT_SHOT,
            Milestone.CLEAN_SWEEP,
        )
        assertThat(Milestone.entries.drop(5).take(6)).containsExactlyElementsIn(Milestones.SLIDE).inOrder()
        val everything = listOf(record(CLASSIC, ENDED, top = 4096), record(PROBLEM, WON, moves = 9, fewest = 9))
        assertThat(
            Milestones.reached(emptyList(), everything, emptyList()),
        ).containsExactlyElementsIn(Milestones.SLIDE - Milestone.CLEAN_SWEEP)
    }

    @Test
    fun `the first 256 by Make the 256 and by the classic, never by a Problem whose goal is 256`() {
        assertThat(near(listOf(record(CLASSIC, ENDED, top = 128)), Milestone.TILE_256)).isEqualTo(Nearness(7, 8))
        assertThat(near(listOf(record(PROBLEM, WON, top = 256)), Milestone.TILE_256)).isEqualTo(Nearness(0, 8))
        assertThat(near(listOf(record(DAY, WON, top = 256)), Milestone.TILE_256).reached).isTrue()
        assertThat(near(listOf(record(CLASSIC, ENDED, top = 256)), Milestone.TILE_256).reached).isTrue()
        assertThat(near(listOf(record(CLASSIC, ENDED, top = 256)), Milestone.TILE_512)).isEqualTo(Nearness(8, 9))
    }

    @Test
    fun `the first 2048 with the three before it reached, and all four by one game`() {
        val before = listOf(record(CLASSIC, ENDED, top = 1024))
        val unlocked = Milestones.newlyReached(emptyList(), before, emptyList(), emptySet())
        assertThat(unlocked).containsExactly(Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024)
        val summit = before + record(CLASSIC, ENDED, top = 2048)
        assertThat(
            Milestones.newlyReached(emptyList(), summit, emptyList(), unlocked),
        ).containsExactly(Milestone.TILE_2048)
        val past = listOf(record(CLASSIC, ENDED, top = 4096))
        assertThat(Milestones.newlyReached(emptyList(), past, emptyList(), emptySet()))
            .containsExactly(Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024, Milestone.TILE_2048)
        assertThat(near(past, Milestone.TILE_2048)).isEqualTo(Nearness(11, 11))
    }

    @Test
    fun `a classic under way has made every tile up to its highest`() {
        assertThat(Milestones.tilesMade(128)).isEmpty()
        assertThat(Milestones.tilesMade(256)).containsExactly(Milestone.TILE_256)
        assertThat(Milestones.tilesMade(1024))
            .containsExactly(Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024)
        assertThat(Milestones.tilesMade(4096)).isEqualTo(Milestones.TILES.keys)
    }

    @Test
    fun `a tile unlocked by a classic under way brings the next ones nearer`() {
        val ended = listOf(record(CLASSIC, ENDED, top = 128))
        val near = Milestones.nearness(emptyList(), ended, emptyList(), setOf(Milestone.TILE_256, Milestone.TILE_512))
        assertThat(near.getValue(Milestone.TILE_256)).isEqualTo(Nearness(8, 8))
        assertThat(near.getValue(Milestone.TILE_512)).isEqualTo(Nearness(9, 9))
        assertThat(near.getValue(Milestone.TILE_1024)).isEqualTo(Nearness(9, 10))
        assertThat(near.getValue(Milestone.TILE_2048)).isEqualTo(Nearness(9, 11))
        assertThat(near.getValue(Milestone.PERFECT_SHOT)).isEqualTo(Nearness(0, 1))
        // Without it, the counted games alone.
        assertThat(
            Milestones.nearness(emptyList(), ended, emptyList()).getValue(Milestone.TILE_1024),
        ).isEqualTo(Nearness(7, 10))
    }

    @Test
    fun `Perfect shot only at the advanced level in the fewest, Clean sweep only in the fewest`() {
        assertThat(Milestones.reached(emptyList(), listOf(record(PROBLEM, WON, level = INTERMEDIATE)), emptyList()))
            .doesNotContain(Milestone.PERFECT_SHOT)
        assertThat(Milestones.reached(emptyList(), listOf(record(PROBLEM, WON, moves = 10, fewest = 9)), emptyList()))
            .doesNotContain(Milestone.PERFECT_SHOT)
        assertThat(Milestones.reached(emptyList(), listOf(record(PROBLEM, LOST, moves = 9, fewest = 9)), emptyList()))
            .doesNotContain(Milestone.PERFECT_SHOT)
        assertThat(Milestones.reached(emptyList(), listOf(record(PROBLEM, WON, moves = 9, fewest = 9)), emptyList()))
            .containsExactly(Milestone.PERFECT_SHOT)
        assertThat(Milestones.reached(emptyList(), listOf(record(QUOTIENTS, WON, moves = 7, fewest = 6)), emptyList()))
            .doesNotContain(Milestone.CLEAN_SWEEP)
        assertThat(Milestones.reached(emptyList(), listOf(record(QUOTIENTS, WON, moves = 6, fewest = 6)), emptyList()))
            .containsExactly(Milestone.CLEAN_SWEEP)
    }
}
