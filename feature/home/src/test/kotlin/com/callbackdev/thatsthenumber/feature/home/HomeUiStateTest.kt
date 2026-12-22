package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.domain.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.home.Scenes.TODAY
import com.callbackdev.thatsthenumber.feature.home.Scenes.at
import com.callbackdev.thatsthenumber.feature.home.Scenes.game
import com.callbackdev.thatsthenumber.feature.home.Scenes.january
import com.callbackdev.thatsthenumber.feature.home.Scenes.state
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** The start page's state from what is kept (PLANNING.md §4.8, §4.13, §7.11, §7.12), with no database. */
class HomeUiStateTest {
    private fun HomeUiState.row(kind: GameKind): DayRowUi = checkNotNull(today).rows.single { it.kind == kind }

    @Test
    fun `today's rows are each game at the player's level, Target then the Riddle`() {
        val page = state()
        val today = checkNotNull(page.today)
        assertThat(today.number).isEqualTo(33)
        assertThat(today.rows.map { it.kind }).containsExactly(GameKind.TARGET, GameKind.RIDDLE).inOrder()
        assertThat(page.row(GameKind.TARGET)).isEqualTo(
            DayRowUi(GameKind.TARGET, Level.INTERMEDIATE, DayResult.WON, moves = 3, helped = true, today = true),
        )
        assertThat(page.row(GameKind.RIDDLE)).isEqualTo(
            DayRowUi(GameKind.RIDDLE, Level.INTERMEDIATE, DayResult.UNDER_WAY, moves = 2, attempts = 5, today = true),
        )
        // The thing to do today: the Riddle under way, taken up.
        assertThat(today.next?.kind).isEqualTo(GameKind.RIDDLE)
    }

    @Test
    fun `a row stands at the player's level, whatever the other levels did`() {
        // Target at Base: today's Intermediate won does not make the Base row found.
        val page = state(settings = at(GameKind.TARGET, Level.BASE))
        assertThat(page.row(GameKind.TARGET).level).isEqualTo(Level.BASE)
        assertThat(page.row(GameKind.TARGET).result).isEqualTo(DayResult.NOT_PLAYED)
        // A game under way comes first; with none, the first still to play.
        assertThat(page.today?.next?.kind).isEqualTo(GameKind.RIDDLE)
        val fresh =
            state(games = january.filter { it.state.setup.date != TODAY }, settings = at(GameKind.TARGET, Level.BASE))
        assertThat(fresh.today?.next).isEqualTo(fresh.row(GameKind.TARGET))
        assertThat(fresh.today?.next?.action).isEqualTo(DayAction.PLAY)
    }

