package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The names things have on disk are a contract (PLANNING.md §5): every one is pinned here as it is
 * written in a phone's database and settings file. A test that fails here is not corrected to
 * pass: a name already given stays, and a new value takes a new one.
 */
class StoredTest {
    @Test
    fun `every milestone by the name it is stored and copied under`() {
        assertThat(Milestone.entries.associateWith { Stored.of(it) }).containsExactly(
            Milestone.SEVEN_IN_A_ROW,
            "seven_in_a_row",
            Milestone.BOTH_IN_A_DAY,
            "both_in_a_day",
            Milestone.WHOLE_DAY,
            "whole_day",
            Milestone.NINETY_NUMBERS,
            "ninety_numbers",
            Milestone.SHORTEST_WAY,
            "shortest_way",
            Milestone.TILE_256,
            "tile_256",
            Milestone.TILE_512,
            "tile_512",
            Milestone.TILE_1024,
            "tile_1024",
            Milestone.TILE_2048,
            "tile_2048",
            Milestone.PERFECT_SHOT,
            "perfect_shot",
            Milestone.CLEAN_SWEEP,
            "clean_sweep",
            Milestone.EVERY_SHAPE,
            "every_shape",
            Milestone.GREAT_LATTICE,
            "great_lattice",
            Milestone.HUNDRED_GRIDS,
            "hundred_grids",
        )
        for (milestone in Milestone.entries) assertThat(Stored.milestone(Stored.of(milestone))).isEqualTo(milestone)
        assertThrows(IllegalStateException::class.java) { Stored.milestone("a_hundred_numbers") }
    }

    @Test
    fun `every kind, mode, status and operation by the name it is stored under`() {
        assertThat(GameKind.entries.associateWith { Stored.of(it) })
            .containsExactly(GameKind.TARGET, "target", GameKind.RIDDLE, "riddle")
        assertThat(GameMode.entries.associateWith { Stored.of(it) })
            .containsExactly(GameMode.DAILY, "daily", GameMode.FREE, "free", GameMode.GUIDED, "guided")
        assertThat(GameStatus.entries.associateWith { Stored.of(it) }).containsExactly(
            GameStatus.PLAYING,
            "playing",
            GameStatus.WON,
            "won",
            GameStatus.LOST,
            "lost",
        )
        assertThat(Operation.entries.associateWith { Stored.of(it) }).containsExactly(
            Operation.PLUS,
            "+",
            Operation.MINUS,
            "-",
            Operation.TIMES,
            "*",
            Operation.DIVIDED,
            "/",
        )
    }

    @Test
    fun `Slide's modes and statuses by the names they are stored under, its levels, its pushes`() {
        assertThat(SlideMode.entries.associateWith { Stored.of(it) }).containsExactly(
            SlideMode.CLASSIC,
            "classic",
            SlideMode.DAY,
            "day",
            SlideMode.PROBLEM,
            "problem",
            SlideMode.QUOTIENTS,
            "quotients",
        )
        assertThat(SlideStatus.entries.associateWith { Stored.of(it) }).containsExactly(
            SlideStatus.PLAYING,
            "playing",
            SlideStatus.WON,
            "won",
            SlideStatus.LOST,
            "lost",
            SlideStatus.ENDED,
            "ended",
        )
        for (mode in SlideMode.entries) assertThat(Stored.slideMode(Stored.of(mode))).isEqualTo(mode)
        for (status in SlideStatus.entries) assertThat(Stored.slideStatus(Stored.of(status))).isEqualTo(status)
        // No level is 0, so that a day's index holds; a level is a game's.
        assertThat(Stored.slideLevel(null)).isEqualTo(0)
        assertThat(Stored.slideLevel(0)).isNull()
        for (level in Level.entries) {
            assertThat(Stored.slideLevel(level)).isEqualTo(Stored.of(level))
            assertThat(Stored.slideLevel(Stored.of(level))).isEqualTo(level)
        }
        assertThat(Push.entries.associateWith { Stored.pushes(listOf(it)) })
            .containsExactly(Push.LEFT, "l", Push.UP, "u", Push.RIGHT, "r", Push.DOWN, "d")
        assertThat(Stored.pushes("lurdl")).isEqualTo(Push.entries + Push.LEFT)
        assertThat(Stored.pushes("")).isEmpty()

        assertThrows(IllegalStateException::class.java) { Stored.slideMode("signs") }
        assertThrows(IllegalStateException::class.java) { Stored.slideStatus("blocked") }
        assertThrows(IllegalStateException::class.java) { Stored.slideLevel(4) }
        assertThrows(IllegalStateException::class.java) { Stored.pushes("lL") }
    }

