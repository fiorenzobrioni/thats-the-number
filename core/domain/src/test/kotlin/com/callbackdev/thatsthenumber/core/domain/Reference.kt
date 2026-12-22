package com.callbackdev.thatsthenumber.core.domain

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate

/**
 * What `tools/reference/games.py` prints (python tools/reference/games.py), the plan's rules
 * written a second time in Python (PLANNING.md §4.2, §4.3, §4.5, §4.6, §6). The engine's tests are
 * pinned to these values: when the two disagree the plan is read again, and neither is corrected to
 * agree with the other. From 1.0.0 no value here changes (§6.3): see `ContractTest`.
 *
 * A way is written as the reference writes it: "7 x 8 = 56; 56 + 1 = 57", the larger number first,
 * x for a multiplication and / for a division.
 */
object Reference {
    /** SeededRandom(0)'s first outputs. */
    val FIRST_OUTPUTS: List<ULong> = listOf(0xe220a8397b1dcdafUL, 0x6e789e6aa1b965f4UL, 0x06c45d188009454fUL)

    /** Target's base pool: its size, its first and last puzzles, its checksum. */
    const val POOL_SIZE: Int = 6334
    val POOL_FIRST: Pair<List<Int>, Int> = listOf(1, 1, 1, 6) to 12
    val POOL_LAST: Pair<List<Int>, Int> = listOf(9, 9, 9, 9) to 27
    const val POOL_CHECKSUM: Long = 7_822_246_104_043

    /** The base pool's daily order (seed 401) and free order (seed 411): their first places and checksums. */
    val DAILY_ORDER_FIRST: List<Int> = listOf(4618, 1773, 3256, 1024, 19)
    const val DAILY_ORDER_CHECKSUM: Long = 63_014_756_923
    val FREE_ORDER_FIRST: List<Int> = listOf(1567, 5056, 3026, 2805, 5148)
    const val FREE_ORDER_CHECKSUM: Long = 63_445_427_566

    /** The Riddle's catalog at each level, a line a number of its range: the CRC-32 of the lines. */
    val CATALOGS: Map<Level, Long> = mapOf(
        Level.BASE to 3_822_138_485,
        Level.INTERMEDIATE to 1_079_620_757,
        Level.ADVANCED to 3_539_817_358,
    )

    /** How many days, and how many free games, [GENERATED] takes of each generator. */
    const val GENERATED_DAYS: Int = 3650
    const val GENERATED_FREE: Int = 1000

    /** A generator's puzzles, a line each: the CRC-32 of its [days]' and of its [free] games'. */
    data class Generated(val days: Long, val free: Long)

    val GENERATED: Map<Pair<GameKind, Level>, Generated> = mapOf(
        (GameKind.TARGET to Level.INTERMEDIATE) to Generated(544_942_581, 2_997_353_287),
        (GameKind.TARGET to Level.ADVANCED) to Generated(949_485_960, 410_297_535),
        (GameKind.RIDDLE to Level.BASE) to Generated(341_715_337, 2_051_622_187),
        (GameKind.RIDDLE to Level.INTERMEDIATE) to Generated(1_280_489_007, 2_247_157_490),
        (GameKind.RIDDLE to Level.ADVANCED) to Generated(2_336_904_273, 2_238_523_016),
    )

    /** A Target: the numbers in the order shown, the target, a shortest way as the reference writes it. */
    data class TargetCase(val numbers: List<Int>, val target: Int, val way: String)

    /** A riddle: the hidden number and its clues' ids, in the order given. */
    data class RiddleCase(val number: Int, val clues: String)

    /** A date's six puzzles, each game's at the three levels, base first. */
    data class Day(val date: LocalDate, val number: Int, val targets: List<TargetCase>, val riddles: List<RiddleCase>)

