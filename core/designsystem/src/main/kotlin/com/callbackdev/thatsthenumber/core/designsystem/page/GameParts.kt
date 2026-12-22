package com.callbackdev.thatsthenumber.core.designsystem.page

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.model.Level

/*
 * What every game's page shares (PLANNING.md §7.3, §7.5, §7.25): the top bar with the game's line,
 * the day's three levels, a question asked in the play's place, the quiet actions.
 */

/**
 * The page's top: back, and the game's line in capitals, the page's heading. On two lines it breaks
 * after a "·", never inside a part of it ("Make the 256").
 */
@Composable
fun GameTopBar(line: String, onBack: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(PageTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.page_back))
        }
        Text(
            text = line.uppercase(locale).brokenAtDots(),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics {
                    contentDescription = line
                    heading()
                },
        )
        // The back button's width again, so the line stands in the middle of the page.
        Spacer(Modifier.width(48.dp))
    }
}

/**
 * The day's three levels (PLANNING.md §7.3), the one played chosen: a touch opens the day's game at
 * that level. A free game has none: its level is chosen on the start page.
 *
 * @param levels the ones that can be opened: all of them, but for a day of Slide that is past, whose
 *   levels not begun can be begun no more.
 */
@Composable
fun DayLevels(
    level: Level,
    onLevel: (Level) -> Unit,
    modifier: Modifier = Modifier,
    levels: List<Level> = Level.entries,
) {
    ChoiceSegments(
        options = levels,
        selected = level,
        label = { stringResource(levelName(it)) },
        onSelect = onLevel,
        tag = { PageTags.level(it) },
        modifier = modifier,
    )
}

/**
 * A question asked in the play's place (PLANNING.md §4.6, §7.5, §7.25), [title] over what it costs:
 * [no] puts the play back, [yes] does what was asked for. TalkBack is told the question by the
 * page's [Voice].
 */
@Composable
fun PageQuestion(
    title: String,
    text: String,
    yes: String,
    no: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().testTag(PageTags.LEAVE),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.balanced(),
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onNo,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(PageTags.LEAVE_NO),
            ) {
                Text(no, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            }
            Button(
                onClick = onYes,
                colors = inkButtonColors(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(PageTags.LEAVE_YES),
            ) {
                Text(yes, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * Whether to leave this free game (PLANNING.md §4.6, §7.5). "Keep playing" puts the play back;
 * "Leave it" ends the game as missed, and its end card says so.
 */
@Composable
fun LeaveQuestion(onLeave: () -> Unit, onKeep: () -> Unit, modifier: Modifier = Modifier) = PageQuestion(
    title = stringResource(R.string.leave_title),
    text = stringResource(R.string.leave_text),
    yes = stringResource(R.string.leave_yes),
    no = stringResource(R.string.leave_no),
    onYes = onLeave,
    onNo = onKeep,
    modifier = modifier,
)

/**
 * The question whether to leave this free game, told by the page's voice as the page shows it
 * (PLANNING.md §7.8): the page opens on it when a new one was asked for over a game with a move.
 */
@Composable
fun TellQuestion(voice: Voice, asking: Boolean) {
    val question = stringResource(R.string.leave_title)
    LaunchedEffect(asking) { if (asking) voice.tell(question) }
}

/**
 * One of a row of quiet actions (PLANNING.md §7.3): on the keys' neutral ground and the page's
 * ink, never ink-filled, so they weigh less than what is played with; 48dp high at the least, the
 * words wrapping as they must. Quiet while it would do nothing: its words step back, and it takes
 * no touch.
 *
 * @param quiet its words step back and it still takes a touch, which says why nothing is done.
 * @param held whether it is on, for one that stays as it is left ("Notes"): on, it is filled with the
 *   page's ink, and TalkBack hears it as a switch. Null for a plain action.
 */
@Composable
fun QuietAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    quiet: Boolean = !enabled,
    held: Boolean? = null,
) {
    val colors = MaterialTheme.colorScheme
    val reduced = reducedMotion()
    val on = held == true
    val ground by animateColorAsState(
        if (on) colors.inverseSurface else colors.surfaceContainerHighest,
        ThatsTheNumberMotion.effects(reduced),
        label = "action",
    )
    val ink by animateColorAsState(
        when {
            on -> colors.inverseOnSurface
            quiet -> colors.onSurface.copy(alpha = QUIET_ALPHA)
            else -> colors.onSurface
        },
        ThatsTheNumberMotion.effects(reduced),
        label = "actionInk",
    )
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(QuietShape)
            .background(ground)
            .then(
                if (held == null) {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                } else {
                    Modifier.toggleable(value = held, enabled = enabled, role = Role.Switch) { onClick() }
                },
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.balanced(),
            color = ink,
            textAlign = TextAlign.Center,
        )
    }
}

/** Every space held but the one after a "·", where alone the line may break. */
fun String.brokenAtDots(): String = replace(' ', HELD_SPACE).replace("·$HELD_SPACE", "· ")

private const val HELD_SPACE = '\u00A0'

private val QuietShape = RoundedCornerShape(24.dp)

/** Material's emphasis for what cannot be used now. */
const val QUIET_ALPHA: Float = 0.38f

/** What the tests find the shared parts by. */
object PageTags {
    const val BACK = "game_back"
    const val LEAVE = "game_leave"
    const val LEAVE_YES = "game_leave_yes"
    const val LEAVE_NO = "game_leave_no"
    const val ANNOUNCER = "game_announcer"
    const val LESSON_BOX = "game_lesson_box"
    const val END_LINE = "game_end_line"
    const val END_CARD = "game_end_card"
    const val END_NUMBER = "game_end_number"
    const val NEXT_ONWARD = "game_next_onward"
    const val NEXT_LEVEL = "game_next_level"
    const val NEXT_PRACTICE = "game_next_practice"
    const val NEXT_ANOTHER = "game_next_another"
    const val NEXT_START = "game_next_start"
    const val SHARE = "game_share"
    const val SHEET = "game_share_sheet"
    const val PICTURE = "game_share_picture"
    const val SHARE_PICTURE = "game_share_picture_button"
    const val SHARE_TEXT = "game_share_text_button"

    fun milestone(name: String) = "game_milestone_${name.lowercase()}"

    fun level(level: Level) = "game_level_${level.name.lowercase()}"
}
