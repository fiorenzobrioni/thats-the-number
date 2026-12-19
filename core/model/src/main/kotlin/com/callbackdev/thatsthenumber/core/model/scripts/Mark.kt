package com.callbackdev.thatsthenumber.core.model.scripts

/**
 * A tile's verdict (PLANNING.md §4.2), always drawn by colour and shape together (VISION §6).
 * Computed from the hidden number and the rows, never stored.
 *
 * Declared in order of strength, as a key keeps its symbol's best: [RIGHT] over [ELSEWHERE] over
 * [ABSENT].
 */
enum class Mark {
    /** The hidden number has no tile of this kind left for it. */
    ABSENT,

    /** The hidden number has this tile, in another place. */
    ELSEWHERE,

    /** The hidden number has this tile in this place. */
    RIGHT,
    ;

    /** Whether the tile is in the hidden number at all. */
    val found: Boolean get() = this != ABSENT
}