    val DAYS: List<Day> = listOf(
        Day(
            LocalDate.of(2026, 12, 18),
            1,
            listOf(
                TargetCase(listOf(3, 6, 7, 7), 55, "7 x 7 = 49; 49 + 6 = 55"),
                TargetCase(listOf(5, 5, 5, 7, 15), 93, "15 + 5 = 20; 20 x 5 = 100; 100 - 7 = 93"),
                TargetCase(listOf(1, 5, 6, 10, 50, 100), 271, "50 - 5 = 45; 45 x 6 = 270; 270 + 1 = 271"),
            ),
            listOf(
                RiddleCase(50, "even above:40 multiple:5 not_multiple:3 digits:2 sum:5"),
                RiddleCase(72, "multiple:3 multiple:9 below:90 even last:2"),
                RiddleCase(967, "above:770 divisors:2 hundreds:9 last:7 sum:22"),
            ),
        ),
        Day(
            LocalDate.of(2026, 12, 19),
            2,
            listOf(
                TargetCase(listOf(1, 6, 7, 8), 57, "8 x 7 = 56; 56 + 1 = 57"),
                TargetCase(listOf(1, 2, 6, 7, 25), 135, "6 - 1 = 5; 25 + 2 = 27; 27 x 5 = 135"),
                TargetCase(listOf(4, 5, 8, 10, 50, 75), 408, "5 - 4 = 1; 50 + 1 = 51; 51 x 8 = 408"),
            ),
            listOf(
                RiddleCase(51, "below:60 not_prime odd multiple:3 tens:5 last:1"),
                RiddleCase(42, "multiple:3 below:80 sum:6 even multiple:7"),
                RiddleCase(921, "above:760 divisors:4 last:1 hundreds:9 tens:2"),
            ),
        ),
        Day(
            LocalDate.of(2026, 12, 20),
            3,
            listOf(
                TargetCase(listOf(2, 5, 7, 9), 24, "7 + 5 = 12; 12 x 2 = 24"),
                TargetCase(listOf(2, 2, 4, 10, 10), 58, "4 + 2 = 6; 10 x 6 = 60; 60 - 2 = 58"),
                TargetCase(listOf(4, 7, 9, 10, 25, 75), 228, "7 - 4 = 3; 25 x 9 = 225; 225 + 3 = 228"),
            ),
            listOf(
                RiddleCase(74, "even above:50 not_multiple:5 tens:7 not_multiple:3 last:4"),
                RiddleCase(81, "multiple:3 sum:9 odd last:1 below:90"),
                RiddleCase(823, "above:760 divisors:2 hundreds:8 tens:2 last:3"),
            ),
        ),
        Day(
            LocalDate.of(2026, 12, 31),
            14,
            listOf(
                TargetCase(listOf(2, 6, 6, 8), 54, "8 x 6 = 48; 48 + 6 = 54"),
                TargetCase(listOf(5, 6, 8, 8, 15), 133, "8 + 5 = 13; 15 x 8 = 120; 120 + 13 = 133"),
                TargetCase(listOf(1, 5, 8, 8, 75, 100), 171, "5 - 1 = 4; 75 - 4 = 71; 100 + 71 = 171"),
            ),
            listOf(
                RiddleCase(55, "below:60 odd not_multiple:3 not_prime last:5 sum:10"),
                RiddleCase(105, "hundreds:1 multiple:3 below:130 tens:0 multiple:7"),
                RiddleCase(303, "below:330 repeated palindrome multiple:3 last:3"),
            ),
        ),
        Day(
            LocalDate.of(2027, 1, 1),
            15,
            listOf(
                TargetCase(listOf(2, 4, 8, 9), 15, "4 + 2 = 6; 9 + 6 = 15"),
                TargetCase(listOf(2, 6, 6, 9, 10), 132, "6 x 2 = 12; 12 + 10 = 22; 22 x 6 = 132"),
                TargetCase(listOf(2, 3, 8, 9, 50, 75), 181, "75 + 2 = 77; 77 x 3 = 231; 231 - 50 = 181"),
            ),
            listOf(
                RiddleCase(17, "below:50 not_multiple:3 odd not_multiple:5 tens:1 last:7"),
                RiddleCase(106, "above:100 not_prime tens:0 even last:6"),
                RiddleCase(249, "below:330 multiple:3 sum:15 divisors:4 tens:4"),
            ),
        ),
        Day(
            LocalDate.of(2027, 12, 18),
            366,
            listOf(
                TargetCase(listOf(5, 6, 7, 9), 22, "7 + 6 = 13; 13 + 9 = 22"),
                TargetCase(listOf(1, 4, 5, 6, 25), 122, "4 - 1 = 3; 25 x 5 = 125; 125 - 3 = 122"),
                TargetCase(listOf(5, 7, 8, 9, 25, 100), 196, "7 + 5 = 12; 12 x 8 = 96; 100 + 96 = 196"),
            ),
            listOf(
                RiddleCase(5, "below:50 prime digits:1 odd not_multiple:3 multiple:5"),
                RiddleCase(36, "below:70 even multiple:3 multiple:9 last:6"),
                RiddleCase(980, "multiple:4 above:760 multiple:10 hundreds:9 divisors:18"),
            ),
        ),
        Day(
            LocalDate.of(2029, 9, 13),
            1001,
            listOf(
                TargetCase(listOf(2, 5, 7, 9), 25, "7 - 2 = 5; 5 x 5 = 25"),
                TargetCase(listOf(1, 3, 7, 9, 15), 75, "3 + 1 = 4; 9 - 4 = 5; 15 x 5 = 75"),
                TargetCase(listOf(1, 1, 3, 9, 25, 100), 283, "9 - 1 = 8; 100 x 3 = 300; 25 - 8 = 17; 300 - 17 = 283"),
            ),
            listOf(
                RiddleCase(5, "below:50 not_multiple:3 prime digits:1 odd multiple:5"),
                RiddleCase(152, "above:140 tens:5 not_prime multiple:4 multiple:8"),
                RiddleCase(414, "below:420 multiple:6 repeated sum:9 hundreds:4"),
            ),
        ),
    )