    @Test
    fun `Slide's two levels under their own keys, and none for the modes that have no level`() {
        assertThat(SlideMode.entries.filter { it.leveled }.associateWith { Stored.levelKey(it) }).containsExactly(
            SlideMode.PROBLEM,
            "level_slide_problems",
            SlideMode.QUOTIENTS,
            "level_slide_quotients",
        )
        assertThat(Stored.choice(SlideMode.PROBLEM)).isEqualTo("slide_problems")
        assertThat(Stored.choice(SlideMode.QUOTIENTS)).isEqualTo("slide_quotients")
        assertThrows(IllegalArgumentException::class.java) { Stored.levelKey(SlideMode.CLASSIC) }
        assertThrows(IllegalArgumentException::class.java) { Stored.levelKey(SlideMode.DAY) }
    }

    @Test
    fun `the Lattice's statuses and its notes by the names they are stored under`() {
        assertThat(LatticeStatus.entries.associateWith { Stored.of(it) })
            .containsExactly(LatticeStatus.PLAYING, "playing", LatticeStatus.SOLVED, "solved")
        assertThat(LatticeNotes.entries.associateWith { Stored.of(it) })
            .containsExactly(LatticeNotes.HAND, "hand", LatticeNotes.APP, "app")
        for (status in LatticeStatus.entries) assertThat(Stored.latticeStatus(Stored.of(status))).isEqualTo(status)
        for (notes in LatticeNotes.entries) assertThat(Stored.latticeNotes(Stored.of(notes))).isEqualTo(notes)
        assertThrows(IllegalStateException::class.java) { Stored.latticeStatus("won") }
        assertThat(Stored.latticeNotes("HAND")).isNull()
    }

    @Test
    fun `a grid is kept a digit a cell, its given cells with a space between`() {
        // 36 has nine divisors, the most a digit has to say: 1, 2, 3, 4, 6, 9, 12, 18, 36.
        assertThat(Stored.solution(36, listOf(1, 2, 3, 4, 6, 9, 12, 18, 36))).isEqualTo("012345678")
        assertThat(Stored.solution(36, "80")).containsExactly(36, 1).inOrder()
        for (broken in listOf("9", "/", "a", "1 2")) {
            assertThrows(IllegalStateException::class.java) { Stored.solution(36, broken) }
        }
        assertThat(Stored.given(setOf(31, 4, 14))).isEqualTo("4 14 31")
        assertThat(Stored.given(emptySet())).isEmpty()
        assertThat(Stored.given("4 14 31")).containsExactly(4, 14, 31)
        assertThat(Stored.given("")).isEmpty()
        assertThrows(IllegalStateException::class.java) { Stored.given("4  14") }
    }

    @Test
    fun `the Lattice's moves are kept four characters each - what, the row, the column, the divisor's place`() {
        // On 12, six by six: 1, 2, 3, 4, 6, 12.
        val moves = listOf(
            LatticeMove.Put(0, 12),
            LatticeMove.Clear(7),
            LatticeMove.Note(17, 1),
            LatticeMove.Strike(30, 6),
        )
        assertThat(Stored.latticeMoves(12, moves)).isEqualTo("p005c110n250s504")
        assertThat(Stored.latticeMoves(12, "p005c110n250s504")).isEqualTo(moves)
        // The last cell and the last divisor of the largest grid.
        assertThat(Stored.latticeMoves(36, listOf(LatticeMove.Put(80, 36)))).isEqualTo("p888")
        assertThat(Stored.latticeMoves(36, "p888")).containsExactly(LatticeMove.Put(80, 36))
        assertThat(Stored.latticeMoves(12, "")).isEmpty()
        for (broken in listOf("p00", "p0050", "x005", "P005", "p605", "p065", "p006", "c111", "p 05", "p0-5")) {
            assertThrows(broken, IllegalStateException::class.java) { Stored.latticeMoves(12, broken) }
        }
    }

    @Test
    fun `every setting by the name it is stored under`() {
        assertThat(ThemeMode.entries.associateWith { Stored.of(it) }).containsExactly(
            ThemeMode.SYSTEM,
            "system",
            ThemeMode.LIGHT,
            "light",
            ThemeMode.DARK,
            "dark",
        )
        assertThat(AppPalette.entries.associateWith { Stored.of(it) }).containsExactly(
            AppPalette.PAPER,
            "paper",
            AppPalette.VIVID,
            "vivid",
        )
        assertThat(AppFont.entries.associateWith { Stored.of(it) }).containsExactly(
            AppFont.GOOGLE_SANS,
            "google_sans",
            AppFont.INTER,
            "inter",
            AppFont.SYSTEM,
            "system",
        )
        assertThat(Motion.entries.associateWith { Stored.of(it) }).containsExactly(
            Motion.SYSTEM,
            "system",
            Motion.LESS,
            "less",
            Motion.FULL,
            "full",
        )
    }

