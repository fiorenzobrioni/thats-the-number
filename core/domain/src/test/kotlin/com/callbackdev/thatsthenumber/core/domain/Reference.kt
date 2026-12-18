package com.callbackdev.thatsthenumber.core.domain

import com.callbackdev.thatsthenumber.core.model.Family
import java.time.LocalDate

/**
 * What `tools/reference/daily.py` prints (PLANNING.md §4.6): the plan's rules written a second time,
 * in Python, so that the engine's tests are pinned against values that do not come from the engine.
 * If a test that reads these fails, one of the two does not follow the plan: neither is corrected to
 * agree with the other before the plan is read again.
 */
object Reference {
    /** `SeededRandom(0).next()`, four times: the first three are the ones published for SplitMix64. */
    val FIRST_OUTPUTS: List<ULong> =
        listOf(0xE220A8397B1DCDAFUL, 0x6E789E6AA1B965F4UL, 0x06C45D188009454FUL, 0xF88BB8A8724C81ECUL)

    /** `SeededRandom(101).next_int(803)`, five times: the first draws of Factors' shuffle. */
    val FIRST_DRAWS: List<Int> = listOf(655, 13, 215, 445, 690)

    /** A pool as the script prints it: its count, its ends, the first five of its order, the order's checksum. */
    data class PoolLine(val size: Int, val least: Long, val most: Long, val starts: List<Long>, val checksum: Long)

    val FACTORS = PoolLine(803, 32, 99_705, listOf(20_230, 16_731, 24_794, 5_775, 10_948), 1_466_530_817_185_125_983)

    val NUMERALS = PoolLine(1653, 18, 3_990, listOf(717, 3_519, 169, 1_053, 2_511), 3_645_982_888_678_536_924)

    val DIGITS: Map<Family, PoolLine> = mapOf(
        Family.MULTIPLES_OF_9 to
            PoolLine(1000, 1_008, 9_999, listOf(9_567, 4_194, 7_011, 1_647, 4_518), 816_737_554_787_413_517),
        Family.MULTIPLES_OF_11 to
            PoolLine(819, 1_001, 9_999, listOf(5_434, 8_162, 5_610, 8_030, 2_409), -5_818_318_841_372_184_435),
        Family.MULTIPLES_OF_7 to
            PoolLine(1286, 1_001, 9_996, listOf(1_575, 2_436, 1_792, 5_264, 4_809), -5_528_600_707_168_566_598),
        Family.TRIANGULAR to
            PoolLine(96, 1_035, 9_870, listOf(5_460, 3_486, 1_770, 5_151, 1_891), -1_612_789_431_680_530_081),
        Family.SQUARES to
            PoolLine(68, 1_024, 9_801, listOf(3_969, 8_464, 4_900, 1_089, 2_916), 599_511_280_159_218_925),
        Family.MULTIPLES_OF_13 to
            PoolLine(693, 1_001, 9_997, listOf(8_021, 2_821, 9_555, 5_291, 5_252), -689_171_047_419_931_594),
        Family.PRIMES to
            PoolLine(1061, 1_009, 9_973, listOf(2_179, 1_373, 3_083, 1_823, 5_927), 6_712_322_156_652_025_304),
    )

    /** A date as the script prints it: its number, and what each script hides. */
    data class DayLine(
        val date: LocalDate,
        val number: Int,
        val factors: Long,
        val family: Family,
        val digits: Long,
        val numerals: Long,
        val numeral: String,
    )

    /** The twelve dates the script prints: the first week and a day, then the days where an order begins again. */
    val DAYS: List<DayLine> = listOf(
        DayLine(LocalDate.of(2026, 12, 18), 1, 20_230, Family.SQUARES, 3_969, 717, "DCCXVII"),
        DayLine(LocalDate.of(2026, 12, 19), 2, 16_731, Family.MULTIPLES_OF_13, 8_021, 3_519, "MMMDXIX"),
        DayLine(LocalDate.of(2026, 12, 20), 3, 24_794, Family.PRIMES, 2_179, 169, "CLXIX"),
        DayLine(LocalDate.of(2026, 12, 21), 4, 5_775, Family.MULTIPLES_OF_9, 9_567, 1_053, "MLIII"),
        DayLine(LocalDate.of(2026, 12, 22), 5, 10_948, Family.MULTIPLES_OF_11, 5_434, 2_511, "MMDXI"),
        DayLine(LocalDate.of(2026, 12, 23), 6, 46_046, Family.MULTIPLES_OF_7, 1_575, 1_518, "MDXVIII"),
        DayLine(LocalDate.of(2026, 12, 24), 7, 9_724, Family.TRIANGULAR, 5_460, 642, "DCXLII"),
        DayLine(LocalDate.of(2026, 12, 25), 8, 3_990, Family.SQUARES, 8_464, 1_217, "MCCXVII"),
        DayLine(LocalDate.of(2027, 1, 1), 15, 13_794, Family.SQUARES, 4_900, 612, "DCXII"),
        DayLine(LocalDate.of(2027, 12, 18), 366, 20_332, Family.MULTIPLES_OF_13, 7_436, 197, "CXCVII"),
        DayLine(LocalDate.of(2029, 2, 28), 804, 20_230, Family.MULTIPLES_OF_7, 9_751, 2_003, "MMIII"),
        DayLine(LocalDate.of(2031, 6, 28), 1654, 2_565, Family.MULTIPLES_OF_13, 2_548, 717, "DCCXVII"),
    )

    /** The order's checksum as the script computes it: `h = h * 31 + value` from 17, as a wrapping `Long`. */
    fun checksum(order: List<Long>): Long = order.fold(17L) { h, value -> h * 31 + value }
}