    /** Free play's first three games of each level, n = 0, 1, 2. */
    val FREE_TARGETS: Map<Level, List<TargetCase>> = mapOf(
        Level.BASE to listOf(
            TargetCase(listOf(1, 5, 6, 8), 49, "8 x 6 = 48; 48 + 1 = 49"),
            TargetCase(listOf(4, 4, 9, 9), 32, "9 x 4 = 36; 36 - 4 = 32"),
            TargetCase(listOf(2, 4, 9, 9), 14, "9 x 2 = 18; 18 - 4 = 14"),
        ),
        Level.INTERMEDIATE to listOf(
            TargetCase(listOf(1, 2, 4, 10, 10), 70, "2 + 1 = 3; 4 + 3 = 7; 10 x 7 = 70"),
            TargetCase(listOf(3, 3, 5, 9, 20), 44, "3 / 3 = 1; 9 x 5 = 45; 45 - 1 = 44"),
            TargetCase(listOf(1, 3, 7, 8, 25), 73, "7 - 1 = 6; 8 x 6 = 48; 48 + 25 = 73"),
        ),
        Level.ADVANCED to listOf(
            TargetCase(listOf(2, 3, 4, 6, 50, 75), 249, "4 x 2 = 8; 75 + 8 = 83; 83 x 3 = 249"),
            TargetCase(listOf(2, 4, 9, 10, 50, 100), 442, "4 x 2 = 8; 50 x 9 = 450; 450 - 8 = 442"),
            TargetCase(listOf(3, 4, 8, 9, 25, 100), 350, "8 - 3 = 5; 9 + 5 = 14; 25 x 14 = 350"),
        ),
    )

    val FREE_RIDDLES: Map<Level, List<RiddleCase>> = mapOf(
        Level.BASE to listOf(
            RiddleCase(84, "above:60 not_multiple:5 multiple:3 sum:12 even tens:8"),
            RiddleCase(52, "even below:60 not_multiple:5 not_multiple:3 last:2 tens:5"),
            RiddleCase(22, "below:50 not_prime not_multiple:3 not_multiple:5 digits:2 sum:4"),
        ),
        Level.INTERMEDIATE to listOf(
            RiddleCase(43, "below:80 odd prime tens:4 sum:7"),
            RiddleCase(91, "below:100 odd not_prime tens:9 multiple:7"),
            RiddleCase(49, "below:70 distinct tens:4 multiple:7 last:9"),
        ),
        Level.ADVANCED to listOf(
            RiddleCase(354, "below:380 multiple:3 hundreds:3 divisors:8 last:4"),
            RiddleCase(152, "below:330 divisors:8 multiple:4 hundreds:1 tens:5"),
            RiddleCase(947, "above:760 prime distinct last:7 tens:4"),
        ),
    )

    /** The help: a shortest way, with the four operations, from a table a player can reach; null for none. */
    val HELPS: List<Triple<List<Int>, Int, String?>> = listOf(
        Triple(listOf(3, 4, 6, 1), 24, "6 x 4 = 24"),
        Triple(listOf(75, 50, 2, 3, 8, 7), 812, "7 x 2 = 14; 50 + 8 = 58; 58 x 14 = 812"),
        Triple(listOf(25, 2, 7), 1, null),
        Triple(listOf(5, 5), 7, null),
    )
}
