package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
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
        val tomorrow = ProgressUiState.of(Scenes.month, Scenes.unlocked, Scenes.settings, TODAY.plusDays(1))
        assertThat(tomorrow.streaks.map { it.current }).containsExactly(9, 5).inOrder()
        val after = ProgressUiState.of(Scenes.month, Scenes.unlocked, Scenes.settings, TODAY.plusDays(2))
        assertThat(after.streaks.map { it.current }).containsExactly(0, 0).inOrder()
        assertThat(after.streaks.map { it.longest }).containsExactly(13, 6).inOrder()
    }

    @Test
    fun `the page opens on Target at the player's level, dailies and free games together`() {
        val page = Scenes.page()
        assertThat(page.kind).isEqualTo(GameKind.TARGET)
        assertThat(page.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(page.nothingPlayed).isFalse()
        val stats = page.statistics
        assertThat(stats.played).isEqualTo(30)
        assertThat(stats.won).isEqualTo(28)
        assertThat(stats.dailies).isEqualTo(27)
        assertThat(stats.free).isEqualTo(3)
        assertThat(page.bothModes).isTrue()
        assertThat(page.share).isWithin(1e-9).of(28.0 / 30)
        assertThat(page.rows).containsExactly(
            DistributionRowUi(In(3), 24, latest = true),
            DistributionRowUi(In(4), 4, latest = false),
            DistributionRowUi(NotFound, 2, latest = false),
        ).inOrder()
        assertThat(page.longest).isEqualTo(24)
        assertThat(stats.withHelp).isEqualTo(2)
        // On 93 from 5, 5, 5, 7, 15 three steps is a shortest way, four is not.
        assertThat(stats.shortest).isEqualTo(24)
    }

    @Test
    fun `the Riddle's rows are its attempts, its latest lit, and one kind of game counts nothing apart`() {
        val page = Scenes.page(kind = GameKind.RIDDLE)
        assertThat(page.rows.map { it.row to it.count }).containsExactly(
            In(1) to 1,
            In(2) to 5,
            In(3) to 3,
            In(4) to 2,
            In(5) to 0,
            NotFound to 1,
        ).inOrder()
        assertThat(page.rows.single { it.latest }.moves).isEqualTo(4)
        assertThat(page.bothModes).isFalse()
        assertThat(page.statistics.shortest).isEqualTo(0)
    }

    @Test
    fun `the level shown is the player's until one is chosen, and a level chosen stays as the game changes`() {
        val advanced = UserSettings(levels = mapOf(GameKind.TARGET to Level.ADVANCED, GameKind.RIDDLE to Level.BASE))
        assertThat(Scenes.page(settings = advanced).level).isEqualTo(Level.ADVANCED)
        assertThat(Scenes.page(kind = GameKind.RIDDLE, settings = advanced).level).isEqualTo(Level.BASE)
        assertThat(Scenes.page(kind = GameKind.RIDDLE, level = Level.ADVANCED, settings = advanced).level)
            .isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `a level with nothing played has its rows, empty, and no share`() {
        val page = Scenes.page(level = Level.BASE)
        assertThat(page.levelEmpty).isTrue()
        assertThat(page.share).isNull()
        assertThat(page.longest).isEqualTo(0)
        assertThat(page.rows.map { it.row }).containsExactly(In(2), In(3), NotFound).inOrder()
        assertThat(page.rows.none { it.latest || it.count > 0 }).isTrue()
        assertThat(page.nothingPlayed).isFalse()
    }

    @Test
    fun `the milestones are each reached on its day, or as near as the games bring them`() {
        val page = Scenes.page()
        assertThat(page.reached).isEqualTo(2)
        // The daily's five; Slide's six join the page with Slide's statistics (PLANNING.md §7.17).
        assertThat(page.milestones.map { it.milestone })
            .containsExactlyElementsIn(Milestone.entries - Milestones.SLIDE).inOrder()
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
        val page = ProgressUiState.of(emptyList(), emptyMap(), UserSettings(), TODAY)
        assertThat(page.nothingPlayed).isTrue()
        assertThat(page.streaks.map { it.current to it.longest }).containsExactly(0 to 0, 0 to 0)
        assertThat(page.reached).isEqualTo(0)
        assertThat(page.milestones.map { it.nearness.count }).containsExactly(0, 0, 0, 0, 0)
    }
}
