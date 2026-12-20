package com.callbackdev.thatsthenumber.core.designsystem.words

import androidx.annotation.StringRes
import com.callbackdev.thatsthenumber.core.designsystem.R

/**
 * The notes on the numbers' cards (PLANNING.md §6.4; Open 8): fifty numbers up to 999 with a story,
 * each note a string in the three languages (`notes.xml` in `res/values`, `values-it`, `values-es`),
 * its source above the English one, read before it was written and by the owner before it ships. A number without a note has its
 * computed card, and nothing invented.
 */
object Notes {
    /** Every number with a note, to its note. */
    val ALL: Map<Int, Int> = mapOf(
        6 to R.string.note_6,
        8 to R.string.note_8,
        9 to R.string.note_9,
        10 to R.string.note_10,
        11 to R.string.note_11,
        12 to R.string.note_12,
        15 to R.string.note_15,
        17 to R.string.note_17,
        25 to R.string.note_25,
        26 to R.string.note_26,
        28 to R.string.note_28,
        30 to R.string.note_30,
        36 to R.string.note_36,
        37 to R.string.note_37,
        55 to R.string.note_55,
        60 to R.string.note_60,
        64 to R.string.note_64,
        70 to R.string.note_70,
        81 to R.string.note_81,
        89 to R.string.note_89,
        100 to R.string.note_100,
        113 to R.string.note_113,
        120 to R.string.note_120,
        127 to R.string.note_127,
        144 to R.string.note_144,
        153 to R.string.note_153,
        163 to R.string.note_163,
        196 to R.string.note_196,
        210 to R.string.note_210,
        216 to R.string.note_216,
        220 to R.string.note_220,
        233 to R.string.note_233,
        256 to R.string.note_256,
        284 to R.string.note_284,
        360 to R.string.note_360,
        365 to R.string.note_365,
        370 to R.string.note_370,
        371 to R.string.note_371,
        407 to R.string.note_407,
        495 to R.string.note_495,
        496 to R.string.note_496,
        541 to R.string.note_541,
        561 to R.string.note_561,
        641 to R.string.note_641,
        666 to R.string.note_666,
        720 to R.string.note_720,
        729 to R.string.note_729,
        945 to R.string.note_945,
        987 to R.string.note_987,
        997 to R.string.note_997,
    )

    /** The note on [number], or null when it has none. */
    @StringRes
    fun noteOf(number: Int): Int? = ALL[number]
}
