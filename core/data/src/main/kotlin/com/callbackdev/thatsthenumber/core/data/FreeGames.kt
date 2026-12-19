package com.callbackdev.thatsthenumber.core.data

/** What [GameRepository.freeGame] found (PLANNING.md §4.14, §5). */
sealed interface Free {
    val id: Long

    /** The script's free game under way, whatever its level: it is taken up. */
    data class UnderWay(override val id: Long) : Free

    /** There was none: the level's next number is begun. */
    data class Begun(override val id: Long) : Free
}

/** What [GameRepository.newFreeGame] did (PLANNING.md §4.14, §5). */
sealed interface NewFree {
    val id: Long

    /** A new number is begun; the one under way, if it had no row, gave way and left no trace. */
    data class Drawn(override val id: Long) : NewFree

    /** The one under way has a row: nothing is done, and its page asks whether to leave it. */
    data class Tried(override val id: Long) : NewFree
}
