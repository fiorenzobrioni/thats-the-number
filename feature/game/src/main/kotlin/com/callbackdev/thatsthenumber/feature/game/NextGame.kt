package com.callbackdev.thatsthenumber.feature.game

/**
 * A game begun from a game's page (a level of the day, a practice, another free game): its id,
 * and whether its page asks first whether to leave it (PLANNING.md §7.5). It takes the page's place
 * on the back stack.
 */
data class NextGame(val id: Long, val askToLeave: Boolean = false)
