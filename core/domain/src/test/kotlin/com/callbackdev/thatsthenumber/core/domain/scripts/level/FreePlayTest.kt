package com.callbackdev.thatsthenumber.core.domain.scripts.level

import com.callbackdev.thatsthenumber.core.domain.scripts.Reference
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

/** Free play (PLANNING.md §4.14, §6.6), pinned against `tools/reference/free.py`. */
class FreePlayTest {
    private val levels: List<Pair<Script, Level>> = Script.entries.flatMap { s -> Level.entries.map { s to it } }

    @Test
    fun `the reference prints every level of every script`() {
        assertThat(Reference.FREE_POOLS.keys).containsExactlyElementsIn(levels)
        assertThat(Reference.FREE_GAMES.keys).containsExactlyElementsIn(levels)
    }

    @Test
    fun `every level's pools are the reference's - their families, seeds, counts, ends, first numbers and checksums`() {
        for (key in levels) {
            val pools = Levels.of(key.first, key.second).pools
            val lines = Reference.FREE_POOLS.getValue(key)
            assertWithMessage("$key").that(pools.map { it.family }).isEqualTo(lines.map { it.family })
            for ((free, line) in pools.zip(lines)) {
                val name = "$key, ${free.family}"
                val pool = free.pool
                assertWithMessage(name).that(pool.seed).isEqualTo(line.seed)
                assertWithMessage(name).that(pool.size).isEqualTo(line.line.size)
                assertWithMessage(name).that(pool.numbers.first()).isEqualTo(line.line.least)
                assertWithMessage(name).that(pool.numbers.last()).isEqualTo(line.line.most)
                assertWithMessage(name).that(pool.order.take(5)).isEqualTo(line.line.starts)
                assertWithMessage(name).that(Reference.checksum(pool.order)).isEqualTo(line.line.checksum)
            }
        }
    }

    @Test
    fun `no free order uses a daily's seed`() {
        val daily = listOf(101L, 301L) + (201L..207L)
        for (key in levels) {
            for (free in Levels.of(key.first, key.second).pools) assertThat(free.pool.seed).isNotIn(daily)
        }
    }

    @Test
    fun `the n-th free game of every script at every level is the reference's`() {
        for (key in levels) {
            val (script, level) = key
            for ((n, game) in Reference.FREE_GAMES.getValue(key).withIndex()) {
                val setup = FreePlay.setup(script, level, n)
                assertWithMessage("$key, $n").that(setup.hidden).isEqualTo(game.hidden)
                assertWithMessage("$key, $n").that(setup.family).isEqualTo(game.family)
            }
        }
    }

    @Test
    fun `a free game is a free game of its level, with the level's attempts and the number's tiles`() {
        for ((script, level) in levels) {
            val rules = Levels.of(script, level)
            for (hard in listOf(false, true)) {
                val setup = FreePlay.setup(script, level, 3, hard)
                assertThat(setup.mode).isEqualTo(GameMode.FREE)
                assertThat(setup.date).isNull()
                assertThat(setup.dailyNumber).isNull()
                assertThat(setup.level).isEqualTo(level)
                assertThat(setup.hard).isEqualTo(hard)
                assertThat(setup.attempts).isEqualTo(rules.attempts)
                assertThat(setup.tiles).isIn(rules.tiles)
                assertThat(setup.tiles).isEqualTo(rules.numberScript.spell(setup.hidden).size)
                // A free game is a game: it starts, and its number is found by its own row.
                val won = Game.play(Game.start(setup), rules.numberScript.spell(setup.hidden)) as Play.Accepted
                assertThat(won.state.status).isEqualTo(GameStatus.WON)
            }
        }
        assertThat(FreePlay.setup(Script.NUMERALS, Level.BASE, 0).let { it.hidden to it.tiles }).isEqualTo(220L to 4)
        assertThat(FreePlay.setup(Script.FACTORS, Level.ADVANCED, 0).let { it.tiles to it.attempts }).isEqualTo(6 to 8)
    }

    @Test
    fun `Digits takes its level's families in turn`() {
        for (level in Level.entries) {
            val families = Levels.of(Script.DIGITS, level).families
            for (n in 0 until families.size * 3) {
                assertWithMessage("$level, $n").that(FreePlay.setup(Script.DIGITS, level, n).family)
                    .isEqualTo(families[n % families.size])
            }
        }
        assertThat((0..7).map { FreePlay.setup(Script.DIGITS, Level.BASE, it).hidden })
            .containsExactly(729L, 209L, 833L, 754L, 972L, 792L, 896L, 962L).inOrder()
    }

    @Test
    fun `a level's last number, then the first of its second round`() {
        val factors = Levels.of(Script.FACTORS, Level.BASE).pools.single().pool
        assertThat(FreePlay.setup(Script.FACTORS, Level.BASE, 69).hidden).isEqualTo(factors.order.last())
        assertThat(FreePlay.setup(Script.FACTORS, Level.BASE, 70).hidden).isEqualTo(875L)
        assertThat(FreePlay.setup(Script.FACTORS, Level.BASE, 71).hidden).isEqualTo(5929L)

        // Of the base level's four families, the multiples of 9 (100 numbers) come every fourth game.
        val nines = Levels.of(Script.DIGITS, Level.BASE).pools.first().pool
        assertThat(FreePlay.setup(Script.DIGITS, Level.BASE, 4 * 99).hidden).isEqualTo(nines.order.last())
        assertThat(FreePlay.setup(Script.DIGITS, Level.BASE, 4 * 100).let { it.family to it.hidden })
            .isEqualTo(Family.MULTIPLES_OF_9 to 729L)
        // The multiples of 13 have 69: theirs comes round before the others'.
        assertThat(FreePlay.setup(Script.DIGITS, Level.BASE, 4 * 69 + 3).hidden).isEqualTo(754L)
    }

    @Test
    fun `a level gives each of its numbers once before any comes back`() {
        for ((script, level) in levels) {
            val pools = Levels.of(script, level).pools
            val round = pools.size * pools.minOf { it.pool.size }
            val hidden = (0 until round).map { FreePlay.setup(script, level, it).let { s -> s.family to s.hidden } }
            assertWithMessage("$script, $level").that(hidden).containsNoDuplicates()
        }
        val numerals = (0 until 1264).map { FreePlay.setup(Script.NUMERALS, Level.ADVANCED, it).hidden }
        assertThat(
            numerals,
        ).containsExactlyElementsIn(Levels.of(Script.NUMERALS, Level.ADVANCED).pools.single().pool.numbers)
    }

    @Test
    fun `the same n is the same number, so a number given way comes again`() {
        for ((script, level) in levels) {
            assertThat(FreePlay.setup(script, level, 5)).isEqualTo(FreePlay.setup(script, level, 5))
        }
    }

    @Test
    fun `a free game is counted from 0`() {
        assertThrows(IllegalArgumentException::class.java) { FreePlay.setup(Script.FACTORS, Level.BASE, -1) }
    }

    @Test
    fun `free play at the intermediate level does not walk the daily's order`() {
        val free = (0 until 30).map { FreePlay.setup(Script.FACTORS, Level.INTERMEDIATE, it).hidden }
        val daily = (0 until 30).map {
            checkNotNull(Dailies.of(Script.FACTORS, Dailies.FIRST.plusDays(it.toLong()))).hidden
        }
        assertThat(free).isNotEqualTo(daily)
    }
}
