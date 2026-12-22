package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameActionKey
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyGap
import com.callbackdev.thatsthenumber.core.designsystem.components.SLIDE_CORNER
import com.callbackdev.thatsthenumber.core.designsystem.components.SlideTile
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.page.LESSON_UNDER_BOARD
import com.callbackdev.thatsthenumber.core.designsystem.page.LessonBox
import com.callbackdev.thatsthenumber.core.designsystem.page.MilestoneNote
import com.callbackdev.thatsthenumber.core.designsystem.page.QUIET_ALPHA
import com.callbackdev.thatsthenumber.core.designsystem.page.QuietAction
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.numbersRead
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What counts, over the board: a line, its figures in the page's ink; a Problem's own panel. */
@Composable
internal fun Counts(counts: SlideCounts) {
    val numbers = numberFormat()
    val text = when (counts) {
        // The highest tile is named as it is drawn on its tile, with no separator.
        is SlideCounts.Classic -> figures(
            R.string.slide_counts_classic,
            numbers.format(counts.score),
            "${counts.highest}",
        )

        is SlideCounts.Day -> figures(R.string.slide_counts_day, numbers.format(counts.moves), "${counts.highest}")

        is SlideCounts.Quotients -> figures(
            R.string.slide_counts_quotients,
            numbers.format(counts.tiles),
            numbers.format(counts.moves),
            numbers.format(counts.fewest),
        )

        is SlideCounts.Problem -> {
            ProblemPanel(counts)
            return
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.quiet().tabular().balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag(SlideTags.COUNTS),
    )
}

private fun TextStyle.quiet() = copy(fontWeight = FontWeight.Normal)

/** A sentence of counts, its figures bold and in the page's ink: "Score **1,204** · Highest **128**". */
@Composable
private fun figures(sentence: Int, vararg values: String): AnnotatedString =
    figured(stringResource(sentence, *values.map { OPEN + it + CLOSE }.toTypedArray()).brokenAtDots())

/** [marked] with what stands between its marks set as a figure; the marks go. */
@Composable
private fun figured(marked: String): AnnotatedString {
    val figure = SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    return buildAnnotatedString {
        var inside = false
        for (part in marked.split(OPEN, CLOSE)) {
            if (inside) {
                pushStyle(figure)
                append(part)
                pop()
            } else {
                append(part)
            }
            inside = !inside
        }
    }
}

/**
 * A Problem's panel (PLANNING.md §7.25; Open 79): "Make" and the goal at its start, the moves over the
 * fewest at its end, one under the other when they do not fit; under them the tiles to come.
 */
@Composable
private fun ProblemPanel(counts: SlideCounts.Problem) {
    val numbers = numberFormat()
    val locale = LocalConfiguration.current.locales[0]
    val goal = counts.goal.toString()
    val moves = numbers.format(counts.moves)
    val allowed = numbers.format(counts.allowed)
    val fewest = numbers.format(counts.fewest)
    val read = stringResource(R.string.slide_panel_read, goal, moves, allowed, fewest)
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, PanelShape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Layout(
            content = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.slide_make).uppercase(locale),
                        style = ThatsTheNumberTheme.type.eyebrow,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = goal,
                        style = ThatsTheNumberTheme.type.heroNumber.copy(fontSize = GOAL_SIZE, lineHeight = GOAL_LINE),
                    )
                }
                Text(
                    // "Moves" quiet, "2 of 6" a figure whole.
                    text = figured(stringResource(R.string.slide_moves_of, OPEN + moves, allowed + CLOSE)),
                    style = MaterialTheme.typography.titleMedium.quiet(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.slide_can_be, fewest),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(SlideTags.COUNTS)
                .clearAndSetSemantics { contentDescription = read },
        ) { measurables, constraints ->
            val (make, count, can) = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            val counted = count.height + can.height
            val width = constraints.maxWidth
            if (make.width + PANEL_GAP.roundToPx() + maxOf(count.width, can.width) <= width) {
                val height = maxOf(make.height, counted)
                layout(width, height) {
                    make.placeRelative(0, (height - make.height) / 2)
                    count.placeRelative(width - count.width, (height - counted) / 2)
                    can.placeRelative(width - can.width, (height - counted) / 2 + count.height)
                }
            } else {
                layout(width, make.height + counted) {
                    make.placeRelative(0, 0)
                    count.placeRelative(0, make.height)
                    can.placeRelative(0, make.height + count.height)
                }
            }
        }
        Coming(counts)
    }
}

/**
 * The tiles to come, small, in one row in the panel's middle, a little smaller where a narrow phone has
 * no room for them all: the ones played faint, the next one in amber's outline.
 */
