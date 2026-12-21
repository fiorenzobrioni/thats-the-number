package com.callbackdev.thatsthenumber.feature.game

/**
 * A moment the line speaks for (PLANNING.md §7.3, §7.4): what it says, its number, and the places
 * it concerns (the two numbers a refused step touched, the number a refused attempt named, which
 * shake). The same move refused twice is two moments, said and felt twice.
 */
data class Said<out L>(val line: L, val id: Int, val places: List<Int> = emptyList())
