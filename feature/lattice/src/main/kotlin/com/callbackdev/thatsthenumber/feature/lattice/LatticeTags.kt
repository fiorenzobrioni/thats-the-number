package com.callbackdev.thatsthenumber.feature.lattice

/** What the tests find the grid's page's parts by; the parts every game shares keep their own (`PageTags`). */
object LatticeTags {
    const val PAGE = "lattice_page"
    const val FILL = "lattice_fill"
    const val BOARD = "lattice_board"
    const val SAYING = "lattice_saying"
    const val RULE = "lattice_rule"
    const val LINE = "lattice_line"
    const val KEYS = "lattice_keys"
    const val UNDO = "lattice_undo"
    const val CLEAR = "lattice_clear"
    const val NOTES = "lattice_notes"
    const val HELP = "lattice_help"
    const val CHECK = "lattice_check"
    const val START_AGAIN = "lattice_start_again"
    const val FIGURE = "lattice_figure"

    fun cell(cell: Int) = "lattice_cell_$cell"

    fun key(divisor: Int) = "lattice_key_$divisor"
}
