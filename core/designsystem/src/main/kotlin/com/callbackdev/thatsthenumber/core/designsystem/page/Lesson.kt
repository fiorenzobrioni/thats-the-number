package com.callbackdev.thatsthenumber.core.designsystem.page

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion

/**
 * A lesson's box (PLANNING.md §7.21): the rule a first game's moment asks for, a line or two in the
 * page's full ink on the keys' neutral ground, in rounded corners; its [lines] one under the other, the
 * last said last.
 *
 * @param read what TalkBack reads of it, one node; null where what it stands in says it.
 * @param above what it keeps free above and below its words: under a board ([LESSON_UNDER_BOARD]) less
 *   than over one, so that two lines take the room of a rule of three.
 * @param arriving it has just come: it fades in as it rises into its place on the game's spring, and
 *   under reduced motion only fades. Both in one layer: a fade around it would cut what stands lower.
 */
@Composable
fun LessonBox(
    lines: List<String>,
    modifier: Modifier = Modifier,
    read: String? = null,
    above: Dp = LESSON_OVER_BOARD,
    arriving: Boolean = false,
) {
    val reduced = reducedMotion()
    val shown = remember { Animatable(if (arriving) 0f else 1f) }
    val risen = remember { Animatable(if (arriving && !reduced) 0f else 1f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, ThatsTheNumberMotion.effects(reduced)) }
    LaunchedEffect(Unit) { risen.animateTo(1f, ThatsTheNumberMotion.playful()) }
    Column(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = shown.value.coerceIn(0f, 1f)
                translationY = (1f - risen.value) * size.height / 4
            }
            // The tag outside what is cleared, inside what moves: its bounds are where it is drawn.
            .testTag(PageTags.LESSON_BOX)
            .clearAndSetSemantics { if (read != null) contentDescription = read }
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, LessonShape)
            .padding(horizontal = LESSON_SIDES, vertical = above),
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
 * A lesson told by the page's [voice] as it arrives (PLANNING.md §7.21), after the move's own sentence,
 * and once: one the page said already (a line answered over it, a push taken back) stands in its place
 * unsaid. What the page shows as it is drawn is at rest, said by nothing.
 *
 * It is the page's, not its place's: what it has said is remembered while a question hides the place.
 *
 * @param said the lesson as TalkBack hears it; null with none on the page.
 * @param waiting the lesson comes with a number found, and waits for how the game ended to be said.
 */
@Composable
fun TellLesson(voice: Voice, said: String?, waiting: Boolean = false) {
    val told = remember { mutableSetOf(said) }
    LaunchedEffect(said, waiting) { if (!waiting && said != null && told.add(said)) voice.tell(said) }
}

/** What a lesson's box keeps free on its two sides. */
val LESSON_SIDES: Dp = 16.dp

/** Above and below its words, over a board (Target's and the Riddle's), and under one (Slide's and the Lattice's). */
val LESSON_OVER_BOARD: Dp = 12.dp
val LESSON_UNDER_BOARD: Dp = 10.dp

private val LessonShape = RoundedCornerShape(16.dp)
