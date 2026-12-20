package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay

/*
 * What the two games' pages share (PLANNING.md §7.3, §7.4, §7.5): the top bar with the game's line,
 * the day's three levels, the question whether to leave a free game, and the page's voice.
 */

/**
 * The game's line (PLANNING.md §7.9, §7.21): "Target · #12", "Target · #12 · practice", "Target ·
 * Advanced", the guided game's "Target · First game".
 */
@Composable
internal fun gameLine(setup: GameSetup, practice: Boolean): String {
    val name = stringResource(gameName(setup.kind))
    val number = setup.dailyNumber
    return when {
        setup.mode == GameMode.GUIDED -> stringResource(R.string.line_guided, name)

        setup.mode == GameMode.FREE || number == null -> stringResource(
            R.string.line_free,
            name,
            stringResource(levelName(setup.level)),
        )

        practice -> stringResource(R.string.line_practice, name, number)

        else -> stringResource(R.string.line_daily, name, number)
    }
}

/** The page's top: back, and the game's line in capitals, the page's heading. */
@Composable
internal fun TopBar(line: String, onBack: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    Row(
        Modifier
            .fillMaxWidth()
            .padding(pageGutter(sideInsets = false))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(GameTags.BACK)) {
            Icon(GameIcons.Back, contentDescription = stringResource(R.string.game_back))
        }
        Text(
            text = line.uppercase(locale),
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
 */
@Composable
internal fun DayLevels(level: Level, onLevel: (Level) -> Unit, modifier: Modifier = Modifier) {
    ChoiceSegments(
        options = Level.entries,
        selected = level,
        label = { stringResource(levelName(it)) },
        onSelect = onLevel,
        tag = { GameTags.level(it) },
        modifier = modifier,
    )
}

/**
 * Whether to leave this free game (PLANNING.md §4.6, §7.5), asked in the play's place. "Keep
 * playing" puts the play back; "Leave it" ends the game as missed, and its end card says so.
 * TalkBack is told the question by the page's [Voice].
 */
@Composable
internal fun LeaveQuestion(onLeave: () -> Unit, onKeep: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().testTag(GameTags.LEAVE),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.leave_title),
            style = MaterialTheme.typography.titleLarge.balanced(),
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.leave_text),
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
                onClick = onKeep,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(GameTags.LEAVE_NO),
            ) {
                Text(
                    stringResource(R.string.leave_no),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = onLeave,
                colors = inkButtonColors(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag(GameTags.LEAVE_YES),
            ) {
                Text(stringResource(R.string.leave_yes), textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * The question whether to leave this free game, told by the page's voice as the page shows it
 * (PLANNING.md §7.8): the page opens on it when a new one was asked for over a game with a move.
 */
@Composable
internal fun TellQuestion(voice: Voice, asking: Boolean) {
    val question = stringResource(R.string.leave_title)
    LaunchedEffect(asking) { if (asking) voice.tell(question) }
}

/**
 * One of a row of quiet actions (PLANNING.md §7.3): on the keys' neutral ground and the page's
 * ink, never ink-filled, so they weigh less than what is played with; 48dp high at the least, the
 * words wrapping as they must. Quiet while it would do nothing: its words step back, and it takes
 * no touch.
 */
@Composable
internal fun QuietAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(QuietShape)
            .background(colors.surfaceContainerHighest)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.balanced(),
            color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = QUIET_ALPHA),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * The line (PLANNING.md §7.3, §7.4): what a moment says, or nothing, in two lines' room whether it
 * speaks or not, so nothing under it moves when it does. What is said on this page ([saidId], not
 * the [saidAtStart]) arrives in a fade, and on a page that scrolls it is brought into sight; the
 * page's [Voice] tells TalkBack, and a swipe reads it as [read], its signs in words.
 */
@Composable
internal fun SaidLine(text: String, saidId: Int?, saidAtStart: Int?, reduced: Boolean, read: String = text) {
    val style = MaterialTheme.typography.bodyMedium.balanced()
    val room = with(LocalDensity.current) { (style.lineHeight * 2).toDp() }
    val fresh = saidId != null && saidId != saidAtStart
    val arrived = key(saidId) { remember { Animatable(if (fresh) 0f else 1f) } }
    val sight = remember { BringIntoViewRequester() }
    LaunchedEffect(arrived) {
        if (fresh) runCatching { sight.bringIntoView() }
        arrived.animateTo(1f, ThatsTheNumberMotion.effects(reduced))
    }
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = room)
            .padding(vertical = 4.dp)
            .bringIntoViewRequester(sight),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .testTag(GameTags.LINE)
                .graphicsLayer { alpha = arrived.value.coerceIn(0f, 1f) }
                .semantics { if (read != text) contentDescription = read },
        )
    }
}