    @Test
    fun `a game opened with no move is still to play, and a Target given up with none is lost`() {
        val games = january.filter { it.state.setup.date != TODAY } + listOf(
            game(GameKind.TARGET, TODAY, Outcome.LOST, steps = 0),
            game(GameKind.RIDDLE, TODAY, Outcome.OPENED),
        )
        val page = state(games = games)
        assertThat(page.row(GameKind.TARGET).result).isEqualTo(DayResult.LOST)
        assertThat(page.row(GameKind.RIDDLE).result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(page.today?.next?.kind).isEqualTo(GameKind.RIDDLE)
    }

    @Test
    fun `both over at the player's level, there is nothing more to do today`() {
        val games = january.filter { it.state.setup.date != TODAY } + listOf(
            game(GameKind.TARGET, TODAY, Outcome.WON),
            game(GameKind.RIDDLE, TODAY, Outcome.LOST),
        )
        val page = state(games = games)
        assertThat(page.today?.next).isNull()
        assertThat(checkNotNull(page.today).rows.map { it.action }).containsExactly(DayAction.SEE, DayAction.SEE)
    }

    @Test
    fun `the streaks run to today or yesterday, a day won at one level and lost at another counting`() {
        val page = state()
        // Target: the 12th to today. The Riddle: the 14th (won at Base) to yesterday, today under way.
        assertThat(page.streaks).containsExactly(8, 5).inOrder()
        assertThat(page.streakRunning).isTrue()
        // The Riddle's run is still to keep going today.
        assertThat(page.keepGoing).isTrue()
        val riddleWon = january.filter { it.state.setup.date != TODAY } + listOf(
            game(GameKind.TARGET, TODAY, Outcome.WON),
            game(GameKind.RIDDLE, TODAY, Outcome.WON, level = Level.ADVANCED),
        )
        val won = state(games = riddleWon)
        assertThat(won.streaks).containsExactly(8, 6).inOrder()
        assertThat(won.keepGoing).isFalse()
    }

    @Test
    fun `today ends a streak at once only when every level of today is lost`() {
        val before = january.filter { it.state.setup.date != TODAY }
        val two = before + Level.entries.take(2).map { game(GameKind.RIDDLE, TODAY, Outcome.LOST, level = it) }
        assertThat(state(games = two).streaks[1]).isEqualTo(5)
        val three = before + Level.entries.map { game(GameKind.RIDDLE, TODAY, Outcome.LOST, level = it) }
        assertThat(state(games = three).streaks[1]).isEqualTo(0)
        // No streak at all: the foot says how one begins.
        val none = state(games = emptyList())
        assertThat(none.streaks).containsExactly(0, 0).inOrder()
        assertThat(none.streakRunning).isFalse()
        assertThat(none.keepGoing).isFalse()
    }

    @Test
    fun `the month counts both games, each day its best level, and what was caught up later`() {
        val month = state().month
        assertThat(month.month).isEqualTo(YearMonth.of(2027, 1))
        assertThat(month.won).isEqualTo(23)
        assertThat(month.lost).isEqualTo(2)
        assertThat(month.caughtUp).isEqualTo(2)
        val seventh = month.days.single { it.date == LocalDate.of(2027, 1, 7) }
        assertThat(seventh.games.map { it.result }).containsExactly(DayResult.WON, DayResult.LOST).inOrder()
        assertThat(seventh.games.map { it.caughtUp }).containsExactly(true, true)
        val fourteenth = month.days.single { it.date == LocalDate.of(2027, 1, 14) }
        assertThat(fourteenth.games[1].result).isEqualTo(DayResult.WON)
        assertThat(month.days.single { it.date == TODAY }.place).isEqualTo(DayPlace.TODAY)
        assertThat(month.days.last().place).isEqualTo(DayPlace.AHEAD)
    }

    @Test
    fun `a day opened has its two rows at the player's level, each with what a touch does`() {
        val opened = checkNotNull(state(opened = LocalDate.of(2027, 1, 7)).opened)
        assertThat(opened.number).isEqualTo(21)
        assertThat(opened.rows.map { it.result }).containsExactly(DayResult.WON, DayResult.LOST).inOrder()
        assertThat(opened.rows.map { it.caughtUp }).containsExactly(true, true)
        assertThat(opened.rows.map { it.action }).containsExactly(DayAction.SEE, DayAction.SEE)
        assertThat(opened.rows.none { it.today }).isTrue()
        // The 14th at the Riddle's intermediate level was lost, though the day was won at Base.
        val fourteenth = checkNotNull(state(opened = LocalDate.of(2027, 1, 14)).opened)
        assertThat(fourteenth.rows[1].result).isEqualTo(DayResult.LOST)
        assertThat(fourteenth.rows[1].caughtUp).isFalse()
        // A day not played is to play from the archive; a day under way is taken up.
        assertThat(checkNotNull(state(opened = LocalDate.of(2027, 1, 9)).opened).rows.map { it.action })
            .containsExactly(DayAction.PLAY, DayAction.TAKE_UP)
            .inOrder()
    }

    @Test
    fun `only a playable day of the month shown is opened`() {
        assertThat(state(opened = LocalDate.of(2027, 1, 20)).opened).isNull()
        assertThat(state(opened = LocalDate.of(2026, 12, 20)).opened).isNull()
        val december = state(month = YearMonth.of(2026, 12), opened = LocalDate.of(2026, 12, 20))
        assertThat(december.opened?.number).isEqualTo(3)
        assertThat(state(month = YearMonth.of(2026, 12), opened = LocalDate.of(2026, 12, 17)).opened).isNull()
    }

    @Test
    fun `the day before the first daily has no card, and shows the first month`() {
        val page = state(date = Scenes.FIRST.minusDays(1), games = emptyList())
        assertThat(page.today).isNull()
        assertThat(page.month.month).isEqualTo(YearMonth.of(2026, 12))
        assertThat(page.month.days.none { it.playable }).isTrue()
    }

    @Test
    fun `free play shows first the game under way, else the one played last, else Target`() {
        assertThat(state().free.first).isEqualTo(GameKind.TARGET)
        assertThat(state(latestFree = GameKind.RIDDLE).free.first).isEqualTo(GameKind.RIDDLE)
        val riddle = Scenes.free(GameKind.RIDDLE, Level.BASE, moves = 2)
        val target = Scenes.free(GameKind.TARGET, Level.ADVANCED, moves = 1)
        val page = state(free = mapOf(GameKind.RIDDLE to riddle), latestFree = GameKind.TARGET)
        assertThat(page.free.first).isEqualTo(GameKind.RIDDLE)
        assertThat(page.free.underWay).containsExactly(GameKind.RIDDLE, FreeUnderWayUi(Level.BASE, 2, 5))
        val both = state(free = mapOf(GameKind.RIDDLE to riddle, GameKind.TARGET to target))
        assertThat(both.free.first).isEqualTo(GameKind.TARGET)
        assertThat(both.free.underWay.getValue(GameKind.TARGET)).isEqualTo(FreeUnderWayUi(Level.ADVANCED, 1))
    }

    @Test
    fun `a free game with no move is not under way, and the levels are the settings'`() {
        val untried = Scenes.free(GameKind.TARGET, Level.BASE, moves = 0)
        val page = state(free = mapOf(GameKind.TARGET to untried), settings = at(GameKind.RIDDLE, Level.ADVANCED))
        assertThat(page.free.underWay).isEmpty()
        assertThat(page.free.level(GameKind.TARGET)).isEqualTo(Level.INTERMEDIATE)
        assertThat(page.free.level(GameKind.RIDDLE)).isEqualTo(Level.ADVANCED)
        // The day's row follows the same level (Open 37).
        assertThat(page.row(GameKind.RIDDLE).level).isEqualTo(Level.ADVANCED)
    }

    @Test
    fun `the Notebook's card is drawn only once a number is in it, with the number met last`() {
        assertThat(state().notebook).isNull()
        assertThat(state(notebook = Notebook.of(emptyList())).notebook).isNull()
        val notebook = Scenes.notebook()
        val card = checkNotNull(state(notebook = notebook).notebook)
        assertThat(card.size).isEqualTo(notebook.size)
        assertThat(card.latest).isEqualTo(notebook.latest)
        // The last game over is today's Target, won with help.
        val today = january.single { it.state.setup.date == TODAY && it.state.setup.kind == GameKind.TARGET }
        assertThat(card.latest).isEqualTo((today.state as TargetState).puzzle.target)
        assertThat(card.standing).isEqualTo(notebook.entries.getValue(card.latest).standing)
    }

    @Test
    fun `Slide's row counts the day's puzzles over, and before the first daily has no count`() {
        assertThat(state().slide).isEqualTo(SlideRowUi(over = 0, of = 7))
        // Make the 256 under way is not over; a way seen is.
        assertThat(state(slides = Scenes.slides()).slide).isEqualTo(SlideRowUi(over = 3, of = 7))
        assertThat(state(slides = Scenes.wholeDay()).slide).isEqualTo(SlideRowUi(over = 7, of = 7))
        assertThat(state(date = Scenes.FIRST.minusDays(1), games = emptyList()).slide).isNull()
    }

    @Test
    fun `the Lattice's row counts the grids solved, and says one under way only once it has a move`() {
        assertThat(state().lattice).isEqualTo(LatticeRowUi(0, 780, underWay = false))
        // The scene's last grid was opened, and never played.
        assertThat(state(ladder = Scenes.ladder(31)).lattice).isEqualTo(LatticeRowUi(31, 780, underWay = false))
        assertThat(state(ladder = Scenes.ladder(1, underWay = true)).lattice)
            .isEqualTo(LatticeRowUi(1, 780, underWay = true))
        val whole = LatticeLadder.NUMBERS.flatMap { number ->
            LatticeLadder.levels(number).flatMap { level ->
                List(LatticeLadder.grids(number, level)) { Triple(number, level, it) }
            }
        }.mapIndexed { i, (number, level, place) ->
            LatticeStanding(i + 1L, number, level, place, 0, LatticeStatus.SOLVED, i + 1L)
        }
        assertThat(state(ladder = whole).lattice).isEqualTo(LatticeRowUi(780, 780, underWay = false))
    }
}
