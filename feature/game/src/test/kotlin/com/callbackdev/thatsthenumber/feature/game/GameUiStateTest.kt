package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.domain.script.Membership
import com.callbackdev.thatsthenumber.core.model.Family
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Mark
import com.callbackdev.thatsthenumber.core.model.Refusal
import com.callbackdev.thatsthenumber.core.model.Script
import com.callbackdev.thatsthenumber.feature.game.Games.daily
import com.callbackdev.thatsthenumber.feature.game.Games.digits
import com.callbackdev.thatsthenumber.feature.game.Games.numeral
import com.callbackdev.thatsthenumber.feature.game.Games.page
import com.callbackdev.thatsthenumber.feature.game.Games.played
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The page's state from a game (PLANNING.md §4.1, §7.3, §7.4): what is drawn, before it is drawn. */
class GameUiStateTest {
    private fun GameUiState.symbols() = keyboard.map { row -> row.map { it.symbol } }

    private fun GameUiState.key(symbol: String) = keyboard.flatten().single { it.symbol == symbol }

    @Test
    fun `each script has its two rows of keys`() {
        assertThat(page(daily(Script.FACTORS)).symbols())
            .containsExactly(listOf("2", "3", "5", "7", "11"), listOf("13", "17", "19", "23")).inOrder()
        assertThat(page(daily(Script.DIGITS)).symbols())
            .containsExactly(listOf("1", "2", "3", "4", "5"), listOf("6", "7", "8", "9", "0")).inOrder()
        assertThat(page(daily(Script.NUMERALS)).symbols())
            .containsExactly(listOf("I", "V", "X", "L"), listOf("C", "D", "M")).inOrder()
    }

    @Test
    fun `a key types its own tile`() {
        assertThat(page(daily(Script.FACTORS)).keyboard.flatten().map { it.tile })
            .containsExactly(2, 3, 5, 7, 11, 13, 17, 19, 23).inOrder()
        assertThat(page(daily(Script.DIGITS)).key("0").tile).isEqualTo(0)
        // A numeral's letter is its place among the seven.
        assertThat(page(daily(Script.NUMERALS)).keyboard.flatten().map { it.tile }).containsExactly(0, 1, 2, 3, 4, 5, 6)
    }

    @Test
    fun `Factors keeps the row ascending as it is typed, with its product beside it`() {
        val state = page(daily(Script.FACTORS), typed = listOf(7, 2, 3))
        assertThat(state.typing.symbols).containsExactly("2", "3", "7").inOrder()
        assertThat(state.typing.value).isEqualTo(42)
        assertThat(state.showsValue).isTrue()
        assertThat(state.canEnter).isFalse()
        assertThat(state.canDelete).isTrue()
    }

    @Test
    fun `an empty row reads as nothing, and has nothing to delete`() {
        for (script in Script.entries) {
            val state = page(daily(script))
            assertThat(state.typing.symbols).isEmpty()
            assertThat(state.typing.value).isNull()
            assertThat(state.canDelete).isFalse()
            assertThat(state.canEnter).isFalse()
        }
    }

    @Test
    fun `a full row can be entered, and its keys are quiet`() {
        val state = page(daily(Script.FACTORS), typed = listOf(2, 3, 5, 7, 11))
        assertThat(state.canEnter).isTrue()
        assertThat(state.keyboard.flatten().all { it.quiet }).isTrue()
        assertThat(state.typing.value).isEqualTo(2310)
    }

    @Test
    fun `in Digits the 0 is quiet while the row is empty, and nothing is said twice`() {
        val empty = page(daily(Script.DIGITS))
        assertThat(empty.key("0").quiet).isTrue()
        assertThat(empty.keyboard.flatten().filter { it.quiet }.map { it.symbol }).containsExactly("0")
        val started = page(daily(Script.DIGITS), typed = digits("3"))
        assertThat(started.key("0").quiet).isFalse()
        assertThat(started.showsValue).isFalse()
    }

    @Test
    fun `Numerals reads the row as it is typed`() {
        val state = page(daily(Script.NUMERALS), typed = numeral("DCCI"))
        assertThat(state.typing.symbols).containsExactly("D", "C", "C", "I").inOrder()
        assertThat(state.typing.value).isEqualTo(701)
        assertThat(state.tiles).isEqualTo(7)
        assertThat(state.attempts).isEqualTo(4)
    }

