package com.callbackdev.thatsthenumber.feature.game

import com.callbackdev.thatsthenumber.core.model.Level

/**
 * A moment the line speaks for (PLANNING.md §7.3, §7.4): what it says, its number, and the places
 * it concerns (the two numbers a refused step touched, the number a refused attempt named, which
 * shake). The same move refused twice is two moments, said and felt twice.
 */
data class Said<out L>(val line: L, val id: Int, val places: List<Int> = emptyList())

/** What comes after a game over (PLANNING.md §7.5). */
data class WhatNext(
    /** "Play it again, as practice": a day's game, counted or a replay. */
    val practice: Boolean,
    /** "Play Advanced": a level of the same day still to play, the nearest above the one played, else below. */
    val level: Level?,
    /** "Another one": a free game. */
    val another: Boolean,
    /** "Start playing": the guided game over, the start page in its place (PLANNING.md §4.17). */
    val startPlaying: Boolean = false,
)
