package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.StatisticsRow.In
import com.callbackdev.thatsthenumber.core.model.StatisticsRow.NotFound
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.feature.progress.Scenes.TODAY
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The progress page's state from the counted games (PLANNING.md §4.8, §7.17): the streaks, a
 * game's statistics at the level chosen or the player's, the milestones reached or how near.
 */
class ProgressUiStateTest {
    @Test
    fun `the streaks are each game's running and longest`() {
        assertThat(Scenes.page().streaks).containsExactly(
            StreakUi(GameKind.TARGET, current = 9, longest = 13),
            StreakUi(GameKind.RIDDLE, current = 5, longest = 6),
        ).inOrder()
        // A day later with nothing won, the streaks still stand on yesterday; two days later, they end.
        val tomorrow = Scenes.page(today = TODAY.plusDays(1))
        assertThat(tomorrow.streaks.map { it.current }).containsExactly(9, 5).inOrder()
        val after = Scenes.page(today = TODAY.plusDays(2))
        assertThat(after.streaks.map { it.current }).containsExactly(0, 0).inOrder()
        assertThat(after.streaks.map { it.longest }).containsExactly(13, 6).inOrder()
    }

    @Test
    fun `the page opens on Target at the player's level, dailies and free games together`() {
        val page = Scenes.page()
        assertThat(page.game).isEqualTo(ProgressGame.TARGET)
        assertThat(page.shown.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(page.nothingPlayed).isFalse()
        val stats = page.daily.statistics
        assertThat(stats.played).isEqualTo(30)
        assertThat(stats.won).isEqualTo(28)
        assertThat(stats.dailies).isEqualTo(27)
        assertThat(stats.free).isEqualTo(3)
        assertThat(page.daily.bothModes).isTrue()
        assertThat(page.daily.share).isWithin(1e-9).of(28.0 / 30)
        assertThat(page.daily.rows).containsExactly(
            DistributionRowUi(In(3), 24, latest = true),
            DistributionRowUi(In(4), 4, latest = false),
            DistributionRowUi(NotFound, 2, latest = false),
        ).inOrder()
        assertThat(page.daily.longest).isEqualTo(24)
        assertThat(stats.withHelp).isEqualTo(2)
        // On 93 from 5, 5, 5, 7, 15 three steps is a shortest way, four is not.
        assertThat(stats.shortest).isEqualTo(24)
    }

    @Test
    fun `the Riddle's rows are its attempts, its latest lit, and one kind of game counts nothing apart`() {
        val page = Scenes.page(game = ProgressGame.RIDDLE)
        assertThat(page.daily.rows.map { it.row to it.count }).containsExactly(
            In(1) to 1,
            In(2) to 5,
            In(3) to 3,
            In(4) to 2,
            In(5) to 0,
            NotFound to 1,
        ).inOrder()
        assertThat(page.daily.rows.single { it.latest }.moves).isEqualTo(4)
        assertThat(page.daily.bothModes).isFalse()
        assertThat(page.daily.statistics.shortest).isEqualTo(0)
    }

    @Test
    fun `the level shown is the player's until one is chosen, and a level chosen stays as the game changes`() {
        val advanced = UserSettings(levels = mapOf(GameKind.TARGET to Level.ADVANCED, GameKind.RIDDLE to Level.BASE))
        assertThat(Scenes.page(settings = advanced).shown.level).isEqualTo(Level.ADVANCED)
        assertThat(Scenes.page(game = ProgressGame.RIDDLE, settings = advanced).shown.level).isEqualTo(Level.BASE)
        assertThat(Scenes.page(game = ProgressGame.RIDDLE, level = Level.ADVANCED, settings = advanced).shown.level)
            .isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `a level with nothing played has its rows, empty, and no share`() {
        val page = Scenes.page(level = Level.BASE)
        assertThat(page.shown.empty).isTrue()
        assertThat(page.daily.share).isNull()
        assertThat(page.daily.longest).isEqualTo(0)
        assertThat(page.daily.rows.map { it.row }).containsExactly(In(2), In(3), NotFound).inOrder()
        assertThat(page.daily.rows.none { it.latest || it.count > 0 }).isTrue()
        assertThat(page.nothingPlayed).isFalse()
    }

    @Test
    fun `the milestones are each reached on its day, or as near as the games bring them`() {
        val page = Scenes.page()
        assertThat(page.reached).isEqualTo(2)
        // The daily's five, Slide's six, the Lattice's three.
        assertThat(page.milestones.map { it.milestone }).containsExactlyElementsIn(Milestone.entries).inOrder()
        assertThat(page.milestones.takeLast(3).map { it.milestone }).containsExactlyElementsIn(Milestones.LATTICE)
        val byName = page.milestones.associateBy { it.milestone }
        assertThat(byName.getValue(Milestone.SEVEN_IN_A_ROW).reachedOn).isEqualTo(TODAY.minusDays(21))
        assertThat(byName.getValue(Milestone.BOTH_IN_A_DAY).reachedOn).isEqualTo(TODAY.minusDays(25))
        assertThat(byName.getValue(Milestone.WHOLE_DAY).nearness).isEqualTo(Nearness(2, 6))
        // 93 for every Target, twelve numbers for the Riddles.
        assertThat(byName.getValue(Milestone.NINETY_NUMBERS).nearness).isEqualTo(Nearness(13, 90))
        assertThat(byName.getValue(Milestone.SHORTEST_WAY).nearness).isEqualTo(Nearness(0, 1))
        assertThat(byName.getValue(Milestone.SHORTEST_WAY).reached).isFalse()
    }

    @Test
    fun `with nothing played the page says so, and no milestone is reached`() {
        val page = ProgressUiState.of(emptyList(), emptyList(), emptyList(), emptyMap(), UserSettings(), TODAY)
        assertThat(page.nothingPlayed).isTrue()
        assertThat(page.streaks.map { it.current to it.longest }).containsExactly(0 to 0, 0 to 0)
        assertThat(page.reached).isEqualTo(0)
        assertThat(page.milestones.map { it.nearness.count }.distinct()).containsExactly(0)
    }

    @Test
    fun `Slide opens on the classic, its games by their highest tile and its best score`() {
        val page = Scenes.slidePage()
        assertThat(page.game).isEqualTo(ProgressGame.SLIDE)
        val classic = page.slide
        assertThat(classic.mode).isEqualTo(SlideMode.CLASSIC)
        assertThat(classic.level).isNull()
        assertThat(classic.share).isNull()
        assertThat(classic.played).isEqualTo(8)
        assertThat(classic.records.classic.bestScore).isEqualTo(7156)
        assertThat(classic.records.classic.highest).isEqualTo(512)
        assertThat(classic.rows).containsExactly(
            SlideRowUi(SlideRow.Reached(128), 2, latest = false),
            SlideRowUi(SlideRow.Reached(256), 4, latest = true),
            SlideRowUi(SlideRow.Reached(512), 2, latest = false),
            SlideRowUi(SlideRow.Reached(1024), 0, latest = false),
            SlideRowUi(SlideRow.Reached(2048), 0, latest = false),
        ).inOrder()
        assertThat(classic.longest).isEqualTo(4)
    }

    @Test
    fun `Make the 256's days made and missed`() {
        val day = Scenes.slidePage(SlideMode.DAY).slide
        assertThat(day.share).isWithin(1e-9).of(8.0 / 12)
        assertThat(day.records.day.fewest).isEqualTo(158)
        assertThat(day.rows).containsExactly(
            SlideRowUi(SlideRow.Day(made = true), 8, latest = false),
            SlideRowUi(SlideRow.Day(made = false), 4, latest = true),
        ).inOrder()
    }

    @Test
    fun `Problems and Quotients at the player's level, by their moves over the fewest`() {
        val problems = Scenes.slidePage(SlideMode.PROBLEM).slide
        assertThat(problems.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(problems.puzzles?.won).isEqualTo(10)
        // The free one left is among the twelve, and in no row.
        assertThat(problems.played).isEqualTo(12)
        assertThat(problems.share).isWithin(1e-9).of(7.0 / 12)
        assertThat(problems.rows).containsExactly(
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.IN_FEWEST), 7, latest = false),
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.ONE_MORE), 3, latest = true),
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.WAY_SEEN), 1, latest = false),
        ).inOrder()
        val boards = Scenes.slidePage(SlideMode.QUOTIENTS).slide
        assertThat(boards.rows).containsExactly(
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.IN_FEWEST), 5, latest = true),
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.ONE_MORE), 3, latest = false),
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.TWO_OR_MORE), 1, latest = false),
            SlideRowUi(SlideRow.Puzzle(PuzzleRow.WAY_SEEN), 1, latest = false),
        ).inOrder()
    }

    @Test
    fun `Slide's level is its mode's own until one is chosen, and a mode without levels has none`() {
        val levels = UserSettings(slideLevels = mapOf(SlideMode.PROBLEM to Level.BASE))
        assertThat(Scenes.slidePage(SlideMode.PROBLEM, settings = levels).shown.level).isEqualTo(Level.BASE)
        assertThat(Scenes.slidePage(SlideMode.QUOTIENTS, settings = levels).shown.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(Scenes.slidePage(SlideMode.PROBLEM, Level.ADVANCED, levels).shown.level).isEqualTo(Level.ADVANCED)
        assertThat(Scenes.slidePage(SlideMode.DAY, Level.ADVANCED, levels).shown.level).isNull()
    }

    @Test
    fun `a mode with nothing played keeps its rows, empty`() {
        for (mode in SlideMode.entries) {
            val empty = Scenes.slidePage(mode, slides = emptyList())
            assertThat(empty.nothingPlayed).isFalse()
            assertThat(empty.shown.empty).isTrue()
            assertThat(empty.slide.share).isNull()
            assertThat(empty.slide.rows).isNotEmpty()
            assertThat(empty.slide.rows.none { it.latest || it.count > 0 }).isTrue()
        }
        // With Slide's games alone the page is not empty, on Target too.
        val alone = ProgressUiState.of(emptyList(), Scenes.slides, emptyList(), emptyMap(), UserSettings(), TODAY)
        assertThat(alone.nothingPlayed).isFalse()
        assertThat(alone.shown.empty).isTrue()
    }

    @Test
    fun `the Lattice has a row a number, each of its own grids, and no level`() {
        val page = Scenes.latticePage()
        assertThat(page.game).isEqualTo(ProgressGame.LATTICE)
        assertThat(page.shown.level).isNull()
        assertThat(page.shown.empty).isFalse()
        assertThat(page.lattice.records.solved).isEqualTo(31)
        assertThat(page.lattice.records.grids).isEqualTo(780)
        assertThat(page.lattice.records.withoutHelp).isEqualTo(24)
        assertThat(page.lattice.rows).containsExactly(
            LatticeRowUi(8, 9, 20, latest = false),
            LatticeRowUi(6, 4, 10, latest = false),
            LatticeRowUi(12, 12, 150, latest = true),
            LatticeRowUi(18, 4, 150, latest = false),
            LatticeRowUi(24, 1, 150, latest = false),
            LatticeRowUi(30, 0, 150, latest = false),
            LatticeRowUi(36, 1, 150, latest = false),
        ).inOrder()
        assertThat(page.lattice.rows.map { it.share }).containsExactly(
            0.45f,
            0.4f,
            0.08f,
            4 / 150f,
            1 / 150f,
            0f,
            1 / 150f,
        )
            .inOrder()
    }

    @Test
    fun `with no grid solved the Lattice keeps its rows, empty, and one alone fills the page`() {
        val none = Scenes.latticePage(lattices = emptyList())
        assertThat(none.shown.empty).isTrue()
        assertThat(none.nothingPlayed).isFalse()
        assertThat(none.lattice.rows).hasSize(7)
        assertThat(none.lattice.rows.none { it.latest || it.solved > 0 }).isTrue()
        val alone =
            ProgressUiState.of(emptyList(), emptyList(), Scenes.lattices.take(1), emptyMap(), UserSettings(), TODAY)
        assertThat(alone.nothingPlayed).isFalse()
        assertThat(alone.shown.empty).isTrue()
    }

    @Test
    fun `the Lattice's milestones are as near as its grids bring them`() {
        val near = Scenes.latticePage().milestones.associate { it.milestone to it.nearness }
        assertThat(near.getValue(Milestone.EVERY_SHAPE)).isEqualTo(Nearness(6, 7))
        // The 36 solved is not an advanced one.
        assertThat(near.getValue(Milestone.GREAT_LATTICE)).isEqualTo(Nearness(0, 1))
        assertThat(near.getValue(Milestone.HUNDRED_GRIDS)).isEqualTo(Nearness(31, 100))
        // Slide's and the daily's read none of them.
        assertThat(near - Milestones.LATTICE)
            .isEqualTo(Scenes.page().milestones.associate { it.milestone to it.nearness } - Milestones.LATTICE)
    }

    @Test
    fun `Slide's milestones are reached, or near in doublings`() {
        val page = Scenes.slidePage()
        assertThat(page.reached).isEqualTo(4)
        val byName = page.milestones.associateBy { it.milestone }
        assertThat(byName.getValue(Milestone.TILE_512).reached).isTrue()
        // 512 is nine doublings of the 1024's ten, and of the 2048's eleven.
        assertThat(byName.getValue(Milestone.TILE_1024).nearness).isEqualTo(Nearness(9, 10))
        assertThat(byName.getValue(Milestone.TILE_2048).nearness).isEqualTo(Nearness(9, 11))
        // Said as the tile they stand for; a milestone reached, and one that asks for no tile, say none.
        assertThat(byName.getValue(Milestone.TILE_1024).highestTile).isEqualTo(512)
        assertThat(byName.getValue(Milestone.TILE_2048).highestTile).isEqualTo(512)
        assertThat(byName.getValue(Milestone.TILE_512).highestTile).isNull()
        assertThat(byName.getValue(Milestone.NINETY_NUMBERS).highestTile).isNull()
        assertThat(Scenes.page().milestones.mapNotNull { it.highestTile }).isEmpty()
        assertThat(byName.getValue(Milestone.PERFECT_SHOT).nearness).isEqualTo(Nearness(0, 1))
        assertThat(byName.getValue(Milestone.CLEAN_SWEEP).nearness).isEqualTo(Nearness(0, 1))
    }
}