    @Test
    fun `a row played has its marks and its value, and the keys their best mark`() {
        // 20 230 = 2 · 5 · 7 · 17 · 17 against 2 · 2 · 3 · 5 · 7 = 420.
        val state = page(daily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7)))
        val row = state.rows.single()
        assertThat(row.symbols).containsExactly("2", "2", "3", "5", "7").inOrder()
        assertThat(row.marks)
            .containsExactly(Mark.RIGHT, Mark.ABSENT, Mark.ABSENT, Mark.ELSEWHERE, Mark.ELSEWHERE).inOrder()
        assertThat(row.value).isEqualTo(420)
        assertThat(state.key("2").mark).isEqualTo(Mark.RIGHT)
        assertThat(state.key("3").mark).isEqualTo(Mark.ABSENT)
        assertThat(state.key("5").mark).isEqualTo(Mark.ELSEWHERE)
        assertThat(state.key("11").mark).isNull()
        assertThat(state.attemptsUsed).isEqualTo(1)
    }

    @Test
    fun `the values' column is as wide as the largest row there can be`() {
        // 23 five times; seven M.
        assertThat(page(daily(Script.FACTORS)).widestValue).isEqualTo(6_436_343)
        assertThat(page(daily(Script.NUMERALS)).widestValue).isEqualTo(7_000)
    }

    @Test
    fun `what is hidden is said by each script`() {
        assertThat(page(daily(Script.FACTORS)).hidden).isEqualTo(HiddenUi.Factors(100_000))
        assertThat(page(daily(Script.DIGITS)).hidden).isEqualTo(HiddenUi.Digits(Family.SQUARES))
        assertThat(page(daily(Script.NUMERALS)).hidden).isEqualTo(HiddenUi.Numerals(7))
        assertThat(page(daily(Script.FACTORS)).dailyNumber).isEqualTo(1)
        // Every row of five primes is a number: Factors alone has nothing to refuse.
        assertThat(Script.entries.filter { page(daily(it)).refuses }).containsExactly(Script.DIGITS, Script.NUMERALS)
    }

    @Test
    fun `a number found is written in its three scripts`() {
        val state = page(daily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7), listOf(2, 5, 7, 17, 17)))
        assertThat(state.status).isEqualTo(GameStatus.WON)
        assertThat(state.end).isEqualTo(EndUi(20_230, listOf(2, 5, 7, 17, 17), listOf(2, 0, 2, 3, 0), null))
        // A game over takes no key.
        assertThat(state.keyboard.flatten().all { it.quiet }).isTrue()
        assertThat(state.canEnter).isFalse()
        assertThat(state.canDelete).isFalse()
    }

    @Test
    fun `a number below 4000 has its numeral, and a game being played says nothing of its number`() {
        val playing = page(daily(Script.NUMERALS))
        assertThat(playing.end).isNull()
        val found = page(daily(Script.NUMERALS).played(numeral("DCCXVII")))
        assertThat(found.end).isEqualTo(EndUi(717, listOf(3, 239), listOf(7, 1, 7), "DCCXVII"))
        val square = page(daily(Script.DIGITS).played(digits("3969")))
        assertThat(square.end).isEqualTo(EndUi(3969, listOf(3, 3, 3, 3, 7, 7), listOf(3, 9, 6, 9), "MMMCMLXIX"))
    }

    @Test
    fun `a number missed is said all the same`() {
        val squares = listOf("1024", "1089", "1156", "1225", "1296", "1369").map(::digits)
        val state = page(daily(Script.DIGITS).played(*squares.toTypedArray()))
        assertThat(state.status).isEqualTo(GameStatus.LOST)
        assertThat(state.end?.number).isEqualTo(3969)
        assertThat(state.rows).hasSize(6)
    }

    @Test
    fun `a row outside the family is refused with its nearest members and why they belong`() {
        val state = page(daily(Script.DIGITS), refused = digits("3000"))
        assertThat(state.refusal).isEqualTo(
            RefusalUi.NotInFamily(
                family = Family.SQUARES,
                number = 3000,
                below = MemberUi(2916, Membership.Square(54)),
                above = MemberUi(3025, Membership.Square(55)),
            ),
        )
        // The row refused is still on the page, to be put right.
        assertThat(state.typing.symbols).containsExactly("3", "0", "0", "0").inOrder()
        assertThat(state.rows).isEmpty()
    }

    @Test
    fun `at an end of a family there is one neighbour`() {
        // No square of four digits is below 1024.
        val refusal = page(daily(Script.DIGITS), refused = digits("1000")).refusal as RefusalUi.NotInFamily
        assertThat(refusal.below).isNull()
        assertThat(refusal.above).isEqualTo(MemberUi(1024, Membership.Square(32)))
    }

    @Test
    fun `a numeral not written as it should be is refused with how it is written`() {
        assertThat(page(daily(Script.NUMERALS), refused = numeral("DCCIIII")).refusal)
            .isEqualTo(RefusalUi.NotStandard("DCCIIII", "DCCIV"))
        assertThat(page(daily(Script.NUMERALS), refused = numeral("MMMMCXI")).refusal)
            .isEqualTo(RefusalUi.OutOfRange("MMMCMXCIX", 3999))
    }

    @Test
    fun `the refusals never written on the page have no words`() {
        val setup = daily(Script.DIGITS).setup
        for (refusal in listOf(Refusal.Incomplete, Refusal.LeadingZero, Refusal.Finished)) {
            assertThat(RefusalUi.of(refusal, digits("30"), setup)).isNull()
        }
    }

    @Test
    fun `a game over says nothing of a row refused before`() {
        val game = daily(Script.DIGITS)
        val refusal = page(game, refused = digits("3000")).refusal
        val over = GameUiState.of(game.played(digits("3969")), emptyList(), refusal)
        assertThat(over.refusal).isNull()
    }

    @Test
    fun `a tile is as large as its room, 56dp at the most, and down never under 44dp`() {
        // Room for more: 56dp.
        assertThat(tileSize(across = 70.dp, height = 600.dp, attempts = 6)).isEqualTo(56.dp)
        // Across, a row is whole however small that makes a tile: seven letters on a 320dp phone.
        assertThat(tileSize(across = 28.dp, height = 600.dp, attempts = 4)).isEqualTo(28.dp)
        // Down, six rows in 316dp: 16dp of padding and five gaps of 6dp leave 45dp a row.
        assertThat(tileSize(across = 70.dp, height = 316.dp, attempts = 6)).isEqualTo(45.dp)
        // With less room than that the rows keep 44dp, and the page scrolls.
        assertThat(tileSize(across = 70.dp, height = 200.dp, attempts = 6)).isEqualTo(44.dp)
    }
}
