package com.callbackdev.thatsthenumber.core.domain

import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Operation

/** A way written as the reference writes it: "7 x 8 = 56; 56 + 1 = 57". */
fun write(way: List<Equation>): String = way.joinToString("; ") {
    val sign = when (it.operation) {
        Operation.PLUS -> "+"
        Operation.MINUS -> "-"
        Operation.TIMES -> "x"
        Operation.DIVIDED -> "/"
    }
    "${it.larger} $sign ${it.smaller} = ${it.result}"
}

/** Clues written as the reference writes them: their ids, a space between. */
fun writeClues(clues: List<Clue>): String = clues.joinToString(" ") { Clues.id(it) }
