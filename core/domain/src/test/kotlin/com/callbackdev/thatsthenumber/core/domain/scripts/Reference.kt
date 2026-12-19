package com.callbackdev.thatsthenumber.core.domain.scripts

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate

/**
 * What `tools/reference/daily.py` and `tools/reference/free.py` print (PLANNING.md §4.6, §4.14,
 * §6.6): the plan's rules written a second time,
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

    /** A level's free pool as `free.py` prints it: its family in Digits, its seed, and its line. */
    data class FreeLine(val family: Family?, val seed: Long, val line: PoolLine)

    /** A free game as `free.py` prints it: its family in Digits, and the number it hides. */
    data class FreeGame(val family: Family?, val hidden: Long)

    /** Every level's free pools, in Digits a family each in the order free play takes them. */
    val FREE_POOLS: Map<Pair<Script, Level>, List<FreeLine>> = mapOf(
        (Script.FACTORS to Level.BASE) to listOf(
            FreeLine(null, 111, PoolLine(70, 16, 14_641, listOf(875, 5_929, 88, 350, 375), 1_920_563_766_458_283_622)),
        ),
        (Script.FACTORS to Level.INTERMEDIATE) to listOf(
            FreeLine(
                null,
                112,
                PoolLine(803, 32, 99_705, listOf(3_990, 594, 82_225, 1_650, 10_625), 5_669_886_842_236_108_049),
            ),
        ),
        (Script.FACTORS to Level.ADVANCED) to listOf(
            FreeLine(
                null,
                113,
                PoolLine(1855, 64, 99_981, listOf(1_224, 96_348, 35_420, 56_420, 11_100), 5_041_513_884_915_232_412),
            ),
        ),
        (Script.DIGITS to Level.BASE) to listOf(
            FreeLine(
                Family.MULTIPLES_OF_9,
                211,
                PoolLine(100, 108, 999, listOf(729, 972, 117, 315, 882), -6_017_276_960_089_802_475),
            ),
            FreeLine(
                Family.MULTIPLES_OF_11,
                212,
                PoolLine(81, 110, 990, listOf(209, 792, 330, 627, 176), -2_709_166_361_712_135_291),
            ),
            FreeLine(
                Family.MULTIPLES_OF_7,
                213,
                PoolLine(128, 105, 994, listOf(833, 896, 385, 994, 840), 4_237_934_419_843_724_943),
            ),
            FreeLine(
                Family.MULTIPLES_OF_13,
                214,
                PoolLine(69, 104, 988, listOf(754, 962, 897, 845, 429), 5_482_117_697_635_656_607),
            ),
        ),
        (Script.DIGITS to Level.INTERMEDIATE) to listOf(
            FreeLine(
                Family.MULTIPLES_OF_9,
                221,
                PoolLine(1000, 1_008, 9_999, listOf(1_422, 1_611, 6_381, 4_428, 5_220), 1_989_146_952_105_802_445),
            ),
            FreeLine(
                Family.MULTIPLES_OF_11,
                222,
                PoolLine(819, 1_001, 9_999, listOf(1_397, 7_414, 5_269, 3_377, 7_722), 4_909_330_190_715_213_667),
            ),
            FreeLine(
                Family.MULTIPLES_OF_7,
                223,
                PoolLine(1286, 1_001, 9_996, listOf(1_064, 9_968, 6_447, 4_550, 7_483), -3_956_882_908_374_844_588),
            ),
            FreeLine(
                Family.TRIANGULAR,
                224,
                PoolLine(96, 1_035, 9_870, listOf(2_016, 6_903, 6_105, 3_403, 5_778), -3_200_295_244_130_539_911),
            ),
            FreeLine(
                Family.SQUARES,
                225,
                PoolLine(68, 1_024, 9_801, listOf(1_936, 6_889, 8_464, 2_209, 7_225), 1_372_087_743_610_086_315),
            ),
            FreeLine(
                Family.MULTIPLES_OF_13,
                226,
                PoolLine(693, 1_001, 9_997, listOf(9_412, 9_815, 1_170, 2_938, 8_229), 883_933_092_296_478_530),
            ),
            FreeLine(
                Family.PRIMES,
                227,
                PoolLine(1061, 1_009, 9_973, listOf(1_579, 4_943, 1_087, 9_643, 7_649), 2_330_119_254_715_210_788),
            ),
        ),
        (Script.DIGITS to Level.ADVANCED) to listOf(
            FreeLine(
                Family.MULTIPLES_OF_7,
                231,
                PoolLine(1286, 1_001, 9_996, listOf(7_714, 3_647, 6_202, 3_346, 8_701), -3_140_414_654_473_933_160),
            ),
            FreeLine(
                Family.MULTIPLES_OF_13,
                232,
                PoolLine(693, 1_001, 9_997, listOf(1_027, 5_278, 3_952, 2_821, 9_568), 8_516_595_346_815_398_266),
            ),
            FreeLine(
                Family.PRIMES,
                233,
                PoolLine(1061, 1_009, 9_973, listOf(6_581, 1_129, 7_687, 2_129, 7_727), -1_272_146_876_412_814_524),
            ),
        ),
        (Script.NUMERALS to Level.BASE) to listOf(
            FreeLine(null, 311, PoolLine(215, 8, 3_500, listOf(220, 1_700, 1_045, 13, 615), 4_951_333_458_682_679_968)),
        ),
        (Script.NUMERALS to Level.INTERMEDIATE) to listOf(
            FreeLine(
                null,
                312,
                PoolLine(1653, 18, 3_990, listOf(642, 1_023, 654, 546, 1_999), -5_190_848_159_452_577_856),
            ),
        ),
        (Script.NUMERALS to Level.ADVANCED) to listOf(
            FreeLine(
                null,
                313,
                PoolLine(1264, 88, 3_999, listOf(1_891, 1_674, 1_693, 1_846, 1_137), -538_256_742_184_494_253),
            ),
        ),
    )

    /** The first eight free games of each script at each level, n = 0 to 7. */
    val FREE_GAMES: Map<Pair<Script, Level>, List<FreeGame>> = mapOf(
        (Script.FACTORS to Level.BASE) to listOf(
            FreeGame(null, 875),
            FreeGame(null, 5_929),
            FreeGame(null, 88),
            FreeGame(null, 350),
            FreeGame(null, 375),
            FreeGame(null, 1_225),
            FreeGame(null, 196),
            FreeGame(null, 625),
        ),
        (Script.FACTORS to Level.INTERMEDIATE) to listOf(
            FreeGame(null, 3_990),
            FreeGame(null, 594),
            FreeGame(null, 82_225),
            FreeGame(null, 1_650),
            FreeGame(null, 10_625),
            FreeGame(null, 6_050),
            FreeGame(null, 11_385),
            FreeGame(null, 2_565),
        ),
        (Script.FACTORS to Level.ADVANCED) to listOf(
            FreeGame(null, 1_224),
            FreeGame(null, 96_348),
            FreeGame(null, 35_420),
            FreeGame(null, 56_420),
            FreeGame(null, 11_100),
            FreeGame(null, 4_816),
            FreeGame(null, 51_832),
            FreeGame(null, 23_324),
        ),
        (Script.DIGITS to Level.BASE) to listOf(
            FreeGame(Family.MULTIPLES_OF_9, 729),
            FreeGame(Family.MULTIPLES_OF_11, 209),
            FreeGame(Family.MULTIPLES_OF_7, 833),
            FreeGame(Family.MULTIPLES_OF_13, 754),
            FreeGame(Family.MULTIPLES_OF_9, 972),
            FreeGame(Family.MULTIPLES_OF_11, 792),
            FreeGame(Family.MULTIPLES_OF_7, 896),
            FreeGame(Family.MULTIPLES_OF_13, 962),
        ),
        (Script.DIGITS to Level.INTERMEDIATE) to listOf(
            FreeGame(Family.MULTIPLES_OF_9, 1_422),
            FreeGame(Family.MULTIPLES_OF_11, 1_397),
            FreeGame(Family.MULTIPLES_OF_7, 1_064),
            FreeGame(Family.TRIANGULAR, 2_016),
            FreeGame(Family.SQUARES, 1_936),
            FreeGame(Family.MULTIPLES_OF_13, 9_412),
            FreeGame(Family.PRIMES, 1_579),
            FreeGame(Family.MULTIPLES_OF_9, 1_611),
        ),
        (Script.DIGITS to Level.ADVANCED) to listOf(
            FreeGame(Family.MULTIPLES_OF_7, 7_714),
            FreeGame(Family.MULTIPLES_OF_13, 1_027),
            FreeGame(Family.PRIMES, 6_581),
            FreeGame(Family.MULTIPLES_OF_7, 3_647),
            FreeGame(Family.MULTIPLES_OF_13, 5_278),
            FreeGame(Family.PRIMES, 1_129),
            FreeGame(Family.MULTIPLES_OF_7, 6_202),
            FreeGame(Family.MULTIPLES_OF_13, 3_952),
        ),
        (Script.NUMERALS to Level.BASE) to listOf(
            FreeGame(null, 220),
            FreeGame(null, 1_700),
            FreeGame(null, 1_045),
            FreeGame(null, 13),
            FreeGame(null, 615),
            FreeGame(null, 112),
            FreeGame(null, 800),
            FreeGame(null, 940),
        ),
        (Script.NUMERALS to Level.INTERMEDIATE) to listOf(
            FreeGame(null, 642),
            FreeGame(null, 1_023),
            FreeGame(null, 654),
            FreeGame(null, 546),
            FreeGame(null, 1_999),
            FreeGame(null, 1_217),
            FreeGame(null, 1_062),
            FreeGame(null, 1_565),
        ),
        (Script.NUMERALS to Level.ADVANCED) to listOf(
            FreeGame(null, 1_891),
            FreeGame(null, 1_674),
            FreeGame(null, 1_693),
            FreeGame(null, 1_846),
            FreeGame(null, 1_137),
            FreeGame(null, 853),
            FreeGame(null, 1_835),
            FreeGame(null, 779),
        ),
    )

    /** The order's checksum as the script computes it: `h = h * 31 + value` from 17, as a wrapping `Long`. */
    fun checksum(order: List<Long>): Long = order.fold(17L) { h, value -> h * 31 + value }
}
