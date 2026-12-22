package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyGap
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyHeight
import com.callbackdev.thatsthenumber.core.designsystem.components.NumberKey
import com.callbackdev.thatsthenumber.core.designsystem.page.LESSON_SIDES
import com.callbackdev.thatsthenumber.core.designsystem.page.LESSON_UNDER_BOARD
import com.callbackdev.thatsthenumber.core.designsystem.page.LessonBox
import com.callbackdev.thatsthenumber.core.designsystem.page.QuietAction
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/**
 * The heights a page keeps (PLANNING.md §7.28): a number with three rows of keys, 36, has them lower
 * and its parts nearer, so that the whole of it stands on a phone 800dp high between its bars.
 */
internal class Heights(rows: Int) {
    private val near = rows > 2
    val key: Dp = if (near) 48.dp else KeyHeight
    val underFill: Dp = if (near) 6.dp else 10.dp
    val gap: Dp = if (near) 8.dp else 10.dp
    val foot: Dp = if (near) 0.dp else 24.dp

    /** The line of the cells to fill in a smaller role. */
    val smallFill: Boolean = near
}

/** The cells still to fill, or that a full grid clashes; once it is solved the line keeps its place, empty. */
@Composable
internal fun Fill(fill: LatticeFill?, small: Boolean) {
    val style = with(MaterialTheme.typography) { if (small) bodyMedium else titleMedium }
    Text(
        text = fill?.let { fillText(LocalResources.current, it) }.orEmpty(),
        style = style.copy(fontWeight = FontWeight.Normal).balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag(LatticeTags.FILL),
    )
}

/**
 * The rule, quiet, until there is something to say; then the line in the page's ink (PLANNING.md §7.28);
 * in a first grid, with no line to say, the moment's lesson in its box (§7.21).
 * The place keeps the room of the tallest it may say, so the keys never move under the finger when it
 * speaks, and a page too short for it is brought to it.
 */
@Composable
internal fun Saying(state: LatticeUiState, momentAtStart: Int?, reduced: Boolean) {
    val resources = LocalResources.current
    val line = state.line?.let { sayingText(resources, it) }
    val rule = ruleText(resources, state.number)
    val ruleRead = ruleText(resources, state.number, read = true)
    // The same said again is said anew: each touch that is answered has its own.
    val spoken = state.moment?.takeIf { it.what.speaks }?.id
    val lesson = state.lesson
    val lessonAtStart = remember { lesson }
    // Notes turned on is no moment of the board's, and brings its lesson.
    val fresh = state.moment?.id != momentAtStart || lesson != lessonAtStart
    val sight = remember { BringIntoViewRequester() }
    LaunchedEffect(line, spoken) { if (fresh && line != null) runCatching { sight.bringIntoView() } }

    val measurer = rememberTextMeasurer(cacheSize = 0)
    val style = LocalTextStyle.current.merge(MaterialTheme.typography.bodyMedium.balanced())
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth().testTag(LatticeTags.SAYING).bringIntoViewRequester(sight)) {
        val width = constraints.maxWidth
        val room = remember(resources.configuration, density, style, width, state.number, state.level, state.due) {
            val all = sayingsOf(state.number, state.level).map { sayingText(resources, it) } + rule
            val sides = with(density) { LESSON_SIDES.roundToPx() } * 2
            val above = with(density) { LESSON_UNDER_BOARD.roundToPx() } * 2
            val lessons = lessonsOf(state.number, state.due).map { lessonText(resources, it, state.number) }
            fun tall(text: String, within: Int) =
                measurer.measure(text, style, constraints = Constraints(maxWidth = within)).size.height
            (all.map { tall(it, width) } + lessons.map { tall(it, width - sides) + above }).max()
        }
        Box(
            Modifier.fillMaxWidth().heightIn(min = with(density) { room.toDp() }),
            contentAlignment = Alignment.Center,
        ) {
            key(line, spoken, lesson) {
                val arrived = remember { Animatable(if (fresh) 0f else 1f) }
                LaunchedEffect(Unit) { arrived.animateTo(1f, ThatsTheNumberMotion.effects(reduced)) }
                val shown = Modifier.fillMaxWidth().graphicsLayer { alpha = arrived.value.coerceIn(0f, 1f) }
                if (line == null && lesson != null) {
                    LessonBox(
                        lines = listOf(lessonText(resources, lesson, state.number)),
                        read = lessonText(resources, lesson, state.number, read = true),
                        above = LESSON_UNDER_BOARD,
                        arriving = fresh,
                    )
                } else {
                    Text(
                        text = line ?: rule,
                        style = style,
                        color = with(MaterialTheme.colorScheme) { if (line == null) onSurfaceVariant else onSurface },
                        textAlign = TextAlign.Center,
                        modifier = if (line == null) {
                            shown.testTag(LatticeTags.RULE).semantics { contentDescription = ruleRead }
                        } else {
                            shown.testTag(LatticeTags.LINE)
                        },
                    )
                }
            }
        }
    }
}

