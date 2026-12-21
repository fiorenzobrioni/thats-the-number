package com.callbackdev.thatsthenumber.core.designsystem.sound

import kotlin.math.pow

/**
 * The note a join is heard at (PLANNING.md §6.6): [GameSound.JOIN] is one marimba note, a C5, played
 * at the rate that brings it to its step of the pentatonic scale, from the C4 of a 4 to the A5 of a
 * 2048 and the C6 of what lies past it. The rates stay within the two octaves `SoundPool` allows.
 */
object SlideNote {
    /** The semitones of each step from the C5 the file holds. */
    private val SCALE = listOf(-12, -10, -8, -5, -3, 0, 2, 4, 7, 9, 12)

    /** The rate of the note [step] steps up the scale: 0 a 4, 1 an 8, 9 a 2048. */
    fun rate(step: Int): Float = 2.0.pow(SCALE[step.coerceIn(SCALE.indices)] / 12.0).toFloat()

    /** How loud a pair that vanishes is, over a tile made. */
    const val VANISH_VOLUME = 0.55f
}
