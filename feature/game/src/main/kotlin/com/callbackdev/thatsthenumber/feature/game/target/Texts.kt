package com.callbackdev.thatsthenumber.feature.game.target

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.feature.game.R

/*
 * Target's sentences (PLANNING.md §7.9): what the line says, a step as it is written and as it is
 * read. A number enters a sentence already written with the language's separators.
 */

/** An operation's sign, the same in every language: + − × ÷. */
internal fun sign(operation: Operation): String = when (operation) {
    Operation.PLUS -> "+"
    Operation.MINUS -> "\u2212"
    Operation.TIMES -> "\u00D7"
    Operation.DIVIDED -> "\u00F7"
}

/** An operation as TalkBack reads it: "plus", "divided by". */
@StringRes
internal fun operationName(operation: Operation): Int = when (operation) {
    Operation.PLUS -> R.string.operation_plus
    Operation.MINUS -> R.string.operation_minus
    Operation.TIMES -> R.string.operation_times
    Operation.DIVIDED -> R.string.operation_divided
}

/** A step as the line of steps writes it, the larger number first: "8 × 7 = 56". */
@Composable
internal fun equationText(equation: Equation): String {
    val numbers = numberFormat()
    return "${numbers.format(equation.larger)} ${sign(equation.operation)} " +
        "${numbers.format(equation.smaller)} = ${numbers.format(equation.result)}"
}

/** A step without its result, as the help offers it: "8 × 7". */
@Composable
internal fun stepText(equation: Equation): String {
    val numbers = numberFormat()
    return "${numbers.format(equation.larger)} ${sign(equation.operation)} ${numbers.format(equation.smaller)}"
}

/** A step as TalkBack reads it: "8 times 7 makes 56". */
@Composable
internal fun equationRead(equation: Equation): String {
    val numbers = numberFormat()
    return stringResource(
        R.string.step_read,
        numbers.format(equation.larger),
        stringResource(operationName(equation.operation)),
        numbers.format(equation.smaller),
        numbers.format(equation.result),
    )
}

/** A step without its result as TalkBack reads it: "8 times 7". */
@Composable
internal fun stepRead(equation: Equation): String {
    val numbers = numberFormat()
    return stringResource(
        R.string.step_read_bare,
        numbers.format(equation.larger),
        stringResource(operationName(equation.operation)),
        numbers.format(equation.smaller),
    )
}

/** What the line says as TalkBack reads it: its signs in words, "Try 25 plus 6.". */
@Composable
internal fun lineRead(line: TargetLine): String {
    val numbers = numberFormat()
    return when (line) {
        is TargetLine.NotWhole -> stringResource(
            R.string.target_not_whole_read,
            numbers.format(line.larger),
            numbers.format(line.smaller),
        )

        is TargetLine.Help -> stringResource(R.string.target_help, stepRead(line.equation))

        else -> lineText(line)
    }
}

/** What the line says. */
@Composable
internal fun lineText(line: TargetLine): String {
    val numbers = numberFormat()
    return when (line) {
        TargetLine.MakesZero -> stringResource(R.string.target_makes_zero)

        is TargetLine.NotWhole -> stringResource(
            R.string.target_not_whole,
            numbers.format(line.larger),
            numbers.format(line.smaller),
        )

        TargetLine.ChooseFirst -> stringResource(R.string.target_choose_first)

        TargetLine.OneLeft -> stringResource(R.string.target_one_left)

        is TargetLine.Help -> stringResource(R.string.target_help, stepText(line.equation))

        TargetLine.Unreachable -> stringResource(R.string.target_unreachable)
    }
}
