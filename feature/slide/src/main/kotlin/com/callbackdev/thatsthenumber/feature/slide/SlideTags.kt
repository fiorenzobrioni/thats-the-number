package com.callbackdev.thatsthenumber.feature.slide

import com.callbackdev.thatsthenumber.core.model.Push

/** What the tests find the board page's parts by; the parts every game shares keep their own (`PageTags`). */
object SlideTags {
    const val PAGE = "slide_page"
    const val COUNTS = "slide_counts"
    const val COMING = "slide_coming"
    const val BOARD = "slide_board"
    const val SAYING = "slide_saying"
    const val RULE = "slide_rule"
    const val LINE = "slide_line"
    const val KEYS = "slide_keys"
    const val UNDO = "slide_undo"
    const val START_AGAIN = "slide_start_again"
    const val SEE_WAY = "slide_see_way"
    const val NEW_GAME = "slide_new_game"
    const val WAY = "slide_way"

    fun cell(cell: Int) = "slide_cell_$cell"

    fun tile(id: Int) = "slide_tile_$id"

    fun entry(cell: Int) = "slide_entry_$cell"

    fun key(push: Push) = "slide_key_${push.name.lowercase()}"
}