@Composable
private fun Coming(counts: SlideCounts.Problem) {
    val left = if (counts.next == null) emptyList() else counts.queue.drop(counts.played).map { it.value }
    val read = stringResource(R.string.slide_coming, numbersRead(left))
    val amber = PieceColors.Chosen
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .testTag(SlideTags.COMING)
            .clearAndSetSemantics { if (left.isNotEmpty()) contentDescription = read },
        contentAlignment = Alignment.Center,
    ) {
        val side = minOf(COMING_TILE, (maxWidth - COMING_GAP * (counts.queue.size - 1)) / counts.queue.size)
        Row(horizontalArrangement = Arrangement.spacedBy(COMING_GAP)) {
            for (tile in counts.queue) {
                Box(
                    Modifier.drawBehind {
                        if (tile.id != counts.next) return@drawBehind
                        val width = 2.dp.toPx()
                        val out = 3.dp.toPx()
                        drawRoundRect(
                            color = amber,
                            topLeft = Offset(-out, -out),
                            size = Size(size.width + out * 2, size.height + out * 2),
                            cornerRadius = CornerRadius(size.width * SLIDE_CORNER + out),
                            style = Stroke(width),
                        )
                    },
                ) {
                    SlideTile(
                        value = tile.value,
                        tone = SlideTones.of(tile.tone),
                        size = side,
                        modifier = Modifier.alpha(if (tile.id < counts.played) QUIET_ALPHA else 1f),
                    )
                }
            }
        }
    }
}

/**
 * The rule, quiet, until there is something to say; then the line in the page's ink, or a milestone
 * reached in the middle of the game (PLANNING.md §7.25; Open 79); in a first game of its kind, with
 * neither to say, the moment's lesson in its box (§7.21). The place keeps the room of the tallest it
 * may say, so the keys never move under the finger when it speaks.
 */
@Composable
internal fun Saying(state: SlideUiState, momentAtStart: Int?, reduced: Boolean) {
    val resources = LocalResources.current
    val rule = stringResource(ruleOf(state.mode))
    val line = state.line?.let { lineText(resources, it) }
    val lesson = state.lesson
    val noteAtStart = remember { state.note }
    val lineAtStart = remember { state.line }
    val sight = remember { BringIntoViewRequester() }
    val note = state.note
    val fresh = if (note !=
        null
    ) {
        note != noteAtStart
    } else {
        state.line != lineAtStart || state.moment?.id != momentAtStart
    }
    LaunchedEffect(note, line) {
        if (fresh && (note != null || line != null)) runCatching { sight.bringIntoView() }
    }
    val room = remember(state.game.setup, state.teaching) { sayingsOf(state) }
    Layout(
        contents = listOf(
            {
                // Measured for their room, never seen nor read.
                Box(Modifier.clearAndSetSemantics {}) { Sentence(rule, quiet = true) }
                for (each in room.lines) {
                    Box(Modifier.clearAndSetSemantics {}) { Sentence(lineText(resources, each), quiet = false) }
                }
                for (each in room.lessons) {
                    Box(Modifier.clearAndSetSemantics {}) {
                        LessonBox(listOf(stringResource(lessonOf(each))), above = LESSON_UNDER_BOARD)
                    }
                }
                for (each in room.notes) {
                    Box(Modifier.clearAndSetSemantics {}) { MilestoneNote(each, arriving = false) }
                }
            },
            {
                key(note, line, lesson) {
                    val arrived = remember { Animatable(if (fresh) 0f else 1f) }
                    LaunchedEffect(Unit) { arrived.animateTo(1f, ThatsTheNumberMotion.effects(reduced)) }
                    // A lesson fades itself in, since it rises from under its place.
                    val fades = note != null || line != null || lesson == null
                    Box(if (fades) Modifier.graphicsLayer { alpha = arrived.value.coerceIn(0f, 1f) } else Modifier) {
                        when {
                            note != null -> MilestoneNote(note, arriving = fresh)

                            line != null -> Sentence(line, quiet = false, Modifier.testTag(SlideTags.LINE))

                            lesson != null -> LessonBox(
                                lines = listOf(stringResource(lessonOf(lesson))),
                                read = stringResource(lessonRead(lesson)),
                                above = LESSON_UNDER_BOARD,
                                arriving = fresh,
                            )

                            else -> Sentence(rule, quiet = true, Modifier.testTag(SlideTags.RULE))
                        }
                    }
                }
            },
        ),
        modifier = Modifier.fillMaxWidth().testTag(SlideTags.SAYING).bringIntoViewRequester(sight),
    ) { (hidden, shown), constraints ->
        val own = constraints.copy(minHeight = 0)
        val tallest = hidden.maxOf { it.measure(own).height }
        val said = shown.map { it.measure(own) }
        val height = maxOf(tallest, said.maxOf { it.height })
        layout(constraints.maxWidth, height) {
            for (each in said) each.place((constraints.maxWidth - each.width) / 2, (height - each.height) / 2)
        }
    }
}

/** What the place under the board may say in a game of this mode, besides its rule; its [lessons] in a first one. */
private class Sayings(
    val lines: List<SlideLine>,
    val lessons: List<SlideLesson>,
    val notes: List<Milestone> = emptyList(),
)

private fun sayingsOf(state: SlideUiState): Sayings {
    val lessons = if (state.teaching) lessonsOf(state.mode) else emptyList()
    return when (state.mode) {
        SlideMode.CLASSIC -> Sayings(
            lines = emptyList(),
            lessons = lessons,
            notes = listOf(Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024, Milestone.TILE_2048),
        )

        SlideMode.DAY -> Sayings(emptyList(), lessons)

        SlideMode.PROBLEM -> {
            val goal = (state.game.setup.puzzle as SlideProblem).goal
            Sayings(listOf(SlideLine.Spent(goal), SlideLine.Stuck), lessons)
        }

        SlideMode.QUOTIENTS -> Sayings(listOf(SlideLine.Stuck, SlideLine.Hopeless), lessons)
    }
}

