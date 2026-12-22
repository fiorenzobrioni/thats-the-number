package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.page.Voice
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level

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

/** What the tests find the pages' parts by. */
object GameTags {
    const val PAGE = "game_page"
    const val BACK = PageTags.BACK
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
    const val END_LINE = PageTags.END_LINE
    const val END_CARD = PageTags.END_CARD
    const val END_NUMBER = PageTags.END_NUMBER
    const val NEXT_LEVEL = PageTags.NEXT_LEVEL
    const val NEXT_PRACTICE = PageTags.NEXT_PRACTICE
    const val NEXT_ANOTHER = PageTags.NEXT_ANOTHER
    const val NEXT_START = PageTags.NEXT_START
    const val LESSON = "game_lesson"
    const val LESSON_BOX = PageTags.LESSON_BOX
    const val LEAVE = PageTags.LEAVE
    const val LEAVE_YES = PageTags.LEAVE_YES
    const val LEAVE_NO = PageTags.LEAVE_NO
    const val ANNOUNCER = PageTags.ANNOUNCER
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
    const val SHARE = PageTags.SHARE
    const val SHEET = PageTags.SHEET
    const val PICTURE = PageTags.PICTURE
    const val SHARE_PICTURE = PageTags.SHARE_PICTURE
    const val SHARE_TEXT = PageTags.SHARE_TEXT

    fun milestone(name: String) = PageTags.milestone(name)

    fun level(level: Level) = PageTags.level(level)

    fun tile(key: String) = "game_tile_$key"

    fun operation(name: String) = "game_operation_${name.lowercase()}"

    fun cell(number: Int) = "game_cell_$number"

    fun clue(index: Int) = "game_clue_$index"

    fun digit(digit: Int) = "game_digit_$digit"
}