/**
 * What the page tells TalkBack (PLANNING.md §7.8), a sentence at a time and in the order its moments
 * come: a step, its undoing, a refusal or the help, an attempt with the clue it brought, a lesson,
 * the question, how the game ended, a milestone. The page tells its [Announcer], which says each.
 */
@Stable
internal class Voice {
    private val sentences = Channel<String>(Channel.UNLIMITED)

    /** [words] said after what was told before them; nothing is said for no words. */
    fun tell(words: String?) {
        if (!words.isNullOrEmpty()) sentences.trySend(words)
    }

    internal suspend fun next(): String = sentences.receive()
}

@Composable
internal fun rememberVoice(): Voice = remember { Voice() }

/**
 * The page's voice: nodes that are always there, whose words change (PLANNING.md §7.8). The phone
 * looks at a page's words every tenth of a second and TalkBack speaks a polite live region whose
 * words changed, as they are then: so the voice is seen silent first, each sentence is given a look
 * of its own before the next comes, and each goes to the next of three nodes in turn, the others
 * falling silent, so that the same sentence twice (one refusal made twice, "2 plus 2 makes 4"
 * twice) is a change, and heard twice.
 */
@Composable
internal fun Announcer(voice: Voice, modifier: Modifier = Modifier) {
    var said by remember { mutableStateOf(Told("", 0)) }
    LaunchedEffect(voice) {
        // The phone has seen the voice silent before its first sentence: a node it never saw
        // without words did not change, and would not be heard.
        delay(LOOK_MILLIS)
        while (true) {
            val words = voice.next()
            said = Told(words, said.count + 1)
            delay(LOOK_MILLIS)
        }
    }
    Box(modifier) {
        for (slot in 0 until VOICES) {
            val words = if (said.count % VOICES == slot) said.words else ""
            Box(
                Modifier
                    .size(1.dp)
                    .testTag(GameTags.ANNOUNCER)
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        if (words.isNotEmpty()) contentDescription = words
                    },
            )
        }
    }
}

/** The sentence the voice says now, and how many it has said. */
private data class Told(val words: String, val count: Int)

/** How many nodes the voice speaks from, in turn. */
private const val VOICES = 3

/** Long enough for the phone to see each sentence: it looks every 100 ms. */
private const val LOOK_MILLIS = 200L

/** What the tests find the pages' parts by. */
object GameTags {
    const val PAGE = "game_page"
    const val BACK = "game_back"
    const val TARGET = "game_target"
    const val TABLE = "game_table"
    const val OPERATIONS = "game_operations"
    const val LINE = "game_line"
    const val STEPS = "game_steps"
    const val ACTIONS = "game_actions"
    const val UNDO = "game_undo"
    const val START_AGAIN = "game_start_again"
    const val HELP = "game_help"
    const val GIVE_UP = "game_give_up"
    const val END_LINE = "game_end_line"
    const val END_CARD = "game_end_card"
    const val END_NUMBER = "game_end_number"
    const val NEXT_LEVEL = "game_next_level"
    const val NEXT_PRACTICE = "game_next_practice"
    const val NEXT_ANOTHER = "game_next_another"
    const val NEXT_START = "game_next_start"
    const val LESSON = "game_lesson"
    const val LESSON_BOX = "game_lesson_box"
    const val LEAVE = "game_leave"
    const val LEAVE_YES = "game_leave_yes"
    const val LEAVE_NO = "game_leave_no"
    const val ANNOUNCER = "game_announcer"
    const val CLUES = "game_clues"
    const val NEXT_CLUE = "game_next_clue"
    const val STANDING = "game_standing"
    const val BOARD = "game_board"
    const val CROSS_OUT = "game_cross_out"
    const val KEYPAD = "game_keypad"
    const val BETWEEN = "game_between"
    const val TYPED = "game_typed"
    const val DELETE = "game_delete"
    const val TRY = "game_try"
    const val SHARE = "game_share"
    const val SHEET = "game_share_sheet"
    const val PICTURE = "game_share_picture"
    const val SHARE_PICTURE = "game_share_picture_button"
    const val SHARE_TEXT = "game_share_text_button"

    fun milestone(name: String) = "game_milestone_${name.lowercase()}"

    fun level(level: Level) = "game_level_${level.name.lowercase()}"

    fun tile(key: String) = "game_tile_$key"

    fun operation(name: String) = "game_operation_${name.lowercase()}"

    fun cell(number: Int) = "game_cell_$number"

    fun clue(index: Int) = "game_clue_$index"

    fun digit(digit: Int) = "game_digit_$digit"
}

private val QuietShape = RoundedCornerShape(24.dp)

/** Material's emphasis for what cannot be used now. */
internal const val QUIET_ALPHA = 0.38f
