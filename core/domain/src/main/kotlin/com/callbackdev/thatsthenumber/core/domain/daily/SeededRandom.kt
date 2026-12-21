package com.callbackdev.thatsthenumber.core.domain.daily

/**
 * The game's own seeded generator (PLANNING.md §4.5): SplitMix64, written out here so that its
 * sequence is a contract. The same seed gives the same numbers on every phone and in every version,
 * which a library's generator does not promise; the daily's puzzles stand on it.
 *
 * It is a cursor over one sequence: every call moves it on, so one is made for one use and not
 * shared.
 */
class SeededRandom(seed: Long) {
    private var state = seed

    /** The next 64 bits of the sequence. */
    fun next(): Long {
        state += GAMMA
        var z = state
        z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9UL.toLong()
        z = (z xor (z ushr 27)) * 0x94D049BB133111EBUL.toLong()
        return z xor (z ushr 31)
    }

    /**
     * A number from 0 to [bound] − 1: the output's high 32 bits times the bound, shifted down by 32.
     * A multiplication instead of a remainder, so that no number is drawn again and again by a loop.
     */
    fun nextInt(bound: Int): Int {
        require(bound > 0) { "a bound is positive" }
        return (((next() ushr 32) * bound) ushr 32).toInt()
    }

    /**
     * [items] in the order this generator gives them, by Fisher–Yates from the last place down: for
     * `i` from the last place to 1, the place `i` and a place drawn from 0 to `i` are exchanged.
     */
    fun <T> shuffled(items: List<T>): List<T> {
        val order = ArrayList(items)
        for (i in order.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val moved = order[i]
            order[i] = order[j]
            order[j] = moved
        }
        return order
    }

    companion object {
        /** What the state grows by at every step: 2⁶⁴ over the golden ratio, an odd number. */
        private val GAMMA = 0x9E3779B97F4A7C15UL.toLong()

        /**
         * The generator of [seed] after [draws] calls of [next]: the state only ever grows by
         * [GAMMA], so it is the seed plus [draws] of it, and no draw before is made. What lets Slide
         * draw its n-th tile without drawing the ones before (PLANNING.md §4.10).
         */
        fun skipping(seed: Long, draws: Long): SeededRandom {
            require(draws >= 0) { "draws are counted from none" }
            return SeededRandom(seed + draws * GAMMA)
        }
    }
}