/** The lessons a first game of [mode] says, each at its moment (PLANNING.md §4.17). */
internal fun lessonsOf(mode: SlideMode): List<SlideLesson> = when (mode) {
    SlideMode.CLASSIC, SlideMode.DAY -> listOf(SlideLesson.PUSH, SlideLesson.JOIN)
    SlideMode.PROBLEM -> listOf(SlideLesson.ENTERS, SlideLesson.MOVES)
    SlideMode.QUOTIENTS -> listOf(SlideLesson.PAIR, SlideLesson.APART)
}

@Composable
private fun Sentence(text: String, quiet: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.balanced(),
        color = if (quiet) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/** The four keys in one row (PLANNING.md §7.25): always there, whatever they would do. */
@Composable
internal fun PushKeys(onPush: (Push) -> Unit) {
    Row(Modifier.fillMaxWidth().testTag(SlideTags.KEYS), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
        for (push in KeyOrder) {
            GameActionKey(
                icon = arrowOf(push),
                label = stringResource(keyName(push)),
                onClick = { onPush(push) },
                modifier = Modifier.weight(1f).testTag(SlideTags.key(push)),
            )
        }
    }
}

/** The keys as they stand, left to right: up and down in the middle, left and right at their own ends. */
private val KeyOrder = listOf(Push.LEFT, Push.UP, Push.DOWN, Push.RIGHT)

/** A push as its arrow, on a key and in a way. */
internal fun arrowOf(push: Push): ImageVector = when (push) {
    Push.LEFT -> GameIcons.ArrowLeft
    Push.UP -> GameIcons.ArrowUp
    Push.RIGHT -> GameIcons.ArrowRight
    Push.DOWN -> GameIcons.ArrowDown
}

/**
 * The mode's quiet actions (PLANNING.md §7.25): a Problem's and a board's undo, start again and see
 * the way, in one row, or one under the other where a word of one would break; the classic's new
 * game; Make the 256 has none.
 */
@Composable
internal fun Actions(state: SlideUiState, actions: SlideActions, tap: () -> Unit) {
    val place = Modifier.padding(top = 10.dp)
    when (state.mode) {
        SlideMode.CLASSIC -> QuietAction(
            text = stringResource(R.string.slide_new_game),
            onClick = {
                tap()
                actions.onNewGame()
            },
            modifier = place.fillMaxWidth().testTag(SlideTags.NEW_GAME),
        )

        SlideMode.DAY -> Unit

        SlideMode.PROBLEM, SlideMode.QUOTIENTS -> ActionRow(
            listOf(
                PageAction(stringResource(DSR.string.action_undo), SlideTags.UNDO, state.hasMoves, actions.onUndo),
                PageAction(
                    stringResource(DSR.string.action_start_again),
                    SlideTags.START_AGAIN,
                    state.hasMoves,
                    actions.onStartAgain,
                ),
                PageAction(stringResource(R.string.slide_see_way), SlideTags.SEE_WAY, true, actions.onSeeTheWay),
            ),
            tap,
            place,
        )
    }
}

private class PageAction(val text: String, val tag: String, val enabled: Boolean, val onClick: () -> Unit)

@Composable
private fun ActionRow(actions: List<PageAction>, tap: () -> Unit, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    val style = LocalTextStyle.current.merge(MaterialTheme.typography.labelMedium.balanced())
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val share = (maxWidth - ACTION_GAP * (actions.size - 1)) / actions.size - ACTION_SIDES
        val longest = actions.maxOf { measurer.measure(it.text, style).multiParagraph.intrinsics.minIntrinsicWidth }
        val fits = longest <= with(LocalDensity.current) { share.toPx() }
        val button: @Composable (PageAction, Modifier) -> Unit = { action, place ->
            QuietAction(
                text = action.text,
                onClick = {
                    tap()
                    action.onClick()
                },
                enabled = action.enabled,
                modifier = place.testTag(action.tag),
            )
        }
        if (fits) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ACTION_GAP)) {
                for (action in actions) button(action, Modifier.weight(1f))
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ACTION_GAP)) {
                for (action in actions) button(action, Modifier.fillMaxWidth())
            }
        }
    }
}

/** Marks around a figure inside a sentence of its language, taken away before it is drawn. */
private const val OPEN = "\u2063"
private const val CLOSE = "\u2064"

private val PanelShape = RoundedCornerShape(20.dp)
private val GOAL_SIZE = 36.sp
private val GOAL_LINE = 40.sp

/** What keeps the goal and the moves apart on one line. */
private val PANEL_GAP = 16.dp
private val COMING_TILE = 24.dp
private val COMING_GAP = 6.dp
private val ACTION_GAP = 6.dp

/** What a quiet action keeps free on its two sides. */
private val ACTION_SIDES = 8.dp