/** Whether a touch is answered in the line, so that the same words come again. */
private val LatticeMoment.What.speaks: Boolean
    get() = this is LatticeMoment.What.Answered || this == LatticeMoment.What.Helped

/** The keys in the number's own shape (PLANNING.md §7.28; Open 89), each saying how many it has left. */
@Composable
internal fun Keys(state: LatticeUiState, height: Dp, onDivisor: (Int) -> Unit) {
    val resources = LocalResources.current
    Column(
        Modifier.fillMaxWidth().testTag(LatticeTags.KEYS),
        verticalArrangement = Arrangement.spacedBy(KeyGap),
    ) {
        for (row in state.keys) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                for (key in row) {
                    NumberKey(
                        number = key.divisor.toString(),
                        left = key.left,
                        label = keyRead(resources, key, state.notesOn),
                        onClick = { onDivisor(key.divisor) },
                        noting = state.notesOn,
                        height = height,
                        modifier = Modifier.weight(1f).testTag(LatticeTags.key(key.divisor)),
                    )
                }
            }
        }
    }
}

private class PageAction(
    val text: String,
    val tag: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val quiet: Boolean = !enabled,
    val held: Boolean? = null,
)

/**
 * The six quiet actions (PLANNING.md §7.28; Open 100), three to a row; two, or one, where a word of one
 * would break. Undo with nothing to undo steps back and still answers, saying so; Start again has
 * nothing to ask then, and takes no touch.
 */
@Composable
internal fun Actions(state: LatticeUiState, actions: LatticeActions, tap: () -> Unit) {
    val all = listOf(
        PageAction(
            stringResource(DSR.string.action_undo),
            LatticeTags.UNDO,
            actions.onUndo,
            quiet = !state.hasMoves,
        ),
        PageAction(stringResource(R.string.lattice_clear), LatticeTags.CLEAR, actions.onClear),
        PageAction(
            stringResource(R.string.lattice_notes),
            LatticeTags.NOTES,
            {
                tap()
                actions.onNotes()
            },
            held = state.notesOn,
        ),
        PageAction(
            stringResource(if (state.helpSpoken) R.string.lattice_set_it else R.string.lattice_help),
            LatticeTags.HELP,
            actions.onHelp,
        ),
        PageAction(stringResource(R.string.lattice_check), LatticeTags.CHECK, actions.onCheck),
        PageAction(
            stringResource(DSR.string.action_start_again),
            LatticeTags.START_AGAIN,
            {
                tap()
                actions.onAskAgain()
            },
            enabled = state.hasMoves,
        ),
    )
    // Of the words the help's button may say, the longer: the rows do not change as it speaks.
    val words = all.map { it.text } + stringResource(R.string.lattice_set_it) + stringResource(R.string.lattice_help)
    val measurer = rememberTextMeasurer()
    val style = LocalTextStyle.current.merge(MaterialTheme.typography.labelMedium.balanced())
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val longest = words.maxOf { measurer.measure(it, style).multiParagraph.intrinsics.minIntrinsicWidth }
        val width = maxWidth
        val density = LocalDensity.current
        val inARow = (ACTIONS_IN_A_ROW downTo 2).firstOrNull { count ->
            val share = (width - ACTION_GAP * (count - 1)) / count - ACTION_SIDES
            longest <= with(density) { share.toPx() }
        } ?: 1
        Column(verticalArrangement = Arrangement.spacedBy(ACTION_GAP)) {
            for (row in all.chunked(inARow)) {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(ACTION_GAP),
                ) {
                    for (action in row) {
                        QuietAction(
                            text = action.text,
                            onClick = action.onClick,
                            enabled = action.enabled,
                            quiet = action.quiet,
                            held = action.held,
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag(action.tag),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun Gap(height: Dp) = Spacer(Modifier.height(height))

private const val ACTIONS_IN_A_ROW = 3
private val ACTION_GAP = 6.dp

/** What a quiet action keeps free on its two sides. */
private val ACTION_SIDES = 8.dp
