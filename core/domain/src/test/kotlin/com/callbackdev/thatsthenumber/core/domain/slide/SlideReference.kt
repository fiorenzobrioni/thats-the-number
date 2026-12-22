package com.callbackdev.thatsthenumber.core.domain.slide

import java.time.LocalDate

/**
 * What `tools/reference/slide.py` prints (python tools/reference/slide.py), Slide's rules written a
 * second time in Python (PLANNING.md §4.10, §6.1, §6.5). The engine's tests are pinned to these
 * values: when the two disagree the plan is read again, and neither is corrected to agree with the
 * other. From 1.0.0 no value of a day here changes (§6.3): see `ContractTest`. A board is written row by
 * row, "2 0 0 4 / …".
 */
object SlideReference {
    /**
     * A game played by the reference's player, which pushes left, down, right or up, the first of
     * them that changes the board: how it [ends] ("made" a 256, or "blocked"), after how many
     * [pushes], its [score], its [highest] tile, its last [board], and the CRC-32 of its pushes'
     * letters ([way]).
     */
    data class Game(
        val ends: String,
        val pushes: Int,
        val score: Int,
        val highest: Int,
        val board: String,
        val way: Long? = null,
    )

    /** Make the 256 on a date: its seed, its first two tiles, and the player's game to the 256 or the block. */
    data class Day(val date: LocalDate, val seed: Long, val start: String, val game: Game)

    val DAYS: List<Day> = listOf(
        Day(
            LocalDate.of(2026, 12, 18),
            2_581_275_344_896,
            "0 0 0 0 / 0 0 2 0 / 0 0 0 0 / 0 0 2 0",
            Game("blocked", 96, 716, 64, "2 16 4 2 / 64 32 8 4 / 8 2 32 8 / 16 8 4 2"),
        ),
        Day(
            LocalDate.of(2026, 12, 19),
            2_581_275_344_897,
            "0 0 0 2 / 0 0 0 0 / 0 0 0 0 / 0 0 2 0",
            Game("blocked", 117, 888, 64, "16 8 4 2 / 8 32 8 4 / 32 2 16 8 / 2 64 32 16"),
        ),
        Day(
            LocalDate.of(2026, 12, 20),
            2_581_275_344_898,
            "0 4 0 0 / 0 0 0 0 / 0 0 0 0 / 0 0 2 0",
            Game("made", 182, 2272, 256, "8 2 4 0 / 64 8 0 0 / 2 8 16 4 / 256 32 8 0"),
        ),
        Day(
            LocalDate.of(2026, 12, 31),
            2_581_275_344_909,
            "0 2 0 0 / 0 0 0 0 / 0 0 0 0 / 0 0 0 2",
            Game("blocked", 247, 2560, 128, "2 16 4 2 / 64 32 8 4 / 128 64 16 8 / 2 128 32 16"),
        ),
        Day(
            LocalDate.of(2027, 1, 1),
            2_581_275_344_910,
            "0 0 2 0 / 2 0 0 0 / 0 0 0 0 / 0 0 0 0",
            Game("blocked", 162, 1572, 128, "32 8 4 2 / 2 16 2 4 / 128 32 16 2 / 4 64 32 16"),
        ),
        Day(
            LocalDate.of(2027, 12, 18),
            2_581_275_345_261,
            "2 0 0 0 / 2 0 0 0 / 0 0 0 0 / 0 0 0 0",
            Game("blocked", 189, 1860, 128, "2 32 4 2 / 8 64 16 4 / 32 16 2 8 / 128 64 32 2"),
        ),
        Day(
            LocalDate.of(2029, 9, 13),
            2_581_275_345_896,
            "4 0 0 2 / 0 0 0 0 / 0 0 0 0 / 0 0 0 0",
            Game("blocked", 184, 1840, 128, "2 16 2 4 / 32 2 8 2 / 64 32 16 4 / 128 64 32 8"),
        ),
    )

    /** Classics from these seeds, played by the same player to their end. */
    val CLASSICS: Map<Long, Game> = mapOf(
        0L to Game("blocked", 267, 3196, 256, "2 8 4 2 / 64 16 8 4 / 2 32 2 8 / 256 128 32 16", 1_277_472_879),
        1L to Game("blocked", 161, 1572, 128, "16 8 4 2 / 32 16 8 4 / 4 32 4 2 / 128 64 32 16", 1_723_156_845),
        -7L to Game("blocked", 157, 1496, 128, "16 8 4 2 / 4 32 8 4 / 8 2 16 8 / 128 64 32 16", 1_624_796_153),
        123_456_789L to Game(
            "blocked",
            229,
            2616,
            256,
            "4 8 4 2 / 32 16 8 4 / 2 32 16 8 / 256 64 32 16",
            1_346_755_508,
        ),
    )

    /** A frozen file: its lines, the CRC-32 of its lines joined by a newline, its first line. */
    data class File(val lines: Int, val checksum: Long, val first: String)

    /** An order of a file: its base, its first five places, and its checksum (Σ (place + 1) × what stands there). */
    data class Order(val base: Long, val first: List<Int>, val checksum: Long)
}
