package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.game.Lesson

/**
 * The page's rule, quiet, as every game says it (PLANNING.md §7.3, §7.4); or, in the guided game and
 * the player's first Riddle ([teaching]), the rule the moment asks for (§4.17, §7.21), in its place:
 * a line or two in the page's full ink, on the keys' neutral ground in a box of rounded corners. A
 * new one arrives on the game's spring as the last leaves, a fade under reduced motion; what the page
 * shows when it is drawn is at rest. With no lesson to say (a game over, but for the guided win) the
 * rule stands there again.
 *
 * TalkBack hears each lesson as it arrives, told by the page's [voice] after the move's own
 * sentence, and once: a lesson the page said already (the direction's again, once crossing out is
 * off) stands in its place unsaid. A lesson on the page as it is drawn is at rest, said by nothing;
 * one that comes with the number found ([waiting] while it lifts) is said after how the game ended.
 */
@Composable
internal fun RuleOrLesson(
    rule: String,
    lessons: List<String>,
    teaching: Boolean,
    reduced: Boolean,
    voice: Voice,
    waiting: Boolean = false,
) {
    if (!teaching) {
        QuietRule(rule, Modifier)
        return
    }
    val said = if (lessons.isEmpty()) rule else lessons.joinToString(" ")
    val told = remember { mutableSetOf(said) }
    LaunchedEffect(lessons, waiting) {
        if (!waiting && lessons.isNotEmpty() && told.add(said)) voice.tell(said)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .testTag(GameTags.LESSON)
            .semantics { contentDescription = said },
    ) {
        AnimatedContent(
            targetState = lessons,
            transitionSpec = {
                val enter = if (reduced) {
                    fadeIn(ThatsTheNumberMotion.fade())
                } else {
                    fadeIn(ThatsTheNumberMotion.spatial()) +
                        slideInVertically(ThatsTheNumberMotion.playful()) { it / 4 }
                }
                // The room it takes changes with it, at once under reduced motion: nothing moves then.
                val room = SizeTransform(clip = false) { _, _ ->
                    if (reduced) snap() else ThatsTheNumberMotion.spatial()
                }
                (enter togetherWith fadeOut(ThatsTheNumberMotion.effects(reduced))).using(room)
            },
            contentAlignment = Alignment.TopCenter,
            label = "lesson",
            modifier = Modifier.fillMaxWidth(),
        ) { lines ->
            if (lines.isEmpty()) {
                QuietRule(rule, Modifier.clearAndSetSemantics {})
            } else {
                Lines(lines)
            }
        }
    }
}

@Composable
private fun QuietRule(rule: String, modifier: Modifier) {
    Text(
        text = rule,
        style = MaterialTheme.typography.bodyMedium.balanced(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/** The lesson's box: its sentences one under the other, the last said last. */
@Composable
private fun Lines(lines: List<String>) {
    Column(
        Modifier
            .fillMaxWidth()
            // The tag outside what is cleared, inside what moves: its bounds are where it is drawn.
            .testTag(GameTags.LESSON_BOX)
            .clearAndSetSemantics {}
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, LessonShape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (line in lines) {
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * A lesson's sentence (PLANNING.md §7.21): Target's say its [target], the Riddle's goal its [range],
 * each written with the language's separators.
 */
@Composable
internal fun lessonText(lesson: Lesson, target: Int = 0, range: IntRange = IntRange.EMPTY): String {
    val numbers = numberFormat()
    return when (lesson) {
        Lesson.GOAL -> stringResource(R.string.lesson_goal, numbers.format(target))

        Lesson.OPERATION -> stringResource(R.string.lesson_operation)

        Lesson.STEP -> stringResource(R.string.lesson_step)

        Lesson.REFUSED -> stringResource(R.string.lesson_refused)

        Lesson.FAR -> stringResource(R.string.lesson_far, numbers.format(target))

        Lesson.UNUSED -> stringResource(R.string.lesson_unused)

        Lesson.DONE -> stringResource(R.string.lesson_done)

        Lesson.RIDDLE_GOAL -> stringResource(
            R.string.lesson_riddle_goal,
            numbers.format(range.first),
            numbers.format(range.last),
        )

        Lesson.DIRECTION -> stringResource(R.string.lesson_direction)

        Lesson.RANGE -> stringResource(R.string.lesson_range)

        Lesson.CLUE -> stringResource(R.string.lesson_clue)

        Lesson.CROSS -> stringResource(R.string.lesson_cross)
    }
}

/** The lesson's box: its corner (PLANNING.md §7.21). */
private val LessonShape = RoundedCornerShape(16.dp)