    @Test
    fun `a level is 1, 2 or 3 in the database, and its name in the settings, under a key a game`() {
        assertThat(Level.entries.associateWith { Stored.of(it) })
            .containsExactly(Level.BASE, 1, Level.INTERMEDIATE, 2, Level.ADVANCED, 3)
        assertThat(Level.entries.associateWith { Stored.setting(it) })
            .containsExactly(Level.BASE, "base", Level.INTERMEDIATE, "intermediate", Level.ADVANCED, "advanced")
        assertThat(GameKind.entries.associateWith { Stored.levelKey(it) })
            .containsExactly(GameKind.TARGET, "level_target", GameKind.RIDDLE, "level_riddle")
        for (level in Level.entries) {
            assertThat(Stored.level(Stored.of(level))).isEqualTo(level)
            assertThat(Stored.levelSetting(Stored.setting(level))).isEqualTo(level)
        }
        assertThrows(IllegalStateException::class.java) { Stored.level(0) }
        assertThrows(IllegalStateException::class.java) { Stored.level(4) }
        assertThat(Stored.levelSetting("BASE")).isNull()
        assertThat(Stored.levelSetting("expert")).isNull()
    }

    @Test
    fun `every name is read back as what it was written for`() {
        for (kind in GameKind.entries) assertThat(Stored.kind(Stored.of(kind))).isEqualTo(kind)
        for (mode in GameMode.entries) assertThat(Stored.mode(Stored.of(mode))).isEqualTo(mode)
        for (status in GameStatus.entries) assertThat(Stored.status(Stored.of(status))).isEqualTo(status)
        for (operation in Operation.entries) assertThat(Stored.operation(Stored.of(operation))).isEqualTo(operation)
        for (mode in ThemeMode.entries) assertThat(Stored.themeMode(Stored.of(mode))).isEqualTo(mode)
        for (palette in AppPalette.entries) assertThat(Stored.palette(Stored.of(palette))).isEqualTo(palette)
        for (font in AppFont.entries) assertThat(Stored.font(Stored.of(font))).isEqualTo(font)
        for (motion in Motion.entries) assertThat(Stored.motion(Stored.of(motion))).isEqualTo(motion)
        assertThat(Stored.motion("reduced")).isNull()
    }

    @Test
    fun `a game's name that is not known is an error, a setting's is nothing chosen`() {
        assertThrows(IllegalStateException::class.java) { Stored.kind("factors") }
        assertThrows(IllegalStateException::class.java) { Stored.mode("DAILY") }
        assertThrows(IllegalStateException::class.java) { Stored.status("") }
        assertThrows(IllegalStateException::class.java) { Stored.operation("x") }
        assertThat(Stored.themeMode("sepia")).isNull()
        assertThat(Stored.palette("plaid")).isNull()
        assertThat(Stored.font("GOOGLE_SANS")).isNull()
    }

    @Test
    fun `Target's numbers are kept in the order shown, a space between`() {
        assertThat(Stored.numbers(listOf(1, 5, 6, 10, 50, 100))).isEqualTo("1 5 6 10 50 100")
        assertThat(Stored.numbers("3 6 7 7")).containsExactly(3, 6, 7, 7).inOrder()
        assertThat(Stored.numbers("100 1")).containsExactly(100, 1).inOrder()
        for (broken in listOf("", "3  6", "3 x 6", " 3 6", "3,6")) {
            assertThrows(IllegalStateException::class.java) { Stored.numbers(broken) }
        }
    }

    @Test
    fun `a riddle's clues are kept by their ids, in the order given, a space between`() {
        val clues = listOf(Clue.Below(40), Clue.DigitCount(2), Clue.TensDigit(3), Clue.Odd, Clue.MultipleOf(3))
        assertThat(Stored.clues(clues)).isEqualTo("below:40 digits:2 tens:3 odd multiple:3")
        assertThat(Stored.clues("below:40 digits:2 tens:3 odd multiple:3")).isEqualTo(clues)
        assertThat(Stored.clues("not_prime")).containsExactly(Clue.NotPrime)
        for (broken in listOf("", "below:", "odd  even", "runes", "multiple:x")) {
            assertThrows(IllegalStateException::class.java) { Stored.clues(broken) }
        }
    }
}
